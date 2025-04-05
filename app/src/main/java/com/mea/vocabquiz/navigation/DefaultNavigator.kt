package com.mea.vocabquiz.navigation;

import com.mea.common_utils.Activities
import com.mea.common_utils.Navigator
import com.mea.feature_auth.ui.GoToAuthActivity

class DefaultNavigator : Navigator.Provider {

    override fun getActivities(activities: Activities): Navigator {
        return when (activities) {
            Activities.AuthActivity -> {
                GoToAuthActivity
            }
            Activities.SplashActivity -> {
                com.mea.feature_splash.ui.GoToAuthActivity
            }
        }
    }
}