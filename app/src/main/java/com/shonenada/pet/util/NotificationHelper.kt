package com.shonenada.pet.util

import com.shonenada.pet.model.Pet
import com.shonenada.pet.model.PetMood

/**
 * Helper to determine which pet stats need attention.
 */
object NotificationHelper {

    private const val LOW_STAT_THRESHOLD = 30

    /**
     * Returns a list of stat names that are below the threshold.
     * Returns empty list if pet is an egg, dead, or all stats are fine.
     */
    fun getLowStats(pet: Pet): List<String> {
        if (pet.mood == PetMood.DEAD) return emptyList()
        if (pet.stage == com.shonenada.pet.model.PetStage.EGG) return emptyList()

        val lowStats = mutableListOf<String>()
        if (pet.stats.hunger < LOW_STAT_THRESHOLD) lowStats.add("Hunger")
        if (pet.stats.happiness < LOW_STAT_THRESHOLD) lowStats.add("Happiness")
        if (pet.stats.cleanliness < LOW_STAT_THRESHOLD) lowStats.add("Cleanliness")
        if (pet.stats.energy < LOW_STAT_THRESHOLD) lowStats.add("Energy")
        return lowStats
    }

    /**
     * Build notification message from low stats.
     */
    fun buildMessage(lowStats: List<String>): String {
        return "Your pet needs attention! Low: ${lowStats.joinToString(", ")}"
    }
}
