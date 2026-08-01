package com.example.catsmatch_3meowquest.shelter.sim

import com.example.catsmatch_3meowquest.shelter.core.lerp
import com.example.catsmatch_3meowquest.shelter.core.smoothstep
import kotlin.math.abs

enum class ElevPhase { IDLE, MOVING, OPENING, OPEN, CLOSING }

/**
 * ─────────────────────────────────────────────────────────────────────────────
 *  ELEVATOR — one shaft serving every unlocked floor
 * ─────────────────────────────────────────────────────────────────────────────
 *
 *  IDLE ──call──▶ MOVING ──▶ OPENING ──▶ OPEN(hold) ──▶ CLOSING ──▶ IDLE
 *
 *  Cats request a floor, walk to the waiting spot, board when the doors open and
 *  are carried to their destination. The call buttons on every landing light up
 *  while that floor is in the queue.
 */
class Elevator(private val topFloor: Int) {

    companion object {
        /** Room-space X of the shaft centre — right-hand side, matching the reference art. */
        const val SHAFT_X = 0.885f
        const val DOOR_W = 0.105f
        /** Where a cat stands while waiting. */
        const val WAIT_X = 0.795f
        const val WAIT_D = 0.34f
        /** Where a cat is standing when it steps out of the cab. */
        const val EXIT_X = 0.80f
        const val EXIT_D = 0.36f
        const val DOOR_D = 0.10f

        const val SEC_PER_FLOOR = 0.55f

        /**
         * Deliberately unhurried: the player needs long enough to actually read the leaves
         * sliding shut in front of a cat standing in the cab.
         */
        const val DOOR_TIME = 0.70f
        const val HOLD_TIME = 3.0f
    }

    var currentFloor = 1
        private set
    var fromFloor = 1
    var toFloor = 1
    var phase = ElevPhase.IDLE
        private set
    var timer = 0f
    /** 0 = fully closed, 1 = fully open. */
    var doors = 0f
        private set
    /** Smoothly interpolated floor position used for drawing the cab. */
    var visualFloor = 1f
        private set

    val calls = LinkedHashSet<Int>()
    val riders = ArrayList<String>(4)

    var unlockedFloors: Set<Int> = setOf(1)

    val direction: Int
        get() = when {
            phase == ElevPhase.MOVING && toFloor > fromFloor -> 1
            phase == ElevPhase.MOVING && toFloor < fromFloor -> -1
            else -> 0
        }

    fun isCalled(floor: Int) = calls.contains(floor)

    fun call(floor: Int) {
        if (floor in unlockedFloors && floor in 1..topFloor) calls.add(floor)
    }

    /** Doors fully open and standing still at [floor]? */
    fun boardableAt(floor: Int) =
        phase == ElevPhase.OPEN && currentFloor == floor && doors > 0.92f

    fun tick(dt: Float) {
        when (phase) {
            ElevPhase.IDLE -> {
                doors = 0f
                if (calls.isNotEmpty()) {
                    val next = calls.minByOrNull { abs(it - currentFloor) } ?: return
                    if (next == currentFloor) {
                        calls.remove(next)
                        phase = ElevPhase.OPENING
                        timer = 0f
                    } else {
                        fromFloor = currentFloor
                        toFloor = next
                        phase = ElevPhase.MOVING
                        timer = 0f
                    }
                }
            }

            ElevPhase.MOVING -> {
                val dur = (abs(toFloor - fromFloor) * SEC_PER_FLOOR).coerceAtLeast(0.3f)
                timer += dt
                val t = smoothstep((timer / dur).coerceIn(0f, 1f))
                visualFloor = lerp(fromFloor.toFloat(), toFloor.toFloat(), t)
                if (timer >= dur) {
                    currentFloor = toFloor
                    visualFloor = toFloor.toFloat()
                    calls.remove(toFloor)
                    phase = ElevPhase.OPENING
                    timer = 0f
                }
            }

            ElevPhase.OPENING -> {
                timer += dt
                doors = (timer / DOOR_TIME).coerceIn(0f, 1f)
                if (timer >= DOOR_TIME) {
                    doors = 1f
                    phase = ElevPhase.OPEN
                    timer = 0f
                }
            }

            ElevPhase.OPEN -> {
                timer += dt
                if (timer >= HOLD_TIME) {
                    phase = ElevPhase.CLOSING
                    timer = 0f
                }
            }

            ElevPhase.CLOSING -> {
                timer += dt
                doors = 1f - (timer / DOOR_TIME).coerceIn(0f, 1f)
                if (timer >= DOOR_TIME) {
                    doors = 0f
                    phase = ElevPhase.IDLE
                    timer = 0f
                }
            }
        }
    }

    /**
     * Leave exactly [seconds] of open-door time. Used right after a cat boards so the
     * player gets a beat to see it standing in the cab before the doors slide shut.
     */
    fun setRemainingHold(seconds: Float) {
        if (phase == ElevPhase.OPEN) timer = (HOLD_TIME - seconds).coerceIn(0f, HOLD_TIME)
    }

    /** Someone stepped in — keep the doors open a touch longer. */
    fun extendHold() {
        if (phase == ElevPhase.OPEN) timer = (timer - 1.2f).coerceAtLeast(0f)
        if (phase == ElevPhase.CLOSING) {
            phase = ElevPhase.OPENING
            timer = doors * DOOR_TIME
        }
    }
}
