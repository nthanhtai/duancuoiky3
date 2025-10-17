package com.example.duancuoiky3;

import android.content.Context;
import android.content.SharedPreferences;

public final class Prefs {
    private Prefs() {}

    public static final String NAME = "vg_prefs";

    public static final String KEY_CONTINUOUS_LISTEN = "continuous_listen";
    public static final String KEY_SENSITIVITY = "sensitivity";
    public static final String KEY_GESTURE_MS = "gesture_ms";
    public static final String KEY_TAP_MS     = "tap_ms";
    public static final String KEY_GAP_MS     = "gap_ms";

    public static final int DEF_SENSITIVITY = 50;
    public static final int DEF_GESTURE_MS  = 180;
    public static final int DEF_TAP_MS      = 60;
    public static final int DEF_GAP_MS      = 50;

    private static SharedPreferences sp(Context c) {
        return c.getSharedPreferences(NAME, Context.MODE_PRIVATE);
    }

    public static int  getInt(Context c, String k, int def)  { return sp(c).getInt(k, def); }
    public static void setInt(Context c, String k, int v)    { sp(c).edit().putInt(k, v).apply(); }

    public static boolean getBool(Context c, String k, boolean def){ return sp(c).getBoolean(k, def); }
    public static void    setBool(Context c, String k, boolean v)  { sp(c).edit().putBoolean(k, v).apply(); }
}
