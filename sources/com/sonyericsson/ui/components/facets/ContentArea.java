package com.sonyericsson.ui.components.facets;

import android.view.View;

/* loaded from: classes.dex */
public interface ContentArea {

    public enum Direction {
        SCROLLED_LEFT,
        SCROLLED_RIGHT,
        NO_DIRECTION
    }

    public interface OnSelectedPosChangedListener {
        void onPositionChanged(int i);

        void onPositionChangedAbs(int i);
    }

    public interface OnTouchListener extends View.OnTouchListener {
    }

    public interface OnTranslateListner {
        void onTranslate(float f);
    }

    void setCircular(boolean z);

    void setOnSelectedPosChangedListener(OnSelectedPosChangedListener onSelectedPosChangedListener);

    void setOnTouchListener(OnTouchListener onTouchListener);

    void setOnTranslateListner(OnTranslateListner onTranslateListner);

    void setPosition(int i, Direction direction);
}
