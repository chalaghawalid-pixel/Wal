package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_profile")
data class PlayerProfile(
    @PrimaryKey val id: Int = 1,
    val totalCoins: Int = 0,
    val highScore: Int = 0,
    val currentSkinId: Int = 0,
    val unlockedSkinsString: String = "0", // Comma separated IDs of unlocked skins
    val fireRateLevel: Int = 1,             // Firing rate level (1 to 5)
    val healthLevel: Int = 1               // Health (Shields) level (1 to 5)
) {
    fun isSkinUnlocked(skinId: Int): Boolean {
        return unlockedSkinsString.split(",").contains(skinId.toString())
    }

    fun unlockSkin(skinId: Int): PlayerProfile {
        if (isSkinUnlocked(skinId)) return this
        val newString = if (unlockedSkinsString.isEmpty()) skinId.toString() else "$unlockedSkinsString,$skinId"
        return this.copy(unlockedSkinsString = newString)
    }
}
