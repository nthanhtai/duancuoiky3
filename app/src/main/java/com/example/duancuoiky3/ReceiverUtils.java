package com.example.duancuoiky3;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.IntentFilter;
import android.os.Build;

public final class ReceiverUtils {
    private ReceiverUtils(){}

    public static void register(Context ctx, BroadcastReceiver r, IntentFilter f) {
        if (ctx == null || r == null || f == null) return;
        try {
            if (Build.VERSION.SDK_INT >= 33) {
                ctx.registerReceiver(r, f, Context.RECEIVER_NOT_EXPORTED);
            } else {
                ctx.registerReceiver(r, f);
            }
        } catch (Throwable ignore) {}
    }

    public static void unregister(Context ctx, BroadcastReceiver r) {
        if (ctx == null || r == null) return;
        try { ctx.unregisterReceiver(r); } catch (Throwable ignore) {}
    }
}
