package com.edgevolume.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/**
 * Minimal edge handle view designed for AMOLED screens (Samsung M51).
 * Invisible generous touch area with a crisp, slim visual pill flush against the screen edge.
 * Zero background redraws when idle.
 */
public class EdgeHandleView extends View {

    private final Paint bodyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint accentPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF pillRect = new RectF();
    private final RectF barRect = new RectF();

    private boolean sideRight = true;
    private boolean dragging = false;
    private int idleAlpha = 102; // ~40%
    private int accentColor = 0xFF38BDF8;

    public EdgeHandleView(Context context) {
        super(context);
        bodyPaint.setColor(0xD90E1117);
        accentPaint.setColor(accentColor);
    }

    public void configure(boolean sideRight, int idleOpacityPercent, int colorStyle) {
        this.sideRight = sideRight;
        this.idleAlpha = Math.round((Math.max(15, Math.min(90, idleOpacityPercent)) / 100f) * 255f);
        switch (colorStyle) {
            case 0: // Minimal White
                this.accentColor = 0xFFF1F5F9;
                break;
            case 1: // Slate
                this.accentColor = 0xFF94A3B8;
                break;
            default: // Electric Cyan
                this.accentColor = 0xFF38BDF8;
                break;
        }
        accentPaint.setColor(accentColor);
        setAlpha(dragging ? 1f : (idleAlpha / 255f));
        invalidate();
    }

    public void setActiveVisual(boolean active) {
        this.dragging = active;
        setAlpha(active ? 0.98f : (idleAlpha / 255f));
        invalidate();
    }

    public int getAccentColor() {
        return accentColor;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        float pillW = VolumeHelper.dp(getContext(), dragging ? 10 : 7);
        float pillH = h - VolumeHelper.dp(getContext(), 12);
        float top = (h - pillH) * 0.5f;
        float radius = pillW * 0.7f;

        if (sideRight) {
            pillRect.set(w - pillW, top, w + radius, top + pillH);
        } else {
            pillRect.set(-radius, top, pillW, top + pillH);
        }
        canvas.drawRoundRect(pillRect, radius, radius, bodyPaint);

        // Crisp inner indicator strip
        float barW = VolumeHelper.dp(getContext(), dragging ? 4 : 3);
        float barH = pillH * 0.58f;
        float barTop = (h - barH) * 0.5f;
        if (sideRight) {
            float right = w - VolumeHelper.dp(getContext(), 1.5f);
            barRect.set(right - barW, barTop, right, barTop + barH);
        } else {
            float left = VolumeHelper.dp(getContext(), 1.5f);
            barRect.set(left, barTop, left + barW, barTop + barH);
        }
        canvas.drawRoundRect(barRect, barW * 0.5f, barW * 0.5f, accentPaint);
    }
}
