package com.example.catsmatch_3meowquest.shelter.sim

import com.example.catsmatch_3meowquest.shelter.core.dist
import com.example.catsmatch_3meowquest.shelter.model.ActionKind
import com.example.catsmatch_3meowquest.shelter.model.CatPalette
import com.example.catsmatch_3meowquest.shelter.model.Need
import com.example.catsmatch_3meowquest.shelter.model.Persona
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.sin

/** High-level phase of the cat's behaviour FSM. */
enum class CatPhase {
    IDLE,
    TRAVEL,          // walking along a path on the current floor
    WAIT_ELEVATOR,   // standing at the elevator door waiting for the cab
    ENTER_ELEVATOR,  // walking into the open cab (still visible, sliding behind the doors)
    RIDING,          // inside the cab, invisible
    EXIT_ELEVATOR,   // stepping back out onto the landing
    APPROACH,        // final short walk to the object's interaction spot
    CROUCH,          // pre-jump
    AIRBORNE,        // jumping up or down
    PERFORM,         // playing the interaction animation
}

/** What the current walk is *for* — decides what happens when the path ends. */
enum class TravelGoal { NONE, ELEVATOR, JUMP_TARGET, INTERACT, WANDER, SCRIPT }

/** Everything the renderer needs to draw the cat this frame. */
class CatPose {
    var bodyBob = 0f
    var bodyTilt = 0f
    var squash = 1f       // <1 compressed, >1 stretched (vertical)
    var legPhase = 0f
    var legLift = 1f
    var tailPhase = 0f
    var tailCurl = 0f
    var headTilt = 0f
    var headDown = 0f
    var earTwitch = 0f
    var eyeOpen = 1f
    var curled = 0f       // 0 = standing, 1 = curled into a ball
    var sitting = 0f      // 0 = standing, 1 = sitting on haunches
    var pawReach = 0f     // front paw extended (play / knock off)
    var lookUp = 0f
}

class CatAgent(
    val id: String,
    val name: String,
    val breed: String,
    val palette: CatPalette,
    val persona: Persona,
    var floor: Int,
    var x: Float,
    var d: Float,
) {
    /** Localised name / breed; fall back to the Russian literals when a key is missing. */
    val displayName: String
        get() = com.example.catsmatch_3meowquest.data.LanguageManager.get("catname.$id", name)
    val displayBreed: String
        get() = com.example.catsmatch_3meowquest.data.LanguageManager.get("breed.$id", breed)

    // ── spatial ────────────────────────────────────────────────────────────
    var h = 0f
    var facing = 1f          // -1 left, +1 right
    var speedScale = 1f

    // ── needs ──────────────────────────────────────────────────────────────
    val needs = FloatArray(Need.entries.size) { 62f + (it * 7 % 23) }

    fun need(n: Need) = needs[n.ordinal]
    fun addNeed(n: Need, v: Float) {
        needs[n.ordinal] = (needs[n.ordinal] + v).coerceIn(0f, 100f)
    }

    val happiness: Float
        get() = needs.average().toFloat()

    // ── FSM ────────────────────────────────────────────────────────────────
    var phase = CatPhase.IDLE
    var phaseTimer = 0f
    var thinkTimer = 0f

    var targetUid: String? = null
    var targetAction: ActionKind = ActionKind.WANDER
    var targetFloor: Int = floor
    var travelGoal = TravelGoal.NONE
    var socialPartnerId: String? = null
    var waitElevatorTimer = 0f

    /** 0..1 progress of the walk into / out of the elevator cab. */
    var doorwayT = 0f
    var actionDuration = 0f
    var actionElapsed = 0f
    var pendingGains: Map<Need, Float> = emptyMap()

    /** uid of the surface the cat is currently standing on, if any. */
    var onSurfaceUid: String? = null

    /** Item visually carried in the mouth (cooking event). */
    var carrying: String? = null

    /** Scripted step queue — used by the baking event to drive the chef cat. */
    val script = ArrayDeque<ScriptStep>()

    // ── path following ─────────────────────────────────────────────────────
    var path: List<Pair<Float, Float>> = emptyList()
    var pathIdx = 0
    var stuckTimer = 0f

    // ── jump arc ───────────────────────────────────────────────────────────
    var jumpT = 0f
    var jumpDur = 0.5f
    var jx0 = 0f; var jd0 = 0f; var jh0 = 0f
    var jx1 = 0f; var jd1 = 0f; var jh1 = 0f
    var jumpApex = 0.16f
    var jumpGoingUp = true

    // ── animation clocks ───────────────────────────────────────────────────
    var animTime = 0f
    var walkPhase = 0f
    var tailClock = 0f
    var blinkTimer = 2f
    var blinkValue = 1f
    var earTwitchTimer = 4f
    var earTwitchValue = 0f
    val pose = CatPose()

    // ── presentation ───────────────────────────────────────────────────────
    var speech: String? = null
    var speechTimer = 0f
    var emote: String? = null
    var emoteTimer = 0f

    fun say(text: String, seconds: Float = 3.2f) {
        speech = text; speechTimer = seconds
    }

    fun showEmote(e: String, seconds: Float = 2.2f) {
        emote = e; emoteTimer = seconds
    }

    val isMoving: Boolean
        get() = phase == CatPhase.TRAVEL || phase == CatPhase.APPROACH

    val currentSpeed: Float
        get() = 0.155f * speedScale * (if (need(Need.ENERGY) < 25f) 0.72f else 1f)

    // ── path helpers ───────────────────────────────────────────────────────
    fun assignPath(p: List<Pair<Float, Float>>) {
        path = p; pathIdx = 0; stuckTimer = 0f
    }

    fun clearPath() {
        path = emptyList(); pathIdx = 0
    }

    /** @return true when the path has been fully consumed. */
    fun followPath(dt: Float): Boolean {
        if (pathIdx >= path.size) return true
        val (tx, td) = path[pathIdx]
        val dx = tx - x
        val dd = td - d
        val len = hypot(dx, dd * 0.7f)
        val step = currentSpeed * dt
        if (len <= step || len < 1e-4f) {
            x = tx; d = td
            pathIdx++
            return pathIdx >= path.size
        }
        val nx = dx / len
        val nd = dd / len
        x += nx * step
        d += nd * step
        if (abs(nx) > 0.12f) facing = if (nx > 0) 1f else -1f
        walkPhase += dt * (7.6f + currentSpeed * 12f)
        return false
    }

    fun distanceTo(tx: Float, td: Float) = dist(x, d, tx, td)

    fun beginJump(toX: Float, toD: Float, toH: Float, up: Boolean) {
        jx0 = x; jd0 = d; jh0 = h
        jx1 = toX; jd1 = toD; jh1 = toH
        jumpGoingUp = up
        jumpT = 0f
        val rise = abs(toH - h)
        jumpDur = (0.34f + rise * 0.85f).coerceIn(0.34f, 0.75f)
        jumpApex = 0.055f + rise * 0.42f
        if (abs(toX - x) > 0.01f) facing = if (toX > x) 1f else -1f
        phase = CatPhase.CROUCH
        phaseTimer = 0.2f
    }

    fun stepJump(dt: Float): Boolean {
        jumpT += dt / jumpDur
        val t = jumpT.coerceIn(0f, 1f)
        x = jx0 + (jx1 - jx0) * t
        d = jd0 + (jd1 - jd0) * t
        val baseH = jh0 + (jh1 - jh0) * t
        h = baseH + 4f * jumpApex * t * (1f - t)
        return jumpT >= 1f
    }

    // ── per-frame animation state ──────────────────────────────────────────
    fun updatePose(dt: Float) {
        animTime += dt
        tailClock += dt

        blinkTimer -= dt
        if (blinkTimer <= 0f) {
            blinkTimer = 2.4f + (id.hashCode() % 30) / 10f + Math.random().toFloat() * 2.5f
        }
        // quick blink in the last 0.14s of the cycle
        blinkValue = if (blinkTimer < 0.14f) (blinkTimer / 0.14f) else 1f

        earTwitchTimer -= dt
        if (earTwitchTimer <= 0f) {
            earTwitchTimer = 3.5f + Math.random().toFloat() * 5f
            earTwitchValue = 1f
        }
        earTwitchValue = (earTwitchValue - dt * 3.4f).coerceAtLeast(0f)

        val p = pose
        p.tailPhase = tailClock
        p.earTwitch = earTwitchValue
        p.eyeOpen = blinkValue
        p.pawReach = 0f
        p.lookUp = 0f
        p.headDown = 0f
        p.curled = 0f
        p.sitting = 0f
        p.bodyTilt = 0f
        p.legLift = 1f

        when (phase) {
            CatPhase.TRAVEL, CatPhase.APPROACH, CatPhase.ENTER_ELEVATOR, CatPhase.EXIT_ELEVATOR -> {
                p.legPhase = walkPhase
                p.bodyBob = 0.030f * abs(sin(walkPhase * 2f))
                p.squash = 1f + 0.02f * sin(walkPhase * 2f)
                p.bodyTilt = 0.04f * facing
                p.tailCurl = 0.25f + 0.12f * sin(tailClock * 3.1f)
                p.headTilt = 0.04f * sin(walkPhase * 0.9f)
            }
            CatPhase.CROUCH -> {
                val k = 1f - (phaseTimer / 0.2f).coerceIn(0f, 1f)
                p.squash = 1f - 0.20f * k
                p.legPhase = 0f
                p.tailCurl = -0.35f
                p.bodyBob = -0.012f * k
            }
            CatPhase.AIRBORNE -> {
                val t = jumpT.coerceIn(0f, 1f)
                p.squash = 1f + 0.20f * sin(t * Math.PI.toFloat())
                p.legPhase = 0f
                p.legLift = 1.35f
                p.tailCurl = -0.15f + 0.35f * t
                p.headTilt = if (jumpGoingUp) -0.10f else 0.10f
            }
            CatPhase.WAIT_ELEVATOR -> {
                p.legPhase = 0f
                p.squash = 1f + 0.022f * sin(animTime * 1.9f)
                p.tailCurl = 0.45f + 0.2f * sin(tailClock * 1.6f)
                p.sitting = 1f
                // periodically glance up at the floor indicator
                val g = sin(animTime * 0.55f)
                p.lookUp = if (g > 0.72f) ((g - 0.72f) / 0.28f) else 0f
            }
            CatPhase.PERFORM -> applyPerformPose(p)
            else -> {
                p.legPhase = 0f
                p.bodyBob = 0.008f * sin(animTime * 1.7f)
                p.squash = 1f + 0.025f * sin(animTime * 1.8f)
                p.tailCurl = 0.30f + 0.18f * sin(tailClock * 1.35f)
                p.headTilt = 0.03f * sin(animTime * 0.7f)
            }
        }
    }

    private fun applyPerformPose(p: CatPose) {
        val t = actionElapsed
        val prog = if (actionDuration > 0f) (t / actionDuration).coerceIn(0f, 1f) else 0f
        when (targetAction) {
            ActionKind.SLEEP -> {
                p.curled = (t / 1.1f).coerceIn(0f, 1f)
                p.squash = 1f + 0.035f * sin(t * 1.15f)
                p.eyeOpen = 0f
                p.tailCurl = 0.95f
            }
            ActionKind.SIT -> {
                p.sitting = (t / 0.6f).coerceIn(0f, 1f)
                p.squash = 1f + 0.02f * sin(t * 1.6f)
                p.tailCurl = 0.6f + 0.15f * sin(tailClock * 1.2f)
                p.eyeOpen = if (sin(t * 0.7f) > 0.6f) 0.25f else blinkValue
            }
            ActionKind.EAT_BOWL, ActionKind.EAT_TREAT -> {
                p.headDown = 0.85f + 0.15f * sin(t * 9f)
                p.bodyBob = 0.012f * sin(t * 9f)
                p.tailCurl = 0.4f + 0.25f * sin(tailClock * 2.6f)
                p.earTwitch = 0.4f * abs(sin(t * 4.5f))
            }
            ActionKind.DRINK -> {
                p.headDown = 0.92f
                p.bodyBob = 0.006f * sin(t * 12f)
                p.tailCurl = 0.5f
            }
            ActionKind.USE_LITTER -> {
                p.sitting = 1f
                p.squash = 0.94f
                p.eyeOpen = 0.35f
                p.tailCurl = 0.15f
                // digging at the start and the end
                p.pawReach = if (prog < 0.28f || prog > 0.74f) 0.6f * abs(sin(t * 11f)) else 0f
            }
            ActionKind.PLAY_TOY -> {
                val burst = sin(t * 6.2f)
                p.pawReach = (0.4f + 0.6f * abs(burst))
                p.bodyBob = 0.05f * abs(sin(t * 6.2f))
                p.squash = 1f + 0.10f * burst
                p.tailCurl = 0.1f + 0.55f * sin(tailClock * 6f)
                p.bodyTilt = 0.10f * facing * burst
            }
            ActionKind.SCRATCH -> {
                p.sitting = 0f
                p.bodyTilt = 0.16f * facing
                p.pawReach = 0.5f + 0.5f * abs(sin(t * 8.5f))
                p.squash = 1.08f
                p.tailCurl = 0.35f
            }
            ActionKind.KNOCK_OFF -> {
                p.sitting = 0.7f
                p.pawReach = smooth01(prog * 1.6f)
                p.headTilt = -0.10f
                p.tailCurl = 0.2f + 0.3f * sin(tailClock * 4f)
            }
            ActionKind.GROOM -> {
                p.sitting = 1f
                p.headDown = 0.45f + 0.2f * sin(t * 7.5f)
                p.pawReach = 0.35f + 0.25f * abs(sin(t * 7.5f))
                p.tailCurl = 0.75f
            }
            ActionKind.WATCH_WINDOW -> {
                p.sitting = 1f
                p.lookUp = 0.55f
                p.tailCurl = 0.55f + 0.2f * sin(tailClock * 1.1f)
            }
            ActionKind.SOCIALIZE -> {
                p.sitting = 0.45f
                p.headTilt = 0.10f * sin(t * 2.6f)
                p.tailCurl = 0.5f + 0.3f * sin(tailClock * 2.2f)
            }
            ActionKind.PAW_FLIP -> {
                p.pawReach = smooth01(prog * 2.2f)
                p.bodyTilt = 0.12f * facing
                p.headTilt = -0.08f
            }
            ActionKind.OPEN_FRIDGE, ActionKind.COOK -> {
                p.sitting = 0.2f
                p.pawReach = 0.55f + 0.35f * sin(t * 3.2f)
                p.squash = 1.10f
                p.lookUp = 0.25f
            }
            else -> {
                p.squash = 1f + 0.025f * sin(t * 1.8f)
                p.tailCurl = 0.35f
            }
        }
    }

    private fun smooth01(v: Float): Float {
        val c = v.coerceIn(0f, 1f); return c * c * (3f - 2f * c)
    }
}

/** One step of a scripted sequence (used by the baking event). */
data class ScriptStep(
    val kind: StepKind,
    val objUid: String? = null,
    val floor: Int = 0,
    val duration: Float = 0f,
    val say: String? = null,
)

enum class StepKind {
    GOTO_OBJECT,     // walk (through the elevator if needed) to objUid
    OPEN_DOOR,       // open the target object's door
    CLOSE_DOOR,
    TAKE_FOOD,       // pick up the carried item
    PUT_FOOD,        // drop the carried item into the target
    WAIT,
    START_BAKE,
    SAY,
}
