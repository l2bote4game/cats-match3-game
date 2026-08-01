package com.example.catsmatch_3meowquest.shelter

import com.example.catsmatch_3meowquest.data.ShelterRepository
import com.example.catsmatch_3meowquest.shelter.model.CatLooks
import com.example.catsmatch_3meowquest.shelter.model.Floors
import com.example.catsmatch_3meowquest.shelter.model.Persona
import com.example.catsmatch_3meowquest.shelter.sim.CatAgent
import com.example.catsmatch_3meowquest.shelter.sim.ShelterWorld

/**
 * Single long-lived instance of the shelter simulation, so cats keep living their
 * lives while the player is off playing match-3.
 *
 * DEV_UNLOCK_ALL opens every floor and fills every room with a full test set of
 * objects — exactly what's needed to exercise collisions, pathing, jumping,
 * the elevator and the baking event in one session.
 */
object ShelterGame {

    const val DEV_UNLOCK_ALL = true

    val world: ShelterWorld by lazy { buildWorld() }

    private fun buildWorld(): ShelterWorld {
        val w = ShelterWorld()

        w.unlockedFloors = if (DEV_UNLOCK_ALL) {
            Floors.ALL.map { it.index }.toSet()
        } else {
            Floors.ALL.filter { it.requiredLevel <= 1 }.map { it.index }.toSet()
        }

        w.onSpendCoins = { amount -> ShelterRepository.spendCoins(amount) }

        seedFurniture(w)
        seedCats(w)
        return w
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  TEST FURNITURE — every room gets objects from every zone
    // ═════════════════════════════════════════════════════════════════════════

    private fun seedFurniture(w: ShelterWorld) {

        // ── FLOOR 1 · Гостиная ────────────────────────────────────────────
        w.place(1, "cabinet_wood", 0.10f, 0.09f)
        w.place(1, "sofa", 0.32f, 0.10f)
        w.place(1, "armchair", 0.56f, 0.10f)
        w.place(1, "plant_monstera", 0.70f, 0.09f)
        val t1 = w.place(1, "table", 0.34f, 0.56f)
        w.placeOnSurface(t1, "lamp_table", -0.045f)
        w.placeOnSurface(t1, "plant_tulips", 0.045f)
        w.place(1, "rug_oval", 0.60f, 0.80f)
        w.place(1, "catbed_pink", 0.62f, 0.46f)
        w.place(1, "bowl_food", 0.14f, 0.66f)
        w.place(1, "fountain_water", 0.26f, 0.70f)
        w.place(1, "toy_yarn_pink", 0.72f, 0.72f)
        w.place(1, "deco_photo", 0.20f, 0.075f, 0.74f)
        val s1 = w.place(1, "shelf_empty", 0.66f, 0.075f, 0.56f)
        w.placeOnSurface(s1, "deco_candles", 0f)
        w.place(1, "plant_hang_ivy", 0.46f, 0.075f, 1f)

        // ── FLOOR 2 · Кухня ───────────────────────────────────────────────
        w.place(2, "fridge", 0.14f, 0.09f)
        w.place(2, "stove", 0.34f, 0.09f)
        w.place(2, "cabinet_white", 0.53f, 0.09f)
        w.place(2, "shelf_books", 0.72f, 0.09f)
        w.place(2, "bowl_food", 0.26f, 0.62f)
        w.place(2, "fountain_water", 0.40f, 0.64f)
        w.place(2, "feeder_auto", 0.55f, 0.58f)
        val t2 = w.place(2, "table", 0.24f, 0.86f)
        w.placeOnSurface(t2, "deco_candles", 0f)
        w.place(2, "rug_cat", 0.68f, 0.82f)
        w.place(2, "shelf_empty", 0.44f, 0.075f, 0.60f)
        w.place(2, "plant_hang_fern", 0.62f, 0.075f, 1f)

        // ── FLOOR 3 · Спальня ─────────────────────────────────────────────
        w.place(3, "bed_wood", 0.24f, 0.10f)
        w.place(3, "cabinet_green", 0.50f, 0.09f)
        w.place(3, "plant_pot_leafy", 0.66f, 0.09f)
        w.place(3, "catbed_beige", 0.52f, 0.52f)
        w.place(3, "catbed_pink", 0.30f, 0.72f)
        w.place(3, "bowl_food", 0.70f, 0.66f)
        w.place(3, "toy_mouse", 0.62f, 0.80f)
        val s3 = w.place(3, "shelf_perch", 0.72f, 0.075f, 0.60f)
        w.placeOnSurface(s3, "plant_lavender", 0.05f)
        w.place(3, "deco_photo", 0.36f, 0.075f, 0.76f)

        // ── FLOOR 4 · Игровая ─────────────────────────────────────────────
        w.place(4, "sofa", 0.58f, 0.10f)
        w.place(4, "cabinet_wood", 0.14f, 0.09f)
        w.place(4, "scratcher_tower", 0.30f, 0.52f)
        w.place(4, "scratcher_post", 0.46f, 0.44f)
        w.place(4, "toy_yarn_green", 0.56f, 0.70f)
        w.place(4, "toy_mouse", 0.68f, 0.62f)
        w.place(4, "toy_fish", 0.42f, 0.84f)
        w.place(4, "rug_cat", 0.22f, 0.82f)
        w.place(4, "bowl_food", 0.74f, 0.76f)
        val s4 = w.place(4, "shelf_empty", 0.24f, 0.075f, 0.58f)
        w.placeOnSurface(s4, "plant_tulips", 0f)
        w.place(4, "deco_garland", 0.50f, 0.075f, 1f)

        // ── FLOOR 5 · Санузел ─────────────────────────────────────────────
        w.place(5, "cabinet_white", 0.14f, 0.09f)
        w.place(5, "plant_pot_leafy", 0.34f, 0.09f)
        w.place(5, "litter_hooded", 0.28f, 0.58f)
        w.place(5, "litter_open", 0.48f, 0.64f)
        w.place(5, "fountain_water", 0.64f, 0.56f)
        val t5 = w.place(5, "table", 0.70f, 0.84f)
        w.placeOnSurface(t5, "plant_lavender", 0f)
        w.place(5, "rug_oval", 0.20f, 0.86f)
        w.place(5, "shelf_empty", 0.60f, 0.075f, 0.62f)

        // ── FLOOR 6 · Мансарда ────────────────────────────────────────────
        w.place(6, "cabinet_green", 0.16f, 0.09f)
        w.place(6, "armchair", 0.38f, 0.10f)
        w.place(6, "catbed_pink", 0.34f, 0.56f)
        w.place(6, "catbed_beige", 0.54f, 0.60f)
        w.place(6, "scratcher_post", 0.70f, 0.50f)
        w.place(6, "bowl_food", 0.20f, 0.74f)
        w.place(6, "toy_yarn_pink", 0.62f, 0.84f)
        val s6 = w.place(6, "shelf_perch", 0.60f, 0.075f, 0.62f)
        w.placeOnSurface(s6, "deco_candles", 0f)
        w.place(6, "deco_garland", 0.40f, 0.075f, 1f)
        w.place(6, "plant_hang_ivy", 0.68f, 0.075f, 1f)
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  CATS
    // ═════════════════════════════════════════════════════════════════════════

    private fun seedCats(w: ShelterWorld) {
        // Ids, names and breeds are the single canonical roster shared with CatEntity,
        // so the same cat is called the same thing on the menu card and in the shelter.
        w.cats.add(CatAgent("cat_1", "Барсик", "Рыжий Пушистый",
            CatLooks.GINGER, Persona.CURIOUS, floor = 1, x = 0.30f, d = 0.60f))
        w.cats.add(CatAgent("cat_2", "Мурка", "Белая Ангора",
            CatLooks.WHITE, Persona.ACTIVE, floor = 4, x = 0.45f, d = 0.66f))
        w.cats.add(CatAgent("cat_3", "Снежок", "Сиамский Красавец",
            CatLooks.SIAMESE, Persona.TIMID, floor = 3, x = 0.55f, d = 0.58f))
        w.cats.add(CatAgent("cat_4", "Рыжик", "Мейн-кун Величавый",
            CatLooks.CREAM, Persona.SOCIAL, floor = 2, x = 0.50f, d = 0.72f))
        w.cats.add(CatAgent("cat_5", "Феликс", "Чёрный Грациозный",
            CatLooks.BLACK, Persona.LAZY, floor = 1, x = 0.68f, d = 0.72f))
        w.cats.add(CatAgent("cat_6", "Луна", "Шотландская Вислоухая",
            CatLooks.GREY, Persona.AFFECTIONATE, floor = 6, x = 0.40f, d = 0.64f))

        // give them slightly different starting needs so they don't all act in lockstep
        w.cats.forEachIndexed { i, c ->
            c.needs.indices.forEach { n ->
                c.needs[n] = (42f + ((i * 17 + n * 29) % 48)).coerceIn(20f, 95f)
            }
        }
    }
}
