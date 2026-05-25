package com.example.ui.game

import kotlin.random.Random

enum class EnemyType {
    Stationary, // Appears in Stage 2, shoots downwards from its point
    Sinuous     // Appears in Stage 3, waves horizontal sine paths downwards
}

data class Star(
    val x: Float,
    val y: Float,
    val speed: Float,
    val size: Float,
    val alpha: Float = Random.nextFloat() * 0.6f + 0.4f
)

data class PlayerLaser(
    val id: Long = Random.nextLong(),
    val x: Float,
    val y: Float,
    val speed: Float = 25f
)

data class EnemyLaser(
    val id: Long = Random.nextLong(),
    val x: Float,
    val y: Float,
    val speedY: Float = 14f,
    val speedX: Float = 0f
)

data class Meteor(
    val id: Long = Random.nextLong(),
    val x: Float,
    val y: Float,
    val size: Float, // radius
    val speedY: Float,
    var hp: Int,
    val rotationAngle: Float = Random.nextFloat() * 360f,
    val rotationSpeed: Float = (Random.nextFloat() * 4f - 2f)
) {
    // Current animated rotation angle
    var currentAngle: Float = rotationAngle
}

data class EnemyShip(
    val id: Long = Random.nextLong(),
    val x: Float,
    val y: Float,
    val type: EnemyType,
    var hp: Int,
    val maxHp: Int,
    val speedY: Float,
    val speedX: Float, // For sine waves
    val width: Float = 120f,
    val height: Float = 100f,
    var lastShotTimeMs: Long = 0,
    val sineFrequency: Float = 0.005f, // wave frequency
    val initialX: Float = x            // base X for oscillations
)

data class MiniBoss(
    var x: Float,
    var y: Float,
    var hp: Int,
    val maxHp: Int,
    var speedX: Float,
    var lastShotTimeMs: Long = 0,
    val width: Float = 240f,
    val height: Float = 180f
)

data class GoldCoin(
    val id: Long = Random.nextLong(),
    val x: Float,
    val y: Float,
    val speedY: Float = 8f,
    val size: Float = 25f,
    var rotationAngle: Float = 0f
)

data class SparkParticle(
    val id: Long = Random.nextLong(),
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val color: Long, // Hex color
    var alpha: Float = 1.0f,
    val decay: Float = 0.05f,
    val size: Float = 8f
)
