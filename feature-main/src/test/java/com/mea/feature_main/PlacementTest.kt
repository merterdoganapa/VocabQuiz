package com.mea.feature_main

import com.mea.feature_main.ui.PLACEMENT_QUESTIONS
import com.mea.feature_main.ui.placementFinished
import com.mea.feature_main.ui.placementLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlacementTest {
    private fun answers(vararg right: Int) = right.flatMap { n -> List(3) { it < n } }

    @Test
    fun startsAtTheFirstLevelNotYetMastered() {
        assertEquals("A1", placementLevel(answers(1)))
        assertEquals("A2", placementLevel(answers(2, 0)))
        assertEquals("B1", placementLevel(answers(3, 2, 1)))
        assertEquals("B2", placementLevel(answers(3, 3, 3)))
    }

    @Test
    fun stopsAsSoonAsALevelIsFailed() {
        assertFalse(placementFinished(listOf(false, false)))
        assertTrue(placementFinished(answers(1)))
        assertFalse(placementFinished(answers(2)))
        assertFalse(placementFinished(answers(3, 3, 3)))
        assertTrue(placementFinished(answers(3, 3, 3, 3)))
    }

    @Test
    fun everyQuestionHasItsAnswerAmongTheOptions() {
        PLACEMENT_QUESTIONS.forEach { assertTrue(it.word, it.correct in 0..2) }
    }
}
