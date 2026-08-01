package com.example.catsmatch_3meowquest.shelter.model

import androidx.compose.ui.graphics.Color
import com.example.catsmatch_3meowquest.data.LanguageManager
import com.example.catsmatch_3meowquest.shelter.core.Footprint
import com.example.catsmatch_3meowquest.shelter.core.RoomRect
import kotlin.math.abs

// ═════════════════════════════════════════════════════════════════════════════
//  FLOORS
// ═════════════════════════════════════════════════════════════════════════════

data class FloorDef(
    val index: Int,                 // 1 = ground floor
    private val ru: String,
    val icon: String,
    val wallColor: Color,
    val floorColor: Color,
    val requiredLevel: Int,
    val hasWindows: Boolean = true,
    val isAttic: Boolean = false,
) {
    val name: String get() = LanguageManager.get("floor.$index", ru)
}

object Floors {
    val ALL = listOf(
        FloorDef(1, "Гостиная", "🛋", Color(0xFFB9A48C), Color(0xFF9A5F2E), 1, hasWindows = true),
        FloorDef(2, "Кухня", "🍳", Color(0xFFAFA189), Color(0xFF9A5F2E), 3),
        FloorDef(3, "Спальня", "🛏", Color(0xFFB0A48E), Color(0xFF9A5F2E), 8),
        FloorDef(4, "Игровая", "🧶", Color(0xFFB5A28F), Color(0xFF9A5F2E), 14),
        FloorDef(5, "Санузел", "🚽", Color(0xFFAAA292), Color(0xFF9A5F2E), 20),
        FloorDef(6, "Мансарда", "⭐", Color(0xFF9E8C7A), Color(0xFF8C5527), 28, hasWindows = false, isAttic = true),
    )
    val COUNT = ALL.size
    fun byIndex(i: Int) = ALL.firstOrNull { it.index == i } ?: ALL.first()
}

// ═════════════════════════════════════════════════════════════════════════════
//  BOWL CONTENT
// ═════════════════════════════════════════════════════════════════════════════

enum class BowlContent(private val ru: String, val color: Color, val isDrink: Boolean) {
    DRY_FOOD("Сухой корм", Color(0xFF8A5A2B), false),
    WATER("Вода", Color(0xFF6FC3E8), true),
    MILK("Молоко", Color(0xFFF6F1E4), true);

    val title: String get() = LanguageManager.get("bowl.${name.lowercase()}", ru)
}

// ═════════════════════════════════════════════════════════════════════════════
//  A SMALL ITEM THAT CAN SIT ON A SURFACE AND BE KNOCKED OFF
// ═════════════════════════════════════════════════════════════════════════════

class Trinket(
    val uid: String,
    val defId: String,
    var x: Float,
    var d: Float,
    var h: Float,
    /** uid of the object it rests on, or null when lying on the floor. */
    var hostUid: String?,
) {
    val def: ObjectDef get() = Catalog[defId]

    var vx = 0f
    var vd = 0f
    var vh = 0f
    var falling = false
    var spin = 0f
    var spinVel = 0f
    var bounces = 0
    var settleTimer = 0f

    fun launch(dirX: Float) {
        hostUid = null
        falling = true
        vx = dirX * 0.09f
        vd = 0.055f
        vh = 0.10f
        spinVel = dirX * 5.2f
        bounces = 0
    }

    /** Simple gravity + bounce integration in room space. */
    fun step(dt: Float) {
        if (!falling) return
        vh -= 2.6f * dt
        x += vx * dt
        d = (d + vd * dt).coerceIn(0.20f, 0.96f)
        h += vh * dt
        spin += spinVel * dt
        if (h <= 0f) {
            h = 0f
            if (bounces < 2 && abs(vh) > 0.05f) {
                vh = -vh * 0.34f
                vx *= 0.55f
                vd *= 0.5f
                spinVel *= 0.5f
                bounces++
            } else {
                falling = false
                vh = 0f; vx = 0f; vd = 0f; spinVel = 0f
                settleTimer = 0f
            }
        }
        x = x.coerceIn(0.05f, 0.95f)
    }
}

// ═════════════════════════════════════════════════════════════════════════════
//  A PLACED OBJECT INSTANCE
// ═════════════════════════════════════════════════════════════════════════════

class PlacedObject(
    val uid: String,
    val defId: String,
    val floor: Int,
    var x: Float,
    var d: Float,
    /** Only meaningful for WALL / CEILING items. */
    var h: Float = 0f,
) {
    val def: ObjectDef get() = Catalog[defId]

    // ── animated / mutable state ───────────────────────────────────────────
    /** Bowls: 0 = empty, 1 = full. */
    var fill: Float = 0f
    var content: BowlContent = BowlContent.DRY_FOOD

    /** Bowl flipped over by a frustrated cat. */
    var tipped: Boolean = false
    var tipAngle: Float = 0f

    /** Fridge / oven door, 0 = closed, 1 = open (smoothed towards [doorTarget]). */
    var door: Float = 0f
    var doorTarget: Float = 0f

    /** Fridge: portions of food in stock. */
    var stock: Int = 0

    /** Litter box dirtiness 0..3. */
    var dirty: Int = 0

    /** Oven: -1 = idle, 0..1 = baking progress, 2 = ready (treats waiting). */
    var bakeProgress: Float = -1f
    var treatsLeft: Int = 0

    /** Reservation so two cats never use the same bowl at once. */
    var reservedBy: String? = null
    var occupantId: String? = null

    /** Small decorative wobble when a cat bumps into or interacts with it. */
    var wobble: Float = 0f

    /** Items resting on this object's surface. */
    val surfaceItems = ArrayList<Trinket>(4)

    /** Sort key used for painter's-algorithm rendering. */
    val dSort: Float get() = d

    val footRect: RoomRect
        get() = RoomRect.around(x, d, def.footprint)

    /** Rect of the walkable top surface, in room space. */
    val surfaceRect: RoomRect
        get() {
            val fp = if (def.footprint.w > 0f) def.footprint else Footprint(def.widthFrac, 0.07f)
            val inset = def.surfaceInset
            return RoomRect(
                x - fp.w * 0.5f + inset * fp.w,
                d - fp.depth * 0.5f,
                x + fp.w * 0.5f - inset * fp.w,
                d + fp.depth * 0.5f,
            )
        }

    fun isBowl() = defId == "bowl_food" || defId == "feeder_auto" || defId == "fountain_water"
    fun isDrinkBowl() = defId == "fountain_water"

    fun tick(dt: Float) {
        door += (doorTarget - door) * (1f - Math.pow(0.0005, dt.toDouble()).toFloat())
        if (abs(doorTarget - door) < 0.004f) door = doorTarget
        wobble *= Math.pow(0.02, dt.toDouble()).toFloat()
        tipAngle += ((if (tipped) 1f else 0f) - tipAngle) * (1f - Math.pow(0.004, dt.toDouble()).toFloat())
        surfaceItems.forEach { it.step(dt) }
    }
}

// ═════════════════════════════════════════════════════════════════════════════
//  CAT LOOK & PERSONALITY
// ═════════════════════════════════════════════════════════════════════════════

data class CatPalette(
    val fur: Color,
    val furDark: Color,
    val belly: Color,
    val stripe: Color,
    val eye: Color,
    val pattern: FurPattern,
)

enum class FurPattern { SOLID, TABBY, PATCHED, SOCKS, TUXEDO }

enum class Persona(
    private val ruTitle: String,
    val emoji: String,
    private val ruDesc: String,
) {
    LAZY("Ленивый", "😴", "Любит сладко поспать"),
    CURIOUS("Любопытный", "🔍", "Всё исследует и всё скидывает"),
    ACTIVE("Активный", "⚡", "Не может усидеть на месте"),
    TIMID("Пугливый", "🙈", "Прячется в уютных уголках"),
    AFFECTIONATE("Ласковый", "💕", "Ищет внимания"),
    SOCIAL("Общительный", "🤝", "Обожает других котиков");

    val title: String get() = LanguageManager.get("persona.${name.lowercase()}", ruTitle)
    val desc: String get() = LanguageManager.get("persona.${name.lowercase()}.desc", ruDesc)


    /** Personality multiplier applied to an advertised action. */
    fun multiplier(a: ActionKind): Float = when (this) {
        LAZY -> when (a) {
            ActionKind.SLEEP -> 2.2f; ActionKind.SIT -> 1.6f
            ActionKind.PLAY_TOY -> 0.5f; ActionKind.SCRATCH -> 0.7f
            else -> 1f
        }
        CURIOUS -> when (a) {
            ActionKind.KNOCK_OFF -> 2.5f; ActionKind.WATCH_WINDOW -> 2.0f
            ActionKind.SIT -> 1.35f; ActionKind.SLEEP -> 0.7f
            else -> 1f
        }
        ACTIVE -> when (a) {
            ActionKind.PLAY_TOY -> 2.3f; ActionKind.SCRATCH -> 1.6f
            ActionKind.KNOCK_OFF -> 1.5f; ActionKind.SLEEP -> 0.6f
            else -> 1f
        }
        TIMID -> when (a) {
            ActionKind.SLEEP -> 1.5f; ActionKind.SOCIALIZE -> 0.4f
            ActionKind.GROOM -> 1.4f
            else -> 1f
        }
        AFFECTIONATE -> when (a) {
            ActionKind.SOCIALIZE -> 1.7f; ActionKind.SIT -> 1.2f
            else -> 1f
        }
        SOCIAL -> when (a) {
            ActionKind.SOCIALIZE -> 2.4f; ActionKind.EAT_BOWL -> 1.3f
            else -> 1f
        }
    }
}

object CatLooks {
    val GINGER = CatPalette(
        Color(0xFFE8944A), Color(0xFFC46F2C), Color(0xFFFBE3C6),
        Color(0xFFB25F22), Color(0xFF4CAF50), FurPattern.TABBY,
    )
    val GREY = CatPalette(
        Color(0xFF9AA3AC), Color(0xFF757E88), Color(0xFFE7ECF0),
        Color(0xFF6B747E), Color(0xFF66BB6A), FurPattern.TABBY,
    )
    val BLACK = CatPalette(
        Color(0xFF4A4750), Color(0xFF322F38), Color(0xFF6A6672),
        Color(0xFF2A2830), Color(0xFFFFC107), FurPattern.SOCKS,
    )
    val WHITE = CatPalette(
        Color(0xFFF6F1E9), Color(0xFFD9D0C2), Color(0xFFFFFDF8),
        Color(0xFFE2D7C6), Color(0xFF4FC3F7), FurPattern.SOLID,
    )
    val CREAM = CatPalette(
        Color(0xFFEBCFA6), Color(0xFFCFAE81), Color(0xFFFCF0DC),
        Color(0xFFC9A277), Color(0xFF8D6E63), FurPattern.PATCHED,
    )
    val TUXEDO = CatPalette(
        Color(0xFF3C3A42), Color(0xFF26242B), Color(0xFFF7F4EE),
        Color(0xFF2A282F), Color(0xFF7ED957), FurPattern.TUXEDO,
    )
    val SIAMESE = CatPalette(
        Color(0xFFE7DAC6), Color(0xFF8C6A52), Color(0xFFFBF4E8),
        Color(0xFF6E5142), Color(0xFF4FA8D8), FurPattern.PATCHED,
    )
    val ALL = listOf(GINGER, GREY, BLACK, WHITE, CREAM, TUXEDO, SIAMESE)
}
