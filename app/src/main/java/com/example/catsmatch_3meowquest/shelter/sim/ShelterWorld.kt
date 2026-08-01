package com.example.catsmatch_3meowquest.shelter.sim

import com.example.catsmatch_3meowquest.data.LanguageManager
import com.example.catsmatch_3meowquest.shelter.core.NavGrid
import com.example.catsmatch_3meowquest.shelter.core.Persp
import com.example.catsmatch_3meowquest.shelter.core.RoomRect
import com.example.catsmatch_3meowquest.shelter.core.dist
import com.example.catsmatch_3meowquest.shelter.core.lerp
import com.example.catsmatch_3meowquest.shelter.core.smoothstep
import com.example.catsmatch_3meowquest.shelter.model.*
import kotlin.math.abs
import kotlin.math.max
import kotlin.random.Random

/** Per-floor container: what stands there and the navigation grid derived from it. */
class FloorState(val def: FloorDef) {
    val objects = ArrayList<PlacedObject>(24)
    val nav = NavGrid()
    var navDirty = true
    /** Trinkets that have been knocked onto the floor. */
    val loose = ArrayList<Trinket>(8)
}

enum class CookPhase { IDLE, RUNNING, BAKING, READY }

/**
 * ─────────────────────────────────────────────────────────────────────────────
 *  SHELTER WORLD — the simulation
 * ─────────────────────────────────────────────────────────────────────────────
 *
 *  Ticked at a fixed 20 Hz, independent of the render loop. Owns every floor,
 *  every placed object, every cat agent, the elevator and the baking event.
 */
class ShelterWorld {

    companion object {
        /** One in-game hour compressed into this many real seconds. */
        const val SECONDS_PER_GAME_HOUR = 90f
        const val CAT_RADIUS = 0.034f
        const val BAKE_SECONDS = 90f
        const val FRIDGE_MAX_STOCK = 10

        /** How long the walk into / out of the elevator cab takes. */
        const val DOORWAY_SECONDS = 0.8f

        /** How long a cat will wait at the landing before giving up on the lift. */
        const val ELEVATOR_PATIENCE = 55f

        /** Share of the entrance animation spent lining up with the doorway. */
        const val ALIGN_PORTION = 0.42f

        /** Open-door time left once a cat is standing inside the cab. */
        const val CAB_SETTLE_SECONDS = 1.5f

        /**
         * Depth the cat reaches once it is standing inside the cab.
         *
         * Exactly 0 so that `floorY(CAB_D)` lands on the shaft sill: the cat stands *on*
         * the cab floor with its paws visible instead of sinking below the opening.
         * It is also shallower than the door plane (DOOR_D), so the depth sort naturally
         * draws the sliding leaves in front of the cat as it steps in.
         */
        const val CAB_D = 0f
    }

    val floors: Map<Int, FloorState> = Floors.ALL.associate { it.index to FloorState(it) }
    val cats = ArrayList<CatAgent>(8)
    val elevator = Elevator(Floors.COUNT)

    var unlockedFloors: Set<Int> = Floors.ALL.map { it.index }.toSet()
        set(v) { field = v; elevator.unlockedFloors = v }

    var gameSeconds = 0f
    private var uidCounter = 0
    private val rng = Random(20260731)

    /** Set by the UI when the player buys food / spends coins. */
    var onSpendCoins: ((Int) -> Boolean)? = null
    var onCatEvent: ((CatAgent, String) -> Unit)? = null

    // ── cooking event ──────────────────────────────────────────────────────
    var cookPhase = CookPhase.IDLE
        private set
    var chefId: String? = null
    var ovenUid: String? = null
    var bakeTimer = 0f
    var lastBakeGameTime = -99999f

    fun nextUid(prefix: String) = "${prefix}_${uidCounter++}"

    // ═══════════════════════════════════════════════════════════════════════
    //  PLACEMENT
    // ═══════════════════════════════════════════════════════════════════════

    fun floorState(f: Int): FloorState = floors[f] ?: floors.values.first()

    fun place(floor: Int, defId: String, x: Float, d: Float, h: Float = -1f): PlacedObject {
        val def = Catalog[defId]
        val realD = when (def.zone) {
            PlacementZone.FLOOR_BACK -> d.coerceIn(0.02f, 0.17f)
            PlacementZone.FLOOR_FREE -> d.coerceIn(0.24f, 0.92f)
            PlacementZone.WALL, PlacementZone.CEILING -> 0.075f
            PlacementZone.SURFACE -> d
        }
        val realH = if (h >= 0f) h else def.defaultH
        val o = PlacedObject(nextUid(defId), defId, floor, x.coerceIn(0.05f, 0.95f), realD,
            if (def.zone == PlacementZone.WALL || def.zone == PlacementZone.CEILING) realH else 0f)
        when (defId) {
            "fridge" -> o.stock = 6
            "bowl_food" -> { o.fill = 0.85f; o.content = BowlContent.DRY_FOOD }
            "feeder_auto" -> { o.fill = 1f; o.content = BowlContent.DRY_FOOD }
            "fountain_water" -> { o.fill = 1f; o.content = BowlContent.WATER }
            "stove" -> o.bakeProgress = -1f
        }
        floorState(floor).objects.add(o)
        floorState(floor).navDirty = true
        return o
    }

    fun placeOnSurface(host: PlacedObject, defId: String, offset: Float = 0f): Trinket? {
        if (!host.def.climbable) return null
        val sr = host.surfaceRect
        val t = Trinket(nextUid(defId), defId, sr.cx + offset, sr.cd, topH(host), host.uid)
        host.surfaceItems.add(t)
        return t
    }

    fun remove(o: PlacedObject) {
        floorState(o.floor).objects.remove(o)
        floorState(o.floor).navDirty = true
    }

    fun findObject(uid: String?): PlacedObject? {
        if (uid == null) return null
        floors.values.forEach { fs -> fs.objects.firstOrNull { it.uid == uid }?.let { return it } }
        return null
    }

    /**
     * Height of an object's walkable surface in room-height units.
     *
     * Sprites are authored as fractions of the room *width*, so converting to height
     * units is what makes a cat land precisely on a tabletop instead of hovering
     * above or sinking through it. Wall shelves add their hung height on top.
     */
    fun topH(o: PlacedObject): Float {
        val def = o.def
        val spriteH = def.widthFrac * def.aspect / Persp.HEIGHT_UNIT_K
        val local = spriteH * def.surfaceFrac
        return if (def.zone == PlacementZone.WALL || def.zone == PlacementZone.CEILING) {
            o.h + local
        } else local
    }

    /** True if a new object at (x,d) would overlap something already there. */
    fun canPlace(floor: Int, def: ObjectDef, x: Float, d: Float, ignore: PlacedObject? = null): Boolean {
        if (x < 0.05f || x > 0.95f) return false
        // never block the elevator door
        if (def.isFloor && abs(x - Elevator.SHAFT_X) < (def.widthFrac * 0.5f + 0.07f)) return false
        if (def.footprint.w <= 0f) return true
        val rect = RoomRect.around(x, d, def.footprint)
        val fs = floorState(floor)
        return fs.objects.none { other ->
            other !== ignore && other.def.footprint.w > 0f && other.footRect.intersects(rect)
        }
    }

    private fun rebuildNav(fs: FloorState) {
        fs.nav.clear()
        fs.objects.forEach { o ->
            if (o.def.solid && o.def.footprint.w > 0f) {
                fs.nav.block(o.footRect, CAT_RADIUS)
            }
        }
        // the elevator shaft itself is not walkable floor
        fs.nav.block(RoomRect(Elevator.SHAFT_X - 0.075f, 0.0f, 1.0f, 0.30f), 0f)
        fs.navDirty = false
    }

    fun invalidateNav(floor: Int) { floorState(floor).navDirty = true }

    // ═══════════════════════════════════════════════════════════════════════
    //  MAIN TICK
    // ═══════════════════════════════════════════════════════════════════════

    fun tick(dtRaw: Float) {
        val dt = dtRaw.coerceIn(0f, 0.1f)
        gameSeconds += dt

        elevator.unlockedFloors = unlockedFloors
        elevator.tick(dt)

        floors.values.forEach { fs ->
            if (fs.navDirty) rebuildNav(fs)
            fs.objects.forEach { it.tick(dt) }
            fs.loose.forEach { it.step(dt) }
        }

        tickOvens(dt)
        tickCooking(dt)

        cats.forEach { cat ->
            decayNeeds(cat, dt)
            tickCat(cat, dt)
            cat.speechTimer -= dt
            if (cat.speechTimer <= 0f) cat.speech = null
            cat.emoteTimer -= dt
            if (cat.emoteTimer <= 0f) cat.emote = null
            cat.updatePose(dt)
        }
    }

    private fun decayNeeds(cat: CatAgent, dt: Float) {
        val k = dt / SECONDS_PER_GAME_HOUR
        Need.entries.forEach { n ->
            // sleeping suppresses hunger/energy drain and restores energy separately
            val mult = if (cat.phase == CatPhase.PERFORM && cat.targetAction == ActionKind.SLEEP) {
                when (n) { Need.ENERGY -> 0f; Need.HUNGER, Need.THIRST -> 0.45f; else -> 0.5f }
            } else 1f
            cat.needs[n.ordinal] = (cat.needs[n.ordinal] - n.decayPerHour * k * mult).coerceIn(0f, 100f)
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  CAT FSM
    // ═══════════════════════════════════════════════════════════════════════

    private fun tickCat(cat: CatAgent, dt: Float) {
        when (cat.phase) {

            CatPhase.IDLE -> {
                cat.thinkTimer -= dt
                if (cat.thinkTimer <= 0f) {
                    cat.thinkTimer = 1.2f + rng.nextFloat() * 0.9f
                    if (cat.script.isNotEmpty()) runScript(cat) else decide(cat)
                }
            }

            CatPhase.TRAVEL, CatPhase.APPROACH -> {
                val done = cat.followPath(dt)
                cat.stuckTimer += dt
                if (done) onPathComplete(cat)
                else if (cat.stuckTimer > 22f) { abort(cat) }
            }

            CatPhase.WAIT_ELEVATOR -> {
                cat.waitElevatorTimer += dt
                elevator.call(cat.floor)
                if (elevator.boardableAt(cat.floor)) {
                    // start actually walking in rather than teleporting into the cab
                    cat.phase = CatPhase.ENTER_ELEVATOR
                    cat.doorwayT = 0f
                    cat.facing = 1f
                    cat.showEmote("🛗", 1.4f)
                } else if (cat.waitElevatorTimer > ELEVATOR_PATIENCE) {
                    // anti-softlock only — with six floors a full round trip can take ~30 s,
                    // so this must stay comfortably above the worst-case service time
                    cat.say(LanguageManager.get("say.give_up_lift", "Ладно, пойду пешком... 😾"), 2.4f)
                    abort(cat)
                }
            }

            CatPhase.ENTER_ELEVATOR -> {
                elevator.extendHold()          // hold the doors while the cat steps in
                cat.doorwayT += dt / DOORWAY_SECONDS
                val p = cat.doorwayT.coerceIn(0f, 1f)
                // Two beats so it reads as a deliberate entrance rather than a diagonal slide:
                //   1) sidestep along the landing until lined up with the doorway
                //   2) walk straight in, away from the camera, into the cab
                val align = smoothstep((p / ALIGN_PORTION).coerceIn(0f, 1f))
                val step = smoothstep(((p - ALIGN_PORTION) / (1f - ALIGN_PORTION)).coerceIn(0f, 1f))
                cat.x = lerp(Elevator.WAIT_X, Elevator.SHAFT_X, align)
                cat.d = lerp(Elevator.WAIT_D, CAB_D, step)
                cat.facing = 1f            // moving right along the landing, then inwards
                cat.walkPhase += dt * 9f
                if (cat.doorwayT >= 1f) boardElevator(cat)
            }

            CatPhase.RIDING -> {
                if (elevator.boardableAt(cat.targetFloor)) {
                    beginDisembark(cat)
                } else {
                    elevator.call(cat.targetFloor)
                }
            }

            CatPhase.EXIT_ELEVATOR -> {
                elevator.extendHold()
                cat.doorwayT += dt / DOORWAY_SECONDS
                val t = smoothstep(cat.doorwayT.coerceIn(0f, 1f))
                cat.x = lerp(Elevator.SHAFT_X, Elevator.EXIT_X, t)
                cat.d = lerp(CAB_D, Elevator.EXIT_D, t)
                cat.facing = -1f
                cat.walkPhase += dt * 9f
                if (cat.doorwayT >= 1f) finishDisembark(cat)
            }

            CatPhase.CROUCH -> {
                cat.phaseTimer -= dt
                if (cat.phaseTimer <= 0f) {
                    cat.phase = CatPhase.AIRBORNE
                    cat.jumpT = 0f
                }
            }

            CatPhase.AIRBORNE -> {
                if (cat.stepJump(dt)) {
                    cat.h = cat.jh1
                    cat.x = cat.jx1
                    cat.d = cat.jd1
                    if (cat.jumpGoingUp) {
                        cat.onSurfaceUid = cat.targetUid
                        beginPerform(cat)
                    } else {
                        cat.onSurfaceUid = null
                        cat.phase = CatPhase.IDLE
                        cat.thinkTimer = 0.25f
                    }
                }
            }

            CatPhase.PERFORM -> {
                cat.actionElapsed += dt
                performTick(cat, dt)
                if (cat.actionElapsed >= cat.actionDuration) finishAction(cat)
            }
        }
    }

    private fun abort(cat: CatAgent) {
        releaseReservation(cat)
        cat.clearPath()
        cat.travelGoal = TravelGoal.NONE
        cat.targetUid = null
        cat.socialPartnerId = null
        cat.stuckTimer = 0f
        cat.waitElevatorTimer = 0f
        cat.phase = if (cat.h > 0.01f) CatPhase.IDLE else CatPhase.IDLE
        cat.thinkTimer = 0.6f
        if (cat.onSurfaceUid != null) jumpDown(cat)
    }

    private fun releaseReservation(cat: CatAgent) {
        findObject(cat.targetUid)?.let { if (it.reservedBy == cat.id) it.reservedBy = null }
    }

    // ── decision making ────────────────────────────────────────────────────

    private class Option(
        val score: Float,
        val obj: PlacedObject?,
        val aff: Affordance?,
        val partner: CatAgent? = null,
    )

    private fun decide(cat: CatAgent) {
        // if the cat is perched somewhere, most options require getting down first
        val options = ArrayList<Option>(32)

        for (f in unlockedFloors) {
            val fs = floors[f] ?: continue
            val sameFloor = f == cat.floor
            for (o in fs.objects) {
                if (o.reservedBy != null && o.reservedBy != cat.id) continue
                for (aff in advertisedAffordances(o)) {
                    val s = score(cat, o, aff, sameFloor)
                    if (s > 0f) options.add(Option(s, o, aff))
                }
            }
            // windows: two per floor, drawn by the house but real destinations
            if (fs.def.hasWindows && sameFloor) {
                val winAff = Catalog.WINDOW.affordances.first()
                listOf(0.10f, 0.90f).forEach { wx ->
                    val virt = PlacedObject("win_${f}_${(wx * 100).toInt()}", "window", f, wx, 0.075f, 0.55f)
                    options.add(Option(score(cat, virt, winAff, true) * 0.85f, virt, winAff))
                }
            }
        }

        // social: another cat on the same floor
        cats.forEach { other ->
            val busyWithLift = other.phase == CatPhase.RIDING ||
                    other.phase == CatPhase.ENTER_ELEVATOR || other.phase == CatPhase.EXIT_ELEVATOR
            if (other.id != cat.id && other.floor == cat.floor && other.onSurfaceUid == null &&
                !busyWithLift
            ) {
                val w = needWeight(cat.need(Need.SOCIAL))
                val mult = cat.persona.multiplier(ActionKind.SOCIALIZE)
                val travel = dist(cat.x, cat.d, other.x, other.d) * 0.55f
                val s = (w * 30f * mult) / (1f + travel)
                options.add(Option(s, null, null, other))
            }
        }

        // self-grooming is always available
        run {
            val w = needWeight(cat.need(Need.HYGIENE))
            options.add(Option(w * 25f * cat.persona.multiplier(ActionKind.GROOM), null, null, null))
        }

        val best = options.filter { it.score > 0f }.maxByOrNull { it.score * (0.92f + rng.nextFloat() * 0.16f) }

        if (best == null || best.score < 0.6f) { startWander(cat); return }

        when {
            best.partner != null -> startSocial(cat, best.partner)
            best.obj != null && best.aff != null -> startInteraction(cat, best.obj, best.aff)
            else -> startGroom(cat)
        }
    }

    /** Affordances an object currently offers, taking its state into account. */
    private fun advertisedAffordances(o: PlacedObject): List<Affordance> {
        val base = o.def.affordances
        return when {
            o.defId == "stove" && o.treatsLeft > 0 -> listOf(
                Affordance(ActionKind.EAT_TREAT,
                    mapOf(Need.HUNGER to 45f, Need.FUN to 35f, Need.SOCIAL to 10f),
                    6f, exclusive = true, baseAppeal = 6f)
            )
            o.isBowl() -> {
                if (o.tipped) emptyList()
                else if (o.fill > 0.05f) base.filter { it.action != ActionKind.PAW_FLIP }
                else base.filter { it.action == ActionKind.PAW_FLIP }
            }
            o.defId == "litter_hooded" || o.defId == "litter_open" ->
                if (o.dirty >= 3) emptyList() else base
            o.def.climbable && o.surfaceItems.isNotEmpty() -> base
            else -> base.filter { it.action != ActionKind.KNOCK_OFF }
        }
    }

    /** Convex weighting: a need at 10 matters far more than four needs at 60. */
    private fun needWeight(value: Float): Float {
        val deficit = ((100f - value) / 100f).coerceIn(0f, 1f)
        return deficit * deficit
    }

    private fun score(cat: CatAgent, o: PlacedObject, aff: Affordance, sameFloor: Boolean): Float {
        if (aff.action == ActionKind.KNOCK_OFF && o.surfaceItems.none { !it.falling }) return 0f
        if (aff.action == ActionKind.EAT_BOWL && (o.fill <= 0.05f || o.isDrinkBowl())) return 0f
        if (aff.action == ActionKind.DRINK && !o.isDrinkBowl() && o.fill <= 0.05f) return 0f

        var sum = 0f
        aff.gains.forEach { (need, gain) ->
            if (gain > 0f) sum += needWeight(cat.need(need)) * gain
            else sum += gain * 0.12f      // penalise actions that cost a need
        }
        if (sum <= 0f) return 0f

        val mult = cat.persona.multiplier(aff.action) * aff.baseAppeal
        val travel = if (sameFloor) dist(cat.x, cat.d, o.x, o.d) * 0.55f else 1.6f
        val surfacePenalty = if (aff.onSurface) 0.12f else 0f
        return (sum * mult) / (1f + travel + surfacePenalty)
    }

    // ── starting actions ───────────────────────────────────────────────────

    private fun startInteraction(cat: CatAgent, o: PlacedObject, aff: Affordance) {
        cat.targetUid = o.uid
        cat.targetAction = aff.action
        cat.targetFloor = o.floor
        cat.pendingGains = aff.gains
        cat.actionDuration = aff.durationSec
        cat.actionElapsed = 0f
        cat.socialPartnerId = null
        cat.waitElevatorTimer = 0f
        if (aff.exclusive && !o.uid.startsWith("win_")) o.reservedBy = cat.id

        // registered so we can look the virtual window object up again later
        if (o.uid.startsWith("win_")) virtualObjects[o.uid] = o

        announce(cat, aff.action)

        if (cat.onSurfaceUid != null && cat.onSurfaceUid != o.uid) { jumpDown(cat, thenRetarget = true); return }

        if (cat.floor != o.floor) { travelToElevator(cat); return }

        if (aff.onSurface) travelToJumpSpot(cat, o) else travelToInteractSpot(cat, o)
    }

    private val virtualObjects = HashMap<String, PlacedObject>()

    private fun startSocial(cat: CatAgent, other: CatAgent) {
        cat.targetUid = null
        cat.socialPartnerId = other.id
        cat.targetAction = ActionKind.SOCIALIZE
        cat.targetFloor = cat.floor
        cat.pendingGains = mapOf(Need.SOCIAL to 30f, Need.ATTENTION to 8f)
        cat.actionDuration = 8f
        cat.actionElapsed = 0f
        if (cat.onSurfaceUid != null) { jumpDown(cat, thenRetarget = true); return }
        val tx = (other.x + (if (cat.x < other.x) -0.055f else 0.055f)).coerceIn(0.06f, 0.94f)
        pathTo(cat, tx, other.d, TravelGoal.INTERACT)
        cat.say(LanguageManager.get("say.hello", "Привет! 🐾"), 2.2f)
    }

    private fun startGroom(cat: CatAgent) {
        cat.targetUid = null
        cat.socialPartnerId = null
        cat.targetAction = ActionKind.GROOM
        cat.pendingGains = mapOf(Need.HYGIENE to 26f)
        cat.actionDuration = 6.5f
        cat.actionElapsed = 0f
        cat.phase = CatPhase.PERFORM
    }

    private fun startWander(cat: CatAgent) {
        if (cat.onSurfaceUid != null) { jumpDown(cat); return }
        cat.targetUid = null
        cat.targetAction = ActionKind.WANDER
        val tx = 0.12f + rng.nextFloat() * 0.66f
        val td = 0.26f + rng.nextFloat() * 0.62f
        pathTo(cat, tx, td, TravelGoal.WANDER)
    }

    private fun announce(cat: CatAgent, a: ActionKind) {
        val text = when (a) {
            ActionKind.EAT_BOWL -> LanguageManager.get("say.eat", "Наконец-то покушать! 🥣")
            ActionKind.DRINK -> LanguageManager.get("say.drink", "Хочу водички 💧")
            ActionKind.SLEEP -> LanguageManager.get("say.sleep", "Пора на боковую... 😴")
            ActionKind.USE_LITTER -> LanguageManager.get("say.litter", "Мне нужно в туалет 🚽")
            ActionKind.PLAY_TOY -> LanguageManager.get("say.play", "Игрушка! Моя! 🧶")
            ActionKind.SCRATCH -> LanguageManager.get("say.scratch", "Поточу когти 🐾")
            ActionKind.KNOCK_OFF -> LanguageManager.get("say.knock_off", "Что будет, если столкнуть... 😼")
            ActionKind.WATCH_WINDOW -> LanguageManager.get("say.window", "Птички за окном! 🪟")
            ActionKind.EAT_TREAT -> LanguageManager.get("say.treat_smell", "Пахнет вкусняшками! 🍪")
            ActionKind.PAW_FLIP -> LanguageManager.get("say.bowl_empty", "Миска пустая! 😾")
            ActionKind.SIT -> LanguageManager.get("say.sit", "Посижу тут 😌")
            else -> return
        }
        if (rng.nextFloat() < 0.75f) cat.say(text, 3f)
    }

    // ── travel helpers ─────────────────────────────────────────────────────

    private fun pathTo(cat: CatAgent, tx: Float, td: Float, goal: TravelGoal) {
        val fs = floorState(cat.floor)
        if (fs.navDirty) rebuildNav(fs)
        val p = fs.nav.findPath(cat.x, cat.d, tx, td)
        cat.travelGoal = goal
        cat.stuckTimer = 0f
        if (p == null || p.isEmpty()) {
            // no route — walk straight there anyway, then give up if truly stuck
            cat.assignPath(listOf(tx to td))
        } else {
            cat.assignPath(p)
        }
        cat.phase = if (goal == TravelGoal.INTERACT) CatPhase.APPROACH else CatPhase.TRAVEL
    }

    private fun travelToElevator(cat: CatAgent) {
        elevator.call(cat.floor)
        cat.waitElevatorTimer = 0f
        pathTo(cat, Elevator.WAIT_X, Elevator.WAIT_D, TravelGoal.ELEVATOR)
    }

    /** Point on the floor next to a climbable object from which the cat launches. */
    private fun launchSpot(o: PlacedObject): Pair<Float, Float> {
        val fpW = max(o.def.footprint.w, o.def.widthFrac)
        val side = if (o.x > 0.5f) -1f else 1f
        val lx = (o.x + side * (fpW * 0.5f + 0.045f)).coerceIn(0.07f, 0.93f)
        val ld = when (o.def.zone) {
            PlacementZone.WALL -> 0.27f
            PlacementZone.FLOOR_BACK -> (o.d + o.def.footprint.depth * 0.5f + 0.10f).coerceIn(0.22f, 0.9f)
            else -> (o.d + o.def.footprint.depth * 0.5f + 0.055f).coerceIn(0.22f, 0.94f)
        }
        return lx to ld
    }

    private fun travelToJumpSpot(cat: CatAgent, o: PlacedObject) {
        val (lx, ld) = launchSpot(o)
        pathTo(cat, lx, ld, TravelGoal.JUMP_TARGET)
    }

    private fun interactSpot(o: PlacedObject): Pair<Float, Float> {
        return when (o.def.zone) {
            PlacementZone.WALL, PlacementZone.CEILING -> o.x.coerceIn(0.07f, 0.93f) to 0.26f
            PlacementZone.FLOOR_BACK -> o.x to (o.d + o.def.footprint.depth * 0.5f + 0.115f).coerceIn(0.20f, 0.9f)
            else -> {
                val fd = max(o.def.footprint.depth, 0.04f)
                o.x to (o.d + fd * 0.5f + 0.045f).coerceIn(0.22f, 0.95f)
            }
        }
    }

    private fun travelToInteractSpot(cat: CatAgent, o: PlacedObject) {
        val (tx, td) = interactSpot(o)
        pathTo(cat, tx, td, TravelGoal.INTERACT)
    }

    private fun onPathComplete(cat: CatAgent) {
        cat.stuckTimer = 0f
        when (cat.travelGoal) {
            TravelGoal.WANDER -> {
                cat.phase = CatPhase.IDLE
                cat.thinkTimer = 0.4f + rng.nextFloat() * 1.6f
            }
            TravelGoal.ELEVATOR -> {
                cat.phase = CatPhase.WAIT_ELEVATOR
                cat.facing = 1f
                elevator.call(cat.floor)
            }
            TravelGoal.JUMP_TARGET -> {
                val o = resolveTarget(cat)
                if (o == null) { abort(cat); return }
                val sr = o.surfaceRect
                // wall shelves keep their own shallow depth so the cat lands on the board;
                // floor furniture is clamped into the walkable band
                val landD = if (o.def.zone == PlacementZone.WALL) sr.cd
                else sr.cd.coerceIn(0.20f, 0.92f)
                cat.beginJump(sr.cx, landD, topH(o), up = true)
            }
            TravelGoal.INTERACT -> beginPerform(cat)
            TravelGoal.SCRIPT -> { cat.phase = CatPhase.IDLE; cat.thinkTimer = 0f }
            TravelGoal.NONE -> { cat.phase = CatPhase.IDLE; cat.thinkTimer = 0.4f }
        }
        cat.travelGoal = TravelGoal.NONE
    }

    private fun resolveTarget(cat: CatAgent): PlacedObject? =
        findObject(cat.targetUid) ?: virtualObjects[cat.targetUid]

    private fun boardElevator(cat: CatAgent) {
        elevator.riders.add(cat.id)
        cat.phase = CatPhase.RIDING
        cat.waitElevatorTimer = 0f
        cat.doorwayT = 0f
        cat.x = Elevator.SHAFT_X
        cat.d = CAB_D
        cat.facing = -1f                       // turns round to face out of the cab
        // give the player a beat to see the cat standing inside before the doors shut
        elevator.setRemainingHold(CAB_SETTLE_SECONDS)
        elevator.call(cat.targetFloor)
    }

    /** Arrived: put the cat back on the floor inside the cab and walk it out. */
    private fun beginDisembark(cat: CatAgent) {
        elevator.extendHold()
        elevator.riders.remove(cat.id)
        cat.floor = cat.targetFloor
        cat.x = Elevator.SHAFT_X
        cat.d = CAB_D
        cat.h = 0f
        cat.facing = -1f
        cat.doorwayT = 0f
        cat.phase = CatPhase.EXIT_ELEVATOR
    }

    private fun finishDisembark(cat: CatAgent) {
        cat.x = Elevator.EXIT_X
        cat.d = Elevator.EXIT_D
        cat.h = 0f
        cat.facing = -1f
        // a scripted chef re-enters its script now that it is on the right floor
        if (cat.script.isNotEmpty()) {
            cat.phase = CatPhase.IDLE
            cat.thinkTimer = 0.2f
            return
        }
        val o = resolveTarget(cat)
        if (o == null) {
            cat.phase = CatPhase.IDLE
            cat.thinkTimer = 0.3f
            return
        }
        val onSurface = o.def.climbable && (cat.targetAction == ActionKind.SIT ||
                cat.targetAction == ActionKind.SLEEP || cat.targetAction == ActionKind.KNOCK_OFF)
        if (onSurface) travelToJumpSpot(cat, o) else travelToInteractSpot(cat, o)
    }

    private fun jumpDown(cat: CatAgent, thenRetarget: Boolean = false) {
        val host = findObject(cat.onSurfaceUid)
        val landD = ((host?.d ?: cat.d) + 0.14f).coerceIn(0.24f, 0.94f)
        val landX = (cat.x + (if (cat.x > 0.5f) -0.05f else 0.05f)).coerceIn(0.07f, 0.93f)
        cat.beginJump(landX, landD, 0f, up = false)
        if (thenRetarget) cat.travelGoal = TravelGoal.NONE
    }

    private fun beginPerform(cat: CatAgent) {
        cat.phase = CatPhase.PERFORM
        cat.actionElapsed = 0f
        val o = resolveTarget(cat)
        if (o != null) {
            if (abs(o.x - cat.x) > 0.005f) cat.facing = if (o.x > cat.x) 1f else -1f
            when (cat.targetAction) {
                ActionKind.EAT_TREAT, ActionKind.OPEN_FRIDGE -> o.doorTarget = 1f
                ActionKind.SLEEP, ActionKind.SIT -> o.occupantId = cat.id
                else -> {}
            }
        }
        val partner = cats.firstOrNull { it.id == cat.socialPartnerId }
        if (partner != null) cat.facing = if (partner.x > cat.x) 1f else -1f
    }

    private fun performTick(cat: CatAgent, dt: Float) {
        val o = resolveTarget(cat) ?: return
        val progress = if (cat.actionDuration > 0f) cat.actionElapsed / cat.actionDuration else 1f
        when (cat.targetAction) {
            ActionKind.EAT_BOWL -> {
                o.fill = (o.fill - dt / cat.actionDuration * 0.34f).coerceAtLeast(0f)
            }
            ActionKind.DRINK -> {
                if (o.defId != "fountain_water") o.fill = (o.fill - dt / cat.actionDuration * 0.25f).coerceAtLeast(0f)
            }
            ActionKind.KNOCK_OFF -> {
                if (progress > 0.62f) {
                    val item = o.surfaceItems.firstOrNull { !it.falling }
                    if (item != null) {
                        item.launch(cat.facing)
                        o.surfaceItems.remove(item)
                        floorState(o.floor).loose.add(item)
                        o.wobble = 1f
                        cat.showEmote("😼", 1.6f)
                        onCatEvent?.invoke(cat, "knock_off")
                    }
                }
            }
            ActionKind.PAW_FLIP -> {
                if (progress > 0.55f && !o.tipped) {
                    o.tipped = true
                    o.wobble = 1f
                    cat.say(LanguageManager.get("say.nothing_here", "Тут пусто! 😾"), 2.6f)
                }
            }
            else -> {}
        }
    }

    private fun finishAction(cat: CatAgent) {
        val o = resolveTarget(cat)

        // scripted steps (the baking event) bypass the normal reward / cleanup path
        if (scriptResumeAfterPerform || pendingCarryDrop == cat.id) {
            if (pendingCarryDrop == cat.id) { cat.carrying = null; pendingCarryDrop = null }
            scriptResumeAfterPerform = false
            cat.actionElapsed = 0f
            cat.phase = CatPhase.IDLE
            cat.thinkTimer = 0.12f
            return
        }

        cat.pendingGains.forEach { (need, gain) -> cat.addNeed(need, gain) }

        when (cat.targetAction) {
            ActionKind.USE_LITTER -> o?.let { it.dirty = (it.dirty + 1).coerceAtMost(3) }
            ActionKind.EAT_TREAT -> {
                o?.let {
                    it.treatsLeft = (it.treatsLeft - 1).coerceAtLeast(0)
                    it.doorTarget = 0f
                    if (it.treatsLeft == 0) { it.bakeProgress = -1f; cookPhase = CookPhase.IDLE }
                }
                cat.showEmote("💖", 2.4f)
                cat.say(LanguageManager.get("say.yummy", "Мур-р, вкуснятина! 😻"), 3f)
                onCatEvent?.invoke(cat, "treat")
            }
            ActionKind.OPEN_FRIDGE -> o?.doorTarget = 0f
            ActionKind.SLEEP -> { o?.occupantId = null; cat.showEmote("✨", 1.8f) }
            ActionKind.SIT -> o?.occupantId = null
            ActionKind.SOCIALIZE -> {
                cats.firstOrNull { it.id == cat.socialPartnerId }?.let { partner ->
                    partner.addNeed(Need.SOCIAL, 24f)
                    partner.showEmote("💕", 2f)
                }
                cat.showEmote("💕", 2f)
            }
            ActionKind.PLAY_TOY -> { o?.wobble = 1f; cat.showEmote("🎵", 2f) }
            else -> {}
        }

        if (o != null && o.reservedBy == cat.id) o.reservedBy = null
        cat.targetUid = null
        cat.socialPartnerId = null
        cat.pendingGains = emptyMap()
        cat.actionElapsed = 0f

        if (cat.onSurfaceUid != null && rng.nextFloat() < 0.7f) {
            jumpDown(cat)
        } else {
            cat.phase = CatPhase.IDLE
            cat.thinkTimer = 0.35f + rng.nextFloat() * 0.9f
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  PLAYER ACTIONS
    // ═══════════════════════════════════════════════════════════════════════

    fun fillBowl(o: PlacedObject, content: BowlContent): Boolean {
        if (!o.isBowl()) return false
        if (!content.isDrink) {
            val fridge = allObjects().firstOrNull { it.defId == "fridge" && it.stock > 0 }
                ?: return false
            fridge.stock--
        }
        o.fill = 1f
        o.content = content
        o.tipped = false
        o.wobble = 1f
        return true
    }

    fun buyFood(portions: Int, cost: Int): Boolean {
        val fridge = allObjects().firstOrNull { it.defId == "fridge" } ?: return false
        if (fridge.stock >= FRIDGE_MAX_STOCK) return false
        if (onSpendCoins?.invoke(cost) != true) return false
        fridge.stock = (fridge.stock + portions).coerceAtMost(FRIDGE_MAX_STOCK)
        fridge.doorTarget = 1f
        return true
    }

    fun cleanLitter(o: PlacedObject) { o.dirty = 0 }

    fun petCat(cat: CatAgent) {
        cat.addNeed(Need.ATTENTION, 30f)
        cat.addNeed(Need.SOCIAL, 12f)
        cat.showEmote("💗", 2.2f)
        cat.say(LanguageManager.get("say.purr", "Мур-мур-мур ❤️"), 2.6f)
    }

    fun pickUpLoose(fs: FloorState, t: Trinket) {
        fs.loose.remove(t)
        val host = fs.objects.firstOrNull { it.def.climbable && it.surfaceItems.size < 3 }
        if (host != null) {
            t.hostUid = host.uid
            val sr = host.surfaceRect
            t.x = sr.cx + (host.surfaceItems.size - 1) * sr.w * 0.28f
            t.d = sr.cd
            t.h = topH(host)
            t.falling = false; t.spin = 0f
            host.surfaceItems.add(t)
        }
    }

    fun allObjects(): List<PlacedObject> = floors.values.flatMap { it.objects }

    // ═══════════════════════════════════════════════════════════════════════
    //  OVEN & THE BAKING EVENT
    // ═══════════════════════════════════════════════════════════════════════

    private fun tickOvens(dt: Float) {
        allObjects().filter { it.defId == "stove" }.forEach { oven ->
            // NB: the guard must be a half-open range up to 1f. An earlier `0f..0.999f`
            // left a dead zone: progress could settle on e.g. 0.9994 and never tick again,
            // so the oven sat at "100%" forever and the treats were never served.
            if (oven.bakeProgress >= 0f && oven.bakeProgress < 1f) {
                oven.bakeProgress = (oven.bakeProgress + dt / BAKE_SECONDS).coerceAtMost(1f)
                if (oven.bakeProgress >= 1f && oven.treatsLeft == 0) {
                    oven.treatsLeft = max(1, cats.size)
                    oven.doorTarget = 0f
                    cookPhase = CookPhase.READY
                    cats.forEach {
                        it.say(LanguageManager.get("say.treat_smell", "Пахнет вкусняшками! 🍪"), 3.4f)
                        it.showEmote("🍪", 2.4f)
                    }
                }
            }
        }
    }

    val canBake: Boolean
        get() = cookPhase == CookPhase.IDLE &&
                allObjects().any { it.defId == "stove" } &&
                allObjects().any { it.defId == "fridge" && it.stock > 0 } &&
                cats.isNotEmpty()

    /** Seconds of world time until the player may bake again. */
    val bakeCooldownLeft: Float
        get() = (BAKE_COOLDOWN - (gameSeconds - lastBakeGameTime)).coerceAtLeast(0f)

    /** Player pressed "Испечь вкусняшки". */
    fun startBaking(): Boolean {
        if (!canBake || bakeCooldownLeft > 0f) return false
        val oven = allObjects().firstOrNull { it.defId == "stove" } ?: return false
        val fridge = allObjects().firstOrNull { it.defId == "fridge" && it.stock > 0 } ?: return false
        val chef = cats.filter { it.phase != CatPhase.RIDING }
            .maxByOrNull { it.need(Need.ENERGY) } ?: return false

        chefId = chef.id
        ovenUid = oven.uid
        cookPhase = CookPhase.RUNNING
        lastBakeGameTime = gameSeconds

        // interrupt whatever the chef was doing and hand it a scripted sequence
        releaseReservation(chef)
        chef.script.clear()
        chef.script.addAll(
            listOf(
                ScriptStep(StepKind.SAY, say = LanguageManager.get("say.chef", "Сегодня я шеф-повар! 👨‍🍳")),
                ScriptStep(StepKind.GOTO_OBJECT, objUid = fridge.uid, floor = fridge.floor),
                ScriptStep(StepKind.OPEN_DOOR, objUid = fridge.uid, duration = 0.9f),
                ScriptStep(StepKind.TAKE_FOOD, objUid = fridge.uid, duration = 1.4f, say = LanguageManager.get("say.take_dough", "Беру тесто 🧈")),
                ScriptStep(StepKind.CLOSE_DOOR, objUid = fridge.uid, duration = 0.7f),
                ScriptStep(StepKind.GOTO_OBJECT, objUid = oven.uid, floor = oven.floor),
                ScriptStep(StepKind.OPEN_DOOR, objUid = oven.uid, duration = 0.9f),
                ScriptStep(StepKind.PUT_FOOD, objUid = oven.uid, duration = 1.6f, say = LanguageManager.get("say.into_oven", "Ставлю печься! 🍪")),
                ScriptStep(StepKind.CLOSE_DOOR, objUid = oven.uid, duration = 0.7f),
                ScriptStep(StepKind.START_BAKE, objUid = oven.uid),
            )
        )
        chef.phase = CatPhase.IDLE
        chef.thinkTimer = 0f
        chef.clearPath()
        return true
    }

    private fun tickCooking(dt: Float) {
        if (cookPhase == CookPhase.RUNNING && cats.none { it.id == chefId }) {
            // the chef vanished mid-script — reset so the player can try again
            cookPhase = CookPhase.IDLE
            chefId = null
            return
        }
        val oven = findObject(ovenUid) ?: return
        if (oven.bakeProgress >= 0f && oven.bakeProgress < 1f) cookPhase = CookPhase.BAKING
    }

    /** Runs the next scripted step for the chef cat. */
    private fun runScript(cat: CatAgent) {
        val step = cat.script.firstOrNull() ?: return
        val target = findObject(step.objUid)
        step.say?.let { cat.say(it, 3f) }

        when (step.kind) {
            StepKind.SAY -> { cat.script.removeFirst(); cat.thinkTimer = 0.7f }

            StepKind.GOTO_OBJECT -> {
                if (target == null) { cat.script.clear(); return }
                if (cat.onSurfaceUid != null) { jumpDown(cat); return }
                if (cat.floor != target.floor) {
                    cat.targetFloor = target.floor
                    cat.targetUid = target.uid
                    // arrive at the destination floor, then re-enter the script
                    travelToElevatorForScript(cat)
                } else {
                    val (tx, td) = interactSpot(target)
                    pathTo(cat, tx, td, TravelGoal.SCRIPT)
                    cat.script.removeFirst()
                }
            }

            StepKind.OPEN_DOOR -> {
                target?.doorTarget = 1f
                cat.targetUid = target?.uid
                cat.targetAction = ActionKind.OPEN_FRIDGE
                cat.pendingGains = emptyMap()
                cat.actionDuration = step.duration
                cat.actionElapsed = 0f
                cat.phase = CatPhase.PERFORM
                cat.script.removeFirst()
                scriptResumeAfterPerform = true
            }

            StepKind.CLOSE_DOOR -> {
                target?.doorTarget = 0f
                cat.script.removeFirst()
                cat.thinkTimer = step.duration
            }

            StepKind.TAKE_FOOD -> {
                target?.let { if (it.stock > 0) it.stock-- }
                cat.carrying = "dough"
                cat.targetUid = target?.uid
                cat.targetAction = ActionKind.OPEN_FRIDGE
                cat.actionDuration = step.duration
                cat.actionElapsed = 0f
                cat.phase = CatPhase.PERFORM
                cat.script.removeFirst()
                scriptResumeAfterPerform = true
            }

            StepKind.PUT_FOOD -> {
                cat.targetUid = target?.uid
                cat.targetAction = ActionKind.COOK
                cat.actionDuration = step.duration
                cat.actionElapsed = 0f
                cat.phase = CatPhase.PERFORM
                cat.script.removeFirst()
                scriptResumeAfterPerform = true
                pendingCarryDrop = cat.id
            }

            StepKind.START_BAKE -> {
                target?.let { it.bakeProgress = 0f; it.treatsLeft = 0 }
                cookPhase = CookPhase.BAKING
                cat.say(LanguageManager.get("say.almost_ready", "Скоро будет готово! ⏲️"), 3f)
                cat.script.removeFirst()
                cat.thinkTimer = 0.6f
            }

            StepKind.WAIT -> {
                cat.script.removeFirst()
                cat.thinkTimer = step.duration
            }
        }
    }

    private var scriptResumeAfterPerform = false
    private var pendingCarryDrop: String? = null

    private fun travelToElevatorForScript(cat: CatAgent) {
        elevator.call(cat.floor)
        cat.waitElevatorTimer = 0f
        pathTo(cat, Elevator.WAIT_X, Elevator.WAIT_D, TravelGoal.ELEVATOR)
    }

}

/** Real seconds between two baking events (24 in-game hours). */
const val BAKE_COOLDOWN = 24f * ShelterWorld.SECONDS_PER_GAME_HOUR
