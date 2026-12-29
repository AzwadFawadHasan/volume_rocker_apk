package com.edgevolume.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.provider.Settings;

/**
 * Restores the floating edge handle after phone reboot or app update (if enabled).
 */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null) return;
        String action = intent.getAction();
        if (!Intent.ACTION_BOOT_COMPLETED.equals(action)
                && !Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)) {
            return;
        }
        if (Prefs.isBootStartEnabled(context)
                && Prefs.isEnabled(context)
                && Settings.canDrawOverlays(context)) {
            Prefs.setHandleHidden(context, false);
            OverlayService.startServiceAction(context, OverlayService.ACTION_START);
        }
    }
}
