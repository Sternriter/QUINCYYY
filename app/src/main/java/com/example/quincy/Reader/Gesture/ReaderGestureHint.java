package com.example.quincy.Reader.Gesture;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

public class ReaderGestureHint {

    private final TextView hint;

    public ReaderGestureHint(Activity activity) {

        hint = new TextView(activity);

        hint.setText(
                "Geser ke atas dan lepaskan untuk lanjut ke chapter selanjutnya"
        );

        hint.setTextColor(Color.WHITE);
        hint.setTextSize(14);
        hint.setGravity(Gravity.CENTER);
        hint.setPadding(20, 14, 20, 14);

        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.parseColor("#DD222222"));
        background.setCornerRadius(24);

        hint.setBackground(background);
        hint.setElevation(8);
        hint.setVisibility(View.GONE);

        FrameLayout content = activity.findViewById(
                android.R.id.content
        );

        FrameLayout.LayoutParams params =
                new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                        Gravity.CENTER
                );

        params.leftMargin = 24;
        params.rightMargin = 24;

        content.addView(hint, params);
    }

    public void show() {

        if (hint.getVisibility() == View.VISIBLE) return;

        hint.setVisibility(View.VISIBLE);
        hint.setAlpha(0f);

        hint.animate()
                .alpha(1f)
                .setDuration(150)
                .start();
    }

    public void hide() {

        hint.animate()
                .alpha(0f)
                .setDuration(150)
                .withEndAction(() -> {
                    hint.setVisibility(View.GONE);
                    hint.setAlpha(1f);
                })
                .start();
    }
}
