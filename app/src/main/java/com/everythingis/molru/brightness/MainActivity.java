package com.everythingis.molru.brightness;

import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.LinearLayout;
import android.widget.Toast;

public class MainActivity extends android.app.Activity {

    private BrightnessController brightness;
    private ColorTempController colorTemp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setFinishOnTouchOutside(true);
        setContentView(R.layout.activity_main);

        if (!checkWriteSettingsPermission()) {
            return;
        }

        checkRootAccess();

        brightness = new BrightnessController(getContentResolver());
        colorTemp = new ColorTempController(
                getSharedPreferences("brightness_prefs", MODE_PRIVATE));

        LinearLayout brightnessBar = findViewById(R.id.brightness_bar_container);
        LinearLayout colorTempBar = findViewById(R.id.color_temp_bar_container);

        setupPanel(brightnessBar, brightness,
                R.id.btn_brightness_plus, R.id.btn_brightness_minus);
        setupPanel(colorTempBar, colorTemp,
                R.id.btn_color_temp_plus, R.id.btn_color_temp_minus);

        findViewById(R.id.btn_close).setOnClickListener(v -> finish());
    }

    private void setupPanel(LinearLayout bar, BrightnessController ctrl,
                            int plusId, int minusId) {
        int segments = ctrl.getSegments();
        SegmentBarHelper.initSegments(this, bar, segments);
        SegmentBarHelper.updateDisplay(bar, segments, ctrl.getLevel());

        SegmentBarHelper.setupTouch(bar, segments, level -> {
            ctrl.setLevel(level);
            SegmentBarHelper.updateDisplay(bar, segments, ctrl.getLevel());
        });

        findViewById(plusId).setOnClickListener(v -> {
            ctrl.increment();
            SegmentBarHelper.updateDisplay(bar, segments, ctrl.getLevel());
        });

        findViewById(minusId).setOnClickListener(v -> {
            ctrl.decrement();
            SegmentBarHelper.updateDisplay(bar, segments, ctrl.getLevel());
        });
    }

    private void setupPanel(LinearLayout bar, ColorTempController ctrl,
                            int plusId, int minusId) {
        int segments = ctrl.getSegments();
        SegmentBarHelper.initSegments(this, bar, segments);
        SegmentBarHelper.updateDisplay(bar, segments, ctrl.getLevel());

        SegmentBarHelper.setupTouch(bar, segments, level -> {
            ctrl.setLevel(level);
            SegmentBarHelper.updateDisplay(bar, segments, ctrl.getLevel());
        });

        findViewById(plusId).setOnClickListener(v -> {
            ctrl.increment();
            SegmentBarHelper.updateDisplay(bar, segments, ctrl.getLevel());
        });

        findViewById(minusId).setOnClickListener(v -> {
            ctrl.decrement();
            SegmentBarHelper.updateDisplay(bar, segments, ctrl.getLevel());
        });
    }

    private void checkRootAccess() {
        new Thread(() -> {
            boolean hasRoot = RootCommandHelper.checkRoot();
            if (!hasRoot) {
                runOnUiThread(() ->
                    Toast.makeText(this,
                        "루트 권한을 얻을 수 없습니다. 색온도 조절이 불가합니다.",
                        Toast.LENGTH_LONG).show()
                );
            }
        }).start();
    }

    private boolean checkWriteSettingsPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!Settings.System.canWrite(this)) {
                Toast.makeText(this, "설정 변경 권한이 필요합니다",
                        Toast.LENGTH_LONG).show();
                Intent intent = new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS);
                intent.setData(Uri.parse("package:" + getPackageName()));
                startActivity(intent);
                finish();
                return false;
            }
        }
        return true;
    }
}
