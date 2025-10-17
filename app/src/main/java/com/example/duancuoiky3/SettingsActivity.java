package com.example.duancuoiky3;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class SettingsActivity extends AppCompatActivity {

    private SeekBar sbSensitivity, sbGesture, sbTap, sbGap;
    private TextView tvSenVal, tvGesVal, tvTapVal, tvGapVal;
    private Switch swContinuous;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        sbSensitivity = findViewById(R.id.sbSensitivity);
        sbGesture     = findViewById(R.id.sbGesture);
        sbTap         = findViewById(R.id.sbTap);
        sbGap         = findViewById(R.id.sbGap);

        tvSenVal = findViewById(R.id.tvSenVal);
        tvGesVal = findViewById(R.id.tvGesVal);
        tvTapVal = findViewById(R.id.tvTapVal);
        tvGapVal = findViewById(R.id.tvGapVal);

        swContinuous = findViewById(R.id.swContinuous);

        // set max cho SeekBar (tránh crash)
        sbSensitivity.setMax(100);
        sbGesture.setMax(400); // ms
        sbTap.setMax(200);
        sbGap.setMax(300);

        // load Prefs
        sbSensitivity.setProgress(Prefs.getInt(this, Prefs.KEY_SENSITIVITY, Prefs.DEF_SENSITIVITY));
        sbGesture.setProgress(Prefs.getInt(this, Prefs.KEY_GESTURE_MS, Prefs.DEF_GESTURE_MS));
        sbTap.setProgress(Prefs.getInt(this, Prefs.KEY_TAP_MS, Prefs.DEF_TAP_MS));
        sbGap.setProgress(Prefs.getInt(this, Prefs.KEY_GAP_MS, Prefs.DEF_GAP_MS));
        swContinuous.setChecked(Prefs.getBool(this, Prefs.KEY_CONTINUOUS_LISTEN, true));

        // hiển thị giá trị ban đầu
        tvSenVal.setText(String.valueOf(sbSensitivity.getProgress()));
        tvGesVal.setText(sbGesture.getProgress() + " ms");
        tvTapVal.setText(sbTap.getProgress() + " ms");
        tvGapVal.setText(sbGap.getProgress() + " ms");

        // listener
        sbSensitivity.setOnSeekBarChangeListener(new SB(v -> {
            Prefs.setInt(this, Prefs.KEY_SENSITIVITY, v);
            tvSenVal.setText(String.valueOf(v));
        }));
        sbGesture.setOnSeekBarChangeListener(new SB(v -> {
            Prefs.setInt(this, Prefs.KEY_GESTURE_MS, v);
            tvGesVal.setText(v + " ms");
        }));
        sbTap.setOnSeekBarChangeListener(new SB(v -> {
            Prefs.setInt(this, Prefs.KEY_TAP_MS, v);
            tvTapVal.setText(v + " ms");
        }));
        sbGap.setOnSeekBarChangeListener(new SB(v -> {
            Prefs.setInt(this, Prefs.KEY_GAP_MS, v);
            tvGapVal.setText(v + " ms");
        }));

        swContinuous.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Prefs.setBool(this, Prefs.KEY_CONTINUOUS_LISTEN, isChecked);
            if (isChecked) {
                ContextCompat.startForegroundService(this, new Intent(this, VoiceHotwordService.class));
            } else {
                stopService(new Intent(this, VoiceHotwordService.class));
            }
        });

        findViewById(R.id.btnIgnoreDoze).setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                try {
                    Intent i = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
                    i.setData(android.net.Uri.parse("package:" + getPackageName()));
                    startActivity(i);
                } catch (Exception ignored) {}
            }
        });


    }

    private static class SB implements SeekBar.OnSeekBarChangeListener {
        interface CB { void onChange(int v); }
        private final CB cb; SB(CB cb){ this.cb = cb; }
        @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) { cb.onChange(progress); }
        @Override public void onStartTrackingTouch(SeekBar seekBar) {}
        @Override public void onStopTrackingTouch(SeekBar seekBar) {}
    }
}
