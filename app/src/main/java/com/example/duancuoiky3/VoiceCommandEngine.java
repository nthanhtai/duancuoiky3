package com.example.duancuoiky3;

import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

import java.text.Normalizer;
import java.util.Locale;

public class VoiceCommandEngine {

    private final Context ctx;
    private final boolean DEBUG_TOAST = false; // bật true nếu muốn hiện chuỗi Google nghe được

    public VoiceCommandEngine(Context context) { this.ctx = context.getApplicationContext(); }

    public void handle(String raw) {
        if (DEBUG_TOAST) {
            Toast.makeText(ctx, "Nghe: " + raw, Toast.LENGTH_SHORT).show();
        }

        String t = norm(raw);
        // Nếu chưa cần DB, có thể comment dòng dưới
        try { new FavoritesStore(ctx).addAuto(raw); } catch (Throwable ignore) {}

        // ===== Điều khiển playback/gesture =====
        if (any(t, "tam dung","tạm dừng","pause","dung","dừng","tạm ngừng","ngừng")) {
            ctx.sendBroadcast(new Intent(Actions.ACTION_PLAY_PAUSE)); return;
        }
        if (any(t, "phat tiep","tiếp tục","play","phat","phát","tiếp tục phát")) {
            ctx.sendBroadcast(new Intent(Actions.ACTION_PLAY_PAUSE)); return;
        }
        if (any(t, "tha tim","trai tim","trái tim","yeu thich","yêu thích","like","tym")) {
            ctx.sendBroadcast(new Intent(Actions.ACTION_LIKE)); return;
        }
        if (any(t, "luot","lướt","lượt","next","ke tiep","kế tiếp","vuot len","vượt lên","kéo lên")) {
            ctx.sendBroadcast(new Intent(Actions.ACTION_SCROLL_UP)); return;
        }
        if (any(t, "quay lai","quay lại","previous","truoc do","trước đó","vuot xuong","vượt xuống","lui","kéo xuống")) {
            ctx.sendBroadcast(new Intent(Actions.ACTION_SCROLL_DOWN)); return;
        }

        // ===== “mở + tên app” ở đầu câu hoặc giữa câu =====
        if (t.contains(" mo ") || t.startsWith("mo ") || t.startsWith("mở ") || t.contains(" mở ")) {
            // Lấy phần sau từ "mo|mở"
            String rest = t.replaceFirst(".*\\b(mo|mở)\\s+", "");
            String pkg = guessByName(rest);
            if (pkg != null) { AppOpener.open(ctx, pkg); return; }
        }

        // Fallback: đoán theo nội dung chung
        String pkg = guessByName(t);
        if (pkg != null) { AppOpener.open(ctx, pkg); }
    }

    // ---------- helpers ----------
    private static boolean any(String base, String... keys){
        for (String k : keys) if (base.contains(k)) return true;
        return false;
    }

    public static String norm(String s) {
        if (s == null) return "";
        s = Normalizer.normalize(s, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        s = s.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9\\s]", " ")
                .replaceAll("\\s+", " ")
                .trim();
        // Các biến thể thường gặp do nhận sai
        s = s.replace("vid eo","video")
                .replace("vi deo","video")
                .replace("vi deo","video")
                .replace("vi deo","video")
                .replace("vidio","video")
                .replace("vido","video")
                .replace("vi dio","video");
        return s;
    }

    private static String guessByName(String t) {
        // TikTok
        if (any(t, "tiktok","tik tok","tíc tốc","tít tóc","tít tọc","tít tok","tik tock"))
            return "com.ss.android.ugc.trill"; // AppOpener sẽ thử thêm musically

        // Facebook
        if (any(t, "facebook","phây","phê búc","fb"))
            return "com.facebook.katana";

        // Instagram
        if (any(t, "instagram","ins ta","ig","ín tờ gram"))
            return "com.instagram.android";

        // YouTube
        if (any(t, "youtube","du tup","yu tup","youtub","giu tup","yêu túp"))
            return "com.google.android.youtube";

        // Zalo (ví dụ thêm)
        if (any(t, "zalo"))
            return "com.zing.zalo";

        return null;
    }
}
