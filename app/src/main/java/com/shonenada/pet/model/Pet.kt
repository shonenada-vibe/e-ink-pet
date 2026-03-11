package com.shonenada.pet.model

data class Pet(
    val name: String = "Pet",
    val stage: PetStage = PetStage.EGG,
    val mood: PetMood = PetMood.NORMAL,
    val stats: PetStats = PetStats(),
    val coins: Long = 0L,
    val birthTime: Long = System.currentTimeMillis(),
    val lastUpdateTime: Long = System.currentTimeMillis(),
    val sickSince: Long? = null
)
