package com.sonyericsson.timescape.splinelist.behavior;

import com.sonyericsson.ui3d.core.math.Quaternion;
import com.sonyericsson.ui3d.core.math.Vector3f;
import com.sonyericsson.ui3d.extended.behaviour.TransformationBehaviour;

/* loaded from: classes.dex */
public class WelcomeTileBehavior extends SplineStateBehaviour {
    private static final float DEFAULT_CURVE_POSITION = 0.25f;
    private static final Vector3f SCALE = new Vector3f(1.0f, 1.0f, 1.0f);
    private static final int STATE_FINISHED = 3;
    private static final int STATE_MOVING_IN = 2;
    private static final int STATE_MOVING_OUT = 1;
    private static final int STATE_UNINITIALIZED = 0;
    private OnWelcomeBehaviourListener mListener;
    private int mState;
    private TransformationBehaviour mTransformationBehaviour;

    public WelcomeTileBehavior(float offset) {
        super(offset);
        this.mState = 0;
        this.mTransformationBehaviour = null;
    }

    @Override // com.sonyericsson.timescape.splinelist.behavior.SplineStateBehaviour, com.sonyericsson.ui3d.extended.behaviour.StateBehaviour, com.sonyericsson.ui3d.core.behaviour.GroupBehaviour, com.sonyericsson.ui3d.core.behaviour.BehaviourCommon, com.sonyericsson.ui3d.core.node.Behaviour
    public void behave(long deltaTime) {
        if (this.mState == 2) {
            if (!this.mTransformationBehaviour.active()) {
                startMovingOut();
                return;
            } else {
                this.mTransformationBehaviour.behave(deltaTime);
                return;
            }
        }
        if (this.mState == 1) {
            if (!this.mTransformationBehaviour.active()) {
                this.mState = 3;
                finishIt();
            } else {
                this.mTransformationBehaviour.behave(deltaTime);
            }
        }
    }

    private void finishIt() {
        if (this.mListener != null) {
            this.mListener.onFinishAnimation();
        }
    }

    private void startMovingIn() {
        Vector3f startTranslation = this.mTarget.getTranslation();
        Quaternion startRotation = this.mTarget.getRotation();
        this.mTransformationBehaviour = new TransformationBehaviour();
        Vector3f endTranslation = new Vector3f(this.mTarget.getTranslation().x, this.mTarget.getTranslation().y, this.mTarget.getTranslation().z - 2.0f);
        Quaternion endRotation = this.mTarget.getRotation();
        this.mTransformationBehaviour.setupTransformation(startTranslation, startRotation, SCALE, endTranslation, endRotation, SCALE, 200.0f, 0.0f, 1);
        this.mTransformationBehaviour.setTarget(this.mTarget);
        this.mState = 2;
    }

    private void startMovingOut() {
        Vector3f startTranslation = this.mTarget.getTranslation();
        Quaternion startRotation = this.mTarget.getRotation();
        this.mTransformationBehaviour = new TransformationBehaviour();
        Vector3f endTranslation = new Vector3f(this.mTarget.getTranslation().x, this.mTarget.getTranslation().y - 0.3f, this.mTarget.getTranslation().z + 3.0f);
        Quaternion endRotation = new Quaternion();
        this.mTransformationBehaviour.setupTransformation(startTranslation, startRotation, SCALE, endTranslation, endRotation, SCALE, 250.0f, 0.0f, 0);
        this.mTransformationBehaviour.setTarget(this.mTarget);
        this.mState = 1;
    }

    public void init() {
        startMovingIn();
    }

    @Override // com.sonyericsson.timescape.splinelist.behavior.SplineStateBehaviour, com.sonyericsson.timescape.splinelist.SplineListItemBehaviour
    public float getCurvePosition() {
        return DEFAULT_CURVE_POSITION;
    }

    public void setOnWelcomeBehaviourListener(OnWelcomeBehaviourListener listener) {
        this.mListener = listener;
    }
}
