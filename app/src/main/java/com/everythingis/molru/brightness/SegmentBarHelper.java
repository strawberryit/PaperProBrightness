package com.everythingis.molru.brightness;

import android.content.Context;
import android.view.MotionEvent;
import android.view.View;
import android.widget.LinearLayout;

public class SegmentBarHelper {

    public interface OnLevelChanged {
        void onChanged(int level);
    }

    public static void initSegments(Context context, LinearLayout container, int totalSegments) {
        container.removeAllViews();
        float density = context.getResources().getDisplayMetrics().density;
        int marginPx = Math.round(2 * density);
        for (int i = 0; i < totalSegments; i++) {
            View segment = new View(context);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f);
            params.setMargins(0, marginPx, 0, marginPx);
            segment.setLayoutParams(params);
            container.addView(segment);
        }
    }

    public static void updateDisplay(LinearLayout container, int totalSegments, int filledCount) {
        for (int i = 0; i < totalSegments; i++) {
            View segment = container.getChildAt(i);
            boolean filled = (totalSegments - 1 - i) < filledCount;
            segment.setBackgroundResource(
                    filled ? R.drawable.segment_filled : R.drawable.segment_empty);
        }
    }

    public static void setupTouch(LinearLayout container, int totalSegments, OnLevelChanged listener) {
        container.setOnTouchListener((v, event) -> {
            int action = event.getAction();
            if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_MOVE) {
                float y = event.getY();
                float height = v.getHeight();
                int level = Math.round((1f - y / height) * totalSegments);
                level = Math.max(0, Math.min(totalSegments, level));
                listener.onChanged(level);
            }
            return true;
        });
    }
}
