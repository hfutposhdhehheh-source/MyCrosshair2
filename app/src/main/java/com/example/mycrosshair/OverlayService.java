package com.example.mycrosshair;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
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
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class OverlayService extends Service {
    public static final String ACTION_REFRESH = "com.example.mycrosshair.ACTION_REFRESH";
    private static final String CHANNEL_ID = "crosshair_v2_channel";

    private WindowManager wm;
    private CrosshairView crosshairView;
    private LinearLayout dockContainer;
    private TextView bubbleBtn;
    private LinearLayout quickPanel;
    private TextView tvDockBadge;

    private WindowManager.LayoutParams crosshairParams;
    private WindowManager.LayoutParams dockParams;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private long lastTapTime = 0;
    private boolean expanded = false;

    @Override
    public void onCreate() {
        super.onCreate();
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        startForegroundCompat();
        createCrosshairOverlay();
        createDockOverlay();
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
                    .setContentTitle("CROSSHAIR STUDIO")
                    .setContentText("Overlay Dock พร้อมใช้งาน")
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
        int sizePx = dp(200);
        int flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS;

        crosshairParams = baseParams(sizePx, sizePx, flags);
        wm.addView(crosshairView, crosshairParams);
    }

    private void createDockOverlay() {
        dockContainer = new LinearLayout(this);
        dockContainer.setOrientation(LinearLayout.HORIZONTAL);
        dockContainer.setGravity(Gravity.CENTER_VERTICAL);

        // ปุ่มกลมหลัก
        bubbleBtn = new TextView(this);
        bubbleBtn.setText("A");
        bubbleBtn.setTextColor(Color.WHITE);
        bubbleBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        bubbleBtn.setTypeface(Typeface.DEFAULT_BOLD);
        bubbleBtn.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(dp(52), dp(52));
        bubbleBtn.setLayoutParams(bLp);
        styleBubble(false);

        // แผงด่วนพับได้
        quickPanel = new LinearLayout(this);
        quickPanel.setOrientation(LinearLayout.HORIZONTAL);
        quickPanel.setGravity(Gravity.CENTER_VERTICAL);
        quickPanel.setPadding(dp(8), dp(6), dp(8), dp(6));
        quickPanel.setVisibility(View.GONE);
        LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, dp(52));
        pLp.leftMargin = dp(8);
        quickPanel.setLayoutParams(pLp);

        GradientDrawable panelBg = new GradientDrawable();
        panelBg.setCornerRadius(dp(26));
        panelBg.setColor(Color.parseColor("#E60D1320"));
        panelBg.setStroke(dp(1), Color.parseColor("#38BDF8"));
        quickPanel.setBackground(panelBg);

        tvDockBadge = new TextView(this);
        tvDockBadge.setTextColor(Color.parseColor("#7DD3FC"));
        tvDockBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        tvDockBadge.setPadding(dp(6), 0, dp(6), 0);
        quickPanel.addView(tvDockBadge);

        quickPanel.addView(makeMiniBtn("สลับ", () -> {
            int next = (PrefsHelper.getActivePreset(this) + 1) % 3;
            PrefsHelper.setActivePreset(this, next);
            applyState();
        }));
        quickPanel.addView(makeMiniBtn("ซ่อน", () -> {
            PrefsHelper.setQuickHidden(this, !PrefsHelper.isQuickHidden(this));
            applyState();
        }));
        quickPanel.addView(makeMiniBtn("ล็อก", () -> {
            PrefsHelper.setCrosshairLocked(this, !PrefsHelper.isCrosshairLocked(this));
            applyState();
        }));
        quickPanel.addView(makeMiniBtn("แอป", () -> {
            Intent open = new Intent(this, MainActivity.class);
            open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(open);
            expanded = false;
            applyState();
        }));

        dockContainer.addView(bubbleBtn);
        dockContainer.addView(quickPanel);

        int flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN;
        dockParams = baseParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                flags
        );
        dockParams.x = PrefsHelper.getBubbleX(this);
        dockParams.y = PrefsHelper.getBubbleY(this);

        final int touchSlop = ViewConfiguration.get(this).getScaledTouchSlop();
        bubbleBtn.setOnTouchListener(new View.OnTouchListener() {
            private int initialX, initialY;
            private float downX, downY;
            private boolean moved;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        initialX = dockParams.x;
                        initialY = dockParams.y;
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
                            dockParams.x = initialX + dx;
                            dockParams.y = initialY + dy;
                            safeUpdate(dockContainer, dockParams);
                        }
                        return true;

                    case MotionEvent.ACTION_UP:
                        if (moved) {
                            int screenW = getResources().getDisplayMetrics().widthPixels;
                            int maxSnap = Math.max(0, screenW / 2 - dp(38));
                            if (Math.abs(dockParams.x) > maxSnap * 0.72f) {
                                dockParams.x = dockParams.x >= 0 ? maxSnap : -maxSnap;
                                safeUpdate(dockContainer, dockParams);
                            }
                            PrefsHelper.setBubbleX(OverlayService.this, dockParams.x);
                            PrefsHelper.setBubbleY(OverlayService.this, dockParams.y);
                        } else {
                            handleBubbleTap();
                        }
                        return true;
                }
                return false;
            }
        });

        wm.addView(dockContainer, dockParams);
    }

    private Button makeMiniBtn(String text, Runnable action) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextColor(Color.WHITE);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        b.setMinimumWidth(0);
        b.setMinWidth(0);
        b.setMinimumHeight(dp(36));
        b.setPadding(dp(8), 0, dp(8), 0);

        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(12));
        bg.setColor(Color.parseColor("#1E293B"));
        b.setBackground(bg);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, dp(36));
        lp.leftMargin = dp(4);
        b.setLayoutParams(lp);
        b.setOnClickListener(v -> action.run());
        return b;
    }

    private void styleBubble(boolean hidden) {
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(hidden ? Color.parseColor("#CC3F1D24") : Color.parseColor("#E60F172A"));
        bg.setStroke(dp(2), hidden ? Color.parseColor("#FB7185") : Color.parseColor("#38BDF8"));
        bubbleBtn.setBackground(bg);
    }

    private void handleBubbleTap() {
        long now = SystemClock.uptimeMillis();
        if (now - lastTapTime < 320) {
            // ดับเบิลแท็บ = ซ่อน/แสดงไว
            PrefsHelper.setQuickHidden(this, !PrefsHelper.isQuickHidden(this));
            expanded = false;
            applyState();
            lastTapTime = 0;
            return;
        }
        lastTapTime = now;

        handler.postDelayed(() -> {
            if (lastTapTime != 0 && SystemClock.uptimeMillis() - lastTapTime >= 310) {
                // แตะครั้งเดียว = กาง/พับแผงด่วน
                expanded = !expanded;
                applyState();
                lastTapTime = 0;
            }
        }, 320);
    }

    private void applyState() {
        if (crosshairView != null && crosshairParams != null) {
            int boxSize = dp(Math.max(200, PrefsHelper.getSizeDp(this) * 4 + 80));
            crosshairParams.width = boxSize;
            crosshairParams.height = boxSize;
            crosshairParams.x = dp(PrefsHelper.getOffsetX(this));
            crosshairParams.y = dp(PrefsHelper.getOffsetY(this));
            boolean showCross = PrefsHelper.isOverlayEnabled(this) && !PrefsHelper.isQuickHidden(this);
            crosshairView.setVisibility(showCross ? View.VISIBLE : View.GONE);
            crosshairView.invalidate();
            safeUpdate(crosshairView, crosshairParams);
        }

        if (dockContainer != null && dockParams != null) {
            boolean showBubble = PrefsHelper.isBubbleEnabled(this);
            dockContainer.setVisibility(showBubble ? View.VISIBLE : View.GONE);

            int preset = PrefsHelper.getActivePreset(this);
            char slotChar = (char) ('A' + preset);
            boolean hidden = PrefsHelper.isQuickHidden(this);
            boolean locked = PrefsHelper.isCrosshairLocked(this);

            styleBubble(hidden);
            bubbleBtn.setText(hidden ? "OFF" : (locked ? slotChar + "🔒" : String.valueOf(slotChar)));
            tvDockBadge.setText("P-" + slotChar + (locked ? " · LOCK" : ""));
            quickPanel.setVisibility(expanded ? View.VISIBLE : View.GONE);

            dockParams.x = PrefsHelper.getBubbleX(this);
            dockParams.y = PrefsHelper.getBubbleY(this);
            safeUpdate(dockContainer, dockParams);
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
            if (dockContainer != null && dockContainer.isAttachedToWindow()) wm.removeView(dockContainer);
        } catch (Exception ignored) {
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
