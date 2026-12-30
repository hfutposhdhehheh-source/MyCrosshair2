package com.example.mycrosshair;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final int REQ_OVERLAY = 1001;

    private int activeTab = 0;
    private Button[] tabBtns = new Button[3];
    private LinearLayout[] tabPanels = new LinearLayout[3];

    private TextView tvStatus, tvSlotChip, tvCoords;
    private StagePreviewView stageView;

    private Button[] presetBtns = new Button[3];
    private Button[] styleBtns = new Button[4];
    private Button[] swatches;
    private int[] palette;

    private Switch swOverlay, swBubble, swHide, swLockCross, swLockBubble;
    private EditText etCode;

    private interface IntSetter {
        void set(int value);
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
        scroll.setBackgroundColor(Color.parseColor("#050811"));
        scroll.setVerticalScrollBarEnabled(false);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(14), dp(16), dp(14), dp(36));
        scroll.addView(root);
        setContentView(scroll);

        // HEADER
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(0, 0, 0, dp(12));

        LinearLayout hLeft = new LinearLayout(this);
        hLeft.setOrientation(LinearLayout.VERTICAL);
        hLeft.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView appTitle = new TextView(this);
        appTitle.setText("CROSSHAIR STUDIO");
        appTitle.setTextColor(Color.WHITE);
        appTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        appTitle.setTypeface(Typeface.DEFAULT_BOLD);
        appTitle.setLetterSpacing(0.05f);
        hLeft.addView(appTitle);

        tvStatus = new TextView(this);
        tvStatus.setTextColor(Color.parseColor("#67E8F9"));
        tvStatus.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        tvStatus.setTypeface(Typeface.MONOSPACE);
        hLeft.addView(tvStatus);
        header.addView(hLeft);

        tvSlotChip = new TextView(this);
        tvSlotChip.setText("SLOT A");
        tvSlotChip.setTextColor(Color.parseColor("#050811"));
        tvSlotChip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        tvSlotChip.setTypeface(Typeface.DEFAULT_BOLD);
        tvSlotChip.setPadding(dp(12), dp(6), dp(12), dp(6));
        tvSlotChip.setBackground(roundBg("#22D3EE", "#A5F3FC", 99, 1));
        header.addView(tvSlotChip);
        root.addView(header);

        // STAGE PREVIEW
        LinearLayout stageBox = new LinearLayout(this);
        stageBox.setOrientation(LinearLayout.VERTICAL);
        stageBox.setPadding(dp(12), dp(12), dp(12), dp(12));
        stageBox.setBackground(roundBg("#0B1120", "#1E293B", 20, 1));
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sLp.bottomMargin = dp(12);
        stageBox.setLayoutParams(sLp);

        FrameLayout frame = new FrameLayout(this);
        frame.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(196)));
        frame.setBackground(roundBg("#03060D", "#17253B", 16, 1));

        stageView = new StagePreviewView(this);
        frame.addView(stageView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        tvCoords = new TextView(this);
        tvCoords.setTextColor(Color.parseColor("#CBD5E1"));
        tvCoords.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
        tvCoords.setTypeface(Typeface.MONOSPACE);
        tvCoords.setPadding(dp(8), dp(4), dp(8), dp(4));
        tvCoords.setBackground(roundBg("#CC0F172A", "#334155", 8, 1));
        FrameLayout.LayoutParams cLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cLp.gravity = Gravity.BOTTOM | Gravity.START;
        cLp.setMargins(dp(10), 0, 0, dp(10));
        frame.addView(tvCoords, cLp);
        stageBox.addView(frame);

        // QUICK NUDGE
        LinearLayout nudge = new LinearLayout(this);
        nudge.setOrientation(LinearLayout.HORIZONTAL);
        nudge.setPadding(0, dp(9), 0, 0);
        nudge.addView(nudgeBtn("X-2", -2, 0, false));
        nudge.addView(nudgeBtn("X+2", 2, 0, true));
        nudge.addView(nudgeBtn("Y-2", 0, -2, true));
        nudge.addView(nudgeBtn("Y+2", 0, 2, true));

        Button btnZero = smallBtn("CENTER", "#1E293B", "#F8FAFC", "#475569");
        LinearLayout.LayoutParams zLp = new LinearLayout.LayoutParams(0, dp(36), 1.15f);
        zLp.leftMargin = dp(6);
        btnZero.setLayoutParams(zLp);
        btnZero.setOnClickListener(v -> {
            PrefsHelper.resetOffset(this);
            rebuildTunePanel();
            refreshUi();
            syncService();
        });
        nudge.addView(btnZero);
        stageBox.addView(nudge);
        root.addView(stageBox);

        // SEGMENTED TABS
        LinearLayout tabBar = new LinearLayout(this);
        tabBar.setOrientation(LinearLayout.HORIZONTAL);
        tabBar.setPadding(dp(4), dp(4), dp(4), dp(4));
        tabBar.setBackground(roundBg("#0B1120", "#1E293B", 16, 1));
        LinearLayout.LayoutParams tLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tLp.bottomMargin = dp(12);
        tabBar.setLayoutParams(tLp);

        String[] tabNames = {"CONTROL", "STYLE", "TUNE"};
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            Button tb = new Button(this);
            tb.setText(tabNames[i]);
            tb.setAllCaps(false);
            tb.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            tb.setTypeface(Typeface.DEFAULT_BOLD);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(38), 1f);
            if (i > 0) lp.leftMargin = dp(4);
            tb.setLayoutParams(lp);
            tb.setOnClickListener(v -> switchTab(idx));
            tabBtns[i] = tb;
            tabBar.addView(tb);
        }
        root.addView(tabBar);

        tabPanels[0] = buildControlPanel();
        tabPanels[1] = buildStylePanel();
        tabPanels[2] = makePanel();
        fillTunePanel(tabPanels[2]);

        for (LinearLayout p : tabPanels) root.addView(p);
        switchTab(0);
    }

    private void switchTab(int idx) {
        activeTab = idx;
        for (int i = 0; i < 3; i++) {
            boolean sel = i == idx;
            tabPanels[i].setVisibility(sel ? View.VISIBLE : View.GONE);
            tabBtns[i].setTextColor(sel ? Color.parseColor("#050811") : Color.parseColor("#94A3B8"));
            tabBtns[i].setBackground(roundBg(
                    sel ? "#38BDF8" : "#0B1120",
                    sel ? "#BAE6FD" : "#0B1120",
                    12, sel ? 1 : 0));
        }
    }

    private LinearLayout buildControlPanel() {
        LinearLayout panel = makePanel();

        Button btnPerm = smallBtn("อนุญาตสิทธิ์ซ้อนทับหน้าจอ (OVERLAY PERMISSION)", "#0A253D", "#7DD3FC", "#0284C7");
        btnPerm.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(42)));
        btnPerm.setOnClickListener(v -> openOverlaySettings());
        panel.addView(btnPerm);

        swOverlay = makeSwitch("เปิดใช้งานเป้าเล็ง");
        swOverlay.setOnCheckedChangeListener((b, c) -> {
            if (c && !ensurePermission()) { b.setChecked(false); return; }
            PrefsHelper.setOverlayEnabled(this, c);
            refreshUi();
            syncService();
        });
        panel.addView(swOverlay);

        swBubble = makeSwitch("แสดงปุ่มลอย HUD Dock");
        swBubble.setOnCheckedChangeListener((b, c) -> {
            PrefsHelper.setBubbleEnabled(this, c);
            syncService();
        });
        panel.addView(swBubble);

        swHide = makeSwitch("ซ่อนเป้าชั่วคราว");
        swHide.setOnCheckedChangeListener((b, c) -> {
            PrefsHelper.setQuickHidden(this, c);
            refreshUi();
            syncService();
        });
        panel.addView(swHide);

        swLockCross = makeSwitch("ล็อกตำแหน่งเป้าเล็ง");
        swLockCross.setOnCheckedChangeListener((b, c) -> {
            PrefsHelper.setCrosshairLocked(this, c);
            refreshUi();
            syncService();
        });
        panel.addView(swLockCross);

        swLockBubble = makeSwitch("ล็อกตำแหน่งปุ่มลอย");
        swLockBubble.setOnCheckedChangeListener((b, c) -> {
            PrefsHelper.setBubbleLocked(this, c);
            syncService();
        });
        panel.addView(swLockBubble);
        return panel;
    }

    private LinearLayout buildStylePanel() {
        LinearLayout panel = makePanel();
        panel.addView(sectionLabel("PRESET SLOTS"));

        LinearLayout pRow = new LinearLayout(this);
        pRow.setOrientation(LinearLayout.HORIZONTAL);
        String[] labels = {"SLOT A", "SLOT B", "SLOT C"};
        for (int i = 0; i < 3; i++) {
            final int slot = i;
            Button b = smallBtn(labels[i], "#0F172A", "#E2E8F0", "#1E293B");
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(44), 1f);
            if (i > 0) lp.leftMargin = dp(6);
            b.setLayoutParams(lp);
            b.setOnClickListener(v -> {
                PrefsHelper.setActivePreset(this, slot);
                rebuildTunePanel();
                refreshUi();
                syncService();
            });
            presetBtns[i] = b;
            pRow.addView(b);
        }
        panel.addView(pRow);

        panel.addView(sectionLabel("RETICLE SHAPE"));
        LinearLayout sRow = new LinearLayout(this);
        sRow.setOrientation(LinearLayout.HORIZONTAL);
        styleBtns[0] = addStyleBtn(sRow, "DOT", PrefsHelper.STYLE_DOT);
        styleBtns[1] = addStyleBtn(sRow, "CROSS", PrefsHelper.STYLE_CROSS);
        styleBtns[2] = addStyleBtn(sRow, "RING", PrefsHelper.STYLE_RING);
        styleBtns[3] = addStyleBtn(sRow, "HYBRID", PrefsHelper.STYLE_DOT_RING);
        panel.addView(sRow);

        panel.addView(sectionLabel("ACCENT COLOR"));
        palette = new int[]{
                Color.parseColor("#22C55E"),
                Color.parseColor("#EF4444"),
                Color.parseColor("#22D3EE"),
                Color.parseColor("#FACC15"),
                Color.WHITE,
                Color.parseColor("#F472B6")
        };
        LinearLayout cRow = new LinearLayout(this);
        cRow.setOrientation(LinearLayout.HORIZONTAL);
        swatches = new Button[palette.length];
        for (int i = 0; i < palette.length; i++) {
            final int col = palette[i];
            Button sb = new Button(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(42), 1f);
            if (i > 0) lp.leftMargin = dp(6);
            sb.setLayoutParams(lp);
            sb.setOnClickListener(v -> {
                PrefsHelper.setColor(this, col);
                refreshUi();
                syncService();
            });
            swatches[i] = sb;
            cRow.addView(sb);
        }
        panel.addView(cRow);

        panel.addView(sectionLabel("EXPORT / IMPORT"));
        etCode = new EditText(this);
        etCode.setHint("วางโค้ด CS3|... หรือกด Export");
        etCode.setHintTextColor(Color.parseColor("#64748B"));
        etCode.setTextColor(Color.WHITE);
        etCode.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        etCode.setTypeface(Typeface.MONOSPACE);
        etCode.setSingleLine(true);
        etCode.setPadding(dp(10), dp(9), dp(10), dp(9));
        etCode.setBackground(roundBg("#050811", "#1E293B", 10, 1));
        panel.addView(etCode);

        LinearLayout ioRow = new LinearLayout(this);
        ioRow.setOrientation(LinearLayout.HORIZONTAL);
        ioRow.setPadding(0, dp(8), 0, 0);

        Button btnEx = smallBtn("EXPORT", "#0C2D48", "#7DD3FC", "#0284C7");
        btnEx.setLayoutParams(weightLp(0, dp(38), 1f));
        btnEx.setOnClickListener(v -> {
            String code = PresetCodec.exportActive(this);
            etCode.setText(code);
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("CS3", code));
            Toast.makeText(this, "คัดลอกโค้ดแล้ว", Toast.LENGTH_SHORT).show();
        });

        Button btnIm = smallBtn("IMPORT", "#132A24", "#6EE7B7", "#059669");
        btnIm.setLayoutParams(weightLp(dp(6), dp(38), 1f));
        btnIm.setOnClickListener(v -> {
            if (PresetCodec.importToActive(this, etCode.getText().toString())) {
                rebuildTunePanel();
                refreshUi();
                syncService();
                Toast.makeText(this, "นำเข้าแล้ว", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "โค้ดไม่ถูกต้อง", Toast.LENGTH_SHORT).show();
            }
        });

        Button btnRs = smallBtn("RESET", "#2B111B", "#FDA4AF", "#E11D48");
        btnRs.setLayoutParams(weightLp(dp(6), dp(38), 1f));
        btnRs.setOnClickListener(v -> {
            PresetCodec.resetActiveSlot(this);
            rebuildTunePanel();
            refreshUi();
            syncService();
            Toast.makeText(this, "รีเซ็ตช่องนี้แล้ว", Toast.LENGTH_SHORT).show();
        });

        ioRow.addView(btnEx);
        ioRow.addView(btnIm);
        ioRow.addView(btnRs);
        panel.addView(ioRow);
        return panel;
    }

    private void rebuildTunePanel() {
        LinearLayout panel = tabPanels[2];
        if (panel == null) return;
        panel.removeAllViews();
        fillTunePanel(panel);
    }

    private void fillTunePanel(LinearLayout panel) {
        panel.addView(sectionLabel("FINE CALIBRATION"));
        addSlider(panel, "SIZE", 8, 80, PrefsHelper.getSizeDp(this), v -> PrefsHelper.setSizeDp(this, v));
        addSlider(panel, "THICKNESS", 1, 8, PrefsHelper.getThicknessDp(this), v -> PrefsHelper.setThicknessDp(this, v));
        addSlider(panel, "GAP", 0, 24, PrefsHelper.getGapDp(this), v -> PrefsHelper.setGapDp(this, v));
        addSlider(panel, "LENGTH", 2, 40, PrefsHelper.getLengthDp(this), v -> PrefsHelper.setLengthDp(this, v));
        addSlider(panel, "OPACITY", 30, 255, PrefsHelper.getAlpha(this), v -> PrefsHelper.setAlpha(this, v));
        addSlider(panel, "OFFSET X", -120, 120, PrefsHelper.getOffsetX(this), v -> PrefsHelper.setOffsetX(this, v));
        addSlider(panel, "OFFSET Y", -120, 120, PrefsHelper.getOffsetY(this), v -> PrefsHelper.setOffsetY(this, v));
    }

    private void addSlider(LinearLayout parent, String label, int min, int max, int cur, IntSetter setter) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, dp(10), 0, dp(2));

        TextView lbl = new TextView(this);
        lbl.setText(label);
        lbl.setTextColor(Color.parseColor("#94A3B8"));
        lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        lbl.setTypeface(Typeface.MONOSPACE);
        lbl.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView val = new TextView(this);
        val.setText(String.valueOf(cur));
        val.setTextColor(Color.WHITE);
        val.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        val.setTypeface(Typeface.MONOSPACE);

        row.addView(lbl);
        row.addView(val);
        parent.addView(row);

        SeekBar sb = new SeekBar(this);
        sb.setMax(max - min);
        sb.setProgress(clamp(cur - min, 0, max - min));
        sb.setThumbTintList(ColorStateList.valueOf(Color.WHITE));
        sb.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#22D3EE")));
        sb.setProgressBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#1E293B")));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int v = min + progress;
                val.setText(String.valueOf(v));
                if (fromUser) {
                    setter.set(v);
                    tvCoords.setText("X " + PrefsHelper.getOffsetX(MainActivity.this)
                            + "  Y " + PrefsHelper.getOffsetY(MainActivity.this));
                    stageView.invalidate();
                    syncService();
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        parent.addView(sb);
    }

    private void refreshUi() {
        boolean perm = Settings.canDrawOverlays(this);
        int slot = PrefsHelper.getActivePreset(this);
        boolean hidden = PrefsHelper.isQuickHidden(this);

        tvStatus.setText(perm ? (hidden ? "HIDDEN" : "READY") : "NO PERMISSION");
        tvSlotChip.setText("SLOT " + (char) ('A' + slot));
        tvCoords.setText("X " + PrefsHelper.getOffsetX(this) + "  Y " + PrefsHelper.getOffsetY(this));

        for (int i = 0; i < 3; i++) {
            boolean active = i == slot;
            presetBtns[i].setBackground(roundBg(
                    active ? "#0369A1" : "#0F172A",
                    active ? "#7DD3FC" : "#1E293B", 12, active ? 2 : 1));
        }

        int style = PrefsHelper.getStyle(this);
        for (int i = 0; i < 4; i++) {
            boolean active = i == style;
            styleBtns[i].setBackground(roundBg(
                    active ? "#5B21B6" : "#0F172A",
                    active ? "#E9D5FF" : "#1E293B", 11, active ? 2 : 1));
        }

        int curCol = PrefsHelper.getColor(this);
        for (int i = 0; i < palette.length; i++) {
            boolean sel = palette[i] == curCol;
            GradientDrawable g = new GradientDrawable();
            g.setCornerRadius(dp(11));
            g.setColor(palette[i]);
            g.setStroke(dp(sel ? 3 : 1), sel ? Color.WHITE : Color.parseColor("#334155"));
            swatches[i].setBackground(g);
        }

        swOverlay.setChecked(PrefsHelper.isOverlayEnabled(this));
        swBubble.setChecked(PrefsHelper.isBubbleEnabled(this));
        swHide.setChecked(hidden);
        swLockCross.setChecked(PrefsHelper.isCrosshairLocked(this));
        swLockBubble.setChecked(PrefsHelper.isBubbleLocked(this));
        stageView.invalidate();
    }

    private Button nudgeBtn(String text, int dx, int dy, boolean marginLeft) {
        Button b = smallBtn(text, "#0F172A", "#38BDF8", "#1E293B");
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(36), 1f);
        if (marginLeft) lp.leftMargin = dp(6);
        b.setLayoutParams(lp);
        b.setOnClickListener(v -> {
            if (dx != 0) PrefsHelper.setOffsetX(this, clamp(PrefsHelper.getOffsetX(this) + dx, -120, 120));
            if (dy != 0) PrefsHelper.setOffsetY(this, clamp(PrefsHelper.getOffsetY(this) + dy, -120, 120));
            rebuildTunePanel();
            refreshUi();
            syncService();
        });
        return b;
    }

    private Button addStyleBtn(LinearLayout row, String label, int style) {
        Button b = smallBtn(label, "#0F172A", "#E2E8F0", "#1E293B");
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(40), 1f);
        if (row.getChildCount() > 0) lp.leftMargin = dp(6);
        b.setLayoutParams(lp);
        b.setOnClickListener(v -> {
            PrefsHelper.setStyle(this, style);
            refreshUi();
            syncService();
        });
        row.addView(b);
        return b;
    }

    private LinearLayout makePanel() {
        LinearLayout p = new LinearLayout(this);
        p.setOrientation(LinearLayout.VERTICAL);
        p.setPadding(dp(14), dp(14), dp(14), dp(16));
        p.setBackground(roundBg("#0B1120", "#1E293B", 20, 1));
        return p;
    }

    private TextView sectionLabel(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(Color.parseColor("#94A3B8"));
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setLetterSpacing(0.08f);
        tv.setPadding(0, dp(10), 0, dp(7));
        return tv;
    }

    private Switch makeSwitch(String text) {
        Switch sw = new Switch(this);
        sw.setText(text);
        sw.setTextColor(Color.parseColor("#E2E8F0"));
        sw.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        sw.setThumbTintList(ColorStateList.valueOf(Color.parseColor("#22D3EE")));
        sw.setTrackTintList(ColorStateList.valueOf(Color.parseColor("#1E293B")));
        sw.setPadding(0, dp(9), 0, dp(9));
        return sw;
    }

    private Button smallBtn(String text, String bgHex, String fgHex, String strokeHex) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextColor(Color.parseColor(fgHex));
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setPadding(dp(6), dp(6), dp(6), dp(6));
        b.setBackground(roundBg(bgHex, strokeHex, 12, 1));
        return b;
    }

    private GradientDrawable roundBg(String bgHex, String strokeHex, int radiusDp, int strokeDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(Color.parseColor(bgHex));
        g.setCornerRadius(dp(radiusDp));
        if (strokeDp > 0) g.setStroke(dp(strokeDp), Color.parseColor(strokeHex));
        return g;
    }

    private LinearLayout.LayoutParams weightLp(int left, int h, float w) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, h, w);
        lp.leftMargin = left;
        return lp;
    }

    private boolean ensurePermission() {
        if (Settings.canDrawOverlays(this)) return true;
        openOverlaySettings();
        return false;
    }

    private void openOverlaySettings() {
        startActivityForResult(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName())), REQ_OVERLAY);
    }

    private void syncService() {
        if (!Settings.canDrawOverlays(this)) return;
        Intent i = new Intent(this, OverlayService.class);
        i.setAction(OverlayService.ACTION_REFRESH);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(i);
        else startService(i);
    }

    private int clamp(int v, int min, int max) { return Math.max(min, Math.min(max, v)); }
    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    private static final class PresetCodec {
        static String exportActive(Context ctx) {
            int slot = PrefsHelper.getActivePreset(ctx);
            int style = PrefsHelper.getStyle(ctx);
            int color = PrefsHelper.getColor(ctx);
            int alpha = PrefsHelper.getAlpha(ctx);
            int size = PrefsHelper.getSizeDp(ctx);
            int thick = PrefsHelper.getThicknessDp(ctx);
            int gap = PrefsHelper.getGapDp(ctx);
            int len = PrefsHelper.getLengthDp(ctx);
            int ox = PrefsHelper.getOffsetX(ctx);
            int oy = PrefsHelper.getOffsetY(ctx);
            String hex = String.format("#%08X", color);
            return "CS3|" + slot + "|" + style + "|" + hex + "|" + alpha + "|"
                    + size + "|" + thick + "|" + gap + "|" + len + "|" + ox + "|" + oy;
        }

        static boolean importToActive(Context ctx, String raw) {
            if (raw == null) return false;
            String[] p = raw.trim().split("\\|");
            if (p.length != 11 || !"CS3".equals(p[0])) return false;
            try {
                int style = Math.max(PrefsHelper.STYLE_DOT, Math.min(PrefsHelper.STYLE_DOT_RING, Integer.parseInt(p[2])));
                int color = Color.parseColor(p[3]);
                int alpha = Math.max(30, Math.min(255, Integer.parseInt(p[4])));
                int size = Math.max(8, Math.min(80, Integer.parseInt(p[5])));
                int thick = Math.max(1, Math.min(8, Integer.parseInt(p[6])));
                int gap = Math.max(0, Math.min(24, Integer.parseInt(p[7])));
                int len = Math.max(2, Math.min(40, Integer.parseInt(p[8])));
                int ox = Math.max(-120, Math.min(120, Integer.parseInt(p[9])));
                int oy = Math.max(-120, Math.min(120, Integer.parseInt(p[10])));

                PrefsHelper.setStyle(ctx, style);
                PrefsHelper.setColor(ctx, color);
                PrefsHelper.setAlpha(ctx, alpha);
                PrefsHelper.setSizeDp(ctx, size);
                PrefsHelper.setThicknessDp(ctx, thick);
                PrefsHelper.setGapDp(ctx, gap);
                PrefsHelper.setLengthDp(ctx, len);
                PrefsHelper.setOffsetX(ctx, ox);
                PrefsHelper.setOffsetY(ctx, oy);
                return true;
            } catch (Exception e) {
                return false;
            }
        }

        static void resetActiveSlot(Context ctx) {
            PrefsHelper.setStyle(ctx, PrefsHelper.STYLE_CROSS);
            PrefsHelper.setColor(ctx, Color.parseColor("#22D3EE"));
            PrefsHelper.setAlpha(ctx, 230);
            PrefsHelper.setSizeDp(ctx, 28);
            PrefsHelper.setThicknessDp(ctx, 2);
            PrefsHelper.setGapDp(ctx, 6);
            PrefsHelper.setLengthDp(ctx, 10);
            PrefsHelper.resetOffset(ctx);
        }
    }

    private static class StagePreviewView extends View {
        private final Paint grid = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint outline = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint aim = new Paint(Paint.ANTI_ALIAS_FLAG);

        StagePreviewView(Context ctx) {
            super(ctx);
            grid.setColor(Color.parseColor("#0F1B2E"));
            grid.setStrokeWidth(1f);
            ring.setColor(Color.parseColor("#1E3A5F"));
            ring.setStyle(Paint.Style.STROKE);
            ring.setStrokeWidth(1.5f);
            ring.setPathEffect(new DashPathEffect(new float[]{8f, 8f}, 0f));
        }

        private float dp(float v) { return v * getResources().getDisplayMetrics().density; }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth(), h = getHeight();
            float step = dp(22);
            for (float x = step; x < w; x += step) canvas.drawLine(x, 0, x, h, grid);
            for (float y = step; y < h; y += step) canvas.drawLine(0, y, w, y, grid);

            float mx = w / 2f, my = h / 2f;
            canvas.drawCircle(mx, my, Math.min(w, h) * 0.36f, ring);
            canvas.drawCircle(mx, my, Math.min(w, h) * 0.18f, ring);

            Context ctx = getContext();
            int style = PrefsHelper.getStyle(ctx);
            int color = PrefsHelper.getColor(ctx);
            int alpha = Math.max(30, Math.min(255, PrefsHelper.getAlpha(ctx)));
            float thick = dp(Math.max(1f, PrefsHelper.getThicknessDp(ctx)));
            float size = dp(Math.max(6f, PrefsHelper.getSizeDp(ctx)));
            float gap = dp(Math.max(0f, PrefsHelper.getGapDp(ctx)));
            float len = dp(Math.max(2f, PrefsHelper.getLengthDp(ctx)));

            float cx = mx + dp(PrefsHelper.getOffsetX(ctx)) * 0.45f;
            float cy = my + dp(PrefsHelper.getOffsetY(ctx)) * 0.45f;

            outline.setColor(Color.argb(Math.min(220, alpha), 3, 5, 10));
            outline.setStrokeWidth(thick + dp(2f));
            outline.setStrokeCap(Paint.Cap.ROUND);
            outline.setStyle(Paint.Style.STROKE);

            aim.setColor(Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color)));
            aim.setStrokeWidth(thick);
            aim.setStrokeCap(Paint.Cap.ROUND);

            if (style == PrefsHelper.STYLE_RING || style == PrefsHelper.STYLE_DOT_RING) {
                float r = Math.max(dp(4f), size / 2f);
                canvas.drawCircle(cx, cy, r, outline);
                aim.setStyle(Paint.Style.STROKE);
                canvas.drawCircle(cx, cy, r, aim);
            }
            if (style == PrefsHelper.STYLE_CROSS || style == PrefsHelper.STYLE_DOT_RING) {
                float s = gap, e = Math.max(s + dp(2f), Math.min(size / 2f, s + len));
                canvas.drawLine(cx - e, cy, cx - s, cy, outline);
                canvas.drawLine(cx + s, cy, cx + e, cy, outline);
                canvas.drawLine(cx, cy - e, cx, cy - s, outline);
                canvas.drawLine(cx, cy + s, cx, cy + e, outline);
                aim.setStyle(Paint.Style.STROKE);
                canvas.drawLine(cx - e, cy, cx - s, cy, aim);
                canvas.drawLine(cx + s, cy, cx + e, cy, aim);
                canvas.drawLine(cx, cy - e, cx, cy - s, aim);
                canvas.drawLine(cx, cy + s, cx, cy + e, aim);
            }
            if (style == PrefsHelper.STYLE_DOT || style == PrefsHelper.STYLE_DOT_RING) {
                float r = Math.max(thick * 0.85f, dp(2.2f));
                Paint fillOut = new Paint(outline);
                fillOut.setStyle(Paint.Style.FILL);
                canvas.drawCircle(cx, cy, r + dp(1f), fillOut);
                aim.setStyle(Paint.Style.FILL);
                canvas.drawCircle(cx, cy, r, aim);
            }
        }
    }
}
