package com.example.catsmatch_3meowquest.ui.screens

import com.example.catsmatch_3meowquest.ui.safeTopPadding
import com.example.catsmatch_3meowquest.ui.safeAreaPadding

import com.example.catsmatch_3meowquest.data.LanguageManager

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.catsmatch_3meowquest.R
import com.example.catsmatch_3meowquest.engine.GameEvent
import com.example.catsmatch_3meowquest.engine.model.Position
import com.example.catsmatch_3meowquest.engine.model.Obstacle
import com.example.catsmatch_3meowquest.engine.model.SpecialEffect
import com.example.catsmatch_3meowquest.engine.model.Tile
import com.example.catsmatch_3meowquest.engine.model.TileType
import com.example.catsmatch_3meowquest.theme.BackgroundSurface
import com.example.catsmatch_3meowquest.theme.BoardFrameGoldDark
import com.example.catsmatch_3meowquest.theme.ObstacleCobweb
import com.example.catsmatch_3meowquest.theme.ObstacleIce
import com.example.catsmatch_3meowquest.theme.ObstacleWoodBox
import com.example.catsmatch_3meowquest.theme.ObstacleYarn
import com.example.catsmatch_3meowquest.theme.BoardFrameGoldLight
import com.example.catsmatch_3meowquest.theme.BoardFrameGoldMain
import com.example.catsmatch_3meowquest.theme.BoardInnerBg
import com.example.catsmatch_3meowquest.theme.BoardTileBg
import com.example.catsmatch_3meowquest.theme.WoodSlotBorder
import com.example.catsmatch_3meowquest.theme.WoodSlotInner
import com.example.catsmatch_3meowquest.theme.WoodTrayDark
import com.example.catsmatch_3meowquest.theme.WoodTrayLight
import com.example.catsmatch_3meowquest.theme.WoodTrayMain
import com.example.catsmatch_3meowquest.theme.GlassTint
import com.example.catsmatch_3meowquest.theme.NeonBlue
import com.example.catsmatch_3meowquest.theme.NeonGold
import com.example.catsmatch_3meowquest.theme.NeonGreen
import com.example.catsmatch_3meowquest.theme.NeonPink
import com.example.catsmatch_3meowquest.theme.NeonPurple
import com.example.catsmatch_3meowquest.theme.NeonRed
import com.example.catsmatch_3meowquest.theme.SpecialLineColor
import com.example.catsmatch_3meowquest.theme.TextPrimary
import com.example.catsmatch_3meowquest.ui.components.GlowButton
import com.example.catsmatch_3meowquest.ui.viewmodel.BoosterType
import com.example.catsmatch_3meowquest.ui.viewmodel.GameViewModel
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GameScreen(
    levelId: Int,
    onBack: () -> Unit,
    onMap: () -> Unit,
    viewModel: GameViewModel = viewModel(),
) {
    val state          by viewModel.gameState.collectAsState()
    val paused         by viewModel.isPaused.collectAsState()
    val activeBooster  by viewModel.activeBooster.collectAsState()

    val pawCount       by viewModel.pawCount.collectAsState()
    val scissorsCount  by viewModel.scissorsCount.collectAsState()
    val tunaCount      by viewModel.tunaCount.collectAsState()
    val catnipCount    by viewModel.catnipCount.collectAsState()

    val theme = levelTheme(state.levelNumber)

    var showWinDialog  by remember { mutableStateOf(false) }
    var showLoseDialog by remember { mutableStateOf(false) }
    var shakeTrigger   by remember { mutableStateOf(0f) }
    var invalidSwapPair by remember { mutableStateOf<Pair<Position, Position>?>(null) }

    val activeExplosions = remember { mutableStateListOf<ActiveExplosionData>() }
    val activeBlasts = remember { mutableStateListOf<SpecialBlast>() }

    LaunchedEffect(levelId) {
        viewModel.resume()
        viewModel.startNewGame(levelId)
    }

    var showDeadlockToast by remember { mutableStateOf(false) }
    // One line of feedback for the things that happen *to* the player — a dog making
    // off with a booster, a parrot shuffling the board. Without it those turns look
    // like the game glitched.
    var boardToast by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModel.gameEvents.collect { event ->
            when (event) {
                is GameEvent.Win          -> {
                    showWinDialog = true
                    com.example.catsmatch_3meowquest.audio.SoundManager.play("win")
                }
                is GameEvent.Lose         -> {
                    showLoseDialog = true
                    com.example.catsmatch_3meowquest.audio.SoundManager.play("lose")
                }
                is GameEvent.ScreenShake  -> shakeTrigger   = event.intensity
                is GameEvent.Deadlock     -> {
                    showDeadlockToast = true
                    com.example.catsmatch_3meowquest.audio.SoundManager.play("click")
                    com.example.catsmatch_3meowquest.audio.VibrationManager.vibrateSwap()
                    kotlinx.coroutines.delay(1200L)
                    showDeadlockToast = false
                }
                is GameEvent.InvalidSwap  -> {
                    invalidSwapPair = Pair(event.from, event.to)
                    com.example.catsmatch_3meowquest.audio.SoundManager.play("click")
                    com.example.catsmatch_3meowquest.audio.VibrationManager.vibrateClick()
                    kotlinx.coroutines.delay(380L)
                    invalidSwapPair = null
                }
                is GameEvent.TilesDestroyed -> {
                    activeExplosions.add(
                        ActiveExplosionData(
                            id = System.nanoTime(),
                            positions = event.positions,
                            types = event.types,
                        )
                    )
                    // Only the newest burst is ever drawn — keep a tiny tail so a long
                    // cascade doesn't grow the list for the whole level.
                    while (activeExplosions.size > 4) activeExplosions.removeAt(0)
                    com.example.catsmatch_3meowquest.audio.SoundManager.play("match")
                    com.example.catsmatch_3meowquest.audio.VibrationManager.vibrateMatch()
                }
                is GameEvent.SpecialActivated -> {
                    activeBlasts.add(
                        SpecialBlast(
                            id = System.nanoTime(),
                            effect = event.effect,
                            row = event.position.row,
                            col = event.position.col,
                        )
                    )
                    while (activeBlasts.size > 4) activeBlasts.removeAt(0)
                    // Each power has its own voice so the player hears which one fired.
                    com.example.catsmatch_3meowquest.audio.SoundManager.play(
                        when (event.effect) {
                            SpecialEffect.ELECTRO -> "rainbow"
                            SpecialEffect.HUNTER  -> "booster"
                            SpecialEffect.BOMB    -> "bomb"
                            SpecialEffect.LINE_H,
                            SpecialEffect.LINE_V  -> "line"
                            SpecialEffect.NONE    -> "match"
                        }
                    )
                    com.example.catsmatch_3meowquest.audio.VibrationManager.vibrateBooster()
                }
                // A super cat has just been earned: a chime and a ring of sparks mark the
                // spot, because the player needs to notice it is now theirs to spend.
                is GameEvent.SpecialCreated -> {
                    boardToast = LanguageManager.get("fx.super_ready", "Супер-котик готов! Сдвинь его 👉")
                    com.example.catsmatch_3meowquest.audio.SoundManager.play("booster")
                    com.example.catsmatch_3meowquest.audio.VibrationManager.vibrateMatch()
                    kotlinx.coroutines.delay(1100L)
                    boardToast = null
                }
                is GameEvent.ComboActivated -> {
                    com.example.catsmatch_3meowquest.audio.SoundManager.play("combo")
                    com.example.catsmatch_3meowquest.audio.VibrationManager.vibrateBooster()
                }
                is GameEvent.ObstacleHit -> {
                    com.example.catsmatch_3meowquest.audio.SoundManager.play("land")
                }
                is GameEvent.ObstacleCleared -> {
                    com.example.catsmatch_3meowquest.audio.SoundManager.play("bomb")
                    com.example.catsmatch_3meowquest.audio.VibrationManager.vibrateMatch()
                }
                is GameEvent.DogStoleBooster -> {
                    boardToast = LanguageManager.get("fx.dog_stole", "🐕 Пёс украл супер-котика!")
                    com.example.catsmatch_3meowquest.audio.SoundManager.play("lose")
                    com.example.catsmatch_3meowquest.audio.VibrationManager.vibrateBooster()
                    kotlinx.coroutines.delay(1400L)
                    boardToast = null
                }
                is GameEvent.ParrotChirped -> {
                    boardToast = LanguageManager.get("fx.parrot", "🦜 Попугай всё перемешал!")
                    com.example.catsmatch_3meowquest.audio.SoundManager.play("swap")
                    kotlinx.coroutines.delay(1000L)
                    boardToast = null
                }
                is GameEvent.RoombaMoved -> {
                    com.example.catsmatch_3meowquest.audio.SoundManager.play("swap")
                }
                is GameEvent.CascadeCombo -> {
                    com.example.catsmatch_3meowquest.audio.SoundManager.play("combo")
                }
                else -> {}
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                translationX = if (shakeTrigger > 0f) (shakeTrigger * 10f * (Math.random().toFloat() - 0.5f)) else 0f
            },
    ) {
        // Backdrop — every world gets its own scene, wash and drifting motes
        LevelBackground(theme = theme, modifier = Modifier.fillMaxSize())

        // Real-Time 60/120 FPS Counter in corner
        FpsCounter(
            modifier = Modifier
                .safeTopPadding()
                .padding(top = 6.dp, start = 8.dp)
                .align(Alignment.TopStart)
        )

        // Dev Cheat Floating Button in Top Right
        var showDevCheatModal by remember { mutableStateOf(false) }
        Box(
            modifier = Modifier
                .safeTopPadding()
                .padding(top = 6.dp, end = 8.dp)
                .align(Alignment.TopEnd)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF00E676))
                .clickable { showDevCheatModal = true }
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(LanguageManager.get("menu.cheats", "🛠️ ЧИТЫ"), fontSize = 11.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Black, color = Color.Black)
        }

        if (showDevCheatModal) {
            com.example.catsmatch_3meowquest.ui.components.DevCheatDialog(
                onInstantWinLevel = { showWinDialog = true },
                gameViewModel = viewModel,
                onDismiss = { showDevCheatModal = false }
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeAreaPadding()
                .padding(start = 14.dp, end = 14.dp, top = 18.dp, bottom = 18.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // ─── HUD ───────────────────────────────────────────────────────
            GameHud(
                score      = state.score,
                movesLeft  = state.movesLeft,
                totalMoves = state.totalMoves,
                progress   = state.goalProgress.toFloat() / state.goalTarget.coerceAtLeast(1),
                goalTarget = state.goalTarget,
                theme      = theme,
                onPause    = viewModel::togglePause,
                onBack     = onBack,
            )

            // ─── Active Booster Prompt Banner ──────────────────────────────
            if (activeBooster != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.linearGradient(listOf(NeonGold, NeonPink)))
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = LanguageManager.get("game.tap_cat", "✨ Нажмите на котика на поле!"),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.Black,
                    )
                    Text(
                        text = LanguageManager.get("game.cancel", "✕ Отмена"),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.Black,
                        modifier = Modifier.clickable { viewModel.cancelBooster() },
                    )
                }
            }

            // ─── Board ─────────────────────────────────────────────────────
            // No square frame any more: the panel is painted to the exact
            // silhouette of the level's shape, right inside the board canvas.
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.99f)
                    .aspectRatio(1.0f),
            ) {
                if (state.grid.isNotEmpty()) {
                    GameBoardCanvas(
                        grid            = state.grid,
                        boardMask       = state.boardMask,
                        selectedPos     = state.selectedPos,
                        invalidSwapPair = invalidSwapPair,
                        theme           = theme,
                        onTileClick     = { pos -> viewModel.onTileSelected(pos) },
                        modifier        = Modifier.fillMaxSize(),
                    )

                    // Cat collect animation overlay
                    CatCollectFx(
                        explosions = activeExplosions,
                        rows       = state.grid.size,
                        cols       = if (state.grid.isNotEmpty()) state.grid[0].size else 0,
                        modifier   = Modifier.fillMaxSize(),
                    )

                    // Super-cat activation blasts
                    SpecialBlastFx(
                        blasts   = activeBlasts,
                        rows     = state.grid.size,
                        cols     = if (state.grid.isNotEmpty()) state.grid[0].size else 0,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            // ─── Boosters Panel ─────────────────────────────────────────────
            BoosterBar(
                pawCount      = pawCount,
                scissorsCount = scissorsCount,
                tunaCount     = tunaCount,
                catnipCount   = catnipCount,
                activeBooster = activeBooster,
                onBoosterClick = viewModel::onBoosterClick,
            )
        }

        // ─── Dialog Overlays ───────────────────────────────────────────────
        if (showDeadlockToast) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 120.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xEE1E1E2C))
                        .border(2.dp, NeonGold, RoundedCornerShape(20.dp))
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                ) {
                    Text(
                        text = com.example.catsmatch_3meowquest.data.LanguageManager.get("no_moves_shuffle"),
                        style = MaterialTheme.typography.titleMedium,
                        color = NeonGold,
                    )
                }
            }
        }
        boardToast?.let { message ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 190.dp),
                contentAlignment = Alignment.BottomCenter,
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xF01E1E2C))
                        .border(2.dp, NeonPink, RoundedCornerShape(20.dp))
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                ) {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    )
                }
            }
        }
        if (paused) {
            PauseMenuDialog(
                onResume   = viewModel::resume,
                onRestart  = { viewModel.startNewGame(); viewModel.resume() },
                onMap      = onMap,
                onMainMenu = onBack,
            )
        }
        if (showWinDialog) {
            val earnedStars = calculateStars(state.movesLeft, state.totalMoves)
            var rescuedCat by remember { mutableStateOf<com.example.catsmatch_3meowquest.data.model.CatEntity?>(null) }

            LaunchedEffect(Unit) {
                com.example.catsmatch_3meowquest.data.UserPreferences.saveLevelCompleted(levelId, earnedStars, state.score)
                rescuedCat = com.example.catsmatch_3meowquest.data.ShelterRepository.checkRescuedCats(levelId)
            }

            WinDialog(
                score    = state.score,
                stars    = earnedStars,
                onNext   = { showWinDialog = false; onMap() },
                onRetry  = { showWinDialog = false; viewModel.startNewGame() },
                onMenu   = onMap,
            )

            rescuedCat?.let { cat ->
                com.example.catsmatch_3meowquest.ui.components.CatRescueDialog(
                    cat = cat,
                    onDismiss = { rescuedCat = null }
                )
            }
        }
        if (showLoseDialog) {
            androidx.compose.runtime.LaunchedEffect(Unit) {
                com.example.catsmatch_3meowquest.data.LivesManager.consumeLife()
            }
            LoseDialog(
                onAddMoves = { showLoseDialog = false; viewModel.addMoves(5) },
                onRetry    = { showLoseDialog = false; viewModel.startNewGame() },
                onMenu     = onMap,
            )
        }
    }
}

// ─── HUD BANNER ──────────────────────────────────────────────────────────────

@Composable
private fun GameHud(
    score: Int, movesLeft: Int, totalMoves: Int, progress: Float,
    goalTarget: Int, theme: LevelTheme, onPause: () -> Unit, onBack: () -> Unit,
) {
    val starCount = if (progress >= 1f) calculateStars(movesLeft, totalMoves)
                    else when {
                        progress >= 0.75f -> 2
                        progress >= 0.35f -> 1
                        else -> 0
                    }
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(420),
        label = "goal_progress",
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {

            // ── the score medal ──────────────────────────────────────────────
            // A cream medal on a coloured rim, with a bar underneath that fills as
            // the goal gets closer — so progress is readable without arithmetic.
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(26.dp))
                    .background(Brush.verticalGradient(listOf(theme.accent, theme.accentDark)))
                    .padding(3.dp)
                    .clip(RoundedCornerShape(23.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFFFFFDF6), Color(0xFFFFF0CE))))
                    .padding(horizontal = 26.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        for (i in 1..3) {
                            Text(
                                text = if (i <= starCount) "★" else "☆",
                                fontSize = 17.sp,
                                color = if (i <= starCount) Color(0xFFFFA000) else Color(0x66795548),
                            )
                        }
                    }
                    Text(
                        text = score.toString(),
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Black,
                        fontSize = 26.sp,
                        color = Color(0xFF4E342E),
                    )
                    Text(
                        text = com.example.catsmatch_3meowquest.data.LanguageManager.get("score"),
                        fontSize = 10.sp,
                        letterSpacing = 1.5.sp,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                        color = Color(0xFF8D6E63),
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Box(
                        modifier = Modifier
                            .width(104.dp)
                            .height(7.dp)
                            .clip(CircleShape)
                            .background(Color(0x33795548)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedProgress)
                                .height(7.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(theme.accent, Color(0xFFFFE082), theme.accent)
                                    )
                                ),
                        )
                    }
                }
            }

            SoftCircleButton(
                glyph = "❚❚",
                top = theme.accent,
                bottom = theme.accentDark,
                modifier = Modifier.align(Alignment.CenterEnd),
                onClick = onPause,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            HudChip(
                emoji = "🐾",
                label = com.example.catsmatch_3meowquest.data.LanguageManager.get("moves"),
                value = "$movesLeft",
                top = if (movesLeft <= 5) Color(0xFFFF7B7B) else Color(0xFFFFA36D),
                bottom = if (movesLeft <= 5) Color(0xFFD32F2F) else Color(0xFFE4622F),
                modifier = Modifier.weight(1f),
            )
            HudChip(
                emoji = "🐟",
                label = com.example.catsmatch_3meowquest.data.LanguageManager.get("target"),
                value = "$goalTarget",
                top = Color(0xFF63D2E8),
                bottom = Color(0xFF0F86AE),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/** A soft round button with a light rim, used for pause. */
@Composable
private fun SoftCircleButton(
    glyph: String,
    top: Color,
    bottom: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .size(50.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.85f))
            .padding(3.dp)
            .clip(CircleShape)
            .background(Brush.verticalGradient(listOf(top, bottom)))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = glyph,
            fontSize = 15.sp,
            color = Color.White,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Black,
        )
    }
}

@Composable
private fun HudChip(
    emoji: String,
    label: String,
    value: String,
    top: Color,
    bottom: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(Color.White.copy(alpha = 0.85f))
            .padding(2.5.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.verticalGradient(listOf(top, bottom)))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Text("$emoji ", fontSize = 16.sp)
        Column {
            Text(
                text = label.uppercase(),
                fontSize = 9.sp,
                letterSpacing = 1.2.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                color = Color.White.copy(alpha = 0.88f),
            )
            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Black,
                color = Color.White,
            )
        }
    }
}

// ─── BOARD GRID ──────────────────────────────────────────────────────────────

// ─── UNIFIED HIGH-PERFORMANCE GAME BOARD CANVAS ENGINE ──────────────────────────

@Composable
internal fun rememberCatBitmapCache(): Map<Any, ImageBitmap> {
    val ginger    = ImageBitmap.imageResource(R.drawable.cat_ginger)
    val white     = ImageBitmap.imageResource(R.drawable.cat_white)
    val black     = ImageBitmap.imageResource(R.drawable.cat_black)
    val gray      = ImageBitmap.imageResource(R.drawable.cat_gray)
    val tabby     = ImageBitmap.imageResource(R.drawable.cat_tabby)
    val electro   = ImageBitmap.imageResource(R.drawable.cat_electro)
    val hunter    = ImageBitmap.imageResource(R.drawable.cat_hunter)
    val bomb      = ImageBitmap.imageResource(R.drawable.cat_bomb)
    val box3      = ImageBitmap.imageResource(R.drawable.box_3hp)
    val box2      = ImageBitmap.imageResource(R.drawable.box_2hp)
    val box1      = ImageBitmap.imageResource(R.drawable.box_1hp)
    val cucumber  = ImageBitmap.imageResource(R.drawable.obstacle_cucumber)
    val roomba    = ImageBitmap.imageResource(R.drawable.obstacle_roomba)
    val parrot    = ImageBitmap.imageResource(R.drawable.obstacle_parrot)
    val dog       = ImageBitmap.imageResource(R.drawable.obstacle_dog)

    return remember(ginger, white, black, gray, tabby, electro, hunter, bomb, box3, box2, box1, cucumber, roomba, parrot, dog) {
        mapOf(
            TileType.GINGER to ginger,
            TileType.WHITE  to white,
            TileType.BLACK  to black,
            TileType.GRAY   to gray,
            TileType.TABBY  to tabby,
            SpecialEffect.ELECTRO to electro,
            SpecialEffect.HUNTER  to hunter,
            SpecialEffect.BOMB    to bomb,
            "BOX_3" to box3,
            "BOX_2" to box2,
            "BOX_1" to box1,
            Obstacle.SCARY_CUCUMBER to cucumber,
            Obstacle.ROOMBA to roomba,
            Obstacle.CHATTY_PARROT to parrot,
            Obstacle.DOG to dog,
        )
    }
}

/**
 * Square cells laid out inside the board box and centred, so a shaped board (which is
 * rarely as wide as it is tall) keeps its silhouette instead of being stretched.
 */
internal data class BoardMetrics(
    val cell: Float,
    val gap: Float,
    val originX: Float,
    val originY: Float,
) {
    fun left(col: Int) = originX + col * (cell + gap)
    fun top(row: Int) = originY + row * (cell + gap)
    fun centerX(col: Int) = left(col) + cell / 2f
    fun centerY(row: Int) = top(row) + cell / 2f
}

/**
 * Cells sit flush against each other: the board reads as one surface ruled into
 * squares, not as a tray of separate coasters. Boundaries are drawn as hairlines.
 */
internal const val BOARD_GAP_DP = 0f

internal fun boardMetrics(width: Float, height: Float, rows: Int, cols: Int, gap: Float): BoardMetrics {
    if (rows <= 0 || cols <= 0) return BoardMetrics(0f, gap, 0f, 0f)
    val cell = minOf(
        (width - (cols - 1) * gap) / cols,
        (height - (rows - 1) * gap) / rows,
    ).coerceAtLeast(1f)
    val boardW = cols * cell + (cols - 1) * gap
    val boardH = rows * cell + (rows - 1) * gap
    return BoardMetrics(cell, gap, (width - boardW) / 2f, (height - boardH) / 2f)
}

@Composable
fun GameBoardCanvas(
    grid: Array<Array<Tile?>>,
    boardMask: Array<BooleanArray>?,
    selectedPos: Position?,
    invalidSwapPair: Pair<Position, Position>?,
    theme: LevelTheme,
    onTileClick: (Position) -> Unit,
    modifier: Modifier = Modifier,
) {
    val rows = grid.size
    val cols = if (rows > 0) grid[0].size else 0
    if (rows == 0 || cols == 0) return

    // A cell exists if the shape allows it. Falling back to "a tile is there" keeps the
    // board drawn correctly during the brief moment cleared cells are still null.
    fun cellExists(r: Int, c: Int): Boolean =
        if (boardMask != null) {
            r < boardMask.size && c < boardMask[r].size && boardMask[r][c]
        } else true

    val bitmapCache = rememberCatBitmapCache()
    var touchStartPos by remember { mutableStateOf<Position?>(null) }
    var touchStartOffset by remember { mutableStateOf(Offset.Zero) }
    var hasSwapped by remember { mutableStateOf(false) }

    val tileAnimMap = remember { mutableMapOf<String, androidx.compose.animation.core.Animatable<Float, AnimationVector1D>>() }

    for (r in 0 until rows) {
        for (c in 0 until cols) {
            val tile = grid[r][c] ?: continue
            val fallDist = tile.fallDistance
            if (fallDist > 0) {
                val startPx = -fallDist * 72f
                val anim = tileAnimMap.getOrPut(tile.id) { androidx.compose.animation.core.Animatable(startPx) }
                LaunchedEffect(tile.id) {
                    anim.snapTo(startPx)
                    val delayMs = ((rows - 1 - r) * 18L).coerceAtLeast(0L)
                    kotlinx.coroutines.delay(delayMs)
                    anim.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(
                            durationMillis = (180 + fallDist * 18).coerceAtMost(280),
                            easing = androidx.compose.animation.core.FastOutSlowInEasing,
                        )
                    )
                }
            }
        }
    }

    // A prop that just took a hit punches in and springs back, so a hit that did not
    // finish it off still reads as a hit rather than as nothing happening.
    val hitAnimMap = remember { mutableMapOf<String, androidx.compose.animation.core.Animatable<Float, AnimationVector1D>>() }
    for (r in 0 until rows) {
        for (c in 0 until cols) {
            val tile = grid[r][c] ?: continue
            if (tile.obstacle == Obstacle.NONE || tile.hitPulse == 0) continue
            val anim = hitAnimMap.getOrPut(tile.id) { androidx.compose.animation.core.Animatable(1f) }
            LaunchedEffect(tile.id, tile.hitPulse) {
                anim.snapTo(1.28f)
                anim.animateTo(1f, spring(dampingRatio = 0.34f, stiffness = 900f))
            }
        }
    }

    val isInvalid = invalidSwapPair != null
    val invalidShakeX = if (isInvalid) {
        val shake by animateFloatAsState(
            targetValue = 14f,
            animationSpec = spring(dampingRatio = 0.25f, stiffness = 1200f),
            label = "invalid_shake",
        )
        shake
    } else 0f

    // One shared clock for every super cat on the board, so they pulse in time.
    val pulse = rememberInfiniteTransition(label = "special_pulse")
    val specialPhase by pulse.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1600, easing = LinearEasing)),
        label = "special_phase",
    )

    val density = LocalDensity.current
    val gap = with(density) { BOARD_GAP_DP.dp.toPx() }
    val cornerRadiusPx = with(density) { 12.dp.toPx() }
    val marginPx = with(density) { 3.dp.toPx() }
    val strokeThinPx = with(density) { 1.dp.toPx() }
    val strokeSelPx = with(density) { 4.dp.toPx() }
    val strokeInvPx = with(density) { 3.5.dp.toPx() }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(rows, cols, boardMask) {
                fun hit(offset: Offset): Position? {
                    val m = boardMetrics(size.width.toFloat(), size.height.toFloat(), rows, cols, gap)
                    if (m.cell <= 0f) return null
                    val c = ((offset.x - m.originX) / (m.cell + m.gap)).toInt()
                    val r = ((offset.y - m.originY) / (m.cell + m.gap)).toInt()
                    if (r !in 0 until rows || c !in 0 until cols) return null
                    if (!cellExists(r, c)) return null      // taps on cut-outs do nothing
                    return Position(r, c)
                }
                detectDragGestures(
                    onDragStart = { offset ->
                        val pos = hit(offset)
                        touchStartPos = pos
                        touchStartOffset = offset
                        hasSwapped = false
                        if (pos != null) onTileClick(pos)
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        val startPos = touchStartPos ?: return@detectDragGestures
                        if (!hasSwapped) {
                            val dx = change.position.x - touchStartOffset.x
                            val dy = change.position.y - touchStartOffset.y
                            if (kotlin.math.hypot(dx, dy) > 25f) {
                                val targetPos = if (kotlin.math.abs(dx) > kotlin.math.abs(dy)) {
                                    if (dx > 0) Position(startPos.row, startPos.col + 1)
                                    else Position(startPos.row, startPos.col - 1)
                                } else {
                                    if (dy > 0) Position(startPos.row + 1, startPos.col)
                                    else Position(startPos.row - 1, startPos.col)
                                }
                                if (targetPos.row in 0 until rows && targetPos.col in 0 until cols &&
                                    cellExists(targetPos.row, targetPos.col)
                                ) {
                                    onTileClick(targetPos)
                                    hasSwapped = true
                                }
                            }
                        }
                    },
                    onDragEnd = { hasSwapped = false; touchStartPos = null },
                    onDragCancel = { hasSwapped = false; touchStartPos = null },
                )
            }
            // detectDragGestures only fires once the finger passes the touch slop, so a
            // plain tap never reached the board: select-then-select was impossible and
            // boosters could not be aimed. Taps get their own recogniser.
            .pointerInput(rows, cols, boardMask) {
                detectTapGestures { offset ->
                    val m = boardMetrics(size.width.toFloat(), size.height.toFloat(), rows, cols, gap)
                    if (m.cell <= 0f) return@detectTapGestures
                    val c = ((offset.x - m.originX) / (m.cell + m.gap)).toInt()
                    val r = ((offset.y - m.originY) / (m.cell + m.gap)).toInt()
                    if (r !in 0 until rows || c !in 0 until cols) return@detectTapGestures
                    if (!cellExists(r, c)) return@detectTapGestures
                    onTileClick(Position(r, c))
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val m = boardMetrics(size.width, size.height, rows, cols, gap)
            val cellW = m.cell
            val cellH = m.cell
            val cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx)

            // ── 0. The panel, cut to the exact silhouette of this level ──────
            // Built as the union of one rounded rect per playable cell: neighbouring
            // rects overlap generously, so the non-zero fill rule welds them into a
            // single heart / paw / star outline instead of a square.
            //
            // The overlap has to stay this large. An earlier attempt shaved it down and
            // punched extra holes through the result, and the smooth outline broke up
            // into a row of scalloped blobs — the corner radius is wider than the gap
            // that was left between cells, so the rects stopped merging.
            val pad = m.cell * 0.20f
            val edge = m.cell * 0.085f
            fun silhouette(inset: Float): Path {
                val p = Path()
                for (r in 0 until rows) for (c in 0 until cols) {
                    if (!cellExists(r, c)) continue
                    val l = m.left(c) - inset
                    val t = m.top(r) - inset
                    p.addRoundRect(
                        androidx.compose.ui.geometry.RoundRect(
                            left = l, top = t,
                            right = l + cellW + inset * 2f,
                            bottom = t + cellH + inset * 2f,
                            cornerRadius = CornerRadius(cornerRadiusPx * 1.5f, cornerRadiusPx * 1.5f),
                        )
                    )
                }
                return p
            }
            drawPath(silhouette(pad + edge), theme.panelEdge.copy(alpha = 0.92f))
            drawPath(
                silhouette(pad),
                Brush.verticalGradient(
                    listOf(theme.panelTop, theme.panelBottom),
                    startY = m.top(0), endY = m.top(rows - 1) + cellH,
                ),
            )
            // soft inner sheen along the top of the silhouette
            drawPath(
                silhouette(pad * 0.55f),
                Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.16f), Color.Transparent),
                    startY = m.top(0), endY = m.top(0) + cellH * 2.2f,
                ),
            )

            // ── 0b. Rule the surface into squares ────────────────────────────
            // Hairlines are only drawn where two playable cells meet, so the outer
            // silhouette keeps its clean edge and the board reads as one engraved
            // surface rather than a tray of separate coasters.
            val hair = (strokeThinPx * 0.9f).coerceAtLeast(0.7f)
            val lineDark = Color.Black.copy(alpha = 0.13f)
            val lineLight = Color.White.copy(alpha = 0.16f)
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    if (!cellExists(r, c)) continue
                    val l = m.left(c)
                    val t = m.top(r)
                    if (c + 1 < cols && cellExists(r, c + 1)) {
                        val x = l + cellW
                        drawLine(lineDark, Offset(x, t + cellH * 0.06f), Offset(x, t + cellH * 0.94f), strokeWidth = hair)
                        drawLine(lineLight, Offset(x + hair, t + cellH * 0.06f), Offset(x + hair, t + cellH * 0.94f), strokeWidth = hair)
                    }
                    if (r + 1 < rows && cellExists(r + 1, c)) {
                        val y = t + cellH
                        drawLine(lineDark, Offset(l + cellW * 0.06f, y), Offset(l + cellW * 0.94f, y), strokeWidth = hair)
                        drawLine(lineLight, Offset(l + cellW * 0.06f, y + hair), Offset(l + cellW * 0.94f, y + hair), strokeWidth = hair)
                    }
                }
            }

            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    if (!cellExists(r, c)) continue      // cut-out: draw nothing at all

                    val pos = Position(r, c)
                    val tile = grid[r][c]
                    val isSelected = selectedPos == pos
                    val isTileInvalid = invalidSwapPair != null && (pos == invalidSwapPair.first || pos == invalidSwapPair.second)

                    val shakeX = if (isTileInvalid) (if ((r + c) % 2 == 0) invalidShakeX else -invalidShakeX) else 0f
                    val left = m.left(c) + shakeX
                    val top = m.top(r)

                    // 1. Draw rounded-square blue tile card background for EVERY cell
                    val isEvenCell = (r + c) % 2 == 0
                    val cellBgColor = if (isEvenCell) Color(0x8823194B) else Color(0x772E225C)
                    val cellBorderColor = Color(0x448E75C7)

                    drawRoundRect(
                        color = cellBgColor,
                        topLeft = Offset(left + marginPx, top + marginPx),
                        size = Size(cellW - marginPx * 2, cellH - marginPx * 2),
                        cornerRadius = CornerRadius(cornerRadiusPx * 0.7f, cornerRadiusPx * 0.7f),
                    )
                    drawRoundRect(
                        color = cellBorderColor,
                        topLeft = Offset(left + marginPx, top + marginPx),
                        size = Size(cellW - marginPx * 2, cellH - marginPx * 2),
                        cornerRadius = CornerRadius(cornerRadiusPx * 0.7f, cornerRadiusPx * 0.7f),
                        style = Stroke(width = strokeThinPx),
                    )

                    if (isTileInvalid || isSelected) {
                        drawRoundRect(
                            color = if (isTileInvalid) Color(0x99FF1744) else Color(0x66FFD700),
                            topLeft = Offset(left, top),
                            size = Size(cellW, cellH),
                            cornerRadius = cornerRadius,
                        )
                        drawRoundRect(
                            color = if (isTileInvalid) Color(0xFFFF1744) else Color(0xFFFFD700),
                            topLeft = Offset(left, top),
                            size = Size(cellW, cellH),
                            cornerRadius = cornerRadius,
                            style = Stroke(width = if (isTileInvalid) strokeInvPx else strokeSelPx),
                        )
                    }

                    // 3. The cat
                    if (tile != null) {
                        val animY = tileAnimMap[tile.id]?.value ?: 0f
                        val bmp = when (tile.special) {
                            SpecialEffect.ELECTRO -> bitmapCache[SpecialEffect.ELECTRO]
                            SpecialEffect.HUNTER  -> bitmapCache[SpecialEffect.HUNTER]
                            SpecialEffect.BOMB    -> bitmapCache[SpecialEffect.BOMB]
                            else -> bitmapCache[tile.type]
                        }

                        val seed = r * 7 + c

                        // A solid prop stands *on* the cell — there is no cat to see behind
                        // a cardboard box. Ice and cobwebs are the transparent ones: the cat
                        // inside has to stay readable, because its colour is how you free it.
                        val propHidesCat = when (tile.obstacle) {
                            Obstacle.NONE, Obstacle.ICE, Obstacle.COBWEB -> false
                            else -> true
                        }

                        // A frightened cat hops on the spot; a cat that just got hit through
                        // its ice rattles sideways. Both are per-tile so the board stays calm.
                        val scareHop = if (tile.isScared)
                            -kotlin.math.abs(sin((specialPhase * 4f + seed * 0.7f) * Math.PI.toFloat())) * cellH * 0.12f
                        else 0f

                        val cx = left + cellW / 2f
                        val cy = top + animY + scareHop + cellH / 2f

                        if (!propHidesCat) {
                            // 3a. Super cats get a living aura underneath
                            if (tile.special != SpecialEffect.NONE) {
                                drawSpecialAura(tile.special, cx, cy, cellW, specialPhase, seed)
                            }

                            if (bmp != null) {
                                val breath = if (tile.special == SpecialEffect.NONE) 1f
                                             else specialBreath(tile.special, specialPhase, seed)
                                val side = (cellW - marginPx * 2) * breath
                                drawImage(
                                    image = bmp,
                                    dstOffset = IntOffset((cx - side / 2f).toInt(), (cy - side / 2f).toInt()),
                                    dstSize = IntSize(side.toInt().coerceAtLeast(1), side.toInt().coerceAtLeast(1)),
                                )
                            }

                            // A cucumber next door: the cat clamps its paws over its face, so
                            // its colour is genuinely unreadable until the cucumber is gone.
                            if (tile.isScared) drawScaredMask(cx, cy, cellW, specialPhase, seed)

                            // 3b. Badge on top
                            if (tile.special != SpecialEffect.NONE) {
                                drawSpecialBadge(tile.special, cx, cy, cellW, specialPhase, seed)
                            }
                        }

                        // 4. Props — each one animates in its own way
                        if (tile.obstacle != Obstacle.NONE) {
                            drawBarrier(
                                obstacle = tile.obstacle,
                                obstacleHp = tile.obstacleHp,
                                turnTimer = tile.turnTimer,
                                moveDir = tile.moveDir,
                                phase = specialPhase,
                                punch = hitAnimMap[tile.id]?.value ?: 1f,
                                seed = seed,
                                bitmapCache = bitmapCache,
                                left = left,
                                top = top,
                                cell = cellW,
                                corner = cornerRadius,
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Draws every super cat that has gone off recently. Kept separate from the board
 * canvas so a blast can spill outside the silhouette without being clipped by it.
 */
@Composable
private fun SpecialBlastFx(
    blasts: List<SpecialBlast>,
    rows: Int,
    cols: Int,
    modifier: Modifier = Modifier,
) {
    if (rows == 0 || cols == 0 || blasts.isEmpty()) return

    val density = LocalDensity.current
    val gap = with(density) { BOARD_GAP_DP.dp.toPx() }
    var now by remember { mutableStateOf(0L) }

    LaunchedEffect(blasts.size) {
        while (blasts.isNotEmpty()) {
            withFrameNanos { now = System.currentTimeMillis() }
            if (blasts is MutableList) {
                val current = System.currentTimeMillis()
                (blasts as MutableList<SpecialBlast>).removeAll { current - it.startTime >= BLAST_MS }
            }
        }
    }

    Canvas(modifier = modifier) {
        val m = boardMetrics(size.width, size.height, rows, cols, gap)
        if (m.cell <= 0f) return@Canvas
        blasts.forEach { b ->
            val t = ((now - b.startTime).toFloat() / BLAST_MS)
            if (t in 0f..1f) drawSpecialBlast(b.effect, m, rows, cols, b.row, b.col, t)
        }
    }
}

/**
 * ─────────────────────────────────────────────────────────────────────────────
 *  BARRIERS
 * ─────────────────────────────────────────────────────────────────────────────
 *
 *  A barrier used to be a flat coloured rectangle laid over the cat, which read as
 *  "this cell is broken" rather than "there is something here to break". Each kind
 *  is now a small object with its own silhouette, so a glance tells the player what
 *  is in the way — and the cat behind stays partly visible, which keeps the board
 *  legible while barriers are still standing.
 */
internal fun DrawScope.drawBarrier(
    obstacle: Obstacle,
    obstacleHp: Int,
    turnTimer: Int,
    moveDir: Int,
    phase: Float,
    /** 1f at rest; briefly larger right after this prop was damaged. */
    punch: Float = 1f,
    seed: Int,
    bitmapCache: Map<Any, ImageBitmap>,
    left: Float,
    top: Float,
    cell: Float,
    corner: CornerRadius,
) {
    val cx = left + cell / 2f
    val cy = top + cell / 2f
    val tau = (Math.PI * 2).toFloat()

    /** Every prop sprite is drawn the same way; only the little transform differs. */
    fun sprite(key: Any, scale: Float = 0.92f, dx: Float = 0f, dy: Float = 0f, spin: Float = 0f) {
        val bmp = bitmapCache[key] ?: return
        val side = cell * scale * punch
        withTransform({ if (spin != 0f) rotate(degrees = spin, pivot = Offset(cx + dx, cy + dy)) }) {
            drawImage(
                image = bmp,
                dstOffset = IntOffset((cx + dx - side / 2f).toInt(), (cy + dy - side / 2f).toInt()),
                dstSize = IntSize(side.toInt().coerceAtLeast(1), side.toInt().coerceAtLeast(1)),
            )
        }
    }

    /** A soft shadow so a prop sits on the board instead of floating over it. */
    fun groundShadow(width: Float = 0.62f) {
        drawOval(
            Brush.radialGradient(
                listOf(Color.Black.copy(alpha = 0.30f), Color.Transparent),
                center = Offset(cx, cy + cell * 0.40f), radius = cell * width * 0.6f,
            ),
            topLeft = Offset(cx - cell * width / 2f, cy + cell * 0.30f),
            size = Size(cell * width, cell * 0.18f),
        )
    }

    when (obstacle) {
        Obstacle.NONE -> Unit

        // 📦 Three stages, so the player can count the hits left without a health bar:
        // ribboned gift → sealed box → burst-open box.
        Obstacle.CARDBOARD_BOX -> {
            val key = when (obstacleHp) {
                3 -> "BOX_3"
                2 -> "BOX_2"
                else -> "BOX_1"
            }
            // The last hit leaves it visibly unsteady, wobbling on its corner.
            val wobble = if (obstacleHp <= 1) sin(phase * tau * 2f + seed) * 3.5f else 0f
            groundShadow()
            sprite(key, scale = 0.94f, spin = wobble)
        }

        // 🥒 Sits perfectly still, then twitches — which is the whole joke.
        Obstacle.SCARY_CUCUMBER -> {
            val beat = ((phase * 2f + seed * 0.13f) % 1f)
            val jolt = if (beat > 0.85f) sin((beat - 0.85f) / 0.15f * tau * 3f) * cell * 0.05f else 0f
            drawCircle(
                Brush.radialGradient(
                    listOf(Color(0xFF7CB342).copy(alpha = 0.35f), Color.Transparent),
                    center = Offset(cx, cy), radius = cell * 0.55f,
                ),
                radius = cell * 0.55f, center = Offset(cx, cy),
            )
            groundShadow(0.45f)
            sprite(Obstacle.SCARY_CUCUMBER, scale = 0.86f, dx = jolt)
        }

        // 🤖 Leans into its heading and trails a little dust, so which way it is about
        // to trundle is obvious before it moves.
        Obstacle.ROOMBA -> {
            val hover = sin(phase * tau + seed * 0.4f) * cell * 0.02f
            groundShadow(0.66f)
            sprite(Obstacle.ROOMBA, scale = 0.9f, dy = hover)

            val (dr, dc) = when (moveDir.mod(4)) {
                0 -> 0f to 1f
                1 -> 1f to 0f
                2 -> 0f to -1f
                else -> -1f to 0f
            }
            val reach = cell * 0.30f
            val tipX = cx + dc * reach
            val tipY = cy + dr * reach
            val glow = 0.45f + 0.35f * sin(phase * tau * 2f)
            drawCircle(Color(0xFF4FC3F7).copy(alpha = glow), cell * 0.07f, Offset(tipX, tipY))
            // three dust puffs behind it
            repeat(3) { i ->
                val back = cell * (0.28f + i * 0.10f)
                val a = ((phase * 2f + i * 0.3f) % 1f)
                drawCircle(
                    Color.White.copy(alpha = (1f - a) * 0.28f),
                    cell * (0.04f + a * 0.05f),
                    Offset(cx - dc * back, cy - dr * back),
                )
            }
        }

        // 🦜 Rocks on its perch and puffs a speech bubble as its turn comes round.
        Obstacle.CHATTY_PARROT -> {
            val rock = sin(phase * tau * 1.5f + seed * 0.3f) * 4f
            groundShadow(0.5f)
            sprite(Obstacle.CHATTY_PARROT, scale = 0.9f, spin = rock)
            if (turnTimer <= 1) {
                val pop = ((phase * 3f) % 1f)
                val r = cell * (0.10f + pop * 0.10f)
                drawCircle(Color.White.copy(alpha = (1f - pop) * 0.85f), r, Offset(cx + cell * 0.30f, cy - cell * 0.32f))
                drawCircle(Color(0xFF29B6F6).copy(alpha = (1f - pop) * 0.9f), r, Offset(cx + cell * 0.30f, cy - cell * 0.32f), style = Stroke(width = cell * 0.025f))
            }
            // Two pips of health, so it is clear this one takes a second hit.
            repeat(2) { i ->
                val filled = i < obstacleHp
                drawCircle(
                    if (filled) Color(0xFF66BB6A) else Color(0x55000000),
                    cell * 0.045f,
                    Offset(cx - cell * 0.08f + i * cell * 0.16f, top + cell * 0.10f),
                )
            }
        }

        // 🐶 The countdown is the whole mechanic, so it is big, centred over its head,
        // and turns red and pulses on the last turn.
        Obstacle.DOG -> {
            val urgent = turnTimer <= 1
            val bounce = if (urgent) -kotlin.math.abs(sin(phase * tau * 3f)) * cell * 0.06f
                         else sin(phase * tau + seed * 0.2f) * cell * 0.015f
            groundShadow(0.6f)
            sprite(Obstacle.DOG, scale = 0.92f, dy = bounce)

            val badgeR = cell * (if (urgent) 0.20f + 0.02f * sin(phase * tau * 4f) else 0.18f)
            val badgeC = Offset(cx + cell * 0.28f, top + cell * 0.20f)
            if (urgent) {
                drawCircle(Color(0xFFFF1744).copy(alpha = 0.35f), badgeR * 1.9f, badgeC)
            }
            drawCircle(if (urgent) Color(0xFFFF1744) else Color(0xFF37474F), badgeR, badgeC)
            drawCircle(Color.White.copy(alpha = 0.9f), badgeR, badgeC, style = Stroke(width = cell * 0.025f))
            drawTimerDigit(turnTimer.coerceIn(0, 9), badgeC.x, badgeC.y, badgeR * 1.15f)
        }

        // 🧊 The cat inside is drawn underneath; the shell goes on top and cracks as it
        // takes damage, so the player can see the next hit will free the cat.
        Obstacle.ICE -> {
            drawRoundRect(
                Brush.linearGradient(
                    listOf(Color(0xB3E3F7FF), Color(0x80A7DAF0)),
                    start = Offset(left, top), end = Offset(left + cell, top + cell),
                ),
                topLeft = Offset(left, top), size = Size(cell, cell), cornerRadius = corner,
            )
            // A slow glint travels across the surface.
            val g = ((phase + seed * 0.11f) % 1f)
            drawLine(
                Color.White.copy(alpha = 0.45f * sin(g * Math.PI.toFloat())),
                Offset(left + cell * (g * 1.4f - 0.2f), top),
                Offset(left + cell * (g * 1.4f - 0.5f), top + cell),
                strokeWidth = cell * 0.16f,
            )
            val cr = Color.White.copy(alpha = 0.9f)
            drawLine(cr, Offset(left + cell * 0.20f, top + cell * 0.15f), Offset(left + cell * 0.52f, top + cell * 0.48f), strokeWidth = cell * 0.05f)
            drawLine(cr, Offset(left + cell * 0.52f, top + cell * 0.48f), Offset(left + cell * 0.38f, top + cell * 0.86f), strokeWidth = cell * 0.04f)
            drawLine(cr, Offset(left + cell * 0.52f, top + cell * 0.48f), Offset(left + cell * 0.88f, top + cell * 0.62f), strokeWidth = cell * 0.04f)
            if (obstacleHp <= 1) {
                // Cracked: one hit from thawing.
                val crack = Color.White.copy(alpha = 0.95f)
                drawLine(crack, Offset(left + cell * 0.10f, top + cell * 0.70f), Offset(left + cell * 0.46f, top + cell * 0.52f), strokeWidth = cell * 0.035f)
                drawLine(crack, Offset(left + cell * 0.62f, top + cell * 0.12f), Offset(left + cell * 0.50f, top + cell * 0.46f), strokeWidth = cell * 0.035f)
                drawLine(crack, Offset(left + cell * 0.72f, top + cell * 0.88f), Offset(left + cell * 0.56f, top + cell * 0.58f), strokeWidth = cell * 0.03f)
            }
            drawRoundRect(
                Color.White.copy(alpha = 0.9f), topLeft = Offset(left, top),
                size = Size(cell, cell), cornerRadius = corner, style = Stroke(width = cell * 0.055f),
            )
        }

        Obstacle.YARN_BALL -> {
            val r = cell * 0.40f
            val spin = phase * 90f + seed * 20f
            drawCircle(Color(0xFFF48FB1), r, Offset(cx, cy))
            withTransform({ rotate(degrees = spin, pivot = Offset(cx, cy)) }) {
                repeat(3) { i ->
                    drawArc(
                        color = Color(0xFFEC5C90).copy(alpha = 0.8f),
                        startAngle = i * 120f, sweepAngle = 90f, useCenter = false,
                        topLeft = Offset(cx - r * (0.9f - i * 0.22f), cy - r * (0.9f - i * 0.22f)),
                        size = Size(r * 2 * (0.9f - i * 0.22f), r * 2 * (0.9f - i * 0.22f)),
                        style = Stroke(width = cell * 0.045f),
                    )
                }
            }
        }

        Obstacle.COBWEB -> {
            val r = cell * 0.48f
            val col = Color.White.copy(alpha = 0.8f)
            val sway = sin(phase * tau + seed * 0.5f) * 3f
            withTransform({ rotate(degrees = sway, pivot = Offset(cx, cy)) }) {
                for (i in 0 until 8) {
                    val a = i * 45f * (Math.PI / 180f)
                    drawLine(col, Offset(cx, cy), Offset(cx + cos(a).toFloat() * r, cy + sin(a).toFloat() * r), strokeWidth = cell * 0.03f)
                }
                for (ring in 1..3) {
                    val rr = r * ring / 3.4f
                    drawCircle(col.copy(alpha = 0.5f), rr, Offset(cx, cy), style = Stroke(width = cell * 0.022f))
                }
            }
        }
    }
}

/**
 * The dog's countdown, drawn as seven-segment strokes.
 *
 * A Canvas cannot lay out text without a measurer, and pulling one in for a single
 * digit would mean threading it through every draw call. Two digits are all this
 * ever needs to show, so they are drawn directly.
 */
private fun DrawScope.drawTimerDigit(digit: Int, cx: Float, cy: Float, size: Float) {
    val w = size * 0.55f
    val h = size * 0.9f
    val sw = size * 0.20f
    val col = Color.White
    val l = cx - w / 2f
    val r = cx + w / 2f
    val t = cy - h / 2f
    val b = cy + h / 2f
    val mid = cy

    fun seg(x1: Float, y1: Float, x2: Float, y2: Float) =
        drawLine(col, Offset(x1, y1), Offset(x2, y2), strokeWidth = sw, cap = StrokeCap.Round)

    // top, top-left, top-right, middle, bottom-left, bottom-right, bottom
    val on = when (digit) {
        0 -> booleanArrayOf(true, true, true, false, true, true, true)
        1 -> booleanArrayOf(false, false, true, false, false, true, false)
        2 -> booleanArrayOf(true, false, true, true, true, false, true)
        3 -> booleanArrayOf(true, false, true, true, false, true, true)
        4 -> booleanArrayOf(false, true, true, true, false, true, false)
        5 -> booleanArrayOf(true, true, false, true, false, true, true)
        6 -> booleanArrayOf(true, true, false, true, true, true, true)
        7 -> booleanArrayOf(true, false, true, false, false, true, false)
        8 -> booleanArrayOf(true, true, true, true, true, true, true)
        else -> booleanArrayOf(true, true, true, true, false, true, true)
    }
    if (on[0]) seg(l, t, r, t)
    if (on[1]) seg(l, t, l, mid)
    if (on[2]) seg(r, t, r, mid)
    if (on[3]) seg(l, mid, r, mid)
    if (on[4]) seg(l, mid, l, b)
    if (on[5]) seg(r, mid, r, b)
    if (on[6]) seg(l, b, r, b)
}

/**
 * A cat hiding from a cucumber: two paws over the eyes and a wide-eyed sweat drop.
 * The point is that the colour underneath becomes genuinely unreadable — that is the
 * mechanic, not just decoration.
 */
private fun DrawScope.drawScaredMask(cx: Float, cy: Float, cell: Float, phase: Float, seed: Int) {
    val tau = (Math.PI * 2).toFloat()
    drawRoundRect(
        Brush.verticalGradient(listOf(Color(0xE6455A64), Color(0xE6263238))),
        topLeft = Offset(cx - cell * 0.34f, cy - cell * 0.34f),
        size = Size(cell * 0.68f, cell * 0.68f),
        cornerRadius = CornerRadius(cell * 0.22f, cell * 0.22f),
    )
    // two wide eyes
    listOf(-1f, 1f).forEach { s ->
        val ex = cx + s * cell * 0.13f
        val ey = cy - cell * 0.04f
        drawCircle(Color.White, cell * 0.085f, Offset(ex, ey))
        val jitter = sin(phase * tau * 5f + seed + s) * cell * 0.015f
        drawCircle(Color(0xFF212121), cell * 0.042f, Offset(ex + jitter, ey))
    }
    // sweat drop
    val d = ((phase * 1.5f + seed * 0.2f) % 1f)
    drawCircle(
        Color(0xFF4FC3F7).copy(alpha = (1f - d) * 0.9f),
        cell * 0.05f,
        Offset(cx + cell * 0.24f, cy - cell * 0.18f + d * cell * 0.30f),
    )
    // mouth
    drawArc(
        color = Color(0xFFFFCDD2), startAngle = 20f, sweepAngle = 140f, useCenter = true,
        topLeft = Offset(cx - cell * 0.07f, cy + cell * 0.08f),
        size = Size(cell * 0.14f, cell * 0.13f),
    )
}

private fun tileDrawableRes(type: TileType): Int = when (type) {
    TileType.GINGER -> R.drawable.cat_ginger
    TileType.WHITE  -> R.drawable.cat_white
    TileType.BLACK  -> R.drawable.cat_black
    TileType.GRAY   -> R.drawable.cat_gray
    TileType.TABBY  -> R.drawable.cat_tabby
}

// ─── CAT COLLECT ANIMATION ───────────────────────────────────────────────────

private data class ActiveExplosionData(
    val id: Long,
    val positions: Set<Position>,
    val types: Map<Position, TileType> = emptyMap(),
    val startTime: Long = System.currentTimeMillis(),
)

private const val COLLECT_ANIM_MS = 460

/** Tint used for the glow and confetti of each breed, so a match reads as "that cat". */
private fun tintFor(type: TileType?): Color = when (type) {
    TileType.GINGER -> Color(0xFFFF9A3D)
    TileType.WHITE  -> Color(0xFFFFF3DA)
    TileType.BLACK  -> Color(0xFFB98BE0)
    TileType.GRAY   -> Color(0xFF9FC6E8)
    TileType.TABBY  -> Color(0xFFFFD45E)
    else            -> Color(0xFFFFE082)
}

/**
 * Runs over [COLLECT_ANIM_MS] in two beats:
 *
 *  1. **Squash & pop** (first ~25%) — the cat swells and tilts, a warm glow blooms
 *     behind it. This is the "gotcha" beat that makes the match feel earned.
 *  2. **Spin away** (rest) — it spins, lifts slightly and shrinks to nothing while a
 *     shockwave ring races outwards and paw prints, stars and hearts fly off under
 *     gravity, tinted to the breed that was collected.
 *
 * The cleared cats keep being drawn here after the engine has already wiped them from
 * the grid, which is why [ActiveExplosionData] carries their types.
 */
@Composable
private fun CatCollectFx(
    explosions: List<ActiveExplosionData>,
    rows: Int,
    cols: Int,
    modifier: Modifier = Modifier,
) {
    if (rows == 0 || cols == 0 || explosions.isEmpty()) return

    val bitmapCache = rememberCatBitmapCache()
    val burst = explosions.lastOrNull() ?: return
    val progress = remember { androidx.compose.animation.core.Animatable(0f) }
    val density = LocalDensity.current
    val gap = with(density) { BOARD_GAP_DP.dp.toPx() }

    LaunchedEffect(burst.id) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = COLLECT_ANIM_MS, easing = LinearEasing),
        )
    }

    val t = progress.value
    if (t >= 1f) return

    Canvas(modifier = modifier) {
        val m = boardMetrics(size.width, size.height, rows, cols, gap)
        if (m.cell <= 0f) return@Canvas

        burst.positions.forEachIndexed { index, pos ->
            // Stagger neighbouring tiles a touch so a five-in-a-row ripples instead of
            // popping as one flat block.
            val local = ((t - index * 0.035f) / (1f - index * 0.035f).coerceAtLeast(0.4f))
                .coerceIn(0f, 1f)
            if (local <= 0f) return@forEachIndexed

            val cx = m.centerX(pos.col)
            val cy = m.centerY(pos.row)
            val type = burst.types[pos]
            val sprite = type?.let { bitmapCache[it] }
            drawCollectedCat(cx, cy, m.cell, local, type, sprite, index)
        }
    }
}

private fun DrawScope.drawCollectedCat(
    cx: Float,
    cy: Float,
    cell: Float,
    t: Float,
    type: TileType?,
    sprite: ImageBitmap?,
    seed: Int,
) {
    val tint = tintFor(type)
    val popEnd = 0.25f

    // ── glow bloom ─────────────────────────────────────────────────────────
    val glowT = (t / 0.55f).coerceIn(0f, 1f)
    val glowAlpha = (1f - glowT) * 0.55f
    if (glowAlpha > 0.01f) {
        drawCircle(
            color = tint.copy(alpha = glowAlpha),
            radius = cell * (0.35f + glowT * 0.55f),
            center = Offset(cx, cy),
        )
    }

    // ── shockwave ring ─────────────────────────────────────────────────────
    val ringT = (t / 0.6f).coerceIn(0f, 1f)
    if (ringT < 1f) {
        drawCircle(
            color = Color.White.copy(alpha = (1f - ringT) * 0.8f),
            radius = cell * (0.25f + ringT * 0.85f),
            center = Offset(cx, cy),
            style = Stroke(width = (cell * 0.09f) * (1f - ringT)),
        )
    }

    // ── the cat itself: squash, then spin away ─────────────────────────────
    if (sprite != null && t < 0.92f) {
        val scale: Float
        val spin: Float
        val lift: Float
        if (t < popEnd) {
            val k = t / popEnd
            scale = 1f + 0.38f * sin(k * Math.PI).toFloat()
            spin = -10f * k
            lift = 0f
        } else {
            val k = (t - popEnd) / (1f - popEnd)
            scale = (1f - k) * 1.12f
            spin = -10f + 220f * k
            lift = -cell * 0.42f * k
        }
        val alpha = (1f - ((t - popEnd) / (1f - popEnd)).coerceIn(0f, 1f) * 0.9f).coerceIn(0f, 1f)
        if (scale > 0.02f) {
            val side = cell * 0.94f * scale
            withTransform({ rotate(degrees = spin, pivot = Offset(cx, cy + lift)) }) {
                drawImage(
                    image = sprite,
                    dstOffset = IntOffset((cx - side / 2f).toInt(), (cy + lift - side / 2f).toInt()),
                    dstSize = IntSize(side.toInt().coerceAtLeast(1), side.toInt().coerceAtLeast(1)),
                    alpha = alpha,
                )
            }
        }
    }

    // ── confetti: paw prints, stars and hearts ─────────────────────────────
    val n = 7
    val gravity = cell * 2.6f
    for (i in 0 until n) {
        val ang = ((i * 360f / n) + seed * 23f) * (Math.PI / 180f)
        val speed = cell * (1.5f + ((i + seed) % 3) * 0.35f)
        val px = cx + cos(ang).toFloat() * speed * t
        val py = cy + sin(ang).toFloat() * speed * t + gravity * t * t * 0.5f
        val a = (1f - t).coerceIn(0f, 1f)
        if (a <= 0.02f) continue
        val s = cell * 0.16f * (1f - t * 0.35f)
        val spin = t * 320f + i * 40f
        withTransform({ rotate(degrees = spin, pivot = Offset(px, py)) }) {
            when ((i + seed) % 3) {
                0 -> drawPawMark(px, py, s, tint.copy(alpha = a))
                1 -> drawSparkMark(px, py, s * 1.15f, Color.White.copy(alpha = a))
                else -> drawHeartMark(px, py, s, Color(0xFFFF6E8A).copy(alpha = a))
            }
        }
    }
}

private fun DrawScope.drawPawMark(cx: Float, cy: Float, s: Float, color: Color) {
    drawOval(color, Offset(cx - s * 0.5f, cy - s * 0.18f), Size(s, s * 0.82f))
    for (k in -1..1) {
        drawCircle(color, s * 0.22f, Offset(cx + k * s * 0.36f, cy - s * 0.46f + kotlin.math.abs(k) * s * 0.1f))
    }
}

private fun DrawScope.drawSparkMark(cx: Float, cy: Float, s: Float, color: Color) {
    val p = Path().apply {
        moveTo(cx, cy - s)
        quadraticTo(cx + s * 0.18f, cy - s * 0.18f, cx + s, cy)
        quadraticTo(cx + s * 0.18f, cy + s * 0.18f, cx, cy + s)
        quadraticTo(cx - s * 0.18f, cy + s * 0.18f, cx - s, cy)
        quadraticTo(cx - s * 0.18f, cy - s * 0.18f, cx, cy - s)
        close()
    }
    drawPath(p, color)
}

private fun DrawScope.drawHeartMark(cx: Float, cy: Float, s: Float, color: Color) {
    drawCircle(color, s * 0.34f, Offset(cx - s * 0.30f, cy - s * 0.20f))
    drawCircle(color, s * 0.34f, Offset(cx + s * 0.30f, cy - s * 0.20f))
    val p = Path().apply {
        moveTo(cx - s * 0.62f, cy - s * 0.10f)
        lineTo(cx + s * 0.62f, cy - s * 0.10f)
        lineTo(cx, cy + s * 0.72f)
        close()
    }
    drawPath(p, color)
}

// ─── BOOSTERS ────────────────────────────────────────────────────────────────

/**
 * The boosters used to sit on a cream tray that competed with the board for
 * attention. They now float free over the scenery: each one is a round badge with
 * a soft rim, its own pastel colour and a count bubble, so the row reads as four
 * friendly toys rather than a strip of UI.
 */
@Composable
private fun BoosterBar(
    pawCount: Int,
    scissorsCount: Int,
    tunaCount: Int,
    catnipCount: Int,
    activeBooster: BoosterType?,
    onBoosterClick: (BoosterType) -> Unit,
) {
    val lang = com.example.catsmatch_3meowquest.data.LanguageManager
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom,
    ) {
        BoosterBadge(
            iconRes = R.drawable.btn_paw,
            label = lang.get("booster_paw"),
            count = pawCount,
            tint = Color(0xFFFF8FB6),
            tintDark = Color(0xFFD81B60),
            selected = activeBooster == BoosterType.PAW,
        ) { onBoosterClick(BoosterType.PAW) }

        BoosterBadge(
            iconRes = R.drawable.btn_scissors,
            label = lang.get("booster_scissors"),
            count = scissorsCount,
            tint = Color(0xFFFFB877),
            tintDark = Color(0xFFE65100),
            selected = activeBooster == BoosterType.SCISSORS,
        ) { onBoosterClick(BoosterType.SCISSORS) }

        BoosterBadge(
            iconRes = R.drawable.btn_tuna,
            label = lang.get("booster_tuna"),
            count = tunaCount,
            tint = Color(0xFF7FD3F0),
            tintDark = Color(0xFF0277BD),
            selected = activeBooster == BoosterType.TUNA,
        ) { onBoosterClick(BoosterType.TUNA) }

        BoosterBadge(
            iconRes = R.drawable.btn_catnip,
            label = lang.get("booster_catnip"),
            count = catnipCount,
            tint = Color(0xFF9BE39B),
            tintDark = Color(0xFF2E7D32),
            selected = activeBooster == BoosterType.CATNIP,
        ) { onBoosterClick(BoosterType.CATNIP) }
    }
}

@Composable
private fun BoosterBadge(
    iconRes: Int,
    label: String,
    count: Int,
    tint: Color,
    tintDark: Color,
    selected: Boolean,
    onClick: () -> Unit,
) {
    // A selected booster breathes, so the player can see the game is waiting for
    // them to pick a target.
    val pulse = rememberInfiniteTransition(label = "booster_$label")
    val breathe by pulse.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing)),
        label = "breathe",
    )
    val lift = if (selected) (4 + 3 * kotlin.math.sin(breathe * 6.283f)).dp else 0.dp
    val empty = count <= 0

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(bottom = lift),
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Box(
                modifier = Modifier
                    .size(if (selected) 66.dp else 60.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = 0.95f), Color.White.copy(alpha = 0.72f))
                        )
                    )
                    .padding(3.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            if (empty) listOf(Color(0xFFD8D2CB), Color(0xFFAFA79F))
                            else listOf(tint, tintDark)
                        )
                    )
                    .clickable(enabled = !empty, onClick = onClick),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(id = iconRes),
                    contentDescription = label,
                    modifier = Modifier.size(if (selected) 38.dp else 34.dp),
                    contentScale = ContentScale.Fit,
                    alpha = if (empty) 0.55f else 1f,
                )
            }

            Box(
                modifier = Modifier
                    .size(23.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(if (empty) Color(0xFF9E9E9E) else Color(0xFFFF3D6E)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = count.toString(),
                    fontSize = 11.sp,
                    color = Color.White,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Black,
                )
            }
        }

        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            fontSize = 10.5.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Black,
            color = Color.White,
            style = MaterialTheme.typography.labelSmall.copy(
                shadow = androidx.compose.ui.graphics.Shadow(
                    color = Color(0xCC000000),
                    offset = Offset(0f, 2f),
                    blurRadius = 5f,
                ),
            ),
        )
    }
}

// ─── DIALOG OVERLAYS ─────────────────────────────────────────────────────────

@Composable
fun PauseMenuDialog(
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onMap: () -> Unit,
    onMainMenu: () -> Unit,
) {
    var showSettings by remember { mutableStateOf(false) }

    val musicEnabled by com.example.catsmatch_3meowquest.audio.MusicManager.musicEnabled.collectAsState()
    val sfxEnabled by com.example.catsmatch_3meowquest.audio.SoundManager.sfxEnabled.collectAsState()
    val vibrationEnabled by com.example.catsmatch_3meowquest.audio.VibrationManager.vibrationEnabled.collectAsState()
    val currentLang by com.example.catsmatch_3meowquest.data.LanguageManager.currentLanguage.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.75f)),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .clip(RoundedCornerShape(24.dp))
                .background(BackgroundSurface)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = if (showSettings) com.example.catsmatch_3meowquest.data.LanguageManager.get("settings") else com.example.catsmatch_3meowquest.data.LanguageManager.get("pause"),
                style = MaterialTheme.typography.headlineLarge,
                color = NeonGold,
            )

            if (!showSettings) {
                GlowButton(com.example.catsmatch_3meowquest.data.LanguageManager.get("resume"), NeonGreen, Modifier.fillMaxWidth().height(48.dp)) { onResume() }
                GlowButton(com.example.catsmatch_3meowquest.data.LanguageManager.get("settings_btn"), NeonGold, Modifier.fillMaxWidth().height(48.dp)) { showSettings = true }
                GlowButton(com.example.catsmatch_3meowquest.data.LanguageManager.get("restart"), NeonBlue, Modifier.fillMaxWidth().height(48.dp)) { onRestart() }
                GlowButton(com.example.catsmatch_3meowquest.data.LanguageManager.get("map_btn"), NeonPurple, Modifier.fillMaxWidth().height(48.dp)) { onMap() }
                GlowButton(com.example.catsmatch_3meowquest.data.LanguageManager.get("main_menu"), NeonPink, Modifier.fillMaxWidth().height(48.dp)) { onMainMenu() }
            } else {
                // In-Game Settings Panel
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    PauseSettingsToggle(
                        label = com.example.catsmatch_3meowquest.data.LanguageManager.get("music_setting"),
                        checked = musicEnabled,
                        onCheckedChange = { com.example.catsmatch_3meowquest.audio.MusicManager.setEnabled(it) },
                    )
                    PauseSettingsToggle(
                        label = com.example.catsmatch_3meowquest.data.LanguageManager.get("sound_effects"),
                        checked = sfxEnabled,
                        onCheckedChange = { com.example.catsmatch_3meowquest.audio.SoundManager.setEnabled(it) },
                    )
                    PauseSettingsToggle(
                        label = com.example.catsmatch_3meowquest.data.LanguageManager.get("vibration"),
                        checked = vibrationEnabled,
                        onCheckedChange = { com.example.catsmatch_3meowquest.audio.VibrationManager.setEnabled(it) },
                    )

                    Text(
                        text = com.example.catsmatch_3meowquest.data.LanguageManager.get("language"),
                        color = TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        PauseLangButton("🇺🇦 UA", currentLang == com.example.catsmatch_3meowquest.data.AppLanguage.UA) {
                            com.example.catsmatch_3meowquest.data.LanguageManager.setLanguage(com.example.catsmatch_3meowquest.data.AppLanguage.UA)
                        }
                        PauseLangButton("🇷🇺 RU", currentLang == com.example.catsmatch_3meowquest.data.AppLanguage.RU) {
                            com.example.catsmatch_3meowquest.data.LanguageManager.setLanguage(com.example.catsmatch_3meowquest.data.AppLanguage.RU)
                        }
                        PauseLangButton("🇬🇧 EN", currentLang == com.example.catsmatch_3meowquest.data.AppLanguage.EN) {
                            com.example.catsmatch_3meowquest.data.LanguageManager.setLanguage(com.example.catsmatch_3meowquest.data.AppLanguage.EN)
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    GlowButton(LanguageManager.get("game.back", "⬅ Назад"), NeonBlue, Modifier.fillMaxWidth().height(44.dp)) { showSettings = false }
                }
            }
        }
    }
}

@Composable
private fun PauseSettingsToggle(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, color = TextPrimary, fontSize = 13.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
        androidx.compose.material3.Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Composable
private fun PauseLangButton(label: String, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) NeonGold else GlassTint)
            .border(1.5.dp, if (isSelected) NeonGold else Color.Gray, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (isSelected) Color.Black else TextPrimary,
            fontSize = 11.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
        )
    }
}

@Composable
fun WinDialog(
    score: Int, stars: Int,
    onNext: () -> Unit, onRetry: () -> Unit, onMenu: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.75f)),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(24.dp))
                .background(BackgroundSurface)
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(com.example.catsmatch_3meowquest.data.LanguageManager.get("win_title"), style = MaterialTheme.typography.headlineMedium, color = NeonGold)
            Text(text = "⭐".repeat(stars), fontSize = 36.sp)
            Text("${com.example.catsmatch_3meowquest.data.LanguageManager.get("score")}: $score", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            GlowButton(com.example.catsmatch_3meowquest.data.LanguageManager.get("next_level"), NeonGreen, Modifier.fillMaxWidth().height(52.dp)) { onNext() }
            GlowButton(com.example.catsmatch_3meowquest.data.LanguageManager.get("replay"),     NeonBlue,  Modifier.fillMaxWidth().height(48.dp)) { onRetry() }
            GlowButton(com.example.catsmatch_3meowquest.data.LanguageManager.get("map_btn"),    NeonPurple,Modifier.fillMaxWidth().height(48.dp)) { onMenu() }
        }
    }
}

@Composable
fun LoseDialog(
    onAddMoves: () -> Unit,
    onRetry: () -> Unit,
    onMenu: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.75f)),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(24.dp))
                .background(BackgroundSurface)
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(com.example.catsmatch_3meowquest.data.LanguageManager.get("lose_title"), style = MaterialTheme.typography.headlineLarge, color = NeonRed)
            GlowButton(com.example.catsmatch_3meowquest.data.LanguageManager.get("add_moves"), NeonGold,   Modifier.fillMaxWidth().height(52.dp)) { onAddMoves() }
            GlowButton(com.example.catsmatch_3meowquest.data.LanguageManager.get("restart"),   NeonBlue,   Modifier.fillMaxWidth().height(48.dp)) { onRetry() }
            GlowButton(com.example.catsmatch_3meowquest.data.LanguageManager.get("map_btn"),   NeonPurple, Modifier.fillMaxWidth().height(48.dp)) { onMenu() }
        }
    }
}

fun calculateStars(movesLeft: Int, totalMoves: Int): Int {
    val total = totalMoves.coerceAtLeast(1)
    val remainingRatio = movesLeft.toFloat() / total

    return when {
        remainingRatio >= 0.45f || movesLeft >= 12 -> 3 // Fast completion with >= 45% moves remaining -> 3 Stars ⭐⭐⭐!
        remainingRatio >= 0.20f || movesLeft >= 5  -> 2 // Medium completion with >= 20% moves remaining -> 2 Stars ⭐⭐!
        else -> 1                                       // Completed near last move -> 1 Star ⭐!
    }
}

@Composable
fun FpsCounter(modifier: Modifier = Modifier) {
    var fps by remember { mutableStateOf(60) }
    var lastTime by remember { mutableStateOf(System.nanoTime()) }
    var frameCount by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            androidx.compose.runtime.withFrameNanos { frameTime ->
                frameCount++
                val delta = frameTime - lastTime
                if (delta >= 1_000_000_000L) {
                    fps = ((frameCount * 1_000_000_000L) / delta).toInt()
                    frameCount = 0
                    lastTime = frameTime
                }
            }
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xCC000000))
            .border(
                width = 1.dp,
                color = when {
                    fps >= 55 -> Color(0xFF00E676)
                    fps >= 30 -> Color(0xFFFFD600)
                    else      -> Color(0xFFFF1744)
                },
                shape = RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "⚡ $fps FPS",
            color = when {
                fps >= 55 -> Color(0xFF00E676)
                fps >= 30 -> Color(0xFFFFD600)
                else      -> Color(0xFFFF1744)
            },
            fontSize = 11.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
        )
    }
}
