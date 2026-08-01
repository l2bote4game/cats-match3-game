package com.example.catsmatch_3meowquest.engine.model

/**
 * ─────────────────────────────────────────────────────────────────────────────
 *  SHAPED BOARDS
 * ─────────────────────────────────────────────────────────────────────────────
 *
 *  Levels are no longer locked to a plain 6×6 square. Each shape is authored as
 *  ASCII art ('X' = playable cell, '.' = cut out) so the layout is readable and
 *  reviewable right here in the source.
 *
 *  Every shape must satisfy three rules, enforced by [validate] at start-up:
 *
 *   1. **Big enough** — at least [MIN_CELLS] playable cells, so a shaped level
 *      never feels smaller than the old square board.
 *   2. **No dead cells** — every playable cell must fit inside some run of three
 *      playable cells horizontally or vertically. A cell that cannot possibly be
 *      part of a match (a lone 2×2 nub, for instance) would be impossible to
 *      clear and could soft-lock a "clear the board" goal.
 *   3. **One connected piece** — all playable cells reachable from each other,
 *      so no island is cut off from the rest of the board.
 *
 *  Columns are allowed to be split into several vertical runs (the star's legs,
 *  the butterfly's wings): [com.example.catsmatch_3meowquest.engine.GravityProcessor]
 *  refills each run separately so tiles never fall through a gap.
 */
enum class BoardShape {
    FULL,        // classic rectangle, no cut-outs
    HEART,
    CAT_HEAD,
    GEM,
    STAR,
    PAW,
    BUTTERFLY,
    FISH,
    CROWN,
    CLOVER;

    val isShaped: Boolean get() = this != FULL
}

object BoardShapes {

    /** A shaped board must never be smaller than the classic 6×6 square. */
    const val MIN_CELLS = 36

    private val ART: Map<BoardShape, List<String>> = mapOf(
        BoardShape.HEART to listOf(
            ".XX..XX.",
            "XXXXXXXX",
            "XXXXXXXX",
            "XXXXXXXX",
            ".XXXXXX.",
            "..XXXX..",
            "...XX...",
        ),
        BoardShape.CAT_HEAD to listOf(
            "XX....XX",
            "XXXXXXXX",
            "XXXXXXXX",
            "XXXXXXXX",
            "XXXXXXXX",
            ".XXXXXX.",
            "..XXXX..",
        ),
        BoardShape.GEM to listOf(
            "..XXXX..",
            ".XXXXXX.",
            "XXXXXXXX",
            "XXXXXXXX",
            "XXXXXXXX",
            "XXXXXXXX",
            ".XXXXXX.",
            "..XXXX..",
        ),
        BoardShape.STAR to listOf(
            "...XX...",
            "..XXXX..",
            "XXXXXXXX",
            "XXXXXXXX",
            ".XXXXXX.",
            "XXXXXXXX",
            "XXX..XXX",
            "XXX..XXX",
        ),
        BoardShape.PAW to listOf(
            ".XX..XX.",
            ".XX..XX.",
            ".XX..XX.",
            "XXXXXXXX",
            "XXXXXXXX",
            ".XXXXXX.",
            "..XXXX..",
        ),
        BoardShape.BUTTERFLY to listOf(
            "XX....XX",
            "XXX..XXX",
            "XXXXXXXX",
            ".XXXXXX.",
            "XXXXXXXX",
            "XXX..XXX",
            "XX....XX",
        ),
        BoardShape.FISH to listOf(
            "......XX",
            "..XXXXXX",
            ".XXXXXXX",
            "XXXXXXXX",
            ".XXXXXXX",
            "..XXXXXX",
            "......XX",
        ),
        BoardShape.CROWN to listOf(
            "X..XX..X",
            "X.XXXX.X",
            "XXXXXXXX",
            "XXXXXXXX",
            "XXXXXXXX",
            "XXXXXXXX",
            ".XXXXXX.",
        ),
        BoardShape.CLOVER to listOf(
            ".XX..XX.",
            "XXXXXXXX",
            "XXXXXXXX",
            ".XXXXXX.",
            "XXXXXXXX",
            "XXXXXXXX",
            ".XX..XX.",
        ),
    )

    /** Every shape that can be handed to a level, in rotation order. */
    val SHAPED: List<BoardShape> = listOf(
        BoardShape.HEART,
        BoardShape.CAT_HEAD,
        BoardShape.GEM,
        BoardShape.STAR,
        BoardShape.PAW,
        BoardShape.BUTTERFLY,
        BoardShape.FISH,
        BoardShape.CROWN,
        BoardShape.CLOVER,
    )

    /**
     * How much a shape actually yields compared to the campaign average, measured by
     * simulating 45 twenty-move games per shape against the real match rules.
     *
     * Cell count alone is a poor predictor: the star has 48 cells but its legs are only
     * three wide, so matches rarely chain, while the fish has 38 cells packed into a
     * solid body and out-scores it. Level goals are scaled by this factor, otherwise the
     * same target would be a stroll on the gem and impossible on the butterfly.
     */
    fun yieldFactor(shape: BoardShape): Float = when (shape) {
        BoardShape.GEM       -> 1.30f     // 128 pts/move
        BoardShape.CROWN     -> 1.14f     // 113
        BoardShape.CAT_HEAD  -> 1.13f     // 112
        BoardShape.CLOVER    -> 1.01f     //  99
        BoardShape.STAR      -> 1.00f     //  98
        BoardShape.FULL      -> 0.99f     //  98
        BoardShape.FISH      -> 0.96f     //  95
        BoardShape.HEART     -> 0.93f     //  92
        BoardShape.PAW       -> 0.81f     //  80
        BoardShape.BUTTERFLY -> 0.72f     //  71
    }

    fun rows(shape: BoardShape): Int = ART[shape]?.size ?: 6
    fun cols(shape: BoardShape): Int = ART[shape]?.firstOrNull()?.length ?: 6

    /** null for [BoardShape.FULL] — the engine treats a null mask as "every cell playable". */
    fun mask(shape: BoardShape): Array<BooleanArray>? {
        val art = ART[shape] ?: return null
        return Array(art.size) { r -> BooleanArray(art[r].length) { c -> art[r][c] == 'X' } }
    }

    fun cellCount(shape: BoardShape): Int =
        ART[shape]?.sumOf { row -> row.count { it == 'X' } } ?: 36

    // ── validation ─────────────────────────────────────────────────────────

    data class Problem(val shape: BoardShape, val reason: String)

    /** @return the problems found; empty means every shape is fit to ship. */
    fun validate(): List<Problem> {
        val problems = mutableListOf<Problem>()
        for ((shape, art) in ART) {
            val m = mask(shape) ?: continue
            val rows = m.size
            val cols = m[0].size
            val cells = cellCount(shape)

            if (art.any { it.length != cols }) {
                problems += Problem(shape, "rows have inconsistent width")
                continue
            }
            if (cells < MIN_CELLS) {
                problems += Problem(shape, "only $cells cells, minimum is $MIN_CELLS")
            }

            // no dead cells: each cell needs at least one possible run of three
            var dead = 0
            for (r in 0 until rows) for (c in 0 until cols) {
                if (!m[r][c]) continue
                if (!canFormRunOfThree(m, r, c)) dead++
            }
            if (dead > 0) problems += Problem(shape, "$dead cell(s) can never be part of a match")

            if (!isConnected(m, cells)) problems += Problem(shape, "board is split into islands")
        }
        return problems
    }

    private fun canFormRunOfThree(m: Array<BooleanArray>, r: Int, c: Int): Boolean {
        val rows = m.size
        val cols = m[0].size
        // slide a 3-window over the cell in both directions
        for ((dr, dc) in listOf(0 to 1, 1 to 0)) {
            for (start in -2..0) {
                var ok = true
                for (i in 0..2) {
                    val y = r + dr * (start + i)
                    val x = c + dc * (start + i)
                    if (y !in 0 until rows || x !in 0 until cols || !m[y][x]) { ok = false; break }
                }
                if (ok) return true
            }
        }
        return false
    }

    private fun isConnected(m: Array<BooleanArray>, total: Int): Boolean {
        val rows = m.size
        val cols = m[0].size
        var start: Pair<Int, Int>? = null
        outer@ for (r in 0 until rows) for (c in 0 until cols) if (m[r][c]) { start = r to c; break@outer }
        val seed = start ?: return true

        val seen = Array(rows) { BooleanArray(cols) }
        val stack = ArrayDeque<Pair<Int, Int>>()
        stack.addLast(seed); seen[seed.first][seed.second] = true
        var count = 0
        while (stack.isNotEmpty()) {
            val (r, c) = stack.removeLast()
            count++
            for ((dr, dc) in listOf(1 to 0, -1 to 0, 0 to 1, 0 to -1)) {
                val y = r + dr; val x = c + dc
                if (y in 0 until rows && x in 0 until cols && m[y][x] && !seen[y][x]) {
                    seen[y][x] = true; stack.addLast(y to x)
                }
            }
        }
        return count == total
    }
}
