package com.shonenada.pet.util

import com.shonenada.pet.model.Pet
import com.shonenada.pet.model.PetMood
import com.shonenada.pet.model.PetStage
import com.shonenada.pet.model.PetStats
import org.junit.Assert.*
import org.junit.Test

class NotificationHelperTest {

    @Test
    fun `no low stats when all above threshold`() {
        val pet = Pet(
            stage = PetStage.BABY,
            stats = PetStats(hunger = 50, happiness = 50, cleanliness = 50, energy = 50)
        )
        assertTrue(NotificationHelper.getLowStats(pet).isEmpty())
    }

    @Test
    fun `hunger below 30 triggers notification`() {
        val pet = Pet(
            stage = PetStage.BABY,
            stats = PetStats(hunger = 20, happiness = 50, cleanliness = 50, energy = 50)
        )
        val lowStats = NotificationHelper.getLowStats(pet)
        assertEquals(1, lowStats.size)
        assertEquals("Hunger", lowStats[0])
    }

    @Test
    fun `multiple low stats reported`() {
        val pet = Pet(
            stage = PetStage.ADULT,
            stats = PetStats(hunger = 10, happiness = 5, cleanliness = 50, energy = 25)
        )
        val lowStats = NotificationHelper.getLowStats(pet)
        assertEquals(3, lowStats.size)
        assertTrue(lowStats.contains("Hunger"))
        assertTrue(lowStats.contains("Happiness"))
        assertTrue(lowStats.contains("Energy"))
    }

    @Test
    fun `all stats low`() {
        val pet = Pet(
            stage = PetStage.TEEN,
            stats = PetStats(hunger = 0, happiness = 0, cleanliness = 0, energy = 0)
        )
        val lowStats = NotificationHelper.getLowStats(pet)
        assertEquals(4, lowStats.size)
    }

    @Test
    fun `dead pet returns no low stats`() {
        val pet = Pet(
            mood = PetMood.DEAD,
            stats = PetStats(hunger = 0, happiness = 0, cleanliness = 0, energy = 0)
        )
        assertTrue(NotificationHelper.getLowStats(pet).isEmpty())
    }

    @Test
    fun `egg returns no low stats`() {
        val pet = Pet(
            stage = PetStage.EGG,
            stats = PetStats(hunger = 10, happiness = 10, cleanliness = 10, energy = 10)
        )
        assertTrue(NotificationHelper.getLowStats(pet).isEmpty())
    }

    @Test
    fun `boundary value 30 is not low`() {
        val pet = Pet(
            stage = PetStage.BABY,
            stats = PetStats(hunger = 30, happiness = 30, cleanliness = 30, energy = 30)
        )
        assertTrue(NotificationHelper.getLowStats(pet).isEmpty())
    }

    @Test
    fun `boundary value 29 is low`() {
        val pet = Pet(
            stage = PetStage.BABY,
            stats = PetStats(hunger = 29, happiness = 50, cleanliness = 50, energy = 50)
        )
        assertEquals(1, NotificationHelper.getLowStats(pet).size)
    }

    @Test
    fun `buildMessage formats correctly`() {
        val message = NotificationHelper.buildMessage(listOf("Hunger", "Energy"))
        assertEquals("Your pet needs attention! Low: Hunger, Energy", message)
    }
}
