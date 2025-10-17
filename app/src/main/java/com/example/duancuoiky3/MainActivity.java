package com.example.duancuoiky3;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.speech.RecognizerIntent;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private static final int REQ_VOICE = 9911;
    private static final int REQ_MIC   = 1001;

    private TextView txtStatus;
    private ImageButton btnMic;

    private final BroadcastReceiver hotwordReceiver = new BroadcastReceiver() {
        @Override public void onReceive(android.content.Context c, android.content.Intent i) {
            if (Actions.ACTION_HOTWORD_TRIGGER.equals(i.getAction())) startVoiceInputAuto();
        }
    };

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_main);

        txtStatus = findViewById(R.id.txtStatus);
        btnMic    = findViewById(R.id.btnMic);
        btnMic.setOnClickListener(v -> startVoiceInputAuto());

        findViewById(R.id.tileTikTok).setOnClickListener(v -> {
            try { AppOpener.openTikTok(this); showFeedback("📱 Đang mở TikTok..."); }
            catch (Exception e) { Toast.makeText(this, "Không thể mở TikTok", Toast.LENGTH_SHORT).show(); }
        });
        findViewById(R.id.tileFacebook).setOnClickListener(v -> {
            try { AppOpener.openFacebook(this); showFeedback("📱 Đang mở Facebook..."); }
            catch (Exception e) { Toast.makeText(this, "Không thể mở Facebook", Toast.LENGTH_SHORT).show(); }
        });
        findViewById(R.id.tileInsta).setOnClickListener(v -> {
            try { AppOpener.openInstagram(this); showFeedback("📱 Đang mở Instagram..."); }
            catch (Exception e) { Toast.makeText(this, "Không thể mở Instagram", Toast.LENGTH_SHORT).show(); }
        });
        findViewById(R.id.tileYouTube).setOnClickListener(v -> {
            try { AppOpener.openYouTube(this); showFeedback("📱 Đang mở YouTube..."); }
            catch (Exception e) { Toast.makeText(this, "Không thể mở YouTube", Toast.LENGTH_SHORT).show(); }
        });

        findViewById(R.id.btnBack).setOnClickListener(v -> {
            sendBroadcast(new Intent(Actions.ACTION_SCROLL_DOWN));
            showFeedback("⬅️ Quay lại");
        });
        findViewById(R.id.btnNext).setOnClickListener(v -> {
            sendBroadcast(new Intent(Actions.ACTION_SCROLL_UP));
            showFeedback("➡️ Tiếp theo");
        });
        findViewById(R.id.btnPausePlay).setOnClickListener(v -> {
            sendBroadcast(new Intent(Actions.ACTION_PLAY_PAUSE));
            showFeedback("⏯️ Phát/Dừng");
        });
        findViewById(R.id.btnFav).setOnClickListener(v -> {
            sendBroadcast(new Intent(Actions.ACTION_LIKE));
            showFeedback("❤️ Thả tim");
        });

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            android.os.PowerManager pm = (android.os.PowerManager) getSystemService(POWER_SERVICE);
            if (pm != null && !pm.isIgnoringBatteryOptimizations(getPackageName())) {
                try {
                    Intent i = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
                    i.setData(android.net.Uri.parse("package:" + getPackageName()));
                    startActivity(i);
                } catch (Exception ignore) {}
            }
        }

        ensureMicAndStartService();
    }

    @Override
    protected void onStart() {
        super.onStart();
        IntentFilter f = new IntentFilter(Actions.ACTION_HOTWORD_TRIGGER);
        ReceiverUtils.register(this, hotwordReceiver, f);

        if (Prefs.getBool(this, Prefs.KEY_CONTINUOUS_LISTEN, true)) {
            try {
                Intent s = new Intent(this, VoiceHotwordService.class);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(s);
                else startService(s);
            } catch (Exception ignore) {
                Prefs.setBool(this, Prefs.KEY_CONTINUOUS_LISTEN, false);
            }
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        ReceiverUtils.unregister(this, hotwordReceiver);
    }

    private void startVoiceInputAuto() {
        try {
            Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "vi-VN");
            i.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5);
            i.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);
            i.putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true);

            btnMic.setEnabled(false);
            btnMic.setAlpha(0.5f);
            txtStatus.setText("🎤 Đang nghe lệnh...");

            startActivityForResult(i, REQ_VOICE);
        } catch (Exception e) {
            Toast.makeText(
                    this,
                    "Không mở được thu giọng nói. Cài/cập nhật 'Google' & 'Speech Services by Google', rồi thử lại.",
                    Toast.LENGTH_LONG
            ).show();
            resetUIState();
        }
    }

    private void resetUIState() {
        btnMic.setEnabled(true);
        btnMic.setAlpha(1f);
        txtStatus.setText(getString(R.string.status_hint));
    }

    private void showFeedback(String msg) {
        txtStatus.setText(msg);
        new Handler().postDelayed(() -> txtStatus.setText(getString(R.string.status_hint)), 1500);
    }

    private void ensureMicAndStartService() {
        try {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, REQ_MIC);
                return;
            }
            txtStatus.setText(getString(R.string.status_hint));
            if (Prefs.getBool(this, Prefs.KEY_CONTINUOUS_LISTEN, true)) {
                Intent s = new Intent(this, VoiceHotwordService.class);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(s);
                else startService(s);
            }
        } catch (Exception ignore) {
            txtStatus.setText("Không thể khởi động lắng nghe");
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_MIC) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                ensureMicAndStartService();
            } else {
                Toast.makeText(this, "Cần quyền microphone để sử dụng", Toast.LENGTH_LONG).show();
                txtStatus.setText("Chưa có quyền microphone");
                Prefs.setBool(this, Prefs.KEY_CONTINUOUS_LISTEN, false);
            }
        }
    }

    @Override
    protected void onActivityResult(int req, int res, @Nullable Intent data) {
        super.onActivityResult(req, res, data);
        resetUIState();
        if (req == REQ_VOICE && res == RESULT_OK && data != null) {
            ArrayList<String> results = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (results != null && !results.isEmpty()) {
                new VoiceCommandEngine(this).handle(results.get(0));
            } else {
                Toast.makeText(this, "Không nghe rõ, thử lại nhé", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
