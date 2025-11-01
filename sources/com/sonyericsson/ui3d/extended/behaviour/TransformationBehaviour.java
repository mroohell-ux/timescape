package com.sonyericsson.ui3d.extended.behaviour;

import com.sonyericsson.ui3d.core.animation.MatrixTransform;
import com.sonyericsson.ui3d.core.behaviour.BehaviourCommon;
import com.sonyericsson.ui3d.core.behaviour.GroupBehaviour;
import com.sonyericsson.ui3d.core.math.Quaternion;
import com.sonyericsson.ui3d.core.math.Vector3f;
import com.sonyericsson.ui3d.core.util.UI3DUtil;

/* loaded from: classes.dex */
public class TransformationBehaviour extends BehaviourCommon {
    private float mDuration;
    private float mElapsedTime;
    private boolean mEndPositionSet;
    protected MatrixTransform mMatrixTransform;
    private float mStartTime;
    private Vector3f mTmpPosition;
    private Quaternion mTmpRotation;

    public TransformationBehaviour() {
        this.mElapsedTime = 0.0f;
        this.mMatrixTransform = null;
        this.mDuration = -1.0f;
        this.mStartTime = 0.0f;
        this.mEndPositionSet = false;
        this.mTmpPosition = new Vector3f();
        this.mTmpRotation = new Quaternion();
    }

    public TransformationBehaviour(GroupBehaviour parent) {
        super(parent);
        this.mElapsedTime = 0.0f;
        this.mMatrixTransform = null;
        this.mDuration = -1.0f;
        this.mStartTime = 0.0f;
        this.mEndPositionSet = false;
        this.mTmpPosition = new Vector3f();
        this.mTmpRotation = new Quaternion();
    }

    @Override // com.sonyericsson.ui3d.core.behaviour.BehaviourCommon, com.sonyericsson.ui3d.core.node.Behaviour
    public void behave(long deltaTime) {
        float transformTime;
        float time = UI3DUtil.getMilliSecondsAsFloat();
        if (!this.mEndPositionSet) {
            this.mElapsedTime = time - this.mStartTime;
            if (this.mElapsedTime >= 0.0f) {
                if (this.mElapsedTime <= this.mDuration) {
                    transformTime = this.mElapsedTime / this.mDuration;
                } else {
                    transformTime = 1.0f;
                    this.mEndPositionSet = true;
                }
                float newTime = this.mBehaviourCommonTween.getValue(transformTime, 0.0d, 1.0d, 1.0d);
                this.mMatrixTransform.getInterpolatedPosition(newTime, this.mTmpPosition);
                this.mMatrixTransform.getInterpolatedRotation(newTime, this.mTmpRotation);
                this.mTarget.setTranslation(this.mTmpPosition);
                this.mTarget.setRotation(this.mTmpRotation);
                UI3DUtil.enableRedraw();
            }
        }
    }

    public void setupTransformation(Vector3f startPosition, Quaternion startRotation, Vector3f startScale, Vector3f endPosition, Quaternion endRotation, Vector3f endScale, float duration, float startTime) {
        setupTransformation(startPosition, startRotation, startScale, endPosition, endRotation, endScale, duration, startTime, 2);
    }

    public void setupTransformation(Vector3f startPosition, Quaternion startRotation, Vector3f startScale, Vector3f endPosition, Quaternion endRotation, Vector3f endScale, float duration, float startTime, int easingMode) {
        this.mBehaviourCommonTween.initialize(0.0f, 0.0f, 0L, easingMode);
        this.mMatrixTransform = new MatrixTransform(startPosition, startRotation, startScale, endPosition, endRotation, endScale);
        this.mDuration = duration;
        this.mStartTime = UI3DUtil.getMilliSecondsAsFloat() + startTime;
        this.mElapsedTime = 0.0f;
        this.mEndPositionSet = false;
    }

    public float getElapsedTime() {
        return this.mElapsedTime;
    }

    @Override // com.sonyericsson.ui3d.core.behaviour.BehaviourCommon, com.sonyericsson.ui3d.core.node.Behaviour
    public boolean active() {
        return this.mElapsedTime <= this.mDuration;
    }
}
