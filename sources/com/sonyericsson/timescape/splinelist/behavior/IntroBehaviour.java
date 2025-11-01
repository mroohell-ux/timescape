package com.sonyericsson.timescape.splinelist.behavior;

import com.sonyericsson.timescape.splinelist.SplineListItemBehaviour;
import com.sonyericsson.ui3d.core.animation.Tween;
import com.sonyericsson.ui3d.core.behaviour.BehaviourCommon;
import com.sonyericsson.ui3d.core.behaviour.GroupBehaviour;
import com.sonyericsson.ui3d.core.easing.Quad;
import com.sonyericsson.ui3d.core.math.Quaternion;
import com.sonyericsson.ui3d.core.math.Vector3f;
import com.sonyericsson.ui3d.extended.curves.Curve;
import java.util.Random;

/* loaded from: classes.dex */
public class IntroBehaviour extends BehaviourCommon {
    private static final int DURATION = 1200;
    private static final int DURATION_STEP = 17;
    private static final int MAX_SPIRAL_RADIUS = 3;
    private static final int STATE_ANIMATING = 1;
    private static final int STATE_FINISHED = 2;
    private static final int STATE_UNINITIALIZED = 0;
    private Vector3f mCirclePosition;
    private float mCurvePosition;
    private float mEndAlpha;
    private Quaternion mEndRotation;
    private Vector3f mEndTranslation;
    private OnTileBehaviourListener mListener;
    private int mRadius;
    private float mSpiralSteps;
    private Quaternion mStartRotation;
    private int mState;
    private Quaternion mTmpSlerpRotation;
    private float multi;
    private Vector3f sTmpPosition;
    private Tween textureCoordTween;

    public IntroBehaviour(GroupBehaviour parent) {
        super(parent);
        this.mState = 0;
        this.mSpiralSteps = 4.0f;
        this.multi = 8.0f;
        this.mEndTranslation = new Vector3f();
        this.textureCoordTween = new Tween(new Quad());
        this.mEndRotation = new Quaternion();
        this.mTmpSlerpRotation = new Quaternion();
        this.sTmpPosition = new Vector3f();
    }

    @Override // com.sonyericsson.ui3d.core.behaviour.BehaviourCommon, com.sonyericsson.ui3d.core.node.Behaviour
    public void behave(long deltaTime) {
        if (this.textureCoordTween.isDone() && this.mState == 1) {
            this.mState = 2;
            sendCallbackIntroFinished();
        }
        this.textureCoordTween.update(17L);
        float t = this.textureCoordTween.getValue();
        calculatePosition(t);
        calculateSlerp(t);
    }

    private void calculateSlerp(float t) {
        this.mTmpSlerpRotation.slerp(this.mStartRotation, this.mEndRotation, 1.0f - t);
        this.mTarget.setRotation(this.mTmpSlerpRotation);
    }

    private void sendCallbackIntroFinished() {
        if (this.mListener != null) {
            this.mListener.onTileIntroEnd();
        }
    }

    private void calculatePosition(float t) {
        float x = this.mEndTranslation.x;
        float y = this.mEndTranslation.y;
        float z = this.mEndTranslation.z;
        this.sTmpPosition.set(x + ((float) (this.mRadius * t * Math.sin((this.mCurvePosition * this.multi) + (this.mSpiralSteps * t)))) + (this.mCirclePosition.x * t), y + ((float) (this.mRadius * t * Math.cos((this.mCurvePosition * this.multi) + (this.mSpiralSteps * t)))) + ((this.mCirclePosition.y + 2.0f) * t), z + (((-this.mSpiralSteps) + (this.mCurvePosition * 7.0f)) * t) + ((this.mCirclePosition.z + 5.0f) * t));
        this.mTarget.setTranslation(this.sTmpPosition);
    }

    public void initialize(float endAlpha) {
        SplineListItemBehaviour parent = (SplineListItemBehaviour) this.mParent;
        this.mCurvePosition = parent.getCurvePosition();
        Curve curve = parent.getCurveManager().getCurrentCurve();
        curve.getPosition(this.mCurvePosition, this.mEndTranslation);
        curve.getOrientation(this.mCurvePosition, this.mEndRotation);
        Random randomGenerator = new Random();
        this.mRadius = randomGenerator.nextInt(3) + 5;
        this.mCirclePosition = new Vector3f().set(4 * ((float) Math.sin(this.mCurvePosition * 12.56d)), 4 * ((float) Math.cos(this.mCurvePosition * 12.56d)), -this.mRadius);
        this.mStartRotation = new Quaternion().setFromAxisAngle(-((float) Math.toRadians((0.5d - this.mCurvePosition) * 2.0d)), new Vector3f(1.0f, 0.0f, 0.0f));
        calculatePosition(1.0f);
        this.mEndAlpha = endAlpha;
        this.textureCoordTween.initialize(1.0f, 0.0f, 1200L, 2);
        this.mState = 1;
    }

    @Override // com.sonyericsson.ui3d.core.behaviour.BehaviourCommon, com.sonyericsson.ui3d.core.node.Behaviour
    public boolean active() {
        return this.mState != 2;
    }

    public void setListener(OnTileBehaviourListener tileListener) {
        this.mListener = tileListener;
    }

    public float getAlpha() {
        return (1.0f - this.textureCoordTween.getValue()) * this.mEndAlpha;
    }
}
