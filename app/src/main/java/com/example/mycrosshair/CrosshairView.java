package com.example.mycrosshair;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.View;

public class CrosshairView extends View {
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint outlinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private int style = PrefsHelper.STYLE_DOT_RING;
    private int color = Color.parseColor("#00F5D4");
    private int sizeDp = 22;
    private int thicknessDp = 2;
    private int alpha = 235;

    public CrosshairView(Context context) {
        super(context);
        refreshFromPrefs();
    }

    public void refreshFromPrefs() {
        Context c = getContext();
        style = PrefsHelper.getStyle(c);
        color = PrefsHelper.getColor(c);
        sizeDp = PrefsHelper.getSizeDp(c);
        thicknessDp = PrefsHelper.getThicknessDp(c);
        alpha = PrefsHelper.getAlpha(c);

        float density = c.getResources().getDisplayMetrics().density;
        float strokePx = Math.max(1.5f, thicknessDp * density);

        fillPaint.setColor(color);
        fillPaint.setAlpha(alpha);
        fillPaint.setStrokeWidth(strokePx);
        fillPaint.setStrokeCap(Paint.Cap.ROUND);

        outlinePaint.setColor(Color.BLACK);
        outlinePaint.setAlpha((int) (alpha * 0.72f));
        outlinePaint.setStrokeWidth(strokePx + 2.2f * density);
        outlinePaint.setStrokeCap(Paint.Cap.ROUND);

        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        float d = getResources().getDisplayMetrics().density;
        float r = (sizeDp * d) / 2f;
        float gap = Math.max(4f * d, r * 0.28f);

        if (style == PrefsHelper.STYLE_DOT) {
            float dotR = Math.max(2.5f * d, thicknessDp * d * 1.2f);
            outlinePaint.setStyle(Paint.Style.FILL);
            fillPaint.setStyle(Paint.Style.FILL);
            canvas.drawCircle(cx, cy, dotR + 1.4f * d, outlinePaint);
            canvas.drawCircle(cx, cy, dotR, fillPaint);
        } else if (style == PrefsHelper.STYLE_CROSS) {
            outlinePaint.setStyle(Paint.Style.STROKE);
            fillPaint.setStyle(Paint.Style.STROKE);
            drawCrossLines(canvas, cx, cy, gap, r, outlinePaint);
            drawCrossLines(canvas, cx, cy, gap, r, fillPaint);
        } else if (style == PrefsHelper.STYLE_RING) {
            outlinePaint.setStyle(Paint.Style.STROKE);
            fillPaint.setStyle(Paint.Style.STROKE);
            canvas.drawCircle(cx, cy, r, outlinePaint);
            canvas.drawCircle(cx, cy, r, fillPaint);
        } else {
            // DOT + RING
            outlinePaint.setStyle(Paint.Style.STROKE);
            fillPaint.setStyle(Paint.Style.STROKE);
            canvas.drawCircle(cx, cy, r, outlinePaint);
            canvas.drawCircle(cx, cy, r, fillPaint);

            float dotR = Math.max(2f * d, thicknessDp * d * 0.9f);
            outlinePaint.setStyle(Paint.Style.FILL);
            fillPaint.setStyle(Paint.Style.FILL);
            canvas.drawCircle(cx, cy, dotR + 1.2f * d, outlinePaint);
            canvas.drawCircle(cx, cy, dotR, fillPaint);
        }
    }

    private void drawCrossLines(Canvas canvas, float cx, float cy, float gap, float len, Paint p) {
        canvas.drawLine(cx - len, cy, cx - gap, cy, p);
        canvas.drawLine(cx + gap, cy, cx + len, cy, p);
        canvas.drawLine(cx, cy - len, cx, cy - gap, p);
        canvas.drawLine(cx, cy + gap, cx, cy + len, p);
    }
}
