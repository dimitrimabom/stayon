package dev.local.ecranallume;

import android.app.PendingIntent;
import android.content.Intent;
import android.provider.Settings;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

public class AwakeTileService extends TileService {

    @Override
    public void onTileRemoved() {
        Awake.setTile(this, false);
    }

    @Override
    public void onStartListening() {
        Awake.setTile(this, true);
        refresh();
    }

    @Override
    public void onClick() {
        if (!Settings.System.canWrite(this)) {
            // Pas encore autorisé : ouvrir l'application, qui explique quoi faire.
            Intent intent = new Intent(this, MainActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivityAndCollapse(PendingIntent.getActivity(
                    this, 0, intent, PendingIntent.FLAG_IMMUTABLE));
            return;
        }
        Awake.toggle(this);
        refresh();
    }

    private void refresh() {
        Tile tile = getQsTile();
        if (tile == null) return;
        boolean on = Awake.isOn(this);
        tile.setState(on ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        tile.setSubtitle(on ? "Activé" : "Désactivé");
        tile.updateTile();
    }
}
