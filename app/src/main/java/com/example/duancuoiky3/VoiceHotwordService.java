package com.example.duancuoiky3;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.app.usage.UsageStats;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class VoiceHotwordService extends Service {

    private static final String TAG = "VoiceService";
    private static final String CH_ID = "vg_hotword";
    private static final int NOTI_ID = 1010;

    private static final float MIN_CONFIDENCE = 0.20f;
    private static final int   MIN_TEXT_LEN   = 2;

    private final Handler h = new Handler();
    private SpeechRecognizer sr;

    private AudioManager audioManager;
    private AudioFocusRequest audioFocusRequest;
    private float lastRms = -50f;

    // Theo dõi thay đổi AudioFocus để debug
    private final AudioManager.OnAudioFocusChangeListener focusCb = change ->
            Log.d(TAG, "AudioFocus change=" + change);

    @Override public void onCreate() {
        super.onCreate();
        if (!Prefs.getBool(this, Prefs.KEY_CONTINUOUS_LISTEN, true)) { stopSelf(); return; }

        createChannel();
        startForeground(NOTI_ID, buildNoti(getString(R.string.noti_listening)));

        audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        buildAudioFocusRequest();
        startListening();
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (!Prefs.getBool(this, Prefs.KEY_CONTINUOUS_LISTEN, true)) { stopSelf(); return START_NOT_STICKY; }
        return START_STICKY;
    }

    @Override public void onDestroy() {
        super.onDestroy();
        releaseRecognizer();
        abandonAudioFocus();
    }

    @Nullable @Override public IBinder onBind(Intent intent) { return null; }

    // ==================== Recognition loop ====================
    private void startListening() {
        try {
            if (!isScreenOn()) { h.postDelayed(this::startListening, 900); return; }
            if (!SpeechRecognizer.isRecognitionAvailable(this)) {
                toast("Thiết bị thiếu 'Speech Services by Google'. Hãy cài/cập nhật rồi mở lại.");
                stopSelf(); return;
            }

            requestAudioFocus();

            releaseRecognizer();
            sr = SpeechRecognizer.createSpeechRecognizer(this);
            sr.setRecognitionListener(new RecognitionListener() {
                @Override public void onReadyForSpeech(Bundle params) {}
                @Override public void onBeginningOfSpeech() {}
                @Override public void onRmsChanged(float rmsdB) { lastRms = rmsdB; }
                @Override public void onBufferReceived(byte[] buffer) {}
                @Override public void onEndOfSpeech() {}
                @Override public void onError(int error) { Log.w(TAG, "onError=" + error); restart(); }
                @Override public void onResults(Bundle results) { handleResults(results); restart(); }
                @Override public void onPartialResults(Bundle partialResults) {}
                @Override public void onEvent(int eventType, Bundle params) {}
            });

            Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "vi-VN");
            i.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5);
            i.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false);
            i.putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true);

            sr.startListening(i);
        } catch (Exception e) {
            Log.e(TAG, "startListening error", e);
            restart();
        }
    }

    private void handleResults(Bundle results) {
        if (results == null || !isScreenOn()) return;
        ArrayList<String> list = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
        float[] confs = results.getFloatArray(RecognizerIntent.EXTRA_CONFIDENCE_SCORES);
        if (list == null || list.isEmpty()) return;

        boolean inVideoApp = isInVideoApp();
        for (int i = 0; i < list.size(); i++) {
            String raw = list.get(i);
            float conf = (confs != null && i < confs.length) ? confs[i] : 1.0f;
            if (raw == null) continue;

            String t = norm(raw);
            if (t.length() < MIN_TEXT_LEN || conf < MIN_CONFIDENCE) continue;

            Log.d(TAG, "Heard: " + t + " (conf=" + conf + ", rms=" + lastRms + ")");

            // 1) App video: chạy gesture luôn
            if (inVideoApp && tryGesture(t)) return;

            // 2) Mở app
            if (tryOpenApp(t)) return;

            // 3) Dự phòng câu rời rạc
            if (inVideoApp && tryGestureLoose(t)) return;
        }
    }

    private boolean tryGesture(String t) {
        Log.d(TAG, "tryGesture('" + t + "')");

        // LƯỚT LÊN
        if (containsAny(t, "luot", "lướt", "lượt", "next", "ke tiep", "kế tiếp",
                "vuot len", "vượt lên", "keo len", "kéo lên", "tiep theo", "tiếp theo")) {
            Log.d(TAG, "-> SCROLL_UP"); send(Actions.ACTION_SCROLL_UP); return true;
        }
        // LƯỚT XUỐNG
        if (containsAny(t, "quay lai", "quay lại", "previous", "truoc do", "trước đó",
                "vuot xuong", "vượt xuống", "lui", "keo xuong", "kéo xuống", "back")) {
            Log.d(TAG, "-> SCROLL_DOWN"); send(Actions.ACTION_SCROLL_DOWN); return true;
        }
        // THẢ TIM
        Log.d(TAG, "Checking LIKE keywords for: '" + t + "'");
        if (containsAny(t, "like", "tym", "tim", "trai tim", "trái tim",
                "tha tim", "thả tim", "yeu thich", "yêu thích")) {
            Log.d(TAG, "-> LIKE MATCHED!"); send(Actions.ACTION_LIKE); return true;
        }
        // PHÁT/TẠM DỪNG
        if (containsAny(t, "tam dung", "tạm dừng", "pause", "dung", "dừng", "ngung", "ngừng",
                "phat", "phát", "play", "tiep tuc", "tiếp tục", "choi", "chơi", "stop")) {
            Log.d(TAG, "-> PLAY_PAUSE"); send(Actions.ACTION_PLAY_PAUSE); return true;
        }
        return false;
    }

    private boolean tryGestureLoose(String t) {
        if (containsAny(t, "tha tim", "th tim", "tha team", "tha tin", "lai", "like di")) {
            Log.d(TAG, "-> LIKE (loose)"); send(Actions.ACTION_LIKE); return true;
        }
        if (containsAny(t, "ke tiep", "ke tip", "ketiep", "ke-tiep", "next di", "next di di")) {
            Log.d(TAG, "-> SCROLL_UP (loose)"); send(Actions.ACTION_SCROLL_UP); return true;
        }
        if (containsAny(t, "quay lai", "ve truoc", "back di")) {
            Log.d(TAG, "-> SCROLL_DOWN (loose)"); send(Actions.ACTION_SCROLL_DOWN); return true;
        }
        if (containsAny(t, "dung", "dung di", "play di", "phat di", "tiep tuc di")) {
            Log.d(TAG, "-> PLAY_PAUSE (loose)"); send(Actions.ACTION_PLAY_PAUSE); return true;
        }
        return false;
    }

    private boolean tryOpenApp(String t) {
        String pkg = null;

        if (t.startsWith("mo ") || t.startsWith("mở ") || t.contains(" mo ") || t.contains(" mở ")) {
            String rest = t.replaceFirst(".*\\b(mo|mở)\\s+", "");
            pkg = guessPkg(rest);
        }
        if (pkg == null) pkg = guessPkg(t);

        if (pkg != null) {
            Log.d(TAG, "Open app: " + pkg);
            AppOpener.open(getApplicationContext(), pkg);
            return true;
        }
        return false;
    }

    private String guessPkg(String t) {
        t = norm(t);
        if (t.contains("tiktok") || t.contains("tik tok") || t.contains("tíc tốc") || t.contains("tit toc"))
            return "com.ss.android.ugc.trill";
        if (t.contains("facebook") || t.contains("phay") || t.contains("phê búc") || t.contains("fb"))
            return "com.facebook.katana";
        if (t.contains("instagram") || t.contains("ins ta") || t.contains("ig"))
            return "com.instagram.android";
        if (t.contains("youtube") || t.contains("du tup") || t.contains("yu tup") || t.contains("youtub"))
            return "com.google.android.youtube";
        if (t.contains("zalo")) return "com.zing.zalo";
        return null;
    }

    private void send(String action) {
        // Broadcast nội bộ (tránh receiver bên ngoài)
        Intent i = new Intent(action).setPackage(getPackageName());
        sendBroadcast(i);
    }

    // ==================== Helpers ====================
    private static String norm(String s) {
        if (s == null) return "";
        s = Normalizer.normalize(s, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9\\s]", " ")
                .replaceAll("\\s+", " ")
                .trim();
        // gom vài lỗi nghe sai
        s = s.replace("th tim", "tha tim");
        return s;
    }

    private boolean containsAny(String base, String... keys) {
        for (String k : keys) if (base.contains(k)) return true;
        return false;
    }

    private boolean isScreenOn() {
        try {
            PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
            return pm != null && (Build.VERSION.SDK_INT >= 20 ? pm.isInteractive() : pm.isScreenOn());
        } catch (Exception e) { return true; }
    }

    private boolean isInVideoApp() {
        String p = getCurrentForegroundApp();
        if (p == null) return true;
        p = p.toLowerCase(Locale.ROOT);
        return p.contains("tiktok") || p.contains("facebook")
                || p.contains("instagram") || p.contains("youtube");
    }

    private String getCurrentForegroundApp() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                UsageStatsManager usage = (UsageStatsManager) getSystemService(USAGE_STATS_SERVICE);
                if (usage == null) return null;
                long t = System.currentTimeMillis();
                List<UsageStats> stats = usage.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, t - 3000, t);
                if (stats == null || stats.isEmpty()) return null;
                UsageStats recent = null;
                for (UsageStats s : stats)
                    if (recent == null || s.getLastTimeUsed() > recent.getLastTimeUsed()) recent = s;
                return recent != null ? recent.getPackageName() : null;
            }
        } catch (Throwable ignore) {}
        return null;
    }

    private void restart() {
        if (!Prefs.getBool(this, Prefs.KEY_CONTINUOUS_LISTEN, true)) { stopSelf(); return; }
        h.postDelayed(this::startListening, 300);
    }

    private void releaseRecognizer() {
        try { if (sr != null) { sr.destroy(); sr = null; } } catch (Exception ignore) {}
    }

    // ==================== Audio Focus ====================
    private void buildAudioFocusRequest() {
        if (audioManager == null) return;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            audioFocusRequest = new AudioFocusRequest.Builder(
                    AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
                    .setOnAudioFocusChangeListener(focusCb)
                    .setAudioAttributes(new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANT)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build())
                    .build();
        }
    }
    private void requestAudioFocus() {
        if (audioManager == null) return;
        int res;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && audioFocusRequest != null) {
            res = audioManager.requestAudioFocus(audioFocusRequest);
        } else {
            res = audioManager.requestAudioFocus(focusCb,
                    AudioManager.STREAM_MUSIC,
                    AudioManager.AUDIOFOCUS_GAIN_TRANSIENT);
        }
        Log.d(TAG, "AudioFocus: " + (res == AudioManager.AUDIOFOCUS_REQUEST_GRANTED ? "GRANTED" : "DENIED"));
    }
    private void abandonAudioFocus() {
        if (audioManager == null) return;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && audioFocusRequest != null) {
                audioManager.abandonAudioFocusRequest(audioFocusRequest);
            } else {
                audioManager.abandonAudioFocus(focusCb);
            }
        } catch (Exception ignore) {}
    }

    private void createChannel() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                NotificationManager nm = getSystemService(NotificationManager.class);
                if (nm != null) {
                    NotificationChannel ch = new NotificationChannel(
                            CH_ID, "Voice Glide Hotword", NotificationManager.IMPORTANCE_LOW);
                    ch.setDescription("Background voice listening");
                    nm.createNotificationChannel(ch);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "createChannel error", e);
        }
    }
    private Notification buildNoti(String content) {
        return new NotificationCompat.Builder(this, CH_ID)
                .setContentTitle(getString(R.string.noti_title))
                .setContentText(content)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setOngoing(true)
                .build();
    }

    private void toast(final String msg) {
        try {
            new Handler(Looper.getMainLooper()).post(() ->
                    Toast.makeText(getApplicationContext(), msg, Toast.LENGTH_LONG).show()
            );
        } catch (Exception ignore) {}
    }
}
