package com.example.mycrosshair;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private CrosshairView previewView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#070B14"));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(22), dp(16), dp(28));
        scroll.addView(root);

        // Header
        TextView title = new TextView(this);
        title.setText("CROSSHAIR STUDIO");
        title.setTextColor(Color.WHITE);
        title.setTextSize(22);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("เครื่องมือเป้ากลางจอ + ปุ่มลอยปรับแต่งด่วน");
        sub.setTextColor(Color.parseColor("#94A3B8"));
        sub.setTextSize(13);
        sub.setPadding(0, dp(2), 0, dp(14));
        root.addView(sub);

        // Preview Card
        LinearLayout previewCard = makeCard();
        previewView = new CrosshairView(this);
        LinearLayout.LayoutParams pvLp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(130)
        );
        previewView.setLayoutParams(pvLp);
        previewCard.addView(previewView);
        root.addView(previewCard);

        // Service & Bubble Controls
        LinearLayout ctrlCard = makeCard();
        Switch swOverlay = new Switch(this);
        swOverlay.setText("เปิดใช้งานเป้ากลางจอ");
        swOverlay.setTextColor(Color.WHITE);
        swOverlay.setChecked(PrefsHelper.isOverlayEnabled(this));
        swOverlay.setOnCheckedChangeListener((b, checked) -> {
            PrefsHelper.setOverlayEnabled(this, checked);
            ensureServiceRunning();
            notifyServiceRefresh();
        });
        ctrlCard.addView(swOverlay);

        Switch swBubble = new Switch(this);
        swBubble.setText("แสดงปุ่มลอยปรับแต่งด่วน (Floating Bubble)");
        swBubble.setTextColor(Color.WHITE);
        swBubble.setChecked(PrefsHelper.isBubbleEnabled(this));
        swBubble.setPadding(0, dp(10), 0, dp(10));
        swBubble.setOnCheckedChangeListener((b, checked) -> {
            PrefsHelper.setBubbleEnabled(this, checked);
            ensureServiceRunning();
            notifyServiceRefresh();
        });
        ctrlCard.addView(swBubble);

        LinearLayout actionRow = new LinearLayout(this);
        actionRow.setOrientation(LinearLayout.HORIZONTAL);
        Button btnStart = makePillBtn("เริ่มเซอร์วิส", "#00F5D4", "#070B14", () -> {
            if (!checkOverlayPermission()) return;
            PrefsHelper.setOverlayEnabled(this, true);
            swOverlay.setChecked(true);
            startForegroundService(new Intent(this, OverlayService.class));
            notifyServiceRefresh();
        });
        Button btnStop = makePillBtn("ปิดทั้งหมด", "#1E293B", "#F8FAFC", () -> {
            PrefsHelper.setOverlayEnabled(this, false);
            swOverlay.setChecked(false);
            sendBroadcast(new Intent(OverlayService.ACTION_STOP));
            stopService(new Intent(this, OverlayService.class));
        });
        actionRow.addView(btnStart);
        actionRow.addView(btnStop);
        ctrlCard.addView(actionRow);
        root.addView(ctrlCard);

        // Style Picker
        LinearLayout styleCard = makeCard();
        styleCard.addView(sectionLabel("ทรงเป้า"));
        LinearLayout styleRow = new LinearLayout(this);
        styleRow.setOrientation(LinearLayout.HORIZONTAL);
        styleRow.addView(makeStyleBtn("จุด", PrefsHelper.STYLE_DOT));
        styleRow.addView(makeStyleBtn("กากบาท", PrefsHelper.STYLE_CROSS));
        styleRow.addView(makeStyleBtn("วงแหวน", PrefsHelper.STYLE_RING));
        styleRow.addView(makeStyleBtn("ผสม", PrefsHelper.STYLE_DOT_RING));
        styleCard.addView(styleRow);

        // Color Presets
        styleCard.addView(sectionLabel("สีเป้า"));
        LinearLayout colorRow = new LinearLayout(this);
        colorRow.setOrientation(LinearLayout.HORIZONTAL);
        int[] colors = {
            Color.parseColor("#00F5D4"),
            Color.parseColor("#FF2A6D"),
            Color.parseColor("#38BDF8"),
            Color.parseColor("#FACC15"),
            Color.parseColor("#FFFFFF")
        };
        for (int col : colors) {
            View dot = new View(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(36), dp(36));
            lp.setMargins(dp(5), dp(6), dp(5), dp(2));
            dot.setLayoutParams(lp);
            GradientDrawable g = new GradientDrawable();
            g.setShape(GradientDrawable.OVAL);
            g.setColor(col);
            g.setStroke(dp(2), Color.parseColor("#0F172A"));
            dot.setBackground(g);
            dot.setOnClickListener(v -> {
                PrefsHelper.setColor(this, col);
                syncAll();
            });
            colorRow.addView(dot);
        }
        styleCard.addView(colorRow);
        root.addView(styleCard);

        // Sliders Card
        LinearLayout sliderCard = makeCard();
        addSeekRow(sliderCard, "ขนาดเป้า (dp)", 6, 80, PrefsHelper.getSizeDp(this), v -> {
            PrefsHelper.setSizeDp(this, v);
            syncAll();
        });
        addSeekRow(sliderCard, "ความหนาเส้น (dp)", 1, 8, PrefsHelper.getThicknessDp(this), v -> {
            PrefsHelper.setThicknessDp(this, v);
            syncAll();
        });
        addSeekRow(sliderCard, "ความโปร่งใส", 30, 255, PrefsHelper.getAlpha(this), v -> {
            PrefsHelper.setAlpha(this, v);
            syncAll();
        });
        addSeekRow(sliderCard, "เลื่อนแกน X", -120, 120, PrefsHelper.getOffsetX(this), v -> {
            PrefsHelper.setOffsetX(this, v);
            syncAll();
        });
        addSeekRow(sliderCard, "เลื่อนแกน Y", -120, 120, PrefsHelper.getOffsetY(this), v -> {
            PrefsHelper.setOffsetY(this, v);
            syncAll();
        });

        Button btnReset = makePillBtn("รีเซ็ตพิกัดกลับกึ่งกลาง (0, 0)", "#334155", "#FFFFFF", () -> {
            PrefsHelper.setOffsetX(this, 0);
            PrefsHelper.setOffsetY(this, 0);
            recreate();
        });
        sliderCard.addView(btnReset);
        root.addView(sliderCard);

        setContentView(scroll);
    }

    private LinearLayout makeCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14), dp(14), dp(14), dp(14));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        );
        lp.setMargins(0, 0, 0, dp(12));
        card.setLayoutParams(lp);

        GradientDrawable g = new GradientDrawable();
        g.setCornerRadius(dp(18));
        g.setColor(Color.parseColor("#111827"));
        g.setStroke(dp(1), Color.parseColor("#1E293B"));
        card.setBackground(g);
        return card;
    }

    private TextView sectionLabel(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(Color.parseColor("#CBD5E1"));
        tv.setTextSize(13);
        tv.setPadding(0, dp(4), 0, dp(4));
        return tv;
    }

    private Button makeStyleBtn(String label, int style) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(12);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(42), 1f);
        lp.setMargins(dp(3), dp(4), dp(3), dp(4));
        b.setLayoutParams(lp);
        b.setOnClickListener(v -> {
            PrefsHelper.setStyle(this, style);
            syncAll();
        });
        return b;
    }

    private Button makePillBtn(String label, String bgHex, String textHex, Runnable action) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(Color.parseColor(textHex));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(46), 1f);
        lp.setMargins(dp(4), dp(8), dp(4), dp(2));
        b.setLayoutParams(lp);

        GradientDrawable g = new GradientDrawable();
        g.setCornerRadius(dp(12));
        g.setColor(Color.parseColor(bgHex));
        b.setBackground(g);
        b.setOnClickListener(v -> action.run());
        return b;
    }

    private void addSeekRow(LinearLayout parent, String label, int min, int max, int current, IntConsumer onChange) {
        TextView tv = new TextView(this);
        tv.setText(label + ": " + current);
        tv.setTextColor(Color.parseColor("#CBD5E1"));
        tv.setTextSize(12);
        tv.setPadding(0, dp(6), 0, 0);
        parent.addView(tv);

        SeekBar sb = new SeekBar(this);
        sb.setMax(max - min);
        sb.setProgress(Math.max(0, Math.min(max - min, current - min)));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int p, boolean fromUser) {
                int val = min + p;
                tv.setText(label + ": " + val);
                onChange.accept(val);
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        parent.addView(sb);
    }

    private boolean checkOverlayPermission() {
        if (!Settings.canDrawOverlays(this)) {
            Intent intent = new Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName())
            );
            startActivity(intent);
            return false;
        }
        return true;
    }

    private void ensureServiceRunning() {
        if (!Settings.canDrawOverlays(this)) return;
        if (PrefsHelper.isOverlayEnabled(this) || PrefsHelper.isBubbleEnabled(this)) {
            startForegroundService(new Intent(this, OverlayService.class));
        }
    }

    private void notifyServiceRefresh() {
        Intent i = new Intent(OverlayService.ACTION_REFRESH);
        i.setPackage(getPackageName());
        sendBroadcast(i);
    }

    private void syncAll() {
        previewView.refreshFromPrefs();
        notifyServiceRefresh();
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    private interface IntConsumer {
        void accept(int value);
    }
}
