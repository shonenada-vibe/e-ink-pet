package com.shonenada.pet.viewmodel

import com.shonenada.pet.engine.GameEngine
import com.shonenada.pet.model.FoodItem
import com.shonenada.pet.model.Pet
import com.shonenada.pet.model.PetMood
import com.shonenada.pet.model.PetStage
import com.shonenada.pet.model.PetStats
import com.shonenada.pet.storage.PetStorage
import org.junit.Assert.*
import org.junit.Test

/**
 * Tests for the game logic flow that GameViewModel orchestrates.
 * Since AndroidViewModel requires an Application context, we test
 * the engine+storage integration pattern directly.
 */
class GameViewModelTest {

    /** In-memory PetStorage for testing */
    private class FakePetStorage : PetStorage {
        var savedPet: Pet? = null

        override fun save(pet: Pet) {
            savedPet = pet
        }

        override fun load(): Pet? = savedPet

        override fun reset() {
            savedPet = null
        }
    }

    @Test
    fun `init with no saved pet creates new egg`() {
        val storage = FakePetStorage()
        assertNull(storage.load())
        val pet = GameEngine.createNewPet()
        storage.save(pet)
        assertEquals(PetStage.EGG, storage.load()!!.stage)
        assertEquals(PetMood.NORMAL, storage.load()!!.mood)
    }

    @Test
    fun `init with saved pet loads and updates`() {
        val storage = FakePetStorage()
        val now = System.currentTimeMillis()
        val oldPet = Pet(
            stage = PetStage.BABY,
            stats = PetStats(hunger = 80, happiness = 80, cleanliness = 80, energy = 80),
            lastUpdateTime = now - 2 * 60 * 60 * 1000 // 2 hours ago
        )
        storage.save(oldPet)

        val loaded = storage.load()!!
        val updated = GameEngine.update(loaded)
        storage.save(updated)

        assertTrue(updated.stats.hunger < 80)
        assertTrue(updated.stats.happiness < 80)
    }

    @Test
    fun `feed updates pet and saves`() {
        val storage = FakePetStorage()
        val pet = GameEngine.createNewPet().copy(stage = PetStage.BABY)
        val fed = GameEngine.feed(pet, FoodItem.RICE)
        storage.save(fed)

        assertEquals(80, storage.load()!!.stats.hunger) // 50 + 30
        assertEquals(55, storage.load()!!.stats.happiness) // 50 + 5
    }

    @Test
    fun `play updates pet and saves`() {
        val storage = FakePetStorage()
        val pet = GameEngine.createNewPet().copy(stage = PetStage.BABY)
        val played = GameEngine.play(pet)
        storage.save(played)

        assertEquals(70, storage.load()!!.stats.happiness) // 50 + 20
        assertEquals(90, storage.load()!!.stats.energy) // 100 - 10
    }

    @Test
    fun `clean updates pet and saves`() {
        val storage = FakePetStorage()
        val pet = GameEngine.createNewPet().copy(
            stage = PetStage.BABY,
            stats = PetStats(hunger = 50, happiness = 50, cleanliness = 30, energy = 100)
        )
        val cleaned = GameEngine.clean(pet)
        storage.save(cleaned)

        assertEquals(100, storage.load()!!.stats.cleanliness)
    }

    @Test
    fun `sleep sets mood and saves`() {
        val storage = FakePetStorage()
        val pet = GameEngine.createNewPet().copy(stage = PetStage.BABY)
        val sleeping = GameEngine.sleep(pet)
        storage.save(sleeping)

        assertEquals(PetMood.SLEEPING, storage.load()!!.mood)
    }

    @Test
    fun `giveMedicine cures and saves`() {
        val storage = FakePetStorage()
        val pet = GameEngine.createNewPet().copy(
            stage = PetStage.BABY,
            mood = PetMood.SICK,
            sickSince = System.currentTimeMillis()
        )
        val cured = GameEngine.giveMedicine(pet)
        storage.save(cured)

        assertEquals(PetMood.NORMAL, storage.load()!!.mood)
        assertNull(storage.load()!!.sickSince)
    }

    @Test
    fun `startNewGame resets storage and creates egg`() {
        val storage = FakePetStorage()
        storage.save(GameEngine.createNewPet().copy(stage = PetStage.ADULT))
        assertEquals(PetStage.ADULT, storage.load()!!.stage)

        storage.reset()
        assertNull(storage.load())

        val newPet = GameEngine.createNewPet("Buddy")
        storage.save(newPet)
        assertEquals("Buddy", storage.load()!!.name)
        assertEquals(PetStage.EGG, storage.load()!!.stage)
    }

    @Test
    fun `onResume recalculates decay`() {
        val now = System.currentTimeMillis()
        val pet = GameEngine.createNewPet().copy(
            stage = PetStage.BABY,
            stats = PetStats(hunger = 50, happiness = 50, cleanliness = 50, energy = 50),
            lastUpdateTime = now - 4 * 60 * 60 * 1000 // 4 hours ago
        )
        val updated = GameEngine.update(pet, now)

        assertTrue(updated.stats.hunger < 50)
        assertTrue(updated.stats.happiness < 50)
        assertTrue(updated.stats.cleanliness < 50)
        assertTrue(updated.stats.energy < 50)
    }

    @Test
    fun `full lifecycle flow`() {
        val storage = FakePetStorage()

        // Start new game
        val egg = GameEngine.createNewPet("Tama")
        storage.save(egg)
        assertEquals(PetStage.EGG, storage.load()!!.stage)

        // Simulate evolution
        val now = System.currentTimeMillis()
        val aged = egg.copy(birthTime = now - 2 * 60 * 60 * 1000, lastUpdateTime = now - 1000)
        val evolved = GameEngine.update(aged, now)
        storage.save(evolved)
        assertEquals(PetStage.BABY, storage.load()!!.stage)

        // Feed
        val fed = GameEngine.feed(evolved, FoodItem.CAKE)
        storage.save(fed)
        assertTrue(storage.load()!!.stats.hunger > evolved.stats.hunger)

        // Reset
        storage.reset()
        assertNull(storage.load())
    }
}
