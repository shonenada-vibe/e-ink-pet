package com.shonenada.pet.animation

import com.shonenada.pet.model.Pet
import com.shonenada.pet.model.PetMood

enum class AnimationTrigger {
    FEED,
    PLAY,
    CLEAN,
    SLEEP,
    MEDICINE
}

enum class PetAnimationAction {
    IDLE,
    EAT,
    PLAY,
    SLEEP,
    BATH,
    REST,
    HAPPY,
    SICK,
    WALK,
    EVOLVE,
    MEDICINE
}

data class AnimationState(
    val action: PetAnimationAction = PetAnimationAction.IDLE,
    val frameIndex: Int = 0,
    val frameTimestampMs: Long = 0L
)

class AnimationController(
    private val clock: () -> Long = System::currentTimeMillis
) {

    private var ambientAction: PetAnimationAction = PetAnimationAction.IDLE
    private var transientAction: PetAnimationAction? = null
    private var hasAmbientState: Boolean = false
    private var currentState = AnimationState(frameTimestampMs = clock())

    fun state(): AnimationState = currentState

    fun isTransientActive(): Boolean = transientAction != null

    fun syncAmbient(action: PetAnimationAction, frameCount: Int): AnimationState {
        ambientAction = action
        if (transientAction != null) {
            return currentState
        }

        val nextFrame = if (hasAmbientState && currentState.action == action && frameCount > 1) {
            (currentState.frameIndex + 1) % frameCount
        } else {
            0
        }

        currentState = AnimationState(
            action = action,
            frameIndex = nextFrame,
            frameTimestampMs = clock()
        )
        hasAmbientState = true
        return currentState
    }

    fun startTransient(action: PetAnimationAction): AnimationState {
        transientAction = action
        currentState = AnimationState(
            action = action,
            frameIndex = 0,
            frameTimestampMs = clock()
        )
        return currentState
    }

    fun advanceTransient(frameCount: Int): AnimationState {
        val action = transientAction ?: return currentState
        if (frameCount <= 1) {
            return finishTransient()
        }

        val nextFrame = currentState.frameIndex + 1
        currentState = if (nextFrame < frameCount) {
            currentState.copy(frameIndex = nextFrame, frameTimestampMs = clock())
        } else {
            finishTransient()
        }

        if (currentState.action != action) {
            transientAction = null
        }
        return currentState
    }

    fun finishTransient(): AnimationState {
        transientAction = null
        currentState = AnimationState(
            action = ambientAction,
            frameIndex = 0,
            frameTimestampMs = clock()
        )
        hasAmbientState = true
        return currentState
    }

    companion object {
        fun actionForTrigger(trigger: AnimationTrigger): PetAnimationAction {
            return when (trigger) {
                AnimationTrigger.FEED -> PetAnimationAction.EAT
                AnimationTrigger.PLAY -> PetAnimationAction.PLAY
                AnimationTrigger.CLEAN -> PetAnimationAction.BATH
                AnimationTrigger.SLEEP -> PetAnimationAction.SLEEP
                AnimationTrigger.MEDICINE -> PetAnimationAction.MEDICINE
            }
        }

        fun ambientActionForPet(pet: Pet): PetAnimationAction {
            return when {
                pet.mood == PetMood.SLEEPING -> PetAnimationAction.SLEEP
                pet.mood == PetMood.SICK -> PetAnimationAction.SICK
                pet.mood == PetMood.HAPPY -> PetAnimationAction.HAPPY
                pet.mood == PetMood.SAD || pet.stats.energy < 35 -> PetAnimationAction.REST
                else -> PetAnimationAction.IDLE
            }
        }
    }
}
