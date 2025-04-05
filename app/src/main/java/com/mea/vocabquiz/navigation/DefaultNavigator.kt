package com.mea.vocabquiz.navigation;

import com.mea.common_utils.Activities
import com.mea.common_utils.Navigator
import com.mea.feature_auth.ui.GoToAuthActivity
import com.mea.feature_main.ui.GoToMainFeatureActivity
import com.mea.feature_splash.ui.GoToSplashActivity

class DefaultNavigator : Navigator.Provider {

    override fun getActivities(activities: Activities): Navigator {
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
        }
    }
}