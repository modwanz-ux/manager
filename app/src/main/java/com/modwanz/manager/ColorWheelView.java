package com.modwanz.manager;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.SweepGradient;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

public class ColorWheelView extends View {

    public interface OnColorChangeListener {
        void onColorChanged(int color);
    }

    private final float[] hsv = new float[]{103f, 0.82f, 1.0f}; // default #6AFF2E
    private OnColorChangeListener listener;

    private final Paint outerRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint innerRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint thumbFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint thumbStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private float cx, cy, outerR, innerR;
    private int activeMode = 0; // 1 = outer hue, 2 = inner value/sat

    private final int[] hueColors = new int[]{
            Color.RED, Color.YELLOW, Color.GREEN, Color.CYAN, Color.BLUE, Color.MAGENTA, Color.RED
    };

    public ColorWheelView(Context context) {
        super(context);
        init();
    }

    public ColorWheelView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        float d = getResources().getDisplayMetrics().density;
        outerRingPaint.setStyle(Paint.Style.STROKE);
        outerRingPaint.setStrokeWidth(7f * d);
        outerRingPaint.setStrokeCap(Paint.Cap.ROUND);

        innerRingPaint.setStyle(Paint.Style.STROKE);
        innerRingPaint.setStrokeWidth(6f * d);
        innerRingPaint.setStrokeCap(Paint.Cap.ROUND);

        thumbFillPaint.setStyle(Paint.Style.FILL);
        thumbStrokePaint.setStyle(Paint.Style.STROKE);
        thumbStrokePaint.setStrokeWidth(2.5f * d);
        thumbStrokePaint.setColor(Color.WHITE);
    }

    public void setOnColorChangeListener(OnColorChangeListener l) {
        this.listener = l;
    }

    public void setColor(int color) {
        Color.colorToHSV(color, hsv);
        invalidate();
    }

    public int getColor() {
        return Color.HSVToColor(hsv);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        cx = w / 2f;
        cy = h / 2f;
        float min = Math.min(w, h) / 2f;
        float d = getResources().getDisplayMetrics().density;
        outerR = min - 22f * d;
        innerR = outerR - 26f * d;
        outerRingPaint.setShader(new SweepGradient(cx, cy, hueColors, null));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float d = getResources().getDisplayMetrics().density;

        // Outer Hue circle
        canvas.drawCircle(cx, cy, outerR, outerRingPaint);

        // Inner Value / Saturation arc
        int pureHue = Color.HSVToColor(new float[]{hsv[0], 1f, 1f});
        innerRingPaint.setShader(new SweepGradient(cx, cy, new int[]{
                Color.WHITE, pureHue, Color.BLACK, Color.WHITE
        }, null));
        RectF innerRect = new RectF(cx - innerR, cy - innerR, cx + innerR, cy + innerR);
        canvas.drawArc(innerRect, 0, 360, false, innerRingPaint);

        int current = getColor();

        // Outer Hue Thumb
        double hueRad = Math.toRadians(hsv[0]);
        float hx = cx + (float) (outerR * Math.cos(hueRad));
        float hy = cy + (float) (outerR * Math.sin(hueRad));
        thumbFillPaint.setColor(pureHue);
        canvas.drawCircle(hx, hy, 13f * d, thumbFillPaint);
        canvas.drawCircle(hx, hy, 13f * d, thumbStrokePaint);

        // Inner Brightness/Saturation Thumb
        double valAngle = Math.toRadians(120 + (1f - hsv[2]) * 220f);
        float vx = cx + (float) (innerR * Math.cos(valAngle));
        float vy = cy + (float) (innerR * Math.sin(valAngle));
        thumbFillPaint.setColor(current);
        canvas.drawCircle(vx, vy, 12f * d, thumbFillPaint);
        canvas.drawCircle(vx, vy, 12f * d, thumbStrokePaint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX() - cx;
        float y = event.getY() - cy;
        float dist = (float) Math.hypot(x, y);
        float angle = (float) Math.toDegrees(Math.atan2(y, x));
        if (angle < 0) angle += 360f;

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                float mid = (outerR + innerR) / 2f;
                activeMode = dist >= mid ? 1 : 2;
                updateFromTouch(angle);
                return true;
            case MotionEvent.ACTION_MOVE:
                updateFromTouch(angle);
                return true;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                activeMode = 0;
                return true;
        }
        return super.onTouchEvent(event);
    }

    private void updateFromTouch(float angle) {
        if (activeMode == 1) {
            hsv[0] = angle % 360f;
            if (hsv[1] < 0.2f) hsv[1] = 0.85f;
            if (hsv[2] < 0.2f) hsv[2] = 0.95f;
        } else if (activeMode == 2) {
            float norm = ((angle - 120f + 360f) % 360f) / 360f;
            if (norm < 0.5f) {
                hsv[1] = Math.min(1f, 0.2f + norm * 1.6f);
                hsv[2] = 1f;
            } else {
                hsv[1] = 1f;
                hsv[2] = Math.max(0.05f, 1f - (norm - 0.5f) * 1.9f);
            }
        }
        invalidate();
        if (listener != null) {
            listener.onColorChanged(getColor());
        }
    }
}
