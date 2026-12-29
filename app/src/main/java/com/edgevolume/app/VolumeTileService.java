package com.edgevolume.app;

import android.content.Intent;
import android.os.Build;
import android.provider.Settings;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

/**
 * Quick Settings tile ("Edge Volume") for Samsung One UI shade.
 * Uses 0% battery when idle.
 */
public class VolumeTileService extends TileService {

    @Override
    public void onStartListening() {
        super.onStartListening();
        updateTile();
    }

    @Override
    public void onClick() {
        super.onClick();
        if (!Settings.canDrawOverlays(this)) {
            Intent open = new Intent(this, MainActivity.class);
            open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivityAndCollapse(open);
            return;
        }

        if (!OverlayService.isRunning() || !Prefs.isEnabled(this)) {
            Prefs.setEnabled(this, true);
            Prefs.setHandleHidden(this, false);
            OverlayService.startServiceAction(this, OverlayService.ACTION_START);
        } else {
            boolean nowHidden = !Prefs.isHandleHidden(this);
            Prefs.setHandleHidden(this, nowHidden);
            OverlayService.startServiceAction(this, OverlayService.ACTION_RELOAD_PREFS);
        }
        updateTile();
    }

    private void updateTile() {
        Tile tile = getQsTile();
        if (tile == null) return;
        boolean hasPerm = Settings.canDrawOverlays(this);
        boolean active = hasPerm && Prefs.isEnabled(this) && !Prefs.isHandleHidden(this);
        tile.setState(active ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        tile.setLabel(getString(R.string.tile_label));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (!hasPerm) {
                tile.setSubtitle("Tap to setup");
            } else {
                tile.setSubtitle(active ? "Handle ON" : "Handle OFF");
            }
        }
        tile.updateTile();
    }
}
