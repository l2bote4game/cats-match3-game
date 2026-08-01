package com.example.catsmatch_3meowquest.ui.viewmodel

import com.example.catsmatch_3meowquest.data.LanguageManager

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.catsmatch_3meowquest.data.ShelterRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TownBuilding(
    val id: String,
    val name: String,
    val emoji: String,
    val level: Int,
    val upgradeCostCoins: Int,
    val readyToHarvest: Boolean = false,
    val harvestResource: String = "", // "coins", "catnip", "tuna", "milk", "gems"
    val harvestAmount: Int = 0,
    val description: String = "",
    val bonusPerLevelDesc: String = "",
    val nextLevelBonusDesc: String = ""
)

data class ExpressOrder(
    val id: String,
    val title: String,
    val reqCatnip: Int,
    val reqTuna: Int,
    val reqMilk: Int,
    val rewardCoins: Int,
    val rewardGems: Int,
    val rewardBooster: String? = null,
    val isCompleted: Boolean = false
)

data class TownState(
    val coins: Int = 2500,
    val gems: Int = 50,
    val catnip: Int = 12,
    val tuna: Int = 8,
    val milk: Int = 15,
    val townLevel: Int = 1,
    val empireMultiplier: Float = 1.0f,
    val buildings: List<TownBuilding> = listOf(
        TownBuilding(
            id = "castle_1",
            name = LanguageManager.get("bld.castle", "🏰 Кошачий Замок"),
            emoji = "🏰",
            level = 1,
            upgradeCostCoins = 1000,
            readyToHarvest = false,
            harvestResource = "multiplier",
            harvestAmount = 0,
            description = LanguageManager.get("bld.castle.desc", "Главный центр империи. Каждый уровень даёт +25% к доходу ВСЕХ зданий!"),
            bonusPerLevelDesc = "Множитель дохода: x1.00 (+0%)",
            nextLevelBonusDesc = "Будет: x1.25 (+25% ко всем доходам!)"
        ),
        TownBuilding(
            id = "house_1",
            name = LanguageManager.get("bld.house", "🏠 Домик Котят"),
            emoji = "🏠",
            level = 1,
            upgradeCostCoins = 300,
            readyToHarvest = true,
            harvestResource = "coins",
            harvestAmount = 150,
            description = LanguageManager.get("bld.house.desc", "Жилище уютных котиков. Приносит золотые монеты."),
            bonusPerLevelDesc = "Доход: +150 🪙/сбор",
            nextLevelBonusDesc = "Будет: +250 🪙/сбор (+100 🪙)"
        ),
        TownBuilding(
            id = "farm_1",
            name = LanguageManager.get("bld.mint", "🌿 Ферма Мяты"),
            emoji = "🌿",
            level = 1,
            upgradeCostCoins = 500,
            readyToHarvest = true,
            harvestResource = "catnip",
            harvestAmount = 4,
            description = LanguageManager.get("bld.mint.desc", "Выращивает сочную кошачью мяту для заказов экспресса."),
            bonusPerLevelDesc = "Урожай: +4 🌿 Мяты",
            nextLevelBonusDesc = "Будет: +6 🌿 Мяты (+2 🌿)"
        ),
        TownBuilding(
            id = "factory_1",
            name = LanguageManager.get("bld.tuna", "🥫 Завод Тунца"),
            emoji = "🥫",
            level = 1,
            upgradeCostCoins = 800,
            readyToHarvest = true,
            harvestResource = "tuna",
            harvestAmount = 3,
            description = LanguageManager.get("bld.tuna.desc", "Производит деликатесные рыбные консервы."),
            bonusPerLevelDesc = "Производство: +3 🥫 Тунца",
            nextLevelBonusDesc = "Будет: +5 🥫 Тунца (+2 🥫)"
        ),
        TownBuilding(
            id = "barn_1",
            name = LanguageManager.get("bld.milk", "🥛 Кото-Ферма"),
            emoji = "🥛",
            level = 1,
            upgradeCostCoins = 600,
            readyToHarvest = true,
            harvestResource = "milk",
            harvestAmount = 5,
            description = LanguageManager.get("bld.milk.desc", "Поставляет парное отборное молоко для котят."),
            bonusPerLevelDesc = "Поставка: +5 🥛 Молока",
            nextLevelBonusDesc = "Будет: +8 🥛 Молока (+3 🥛)"
        ),
        TownBuilding(
            id = "bank_1",
            name = LanguageManager.get("bld.bank", "💎 Алмазный Банк"),
            emoji = "💎",
            level = 1,
            upgradeCostCoins = 1500,
            readyToHarvest = true,
            harvestResource = "gems",
            harvestAmount = 2,
            description = LanguageManager.get("bld.bank.desc", "Казна империи. Добывает ценные сияющие кристаллы."),
            bonusPerLevelDesc = "Добыча: +2 💎 Кристалла",
            nextLevelBonusDesc = "Будет: +3 💎 Кристалла (+1 💎)"
        )
    ),
    val orders: List<ExpressOrder> = listOf(
        ExpressOrder("ord_1", LanguageManager.get("order.cafe", "Заказ в Кафе 'Мурр'"), reqCatnip = 4, reqTuna = 2, reqMilk = 3, rewardCoins = 450, rewardGems = 5, rewardBooster = LanguageManager.get("booster.paw", "Лапка")),
        ExpressOrder("ord_2", LanguageManager.get("order.park", "Доставка в Кото-Парк"), reqCatnip = 6, reqTuna = 3, reqMilk = 0, rewardCoins = 600, rewardGems = 10, rewardBooster = LanguageManager.get("booster.tuna", "Тунец")),
        ExpressOrder("ord_3", LanguageManager.get("order.school", "Заказ для Кошачьей Школы"), reqCatnip = 2, reqTuna = 0, reqMilk = 5, rewardCoins = 380, rewardGems = 4, rewardBooster = LanguageManager.get("booster.scissors", "Ножницы"))
    ),
    val activeModal: String? = null // "orders"
)

class TownViewModel : ViewModel() {

    private val _townState = MutableStateFlow(TownState())
    val townState = _townState.asStateFlow()

    init {
        // Auto-production timer: every 15s buildings become ready for harvest
        viewModelScope.launch {
            while (true) {
                delay(15000L)
                _townState.update { s ->
                    s.copy(buildings = s.buildings.map { b ->
                        if (b.id != "castle_1") b.copy(readyToHarvest = true) else b
                    })
                }
            }
        }
    }

    fun harvestAll() {
        _townState.value.buildings.forEach { b ->
            if (b.readyToHarvest) harvestBuilding(b.id)
        }
    }

    fun harvestBuilding(buildingId: String) {
        val current = _townState.value
        val building = current.buildings.find { it.id == buildingId } ?: return
        if (!building.readyToHarvest) return

        val mult = current.empireMultiplier
        var newCoins = current.coins
        var newCatnip = current.catnip
        var newTuna = current.tuna
        var newMilk = current.milk
        var newGems = current.gems

        val amount = (building.harvestAmount * mult).toInt().coerceAtLeast(1)

        when (building.harvestResource) {
            "coins" -> {
                newCoins += amount
                ShelterRepository.addCoins(amount)
            }
            "catnip" -> newCatnip += amount
            "tuna" -> newTuna += amount
            "milk" -> newMilk += amount
            "gems" -> newGems += amount
        }

        _townState.update { s ->
            s.copy(
                coins = newCoins,
                catnip = newCatnip,
                tuna = newTuna,
                milk = newMilk,
                gems = newGems,
                buildings = s.buildings.map { if (it.id == buildingId) it.copy(readyToHarvest = false) else it }
            )
        }
    }

    fun upgradeBuilding(buildingId: String) {
        val current = _townState.value
        val building = current.buildings.find { it.id == buildingId } ?: return
        if (current.coins < building.upgradeCostCoins) return

        val newCoins = current.coins - building.upgradeCostCoins

        if (building.id == "castle_1") {
            // Castle upgrade increases empire multiplier!
            val newCastleLevel = building.level + 1
            val newMult = 1.0f + (newCastleLevel - 1) * 0.25f

            _townState.update { s ->
                s.copy(
                    coins = newCoins,
                    townLevel = newCastleLevel,
                    empireMultiplier = newMult,
                    buildings = s.buildings.map { b ->
                        if (b.id == "castle_1") {
                            b.copy(
                                level = newCastleLevel,
                                upgradeCostCoins = (b.upgradeCostCoins * 1.8).toInt(),
                                bonusPerLevelDesc = "Множитель дохода: x${String.format("%.2f", newMult)} (+${(newCastleLevel - 1) * 25}%)",
                                nextLevelBonusDesc = "Будет: x${String.format("%.2f", newMult + 0.25f)} (+${newCastleLevel * 25}% ко всем доходам!)"
                            )
                        } else b
                    }
                )
            }
        } else {
            // Resource building upgrade
            val newLevel = building.level + 1
            val newHarvestAmount = when (building.harvestResource) {
                "coins" -> building.harvestAmount + 100
                "catnip" -> building.harvestAmount + 2
                "tuna" -> building.harvestAmount + 2
                "milk" -> building.harvestAmount + 3
                "gems" -> building.harvestAmount + 1
                else -> building.harvestAmount + 1
            }

            val resourceUnit = when (building.harvestResource) {
                "coins" -> LanguageManager.get("bld.per_collect", "🪙/сбор")
                "catnip" -> LanguageManager.get("bld.unit_mint", "🌿 Мяты")
                "tuna" -> LanguageManager.get("bld.unit_tuna", "🥫 Тунца")
                "milk" -> LanguageManager.get("bld.unit_milk", "🥛 Молока")
                "gems" -> LanguageManager.get("bld.unit_gem", "💎 Кристалла")
                else -> ""
            }

            _townState.update { s ->
                s.copy(
                    coins = newCoins,
                    buildings = s.buildings.map { b ->
                        if (b.id == buildingId) {
                            b.copy(
                                level = newLevel,
                                upgradeCostCoins = (b.upgradeCostCoins * 1.6).toInt(),
                                harvestAmount = newHarvestAmount,
                                bonusPerLevelDesc = "Выход: +$newHarvestAmount $resourceUnit",
                                nextLevelBonusDesc = "Будет: +${newHarvestAmount + (if (building.harvestResource == "coins") 100 else 2)} $resourceUnit"
                            )
                        } else b
                    }
                )
            }
        }
    }

    fun fulfillOrder(orderId: String) {
        val current = _townState.value
        val order = current.orders.find { it.id == orderId } ?: return

        if (current.catnip >= order.reqCatnip && current.tuna >= order.reqTuna && current.milk >= order.reqMilk) {
            ShelterRepository.addCoins(order.rewardCoins)
            _townState.update { s ->
                val newOrders = s.orders.map { o ->
                    if (o.id == orderId) {
                        ExpressOrder(
                            id = "ord_" + System.currentTimeMillis(),
                            title = LanguageManager.get("order.new", "Новый экспресс-заказ"),
                            reqCatnip = (2..7).random(),
                            reqTuna = (1..4).random(),
                            reqMilk = (2..5).random(),
                            rewardCoins = (350..750).random(),
                            rewardGems = (3..12).random(),
                            rewardBooster = listOf(LanguageManager.get("booster.paw", "Лапка"), LanguageManager.get("booster.scissors", "Ножницы"), LanguageManager.get("booster.tuna", "Тунец"), LanguageManager.get("booster.mint", "Мята")).random()
                        )
                    } else o
                }
                s.copy(
                    catnip = s.catnip - order.reqCatnip,
                    tuna = s.tuna - order.reqTuna,
                    milk = s.milk - order.reqMilk,
                    coins = s.coins + order.rewardCoins,
                    gems = s.gems + order.rewardGems,
                    orders = newOrders
                )
            }
        }
    }

    fun openModal(modalName: String?) {
        _townState.update { it.copy(activeModal = modalName) }
    }
}
