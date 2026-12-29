package com.example.mycrosshair;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.IBinder;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;

public class OverlayService extends Service {
    private WindowManager windowManager;
    private View crosshairView;

    @Override
    public void onCreate() {
        super.onCreate();
        startForegroundNotif();

        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        crosshairView = new View(this);

        GradientDrawable dot = new GradientDrawable();
        dot.setShape(GradientDrawable.OVAL);
        dot.setColor(Color.RED);
        crosshairView.setBackground(dot);

        int sizePx = (int) (8 * getResources().getDisplayMetrics().density);
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
            sizePx,
            sizePx,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        );
        params.gravity = Gravity.CENTER;

        windowManager.addView(crosshairView, params);
    }

    private void startForegroundNotif() {
        String channelId = "crosshair_channel";
        NotificationChannel channel = new NotificationChannel(
            channelId, "Crosshair Service", NotificationManager.IMPORTANCE_LOW
        );
        NotificationManager manager = getSystemService(NotificationManager.class);
        if (manager != null) manager.createNotificationChannel(channel);

        Notification notif = new Notification.Builder(this, channelId)
            .setContentTitle("เป้ากลางจอกำลังทำงาน")
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .build();
        startForeground(1, notif);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (crosshairView != null && windowManager != null) {
            windowManager.removeView(crosshairView);
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}

