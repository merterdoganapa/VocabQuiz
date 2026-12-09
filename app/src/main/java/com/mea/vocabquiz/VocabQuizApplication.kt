package com.mea.vocabquiz

import android.app.Application
import com.mea.core_data.session.PendingSessionSync
import com.mea.core_data.session.SessionRepository
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class VocabQuizApplication : Application() {
    @Inject lateinit var sessions: SessionRepository

    override fun onCreate() {
        super.onCreate()
        com.mea.core_data.widget.StudyWidgetUpdater.init(this)
        PendingSessionSync.start(this, sessions)
    }
}
