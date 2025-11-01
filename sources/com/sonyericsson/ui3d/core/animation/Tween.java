package com.sonyericsson.ui3d.core.animation;

import com.sonyericsson.ui3d.core.easing.Easing;

/* loaded from: classes.dex */
public class Tween {
    private static final String TAG = "Tween";
    private float mCurrentTime;
    private float mDeltaValue;
    private boolean mDone = true;
    private float mDuration;
    private Easing mEasing;
    private int mEasingMode;
    private float mStartValue;

    public Tween(Easing easing) {
        this.mEasing = easing;
    }

    public void initialize(float startValue, float endValue, long time, int easingMode) {
        this.mStartValue = startValue;
        this.mDeltaValue = endValue - startValue;
        this.mDuration = time;
        this.mCurrentTime = 0.0f;
        this.mEasingMode = easingMode;
        setDone(false);
    }

    public boolean update(long time) {
        if (isDone()) {
            return true;
        }
        this.mCurrentTime += time;
        if (this.mCurrentTime >= this.mDuration) {
            this.mCurrentTime = this.mDuration;
            setDone(true);
            return true;
        }
        if (this.mCurrentTime < 0.0f) {
            this.mCurrentTime = 0.0f;
        }
        return false;
    }

    public float getValue() {
        switch (this.mEasingMode) {
            case 0:
                return (float) getEasing().easeIn(this.mCurrentTime, this.mStartValue, this.mDeltaValue, this.mDuration);
            case 1:
                return (float) getEasing().easeOut(this.mCurrentTime, this.mStartValue, this.mDeltaValue, this.mDuration);
            default:
                return (float) getEasing().easeInOut(this.mCurrentTime, this.mStartValue, this.mDeltaValue, this.mDuration);
        }
    }

    public float getValue(double currentTime, double startValue, double deltaValue, double duration) {
        switch (this.mEasingMode) {
            case 0:
                return (float) getEasing().easeIn(currentTime, startValue, deltaValue, duration);
            case 1:
                return (float) getEasing().easeOut(currentTime, startValue, deltaValue, duration);
            default:
                return (float) getEasing().easeInOut(currentTime, startValue, deltaValue, duration);
        }
    }

    public float getCurrentTime() {
        return this.mCurrentTime;
    }

    public float getDuration() {
        return this.mDuration;
    }

    public void setDone(boolean mDone) {
        this.mDone = mDone;
    }

    public boolean isDone() {
        return this.mDone;
    }

    public void setEasing(Easing easing) {
        this.mEasing = easing;
    }

    public Easing getEasing() {
        return this.mEasing;
    }
}
