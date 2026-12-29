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
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

public class OverlayService extends Service {
    public static final String ACTION_REFRESH = "com.example.mycrosshair.ACTION_REFRESH";
    private static final String CHANNEL_ID = "crosshair_dock_v3";

    private WindowManager wm;
    private CrosshairView crosshairView;

    private LinearLayout dockRoot;
    private FrameLayout orb;
    private View orbRing;
    private TextView orbSlot, orbState;

    private LinearLayout drawer;
    private Button[] slotBtns = new Button[3];
    private Button btnHide, btnLock;

    private WindowManager.LayoutParams crossParams;
    private WindowManager.LayoutParams dockParams;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private long lastTap = 0;
    private boolean expanded = false;
    private boolean snappedRight = false;
    private boolean lastRight = false;

    @Override
    public void onCreate() {
        super.onCreate();
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        startForegroundCompat();
        createCrosshair();
        createDock();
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
                    CHANNEL_ID, "CROSSHAIR Dock", NotificationManager.IMPORTANCE_LOW);
            if (nm != null) nm.createNotificationChannel(ch);

            Notification n = new Notification.Builder(this, CHANNEL_ID)
                    .setContentTitle("CROSSHAIR STUDIO")
                    .setContentText("HUD Dock Running")
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .build();
            startForeground(2504, n);
        }
    }

    private WindowManager.LayoutParams lp(int w, int h, int flags) {
        int type = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(w, h, type, flags, PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.CENTER;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            p.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        }
        return p;
    }

    private void createCrosshair() {
        crosshairView = new CrosshairView(this);
        crossParams = lp(dp(220), dp(220),
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                        | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);
        wm.addView(crosshairView, crossParams);
    }

    private void createDock() {
        dockRoot = new LinearLayout(this);
        dockRoot.setOrientation(LinearLayout.HORIZONTAL);
        dockRoot.setGravity(Gravity.CENTER_VERTICAL);

        // ORB
        orb = new FrameLayout(this);
        orb.setLayoutParams(new LinearLayout.LayoutParams(dp(56), dp(56)));

        orbRing = new View(this);
        orbRing.setLayoutParams(new FrameLayout.LayoutParams(dp(56), dp(56)));
        orb.addView(orbRing);

        LinearLayout textBox = new LinearLayout(this);
        textBox.setOrientation(LinearLayout.VERTICAL);
        textBox.setGravity(Gravity.CENTER);

        orbSlot = new TextView(this);
        orbSlot.setText("A");
        orbSlot.setTextColor(Color.WHITE);
        orbSlot.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        orbSlot.setTypeface(Typeface.DEFAULT_BOLD);
        textBox.addView(orbSlot);

        orbState = new TextView(this);
        orbState.setText("LIVE");
        orbState.setTextSize(TypedValue.COMPLEX_UNIT_SP, 8);
        orbState.setTypeface(Typeface.MONOSPACE);
        textBox.addView(orbState);
        orb.addView(textBox);

        // 2-ROW COMPACT DRAWER (ปรับง่าย ไม่เบียดจอ)
        drawer = new LinearLayout(this);
        drawer.setOrientation(LinearLayout.VERTICAL);
        drawer.setPadding(dp(10), dp(8), dp(10), dp(8));
        drawer.setVisibility(View.GONE);

        GradientDrawable dBg = new GradientDrawable();
        dBg.setCornerRadius(dp(18));
        dBg.setColor(Color.parseColor("#F0060B16"));
        dBg.setStroke(dp(1.5f), Color.parseColor("#38BDF8"));
        drawer.setBackground(dBg);

        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        String[] slots = {"A", "B", "C"};
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            Button b = chip(slots[i], dp(34), "#E2E8F0");
            b.setOnClickListener(v -> {
                PrefsHelper.setActivePreset(this, idx);
                applyState();
            });
            slotBtns[i] = b;
            topRow.addView(b);
        }
        btnHide = chip("HIDE", dp(48), "#FDA4AF");
        btnHide.setOnClickListener(v -> {
            PrefsHelper.setQuickHidden(this, !PrefsHelper.isQuickHidden(this));
            applyState();
        });
        btnLock = chip("LOCK", dp(48), "#6EE7B7");
        btnLock.setOnClickListener(v -> {
            PrefsHelper.setCrosshairLocked(this, !PrefsHelper.isCrosshairLocked(this));
            applyState();
        });
        topRow.addView(btnHide);
        topRow.addView(btnLock);
        drawer.addView(topRow);

        LinearLayout botRow = new LinearLayout(this);
        botRow.setOrientation(LinearLayout.HORIZONTAL);
        botRow.setGravity(Gravity.CENTER_VERTICAL);
        botRow.setPadding(0, dp(6), 0, 0);

        botRow.addView(actionChip("X-", dp(34), "#7DD3FC", () -> {
            PrefsHelper.setOffsetX(this, PrefsHelper.getOffsetX(this) - 2);
            applyState();
        }));
        botRow.addView(actionChip("X+", dp(34), "#7DD3FC", () -> {
            PrefsHelper.setOffsetX(this, PrefsHelper.getOffsetX(this) + 2);
            applyState();
        }));
        botRow.addView(actionChip("Y-", dp(34), "#7DD3FC", () -> {
            PrefsHelper.setOffsetY(this, PrefsHelper.getOffsetY(this) - 2);
            applyState();
        }));
        botRow.addView(actionChip("Y+", dp(34), "#7DD3FC", () -> {
            PrefsHelper.setOffsetY(this, PrefsHelper.getOffsetY(this) + 2);
            applyState();
        }));
        botRow.addView(actionChip("APP", dp(46), "#E9D5FF", () -> {
            Intent open = new Intent(this, MainActivity.class);
            open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(open);
            expanded = false;
            applyState();
        }));
        botRow.addView(actionChip("×", dp(32), "#CBD5E1", () -> {
            expanded = false;
            applyState();
        }));
        drawer.addView(botRow);

        dockRoot.addView(orb);
        dockRoot.addView(drawer);

        dockParams = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN);
        dockParams.x = PrefsHelper.getBubbleX(this);
        dockParams.y = PrefsHelper.getBubbleY(this);
        snappedRight = dockParams.x >= 0;

        final int slop = ViewConfiguration.get(this).getScaledTouchSlop();
        orb.setOnTouchListener(new View.OnTouchListener() {
            int sx, sy;
            float x0, y0;
            boolean dragged;

            @Override
            public boolean onTouch(View v, MotionEvent e) {
                switch (e.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        sx = dockParams.x; sy = dockParams.y;
                        x0 = e.getRawX(); y0 = e.getRawY();
                        dragged = false;
                        orb.animate().scaleX(0.9f).scaleY(0.9f).setDuration(80).start();
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        if (PrefsHelper.isBubbleLocked(OverlayService.this)) return true;
                        int dx = Math.round(e.getRawX() - x0);
                        int dy = Math.round(e.getRawY() - y0);
                        if (Math.abs(dx) > slop || Math.abs(dy) > slop) dragged = true;
                        if (dragged) {
                            dockParams.x = sx + dx;
                            dockParams.y = sy + dy;
                            safeUpdate(dockRoot, dockParams);
                        }
                        return true;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        orb.animate().scaleX(1f).scaleY(1f).setDuration(110).start();
                        if (dragged) {
                            int w = getResources().getDisplayMetrics().widthPixels;
                            int max = Math.max(0, w / 2 - dp(38));
                            if (Math.abs(dockParams.x) > max * 0.72f) {
                                snappedRight = dockParams.x >= 0;
                                dockParams.x = snappedRight ? max : -max;
                                safeUpdate(dockRoot, dockParams);
                            } else {
                                snappedRight = dockParams.x >= 0;
                            }
                            PrefsHelper.setBubbleX(OverlayService.this, dockParams.x);
                            PrefsHelper.setBubbleY(OverlayService.this, dockParams.y);
                            rebuildOrder();
                        } else if (e.getActionMasked() == MotionEvent.ACTION_UP) {
                            onTap();
                        }
                        return true;
                }
                return false;
            }
        });

        wm.addView(dockRoot, dockParams);
    }

    private void rebuildOrder() {
        if (dockRoot.getChildCount() == 2 && snappedRight == lastRight) return;
        dockRoot.removeAllViews();

        LinearLayout.LayoutParams orbLp = new LinearLayout.LayoutParams(dp(56), dp(56));
        LinearLayout.LayoutParams drLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        if (snappedRight) {
            drLp.rightMargin = dp(8);
            drawer.setLayoutParams(drLp);
            orb.setLayoutParams(orbLp);
            dockRoot.addView(drawer);
            dockRoot.addView(orb);
        } else {
            drLp.leftMargin = dp(8);
            drawer.setLayoutParams(drLp);
            orb.setLayoutParams(orbLp);
            dockRoot.addView(orb);
            dockRoot.addView(drawer);
        }
        lastRight = snappedRight;
    }

    private Button chip(String text, int w, String fgHex) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextColor(Color.parseColor(fgHex));
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setMinimumWidth(0);
        b.setMinWidth(0);
        b.setMinimumHeight(dp(34));
        b.setPadding(0, 0, 0, 0);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(w, dp(34));
        lp.leftMargin = dp(4);
        b.setLayoutParams(lp);
        return b;
    }

    private Button actionChip(String text, int w, String fgHex, Runnable run) {
        Button b = chip(text, w, fgHex);
        GradientDrawable g = new GradientDrawable();
        g.setCornerRadius(dp(11));
        g.setColor(Color.parseColor("#111A2E"));
        g.setStroke(dp(1), Color.parseColor("#24344D"));
        b.setBackground(g);
        b.setOnClickListener(v -> run.run());
        return b;
    }

    private void onTap() {
        long now = SystemClock.uptimeMillis();
        if (now - lastTap < 300) {
            handler.removeCallbacksAndMessages(null);
            PrefsHelper.setQuickHidden(this, !PrefsHelper.isQuickHidden(this));
            expanded = false;
            lastTap = 0;
            applyState();
            return;
        }
        lastTap = now;
        handler.removeCallbacksAndMessages(null);
        handler.postDelayed(() -> {
            expanded = !expanded;
            lastTap = 0;
            applyState();
        }, 300);
    }

    private void applyState() {
        if (crosshairView != null && crossParams != null) {
            int box = dp(Math.max(220, PrefsHelper.getSizeDp(this) * 4 + 90));
            crossParams.width = box;
            crossParams.height = box;
            crossParams.x = dp(PrefsHelper.getOffsetX(this));
            crossParams.y = dp(PrefsHelper.getOffsetY(this));
            boolean show = PrefsHelper.isOverlayEnabled(this) && !PrefsHelper.isQuickHidden(this);
            crosshairView.setVisibility(show ? View.VISIBLE : View.GONE);
            crosshairView.invalidate();
            safeUpdate(crosshairView, crossParams);
        }

        if (dockRoot != null && dockParams != null) {
            dockRoot.setVisibility(PrefsHelper.isBubbleEnabled(this) ? View.VISIBLE : View.GONE);
            dockParams.x = PrefsHelper.getBubbleX(this);
            dockParams.y = PrefsHelper.getBubbleY(this);
            snappedRight = dockParams.x >= 0;
            rebuildOrder();

            int slot = PrefsHelper.getActivePreset(this);
            boolean hidden = PrefsHelper.isQuickHidden(this);
            boolean locked = PrefsHelper.isCrosshairLocked(this);

            int ringCol = hidden ? Color.parseColor("#FB7185")
                    : (locked ? Color.parseColor("#34D399") : Color.parseColor("#22D3EE"));
            GradientDrawable g = new GradientDrawable();
            g.setShape(GradientDrawable.OVAL);
            g.setColor(Color.parseColor("#F0060B16"));
            g.setStroke(dp(2.5f), ringCol);
            orbRing.setBackground(g);

            orbSlot.setText(String.valueOf((char) ('A' + slot)));
            orbState.setText(hidden ? "OFF" : (locked ? "LOCK" : "LIVE"));
            orbState.setTextColor(ringCol);
            drawer.setVisibility(expanded ? View.VISIBLE : View.GONE);

            for (int i = 0; i < 3; i++) {
                boolean active = i == slot;
                GradientDrawable sb = new GradientDrawable();
                sb.setCornerRadius(dp(11));
                sb.setColor(active ? Color.parseColor("#0369A1") : Color.parseColor("#111A2E"));
                sb.setStroke(dp(1), active ? Color.parseColor("#7DD3FC") : Color.parseColor("#24344D"));
                slotBtns[i].setBackground(sb);
            }

            GradientDrawable hb = new GradientDrawable();
            hb.setCornerRadius(dp(11));
            hb.setColor(hidden ? Color.parseColor("#9F1239") : Color.parseColor("#1F101A"));
            btnHide.setBackground(hb);

            GradientDrawable lb = new GradientDrawable();
            lb.setCornerRadius(dp(11));
            lb.setColor(locked ? Color.parseColor("#047857") : Color.parseColor("#0F241E"));
            btnLock.setBackground(lb);

            safeUpdate(dockRoot, dockParams);
        }
    }

    private void safeUpdate(View v, WindowManager.LayoutParams p) {
        try { if (v.isAttachedToWindow()) wm.updateViewLayout(v, p); } catch (Exception ignored) {}
    }

    private int dp(float v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    @Override
    public void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
        try {
            if (crosshairView != null && crosshairView.isAttachedToWindow()) wm.removeView(crosshairView);
            if (dockRoot != null && dockRoot.isAttachedToWindow()) wm.removeView(dockRoot);
        } catch (Exception ignored) {}
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }
}
