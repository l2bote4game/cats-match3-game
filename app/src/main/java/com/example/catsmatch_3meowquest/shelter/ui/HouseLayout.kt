package com.example.catsmatch_3meowquest.shelter.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import com.example.catsmatch_3meowquest.shelter.core.Persp
import com.example.catsmatch_3meowquest.shelter.core.RoomGeometry
import com.example.catsmatch_3meowquest.shelter.model.Floors

/**
 * Turns the canvas width into the full stack of floor geometries.
 * All values are in *world* pixels; the camera transform maps them to the screen.
 */
class HouseLayout(val canvasW: Float) {

    val margin = canvasW * 0.016f
    val pillar = canvasW * 0.030f
    val left = margin + pillar
    val right = canvasW - margin - pillar
    val interiorW = right - left

    val roomH = interiorW * Persp.ROOM_H_FACTOR
    val beamH = roomH * 0.090f
    val roofH = interiorW * 0.30f

    val floorCount = Floors.COUNT
    val totalH = roofH + floorCount * (roomH + beamH)

    /** Floor 1 sits at the bottom of the stack. */
    fun roomTop(floor: Int): Float {
        val fromTop = floorCount - floor
        return roofH + fromTop * (roomH + beamH)
    }

    fun geometry(floor: Int): RoomGeometry {
        val top = roomTop(floor)
        val bottom = top + roomH
        val band = roomH * Persp.FLOOR_BAND
        return RoomGeometry(
            bounds = Rect(left, top, right, bottom),
            floorTopY = bottom - band,
            floorBottomY = bottom,
        )
    }

    fun beamY(floor: Int): Float = roomTop(floor) + roomH

    fun roomRect(floor: Int): Rect {
        val top = roomTop(floor)
        return Rect(left, top, right, top + roomH)
    }

    /** Which floor contains this world Y, or null. */
    fun floorAt(worldY: Float): Int? {
        for (f in 1..floorCount) {
            val r = roomRect(f)
            if (worldY >= r.top && worldY <= r.bottom) return f
        }
        return null
    }

    /** Vertical centre of a floor, used when the camera focuses on a room. */
    fun focusY(floor: Int): Float = roomTop(floor) + roomH * 0.5f
}

/** Camera: vertical pan + zoom about the horizontal centre. */
class CameraState {
    var zoom = 1f
    var offsetY = 0f
    var offsetX = 0f

    fun worldToScreen(p: Offset): Offset =
        Offset((p.x - offsetX) * zoom, (p.y - offsetY) * zoom)

    fun screenToWorld(p: Offset): Offset =
        Offset(p.x / zoom + offsetX, p.y / zoom + offsetY)
}
