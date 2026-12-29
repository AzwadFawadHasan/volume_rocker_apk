package com.edgevolume.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * Routes silent notification quick-action button clicks directly to OverlayService.
 */
public class NotificationActionReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || intent.getAction() == null) return;
        OverlayService.startServiceAction(context, intent.getAction());
    }
}
