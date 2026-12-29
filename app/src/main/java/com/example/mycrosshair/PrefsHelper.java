package com.example.mycrosshair;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;

public class PrefsHelper {
    private static final String PREF_NAME = "crosshair_prefs";

    public static final int STYLE_DOT = 0;
    public static final int STYLE_CROSS = 1;
    public static final int STYLE_RING = 2;
    public static final int STYLE_DOT_RING = 3;

    public static SharedPreferences prefs(Context ctx) {
        return ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static int getStyle(Context ctx) {
        return prefs(ctx).getInt("style", STYLE_DOT_RING);
    }

    public static void setStyle(Context ctx, int v) {
        prefs(ctx).edit().putInt("style", v).apply();
    }

    public static int getColor(Context ctx) {
        return prefs(ctx).getInt("color", Color.parseColor("#00F5D4"));
    }

    public static void setColor(Context ctx, int color) {
        prefs(ctx).edit().putInt("color", color).apply();
    }

    public static int getSizeDp(Context ctx) {
        return prefs(ctx).getInt("size_dp", 22);
    }

    public static void setSizeDp(Context ctx, int v) {
        prefs(ctx).edit().putInt("size_dp", Math.max(6, Math.min(80, v))).apply();
    }

    public static int getThicknessDp(Context ctx) {
        return prefs(ctx).getInt("thick_dp", 2);
    }

    public static void setThicknessDp(Context ctx, int v) {
        prefs(ctx).edit().putInt("thick_dp", Math.max(1, Math.min(8, v))).apply();
    }

    public static int getAlpha(Context ctx) {
        return prefs(ctx).getInt("alpha", 235);
    }

    public static void setAlpha(Context ctx, int v) {
        prefs(ctx).edit().putInt("alpha", Math.max(30, Math.min(255, v))).apply();
    }

    public static int getOffsetX(Context ctx) {
        return prefs(ctx).getInt("offset_x", 0);
    }

    public static void setOffsetX(Context ctx, int v) {
        prefs(ctx).edit().putInt("offset_x", v).apply();
    }

    public static int getOffsetY(Context ctx) {
        return prefs(ctx).getInt("offset_y", 0);
    }

    public static void setOffsetY(Context ctx, int v) {
        prefs(ctx).edit().putInt("offset_y", v).apply();
    }

    public static boolean isOverlayEnabled(Context ctx) {
        return prefs(ctx).getBoolean("overlay_enabled", false);
    }

    public static void setOverlayEnabled(Context ctx, boolean v) {
        prefs(ctx).edit().putBoolean("overlay_enabled", v).apply();
    }

    public static boolean isBubbleEnabled(Context ctx) {
        return prefs(ctx).getBoolean("bubble_enabled", true);
    }

    public static void setBubbleEnabled(Context ctx, boolean v) {
        prefs(ctx).edit().putBoolean("bubble_enabled", v).apply();
    }

    public static int getBubbleX(Context ctx) {
        return prefs(ctx).getInt("bubble_x", 40);
    }

    public static void setBubbleX(Context ctx, int v) {
        prefs(ctx).edit().putInt("bubble_x", v).apply();
    }

    public static int getBubbleY(Context ctx) {
        return prefs(ctx).getInt("bubble_y", 260);
    }

    public static void setBubbleY(Context ctx, int v) {
        prefs(ctx).edit().putInt("bubble_y", v).apply();
    }
}
