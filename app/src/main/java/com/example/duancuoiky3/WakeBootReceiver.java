package com.example.duancuoiky3;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import androidx.core.content.ContextCompat;

public class WakeBootReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        if (intent == null || intent.getAction() == null) return;
        boolean enabled = context.getSharedPreferences(Prefs.NAME, Context.MODE_PRIVATE)
                .getBoolean(Prefs.KEY_CONTINUOUS_LISTEN, true);
        if (!enabled) return;

        String action = intent.getAction();
        if (Intent.ACTION_BOOT_COMPLETED.equals(action)
                || (android.os.Build.VERSION.SDK_INT >= 24
                && Intent.ACTION_LOCKED_BOOT_COMPLETED.equals(action))
                || Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)) {
            ContextCompat.startForegroundService(context, new Intent(context, VoiceHotwordService.class));
        }
    }
}
