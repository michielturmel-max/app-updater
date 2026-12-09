package nl.michiel.updater;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.IBinder;

public class UpdateService extends Service {

    static final String CHANNEL = "updates";
    static final int ID = 42;

    private NotificationManager nm;

    @Override
    public void onCreate() {
        super.onCreate();
        nm = getSystemService(NotificationManager.class);
        NotificationChannel ch = new NotificationChannel(CHANNEL, "App updates",
                NotificationManager.IMPORTANCE_LOW);
        ch.setShowBadge(false);
        nm.createNotificationChannel(ch);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        startForeground(ID, note("Controleren op updates…"));
        new Thread(() -> {
            Updater.runAll(this, line -> {
                android.util.Log.i("updater", line);
                nm.notify(ID, note(line));
            });
            nm.cancel(ID);
            stopForeground(STOP_FOREGROUND_REMOVE);
            stopSelf();
        }, "updater").start();
        return START_NOT_STICKY;
    }

    private Notification note(String text) {
        return new Notification.Builder(this, CHANNEL)
                .setSmallIcon(android.R.drawable.stat_notify_sync)
                .setContentTitle("App Updater")
                .setContentText(text)
                .setOngoing(true)
                .build();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
