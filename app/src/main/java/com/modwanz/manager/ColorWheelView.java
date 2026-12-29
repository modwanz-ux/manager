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
    private float innerAngle = 98.4f;
    private int selectedColor = Color.HSVToColor(hsv);
    private OnColorChangeListener listener;

    private final Paint outerRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint innerRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint thumbFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint thumbStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF innerRect = new RectF();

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
        if (activeMode != 0) return;
        selectedColor = color;
        float[] tmp = new float[3];
        Color.colorToHSV(color, tmp);
        if (tmp[1] > 0.01f) {
            hsv[0] = tmp[0];
        }
        hsv[1] = tmp[1];
        hsv[2] = tmp[2];

        if (tmp[1] < 0.02f) {
            innerAngle = tmp[2] >= 0.99f ? 0f : 240f + tmp[2] * 120f;
        } else if (tmp[2] >= 0.98f) {
            innerAngle = tmp[1] * 120f;
        } else {
            innerAngle = 120f + (1f - tmp[2]) * 120f;
        }
        invalidate();
    }

    public int getColor() {
        return selectedColor;
    }

    private int lerpColor(int c1, int c2, float t) {
        float clamped = Math.max(0f, Math.min(1f, t));
        int r = Math.round(Color.red(c1) + (Color.red(c2) - Color.red(c1)) * clamped);
        int g = Math.round(Color.green(c1) + (Color.green(c2) - Color.green(c1)) * clamped);
        int b = Math.round(Color.blue(c1) + (Color.blue(c2) - Color.blue(c1)) * clamped);
        return Color.rgb(r, g, b);
    }

    private int colorAtInnerAngle(float hue, float deg) {
        float a = ((deg % 360f) + 360f) % 360f;
        int pureHue = Color.HSVToColor(new float[]{hue, 1f, 1f});
        if (a < 120f) {
            return lerpColor(Color.WHITE, pureHue, a / 120f);
        } else if (a < 240f) {
            return lerpColor(pureHue, Color.BLACK, (a - 120f) / 120f);
        } else {
            return lerpColor(Color.BLACK, Color.WHITE, (a - 240f) / 120f);
        }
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
        innerRect.set(cx - innerR, cy - innerR, cx + innerR, cy + innerR);
        outerRingPaint.setShader(new SweepGradient(cx, cy, hueColors, null));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float d = getResources().getDisplayMetrics().density;

        // Outer Hue circle
        canvas.drawCircle(cx, cy, outerR, outerRingPaint);

        // Inner Value / Saturation ring
        int pureHue = Color.HSVToColor(new float[]{hsv[0], 1f, 1f});
        innerRingPaint.setShader(new SweepGradient(cx, cy, new int[]{
                Color.WHITE, pureHue, Color.BLACK, Color.WHITE
        }, null));
        canvas.drawArc(innerRect, 0, 360, false, innerRingPaint);

        // Outer Hue Thumb
        double hueRad = Math.toRadians(hsv[0]);
        float hx = cx + (float) (outerR * Math.cos(hueRad));
        float hy = cy + (float) (outerR * Math.sin(hueRad));
        thumbFillPaint.setColor(pureHue);
        canvas.drawCircle(hx, hy, 13f * d, thumbFillPaint);
        canvas.drawCircle(hx, hy, 13f * d, thumbStrokePaint);

        // Inner Brightness/Saturation Thumb (follows finger 1:1 around 360 degrees)
        double valRad = Math.toRadians(innerAngle);
        float vx = cx + (float) (innerR * Math.cos(valRad));
        float vy = cy + (float) (innerR * Math.sin(valRad));
        thumbFillPaint.setColor(selectedColor);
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
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(true);
                }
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
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(false);
                }
                return true;
        }
        return super.onTouchEvent(event);
    }

    private void updateFromTouch(float angle) {
        float normAngle = ((angle % 360f) + 360f) % 360f;
        if (activeMode == 1) {
            hsv[0] = normAngle;
            if (innerAngle > 235f || innerAngle < 10f) {
                innerAngle = 120f;
            }
            selectedColor = colorAtInnerAngle(hsv[0], innerAngle);
        } else if (activeMode == 2) {
            innerAngle = normAngle;
            selectedColor = colorAtInnerAngle(hsv[0], innerAngle);
        }

        float savedHue = hsv[0];
        Color.colorToHSV(selectedColor, hsv);
        hsv[0] = savedHue;

        invalidate();
        if (listener != null) {
            listener.onColorChanged(selectedColor);
        }
    }
}
