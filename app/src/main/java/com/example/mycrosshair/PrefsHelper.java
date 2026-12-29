package com.example.mycrosshair;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;

public class PrefsHelper {
    private static final String PREFS_NAME = "mycrosshair_prefs_v2";

    public static final int STYLE_DOT = 0;
    public static final int STYLE_CROSS = 1;
    public static final int STYLE_RING = 2;
    public static final int STYLE_DOT_RING = 3;

    public static final int PRESET_A = 0;
    public static final int PRESET_B = 1;
    public static final int PRESET_C = 2;

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static int getActivePreset(Context context) {
        return prefs(context).getInt("active_preset", PRESET_A);
    }

    public static void setActivePreset(Context context, int slot) {
        prefs(context).edit().putInt("active_preset", clampSlot(slot)).apply();
    }

    private static int clampSlot(int slot) {
        return (slot < PRESET_A || slot > PRESET_C) ? PRESET_A : slot;
    }

    private static String key(Context context, String name) {
        return "p" + getActivePreset(context) + "_" + name;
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

    public static boolean isCrosshairLocked(Context context) {
        return prefs(context).getBoolean(key(context, "locked"), false);
    }

    public static void setCrosshairLocked(Context context, boolean locked) {
        prefs(context).edit().putBoolean(key(context, "locked"), locked).apply();
    }

    public static boolean isBubbleLocked(Context context) {
        return prefs(context).getBoolean("bubble_locked", false);
    }

    public static void setBubbleLocked(Context context, boolean locked) {
        prefs(context).edit().putBoolean("bubble_locked", locked).apply();
    }

    public static boolean isQuickHidden(Context context) {
        return prefs(context).getBoolean("quick_hidden", false);
    }

    public static void setQuickHidden(Context context, boolean hidden) {
        prefs(context).edit().putBoolean("quick_hidden", hidden).apply();
    }

    public static int getStyle(Context context) {
        return prefs(context).getInt(key(context, "style"), STYLE_CROSS);
    }

    public static void setStyle(Context context, int style) {
        prefs(context).edit().putInt(key(context, "style"), style).apply();
    }

    public static int getColor(Context context) {
        return prefs(context).getInt(key(context, "color"), Color.GREEN);
    }

    public static void setColor(Context context, int color) {
        prefs(context).edit().putInt(key(context, "color"), color).apply();
    }

    public static int getSizeDp(Context context) {
        return prefs(context).getInt(key(context, "size_dp"), 24);
    }

    public static void setSizeDp(Context context, int sizeDp) {
        prefs(context).edit().putInt(key(context, "size_dp"), sizeDp).apply();
    }

    public static int getThicknessDp(Context context) {
        return prefs(context).getInt(key(context, "thickness_dp"), 2);
    }

    public static void setThicknessDp(Context context, int thicknessDp) {
        prefs(context).edit().putInt(key(context, "thickness_dp"), thicknessDp).apply();
    }

    public static int getGapDp(Context context) {
        return prefs(context).getInt(key(context, "gap_dp"), 6);
    }

    public static void setGapDp(Context context, int gapDp) {
        prefs(context).edit().putInt(key(context, "gap_dp"), gapDp).apply();
    }

    public static int getLengthDp(Context context) {
        return prefs(context).getInt(key(context, "length_dp"), 12);
    }

    public static void setLengthDp(Context context, int lengthDp) {
        prefs(context).edit().putInt(key(context, "length_dp"), lengthDp).apply();
    }

    public static int getAlpha(Context context) {
        return prefs(context).getInt(key(context, "alpha"), 255);
    }

    public static void setAlpha(Context context, int alpha) {
        prefs(context).edit().putInt(key(context, "alpha"), alpha).apply();
    }

    public static int getOffsetX(Context context) {
        return prefs(context).getInt(key(context, "offset_x"), 0);
    }

    public static void setOffsetX(Context context, int offsetX) {
        prefs(context).edit().putInt(key(context, "offset_x"), offsetX).apply();
    }

    public static int getOffsetY(Context context) {
        return prefs(context).getInt(key(context, "offset_y"), 0);
    }

    public static void setOffsetY(Context context, int offsetY) {
        prefs(context).edit().putInt(key(context, "offset_y"), offsetY).apply();
    }

    public static void resetOffset(Context context) {
        prefs(context).edit()
                .putInt(key(context, "offset_x"), 0)
                .putInt(key(context, "offset_y"), 0)
                .apply();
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
