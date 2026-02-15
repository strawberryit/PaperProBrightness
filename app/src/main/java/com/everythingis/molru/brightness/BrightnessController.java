package com.everythingis.molru.brightness;

import android.content.ContentResolver;
import android.provider.Settings;

public class BrightnessController {

    private static final int MAX_BRIGHTNESS = 255;
    private static final int SEGMENTS = 15;

    private final ContentResolver resolver;
    private int level;

    public BrightnessController(ContentResolver resolver) {
        this.resolver = resolver;
        this.level = readLevel();
    }

    public int getSegments() {
        return SEGMENTS;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = Math.max(0, Math.min(SEGMENTS, level));
        apply();
    }

    public void increment() {
        if (level < SEGMENTS) {
            level++;
            apply();
        }
    }

    public void decrement() {
        if (level > 0) {
            level--;
            apply();
        }
    }

    private int readLevel() {
        try {
            int brightness = Settings.System.getInt(resolver, Settings.System.SCREEN_BRIGHTNESS);
            return Math.round((float) brightness / MAX_BRIGHTNESS * SEGMENTS);
        } catch (Settings.SettingNotFoundException e) {
            return SEGMENTS / 2;
        }
    }

    private void apply() {
        int value = Math.round((float) level / SEGMENTS * MAX_BRIGHTNESS);
        value = Math.max(0, Math.min(MAX_BRIGHTNESS, value));
        Settings.System.putInt(resolver, Settings.System.SCREEN_BRIGHTNESS, value);
    }
}
