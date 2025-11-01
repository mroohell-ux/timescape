package com.sonyericsson.ui3d.core.easing;

/* loaded from: classes.dex */
public class Bounce implements Easing {
    private final Easing mEasing;
    private final double mLowerBounceValue;
    private final double mUpperBounceValue;

    public Bounce(double lowerBounceValue, double upperBounceValue, Easing easing) {
        this.mLowerBounceValue = lowerBounceValue;
        this.mUpperBounceValue = upperBounceValue;
        this.mEasing = easing;
    }

    @Override // com.sonyericsson.ui3d.core.easing.Easing
    public double easeIn(double currentTime, double startValue, double deltaValue, double duration) {
        double currentValue = this.mEasing.easeIn(currentTime, startValue, deltaValue, duration);
        return processBounce(currentValue);
    }

    @Override // com.sonyericsson.ui3d.core.easing.Easing
    public double easeInOut(double currentTime, double startValue, double deltaValue, double duration) {
        double currentValue = this.mEasing.easeInOut(currentTime, startValue, deltaValue, duration);
        return processBounce(currentValue);
    }

    @Override // com.sonyericsson.ui3d.core.easing.Easing
    public double easeOut(double currentTime, double startValue, double deltaValue, double duration) {
        double currentValue = this.mEasing.easeOut(currentTime, startValue, deltaValue, duration);
        return processBounce(currentValue);
    }

    private double processBounce(double currentValue) {
        if (currentValue > this.mUpperBounceValue) {
            return (this.mUpperBounceValue - currentValue) + this.mUpperBounceValue;
        }
        if (currentValue < this.mLowerBounceValue) {
            return (this.mLowerBounceValue - currentValue) + this.mLowerBounceValue;
        }
        return currentValue;
    }
}
