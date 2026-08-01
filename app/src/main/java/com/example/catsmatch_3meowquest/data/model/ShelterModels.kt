package com.example.catsmatch_3meowquest.data.model

import com.example.catsmatch_3meowquest.data.LanguageManager

enum class RoomType {
    HALLWAY,      // Центральный коридор
    LIVING,       // Гостиная
    KITCHEN,      // Кухня
    DINING,       // Столовая
    BEDROOM,      // Спальня
    PLAYROOM,     // Игровая
    LAUNDRY,      // Прачечная / Туалет
    INFIRMARY,    // Медпункт
    ADOPTION,     // Комната усыновления
    LOUNGE,       // Зал отдыха / Терраса
}

enum class AnchorSlotType(private val ru: String, val icon: String) {
    // ── Floor 1: Гостиная (Living Room) ──────────────────────────────────────
    SOFA_SPOT("Уютный Диван", "🛋️"),
    CARPET_SPOT("Пушистый Ковёр", "🧶"),
    BOOKSHELF_SPOT("Книжный Шкаф", "📚"),
    PLAY_COMPLEX_SPOT("Игровой Комплекс", "🏰"),
    BOWLS_SPOT("Миски", "🥣"),

    // ── Floor 1: Кухня (Kitchen) ─────────────────────────────────────────────
    FRIDGE_SPOT("Холодильник", "🧊"),
    STOVE_SPOT("Плита", "🍳"),
    KITCHEN_SHELF_SPOT("Полки на Кухне", "🗄️"),
    FOOD_BOWL_SPOT("Кормушки для Котиков", "🥣"),

    // ── Floor 1: Туалет / Прачечная (Laundry + Toilet) ──────────────────────
    LITTER_BOX_SPOT("Лоток для Котиков", "🚽"),
    WASHER_SPOT("Стиральная Машина", "🫧"),
    HYGIENE_SHELF_SPOT("Полки с Уходом", "🧴"),

    // ── Floor 1: Медпункт (Infirmary) ────────────────────────────────────────
    VET_TABLE_SPOT("Ветеринарный Стол", "🏥"),
    MEDICINE_SHELF_SPOT("Полки с Лекарствами", "💊"),
    RECOVERY_BED_SPOT("Кроватка для Лечения", "🛌"),

    // ── Floor 1: Комната Усыновления (Adoption Room) ─────────────────────────
    ADOPTION_CAGE_SPOT("Клетки для Знакомства", "🐾"),
    ADOPTION_TABLE_SPOT("Стол Советника", "📋"),
    ADOPTION_POSTER_SPOT("Плакаты с Котиками", "🖼️"),

    // ── Floor 2: Игровая комната (Playroom) ──────────────────────────────────
    CASTLE_SPOT("Домик-Замок", "🏰"),
    WHEEL_SPOT("Беговое Колесо", "⚙️"),
    HAMMOCK_SPOT("Гамак", "🏕️"),
    TUNNEL_SPOT("Туннель", "🌀"),
    TOY_BOX_SPOT("Ящик с Игрушками", "🧸"),

    // ── Floor 2: Спальня котиков (Bedroom) ───────────────────────────────────
    PILLOWS_SPOT("Мягкие Подушки", "🛏️"),
    NIGHT_LIGHTS_SPOT("Ночники", "🌙"),
    TOY_CABINET_SPOT("Шкафчик с Игрушками", "🧸"),
    CAT_BED_SPOT("Кошачья Лежанка", "😴"),

    // ── Floor 2: Кошачий садик (Garden/Indoor Garden) ────────────────────────
    FLOWER_POTS_SPOT("Цветочные Горшки", "🪴"),
    FOUNTAIN_SPOT("Фонтанчик", "⛲"),
    SUNBEDS_SPOT("Лежаки", "🏖️"),

    // ── Floor 3: Зал отдыха / Столовая (Dining / Lounge) ────────────────────
    FIREPLACE_SPOT("Камин", "🔥"),
    ARMCHAIR_SPOT("Кресло", "🪑"),
    DINING_TABLE_SPOT("Обеденный Стол", "🍽️"),
    DINING_CHAIR_SPOT("Стулья для Обеда", "🪑"),

    // ── Floor 3: Звёздная Терраса (Terrace / Rooftop) ────────────────────────
    TELESCOPE_SPOT("Телескоп", "🔭"),
    STAR_BED_SPOT("Звёздная Подушка", "⭐"),
    PLANT_POT_SPOT("Горшечные Растения", "🪴");

    val displayName: String get() = LanguageManager.get("slot.${name.lowercase()}", ru)
}

enum class FurnitureStyle(private val ru: String, val badge: String) {
    RUSTIC("Эко Деревянный", "🪵"),
    PASTEL("Нежно-Розовый Пастельный", "🌸"),
    ROYAL("Королевский Бархатный", "👑"),
    MODERN("Современный Минимализм", "⚡");

    val displayName: String get() = LanguageManager.get("style.${name.lowercase()}", ru)
}

data class FurnitureItem(
    val id: String,
    val slotType: AnchorSlotType,
    val style: FurnitureStyle,
    val name: String,
    val icon: String,
    val description: String,
    val costStars: Int,
    val costCoins: Int,
    val buffDesc: String,
)

data class RoomBlueprint(
    val id: String,
    val floor: Int,
    val name: String,
    val icon: String,
    val roomType: RoomType = RoomType.LIVING,
    val wallColorHex: Long = 0xFFFFF0F5L,      // Pastel pink default
    val floorColorHex: Long = 0xFFD4A674L,      // Warm wood floor
    val themeGradient: List<Long> = listOf(0xFFFFF8E7L, 0xFFFFECB3L),
    val description: String,
    val slotTypes: List<AnchorSlotType>,
    val costStars: Int = 0,
    val requiredLevel: Int = 1,
    val isStarterRoom: Boolean = false,         // Always unlocked from the start
)

enum class CatMood(private val ru: String, val emoji: String) {
    HAPPY("Счастливый", "😻"),
    CALM("Спокойный", "😺"),
    PLAYFUL("Игривый", "😸"),
    HUNGRY("Голодный", "😿"),
    SLEEPY("Сонный", "😴"),
    LONELY("Одинокий", "🥺");

    val displayName: String get() = LanguageManager.get("mood.${name.lowercase()}", ru)
}

enum class CatPersonality(private val ru: String, val badge: String, private val ruDesc: String) {
    LAZY("Ленивый", "😴", "Любит сладко поспать и потягиваться"),
    CURIOUS("Любопытный", "🔍", "Часто смотрит в окна и исследует комнаты"),
    ACTIVE("Активный", "⚡", "Обожает беговое колесо и активные игры"),
    TIMID("Пугливый", "🙈", "Прячется в мягких уютных уголках"),
    AFFECTIONATE("Ласковый", "💕", "Мурчит и ищет внимания игрока"),
    SOCIAL("Общительный", "🤝", "Обожает играть с другими котиками");

    val displayName: String get() = LanguageManager.get("cp.${name.lowercase()}", ru)
    val description: String get() = LanguageManager.get("cp.${name.lowercase()}.desc", ruDesc)
}

enum class CatQuirk(private val ru: String, val emoji: String) {
    WINDOW_WATCHING("Смотрит на птичек у окна", "🪟"),
    TAIL_CHASING("Догоняет свой хвостик", "🌀"),
    STRETCHING("Сладко потягивается", "🥱"),
    GROOMING("Умывает лапки", "🧼"),
    EAR_SCRATCHING("Чешет за ушком", "🐾"),
    ROLLING_ON_BACK("Катается на спинке", "✨"),
    SLEEPING_CURL("Свернулся клубочком", "😴"),
    USING_TOILET("Пошёл в туалет...", "🚽");

    val displayName: String get() = LanguageManager.get("quirk.${name.lowercase()}", ru)
}

data class CatEntity(
    val id: String,
    val name: String,
    val avatar: String,
    val colorHex: Long,
    val breed: String,
    val mood: CatMood,
    val personality: CatPersonality = CatPersonality.ACTIVE,
    val hunger: Int = 80,      // 0..100 (Сытость 🥣)
    val attention: Int = 80,   // 0..100 (Внимание 🐾)
    val energy: Int = 80,      // 0..100 (Энергия ⚡)
    val social: Int = 80,      // 0..100 (Общение 🤝)
    val funNeed: Int = 80,     // 0..100 (Веселье / Игры 🎾)
    val hygiene: Int = 80,     // 0..100 (Чистота 🧼)
    val happiness: Int = 80,   // 0..100 (Настроение 😊)
    val level: Int = 1,
    val currentRoomId: String = "room_living",
    val currentFloor: Int = 1,
    val targetFloor: Int = 1,
    val posX: Float = 0.3f,    // 0..1 relative position on floor width
    val posY: Float = 0.5f,    // 0..1 relative position on floor height
    val targetX: Float = 0.3f,
    val targetY: Float = 0.5f,
    val currentQuirk: CatQuirk? = null,
    val speechBubble: String? = null,
    val currentThought: String? = null,
    val favoriteFurniture: AnchorSlotType = AnchorSlotType.SOFA_SPOT,
    val requiredLevel: Int = 1,
    val isUnlocked: Boolean = false,
    val rescueStory: String = "",
    val friendsList: List<String> = emptyList(),
    val enemiesList: List<String> = emptyList(),
) {
    /** Localised roster name / breed, shared with the 2.5D shelter agents. */
    val displayName: String get() = LanguageManager.get("catname.$id", name)
    val displayBreed: String get() = LanguageManager.get("breed.$id", breed)
}

data class ShelterQuest(
    val id: String,
    val title: String,
    val description: String,
    val currentProgress: Int,
    val target: Int,
    val rewardCoins: Int,
    val rewardGems: Int,
    val rewardStars: Int,
    val isCompleted: Boolean = false,
    val icon: String,
)
