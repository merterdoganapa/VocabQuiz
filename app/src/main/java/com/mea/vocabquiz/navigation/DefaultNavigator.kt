package com.mea.vocabquiz.navigation;

import com.mea.core_navigation.Activities
import com.mea.core_navigation.Navigator
import com.mea.feature_auth.ui.GoToAuthActivity
import com.mea.feature_main.ui.GoToMainFeatureActivity
import com.mea.feature_splash.ui.GoToSplashActivity

class DefaultNavigator : com.mea.core_navigation.Navigator.Provider {

    override fun getActivities(activities: com.mea.core_navigation.Activities): com.mea.core_navigation.Navigator {
        return when (activities) {
            com.mea.core_navigation.Activities.SplashActivity -> {
                GoToSplashActivity
            }

            com.mea.core_navigation.Activities.AuthActivity -> {
                GoToAuthActivity
            }

            com.mea.core_navigation.Activities.MainFeatureActivity -> {
                GoToMainFeatureActivity
            }
        }
    }
}