package com.example.data.database

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class PlayerRepository(private val playerDao: PlayerDao) {

    // Safely emit default profile if not yet in database
    val playerProfile: Flow<PlayerProfile> = playerDao.getPlayerProfile().map { profile ->
        profile ?: PlayerProfile()
    }

    suspend fun getProfileDirect(): PlayerProfile = withContext(Dispatchers.IO) {
        playerDao.getPlayerProfileDirect() ?: PlayerProfile()
    }

    suspend fun saveHighScore(score: Int) = withContext(Dispatchers.IO) {
        val current = getProfileDirect()
        if (score > current.highScore) {
            playerDao.insertOrUpdate(current.copy(highScore = score))
        }
    }

    suspend fun addCoins(amount: Int) = withContext(Dispatchers.IO) {
        val current = getProfileDirect()
        playerDao.insertOrUpdate(current.copy(totalCoins = current.totalCoins + amount))
    }

    suspend fun deductCoins(amount: Int): Boolean = withContext(Dispatchers.IO) {
        val current = getProfileDirect()
        if (current.totalCoins >= amount) {
            playerDao.insertOrUpdate(current.copy(totalCoins = current.totalCoins - amount))
            true
        } else {
            false
        }
    }

    suspend fun equipSkin(skinId: Int) = withContext(Dispatchers.IO) {
        val current = getProfileDirect()
        if (current.isSkinUnlocked(skinId)) {
            playerDao.insertOrUpdate(current.copy(currentSkinId = skinId))
        }
    }

    suspend fun unlockSkin(skinId: Int, cost: Int): Boolean = withContext(Dispatchers.IO) {
        val current = getProfileDirect()
        if (!current.isSkinUnlocked(skinId) && current.totalCoins >= cost) {
            val updated = current.unlockSkin(skinId).copy(totalCoins = current.totalCoins - cost)
            playerDao.insertOrUpdate(updated)
            true
        } else {
            false
        }
    }

    suspend fun upgradeFireRate(cost: Int): Boolean = withContext(Dispatchers.IO) {
        val current = getProfileDirect()
        if (current.fireRateLevel < 5 && current.totalCoins >= cost) {
            val updated = current.copy(
                fireRateLevel = current.fireRateLevel + 1,
                totalCoins = current.totalCoins - cost
            )
            playerDao.insertOrUpdate(updated)
            true
        } else {
            false
        }
    }

    suspend fun upgradeHealth(cost: Int): Boolean = withContext(Dispatchers.IO) {
        val current = getProfileDirect()
        if (current.healthLevel < 5 && current.totalCoins >= cost) {
            val updated = current.copy(
                healthLevel = current.healthLevel + 1,
                totalCoins = current.totalCoins - cost
            )
            playerDao.insertOrUpdate(updated)
            true
        } else {
            false
        }
    }
}
