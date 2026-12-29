package com.example.mycrosshair2; // ปรับให้ตรงกับ package จริงของโปรเจกต์

import android.content.Context;
import android.content.SharedPreferences;

public class PrefsHelper {
    public static final String PREFS_NAME = "crosshair_prefs_v15";
    public static final String ACTION_REFRESH = "com.example.mycrosshair2.ACTION_REFRESH";

    // คีย์หลัก
    public static final String KEY_OVERLAY_ENABLED = "overlay_enabled";
    public static final String KEY_LOCK_POSITION = "lock_position";
    public static final String KEY_SNAP_TO_EDGE = "snap_to_edge";
    public static final String KEY_AUTO_HIDE = "auto_hide";
    public static final String KEY_ACTIVE_PRESET = "active_preset"; // 0, 1, 2

    // คีย์ค่าเป้า (ต่อ preset ใช้ prefix เช่น preset_0_)
    public static final String KEY_COLOR_HEX = "color_hex";
    public static final String KEY_CENTER_DOT_COLOR = "center_dot_color";
    public static final String KEY_SIZE_DP = "size_dp";
    public static final String KEY_THICKNESS_DP = "thickness_dp";
    public static final String KEY_OFFSET_X_DP = "offset_x_dp";
    public static final String KEY_OFFSET_Y_DP = "offset_y_dp";
    public static final String KEY_SHADOW_ENABLED = "shadow_enabled";
    public static final String KEY_DYNAMIC_ENABLED = "dynamic_enabled";

    private final SharedPreferences prefs;

    public PrefsHelper(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public int getActivePreset() {
        return prefs.getInt(KEY_ACTIVE_PRESET, 0);
    }

    public void setActivePreset(int slot) {
        prefs.edit().putInt(KEY_ACTIVE_PRESET, clampPreset(slot)).apply();
    }

    private String pKey(String base) {
        return "preset_" + getActivePreset() + "_" + base;
    }

    public String getColorHex() {
        return prefs.getString(pKey(KEY_COLOR_HEX), "#00FF88");
    }

    public void setColorHex(String hex) {
        prefs.edit().putString(pKey(KEY_COLOR_HEX), hex).apply();
    }

    public String getCenterDotColor() {
        return prefs.getString(pKey(KEY_CENTER_DOT_COLOR), "#FFFFFF");
    }

    public void setCenterDotColor(String hex) {
        prefs.edit().putString(pKey(KEY_CENTER_DOT_COLOR), hex).apply();
    }

    public int getOffsetX() {
        return prefs.getInt(pKey(KEY_OFFSET_X_DP), 0);
    }

    public void setOffsetX(int dp) {
        prefs.edit().putInt(pKey(KEY_OFFSET_X_DP), dp).apply();
    }

    public int getOffsetY() {
        return prefs.getInt(pKey(KEY_OFFSET_Y_DP), 0);
    }

    public void setOffsetY(int dp) {
        prefs.edit().putInt(pKey(KEY_OFFSET_Y_DP), dp).apply();
    }

    public boolean isLocked() {
        return prefs.getBoolean(KEY_LOCK_POSITION, false);
    }

    public void setLocked(boolean locked) {
        prefs.edit().putBoolean(KEY_LOCK_POSITION, locked).apply();
    }

    public boolean isSnapToEdge() {
        return prefs.getBoolean(KEY_SNAP_TO_EDGE, true);
    }

    public void setSnapToEdge(boolean enabled) {
        prefs.edit().putBoolean(KEY_SNAP_TO_EDGE, enabled).apply();
    }

    public boolean isAutoHide() {
        return prefs.getBoolean(KEY_AUTO_HIDE, true);
    }

    public void setAutoHide(boolean enabled) {
        prefs.edit().putBoolean(KEY_AUTO_HIDE, enabled).apply();
    }

    public boolean isShadowEnabled() {
        return prefs.getBoolean(pKey(KEY_SHADOW_ENABLED), true);
    }

    public void setShadowEnabled(boolean enabled) {
        prefs.edit().putBoolean(pKey(KEY_SHADOW_ENABLED), enabled).apply();
    }

    public boolean isDynamicEnabled() {
        return prefs.getBoolean(pKey(KEY_DYNAMIC_ENABLED), false);
    }

    public void setDynamicEnabled(boolean enabled) {
        prefs.edit().putBoolean(pKey(KEY_DYNAMIC_ENABLED), enabled).apply();
    }

    private int clampPreset(int slot) {
        if (slot < 0) return 0;
        if (slot > 2) return 2;
        return slot;
    }
}
