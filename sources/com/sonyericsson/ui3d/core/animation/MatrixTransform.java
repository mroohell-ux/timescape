package com.sonyericsson.ui3d.core.animation;

import com.sonyericsson.ui3d.core.math.Quaternion;
import com.sonyericsson.ui3d.core.math.Vector3f;

/* loaded from: classes.dex */
public class MatrixTransform {
    public Vector3f mEndPosition;
    public Quaternion mEndRotation;
    public Vector3f mEndScale;
    public Vector3f mStartPosition;
    public Quaternion mStartRotation;
    public Vector3f mStartScale;

    public MatrixTransform(Vector3f startPosition, Quaternion startRotation, Vector3f startScale, Vector3f endPosition, Quaternion endRotation, Vector3f endScale) {
        this.mStartPosition = startPosition;
        this.mStartRotation = startRotation;
        this.mStartScale = startScale;
        this.mEndPosition = endPosition;
        this.mEndRotation = endRotation;
        this.mEndScale = endScale;
    }

    public void getInterpolatedPosition(float time, Vector3f result) {
        result.x = interpolateLinear(this.mStartPosition.x, this.mEndPosition.x, time);
        result.y = interpolateLinear(this.mStartPosition.y, this.mEndPosition.y, time);
        result.z = interpolateLinear(this.mStartPosition.z, this.mEndPosition.z, time);
    }

    public void getInterpolatedScale(float time, Vector3f result) {
        result.x = interpolateLinear(this.mStartScale.x, this.mEndScale.x, time);
        result.y = interpolateLinear(this.mStartScale.y, this.mEndScale.y, time);
        result.z = interpolateLinear(this.mStartScale.z, this.mEndScale.z, time);
    }

    public void getInterpolatedRotation(float time, Quaternion result) {
        result.slerp(this.mStartRotation, this.mEndRotation, time);
    }

    protected float interpolateLinear(float startValue, float endValue, float step) {
        if (step <= 0.0f) {
            return startValue;
        }
        return step >= 1.0f ? endValue : startValue + ((endValue - startValue) * step);
    }
}
