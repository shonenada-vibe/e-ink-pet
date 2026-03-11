package com.shonenada.pet.model

enum class FoodItem(val displayName: String, val hungerRestore: Int, val happinessBonus: Int) {
    RICE("Rice", 30, 5),
    BREAD("Bread", 20, 5),
    CAKE("Cake", 15, 20),
    SNACK("Snack", 10, 15)
}
