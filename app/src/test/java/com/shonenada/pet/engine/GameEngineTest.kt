package com.shonenada.pet.engine

import com.shonenada.pet.model.*
import org.junit.Assert.*
import org.junit.Test

class GameEngineTest {

    @Test
    fun `createNewPet returns egg with default stats`() {
        val pet = GameEngine.createNewPet("Tama")
        assertEquals("Tama", pet.name)
        assertEquals(PetStage.EGG, pet.stage)
        assertEquals(PetMood.NORMAL, pet.mood)
        assertEquals(0L, pet.coins)
        assertEquals(50, pet.stats.hunger)
        assertEquals(50, pet.stats.happiness)
        assertEquals(100, pet.stats.cleanliness)
        assertEquals(100, pet.stats.energy)
    }

    @Test
    fun `feed increases hunger and happiness`() {
        val pet = GameEngine.createNewPet().copy(stage = PetStage.BABY)
        val fed = GameEngine.feed(pet, FoodItem.RICE)
        assertEquals(80, fed.stats.hunger)  // 50 + 30
        assertEquals(55, fed.stats.happiness) // 50 + 5
        assertEquals(5L, fed.coins)
    }

    @Test
    fun `feed does nothing for egg`() {
        val pet = GameEngine.createNewPet()
        val fed = GameEngine.feed(pet, FoodItem.RICE)
        assertEquals(pet.stats, fed.stats)
    }

    @Test
    fun `feed does nothing when dead`() {
        val pet = GameEngine.createNewPet().copy(stage = PetStage.ADULT, mood = PetMood.DEAD)
        val fed = GameEngine.feed(pet, FoodItem.RICE)
        assertEquals(pet.stats, fed.stats)
    }

    @Test
    fun `play increases happiness and decreases energy`() {
        val pet = GameEngine.createNewPet().copy(stage = PetStage.BABY)
        val played = GameEngine.play(pet)
        assertEquals(70, played.stats.happiness) // 50 + 20
        assertEquals(90, played.stats.energy)    // 100 - 10
        assertEquals(10L, played.coins)
    }

    @Test
    fun `clean sets cleanliness to 100`() {
        val pet = GameEngine.createNewPet().copy(
            stats = PetStats(hunger = 50, happiness = 50, cleanliness = 30, energy = 100)
        )
        val cleaned = GameEngine.clean(pet)
        assertEquals(100, cleaned.stats.cleanliness)
        assertEquals(0L, cleaned.coins)
    }

    @Test
    fun `sleep sets mood to SLEEPING`() {
        val pet = GameEngine.createNewPet().copy(stage = PetStage.BABY)
        val sleeping = GameEngine.sleep(pet)
        assertEquals(PetMood.SLEEPING, sleeping.mood)
    }

    @Test
    fun `wake sets mood back to NORMAL`() {
        val pet = GameEngine.createNewPet().copy(stage = PetStage.BABY, mood = PetMood.SLEEPING)
        val awake = GameEngine.wake(pet)
        assertEquals(PetMood.NORMAL, awake.mood)
    }

    @Test
    fun `giveMedicine cures sickness`() {
        val pet = GameEngine.createNewPet().copy(
            stage = PetStage.BABY,
            mood = PetMood.SICK,
            sickSince = System.currentTimeMillis()
        )
        val cured = GameEngine.giveMedicine(pet)
        assertEquals(PetMood.NORMAL, cured.mood)
        assertNull(cured.sickSince)
        assertEquals(20L, cured.coins)
    }

    @Test
    fun `stats are clamped to 0-100`() {
        val pet = GameEngine.createNewPet().copy(
            stage = PetStage.BABY,
            stats = PetStats(hunger = 95, happiness = 95, cleanliness = 100, energy = 100)
        )
        val fed = GameEngine.feed(pet, FoodItem.RICE)
        assertEquals(100, fed.stats.hunger) // 95 + 30 clamped to 100
    }

    @Test
    fun `update decays stats over time`() {
        val now = System.currentTimeMillis()
        val twoHoursAgo = now - 2 * 60 * 60 * 1000

        val pet = GameEngine.createNewPet().copy(
            stage = PetStage.BABY,
            lastUpdateTime = twoHoursAgo
        )
        val updated = GameEngine.update(pet, now)

        assertTrue(updated.stats.hunger < pet.stats.hunger)
        assertTrue(updated.stats.happiness < pet.stats.happiness)
        assertTrue(updated.stats.cleanliness < pet.stats.cleanliness)
        assertTrue(updated.stats.energy < pet.stats.energy)
    }

    @Test
    fun `update evolves egg to baby after 1 hour`() {
        val now = System.currentTimeMillis()
        val pet = GameEngine.createNewPet().copy(
            birthTime = now - 2 * 60 * 60 * 1000, // 2 hours ago
            lastUpdateTime = now - 1000 // 1 second ago, so update doesn't short-circuit
        )
        val updated = GameEngine.update(pet, now)
        assertEquals(PetStage.BABY, updated.stage)
    }

    @Test
    fun `feed clamps hunger to 100`() {
        val pet = GameEngine.createNewPet().copy(
            stage = PetStage.BABY,
            stats = PetStats(hunger = 90, happiness = 50, cleanliness = 100, energy = 100)
        )
        val fed = GameEngine.feed(pet, FoodItem.RICE) // +30
        assertEquals(100, fed.stats.hunger)
    }

    @Test
    fun `play does nothing for egg`() {
        val pet = GameEngine.createNewPet()
        val played = GameEngine.play(pet)
        assertEquals(pet.stats, played.stats)
    }

    @Test
    fun `play does nothing when dead`() {
        val pet = GameEngine.createNewPet().copy(stage = PetStage.ADULT, mood = PetMood.DEAD)
        val played = GameEngine.play(pet)
        assertEquals(pet.stats, played.stats)
    }

    @Test
    fun `play does nothing when sleeping`() {
        val pet = GameEngine.createNewPet().copy(stage = PetStage.BABY, mood = PetMood.SLEEPING)
        val played = GameEngine.play(pet)
        assertEquals(pet.stats, played.stats)
    }

    @Test
    fun `feed does nothing when sleeping`() {
        val pet = GameEngine.createNewPet().copy(stage = PetStage.BABY, mood = PetMood.SLEEPING)
        val fed = GameEngine.feed(pet, FoodItem.RICE)
        assertEquals(pet.stats, fed.stats)
    }

    @Test
    fun `clean does nothing when dead`() {
        val pet = GameEngine.createNewPet().copy(mood = PetMood.DEAD, coins = 12L)
        val cleaned = GameEngine.clean(pet)
        assertEquals(pet.stats, cleaned.stats)
        assertEquals(12L, cleaned.coins)
    }

    @Test
    fun `clean does nothing when sleeping`() {
        val pet = GameEngine.createNewPet().copy(mood = PetMood.SLEEPING, coins = 8L)
        val cleaned = GameEngine.clean(pet)
        assertEquals(pet.stats, cleaned.stats)
        assertEquals(8L, cleaned.coins)
    }

    @Test
    fun `sleep does nothing for egg`() {
        val pet = GameEngine.createNewPet()
        val sleeping = GameEngine.sleep(pet)
        assertEquals(PetMood.NORMAL, sleeping.mood)
    }

    @Test
    fun `sleep does nothing when dead`() {
        val pet = GameEngine.createNewPet().copy(stage = PetStage.BABY, mood = PetMood.DEAD)
        val sleeping = GameEngine.sleep(pet)
        assertEquals(PetMood.DEAD, sleeping.mood)
    }

    @Test
    fun `giveMedicine does nothing when not sick`() {
        val pet = GameEngine.createNewPet().copy(stage = PetStage.BABY, mood = PetMood.NORMAL, coins = 4L)
        val result = GameEngine.giveMedicine(pet)
        assertEquals(PetMood.NORMAL, result.mood)
        assertEquals(4L, result.coins)
    }

    @Test
    fun `update does nothing when dead`() {
        val now = System.currentTimeMillis()
        val pet = GameEngine.createNewPet().copy(mood = PetMood.DEAD, lastUpdateTime = now - 3600000)
        val updated = GameEngine.update(pet, now)
        assertEquals(PetMood.DEAD, updated.mood)
        assertEquals(pet.stats, updated.stats)
    }

    @Test
    fun `update recovers energy while sleeping`() {
        val now = System.currentTimeMillis()
        val pet = GameEngine.createNewPet().copy(
            stage = PetStage.BABY,
            mood = PetMood.SLEEPING,
            stats = PetStats(hunger = 80, happiness = 80, cleanliness = 80, energy = 50),
            birthTime = now - 3 * 60 * 60 * 1000,
            lastUpdateTime = now - 2 * 60 * 60 * 1000 // 2 hours ago
        )
        val updated = GameEngine.update(pet, now)
        assertTrue(updated.stats.energy > 50) // energy should recover
        assertEquals(120L, updated.coins)
    }

    @Test
    fun `update auto-wakes pet when energy reaches 100`() {
        val now = System.currentTimeMillis()
        val pet = GameEngine.createNewPet().copy(
            stage = PetStage.BABY,
            mood = PetMood.SLEEPING,
            stats = PetStats(hunger = 80, happiness = 80, cleanliness = 80, energy = 90),
            lastUpdateTime = now - 2 * 60 * 60 * 1000 // 2 hours = +40 energy
        )
        val updated = GameEngine.update(pet, now)
        assertEquals(100, updated.stats.energy)
        assertNotEquals(PetMood.SLEEPING, updated.mood)
    }

    @Test
    fun `update decays stats to zero but not below`() {
        val now = System.currentTimeMillis()
        val pet = GameEngine.createNewPet().copy(
            stage = PetStage.BABY,
            stats = PetStats(hunger = 5, happiness = 5, cleanliness = 5, energy = 5),
            lastUpdateTime = now - 24 * 60 * 60 * 1000 // 24 hours ago
        )
        val updated = GameEngine.update(pet, now)
        assertEquals(0, updated.stats.hunger)
        assertEquals(0, updated.stats.happiness)
        assertEquals(0, updated.stats.cleanliness)
        assertEquals(0, updated.stats.energy)
    }

    @Test
    fun `update sets happy mood when stats are high`() {
        val now = System.currentTimeMillis()
        val pet = GameEngine.createNewPet().copy(
            stage = PetStage.BABY,
            stats = PetStats(hunger = 90, happiness = 90, cleanliness = 90, energy = 90),
            lastUpdateTime = now - 1000 // 1 second ago, minimal decay
        )
        val updated = GameEngine.update(pet, now)
        assertEquals(PetMood.HAPPY, updated.mood)
    }

    @Test
    fun `feed with each food item changes stats correctly`() {
        val pet = GameEngine.createNewPet().copy(
            stage = PetStage.BABY,
            stats = PetStats(hunger = 0, happiness = 0, cleanliness = 100, energy = 100)
        )

        val fedBread = GameEngine.feed(pet, FoodItem.BREAD)
        assertEquals(20, fedBread.stats.hunger)
        assertEquals(5, fedBread.stats.happiness)

        val fedCake = GameEngine.feed(pet, FoodItem.CAKE)
        assertEquals(15, fedCake.stats.hunger)
        assertEquals(20, fedCake.stats.happiness)

        val fedSnack = GameEngine.feed(pet, FoodItem.SNACK)
        assertEquals(10, fedSnack.stats.hunger)
        assertEquals(15, fedSnack.stats.happiness)
    }

    // --- Lifecycle tests (task 004) ---

    @Test
    fun `evolution baby to child after 1 day`() {
        val now = System.currentTimeMillis()
        val pet = GameEngine.createNewPet().copy(
            stage = PetStage.BABY,
            birthTime = now - 2 * 24 * 60 * 60 * 1000L, // 2 days ago
            stats = PetStats(hunger = 100, happiness = 100, cleanliness = 100, energy = 100),
            lastUpdateTime = now - 1000
        )
        val updated = GameEngine.update(pet, now)
        assertEquals(PetStage.CHILD, updated.stage)
    }

    @Test
    fun `evolution child to teen after 3 days`() {
        val now = System.currentTimeMillis()
        val pet = GameEngine.createNewPet().copy(
            stage = PetStage.CHILD,
            birthTime = now - 4 * 24 * 60 * 60 * 1000L, // 4 days ago
            stats = PetStats(hunger = 100, happiness = 100, cleanliness = 100, energy = 100),
            lastUpdateTime = now - 1000
        )
        val updated = GameEngine.update(pet, now)
        assertEquals(PetStage.TEEN, updated.stage)
    }

    @Test
    fun `evolution teen to adult after 7 days`() {
        val now = System.currentTimeMillis()
        val pet = GameEngine.createNewPet().copy(
            stage = PetStage.TEEN,
            birthTime = now - 8 * 24 * 60 * 60 * 1000L, // 8 days ago
            stats = PetStats(hunger = 100, happiness = 100, cleanliness = 100, energy = 100),
            lastUpdateTime = now - 1000
        )
        val updated = GameEngine.update(pet, now)
        assertEquals(PetStage.ADULT, updated.stage)
    }

    @Test
    fun `evolution adult to elder after 30 days`() {
        val now = System.currentTimeMillis()
        val pet = GameEngine.createNewPet().copy(
            stage = PetStage.ADULT,
            birthTime = now - 31 * 24 * 60 * 60 * 1000L, // 31 days ago
            stats = PetStats(hunger = 100, happiness = 100, cleanliness = 100, energy = 100),
            lastUpdateTime = now - 1000
        )
        val updated = GameEngine.update(pet, now)
        assertEquals(PetStage.ELDER, updated.stage)
    }

    @Test
    fun `elder does not evolve further`() {
        val now = System.currentTimeMillis()
        val pet = GameEngine.createNewPet().copy(
            stage = PetStage.ELDER,
            birthTime = now - 365 * 24 * 60 * 60 * 1000L, // 1 year ago
            stats = PetStats(hunger = 100, happiness = 100, cleanliness = 100, energy = 100),
            lastUpdateTime = now - 1000
        )
        val updated = GameEngine.update(pet, now)
        assertEquals(PetStage.ELDER, updated.stage)
    }

    @Test
    fun `no evolution before threshold`() {
        val now = System.currentTimeMillis()
        val pet = GameEngine.createNewPet().copy(
            birthTime = now - 30 * 60 * 1000L, // 30 minutes ago (threshold is 1 hour)
            lastUpdateTime = now - 1000
        )
        val updated = GameEngine.update(pet, now)
        assertEquals(PetStage.EGG, updated.stage)
    }

    @Test
    fun `sickness triggers when stat below 20`() {
        val now = System.currentTimeMillis()
        val pet = GameEngine.createNewPet().copy(
            stage = PetStage.BABY,
            stats = PetStats(hunger = 10, happiness = 50, cleanliness = 50, energy = 50),
            lastUpdateTime = now - 1000
        )
        val updated = GameEngine.update(pet, now)
        assertEquals(PetMood.SICK, updated.mood)
        assertNotNull(updated.sickSince)
    }

    @Test
    fun `sickness does not trigger for egg`() {
        val now = System.currentTimeMillis()
        val pet = GameEngine.createNewPet().copy(
            stats = PetStats(hunger = 10, happiness = 10, cleanliness = 10, energy = 10),
            lastUpdateTime = now - 1000
        )
        val updated = GameEngine.update(pet, now)
        assertNotEquals(PetMood.SICK, updated.mood)
    }

    @Test
    fun `death occurs after 24 hours of sickness`() {
        val now = System.currentTimeMillis()
        val sickTime = now - 25 * 60 * 60 * 1000L // sick for 25 hours
        val pet = GameEngine.createNewPet().copy(
            stage = PetStage.BABY,
            mood = PetMood.SICK,
            sickSince = sickTime,
            stats = PetStats(hunger = 10, happiness = 10, cleanliness = 10, energy = 10),
            lastUpdateTime = now - 1000
        )
        val updated = GameEngine.update(pet, now)
        assertEquals(PetMood.DEAD, updated.mood)
    }

    @Test
    fun `no death before 24 hours of sickness`() {
        val now = System.currentTimeMillis()
        val sickTime = now - 12 * 60 * 60 * 1000L // sick for 12 hours
        val pet = GameEngine.createNewPet().copy(
            stage = PetStage.BABY,
            mood = PetMood.SICK,
            sickSince = sickTime,
            stats = PetStats(hunger = 10, happiness = 10, cleanliness = 10, energy = 10),
            lastUpdateTime = now - 1000
        )
        val updated = GameEngine.update(pet, now)
        assertEquals(PetMood.SICK, updated.mood)
        assertNotEquals(PetMood.DEAD, updated.mood)
    }

    @Test
    fun `medicine cures sickness and clears sickSince`() {
        val pet = GameEngine.createNewPet().copy(
            stage = PetStage.BABY,
            mood = PetMood.SICK,
            sickSince = System.currentTimeMillis() - 3600000
        )
        val cured = GameEngine.giveMedicine(pet)
        assertEquals(PetMood.NORMAL, cured.mood)
        assertNull(cured.sickSince)
        assertEquals(20L, cured.coins)
    }

    @Test
    fun `age calculation is birthTime to currentTime`() {
        val now = System.currentTimeMillis()
        val fiveDaysAgo = now - 5 * 24 * 60 * 60 * 1000L
        val pet = GameEngine.createNewPet().copy(birthTime = fiveDaysAgo)
        val ageMs = now - pet.birthTime
        assertEquals(5 * 24 * 60 * 60 * 1000L, ageMs)
    }

    @Test
    fun `sickness preserves existing sickSince`() {
        val now = System.currentTimeMillis()
        val originalSickTime = now - 5 * 60 * 60 * 1000L // 5 hours ago
        val pet = GameEngine.createNewPet().copy(
            stage = PetStage.BABY,
            mood = PetMood.NORMAL,
            sickSince = originalSickTime,
            stats = PetStats(hunger = 10, happiness = 50, cleanliness = 50, energy = 50),
            lastUpdateTime = now - 1000
        )
        val updated = GameEngine.update(pet, now)
        assertEquals(PetMood.SICK, updated.mood)
        assertEquals(originalSickTime, updated.sickSince)
    }

    @Test
    fun `stage multipliers match task definition`() {
        assertEquals(0.0, GameEngine.stageCoinMultiplier(PetStage.EGG), 0.0)
        assertEquals(1.0, GameEngine.stageCoinMultiplier(PetStage.BABY), 0.0)
        assertEquals(1.5, GameEngine.stageCoinMultiplier(PetStage.CHILD), 0.0)
        assertEquals(2.0, GameEngine.stageCoinMultiplier(PetStage.TEEN), 0.0)
        assertEquals(3.0, GameEngine.stageCoinMultiplier(PetStage.ADULT), 0.0)
        assertEquals(5.0, GameEngine.stageCoinMultiplier(PetStage.ELDER), 0.0)
    }

    @Test
    fun `action coin rewards apply stage multiplier`() {
        val child = GameEngine.createNewPet().copy(stage = PetStage.CHILD)
        val adult = GameEngine.createNewPet().copy(stage = PetStage.ADULT)
        val elderSick = GameEngine.createNewPet().copy(stage = PetStage.ELDER, mood = PetMood.SICK, sickSince = 1L)

        assertEquals(7L, GameEngine.feed(child, FoodItem.RICE).coins)
        assertEquals(30L, GameEngine.play(adult).coins)
        assertEquals(100L, GameEngine.giveMedicine(elderSick).coins)
    }

    @Test
    fun `passive coins accumulate per minute while alive`() {
        val now = System.currentTimeMillis()
        val pet = GameEngine.createNewPet().copy(
            stage = PetStage.BABY,
            mood = PetMood.NORMAL,
            birthTime = now - 2 * 60 * 60 * 1000L,
            lastUpdateTime = now - 10 * 60 * 1000L
        )

        val updated = GameEngine.update(pet, now)
        assertEquals(10L, updated.coins)
    }

    @Test
    fun `passive coins use stage specific multiplier`() {
        val now = System.currentTimeMillis()
        val pet = GameEngine.createNewPet().copy(
            stage = PetStage.ADULT,
            birthTime = now - 10 * 24 * 60 * 60 * 1000L,
            lastUpdateTime = now - 5 * 60 * 1000L
        )

        val updated = GameEngine.update(pet, now)
        assertEquals(15L, updated.coins)
    }

    @Test
    fun `passive coins honor stage changes across elapsed time`() {
        val birthTime = 0L
        val pet = Pet(
            stage = PetStage.BABY,
            birthTime = birthTime,
            lastUpdateTime = birthTime + 23 * 60 * 60 * 1000L,
            coins = 0L
        )

        val currentTime = birthTime + 25 * 60 * 60 * 1000L
        val passiveCoins = GameEngine.calculatePassiveCoins(pet, currentTime)

        // 1 hour as BABY => 60, 1 hour as CHILD => floor(60 * 1.5) = 90
        assertEquals(150L, passiveCoins)
    }

    @Test
    fun `passive coins do not accrue when sick or dead`() {
        val now = System.currentTimeMillis()
        val sickPet = GameEngine.createNewPet().copy(
            stage = PetStage.BABY,
            mood = PetMood.SICK,
            lastUpdateTime = now - 60 * 60 * 1000L
        )
        val deadPet = GameEngine.createNewPet().copy(
            stage = PetStage.ADULT,
            mood = PetMood.DEAD,
            lastUpdateTime = now - 60 * 60 * 1000L
        )

        assertEquals(0L, GameEngine.calculatePassiveCoins(sickPet, now))
        assertEquals(0L, GameEngine.calculatePassiveCoins(deadPet, now))
    }
}
