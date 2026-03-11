package com.shonenada.pet.view

import android.app.AlertDialog
import android.os.Bundle
import android.widget.EditText
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.shonenada.pet.R
import com.shonenada.pet.animation.AnimationTrigger
import com.shonenada.pet.model.PetMood
import com.shonenada.pet.util.PetCheckWorker
import com.shonenada.pet.viewmodel.GameViewModel
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: GameViewModel
    private lateinit var gameView: PetGameView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        gameView = findViewById(R.id.petGameView)
        viewModel = ViewModelProvider(this)[GameViewModel::class.java]

        // Show title screen on first launch
        val prefs = getSharedPreferences("digital_pet_settings", MODE_PRIVATE)
        val isFirstLaunch = !prefs.getBoolean("has_launched_before", false)
        if (isFirstLaunch) {
            gameView.setScreen(GameScreen.TITLE)
            prefs.edit().putBoolean("has_launched_before", true).apply()
        }

        // Observe pet state changes
        viewModel.pet.observe(this) { pet ->
            val screen = if (pet.mood == PetMood.DEAD) {
                GameScreen.DEATH
            } else {
                gameView.currentScreen()
            }
            gameView.setState(pet, screen)
        }

        // Handle back button: return to main screen from sub-screens
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                when (gameView.currentScreen()) {
                    GameScreen.FEED_SELECT,
                    GameScreen.STATUS,
                    GameScreen.PLAYING,
                    GameScreen.SETTINGS -> gameView.setScreen(GameScreen.MAIN)
                    GameScreen.TITLE -> gameView.setScreen(GameScreen.MAIN)
                    else -> {
                        isEnabled = false
                        onBackPressedDispatcher.onBackPressed()
                    }
                }
            }
        })

        // Handle menu actions
        gameView.onMenuAction = { action ->
            when (action) {
                MenuAction.FEED -> gameView.setScreen(GameScreen.FEED_SELECT)
                MenuAction.PLAY -> {
                    gameView.startPlayGame()
                }
                MenuAction.CLEAN -> {
                    viewModel.clean()
                    gameView.setScreen(GameScreen.MAIN)
                    gameView.playTriggeredAnimation(AnimationTrigger.CLEAN)
                }
                MenuAction.SLEEP -> {
                    val pet = viewModel.pet.value
                    if (pet?.mood == PetMood.SLEEPING) {
                        viewModel.wake()
                    } else {
                        viewModel.sleep()
                        gameView.playTriggeredAnimation(AnimationTrigger.SLEEP)
                    }
                }
                MenuAction.STATUS -> gameView.setScreen(GameScreen.STATUS)
                MenuAction.SETTINGS -> gameView.setScreen(GameScreen.SETTINGS)
            }
        }

        // Handle food selection
        gameView.onFoodSelected = { food ->
            viewModel.feed(food)
            gameView.setScreen(GameScreen.MAIN)
            gameView.playTriggeredAnimation(AnimationTrigger.FEED)
        }

        // Handle play mini-game result
        gameView.onPlayResult = { hits, _ ->
            // More hits = more happiness: 10 per hit, 5 base for participating
            val bonus = 5 + hits * 10
            viewModel.play(bonus)
        }

        // Handle new game from death screen
        gameView.onNewGame = {
            viewModel.startNewGame()
            gameView.setScreen(GameScreen.MAIN)
        }

        // Handle settings actions
        gameView.onSettingsAction = { action ->
            when (action) {
                SettingsAction.EDIT_NAME -> showEditNameDialog()
                SettingsAction.RESET_GAME -> showResetConfirmation()
                else -> {}
            }
        }

        // Schedule periodic pet check notifications
        schedulePetCheckWork()
    }

    private fun schedulePetCheckWork() {
        val request = PeriodicWorkRequestBuilder<PetCheckWorker>(2, TimeUnit.HOURS)
            .build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            PetCheckWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    private fun showEditNameDialog() {
        val input = EditText(this).apply {
            setText(viewModel.pet.value?.name ?: "Pet")
            selectAll()
        }
        AlertDialog.Builder(this)
            .setTitle("Pet Name")
            .setView(input)
            .setPositiveButton("OK") { _, _ ->
                val name = input.text.toString().trim()
                if (name.isNotEmpty()) {
                    viewModel.renamePet(name)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showResetConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Reset Game")
            .setMessage("Start a new game? Your current pet will be lost.")
            .setPositiveButton("Reset") { _, _ ->
                viewModel.startNewGame()
                gameView.setScreen(GameScreen.MAIN)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        viewModel.onResume()
    }

    override fun onPause() {
        super.onPause()
        viewModel.savePet()
    }
}
