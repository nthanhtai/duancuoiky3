package com.example.duancuoiky3;

import android.content.Context;
import android.content.SharedPreferences;

public class StatsStore {
    private final SharedPreferences sp;
    public static final int SPEED_SLOW=0, SPEED_NORMAL=1, SPEED_FAST=2;

    public StatsStore(Context c){ sp = c.getSharedPreferences("stats", Context.MODE_PRIVATE); }

    public void incNext(){ inc("next"); } public void incBack(){ inc("back"); } public void incLike(){ inc("like"); }
    private void inc(String k){ sp.edit().putInt(k, sp.getInt(k,0)+1).apply(); }

    public int  getSpeed(){ return sp.getInt("speed", SPEED_NORMAL); }
    public void setSpeed(int s){ sp.edit().putInt("speed", s).apply(); }
}
