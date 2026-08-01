package com.example.catsmatch_3meowquest.ui.screens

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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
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

    var showWinDialog  by remember { mutableStateOf(false) }
    var showLoseDialog by remember { mutableStateOf(false) }
    var shakeTrigger   by remember { mutableStateOf(0f) }
    var invalidSwapPair by remember { mutableStateOf<Pair<Position, Position>?>(null) }

    val activeExplosions = remember { mutableStateListOf<ActiveExplosionData>() }

    LaunchedEffect(levelId) {
        viewModel.resume()
        viewModel.startNewGame(levelId)
    }

    var showDeadlockToast by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.gameEvents.collect { event ->
            when (event) {
                is GameEvent.Win          -> showWinDialog  = true
                is GameEvent.Lose         -> showLoseDialog = true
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
                    activeExplosions.add(ActiveExplosionData(id = System.currentTimeMillis(), positions = event.positions))
                    com.example.catsmatch_3meowquest.audio.SoundManager.play("match")
                    com.example.catsmatch_3meowquest.audio.VibrationManager.vibrateMatch()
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
        // Backdrop image — bright sky home theme
        Image(
            painter = painterResource(id = R.drawable.bg_home),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )

        // Real-Time 60/120 FPS Counter in corner
        FpsCounter(
            modifier = Modifier
                .statusBarsPadding()
                .padding(top = 6.dp, start = 8.dp)
                .align(Alignment.TopStart)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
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
                        text = "✨ Нажмите на котика на поле!",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.Black,
                    )
                    Text(
                        text = "✕ Отмена",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.Black,
                        modifier = Modifier.clickable { viewModel.cancelBooster() },
                    )
                }
            }

            // ─── Board inside Golden Frame ─────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.96f)
                    .aspectRatio(1.0f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF909FE1), Color(0xFF7E8EC8))
                        )
                    )
                    .border(
                        width = 3.dp,
                        color = Color(0xFFE5EDFF),
                        shape = RoundedCornerShape(22.dp),
                    )
                    .padding(6.dp)
                    .background(Color(0x44FFFFFF), RoundedCornerShape(18.dp))
                    .padding(5.dp),
            ) {
                if (state.grid.isNotEmpty()) {
                    GameBoardCanvas(
                        grid            = state.grid,
                        selectedPos     = state.selectedPos,
                        invalidSwapPair = invalidSwapPair,
                        onTileClick     = { pos -> viewModel.onTileSelected(pos) },
                        modifier        = Modifier.fillMaxSize(),
                    )

                    // 60 FPS Particle Explosion Canvas Overlay
                    SmoothParticleCanvas(
                        explosions = activeExplosions,
                        rows       = state.grid.size,
                        cols       = if (state.grid.isNotEmpty()) state.grid[0].size else 0,
                        modifier   = Modifier.fillMaxSize(),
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
            LaunchedEffect(Unit) {
                com.example.catsmatch_3meowquest.data.UserPreferences.saveLevelCompleted(levelId, earnedStars, state.score)
            }
            WinDialog(
                score    = state.score,
                stars    = earnedStars,
                onNext   = { showWinDialog = false; onMap() },
                onRetry  = { showWinDialog = false; viewModel.startNewGame() },
                onMenu   = onMap,
            )
        }
        if (showLoseDialog) {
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
    goalTarget: Int, onPause: () -> Unit, onBack: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            // Center Score & 3-Star Rating Container Badge (Bright & Pleasant Warm Gold)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFFFFF8E7), Color(0xFFFFECB3))
                        )
                    )
                    .border(
                        width = 2.5.dp,
                        brush = Brush.verticalGradient(listOf(Color(0xFFFFD54F), Color(0xFFFFB300))),
                        shape = RoundedCornerShape(22.dp),
                    )
                    .padding(horizontal = 24.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        val starCount = if (progress >= 1f) {
                            calculateStars(movesLeft, totalMoves)
                        } else {
                            when {
                                progress >= 0.75f -> 2
                                progress >= 0.35f -> 1
                                else -> 0
                            }
                        }
                        for (i in 1..3) {
                            Text(
                                text = if (i <= starCount) "⭐" else "☆",
                                fontSize = 18.sp,
                                color = if (i <= starCount) Color(0xFFFF8F00) else Color(0xB3B0BEC5),
                            )
                        }
                    }
                    Text(
                        text = score.toString(),
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Black,
                        fontSize = 24.sp,
                        color = Color(0xFF3E2723),
                    )
                    Text(
                        text = com.example.catsmatch_3meowquest.data.LanguageManager.get("score"),
                        fontSize = 11.sp,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                        color = Color(0xFF6D4C41),
                    )
                }
            }

            // Pause button — orange circle aligned to far right edge
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(Color(0xFFFF9800), Color(0xFFE65100))))
                    .border(2.5.dp, Color(0xFFFFCC80), CircleShape)
                    .clickable(onClick = onPause)
                    .align(Alignment.CenterEnd),
                contentAlignment = Alignment.Center,
            ) {
                Text(text = "⏸", fontSize = 20.sp, color = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // ХОДЫ & ЦЕЛЬ badges — matching reference style
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // ХОДЫ Badge — orange/red like reference
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFFE53935), Color(0xFFFF7043))))
                    .border(2.dp, Color(0xFFFFAB91), RoundedCornerShape(20.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Text("🐾 ", fontSize = 16.sp)
                Text("${com.example.catsmatch_3meowquest.data.LanguageManager.get("moves")}: ", style = MaterialTheme.typography.labelLarge, color = Color.White)
                Text("$movesLeft", style = MaterialTheme.typography.headlineSmall.copy(color = Color.White))
            }

            // ЦЕЛЬ Badge — teal/blue like reference
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFF0277BD), Color(0xFF00ACC1))))
                    .border(2.dp, Color(0xFF80DEEA), RoundedCornerShape(20.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Text("🐟 ", fontSize = 16.sp)
                Text("${com.example.catsmatch_3meowquest.data.LanguageManager.get("target")}: ", style = MaterialTheme.typography.labelLarge, color = Color.White)
                Text("$goalTarget", style = MaterialTheme.typography.headlineSmall.copy(color = Color(0xFFFFD700)))
            }
        }
    }
}

// ─── BOARD GRID ──────────────────────────────────────────────────────────────

// ─── UNIFIED HIGH-PERFORMANCE GAME BOARD CANVAS ENGINE ──────────────────────────

@Composable
private fun rememberCatBitmapCache(): Map<Any, ImageBitmap> {
    val ginger    = ImageBitmap.imageResource(R.drawable.cat_ginger)
    val white     = ImageBitmap.imageResource(R.drawable.cat_white)
    val black     = ImageBitmap.imageResource(R.drawable.cat_black)
    val gray      = ImageBitmap.imageResource(R.drawable.cat_gray)
    val tabby     = ImageBitmap.imageResource(R.drawable.cat_tabby)
    val bomb      = ImageBitmap.imageResource(R.drawable.cat_bomb)
    val electro   = ImageBitmap.imageResource(R.drawable.cat_electro)
    val hunter    = ImageBitmap.imageResource(R.drawable.cat_hunter)
    val box3      = ImageBitmap.imageResource(R.drawable.box_3hp)
    val box2      = ImageBitmap.imageResource(R.drawable.box_2hp)
    val box1      = ImageBitmap.imageResource(R.drawable.box_1hp)
    val cucumber  = ImageBitmap.imageResource(R.drawable.obs_cucumber)
    val roomba    = ImageBitmap.imageResource(R.drawable.obs_roomba)
    val parrot    = ImageBitmap.imageResource(R.drawable.obs_parrot)
    val dog       = ImageBitmap.imageResource(R.drawable.obs_dog)

    return remember(ginger, white, black, gray, tabby, bomb, electro, hunter, box3, box2, box1, cucumber, roomba, parrot, dog) {
        mapOf(
            TileType.GINGER to ginger,
            TileType.WHITE  to white,
            TileType.BLACK  to black,
            TileType.GRAY   to gray,
            TileType.TABBY  to tabby,
            SpecialEffect.BOMB    to bomb,
            SpecialEffect.ELECTRO to electro,
            SpecialEffect.HUNTER  to hunter,
            "BOX_3" to box3,
            "BOX_2" to box2,
            "BOX_1" to box1,
            Obstacle.SCARY_CUCUMBER to cucumber,
            Obstacle.ROOMBA         to roomba,
            Obstacle.CHATTY_PARROT  to parrot,
            Obstacle.DOG            to dog,
        )
    }
}

@Composable
fun GameBoardCanvas(
    grid: Array<Array<Tile?>>,
    selectedPos: Position?,
    invalidSwapPair: Pair<Position, Position>?,
    onTileClick: (Position) -> Unit,
    modifier: Modifier = Modifier,
) {
    val rows = grid.size
    val cols = if (rows > 0) grid[0].size else 0
    if (rows == 0 || cols == 0) return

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

    val isInvalid = invalidSwapPair != null
    val invalidShakeX = if (isInvalid) {
        val shake by animateFloatAsState(
            targetValue = 14f,
            animationSpec = spring(dampingRatio = 0.25f, stiffness = 1200f),
            label = "invalid_shake",
        )
        shake
    } else 0f

    val density = LocalDensity.current
    val gap = with(density) { 4.dp.toPx() }
    val cornerRadiusPx = with(density) { 12.dp.toPx() }
    val marginPx = with(density) { 3.dp.toPx() }
    val strokeThinPx = with(density) { 1.dp.toPx() }
    val strokeSelPx = with(density) { 4.dp.toPx() }
    val strokeInvPx = with(density) { 3.5.dp.toPx() }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(rows, cols) {
                detectDragGestures(
                    onDragStart = { offset ->
                        val cellW = size.width / cols
                        val cellH = size.height / rows
                        val c = (offset.x / cellW).toInt().coerceIn(0, cols - 1)
                        val r = (offset.y / cellH).toInt().coerceIn(0, rows - 1)
                        val pos = Position(r, c)
                        touchStartPos = pos
                        touchStartOffset = offset
                        hasSwapped = false
                        onTileClick(pos)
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
                                if (targetPos.row in 0 until rows && targetPos.col in 0 until cols) {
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
    ) {
        val boardW = constraints.maxWidth.toFloat()
        val boardH = constraints.maxHeight.toFloat()
        val cellW = (boardW - (cols - 1) * gap) / cols
        val cellH = (boardH - (rows - 1) * gap) / rows

        Canvas(modifier = Modifier.fillMaxSize()) {
            val cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx)

            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    val pos = Position(r, c)
                    val tile = grid[r][c]
                    val isSelected = selectedPos == pos
                    val isTileInvalid = invalidSwapPair != null && (pos == invalidSwapPair.first || pos == invalidSwapPair.second)

                    val shakeX = if (isTileInvalid) (if ((r + c) % 2 == 0) invalidShakeX else -invalidShakeX) else 0f
                    val left = c * (cellW + gap) + shakeX
                    val top = r * (cellH + gap)

                    // 1. Draw Cell Background Tile (Crisp Blue Card Tile)
                    val bgColor = when {
                        isTileInvalid -> Color(0x99FF1744)
                        isSelected    -> Color(0x55FFD700)
                        else          -> BoardTileBg
                    }
                    drawRoundRect(
                        color = bgColor,
                        topLeft = Offset(left, top),
                        size = Size(cellW, cellH),
                        cornerRadius = cornerRadius,
                    )

                    // 2. Draw Cell Border
                    val borderColor = when {
                        isTileInvalid -> Color(0xFFFF1744)
                        isSelected    -> Color(0xFFFFD700)
                        else          -> Color(0x25FFFFFF)
                    }
                    val strokeW = when {
                        isTileInvalid -> strokeInvPx
                        isSelected    -> strokeSelPx
                        else          -> strokeThinPx
                    }
                    drawRoundRect(
                        color = borderColor,
                        topLeft = Offset(left, top),
                        size = Size(cellW, cellH),
                        cornerRadius = cornerRadius,
                        style = Stroke(width = strokeW),
                    )

                    // 3. Draw Cat Bitmap Texture
                    if (tile != null) {
                        val animY = tileAnimMap[tile.id]?.value ?: 0f
                        val bmp = when (tile.special) {
                            SpecialEffect.ELECTRO -> bitmapCache[SpecialEffect.ELECTRO]
                            SpecialEffect.HUNTER  -> bitmapCache[SpecialEffect.HUNTER]
                            SpecialEffect.BOMB    -> bitmapCache[SpecialEffect.BOMB]
                            else -> bitmapCache[tile.type]
                        }

                        if (bmp != null) {
                            val destLeft = left + marginPx
                            val destTop = top + animY + marginPx
                            val destW = (cellW - marginPx * 2).toInt().coerceAtLeast(1)
                            val destH = (cellH - marginPx * 2).toInt().coerceAtLeast(1)

                            drawImage(
                                image = bmp,
                                dstOffset = IntOffset(destLeft.toInt(), destTop.toInt()),
                                dstSize = IntSize(destW, destH),
                            )
                        }

                        // 4. Obstacle Overlays & Textures
                        if (tile.obstacle != Obstacle.NONE) {
                            val obsBmp = when (tile.obstacle) {
                                Obstacle.CARDBOARD_BOX -> when (tile.obstacleHp) {
                                    3 -> bitmapCache["BOX_3"]
                                    2 -> bitmapCache["BOX_2"]
                                    else -> bitmapCache["BOX_1"]
                                }
                                Obstacle.SCARY_CUCUMBER -> bitmapCache[Obstacle.SCARY_CUCUMBER]
                                Obstacle.ROOMBA         -> bitmapCache[Obstacle.ROOMBA]
                                Obstacle.CHATTY_PARROT  -> bitmapCache[Obstacle.CHATTY_PARROT]
                                Obstacle.DOG            -> bitmapCache[Obstacle.DOG]
                                else -> null
                            }

                            if (obsBmp != null) {
                                drawImage(
                                    image = obsBmp,
                                    dstOffset = IntOffset(left.toInt(), top.toInt()),
                                    dstSize = IntSize(cellW.toInt(), cellH.toInt()),
                                )
                            } else {
                                val obsColor = when (tile.obstacle) {
                                    Obstacle.ICE       -> Color(0x99E0F7FA)
                                    Obstacle.YARN_BALL -> Color(0x88FF80AB)
                                    Obstacle.COBWEB    -> Color(0x55FFFFFF)
                                    else -> Color(0x888D6E63)
                                }
                                drawRoundRect(
                                    color = obsColor,
                                    topLeft = Offset(left, top),
                                    size = Size(cellW, cellH),
                                    cornerRadius = cornerRadius,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun tileDrawableRes(type: TileType): Int = when (type) {
    TileType.GINGER -> R.drawable.cat_ginger
    TileType.WHITE  -> R.drawable.cat_white
    TileType.BLACK  -> R.drawable.cat_black
    TileType.GRAY   -> R.drawable.cat_gray
    TileType.TABBY  -> R.drawable.cat_tabby
}

// ─── BOOSTERS PANEL ──────────────────────────────────────────────────────────

@Composable
private fun BoosterBar(
    pawCount: Int,
    scissorsCount: Int,
    tunaCount: Int,
    catnipCount: Int,
    activeBooster: BoosterType?,
    onBoosterClick: (BoosterType) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp) // Lift boosters section higher!
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFFFF8F0), Color(0xFFFFF0DB))
                )
            )
            .border(2.5.dp, Brush.verticalGradient(listOf(Color(0xFFFFD54F), Color(0xFFFFB300))), RoundedCornerShape(22.dp))
            .padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = com.example.catsmatch_3meowquest.data.LanguageManager.get("boosters_title"),
            style = MaterialTheme.typography.titleMedium,
            color = Color(0xFFE65100),
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            GraphicBoosterButton(R.drawable.btn_paw,      com.example.catsmatch_3meowquest.data.LanguageManager.get("booster_paw"),      com.example.catsmatch_3meowquest.data.LanguageManager.get("booster_paw_sub"),      pawCount,      activeBooster == BoosterType.PAW)      { onBoosterClick(BoosterType.PAW) }
            GraphicBoosterButton(R.drawable.btn_scissors, com.example.catsmatch_3meowquest.data.LanguageManager.get("booster_scissors"), com.example.catsmatch_3meowquest.data.LanguageManager.get("booster_scissors_sub"), scissorsCount, activeBooster == BoosterType.SCISSORS) { onBoosterClick(BoosterType.SCISSORS) }
            GraphicBoosterButton(R.drawable.btn_tuna,     com.example.catsmatch_3meowquest.data.LanguageManager.get("booster_tuna"),     com.example.catsmatch_3meowquest.data.LanguageManager.get("booster_tuna_sub"),     tunaCount,     activeBooster == BoosterType.TUNA)     { onBoosterClick(BoosterType.TUNA) }
            GraphicBoosterButton(R.drawable.btn_catnip,   com.example.catsmatch_3meowquest.data.LanguageManager.get("booster_catnip"),   com.example.catsmatch_3meowquest.data.LanguageManager.get("booster_catnip_sub"),   catnipCount,   activeBooster == BoosterType.CATNIP)   { onBoosterClick(BoosterType.CATNIP) }
        }
    }
}

@Composable
private fun GraphicBoosterButton(
    iconRes: Int, label: String, desc: String, count: Int,
    isSelected: Boolean, onClick: () -> Unit,
) {
    Box {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(if (isSelected) Color(0xFFFFECB3) else Color(0xFFFFFFFF))
                .border(
                    width = if (isSelected) 2.5.dp else 1.5.dp,
                    brush = if (isSelected) Brush.verticalGradient(listOf(Color(0xFFFF9800), Color(0xFFE65100)))
                            else Brush.verticalGradient(listOf(Color(0xFFFFD54F), Color(0xFFFFB300))),
                    shape = RoundedCornerShape(16.dp),
                )
                .clickable(onClick = onClick)
                .padding(horizontal = 8.dp, vertical = 6.dp),
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = label,
                modifier = Modifier.size(38.dp),
                contentScale = ContentScale.Fit,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = Color(0xFF3E2723), fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
            Text(text = desc, fontSize = 9.sp, color = Color(0xFFE65100), fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
        }

        // Count Badge (e.g. x3)
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(20.dp)
                .clip(CircleShape)
                .background(Color(0xFFFF1744))
                .border(1.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = count.toString(), fontSize = 10.sp, color = Color.White, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
        }
    }
}

// ─── 60 FPS SMOOTH PARTICLE CANVAS OVERLAY ───────────────────────────────────

private data class ActiveExplosionData(
    val id: Long,
    val positions: Set<Position>,
    val startTime: Long = System.currentTimeMillis(),
)

@Composable
private fun SmoothParticleCanvas(
    explosions: List<ActiveExplosionData>,
    rows: Int,
    cols: Int,
    modifier: Modifier = Modifier,
) {
    if (rows == 0 || cols == 0 || explosions.isEmpty()) return

    val progress = remember { androidx.compose.animation.core.Animatable(0f) }

    LaunchedEffect(explosions.lastOrNull()?.id) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 350, easing = LinearEasing)
        )
    }

    val currentProgress = progress.value

    Canvas(modifier = modifier) {
        val cellW = size.width / cols
        val cellH = size.height / rows

        explosions.lastOrNull()?.positions?.forEach { pos ->
            val cx = (pos.col + 0.5f) * cellW
            val cy = (pos.row + 0.5f) * cellH
            drawJuicyFireworkBurstAt(cx, cy, cellW, currentProgress)
        }
    }
}

private fun DrawScope.drawJuicyFireworkBurstAt(cx: Float, cy: Float, cellSize: Float, progress: Float) {
    val alpha = (1f - progress).coerceIn(0f, 1f)
    if (alpha <= 0.01f) return

    val coreRadius = (cellSize * 0.45f) * (1f - progress * 0.5f)
    drawCircle(
        color = Color(0xFFFFFDE7).copy(alpha = alpha * 0.9f),
        radius = coreRadius,
        center = Offset(cx, cy),
    )

    val ringRadius = (cellSize * 0.85f) * progress
    drawCircle(
        color = Color(0xFFFFD54F).copy(alpha = alpha * 0.75f),
        radius = ringRadius,
        center = Offset(cx, cy),
        style = Stroke(width = 4.dp.toPx() * alpha),
    )

    val particleColors = listOf(
        Color(0xFFFF5252), Color(0xFFFFD700), Color(0xFF00E676),
        Color(0xFF00E5FF), Color(0xFFE040FB), Color(0xFFFFFFFF),
    )

    val particleCount = 6
    val baseAngleStep = (60f) * (Math.PI / 180f)
    for (i in 0 until particleCount) {
        val angle = i * baseAngleStep
        val dist = (cellSize * 0.95f) * progress
        val px = cx + cos(angle).toFloat() * dist
        val py = cy + sin(angle).toFloat() * dist
        drawCircle(
            color = particleColors[i].copy(alpha = alpha),
            radius = 3.5.dp.toPx(),
            center = Offset(px, py),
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
                    GlowButton("⬅ Назад", NeonBlue, Modifier.fillMaxWidth().height(44.dp)) { showSettings = false }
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
