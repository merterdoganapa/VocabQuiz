package com.mea.feature_splash.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.mea.core_navigation.Navigator
import com.mea.feature_splash.R
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class SplashActivity : AppCompatActivity() {

    @Inject
    lateinit var provider: Navigator.Provider

    companion object {
        fun launchActivity(activity: Activity, extras: Bundle?) {
            val intent = Intent(activity, SplashActivity::class.java)
            extras?.let {
                intent.putExtras(it)
            }
            activity.startActivity(intent)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_splash)
        supportFragmentManager.beginTransaction().apply {
            replace(R.id.flFragment, SplashFragment.newInstance())
            commit()
        }

        CoroutineScope(Dispatchers.Main).launch {
            delay(1500)
            provider.getActivities(com.mea.core_navigation.Activities.AuthActivity)
                .navigate(this@SplashActivity)
            finish()
        }

    }
}

object GoToSplashActivity : Navigator {
    override fun navigate(activity: Activity, bundle: Bundle?) {
        SplashActivity.launchActivity(activity, bundle)
    }
}