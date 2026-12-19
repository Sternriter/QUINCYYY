
package com.example.quincy.Reader.Gesture;

import android.view.MotionEvent;
import android.view.ViewConfiguration;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class ReaderGestureHelper {

    public interface OnNextChapterListener {
        void onNextChapter();
    }

    private final RecyclerView reader;
    private final ReaderGestureHint hint;
    private final OnNextChapterListener listener;

    private final float threshold;
    private final int touchSlop;

    private float startY;
    private float distance;

    private boolean dragging = false;

    public ReaderGestureHelper(
            RecyclerView reader,
            ReaderGestureHint hint,
            OnNextChapterListener listener
    ) {

        this.reader = reader;
        this.hint = hint;
        this.listener = listener;

        threshold = reader.getResources()
                .getDisplayMetrics().heightPixels * 0.25f;

        touchSlop = ViewConfiguration
                .get(reader.getContext())
                .getScaledTouchSlop();

        setupTouchListener();
    }

    private void setupTouchListener() {

        reader.addOnItemTouchListener(
                new RecyclerView.SimpleOnItemTouchListener() {

                    @Override
                    public boolean onInterceptTouchEvent(
                            @NonNull RecyclerView rv,
                            @NonNull MotionEvent event
                    ) {

                        switch (event.getActionMasked()) {

                            case MotionEvent.ACTION_DOWN:

                                startY = event.getRawY();
                                distance = 0;
                                dragging = false;

                                return false;

                            case MotionEvent.ACTION_MOVE:

                                float movement = startY - event.getRawY();

                                // Harus menarik ke atas dan sudah di halaman terakhir
                                if (movement > touchSlop
                                        && !rv.canScrollVertically(1)) {

                                    dragging = true;
                                    return true;
                                }

                                return false;

                            case MotionEvent.ACTION_UP:
                            case MotionEvent.ACTION_CANCEL:

                                dragging = false;
                                return false;
                        }

                        return false;
                    }

                    @Override
                    public void onTouchEvent(
                            @NonNull RecyclerView rv,
                            @NonNull MotionEvent event
                    ) {

                        switch (event.getActionMasked()) {

                            case MotionEvent.ACTION_MOVE:

                                distance = Math.max(
                                        0,
                                        startY - event.getRawY()
                                );

                                updateVisual();
                                break;

                            case MotionEvent.ACTION_UP:

                                finishGesture();
                                break;

                            case MotionEvent.ACTION_CANCEL:

                                reset();
                                break;
                        }
                    }
                });
    }

    private void updateVisual() {

        float movement = Math.min(distance, threshold);

        reader.setTranslationY(-movement);

        if (distance >= threshold) {
            hint.show();
        } else {
            hint.hide();
        }
    }

    private void finishGesture() {

        boolean success = distance >= threshold;

        reset();

        if (success && listener != null) {
            listener.onNextChapter();
        }
    }

    public void reset() {

        distance = 0;
        dragging = false;

        reader.animate()
                .translationY(0)
                .setDuration(200)
                .start();

        hint.hide();
    }
}
