package com.example.catsmatch_3meowquest.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.catsmatch_3meowquest.engine.GameEvent
import com.example.catsmatch_3meowquest.engine.GameState
import com.example.catsmatch_3meowquest.engine.Match3Engine
import com.example.catsmatch_3meowquest.engine.model.Position
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

enum class BoosterType { PAW, SCISSORS, TUNA, CATNIP }

class GameViewModel : ViewModel() {

    private val engine = Match3Engine()

    val gameState = engine.state
    val gameEvents = engine.events

    private val _isPaused = MutableStateFlow(false)
    val isPaused = _isPaused.asStateFlow()

    private val _shakeIntensity = MutableSharedFlow<Float>(extraBufferCapacity = 8)
    val shakeIntensity = _shakeIntensity.asSharedFlow()

    // Booster Inventory Counts
    val pawCount      = MutableStateFlow(3)
    val scissorsCount = MutableStateFlow(3)
    val tunaCount     = MutableStateFlow(2)
    val catnipCount   = MutableStateFlow(2)

    private val _activeBooster = MutableStateFlow<BoosterType?>(null)
    val activeBooster = _activeBooster.asStateFlow()

    init {
        engine.events.onEach { event ->
            if (event is GameEvent.ScreenShake) {
                _shakeIntensity.tryEmit(event.intensity)
            }
        }.launchIn(viewModelScope)
    }

    fun spawnSuperTiles(effect: com.example.catsmatch_3meowquest.engine.model.SpecialEffect) {
        engine.spawnSuperTiles(effect)
    }

    fun startNewGame(levelNumber: Int = 1) {
        _isPaused.value = false
        _activeBooster.value = null
        viewModelScope.launch(Dispatchers.Default) {
            engine.newGame(levelNumber = levelNumber)
        }
    }

    fun onTileSelected(pos: Position) {
        viewModelScope.launch {
            val currentBooster = _activeBooster.value
            when (currentBooster) {
                BoosterType.SCISSORS -> {
                    if (scissorsCount.value > 0) {
                        scissorsCount.value -= 1
                        engine.destroySingleTile(pos)
                    }
                    _activeBooster.value = null
                }
                BoosterType.PAW -> {
                    if (pawCount.value > 0) {
                        val selected = gameState.value.selectedPos
                        if (selected == null) {
                            engine.onTileSelected(pos)
                        } else {
                            engine.onTileSelected(pos) // force swap
                            pawCount.value -= 1
                            _activeBooster.value = null
                        }
                    } else {
                        _activeBooster.value = null
                    }
                }
                else -> {
                    engine.onTileSelected(pos)
                }
            }
        }
    }

    fun onBoosterClick(type: BoosterType) {
        viewModelScope.launch {
            when (type) {
                BoosterType.CATNIP -> {
                    if (catnipCount.value > 0) {
                        catnipCount.value -= 1
                        engine.shuffleBoard()
                    } else {
                        catnipCount.value += 3 // Buy +3 with fish/points
                    }
                    _activeBooster.value = null
                }
                BoosterType.TUNA -> {
                    if (tunaCount.value > 0) {
                        tunaCount.value -= 1
                        val grid = gameState.value.grid
                        val validPositions = mutableListOf<Position>()
                        val rows = grid.size
                        val cols = if (rows > 0) grid[0].size else 0
                        for (r in 0 until rows) for (c in 0 until cols) {
                            if (grid[r][c] != null) validPositions.add(Position(r, c))
                        }
                        validPositions.shuffle()
                        val targets = validPositions.take(5).toSet()
                        targets.forEach { target -> engine.destroySingleTile(target) }
                    } else {
                        tunaCount.value += 3
                    }
                    _activeBooster.value = null
                }
                BoosterType.PAW -> {
                    if (pawCount.value > 0) {
                        _activeBooster.value = if (_activeBooster.value == BoosterType.PAW) null else BoosterType.PAW
                    } else {
                        pawCount.value += 3
                    }
                }
                BoosterType.SCISSORS -> {
                    if (scissorsCount.value > 0) {
                        _activeBooster.value = if (_activeBooster.value == BoosterType.SCISSORS) null else BoosterType.SCISSORS
                    } else {
                        scissorsCount.value += 3
                    }
                }
            }
        }
    }

    fun cancelBooster() {
        _activeBooster.value = null
    }

    fun addMoves(count: Int = 5) {
        engine.addMoves(count)
    }

    fun togglePause() {
        _isPaused.value = !_isPaused.value
    }

    fun resume() {
        _isPaused.value = false
    }
}
