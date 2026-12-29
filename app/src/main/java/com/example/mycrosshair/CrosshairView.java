package com.example.mycrosshair;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.View;

public class CrosshairView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public CrosshairView(Context context) {
        super(context);
        setWillNotDraw(false);
    }

    private float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        Context ctx = getContext();

        if (!PrefsHelper.isOverlayEnabled(ctx) || PrefsHelper.isQuickHidden(ctx)) {
            return;
        }

        int style = PrefsHelper.getStyle(ctx);
        int color = PrefsHelper.getColor(ctx);
        int alpha = Math.max(20, Math.min(255, PrefsHelper.getAlpha(ctx)));
        float thickness = dp(Math.max(1f, PrefsHelper.getThicknessDp(ctx)));
        float size = dp(Math.max(6f, PrefsHelper.getSizeDp(ctx)));
        float gap = dp(Math.max(0f, PrefsHelper.getGapDp(ctx)));
        float length = dp(Math.max(2f, PrefsHelper.getLengthDp(ctx)));

        int argb = Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color));
        paint.setColor(argb);
        paint.setStrokeWidth(thickness);
        paint.setStrokeCap(Paint.Cap.ROUND);

        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;

        if (style == PrefsHelper.STYLE_DOT || style == PrefsHelper.STYLE_DOT_RING) {
            paint.setStyle(Paint.Style.FILL);
            canvas.drawCircle(cx, cy, Math.max(thickness * 0.8f, dp(2f)), paint);
        }

        if (style == PrefsHelper.STYLE_CROSS || style == PrefsHelper.STYLE_DOT_RING) {
            paint.setStyle(Paint.Style.STROKE);
            float start = gap;
            float end = Math.max(start + dp(2f), Math.min(size / 2f, start + length));

            // ซ้าย / ขวา / บน / ล่าง
            canvas.drawLine(cx - end, cy, cx - start, cy, paint);
            canvas.drawLine(cx + start, cy, cx + end, cy, paint);
            canvas.drawLine(cx, cy - end, cx, cy - start, paint);
            canvas.drawLine(cx, cy + start, cx, cy + end, paint);
        }

        if (style == PrefsHelper.STYLE_RING || style == PrefsHelper.STYLE_DOT_RING) {
            paint.setStyle(Paint.Style.STROKE);
            float radius = Math.max(dp(4f), size / 2f);
            canvas.drawCircle(cx, cy, radius, paint);
        }
    }
}
