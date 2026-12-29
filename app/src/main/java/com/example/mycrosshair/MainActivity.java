package com.example.mycrosshair;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

public class MainActivity extends Activity {
    private static final int REQ_OVERLAY = 1001;

    private LinearLayout root;
    private TextView tvStatus;
    private Button[] presetBtns = new Button[3];
    private Switch swOverlay, swBubble, swQuickHide, swLockCross, swLockBubble;

    private interface IntConsumer {
        void accept(int value);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildUi();
        refreshUi();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshUi();
    }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#0B0F17"));

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(18), dp(16), dp(28));
        scroll.addView(root);
        setContentView(scroll);

        // Header
        TextView title = new TextView(this);
        title.setText("MyCrosshair 2.0");
        title.setTextColor(Color.WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24);
        title.setTypeface(title.getTypeface(), android.graphics.Typeface.BOLD);
        root.addView(title);

        tvStatus = new TextView(this);
        tvStatus.setTextColor(Color.parseColor("#94A3B8"));
        tvStatus.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tvStatus.setPadding(0, dp(4), 0, dp(14));
        root.addView(tvStatus);

        // Card 1: สิทธิ์ & เปิดใช้งาน
        LinearLayout cardPower = makeCard();
        Button btnPerm = makeActionBtn("เปิดสิทธิ์แสดงทับแอปอื่น (Overlay)", "#1E293B", "#38BDF8");
        btnPerm.setOnClickListener(v -> openOverlaySettings());
        cardPower.addView(btnPerm);

        swOverlay = makeSwitch("เปิดเป้าเล็งบนหน้าจอ");
        swOverlay.setOnCheckedChangeListener((b, checked) -> {
            if (checked && !ensurePermission()) {
                b.setChecked(false);
                return;
            }
            PrefsHelper.setOverlayEnabled(this, checked);
            syncService();
        });
        cardPower.addView(swOverlay);

        swBubble = makeSwitch("แสดงปุ่มลอย (แตะสลับ A/B/C · ดับเบิลแท็บซ่อน)");
        swBubble.setOnCheckedChangeListener((b, checked) -> {
            PrefsHelper.setBubbleEnabled(this, checked);
            syncService();
        });
        cardPower.addView(swBubble);

        swQuickHide = makeSwitch("ซ่อนเป้าชั่วคราว (Quick Hide)");
        swQuickHide.setOnCheckedChangeListener((b, checked) -> {
            PrefsHelper.setQuickHidden(this, checked);
            syncService();
        });
        cardPower.addView(swQuickHide);

        swLockCross = makeSwitch("ล็อกตำแหน่งเป้าเล็ง");
        swLockCross.setOnCheckedChangeListener((b, checked) -> {
            PrefsHelper.setCrosshairLocked(this, checked);
            syncService();
        });
        cardPower.addView(swLockCross);

        swLockBubble = makeSwitch("ล็อกตำแหน่งปุ่มลอย");
        swLockBubble.setOnCheckedChangeListener((b, checked) -> {
            PrefsHelper.setBubbleLocked(this, checked);
            syncService();
        });
        cardPower.addView(swLockBubble);
        root.addView(cardPower);

        // Card 2: พรีเซ็ต A / B / C
        LinearLayout cardPreset = makeCard();
        cardPreset.addView(makeLabel("พรีเซ็ตเป้าเล็ง"));
        LinearLayout presetRow = new LinearLayout(this);
        presetRow.setOrientation(LinearLayout.HORIZONTAL);
        String[] labels = {"Preset A", "Preset B", "Preset C"};
        for (int i = 0; i < 3; i++) {
            final int slot = i;
            Button btn = makeActionBtn(labels[i], "#1E293B", "#E2E8F0");
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(44), 1f);
            if (i > 0) lp.leftMargin = dp(8);
            btn.setLayoutParams(lp);
            btn.setOnClickListener(v -> {
                PrefsHelper.setActivePreset(this, slot);
                refreshUi();
                syncService();
            });
            presetBtns[i] = btn;
            presetRow.addView(btn);
        }
        cardPreset.addView(presetRow);
        root.addView(cardPreset);

        // Card 3: ทรงและสี
        LinearLayout cardStyle = makeCard();
        cardStyle.addView(makeLabel("ทรงเป้าเล็ง"));
        LinearLayout styleRow = new LinearLayout(this);
        styleRow.setOrientation(LinearLayout.HORIZONTAL);
        addStyleBtn(styleRow, "จุด", PrefsHelper.STYLE_DOT);
        addStyleBtn(styleRow, "กากบาท", PrefsHelper.STYLE_CROSS);
        addStyleBtn(styleRow, "วงแหวน", PrefsHelper.STYLE_RING);
        addStyleBtn(styleRow, "ผสม", PrefsHelper.STYLE_DOT_RING);
        cardStyle.addView(styleRow);

        cardStyle.addView(makeLabel("สีเป้าเล็ง"));
        LinearLayout colorRow = new LinearLayout(this);
        colorRow.setOrientation(LinearLayout.HORIZONTAL);
        int[] colors = {Color.GREEN, Color.RED, Color.CYAN, Color.YELLOW, Color.WHITE, Color.MAGENTA};
        for (int i = 0; i < colors.length; i++) {
            final int col = colors[i];
            Button swatch = new Button(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(38), 1f);
            if (i > 0) lp.leftMargin = dp(6);
            swatch.setLayoutParams(lp);
            swatch.setBackgroundColor(col);
            swatch.setOnClickListener(v -> {
                PrefsHelper.setColor(this, col);
                syncService();
            });
            colorRow.addView(swatch);
        }
        cardStyle.addView(colorRow);
        root.addView(cardStyle);

        // Card 4: สไลเดอร์ปรับละเอียด
        LinearLayout cardSliders = makeCard();
        cardSliders.addView(makeLabel("ปรับสัดส่วนและตำแหน่ง"));
        addSlider(cardSliders, "ขนาดรวม (dp)", 8, 80, PrefsHelper.getSizeDp(this), v -> PrefsHelper.setSizeDp(this, v));
        addSlider(cardSliders, "ความหนาเส้น (dp)", 1, 8, PrefsHelper.getThicknessDp(this), v -> PrefsHelper.setThicknessDp(this, v));
        addSlider(cardSliders, "ระยะห่างจุดกลาง Gap (dp)", 0, 24, PrefsHelper.getGapDp(this), v -> PrefsHelper.setGapDp(this, v));
        addSlider(cardSliders, "ความยาวเส้น (dp)", 2, 40, PrefsHelper.getLengthDp(this), v -> PrefsHelper.setLengthDp(this, v));
        addSlider(cardSliders, "ความโปร่งใส", 30, 255, PrefsHelper.getAlpha(this), v -> PrefsHelper.setAlpha(this, v));
        addSlider(cardSliders, "เลื่อนแกน X (dp)", -120, 120, PrefsHelper.getOffsetX(this), v -> PrefsHelper.setOffsetX(this, v));
        addSlider(cardSliders, "เลื่อนแกน Y (dp)", -120, 120, PrefsHelper.getOffsetY(this), v -> PrefsHelper.setOffsetY(this, v));

        Button btnResetPos = makeActionBtn("รีเซ็ตตำแหน่ง X / Y เป็น 0", "#334155", "#F8FAFC");
        btnResetPos.setOnClickListener(v -> {
            PrefsHelper.resetOffset(this);
            refreshUi();
            syncService();
        });
        cardSliders.addView(btnResetPos);
        root.addView(cardSliders);
    }

    private void addStyleBtn(LinearLayout row, String label, int style) {
        Button b = makeActionBtn(label, "#1E293B", "#E2E8F0");
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(40), 1f);
        if (row.getChildCount() > 0) lp.leftMargin = dp(6);
        b.setLayoutParams(lp);
        b.setOnClickListener(v -> {
            PrefsHelper.setStyle(this, style);
            syncService();
        });
        row.addView(b);
    }

    private void addSlider(LinearLayout parent, String label, int min, int max, int current, IntConsumer setter) {
        TextView tv = new TextView(this);
        tv.setText(label + ": " + current);
        tv.setTextColor(Color.parseColor("#CBD5E1"));
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tv.setPadding(0, dp(8), 0, dp(2));
        parent.addView(tv);

        SeekBar sb = new SeekBar(this);
        sb.setMax(max - min);
        sb.setProgress(Math.max(0, Math.min(max - min, current - min)));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int val = min + progress;
                tv.setText(label + ": " + val);
                if (fromUser) {
                    setter.accept(val);
                    syncService();
                }
            }

            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        parent.addView(sb);
    }

    private void refreshUi() {
        boolean hasPerm = Settings.canDrawOverlays(this);
        int active = PrefsHelper.getActivePreset(this);
        char slotChar = (char) ('A' + active);

        tvStatus.setText("สิทธิ์ Overlay: " + (hasPerm ? "พร้อมใช้งาน" : "ยังไม่ได้เปิด")
                + "  |  พรีเซ็ตที่เลือก: " + slotChar);

        for (int i = 0; i < 3; i++) {
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(dp(10));
            bg.setColor(i == active ? Color.parseColor("#0284C7") : Color.parseColor("#1E293B"));
            presetBtns[i].setBackground(bg);
        }

        swOverlay.setChecked(PrefsHelper.isOverlayEnabled(this));
        swBubble.setChecked(PrefsHelper.isBubbleEnabled(this));
        swQuickHide.setChecked(PrefsHelper.isQuickHidden(this));
        swLockCross.setChecked(PrefsHelper.isCrosshairLocked(this));
        swLockBubble.setChecked(PrefsHelper.isBubbleLocked(this));
    }

    private boolean ensurePermission() {
        if (Settings.canDrawOverlays(this)) return true;
        openOverlaySettings();
        return false;
    }

    private void openOverlaySettings() {
        Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName()));
        startActivityForResult(i, REQ_OVERLAY);
    }

    private void syncService() {
        if (!Settings.canDrawOverlays(this)) return;
        Intent i = new Intent(this, OverlayService.class);
        i.setAction(OverlayService.ACTION_REFRESH);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            startForegroundService(i);
        } else {
            startService(i);
        }
    }

    private LinearLayout makeCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14), dp(14), dp(14), dp(14));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(12);
        card.setLayoutParams(lp);

        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(14));
        bg.setColor(Color.parseColor("#131A26"));
        bg.setStroke(dp(1), Color.parseColor("#243044"));
        card.setBackground(bg);
        return card;
    }

    private TextView makeLabel(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(Color.parseColor("#F8FAFC"));
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        tv.setTypeface(tv.getTypeface(), android.graphics.Typeface.BOLD);
        tv.setPadding(0, dp(4), 0, dp(8));
        return tv;
    }

    private Switch makeSwitch(String text) {
        Switch sw = new Switch(this);
        sw.setText(text);
        sw.setTextColor(Color.parseColor("#E2E8F0"));
        sw.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        sw.setPadding(0, dp(8), 0, dp(8));
        return sw;
    }

    private Button makeActionBtn(String text, String bgHex, String textHex) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setAllCaps(false);
        btn.setTextColor(Color.parseColor(textHex));
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(10));
        bg.setColor(Color.parseColor(bgHex));
        btn.setBackground(bg);
        btn.setPadding(dp(12), dp(10), dp(12), dp(10));
        return btn;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
