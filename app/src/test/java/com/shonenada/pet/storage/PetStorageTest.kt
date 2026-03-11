package com.shonenada.pet.storage

import com.google.gson.Gson
import com.shonenada.pet.model.Pet
import com.shonenada.pet.model.PetMood
import com.shonenada.pet.model.PetStage
import com.shonenada.pet.model.PetStats
import org.junit.Assert.*
import org.junit.Test

class PetStorageTest {

    private val gson = Gson()

    @Test
    fun `round-trip default pet`() {
        val pet = Pet()
        val json = gson.toJson(pet)
        val restored = gson.fromJson(json, Pet::class.java)
        assertEquals(pet, restored)
    }

    @Test
    fun `round-trip pet with all fields set`() {
        val pet = Pet(
            name = "Buddy",
            stage = PetStage.TEEN,
            mood = PetMood.HAPPY,
            stats = PetStats(hunger = 75, happiness = 60, cleanliness = 90, energy = 40),
            coins = 321L,
            birthTime = 1000000L,
            lastUpdateTime = 2000000L,
            sickSince = null
        )
        val json = gson.toJson(pet)
        val restored = gson.fromJson(json, Pet::class.java)
        assertEquals(pet, restored)
    }

    @Test
    fun `round-trip pet with sickSince`() {
        val pet = Pet(
            name = "Sicky",
            stage = PetStage.ADULT,
            mood = PetMood.SICK,
            stats = PetStats(hunger = 10, happiness = 20, cleanliness = 30, energy = 15),
            coins = 999L,
            birthTime = 500000L,
            lastUpdateTime = 900000L,
            sickSince = 800000L
        )
        val json = gson.toJson(pet)
        val restored = gson.fromJson(json, Pet::class.java)
        assertEquals(pet, restored)
        assertEquals(800000L, restored.sickSince)
    }

    @Test
    fun `round-trip dead pet`() {
        val pet = Pet(
            name = "RIP",
            stage = PetStage.ELDER,
            mood = PetMood.DEAD,
            stats = PetStats(hunger = 0, happiness = 0, cleanliness = 0, energy = 0),
            coins = 12345L,
            birthTime = 100L,
            lastUpdateTime = 999999L,
            sickSince = 500L
        )
        val json = gson.toJson(pet)
        val restored = gson.fromJson(json, Pet::class.java)
        assertEquals(pet, restored)
        assertEquals(PetMood.DEAD, restored.mood)
    }

    @Test
    fun `round-trip preserves all stat values`() {
        val stats = PetStats(hunger = 0, happiness = 100, cleanliness = 50, energy = 73)
        val pet = Pet(stats = stats, coins = 77L)
        val json = gson.toJson(pet)
        val restored = gson.fromJson(json, Pet::class.java)
        assertEquals(0, restored.stats.hunger)
        assertEquals(100, restored.stats.happiness)
        assertEquals(50, restored.stats.cleanliness)
        assertEquals(73, restored.stats.energy)
        assertEquals(77L, restored.coins)
    }

    @Test
    fun `round-trip preserves all stages`() {
        for (stage in PetStage.values()) {
            val pet = Pet(stage = stage)
            val json = gson.toJson(pet)
            val restored = gson.fromJson(json, Pet::class.java)
            assertEquals(stage, restored.stage)
        }
    }

    @Test
    fun `round-trip preserves all moods`() {
        for (mood in PetMood.values()) {
            val pet = Pet(mood = mood)
            val json = gson.toJson(pet)
            val restored = gson.fromJson(json, Pet::class.java)
            assertEquals(mood, restored.mood)
        }
    }

    @Test
    fun `invalid json returns null via fromJson`() {
        val result = try {
            gson.fromJson("not valid json{{{", Pet::class.java)
        } catch (e: Exception) {
            null
        }
        assertNull(result)
    }

    @Test
    fun `missing coins field defaults to zero during restore`() {
        val legacyJson = """
            {
              "name":"Legacy",
              "stage":"BABY",
              "mood":"NORMAL",
              "stats":{"hunger":50,"happiness":50,"cleanliness":100,"energy":100},
              "birthTime":1000,
              "lastUpdateTime":2000,
              "sickSince":null
            }
        """.trimIndent()

        val restored = gson.fromJson(legacyJson, Pet::class.java)
        assertEquals(0L, restored.coins)
        assertEquals("Legacy", restored.name)
    }
}
