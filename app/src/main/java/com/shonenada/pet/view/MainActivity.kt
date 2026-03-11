package com.shonenada.pet.view

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.shonenada.pet.R
import com.shonenada.pet.model.PetMood
import com.shonenada.pet.viewmodel.GameViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: GameViewModel
    private lateinit var gameView: PetGameView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        gameView = findViewById(R.id.petGameView)
        viewModel = ViewModelProvider(this)[GameViewModel::class.java]

        // Observe pet state changes
        viewModel.pet.observe(this) { pet ->
            val screen = if (pet.mood == PetMood.DEAD) {
                GameScreen.DEATH
            } else {
                gameView.currentScreen()
            }
            gameView.setState(pet, screen)
        }

        // Handle menu actions
        gameView.onMenuAction = { action ->
            when (action) {
                MenuAction.FEED -> gameView.setScreen(GameScreen.FEED_SELECT)
                MenuAction.PLAY -> {
                    gameView.startPlayGame()
                }
                MenuAction.CLEAN -> {
                    gameView.showCleaningAnimation()
                    viewModel.clean()
                    gameView.setScreen(GameScreen.MAIN)
                }
                MenuAction.SLEEP -> {
                    val pet = viewModel.pet.value
                    if (pet?.mood == PetMood.SLEEPING) {
                        viewModel.wake()
                    } else {
                        viewModel.sleep()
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
            gameView.showEatingAnimation()
        }

        // Handle play mini-game result
        gameView.onPlayResult = { hits, rounds ->
            // More hits = more happiness: 10 per hit, 5 base for participating
            val bonus = 5 + hits * 10
            viewModel.play(bonus)
        }

        // Handle new game from death screen
        gameView.onNewGame = {
            viewModel.startNewGame()
            gameView.setScreen(GameScreen.MAIN)
        }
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
