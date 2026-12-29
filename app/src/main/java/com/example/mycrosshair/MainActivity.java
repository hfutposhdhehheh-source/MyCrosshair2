package com.example.mycrosshair;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);

        Button btnStart = new Button(this);
        btnStart.setText("เปิดเป้ากลางจอ");
        btnStart.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                Intent intent = new Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName())
                );
                startActivity(intent);
            } else {
                startForegroundService(new Intent(this, OverlayService.class));
            }
        });

        Button btnStop = new Button(this);
        btnStop.setText("ปิดเป้า");
        btnStop.setOnClickListener(v ->
            stopService(new Intent(this, OverlayService.class))
        );

        layout.addView(btnStart);
        layout.addView(btnStop);
        setContentView(layout);
    }
}

