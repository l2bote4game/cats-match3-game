package com.example.catsmatch_3meowquest.shelter.model

import com.example.catsmatch_3meowquest.R
import com.example.catsmatch_3meowquest.data.LanguageManager
import com.example.catsmatch_3meowquest.shelter.core.Footprint

// ═════════════════════════════════════════════════════════════════════════════
//  PLACEMENT ZONES — where an object is allowed to live
// ═════════════════════════════════════════════════════════════════════════════

enum class PlacementZone(private val ru: String) {
    /** Standing on the floor, backed against the rear wall (red in the design sketch). */
    FLOOR_BACK("У стены"),

    /** Free-standing in the middle of the room (green in the design sketch). */
    FLOOR_FREE("По центру"),

    /** Hanging on the rear wall (yellow in the design sketch). */
    WALL("На стене"),

    /** Hanging from the ceiling. */
    CEILING("На потолке"),

    /** Sitting on top of a climbable surface (table / shelf). */
    SURFACE("На поверхности");

    val title: String get() = LanguageManager.get("zone.${name.lowercase()}", ru)
}

enum class ObjClass { FURNITURE, APPLIANCE, CARE, TOY, DECOR, TRINKET }

enum class BuildCategory(private val ru: String, val icon: String) {
    FURNITURE("Мебель", "🛋"),
    CARE("Уход", "🥣"),
    TOYS("Игрушки", "🧶"),
    DECOR("Декор", "🖼");

    val title: String get() = LanguageManager.get("cat.${name.lowercase()}", ru)
}

// ═════════════════════════════════════════════════════════════════════════════
//  NEEDS & ACTIONS
// ═════════════════════════════════════════════════════════════════════════════

enum class Need(private val ru: String, val icon: String, val decayPerHour: Float, val critical: Float) {
    HUNGER("Сытость", "🍗", 6.0f, 25f),
    THIRST("Жажда", "💧", 8.0f, 25f),
    ENERGY("Энергия", "⚡", 4.5f, 20f),
    FUN("Веселье", "🎾", 7.0f, 30f),
    SOCIAL("Общение", "🤝", 3.5f, 25f),
    HYGIENE("Чистота", "🧼", 3.0f, 30f),
    BLADDER("Туалет", "🚽", 9.0f, 20f),
    ATTENTION("Внимание", "🐾", 2.5f, 25f);

    val title: String get() = LanguageManager.get("need.${name.lowercase()}", ru)
}

enum class ActionKind(private val ru: String) {
    EAT_BOWL("кушает"),
    DRINK("пьёт"),
    PAW_FLIP("переворачивает миску"),
    USE_LITTER("в туалете"),
    SLEEP("спит"),
    SIT("отдыхает"),
    PLAY_TOY("играет"),
    SCRATCH("точит когти"),
    KNOCK_OFF("скидывает"),
    WATCH_WINDOW("смотрит в окно"),
    GROOM("умывается"),
    SOCIALIZE("общается"),
    EAT_TREAT("ест вкусняшку"),
    OPEN_FRIDGE("у холодильника"),
    COOK("готовит"),
    WANDER("гуляет");

    val label: String get() = LanguageManager.get("act.${name.lowercase()}", ru)
}

/**
 * An object "advertises" what it can do for a cat — Sims-style affordance broadcasting.
 * The brain scores every advertised affordance and picks the most useful one.
 */
data class Affordance(
    val action: ActionKind,
    val gains: Map<Need, Float>,
    val durationSec: Float,
    /** Only one cat at a time (bowl, litter box, bed). */
    val exclusive: Boolean = true,
    /** The cat must first jump onto the object's surface. */
    val onSurface: Boolean = false,
    val baseAppeal: Float = 1f,
)

// ═════════════════════════════════════════════════════════════════════════════
//  ART SOURCE
// ═════════════════════════════════════════════════════════════════════════════

sealed class ArtSource {
    data class Bitmap(val resId: Int) : ArtSource()
    data class Proc(val kind: ProcKind) : ArtSource()
}

enum class ProcKind { FRIDGE, STOVE, SOFA, ARMCHAIR, TABLE, BOOKCASE, WINDOW }

/**
 * Where the food / liquid sits inside a bowl sprite, normalised to the sprite box
 * (0,0 = top-left, 1,1 = bottom-right). The renderer reveals the artist's painted
 * contents upwards from [cy] + [h]/2 in proportion to the fill level, so a bowl
 * genuinely reads as empty, half-full or full.
 */
data class ContentSpot(val cx: Float, val cy: Float, val w: Float, val h: Float)

// ═════════════════════════════════════════════════════════════════════════════
//  OBJECT DEFINITION
// ═════════════════════════════════════════════════════════════════════════════

data class ObjectDef(
    val id: String,
    val name: String,
    val zone: PlacementZone,
    val cls: ObjClass,
    val category: BuildCategory,
    val art: ArtSource,
    /** Visual width as a fraction of the room's interior width. */
    val widthFrac: Float,
    /** Sprite aspect ratio = height / width. */
    val aspect: Float,
    /** Collision footprint on the floor, in room units (x, d). */
    val footprint: Footprint,
    val solid: Boolean = true,
    val climbable: Boolean = false,
    /**
     * Lies flat on the floorboards (rugs, mats). Flat objects are painted with the floor
     * itself instead of joining the depth-sorted layer, so a cat standing on a rug is
     * never swallowed by it.
     */
    val flat: Boolean = false,
    /**
     * Where the walkable surface sits on the sprite, as a fraction of sprite height
     * measured from its base (0 = floor level, 1 = top of the sprite).
     * The absolute height is derived at runtime from the sprite geometry, so a cat
     * always lands exactly on the tabletop / cushion / shelf board.
     */
    val surfaceFrac: Float = 1f,
    /** How much narrower the surface is than the visual width, per side. */
    val surfaceInset: Float = 0.12f,
    val affordances: List<Affordance> = emptyList(),
    /** Sprite variant with the painted contents removed; drawn as the base for bowls. */
    val emptyArt: Int? = null,
    /** Region of the sprite that holds food or liquid. */
    val content: ContentSpot? = null,
    val costCoins: Int = 0,
    /** For WALL / CEILING items: default height anchor. */
    val defaultH: Float = 0.6f,
    /** Extra depth offset applied when rendering (back-wall furniture sits slightly forward). */
    val depthBias: Float = 0f,
) {
    val isFloor: Boolean get() = zone == PlacementZone.FLOOR_BACK || zone == PlacementZone.FLOOR_FREE

    /** Localised name; falls back to the Russian [name] when a key is missing. */
    val displayName: String get() = LanguageManager.get("obj.$id", name)
}

// ═════════════════════════════════════════════════════════════════════════════
//  CATALOG
// ═════════════════════════════════════════════════════════════════════════════

object Catalog {

    private fun aff(
        action: ActionKind,
        duration: Float,
        vararg gains: Pair<Need, Float>,
        exclusive: Boolean = true,
        onSurface: Boolean = false,
        appeal: Float = 1f,
    ) = Affordance(action, gains.toMap(), duration, exclusive, onSurface, appeal)

    val ALL: List<ObjectDef> = listOf(

        // ── APPLIANCES (procedural, FLOOR_BACK) ─────────────────────────────
        ObjectDef(
            id = "fridge", name = "Холодильник",
            zone = PlacementZone.FLOOR_BACK, cls = ObjClass.APPLIANCE, category = BuildCategory.FURNITURE,
            art = ArtSource.Proc(ProcKind.FRIDGE),
            widthFrac = 0.145f, aspect = 1.62f,
            footprint = Footprint(0.145f, 0.13f),
            solid = true, climbable = true, surfaceFrac = 1.00f, surfaceInset = 0.18f,
            affordances = listOf(
                aff(ActionKind.OPEN_FRIDGE, 3f, Need.FUN to 4f, appeal = 0.25f),
            ),
            costCoins = 900, depthBias = 0.01f,
        ),
        ObjectDef(
            id = "stove", name = "Плита с духовкой",
            zone = PlacementZone.FLOOR_BACK, cls = ObjClass.APPLIANCE, category = BuildCategory.FURNITURE,
            art = ArtSource.Proc(ProcKind.STOVE),
            widthFrac = 0.15f, aspect = 1.05f,
            footprint = Footprint(0.15f, 0.13f),
            solid = true, climbable = false,
            affordances = emptyList(), // treat-eating is injected dynamically when baking finishes
            costCoins = 800,
        ),

        // ── SOFT FURNITURE (procedural) ─────────────────────────────────────
        ObjectDef(
            id = "sofa", name = "Диван",
            zone = PlacementZone.FLOOR_BACK, cls = ObjClass.FURNITURE, category = BuildCategory.FURNITURE,
            art = ArtSource.Proc(ProcKind.SOFA),
            widthFrac = 0.27f, aspect = 0.55f,
            footprint = Footprint(0.27f, 0.14f),
            solid = true, climbable = true, surfaceFrac = 0.50f, surfaceInset = 0.14f,
            affordances = listOf(
                aff(ActionKind.SIT, 14f, Need.ENERGY to 22f, Need.FUN to 6f, onSurface = true, appeal = 1.1f),
                aff(ActionKind.SLEEP, 34f, Need.ENERGY to 55f, Need.HYGIENE to 4f, onSurface = true, appeal = 0.9f),
            ),
            costCoins = 600,
        ),
        ObjectDef(
            id = "armchair", name = "Кресло",
            zone = PlacementZone.FLOOR_BACK, cls = ObjClass.FURNITURE, category = BuildCategory.FURNITURE,
            art = ArtSource.Proc(ProcKind.ARMCHAIR),
            widthFrac = 0.135f, aspect = 0.90f,
            footprint = Footprint(0.135f, 0.125f),
            solid = true, climbable = true, surfaceFrac = 0.46f, surfaceInset = 0.16f,
            affordances = listOf(
                aff(ActionKind.SIT, 12f, Need.ENERGY to 18f, Need.FUN to 5f, onSurface = true),
            ),
            costCoins = 380,
        ),
        ObjectDef(
            id = "table", name = "Стол",
            zone = PlacementZone.FLOOR_FREE, cls = ObjClass.FURNITURE, category = BuildCategory.FURNITURE,
            art = ArtSource.Proc(ProcKind.TABLE),
            widthFrac = 0.21f, aspect = 0.56f,
            // only the legs block movement — the top overhangs
            footprint = Footprint(0.185f, 0.085f),
            solid = true, climbable = true, surfaceFrac = 1.00f, surfaceInset = 0.06f,
            affordances = listOf(
                aff(ActionKind.SIT, 10f, Need.ENERGY to 10f, Need.FUN to 10f, onSurface = true, appeal = 1.15f),
                aff(ActionKind.KNOCK_OFF, 3.2f, Need.FUN to 22f, onSurface = true, appeal = 1.4f),
            ),
            costCoins = 340,
        ),

        // ── CABINETS (bitmap) ───────────────────────────────────────────────
        ObjectDef(
            id = "cabinet_white", name = "Шкаф белый",
            zone = PlacementZone.FLOOR_BACK, cls = ObjClass.FURNITURE, category = BuildCategory.FURNITURE,
            art = ArtSource.Bitmap(R.drawable.cabinet_white),
            widthFrac = 0.14f, aspect = 121f / 138f,
            footprint = Footprint(0.14f, 0.11f),
            climbable = true, surfaceFrac = 1.00f,
            costCoins = 420,
        ),
        ObjectDef(
            id = "cabinet_green", name = "Шкаф зелёный",
            zone = PlacementZone.FLOOR_BACK, cls = ObjClass.FURNITURE, category = BuildCategory.FURNITURE,
            art = ArtSource.Bitmap(R.drawable.cabinet_green),
            widthFrac = 0.135f, aspect = 125f / 130f,
            footprint = Footprint(0.135f, 0.11f),
            climbable = true, surfaceFrac = 1.00f,
            costCoins = 420,
        ),
        ObjectDef(
            id = "cabinet_wood", name = "Шкаф деревянный",
            zone = PlacementZone.FLOOR_BACK, cls = ObjClass.FURNITURE, category = BuildCategory.FURNITURE,
            art = ArtSource.Bitmap(R.drawable.cabinet_wood),
            widthFrac = 0.14f, aspect = 124f / 141f,
            footprint = Footprint(0.14f, 0.11f),
            climbable = true, surfaceFrac = 1.00f,
            costCoins = 420,
        ),
        ObjectDef(
            id = "shelf_books", name = "Книжный шкаф",
            zone = PlacementZone.FLOOR_BACK, cls = ObjClass.FURNITURE, category = BuildCategory.FURNITURE,
            art = ArtSource.Bitmap(R.drawable.shelf_books),
            widthFrac = 0.155f, aspect = 99f / 152f,
            footprint = Footprint(0.155f, 0.10f),
            climbable = true, surfaceFrac = 1.00f,
            affordances = listOf(
                aff(ActionKind.KNOCK_OFF, 3.2f, Need.FUN to 18f, onSurface = true, appeal = 1.2f),
            ),
            costCoins = 460,
        ),

        // ── BEDS & CAT BEDS ─────────────────────────────────────────────────
        ObjectDef(
            id = "bed_wood", name = "Кровать деревянная",
            zone = PlacementZone.FLOOR_BACK, cls = ObjClass.FURNITURE, category = BuildCategory.FURNITURE,
            art = ArtSource.Bitmap(R.drawable.bed_wood),
            widthFrac = 0.225f, aspect = 107f / 189f,
            footprint = Footprint(0.225f, 0.15f),
            climbable = true, surfaceFrac = 0.56f, surfaceInset = 0.16f,
            affordances = listOf(
                aff(ActionKind.SLEEP, 42f, Need.ENERGY to 72f, Need.HYGIENE to 6f, onSurface = true, appeal = 1.25f),
                aff(ActionKind.SIT, 12f, Need.ENERGY to 12f, onSurface = true, appeal = 0.7f),
            ),
            costCoins = 700,
        ),
        ObjectDef(
            id = "bed_white", name = "Кровать белая",
            zone = PlacementZone.FLOOR_BACK, cls = ObjClass.FURNITURE, category = BuildCategory.FURNITURE,
            art = ArtSource.Bitmap(R.drawable.bed_white),
            widthFrac = 0.23f, aspect = 109f / 207f,
            footprint = Footprint(0.23f, 0.15f),
            climbable = true, surfaceFrac = 0.56f, surfaceInset = 0.16f,
            affordances = listOf(
                aff(ActionKind.SLEEP, 42f, Need.ENERGY to 72f, Need.HYGIENE to 6f, onSurface = true, appeal = 1.25f),
            ),
            costCoins = 700,
        ),
        ObjectDef(
            id = "catbed_pink", name = "Лежанка розовая",
            zone = PlacementZone.FLOOR_FREE, cls = ObjClass.CARE, category = BuildCategory.CARE,
            art = ArtSource.Bitmap(R.drawable.catbed_pink),
            widthFrac = 0.175f, aspect = 75f / 184f,
            footprint = Footprint(0.16f, 0.10f),
            solid = false,               // the cat climbs into it, doesn't bump into it
            climbable = false,
            affordances = listOf(
                aff(ActionKind.SLEEP, 40f, Need.ENERGY to 68f, Need.HYGIENE to 5f, appeal = 1.45f),
                aff(ActionKind.SIT, 12f, Need.ENERGY to 14f, appeal = 0.8f),
            ),
            costCoins = 260,
        ),
        ObjectDef(
            id = "catbed_beige", name = "Лежанка плетёная",
            zone = PlacementZone.FLOOR_FREE, cls = ObjClass.CARE, category = BuildCategory.CARE,
            art = ArtSource.Bitmap(R.drawable.catbed_beige),
            widthFrac = 0.17f, aspect = 73f / 178f,
            footprint = Footprint(0.155f, 0.10f),
            solid = false,
            affordances = listOf(
                aff(ActionKind.SLEEP, 40f, Need.ENERGY to 68f, Need.HYGIENE to 5f, appeal = 1.45f),
            ),
            costCoins = 260,
        ),

        // ── BOWLS / FEEDING ─────────────────────────────────────────────────
        ObjectDef(
            id = "bowl_food", name = "Миска для корма",
            zone = PlacementZone.FLOOR_FREE, cls = ObjClass.CARE, category = BuildCategory.CARE,
            art = ArtSource.Bitmap(R.drawable.bowl_food),
            widthFrac = 0.105f, aspect = 54f / 120f,
            footprint = Footprint(0.085f, 0.055f),
            solid = false,
            affordances = listOf(
                aff(ActionKind.EAT_BOWL, 6f, Need.HUNGER to 38f, Need.FUN to 6f, appeal = 1.6f),
                aff(ActionKind.PAW_FLIP, 2.6f, Need.FUN to 10f, appeal = 0.5f),
            ),
            emptyArt = R.drawable.bowl_food_empty,
            content = ContentSpot(0.50f, 0.24f, 0.78f, 0.44f),
            costCoins = 120,
        ),
        ObjectDef(
            id = "feeder_auto", name = "Автокормушка",
            zone = PlacementZone.FLOOR_FREE, cls = ObjClass.CARE, category = BuildCategory.CARE,
            art = ArtSource.Bitmap(R.drawable.feeder_auto),
            widthFrac = 0.09f, aspect = 102f / 93f,
            footprint = Footprint(0.085f, 0.07f),
            solid = true,
            affordances = listOf(
                aff(ActionKind.EAT_BOWL, 6f, Need.HUNGER to 40f, appeal = 1.55f),
            ),
            emptyArt = R.drawable.feeder_auto_empty,
            content = ContentSpot(0.37f, 0.74f, 0.62f, 0.22f),
            costCoins = 540,
        ),
        ObjectDef(
            id = "fountain_water", name = "Поилка-фонтан",
            zone = PlacementZone.FLOOR_FREE, cls = ObjClass.CARE, category = BuildCategory.CARE,
            art = ArtSource.Bitmap(R.drawable.fountain_water),
            widthFrac = 0.10f, aspect = 79f / 112f,
            footprint = Footprint(0.09f, 0.065f),
            solid = false,
            affordances = listOf(
                aff(ActionKind.DRINK, 4.5f, Need.THIRST to 48f, Need.FUN to 4f, appeal = 1.6f),
            ),
            emptyArt = R.drawable.fountain_water_empty,
            content = ContentSpot(0.50f, 0.40f, 0.80f, 0.20f),
            costCoins = 300,
        ),

        // ── LITTER ──────────────────────────────────────────────────────────
        ObjectDef(
            id = "litter_hooded", name = "Лоток закрытый",
            zone = PlacementZone.FLOOR_FREE, cls = ObjClass.CARE, category = BuildCategory.CARE,
            art = ArtSource.Bitmap(R.drawable.litter_hooded),
            widthFrac = 0.14f, aspect = 79f / 141f,
            footprint = Footprint(0.125f, 0.085f),
            solid = true,
            affordances = listOf(
                aff(ActionKind.USE_LITTER, 7f, Need.BLADDER to 92f, Need.HYGIENE to 6f, appeal = 1.8f),
            ),
            costCoins = 220,
        ),
        ObjectDef(
            id = "litter_open", name = "Лоток открытый",
            zone = PlacementZone.FLOOR_FREE, cls = ObjClass.CARE, category = BuildCategory.CARE,
            art = ArtSource.Bitmap(R.drawable.litter_open),
            widthFrac = 0.135f, aspect = 74f / 135f,
            footprint = Footprint(0.12f, 0.08f),
            solid = false,
            affordances = listOf(
                aff(ActionKind.USE_LITTER, 7f, Need.BLADDER to 90f, appeal = 1.7f),
            ),
            costCoins = 160,
        ),

        // ── SCRATCHERS ──────────────────────────────────────────────────────
        ObjectDef(
            id = "scratcher_post", name = "Когтеточка",
            zone = PlacementZone.FLOOR_FREE, cls = ObjClass.TOY, category = BuildCategory.TOYS,
            art = ArtSource.Bitmap(R.drawable.scratcher_post),
            widthFrac = 0.08f, aspect = 87f / 80f,
            footprint = Footprint(0.06f, 0.05f),
            solid = true,
            affordances = listOf(
                aff(ActionKind.SCRATCH, 5.5f, Need.FUN to 20f, Need.HYGIENE to 10f, appeal = 1.25f),
            ),
            costCoins = 200,
        ),
        ObjectDef(
            id = "scratcher_tower", name = "Игровой комплекс",
            zone = PlacementZone.FLOOR_FREE, cls = ObjClass.TOY, category = BuildCategory.TOYS,
            art = ArtSource.Bitmap(R.drawable.scratcher_tower),
            widthFrac = 0.13f, aspect = 109f / 123f,
            footprint = Footprint(0.11f, 0.08f),
            solid = true, climbable = true, surfaceFrac = 1.00f, surfaceInset = 0.22f,
            affordances = listOf(
                aff(ActionKind.SCRATCH, 5.5f, Need.FUN to 22f, Need.HYGIENE to 10f, appeal = 1.3f),
                aff(ActionKind.SLEEP, 30f, Need.ENERGY to 48f, onSurface = true, appeal = 1.0f),
                aff(ActionKind.SIT, 10f, Need.FUN to 12f, onSurface = true, appeal = 1.1f),
            ),
            costCoins = 640,
        ),

        // ── RUGS (flat, walkable) ───────────────────────────────────────────
        ObjectDef(
            id = "rug_oval", name = "Коврик овальный",
            zone = PlacementZone.FLOOR_FREE, cls = ObjClass.DECOR, category = BuildCategory.DECOR,
            art = ArtSource.Bitmap(R.drawable.rug_oval),
            widthFrac = 0.20f, aspect = 42f / 147f,
            footprint = Footprint.NONE, solid = false, flat = true,
            affordances = listOf(
                aff(ActionKind.GROOM, 6f, Need.HYGIENE to 22f, exclusive = false, appeal = 0.8f),
            ),
            costCoins = 140,
        ),
        ObjectDef(
            id = "rug_cat", name = "Коврик-котик",
            zone = PlacementZone.FLOOR_FREE, cls = ObjClass.DECOR, category = BuildCategory.DECOR,
            art = ArtSource.Bitmap(R.drawable.rug_cat),
            widthFrac = 0.18f, aspect = 42f / 131f,
            footprint = Footprint.NONE, solid = false, flat = true,
            affordances = listOf(
                aff(ActionKind.GROOM, 6f, Need.HYGIENE to 22f, exclusive = false, appeal = 0.85f),
            ),
            costCoins = 140,
        ),

        // ── TOYS (small, floor, playable) ───────────────────────────────────
        ObjectDef(
            id = "toy_yarn_pink", name = "Клубок розовый",
            zone = PlacementZone.FLOOR_FREE, cls = ObjClass.TOY, category = BuildCategory.TOYS,
            art = ArtSource.Bitmap(R.drawable.toy_yarn_pink),
            widthFrac = 0.065f, aspect = 61f / 131f,
            footprint = Footprint(0.04f, 0.03f), solid = true,
            affordances = listOf(
                aff(ActionKind.PLAY_TOY, 8f, Need.FUN to 32f, Need.ENERGY to -6f, appeal = 1.4f),
            ),
            costCoins = 60,
        ),
        ObjectDef(
            id = "toy_yarn_green", name = "Клубок зелёный",
            zone = PlacementZone.FLOOR_FREE, cls = ObjClass.TOY, category = BuildCategory.TOYS,
            art = ArtSource.Bitmap(R.drawable.toy_yarn_green),
            widthFrac = 0.065f, aspect = 61f / 131f,
            footprint = Footprint(0.04f, 0.03f), solid = true,
            affordances = listOf(
                aff(ActionKind.PLAY_TOY, 8f, Need.FUN to 32f, Need.ENERGY to -6f, appeal = 1.4f),
            ),
            costCoins = 60,
        ),
        ObjectDef(
            id = "toy_mouse", name = "Мышка",
            zone = PlacementZone.FLOOR_FREE, cls = ObjClass.TOY, category = BuildCategory.TOYS,
            art = ArtSource.Bitmap(R.drawable.toy_mouse),
            widthFrac = 0.06f, aspect = 68f / 115f,
            footprint = Footprint(0.035f, 0.028f), solid = true,
            affordances = listOf(
                aff(ActionKind.PLAY_TOY, 8f, Need.FUN to 34f, Need.ENERGY to -7f, appeal = 1.45f),
            ),
            costCoins = 70,
        ),
        ObjectDef(
            id = "toy_fish", name = "Рыбка",
            zone = PlacementZone.FLOOR_FREE, cls = ObjClass.TOY, category = BuildCategory.TOYS,
            art = ArtSource.Bitmap(R.drawable.toy_fish),
            widthFrac = 0.07f, aspect = 54f / 129f,
            footprint = Footprint(0.04f, 0.028f), solid = true,
            affordances = listOf(
                aff(ActionKind.PLAY_TOY, 8f, Need.FUN to 33f, Need.ENERGY to -6f, appeal = 1.4f),
            ),
            costCoins = 70,
        ),

        // ── WALL SHELVES (climbable from a nearby floor object or a jump) ───
        ObjectDef(
            id = "shelf_empty", name = "Полка",
            zone = PlacementZone.WALL, cls = ObjClass.FURNITURE, category = BuildCategory.DECOR,
            art = ArtSource.Bitmap(R.drawable.shelf_empty),
            widthFrac = 0.165f, aspect = 83f / 159f,
            footprint = Footprint.NONE, solid = false,
            climbable = true, surfaceFrac = 1.00f, surfaceInset = 0.10f,
            affordances = listOf(
                aff(ActionKind.SIT, 12f, Need.FUN to 14f, Need.ENERGY to 8f, onSurface = true, appeal = 1.2f),
                aff(ActionKind.KNOCK_OFF, 3.2f, Need.FUN to 20f, onSurface = true, appeal = 1.35f),
            ),
            costCoins = 220, defaultH = 0.52f,
        ),
        ObjectDef(
            id = "shelf_perch", name = "Полка с лежанкой",
            zone = PlacementZone.WALL, cls = ObjClass.FURNITURE, category = BuildCategory.DECOR,
            art = ArtSource.Bitmap(R.drawable.shelf_perch),
            widthFrac = 0.19f, aspect = 71f / 191f,
            footprint = Footprint.NONE, solid = false,
            climbable = true, surfaceFrac = 0.74f, surfaceInset = 0.10f,
            affordances = listOf(
                aff(ActionKind.SLEEP, 34f, Need.ENERGY to 58f, onSurface = true, appeal = 1.3f),
                aff(ActionKind.SIT, 12f, Need.FUN to 16f, onSurface = true, appeal = 1.25f),
                aff(ActionKind.KNOCK_OFF, 3.2f, Need.FUN to 20f, onSurface = true, appeal = 1.2f),
            ),
            costCoins = 340, defaultH = 0.60f,
        ),

        // ── WALL DECOR ──────────────────────────────────────────────────────
        ObjectDef(
            id = "deco_photo", name = "Фотография",
            zone = PlacementZone.WALL, cls = ObjClass.TRINKET, category = BuildCategory.DECOR,
            art = ArtSource.Bitmap(R.drawable.deco_photo),
            widthFrac = 0.08f, aspect = 59f / 82f,
            footprint = Footprint.NONE, solid = false,
            costCoins = 90, defaultH = 0.72f,
        ),
        ObjectDef(
            id = "plant_hang_ivy", name = "Подвесной плющ",
            zone = PlacementZone.CEILING, cls = ObjClass.DECOR, category = BuildCategory.DECOR,
            art = ArtSource.Bitmap(R.drawable.plant_hang_ivy),
            widthFrac = 0.075f, aspect = 102f / 65f,
            footprint = Footprint.NONE, solid = false,
            costCoins = 130, defaultH = 1.0f,
        ),
        ObjectDef(
            id = "plant_hang_fern", name = "Подвесной папоротник",
            zone = PlacementZone.CEILING, cls = ObjClass.DECOR, category = BuildCategory.DECOR,
            art = ArtSource.Bitmap(R.drawable.plant_hang_fern),
            widthFrac = 0.085f, aspect = 93f / 81f,
            footprint = Footprint.NONE, solid = false,
            costCoins = 130, defaultH = 1.0f,
        ),
        ObjectDef(
            id = "deco_garland", name = "Гирлянда",
            zone = PlacementZone.CEILING, cls = ObjClass.DECOR, category = BuildCategory.DECOR,
            art = ArtSource.Bitmap(R.drawable.deco_garland),
            widthFrac = 0.17f, aspect = 96f / 142f,
            footprint = Footprint.NONE, solid = false,
            costCoins = 180, defaultH = 1.0f,
        ),

        // ── FLOOR PLANTS ────────────────────────────────────────────────────
        ObjectDef(
            id = "plant_pot_leafy", name = "Цветок в горшке",
            zone = PlacementZone.FLOOR_BACK, cls = ObjClass.DECOR, category = BuildCategory.DECOR,
            art = ArtSource.Bitmap(R.drawable.plant_pot_leafy),
            widthFrac = 0.085f, aspect = 100f / 92f,
            footprint = Footprint(0.055f, 0.05f), solid = true,
            costCoins = 110,
        ),
        ObjectDef(
            id = "plant_monstera", name = "Монстера",
            zone = PlacementZone.FLOOR_BACK, cls = ObjClass.DECOR, category = BuildCategory.DECOR,
            art = ArtSource.Bitmap(R.drawable.plant_monstera),
            widthFrac = 0.085f, aspect = 99f / 85f,
            footprint = Footprint(0.055f, 0.05f), solid = true,
            costCoins = 130,
        ),
        ObjectDef(
            id = "plant_lavender", name = "Лаванда",
            zone = PlacementZone.SURFACE, cls = ObjClass.TRINKET, category = BuildCategory.DECOR,
            art = ArtSource.Bitmap(R.drawable.plant_lavender),
            widthFrac = 0.06f, aspect = 79f / 67f,
            footprint = Footprint.NONE, solid = false,
            costCoins = 90,
        ),
        ObjectDef(
            id = "plant_tulips", name = "Тюльпаны",
            zone = PlacementZone.SURFACE, cls = ObjClass.TRINKET, category = BuildCategory.DECOR,
            art = ArtSource.Bitmap(R.drawable.plant_tulips),
            widthFrac = 0.055f, aspect = 80f / 61f,
            footprint = Footprint.NONE, solid = false,
            costCoins = 90,
        ),
        ObjectDef(
            id = "lamp_table", name = "Лампа",
            zone = PlacementZone.SURFACE, cls = ObjClass.TRINKET, category = BuildCategory.DECOR,
            art = ArtSource.Bitmap(R.drawable.lamp_table),
            widthFrac = 0.05f, aspect = 60f / 52f,
            footprint = Footprint.NONE, solid = false,
            costCoins = 80,
        ),
        ObjectDef(
            id = "deco_candles", name = "Свечи",
            zone = PlacementZone.SURFACE, cls = ObjClass.TRINKET, category = BuildCategory.DECOR,
            art = ArtSource.Bitmap(R.drawable.deco_candles),
            widthFrac = 0.075f, aspect = 53f / 88f,
            footprint = Footprint.NONE, solid = false,
            costCoins = 70,
        ),
    )

    /**
     * Windows are drawn by the house renderer, not by the object layer, but they still need
     * to exist as objects so the brain can advertise "watch the birds" as a real destination.
     * costCoins = -1 keeps them out of the build catalogue.
     */
    val WINDOW = ObjectDef(
        id = "window", name = "Окно",
        zone = PlacementZone.WALL, cls = ObjClass.DECOR, category = BuildCategory.DECOR,
        art = ArtSource.Proc(ProcKind.WINDOW),
        widthFrac = 0.07f, aspect = 1.8f,
        footprint = Footprint.NONE, solid = false,
        affordances = listOf(
            Affordance(ActionKind.WATCH_WINDOW, mapOf(Need.FUN to 16f, Need.ATTENTION to 10f), 11f,
                exclusive = true, onSurface = false, baseAppeal = 1.15f),
        ),
        costCoins = -1, defaultH = 0.55f,
    )

    private val byId = (ALL + WINDOW).associateBy { it.id }
    operator fun get(id: String): ObjectDef = byId[id] ?: ALL.first()
    fun find(id: String): ObjectDef? = byId[id]

    fun inCategory(c: BuildCategory) = ALL.filter { it.category == c }

    /** Small items that can be knocked off a surface. */
    val TRINKETS = ALL.filter { it.cls == ObjClass.TRINKET && it.zone == PlacementZone.SURFACE }
}
