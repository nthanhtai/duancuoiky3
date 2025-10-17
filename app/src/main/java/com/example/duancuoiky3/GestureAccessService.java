package com.example.duancuoiky3;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.content.IntentFilter;
import android.graphics.Path;
import android.graphics.PointF;
import android.os.Build;
import android.os.Handler;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;

import androidx.annotation.RequiresApi;

import java.util.Locale;

public class GestureAccessService extends AccessibilityService {
    private static final String TAG = "GestureService";

    private final Handler h = new Handler();
    private int W = 1080, H = 1920;

    // điểm trung tâm màn hình
    private PointF CENTER = new PointF(540, 960);

    @Override public void onCreate() {
        super.onCreate();
        measureScreen();

        IntentFilter f = new IntentFilter();
        f.addAction(Actions.ACTION_PLAY_PAUSE);
        f.addAction(Actions.ACTION_LIKE);
        f.addAction(Actions.ACTION_SCROLL_UP);
        f.addAction(Actions.ACTION_SCROLL_DOWN);
        f.addAction(Actions.ACTION_SCROLL_NEXT);
        f.addAction(Actions.ACTION_SCROLL_PREV);
        ReceiverUtils.register(this, br, f);
        Log.d(TAG, "BroadcastReceiver registered");
    }

    @Override public void onServiceConnected() {
        super.onServiceConnected();
        Log.i(TAG, "Accessibility READY");
    }

    @Override public void onDestroy() {
        super.onDestroy();
        ReceiverUtils.unregister(this, br);
        Log.d(TAG, "BroadcastReceiver unregistered");
    }

    @Override public void onInterrupt() {}

    @Override public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event.getEventType() == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            Log.d(TAG, "Window changed: " + event.getPackageName());
        }
    }

    private final android.content.BroadcastReceiver br = new android.content.BroadcastReceiver() {
        @Override public void onReceive(android.content.Context c, android.content.Intent i) {
            final String a = i.getAction();
            Log.d(TAG, "Received action: " + a);

            try {
                if (Actions.ACTION_PLAY_PAUSE.equals(a)) {
                    tap(CENTER, durTap());
                } else if (Actions.ACTION_LIKE.equals(a)) {
                    Log.d(TAG, "Double-tap CENTER for LIKE");
                    doubleTap(CENTER, durTap(), gapTap());
                } else if (Actions.ACTION_SCROLL_UP.equals(a) || Actions.ACTION_SCROLL_NEXT.equals(a)) {
                    swipeUp(durGesture(), (int)(H * 0.55f));
                } else if (Actions.ACTION_SCROLL_DOWN.equals(a) || Actions.ACTION_SCROLL_PREV.equals(a)) {
                    swipeDown(durGesture(), (int)(H * 0.55f));
                }
            } catch (Exception e) {
                Log.e(TAG, "Gesture error for action=" + a, e);
            }
        }
    };

    // === timing ===
    private long durGesture() { return 160; }
    private long durTap()     { return 70;  }
    private long gapTap()     { return 140; }

    // === measure screen ===
    private void measureScreen() {
        try {
            WindowManager wm = (WindowManager)getSystemService(WINDOW_SERVICE);
            Display d = wm.getDefaultDisplay();
            DisplayMetrics m = new DisplayMetrics();
            d.getRealMetrics(m);
            W = m.widthPixels; H = m.heightPixels;
            CENTER = new PointF(W*0.5f, H*0.5f);
            Log.d(TAG, "Screen: " + W + "x" + H + " CENTER=" + CENTER.x + "," + CENTER.y);
        } catch (Exception e) {
            Log.w(TAG, "measureScreen fallback", e);
        }
    }

    // === gestures ===
    private void doubleTap(PointF c, long eachTap, long gap) {
        tap(c, eachTap);
        h.postDelayed(() -> tap(c, eachTap), gap);
    }

    private void tap(PointF c, long dur) {
        if (Build.VERSION.SDK_INT < 24) return;
        try {
            Path path = new Path(); path.moveTo(c.x, c.y);
            GestureDescription.StrokeDescription stroke =
                    new GestureDescription.StrokeDescription(path, 0, Math.max(60, dur));
            boolean ok = dispatchGesture(new GestureDescription.Builder().addStroke(stroke).build(),
                    new GestureResultCallback() {
                        @Override public void onCompleted(GestureDescription g) { Log.d(TAG, "Tap completed @" + c.x + "," + c.y); }
                        @Override public void onCancelled(GestureDescription g) { Log.w(TAG, "Tap cancelled @" + c.x + "," + c.y); }
                    }, null);
            Log.d(TAG, "tap @" + c.x + "," + c.y + " -> dispatch=" + ok);
        } catch (Exception e) { Log.e(TAG, "tap error", e); }
    }

    private void swipeUp(long durMs, int distPx) {
        if (Build.VERSION.SDK_INT < 24) return;
        float sx=W*0.5f, sy=H*0.65f, ex=sx, ey=Math.max(0, sy - distPx);
        doSwipe(sx,sy,ex,ey,durMs);
    }

    private void swipeDown(long durMs, int distPx) {
        if (Build.VERSION.SDK_INT < 24) return;
        float sx=W*0.5f, sy=H*0.35f, ex=sx, ey=Math.min(H, sy + distPx);
        doSwipe(sx,sy,ex,ey,durMs);
    }

    @RequiresApi(24)
    private void doSwipe(float sx, float sy, float ex, float ey, long dur) {
        try {
            Path p = new Path(); p.moveTo(sx, sy); p.lineTo(ex, ey);
            GestureDescription.StrokeDescription stroke =
                    new GestureDescription.StrokeDescription(p, 0, Math.max(150, dur));
            boolean ok = dispatchGesture(new GestureDescription.Builder().addStroke(stroke).build(),
                    null, null);
            Log.d(TAG, String.format(Locale.ROOT,"swipe (%.0f,%.0f)->(%.0f,%.0f) dispatch=%s", sx,sy,ex,ey, ok));
        } catch (Exception e) { Log.e(TAG, "swipe error", e); }
    }
}
