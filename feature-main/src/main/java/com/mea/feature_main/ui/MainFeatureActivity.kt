package com.mea.feature_main.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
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
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val topAppBar = initAppBarLayout()
        initBottomNavigation { currentFragmentName ->
            topAppBar.title = currentFragmentName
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
                    onCurrentFragmentChange(getString(R.string.home))
                }

                R.id.profile -> {
                    setCurrentFragment(secondFragment)
                    onCurrentFragmentChange(getString(R.string.profile))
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