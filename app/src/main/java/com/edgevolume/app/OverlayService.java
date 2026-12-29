package com.edgevolume.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.provider.Settings;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.WindowManager;
import android.view.WindowMetrics;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Ultra-low-power foreground overlay service.
 * - Zero polling loops, zero wakelocks, zero sensors, zero network access.
 * - Registers VOLUME_CHANGED_ACTION ONLY while the expanded panel is visible.
 * - Cancels all pending UI timers immediately on collapse or screen-off.
 */
public class OverlayService extends Service {

    public static final String CHANNEL_ID = "edge_volume_silent";
    public static final int NOTIFICATION_ID = 1001;

    public static final String ACTION_START = "com.edgevolume.app.action.START";
    public static final String ACTION_STOP = "com.edgevolume.app.action.STOP";
    public static final String ACTION_RELOAD_PREFS = "com.edgevolume.app.action.RELOAD_PREFS";
    public static final String ACTION_SHOW_PANEL = "com.edgevolume.app.action.SHOW_PANEL";
    public static final String ACTION_TOGGLE_PANEL = "com.edgevolume.app.action.TOGGLE_PANEL";
    public static final String ACTION_VOL_UP = "com.edgevolume.app.action.VOL_UP";
    public static final String ACTION_VOL_DOWN = "com.edgevolume.app.action.VOL_DOWN";
    public static final String ACTION_MUTE_TOGGLE = "com.edgevolume.app.action.MUTE_TOGGLE";
    public static final String ACTION_TOGGLE_HANDLE = "com.edgevolume.app.action.TOGGLE_HANDLE";

    private static final String VOLUME_CHANGED_ACTION = "android.media.VOLUME_CHANGED_ACTION";

    private static volatile boolean running = false;

    public static boolean isRunning() {
        return running;
    }

    private WindowManager windowManager;
    private Handler handler;
    private int touchSlop;

    // Views
    private EdgeHandleView handleView;
    private WindowManager.LayoutParams handleParams;
    private boolean handleAttached = false;

    private LinearLayout panelRoot;
    private WindowManager.LayoutParams panelParams;
    private boolean panelAttached = false;
    private boolean extrasExpanded = false;

    private LinearLayout extrasContainer;
    private TextView mediaPercentText;
    private VolumeBarView mediaBar;
    private ImageButton muteBtn;
    private ImageButton moreBtn;

    private VolumeBarView ringBar;
    private VolumeBarView alarmBar;
    private VolumeBarView callBar;
    private TextView ringPct;
    private TextView alarmPct;
    private TextView callPct;

    private TextView hudView;
    private WindowManager.LayoutParams hudParams;
    private boolean hudAttached = false;

    // State
    private boolean volumeReceiverRegistered = false;
    private boolean screenReceiverRegistered = false;

    // Touch gesture tracking for the handle
    private float downRawX;
    private float downRawY;
    private int downParamY;
    private float lastSwipeY;
    private boolean isDraggingMove = false;
    private boolean isSwipeAdjusting = false;
    private boolean longPressFired = false;

    private final Runnable longPressRunnable = new Runnable() {
        @Override
        public void run() {
            if (!isSwipeAdjusting && handleAttached) {
                longPressFired = true;
                isDraggingMove = true;
                handleView.setActiveVisual(true);
                VolumeHelper.tick(OverlayService.this, 22);
            }
        }
    };

    private final Runnable autoHidePanelRunnable = this::collapsePanel;
    private final Runnable autoHideHudRunnable = this::hideHud;

    private final BroadcastReceiver volumeChangedReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (panelAttached) {
                syncPanelVolumes();
            }
        }
    };

    private final BroadcastReceiver screenOffReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (Intent.ACTION_SCREEN_OFF.equals(intent.getAction())) {
                handler.removeCallbacks(autoHidePanelRunnable);
                handler.removeCallbacks(autoHideHudRunnable);
                handler.removeCallbacks(longPressRunnable);
                collapsePanel();
                hideHud();
            }
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();
        running = true;
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        handler = new Handler(Looper.getMainLooper());
        touchSlop = ViewConfiguration.get(this).getScaledTouchSlop();

        createNotificationChannel();
        startForeground(NOTIFICATION_ID, buildNotification());

        registerScreenReceiver();
        refreshHandleAttachment();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (!Settings.canDrawOverlays(this)) {
            stopSelfCleanly();
            return START_NOT_STICKY;
        }

        String action = intent != null ? intent.getAction() : ACTION_START;
        if (ACTION_STOP.equals(action)) {
            stopSelfCleanly();
            return START_NOT_STICKY;
        } else if (ACTION_RELOAD_PREFS.equals(action)) {
            applyHandleConfig();
            refreshHandleAttachment();
            updateNotification();
        } else if (ACTION_SHOW_PANEL.equals(action)) {
            expandPanel();
        } else if (ACTION_TOGGLE_PANEL.equals(action)) {
            if (panelAttached) {
                collapsePanel();
            } else {
                expandPanel();
            }
        } else if (ACTION_VOL_UP.equals(action)) {
            adjustMediaFromAction(1);
        } else if (ACTION_VOL_DOWN.equals(action)) {
            adjustMediaFromAction(-1);
        } else if (ACTION_MUTE_TOGGLE.equals(action)) {
            int vol = VolumeHelper.toggleMediaMute(this, Prefs.isShowSystemUi(this));
            VolumeHelper.tick(this, 16);
            showHud(vol == 0 ? "Muted" : (VolumeHelper.getPercent(this, AudioManager.STREAM_MUSIC) + "%"));
            if (panelAttached) syncPanelVolumes();
            updateNotification();
        } else if (ACTION_TOGGLE_HANDLE.equals(action)) {
            boolean nowHidden = !Prefs.isHandleHidden(this);
            Prefs.setHandleHidden(this, nowHidden);
            refreshHandleAttachment();
            updateNotification();
        } else {
            refreshHandleAttachment();
        }

        return START_STICKY;
    }

    private void adjustMediaFromAction(int delta) {
        VolumeHelper.stepVolume(this, AudioManager.STREAM_MUSIC, delta, Prefs.isShowSystemUi(this));
        VolumeHelper.tick(this, 10);
        int pct = VolumeHelper.getPercent(this, AudioManager.STREAM_MUSIC);
        showHud(pct == 0 ? "Muted" : (pct + "%"));
        if (panelAttached) {
            syncPanelVolumes();
            schedulePanelAutoHide();
        }
        updateNotification();
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (handleAttached && handleParams != null) {
            positionHandleFromPrefs();
            safeUpdateView(handleView, handleParams);
        }
        if (panelAttached) {
            collapsePanel();
        }
        if (hudAttached) {
            hideHud();
        }
    }

    @Override
    public void onDestroy() {
        running = false;
        handler.removeCallbacksAndMessages(null);
        unregisterVolumeReceiver();
        unregisterScreenReceiver();
        removeHandle();
        collapsePanel();
        hideHud();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private void stopSelfCleanly() {
        running = false;
        stopForeground(true);
        stopSelf();
    }

    // ---------- Handle ----------

    private void ensureHandleView() {
        if (handleView != null) return;
        handleView = new EdgeHandleView(this);
        handleView.setContentDescription("Volume edge handle");
        handleParams = new WindowManager.LayoutParams(
                getHandleWidthPx(),
                getHandleHeightPx(),
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                PixelFormat.TRANSLUCENT
        );
        handleView.setOnTouchListener(this::onHandleTouch);
        applyHandleConfig();
    }

    private int getHandleWidthPx() {
        // Generous invisible touch hit area so it's easy to grab on Samsung M51
        return VolumeHelper.dp(this, 22);
    }

    private int getHandleHeightPx() {
        int size = Prefs.getHandleSize(this);
        if (size == 0) return VolumeHelper.dp(this, 78);
        if (size == 2) return VolumeHelper.dp(this, 140);
        return VolumeHelper.dp(this, 108);
    }

    private void applyHandleConfig() {
        if (handleView == null || handleParams == null) return;
        boolean sideRight = Prefs.isSideRight(this);
        handleView.configure(sideRight, Prefs.getIdleOpacityPercent(this), Prefs.getColorStyle(this));
        handleParams.width = getHandleWidthPx();
        handleParams.height = getHandleHeightPx();
        positionHandleFromPrefs();
        if (handleAttached) {
            safeUpdateView(handleView, handleParams);
        }
        if (panelAttached) {
            applyAccentToPanel();
        }
    }

    private void positionHandleFromPrefs() {
        boolean sideRight = Prefs.isSideRight(this);
        Rect bounds = getScreenBounds();
        int screenH = bounds.height();
        int maxTop = Math.max(0, screenH - handleParams.height);
        handleParams.gravity = Gravity.TOP | (sideRight ? Gravity.END : Gravity.START);
        handleParams.x = 0;
        handleParams.y = Math.round(Prefs.getYFraction(this) * maxTop);
    }

    private void refreshHandleAttachment() {
        if (!Settings.canDrawOverlays(this)) {
            removeHandle();
            return;
        }
        boolean shouldShow = Prefs.isEnabled(this) && !Prefs.isHandleHidden(this);
        if (shouldShow) {
            ensureHandleView();
            if (!handleAttached) {
                try {
                    windowManager.addView(handleView, handleParams);
                    handleAttached = true;
                } catch (Exception ignored) {
                    handleAttached = false;
                }
            }
        } else {
            removeHandle();
        }
    }

    private void removeHandle() {
        if (handleAttached && handleView != null) {
            try {
                windowManager.removeView(handleView);
            } catch (Exception ignored) {}
            handleAttached = false;
        }
    }

    private boolean onHandleTouch(View v, MotionEvent event) {
        int action = event.getActionMasked();
        boolean swipeVolumeMode = Prefs.isSwipeVolumeMode(this);

        switch (action) {
            case MotionEvent.ACTION_DOWN:
                downRawX = event.getRawX();
                downRawY = event.getRawY();
                lastSwipeY = downRawY;
                downParamY = handleParams.y;
                isDraggingMove = !swipeVolumeMode; // If Drag Mode, immediately ready to drag
                isSwipeAdjusting = false;
                longPressFired = false;
                if (swipeVolumeMode) {
                    handler.postDelayed(longPressRunnable, 340);
                }
                return true;

            case MotionEvent.ACTION_MOVE: {
                float dx = event.getRawX() - downRawX;
                float dy = event.getRawY() - downRawY;
                float dist = Math.abs(dy);

                if (swipeVolumeMode && !longPressFired && !isSwipeAdjusting) {
                    if (dist > touchSlop || Math.abs(dx) > touchSlop) {
                        handler.removeCallbacks(longPressRunnable);
                        if (Math.abs(dy) >= Math.abs(dx) * 0.8f) {
                            isSwipeAdjusting = true;
                            handleView.setActiveVisual(true);
                        }
                    }
                }

                if (isSwipeAdjusting) {
                    float stepPx = VolumeHelper.dp(this, 16);
                    float diff = lastSwipeY - event.getRawY(); // Swipe up = positive
                    if (Math.abs(diff) >= stepPx) {
                        int steps = (int) (diff / stepPx);
                        if (steps != 0) {
                            lastSwipeY -= steps * stepPx;
                            VolumeHelper.stepVolume(this, AudioManager.STREAM_MUSIC, steps, Prefs.isShowSystemUi(this));
                            VolumeHelper.tick(this, 8);
                            int pct = VolumeHelper.getPercent(this, AudioManager.STREAM_MUSIC);
                            showHud(pct == 0 ? "Muted" : (pct + "%"));
                        }
                    }
                    return true;
                }

                if (isDraggingMove && (dist > touchSlop || Math.abs(dx) > touchSlop || longPressFired)) {
                    Rect bounds = getScreenBounds();
                    int maxTop = Math.max(0, bounds.height() - handleParams.height);
                    int nextY = Math.max(0, Math.min(maxTop, downParamY + Math.round(dy)));
                    handleParams.y = nextY;

                    boolean currentlyRight = event.getRawX() >= (bounds.width() * 0.5f);
                    boolean wasRight = (handleParams.gravity & Gravity.END) == Gravity.END;
                    if (currentlyRight != wasRight) {
                        handleParams.gravity = Gravity.TOP | (currentlyRight ? Gravity.END : Gravity.START);
                        handleView.configure(currentlyRight, Prefs.getIdleOpacityPercent(this), Prefs.getColorStyle(this));
                        VolumeHelper.tick(this, 14);
                    }
                    safeUpdateView(handleView, handleParams);
                    return true;
                }
                return true;
            }

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                handler.removeCallbacks(longPressRunnable);
                handleView.setActiveVisual(false);

                float totalDx = Math.abs(event.getRawX() - downRawX);
                float totalDy = Math.abs(event.getRawY() - downRawY);
                boolean moved = totalDx > touchSlop || totalDy > touchSlop;

                if (isSwipeAdjusting) {
                    scheduleHudAutoHide();
                    updateNotification();
                } else if (isDraggingMove && (moved || longPressFired)) {
                    Rect bounds = getScreenBounds();
                    boolean snapRight = event.getRawX() >= (bounds.width() * 0.5f);
                    int maxTop = Math.max(1, bounds.height() - handleParams.height);
                    float yFrac = handleParams.y / (float) maxTop;
                    Prefs.setSideRight(this, snapRight);
                    Prefs.setYFraction(this, yFrac);
                    applyHandleConfig();
                } else if (!moved && !longPressFired) {
                    VolumeHelper.tick(this, 10);
                    if (panelAttached) {
                        collapsePanel();
                    } else {
                        expandPanel();
                    }
                }
                isDraggingMove = false;
                isSwipeAdjusting = false;
                longPressFired = false;
                return true;

            default:
                return false;
        }
    }

    // ---------- Mini Floating HUD Badge (shown while swiping edge handle) ----------

    private void showHud(String text) {
        if (!Settings.canDrawOverlays(this)) return;
        if (hudView == null) {
            hudView = new TextView(this);
            hudView.setTextColor(0xFFF5F7FA);
            hudView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            hudView.setTypeface(Typeface.DEFAULT_BOLD);
            hudView.setGravity(Gravity.CENTER);
            int ph = VolumeHelper.dp(this, 14);
            int pv = VolumeHelper.dp(this, 9);
            hudView.setPadding(ph, pv, ph, pv);

            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xE60F131A);
            bg.setCornerRadius(VolumeHelper.dp(this, 20));
            bg.setStroke(VolumeHelper.dp(this, 1), 0xFF2B3442);
            hudView.setBackground(bg);

            hudParams = new WindowManager.LayoutParams(
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                            | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                    PixelFormat.TRANSLUCENT
            );
        }

        hudView.setText(text);
        boolean sideRight = Prefs.isSideRight(this);
        hudParams.gravity = Gravity.TOP | (sideRight ? Gravity.END : Gravity.START);
        hudParams.x = VolumeHelper.dp(this, 30);
        if (handleParams != null) {
            hudParams.y = Math.max(VolumeHelper.dp(this, 48), handleParams.y + (handleParams.height / 2) - VolumeHelper.dp(this, 18));
        } else {
            hudParams.y = getScreenBounds().height() / 3;
        }

        if (!hudAttached) {
            try {
                windowManager.addView(hudView, hudParams);
                hudAttached = true;
            } catch (Exception ignored) {}
        } else {
            safeUpdateView(hudView, hudParams);
        }
        scheduleHudAutoHide();
    }

    private void scheduleHudAutoHide() {
        handler.removeCallbacks(autoHideHudRunnable);
        handler.postDelayed(autoHideHudRunnable, 1100);
    }

    private void hideHud() {
        handler.removeCallbacks(autoHideHudRunnable);
        if (hudAttached && hudView != null) {
            try {
                windowManager.removeView(hudView);
            } catch (Exception ignored) {}
            hudAttached = false;
        }
    }

    // ---------- Expanded AMOLED Volume Panel ----------

    private void ensurePanelView() {
        if (panelRoot != null) return;

        panelRoot = new LinearLayout(this) {
            @Override
            public boolean onTouchEvent(MotionEvent event) {
                if (event.getActionMasked() == MotionEvent.ACTION_OUTSIDE) {
                    collapsePanel();
                    return true;
                }
                return super.onTouchEvent(event);
            }
        };
        panelRoot.setOrientation(LinearLayout.HORIZONTAL);
        panelRoot.setGravity(Gravity.CENTER_VERTICAL);
        int pad = VolumeHelper.dp(this, 10);
        panelRoot.setPadding(pad, pad, pad, pad);

        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(0xEB0E1218);
        cardBg.setCornerRadius(VolumeHelper.dp(this, 24));
        cardBg.setStroke(VolumeHelper.dp(this, 1), 0xFF28313E);
        panelRoot.setBackground(cardBg);

        // Extra sliders container (hidden until user taps •••)
        extrasContainer = new LinearLayout(this);
        extrasContainer.setOrientation(LinearLayout.HORIZONTAL);
        extrasContainer.setGravity(Gravity.CENTER_VERTICAL);
        extrasContainer.setVisibility(View.GONE);
        extrasContainer.setPadding(0, 0, VolumeHelper.dp(this, 10), 0);

        ringBar = new VolumeBarView(this);
        ringPct = createMiniLabel();
        extrasContainer.addView(buildExtraColumn(R.drawable.ic_ring, AudioManager.STREAM_RING, ringBar, ringPct));

        alarmBar = new VolumeBarView(this);
        alarmPct = createMiniLabel();
        extrasContainer.addView(buildExtraColumn(R.drawable.ic_alarm, AudioManager.STREAM_ALARM, alarmBar, alarmPct));

        callBar = new VolumeBarView(this);
        callPct = createMiniLabel();
        extrasContainer.addView(buildExtraColumn(R.drawable.ic_call, AudioManager.STREAM_VOICE_CALL, callBar, callPct));

        // Action strip beside extra sliders (System UI + App Settings)
        LinearLayout quickLinks = new LinearLayout(this);
        quickLinks.setOrientation(LinearLayout.VERTICAL);
        quickLinks.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams qlLp = new LinearLayout.LayoutParams(
                VolumeHelper.dp(this, 40),
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        qlLp.leftMargin = VolumeHelper.dp(this, 4);
        quickLinks.setLayoutParams(qlLp);

        ImageButton sysUiBtn = makeCircleIconButton(R.drawable.ic_sliders, "System volume panel");
        sysUiBtn.setOnClickListener(v -> {
            collapsePanel();
            VolumeHelper.showNativeVolumePanel(this);
        });
        quickLinks.addView(sysUiBtn);

        View spacer = new View(this);
        spacer.setLayoutParams(new LinearLayout.LayoutParams(1, VolumeHelper.dp(this, 10)));
        quickLinks.addView(spacer);

        ImageButton settingsBtn = makeCircleIconButton(R.drawable.ic_settings, "Open EdgeVolume settings");
        settingsBtn.setOnClickListener(v -> {
            collapsePanel();
            Intent openApp = new Intent(this, MainActivity.class);
            openApp.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(openApp);
        });
        quickLinks.addView(settingsBtn);

        extrasContainer.addView(quickLinks);
        panelRoot.addView(extrasContainer);

        // Primary Media column (always shown)
        LinearLayout mediaCol = new LinearLayout(this);
        mediaCol.setOrientation(LinearLayout.VERTICAL);
        mediaCol.setGravity(Gravity.CENTER_HORIZONTAL);
        mediaCol.setLayoutParams(new LinearLayout.LayoutParams(
                VolumeHelper.dp(this, 56),
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        mediaPercentText = new TextView(this);
        mediaPercentText.setTextColor(0xFFF5F7FA);
        mediaPercentText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        mediaPercentText.setTypeface(Typeface.DEFAULT_BOLD);
        mediaPercentText.setGravity(Gravity.CENTER);
        mediaPercentText.setPadding(0, VolumeHelper.dp(this, 2), 0, VolumeHelper.dp(this, 6));
        mediaCol.addView(mediaPercentText);

        ImageButton plusBtn = makeCircleIconButton(R.drawable.ic_plus, "Volume up");
        plusBtn.setOnClickListener(v -> {
            VolumeHelper.stepVolume(this, AudioManager.STREAM_MUSIC, 1, Prefs.isShowSystemUi(this));
            VolumeHelper.tick(this, 8);
            syncPanelVolumes();
            schedulePanelAutoHide();
        });
        mediaCol.addView(plusBtn);

        mediaBar = new VolumeBarView(this);
        mediaBar.setMax(VolumeHelper.getMaxVolume(this, AudioManager.STREAM_MUSIC));
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(
                VolumeHelper.dp(this, 36),
                VolumeHelper.dp(this, 146)
        );
        barLp.topMargin = VolumeHelper.dp(this, 8);
        barLp.bottomMargin = VolumeHelper.dp(this, 8);
        mediaBar.setLayoutParams(barLp);
        mediaBar.setOnVolumeChangeListener(new VolumeBarView.OnVolumeChangeListener() {
            @Override
            public void onVolumeChanged(int value, boolean fromUser) {
                if (fromUser) {
                    VolumeHelper.setVolume(OverlayService.this, AudioManager.STREAM_MUSIC, value, Prefs.isShowSystemUi(OverlayService.this));
                    updateMediaReadout(value);
                    updateMuteIcon(value);
                }
            }

            @Override
            public void onInteractionStart() {
                handler.removeCallbacks(autoHidePanelRunnable);
            }

            @Override
            public void onInteractionEnd() {
                schedulePanelAutoHide();
                updateNotification();
            }
        });
        mediaCol.addView(mediaBar);

        ImageButton minusBtn = makeCircleIconButton(R.drawable.ic_minus, "Volume down");
        minusBtn.setOnClickListener(v -> {
            VolumeHelper.stepVolume(this, AudioManager.STREAM_MUSIC, -1, Prefs.isShowSystemUi(this));
            VolumeHelper.tick(this, 8);
            syncPanelVolumes();
            schedulePanelAutoHide();
        });
        mediaCol.addView(minusBtn);

        View gap1 = new View(this);
        gap1.setLayoutParams(new LinearLayout.LayoutParams(1, VolumeHelper.dp(this, 8)));
        mediaCol.addView(gap1);

        muteBtn = makeCircleIconButton(R.drawable.ic_volume_high, "Mute or unmute");
        muteBtn.setOnClickListener(v -> {
            VolumeHelper.toggleMediaMute(this, Prefs.isShowSystemUi(this));
            VolumeHelper.tick(this, 14);
            syncPanelVolumes();
            schedulePanelAutoHide();
            updateNotification();
        });
        mediaCol.addView(muteBtn);

        View gap2 = new View(this);
        gap2.setLayoutParams(new LinearLayout.LayoutParams(1, VolumeHelper.dp(this, 6)));
        mediaCol.addView(gap2);

        moreBtn = makeCircleIconButton(R.drawable.ic_more, "More volume controls");
        moreBtn.setOnClickListener(v -> {
            extrasExpanded = !extrasExpanded;
            extrasContainer.setVisibility(extrasExpanded ? View.VISIBLE : View.GONE);
            moreBtn.setAlpha(extrasExpanded ? 1f : 0.72f);
            if (extrasExpanded) {
                syncPanelVolumes();
            }
            if (panelAttached) {
                safeUpdateView(panelRoot, panelParams);
            }
            schedulePanelAutoHide();
        });
        mediaCol.addView(moreBtn);

        panelRoot.addView(mediaCol);

        panelParams = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                PixelFormat.TRANSLUCENT
        );

        applyAccentToPanel();
    }

    private LinearLayout buildExtraColumn(int iconRes, final int stream, final VolumeBarView bar, final TextView pctLabel) {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER_HORIZONTAL);
        LinearLayout.LayoutParams colLp = new LinearLayout.LayoutParams(
                VolumeHelper.dp(this, 48),
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        colLp.rightMargin = VolumeHelper.dp(this, 4);
        col.setLayoutParams(colLp);

        pctLabel.setPadding(0, VolumeHelper.dp(this, 2), 0, VolumeHelper.dp(this, 6));
        col.addView(pctLabel);

        bar.setMax(VolumeHelper.getMaxVolume(this, stream));
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(
                VolumeHelper.dp(this, 30),
                VolumeHelper.dp(this, 146)
        );
        barLp.bottomMargin = VolumeHelper.dp(this, 10);
        bar.setLayoutParams(barLp);
        bar.setOnVolumeChangeListener(new VolumeBarView.OnVolumeChangeListener() {
            @Override
            public void onVolumeChanged(int value, boolean fromUser) {
                if (fromUser) {
                    VolumeHelper.setVolume(OverlayService.this, stream, value, false);
                    int max = VolumeHelper.getMaxVolume(OverlayService.this, stream);
                    pctLabel.setText(Math.round((value * 100f) / max) + "%");
                }
            }

            @Override
            public void onInteractionStart() {
                handler.removeCallbacks(autoHidePanelRunnable);
            }

            @Override
            public void onInteractionEnd() {
                schedulePanelAutoHide();
            }
        });
        col.addView(bar);

        ImageView icon = new ImageView(this);
        icon.setImageResource(iconRes);
        icon.setColorFilter(0xFF9AA4B2);
        int size = VolumeHelper.dp(this, 20);
        icon.setLayoutParams(new LinearLayout.LayoutParams(size, size));
        col.addView(icon);

        return col;
    }

    private TextView createMiniLabel() {
        TextView tv = new TextView(this);
        tv.setTextColor(0xFF9AA4B2);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        tv.setGravity(Gravity.CENTER);
        return tv;
    }

    private ImageButton makeCircleIconButton(int iconRes, String desc) {
        ImageButton btn = new ImageButton(this);
        btn.setImageResource(iconRes);
        btn.setColorFilter(0xFFF1F5F9);
        btn.setContentDescription(desc);
        btn.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        int pad = VolumeHelper.dp(this, 8);
        btn.setPadding(pad, pad, pad, pad);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(0xFF1E2530);
        btn.setBackground(bg);
        int size = VolumeHelper.dp(this, 36);
        btn.setLayoutParams(new LinearLayout.LayoutParams(size, size));
        return btn;
    }

    private void applyAccentToPanel() {
        int accent = handleView != null ? handleView.getAccentColor() : 0xFF38BDF8;
        if (mediaBar != null) mediaBar.setAccentColor(accent);
        if (ringBar != null) ringBar.setAccentColor(accent);
        if (alarmBar != null) alarmBar.setAccentColor(accent);
        if (callBar != null) callBar.setAccentColor(accent);
    }

    private void expandPanel() {
        if (!Settings.canDrawOverlays(this)) return;
        hideHud();
        ensurePanelView();

        boolean sideRight = Prefs.isSideRight(this);
        Rect bounds = getScreenBounds();
        panelParams.gravity = Gravity.CENTER_VERTICAL | (sideRight ? Gravity.END : Gravity.START);
        panelParams.x = VolumeHelper.dp(this, 10);
        panelParams.y = 0;

        // Place panel close to vertical center so it stays reachable in both portrait & landscape
        if (bounds.height() > bounds.width()) {
            // Portrait (Reels / TikTok / Shorts): keep slightly above bottom comments/nav bar
            panelParams.y = -VolumeHelper.dp(this, 30);
        }

        // Flip order so the primary Media column stays closest to the screen edge
        if (panelRoot.getChildCount() == 2) {
            View first = panelRoot.getChildAt(0);
            boolean extrasFirst = (first == extrasContainer);
            if (sideRight && !extrasFirst) {
                panelRoot.removeView(extrasContainer);
                panelRoot.addView(extrasContainer, 0);
                extrasContainer.setPadding(0, 0, VolumeHelper.dp(this, 10), 0);
            } else if (!sideRight && extrasFirst) {
                panelRoot.removeView(extrasContainer);
                panelRoot.addView(extrasContainer, 1);
                extrasContainer.setPadding(VolumeHelper.dp(this, 10), 0, 0, 0);
            }
        }

        syncPanelVolumes();

        if (!panelAttached) {
            try {
                windowManager.addView(panelRoot, panelParams);
                panelAttached = true;
                registerVolumeReceiver();
            } catch (Exception ignored) {
                panelAttached = false;
            }
        } else {
            safeUpdateView(panelRoot, panelParams);
        }
        schedulePanelAutoHide();
    }

    private void collapsePanel() {
        handler.removeCallbacks(autoHidePanelRunnable);
        unregisterVolumeReceiver();
        if (panelAttached && panelRoot != null) {
            try {
                windowManager.removeView(panelRoot);
            } catch (Exception ignored) {}
            panelAttached = false;
        }
        extrasExpanded = false;
        if (extrasContainer != null) {
            extrasContainer.setVisibility(View.GONE);
        }
        if (moreBtn != null) {
            moreBtn.setAlpha(0.72f);
        }
    }

    private void schedulePanelAutoHide() {
        handler.removeCallbacks(autoHidePanelRunnable);
        handler.postDelayed(autoHidePanelRunnable, Prefs.getAutoHideMs(this));
    }

    private void syncPanelVolumes() {
        if (mediaBar == null) return;
        int mediaMax = VolumeHelper.getMaxVolume(this, AudioManager.STREAM_MUSIC);
        int mediaVol = VolumeHelper.getVolume(this, AudioManager.STREAM_MUSIC);
        mediaBar.setMax(mediaMax);
        mediaBar.setProgress(mediaVol);
        updateMediaReadout(mediaVol);
        updateMuteIcon(mediaVol);

        if (ringBar != null) {
            int max = VolumeHelper.getMaxVolume(this, AudioManager.STREAM_RING);
            int vol = VolumeHelper.getVolume(this, AudioManager.STREAM_RING);
            ringBar.setMax(max);
            ringBar.setProgress(vol);
            ringPct.setText(Math.round((vol * 100f) / max) + "%");
        }
        if (alarmBar != null) {
            int max = VolumeHelper.getMaxVolume(this, AudioManager.STREAM_ALARM);
            int vol = VolumeHelper.getVolume(this, AudioManager.STREAM_ALARM);
            alarmBar.setMax(max);
            alarmBar.setProgress(vol);
            alarmPct.setText(Math.round((vol * 100f) / max) + "%");
        }
        if (callBar != null) {
            int max = VolumeHelper.getMaxVolume(this, AudioManager.STREAM_VOICE_CALL);
            int vol = VolumeHelper.getVolume(this, AudioManager.STREAM_VOICE_CALL);
            callBar.setMax(max);
            callBar.setProgress(vol);
            callPct.setText(Math.round((vol * 100f) / max) + "%");
        }
    }

    private void updateMediaReadout(int vol) {
        int max = VolumeHelper.getMaxVolume(this, AudioManager.STREAM_MUSIC);
        int pct = Math.round((vol * 100f) / max);
        mediaPercentText.setText(pct == 0 ? "Mute" : (pct + "%"));
    }

    private void updateMuteIcon(int vol) {
        int max = VolumeHelper.getMaxVolume(this, AudioManager.STREAM_MUSIC);
        if (vol == 0) {
            muteBtn.setImageResource(R.drawable.ic_volume_mute);
            muteBtn.setColorFilter(Color.parseColor("#F87171"));
        } else if (vol * 2 < max) {
            muteBtn.setImageResource(R.drawable.ic_volume_low);
            muteBtn.setColorFilter(Color.parseColor("#F1F5F9"));
        } else {
            muteBtn.setImageResource(R.drawable.ic_volume_high);
            muteBtn.setColorFilter(handleView != null ? handleView.getAccentColor() : Color.parseColor("#38BDF8"));
        }
    }

    // ---------- Receivers ----------

    private void registerVolumeReceiver() {
        if (volumeReceiverRegistered) return;
        try {
            IntentFilter filter = new IntentFilter(VOLUME_CHANGED_ACTION);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                registerReceiver(volumeChangedReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
            } else {
                registerReceiver(volumeChangedReceiver, filter);
            }
            volumeReceiverRegistered = true;
        } catch (Exception ignored) {}
    }

    private void unregisterVolumeReceiver() {
        if (!volumeReceiverRegistered) return;
        try {
            unregisterReceiver(volumeChangedReceiver);
        } catch (Exception ignored) {}
        volumeReceiverRegistered = false;
    }

    private void registerScreenReceiver() {
        if (screenReceiverRegistered) return;
        try {
            IntentFilter filter = new IntentFilter(Intent.ACTION_SCREEN_OFF);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                registerReceiver(screenOffReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
            } else {
                registerReceiver(screenOffReceiver, filter);
            }
            screenReceiverRegistered = true;
        } catch (Exception ignored) {}
    }

    private void unregisterScreenReceiver() {
        if (!screenReceiverRegistered) return;
        try {
            unregisterReceiver(screenOffReceiver);
        } catch (Exception ignored) {}
        screenReceiverRegistered = false;
    }

    // ---------- Notification ----------

    private void createNotificationChannel() {
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (nm == null) return;
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notif_channel_name),
                NotificationManager.IMPORTANCE_MIN
        );
        channel.setDescription(getString(R.string.notif_channel_desc));
        channel.setShowBadge(false);
        channel.enableLights(false);
        channel.enableVibration(false);
        channel.setSound(null, null);
        nm.createNotificationChannel(channel);
    }

    private Notification buildNotification() {
        int pct = VolumeHelper.getPercent(this, AudioManager.STREAM_MUSIC);
        boolean hidden = Prefs.isHandleHidden(this);

        Intent panelIntent = new Intent(this, NotificationActionReceiver.class).setAction(ACTION_TOGGLE_PANEL);
        PendingIntent panelPi = PendingIntent.getBroadcast(this, 10, panelIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        PendingIntent downPi = PendingIntent.getBroadcast(this, 11,
                new Intent(this, NotificationActionReceiver.class).setAction(ACTION_VOL_DOWN),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        PendingIntent mutePi = PendingIntent.getBroadcast(this, 12,
                new Intent(this, NotificationActionReceiver.class).setAction(ACTION_MUTE_TOGGLE),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        PendingIntent upPi = PendingIntent.getBroadcast(this, 13,
                new Intent(this, NotificationActionReceiver.class).setAction(ACTION_VOL_UP),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        PendingIntent hidePi = PendingIntent.getBroadcast(this, 14,
                new Intent(this, NotificationActionReceiver.class).setAction(ACTION_TOGGLE_HANDLE),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        String title = "Media volume: " + (pct == 0 ? "Muted" : (pct + "%"));
        String body = hidden
                ? "Edge handle hidden · Tap to open slider"
                : "Swipe edge handle or tap to open slider";

        return new Notification.Builder(this, CHANNEL_ID)
                .setSmallIcon(pct == 0 ? R.drawable.ic_volume_mute : R.drawable.ic_volume_high)
                .setContentTitle(title)
                .setContentText(body)
                .setContentIntent(panelPi)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setShowWhen(false)
                .addAction(new Notification.Action.Builder(null, "−", downPi).build())
                .addAction(new Notification.Action.Builder(null, pct == 0 ? "Unmute" : "Mute", mutePi).build())
                .addAction(new Notification.Action.Builder(null, "+", upPi).build())
                .addAction(new Notification.Action.Builder(null, hidden ? "Show" : "Hide", hidePi).build())
                .build();
    }

    private void updateNotification() {
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (nm != null && running) {
            nm.notify(NOTIFICATION_ID, buildNotification());
        }
    }

    // ---------- Helpers ----------

    private Rect getScreenBounds() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowMetrics wm = windowManager.getCurrentWindowMetrics();
            return wm.getBounds();
        }
        DisplayMetrics dm = new DisplayMetrics();
        windowManager.getDefaultDisplay().getRealMetrics(dm);
        return new Rect(0, 0, dm.widthPixels, dm.heightPixels);
    }

    private void safeUpdateView(View view, WindowManager.LayoutParams params) {
        if (view == null || params == null) return;
        try {
            windowManager.updateViewLayout(view, params);
        } catch (Exception ignored) {}
    }

    public static void startServiceAction(Context ctx, String action) {
        Intent intent = new Intent(ctx, OverlayService.class).setAction(action);
        try {
            ctx.startForegroundService(intent);
        } catch (Exception ignored) {}
    }
}
