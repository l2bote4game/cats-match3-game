package com.example.catsmatch_3meowquest.data.model

enum class AnchorSlotType(val displayName: String, val icon: String) {
    // Floor 1: Гостиная (Living Room)
    SOFA_SPOT("Диван", "🛋️"),
    CARPET_SPOT("Ковёр", "🧶"),
    BOOKSHELF_SPOT("Книжный Шкаф", "📚"),
    PLAY_COMPLEX_SPOT("Игровой Комплекс", "🏰"),
    BOWLS_SPOT("Миски", "🥣"),

    // Floor 1: Игровая комната (Play Room)
    CASTLE_SPOT("Домик-Замок", "🏰"),
    WHEEL_SPOT("Беговое Колесо", "⚙️"),
    HAMMOCK_SPOT("Гамак", "🏕️"),

    // Floor 2: Кошачий садик (Garden)
    FLOWER_POTS_SPOT("Цветочные Горшки", "🪴"),
    FOUNTAIN_SPOT("Фонтанчик", "⛲"),
    SUNBEDS_SPOT("Лежаки", "🏖️"),

    // Floor 2: Спальня котиков (Bedroom)
    PILLOWS_SPOT("Мягкие Подушки", "🛏️"),
    NIGHT_LIGHTS_SPOT("Ночники", "🌙"),
    TOY_CABINET_SPOT("Шкафчик с Игрушками", "🧸"),
}

enum class FurnitureStyle(val displayName: String, val badge: String) {
    RUSTIC("Эко Деревянный", "🪵"),
    PASTEL("Нежно-Розовый Пастельный", "🌸"),
    ROYAL("Королевский Бархатный", "👑"),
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
    val themeGradient: List<Long>,
    val description: String,
    val slotTypes: List<AnchorSlotType>,
    val costStars: Int,
)

enum class CatMood(val displayName: String, val emoji: String) {
    HAPPY("Счастливый", "😻"),
    CALM("Спокойный", "😺"),
    PLAYFUL("Игривый", "😸"),
    HUNGRY("Голодный", "😿"),
    SLEEPY("Сонный", "😴"),
}

data class CatEntity(
    val id: String,
    val name: String,
    val avatar: String,
    val colorHex: Long,
    val breed: String,
    val mood: CatMood,
    val hunger: Int, // 0..100
    val happiness: Int, // 0..100
    val energy: Int, // 0..100
    val level: Int,
    val currentRoomId: String,
    val posX: Float, // 0..1 relative float
    val posY: Float, // 0..1 relative float
    val speechBubble: String? = null,
    val favoriteFurniture: AnchorSlotType,
)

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
