package com.ruko.focus

import android.app.Application
import com.ruko.focus.data.repository.FocusRepository
import com.ruko.focus.service.FocusNotificationHelper

class RukoApplication : Application() {
    lateinit var repository: FocusRepository
        private set

    override fun onCreate() {
        super.onCreate()
        repository = FocusRepository(this)
        FocusNotificationHelper.ensureChannels(this)
    }
}
