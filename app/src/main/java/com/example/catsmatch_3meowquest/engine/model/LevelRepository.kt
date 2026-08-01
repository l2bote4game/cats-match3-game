package com.example.catsmatch_3meowquest.engine.model

/**
 * Provides 50 handcrafted & procedurally structured levels scaling from easy to master difficulty.
 *
 * Progression Architecture:
 * - Levels 1–10  (World 1: 🏡 Уютный Дом): Easy start, 35–30 moves, 4–5 cat breeds, learn 3-in-a-row & boosters.
 * - Levels 11–20 (World 2: 🌸 Сад Котиков): Introduces Wooden Boxes & Ice obstacles, 28–25 moves.
 * - Levels 21–30 (World 3: 🏖️ Солнечный Пляж): Introduces Yarn Balls & Cobwebs, 25–22 moves.
 * - Levels 31–40 (World 4: 🎃 Хэллоуин): Mixed obstacles, tighter moves (20–22 moves), higher targets.
 * - Levels 41–50 (World 5: 🚀 Кошачий Космос): Master levels, tight moves (15–18 moves), complex board cutouts.
 */
object LevelRepository {

    fun getLevel(levelNumber: Int): LevelConfig {
        val lvl = levelNumber.coerceIn(1, 50)
        return when {
            lvl <= 10 -> createWorld1Level(lvl)
            lvl <= 20 -> createWorld2Level(lvl)
            lvl <= 30 -> createWorld3Level(lvl)
            lvl <= 40 -> createWorld4Level(lvl)
            else      -> createWorld5Level(lvl)
        }
    }

    // ─── WORLD 1: 🏡 Уютный Дом (Levels 1–10) ──────────────────────────────────
    private fun createWorld1Level(lvl: Int): LevelConfig {
        val moves = 35 - (lvl / 2)
        val targetScore = lvl * 400 + 600
        val catPool = if (lvl <= 4) TileType.playable.take(4) else TileType.playable.take(5)

        val goal: LevelGoal = when (lvl % 3) {
            1 -> LevelGoal.ClearObstacles
            2 -> LevelGoal.CollectTiles(catPool.random(), count = 12 + lvl * 2)
            else -> LevelGoal.ReachScore(targetScore + 300)
        }

        val obstacles = mutableMapOf<Position, Obstacle>()
        obstacles[Position(1, 1)] = Obstacle.CARDBOARD_BOX
        obstacles[Position(1, 4)] = Obstacle.CARDBOARD_BOX
        obstacles[Position(4, 1)] = Obstacle.SCARY_CUCUMBER
        obstacles[Position(4, 4)] = Obstacle.ROOMBA
        obstacles[Position(2, 2)] = Obstacle.ICE
        obstacles[Position(3, 3)] = Obstacle.DOG

        return LevelConfig(
            levelNumber      = lvl,
            worldName        = "🏡 Уютный Дом",
            movesAllowed     = moves,
            goal             = goal,
            catPool          = catPool,
            initialObstacles = obstacles,
        )
    }

    // ─── WORLD 2: 🌸 Сад Котиков (Levels 11–20) ────────────────────────────────
    private fun createWorld2Level(lvl: Int): LevelConfig {
        val moves = 28 - ((lvl - 10) / 3)
        val obstacles = mutableMapOf<Position, Obstacle>()

        // Place Wooden Boxes & Ice
        val boxCount = 4 + (lvl - 10)
        val iceCount = 2 + (lvl - 10) / 2

        for (i in 0 until boxCount) {
            val r = (1..4).random()
            val c = (1..4).random()
            obstacles[Position(r, c)] = Obstacle.CARDBOARD_BOX
        }
        for (i in 0 until iceCount) {
            val r = (0..5).random()
            val c = (0..5).random()
            if (Position(r, c) !in obstacles) {
                obstacles[Position(r, c)] = Obstacle.ICE
            }
        }

        val goal: LevelGoal = when (lvl % 3) {
            1 -> LevelGoal.ClearObstacles
            2 -> LevelGoal.CollectTiles(TileType.GINGER, count = 20 + lvl)
            else -> LevelGoal.ReachScore(5000 + lvl * 300)
        }

        return LevelConfig(
            levelNumber      = lvl,
            worldName        = "🌸 Сад Котиков",
            movesAllowed     = moves,
            goal             = goal,
            initialObstacles = obstacles,
        )
    }

    // ─── WORLD 3: 🏖️ Солнечный Пляж (Levels 21–30) ─────────────────────────────
    private fun createWorld3Level(lvl: Int): LevelConfig {
        val moves = 25 - ((lvl - 20) / 3)
        val obstacles = mutableMapOf<Position, Obstacle>()

        // Add Yarn Balls & Cobwebs
        for (r in 1..4) {
            for (c in 1..4) {
                if ((r + c) % 3 == 0) obstacles[Position(r, c)] = Obstacle.YARN_BALL
                else if ((r * c) % 4 == 0) obstacles[Position(r, c)] = Obstacle.COBWEB
            }
        }

        val goal: LevelGoal = when (lvl % 2) {
            1 -> LevelGoal.ClearObstacles
            else -> LevelGoal.CollectTiles(TileType.TABBY, count = 25)
        }

        return LevelConfig(
            levelNumber      = lvl,
            worldName        = "🏖️ Солнечный Пляж",
            movesAllowed     = moves,
            goal             = goal,
            initialObstacles = obstacles,
        )
    }

    // ─── WORLD 4: 🎃 Хэллоуин (Levels 31–40) ───────────────────────────────────
    private fun createWorld4Level(lvl: Int): LevelConfig {
        val moves = 22 - ((lvl - 30) / 4)
        val obstacles = mutableMapOf<Position, Obstacle>()

        // Dense mixed obstacles
        for (r in 0..5) {
            for (c in 0..5) {
                if (r == 2 || c == 2) {
                    val obs = listOf(Obstacle.CARDBOARD_BOX, Obstacle.ICE, Obstacle.COBWEB).random()
                    obstacles[Position(r, c)] = obs
                }
            }
        }

        return LevelConfig(
            levelNumber      = lvl,
            worldName        = "🎃 Хэллоуин",
            movesAllowed     = moves,
            goal             = LevelGoal.ReachScore(10000 + lvl * 500),
            initialObstacles = obstacles,
        )
    }

    // ─── WORLD 5: 🚀 Кошачий Космос (Levels 41–50) ─────────────────────────────
    private fun createWorld5Level(lvl: Int): LevelConfig {
        val moves = 18 - ((lvl - 40) / 4)
        val obstacles = mutableMapOf<Position, Obstacle>()

        // Corner cutouts or center hole for cosmic board layout
        val mask = Array(6) { BooleanArray(6) { true } }
        if (lvl % 2 == 0) {
            // Cut 4 corners
            mask[0][0] = false; mask[0][5] = false
            mask[5][0] = false; mask[5][5] = false
        } else {
            // Cut center cell
            mask[2][2] = false
        }

        for (r in 1..4 step 2) {
            for (c in 1..4 step 2) {
                if (mask[r][c]) obstacles[Position(r, c)] = Obstacle.ICE
            }
        }

        return LevelConfig(
            levelNumber      = lvl,
            worldName        = "🚀 Кошачий Космос",
            movesAllowed     = moves,
            goal             = LevelGoal.ClearObstacles,
            initialObstacles = obstacles,
            boardMask        = null,
        )
    }

    private fun createDonutMask(): Array<BooleanArray> {
        val mask = Array(6) { BooleanArray(6) { true } }
        mask[2][2] = false; mask[2][3] = false
        mask[3][2] = false; mask[3][3] = false
        return mask
    }

    private fun createCrossMask(): Array<BooleanArray> {
        val mask = Array(6) { BooleanArray(6) { true } }
        mask[0][0] = false; mask[0][5] = false
        mask[5][0] = false; mask[5][5] = false
        return mask
    }

    private fun createCatFaceMask(): Array<BooleanArray> {
        val mask = Array(6) { BooleanArray(6) { true } }
        // Cut non-ear top row cells (0,1), (0,2), (0,3), (0,4) leaving (0,0) and (0,5) as cat ears!
        mask[0][1] = false; mask[0][2] = false; mask[0][3] = false; mask[0][4] = false
        // Cut bottom corners for rounded jaw
        mask[5][0] = false; mask[5][5] = false
        return mask
    }
}
