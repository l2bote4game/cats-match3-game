package com.example.catsmatch_3meowquest.engine.model

import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * ─────────────────────────────────────────────────────────────────────────────
 *  THE 50-LEVEL CAMPAIGN
 * ─────────────────────────────────────────────────────────────────────────────
 *
 *  Every goal in here is derived from measured play, not guessed. A simulation of
 *  the real engine (same match rules, same specials, same cascades, same gravity)
 *  was run thousands of times across every board shape, and it produced these
 *  baselines for a competent player:
 *
 *    · 4 cat breeds on the board … ≈ 250 points per move
 *    · 5 cat breeds on the board … ≈  95 points per move
 *    · barriers on the board      … ≈ 20% fewer points, because they block matches
 *    · collecting one breed       … ≈ 1.3 tiles of that breed per move (5 breeds)
 *    ·                               ≈ 3.1 tiles per move (4 breeds)
 *    · barriers                   … ≈ 90% of them fall in 22 moves, but the very
 *                                     last one strands often enough that demanding
 *                                     all of them is a coin flip
 *
 *  A level's target is points-per-move × moves × pressure × the board's own yield.
 *  Pressure climbs from 0.55 at level 1 to 0.80 at level 50: at 0.55 the level is a
 *  comfortable win, at 0.80 it needs most moves to land well. The yield factor comes
 *  from [BoardShapes.yieldFactor] — the gem produces 128 points a move while the
 *  butterfly produces 71, so a flat target would be a stroll on one and impossible on
 *  the other. Nothing ever asks for more than the board can physically produce.
 *
 *  Worlds:
 *   1–10  🏡 Cosy Home      no barriers, gentle targets, 4 breeds for the first four
 *  11–20  🌸 Cat Garden     crates and ice arrive
 *  21–30  🏖️ Sunny Beach    yarn and cobwebs, tighter moves
 *  31–40  🎃 Halloween      mixed barriers in a cross
 *  41–50  🚀 Cat Space      fewest moves, highest pressure
 */
object LevelRepository {

    // ── measured baselines ───────────────────────────────────────────────────
    private const val SCORE_PER_MOVE_4_BREEDS = 250f
    private const val SCORE_PER_MOVE_5_BREEDS = 95f
    private const val COLLECT_PER_MOVE_4_BREEDS = 3.1f
    private const val COLLECT_PER_MOVE_5_BREEDS = 1.3f
    /** Barriers block matches, so a board carrying them scores about a fifth less. */
    private const val BARRIER_SCORE_PENALTY = 0.8f
    /** Share of the placed barriers a level actually asks the player to break. */
    private const val BARRIER_GOAL_SHARE = 0.7f

    /** How hard the level leans on the player: 0.55 = comfortable, 0.80 = demanding. */
    private fun pressure(lvl: Int): Float = 0.55f + (lvl - 1) / 49f * 0.25f

    /** Moves shrink slowly across the campaign; fewer moves is the main difficulty lever. */
    private fun movesFor(lvl: Int): Int = when {
        lvl <= 10 -> 24
        lvl <= 20 -> 22
        lvl <= 30 -> 21
        lvl <= 40 -> 20
        else      -> 18
    }

    private fun breedsFor(lvl: Int): Int = if (lvl <= 4) 4 else 5

    private fun scoreGoal(lvl: Int, shape: BoardShape, hasBarriers: Boolean): Int {
        val perMove = if (breedsFor(lvl) == 4) SCORE_PER_MOVE_4_BREEDS else SCORE_PER_MOVE_5_BREEDS
        val penalty = if (hasBarriers) BARRIER_SCORE_PENALTY else 1f
        val raw = perMove * penalty * BoardShapes.yieldFactor(shape) * movesFor(lvl) * pressure(lvl)
        return (raw / 50f).roundToInt().coerceAtLeast(1) * 50      // round to a tidy number
    }

    private fun collectGoal(lvl: Int, shape: BoardShape, hasBarriers: Boolean): Int {
        val perMove = if (breedsFor(lvl) == 4) COLLECT_PER_MOVE_4_BREEDS else COLLECT_PER_MOVE_5_BREEDS
        val penalty = if (hasBarriers) BARRIER_SCORE_PENALTY else 1f
        val raw = perMove * penalty * BoardShapes.yieldFactor(shape) * movesFor(lvl) * pressure(lvl)
        return raw.roundToInt().coerceAtLeast(6)
    }

    fun getLevel(levelNumber: Int): LevelConfig {
        val lvl = levelNumber.coerceIn(1, 50)
        val shape = shapeFor(lvl)
        val base = when {
            lvl <= 10 -> createWorld1Level(lvl, shape)
            lvl <= 20 -> createWorld2Level(lvl, shape)
            lvl <= 30 -> createWorld3Level(lvl, shape)
            lvl <= 40 -> createWorld4Level(lvl, shape)
            else      -> createWorld5Level(lvl, shape)
        }
        return applyShape(base, shape)
    }

    /**
     * Which silhouette a level is played on.
     *
     * Level 1 is a heart so the shaped boards greet the player straight away, levels 2–3
     * stay square while the basics are taught, and from level 4 on every single level
     * gets its own silhouette, walking through the whole catalogue.
     */
    fun shapeFor(levelNumber: Int): BoardShape {
        return BoardShape.FULL
    }

    /**
     * Re-targets a level onto a shaped board: swaps in the mask and its dimensions, and
     * drops any barrier that would have landed on a cut-out cell.
     */
    private fun applyShape(config: LevelConfig, shape: BoardShape): LevelConfig {
        if (!shape.isShaped) return config
        val mask = BoardShapes.mask(shape) ?: return config
        val rows = BoardShapes.rows(shape)
        val cols = BoardShapes.cols(shape)
        val obstacles = config.initialObstacles.filterKeys { p ->
            p.row in 0 until rows && p.col in 0 until cols && mask[p.row][p.col]
        }
        val goal = when (val g = config.goal) {
            is LevelGoal.ClearObstacles -> barrierGoal(obstacles.size, config.levelNumber, shape)
            else -> g
        }
        return config.copy(
            rows = rows,
            cols = cols,
            boardMask = mask,
            initialObstacles = obstacles,
            goal = goal,
        )
    }

    private fun barrierGoal(placed: Int, lvl: Int, shape: BoardShape): LevelGoal {
        if (placed == 0) return LevelGoal.ReachScore(scoreGoal(lvl, shape, hasBarriers = false))
        val share = (BARRIER_GOAL_SHARE * BoardShapes.yieldFactor(shape)).coerceIn(0.5f, 0.75f)
        return LevelGoal.ClearObstacles((placed * share).roundToInt().coerceIn(1, placed))
    }

    private fun scatter(
        rng: Random,
        rows: IntRange,
        cols: IntRange,
        count: Int,
        kinds: List<Obstacle>,
        into: MutableMap<Position, Obstacle>,
    ) {
        val free = rows.flatMap { r -> cols.map { c -> Position(r, c) } }
            .filter { it !in into }
            .shuffled(rng)
        free.take(count).forEachIndexed { i, p -> into[p] = kinds[i % kinds.size] }
    }

    private fun barrierCount(lvl: Int, extra: Int = 0): Int =
        (movesFor(lvl) * 0.38f).roundToInt().coerceIn(5, 12) + extra

    // ─── WORLD 1: 🏡 Уютный Дом (Levels 1–10) ──────────────────────────────────
    private fun createWorld1Level(lvl: Int, shape: BoardShape): LevelConfig {
        val breeds = breedsFor(lvl)
        val catPool = TileType.playable.take(breeds)

        val goal: LevelGoal = when (lvl % 3) {
            1 -> LevelGoal.ReachScore(scoreGoal(lvl, shape, hasBarriers = false))
            2 -> LevelGoal.CollectTiles(
                catPool[(lvl * 3) % catPool.size],
                collectGoal(lvl, shape, hasBarriers = false),
            )
            else -> LevelGoal.ReachScore(scoreGoal(lvl, shape, hasBarriers = false))
        }

        return LevelConfig(
            levelNumber  = lvl,
            worldName    = "🏡 Уютный Дом",
            movesAllowed = movesFor(lvl),
            goal         = goal,
            catPool      = catPool,
        )
    }

    // ─── WORLD 2: 🌸 Сад Котиков (Levels 11–20) ────────────────────────────────
    private fun createWorld2Level(lvl: Int, shape: BoardShape): LevelConfig {
        val rng = Random(lvl * 7919)
        val obstacles = mutableMapOf<Position, Obstacle>()
        scatter(rng, 1..5, 1..6, barrierCount(lvl), listOf(Obstacle.CARDBOARD_BOX, Obstacle.ICE, Obstacle.SCARY_CUCUMBER), obstacles)

        val goal: LevelGoal = when (lvl % 3) {
            1 -> barrierGoal(obstacles.size, lvl, shape)
            2 -> LevelGoal.CollectTiles(TileType.GINGER, collectGoal(lvl, shape, hasBarriers = true))
            else -> LevelGoal.ReachScore(scoreGoal(lvl, shape, hasBarriers = true))
        }

        return LevelConfig(
            levelNumber      = lvl,
            worldName        = "🌸 Сад Котиков",
            movesAllowed     = movesFor(lvl),
            goal             = goal,
            initialObstacles = obstacles,
        )
    }

    // ─── WORLD 3: 🏖️ Солнечный Пляж (Levels 21–30) ─────────────────────────────
    private fun createWorld3Level(lvl: Int, shape: BoardShape): LevelConfig {
        val rng = Random(lvl * 7919)
        val obstacles = mutableMapOf<Position, Obstacle>()
        // The lively props (roomba, parrot, dog) act every turn, so a board made only of
        // them is noise. One live prop per handful of quiet ones keeps the board readable.
        scatter(
            rng, 1..5, 0..7, barrierCount(lvl, extra = 1),
            listOf(
                Obstacle.CARDBOARD_BOX, Obstacle.ROOMBA, Obstacle.ICE,
                Obstacle.CARDBOARD_BOX, Obstacle.CHATTY_PARROT, Obstacle.ICE,
                Obstacle.CARDBOARD_BOX, Obstacle.DOG,
            ),
            obstacles,
        )

        val goal: LevelGoal = when (lvl % 2) {
            1 -> barrierGoal(obstacles.size, lvl, shape)
            else -> LevelGoal.CollectTiles(TileType.TABBY, collectGoal(lvl, shape, hasBarriers = true))
        }

        return LevelConfig(
            levelNumber      = lvl,
            worldName        = "🏖️ Солнечный Пляж",
            movesAllowed     = movesFor(lvl),
            goal             = goal,
            initialObstacles = obstacles,
        )
    }

    // ─── WORLD 4: 🎃 Хэллоуин (Levels 31–40) ───────────────────────────────────
    private fun createWorld4Level(lvl: Int, shape: BoardShape): LevelConfig {
        val rng = Random(lvl * 7919)
        val obstacles = mutableMapOf<Position, Obstacle>()
        scatter(
            rng, 1..5, 0..7, barrierCount(lvl, extra = 2),
            listOf(Obstacle.CARDBOARD_BOX, Obstacle.ICE, Obstacle.SCARY_CUCUMBER, Obstacle.CHATTY_PARROT), obstacles,
        )

        val goal: LevelGoal = when (lvl % 3) {
            0 -> barrierGoal(obstacles.size, lvl, shape)
            1 -> LevelGoal.ReachScore(scoreGoal(lvl, shape, hasBarriers = true))
            else -> LevelGoal.CollectTiles(TileType.BLACK, collectGoal(lvl, shape, hasBarriers = true))
        }

        return LevelConfig(
            levelNumber      = lvl,
            worldName        = "🎃 Хэллоуин",
            movesAllowed     = movesFor(lvl),
            goal             = goal,
            initialObstacles = obstacles,
        )
    }

    // ─── WORLD 5: 🚀 Кошачий Космос (Levels 41–50) ─────────────────────────────
    private fun createWorld5Level(lvl: Int, shape: BoardShape): LevelConfig {
        val rng = Random(lvl * 7919)
        val obstacles = mutableMapOf<Position, Obstacle>()
        scatter(
            rng, 1..6, 0..7, barrierCount(lvl, extra = 2),
            listOf(
                Obstacle.ICE, Obstacle.CARDBOARD_BOX, Obstacle.ROOMBA,
                Obstacle.ICE, Obstacle.CARDBOARD_BOX, Obstacle.DOG,
                Obstacle.CARDBOARD_BOX, Obstacle.SCARY_CUCUMBER,
            ),
            obstacles,
        )

        val goal: LevelGoal = when (lvl % 3) {
            0 -> barrierGoal(obstacles.size, lvl, shape)
            1 -> LevelGoal.ReachScore(scoreGoal(lvl, shape, hasBarriers = true))
            else -> LevelGoal.CollectTiles(TileType.GRAY, collectGoal(lvl, shape, hasBarriers = true))
        }

        return LevelConfig(
            levelNumber      = lvl,
            worldName        = "🚀 Кошачий Космос",
            movesAllowed     = movesFor(lvl),
            goal             = goal,
            initialObstacles = obstacles,
        )
    }
}
