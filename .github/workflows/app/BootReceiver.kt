package com.mrdon.touchboost

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Settings

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val prefs = context.getSharedPreferences("tb_prefs", Context.MODE_PRIVATE)
        if (prefs.getBoolean(MainActivity.KEY_STATE, false) && Settings.System.canWrite(context)) {
            try { Settings.System.putInt(context.contentResolver, "pointer_speed", 3) } catch (_: Exception) {}
        }
    }
}
