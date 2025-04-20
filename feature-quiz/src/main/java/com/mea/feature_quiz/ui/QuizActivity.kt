package com.mea.feature_quiz.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.mea.core_navigation.Navigator
import com.mea.feature_quiz.R
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class QuizActivity : AppCompatActivity() {

    @Inject
    lateinit var provider: Navigator.Provider

    companion object {
        fun launchActivity(activity: Activity, extras: Bundle?) {
            val intent = Intent(activity, QuizActivity::class.java)
            extras?.let {
                intent.putExtras(it)
            }
            activity.startActivity(intent)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quiz)
        supportFragmentManager.beginTransaction().apply {
            replace(R.id.flFragment, QuizFragment.newInstance())
            commit()
        }
    }
}

object GoToQuizActivity : Navigator {
    override fun navigate(activity: Activity, bundle: Bundle?) {
        QuizActivity.launchActivity(activity, bundle)
    }
}