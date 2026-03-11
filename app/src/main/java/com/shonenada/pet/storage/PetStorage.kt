package com.shonenada.pet.storage

import com.shonenada.pet.model.Pet

interface PetStorage {
    fun save(pet: Pet)
    fun load(): Pet?
    fun reset()
}
