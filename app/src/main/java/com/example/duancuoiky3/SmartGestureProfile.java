package com.example.duancuoiky3;

import android.graphics.Path;
import android.graphics.Point;

public class SmartGestureProfile {

    public enum App { TIKTOK, FACEBOOK, INSTAGRAM, YOUTUBE, OTHER }

    private final App app;

    public SmartGestureProfile(App app) { this.app = app; }

    public static App fromPackage(String pkg) {
        if (pkg == null) return App.OTHER;
        if (pkg.startsWith("com.ss.android.ugc.trill") || pkg.contains("musically")) return App.TIKTOK;
        if (pkg.startsWith("com.facebook.katana") || pkg.startsWith("com.facebook.lite")) return App.FACEBOOK;
        if (pkg.startsWith("com.instagram.")) return App.INSTAGRAM;
        if (pkg.startsWith("com.google.android.youtube")) return App.YOUTUBE;
        return App.OTHER;
    }

    public Path pathNext(Point s) {
        float x = s.x * 0.5f;
        float y1 = s.y * 0.72f, y2 = s.y * 0.26f;
        Path p = new Path(); p.moveTo(x, y1); p.lineTo(x, y2);
        return p;
    }


    public Path pathLike(Point s) {
        float x = s.x * 0.5f, y = s.y * 0.5f;
        Path p = new Path(); p.moveTo(x, y); p.lineTo(x, y + 1);
        return p;
    }

    public Path pathPlayPause(Point s) {
        float x = s.x * 0.5f, y = s.y * 0.5f;
        Path p = new Path(); p.moveTo(x, y); p.lineTo(x, y + 1);
        return p;
    }

    public Path pathScrollUp(Point s)  { float x=s.x*0.5f, y1=s.y*0.6f, y2=s.y*0.2f; Path p=new Path(); p.moveTo(x,y1); p.lineTo(x,y2); return p; }
    public Path pathScrollDown(Point s){ float x=s.x*0.5f, y1=s.y*0.3f, y2=s.y*0.75f; Path p=new Path(); p.moveTo(x,y1); p.lineTo(x,y2); return p; }

    public Path pathComment(Point s) {
        switch (app) {
            case TIKTOK:     return tapXY(s, 0.92f, 0.62f);
            case INSTAGRAM:  return tapXY(s, 0.90f, 0.56f);
            case FACEBOOK:   return tapXY(s, 0.84f, 0.95f);
            case YOUTUBE:    return tapXY(s, 0.50f, 0.92f);
            default:         return tapXY(s, 0.50f, 0.90f);
        }
    }

    public Path pathFollow(Point s) {
        switch (app) {
            case TIKTOK:     return tapXY(s, 0.92f, 0.44f);
            case INSTAGRAM:  return tapXY(s, 0.85f, 0.16f);
            case FACEBOOK:   return tapXY(s, 0.18f, 0.92f);
            case YOUTUBE:    return tapXY(s, 0.25f, 0.90f);
            default:         return tapXY(s, 0.88f, 0.18f);
        }
    }

    public Path pathShare(Point s) {
        switch (app) {
            case TIKTOK:     return tapXY(s, 0.92f, 0.80f);
            case INSTAGRAM:  return tapXY(s, 0.90f, 0.70f);
            case FACEBOOK:   return tapXY(s, 0.94f, 0.94f);
            case YOUTUBE:    return tapXY(s, 0.88f, 0.14f);
            default:         return tapXY(s, 0.90f, 0.85f);
        }
    }

    public Path pathMuteToggle(Point s) {
        switch (app) {
            case TIKTOK:     return tapXY(s, 0.10f, 0.12f); // góc trái trên
            case INSTAGRAM:  return tapXY(s, 0.12f, 0.12f);
            case FACEBOOK:   return tapXY(s, 0.12f, 0.12f);
            case YOUTUBE:    return tapXY(s, 0.87f, 0.90f); // biểu tượng loa playback
            default:         return tapXY(s, 0.12f, 0.12f);
        }
    }

    private Path tapXY(Point s, float rx, float ry) {
        float x = s.x * rx, y = s.y * ry;
        Path p = new Path(); p.moveTo(x, y); p.lineTo(x, y + 1);
        return p;
    }
}
