package com.example.catsmatch_3meowquest.shelter.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.sp
import com.example.catsmatch_3meowquest.shelter.art.drawCat
import com.example.catsmatch_3meowquest.shelter.art.drawElevatorDoors
import com.example.catsmatch_3meowquest.shelter.art.drawElevatorShaft
import com.example.catsmatch_3meowquest.shelter.art.drawPillars
import com.example.catsmatch_3meowquest.shelter.art.drawProc
import com.example.catsmatch_3meowquest.shelter.art.drawRoof
import com.example.catsmatch_3meowquest.shelter.art.drawRoomShell
import com.example.catsmatch_3meowquest.shelter.art.shaftRect
import com.example.catsmatch_3meowquest.shelter.core.RoomGeometry
import com.example.catsmatch_3meowquest.shelter.core.RoomRect
import com.example.catsmatch_3meowquest.shelter.model.*
import com.example.catsmatch_3meowquest.shelter.sim.CatAgent
import com.example.catsmatch_3meowquest.shelter.sim.CatPhase
import com.example.catsmatch_3meowquest.shelter.sim.ElevPhase
import com.example.catsmatch_3meowquest.shelter.sim.Elevator
import com.example.catsmatch_3meowquest.shelter.sim.ShelterWorld
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/** Everything the canvas needs that isn't part of the simulation. */
class RenderOptions(
    var buildMode: Boolean = false,
    var ghostDefId: String? = null,
    var ghostPos: Offset? = null,          // screen position of the finger
    var selectedCatId: String? = null,
    var highlightUid: String? = null,
)

@Composable
fun rememberSpriteMap(): Map<Int, ImageBitmap> {
    val ids = remember {
        Catalog.ALL.flatMap { listOfNotNull((it.art as? ArtSource.Bitmap)?.resId, it.emptyArt) }
            .distinct()
    }
    val map = HashMap<Int, ImageBitmap>(ids.size)
    ids.forEach { id -> map[id] = ImageBitmap.imageResource(id) }
    return map
}

@Composable
fun ShelterCanvas(
    world: ShelterWorld,
    layoutRef: MutableHouseLayoutHolder,
    camera: CameraState,
    options: RenderOptions,
    /**
     * Read inside the draw lambda, not during composition — the canvas then invalidates
     * only its draw phase each frame instead of recomposing the whole tree at 60 Hz.
     */
    frameState: State<Long>,
    onTapWorld: (floor: Int, x: Float, d: Float, screen: Offset) -> Unit,
    onTapCat: (CatAgent) -> Unit,
    onTapObject: (PlacedObject) -> Unit,
    onDragGhost: (Offset?) -> Unit,
    onDropGhost: (Offset) -> Unit,
    modifier: Modifier = Modifier,
) {
    val sprites = rememberSpriteMap()
    val measurer = rememberTextMeasurer()

    Canvas(
        modifier = modifier
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoomChange, _ ->
                    camera.zoom = (camera.zoom * zoomChange).coerceIn(0.55f, 2.6f)
                    camera.offsetY -= pan.y / camera.zoom
                    camera.offsetX -= pan.x / camera.zoom
                    clampCamera(camera, layoutRef, size.width.toFloat(), size.height.toFloat())
                }
            }
            .pointerInput(options.buildMode, options.ghostDefId) {
                if (options.ghostDefId != null) {
                    detectDragGestures(
                        onDragStart = { start -> onDragGhost(start) },
                        onDragEnd = { options.ghostPos?.let(onDropGhost) },
                        onDragCancel = { onDragGhost(null) },
                        onDrag = { change, _ -> onDragGhost(change.position) },
                    )
                }
            }
            .pointerInput(options.buildMode, options.ghostDefId) {
                detectTapGestures { screen ->
                    val layout = layoutRef.value ?: return@detectTapGestures
                    val worldP = camera.screenToWorld(screen)
                    val floor = layout.floorAt(worldP.y) ?: return@detectTapGestures
                    val geo = layout.geometry(floor)

                    if (options.ghostDefId != null) { onDropGhost(screen); return@detectTapGestures }

                    // cats first — they're the most rewarding thing to poke
                    val hitCat = world.cats.filter { it.floor == floor && it.phase != CatPhase.RIDING }
                        .minByOrNull { c ->
                            val cp = catScreenPos(geo, c)
                            (cp - worldP).getDistance()
                        }
                    if (hitCat != null) {
                        val cp = catScreenPos(geo, hitCat)
                        if ((cp - worldP).getDistance() < geo.width * 0.075f) {
                            onTapCat(hitCat); return@detectTapGestures
                        }
                    }
                    val hitObj = world.floorState(floor).objects
                        .filter { it.def.costCoins >= 0 }
                        .minByOrNull { o -> (objScreenPos(geo, o) - worldP).getDistance() }
                    if (hitObj != null) {
                        val op = objScreenPos(geo, hitObj)
                        val r = geo.width * hitObj.def.widthFrac * 0.62f
                        if ((op - worldP).getDistance() < max(r, geo.width * 0.045f)) {
                            onTapObject(hitObj); return@detectTapGestures
                        }
                    }
                    val (rx, rd) = geo.unproject(worldP)
                    onTapWorld(floor, rx, rd, screen)
                }
            }
    ) {
        // reading the frame counter here is what schedules the next redraw
        frameState.value

        val layout = HouseLayout(size.width)
        layoutRef.value = layout
        if (!layoutRef.initialised) {
            camera.zoom = 1f
            // anchor on the ground floor, keeping it clear of the bottom HUD
            camera.offsetY =
                (layout.totalH - (size.height - layoutRef.bottomInset) / camera.zoom).coerceAtLeast(0f)
            layoutRef.initialised = true
        }
        clampCamera(camera, layoutRef, size.width, size.height)

        val t = world.gameSeconds

        // ── night sky behind the cutaway ───────────────────────────────────
        drawRect(
            Brush.verticalGradient(listOf(Color(0xFF0A0D14), Color(0xFF121826), Color(0xFF0A0D14))),
            Offset.Zero, size
        )

        scale(camera.zoom, camera.zoom, pivot = Offset.Zero) {
            translate(-camera.offsetX, -camera.offsetY) {

                drawRoof(layout.left, layout.right, layout.roofH, layout.roofH)

                for (f in 1..layout.floorCount) {
                    val geo = layout.geometry(f)
                    val def = Floors.byIndex(f)
                    val unlocked = world.unlockedFloors.contains(f)

                    drawRoomShell(geo, def, layout.beamY(f), layout.beamH, t)

                    val fs = world.floorState(f)

                    // 0. rugs and mats are part of the floor, never part of the depth sort —
                    //    otherwise a cat standing on a rug gets painted over by it
                    fs.objects.filter { it.def.flat }
                        .forEach { drawObject(it, geo, sprites, t) }

                    val cabCloseness = (1f - abs(world.elevator.visualFloor - f)).coerceIn(0f, 1f)
                    drawElevatorShaft(geo, cabCloseness)

                    // 1. wall & ceiling decor — always behind the action
                    fs.objects.filter { it.def.zone == PlacementZone.WALL || it.def.zone == PlacementZone.CEILING }
                        .forEach { drawObject(it, geo, sprites, t) }

                    // 2. depth-sorted dynamic layer (painter's algorithm along the depth axis)
                    val items = ArrayList<DepthItem>(32)

                    // The elevator doors live on the back wall, so they join the depth sort at
                    // their own depth: cats waiting on the landing draw over them, and a cat
                    // stepping into the cab slides behind them.
                    items.add(DepthItem(Elevator.DOOR_D) {
                        drawElevatorDoors(
                            geo,
                            if (world.elevator.currentFloor == f) world.elevator.doors else 0f,
                            world.elevator.isCalled(f),
                            world.elevator,
                            f,
                            t,
                        )
                    })

                    fs.objects.filter { it.def.isFloor && !it.def.flat }.forEach { o ->
                        items.add(DepthItem(o.d) { drawObject(o, geo, sprites, t) })
                        o.surfaceItems.forEach { tr ->
                            items.add(DepthItem(o.d + 0.002f) { drawTrinket(tr, geo, sprites) })
                        }
                    }
                    fs.loose.forEach { tr ->
                        items.add(DepthItem(tr.d) { drawTrinket(tr, geo, sprites) })
                    }
                    world.cats.filter { it.floor == f && it.phase != CatPhase.RIDING }.forEach { c ->
                        items.add(DepthItem(c.d + 0.0015f) { drawCatEntity(c, geo, options) })
                    }

                    // Passengers: while the cab is standing at this floor the riders are drawn
                    // inside it — behind the doors but in front of the cab wall — so the player
                    // sees the cat waiting in the lift and the doors sliding shut in front of it.
                    // While the cab is in motion they stay hidden (the doors are closed anyway).
                    if (world.elevator.currentFloor == f &&
                        world.elevator.phase != ElevPhase.MOVING &&
                        world.elevator.riders.isNotEmpty()
                    ) {
                        val cab = shaftRect(geo)
                        val cabUnit = geo.width * CAT_UNIT * geo.scale(ShelterWorld.CAB_D)
                        world.cats.filter { it.phase == CatPhase.RIDING }.forEach { c ->
                            items.add(DepthItem(ShelterWorld.CAB_D) {
                                // Clip strictly to the shaft opening: anything drawn past it
                                // would show up outside the closed doors (paws poking out
                                // under the leaves). The cat is nudged up by a fraction of its
                                // body length so the paws sit just inside the sill rather than
                                // being sliced by the clip edge.
                                clipRect(cab.left, cab.top, cab.right, cab.bottom) {
                                    translate(0f, -cabUnit * 0.10f) {
                                        drawCatEntity(c, geo, options)
                                    }
                                }
                            })
                        }
                    }

                    items.sortBy { it.depth }
                    items.forEach { item -> item.draw(this) }

                    // 3. build-mode zone hints
                    if (options.buildMode && options.ghostDefId != null) {
                        drawZoneHints(geo, Catalog[options.ghostDefId!!])
                    }

                    // 4. locked overlay
                    if (!unlocked) {
                        drawRect(Color(0xFF07090E).copy(alpha = 0.66f),
                            Offset(geo.bounds.left, geo.bounds.top),
                            Size(geo.bounds.width, geo.bounds.height))
                        drawLockBadge(geo, def, measurer)
                    }

                    // 6. floating text
                    world.cats.filter { it.floor == f && it.phase != CatPhase.RIDING }.forEach { c ->
                        drawCatBubbles(c, geo, measurer)
                    }
                    drawFloorLabel(geo, def, measurer, unlocked)
                }

                drawPillars(layout.left, layout.right, layout.roofH * 0.92f,
                    layout.totalH, layout.pillar)
            }
        }

        // ── ghost preview follows the finger, outside the camera transform ──
        val gid = options.ghostDefId
        val gpos = options.ghostPos
        if (gid != null && gpos != null) {
            val layout2 = layoutRef.value
            if (layout2 != null) {
                val worldP = camera.screenToWorld(gpos)
                val floor = layout2.floorAt(worldP.y)
                if (floor != null) {
                    val geo = layout2.geometry(floor)
                    val (rx, rd) = geo.unproject(worldP)
                    val def = Catalog[gid]
                    val snapped = snapForZone(def, rx, rd)
                    val ok = world.unlockedFloors.contains(floor) &&
                            world.canPlace(floor, def, snapped.first, snapped.second)
                    scale(camera.zoom, camera.zoom, pivot = Offset.Zero) {
                        translate(-camera.offsetX, -camera.offsetY) {
                            drawGhost(def, geo, snapped.first, snapped.second, ok, sprites, t)
                        }
                    }
                }
            }
        }
    }
}

/** One entry in the per-floor painter's-algorithm queue. */
private class DepthItem(val depth: Float, val draw: DrawScope.() -> Unit)

/** Body length of a cat as a fraction of the room's interior width. */
private const val CAT_UNIT = 0.082f

/** Wrapper so the composable can hand the current layout back to the gesture handlers. */
class MutableHouseLayoutHolder {
    var value: HouseLayout? = null
    var initialised = false
    /** Height of the HUD that overlays the bottom of the canvas, in pixels. */
    var bottomInset = 0f
}

private fun clampCamera(cam: CameraState, holder: MutableHouseLayoutHolder, w: Float, h: Float) {
    val layout = holder.value ?: return
    val viewH = (h - holder.bottomInset).coerceAtLeast(1f) / cam.zoom
    val viewW = w / cam.zoom
    cam.offsetY = cam.offsetY.coerceIn(
        min(0f, layout.totalH - viewH),
        max(0f, layout.totalH - viewH),
    )
    val slack = max(0f, layout.canvasW - viewW)
    cam.offsetX = cam.offsetX.coerceIn(-slack * 0.5f, slack * 1.5f)
}

fun snapForZone(def: ObjectDef, x: Float, d: Float): Pair<Float, Float> = when (def.zone) {
    PlacementZone.FLOOR_BACK -> x.coerceIn(0.06f, 0.94f) to 0.10f
    PlacementZone.FLOOR_FREE -> x.coerceIn(0.06f, 0.94f) to d.coerceIn(0.26f, 0.90f)
    PlacementZone.WALL -> x.coerceIn(0.06f, 0.94f) to 0.075f
    PlacementZone.CEILING -> x.coerceIn(0.08f, 0.92f) to 0.075f
    PlacementZone.SURFACE -> x to d
}

// ═════════════════════════════════════════════════════════════════════════════
//  OBJECT RENDERING
// ═════════════════════════════════════════════════════════════════════════════

private fun objScreenPos(geo: RoomGeometry, o: PlacedObject): Offset {
    val sc = spriteScale(geo, o.d, o.def)
    val w = geo.width * o.def.widthFrac * sc
    val h = w * o.def.aspect
    val cx = geo.projectX(o.x, o.d)
    val baseY = objBaseY(geo, o)
    return Offset(cx, baseY - h * 0.5f)
}

/**
 * Every sprite — wall-mounted or floor-standing — scales with its depth, and every
 * vertical lift is measured from the floor line at that same depth. Keeping this one
 * rule means a cat sitting on a wall shelf lands exactly on the board with no fudging.
 */
private fun spriteScale(geo: RoomGeometry, d: Float, def: ObjectDef): Float = geo.scale(d)

private fun objBaseY(geo: RoomGeometry, o: PlacedObject): Float = when (o.def.zone) {
    PlacementZone.WALL -> geo.floorY(o.d) - o.h * geo.heightUnit * geo.scale(o.d)
    PlacementZone.CEILING -> {
        val w = geo.width * o.def.widthFrac * geo.scale(o.d)
        geo.bounds.top + w * o.def.aspect
    }
    else -> geo.floorY(o.d)
}

private fun DrawScope.drawObject(
    o: PlacedObject, geo: RoomGeometry, sprites: Map<Int, ImageBitmap>, time: Float,
) {
    val def = o.def
    val sc = spriteScale(geo, o.d, def)
    val w = geo.width * def.widthFrac * sc
    val h = w * def.aspect
    val cx = geo.projectX(o.x, o.d)
    val baseY = objBaseY(geo, o)

    // contact shadow for anything standing on the floor
    if (def.isFloor && def.footprint.w > 0f) {
        drawOval(
            Color.Black.copy(alpha = 0.20f),
            Offset(cx - w * 0.48f, baseY - h * 0.045f),
            Size(w * 0.96f, h * 0.10f + w * 0.02f),
        )
    }

    val wobble = sin(time * 22f) * o.wobble * 3.5f
    val tip = o.tipAngle * 52f

    rotate(degrees = wobble + tip, pivot = Offset(cx, baseY)) {
        when (val art = def.art) {
            is ArtSource.Proc -> drawProc(art.kind, o, cx, baseY, w, h, time)
            is ArtSource.Bitmap -> {
                // A bowl draws its emptied variant as the base; the painted contents are
                // then revealed from the bottom of the cavity upwards in proportion to
                // `fill`, so the artist's food art is kept but the level genuinely animates.
                val baseId = def.emptyArt ?: art.resId
                drawSprite(sprites[baseId], cx, baseY, w, h)
                val spot = def.content
                if (spot != null && o.fill > 0.02f && !o.tipped) {
                    drawBowlFill(o, spot, sprites[art.resId], cx, baseY, w, h)
                }
            }
        }
        if (o.defId == "litter_hooded" || o.defId == "litter_open") drawLitterState(o, cx, baseY, w, h)
    }

    // fridge stock pips so the player can read the larder at a glance
    if (o.defId == "fridge") {
        val pipY = baseY - h - w * 0.16f
        for (i in 0 until ShelterWorld.FRIDGE_MAX_STOCK) {
            val px = cx - w * 0.44f + i * (w * 0.088f)
            drawCircle(
                if (i < o.stock) Color(0xFF9CCC65) else Color(0xFF3E4A3A),
                w * 0.028f, Offset(px, pipY),
            )
        }
    }
}

private fun DrawScope.drawSprite(bmp: ImageBitmap?, cx: Float, baseY: Float, w: Float, h: Float) {
    if (bmp == null) return
    drawImage(
        image = bmp,
        srcOffset = IntOffset.Zero,
        srcSize = IntSize(bmp.width, bmp.height),
        dstOffset = IntOffset((cx - w / 2f).toInt(), (baseY - h).toInt()),
        dstSize = IntSize(w.toInt().coerceAtLeast(1), h.toInt().coerceAtLeast(1)),
    )
}

/**
 * Reveal the painted contents of a bowl from the bottom of its cavity upwards.
 *
 * Dry food shows the artist's kibble through a rising clip window. Water and milk are
 * drawn procedurally instead, because the sprite's painted liquid is a fixed blue and
 * milk needs its own colour.
 */
private fun DrawScope.drawBowlFill(
    o: PlacedObject, spot: ContentSpot, fullBmp: ImageBitmap?,
    cx: Float, baseY: Float, w: Float, h: Float,
) {
    val fill = o.fill.coerceIn(0f, 1f)
    val top = baseY - h
    val cavCx = cx - w / 2f + spot.cx * w
    val cavCy = top + spot.cy * h
    val cavW = spot.w * w
    val cavH = spot.h * h
    val cavTop = cavCy - cavH / 2f
    val cavBot = cavCy + cavH / 2f

    val paintedIsRightColour = !o.content.isDrink || o.defId == "fountain_water" &&
            o.content == BowlContent.WATER

    if (paintedIsRightColour && fullBmp != null) {
        val revealTop = cavBot - (cavBot - cavTop) * fill
        clipRect(cx - w / 2f, revealTop, cx + w / 2f, cavBot) {
            drawSprite(fullBmp, cx, baseY, w, h)
        }
    } else {
        // procedural liquid: an ellipse whose surface rises with the level
        val lw = cavW * (0.62f + 0.38f * fill)
        val lh = cavH * (0.55f + 0.45f * fill)
        val ly = cavBot - lh / 2f - (cavH - lh) * 0.15f
        drawOval(o.content.color.copy(alpha = 0.96f),
            Offset(cavCx - lw / 2f, ly - lh / 2f), Size(lw, lh))
        drawOval(Color.White.copy(alpha = 0.30f),
            Offset(cavCx - lw * 0.30f, ly - lh * 0.28f), Size(lw * 0.36f, lh * 0.28f))
    }
}

private fun DrawScope.drawLitterState(o: PlacedObject, cx: Float, baseY: Float, w: Float, h: Float) {
    if (o.dirty <= 0) return
    for (i in 0 until o.dirty) {
        val px = cx - w * 0.16f + i * w * 0.16f
        val py = baseY - h * 0.16f
        drawOval(Color(0xFF8D7B62), Offset(px, py), Size(w * 0.10f, h * 0.09f))
    }
    if (o.dirty >= 3) {
        drawCircle(Color(0xFF6E7B4A).copy(alpha = 0.85f), w * 0.022f,
            Offset(cx + w * 0.28f, baseY - h * 0.62f))
    }
}

private fun DrawScope.drawTrinket(t: Trinket, geo: RoomGeometry, sprites: Map<Int, ImageBitmap>) {
    val def = t.def
    val sc = geo.scale(t.d)
    val w = geo.width * def.widthFrac * sc
    val h = w * def.aspect
    val cx = geo.projectX(t.x, t.d)
    val baseY = geo.floorY(t.d) - t.h * geo.heightUnit * sc

    if (t.h > 0.005f) {
        val a = (0.20f * (1f - (t.h * 2.4f).coerceIn(0f, 0.85f)))
        drawOval(Color.Black.copy(alpha = a),
            Offset(cx - w * 0.35f, geo.floorY(t.d) - h * 0.03f), Size(w * 0.70f, h * 0.09f))
    }
    rotate(degrees = t.spin * 57.3f, pivot = Offset(cx, baseY - h * 0.5f)) {
        (def.art as? ArtSource.Bitmap)?.let { art ->
            sprites[art.resId]?.let { bmp ->
                drawImage(
                    image = bmp,
                    srcOffset = IntOffset.Zero,
                    srcSize = IntSize(bmp.width, bmp.height),
                    dstOffset = IntOffset((cx - w / 2f).toInt(), (baseY - h).toInt()),
                    dstSize = IntSize(w.toInt().coerceAtLeast(1), h.toInt().coerceAtLeast(1)),
                )
            }
        }
    }
}

// ═════════════════════════════════════════════════════════════════════════════
//  CATS
// ═════════════════════════════════════════════════════════════════════════════

private fun catScreenPos(geo: RoomGeometry, c: CatAgent): Offset {
    val sc = geo.scale(c.d)
    val u = geo.width * CAT_UNIT * sc
    val cx = geo.projectX(c.x, c.d)
    val feetY = geo.floorY(c.d) - c.h * geo.heightUnit * sc
    return Offset(cx, feetY - u * 0.5f)
}

private fun DrawScope.drawCatEntity(c: CatAgent, geo: RoomGeometry, options: RenderOptions) {
    val sc = geo.scale(c.d)
    val u = geo.width * CAT_UNIT * sc
    val cx = geo.projectX(c.x, c.d)
    val feetY = geo.floorY(c.d) - c.h * geo.heightUnit * sc

    // when airborne the contact shadow stays on the ground and fades
    if (c.h > 0.01f) {
        val groundY = geo.floorY(c.d)
        val a = 0.20f * (1f - (c.h * 2.2f).coerceIn(0f, 0.8f))
        drawOval(Color.Black.copy(alpha = a),
            Offset(cx - u * 0.40f, groundY - u * 0.05f), Size(u * 0.80f, u * 0.10f))
    }

    if (options.selectedCatId == c.id) {
        drawCircle(Color(0xFFFFD54F).copy(alpha = 0.30f), u * 0.62f, Offset(cx, feetY - u * 0.05f))
        drawCircle(Color(0xFFFFD54F).copy(alpha = 0.85f), u * 0.62f, Offset(cx, feetY - u * 0.05f),
            style = Stroke(width = u * 0.045f))
    }

    drawCat(c, cx, feetY, u)
}

private fun DrawScope.drawCatBubbles(c: CatAgent, geo: RoomGeometry, m: TextMeasurer) {
    val sc = geo.scale(c.d)
    val u = geo.width * CAT_UNIT * sc
    val cx = geo.projectX(c.x, c.d)
    val feetY = geo.floorY(c.d) - c.h * geo.heightUnit * sc

    c.emote?.let { e ->
        val res = m.measure(e, TextStyle(fontSize = (u * 0.36f).sp))
        drawText(res, topLeft = Offset(cx + u * 0.42f, feetY - u * 1.52f))
    }

    val text = c.speech ?: return
    val fs = (u * 0.20f).coerceIn(9f, 18f)
    val res = m.measure(text, TextStyle(fontSize = fs.sp, fontWeight = FontWeight.SemiBold))
    val padH = fs * 0.55f
    val padV = fs * 0.38f
    val bw = res.size.width + padH * 2
    val bh = res.size.height + padV * 2
    val bx = (cx - bw / 2f).coerceIn(geo.bounds.left + 4f, geo.bounds.right - bw - 4f)
    val by = feetY - u * 1.35f - bh

    drawRoundRect(Color(0xFF2A1F18).copy(alpha = 0.55f),
        Offset(bx + 2f, by + 2.5f), Size(bw, bh), CornerRadius(bh * 0.42f, bh * 0.42f))
    drawRoundRect(Color(0xFFFFF6E4), Offset(bx, by), Size(bw, bh),
        CornerRadius(bh * 0.42f, bh * 0.42f))
    drawRoundRect(Color(0xFF6D5137), Offset(bx, by), Size(bw, bh),
        CornerRadius(bh * 0.42f, bh * 0.42f), style = Stroke(width = 1.4f))
    val tail = Path().apply {
        moveTo(cx - bh * 0.20f, by + bh - 1f)
        lineTo(cx, by + bh + bh * 0.34f)
        lineTo(cx + bh * 0.20f, by + bh - 1f)
        close()
    }
    drawPath(tail, Color(0xFFFFF6E4))
    drawText(res, color = Color(0xFF3B2A1C), topLeft = Offset(bx + padH, by + padV))
}

// ═════════════════════════════════════════════════════════════════════════════
//  BUILD MODE HELPERS
// ═════════════════════════════════════════════════════════════════════════════

private fun DrawScope.drawZoneHints(geo: RoomGeometry, def: ObjectDef) {
    val c = Color(0xFF7ED957)
    when (def.zone) {
        PlacementZone.FLOOR_BACK -> {
            val y0 = geo.floorY(0.02f); val y1 = geo.floorY(0.18f)
            drawRect(c.copy(alpha = 0.16f), Offset(geo.bounds.left, y0),
                Size(geo.bounds.width, y1 - y0))
        }
        PlacementZone.FLOOR_FREE -> {
            val y0 = geo.floorY(0.24f); val y1 = geo.floorY(0.92f)
            drawRect(c.copy(alpha = 0.16f), Offset(geo.bounds.left, y0),
                Size(geo.bounds.width, y1 - y0))
        }
        PlacementZone.WALL -> {
            drawRect(Color(0xFFFFD54F).copy(alpha = 0.14f),
                Offset(geo.bounds.left, geo.bounds.top + geo.heightUnit * 0.12f),
                Size(geo.bounds.width, geo.heightUnit * 0.70f))
        }
        PlacementZone.CEILING -> {
            drawRect(Color(0xFFFFD54F).copy(alpha = 0.16f),
                Offset(geo.bounds.left, geo.bounds.top),
                Size(geo.bounds.width, geo.heightUnit * 0.16f))
        }
        PlacementZone.SURFACE -> Unit
    }
}

private fun DrawScope.drawGhost(
    def: ObjectDef, geo: RoomGeometry, x: Float, d: Float, ok: Boolean,
    sprites: Map<Int, ImageBitmap>, time: Float,
) {
    val sc = geo.scale(d)
    val w = geo.width * def.widthFrac * sc
    val h = w * def.aspect
    val cx = geo.projectX(x, d)
    val baseY = when (def.zone) {
        PlacementZone.WALL -> geo.floorY(d) - def.defaultH * geo.heightUnit * sc
        PlacementZone.CEILING -> geo.bounds.top + h
        else -> geo.floorY(d)
    }
    val tint = if (ok) Color(0xFF7ED957) else Color(0xFFE57373)

    (def.art as? ArtSource.Bitmap)?.let { art ->
        sprites[art.resId]?.let { bmp ->
            drawImage(
                image = bmp,
                srcOffset = IntOffset.Zero,
                srcSize = IntSize(bmp.width, bmp.height),
                dstOffset = IntOffset((cx - w / 2f).toInt(), (baseY - h).toInt()),
                dstSize = IntSize(w.toInt().coerceAtLeast(1), h.toInt().coerceAtLeast(1)),
                alpha = 0.75f,
            )
        }
    }
    if (def.art is ArtSource.Proc) {
        drawRoundRect(Color(0xFFBBBBBB).copy(alpha = 0.5f),
            Offset(cx - w / 2f, baseY - h), Size(w, h), CornerRadius(w * 0.08f, w * 0.08f))
    }
    drawRoundRect(tint.copy(alpha = 0.85f), Offset(cx - w / 2f, baseY - h), Size(w, h),
        CornerRadius(w * 0.08f, w * 0.08f), style = Stroke(width = 2.6f))
    if (def.footprint.w > 0f) {
        val fr = RoomRect.around(x, d, def.footprint)
        val p = Path().apply {
            val a = geo.project(fr.x0, fr.d0); val b = geo.project(fr.x1, fr.d0)
            val c2 = geo.project(fr.x1, fr.d1); val e = geo.project(fr.x0, fr.d1)
            moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c2.x, c2.y); lineTo(e.x, e.y); close()
        }
        drawPath(p, tint.copy(alpha = 0.28f))
        drawPath(p, tint, style = Stroke(width = 1.8f))
    }
}

// ═════════════════════════════════════════════════════════════════════════════
//  LABELS
// ═════════════════════════════════════════════════════════════════════════════

private fun DrawScope.drawFloorLabel(
    geo: RoomGeometry, def: FloorDef, m: TextMeasurer, unlocked: Boolean,
) {
    val fs = (geo.width * 0.030f).coerceIn(9f, 16f)
    val label = "${def.icon} ${def.index}. ${def.name}"
    val res = m.measure(label, TextStyle(fontSize = fs.sp, fontWeight = FontWeight.Bold))
    val padH = fs * 0.5f
    val bw = res.size.width + padH * 2
    val bh = res.size.height + fs * 0.34f
    val bx = geo.bounds.left + geo.width * 0.018f
    val by = geo.bounds.top + geo.width * 0.014f
    drawRoundRect(Color(0xFF1B140E).copy(alpha = 0.62f), Offset(bx, by), Size(bw, bh),
        CornerRadius(bh * 0.35f, bh * 0.35f))
    drawText(res, color = if (unlocked) Color(0xFFFFE9C4) else Color(0xFF9A8E7C),
        topLeft = Offset(bx + padH, by + fs * 0.17f))
}

private fun DrawScope.drawLockBadge(geo: RoomGeometry, def: FloorDef, m: TextMeasurer) {
    val fs = (geo.width * 0.036f).coerceIn(11f, 20f)
    val label = com.example.catsmatch_3meowquest.data.LanguageManager
        .get("shl.level_locked", "🔒 Уровень") + " ${def.requiredLevel}"
    val res = m.measure(label, TextStyle(fontSize = fs.sp, fontWeight = FontWeight.Bold))
    val padH = fs * 0.7f
    val bw = res.size.width + padH * 2
    val bh = res.size.height + fs * 0.55f
    val bx = geo.centerX - bw / 2f
    val by = geo.bounds.top + geo.bounds.height * 0.42f
    drawRoundRect(Color(0xFF2A1F14).copy(alpha = 0.92f), Offset(bx, by), Size(bw, bh),
        CornerRadius(bh * 0.4f, bh * 0.4f))
    drawRoundRect(Color(0xFFC79B54), Offset(bx, by), Size(bw, bh),
        CornerRadius(bh * 0.4f, bh * 0.4f), style = Stroke(width = 2f))
    drawText(res, color = Color(0xFFFFE3A8), topLeft = Offset(bx + padH, by + fs * 0.27f))
}
