package com.glassschool.widget.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.glassschool.widget.data.ReminderSettings

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val text = intent.getStringExtra(ReminderScheduler.EXTRA_TEXT)
            .orEmpty()
            .ifBlank { ReminderSettings.DEFAULT_MESSAGE }
        ReminderNotifier.show(context, text)
        // Re-arm for the next school day; today's reminder time is already in the past.
        ReminderScheduler.schedule(context)
    }
}
