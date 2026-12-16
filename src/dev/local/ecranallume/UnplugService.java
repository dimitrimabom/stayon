package dev.local.ecranallume;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ServiceInfo;
import android.database.ContentObserver;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.provider.Settings;

/**
 * Tourne seulement pendant que l'écran est maintenu allumé : Android ne signale
 * le débranchement qu'à une application en cours d'exécution.
 */
public class UnplugService extends Service {
    private static final String CHANNEL = "awake";

    private final BroadcastReceiver unplugged = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (!Awake.autoOff(context)) return;
            Awake.turnOff(context);
            stopSelf();
        }
    };

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable expire = () -> {
        Awake.turnOff(this);
        stopSelf();
    };

    /** S'arrête si la veille est rétablie autrement (tuile, application, réglages). */
    private final ContentObserver observer = new ContentObserver(new Handler(Looper.getMainLooper())) {
        @Override
        public void onChange(boolean selfChange) {
            if (!Awake.isOn(UnplugService.this)) stopSelf();
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();
        registerReceiver(unplugged, new IntentFilter(Intent.ACTION_POWER_DISCONNECTED));
        getContentResolver().registerContentObserver(
                Settings.System.getUriFor(Settings.System.SCREEN_OFF_TIMEOUT), false, observer);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        getSystemService(NotificationManager.class).createNotificationChannel(
                new NotificationChannel(CHANNEL, "Écran maintenu allumé",
                        NotificationManager.IMPORTANCE_LOW));
        Notification notification = new Notification.Builder(this, CHANNEL)
                .setSmallIcon(R.drawable.ic_tile)
                .setContentTitle("Écran maintenu allumé")
                .setContentText(Awake.until(this) != null ? "Se désactive à " + Awake.until(this) + "."
                        : "Se désactive au débranchement.")
                .setContentIntent(PendingIntent.getActivity(this, 0,
                        new Intent(this, MainActivity.class), PendingIntent.FLAG_IMMUTABLE))
                .setOngoing(true)
                .build();
        startForeground(1, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);

        // Relancé par le système : le câble a pu être retiré entre-temps.
        if (Awake.expired(this)
                || intent == null && Awake.autoOff(this) && !Awake.isPlugged(this)) {
            Awake.turnOff(this);
            stopSelf();
        }
        handler.removeCallbacks(expire);
        long end = Awake.deadline(this);
        if (end > System.currentTimeMillis()) {
            handler.postDelayed(expire, end - System.currentTimeMillis());
        }
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacks(expire);
        unregisterReceiver(unplugged);
        getContentResolver().unregisterContentObserver(observer);
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
