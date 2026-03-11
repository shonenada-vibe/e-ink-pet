package com.shonenada.pet.animation

import com.shonenada.pet.model.Pet
import com.shonenada.pet.model.PetMood
import com.shonenada.pet.model.PetStats
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AnimationControllerTest {

    @Test
    fun `trigger mapping returns expected animation actions`() {
        assertEquals(PetAnimationAction.EAT, AnimationController.actionForTrigger(AnimationTrigger.FEED))
        assertEquals(PetAnimationAction.PLAY, AnimationController.actionForTrigger(AnimationTrigger.PLAY))
        assertEquals(PetAnimationAction.BATH, AnimationController.actionForTrigger(AnimationTrigger.CLEAN))
        assertEquals(PetAnimationAction.SLEEP, AnimationController.actionForTrigger(AnimationTrigger.SLEEP))
        assertEquals(PetAnimationAction.MEDICINE, AnimationController.actionForTrigger(AnimationTrigger.MEDICINE))
    }

    @Test
    fun `ambient action reflects pet mood and energy`() {
        val restingPet = Pet(stats = PetStats(energy = 20))
        val happyPet = Pet(mood = PetMood.HAPPY)
        val sickPet = Pet(mood = PetMood.SICK)
        val sleepingPet = Pet(mood = PetMood.SLEEPING)

        assertEquals(PetAnimationAction.REST, AnimationController.ambientActionForPet(restingPet))
        assertEquals(PetAnimationAction.HAPPY, AnimationController.ambientActionForPet(happyPet))
        assertEquals(PetAnimationAction.SICK, AnimationController.ambientActionForPet(sickPet))
        assertEquals(PetAnimationAction.SLEEP, AnimationController.ambientActionForPet(sleepingPet))
    }

    @Test
    fun `ambient frames advance on repeated sync`() {
        var now = 100L
        val controller = AnimationController(clock = { ++now })

        val first = controller.syncAmbient(PetAnimationAction.IDLE, frameCount = 3)
        val second = controller.syncAmbient(PetAnimationAction.IDLE, frameCount = 3)
        val third = controller.syncAmbient(PetAnimationAction.IDLE, frameCount = 3)

        assertEquals(0, first.frameIndex)
        assertEquals(1, second.frameIndex)
        assertEquals(2, third.frameIndex)
        assertTrue(third.frameTimestampMs > second.frameTimestampMs)
    }

    @Test
    fun `transient animation advances then falls back to ambient`() {
        var now = 200L
        val controller = AnimationController(clock = { ++now })
        controller.syncAmbient(PetAnimationAction.REST, frameCount = 3)

        val started = controller.startTransient(PetAnimationAction.PLAY)
        val secondFrame = controller.advanceTransient(frameCount = 3)
        val finished = controller.advanceTransient(frameCount = 2)

        assertEquals(PetAnimationAction.PLAY, started.action)
        assertEquals(0, started.frameIndex)
        assertEquals(1, secondFrame.frameIndex)
        assertEquals(PetAnimationAction.REST, finished.action)
        assertEquals(0, finished.frameIndex)
        assertTrue(!controller.isTransientActive())
    }
}
