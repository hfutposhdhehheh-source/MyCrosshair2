package com.example.mycrosshair;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.IBinder;
import android.provider.Settings;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

public class OverlayService extends Service {
    public static final String ACTION_REFRESH = "com.example.mycrosshair.REFRESH";
    public static final String ACTION_STOP = "com.example.mycrosshair.STOP";

    private WindowManager wm;
    private CrosshairView crosshairView;
    private WindowManager.LayoutParams crosshairParams;

    private TextView bubbleView;
    private WindowManager.LayoutParams bubbleParams;

    private LinearLayout panelView;
    private WindowManager.LayoutParams panelParams;

    private final BroadcastReceiver receiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent == null) return;
            if (ACTION_STOP.equals(intent.getAction())) {
                stopSelf();
            } else if (ACTION_REFRESH.equals(intent.getAction())) {
                applyAllStates();
            }
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        startForegroundNotif();

        IntentFilter filter = new IntentFilter();
        filter.addAction(ACTION_REFRESH);
        filter.addAction(ACTION_STOP);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(receiver, filter, RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(receiver, filter);
        }

        setupCrosshair();
        setupBubble();
        applyAllStates();
    }

    private void setupCrosshair() {
        crosshairView = new CrosshairView(this);
        int boxPx = dp(160);
        crosshairParams = new WindowManager.LayoutParams(
            boxPx,
            boxPx,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        );
        crosshairParams.gravity = Gravity.CENTER;
        wm.addView(crosshairView, crosshairParams);
    }

    private void setupBubble() {
        bubbleView = new TextView(this);
        bubbleView.setText("⌖");
        bubbleView.setTextColor(Color.parseColor("#00F5D4"));
        bubbleView.setTextSize(20);
        bubbleView.setGravity(Gravity.CENTER);

        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(Color.parseColor("#CC0F172A"));
        bg.setStroke(dp(2), Color.parseColor("#38BDF8"));
        bubbleView.setBackground(bg);

        bubbleParams = new WindowManager.LayoutParams(
            dp(52),
            dp(52),
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        );
        bubbleParams.gravity = Gravity.TOP | Gravity.START;
        bubbleParams.x = PrefsHelper.getBubbleX(this);
        bubbleParams.y = PrefsHelper.getBubbleY(this);

        bubbleView.setOnTouchListener(new View.OnTouchListener() {
            private int startX, startY;
            private float downX, downY;
            private boolean moved;

            @Override
            public boolean onTouch(View v, MotionEvent e) {
                switch (e.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        startX = bubbleParams.x;
                        startY = bubbleParams.y;
                        downX = e.getRawX();
                        downY = e.getRawY();
                        moved = false;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        int dx = (int) (e.getRawX() - downX);
                        int dy = (int) (e.getRawY() - downY);
                        if (Math.abs(dx) > dp(6) || Math.abs(dy) > dp(6)) moved = true;
                        bubbleParams.x = Math.max(0, startX + dx);
                        bubbleParams.y = Math.max(0, startY + dy);
                        wm.updateViewLayout(bubbleView, bubbleParams);
                        return true;
                    case MotionEvent.ACTION_UP:
                        PrefsHelper.setBubbleX(OverlayService.this, bubbleParams.x);
                        PrefsHelper.setBubbleY(OverlayService.this, bubbleParams.y);
                        if (!moved) toggleQuickPanel();
                        return true;
                }
                return false;
            }
        });

        wm.addView(bubbleView, bubbleParams);
    }

    private void toggleQuickPanel() {
        if (panelView != null) {
            wm.removeView(panelView);
            panelView = null;
            return;
        }

        panelView = new LinearLayout(this);
        panelView.setOrientation(LinearLayout.VERTICAL);
        panelView.setPadding(dp(14), dp(14), dp(14), dp(14));

        GradientDrawable card = new GradientDrawable();
        card.setCornerRadius(dp(18));
        card.setColor(Color.parseColor("#F20B1220"));
        card.setStroke(dp(1), Color.parseColor("#334155"));
        panelView.setBackground(card);

        TextView title = new TextView(this);
        title.setText("QUICK TUNE • เป้ากลางจอ");
        title.setTextColor(Color.WHITE);
        title.setTextSize(13);
        panelView.addView(title);

        // Toggle เป้า
        Button btnToggle = new Button(this);
        btnToggle.setText(PrefsHelper.isOverlayEnabled(this) ? "ซ่อนเป้า" : "แสดงเป้า");
        btnToggle.setOnClickListener(v -> {
            boolean next = !PrefsHelper.isOverlayEnabled(this);
            PrefsHelper.setOverlayEnabled(this, next);
            btnToggle.setText(next ? "ซ่อนเป้า" : "แสดงเป้า");
            applyAllStates();
        });
        panelView.addView(btnToggle);

        // สไลเดอร์ขนาด
        TextView tvSize = new TextView(this);
        tvSize.setTextColor(Color.parseColor("#94A3B8"));
        tvSize.setTextSize(12);
        panelView.addView(tvSize);

        SeekBar sbSize = new SeekBar(this);
        sbSize.setMax(74);
        sbSize.setProgress(PrefsHelper.getSizeDp(this) - 6);
        tvSize.setText("ขนาด: " + PrefsHelper.getSizeDp(this) + " dp");
        sbSize.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int p, boolean fromUser) {
                int v = p + 6;
                PrefsHelper.setSizeDp(OverlayService.this, v);
                tvSize.setText("ขนาด: " + v + " dp");
                crosshairView.refreshFromPrefs();
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        panelView.addView(sbSize);

        // ปุ่มขยับ X / Y แบบไว
        LinearLayout moveRow = new LinearLayout(this);
        moveRow.setOrientation(LinearLayout.HORIZONTAL);
        moveRow.addView(makeTinyBtn("←", () -> moveOffset(-3, 0)));
        moveRow.addView(makeTinyBtn("→", () -> moveOffset(3, 0)));
        moveRow.addView(makeTinyBtn("↑", () -> moveOffset(0, -3)));
        moveRow.addView(makeTinyBtn("↓", () -> moveOffset(0, 3)));
        moveRow.addView(makeTinyBtn("0,0", () -> {
            PrefsHelper.setOffsetX(this, 0);
            PrefsHelper.setOffsetY(this, 0);
            applyAllStates();
        }));
        panelView.addView(moveRow);

        // สลับทรงเป้าไว
        LinearLayout styleRow = new LinearLayout(this);
        styleRow.setOrientation(LinearLayout.HORIZONTAL);
        styleRow.addView(makeTinyBtn("จุด", () -> setStyleNow(PrefsHelper.STYLE_DOT)));
        styleRow.addView(makeTinyBtn("กากบาท", () -> setStyleNow(PrefsHelper.STYLE_CROSS)));
        styleRow.addView(makeTinyBtn("วงแหวน", () -> setStyleNow(PrefsHelper.STYLE_RING)));
        styleRow.addView(makeTinyBtn("ผสม", () -> setStyleNow(PrefsHelper.STYLE_DOT_RING)));
        panelView.addView(styleRow);

        // ปิดแผง / เปิดแอปเต็ม
        LinearLayout bottomRow = new LinearLayout(this);
        bottomRow.setOrientation(LinearLayout.HORIZONTAL);
        bottomRow.addView(makeTinyBtn("แอปหลัก", () -> {
            Intent i = new Intent(this, MainActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
            toggleQuickPanel();
        }));
        bottomRow.addView(makeTinyBtn("ปิดแผง", this::toggleQuickPanel));
        panelView.addView(bottomRow);

        panelParams = new WindowManager.LayoutParams(
            dp(290),
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        );
        panelParams.gravity = Gravity.CENTER;
        wm.addView(panelView, panelParams);
    }

    private Button makeTinyBtn(String label, Runnable action) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(11);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(42), 1f);
        lp.setMargins(dp(2), dp(4), dp(2), dp(2));
        b.setLayoutParams(lp);
        b.setOnClickListener(v -> action.run());
        return b;
    }

    private void setStyleNow(int s) {
        PrefsHelper.setStyle(this, s);
        crosshairView.refreshFromPrefs();
    }

    private void moveOffset(int dx, int dy) {
        PrefsHelper.setOffsetX(this, PrefsHelper.getOffsetX(this) + dx);
        PrefsHelper.setOffsetY(this, PrefsHelper.getOffsetY(this) + dy);
        applyAllStates();
    }

    private void applyAllStates() {
        if (!Settings.canDrawOverlays(this)) return;
        crosshairView.refreshFromPrefs();
        crosshairParams.x = PrefsHelper.getOffsetX(this);
        crosshairParams.y = PrefsHelper.getOffsetY(this);
        crosshairView.setVisibility(PrefsHelper.isOverlayEnabled(this) ? View.VISIBLE : View.GONE);
        wm.updateViewLayout(crosshairView, crosshairParams);

        bubbleView.setVisibility(PrefsHelper.isBubbleEnabled(this) ? View.VISIBLE : View.GONE);
    }

    private void startForegroundNotif() {
        String channelId = "crosshair_channel";
        NotificationChannel channel = new NotificationChannel(
            channelId, "Crosshair Service", NotificationManager.IMPORTANCE_LOW
        );
        NotificationManager manager = getSystemService(NotificationManager.class);
        if (manager != null) manager.createNotificationChannel(channel);

        Notification notif = new Notification.Builder(this, channelId)
            .setContentTitle("เป้ากลางจอ • โหมดพรีเมียม")
            .setContentText("แตะปุ่มลอยเพื่อจูนเป้าได้ทันที")
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .build();
        startForeground(1, notif);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        try { unregisterReceiver(receiver); } catch (Exception ignored) {}
        if (panelView != null) { wm.removeView(panelView); panelView = null; }
        if (bubbleView != null) { wm.removeView(bubbleView); bubbleView = null; }
        if (crosshairView != null) { wm.removeView(crosshairView); crosshairView = null; }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }
}
