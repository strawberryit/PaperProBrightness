package com.everythingis.molru.brightness;

import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;

public class ColorTempController {

    private static final int MAX_LEVEL = 10;
    private static final int SEGMENTS = 10;
    private static final long DEBOUNCE_MS = 150;
    private static final String COLOR_TEMP_PATH =
            "/sys/devices/platform/imx-i2c.1/i2c-1/1-0038/backlight/lm3630a_led/color";
    private static final String PREF_KEY = "color_temp_level";

    private final SharedPreferences prefs;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable pendingApply;
    private int level;

    public ColorTempController(SharedPreferences prefs) {
        this.prefs = prefs;
        this.level = readLevel();
    }

    private int readLevel() {
        String result = RootCommandHelper.executeForResult("cat " + COLOR_TEMP_PATH);
        if (result != null) {
            try {
                int value = Integer.parseInt(result);
                return Math.max(0, Math.min(MAX_LEVEL, value));
            } catch (NumberFormatException ignored) {}
        }
        return prefs.getInt(PREF_KEY, MAX_LEVEL / 2);
    }

    public int getSegments() {
        return SEGMENTS;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = Math.max(0, Math.min(MAX_LEVEL, level));
        applyDebounced();
    }

    public void increment() {
        if (level < MAX_LEVEL) {
            level++;
            applyNow();
        }
    }

    public void decrement() {
        if (level > 0) {
            level--;
            applyNow();
        }
    }

    private void applyDebounced() {
        if (pendingApply != null) {
            handler.removeCallbacks(pendingApply);
        }
        pendingApply = () -> {
            pendingApply = null;
            applyNow();
        };
        handler.postDelayed(pendingApply, DEBOUNCE_MS);
    }

    private void applyNow() {
        if (pendingApply != null) {
            handler.removeCallbacks(pendingApply);
            pendingApply = null;
        }
        prefs.edit().putInt(PREF_KEY, level).apply();
        RootCommandHelper.executeAsync("echo " + level + " > " + COLOR_TEMP_PATH);
    }
}
