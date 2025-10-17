package com.example.duancuoiky3;

import android.content.Context;
import android.content.Intent;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

public class VG {
    public static final String ACTION_GESTURE = "vg.ACTION_GESTURE";
    public static final String EXTRA_CMD = "cmd";
    public static final String EXTRA_ARG1 = "arg1";

    public static final String CMD_SWIPE_UP = "swipe_up";
    public static final String CMD_SWIPE_DOWN = "swipe_down";
    public static final String CMD_TAP_CENTER = "tap_center";
    public static final String CMD_LIKE = "like";

    public static void sendGestureCommand(Context c, String cmd) {
        Intent i = new Intent(ACTION_GESTURE);
        i.putExtra(EXTRA_CMD, cmd);
        LocalBroadcastManager.getInstance(c).sendBroadcast(i);
    }
}
