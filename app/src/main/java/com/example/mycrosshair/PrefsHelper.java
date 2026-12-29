package com.example.mycrosshair;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;

public class PrefsHelper {
    private static final String PREFS_NAME = "mycrosshair_prefs";

    public static final int STYLE_DOT = 0;
    public static final int STYLE_CROSS = 1;
    public static final int STYLE_RING = 2;
    public static final int STYLE_DOT_RING = 3;

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static boolean isOverlayEnabled(Context context) {
        return prefs(context).getBoolean("overlay_enabled", false);
    }

    public static void setOverlayEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean("overlay_enabled", enabled).apply();
    }

    public static boolean isBubbleEnabled(Context context) {
        return prefs(context).getBoolean("bubble_enabled", true);
    }

    public static void setBubbleEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean("bubble_enabled", enabled).apply();
    }

    public static int getStyle(Context context) {
        return prefs(context).getInt("style", STYLE_CROSS);
    }

    public static void setStyle(Context context, int style) {
        prefs(context).edit().putInt("style", style).apply();
    }

    public static int getColor(Context context) {
        return prefs(context).getInt("color", Color.GREEN);
    }

    public static void setColor(Context context, int color) {
        prefs(context).edit().putInt("color", color).apply();
    }

    public static int getSizeDp(Context context) {
        return prefs(context).getInt("size_dp", 24);
    }

    public static void setSizeDp(Context context, int sizeDp) {
        prefs(context).edit().putInt("size_dp", sizeDp).apply();
    }

    public static int getThicknessDp(Context context) {
        return prefs(context).getInt("thickness_dp", 2);
    }

    public static void setThicknessDp(Context context, int thicknessDp) {
        prefs(context).edit().putInt("thickness_dp", thicknessDp).apply();
    }

    public static int getAlpha(Context context) {
        return prefs(context).getInt("alpha", 255);
    }

    public static void setAlpha(Context context, int alpha) {
        prefs(context).edit().putInt("alpha", alpha).apply();
    }

    public static int getOffsetX(Context context) {
        return prefs(context).getInt("offset_x", 0);
    }

    public static void setOffsetX(Context context, int offsetX) {
        prefs(context).edit().putInt("offset_x", offsetX).apply();
    }

    public static int getOffsetY(Context context) {
        return prefs(context).getInt("offset_y", 0);
    }

    public static void setOffsetY(Context context, int offsetY) {
        prefs(context).edit().putInt("offset_y", offsetY).apply();
    }

    public static int getBubbleX(Context context) {
        return prefs(context).getInt("bubble_x", 0);
    }

    public static void setBubbleX(Context context, int bubbleX) {
        prefs(context).edit().putInt("bubble_x", bubbleX).apply();
    }

    public static int getBubbleY(Context context) {
        return prefs(context).getInt("bubble_y", 200);
    }

    public static void setBubbleY(Context context, int bubbleY) {
        prefs(context).edit().putInt("bubble_y", bubbleY).apply();
    }
}
