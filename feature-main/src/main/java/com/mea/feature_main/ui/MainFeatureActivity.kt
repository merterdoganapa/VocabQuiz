package com.mea.feature_main.ui

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.WindowInsets
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.Fragment
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.mea.core_navigation.Activities
import com.mea.core_navigation.Navigator
import com.mea.feature_main.R
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

interface MainFeatureActivityListener {
    fun onQuizButtonClicked()
    fun onLearnButtonClicked()
    fun onLogoutButtonClicked()
}

@AndroidEntryPoint
class MainFeatureActivity : AppCompatActivity(), MainFeatureActivityListener {

    @Inject
    lateinit var provider: Navigator.Provider

    companion object {
        fun launchActivity(activity: Activity, extras: Bundle?) {
            val intent = Intent(activity, MainFeatureActivity::class.java)
            extras?.let {
                intent.putExtras(it)
            }
            activity.startActivity(intent)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_feature)

        val topAppBar = initAppBarLayout()
        initBottomNavigation { currentFragmentName ->
            topAppBar.title = currentFragmentName
        }

        changeStatusBarColor(Color.WHITE)
    }

    private fun changeStatusBarColor(color: Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) { // Android 15+
            window.decorView.setOnApplyWindowInsetsListener { view, insets ->
                val statusBarInsets = insets.getInsets(WindowInsets.Type.statusBars())
                view.setBackgroundColor(color)
                // Adjust padding to avoid overlap
                view.setPadding(0, statusBarInsets.top, 0, 0)
                insets
            }
            WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = true
        } else {
            // For Android 14 and below
            window.statusBarColor = color
        }
    }

    private fun initAppBarLayout(): MaterialToolbar {
        val topAppBar: MaterialToolbar = findViewById(R.id.material_toolbar)
        return topAppBar
    }

    private fun initBottomNavigation(onCurrentFragmentChange: (String) -> Unit) {
        val bottomNavigationView: BottomNavigationView = findViewById(R.id.bottomNavigationView)
        val firstFragment = HomeFragment.newInstance()
        val secondFragment = ProfileFragment.newInstance()

        setCurrentFragment(firstFragment)

        bottomNavigationView.setOnNavigationItemSelectedListener {
            when (it.itemId) {
                R.id.home -> {
                    setCurrentFragment(firstFragment)
                    onCurrentFragmentChange(getString(com.mea.core_data.R.string.home))
                }

                R.id.profile -> {
                    setCurrentFragment(secondFragment)
                    onCurrentFragmentChange(getString(com.mea.core_data.R.string.profile))
                }
            }
            true
        }
    }

    private fun setCurrentFragment(fragment: Fragment) =
        supportFragmentManager.beginTransaction().apply {
            replace(R.id.flFragment, fragment)
            commit()
        }

    override fun onQuizButtonClicked() {
        provider.getActivities(Activities.QuizActivity).navigate(this)
    }

    override fun onLearnButtonClicked() {
        provider.getActivities(Activities.FlashcardsActivity).navigate(this)
    }

    override fun onLogoutButtonClicked() {
        val bundle = Bundle().apply { putBoolean("isLogout", true) }
        provider.getActivities(Activities.AuthActivity)
            .navigate(this, bundle)
        finish()
    }
}

object GoToMainFeatureActivity : Navigator {
    override fun navigate(activity: Activity, bundle: Bundle?) {
        MainFeatureActivity.launchActivity(activity, bundle)
    }
}