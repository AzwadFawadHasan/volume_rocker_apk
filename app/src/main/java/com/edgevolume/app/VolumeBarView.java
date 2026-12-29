package com.edgevolume.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;

/**
 * Tactile vertical volume slider rendered cleanly on Canvas with rounded pill clipping.
 * Zero allocations during onDraw and zero continuous redraws when idle.
 */
public class VolumeBarView extends View {

    public interface OnVolumeChangeListener {
        void onVolumeChanged(int value, boolean fromUser);
        void onInteractionStart();
        void onInteractionEnd();
    }

    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF trackRect = new RectF();
    private final RectF fillRect = new RectF();
    private final Path clipPath = new Path();

    private int max = 15;
    private int progress = 0;
    private int accentColor = 0xFF38BDF8;
    private boolean mutedColor = false;
    private OnVolumeChangeListener listener;

    public VolumeBarView(Context context) {
        super(context);
        trackPaint.setColor(0xFF232933);
        fillPaint.setColor(accentColor);
        thumbPaint.setColor(0xFFFFFFFF);
    }

    public void setAccentColor(int color) {
        this.accentColor = color;
        updateFillColor();
        invalidate();
    }

    public void setMax(int max) {
        this.max = Math.max(1, max);
        if (progress > this.max) progress = this.max;
        invalidate();
    }

    public void setProgress(int value) {
        int clamped = Math.max(0, Math.min(max, value));
        if (clamped != this.progress) {
            this.progress = clamped;
            this.mutedColor = (clamped == 0);
            updateFillColor();
            invalidate();
        }
    }

    public int getProgress() {
        return progress;
    }

    public void setOnVolumeChangeListener(OnVolumeChangeListener listener) {
        this.listener = listener;
    }

    private void updateFillColor() {
        fillPaint.setColor(mutedColor ? 0xFF64748B : accentColor);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        float pad = VolumeHelper.dp(getContext(), 2);
        trackRect.set(pad, pad, w - pad, h - pad);
        float radius = trackRect.width() * 0.5f;
        clipPath.reset();
        clipPath.addRoundRect(trackRect, radius, radius, Path.Direction.CW);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (trackRect.isEmpty()) return;
        float radius = trackRect.width() * 0.5f;

        canvas.save();
        canvas.clipPath(clipPath);
        // Track background
        canvas.drawRoundRect(trackRect, radius, radius, trackPaint);

        // Filled portion from bottom up
        float ratio = max > 0 ? (progress / (float) max) : 0f;
        float fillHeight = trackRect.height() * ratio;
        if (fillHeight > 0.5f) {
            float top = trackRect.bottom - fillHeight;
            fillRect.set(trackRect.left, top, trackRect.right, trackRect.bottom);
            canvas.drawRect(fillRect, fillPaint);

            // Subtle indicator pill line near the top edge of fill when > 12%
            if (fillHeight > VolumeHelper.dp(getContext(), 14)) {
                float lineW = trackRect.width() * 0.42f;
                float cx = trackRect.centerX();
                float lineY = top + VolumeHelper.dp(getContext(), 7);
                float lineH = VolumeHelper.dp(getContext(), 3);
                thumbPaint.setAlpha(210);
                canvas.drawRoundRect(
                        cx - lineW * 0.5f,
                        lineY,
                        cx + lineW * 0.5f,
                        lineY + lineH,
                        lineH * 0.5f,
                        lineH * 0.5f,
                        thumbPaint
                );
            }
        }
        canvas.restore();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        int action = event.getActionMasked();
        switch (action) {
            case MotionEvent.ACTION_DOWN:
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                if (listener != null) listener.onInteractionStart();
                updateFromTouch(event.getY());
                return true;
            case MotionEvent.ACTION_MOVE:
                updateFromTouch(event.getY());
                return true;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                updateFromTouch(event.getY());
                if (listener != null) listener.onInteractionEnd();
                return true;
            default:
                return super.onTouchEvent(event);
        }
    }

    private void updateFromTouch(float y) {
        if (trackRect.height() <= 0) return;
        float clampedY = Math.max(trackRect.top, Math.min(trackRect.bottom, y));
        float ratio = 1f - ((clampedY - trackRect.top) / trackRect.height());
        int next = Math.round(ratio * max);
        if (next != progress) {
            progress = next;
            mutedColor = (next == 0);
            updateFillColor();
            invalidate();
            if (listener != null) {
                listener.onVolumeChanged(next, true);
            }
        }
    }
}
