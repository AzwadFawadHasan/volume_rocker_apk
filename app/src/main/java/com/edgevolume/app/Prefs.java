package com.edgevolume.app;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Lightweight wrapper over SharedPreferences for user customization.
 * Writes only when the user actively changes a setting.
 */
public final class Prefs {
    private static final String PREF_NAME = "edge_volume_prefs";

    public static final String KEY_ENABLED = "overlay_enabled";
    public static final String KEY_SIDE_RIGHT = "side_right";
    public static final String KEY_Y_FRACTION = "y_fraction";
    public static final String KEY_HANDLE_SIZE = "handle_size"; // 0=compact, 1=normal, 2=tall
    public static final String KEY_IDLE_OPACITY = "idle_opacity"; // 15..85 percent
    public static final String KEY_COLOR_STYLE = "color_style"; // 0=white, 1=slate, 2=accent
    public static final String KEY_SWIPE_MODE = "swipe_volume_mode"; // true=swipe adjusts volume
    public static final String KEY_AUTO_HIDE_MS = "auto_hide_ms"; // 2000, 3500, 5000
    public static final String KEY_SHOW_SYSTEM_UI = "show_system_ui";
    public static final String KEY_HAPTICS = "haptics_enabled";
    public static final String KEY_BOOT_START = "boot_start";
    public static final String KEY_SAVED_MEDIA_VOL = "saved_media_vol";
    public static final String KEY_HANDLE_HIDDEN = "handle_hidden_temp";

    private static SharedPreferences prefs(Context ctx) {
        return ctx.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static boolean isEnabled(Context ctx) {
        return prefs(ctx).getBoolean(KEY_ENABLED, true);
    }

    public static void setEnabled(Context ctx, boolean enabled) {
        prefs(ctx).edit().putBoolean(KEY_ENABLED, enabled).apply();
    }

    public static boolean isSideRight(Context ctx) {
        return prefs(ctx).getBoolean(KEY_SIDE_RIGHT, true);
    }

    public static void setSideRight(Context ctx, boolean right) {
        prefs(ctx).edit().putBoolean(KEY_SIDE_RIGHT, right).apply();
    }

    public static float getYFraction(Context ctx) {
        float val = prefs(ctx).getFloat(KEY_Y_FRACTION, 0.38f);
        return Math.max(0.08f, Math.min(0.88f, val));
    }

    public static void setYFraction(Context ctx, float fraction) {
        float clamped = Math.max(0.08f, Math.min(0.88f, fraction));
        prefs(ctx).edit().putFloat(KEY_Y_FRACTION, clamped).apply();
    }

    public static int getHandleSize(Context ctx) {
        return prefs(ctx).getInt(KEY_HANDLE_SIZE, 1);
    }

    public static void setHandleSize(Context ctx, int size) {
        prefs(ctx).edit().putInt(KEY_HANDLE_SIZE, size).apply();
    }

    public static int getIdleOpacityPercent(Context ctx) {
        return prefs(ctx).getInt(KEY_IDLE_OPACITY, 40);
    }

    public static void setIdleOpacityPercent(Context ctx, int percent) {
        int clamped = Math.max(15, Math.min(90, percent));
        prefs(ctx).edit().putInt(KEY_IDLE_OPACITY, clamped).apply();
    }

    public static int getColorStyle(Context ctx) {
        return prefs(ctx).getInt(KEY_COLOR_STYLE, 2); // Accent cyan by default
    }

    public static void setColorStyle(Context ctx, int style) {
        prefs(ctx).edit().putInt(KEY_COLOR_STYLE, style).apply();
    }

    public static boolean isSwipeVolumeMode(Context ctx) {
        return prefs(ctx).getBoolean(KEY_SWIPE_MODE, true);
    }

    public static void setSwipeVolumeMode(Context ctx, boolean enabled) {
        prefs(ctx).edit().putBoolean(KEY_SWIPE_MODE, enabled).apply();
    }

    public static int getAutoHideMs(Context ctx) {
        return prefs(ctx).getInt(KEY_AUTO_HIDE_MS, 3500);
    }

    public static void setAutoHideMs(Context ctx, int ms) {
        prefs(ctx).edit().putInt(KEY_AUTO_HIDE_MS, ms).apply();
    }

    public static boolean isShowSystemUi(Context ctx) {
        return prefs(ctx).getBoolean(KEY_SHOW_SYSTEM_UI, false);
    }

    public static void setShowSystemUi(Context ctx, boolean show) {
        prefs(ctx).edit().putBoolean(KEY_SHOW_SYSTEM_UI, show).apply();
    }

    public static boolean isHapticsEnabled(Context ctx) {
        return prefs(ctx).getBoolean(KEY_HAPTICS, true);
    }

    public static void setHapticsEnabled(Context ctx, boolean enabled) {
        prefs(ctx).edit().putBoolean(KEY_HAPTICS, enabled).apply();
    }

    public static boolean isBootStartEnabled(Context ctx) {
        return prefs(ctx).getBoolean(KEY_BOOT_START, true);
    }

    public static void setBootStartEnabled(Context ctx, boolean enabled) {
        prefs(ctx).edit().putBoolean(KEY_BOOT_START, enabled).apply();
    }

    public static int getSavedMediaVolume(Context ctx) {
        return prefs(ctx).getInt(KEY_SAVED_MEDIA_VOL, -1);
    }

    public static void setSavedMediaVolume(Context ctx, int vol) {
        prefs(ctx).edit().putInt(KEY_SAVED_MEDIA_VOL, vol).apply();
    }

    public static boolean isHandleHidden(Context ctx) {
        return prefs(ctx).getBoolean(KEY_HANDLE_HIDDEN, false);
    }

    public static void setHandleHidden(Context ctx, boolean hidden) {
        prefs(ctx).edit().putBoolean(KEY_HANDLE_HIDDEN, hidden).apply();
    }
}
