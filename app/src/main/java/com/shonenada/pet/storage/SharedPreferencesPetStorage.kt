package com.shonenada.pet.storage

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.shonenada.pet.model.Pet

class SharedPreferencesPetStorage(context: Context) : PetStorage {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()

    override fun save(pet: Pet) {
        prefs.edit()
            .putString(KEY_PET, gson.toJson(pet))
            .apply()
    }

    override fun load(): Pet? {
        val json = prefs.getString(KEY_PET, null) ?: return null
        return try {
            gson.fromJson(json, Pet::class.java)
        } catch (e: Exception) {
            null
        }
    }

    override fun reset() {
        prefs.edit().remove(KEY_PET).apply()
    }

    companion object {
        private const val PREFS_NAME = "digital_pet"
        private const val KEY_PET = "pet_state"
    }
}
