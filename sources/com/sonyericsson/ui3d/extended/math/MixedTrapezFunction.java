package com.sonyericsson.ui3d.extended.math;

/* loaded from: classes.dex */
public class MixedTrapezFunction implements TrapezFunction {
    private TrapezFunction mFunction1;
    private TrapezFunction mFunction2;
    private float mMixFactor = 0.0f;

    public MixedTrapezFunction(TrapezFunction function1, TrapezFunction function2) {
        this.mFunction1 = function1;
        this.mFunction2 = function2;
    }

    public void setMixFactor(float mixFactor) {
        this.mMixFactor = mixFactor;
    }

    @Override // com.sonyericsson.ui3d.extended.math.TrapezFunction
    public float getValue(float min, float max, float param) {
        float value1 = this.mFunction1.getValue(min, max, param);
        float value2 = this.mFunction2.getValue(min, max, param);
        return ((1.0f - this.mMixFactor) * value1) + (this.mMixFactor * value2);
    }
}
