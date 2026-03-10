package com.shonenada.pet.model

import org.junit.Assert.*
import org.junit.Test

class PetStatsTest {

    @Test
    fun `default stats are valid`() {
        val stats = PetStats()
        assertEquals(50, stats.hunger)
        assertEquals(50, stats.happiness)
        assertEquals(100, stats.cleanliness)
        assertEquals(100, stats.energy)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `hunger below 0 throws`() {
        PetStats(hunger = -1)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `hunger above 100 throws`() {
        PetStats(hunger = 101)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `happiness below 0 throws`() {
        PetStats(happiness = -1)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `happiness above 100 throws`() {
        PetStats(happiness = 101)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `cleanliness below 0 throws`() {
        PetStats(cleanliness = -1)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `cleanliness above 100 throws`() {
        PetStats(cleanliness = 101)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `energy below 0 throws`() {
        PetStats(energy = -1)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `energy above 100 throws`() {
        PetStats(energy = 101)
    }

    @Test
    fun `boundary values are valid`() {
        val min = PetStats(hunger = 0, happiness = 0, cleanliness = 0, energy = 0)
        val max = PetStats(hunger = 100, happiness = 100, cleanliness = 100, energy = 100)
        assertEquals(0, min.hunger)
        assertEquals(0, min.happiness)
        assertEquals(0, min.cleanliness)
        assertEquals(0, min.energy)
        assertEquals(100, max.hunger)
        assertEquals(100, max.happiness)
        assertEquals(100, max.cleanliness)
        assertEquals(100, max.energy)
    }

    @Test
    fun `copy with modified values`() {
        val stats = PetStats()
        val updated = stats.copy(hunger = 75)
        assertEquals(75, updated.hunger)
        assertEquals(50, updated.happiness)
    }
}

class PetStageTest {

    @Test
    fun `all stages exist`() {
        val stages = PetStage.values()
        assertEquals(6, stages.size)
        assertEquals(PetStage.EGG, stages[0])
        assertEquals(PetStage.BABY, stages[1])
        assertEquals(PetStage.CHILD, stages[2])
        assertEquals(PetStage.TEEN, stages[3])
        assertEquals(PetStage.ADULT, stages[4])
        assertEquals(PetStage.ELDER, stages[5])
    }
}

class PetMoodTest {

    @Test
    fun `all moods exist`() {
        val moods = PetMood.values()
        assertEquals(6, moods.size)
        assertEquals(PetMood.HAPPY, moods[0])
        assertEquals(PetMood.NORMAL, moods[1])
        assertEquals(PetMood.SAD, moods[2])
        assertEquals(PetMood.SICK, moods[3])
        assertEquals(PetMood.SLEEPING, moods[4])
        assertEquals(PetMood.DEAD, moods[5])
    }
}

class PetTest {

    @Test
    fun `default pet creation`() {
        val pet = Pet()
        assertEquals("Pet", pet.name)
        assertEquals(PetStage.EGG, pet.stage)
        assertEquals(PetMood.NORMAL, pet.mood)
        assertEquals(50, pet.stats.hunger)
        assertEquals(50, pet.stats.happiness)
        assertEquals(100, pet.stats.cleanliness)
        assertEquals(100, pet.stats.energy)
        assertNull(pet.sickSince)
        assertTrue(pet.birthTime > 0)
        assertTrue(pet.lastUpdateTime > 0)
    }

    @Test
    fun `pet with custom name and stage`() {
        val pet = Pet(name = "Buddy", stage = PetStage.BABY)
        assertEquals("Buddy", pet.name)
        assertEquals(PetStage.BABY, pet.stage)
    }

    @Test
    fun `pet copy updates correctly`() {
        val pet = Pet()
        val updated = pet.copy(
            mood = PetMood.HAPPY,
            stats = pet.stats.copy(hunger = 80)
        )
        assertEquals(PetMood.HAPPY, updated.mood)
        assertEquals(80, updated.stats.hunger)
        assertEquals(pet.birthTime, updated.birthTime)
    }

    @Test
    fun `pet with sick since timestamp`() {
        val now = System.currentTimeMillis()
        val pet = Pet(sickSince = now)
        assertNotNull(pet.sickSince)
        assertEquals(now, pet.sickSince)
    }
}

class FoodItemTest {

    @Test
    fun `all food items exist`() {
        val items = FoodItem.values()
        assertEquals(4, items.size)
    }

    @Test
    fun `rice has correct values`() {
        assertEquals("Rice", FoodItem.RICE.displayName)
        assertEquals(30, FoodItem.RICE.hungerRestore)
        assertEquals(5, FoodItem.RICE.happinessBonus)
    }

    @Test
    fun `cake has correct values`() {
        assertEquals("Cake", FoodItem.CAKE.displayName)
        assertEquals(15, FoodItem.CAKE.hungerRestore)
        assertEquals(20, FoodItem.CAKE.happinessBonus)
    }

    @Test
    fun `all food items have positive restore values`() {
        for (food in FoodItem.values()) {
            assertTrue("${food.name} hungerRestore should be positive", food.hungerRestore > 0)
            assertTrue("${food.name} happinessBonus should be positive", food.happinessBonus > 0)
        }
    }
}
