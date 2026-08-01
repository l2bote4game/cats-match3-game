package com.example.catsmatch_3meowquest.shelter.ui

import com.example.catsmatch_3meowquest.ui.safeTopPadding
import com.example.catsmatch_3meowquest.ui.safeBottomPadding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.withFrameNanos
import com.example.catsmatch_3meowquest.data.LanguageManager
import com.example.catsmatch_3meowquest.data.ShelterRepository
import com.example.catsmatch_3meowquest.shelter.ShelterGame
import com.example.catsmatch_3meowquest.shelter.model.*
import com.example.catsmatch_3meowquest.shelter.sim.CatAgent
import com.example.catsmatch_3meowquest.shelter.sim.CookPhase
import com.example.catsmatch_3meowquest.shelter.sim.ShelterWorld
import kotlin.math.roundToInt

private val Panel = Color(0xFF241A12)
private val PanelSoft = Color(0xFF33241A)
private val Gold = Color(0xFFF3C05E)
private val Cream = Color(0xFFFFF1DA)

@Composable
fun ShelterScreen2(
    onBack: () -> Unit,
) {
    val world = remember { ShelterGame.world }
    val camera = remember { CameraState() }
    val density = androidx.compose.ui.platform.LocalDensity.current
    val layoutHolder = remember {
        MutableHouseLayoutHolder().apply { bottomInset = with(density) { 104.dp.toPx() } }
    }
    val options = remember { RenderOptions() }

    // frameState drives the canvas redraw (draw phase only);
    // uiTick refreshes the HUD a few times a second without recomposing at 60 Hz
    val frameState = remember { mutableLongStateOf(0L) }
    var uiTick by remember { mutableIntStateOf(0) }

    val coins by ShelterRepository.coins.collectAsState()
    val stars by ShelterRepository.stars.collectAsState()

    var buildMode by remember { mutableStateOf(false) }
    var buildCategory by remember { mutableStateOf(BuildCategory.FURNITURE) }
    var selectedBuildId by remember { mutableStateOf<String?>(null) }
    var ghostPos by remember { mutableStateOf<Offset?>(null) }

    var inspectedCat by remember { mutableStateOf<CatAgent?>(null) }
    var inspectedObj by remember { mutableStateOf<PlacedObject?>(null) }
    var toast by remember { mutableStateOf<String?>(null) }
    var toastAt by remember { mutableLongStateOf(0L) }

    fun say(msg: String) { toast = msg; toastAt = System.currentTimeMillis() }

    // ── fixed-step simulation driven by the frame clock ────────────────────
    LaunchedEffect(Unit) {
        var last = 0L
        var lastUi = 0L
        var accumulator = 0f
        val step = 1f / 20f          // fixed 20 Hz simulation, decoupled from the render rate
        while (true) {
            withFrameNanos { now ->
                val dt = if (last == 0L) 0f else ((now - last) / 1_000_000_000.0).toFloat()
                last = now
                accumulator += dt.coerceIn(0f, 0.25f)
                var guard = 0
                while (accumulator >= step && guard++ < 6) {
                    world.tick(step)
                    accumulator -= step
                }
                frameState.longValue = now
                if (now - lastUi > 250_000_000L) { lastUi = now; uiTick++ }
            }
        }
    }

    LaunchedEffect(toastAt) {
        if (toast != null) {
            kotlinx.coroutines.delay(2200)
            toast = null
        }
    }

    options.buildMode = buildMode
    options.ghostDefId = selectedBuildId
    options.ghostPos = ghostPos
    options.selectedCatId = inspectedCat?.id

    fun placeAt(screen: Offset) {
        val id = selectedBuildId ?: return
        val layout = layoutHolder.value ?: return
        val wp = camera.screenToWorld(screen)
        val floor = layout.floorAt(wp.y)
        ghostPos = null
        if (floor == null) return
        if (!world.unlockedFloors.contains(floor)) { say(LanguageManager.get("shl.floor_locked", "Этаж ещё закрыт 🔒")); return }
        val geo = layout.geometry(floor)
        val (rx, rd) = geo.unproject(wp)
        val def = Catalog[id]
        val (sx, sd) = snapForZone(def, rx, rd)
        if (!world.canPlace(floor, def, sx, sd)) { say(LanguageManager.get("shl.no_room", "Тут не поместится 🚫")); return }
        if (!ShelterRepository.spendCoins(def.costCoins)) { say(LanguageManager.get("shl.no_coins", "Не хватает монеток 🪙")); return }
        val h = when (def.zone) {
            PlacementZone.WALL -> ((geo.floorTopY - wp.y) / geo.heightUnit).coerceIn(0.30f, 0.92f)
            PlacementZone.CEILING -> 1f
            else -> 0f
        }
        world.place(floor, id, sx, sd, h)
        world.invalidateNav(floor)
        say("${def.displayName} " + LanguageManager.get("shl.placed", "установлен ✅"))
    }

    Box(Modifier.fillMaxSize().background(Color(0xFF07090E))) {

        ShelterCanvas(
            world = world,
            layoutRef = layoutHolder,
            camera = camera,
            options = options,
            frameState = frameState,
            onTapWorld = { _, _, _, _ -> inspectedCat = null; inspectedObj = null },
            onTapCat = { inspectedCat = it; inspectedObj = null },
            onTapObject = { inspectedObj = it; inspectedCat = null },
            onDragGhost = { ghostPos = it },
            onDropGhost = { placeAt(it) },
            modifier = Modifier.fillMaxSize(),
        )

        // ── TOP HUD ────────────────────────────────────────────────────────
        Row(
            Modifier.fillMaxWidth().safeTopPadding().padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RoundBtn("←") { onBack() }
            Spacer(Modifier.width(8.dp))
            Chip("🪙", coins.toString())
            Spacer(Modifier.width(6.dp))
            Chip("⭐", stars.toString())
            Spacer(Modifier.weight(1f))
            Chip("🐈", world.cats.size.toString())
        }

        // ── FLOOR QUICK-JUMP RAIL ──────────────────────────────────────────
        Column(
            Modifier.align(Alignment.CenterEnd).padding(end = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            (Floors.COUNT downTo 1).forEach { f ->
                val def = Floors.byIndex(f)
                val open = world.unlockedFloors.contains(f)
                Box(
                    Modifier.padding(vertical = 2.dp).size(30.dp)
                        .clip(CircleShape)
                        .background(if (open) PanelSoft.copy(alpha = 0.88f) else Panel.copy(alpha = 0.7f))
                        .border(1.dp, if (open) Gold.copy(alpha = 0.6f) else Color(0xFF4B3C2C), CircleShape)
                        .clickable {
                            val layout = layoutHolder.value ?: return@clickable
                            camera.zoom = 1.55f
                            camera.offsetY = layout.focusY(f) - 300f / camera.zoom
                            camera.offsetX = 0f
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(if (open) def.icon else "🔒", fontSize = 13.sp)
                }
            }
            Box(
                Modifier.padding(top = 4.dp).size(30.dp).clip(CircleShape)
                    .background(PanelSoft.copy(alpha = 0.88f))
                    .border(1.dp, Gold.copy(alpha = 0.6f), CircleShape)
                    .clickable {
                        camera.zoom = 1f
                        camera.offsetX = 0f
                        camera.offsetY = 0f
                    },
                contentAlignment = Alignment.Center,
            ) { Text("🏠", fontSize = 13.sp) }
        }

        // ── BAKING STATUS ──────────────────────────────────────────────────
        @Suppress("UNUSED_EXPRESSION") uiTick    // keeps the HUD in step with the simulation
        val oven = world.allObjects().firstOrNull { it.defId == "stove" }
        if (world.cookPhase != CookPhase.IDLE && oven != null) {
            Box(
                Modifier.align(Alignment.TopCenter).padding(top = 62.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Panel.copy(alpha = 0.92f))
                    .border(1.dp, Gold.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 7.dp),
            ) {
                val txt = when {
                    oven.treatsLeft > 0 -> LanguageManager.get("shl.treats_ready", "🍪 Вкусняшки готовы! Осталось:") + " ${oven.treatsLeft}"
                    oven.bakeProgress >= 0f ->
                        LanguageManager.get("shl.baking", "⏲️ Печём...") + " ${(oven.bakeProgress * 100).roundToInt()}%"
                    else -> LanguageManager.get("shl.chef_walking", "👨‍🍳 Повар идёт за едой...")
                }
                Text(txt, color = Cream, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        // ── TOAST ──────────────────────────────────────────────────────────
        toast?.let { msg ->
            Box(
                Modifier.align(Alignment.Center)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Panel.copy(alpha = 0.94f))
                    .border(1.dp, Gold.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) { Text(msg, color = Cream, fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
        }

        // ── BOTTOM CONTROLS ────────────────────────────────────────────────
        Column(Modifier.align(Alignment.BottomCenter).safeBottomPadding()) {

            AnimatedVisibility(
                visible = buildMode,
                enter = slideInVertically { it },
                exit = slideOutVertically { it },
            ) {
                BuildPanel(
                    category = buildCategory,
                    onCategory = { buildCategory = it },
                    selectedId = selectedBuildId,
                    coins = coins,
                    onSelect = { selectedBuildId = if (selectedBuildId == it) null else it },
                )
            }

            Row(
                Modifier.fillMaxWidth().background(Panel.copy(alpha = 0.94f))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ActionBtn(
                    if (buildMode) LanguageManager.get("shl.done", "✖ Готово") else LanguageManager.get("shl.build", "🔨 Строить"),
                    active = buildMode,
                    modifier = Modifier.weight(1f),
                ) {
                    buildMode = !buildMode
                    if (!buildMode) selectedBuildId = null
                }
                ActionBtn(
                    when (world.cookPhase) {
                        CookPhase.IDLE -> LanguageManager.get("shl.bake", "🍪 Испечь вкусняшки")
                        CookPhase.READY -> LanguageManager.get("shl.bake_ready", "🍪 Готово!")
                        else -> LanguageManager.get("shl.bake_busy", "⏲️ Готовим...")
                    },
                    active = world.canBake && world.bakeCooldownLeft <= 0f,
                    modifier = Modifier.weight(1.35f),
                ) {
                    when {
                        world.cookPhase != CookPhase.IDLE -> say(LanguageManager.get("shl.bake_in_progress", "Готовка уже идёт 👨‍🍳"))
                        world.bakeCooldownLeft > 0f ->
                            say(LanguageManager.get("shl.bake_cooldown", "Ещё рано — через") + " ${(world.bakeCooldownLeft / 60).roundToInt()} " + LanguageManager.get("shl.minutes", "мин ⏳"))
                        world.allObjects().none { it.defId == "stove" } -> say(LanguageManager.get("shl.need_stove", "Нужна плита 🍳"))
                        world.allObjects().none { it.defId == "fridge" && it.stock > 0 } ->
                            say(LanguageManager.get("shl.fridge_empty", "В холодильнике пусто 🧊"))
                        world.startBaking() -> say(LanguageManager.get("shl.chef_started", "Повар пошёл готовить! 👨‍🍳"))
                        else -> say(LanguageManager.get("shl.cant_now", "Сейчас не получится"))
                    }
                }
            }
        }

        // ── CAT INSPECTOR ──────────────────────────────────────────────────
        inspectedCat?.let { cat ->
            CatInspector(
                cat = cat,
                onPet = { world.petCat(cat); say("${cat.displayName} " + LanguageManager.get("shl.purrs", "мурчит ❤️")) },
                onClose = { inspectedCat = null },
                modifier = Modifier.align(Alignment.BottomCenter)
                    .padding(bottom = 74.dp, start = 10.dp, end = 10.dp),
            )
        }

        // ── OBJECT ACTION SHEET ────────────────────────────────────────────
        inspectedObj?.let { obj ->
            ObjectSheet(
                world = world,
                obj = obj,
                onClose = { inspectedObj = null },
                onMessage = { say(it) },
                modifier = Modifier.align(Alignment.BottomCenter)
                    .padding(bottom = 74.dp, start = 10.dp, end = 10.dp),
            )
        }
    }
}

// ═════════════════════════════════════════════════════════════════════════════
//  SMALL UI PIECES
// ═════════════════════════════════════════════════════════════════════════════

@Composable
private fun Chip(icon: String, value: String) {
    Row(
        Modifier.clip(RoundedCornerShape(50))
            .background(Panel.copy(alpha = 0.88f))
            .border(1.dp, Gold.copy(alpha = 0.45f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(icon, fontSize = 12.sp)
        Spacer(Modifier.width(4.dp))
        Text(value, color = Cream, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun RoundBtn(label: String, onClick: () -> Unit) {
    Box(
        Modifier.size(34.dp).clip(CircleShape)
            .background(Panel.copy(alpha = 0.9f))
            .border(1.dp, Gold.copy(alpha = 0.5f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Text(label, color = Cream, fontSize = 16.sp, fontWeight = FontWeight.Bold) }
}

@Composable
private fun ActionBtn(
    label: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier.height(40.dp).clip(RoundedCornerShape(12.dp))
            .background(
                if (active) Brush.horizontalGradient(listOf(Color(0xFFD9A441), Color(0xFFB57C2A)))
                else Brush.horizontalGradient(listOf(PanelSoft, PanelSoft))
            )
            .border(1.dp, if (active) Gold else Color(0xFF5A4531), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = if (active) Color(0xFF2A1B0C) else Cream,
            fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}

@Composable
private fun BuildPanel(
    category: BuildCategory,
    onCategory: (BuildCategory) -> Unit,
    selectedId: String?,
    coins: Int,
    onSelect: (String) -> Unit,
) {
    Column(
        Modifier.fillMaxWidth().background(Panel.copy(alpha = 0.96f))
            .padding(top = 8.dp, bottom = 6.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            BuildCategory.entries.forEach { c ->
                val on = c == category
                Box(
                    Modifier.weight(1f).height(30.dp).clip(RoundedCornerShape(9.dp))
                        .background(if (on) Gold.copy(alpha = 0.9f) else PanelSoft)
                        .clickable { onCategory(c) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text("${c.icon} ${c.title}",
                        color = if (on) Color(0xFF2A1B0C) else Cream,
                        fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        LazyRow(
            Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(Catalog.inCategory(category)) { def ->
                val on = def.id == selectedId
                val afford = coins >= def.costCoins
                Column(
                    Modifier.width(76.dp).clip(RoundedCornerShape(11.dp))
                        .background(if (on) Gold.copy(alpha = 0.22f) else PanelSoft)
                        .border(1.dp,
                            if (on) Gold else Color(0xFF5A4531).copy(alpha = 0.7f),
                            RoundedCornerShape(11.dp))
                        .clickable { onSelect(def.id) }
                        .padding(5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        Modifier.size(50.dp).clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF1B120C)),
                        contentAlignment = Alignment.Center,
                    ) {
                        val art = def.art
                        if (art is ArtSource.Bitmap) {
                            androidx.compose.foundation.Image(
                                painter = painterResource(art.resId),
                                contentDescription = def.displayName,
                                modifier = Modifier.fillMaxSize().padding(3.dp),
                                contentScale = ContentScale.Fit,
                            )
                        } else {
                            Text(
                                when ((art as ArtSource.Proc).kind) {
                                    ProcKind.FRIDGE -> "🧊"; ProcKind.STOVE -> "🍳"
                                    ProcKind.SOFA -> "🛋"; ProcKind.ARMCHAIR -> "🪑"
                                    ProcKind.TABLE -> "🪵"; else -> "📦"
                                },
                                fontSize = 22.sp,
                            )
                        }
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(def.displayName, color = Cream, fontSize = 8.sp, maxLines = 2,
                        textAlign = TextAlign.Center, lineHeight = 9.sp)
                    Text("🪙${def.costCoins}",
                        color = if (afford) Gold else Color(0xFFB06A5C),
                        fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Text(
            if (selectedId == null) LanguageManager.get("shl.pick_item", "Выбери предмет, затем перетащи его в комнату")
            else LanguageManager.get("shl.drag_hint", "Перетащи в комнату — зелёная зона показывает, куда можно"),
            color = Cream.copy(alpha = 0.65f), fontSize = 9.sp,
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun CatInspector(
    cat: CatAgent,
    onPet: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
            .background(Panel.copy(alpha = 0.96f))
            .border(1.dp, Gold.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
            .padding(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(cat.displayName, color = Gold, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(6.dp))
            Text("${cat.persona.emoji} ${cat.persona.title}",
                color = Cream.copy(alpha = 0.75f), fontSize = 10.sp)
            Spacer(Modifier.weight(1f))
            Text("✖", color = Cream, fontSize = 15.sp, modifier = Modifier.clickable(onClick = onClose))
        }
        Text("${cat.displayBreed} · ${LanguageManager.get("shl.floor_word", "этаж")} ${cat.floor} · ${cat.targetAction.label}",
            color = Cream.copy(alpha = 0.6f), fontSize = 9.sp)
        Spacer(Modifier.height(8.dp))
        Need.entries.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { n ->
                    NeedBar(n, cat.need(n), Modifier.weight(1f))
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
            Spacer(Modifier.height(4.dp))
        }
        Spacer(Modifier.height(6.dp))
        ActionBtn(LanguageManager.get("shl.pet", "🤚 Погладить"), active = true, modifier = Modifier.fillMaxWidth(), onClick = onPet)
    }
}

@Composable
private fun NeedBar(need: Need, value: Float, modifier: Modifier = Modifier) {
    val pct = (value / 100f).coerceIn(0f, 1f)
    val color = when {
        value < need.critical -> Color(0xFFE5735B)
        value < 55f -> Color(0xFFE0A94B)
        else -> Color(0xFF8BC26A)
    }
    Column(modifier) {
        Row {
            Text("${need.icon} ${need.title}", color = Cream.copy(alpha = 0.8f), fontSize = 8.sp)
            Spacer(Modifier.weight(1f))
            Text("${value.roundToInt()}", color = color, fontSize = 8.sp, fontWeight = FontWeight.Bold)
        }
        Box(
            Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(50))
                .background(Color(0xFF14100C)),
        ) {
            Box(
                Modifier.fillMaxWidth(pct).fillMaxHeight().clip(RoundedCornerShape(50))
                    .background(color),
            )
        }
    }
}

@Composable
private fun ObjectSheet(
    world: ShelterWorld,
    obj: PlacedObject,
    onClose: () -> Unit,
    onMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
            .background(Panel.copy(alpha = 0.96f))
            .border(1.dp, Gold.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
            .padding(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(obj.def.displayName, color = Gold, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Text("✖", color = Cream, fontSize = 15.sp, modifier = Modifier.clickable(onClick = onClose))
        }
        Spacer(Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            when {
                obj.defId == "fridge" -> {
                    Text(LanguageManager.get("shl.food_stock", "Запас еды:") + " ${obj.stock}/${ShelterWorld.FRIDGE_MAX_STOCK}",
                        color = Cream, fontSize = 11.sp,
                        modifier = Modifier.align(Alignment.CenterVertically))
                    Spacer(Modifier.weight(1f))
                    ActionBtn(LanguageManager.get("shl.buy_food", "🛒 +5 за 120"), active = true, modifier = Modifier.width(120.dp)) {
                        if (world.buyFood(5, 120)) onMessage(LanguageManager.get("shl.fridge_filled", "Холодильник пополнен 🧊"))
                        else onMessage(LanguageManager.get("shl.buy_failed", "Не вышло — монет мало или полно 🚫"))
                    }
                }

                obj.isBowl() && !obj.isDrinkBowl() -> {
                    ActionBtn(LanguageManager.get("shl.pour_food", "🥣 Насыпать корм"), active = true, modifier = Modifier.weight(1f)) {
                        if (world.fillBowl(obj, BowlContent.DRY_FOOD)) onMessage(LanguageManager.get("shl.bowl_full", "Миска полна 🥣"))
                        else onMessage(LanguageManager.get("shl.fridge_empty", "В холодильнике пусто 🧊"))
                    }
                    ActionBtn(LanguageManager.get("shl.milk", "🥛 Молоко"), active = true, modifier = Modifier.weight(1f)) {
                        world.fillBowl(obj, BowlContent.MILK); onMessage(LanguageManager.get("shl.milk_poured", "Налито молочко 🥛"))
                    }
                }

                obj.isDrinkBowl() -> {
                    ActionBtn(LanguageManager.get("shl.refresh_water", "💧 Обновить воду"), active = true, modifier = Modifier.weight(1f)) {
                        world.fillBowl(obj, BowlContent.WATER); onMessage(LanguageManager.get("shl.fresh_water", "Свежая вода 💧"))
                    }
                }

                obj.defId.startsWith("litter") -> {
                    Text(LanguageManager.get("shl.dirtiness", "Загрязнение:") + " ${obj.dirty}/3", color = Cream, fontSize = 11.sp,
                        modifier = Modifier.align(Alignment.CenterVertically))
                    Spacer(Modifier.weight(1f))
                    ActionBtn(LanguageManager.get("shl.clean", "🧹 Убрать"), active = true, modifier = Modifier.width(110.dp)) {
                        world.cleanLitter(obj); onMessage(LanguageManager.get("shl.litter_clean", "Лоток чистый ✨"))
                    }
                }

                obj.defId == "stove" -> {
                    Text(
                        when {
                            obj.treatsLeft > 0 -> LanguageManager.get("shl.treats_left", "Вкусняшек осталось:") + " ${obj.treatsLeft}"
                            obj.bakeProgress >= 0f -> LanguageManager.get("shl.baking_pct", "Печётся:") + " ${(obj.bakeProgress * 100).roundToInt()}%"
                            else -> LanguageManager.get("shl.oven_free", "Духовка свободна")
                        },
                        color = Cream, fontSize = 11.sp,
                    )
                }

                else -> Text(LanguageManager.get("shl.shelter_furniture", "Мебель приюта"), color = Cream.copy(alpha = 0.7f), fontSize = 11.sp)
            }
        }

        if (obj.tipped) {
            Spacer(Modifier.height(6.dp))
            ActionBtn(LanguageManager.get("shl.bowl_upright", "↩️ Поставить миску обратно"), active = true, modifier = Modifier.fillMaxWidth()) {
                obj.tipped = false; onMessage(LanguageManager.get("shl.bowl_ok", "Миска на месте ✅"))
            }
        }

        Spacer(Modifier.height(6.dp))
        ActionBtn(LanguageManager.get("shl.remove_item", "🗑 Убрать предмет (вернём 60%)"), active = true, modifier = Modifier.fillMaxWidth()) {
            ShelterRepository.addCoins((obj.def.costCoins * 0.6f).roundToInt())
            world.remove(obj)
            onMessage("${obj.def.displayName} " + LanguageManager.get("shl.removed", "убран 🗑"))
            onClose()
        }
    }
}
