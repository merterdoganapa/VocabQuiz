package com.mea.feature_main

import com.mea.feature_main.ui.HomeTip
import com.mea.feature_main.ui.HomeUiState
import com.mea.feature_main.ui.homeTips
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeTipsTest {
    @Test
    fun nothingWhileLoading() {
        assertEquals(emptyList<HomeTip>(), homeTips(HomeUiState(isLoading = true), hour = 20))
    }

    @Test
    fun reachedGoalComesBeforeAWaitingReview() {
        val state = HomeUiState(isLoading = false, todayStudied = 12, dailyGoal = 10, reviewDue = 30)
        assertEquals(listOf(HomeTip.Welcome, HomeTip.GoalReached, HomeTip.ReviewWaiting), homeTips(state, hour = 20))
    }

    @Test
    fun aFewDueWordsAreNotWorthInterrupting() {
        val state = HomeUiState(isLoading = false, todayStudied = 2, dailyGoal = 10, reviewDue = 9)
        assertEquals(listOf(HomeTip.Welcome), homeTips(state, hour = 20))
    }
}
