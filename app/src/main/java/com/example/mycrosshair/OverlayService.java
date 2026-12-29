package com.example.mycrosshair;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.WindowManager;
import android.widget.TextView;

public class OverlayService extends Service {
    public static final String ACTION_REFRESH = "com.example.mycrosshair.ACTION_REFRESH";
    private static final String CHANNEL_ID = "crosshair_v2_channel";

    private WindowManager wm;
    private CrosshairView crosshairView;
    private TextView bubbleView;
    private WindowManager.LayoutParams crosshairParams;
    private WindowManager.LayoutParams bubbleParams;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private long lastTapTime = 0;

    @Override
    public void onCreate() {
        super.onCreate();
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        startForegroundCompat();
        createCrosshairOverlay();
        createBubbleOverlay();
        applyState();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (!Settings.canDrawOverlays(this)) {
            stopSelf();
            return START_NOT_STICKY;
        }
        applyState();
        return START_STICKY;
    }

    private void startForegroundCompat() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            NotificationChannel ch = new NotificationChannel(
                    CHANNEL_ID,
                    "MyCrosshair v2 Overlay",
                    NotificationManager.IMPORTANCE_LOW
            );
            if (nm != null) nm.createNotificationChannel(ch);

            Notification notif = new Notification.Builder(this, CHANNEL_ID)
                    .setContentTitle("MyCrosshair 2.0")
                    .setContentText("กำลังทำงานบนหน้าจอ")
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .build();
            startForeground(2001, notif);
        }
    }

    private WindowManager.LayoutParams baseParams(int width, int height, int flags) {
        int type = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;

        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                width,
                height,
                type,
                flags,
                PixelFormat.TRANSLUCENT
        );
        params.gravity = Gravity.CENTER;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            params.layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        }
        return params;
    }

    private void createCrosshairOverlay() {
        crosshairView = new CrosshairView(this);
        int sizePx = dp(180);
        int flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS;

        crosshairParams = baseParams(sizePx, sizePx, flags);
        wm.addView(crosshairView, crosshairParams);
    }

    private void createBubbleOverlay() {
        bubbleView = new TextView(this);
        bubbleView.setText("v2");
        bubbleView.setTextColor(Color.WHITE);
        bubbleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        bubbleView.setGravity(Gravity.CENTER);

        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(Color.parseColor("#CC141821"));
        bg.setStroke(dp(2), Color.parseColor("#38BDF8"));
        bubbleView.setBackground(bg);

        int sizePx = dp(48);
        int flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN;

        bubbleParams = baseParams(sizePx, sizePx, flags);
        bubbleParams.x = PrefsHelper.getBubbleX(this);
        bubbleParams.y = PrefsHelper.getBubbleY(this);

        final int touchSlop = ViewConfiguration.get(this).getScaledTouchSlop();
        bubbleView.setOnTouchListener(new View.OnTouchListener() {
            private int initialX, initialY;
            private float downX, downY;
            private boolean moved;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        initialX = bubbleParams.x;
                        initialY = bubbleParams.y;
                        downX = event.getRawX();
                        downY = event.getRawY();
                        moved = false;
                        return true;

                    case MotionEvent.ACTION_MOVE:
                        if (PrefsHelper.isBubbleLocked(OverlayService.this)) return true;
                        int dx = Math.round(event.getRawX() - downX);
                        int dy = Math.round(event.getRawY() - downY);
                        if (Math.abs(dx) > touchSlop || Math.abs(dy) > touchSlop) {
                            moved = true;
                        }
                        if (moved) {
                            bubbleParams.x = initialX + dx;
                            bubbleParams.y = initialY + dy;
                            safeUpdate(bubbleView, bubbleParams);
                        }
                        return true;

                    case MotionEvent.ACTION_UP:
                        if (moved) {
                            PrefsHelper.setBubbleX(OverlayService.this, bubbleParams.x);
                            PrefsHelper.setBubbleY(OverlayService.this, bubbleParams.y);
                        } else {
                            handleBubbleTap();
                        }
                        return true;
                }
                return false;
            }
        });

        wm.addView(bubbleView, bubbleParams);
    }

    private void handleBubbleTap() {
        long now = SystemClock.uptimeMillis();
        if (now - lastTapTime < 350) {
            // ดับเบิลแท็บ = ซ่อน/แสดงเป้าไว
            boolean nextHidden = !PrefsHelper.isQuickHidden(this);
            PrefsHelper.setQuickHidden(this, nextHidden);
            applyState();
            lastTapTime = 0;
            return;
        }
        lastTapTime = now;

        handler.postDelayed(() -> {
            if (lastTapTime != 0 && SystemClock.uptimeMillis() - lastTapTime >= 340) {
                // แตะครั้งเดียว = สลับพรีเซ็ต A -> B -> C
                int nextPreset = (PrefsHelper.getActivePreset(this) + 1) % 3;
                PrefsHelper.setActivePreset(this, nextPreset);
                applyState();
                lastTapTime = 0;
            }
        }, 350);
    }

    private void applyState() {
        if (crosshairView != null && crosshairParams != null) {
            int boxSize = dp(Math.max(180, PrefsHelper.getSizeDp(this) * 4 + 80));
            crosshairParams.width = boxSize;
            crosshairParams.height = boxSize;
            crosshairParams.x = dp(PrefsHelper.getOffsetX(this));
            crosshairParams.y = dp(PrefsHelper.getOffsetY(this));
            boolean showCross = PrefsHelper.isOverlayEnabled(this) && !PrefsHelper.isQuickHidden(this);
            crosshairView.setVisibility(showCross ? View.VISIBLE : View.GONE);
            crosshairView.invalidate();
            safeUpdate(crosshairView, crosshairParams);
        }

        if (bubbleView != null && bubbleParams != null) {
            boolean showBubble = PrefsHelper.isBubbleEnabled(this);
            bubbleView.setVisibility(showBubble ? View.VISIBLE : View.GONE);
            char slotChar = (char) ('A' + PrefsHelper.getActivePreset(this));
            if (PrefsHelper.isQuickHidden(this)) {
                bubbleView.setText("OFF");
            } else if (PrefsHelper.isCrosshairLocked(this)) {
                bubbleView.setText(slotChar + "🔒");
            } else {
                bubbleView.setText(String.valueOf(slotChar));
            }
            bubbleParams.x = PrefsHelper.getBubbleX(this);
            bubbleParams.y = PrefsHelper.getBubbleY(this);
            safeUpdate(bubbleView, bubbleParams);
        }
    }

    private void safeUpdate(View view, WindowManager.LayoutParams params) {
        try {
            if (view.isAttachedToWindow()) {
                wm.updateViewLayout(view, params);
            }
        } catch (Exception ignored) {
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
        try {
            if (crosshairView != null && crosshairView.isAttachedToWindow()) wm.removeView(crosshairView);
            if (bubbleView != null && bubbleView.isAttachedToWindow()) wm.removeView(bubbleView);
        } catch (Exception ignored) {
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
