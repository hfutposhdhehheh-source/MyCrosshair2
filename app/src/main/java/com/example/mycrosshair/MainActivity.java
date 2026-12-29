package com.example.mycrosshair;

import android.app.Activity;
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
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

public class MainActivity extends Activity {
    private static final int REQ_OVERLAY = 1001;

    private LinearLayout root;
    private TextView tvHudStatus, tvPreviewMeta, tvCoords;
    private RadarPreviewView previewView;
    private Button[] presetBtns = new Button[3];
    private Button[] styleBtns = new Button[4];
    private Button[] colorSwatches;
    private int[] paletteColors;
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
        scroll.setBackgroundColor(Color.parseColor("#04070F"));

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(15), dp(18), dp(15), dp(36));
        scroll.addView(root);
        setContentView(scroll);

        // HERO HOLO-GLASS
        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setPadding(dp(16), dp(16), dp(16), dp(16));
        LinearLayout.LayoutParams heroLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        heroLp.bottomMargin = dp(14);
        hero.setLayoutParams(heroLp);

        GradientDrawable heroBg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{Color.parseColor("#112E4A"), Color.parseColor("#090F1E"), Color.parseColor("#2B1147")}
        );
        heroBg.setCornerRadius(dp(24));
        heroBg.setStroke(dp(2), Color.parseColor("#38BDF8"));
        hero.setBackground(heroBg);

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = new TextView(this);
        title.setText("CROSSHAIR STUDIO");
        title.setTextColor(Color.WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        head.addView(title);

        TextView badge = new TextView(this);
        badge.setText("v2.5 PRO");
        badge.setTextColor(Color.parseColor("#04070F"));
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        badge.setPadding(dp(10), dp(4), dp(10), dp(4));
        GradientDrawable bBg = new GradientDrawable();
        bBg.setCornerRadius(dp(99));
        bBg.setColor(Color.parseColor("#38BDF8"));
        badge.setBackground(bBg);
        head.addView(badge);
        hero.addView(head);

        tvHudStatus = new TextView(this);
        tvHudStatus.setTextColor(Color.parseColor("#BAE6FD"));
        tvHudStatus.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tvHudStatus.setPadding(0, dp(4), 0, dp(12));
        hero.addView(tvHudStatus);

        // RADAR PREVIEW FRAME
        FrameLayout previewWrap = new FrameLayout(this);
        previewWrap.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(208)));
        GradientDrawable pBg = new GradientDrawable();
        pBg.setCornerRadius(dp(20));
        pBg.setColor(Color.parseColor("#03060C"));
        pBg.setStroke(dp(2), Color.parseColor("#1E3A5F"));
        previewWrap.setBackground(pBg);

        previewView = new RadarPreviewView(this);
        previewWrap.addView(previewView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        tvPreviewMeta = new TextView(this);
        tvPreviewMeta.setTextColor(Color.parseColor("#67E8F9"));
        tvPreviewMeta.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
        tvPreviewMeta.setTypeface(Typeface.MONOSPACE);
        tvPreviewMeta.setPadding(dp(10), dp(5), dp(10), dp(5));
        GradientDrawable mBg = new GradientDrawable();
        mBg.setCornerRadius(dp(9));
        mBg.setColor(Color.parseColor("#D9081224"));
        mBg.setStroke(dp(1), Color.parseColor("#0284C7"));
        tvPreviewMeta.setBackground(mBg);
        FrameLayout.LayoutParams mLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mLp.setMargins(dp(10), dp(10), 0, 0);
        previewWrap.addView(tvPreviewMeta, mLp);

        tvCoords = new TextView(this);
        tvCoords.setTextColor(Color.parseColor("#94A3B8"));
        tvCoords.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
        tvCoords.setTypeface(Typeface.MONOSPACE);
        tvCoords.setPadding(dp(10), dp(4), dp(10), dp(4));
        FrameLayout.LayoutParams cLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cLp.gravity = Gravity.BOTTOM | Gravity.END;
        cLp.setMargins(0, 0, dp(10), dp(8));
        previewWrap.addView(tvCoords, cLp);
        hero.addView(previewWrap);

        // NUDGE CONTROLS
        LinearLayout nudgeRow = new LinearLayout(this);
        nudgeRow.setOrientation(LinearLayout.HORIZONTAL);
        nudgeRow.setPadding(0, dp(10), 0, 0);
        nudgeRow.addView(makeNudge("X-", -2, 0, false));
        nudgeRow.addView(makeNudge("X+", 2, 0, true));
        nudgeRow.addView(makeNudge("Y-", 0, -2, true));
        nudgeRow.addView(makeNudge("Y+", 0, 2, true));

        Button centerBtn = makeGlassBtn("RESET", "#1E293B", "#F8FAFC", "#64748B");
        LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(0, dp(40), 1.15f);
        rLp.leftMargin = dp(6);
        centerBtn.setLayoutParams(rLp);
        centerBtn.setOnClickListener(v -> {
            PrefsHelper.resetOffset(this);
            rebuildSliders();
            refreshUi();
            syncService();
        });
        nudgeRow.addView(centerBtn);
        hero.addView(nudgeRow);
        root.addView(hero);

        // PRESETS A / B / C
        LinearLayout cardPreset = makeCard("#38BDF8");
        cardPreset.addView(makeTitle("PRESET SLOTS"));
        LinearLayout presetRow = new LinearLayout(this);
        presetRow.setOrientation(LinearLayout.HORIZONTAL);
        String[] labels = {"PRESET A", "PRESET B", "PRESET C"};
        for (int i = 0; i < 3; i++) {
            final int slot = i;
            Button btn = makeGlassBtn(labels[i], "#0E172A", "#E2E8F0", "#24344D");
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(50), 1f);
            if (i > 0) lp.leftMargin = dp(8);
            btn.setLayoutParams(lp);
            btn.setOnClickListener(v -> {
                PrefsHelper.setActivePreset(this, slot);
                rebuildSliders();
                refreshUi();
                syncService();
            });
            presetBtns[i] = btn;
            presetRow.addView(btn);
        }
        cardPreset.addView(presetRow);
        root.addView(cardPreset);

        // POWER & LOCKS
        LinearLayout cardPower = makeCard("#34D399");
        cardPower.addView(makeTitle("OVERLAY & DOCK CONTROL"));
        Button btnPerm = makeGlassBtn("OPEN OVERLAY PERMISSION", "#0A253D", "#7DD3FC", "#0284C7");
        btnPerm.setOnClickListener(v -> openOverlaySettings());
        cardPower.addView(btnPerm);

        swOverlay = makeSwitch("เปิดใช้งานเป้าเล็ง (Overlay Master)");
        swOverlay.setOnCheckedChangeListener((b, checked) -> {
            if (checked && !ensurePermission()) {
                b.setChecked(false);
                return;
            }
            PrefsHelper.setOverlayEnabled(this, checked);
            refreshUi();
            syncService();
        });
        cardPower.addView(swOverlay);

        swBubble = makeSwitch("แสดง Floating HUD Dock");
        swBubble.setOnCheckedChangeListener((b, checked) -> {
            PrefsHelper.setBubbleEnabled(this, checked);
            syncService();
        });
        cardPower.addView(swBubble);

        swQuickHide = makeSwitch("ซ่อนเป้าชั่วคราว (Quick Hide)");
        swQuickHide.setOnCheckedChangeListener((b, checked) -> {
            PrefsHelper.setQuickHidden(this, checked);
            refreshUi();
            syncService();
        });
        cardPower.addView(swQuickHide);

        swLockCross = makeSwitch("ล็อกตำแหน่งเป้าเล็ง");
        swLockCross.setOnCheckedChangeListener((b, checked) -> {
            PrefsHelper.setCrosshairLocked(this, checked);
            refreshUi();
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

        // STYLE & COLOR
        LinearLayout cardStyle = makeCard("#C084FC");
        cardStyle.addView(makeTitle("RETICLE STYLE"));
        LinearLayout styleRow = new LinearLayout(this);
        styleRow.setOrientation(LinearLayout.HORIZONTAL);
        styleBtns[0] = addStyleBtn(styleRow, "DOT", PrefsHelper.STYLE_DOT);
        styleBtns[1] = addStyleBtn(styleRow, "CROSS", PrefsHelper.STYLE_CROSS);
        styleBtns[2] = addStyleBtn(styleRow, "RING", PrefsHelper.STYLE_RING);
        styleBtns[3] = addStyleBtn(styleRow, "HYBRID", PrefsHelper.STYLE_DOT_RING);
        cardStyle.addView(styleRow);

        cardStyle.addView(makeTitle("NEON COLOR"));
        LinearLayout colorRow = new LinearLayout(this);
        colorRow.setOrientation(LinearLayout.HORIZONTAL);
        paletteColors = new int[]{
                Color.parseColor("#22C55E"),
                Color.parseColor("#EF4444"),
                Color.parseColor("#22D3EE"),
                Color.parseColor("#FACC15"),
                Color.WHITE,
                Color.parseColor("#F472B6")
        };
        colorSwatches = new Button[paletteColors.length];
        for (int i = 0; i < paletteColors.length; i++) {
            final int col = paletteColors[i];
            Button swatch = new Button(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(44), 1f);
            if (i > 0) lp.leftMargin = dp(6);
            swatch.setLayoutParams(lp);
            swatch.setOnClickListener(v -> {
                PrefsHelper.setColor(this, col);
                refreshUi();
                syncService();
            });
            colorSwatches[i] = swatch;
            colorRow.addView(swatch);
        }
        cardStyle.addView(colorRow);
        root.addView(cardStyle);

        // SLIDERS
        LinearLayout slidersCard = makeCard("#FBBF24");
        slidersCard.setTag("sliders_card");
        root.addView(slidersCard);
        populateSliders(slidersCard);
    }

    private void rebuildSliders() {
        View found = root.findViewWithTag("sliders_card");
        if (found instanceof LinearLayout) {
            LinearLayout card = (LinearLayout) found;
            card.removeAllViews();
            populateSliders(card);
        }
    }

    private void populateSliders(LinearLayout card) {
        card.addView(makeTitle("PRECISION CALIBRATION"));
        addSlider(card, "SIZE (dp)", 8, 80, PrefsHelper.getSizeDp(this), v -> PrefsHelper.setSizeDp(this, v));
        addSlider(card, "THICKNESS (dp)", 1, 8, PrefsHelper.getThicknessDp(this), v -> PrefsHelper.setThicknessDp(this, v));
        addSlider(card, "GAP (dp)", 0, 24, PrefsHelper.getGapDp(this), v -> PrefsHelper.setGapDp(this, v));
        addSlider(card, "LENGTH (dp)", 2, 40, PrefsHelper.getLengthDp(this), v -> PrefsHelper.setLengthDp(this, v));
        addSlider(card, "OPACITY", 30, 255, PrefsHelper.getAlpha(this), v -> PrefsHelper.setAlpha(this, v));
        addSlider(card, "OFFSET X (dp)", -120, 120, PrefsHelper.getOffsetX(this), v -> PrefsHelper.setOffsetX(this, v));
        addSlider(card, "OFFSET Y (dp)", -120, 120, PrefsHelper.getOffsetY(this), v -> PrefsHelper.setOffsetY(this, v));
    }

    private Button makeNudge(String label, int dx, int dy, boolean marginLeft) {
        Button b = makeGlassBtn(label, "#0E172A", "#38BDF8", "#1E3A5F");
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(40), 1f);
        if (marginLeft) lp.leftMargin = dp(6);
        b.setLayoutParams(lp);
        b.setOnClickListener(v -> {
            if (dx != 0) PrefsHelper.setOffsetX(this, clamp(PrefsHelper.getOffsetX(this) + dx, -120, 120));
            if (dy != 0) PrefsHelper.setOffsetY(this, clamp(PrefsHelper.getOffsetY(this) + dy, -120, 120));
            rebuildSliders();
            refreshUi();
            syncService();
        });
        return b;
    }

    private int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }

    private Button addStyleBtn(LinearLayout row, String label, int style) {
        Button b = makeGlassBtn(label, "#0E172A", "#E2E8F0", "#24344D");
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(44), 1f);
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

    private void addSlider(LinearLayout parent, String label, int min, int max, int current, IntConsumer setter) {
        TextView tv = new TextView(this);
        tv.setText(label + "  " + current);
        tv.setTextColor(Color.parseColor("#E2E8F0"));
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tv.setTypeface(Typeface.MONOSPACE);
        tv.setPadding(0, dp(10), 0, dp(3));
        parent.addView(tv);

        SeekBar sb = new SeekBar(this);
        sb.setMax(max - min);
        sb.setProgress(clamp(current - min, 0, max - min));
        sb.setThumbTintList(ColorStateList.valueOf(Color.parseColor("#FBBF24")));
        sb.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#38BDF8")));
        sb.setProgressBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#1E293B")));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int val = min + progress;
                tv.setText(label + "  " + val);
                if (fromUser) {
                    setter.accept(val);
                    previewView.invalidate();
                    tvCoords.setText("X:" + PrefsHelper.getOffsetX(MainActivity.this)
                            + "  Y:" + PrefsHelper.getOffsetY(MainActivity.this));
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
        char slot = (char) ('A' + active);
        int ox = PrefsHelper.getOffsetX(this);
        int oy = PrefsHelper.getOffsetY(this);

        tvHudStatus.setText((hasPerm ? "ONLINE" : "NO PERMISSION")
                + "  •  SLOT " + slot
                + "  •  " + (PrefsHelper.isQuickHidden(this) ? "HIDDEN" : "ACTIVE"));
        tvPreviewMeta.setText("LIVE RADAR · P-" + slot);
        tvCoords.setText("X:" + ox + "  Y:" + oy);

        for (int i = 0; i < 3; i++) {
            GradientDrawable g = new GradientDrawable();
            g.setCornerRadius(dp(15));
            if (i == active) {
                g.setColor(Color.parseColor("#0284C7"));
                g.setStroke(dp(2), Color.parseColor("#7DD3FC"));
            } else {
                g.setColor(Color.parseColor("#0E172A"));
                g.setStroke(dp(1), Color.parseColor("#24344D"));
            }
            presetBtns[i].setBackground(g);
        }

        int curStyle = PrefsHelper.getStyle(this);
        for (int i = 0; i < 4; i++) {
            GradientDrawable g = new GradientDrawable();
            g.setCornerRadius(dp(13));
            g.setColor(i == curStyle ? Color.parseColor("#7E22CE") : Color.parseColor("#0E172A"));
            g.setStroke(dp(i == curStyle ? 2 : 1),
                    i == curStyle ? Color.parseColor("#F3E8FF") : Color.parseColor("#24344D"));
            styleBtns[i].setBackground(g);
        }

        int curColor = PrefsHelper.getColor(this);
        for (int i = 0; i < paletteColors.length; i++) {
            boolean selected = paletteColors[i] == curColor;
            GradientDrawable g = new GradientDrawable();
            g.setCornerRadius(dp(13));
            g.setColor(paletteColors[i]);
            g.setStroke(dp(selected ? 3 : 1), selected ? Color.WHITE : Color.parseColor("#334155"));
            colorSwatches[i].setBackground(g);
        }

        swOverlay.setChecked(PrefsHelper.isOverlayEnabled(this));
        swBubble.setChecked(PrefsHelper.isBubbleEnabled(this));
        swQuickHide.setChecked(PrefsHelper.isQuickHidden(this));
        swLockCross.setChecked(PrefsHelper.isCrosshairLocked(this));
        swLockBubble.setChecked(PrefsHelper.isBubbleLocked(this));

        if (previewView != null) previewView.invalidate();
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
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(i);
        } else {
            startService(i);
        }
    }

    private LinearLayout makeCard(String strokeHex) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(15), dp(14), dp(15), dp(16));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(13);
        card.setLayoutParams(lp);

        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(20));
        bg.setColor(Color.parseColor("#0A111F"));
        bg.setStroke(dp(1), Color.parseColor(strokeHex));
        card.setBackground(bg);
        return card;
    }

    private TextView makeTitle(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(Color.parseColor("#F8FAFC"));
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(0, dp(4), 0, dp(9));
        return tv;
    }

    private Switch makeSwitch(String text) {
        Switch sw = new Switch(this);
        sw.setText(text);
        sw.setTextColor(Color.parseColor("#E2E8F0"));
        sw.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        sw.setThumbTintList(ColorStateList.valueOf(Color.parseColor("#38BDF8")));
        sw.setTrackTintList(ColorStateList.valueOf(Color.parseColor("#1E293B")));
        sw.setPadding(0, dp(9), 0, dp(9));
        return sw;
    }

    private Button makeGlassBtn(String text, String bgHex, String textHex, String strokeHex) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setAllCaps(false);
        btn.setTextColor(Color.parseColor(textHex));
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(13));
        bg.setColor(Color.parseColor(bgHex));
        bg.setStroke(dp(1), Color.parseColor(strokeHex));
        btn.setBackground(bg);
        btn.setPadding(dp(8), dp(10), dp(8), dp(10));
        return btn;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private static class RadarPreviewView extends View {
        private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint radarPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint bracketPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint aimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        RadarPreviewView(android.content.Context context) {
            super(context);
            gridPaint.setColor(Color.parseColor("#112036"));
            gridPaint.setStrokeWidth(1f);

            radarPaint.setColor(Color.parseColor("#1E3A5F"));
            radarPaint.setStyle(Paint.Style.STROKE);
            radarPaint.setStrokeWidth(2f);
            radarPaint.setPathEffect(new DashPathEffect(new float[]{10f, 8f}, 0f));

            bracketPaint.setColor(Color.parseColor("#38BDF8"));
            bracketPaint.setStyle(Paint.Style.STROKE);
            bracketPaint.setStrokeWidth(3f);
            bracketPaint.setStrokeCap(Paint.Cap.ROUND);
        }

        private float dp(float v) {
            return v * getResources().getDisplayMetrics().density;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            float step = dp(20);
            for (float x = 0; x < w; x += step) canvas.drawLine(x, 0, x, h, gridPaint);
            for (float y = 0; y < h; y += step) canvas.drawLine(0, y, w, y, gridPaint);

            float midX = w / 2f;
            float midY = h / 2f;
            canvas.drawCircle(midX, midY, Math.min(w, h) * 0.38f, radarPaint);
            canvas.drawCircle(midX, midY, Math.min(w, h) * 0.19f, radarPaint);

            // HUD Corner Brackets
            float b = dp(18);
            float m = dp(12);
            canvas.drawLine(m, m, m + b, m, bracketPaint);
            canvas.drawLine(m, m, m, m + b, bracketPaint);
            canvas.drawLine(w - m, m, w - m - b, m, bracketPaint);
            canvas.drawLine(w - m, m, w - m, m + b, bracketPaint);
            canvas.drawLine(m, h - m, m + b, h - m, bracketPaint);
            canvas.drawLine(m, h - m, m, h - m - b, bracketPaint);
            canvas.drawLine(w - m, h - m, w - m - b, h - m, bracketPaint);
            canvas.drawLine(w - m, h - m, w - m, h - m - b, bracketPaint);

            android.content.Context ctx = getContext();
            int style = PrefsHelper.getStyle(ctx);
            int color = PrefsHelper.getColor(ctx);
            int alpha = Math.max(30, Math.min(255, PrefsHelper.getAlpha(ctx)));
            float thickness = dp(Math.max(1f, PrefsHelper.getThicknessDp(ctx)));
            float size = dp(Math.max(6f, PrefsHelper.getSizeDp(ctx)));
            float gap = dp(Math.max(0f, PrefsHelper.getGapDp(ctx)));
            float length = dp(Math.max(2f, PrefsHelper.getLengthDp(ctx)));

            float cx = midX + dp(PrefsHelper.getOffsetX(ctx)) * 0.45f;
            float cy = midY + dp(PrefsHelper.getOffsetY(ctx)) * 0.45f;

            aimPaint.setColor(Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color)));
            aimPaint.setStrokeWidth(thickness);
            aimPaint.setStrokeCap(Paint.Cap.ROUND);

            if (style == PrefsHelper.STYLE_DOT || style == PrefsHelper.STYLE_DOT_RING) {
                aimPaint.setStyle(Paint.Style.FILL);
                canvas.drawCircle(cx, cy, Math.max(thickness * 0.85f, dp(2.2f)), aimPaint);
            }
            if (style == PrefsHelper.STYLE_CROSS || style == PrefsHelper.STYLE_DOT_RING) {
                aimPaint.setStyle(Paint.Style.STROKE);
                float start = gap;
                float end = Math.max(start + dp(2f), Math.min(size / 2f, start + length));
                canvas.drawLine(cx - end, cy, cx - start, cy, aimPaint);
                canvas.drawLine(cx + start, cy, cx + end, cy, aimPaint);
                canvas.drawLine(cx, cy - end, cx, cy - start, aimPaint);
                canvas.drawLine(cx, cy + start, cx, cy + end, aimPaint);
            }
            if (style == PrefsHelper.STYLE_RING || style == PrefsHelper.STYLE_DOT_RING) {
                aimPaint.setStyle(Paint.Style.STROKE);
                canvas.drawCircle(cx, cy, Math.max(dp(4f), size / 2f), aimPaint);
            }
        }
    }
}
