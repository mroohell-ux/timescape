package com.sonyericsson.ui3d.core.easing;

/* loaded from: classes.dex */
public class Linear implements Easing {
    @Override // com.sonyericsson.ui3d.core.easing.Easing
    public double easeIn(double currentTime, double startValue, double deltaValue, double duration) {
        return ((deltaValue * currentTime) / duration) + startValue;
    }

    @Override // com.sonyericsson.ui3d.core.easing.Easing
    public double easeInOut(double currentTime, double startValue, double deltaValue, double duration) {
        return ((deltaValue * currentTime) / duration) + startValue;
    }

    @Override // com.sonyericsson.ui3d.core.easing.Easing
    public double easeOut(double currentTime, double startValue, double deltaValue, double duration) {
        return ((deltaValue * currentTime) / duration) + startValue;
    }
}
