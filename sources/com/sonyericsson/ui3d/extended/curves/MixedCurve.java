package com.sonyericsson.ui3d.extended.curves;

import android.util.Pair;
import com.sonyericsson.ui3d.core.animation.Tween;
import com.sonyericsson.ui3d.core.easing.Quad;
import com.sonyericsson.ui3d.core.math.Quaternion;
import com.sonyericsson.ui3d.core.math.Vector3f;
import com.sonyericsson.ui3d.core.util.UI3DUtil;
import java.util.LinkedList;
import java.util.List;

/* loaded from: classes.dex */
public class MixedCurve extends Curve {
    private Curve mOverviewCurve;
    private Curve mPreviewCurve;
    private float mTransformationDuration;
    private float mTransformationT = 0.0f;
    private float mTargetT = 0.0f;
    private float mTransformationTValue = 0.0f;
    private boolean mActive = false;
    private Tween mTween = new Tween(new Quad());
    private Quaternion mTmpOrientation1 = new Quaternion();
    private Quaternion mTmpOrientation2 = new Quaternion();
    private Vector3f mTmpPosition1 = new Vector3f();
    private Vector3f mTmpPosition2 = new Vector3f();

    public MixedCurve(Curve overviewCurve, Curve previewCurve, float transformationDuration) {
        this.mOverviewCurve = null;
        this.mPreviewCurve = null;
        this.mTransformationDuration = 1000.0f;
        this.mOverviewCurve = overviewCurve;
        this.mPreviewCurve = previewCurve;
        this.mTransformationDuration = transformationDuration;
        this.mTween.initialize(0.0f, 0.0f, 0L, 2);
    }

    @Override // com.sonyericsson.ui3d.extended.curves.Curve
    public void addBump(float tOffset, float radius, Vector3f positionAdjustmentMultiplier) {
    }

    @Override // com.sonyericsson.ui3d.extended.curves.Curve
    public void debugDump() {
    }

    @Override // com.sonyericsson.ui3d.extended.curves.Curve
    public void define(CurveInterpolator interpolator, List<Vector3f> positionPoints, LinkedList<Pair<Float, Quaternion>> orientationPoints, Vector3f position) {
    }

    @Override // com.sonyericsson.ui3d.extended.curves.Curve
    public float getBumpFactor(float t) {
        float p1 = this.mOverviewCurve.getBumpFactor(t);
        float p2 = this.mPreviewCurve.getBumpFactor(t);
        float result = ((1.0f - this.mTransformationTValue) * p1) + (this.mTransformationTValue * p2);
        return result;
    }

    @Override // com.sonyericsson.ui3d.extended.curves.Curve
    public void getOrientation(float t, Quaternion result) {
        this.mOverviewCurve.getOrientation(t, this.mTmpOrientation1);
        this.mPreviewCurve.getOrientation(t, this.mTmpOrientation2);
        result.slerp(this.mTmpOrientation1, this.mTmpOrientation2, this.mTransformationTValue);
    }

    @Override // com.sonyericsson.ui3d.extended.curves.Curve
    public void getPosition(float t, Vector3f result) {
        this.mOverviewCurve.getPosition(t, this.mTmpPosition1);
        this.mPreviewCurve.getPosition(t, this.mTmpPosition2);
        result.x = (this.mTmpPosition1.x * (1.0f - this.mTransformationTValue)) + (this.mTmpPosition2.x * this.mTransformationTValue);
        result.y = (this.mTmpPosition1.y * (1.0f - this.mTransformationTValue)) + (this.mTmpPosition2.y * this.mTransformationTValue);
        result.z = (this.mTmpPosition1.z * (1.0f - this.mTransformationTValue)) + (this.mTmpPosition2.z * this.mTransformationTValue);
    }

    @Override // com.sonyericsson.ui3d.extended.curves.Curve
    public Vector3f getPositionOfCurve() {
        return null;
    }

    private void switchMode(boolean force, float targetT) {
        this.mTargetT = targetT;
        UI3DUtil.enableRedraw();
        if (force) {
            this.mTransformationT = targetT;
            this.mTransformationTValue = targetT;
            this.mActive = false;
            return;
        }
        this.mActive = true;
    }

    public void switchToPreview(boolean force) {
        switchMode(force, 1.0f);
    }

    public void switchToOverview(boolean force) {
        switchMode(force, 0.0f);
    }

    public void update(float tDelta) {
        if (this.mTransformationT < this.mTargetT) {
            float normalisedDelta = tDelta / this.mTransformationDuration;
            this.mTransformationT += normalisedDelta;
            if (this.mTransformationT > this.mTargetT) {
                this.mTransformationT = this.mTargetT;
            }
        } else if (this.mTransformationT > this.mTargetT) {
            float normalisedDelta2 = tDelta / this.mTransformationDuration;
            this.mTransformationT -= normalisedDelta2;
            if (this.mTransformationT < this.mTargetT) {
                this.mTransformationT = this.mTargetT;
            }
        } else {
            this.mActive = false;
        }
        this.mTransformationTValue = this.mTween.getValue(this.mTransformationT, 0.0d, 1.0d, 1.0d);
    }

    public float getTransformationValue() {
        return this.mTransformationTValue;
    }

    public boolean isActive() {
        return this.mActive;
    }

    @Override // com.sonyericsson.ui3d.extended.curves.Curve
    public float getBumpBeginT() {
        return this.mPreviewCurve.getBumpBeginT();
    }

    @Override // com.sonyericsson.ui3d.extended.curves.Curve
    public float getBumpEndT() {
        return this.mPreviewCurve.getBumpEndT();
    }

    @Override // com.sonyericsson.ui3d.extended.curves.Curve
    public float getBumpCenterT() {
        return this.mPreviewCurve.getBumpCenterT();
    }

    @Override // com.sonyericsson.ui3d.extended.curves.Curve
    public void dumpToMethod(String name) {
    }
}
