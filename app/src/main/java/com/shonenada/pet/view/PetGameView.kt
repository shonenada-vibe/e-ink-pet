package com.shonenada.pet.view

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import com.shonenada.pet.animation.AnimationController
import com.shonenada.pet.animation.AnimationTrigger
import com.shonenada.pet.animation.PetAnimationAction
import com.shonenada.pet.model.FoodItem
import com.shonenada.pet.model.Pet
import com.shonenada.pet.model.PetMood
import com.shonenada.pet.renderer.AnimatedPetFrame
import com.shonenada.pet.renderer.PixelRenderer
import com.shonenada.pet.renderer.SpriteData
import com.shonenada.pet.util.EinkHelper

/**
 * Custom View that renders the entire game using Canvas.
 * Optimized for e-ink: only redraws on state change, pure black and white.
 */
class PetGameView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val renderer = PixelRenderer()
    private val animationController = AnimationController()
    private val ambientLoopSteps = 6
    private val ambientLoopDelayMs = 420L

    private var pet: Pet? = null
    private var currentScreen: GameScreen = GameScreen.MAIN
    private var animationRunnable: Runnable? = null
    private var ambientAnimationRunnable: Runnable? = null

    fun currentScreen(): GameScreen = currentScreen

    // Callback for menu actions
    var onMenuAction: ((MenuAction) -> Unit)? = null
    var onFoodSelected: ((FoodItem) -> Unit)? = null
    var onNewGame: (() -> Unit)? = null
    var onPlayResult: ((hits: Int, rounds: Int) -> Unit)? = null
    var onSettingsAction: ((SettingsAction) -> Unit)? = null

    // Settings state
    private var notificationsEnabled: Boolean = context.getSharedPreferences(
        "digital_pet_settings", Context.MODE_PRIVATE
    ).getBoolean("notifications_enabled", true)

    // Play mini-game state
    private var playRound: Int = 0
    private var playHits: Int = 0
    private var ballX: Float = 0f
    private var ballY: Float = 0f
    private val random = java.util.Random()

    // Layout constants computed in onSizeChanged
    private var pixelSize: Float = 0f
    private var gridWidth: Int = 64
    private var menuIconSize: Float = 0f
    private var menuY: Float = 0f

    // Screen padding to keep content away from edges (e-ink safe area)
    private var padLeft: Float = 0f
    private var padTop: Float = 0f
    private var padRight: Float = 0f
    private var padBottom: Float = 0f
    private var contentWidth: Float = 0f
    private var contentHeight: Float = 0f

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        padLeft = w * 0.04f
        padTop = h * 0.03f
        padRight = w * 0.04f
        padBottom = h * 0.03f
        contentWidth = w - padLeft - padRight
        contentHeight = h - padTop - padBottom

        pixelSize = contentWidth / gridWidth
        menuIconSize = contentWidth / 6f
        menuY = h - padBottom - menuIconSize - pixelSize * 4
    }

    fun setState(pet: Pet, screen: GameScreen = currentScreen) {
        val previousPet = this.pet
        this.pet = pet
        this.currentScreen = screen
        syncAmbientAnimation()
        invalidate()
        scheduleAmbientPulse()

        if (previousPet != null &&
            previousPet.stage != pet.stage &&
            currentScreen == GameScreen.MAIN &&
            pet.mood != PetMood.DEAD &&
            !animationController.isTransientActive()
        ) {
            playActionAnimation(PetAnimationAction.EVOLVE)
        }
    }

    fun setScreen(screen: GameScreen) {
        this.currentScreen = screen
        if (screen == GameScreen.MAIN) {
            syncAmbientAnimation()
            scheduleAmbientPulse()
        } else {
            cancelAmbientPulse()
        }
        invalidate()
    }

    /** Force a full e-ink screen refresh */
    fun forceFullRefresh() {
        EinkHelper.requestFullRefresh(this)
    }

    fun playTriggeredAnimation(trigger: AnimationTrigger) {
        playActionAnimation(AnimationController.actionForTrigger(trigger))
    }

    fun startPlayGame() {
        cancelPendingAnimation()
        playRound = 0
        playHits = 0
        nextBallPosition()
        currentScreen = GameScreen.PLAYING
        invalidate()
    }

    private fun nextBallPosition() {
        val margin = pixelSize * 16
        ballX = margin + random.nextFloat() * (width - margin * 2)
        ballY = padTop + pixelSize * 10 + random.nextFloat() * (height * 0.5f)
    }

    private fun syncAmbientAnimation() {
        val pet = this.pet ?: return
        val ambientAction = AnimationController.ambientActionForPet(pet)
        val frameCount = SpriteData.getAnimationFrames(pet.stage, ambientAction).size
        animationController.syncAmbient(ambientAction, frameCount)
    }

    private fun playActionAnimation(action: PetAnimationAction, frameDelayMs: Long = 180L) {
        val pet = this.pet ?: return
        cancelPendingAnimation()
        cancelAmbientPulse()

        animationController.startTransient(action)
        invalidate()

        val frameCount = SpriteData.getAnimationFrames(pet.stage, action).size
        if (frameCount <= 1) {
            animationController.finishTransient()
            invalidate()
            return
        }

        scheduleNextAnimationFrame(action, frameDelayMs)
    }

    private fun scheduleNextAnimationFrame(action: PetAnimationAction, frameDelayMs: Long) {
        val runnable = Runnable {
            animationRunnable = null
            val pet = this.pet
            val frameCount = pet?.let { SpriteData.getAnimationFrames(it.stage, action).size } ?: 0
            if (frameCount <= 0) {
                animationController.finishTransient()
                invalidate()
                return@Runnable
            }

            val state = animationController.advanceTransient(frameCount)
            invalidate()
            if (animationController.isTransientActive() && state.action == action) {
                scheduleNextAnimationFrame(action, frameDelayMs)
            } else {
                scheduleAmbientPulse()
            }
        }
        animationRunnable = runnable
        postDelayed(runnable, frameDelayMs)
    }

    private fun cancelPendingAnimation() {
        animationRunnable?.let(::removeCallbacks)
        animationRunnable = null
    }

    private fun scheduleAmbientPulse(remainingSteps: Int = ambientLoopSteps) {
        cancelAmbientPulse()
        val pet = this.pet ?: return
        if (currentScreen != GameScreen.MAIN || animationController.isTransientActive()) return

        val ambientAction = AnimationController.ambientActionForPet(pet)
        val frameCount = SpriteData.getAnimationFrames(pet.stage, ambientAction).size
        if (frameCount <= 1 || remainingSteps <= 0) return

        val runnable = Runnable {
            ambientAnimationRunnable = null
            val currentPet = this.pet ?: return@Runnable
            if (currentScreen != GameScreen.MAIN || animationController.isTransientActive()) return@Runnable

            val currentAmbientAction = AnimationController.ambientActionForPet(currentPet)
            val currentFrameCount = SpriteData.getAnimationFrames(currentPet.stage, currentAmbientAction).size
            animationController.syncAmbient(currentAmbientAction, currentFrameCount)
            invalidate()
            scheduleAmbientPulse(remainingSteps - 1)
        }
        ambientAnimationRunnable = runnable
        postDelayed(runnable, ambientLoopDelayMs)
    }

    private fun cancelAmbientPulse() {
        ambientAnimationRunnable?.let(::removeCallbacks)
        ambientAnimationRunnable = null
    }

    private fun currentAnimationFrame(pet: Pet): AnimatedPetFrame {
        val state = animationController.state()
        val frames = SpriteData.getAnimationFrames(pet.stage, state.action)
        val safeIndex = if (frames.isEmpty()) 0 else state.frameIndex % frames.size
        return frames.getOrElse(safeIndex) { AnimatedPetFrame(SpriteData.getPetSprite(pet.stage)) }
    }

    override fun onDetachedFromWindow() {
        cancelPendingAnimation()
        cancelAmbientPulse()
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        renderer.clearScreen(canvas)

        when (currentScreen) {
            GameScreen.TITLE -> drawTitleScreen(canvas)
            else -> {
                val pet = this.pet ?: return
                when (currentScreen) {
                    GameScreen.MAIN -> drawMainScreen(canvas, pet)
                    GameScreen.FEED_SELECT -> drawFeedScreen(canvas)
                    GameScreen.STATUS -> drawStatusScreen(canvas, pet)
                    GameScreen.DEATH -> drawDeathScreen(canvas, pet)
                    GameScreen.PLAYING -> drawPlayScreen(canvas, pet)
                    GameScreen.SETTINGS -> drawSettingsScreen(canvas, pet)
                    else -> Unit
                }
            }
        }
    }

    private fun drawTitleScreen(canvas: Canvas) {
        val sprite = SpriteData.ADULT
        val spriteScale = pixelSize * 2
        val spriteWidth = sprite[0].size * spriteScale
        val spriteHeight = sprite.size * spriteScale
        val spriteX = (width - spriteWidth) / 2f
        val spriteY = height * 0.2f
        renderer.drawSprite(canvas, sprite, spriteX, spriteY, spriteScale)

        val titleSize = pixelSize * 4.5f
        val titleText = "DIGITAL PET"
        val titleWidth = titleText.length * titleSize * 0.6f
        renderer.drawText(canvas, titleText, (width - titleWidth) / 2f, spriteY + spriteHeight + pixelSize * 12, titleSize)

        val promptSize = pixelSize * 2.5f
        val promptText = "TAP TO START"
        val promptWidth = promptText.length * promptSize * 0.6f
        renderer.drawText(canvas, promptText, (width - promptWidth) / 2f, height * 0.75f, promptSize)
    }

    private fun drawMainScreen(canvas: Canvas, pet: Pet) {
        drawStatusBar(canvas, pet)
        drawCoinCounter(canvas, pet)

        val frame = currentAnimationFrame(pet)
        val spriteWidth = frame.sprite[0].size * pixelSize
        val spriteHeight = frame.sprite.size * pixelSize
        val petX = (width - spriteWidth) / 2f
        val petY = (height - spriteHeight) / 2f - pixelSize * 4

        drawAnimatedPetFrame(canvas, frame, petX, petY)

        if (animationController.state().action != PetAnimationAction.BATH && pet.stats.cleanliness < 50) {
            val poopCount = ((50 - pet.stats.cleanliness) / 15 + 1).coerceAtMost(3)
            val poopRandom = java.util.Random(pet.birthTime)
            for (i in 0 until poopCount) {
                val offsetX = (poopRandom.nextFloat() - 0.5f) * pixelSize * 30
                val offsetY = (poopRandom.nextFloat() - 0.3f) * pixelSize * 16
                val poopX = petX + spriteWidth / 2f + offsetX
                val poopY = petY + spriteHeight + offsetY
                renderer.drawSprite(canvas, SpriteData.POOP, poopX, poopY, pixelSize)
            }
        }

        if (pet.mood == PetMood.SLEEPING) {
            drawSleepBorder(canvas)
            renderer.drawText(
                canvas, "TAP TO WAKE",
                (width - pixelSize * 24) / 2f,
                menuY - pixelSize * 4,
                pixelSize * 3
            )
        }

        drawMenuBar(canvas)
    }

    private fun drawAnimatedPetFrame(canvas: Canvas, frame: AnimatedPetFrame, x: Float, y: Float) {
        renderer.drawSprite(canvas, frame.sprite, x, y, pixelSize)
        for (overlay in frame.overlays) {
            renderer.drawSprite(
                canvas,
                overlay.sprite,
                x + overlay.offsetX * pixelSize,
                y + overlay.offsetY * pixelSize,
                pixelSize
            )
        }
    }

    private fun drawSleepBorder(canvas: Canvas) {
        val borderSize = pixelSize * 3
        var toggle = true
        var x = 0f
        while (x < width) {
            if (toggle) {
                canvas.drawRect(x, 0f, x + borderSize, borderSize, renderer.blackPaint)
                canvas.drawRect(x, height - borderSize, x + borderSize, height.toFloat(), renderer.blackPaint)
            }
            toggle = !toggle
            x += borderSize
        }
        toggle = true
        var y = 0f
        while (y < height) {
            if (toggle) {
                canvas.drawRect(0f, y, borderSize, y + borderSize, renderer.blackPaint)
                canvas.drawRect(width - borderSize, y, width.toFloat(), y + borderSize, renderer.blackPaint)
            }
            toggle = !toggle
            y += borderSize
        }
    }

    private fun drawStatusBar(canvas: Canvas, pet: Pet) {
        val barY = padTop + pixelSize * 7
        val barHeight = pixelSize * 3
        val colWidth = contentWidth / 4f
        val barWidth = colWidth - pixelSize * 2
        val labels = listOf("HUN", "HAP", "CLN", "ENG")
        val values = listOf(pet.stats.hunger, pet.stats.happiness, pet.stats.cleanliness, pet.stats.energy)

        for (i in 0 until 4) {
            val x = padLeft + pixelSize + i * colWidth
            renderer.drawText(canvas, labels[i], x, barY, pixelSize * 2.5f)
            renderer.drawStatBar(
                canvas, values[i], x, barY + pixelSize * 1,
                totalBlocks = 5,
                blockWidth = barWidth / 6f,
                blockHeight = barHeight,
                gap = pixelSize * 0.5f
            )
        }
    }

    private fun drawCoinCounter(canvas: Canvas, pet: Pet) {
        val iconPixelSize = pixelSize * 0.8f
        val iconWidth = SpriteData.COIN[0].size * iconPixelSize
        val gap = pixelSize
        val textSize = pixelSize * 2.4f
        val coinText = pet.coins.toString()
        val textWidth = coinText.length * textSize * 0.6f
        val x = width - padRight - iconWidth - gap - textWidth
        val y = padTop + pixelSize * 1.5f

        renderer.drawSprite(canvas, SpriteData.COIN, x, y, iconPixelSize)
        renderer.drawText(
            canvas,
            coinText,
            x + iconWidth + gap,
            y + iconWidth - pixelSize * 0.5f,
            textSize
        )
    }

    private fun drawMenuBar(canvas: Canvas) {
        val icons = listOf(
            SpriteData.ICON_FEED,
            SpriteData.ICON_PLAY,
            SpriteData.ICON_CLEAN,
            SpriteData.ICON_SLEEP,
            SpriteData.ICON_STATUS,
            SpriteData.ICON_SETTINGS
        )
        val labels = listOf("Feed", "Play", "Clean", "Sleep", "Info", "Set")
        val iconPixelSize = menuIconSize / 14f

        for (i in icons.indices) {
            val x = padLeft + i * menuIconSize + (menuIconSize - icons[i][0].size * iconPixelSize) / 2f
            renderer.drawSprite(canvas, icons[i], x, menuY, iconPixelSize)
            renderer.drawText(
                canvas, labels[i],
                padLeft + i * menuIconSize + (menuIconSize - labels[i].length * pixelSize * 1.2f) / 2f,
                menuY + icons[i].size * iconPixelSize + pixelSize * 3,
                pixelSize * 2f
            )
        }
    }

    private fun drawFeedScreen(canvas: Canvas) {
        renderer.drawText(canvas, "SELECT FOOD", padLeft + pixelSize * 8, padTop + pixelSize * 6, pixelSize * 3)

        val foods = FoodItem.entries
        for (i in foods.indices) {
            val y = padTop + pixelSize * 14 + i * pixelSize * 12
            val food = foods[i]
            renderer.drawSprite(canvas, SpriteData.ICON_FEED, padLeft + pixelSize * 4, y, pixelSize)
            renderer.drawText(canvas, food.displayName, padLeft + pixelSize * 22, y + pixelSize * 5, pixelSize * 3)
            renderer.drawText(canvas, "+${food.hungerRestore} HUN  +${food.happinessBonus} HAP", padLeft + pixelSize * 22, y + pixelSize * 9, pixelSize * 2)
        }

        renderer.drawText(canvas, "TAP TO SELECT / TAP OUTSIDE TO CANCEL", padLeft + pixelSize * 2, height - padBottom - pixelSize * 2, pixelSize * 1.8f)
    }

    private fun drawStatusScreen(canvas: Canvas, pet: Pet) {
        val startY = padTop + pixelSize * 8
        val lineHeight = pixelSize * 8
        val leftX = padLeft + pixelSize * 4

        renderer.drawText(canvas, "= STATUS =", padLeft + pixelSize * 10, startY, pixelSize * 3.5f)

        renderer.drawText(canvas, "Name: ${pet.name}", leftX, startY + lineHeight, pixelSize * 3)
        renderer.drawText(canvas, "Stage: ${pet.stage.name}", leftX, startY + lineHeight * 2, pixelSize * 3)
        renderer.drawText(canvas, "Mood: ${pet.mood.name}", leftX, startY + lineHeight * 3, pixelSize * 3)

        val ageMs = System.currentTimeMillis() - pet.birthTime
        val ageHours = ageMs / (1000 * 60 * 60)
        val ageDays = ageHours / 24
        val ageText = if (ageDays > 0) "${ageDays}d ${ageHours % 24}h" else "${ageHours}h"
        renderer.drawText(canvas, "Age: $ageText", leftX, startY + lineHeight * 4, pixelSize * 3)

        val stats = listOf(
            "Hunger" to pet.stats.hunger,
            "Happiness" to pet.stats.happiness,
            "Cleanliness" to pet.stats.cleanliness,
            "Energy" to pet.stats.energy
        )
        for (i in stats.indices) {
            val y = startY + lineHeight * (5.5f + i * 1.5f)
            renderer.drawText(canvas, "${stats[i].first}: ${stats[i].second}", leftX, y, pixelSize * 2.5f)
            renderer.drawStatBar(
                canvas, stats[i].second,
                leftX, y + pixelSize * 1.5f,
                totalBlocks = 10,
                blockWidth = (contentWidth - pixelSize * 8) / 11f,
                blockHeight = pixelSize * 3,
                gap = pixelSize * 0.5f
            )
        }

        renderer.drawText(canvas, "TAP ANYWHERE TO RETURN", leftX, height - padBottom - pixelSize * 2, pixelSize * 2)
    }

    private fun drawDeathScreen(canvas: Canvas, pet: Pet) {
        val centerX = padLeft + (contentWidth - 16 * pixelSize) / 2f
        val centerY = padTop + contentHeight / 3f
        val textX = padLeft + pixelSize * 6

        renderer.drawSprite(canvas, SpriteData.GRAVESTONE, centerX, centerY, pixelSize)

        renderer.drawText(canvas, "Your pet has passed away", textX, centerY + pixelSize * 20, pixelSize * 2.5f)
        renderer.drawText(canvas, "Name: ${pet.name}", textX, centerY + pixelSize * 25, pixelSize * 2.5f)
        renderer.drawText(canvas, "Stage: ${pet.stage.name}", textX, centerY + pixelSize * 29, pixelSize * 2.5f)

        val ageMs = System.currentTimeMillis() - pet.birthTime
        val ageHours = ageMs / (1000 * 60 * 60)
        val ageDays = ageHours / 24
        val ageText = if (ageDays > 0) "${ageDays}d ${ageHours % 24}h" else "${ageHours}h"
        renderer.drawText(canvas, "Age: $ageText", textX, centerY + pixelSize * 33, pixelSize * 2.5f)

        renderer.drawText(canvas, "TAP TO START NEW GAME", textX, height - padBottom - pixelSize * 4, pixelSize * 2.5f)
    }

    private val settingsOptions = listOf(
        "Pet Name" to SettingsAction.EDIT_NAME,
        "Reset Game" to SettingsAction.RESET_GAME,
        "Force Refresh" to SettingsAction.FORCE_REFRESH,
        "Notifications" to SettingsAction.TOGGLE_NOTIFICATIONS,
        "Back" to SettingsAction.BACK
    )

    private fun settingsItemY(index: Int): Float =
        padTop + pixelSize * 14 + index * pixelSize * 10

    private fun drawSettingsScreen(canvas: Canvas, pet: Pet) {
        renderer.drawText(canvas, "= SETTINGS =", padLeft + pixelSize * 8, padTop + pixelSize * 6, pixelSize * 3.5f)

        for (i in settingsOptions.indices) {
            val (label, action) = settingsOptions[i]
            val y = settingsItemY(i)
            val leftX = padLeft + pixelSize * 4

            renderer.drawText(canvas, ">", leftX, y + pixelSize * 3, pixelSize * 3)

            when (action) {
                SettingsAction.EDIT_NAME -> {
                    renderer.drawText(canvas, "$label: ${pet.name}", leftX + pixelSize * 4, y + pixelSize * 3, pixelSize * 2.5f)
                }
                SettingsAction.TOGGLE_NOTIFICATIONS -> {
                    val toggle = if (notificationsEnabled) "[ON]" else "[OFF]"
                    renderer.drawText(canvas, "$label $toggle", leftX + pixelSize * 4, y + pixelSize * 3, pixelSize * 2.5f)
                }
                else -> {
                    renderer.drawText(canvas, label, leftX + pixelSize * 4, y + pixelSize * 3, pixelSize * 2.5f)
                }
            }
        }
    }

    private fun handleSettingsTouch(event: MotionEvent) {
        for (i in settingsOptions.indices) {
            val itemTop = settingsItemY(i)
            val itemBottom = itemTop + pixelSize * 10
            if (event.y in itemTop..itemBottom) {
                val action = settingsOptions[i].second
                if (action == SettingsAction.BACK) {
                    setScreen(GameScreen.MAIN)
                } else if (action == SettingsAction.TOGGLE_NOTIFICATIONS) {
                    notificationsEnabled = !notificationsEnabled
                    context.getSharedPreferences("digital_pet_settings", Context.MODE_PRIVATE)
                        .edit().putBoolean("notifications_enabled", notificationsEnabled).apply()
                    invalidate()
                } else if (action == SettingsAction.FORCE_REFRESH) {
                    forceFullRefresh()
                } else {
                    onSettingsAction?.invoke(action)
                }
                return
            }
        }
    }

    private fun drawPlayScreen(canvas: Canvas, pet: Pet) {
        val totalRounds = 3
        renderer.drawText(
            canvas, "CATCH THE BALL!  Round ${playRound + 1}/$totalRounds",
            padLeft + pixelSize * 4, padTop + pixelSize * 6, pixelSize * 3
        )

        val walkFrames = SpriteData.getAnimationFrames(pet.stage, PetAnimationAction.WALK)
        val walkFrame = walkFrames[playRound.coerceIn(0, walkFrames.lastIndex)]
        drawAnimatedPetFrame(canvas, walkFrame, padLeft + pixelSize * 4, height / 2f)

        renderer.drawSprite(canvas, SpriteData.ICON_PLAY, ballX, ballY, pixelSize * 1.5f)

        renderer.drawText(
            canvas, "TAP THE BALL!",
            padLeft + pixelSize * 8, height - padBottom - pixelSize * 4, pixelSize * 2.5f
        )
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action != MotionEvent.ACTION_UP) return true

        when (currentScreen) {
            GameScreen.TITLE -> setScreen(GameScreen.MAIN)
            GameScreen.MAIN -> handleMainTouch(event)
            GameScreen.FEED_SELECT -> handleFeedTouch(event)
            GameScreen.STATUS -> setScreen(GameScreen.MAIN)
            GameScreen.DEATH -> onNewGame?.invoke()
            GameScreen.PLAYING -> handlePlayTouch(event)
            GameScreen.SETTINGS -> handleSettingsTouch(event)
        }

        return true
    }

    private fun handleMainTouch(event: MotionEvent) {
        if (pet?.mood == PetMood.SLEEPING && event.y < menuY) {
            onMenuAction?.invoke(MenuAction.SLEEP)
            return
        }

        if (event.y >= menuY) {
            val touchX = (event.x - padLeft).coerceAtLeast(0f)
            val index = (touchX / menuIconSize).toInt().coerceIn(0, 5)
            val action = MenuAction.entries[index]
            onMenuAction?.invoke(action)
        }
    }

    private fun handlePlayTouch(event: MotionEvent) {
        val totalRounds = 3
        val ballSpriteSize = pixelSize * 1.5f * 12
        val hitMargin = pixelSize * 4

        val hit = event.x >= ballX - hitMargin &&
            event.x <= ballX + ballSpriteSize + hitMargin &&
            event.y >= ballY - hitMargin &&
            event.y <= ballY + ballSpriteSize + hitMargin

        if (hit) {
            playHits++
        }

        playRound++
        if (playRound >= totalRounds) {
            currentScreen = GameScreen.MAIN
            onPlayResult?.invoke(playHits, totalRounds)
            playTriggeredAnimation(AnimationTrigger.PLAY)
        } else {
            nextBallPosition()
            invalidate()
        }
    }

    private fun handleFeedTouch(event: MotionEvent) {
        val foods = FoodItem.entries
        for (i in foods.indices) {
            val itemTop = padTop + pixelSize * 14 + i * pixelSize * 12
            val itemBottom = itemTop + pixelSize * 12
            if (event.y in itemTop..itemBottom) {
                onFoodSelected?.invoke(foods[i])
                return
            }
        }
        setScreen(GameScreen.MAIN)
    }
}
