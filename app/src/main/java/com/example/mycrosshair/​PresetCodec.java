package com.example.mycrosshair;

import android.content.Context;
import android.graphics.Color;

public final class PresetCodec {
    private PresetCodec() {}

    // Format: CS3|slot|style|colorHex|alpha|size|thick|gap|len|ox|oy
    public static String exportActive(Context ctx) {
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

    public static boolean importToActive(Context ctx, String raw) {
        if (raw == null) return false;
        String[] p = raw.trim().split("\\|");
        if (p.length != 11 || !"CS3".equals(p[0])) return false;

        try {
            int style = clamp(Integer.parseInt(p[2]), PrefsHelper.STYLE_DOT, PrefsHelper.STYLE_DOT_RING);
            int color = Color.parseColor(p[3]);
            int alpha = clamp(Integer.parseInt(p[4]), 30, 255);
            int size = clamp(Integer.parseInt(p[5]), 8, 80);
            int thick = clamp(Integer.parseInt(p[6]), 1, 8);
            int gap = clamp(Integer.parseInt(p[7]), 0, 24);
            int len = clamp(Integer.parseInt(p[8]), 2, 40);
            int ox = clamp(Integer.parseInt(p[9]), -120, 120);
            int oy = clamp(Integer.parseInt(p[10]), -120, 120);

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

    public static void resetActiveSlot(Context ctx) {
        PrefsHelper.setStyle(ctx, PrefsHelper.STYLE_CROSS);
        PrefsHelper.setColor(ctx, Color.parseColor("#22D3EE"));
        PrefsHelper.setAlpha(ctx, 230);
        PrefsHelper.setSizeDp(ctx, 28);
        PrefsHelper.setThicknessDp(ctx, 2);
        PrefsHelper.setGapDp(ctx, 6);
        PrefsHelper.setLengthDp(ctx, 10);
        PrefsHelper.resetOffset(ctx);
    }

    private static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }
}
