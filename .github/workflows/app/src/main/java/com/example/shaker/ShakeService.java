package com.example.shaker;

import android.app.*;
import android.content.Intent;
import android.media.AudioAttributes;
import android.os.*;
import java.util.Random;

public class ShakeService extends Service {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Random random = new Random();
    private Vibrator vibrator;
    private PowerManager.WakeLock wakeLock;
    private int power, pulse, pause, chaos;

    private final Runnable shake = new Runnable() {
        @Override
        public void run() {
            int length = vary(pulse);
            int strength = Math.max(1, Math.min(255, vary(power)));
            VibrationEffect effect = VibrationEffect.createOneShot(length,
                    vibrator.hasAmplitudeControl() ? strength : VibrationEffect.DEFAULT_AMPLITUDE);
            // USAGE_ALARM, чтобы система не глушила вибрацию в фоне
            vibrator.vibrate(effect, new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM).build());
            handler.postDelayed(this, length + vary(pause));
        }
    };

    private final Runnable timeout = this::stopSelf;

    private int vary(int base) {
        double k = 1 + (random.nextDouble() * 2 - 1) * chaos / 100.0;
        return Math.max(10, (int) (base * k));
    }

    @Override
    public void onCreate() {
        super.onCreate();
        vibrator = getSystemService(Vibrator.class);
        wakeLock = getSystemService(PowerManager.class)
                .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "shaker:shake");
        wakeLock.setReferenceCounted(false);
        getSystemService(NotificationManager.class).createNotificationChannel(
                new NotificationChannel("shake", "Тряска", NotificationManager.IMPORTANCE_LOW));
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent == null || "stop".equals(intent.getAction())) {
            stopSelf();
            return START_NOT_STICKY;
        }
        PendingIntent stop = PendingIntent.getService(this, 0,
                new Intent(this, ShakeService.class).setAction("stop"),
                PendingIntent.FLAG_IMMUTABLE);
        startForeground(1, new Notification.Builder(this, "shake")
                .setSmallIcon(android.R.drawable.ic_media_play)
                .setContentTitle("Тряска включена")
                .addAction(new Notification.Action.Builder(null, "Стоп", stop).build())
                .build());

        power = intent.getIntExtra("power", 200);
        pulse = intent.getIntExtra("pulse", 80);
        pause = intent.getIntExtra("pause", 60);
        chaos = intent.getIntExtra("chaos", 50);
        int minutes = intent.getIntExtra("minutes", 0);

        handler.removeCallbacksAndMessages(null);
        wakeLock.acquire();
        handler.post(shake);
        if (minutes > 0) handler.postDelayed(timeout, minutes * 60_000L);
        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        vibrator.cancel();
        if (wakeLock.isHeld()) wakeLock.release();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }
}
