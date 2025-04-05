package com.mea.common_utils

sealed class Activities{
    data object SplashActivity : Activities()
    data object AuthActivity : Activities()
    data object MainFeatureActivity : Activities()
}