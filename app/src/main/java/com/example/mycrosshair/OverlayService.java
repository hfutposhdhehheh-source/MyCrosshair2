package com.example.mycrosshair;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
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
    private static final String CHANNEL_ID = "crosshair_v25_dock_channel";

    private WindowManager wm;
    private CrosshairView crosshairView;

    private LinearLayout dockRoot;
    private FrameLayout orbWrap;
    private View orbHalo;
    private TextView orbCore;
    private TextView orbSubTag;

    private LinearLayout dockPill;
    private TextView tvHudMeta;
    private Button[] slotBtns = new Button[3];
    private Button btnHide, btnLock;

    private WindowManager.LayoutParams crosshairParams;
    private WindowManager.LayoutParams dockParams;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private long lastTapTime = 0;
    private boolean expanded = false;
    private boolean snappedRight = false;
    private boolean lastOrderRight = false;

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
                    "CROSSHAIR STUDIO Dock",
                    NotificationManager.IMPORTANCE_LOW
            );
            if (nm != null) nm.createNotificationChannel(ch);

            Notification notif = new Notification.Builder(this, CHANNEL_ID)
                    .setContentTitle("CROSSHAIR STUDIO · v2.5")
                    .setContentText("Floating HUD Dock Active")
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .build();
            startForeground(2502, notif);
        }
    }

    private WindowManager.LayoutParams baseParams(int width, int height, int flags) {
        int type = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;

        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                width, height, type, flags, PixelFormat.TRANSLUCENT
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
        int sizePx = dp(220);
        int flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS;

        crosshairParams = baseParams(sizePx, sizePx, flags);
        wm.addView(crosshairView, crosshairParams);
    }

    private void createDockOverlay() {
        dockRoot = new LinearLayout(this);
        dockRoot.setOrientation(LinearLayout.HORIZONTAL);
        dockRoot.setGravity(Gravity.CENTER_VERTICAL);

        // Orb Wrap (Halo + Core + Micro Tag)
        orbWrap = new FrameLayout(this);
        orbWrap.setLayoutParams(new LinearLayout.LayoutParams(dp(68), dp(68)));

        orbHalo = new View(this);
        orbHalo.setLayoutParams(new FrameLayout.LayoutParams(dp(68), dp(68)));
        orbWrap.addView(orbHalo);

        orbCore = new TextView(this);
        orbCore.setText("A");
        orbCore.setTextColor(Color.WHITE);
        orbCore.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        orbCore.setTypeface(Typeface.DEFAULT_BOLD);
        orbCore.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams cLp = new FrameLayout.LayoutParams(dp(52), dp(52));
        cLp.gravity = Gravity.CENTER;
        orbCore.setLayoutParams(cLp);
        orbWrap.addView(orbCore);

        orbSubTag = new TextView(this);
        orbSubTag.setText("HUD");
        orbSubTag.setTextColor(Color.parseColor("#050811"));
        orbSubTag.setTextSize(TypedValue.COMPLEX_UNIT_SP, 8);
        orbSubTag.setTypeface(Typeface.DEFAULT_BOLD);
        orbSubTag.setPadding(dp(5), dp(1), dp(5), dp(1));
        GradientDrawable tagBg = new GradientDrawable();
        tagBg.setCornerRadius(dp(99));
        tagBg.setColor(Color.parseColor("#22D3EE"));
        orbSubTag.setBackground(tagBg);
        FrameLayout.LayoutParams tLp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT);
        tLp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        tLp.bottomMargin = dp(2);
        orbSubTag.setLayoutParams(tLp);
        orbWrap.addView(orbSubTag);

        // Expandable Glass Pill Dock
        dockPill = new LinearLayout(this);
        dockPill.setOrientation(LinearLayout.HORIZONTAL);
        dockPill.setGravity(Gravity.CENTER_VERTICAL);
        dockPill.setPadding(dp(9), dp(7), dp(9), dp(7));
        dockPill.setVisibility(View.GONE);
        dockPill.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, dp(60)));

        GradientDrawable pillBg = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{Color.parseColor("#F2070E1C"), Color.parseColor("#F217102E"), Color.parseColor("#F20B1D33")}
        );
        pillBg.setCornerRadius(dp(30));
        pillBg.setStroke(dp(2), Color.parseColor("#38BDF8"));
        dockPill.setBackground(pillBg);

        // Meta Badge
        LinearLayout metaBox = new LinearLayout(this);
        metaBox.setOrientation(LinearLayout.VERTICAL);
        metaBox.setGravity(Gravity.CENTER);
        metaBox.setPadding(dp(5), 0, dp(6), 0);
        TextView lbl = new TextView(this);
        lbl.setText("STUDIO");
        lbl.setTextColor(Color.parseColor("#67E8F9"));
        lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 8);
        lbl.setTypeface(Typeface.DEFAULT_BOLD);
        tvHudMeta = new TextView(this);
        tvHudMeta.setText("P-A");
        tvHudMeta.setTextColor(Color.WHITE);
        tvHudMeta.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tvHudMeta.setTypeface(Typeface.DEFAULT_BOLD);
        metaBox.addView(lbl);
        metaBox.addView(tvHudMeta);
        dockPill.addView(metaBox);

        // A / B / C Chips
        String[] slots = {"A", "B", "C"};
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            Button sb = makeChip(slots[i], "#111C33", "#E2E8F0", dp(32));
            sb.setOnClickListener(v -> {
                PrefsHelper.setActivePreset(this, idx);
                applyState();
            });
            slotBtns[i] = sb;
            dockPill.addView(sb);
        }

        btnHide = makeChip("HIDE", "#2B101B", "#FDA4AF", dp(44));
        btnHide.setOnClickListener(v -> {
            PrefsHelper.setQuickHidden(this, !PrefsHelper.isQuickHidden(this));
            applyState();
        });
        dockPill.addView(btnHide);

        btnLock = makeChip("LOCK", "#0E2922", "#6EE7B7", dp(44));
        btnLock.setOnClickListener(v -> {
            PrefsHelper.setCrosshairLocked(this, !PrefsHelper.isCrosshairLocked(this));
            applyState();
        });
        dockPill.addView(btnLock);

        dockPill.addView(makeChip("X-", "#10203D", "#7DD3FC", dp(30), () -> {
            PrefsHelper.setOffsetX(this, PrefsHelper.getOffsetX(this) - 2);
            applyState();
        }));
        dockPill.addView(makeChip("X+", "#10203D", "#7DD3FC", dp(30), () -> {
            PrefsHelper.setOffsetX(this, PrefsHelper.getOffsetX(this) + 2);
            applyState();
        }));
        dockPill.addView(makeChip("Y-", "#10203D", "#7DD3FC", dp(30), () -> {
            PrefsHelper.setOffsetY(this, PrefsHelper.getOffsetY(this) - 2);
            applyState();
        }));
        dockPill.addView(makeChip("Y+", "#10203D", "#7DD3FC", dp(30), () -> {
            PrefsHelper.setOffsetY(this, PrefsHelper.getOffsetY(this) + 2);
            applyState();
        }));

        dockPill.addView(makeChip("APP", "#341059", "#F3E8FF", dp(42), () -> {
            Intent open = new Intent(this, MainActivity.class);
            open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(open);
            expanded = false;
            applyState();
        }));

        dockRoot.addView(orbWrap);
        dockRoot.addView(dockPill);

        int flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN;
        dockParams = baseParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                flags
        );
        dockParams.x = PrefsHelper.getBubbleX(this);
        dockParams.y = PrefsHelper.getBubbleY(this);
        snappedRight = dockParams.x >= 0;

        final int touchSlop = ViewConfiguration.get(this).getScaledTouchSlop();
        orbWrap.setOnTouchListener(new View.OnTouchListener() {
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
                        orbWrap.animate().scaleX(0.90f).scaleY(0.90f).setDuration(90).start();
                        return true;

                    case MotionEvent.ACTION_MOVE:
                        if (PrefsHelper.isBubbleLocked(OverlayService.this)) return true;
                        int dx = Math.round(event.getRawX() - downX);
                        int dy = Math.round(event.getRawY() - downY);
                        if (Math.abs(dx) > touchSlop || Math.abs(dy) > touchSlop) moved = true;
                        if (moved) {
                            dockParams.x = initialX + dx;
                            dockParams.y = initialY + dy;
                            safeUpdate(dockRoot, dockParams);
                        }
                        return true;

                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        orbWrap.animate().scaleX(1f).scaleY(1f).setDuration(110).start();
                        if (moved) {
                            int screenW = getResources().getDisplayMetrics().widthPixels;
                            int maxSnap = Math.max(0, screenW / 2 - dp(46));
                            if (Math.abs(dockParams.x) > maxSnap * 0.70f) {
                                snappedRight = dockParams.x >= 0;
                                dockParams.x = snappedRight ? maxSnap : -maxSnap;
                                safeUpdate(dockRoot, dockParams);
                            } else {
                                snappedRight = dockParams.x >= 0;
                            }
                            PrefsHelper.setBubbleX(OverlayService.this, dockParams.x);
                            PrefsHelper.setBubbleY(OverlayService.this, dockParams.y);
                            rebuildDockOrderIfNeeded();
                        } else if (event.getActionMasked() == MotionEvent.ACTION_UP) {
                            handleOrbTap();
                        }
                        return true;
                }
                return false;
            }
        });

        wm.addView(dockRoot, dockParams);
    }

    private void rebuildDockOrderIfNeeded() {
        boolean wantRight = snappedRight;
        if (dockRoot.getChildCount() == 2 && wantRight == lastOrderRight) return;

        dockRoot.removeAllViews();
        LinearLayout.LayoutParams orbLp = new LinearLayout.LayoutParams(dp(68), dp(68));
        LinearLayout.LayoutParams pillLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, dp(60));

        if (wantRight) {
            pillLp.rightMargin = dp(8);
            pillLp.leftMargin = 0;
            dockPill.setLayoutParams(pillLp);
            orbWrap.setLayoutParams(orbLp);
            dockRoot.addView(dockPill);
            dockRoot.addView(orbWrap);
        } else {
            pillLp.leftMargin = dp(8);
            pillLp.rightMargin = 0;
            dockPill.setLayoutParams(pillLp);
            orbWrap.setLayoutParams(orbLp);
            dockRoot.addView(orbWrap);
            dockRoot.addView(dockPill);
        }
        lastOrderRight = wantRight;
    }

    private Button makeChip(String text, String bgHex, String textHex, int widthPx) {
        return makeChip(text, bgHex, textHex, widthPx, null);
    }

    private Button makeChip(String text, String bgHex, String textHex, int widthPx, Runnable action) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextColor(Color.parseColor(textHex));
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setMinimumWidth(0);
        b.setMinWidth(0);
        b.setMinimumHeight(dp(42));
        b.setPadding(dp(2), 0, dp(2), 0);

        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(14));
        bg.setColor(Color.parseColor(bgHex));
        bg.setStroke(dp(1), Color.parseColor("#2A3B59"));
        b.setBackground(bg);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(widthPx, dp(42));
        lp.leftMargin = dp(3);
        b.setLayoutParams(lp);
        if (action != null) b.setOnClickListener(v -> action.run());
        return b;
    }

    private void styleOrb(boolean hidden, boolean locked) {
        int accent = hidden ? Color.parseColor("#FB7185")
                : (locked ? Color.parseColor("#34D399") : Color.parseColor("#22D3EE"));

        GradientDrawable halo = new GradientDrawable();
        halo.setShape(GradientDrawable.OVAL);
        halo.setColor(hidden ? Color.parseColor("#28FB7185") : Color.parseColor("#2422D3EE"));
        halo.setStroke(dp(2), accent);
        orbHalo.setBackground(halo);

        GradientDrawable coreBg = new GradientDrawable();
        coreBg.setShape(GradientDrawable.OVAL);
        coreBg.setColor(hidden ? Color.parseColor("#F0360C18") : Color.parseColor("#F2091121"));
        coreBg.setStroke(dp(2), Color.WHITE);
        orbCore.setBackground(coreBg);

        GradientDrawable tagBg = new GradientDrawable();
        tagBg.setCornerRadius(dp(99));
        tagBg.setColor(accent);
        orbSubTag.setBackground(tagBg);
        orbSubTag.setText(hidden ? "OFF" : (locked ? "LOCK" : "LIVE"));
    }

    private void handleOrbTap() {
        long now = SystemClock.uptimeMillis();
        if (now - lastTapTime < 300) {
            handler.removeCallbacksAndMessages(null);
            PrefsHelper.setQuickHidden(this, !PrefsHelper.isQuickHidden(this));
            expanded = false;
            lastTapTime = 0;
            applyState();
            return;
        }
        lastTapTime = now;
        handler.removeCallbacksAndMessages(null);
        handler.postDelayed(() -> {
            expanded = !expanded;
            lastTapTime = 0;
            applyState();
        }, 300);
    }

    private void applyState() {
        if (crosshairView != null && crosshairParams != null) {
            int boxSize = dp(Math.max(220, PrefsHelper.getSizeDp(this) * 4 + 90));
            crosshairParams.width = boxSize;
            crosshairParams.height = boxSize;
            crosshairParams.x = dp(PrefsHelper.getOffsetX(this));
            crosshairParams.y = dp(PrefsHelper.getOffsetY(this));
            boolean showCross = PrefsHelper.isOverlayEnabled(this) && !PrefsHelper.isQuickHidden(this);
            crosshairView.setVisibility(showCross ? View.VISIBLE : View.GONE);
            crosshairView.invalidate();
            safeUpdate(crosshairView, crosshairParams);
        }

        if (dockRoot != null && dockParams != null) {
            boolean showBubble = PrefsHelper.isBubbleEnabled(this);
            dockRoot.setVisibility(showBubble ? View.VISIBLE : View.GONE);

            dockParams.x = PrefsHelper.getBubbleX(this);
            dockParams.y = PrefsHelper.getBubbleY(this);
            snappedRight = dockParams.x >= 0;
            rebuildDockOrderIfNeeded();

            int preset = PrefsHelper.getActivePreset(this);
            char slotChar = (char) ('A' + preset);
            boolean hidden = PrefsHelper.isQuickHidden(this);
            boolean locked = PrefsHelper.isCrosshairLocked(this);

            styleOrb(hidden, locked);
            orbCore.setText(String.valueOf(slotChar));
            tvHudMeta.setText("P-" + slotChar);
            dockPill.setVisibility(expanded ? View.VISIBLE : View.GONE);

            for (int i = 0; i < 3; i++) {
                GradientDrawable bg = new GradientDrawable();
                bg.setCornerRadius(dp(14));
                if (i == preset) {
                    bg.setColor(Color.parseColor("#0284C7"));
                    bg.setStroke(dp(2), Color.parseColor("#7DD3FC"));
                } else {
                    bg.setColor(Color.parseColor("#111C33"));
                    bg.setStroke(dp(1), Color.parseColor("#2A3B59"));
                }
                slotBtns[i].setBackground(bg);
            }

            Drawable hideBg = btnHide.getBackground();
            if (hideBg instanceof GradientDrawable) {
                ((GradientDrawable) hideBg).setColor(hidden ? Color.parseColor("#9F1239") : Color.parseColor("#2B101B"));
            }
            Drawable lockBg = btnLock.getBackground();
            if (lockBg instanceof GradientDrawable) {
                ((GradientDrawable) lockBg).setColor(locked ? Color.parseColor("#047857") : Color.parseColor("#0E2922"));
            }

            safeUpdate(dockRoot, dockParams);
        }
    }

    private void safeUpdate(View view, WindowManager.LayoutParams params) {
        try {
            if (view.isAttachedToWindow()) wm.updateViewLayout(view, params);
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
            if (dockRoot != null && dockRoot.isAttachedToWindow()) wm.removeView(dockRoot);
        } catch (Exception ignored) {
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
