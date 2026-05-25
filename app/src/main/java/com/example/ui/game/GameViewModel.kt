package com.example.ui.game

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.database.PlayerProfile
import com.example.data.database.PlayerRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

class GameViewModel(private val repository: PlayerRepository) : ViewModel() {

    // Canvas canonical coordinates bounds
    val canvasWidth = 1080f
    val canvasHeight = 1920f

    // Database state
    val playerProfile: StateFlow<PlayerProfile> = repository.playerProfile.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PlayerProfile()
    )

    // Current screen state
    var gameStateState by mutableStateOf(GameState.MainMenu)
        private set

    // Active screen feedback message
    var shopMessage by mutableStateOf("")
        private set

    // --- GAMEPLAY STATES ---
    var playerX by mutableStateOf(canvasWidth / 2f)
        private set
    var playerY by mutableStateOf(canvasHeight * 0.8f)
        private set

    var currentHealth by mutableStateOf(3)
        private set
    var maxHealth by mutableStateOf(3)
        private set

    var score by mutableStateOf(0)
        private set
    var coinsCollectedThisRound by mutableStateOf(0)
        private set

    var stage by mutableStateOf(1)
        private set
    var playTimeMs by mutableStateOf(0L)
        private set

    // Invulnerability frames state
    var isInvulnerable by mutableStateOf(false)
        private set
    private var invulnerableTimeRemainingMs = 0L

    // Active interactive entities
    val stars = mutableListOf<Star>()
    val playerLasers = mutableListOf<PlayerLaser>()
    val enemyLasers = mutableListOf<EnemyLaser>()
    val meteors = mutableListOf<Meteor>()
    val enemies = mutableListOf<EnemyShip>()
    var miniBoss by mutableStateOf<MiniBoss?>(null)
    val coins = mutableListOf<GoldCoin>()
    val particles = mutableListOf<SparkParticle>()

    // Spawn and auto-shoot triggers
    private var lastPlayerShotTimeMs = 0L
    private var meteorSpawnTimerMs = 0L
    private var enemySpawnTimerMs = 0L
    private var lastBossSpawnTimeMs = 0L

    private var activeSkinId = 0
    private var fireRateLevel = 1
    private var healthLevel = 1

    // Core driving Job
    private var gameLoopJob: Job? = null

    init {
        // Build beautiful ambient background star array initially
        generateInitialStars()
    }

    private fun generateInitialStars() {
        stars.clear()
        for (i in 0..60) {
            stars.add(
                Star(
                    x = Random.nextFloat() * canvasWidth,
                    y = Random.nextFloat() * canvasHeight,
                    speed = Random.nextFloat() * 6f + 2f,
                    size = Random.nextFloat() * 7f + 2f
                )
            )
        }
    }

    // --- DRAG CONTROLS ---
    fun setPlayerPosition(x: Float, y: Float) {
        if (gameStateState != GameState.Playing) return
        playerX = x.coerceIn(60f, canvasWidth - 60f)
        playerY = y.coerceIn(100f, canvasHeight - 120f)
    }

    // --- FLOW UTILITIES ---
    fun setGameState(newState: GameState) {
        gameStateState = newState
        shopMessage = ""
        if (newState == GameState.MainMenu) {
            generateInitialStars()
        }
    }

    fun startNewGame() {
        val profile = playerProfile.value
        activeSkinId = profile.currentSkinId
        fireRateLevel = profile.fireRateLevel
        healthLevel = profile.healthLevel

        // Max health matches health upgrade level: 3 + (healthLevel - 1)
        maxHealth = 3 + (healthLevel - 1)
        currentHealth = maxHealth
        score = 0
        coinsCollectedThisRound = 0
        playTimeMs = 0L
        stage = 1
        isInvulnerable = false
        invulnerableTimeRemainingMs = 0L

        // Clear previous entities
        playerLasers.clear()
        enemyLasers.clear()
        meteors.clear()
        enemies.clear()
        coins.clear()
        particles.clear()
        miniBoss = null

        lastPlayerShotTimeMs = 0L
        meteorSpawnTimerMs = 0L
        enemySpawnTimerMs = 0L
        lastBossSpawnTimeMs = 0L

        playerX = canvasWidth / 2f
        playerY = canvasHeight * 0.8f

        setGameState(GameState.Playing)

        // Cancel previous thread job
        gameLoopJob?.cancel()
        gameLoopJob = viewModelScope.launch {
            var lastTime = System.currentTimeMillis()
            while (gameStateState == GameState.Playing) {
                delay(16) // ~60 fps
                val now = System.currentTimeMillis()
                val dt = now - lastTime
                lastTime = now
                gameTick(dt)
            }
        }
    }

    // --- GAME PHYSICS LOOP TICK ---
    private fun gameTick(dt: Long) {
        if (gameStateState != GameState.Playing) return

        playTimeMs += dt
        score += (dt / 10).toInt() // continuous score progression based on survival

        // Determine difficulty stage
        stage = when {
            playTimeMs < 30000 -> 1    // 0 to 30s
            playTimeMs < 60000 -> 2    // 30s to 60s
            else -> 3                  // 60s +
        }

        // Handle Invincibility decrement
        if (isInvulnerable) {
            invulnerableTimeRemainingMs -= dt
            if (invulnerableTimeRemainingMs <= 0) {
                isInvulnerable = false
            }
        }

        // 1. Move Background Stars
        for (i in stars.indices) {
            val star = stars[i]
            val newY = star.y + star.speed
            stars[i] = if (newY > canvasHeight) {
                Star(
                    x = Random.nextFloat() * canvasWidth,
                    y = 0f,
                    speed = star.speed,
                    size = star.size
                )
            } else {
                star.copy(y = newY)
            }
        }

        // 2. Continuous Firing (Player Auto Shoot)
        val nowMs = System.currentTimeMillis()
        val shootInterval = when (fireRateLevel) {
            1 -> 300L
            2 -> 250L
            3 -> 200L
            4 -> 150L
            5 -> 100L
            else -> 300L
        }

        if (nowMs - lastPlayerShotTimeMs >= shootInterval) {
            playerLasers.add(PlayerLaser(x = playerX, y = playerY - 60f))
            SoundManager.playLaserSound()
            lastPlayerShotTimeMs = nowMs
        }

        // 3. Move Player Lasers (Up) & Sweep bounds
        val laserIterator = playerLasers.iterator()
        while (laserIterator.hasNext()) {
            val laser = laserIterator.next()
            val nextY = laser.y - laser.speed
            if (nextY < -100f) {
                laserIterator.remove() // Object Recycling (pooling concept)
            } else {
                // Replacing with next state
                val idx = playerLasers.indexOf(laser)
                if (idx != -1) {
                    playerLasers[idx] = laser.copy(y = nextY)
                }
            }
        }

        // 4. Move Enemy Lasers (Down) & Sweep bounds
        val enemyLaserIterator = enemyLasers.iterator()
        while (enemyLaserIterator.hasNext()) {
            val laser = enemyLaserIterator.next()
            val nextY = laser.y + laser.speedY
            val nextX = laser.x + laser.speedX
            if (nextY > canvasHeight + 100f || nextX < -100f || nextX > canvasWidth + 100f) {
                enemyLaserIterator.remove()
            } else {
                val idx = enemyLasers.indexOf(laser)
                if (idx != -1) {
                    enemyLasers[idx] = laser.copy(y = nextY, x = nextX)
                }
            }
        }

        // 5. Spawn Meteors & Enemies
        meteorSpawnTimerMs += dt
        val meteorInterval = when (stage) {
            1 -> 1600L
            2 -> 1200L
            else -> if (miniBoss != null) 2000L else 750L // higher intensity, slightly relaxed during boss
        }
        if (meteorSpawnTimerMs >= meteorInterval) {
            spawnMeteor()
            meteorSpawnTimerMs = 0
        }

        if (stage >= 2) {
            enemySpawnTimerMs += dt
            val enemyInterval = when (stage) {
                2 -> 2400L
                else -> if (miniBoss != null) 3000L else 1600L
            }
            if (enemySpawnTimerMs >= enemyInterval) {
                spawnEnemy()
                enemySpawnTimerMs = 0
            }
        }

        // 6. Spawn Mini-Boss every 2 mins (120 seconds) in Stage 3
        if (stage == 3) {
            val bossEligible = (playTimeMs - lastBossSpawnTimeMs) >= 120000L
            if (bossEligible && miniBoss == null) {
                val bossMaxHp = 25 + (playTimeMs / 10000).toInt() // Escalate Boss HP on survival
                miniBoss = MiniBoss(
                    x = canvasWidth / 2f - 120f,
                    y = -200f, // Entrance
                    hp = bossMaxHp,
                    maxHp = bossMaxHp,
                    speedX = 5f
                )
                lastBossSpawnTimeMs = playTimeMs
            }
        }

        // 7. Mini-Boss logic & shooting
        miniBoss?.let { boss ->
            // Move into screen
            if (boss.y < 250f) {
                boss.y += 4f
            } else {
                // Horizontal weave movement
                boss.x += boss.speedX
                if (boss.x <= 50f || boss.x >= canvasWidth - 290f) {
                    boss.speedX = -boss.speedX // Bounce
                }
            }

            // Shoot fan bullets patterns towards player
            val bossNow = System.currentTimeMillis()
            if (bossNow - boss.lastShotTimeMs >= 1400L) {
                // Shoot three wide angles downwards
                enemyLasers.add(EnemyLaser(x = boss.x + boss.width / 2f, y = boss.y + boss.height, speedY = 12f, speedX = -4f))
                enemyLasers.add(EnemyLaser(x = boss.x + boss.width / 2f, y = boss.y + boss.height, speedY = 13f, speedX = 0f))
                enemyLasers.add(EnemyLaser(x = boss.x + boss.width / 2f, y = boss.y + boss.height, speedY = 12f, speedX = 4f))
                SoundManager.playLaserSound()
                boss.lastShotTimeMs = bossNow
            }
        }

        // 8. Move Meteors
        val meteorIterator = meteors.iterator()
        while (meteorIterator.hasNext()) {
            val meteor = meteorIterator.next()
            val nextY = meteor.y + meteor.speedY
            if (nextY > canvasHeight + 150f) {
                meteorIterator.remove()
            } else {
                meteor.currentAngle += meteor.rotationSpeed
                val idx = meteors.indexOf(meteor)
                if (idx != -1) {
                    meteors[idx] = meteor.copy(y = nextY).apply {
                        this.currentAngle = meteor.currentAngle
                    }
                }
            }
        }

        // 9. Move Enemies & shoot
        val enemyIterator = enemies.iterator()
        while (enemyIterator.hasNext()) {
            val enemy = enemyIterator.next()
            var nextY = enemy.y + enemy.speedY
            var nextX = enemy.x

            if (enemy.type == EnemyType.Sinuous) {
                // Sinusoidal movement
                val elapsedSinceSpawnS = (playTimeMs / 1000f)
                nextX = enemy.initialX + sin(elapsedSinceSpawnS * 5f) * 160f
            }

            if (nextY > canvasHeight + 150f) {
                enemyIterator.remove()
            } else {
                val idx = enemies.indexOf(enemy)
                if (idx != -1) {
                    enemies[idx] = enemy.copy(x = nextX.coerceIn(50f, canvasWidth - 170f), y = nextY)

                    // Enemy auto-firing downwards
                    val lastShot = enemy.lastShotTimeMs
                    val enemyFireInterval = if (enemy.type == EnemyType.Stationary) 1800L else 1400L
                    if (nowMs - lastShot >= enemyFireInterval) {
                        enemyLasers.add(EnemyLaser(x = nextX + enemy.width / 2f, y = nextY + enemy.height, speedY = 11f))
                        SoundManager.playLaserSound()
                        enemies[idx].lastShotTimeMs = nowMs
                    }
                }
            }
        }

        // 10. Move Coins
        val coinIterator = coins.iterator()
        while (coinIterator.hasNext()) {
            val coin = coinIterator.next()
            val nextY = coin.y + coin.speedY
            if (nextY > canvasHeight + 100f) {
                coinIterator.remove()
            } else {
                val idx = coins.indexOf(coin)
                if (idx != -1) {
                    coins[idx] = coin.copy(y = nextY, rotationAngle = coin.rotationAngle + 5f)
                }
            }
        }

        // 11. Move & Decay Particles
        val particleIterator = particles.iterator()
        while (particleIterator.hasNext()) {
            val particle = particleIterator.next()
            val nextX = particle.x + particle.vx
            val nextY = particle.y + particle.vy
            val nextAlpha = particle.alpha - particle.decay
            if (nextAlpha <= 0f) {
                particleIterator.remove()
            } else {
                val idx = particles.indexOf(particle)
                if (idx != -1) {
                    particles[idx] = particle.copy(x = nextX, y = nextY, alpha = nextAlpha)
                }
            }
        }

        // 12. COLLISIONS RESOLUTION
        resolveCollisions()
    }

    // --- ENTITY SPAWNERS ---
    private fun spawnMeteor() {
        val size = Random.nextFloat() * 60f + 40f // radius between 40 and 100
        val hp = when {
            size < 60f -> 1
            size < 85f -> 2
            else -> 3
        }
        val speedY = (Random.nextFloat() * 5f + 4f) * if (stage == 2) 1.2f else if (stage == 3) 1.4f else 1.0f

        meteors.add(
            Meteor(
                x = Random.nextFloat() * (canvasWidth - 200f) + 100f,
                y = -120f,
                size = size,
                speedY = speedY,
                hp = hp
            )
        )
    }

    private fun spawnEnemy() {
        val xPos = Random.nextFloat() * (canvasWidth - 240f) + 120f
        val type = if (stage == 2) {
            EnemyType.Stationary
        } else {
            // Stage 3 chooses random type
            if (Random.nextBoolean()) EnemyType.Stationary else EnemyType.Sinuous
        }

        val hp = if (type == EnemyType.Stationary) 2 else 3
        val speedY = if (type == EnemyType.Stationary) 3f else 4f

        enemies.add(
            EnemyShip(
                x = xPos,
                y = -120f,
                type = type,
                hp = hp,
                maxHp = hp,
                speedY = speedY,
                speedX = if (type == EnemyType.Sinuous) 4f else 0f
            )
        )
    }

    private fun spawnSparkExplosion(x: Float, y: Float, colorHex: Long, count: Int = 12) {
        for (i in 0 until count) {
            val angle = Random.nextFloat() * 2f * Math.PI.toFloat()
            val speed = Random.nextFloat() * 12f + 4f
            particles.add(
                SparkParticle(
                    x = x,
                    y = y,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed,
                    color = colorHex,
                    decay = Random.nextFloat() * 0.04f + 0.02f,
                    size = Random.nextFloat() * 8f + 3f
                )
            )
        }
    }

    private fun spawnCoinAt(x: Float, y: Float) {
        // 40% chance drop
        if (Random.nextFloat() <= 0.40f) {
            coins.add(GoldCoin(x = x, y = y))
        }
    }

    private fun handlePlayerHit() {
        if (isInvulnerable || gameStateState != GameState.Playing) return

        currentHealth--
        // Particle splatter
        spawnSparkExplosion(playerX, playerY, 0xFFFF3333, count = 18)
        SoundManager.playExplosionSound()

        if (currentHealth <= 0) {
            triggerGameOver()
        } else {
            isInvulnerable = true
            invulnerableTimeRemainingMs = 1500L // 1.5 seconds flash frames
        }
    }

    private fun triggerGameOver() {
        gameStateState = GameState.GameOver
        gameLoopJob?.cancel()

        // Double explosion particle burst!
        spawnSparkExplosion(playerX, playerY, 0xFFFF0000, 25)
        spawnSparkExplosion(playerX, playerY, 0xFFFFCC00, 25)

        // Save progress to Room Database permanently!
        viewModelScope.launch {
            repository.addCoins(coinsCollectedThisRound)
            repository.saveHighScore(score)
        }
    }

    private fun resolveCollisions() {
        // Player Ship size is radius 55f
        val playerRadius = 55f

        // 1. Check Player Laser hitting Meteors
        val pLaserIter = playerLasers.iterator()
        laserLoop@ while (pLaserIter.hasNext()) {
            val laser = pLaserIter.next()
            val meteorIter = meteors.iterator()
            while (meteorIter.hasNext()) {
                val meteor = meteorIter.next()
                // Circle-circle check
                val dx = laser.x - meteor.x
                val dy = laser.y - meteor.y
                val distanceSq = dx * dx + dy * dy
                val colRadius = meteor.size + 15f // margin
                if (distanceSq <= colRadius * colRadius) {
                    pLaserIter.remove()
                    meteor.hp--
                    spawnSparkExplosion(laser.x, laser.y, 0xFFE0E0E0, 5)

                    if (meteor.hp <= 0) {
                        meteorIter.remove()
                        SoundManager.playExplosionSound()
                        spawnSparkExplosion(meteor.x, meteor.y, 0xFF9E9E9E, 15) // Grey meteor crumble particles
                        spawnCoinAt(meteor.x, meteor.y)
                        score += 150
                    }
                    continue@laserLoop
                }
            }
        }

        // 2. Check Player Laser hitting Enemies
        val plIter = playerLasers.iterator()
        pLaserEnemyLoop@ while (plIter.hasNext()) {
            val laser = plIter.next()
            val enemyIter = enemies.iterator()
            while (enemyIter.hasNext()) {
                val enemy = enemyIter.next()
                // Standard bounding box intersection
                val laserInWidth = laser.x >= enemy.x && laser.x <= enemy.x + enemy.width
                val laserInHeight = laser.y >= enemy.y && laser.y <= enemy.y + enemy.height
                if (laserInWidth && laserInHeight) {
                    plIter.remove()
                    enemy.hp--
                    // Blue hits
                    spawnSparkExplosion(laser.x, laser.y, 0xFF33B5E5, 5)

                    if (enemy.hp <= 0) {
                        enemyIter.remove()
                        SoundManager.playExplosionSound()
                        spawnSparkExplosion(enemy.x + enemy.width / 2f, enemy.y + enemy.height / 2f, 0xFFFF4444, 18) // Fiery red explosion particles
                        spawnCoinAt(enemy.x + enemy.width / 2f, enemy.y + enemy.height / 2f)
                        score += 300
                    }
                    continue@pLaserEnemyLoop
                }
            }
        }

        // 3. Check Player Laser hitting Mini-Boss
        miniBoss?.let { boss ->
            val laserIter = playerLasers.iterator()
            while (laserIter.hasNext()) {
                val laser = laserIter.next()
                val laserInWidth = laser.x >= boss.x && laser.x <= boss.x + boss.width
                val laserInHeight = laser.y >= boss.y && laser.y <= boss.y + boss.height
                if (laserInWidth && laserInHeight) {
                    laserIter.remove()
                    boss.hp--
                    spawnSparkExplosion(laser.x, laser.y, 0xFFFFBB33, 6)

                    if (boss.hp <= 0) {
                        // Boss defeated!
                        SoundManager.playExplosionSound()
                        spawnSparkExplosion(boss.x + boss.width / 2f, boss.y + boss.height / 2f, 0xFFCC0000, 35)
                        spawnSparkExplosion(boss.x + boss.width / 2f, boss.y + boss.height / 2f, 0xFFFFBB33, 30)

                        // Big gold drop! Drop multiple coins
                        for (i in 0..4) {
                            coins.add(
                                GoldCoin(
                                    x = boss.x + boss.width / 2f + (Random.nextFloat() * 100f - 50f),
                                    y = boss.y + boss.height / 2f + (Random.nextFloat() * 100f - 50f)
                                )
                            )
                        }

                        miniBoss = null
                        score += 2000
                    }
                }
            }
        }

        // 4. Check Enemy Collision & Enemy Lasers hitting Player
        if (!isInvulnerable) {
            // Check Hit by Meteor
            val mIter = meteors.iterator()
            while (mIter.hasNext()) {
                val meteor = mIter.next()
                val dx = playerX - meteor.x
                val dy = playerY - meteor.y
                val distSq = dx * dx + dy * dy
                val colRadius = meteor.size + playerRadius * 0.75f // tight collision check
                if (distSq <= colRadius * colRadius) {
                    mIter.remove()
                    handlePlayerHit()
                    break
                }
            }

            // Check Hit by Enemy Laser
            val elIter = enemyLasers.iterator()
            while (elIter.hasNext()) {
                val laser = elIter.next()
                val dx = playerX - laser.x
                val dy = playerY - laser.y
                val distSq = dx * dx + dy * dy
                val colRadius = playerRadius * 0.8f
                if (distSq <= colRadius * colRadius) {
                    elIter.remove()
                    handlePlayerHit()
                    break
                }
            }

            // Check Hit by Enemy Ship
            val eIter = enemies.iterator()
            while (eIter.hasNext()) {
                val enemy = eIter.next()
                // Approximate ship as circular for smooth gameplay collisions
                val dx = playerX - (enemy.x + enemy.width / 2f)
                val dy = playerY - (enemy.y + enemy.height / 2f)
                val distSq = dx * dx + dy * dy
                val colRadius = playerRadius + 40f
                if (distSq <= colRadius * colRadius) {
                    eIter.remove()
                    handlePlayerHit()
                    break
                }
            }

            // Check Hit by Boss Body
            miniBoss?.let { boss ->
                val dx = playerX - (boss.x + boss.width / 2f)
                val dy = playerY - (boss.y + boss.height / 2f)
                val distSq = dx * dx + dy * dy
                val colRadius = playerRadius + 100f
                if (distSq <= colRadius * colRadius) {
                    handlePlayerHit()
                }
            }
        }

        // 5. Coin Picker Collision
        val coinIter = coins.iterator()
        while (coinIter.hasNext()) {
            val coin = coinIter.next()
            val dx = playerX - coin.x
            val dy = playerY - coin.y
            val distSq = dx * dx + dy * dy
            val colRadius = playerRadius + coin.size

            if (distSq <= colRadius * colRadius) {
                coinIter.remove()
                SoundManager.playCoinSound()
                coinsCollectedThisRound++
                // Golden spark effect
                spawnSparkExplosion(coin.x, coin.y, 0xFFFFD700, count = 8)
                score += 50
            }
        }
    }

    // --- SHOP ACTIONS ---
    fun buySkin(skinId: Int, cost: Int) {
        viewModelScope.launch {
            val ownsSkin = playerProfile.value.isSkinUnlocked(skinId)
            if (ownsSkin) {
                repository.equipSkin(skinId)
                shopMessage = "تم تركيب المظهر بنجاح!"
            } else {
                val success = repository.unlockSkin(skinId, cost)
                if (success) {
                    repository.equipSkin(skinId)
                    shopMessage = "مبروك! تم شراء وتركيب المظهر بنجاح."
                    SoundManager.playCoinSound()
                } else {
                    shopMessage = "عذراً! ليس لديك رصيد كافٍ من العملات."
                }
            }
        }
    }

    fun upgradeFireRate(cost: Int) {
        viewModelScope.launch {
            val profile = playerProfile.value
            if (profile.fireRateLevel >= 5) {
                shopMessage = "تطوير سرعة الإطلاق واصل للحد الأقصى!"
                return@launch
            }
            val success = repository.upgradeFireRate(cost)
            if (success) {
                shopMessage = "تم تطوير سرعة الإطلاق بنجاح!"
                SoundManager.playCoinSound()
            } else {
                shopMessage = "عذراً! ليس لديك رصيد كافٍ من العملات."
            }
        }
    }

    fun upgradeHealth(cost: Int) {
        viewModelScope.launch {
            val profile = playerProfile.value
            if (profile.healthLevel >= 5) {
                shopMessage = "تطوير الصحة والدرع واصل للحد الأقصى!"
                return@launch
            }
            val success = repository.upgradeHealth(cost)
            if (success) {
                shopMessage = "تم زيادة مستوى الصحة والدروع بنجاح!"
                SoundManager.playCoinSound()
            } else {
                shopMessage = "عذراً! ليس لديك رصيد كافٍ من العملات."
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        gameLoopJob?.cancel()
    }
}

// ViewModel Factory Provider Pattern
class GameViewModelFactory(private val repository: PlayerRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GameViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return GameViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
