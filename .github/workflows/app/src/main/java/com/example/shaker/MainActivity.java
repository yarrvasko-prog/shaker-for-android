package com.example.shaker;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.widget.*;

public class MainActivity extends Activity {
    private LinearLayout root;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(48, 48, 48, 48);

        SeekBar power = slider("Сила", 255, 200);
        SeekBar pulse = slider("Длина толчка, мс", 500, 80);
        SeekBar pause = slider("Пауза, мс", 1000, 60);
        SeekBar chaos = slider("Случайность, %", 100, 50);
        SeekBar minutes = slider("Таймер, мин (0 = без таймера)", 60, 0);

        button("Старт").setOnClickListener(v -> startForegroundService(
                new Intent(this, ShakeService.class)
                        .putExtra("power", power.getProgress())
                        .putExtra("pulse", pulse.getProgress())
                        .putExtra("pause", pause.getProgress())
                        .putExtra("chaos", chaos.getProgress())
                        .putExtra("minutes", minutes.getProgress())));
        button("Стоп").setOnClickListener(v ->
                stopService(new Intent(this, ShakeService.class)));

        ScrollView scroll = new ScrollView(this);
        scroll.setFitsSystemWindows(true);
        scroll.addView(root);
        setContentView(scroll);

        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
    }

    private SeekBar slider(String name, int max, int value) {
        TextView label = new TextView(this);
        label.setText(name + ": " + value);
        SeekBar bar = new SeekBar(this);
        bar.setMax(max);
        bar.setProgress(value);
        bar.setPadding(32, 24, 32, 48);
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean user) {
                label.setText(name + ": " + p);
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
        root.addView(label);
        root.addView(bar);
        return bar;
    }

    private Button button(String text) {
        Button b = new Button(this);
        b.setText(text);
        root.addView(b);
        return b;
    }
}
