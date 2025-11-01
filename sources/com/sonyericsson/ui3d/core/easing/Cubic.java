package com.sonyericsson.ui3d.core.easing;

/* loaded from: classes.dex */
public class Cubic implements Easing {
    @Override // com.sonyericsson.ui3d.core.easing.Easing
    public double easeIn(double currentTime, double startValue, double deltaValue, double duration) {
        double currentTime2 = currentTime / duration;
        return (deltaValue * currentTime2 * currentTime2 * currentTime2) + startValue;
    }

    @Override // com.sonyericsson.ui3d.core.easing.Easing
    public double easeInOut(double currentTime, double startValue, double deltaValue, double duration) {
        double currentTime2 = currentTime / (duration / 2.0d);
        if (currentTime2 < 1.0d) {
            return ((deltaValue / 2.0d) * currentTime2 * currentTime2 * currentTime2) + startValue;
        }
        double currentTime3 = currentTime2 - 2.0d;
        return ((deltaValue / 2.0d) * ((currentTime3 * currentTime3 * currentTime3) + 2.0d)) + startValue;
    }

    @Override // com.sonyericsson.ui3d.core.easing.Easing
    public double easeOut(double currentTime, double startValue, double deltaValue, double duration) {
        double currentTime2 = (currentTime / duration) - 1.0d;
        return (((currentTime2 * currentTime2 * currentTime2) + 1.0d) * deltaValue) + startValue;
    }
}
