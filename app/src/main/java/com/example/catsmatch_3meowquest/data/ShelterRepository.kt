package com.example.catsmatch_3meowquest.data

import com.example.catsmatch_3meowquest.data.model.AnchorSlotType
import com.example.catsmatch_3meowquest.data.model.CatEntity
import com.example.catsmatch_3meowquest.data.model.CatMood
import com.example.catsmatch_3meowquest.data.model.FurnitureItem
import com.example.catsmatch_3meowquest.data.model.FurnitureStyle
import com.example.catsmatch_3meowquest.data.model.RoomBlueprint
import com.example.catsmatch_3meowquest.data.model.ShelterQuest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

object ShelterRepository {

    // ─── ROOM BLUEPRINTS (EXACT USER SPECIFICATION) ───────────────────────────
    val ROOMS = listOf(
        // Этаж 1: Гостиная (Living Room)
        RoomBlueprint(
            id = "room_living",
            floor = 1,
            name = "🛋️ Гостиная",
            icon = "🛋️",
            themeGradient = listOf(0xFFFFF8E7, 0xFFFFECB3),
            description = "Уютная гостиная с диваном, ковром, книжным шкафом и мисками",
            slotTypes = listOf(
                AnchorSlotType.SOFA_SPOT,
                AnchorSlotType.CARPET_SPOT,
                AnchorSlotType.BOOKSHELF_SPOT,
                AnchorSlotType.PLAY_COMPLEX_SPOT,
                AnchorSlotType.BOWLS_SPOT,
            ),
            costStars = 0,
        ),
        // Этаж 1: Игровая комната (Play Room)
        RoomBlueprint(
            id = "room_play",
            floor = 1,
            name = "🎾 Игровая Комната",
            icon = "🏰",
            themeGradient = listOf(0xFFF3E5F5, 0xFFE1BEE7),
            description = "Комната для забав с домиком-замком, беговым колесом и гамаком",
            slotTypes = listOf(
                AnchorSlotType.CASTLE_SPOT,
                AnchorSlotType.WHEEL_SPOT,
                AnchorSlotType.HAMMOCK_SPOT,
            ),
            costStars = 3,
        ),
        // Этаж 2: Кошачий садик (Garden)
        RoomBlueprint(
            id = "room_garden",
            floor = 2,
            name = "🪴 Кошачий Садик",
            icon = "🌿",
            themeGradient = listOf(0xFFE8F5E9, 0xC8A5D6A7),
            description = "Зелёный сад с цветочными горшками, фонтанчиком и лежаками",
            slotTypes = listOf(
                AnchorSlotType.FLOWER_POTS_SPOT,
                AnchorSlotType.FOUNTAIN_SPOT,
                AnchorSlotType.SUNBEDS_SPOT,
            ),
            costStars = 5,
        ),
        // Этаж 2: Спальня котиков (Bedroom)
        RoomBlueprint(
            id = "room_bedroom",
            floor = 2,
            name = "🛏️ Спальня Котиков",
            icon = "💤",
            themeGradient = listOf(0xFFE0F7FA, 0xFF80DEEA),
            description = "Тихая спальня с мягкими подушками, ночниками и шкафчиком с игрушками",
            slotTypes = listOf(
                AnchorSlotType.PILLOWS_SPOT,
                AnchorSlotType.NIGHT_LIGHTS_SPOT,
                AnchorSlotType.TOY_CABINET_SPOT,
            ),
            costStars = 8,
        ),
    )

    // ─── FURNITURE CATALOG (3 STYLES PER ITEM) ────────────────────────────────
    val FURNITURE_CATALOG = listOf(
        // --- 1. LIVING ROOM ---
        // Sofa
        FurnitureItem("sofa_1", AnchorSlotType.SOFA_SPOT, FurnitureStyle.RUSTIC, "Деревянный Двухместный Диванчик", "🛋️", "Уютный сосновый каркас с подушками", 2, 100, "+15% отдыха"),
        FurnitureItem("sofa_2", AnchorSlotType.SOFA_SPOT, FurnitureStyle.PASTEL, "Розовый Зефирный Диван", "🌸", "Плюшевая обивка цвета сакуры", 3, 250, "+30% отдыха"),
        FurnitureItem("sofa_3", AnchorSlotType.SOFA_SPOT, FurnitureStyle.ROYAL, "Королевская Кушетка", "👑", "Бархатный пурпур с золотой бахромой", 5, 600, "+60% отдыха"),

        // Carpet
        FurnitureItem("carpet_1", AnchorSlotType.CARPET_SPOT, FurnitureStyle.RUSTIC, "Плетёный Джутовый Коврик", "🧶", "Экологичный хлопковый ковёр", 1, 80, "+10% уюта"),
        FurnitureItem("carpet_2", AnchorSlotType.CARPET_SPOT, FurnitureStyle.PASTEL, "Облачный Пушистый Ковёр", "☁️", "Длинный белоснежный ворс", 2, 180, "+25% уюта"),
        FurnitureItem("carpet_3", AnchorSlotType.CARPET_SPOT, FurnitureStyle.ROYAL, "Персидский Золочёный Ковёр", "✨", "Изящные орнаменты ручной работы", 4, 450, "+50% уюта"),

        // Bookshelf
        FurnitureItem("bookshelf_1", AnchorSlotType.BOOKSHELF_SPOT, FurnitureStyle.RUSTIC, "Дубовая Книжная Полка", "📚", "Полочка с кошачьими сказками", 2, 120, "+15% ума"),
        FurnitureItem("bookshelf_2", AnchorSlotType.BOOKSHELF_SPOT, FurnitureStyle.PASTEL, "Пастельный Стеллаж-Домик", "🏠", "Полочки в форме домика", 3, 220, "+35% ума"),
        FurnitureItem("bookshelf_3", AnchorSlotType.BOOKSHELF_SPOT, FurnitureStyle.ROYAL, "Александрийская Библиотека", "🏛️", "Резные резные колонны и книги", 5, 550, "+70% ума"),

        // Play Complex
        FurnitureItem("play_1", AnchorSlotType.PLAY_COMPLEX_SPOT, FurnitureStyle.RUSTIC, "Деревянная Лазалка", "🪜", "Многоуровневое кошачье дерево", 2, 150, "+20% ловкости"),
        FurnitureItem("play_2", AnchorSlotType.PLAY_COMPLEX_SPOT, FurnitureStyle.PASTEL, "Игровой Батут-Замок", "🎪", "Замок с шариками и гамаком", 4, 320, "+40% ловкости"),
        FurnitureItem("play_3", AnchorSlotType.PLAY_COMPLEX_SPOT, FurnitureStyle.ROYAL, "Золотой Кошачий Дворец", "🏰", "Башни со шпилями для котиков", 6, 750, "+80% ловкости"),

        // Bowls
        FurnitureItem("bowls_1", AnchorSlotType.BOWLS_SPOT, FurnitureStyle.RUSTIC, "Глиняные Двойные Мисочки", "🥣", "Миски для корма и свежей воды", 1, 60, "+15% сытости"),
        FurnitureItem("bowls_2", AnchorSlotType.BOWLS_SPOT, FurnitureStyle.PASTEL, "Розовая Миска с Кото-Ушками", "🐱", "Керамика со смайликом", 2, 150, "+30% сытости"),
        FurnitureItem("bowls_3", AnchorSlotType.BOWLS_SPOT, FurnitureStyle.ROYAL, "Золотой Автофонтанчик", "⛲", "Бесконечная циркуляция вкусняшек", 4, 400, "+60% сытости"),

        // --- 2. PLAY ROOM ---
        // Castle House
        FurnitureItem("castle_1", AnchorSlotType.CASTLE_SPOT, FurnitureStyle.RUSTIC, "Фанерная Фортификация", "📦", "Картонно-деревянный бункер", 2, 140, "+20% радости"),
        FurnitureItem("castle_2", AnchorSlotType.CASTLE_SPOT, FurnitureStyle.PASTEL, "Замок Принцессы Кошек", "🏰", "Башни цвета малинки", 4, 300, "+45% радости"),
        FurnitureItem("castle_3", AnchorSlotType.CASTLE_SPOT, FurnitureStyle.ROYAL, "Царский Каменный Замок", "🏰", "Монументальный форт с мостиком", 6, 700, "+85% радости"),

        // Running Wheel
        FurnitureItem("wheel_1", AnchorSlotType.WHEEL_SPOT, FurnitureStyle.RUSTIC, "Деревянное Беговое Колесо", "⚙️", "Бесшумный деревянный ролик", 2, 160, "+20% энергии"),
        FurnitureItem("wheel_2", AnchorSlotType.WHEEL_SPOT, FurnitureStyle.PASTEL, "Светящееся Неоновое Колесо", "🎡", "LED-подсветка при беге", 4, 350, "+45% энергии"),
        FurnitureItem("wheel_3", AnchorSlotType.WHEEL_SPOT, FurnitureStyle.ROYAL, "Алмазная Центрифуга", "💎", "Идеальная балансировка скорости", 6, 800, "+90% энергии"),

        // Hammock
        FurnitureItem("hammock_1", AnchorSlotType.HAMMOCK_SPOT, FurnitureStyle.RUSTIC, "Подвесной Гамак из Каната", "🏕️", "Прочный гамак под потолком", 1, 90, "+15% релакса"),
        FurnitureItem("hammock_2", AnchorSlotType.HAMMOCK_SPOT, FurnitureStyle.PASTEL, "Перина-Гамак на Резинках", "🎀", "Пружинящая подушка для снов", 3, 200, "+35% релакса"),
        FurnitureItem("hammock_3", AnchorSlotType.HAMMOCK_SPOT, FurnitureStyle.ROYAL, "Парчовый Шёлковый Гамак", "👑", "Золотые нити и бахрома", 5, 500, "+70% релакса"),

        // --- 3. GARDEN ---
        // Flower Pots
        FurnitureItem("pots_1", AnchorSlotType.FLOWER_POTS_SPOT, FurnitureStyle.RUSTIC, "Глиняные Кашпо с Мятой", "🪴", "Свежая ароматная котовник", 2, 110, "+15% свежести"),
        FurnitureItem("pots_2", AnchorSlotType.FLOWER_POTS_SPOT, FurnitureStyle.PASTEL, "Цветущие Горшочки с Розами", "🌸", "Яркий парфюмерный цветник", 3, 240, "+35% свежести"),
        FurnitureItem("pots_3", AnchorSlotType.FLOWER_POTS_SPOT, FurnitureStyle.ROYAL, "Мраморные Вазоны с Орхидеями", "🏺", "Изящный королевский ботанический сад", 5, 550, "+70% свежести"),

        // Fountain
        FurnitureItem("fountain_1", AnchorSlotType.FOUNTAIN_SPOT, FurnitureStyle.RUSTIC, "Каменный Ручеёк", "🪨", "Натуральный журчащий камень", 3, 200, "+25% прохлады"),
        FurnitureItem("fountain_2", AnchorSlotType.FOUNTAIN_SPOT, FurnitureStyle.PASTEL, "Фонтанчик-Водяная Лилия", "🪷", "Чаша с кувшинками и подсветкой", 4, 380, "+50% прохлады"),
        FurnitureItem("fountain_3", AnchorSlotType.FOUNTAIN_SPOT, FurnitureStyle.ROYAL, "Петергофский Фонтан с Золотом", "⛲", "Скульптуры котиков с брызгами", 6, 850, "+90% прохлады"),

        // Sunbeds
        FurnitureItem("sunbeds_1", AnchorSlotType.SUNBEDS_SPOT, FurnitureStyle.RUSTIC, "Садовый Плетёный Лежак", "🏖️", "Шезлонг под пышным деревом", 2, 130, "+20% загара"),
        FurnitureItem("sunbeds_2", AnchorSlotType.SUNBEDS_SPOT, FurnitureStyle.PASTEL, "Пляжный Шезлонг с Зонтом", "☂️", "Розовый пляжный матрасик", 3, 260, "+40% загара"),
        FurnitureItem("sunbeds_3", AnchorSlotType.SUNBEDS_SPOT, FurnitureStyle.ROYAL, "Царская VIP-Ложа", "🎪", "Затенённая ложа с пуфиками", 5, 600, "+80% загара"),

        // --- 4. BEDROOM ---
        // Pillows
        FurnitureItem("pillows_1", AnchorSlotType.PILLOWS_SPOT, FurnitureStyle.RUSTIC, "Льняные Пушистые Подушечки", "🛏️", "Тёплый наполнитель из пуха", 2, 100, "+20% сладких снов"),
        FurnitureItem("pillows_2", AnchorSlotType.PILLOWS_SPOT, FurnitureStyle.PASTEL, "Зефирные Подушки-Пончики", "🍩", "Невероятно мягкая выпечка", 3, 220, "+40% сладких снов"),
        FurnitureItem("pillows_3", AnchorSlotType.PILLOWS_SPOT, FurnitureStyle.ROYAL, "Бархатная Пуховая Ложа", "🏰", "Королевская постель из шелка", 5, 520, "+80% сладких снов"),

        // Night Lights
        FurnitureItem("lights_1", AnchorSlotType.NIGHT_LIGHTS_SPOT, FurnitureStyle.RUSTIC, "Тёплый Деревянный Ночник", "🕯️", "Уютный янтарный свет", 1, 90, "+15% спокойствия"),
        FurnitureItem("lights_2", AnchorSlotType.NIGHT_LIGHTS_SPOT, FurnitureStyle.PASTEL, "Ночник в Форме Полумесяца", "🌙", "Мягкое голубоватое свечение", 3, 200, "+35% спокойствия"),
        FurnitureItem("lights_3", AnchorSlotType.NIGHT_LIGHTS_SPOT, FurnitureStyle.ROYAL, "Хрустальная Люстра-Звезда", "⭐", "Искрящийся свет кристаллов", 5, 480, "+70% спокойствия"),

        // Toy Cabinet
        FurnitureItem("cabinet_1", AnchorSlotType.TOY_CABINET_SPOT, FurnitureStyle.RUSTIC, "Комод из Натурального Дерева", "🪵", "Сундучок для мышек и мячиков", 2, 120, "+20% порядка"),
        FurnitureItem("cabinet_2", AnchorSlotType.TOY_CABINET_SPOT, FurnitureStyle.PASTEL, "Шкафчик с Игрушками Pastel", "🧸", "Стеклянные витрины с плюшевыми мышами", 4, 300, "+45% порядка"),
        FurnitureItem("cabinet_3", AnchorSlotType.TOY_CABINET_SPOT, FurnitureStyle.ROYAL, "Позолоченный Сокровищница", "💎", "Сундук с золотыми бубенцами", 6, 750, "+85% порядка"),
    )

    // ─── STATE STORES ────────────────────────────────────────────────────────
    private val _stars = MutableStateFlow(12)
    val stars = _stars.asStateFlow()

    private val _coins = MutableStateFlow(1500)
    val coins = _coins.asStateFlow()

    private val _gems = MutableStateFlow(25)
    val gems = _gems.asStateFlow()

    private val _unlockedRoomIds = MutableStateFlow(mutableSetOf("room_living", "room_play"))
    val unlockedRoomIds = _unlockedRoomIds.asStateFlow()

    // Map: roomId + "_" + slotType -> FurnitureItem.id
    private val _installedFurniture = MutableStateFlow<Map<String, String>>(
        mapOf(
            "room_living_SOFA_SPOT" to "sofa_1",
            "room_living_BOWLS_SPOT" to "bowls_1",
            "room_play_CASTLE_SPOT" to "castle_1",
        )
    )
    val installedFurniture = _installedFurniture.asStateFlow()

    private val _cats = MutableStateFlow(
        listOf(
            CatEntity("cat_1", "Барсик", "🐈", 0xFFFF9800, "Рыжий Пушистый", CatMood.HAPPY, 85, 90, 75, 2, "room_living", 0.25f, 0.55f, "Мур-мур! 🐾", AnchorSlotType.SOFA_SPOT),
            CatEntity("cat_2", "Мурка", "🐱", 0xFFE0E0E0, "Белая Ангора", CatMood.PLAYFUL, 70, 95, 80, 3, "room_living", 0.65f, 0.45f, "Поиграй со мной! 🎾", AnchorSlotType.PLAY_COMPLEX_SPOT),
            CatEntity("cat_3", "Снежок", "⚪", 0xFFB39DDB, "Сиамский Красавец", CatMood.CALM, 90, 80, 60, 1, "room_play", 0.40f, 0.70f, "Замок — мое царство 🏰", AnchorSlotType.CASTLE_SPOT),
            CatEntity("cat_4", "Рыжик", "🟧", 0xFFFF6D00, "Мейн-кун", CatMood.HUNGRY, 30, 50, 40, 1, "room_living", 0.75f, 0.65f, "Хочу кушать 🥣", AnchorSlotType.BOWLS_SPOT),
            CatEntity("cat_5", "Феликс", "⬛", 0xFF37474F, "Черный Грациозный", CatMood.SLEEPY, 95, 85, 25, 2, "room_bedroom", 0.30f, 0.50f, "Хррр-пссс... 💤", AnchorSlotType.PILLOWS_SPOT),
            CatEntity("cat_6", "Луна", "🌙", 0xFF00B0FF, "Шотландская Вислоухая", CatMood.HAPPY, 100, 100, 90, 4, "room_garden", 0.50f, 0.50f, "Садик так пахнет! 🪴", AnchorSlotType.FLOWER_POTS_SPOT),
        )
    )
    val cats = _cats.asStateFlow()

    private val _quests = MutableStateFlow(
        listOf(
            ShelterQuest("q1", "Обустрой Гостиную", "Установи Диван в Гостиной за Звёзды ⭐", 1, 1, 200, 5, 2, true, "🛋️"),
            ShelterQuest("q2", "Покорми Рыжика", "Накорми голодного Рыжика у мисок", 0, 1, 250, 5, 1, false, "🥣"),
            ShelterQuest("q3", "Погладь 3 котиков", "Погладь котиков в приюте, чтобы услышать мурчание", 1, 3, 300, 10, 2, false, "🐾"),
            ShelterQuest("q4", "Открой Кошачий Садик", "Разблокируй Сад на 2 этаже", 0, 1, 500, 15, 3, false, "🪴"),
            ShelterQuest("q5", "Выиграй 3 уровня", "Пройди уровни 3-в-ряд и заработай Звёзды ⭐", 1, 3, 400, 10, 3, false, "🎮"),
        )
    )
    val quests = _quests.asStateFlow()

    // ─── ACTIONS ─────────────────────────────────────────────────────────────

    fun addStars(amount: Int) {
        _stars.value += amount
    }

    fun addCoins(amount: Int) {
        _coins.value += amount
    }

    fun petCat(catId: String) {
        _cats.value = _cats.value.map { cat ->
            if (cat.id == catId) {
                cat.copy(
                    happiness = (cat.happiness + 15).coerceAtMost(100),
                    mood = CatMood.HAPPY,
                    speechBubble = "Муррр! Спасибо! ❤️",
                )
            } else cat
        }
        addCoins(10)
        updateQuestProgress("q3", 1)
    }

    fun feedCat(catId: String): Boolean {
        _cats.value = _cats.value.map { cat ->
            if (cat.id == catId) {
                cat.copy(
                    hunger = (cat.hunger + 40).coerceAtMost(100),
                    happiness = (cat.happiness + 20).coerceAtMost(100),
                    mood = CatMood.HAPPY,
                    speechBubble = "Ням-ням! Очень вкусно! 😋",
                )
            } else cat
        }
        updateQuestProgress("q2", 1)
        return true
    }

    fun playWithCat(catId: String) {
        _cats.value = _cats.value.map { cat ->
            if (cat.id == catId) {
                cat.copy(
                    energy = (cat.energy - 10).coerceAtLeast(10),
                    happiness = (cat.happiness + 25).coerceAtMost(100),
                    mood = CatMood.PLAYFUL,
                    speechBubble = "Еее! Самая крутая игра! 🎾",
                )
            } else cat
        }
        addCoins(15)
    }

    fun restoreFurniture(roomId: String, slotType: AnchorSlotType, item: FurnitureItem): Boolean {
        if (_stars.value < item.costStars) return false

        _stars.value -= item.costStars

        val key = "${roomId}_${slotType.name}"
        val newMap = _installedFurniture.value.toMutableMap()
        newMap[key] = item.id
        _installedFurniture.value = newMap

        updateQuestProgress("q1", 1)
        return true
    }

    fun unlockRoom(roomId: String): Boolean {
        val room = ROOMS.find { it.id == roomId } ?: return false
        if (_stars.value < room.costStars) return false

        _stars.value -= room.costStars
        val newSet = _unlockedRoomIds.value.toMutableSet()
        newSet.add(roomId)
        _unlockedRoomIds.value = newSet

        updateQuestProgress("q4", 1)
        return true
    }

    fun claimQuest(questId: String) {
        _quests.value = _quests.value.map { q ->
            if (q.id == questId && !q.isCompleted && q.currentProgress >= q.target) {
                addCoins(q.rewardCoins)
                _gems.value += q.rewardGems
                addStars(q.rewardStars)
                q.copy(isCompleted = true)
            } else q
        }
    }

    private fun updateQuestProgress(questId: String, delta: Int) {
        _quests.value = _quests.value.map { q ->
            if (q.id == questId && !q.isCompleted) {
                val newProg = (q.currentProgress + delta).coerceAtMost(q.target)
                q.copy(currentProgress = newProg)
            } else q
        }
    }
}
