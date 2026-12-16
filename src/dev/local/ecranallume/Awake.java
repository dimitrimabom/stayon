package dev.local.ecranallume;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.UiModeManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.os.BatteryManager;
import android.provider.Settings;
import android.service.quicksettings.TileService;

/** Active ou désactive la mise en veille en changeant le délai d'extinction de l'écran. */
final class Awake {
    private static final int NEVER = Integer.MAX_VALUE;
    private static final int DEFAULT_TIMEOUT = 30_000;
    private static final String PREVIOUS = "previous_timeout";

    private Awake() {}

    static boolean isOn(Context context) {
        return timeout(context) == NEVER;
    }

    /** Nécessite l'autorisation « Modifier les paramètres système ». */
    static void toggle(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("awake", Context.MODE_PRIVATE);
        int next;
        if (isOn(context)) {
            next = prefs.getInt(PREVIOUS, DEFAULT_TIMEOUT);
        } else {
            prefs.edit().putInt(PREVIOUS, timeout(context)).apply();
            next = NEVER;
        }
        setTimeout(context, next);
        schedule(context, next == NEVER ? minutes(context) : 0);
        syncService(context);
    }

    /** Rétablit la veille habituelle, y compris sans que l'application soit ouverte. */
    static void turnOff(Context context) {
        if (!isOn(context) || !Settings.System.canWrite(context)) return;
        setTimeout(context, prefs(context).getInt(PREVIOUS, DEFAULT_TIMEOUT));
        schedule(context, 0);
        TileService.requestListeningState(context,
                new ComponentName(context, AwakeTileService.class));
    }

    static boolean autoOff(Context context) {
        return prefs(context).getBoolean("auto_off", true);
    }

    static void setAutoOff(Context context, boolean enabled) {
        prefs(context).edit().putBoolean("auto_off", enabled).apply();
        syncService(context);
    }

    /** La surveillance du câble ne tourne que lorsqu'elle sert. */
    static void syncService(Context context) {
        Intent service = new Intent(context, UnplugService.class);
        if (isOn(context) && (autoOff(context) || deadline(context) > 0)) {
            context.startForegroundService(service);
        } else {
            context.stopService(service);
        }
    }

    static final String EXPIRE = "dev.local.ecranallume.EXPIRE";

    /** Durée du mode temporaire en minutes, 0 pour le mode permanent. */
    static int minutes(Context context) {
        return prefs(context).getInt("minutes", 0);
    }

    static void setMinutes(Context context, int minutes) {
        prefs(context).edit().putInt("minutes", minutes).apply();
        schedule(context, isOn(context) ? minutes : 0);
        syncService(context);
    }

    static int theme(Context context) {
        return prefs(context).getInt("theme", UiModeManager.MODE_NIGHT_AUTO);
    }

    static void setTheme(Context context, int mode) {
        prefs(context).edit().putInt("theme", mode).apply();
    }

    /** Heure de fin, en millisecondes, ou 0. */
    static long deadline(Context context) {
        return prefs(context).getLong("deadline", 0);
    }

    static String until(Context context) {
        long end = deadline(context);
        return end == 0 ? null
                : android.text.format.DateFormat.getTimeFormat(context).format(new java.util.Date(end));
    }

    private static void schedule(Context context, int minutes) {
        long end = minutes == 0 ? 0 : System.currentTimeMillis() + minutes * 60_000L;
        prefs(context).edit().putLong("deadline", end).apply();
        setAlarm(context);
    }

    static void setAlarm(Context context) {
        AlarmManager alarms = context.getSystemService(AlarmManager.class);
        PendingIntent expire = PendingIntent.getBroadcast(context, 0,
                new Intent(context, RestartReceiver.class).setAction(EXPIRE),
                PendingIntent.FLAG_IMMUTABLE);
        alarms.cancel(expire);
        long end = deadline(context);
        if (end > 0) alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, end, expire);
    }

    static boolean expired(Context context) {
        long end = deadline(context);
        return end > 0 && System.currentTimeMillis() >= end;
    }

    static boolean isPlugged(Context context) {
        Intent battery = context.registerReceiver(null,
                new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        return battery != null && battery.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) != 0;
    }

    private static void setTimeout(Context context, int value) {
        Settings.System.putInt(context.getContentResolver(),
                Settings.System.SCREEN_OFF_TIMEOUT, value);
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("awake", Context.MODE_PRIVATE);
    }

    /** Le délai qui s'applique quand la veille est normale, en toutes lettres. */
    static String duration(Context context) {
        int seconds = timeout(context) / 1000;
        return seconds < 60 ? seconds + " secondes"
                : seconds < 120 ? "1 minute" : seconds / 60 + " minutes";
    }

    static boolean hasTile(Context context) {
        return context.getSharedPreferences("awake", Context.MODE_PRIVATE)
                .getBoolean("tile_added", false);
    }

    static void setTile(Context context, boolean added) {
        context.getSharedPreferences("awake", Context.MODE_PRIVATE)
                .edit().putBoolean("tile_added", added).apply();
    }

    private static int timeout(Context context) {
        return Settings.System.getInt(context.getContentResolver(),
                Settings.System.SCREEN_OFF_TIMEOUT, DEFAULT_TIMEOUT);
    }
}
