package nl.michiel.updater;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;

public final class Schedule {

    static final long INTERVAL = 24L * 60L * 60L * 1000L;

    private Schedule() {
    }

    static PendingIntent intent(Context ctx) {
        Intent i = new Intent(ctx, AlarmReceiver.class);
        return PendingIntent.getBroadcast(ctx, 0, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static void set(Context ctx, boolean enabled) {
        AlarmManager am = ctx.getSystemService(AlarmManager.class);
        if (enabled) {
            am.setInexactRepeating(AlarmManager.ELAPSED_REALTIME,
                    SystemClock.elapsedRealtime() + INTERVAL, INTERVAL, intent(ctx));
        } else {
            am.cancel(intent(ctx));
        }
        ctx.getSharedPreferences(Updater.PREFS, Context.MODE_PRIVATE)
                .edit().putBoolean("auto", enabled).apply();
    }

    static boolean enabled(Context ctx) {
        return ctx.getSharedPreferences(Updater.PREFS, Context.MODE_PRIVATE)
                .getBoolean("auto", true);
    }
}
