package com.edgevolume.app;

import android.content.Context;
import android.media.AudioManager;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;

/**
 * Direct AudioManager wrapper. Zero background state, zero polling.
 */
public final class VolumeHelper {

    private VolumeHelper() {}

    public static AudioManager audio(Context ctx) {
        return (AudioManager) ctx.getApplicationContext().getSystemService(Context.AUDIO_SERVICE);
    }

    public static int getVolume(Context ctx, int stream) {
        AudioManager am = audio(ctx);
        return am != null ? am.getStreamVolume(stream) : 0;
    }

    public static int getMaxVolume(Context ctx, int stream) {
        AudioManager am = audio(ctx);
        return am != null ? Math.max(1, am.getStreamMaxVolume(stream)) : 15;
    }

    public static int getPercent(Context ctx, int stream) {
        int vol = getVolume(ctx, stream);
        int max = getMaxVolume(ctx, stream);
        return Math.round((vol * 100f) / max);
    }

    public static void setVolume(Context ctx, int stream, int index, boolean showSystemUi) {
        AudioManager am = audio(ctx);
        if (am == null) return;
        int max = am.getStreamMaxVolume(stream);
        int clamped = Math.max(0, Math.min(max, index));
        int flags = showSystemUi ? AudioManager.FLAG_SHOW_UI : 0;
        try {
            am.setStreamVolume(stream, clamped, flags);
        } catch (SecurityException ignored) {
            // Do Not Disturb may restrict ring/notification stream changes
        }
    }

    public static int stepVolume(Context ctx, int stream, int delta, boolean showSystemUi) {
        AudioManager am = audio(ctx);
        if (am == null) return 0;
        int current = am.getStreamVolume(stream);
        int max = am.getStreamMaxVolume(stream);
        int next = Math.max(0, Math.min(max, current + delta));
        if (next != current) {
            setVolume(ctx, stream, next, showSystemUi);
        } else if (showSystemUi) {
            try {
                am.adjustStreamVolume(stream, AudioManager.ADJUST_SAME, AudioManager.FLAG_SHOW_UI);
            } catch (SecurityException ignored) {}
        }
        return next;
    }

    /**
     * Smart mute toggle for media volume: remembers previous non-zero volume and restores it.
     */
    public static int toggleMediaMute(Context ctx, boolean showSystemUi) {
        int current = getVolume(ctx, AudioManager.STREAM_MUSIC);
        int max = getMaxVolume(ctx, AudioManager.STREAM_MUSIC);
        if (current > 0) {
            Prefs.setSavedMediaVolume(ctx, current);
            setVolume(ctx, AudioManager.STREAM_MUSIC, 0, showSystemUi);
            return 0;
        } else {
            int saved = Prefs.getSavedMediaVolume(ctx);
            int restore = (saved > 0 && saved <= max) ? saved : Math.max(1, Math.round(max * 0.4f));
            setVolume(ctx, AudioManager.STREAM_MUSIC, restore, showSystemUi);
            return restore;
        }
    }

    public static void showNativeVolumePanel(Context ctx) {
        AudioManager am = audio(ctx);
        if (am == null) return;
        try {
            am.adjustStreamVolume(
                    AudioManager.STREAM_MUSIC,
                    AudioManager.ADJUST_SAME,
                    AudioManager.FLAG_SHOW_UI
            );
        } catch (Exception ignored) {}
    }

    public static void tick(Context ctx, int durationMs) {
        if (!Prefs.isHapticsEnabled(ctx)) return;
        try {
            Vibrator v;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                VibratorManager vm = (VibratorManager) ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
                v = vm != null ? vm.getDefaultVibrator() : null;
            } else {
                v = (Vibrator) ctx.getSystemService(Context.VIBRATOR_SERVICE);
            }
            if (v != null && v.hasVibrator()) {
                v.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE));
            }
        } catch (Exception ignored) {}
    }

    public static int dp(Context ctx, float dp) {
        return Math.round(dp * ctx.getResources().getDisplayMetrics().density);
    }
}
