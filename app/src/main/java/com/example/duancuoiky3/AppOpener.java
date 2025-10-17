package com.example.duancuoiky3;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.util.Log;
import android.widget.Toast;

public class AppOpener {
    private static final String TAG = "AppOpener";

    public static void open(Context ctx, String pkg) {
        try {
            Log.d(TAG, "Trying to open: " + pkg);
            PackageManager pm = ctx.getPackageManager();
            Intent launch = pm.getLaunchIntentForPackage(pkg);
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                ctx.startActivity(launch);
                Log.d(TAG, "Successfully launched: " + pkg);
            } else {
                Log.w(TAG, "Launch intent not found for: " + pkg);
                Toast.makeText(ctx, "Ứng dụng chưa cài: " + pkg, Toast.LENGTH_SHORT).show();
                // Fallback mở Play Store
                try {
                    Intent playStore = new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + pkg));
                    playStore.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    ctx.startActivity(playStore);
                } catch (Exception e2) {
                    Log.e(TAG, "Failed to open Play Store for: " + pkg, e2);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error opening app: " + pkg, e);
            Toast.makeText(ctx, "Lỗi mở ứng dụng", Toast.LENGTH_SHORT).show();
        }
    }

    private static boolean isInstalled(Context c, String pkg) {
        try {
            c.getPackageManager().getPackageInfo(pkg, 0);
            Log.d(TAG, "App installed: " + pkg);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            Log.d(TAG, "App NOT installed: " + pkg);
            return false;
        }
    }

    private static void openFirstInstalled(Context c, String... candidates) {
        Log.d(TAG, "Checking candidates: " + java.util.Arrays.toString(candidates));
        for (String p : candidates) {
            if (isInstalled(c, p)) {
                Log.d(TAG, "Found installed app, opening: " + p);
                open(c, p);
                return;
            }
        }
        if (candidates.length > 0) {
            Log.d(TAG, "No app installed, trying first candidate: " + candidates[0]);
            open(c, candidates[0]);
        }
    }

    public static void openTikTok(Context c) {
        Log.d(TAG, "Opening TikTok...");
        openFirstInstalled(c, "com.ss.android.ugc.trill", "com.zhiliaoapp.musically");
    }

    public static void openFacebook(Context c) {
        Log.d(TAG, "Opening Facebook...");
        openFirstInstalled(c, "com.facebook.katana", "com.facebook.lite");
    }

    public static void openInstagram(Context c) {
        Log.d(TAG, "Opening Instagram...");
        openFirstInstalled(c, "com.instagram.android");
    }

    public static void openYouTube(Context c) {
        Log.d(TAG, "Opening YouTube...");
        openFirstInstalled(c, "com.google.android.youtube");
    }
}
