package com.alaatech.days90

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val habits = HabitStore.load(context)

            habits.forEach { habit ->
                if (habit.reminderEnabled) {
                    ReminderScheduler.schedule(context, habit)
                }
            }
        }
    }
}
