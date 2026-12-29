package com.edgevolume.app;

import android.Manifest;
import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

/**
 * AMOLED True-Black control dashboard matching Samsung One UI aesthetics.
 * Built with pure Android framework views — zero bloat, instant cold start.
 */
public class MainActivity extends Activity {

    private static final int COLOR_BG = 0xFF000000;
    private static final int COLOR_CARD = 0xFF12151A;
    private static final int COLOR_CARD_ELEV = 0xFF1B2029;
    private static final int COLOR_STROKE = 0xFF242A34;
    private static final int COLOR_TEXT = 0xFFF5F7FA;
    private static final int COLOR_TEXT_SEC = 0xFF9AA4B2;
    private static final int COLOR_ACCENT = 0xFF38BDF8;
    private static final int COLOR_ACCENT_SOFT = 0xFF163345;
    private static final int COLOR_SUCCESS = 0xFF34D399;
    private static final int COLOR_WARNING = 0xFFFBBF24;

    private static final int REQ_POST_NOTIF = 2001;
    private static final String VOLUME_CHANGED_ACTION = "android.media.VOLUME_CHANGED_ACTION";

    private TextView statusDot;
    private TextView statusTitle;
    private TextView statusSub;
    private Switch enableSwitch;
    private Button permBtn;
    private Button batteryBtn;
    private Button muteBtn;

    private SeekBar mediaSeek;
    private TextView mediaVal;
    private SeekBar ringSeek;
    private TextView ringVal;
    private SeekBar alarmSeek;
    private TextView alarmVal;
    private SeekBar callSeek;
    private TextView callVal;
    private boolean userSeeking = false;

    private boolean volReceiverRegistered = false;

    private final BroadcastReceiver volumeReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (!userSeeking) {
                syncAllSliders();
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        requestNotifPermissionIfNeeded();
        setContentView(buildUi());
        refreshStatus();
        syncAllSliders();

        // Auto-start overlay if already permitted & enabled
        if (Prefs.isEnabled(this) && Settings.canDrawOverlays(this) && !OverlayService.isRunning()) {
            Prefs.setHandleHidden(this, false);
            OverlayService.startServiceAction(this, OverlayService.ACTION_START);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshStatus();
        syncAllSliders();
        registerVolReceiver();

        // If user just returned after granting "Appear on top" permission
        if (Prefs.isEnabled(this) && Settings.canDrawOverlays(this) && !OverlayService.isRunning()) {
            Prefs.setHandleHidden(this, false);
            OverlayService.startServiceAction(this, OverlayService.ACTION_START);
            refreshStatus();
        }
    }

    @Override
    protected void onPause() {
        unregisterVolReceiver();
        super.onPause();
    }

    private void requestNotifPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQ_POST_NOTIF);
            }
        }
    }

    private void registerVolReceiver() {
        if (volReceiverRegistered) return;
        try {
            IntentFilter filter = new IntentFilter(VOLUME_CHANGED_ACTION);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                registerReceiver(volumeReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
            } else {
                registerReceiver(volumeReceiver, filter);
            }
            volReceiverRegistered = true;
        } catch (Exception ignored) {}
    }

    private void unregisterVolReceiver() {
        if (!volReceiverRegistered) return;
        try {
            unregisterReceiver(volumeReceiver);
        } catch (Exception ignored) {}
        volReceiverRegistered = false;
    }

    // ---------- UI Construction ----------

    private View buildUi() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(COLOR_BG);
        scroll.setVerticalScrollBarEnabled(false);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int padH = dp(18);
        root.setPadding(padH, dp(22), padH, dp(36));
        scroll.addView(root);

        // Header
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(2), dp(6), dp(2), dp(18));

        LinearLayout titleWrap = new LinearLayout(this);
        titleWrap.setOrientation(LinearLayout.VERTICAL);
        titleWrap.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView appTitle = makeText("EdgeVolume", 28, COLOR_TEXT, true);
        TextView appSub = makeText("Lightweight volume rocker replacement", 13, COLOR_TEXT_SEC, false);
        appSub.setPadding(0, dp(2), 0, 0);
        titleWrap.addView(appTitle);
        titleWrap.addView(appSub);
        header.addView(titleWrap);

        TextView badge = makeText("ULTRA LOW POWER", 10, COLOR_SUCCESS, true);
        badge.setPadding(dp(10), dp(5), dp(10), dp(5));
        badge.setBackground(roundRect(0xFF0E2922, 16, 0xFF1A4B3D));
        header.addView(badge);
        root.addView(header);

        // Card 1: Status & Master Switch
        LinearLayout statusCard = makeCard();
        LinearLayout statusRow = new LinearLayout(this);
        statusRow.setOrientation(LinearLayout.HORIZONTAL);
        statusRow.setGravity(Gravity.CENTER_VERTICAL);

        statusDot = new TextView(this);
        statusDot.setText("●");
        statusDot.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        statusDot.setPadding(0, 0, dp(10), 0);
        statusRow.addView(statusDot);

        LinearLayout statusTextWrap = new LinearLayout(this);
        statusTextWrap.setOrientation(LinearLayout.VERTICAL);
        statusTextWrap.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        statusTitle = makeText("Edge Handle", 17, COLOR_TEXT, true);
        statusSub = makeText("Checking permissions...", 12, COLOR_TEXT_SEC, false);
        statusSub.setPadding(0, dp(2), 0, 0);
        statusTextWrap.addView(statusTitle);
        statusTextWrap.addView(statusSub);
        statusRow.addView(statusTextWrap);

        enableSwitch = new Switch(this);
        enableSwitch.setChecked(Prefs.isEnabled(this));
        styleSwitch(enableSwitch);
        enableSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Prefs.setEnabled(this, isChecked);
            if (isChecked) {
                if (!Settings.canDrawOverlays(this)) {
                    openOverlayPermissionScreen();
                } else {
                    Prefs.setHandleHidden(this, false);
                    OverlayService.startServiceAction(this, OverlayService.ACTION_START);
                }
            } else {
                OverlayService.startServiceAction(this, OverlayService.ACTION_STOP);
            }
            refreshStatus();
        });
        statusRow.addView(enableSwitch);
        statusCard.addView(statusRow);

        permBtn = makePrimaryButton("Grant \"Appear on top\" Permission");
        LinearLayout.LayoutParams permLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(46));
        permLp.topMargin = dp(14);
        permBtn.setLayoutParams(permLp);
        permBtn.setOnClickListener(v -> openOverlayPermissionScreen());
        statusCard.addView(permBtn);

        TextView tipLine = makeText(
                "Tap edge bar for sliders  ·  Swipe up/down for volume  ·  Long-press + drag to move",
                12, COLOR_TEXT_SEC, false);
        tipLine.setPadding(0, dp(12), 0, 0);
        statusCard.addView(tipLine);
        root.addView(statusCard);

        // Card 2: Instant Volume Controls
        LinearLayout volCard = makeCard();
        volCard.addView(makeSectionTitle("Volume Controls"));

        mediaVal = makeText("0%", 13, COLOR_ACCENT, true);
        mediaSeek = addVolumeSliderRow(volCard, "Media (Reels / Videos)", AudioManager.STREAM_MUSIC, mediaVal);

        ringVal = makeText("0%", 13, COLOR_TEXT_SEC, true);
        ringSeek = addVolumeSliderRow(volCard, "Ringtone", AudioManager.STREAM_RING, ringVal);

        alarmVal = makeText("0%", 13, COLOR_TEXT_SEC, true);
        alarmSeek = addVolumeSliderRow(volCard, "Alarm", AudioManager.STREAM_ALARM, alarmVal);

        callVal = makeText("0%", 13, COLOR_TEXT_SEC, true);
        callSeek = addVolumeSliderRow(volCard, "Call Voice", AudioManager.STREAM_VOICE_CALL, callVal);

        LinearLayout actionRow = new LinearLayout(this);
        actionRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams arLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        arLp.topMargin = dp(14);
        actionRow.setLayoutParams(arLp);

        muteBtn = makeSecondaryButton("Mute");
        muteBtn.setOnClickListener(v -> {
            VolumeHelper.toggleMediaMute(this, false);
            VolumeHelper.tick(this, 12);
            syncAllSliders();
        });
        addWeightedButton(actionRow, muteBtn, 0, dp(6));

        Button previewBtn = makeSecondaryButton("Open Overlay");
        previewBtn.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                openOverlayPermissionScreen();
                return;
            }
            Prefs.setEnabled(this, true);
            Prefs.setHandleHidden(this, false);
            enableSwitch.setChecked(true);
            OverlayService.startServiceAction(this, OverlayService.ACTION_SHOW_PANEL);
        });
        addWeightedButton(actionRow, previewBtn, dp(3), dp(3));

        Button nativeBtn = makeSecondaryButton("System UI");
        nativeBtn.setOnClickListener(v -> VolumeHelper.showNativeVolumePanel(this));
        addWeightedButton(actionRow, nativeBtn, dp(6), 0);

        volCard.addView(actionRow);
        root.addView(volCard);

        // Card 3: Edge Handle Customization
        LinearLayout customCard = makeCard();
        customCard.addView(makeSectionTitle("Edge Handle Customization"));

        // Side
        customCard.addView(makeOptionLabel("Screen Edge"));
        addSegmentedRow(customCard,
                new String[]{"Left Edge", "Right Edge"},
                Prefs.isSideRight(this) ? 1 : 0,
                idx -> {
                    Prefs.setSideRight(this, idx == 1);
                    notifyServiceReload();
                    refreshStatus();
                });

        // Swipe mode
        customCard.addView(makeOptionLabel("Touch Gesture"));
        addSegmentedRow(customCard,
                new String[]{"Swipe = Volume", "Drag = Move"},
                Prefs.isSwipeVolumeMode(this) ? 0 : 1,
                idx -> {
                    Prefs.setSwipeVolumeMode(this, idx == 0);
                    notifyServiceReload();
                });

        // Size
        customCard.addView(makeOptionLabel("Handle Size"));
        addSegmentedRow(customCard,
                new String[]{"Compact", "Normal", "Tall"},
                Prefs.getHandleSize(this),
                idx -> {
                    Prefs.setHandleSize(this, idx);
                    notifyServiceReload();
                });

        // Color
        customCard.addView(makeOptionLabel("Accent Style"));
        addSegmentedRow(customCard,
                new String[]{"White", "Slate", "Cyan"},
                Prefs.getColorStyle(this),
                idx -> {
                    Prefs.setColorStyle(this, idx);
                    notifyServiceReload();
                });

        // Idle Opacity slider
        LinearLayout opHeader = new LinearLayout(this);
        opHeader.setOrientation(LinearLayout.HORIZONTAL);
        opHeader.setGravity(Gravity.CENTER_VERTICAL);
        opHeader.setPadding(0, dp(14), 0, dp(4));
        TextView opLabel = makeText("Idle Opacity", 13, COLOR_TEXT_SEC, false);
        opLabel.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView opVal = makeText(Prefs.getIdleOpacityPercent(this) + "%", 13, COLOR_ACCENT, true);
        opHeader.addView(opLabel);
        opHeader.addView(opVal);
        customCard.addView(opHeader);

        SeekBar opSeek = new SeekBar(this);
        opSeek.setMax(75); // maps to 15..90%
        opSeek.setProgress(Prefs.getIdleOpacityPercent(this) - 15);
        styleSeekBar(opSeek);
        opSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    int pct = progress + 15;
                    opVal.setText(pct + "%");
                    Prefs.setIdleOpacityPercent(MainActivity.this, pct);
                    notifyServiceReload();
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        customCard.addView(opSeek);

        // Auto-hide delay
        customCard.addView(makeOptionLabel("Panel Auto-hide"));
        int curHide = Prefs.getAutoHideMs(this);
        int hideIdx = (curHide <= 2500) ? 0 : (curHide >= 4500 ? 2 : 1);
        addSegmentedRow(customCard,
                new String[]{"2 sec", "3.5 sec", "5 sec"},
                hideIdx,
                idx -> {
                    int ms = idx == 0 ? 2000 : (idx == 2 ? 5000 : 3500);
                    Prefs.setAutoHideMs(this, ms);
                });

        // Toggles
        customCard.addView(makeToggleRow(
                "Show Samsung system bar",
                "Also displays the built-in Android volume bar when adjusting",
                Prefs.isShowSystemUi(this),
                checked -> Prefs.setShowSystemUi(this, checked)
        ));

        customCard.addView(makeToggleRow(
                "Haptic feedback",
                "Subtle vibration tick on volume steps and edge repositioning",
                Prefs.isHapticsEnabled(this),
                checked -> Prefs.setHapticsEnabled(this, checked)
        ));

        customCard.addView(makeToggleRow(
                "Start on boot",
                "Automatically bring back the edge handle after restarting your phone",
                Prefs.isBootStartEnabled(this),
                checked -> Prefs.setBootStartEnabled(this, checked)
        ));

        root.addView(customCard);

        // Card 4: Samsung Battery & Quick Settings Tile
        LinearLayout battCard = makeCard();
        battCard.addView(makeSectionTitle("Battery & Quick Settings"));

        TextView battDesc = makeText(
                "No polling loops, no wake locks, no internet access. On Samsung M51 One UI, "
                        + "set battery to Unrestricted so the system doesn't put the handle to sleep during long videos.",
                12, COLOR_TEXT_SEC, false);
        battDesc.setLineSpacing(dp(2), 1f);
        battCard.addView(battDesc);

        batteryBtn = makeSecondaryButton("Set Battery to Unrestricted");
        LinearLayout.LayoutParams battLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(44));
        battLp.topMargin = dp(12);
        batteryBtn.setLayoutParams(battLp);
        batteryBtn.setOnClickListener(v -> requestUnrestrictedBattery());
        battCard.addView(batteryBtn);

        TextView tileHint = makeText(
                "Bonus: Swipe down twice on your notification shade → Edit buttons → drag the "
                        + "\"Edge Volume\" tile into Quick Settings to toggle the handle anytime.",
                12, COLOR_TEXT_SEC, false);
        tileHint.setLineSpacing(dp(2), 1f);
        tileHint.setPadding(0, dp(12), 0, 0);
        battCard.addView(tileHint);

        root.addView(battCard);

        // Footer
        TextView footer = makeText("EdgeVolume v1.0  ·  Zero permissions for network or sensors", 11, 0xFF667085, false);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(8), 0, dp(6));
        root.addView(footer);

        return scroll;
    }

    private SeekBar addVolumeSliderRow(LinearLayout parent, String label, int stream, TextView valOut) {
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(0, dp(10), 0, dp(2));

        TextView title = makeText(label, 13, COLOR_TEXT, false);
        title.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        header.addView(title);
        header.addView(valOut);
        parent.addView(header);

        SeekBar sb = new SeekBar(this);
        sb.setMax(VolumeHelper.getMaxVolume(this, stream));
        sb.setProgress(VolumeHelper.getVolume(this, stream));
        styleSeekBar(sb);
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    VolumeHelper.setVolume(MainActivity.this, stream, progress, false);
                    int max = Math.max(1, seekBar.getMax());
                    int pct = Math.round((progress * 100f) / max);
                    valOut.setText(pct == 0 ? "Muted" : (pct + "%"));
                    if (stream == AudioManager.STREAM_MUSIC) {
                        muteBtn.setText(progress == 0 ? "Unmute" : "Mute");
                    }
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                userSeeking = true;
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                userSeeking = false;
            }
        });
        parent.addView(sb);
        return sb;
    }

    private void syncAllSliders() {
        syncSlider(mediaSeek, mediaVal, AudioManager.STREAM_MUSIC);
        syncSlider(ringSeek, ringVal, AudioManager.STREAM_RING);
        syncSlider(alarmSeek, alarmVal, AudioManager.STREAM_ALARM);
        syncSlider(callSeek, callVal, AudioManager.STREAM_VOICE_CALL);
        if (muteBtn != null) {
            int vol = VolumeHelper.getVolume(this, AudioManager.STREAM_MUSIC);
            muteBtn.setText(vol == 0 ? "Unmute" : "Mute");
        }
    }

    private void syncSlider(SeekBar sb, TextView label, int stream) {
        if (sb == null || label == null) return;
        int max = VolumeHelper.getMaxVolume(this, stream);
        int vol = VolumeHelper.getVolume(this, stream);
        sb.setMax(max);
        sb.setProgress(vol);
        int pct = Math.round((vol * 100f) / max);
        label.setText(pct == 0 ? "Muted" : (pct + "%"));
    }

    private void refreshStatus() {
        boolean hasPerm = Settings.canDrawOverlays(this);
        boolean enabled = Prefs.isEnabled(this);
        boolean hidden = Prefs.isHandleHidden(this);

        if (!hasPerm) {
            statusDot.setTextColor(COLOR_WARNING);
            statusTitle.setText("Permission needed");
            statusSub.setText("Allow \"Appear on top\" so the handle floats over Reels & apps");
            permBtn.setVisibility(View.VISIBLE);
        } else if (!enabled) {
            statusDot.setTextColor(COLOR_TEXT_SEC);
            statusTitle.setText("Paused");
            statusSub.setText("Turn on the switch to show the edge volume handle");
            permBtn.setVisibility(View.GONE);
        } else if (hidden) {
            statusDot.setTextColor(COLOR_WARNING);
            statusTitle.setText("Handle hidden");
            statusSub.setText("Notification quick controls are still active");
            permBtn.setVisibility(View.GONE);
        } else {
            statusDot.setTextColor(COLOR_SUCCESS);
            String side = Prefs.isSideRight(this) ? "right edge" : "left edge";
            statusTitle.setText("Active on " + side);
            statusSub.setText("Ultra-low-battery mode · Zero idle polling");
            permBtn.setVisibility(View.GONE);
        }

        if (batteryBtn != null) {
            PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
            boolean ignoring = pm != null && pm.isIgnoringBatteryOptimizations(getPackageName());
            if (ignoring) {
                batteryBtn.setText("Battery Unrestricted ✓");
                batteryBtn.setTextColor(COLOR_SUCCESS);
                batteryBtn.setBackground(roundRect(0xFF0E2922, 12, 0xFF1A4B3D));
            } else {
                batteryBtn.setText("Set Battery to Unrestricted");
                batteryBtn.setTextColor(COLOR_TEXT);
                batteryBtn.setBackground(roundRect(COLOR_CARD_ELEV, 12, COLOR_STROKE));
            }
        }
    }

    private void notifyServiceReload() {
        if (Settings.canDrawOverlays(this) && Prefs.isEnabled(this)) {
            OverlayService.startServiceAction(this, OverlayService.ACTION_RELOAD_PREFS);
        }
    }

    private void openOverlayPermissionScreen() {
        try {
            Intent intent = new Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName())
            );
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Open Settings → Apps → EdgeVolume → Appear on top", Toast.LENGTH_LONG).show();
        }
    }

    private void requestUnrestrictedBattery() {
        PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
        if (pm != null && pm.isIgnoringBatteryOptimizations(getPackageName())) {
            Toast.makeText(this, "Already set to Unrestricted!", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            Intent intent = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
            intent.setData(Uri.parse("package:" + getPackageName()));
            startActivity(intent);
        } catch (Exception e) {
            try {
                Intent fallback = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                fallback.setData(Uri.parse("package:" + getPackageName()));
                startActivity(fallback);
            } catch (Exception ignored) {}
        }
    }

    // ---------- Style Helpers ----------

    private LinearLayout makeCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(roundRect(COLOR_CARD, 20, COLOR_STROKE));
        int p = dp(16);
        card.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(14);
        card.setLayoutParams(lp);
        return card;
    }

    private TextView makeSectionTitle(String text) {
        TextView tv = makeText(text, 15, COLOR_TEXT, true);
        tv.setPadding(0, 0, 0, dp(6));
        return tv;
    }

    private TextView makeOptionLabel(String text) {
        TextView tv = makeText(text, 13, COLOR_TEXT_SEC, false);
        tv.setPadding(0, dp(12), 0, dp(6));
        return tv;
    }

    private interface OnIndexSelected {
        void onSelected(int index);
    }

    private void addSegmentedRow(LinearLayout parent, String[] labels, int selectedIdx, OnIndexSelected listener) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setBackground(roundRect(0xFF0A0D11, 12, COLOR_STROKE));
        row.setPadding(dp(3), dp(3), dp(3), dp(3));

        final TextView[] items = new TextView[labels.length];
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            TextView tv = makeText(labels[i], 12, i == selectedIdx ? COLOR_TEXT : COLOR_TEXT_SEC, i == selectedIdx);
            tv.setGravity(Gravity.CENTER);
            tv.setPadding(dp(6), dp(9), dp(6), dp(9));
            tv.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            if (i == selectedIdx) {
                tv.setBackground(roundRect(COLOR_ACCENT_SOFT, 9, COLOR_ACCENT));
            }
            tv.setOnClickListener(v -> {
                for (int j = 0; j < items.length; j++) {
                    boolean sel = (j == idx);
                    items[j].setTextColor(sel ? COLOR_TEXT : COLOR_TEXT_SEC);
                    items[j].setTypeface(sel ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                    items[j].setBackground(sel ? roundRect(COLOR_ACCENT_SOFT, 9, COLOR_ACCENT) : null);
                }
                listener.onSelected(idx);
            });
            items[i] = tv;
            row.addView(tv);
        }
        parent.addView(row);
    }

    private interface OnChecked {
        void onChange(boolean checked);
    }

    private View makeToggleRow(String title, String sub, boolean initial, OnChecked onChecked) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(13), 0, dp(2));

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        textCol.setPadding(0, 0, dp(10), 0);

        textCol.addView(makeText(title, 14, COLOR_TEXT, false));
        TextView subTv = makeText(sub, 11, COLOR_TEXT_SEC, false);
        subTv.setPadding(0, dp(2), 0, 0);
        textCol.addView(subTv);
        row.addView(textCol);

        Switch sw = new Switch(this);
        sw.setChecked(initial);
        styleSwitch(sw);
        sw.setOnCheckedChangeListener((b, isChecked) -> onChecked.onChange(isChecked));
        row.addView(sw);
        return row;
    }

    private Button makePrimaryButton(String text) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setAllCaps(false);
        btn.setTextColor(0xFF04131D);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setBackground(roundRect(COLOR_ACCENT, 12, 0));
        return btn;
    }

    private Button makeSecondaryButton(String text) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setAllCaps(false);
        btn.setTextColor(COLOR_TEXT);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setBackground(roundRect(COLOR_CARD_ELEV, 12, COLOR_STROKE));
        return btn;
    }

    private void addWeightedButton(LinearLayout row, Button btn, int leftMargin, int rightMargin) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(42), 1f);
        lp.leftMargin = leftMargin;
        lp.rightMargin = rightMargin;
        btn.setLayoutParams(lp);
        row.addView(btn);
    }

    private void styleSeekBar(SeekBar sb) {
        ColorStateList accentList = ColorStateList.valueOf(COLOR_ACCENT);
        sb.setProgressTintList(accentList);
        sb.setThumbTintList(accentList);
        sb.setProgressBackgroundTintList(ColorStateList.valueOf(0xFF28303D));
        sb.setPadding(dp(8), dp(6), dp(8), dp(6));
    }

    private void styleSwitch(Switch sw) {
        int[][] states = new int[][]{
                new int[]{android.R.attr.state_checked},
                new int[]{-android.R.attr.state_checked}
        };
        sw.setThumbTintList(new ColorStateList(states, new int[]{COLOR_ACCENT, 0xFF94A3B8}));
        sw.setTrackTintList(new ColorStateList(states, new int[]{0xFF1D4D66, 0xFF2A313D}));
    }

    private TextView makeText(String text, float sp, int color, boolean bold) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        tv.setTextColor(color);
        if (bold) tv.setTypeface(Typeface.DEFAULT_BOLD);
        return tv;
    }

    private GradientDrawable roundRect(int fill, float radiusDp, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(dp(radiusDp));
        if (stroke != 0) {
            d.setStroke(dp(1), stroke);
        }
        return d;
    }

    private int dp(float dp) {
        return VolumeHelper.dp(this, dp);
    }
}
