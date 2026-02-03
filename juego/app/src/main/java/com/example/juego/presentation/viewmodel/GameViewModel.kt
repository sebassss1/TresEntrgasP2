package com.example.juego.presentation.viewmodel

import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.juego.data.database.Score
import com.example.juego.domain.repository.GameRepository
import com.example.juego.game.engine.GameEngine
import com.example.juego.game.objects.Collectible
import com.example.juego.game.objects.Enemy
import com.example.juego.game.objects.Player
import com.example.juego.game.objects.PowerUp
import com.example.juego.game.objects.PowerUpType
import com.example.juego.game.utils.SfxPlayer
import com.example.juego.presentation.GameState
import com.example.juego.presentation.screen.GameScreenState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.max
import kotlin.random.Random

@HiltViewModel
class GameViewModel @Inject constructor(
    private val repository: GameRepository,
    private val sfxPlayer: SfxPlayer
) : ViewModel() {

    private val _gameState = MutableStateFlow<GameState>(GameState.IDLE)
    val gameState = _gameState.asStateFlow()

    private val _gameScreenState = MutableStateFlow(GameScreenState())
    val gameScreenState = _gameScreenState.asStateFlow()

    private val gameEngine = GameEngine()

    private lateinit var player: Player
    private val enemies = mutableListOf<Enemy>()
    private val collectibles = mutableListOf<Collectible>()
    private val powerUps = mutableListOf<PowerUp>()

    private var enemySpawnCounter = 0
    private var collectibleSpawnCounter = 0
    private var powerUpSpawnCounter = 0
    private var survivalScoreCounter = 0
    private var shieldTimer = 0
    private var gameTime = 0
    private var difficultyLevel = 0

    private val screenWidth = 1080f
    private val screenHeight = 2220f

    fun startGame() {
        _gameState.value = GameState.READY
        player = Player(position = Offset(screenWidth / 2, screenHeight - 300f), size = 200f)
        enemies.clear()
        collectibles.clear()
        powerUps.clear()
        enemySpawnCounter = 0
        collectibleSpawnCounter = 0
        powerUpSpawnCounter = 0
        survivalScoreCounter = 0
        shieldTimer = 0
        gameTime = 0
        difficultyLevel = 0
        _gameScreenState.value = GameScreenState(player = player, lives = 3, score = 0)
    }

    fun onGameStart() {
        if (_gameState.value == GameState.READY) {
            _gameState.value = GameState.PLAYING
            gameEngine.startGame(::update)
        }
    }

    fun onPlayerMove(offset: Offset) {
        if (_gameState.value == GameState.PLAYING) {
            player.position = offset
        }
    }

    fun pauseGame() {
        if (_gameState.value == GameState.PLAYING) {
            _gameState.value = GameState.PAUSED
            gameEngine.stopGame()
        }
    }

    fun resumeGame() {
        if (_gameState.value == GameState.PAUSED) {
            _gameState.value = GameState.PLAYING
            gameEngine.startGame(::update)
        }
    }

    private fun update() {
        if (_gameState.value != GameState.PLAYING) return

        gameTime++
        if (gameTime > 0 && gameTime % 1800 == 0) {
            difficultyLevel++
        }

        if (player.invincible) {
            player.invincibilityTimer--
            if (player.invincibilityTimer <= 0) player.invincible = false
        }
        if (player.shieldActive) {
            shieldTimer--
            if (shieldTimer <= 0) player.shieldActive = false
        }

        enemies.forEach { it.position = it.position.plus(it.velocity) }

        enemySpawnCounter++
        val spawnRate = max(10, 60 - difficultyLevel * 5)
        if (enemySpawnCounter > spawnRate) {
            spawnEnemy()
            enemySpawnCounter = 0
        }

        collectibles.forEach { it.position = it.position.plus(Offset(0f, 7f)) }
        powerUps.forEach { it.position = it.position.plus(Offset(0f, 5f)) }

        collectibleSpawnCounter++
        if (collectibleSpawnCounter > 120) {
            spawnCollectible()
            collectibleSpawnCounter = 0
        }
        powerUpSpawnCounter++
        if (powerUpSpawnCounter > 600) {
            spawnPowerUp()
            powerUpSpawnCounter = 0
        }

        survivalScoreCounter++
        if (survivalScoreCounter > 60) {
            _gameScreenState.update { it.copy(score = it.score + 1) }
            survivalScoreCounter = 0
        }

        enemies.removeAll { it.position.y > screenHeight }
        collectibles.removeAll { it.position.y > screenHeight }
        powerUps.removeAll { it.position.y > screenHeight }

        checkCollisions()

        _gameScreenState.update {
            it.copy(
                player = player.copy(),
                enemies = enemies.toList(),
                collectibles = collectibles.toList(),
                powerUps = powerUps.toList()
            )
        }
    }

    private fun spawnEnemy() {
        val randomX = Random.nextFloat() * screenWidth
        val enemySize = Random.nextFloat() * 100f + 100f
        val baseSpeed = 5f + difficultyLevel
        enemies.add(Enemy(Offset(randomX, -enemySize), enemySize, Offset(0f, baseSpeed + (Random.nextFloat() * 5f))))
    }

    private fun spawnCollectible() {
        val randomX = Random.nextFloat() * screenWidth
        collectibles.add(Collectible(Offset(randomX, -50f), 80f))
    }

    private fun spawnPowerUp() {
        val randomX = Random.nextFloat() * screenWidth
        powerUps.add(PowerUp(Offset(randomX, -50f), PowerUpType.SHIELD, size = 80f))
    }

    private fun checkCollisions() {
        val enemiesToRemove = mutableListOf<Enemy>()
        val collectiblesToRemove = mutableListOf<Collectible>()
        val powerUpsToRemove = mutableListOf<PowerUp>()
        var newLives = _gameScreenState.value.lives

        if (player.shieldActive) {
             enemies.forEach { enemy ->
                val distance = (player.position - enemy.position).getDistance()
                val shieldRadius = player.size / 2 * 1.5f
                if (distance < shieldRadius + enemy.size / 2) enemiesToRemove.add(enemy)
            }
        } else if (!player.invincible) {
            enemies.forEach { enemy ->
                val distance = (player.position - enemy.position).getDistance()
                if (distance < player.size / 2 + enemy.size / 2) {
                    newLives--
                    sfxPlayer.playPlayerHit()
                    if (newLives <= 0) {
                        gameOver()
                    } else {
                        player.invincible = true
                        player.invincibilityTimer = 180
                        enemiesToRemove.add(enemy)
                    }
                    return@forEach
                }
            }
        }

        collectibles.forEach { collectible ->
            val distance = (player.position - collectible.position).getDistance()
            if (distance < player.size / 2 + collectible.size / 2) {
                _gameScreenState.update { it.copy(score = it.score + 10) }
                sfxPlayer.playCollectStar()
                collectiblesToRemove.add(collectible)
            }
        }

        powerUps.forEach { powerUp ->
            val distance = (player.position - powerUp.position).getDistance()
            if (distance < player.size / 2 + powerUp.size / 2) {
                when (powerUp.type) {
                    PowerUpType.SHIELD -> {
                        player.shieldActive = true
                        shieldTimer = 300
                    }
                }
                powerUpsToRemove.add(powerUp)
            }
        }

        enemies.removeAll(enemiesToRemove)
        collectibles.removeAll(collectiblesToRemove)
        powerUps.removeAll(powerUpsToRemove)
        if (newLives != _gameScreenState.value.lives) {
             _gameScreenState.update { it.copy(lives = newLives) }
        }
    }

    private fun gameOver() {
        _gameState.value = GameState.GAME_OVER
        gameEngine.stopGame()
        sfxPlayer.playGameOver()
        viewModelScope.launch {
            repository.insertScore(Score(points = _gameScreenState.value.score))
        }
    }

    override fun onCleared() {
        super.onCleared()
        gameEngine.stopGame()
        sfxPlayer.release()
    }
}
