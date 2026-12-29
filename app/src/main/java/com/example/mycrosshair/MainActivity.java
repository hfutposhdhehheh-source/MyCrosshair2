package com.example.mycrosshair;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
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
    private TextView tvStatus, tvPresetBadge;
    private LivePreviewView previewView;
    private Button[] presetBtns = new Button[3];
    private Button[] styleBtns = new Button[4];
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
        scroll.setBackgroundColor(Color.parseColor("#070B12"));

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(18), dp(16), dp(32));
        scroll.addView(root);
        setContentView(scroll);

        // Hero Header
        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setPadding(dp(16), dp(16), dp(16), dp(16));
        LinearLayout.LayoutParams heroLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        heroLp.bottomMargin = dp(12);
        hero.setLayoutParams(heroLp);

        GradientDrawable heroBg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{Color.parseColor("#112238"), Color.parseColor("#0D1320"), Color.parseColor("#1B1230")}
        );
        heroBg.setCornerRadius(dp(18));
        heroBg.setStroke(dp(1), Color.parseColor("#38BDF8"));
        hero.setBackground(heroBg);

        TextView title = new TextView(this);
        title.setText("CROSSHAIR STUDIO");
        title.setTextColor(Color.WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        hero.addView(title);

        tvStatus = new TextView(this);
        tvStatus.setTextColor(Color.parseColor("#93C5FD"));
        tvStatus.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tvStatus.setPadding(0, dp(4), 0, dp(12));
        hero.addView(tvStatus);

        // Live Preview Box
        FrameLayout previewFrame = new FrameLayout(this);
        LinearLayout.LayoutParams pfLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(164));
        previewFrame.setLayoutParams(pfLp);

        GradientDrawable pfBg = new GradientDrawable();
        pfBg.setCornerRadius(dp(14));
        pfBg.setColor(Color.parseColor("#06090F"));
        pfBg.setStroke(dp(1), Color.parseColor("#1E293B"));
        previewFrame.setBackground(pfBg);

        previewView = new LivePreviewView(this);
        previewFrame.addView(previewView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        tvPresetBadge = new TextView(this);
        tvPresetBadge.setTextColor(Color.parseColor("#38BDF8"));
        tvPresetBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        tvPresetBadge.setTypeface(Typeface.DEFAULT_BOLD);
        tvPresetBadge.setPadding(dp(10), dp(6), dp(10), dp(6));
        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setCornerRadius(dp(8));
        badgeBg.setColor(Color.parseColor("#CC0F172A"));
        tvPresetBadge.setBackground(badgeBg);
        FrameLayout.LayoutParams bLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bLp.gravity = Gravity.TOP | Gravity.START;
        bLp.setMargins(dp(10), dp(10), 0, 0);
        previewFrame.addView(tvPresetBadge, bLp);

        hero.addView(previewFrame);

        // Nudge X/Y Row
        LinearLayout nudgeRow = new LinearLayout(this);
        nudgeRow.setOrientation(LinearLayout.HORIZONTAL);
        nudgeRow.setPadding(0, dp(10), 0, 0);
        nudgeRow.addView(makeNudgeBtn("X-", -2, 0));
        nudgeRow.addView(makeNudgeBtn("X+", 2, 0));
        nudgeRow.addView(makeNudgeBtn("Y-", 0, -2));
        nudgeRow.addView(makeNudgeBtn("Y+", 0, 2));

        Button btnCenter = makeActionBtn("กึ่งกลาง", "#1E293B", "#F8FAFC");
        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(0, dp(36), 1f);
        cLp.leftMargin = dp(6);
        btnCenter.setLayoutParams(cLp);
        btnCenter.setOnClickListener(v -> {
            PrefsHelper.resetOffset(this);
            rebuildSlidersOnly();
            refreshUi();
            syncService();
        });
        nudgeRow.addView(btnCenter);
        hero.addView(nudgeRow);

        root.addView(hero);

        // Card 1: Presets A / B / C
        LinearLayout cardPreset = makeCard("#38BDF8");
        cardPreset.addView(makeLabel("พรีเซ็ตเป้าเล็ง (A / B / C)"));
        LinearLayout presetRow = new LinearLayout(this);
        presetRow.setOrientation(LinearLayout.HORIZONTAL);
        String[] presetLabels = {"PRESET A", "PRESET B", "PRESET C"};
        for (int i = 0; i < 3; i++) {
            final int slot = i;
            Button btn = makeActionBtn(presetLabels[i], "#172033", "#E2E8F0");
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(44), 1f);
            if (i > 0) lp.leftMargin = dp(8);
            btn.setLayoutParams(lp);
            btn.setOnClickListener(v -> {
                PrefsHelper.setActivePreset(this, slot);
                rebuildSlidersOnly();
                refreshUi();
                syncService();
            });
            presetBtns[i] = btn;
            presetRow.addView(btn);
        }
        cardPreset.addView(presetRow);
        root.addView(cardPreset);

        // Card 2: Power & Locks
        LinearLayout cardPower = makeCard("#22C55E");
        Button btnPerm = makeActionBtn("เปิดสิทธิ์แสดงทับแอปอื่น (Overlay)", "#0F2942", "#7DD3FC");
        btnPerm.setOnClickListener(v -> openOverlaySettings());
        cardPower.addView(btnPerm);

        swOverlay = makeSwitch("เปิดเป้าเล็งบนหน้าจอ");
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

        swBubble = makeSwitch("แสดง Dock ปุ่มลอยพับได้");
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

        // Card 3: Style & Color
        LinearLayout cardStyle = makeCard("#A855F7");
        cardStyle.addView(makeLabel("ทรงเป้าเล็ง"));
        LinearLayout styleRow = new LinearLayout(this);
        styleRow.setOrientation(LinearLayout.HORIZONTAL);
        styleBtns[0] = addStyleBtn(styleRow, "จุด", PrefsHelper.STYLE_DOT);
        styleBtns[1] = addStyleBtn(styleRow, "กากบาท", PrefsHelper.STYLE_CROSS);
        styleBtns[2] = addStyleBtn(styleRow, "วงแหวน", PrefsHelper.STYLE_RING);
        styleBtns[3] = addStyleBtn(styleRow, "ผสม", PrefsHelper.STYLE_DOT_RING);
        cardStyle.addView(styleRow);

        cardStyle.addView(makeLabel("สีเป้าเล็ง"));
        LinearLayout colorRow = new LinearLayout(this);
        colorRow.setOrientation(LinearLayout.HORIZONTAL);
        int[] colors = {
                Color.parseColor("#22C55E"),
                Color.parseColor("#EF4444"),
                Color.parseColor("#06B6D4"),
                Color.parseColor("#FACC15"),
                Color.WHITE,
                Color.parseColor("#EC4899")
        };
        for (int i = 0; i < colors.length; i++) {
            final int col = colors[i];
            Button swatch = new Button(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(38), 1f);
            if (i > 0) lp.leftMargin = dp(6);
            swatch.setLayoutParams(lp);
            GradientDrawable swBg = new GradientDrawable();
            swBg.setCornerRadius(dp(10));
            swBg.setColor(col);
            swBg.setStroke(dp(2), Color.parseColor("#334155"));
            swatch.setBackground(swBg);
            swatch.setOnClickListener(v -> {
                PrefsHelper.setColor(this, col);
                refreshUi();
                syncService();
            });
            colorRow.addView(swatch);
        }
        cardStyle.addView(colorRow);
        root.addView(cardStyle);

        // Card 4: Sliders
        LinearLayout slidersContainer = makeCard("#F59E0B");
        slidersContainer.setTag("sliders_card");
        root.addView(slidersContainer);
        populateSliders(slidersContainer);
    }

    private void rebuildSlidersOnly() {
        View found = root.findViewWithTag("sliders_card");
        if (found instanceof LinearLayout) {
            LinearLayout card = (LinearLayout) found;
            card.removeAllViews();
            populateSliders(card);
        }
    }

    private void populateSliders(LinearLayout card) {
        card.addView(makeLabel("ปรับสัดส่วนและตำแหน่ง"));
        addSlider(card, "ขนาดรวม (dp)", 8, 80, PrefsHelper.getSizeDp(this), v -> PrefsHelper.setSizeDp(this, v));
        addSlider(card, "ความหนาเส้น (dp)", 1, 8, PrefsHelper.getThicknessDp(this), v -> PrefsHelper.setThicknessDp(this, v));
        addSlider(card, "ระยะห่างจุดกลาง Gap (dp)", 0, 24, PrefsHelper.getGapDp(this), v -> PrefsHelper.setGapDp(this, v));
        addSlider(card, "ความยาวเส้น (dp)", 2, 40, PrefsHelper.getLengthDp(this), v -> PrefsHelper.setLengthDp(this, v));
        addSlider(card, "ความโปร่งใส", 30, 255, PrefsHelper.getAlpha(this), v -> PrefsHelper.setAlpha(this, v));
        addSlider(card, "เลื่อนแกน X (dp)", -120, 120, PrefsHelper.getOffsetX(this), v -> PrefsHelper.setOffsetX(this, v));
        addSlider(card, "เลื่อนแกน Y (dp)", -120, 120, PrefsHelper.getOffsetY(this), v -> PrefsHelper.setOffsetY(this, v));
    }

    private Button makeNudgeBtn(String label, int dx, int dy) {
        Button b = makeActionBtn(label, "#172033", "#38BDF8");
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(36), 1f);
        if (label.startsWith("X+") || label.startsWith("Y")) lp.leftMargin = dp(6);
        b.setLayoutParams(lp);
        b.setOnClickListener(v -> {
            if (dx != 0) PrefsHelper.setOffsetX(this, clamp(PrefsHelper.getOffsetX(this) + dx, -120, 120));
            if (dy != 0) PrefsHelper.setOffsetY(this, clamp(PrefsHelper.getOffsetY(this) + dy, -120, 120));
            rebuildSlidersOnly();
            refreshUi();
            syncService();
        });
        return b;
    }

    private int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }

    private Button addStyleBtn(LinearLayout row, String label, int style) {
        Button b = makeActionBtn(label, "#172033", "#E2E8F0");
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

    private void addSlider(LinearLayout parent, String label, int min, int max, int current, IntConsumer setter) {
        TextView tv = new TextView(this);
        tv.setText(label + ": " + current);
        tv.setTextColor(Color.parseColor("#CBD5E1"));
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tv.setPadding(0, dp(8), 0, dp(2));
        parent.addView(tv);

        SeekBar sb = new SeekBar(this);
        sb.setMax(max - min);
        sb.setProgress(clamp(current - min, 0, max - min));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int val = min + progress;
                tv.setText(label + ": " + val);
                if (fromUser) {
                    setter.accept(val);
                    previewView.invalidate();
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

        tvStatus.setText("Overlay: " + (hasPerm ? "พร้อมใช้งาน" : "รอเปิดสิทธิ์")
                + "  •  Preset " + slotChar
                + (PrefsHelper.isCrosshairLocked(this) ? "  •  LOCKED" : ""));
        tvPresetBadge.setText("LIVE PREVIEW · P-" + slotChar);

        for (int i = 0; i < 3; i++) {
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(dp(12));
            if (i == active) {
                bg.setColor(Color.parseColor("#0284C7"));
                bg.setStroke(dp(2), Color.parseColor("#7DD3FC"));
            } else {
                bg.setColor(Color.parseColor("#172033"));
                bg.setStroke(dp(1), Color.parseColor("#2A3954"));
            }
            presetBtns[i].setBackground(bg);
        }

        int curStyle = PrefsHelper.getStyle(this);
        for (int i = 0; i < 4; i++) {
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(dp(10));
            bg.setColor(i == curStyle ? Color.parseColor("#7E22CE") : Color.parseColor("#172033"));
            bg.setStroke(dp(i == curStyle ? 2 : 1),
                    i == curStyle ? Color.parseColor("#E9D5FF") : Color.parseColor("#2A3954"));
            styleBtns[i].setBackground(bg);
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

    private LinearLayout makeCard(String accentHex) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14), dp(14), dp(14), dp(14));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(12);
        card.setLayoutParams(lp);

        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(16));
        bg.setColor(Color.parseColor("#101724"));
        bg.setStroke(dp(1), Color.parseColor(accentHex));
        card.setBackground(bg);
        return card;
    }

    private TextView makeLabel(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(Color.parseColor("#F8FAFC"));
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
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
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(10));
        bg.setColor(Color.parseColor(bgHex));
        btn.setBackground(bg);
        btn.setPadding(dp(10), dp(10), dp(10), dp(10));
        return btn;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private static class LivePreviewView extends View {
        private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        LivePreviewView(android.content.Context context) {
            super(context);
            gridPaint.setColor(Color.parseColor("#162033"));
            gridPaint.setStrokeWidth(1f);
        }

        private float dp(float v) {
            return v * getResources().getDisplayMetrics().density;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            float step = dp(18);
            for (float x = 0; x < w; x += step) canvas.drawLine(x, 0, x, h, gridPaint);
            for (float y = 0; y < h; y += step) canvas.drawLine(0, y, w, y, gridPaint);

            android.content.Context ctx = getContext();
            int style = PrefsHelper.getStyle(ctx);
            int color = PrefsHelper.getColor(ctx);
            int alpha = Math.max(30, Math.min(255, PrefsHelper.getAlpha(ctx)));
            float thickness = dp(Math.max(1f, PrefsHelper.getThicknessDp(ctx)));
            float size = dp(Math.max(6f, PrefsHelper.getSizeDp(ctx)));
            float gap = dp(Math.max(0f, PrefsHelper.getGapDp(ctx)));
            float length = dp(Math.max(2f, PrefsHelper.getLengthDp(ctx)));

            float cx = w / 2f + dp(PrefsHelper.getOffsetX(ctx)) * 0.45f;
            float cy = h / 2f + dp(PrefsHelper.getOffsetY(ctx)) * 0.45f;

            paint.setColor(Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color)));
            paint.setStrokeWidth(thickness);
            paint.setStrokeCap(Paint.Cap.ROUND);

            if (style == PrefsHelper.STYLE_DOT || style == PrefsHelper.STYLE_DOT_RING) {
                paint.setStyle(Paint.Style.FILL);
                canvas.drawCircle(cx, cy, Math.max(thickness * 0.8f, dp(2f)), paint);
            }
            if (style == PrefsHelper.STYLE_CROSS || style == PrefsHelper.STYLE_DOT_RING) {
                paint.setStyle(Paint.Style.STROKE);
                float start = gap;
                float end = Math.max(start + dp(2f), Math.min(size / 2f, start + length));
                canvas.drawLine(cx - end, cy, cx - start, cy, paint);
                canvas.drawLine(cx + start, cy, cx + end, cy, paint);
                canvas.drawLine(cx, cy - end, cx, cy - start, paint);
                canvas.drawLine(cx, cy + start, cx, cy + end, paint);
            }
            if (style == PrefsHelper.STYLE_RING || style == PrefsHelper.STYLE_DOT_RING) {
                paint.setStyle(Paint.Style.STROKE);
                canvas.drawCircle(cx, cy, Math.max(dp(4f), size / 2f), paint);
            }
        }
    }
}
