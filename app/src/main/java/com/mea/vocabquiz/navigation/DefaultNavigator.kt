package com.mea.vocabquiz.navigation;

import com.mea.core_navigation.Activities
import com.mea.feature_auth.ui.GoToAuthActivity
import com.mea.feature_flashcards.ui.GoToFlashcardsActivity
import com.mea.feature_main.ui.GoToMainFeatureActivity
import com.mea.feature_quiz.ui.GoToQuizActivity
import com.mea.feature_splash.ui.GoToSplashActivity

class DefaultNavigator : com.mea.core_navigation.Navigator.Provider {

    override fun getActivities(activities: Activities): com.mea.core_navigation.Navigator {
        return when (activities) {
            Activities.SplashActivity -> {
                GoToSplashActivity
            }

            Activities.AuthActivity -> {
                GoToAuthActivity
            }

            Activities.MainFeatureActivity -> {
                GoToMainFeatureActivity
            }

            Activities.QuizActivity -> {
                GoToQuizActivity
            }

            Activities.FlashcardsActivity -> {
                GoToFlashcardsActivity
            }
        }
    }
}