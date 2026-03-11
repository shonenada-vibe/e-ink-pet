package com.shonenada.pet.model

data class PetStats(
    val hunger: Int = 50,
    val happiness: Int = 50,
    val cleanliness: Int = 100,
    val energy: Int = 100
) {
    init {
        require(hunger in 0..100) { "hunger must be 0-100" }
        require(happiness in 0..100) { "happiness must be 0-100" }
        require(cleanliness in 0..100) { "cleanliness must be 0-100" }
        require(energy in 0..100) { "energy must be 0-100" }
    }
}
