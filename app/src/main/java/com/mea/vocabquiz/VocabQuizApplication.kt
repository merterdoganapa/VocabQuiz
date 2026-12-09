package com.mea.vocabquiz

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class VocabQuizApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        com.mea.core_data.widget.StudyWidgetUpdater.init(this)
    }
}