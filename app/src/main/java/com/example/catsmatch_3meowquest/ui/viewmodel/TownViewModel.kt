package com.example.catsmatch_3meowquest.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
    val harvestResource: String = "",
    val harvestAmount: Int = 0,
    val description: String = ""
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
    val townXp: Int = 150,
    val buildings: List<TownBuilding> = listOf(
        TownBuilding("house_1", "Домик Котят", "🏠", 1, 300, true, "coins", 150, "Жилище для уютных котиков"),
        TownBuilding("farm_1", "Ферма Мяты", "🌿", 1, 500, true, "catnip", 4, "Выращивает сочную кошачью мяту"),
        TownBuilding("factory_1", "Завод Тунца", "🥫", 1, 800, true, "tuna", 3, "Производит рыбные консервы"),
        TownBuilding("barn_1", "Кото-Ферма", "🥛", 1, 600, true, "milk", 5, "Даёт свежее парное молоко"),
        TownBuilding("castle_1", "Кото-Замок", "🏰", 1, 1500, false, "", 0, "Главный монумент Кошачьего Городка")
    ),
    val orders: List<ExpressOrder> = listOf(
        ExpressOrder("ord_1", "Заказ в Кафе 'Мурр'", reqCatnip = 4, reqTuna = 2, reqMilk = 3, rewardCoins = 450, rewardGems = 5, rewardBooster = "Лапка"),
        ExpressOrder("ord_2", "Доставка в Кото-Парк", reqCatnip = 6, reqTuna = 3, reqMilk = 0, rewardCoins = 600, rewardGems = 10, rewardBooster = "Тунец"),
        ExpressOrder("ord_3", "Заказ для Кошачьей Школы", reqCatnip = 2, reqTuna = 0, reqMilk = 5, rewardCoins = 380, rewardGems = 4, rewardBooster = "Ножницы")
    ),
    val activeModal: String? = null // "orders" or "build"
)

class TownViewModel : ViewModel() {

    private val _townState = MutableStateFlow(TownState())
    val townState = _townState.asStateFlow()

    init {
        // Auto-generation timer simulation
        viewModelScope.launch {
            while (true) {
                delay(20000L) // Every 20s make buildings ready for harvest
                _townState.update { s ->
                    s.copy(buildings = s.buildings.map { b ->
                        if (b.id != "castle_1") b.copy(readyToHarvest = true) else b
                    })
                }
            }
        }
    }

    fun harvestBuilding(buildingId: String) {
        val current = _townState.value
        val building = current.buildings.find { it.id == buildingId } ?: return
        if (!building.readyToHarvest) return

        var newCoins = current.coins
        var newCatnip = current.catnip
        var newTuna = current.tuna
        var newMilk = current.milk
        var newXp = current.townXp + 25

        when (building.harvestResource) {
            "coins" -> newCoins += building.harvestAmount
            "catnip" -> newCatnip += building.harvestAmount
            "tuna" -> newTuna += building.harvestAmount
            "milk" -> newMilk += building.harvestAmount
        }

        _townState.update { s ->
            s.copy(
                coins = newCoins,
                catnip = newCatnip,
                tuna = newTuna,
                milk = newMilk,
                townXp = newXp,
                buildings = s.buildings.map { if (it.id == buildingId) it.copy(readyToHarvest = false) else it }
            )
        }
    }

    fun upgradeBuilding(buildingId: String) {
        val current = _townState.value
        val building = current.buildings.find { it.id == buildingId } ?: return
        if (current.coins < building.upgradeCostCoins) return

        _townState.update { s ->
            s.copy(
                coins = s.coins - building.upgradeCostCoins,
                townXp = s.townXp + 100,
                buildings = s.buildings.map { b ->
                    if (b.id == buildingId) {
                        b.copy(
                            level = b.level + 1,
                            upgradeCostCoins = (b.upgradeCostCoins * 1.6).toInt(),
                            harvestAmount = (b.harvestAmount * 1.5).toInt().coerceAtLeast(b.harvestAmount + 1)
                        )
                    } else b
                }
            )
        }
    }

    fun fulfillOrder(orderId: String) {
        val current = _townState.value
        val order = current.orders.find { it.id == orderId } ?: return

        if (current.catnip >= order.reqCatnip && current.tuna >= order.reqTuna && current.milk >= order.reqMilk) {
            _townState.update { s ->
                val newOrders = s.orders.map { o ->
                    if (o.id == orderId) {
                        // Refresh with new random order
                        ExpressOrder(
                            id = "ord_" + System.currentTimeMillis(),
                            title = "Новый экспресс-заказ",
                            reqCatnip = (2..7).random(),
                            reqTuna = (1..4).random(),
                            reqMilk = (2..5).random(),
                            rewardCoins = (350..750).random(),
                            rewardGems = (3..12).random(),
                            rewardBooster = listOf("Лапка", "Ножницы", "Тунец", "Мята").random()
                        )
                    } else o
                }
                s.copy(
                    catnip = s.catnip - order.reqCatnip,
                    tuna = s.tuna - order.reqTuna,
                    milk = s.milk - order.reqMilk,
                    coins = s.coins + order.rewardCoins,
                    gems = s.gems + order.rewardGems,
                    townXp = s.townXp + 80,
                    orders = newOrders
                )
            }
        }
    }

    fun openModal(modalName: String?) {
        _townState.update { it.copy(activeModal = modalName) }
    }
}
