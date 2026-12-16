package dev.local.ecranallume;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Après un redémarrage ou une mise à jour, reprend la surveillance du câble. */
public class RestartReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if (Awake.expired(context)) Awake.turnOff(context);
        if (Awake.EXPIRE.equals(action)) return;
        Awake.setAlarm(context);
        if (Intent.ACTION_BOOT_COMPLETED.equals(action) && Awake.isOn(context)
                && Awake.autoOff(context) && !Awake.isPlugged(context)) {
            Awake.turnOff(context);
        }
        Awake.syncService(context);
    }
}
