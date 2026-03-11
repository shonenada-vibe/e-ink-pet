package com.shonenada.pet.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.shonenada.pet.engine.GameEngine
import com.shonenada.pet.model.FoodItem
import com.shonenada.pet.model.Pet
import com.shonenada.pet.model.PetMood
import com.shonenada.pet.storage.PetStorage
import com.shonenada.pet.storage.SharedPreferencesPetStorage

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val storage: PetStorage = SharedPreferencesPetStorage(application)

    private val _pet = MutableLiveData<Pet>()
    val pet: LiveData<Pet> = _pet

    init {
        val saved = storage.load()
        if (saved != null) {
            // Catch up on stat decay since last save
            _pet.value = GameEngine.update(saved)
        } else {
            _pet.value = GameEngine.createNewPet()
        }
        save()
    }

    fun feed(food: FoodItem) {
        _pet.value?.let {
            _pet.value = GameEngine.feed(it, food)
            save()
        }
    }

    fun play(happinessBonus: Int = 20) {
        _pet.value?.let {
            _pet.value = GameEngine.play(it, happinessBonus)
            save()
        }
    }

    fun clean() {
        _pet.value?.let {
            _pet.value = GameEngine.clean(it)
            save()
        }
    }

    fun sleep() {
        _pet.value?.let {
            _pet.value = GameEngine.sleep(it)
            save()
        }
    }

    fun wake() {
        _pet.value?.let {
            _pet.value = GameEngine.wake(it)
            save()
        }
    }

    fun giveMedicine() {
        _pet.value?.let {
            _pet.value = GameEngine.giveMedicine(it)
            save()
        }
    }

    fun onResume() {
        _pet.value?.let {
            _pet.value = GameEngine.update(it)
            save()
        }
    }

    fun startNewGame(name: String = "Pet") {
        storage.reset()
        _pet.value = GameEngine.createNewPet(name)
        save()
    }

    fun renamePet(name: String) {
        _pet.value?.let {
            _pet.value = it.copy(name = name)
            save()
        }
    }

    fun savePet() {
        save()
    }

    private fun save() {
        _pet.value?.let { storage.save(it) }
    }
}
