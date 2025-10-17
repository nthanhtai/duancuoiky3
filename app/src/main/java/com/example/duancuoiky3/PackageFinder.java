package com.example.duancuoiky3;

import android.content.Context;
import android.content.pm.PackageManager;

import java.text.Normalizer;
import java.util.Locale;

/** Tìm package app từ câu nói và kiểm tra app có cài không. */
public class PackageFinder {

    public static boolean isInstalled(Context c, String pkg) {
        try { c.getPackageManager().getPackageInfo(pkg, 0); return true; }
        catch (PackageManager.NameNotFoundException e) { return false; }
    }

    private static String norm(String s) {
        if (s == null) return "";
        s = Normalizer.normalize(s, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        return s.toLowerCase(Locale.ROOT).replaceAll("\\s+"," ").trim();
    }

    private static boolean has(String base, String... keys){
        for (String k : keys) if (base.contains(k)) return true;
        return false;
    }

    public static String guessInstalledPackageBySpeech(Context c, String speech){
        String t = norm(speech);

        // TikTok / Trill / Musically
        if (has(t, "tiktok","tick tock","trill","musically","ti tock","ti tok")) {
            if (isInstalled(c,"com.ss.android.ugc.trill")) return "com.ss.android.ugc.trill";
            // có thể thêm fallback khác nếu bạn dùng bản khác
            return "com.ss.android.ugc.trill";
        }

        if (has(t, "facebook","fe so buc","phay buc","phây búc","phây")) {
            if (isInstalled(c,"com.facebook.katana")) return "com.facebook.katana";
            if (isInstalled(c,"com.facebook.lite"))   return "com.facebook.lite";
            return "com.facebook.katana";
        }

        // Instagram
        if (has(t, "instagram","ins ta","in to gram","ín tờ gram")) {
            return "com.instagram.android";
        }

        // YouTube
        if (has(t, "youtube","du tup","yeu tup","youtub","yút tup")) {
            return "com.google.android.youtube";
        }

        // Zalo
        if (has(t, "zalo","gia lo")) {
            return "com.zing.zalo";
        }

        return null;
    }
}
