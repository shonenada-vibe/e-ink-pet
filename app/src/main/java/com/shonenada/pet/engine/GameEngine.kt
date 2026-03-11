package com.shonenada.pet.engine

import com.shonenada.pet.model.*

object GameEngine {

    // Stat decay rates per hour
    private const val HUNGER_DECAY_PER_HOUR = 5
    private const val HAPPINESS_DECAY_PER_HOUR = 4
    private const val CLEANLINESS_DECAY_PER_HOUR = 3
    private const val ENERGY_DECAY_PER_HOUR = 6

    // Energy recovery rate per hour while sleeping
    private const val ENERGY_RECOVERY_PER_HOUR = 20

    // Coin rewards
    private const val PASSIVE_COINS_PER_MINUTE = 1.0
    private const val FEED_COINS = 5
    private const val PLAY_COINS = 10
    private const val CLEAN_COINS = 3
    private const val MEDICINE_COINS = 20

    // Sickness threshold
    private const val SICK_THRESHOLD = 20

    // Time before sickness causes death (in milliseconds)
    private const val DEATH_DELAY_MS = 24 * 60 * 60 * 1000L // 24 hours

    // Evolution thresholds in milliseconds
    private val EVOLUTION_THRESHOLDS = mapOf(
        PetStage.EGG to 1 * 60 * 60 * 1000L,       // 1 hour
        PetStage.BABY to 24 * 60 * 60 * 1000L,      // 1 day
        PetStage.CHILD to 3 * 24 * 60 * 60 * 1000L, // 3 days
        PetStage.TEEN to 7 * 24 * 60 * 60 * 1000L,  // 7 days
        PetStage.ADULT to 30 * 24 * 60 * 60 * 1000L // 30 days
    )

    fun feed(pet: Pet, food: FoodItem): Pet {
        if (pet.mood == PetMood.DEAD || pet.mood == PetMood.SLEEPING) return pet
        if (pet.stage == PetStage.EGG) return pet

        val newStats = pet.stats.copy(
            hunger = (pet.stats.hunger + food.hungerRestore).coerceIn(0, 100),
            happiness = (pet.stats.happiness + food.happinessBonus).coerceIn(0, 100)
        )
        return pet.copy(
            stats = newStats,
            coins = applyActionReward(pet, FEED_COINS),
            lastUpdateTime = System.currentTimeMillis()
        )
    }

    fun play(pet: Pet, happinessBonus: Int = 20): Pet {
        if (pet.mood == PetMood.DEAD || pet.mood == PetMood.SLEEPING) return pet
        if (pet.stage == PetStage.EGG) return pet

        val newStats = pet.stats.copy(
            happiness = (pet.stats.happiness + happinessBonus).coerceIn(0, 100),
            energy = (pet.stats.energy - 10).coerceIn(0, 100)
        )
        return pet.copy(
            stats = newStats,
            coins = applyActionReward(pet, PLAY_COINS),
            lastUpdateTime = System.currentTimeMillis()
        )
    }

    fun clean(pet: Pet): Pet {
        if (pet.mood == PetMood.DEAD || pet.mood == PetMood.SLEEPING) return pet

        val newStats = pet.stats.copy(cleanliness = 100)
        return pet.copy(
            stats = newStats,
            coins = applyActionReward(pet, CLEAN_COINS),
            lastUpdateTime = System.currentTimeMillis()
        )
    }

    fun sleep(pet: Pet): Pet {
        if (pet.mood == PetMood.DEAD) return pet
        if (pet.stage == PetStage.EGG) return pet

        return pet.copy(mood = PetMood.SLEEPING, lastUpdateTime = System.currentTimeMillis())
    }

    fun wake(pet: Pet): Pet {
        if (pet.mood != PetMood.SLEEPING) return pet

        return pet.copy(
            mood = PetMood.NORMAL,
            lastUpdateTime = System.currentTimeMillis()
        )
    }

    fun giveMedicine(pet: Pet): Pet {
        if (pet.mood != PetMood.SICK) return pet

        return pet.copy(
            mood = PetMood.NORMAL,
            coins = applyActionReward(pet, MEDICINE_COINS),
            sickSince = null,
            lastUpdateTime = System.currentTimeMillis()
        )
    }

    /**
     * Calculate stat decay and state changes based on elapsed real time.
     * Call this on app resume to catch up.
     */
    fun update(pet: Pet, currentTime: Long = System.currentTimeMillis()): Pet {
        if (pet.mood == PetMood.DEAD) return pet

        val elapsedMs = currentTime - pet.lastUpdateTime
        if (elapsedMs <= 0) return pet

        val elapsedHours = elapsedMs / (60.0 * 60 * 1000)

        var newPet = pet

        // Apply stat decay
        val isSleeping = pet.mood == PetMood.SLEEPING
        val newStats = pet.stats.copy(
            hunger = (pet.stats.hunger - (HUNGER_DECAY_PER_HOUR * elapsedHours).toInt()).coerceIn(0, 100),
            happiness = (pet.stats.happiness - (HAPPINESS_DECAY_PER_HOUR * elapsedHours).toInt()).coerceIn(0, 100),
            cleanliness = (pet.stats.cleanliness - (CLEANLINESS_DECAY_PER_HOUR * elapsedHours).toInt()).coerceIn(0, 100),
            energy = if (isSleeping) {
                (pet.stats.energy + (ENERGY_RECOVERY_PER_HOUR * elapsedHours).toInt()).coerceIn(0, 100)
            } else {
                (pet.stats.energy - (ENERGY_DECAY_PER_HOUR * elapsedHours).toInt()).coerceIn(0, 100)
            }
        )
        newPet = newPet.copy(stats = newStats)

        // Auto-wake if energy is full
        if (isSleeping && newStats.energy >= 100) {
            newPet = newPet.copy(mood = PetMood.NORMAL)
        }

        // Check evolution
        newPet = checkEvolution(newPet, currentTime)

        // Check sickness
        newPet = checkSickness(newPet, currentTime)

        // Check death
        newPet = checkDeath(newPet, currentTime)

        // Apply passive income after lifecycle changes so stage-based multipliers
        // reflect the elapsed age window without depending on UI code.
        val passiveCoins = calculatePassiveCoins(pet, currentTime)
        if (passiveCoins > 0) {
            newPet = newPet.copy(coins = newPet.coins + passiveCoins)
        }

        // Update mood based on stats (if not sick/sleeping/dead)
        if (newPet.mood != PetMood.SICK && newPet.mood != PetMood.SLEEPING && newPet.mood != PetMood.DEAD) {
            val avgStat = (newStats.hunger + newStats.happiness + newStats.cleanliness + newStats.energy) / 4
            newPet = newPet.copy(
                mood = when {
                    avgStat >= 70 -> PetMood.HAPPY
                    avgStat >= 40 -> PetMood.NORMAL
                    else -> PetMood.SAD
                }
            )
        }

        return newPet.copy(lastUpdateTime = currentTime)
    }

    private fun checkEvolution(pet: Pet, currentTime: Long): Pet {
        val threshold = EVOLUTION_THRESHOLDS[pet.stage] ?: return pet
        val age = currentTime - pet.birthTime

        if (age >= threshold) {
            val nextStage = when (pet.stage) {
                PetStage.EGG -> PetStage.BABY
                PetStage.BABY -> PetStage.CHILD
                PetStage.CHILD -> PetStage.TEEN
                PetStage.TEEN -> PetStage.ADULT
                PetStage.ADULT -> PetStage.ELDER
                PetStage.ELDER -> return pet
            }
            return pet.copy(stage = nextStage)
        }
        return pet
    }

    private fun checkSickness(pet: Pet, currentTime: Long): Pet {
        if (pet.mood == PetMood.DEAD || pet.mood == PetMood.SICK) return pet
        if (pet.stage == PetStage.EGG) return pet

        val stats = pet.stats
        val isNeglected = stats.hunger < SICK_THRESHOLD ||
                stats.happiness < SICK_THRESHOLD ||
                stats.cleanliness < SICK_THRESHOLD ||
                stats.energy < SICK_THRESHOLD

        return if (isNeglected) {
            pet.copy(mood = PetMood.SICK, sickSince = pet.sickSince ?: currentTime)
        } else {
            pet
        }
    }

    private fun checkDeath(pet: Pet, currentTime: Long): Pet {
        if (pet.mood != PetMood.SICK) return pet
        val sickSince = pet.sickSince ?: return pet

        return if (currentTime - sickSince >= DEATH_DELAY_MS) {
            pet.copy(mood = PetMood.DEAD)
        } else {
            pet
        }
    }

    fun createNewPet(name: String = "Pet"): Pet {
        val now = System.currentTimeMillis()
        return Pet(
            name = name,
            stage = PetStage.EGG,
            mood = PetMood.NORMAL,
            stats = PetStats(),
            coins = 0L,
            birthTime = now,
            lastUpdateTime = now
        )
    }

    fun stageCoinMultiplier(stage: PetStage): Double {
        return when (stage) {
            PetStage.EGG -> 0.0
            PetStage.BABY -> 1.0
            PetStage.CHILD -> 1.5
            PetStage.TEEN -> 2.0
            PetStage.ADULT -> 3.0
            PetStage.ELDER -> 5.0
        }
    }

    fun calculatePassiveCoins(pet: Pet, currentTime: Long = System.currentTimeMillis()): Long {
        if (pet.mood == PetMood.DEAD || pet.mood == PetMood.SICK) return 0L
        if (currentTime <= pet.lastUpdateTime) return 0L

        val stageWindows = listOf(
            PetStage.BABY to (pet.birthTime + EVOLUTION_THRESHOLDS.getValue(PetStage.EGG) to pet.birthTime + EVOLUTION_THRESHOLDS.getValue(PetStage.BABY)),
            PetStage.CHILD to (pet.birthTime + EVOLUTION_THRESHOLDS.getValue(PetStage.BABY) to pet.birthTime + EVOLUTION_THRESHOLDS.getValue(PetStage.CHILD)),
            PetStage.TEEN to (pet.birthTime + EVOLUTION_THRESHOLDS.getValue(PetStage.CHILD) to pet.birthTime + EVOLUTION_THRESHOLDS.getValue(PetStage.TEEN)),
            PetStage.ADULT to (pet.birthTime + EVOLUTION_THRESHOLDS.getValue(PetStage.TEEN) to pet.birthTime + EVOLUTION_THRESHOLDS.getValue(PetStage.ADULT)),
            PetStage.ELDER to (pet.birthTime + EVOLUTION_THRESHOLDS.getValue(PetStage.ADULT) to Long.MAX_VALUE)
        )

        return stageWindows.sumOf { (stage, window) ->
            val overlapStart = maxOf(pet.lastUpdateTime, window.first)
            val overlapEnd = minOf(currentTime, window.second)
            if (overlapEnd <= overlapStart) {
                0L
            } else {
                val elapsedMinutes = (overlapEnd - overlapStart) / (60.0 * 1000.0)
                kotlin.math.floor(elapsedMinutes * PASSIVE_COINS_PER_MINUTE * stageCoinMultiplier(stage)).toLong()
            }
        }
    }

    private fun applyActionReward(pet: Pet, baseCoins: Int): Long {
        val reward = kotlin.math.floor(baseCoins * stageCoinMultiplier(pet.stage)).toLong()
        return pet.coins + reward
    }
}
