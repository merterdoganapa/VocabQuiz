package com.mea.core_navigation

sealed class Activities{
    data object SplashActivity : Activities()
    data object AuthActivity : Activities()
    data object MainFeatureActivity : Activities()
}