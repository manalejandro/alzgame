package com.manalejandro.alzgame

import android.app.Application
import com.manalejandro.alzgame.worker.GameReminderWorker

class AlzGameApp : Application() {
    override fun onCreate() {
        super.onCreate()
        GameReminderWorker.scheduleDailyReminder(this)
    }
}
