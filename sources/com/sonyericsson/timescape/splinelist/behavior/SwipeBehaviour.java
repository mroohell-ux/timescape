package com.sonyericsson.timescape.splinelist.behavior;

import com.sonyericsson.timescape.splinelist.SplineListBehaviour;
import com.sonyericsson.timescape.splinelist.SplineListItemBehaviour;
import com.sonyericsson.ui3d.core.behaviour.GroupBehaviour;
import com.sonyericsson.ui3d.core.math.Quaternion;
import com.sonyericsson.ui3d.core.math.Vector3f;
import com.sonyericsson.ui3d.extended.behaviour.TransformationBehaviour;
import com.sonyericsson.ui3d.extended.curves.Curve;
import java.util.Random;

/* loaded from: classes.dex */
public class SwipeBehaviour extends GroupBehaviour {
    private static final float BASE_EDGE_OFFSET = 12.0f;
    private static final int STATE_FINISHED = 3;
    private static final int STATE_SWIPING_IN = 2;
    private static final int STATE_SWIPING_OUT = 1;
    private static final int STATE_UNINITIALIZED = 0;
    private int mCorrectPositionFrequency;
    private float mDelayStartDuration;
    private float mDirectionSign;
    private float mDuration;
    private int mFrameCounter;
    private float mInitCurvePos;
    private SplineListItemBehaviour mParentTileBehaviour;
    private int mRotation;
    private boolean mSetHighlight;
    private int mState;
    private TransformationBehaviour mTransformationBehaviour;
    private static final Vector3f SCALE = new Vector3f(1.0f, 1.0f, 1.0f);
    private static final Vector3f ROTATION_AXIS = new Vector3f(0.0f, 0.0f, 1.0f).normalize();
    private static float MAX_SWIPE_VELOCITY = 8000.0f;
    private static float MIN_SWIPE_VELOCITY = 6000.0f;
    private static float MAX_SWIPE_ANIMATION_DURATION = 500.0f;
    private static float MIN_SWIPE_ANIMATION_DURATION = 500.0f;

    public SwipeBehaviour(GroupBehaviour parent, int rotation) {
        super(parent);
        this.mState = 0;
        this.mTransformationBehaviour = null;
        this.mDuration = 0.0f;
        this.mDelayStartDuration = 0.0f;
        this.mDirectionSign = 1.0f;
        this.mFrameCounter = 0;
        this.mCorrectPositionFrequency = new Random().nextInt(3) + 3;
        this.mInitCurvePos = 0.0f;
        this.mParentTileBehaviour = null;
        this.mRotation = 0;
        this.mSetHighlight = false;
        this.mRotation = rotation;
        this.mTransformationBehaviour = new TransformationBehaviour(this);
    }

    @Override // com.sonyericsson.ui3d.core.behaviour.GroupBehaviour, com.sonyericsson.ui3d.core.behaviour.BehaviourCommon, com.sonyericsson.ui3d.core.node.Behaviour
    public void behave(long deltaTime) {
        super.behave(deltaTime);
        if (!this.mTransformationBehaviour.active()) {
            if (this.mState == 1) {
                ((SplineListBehaviour) this.mTarget.getParent().getBehaviour()).addListResetRequest(this.mSetHighlight);
                startSwipingIn(false);
                return;
            } else {
                if (this.mState == 2) {
                    this.mState = 3;
                    return;
                }
                return;
            }
        }
        if (this.mTransformationBehaviour.getElapsedTime() > 0.0f && this.mState == 2) {
            this.mFrameCounter++;
            if (this.mFrameCounter > this.mCorrectPositionFrequency) {
                this.mFrameCounter = 0;
                float currentCurvePos = this.mParentTileBehaviour.getCurvePosition();
                if (currentCurvePos > this.mInitCurvePos + 0.01f || currentCurvePos < this.mInitCurvePos - 0.01f) {
                    this.mInitCurvePos = currentCurvePos;
                    startSwipingIn(true);
                }
            }
        }
    }

    @Override // com.sonyericsson.ui3d.core.behaviour.BehaviourCommon, com.sonyericsson.ui3d.core.node.Behaviour
    public boolean active() {
        return this.mState != 3;
    }

    private void startSwipingIn(boolean startAtCurrentPosition) {
        Vector3f startTranslation;
        Quaternion startRotation;
        this.mState = 2;
        this.mInitCurvePos = this.mParentTileBehaviour.getCurvePosition();
        Curve curve = this.mParentTileBehaviour.getCurveManager().getCurve(0);
        Vector3f endTranslation = new Vector3f();
        curve.getPosition(this.mParentTileBehaviour.getCurvePosition(), endTranslation);
        Quaternion endRotation = new Quaternion();
        curve.getOrientation(this.mParentTileBehaviour.getCurvePosition(), endRotation);
        if (startAtCurrentPosition) {
            startTranslation = this.mTarget.getTranslation();
            startRotation = this.mTarget.getRotation();
        } else {
            startTranslation = new Vector3f().set(endTranslation);
            if (this.mRotation == 0 || this.mRotation == 2) {
                startTranslation.x = endTranslation.x - (this.mDirectionSign * 8.4f);
            } else {
                startTranslation.y = -(endTranslation.y - (this.mDirectionSign * 8.4f));
            }
            startRotation = new Quaternion().setFromAxisAngle((-3.1415927f) * this.mDirectionSign, new Vector3f(ROTATION_AXIS));
        }
        float startDelay = 0.0f;
        if (!startAtCurrentPosition) {
            startDelay = this.mDelayStartDuration / 2.0f;
        }
        this.mTransformationBehaviour.setupTransformation(startTranslation, startRotation, SCALE, endTranslation, endRotation, SCALE, this.mDuration * 0.5f, startDelay, 0);
    }

    private void startSwipingOut() {
        this.mState = 1;
        Vector3f startTranslation = this.mTarget.getTranslation();
        Quaternion startRotation = this.mTarget.getRotation();
        Vector3f endTranslation = new Vector3f().set(startTranslation);
        if (this.mRotation == 0 || this.mRotation == 2) {
            endTranslation.x += this.mDirectionSign * BASE_EDGE_OFFSET;
        } else {
            endTranslation.y -= this.mDirectionSign * BASE_EDGE_OFFSET;
        }
        Quaternion endRotation = new Quaternion().setFromAxisAngle(3.1415927f * this.mDirectionSign, ROTATION_AXIS);
        this.mTransformationBehaviour.setupTransformation(startTranslation, startRotation, SCALE, endTranslation, endRotation, SCALE, this.mDuration * 0.3f, this.mDelayStartDuration, 0);
    }

    public void initialize(float velocityX, float velocityY, float firstCurvePositionToAnimate, boolean setHighlight) {
        this.mSetHighlight = setHighlight;
        this.mTransformationBehaviour.setTarget(this.mTarget);
        float velocityX2 = velocityX / 200.0f;
        this.mParentTileBehaviour = (SplineListItemBehaviour) this.mParent;
        float swipeFactor = (Math.abs(velocityX2) - MIN_SWIPE_VELOCITY) / (MAX_SWIPE_VELOCITY - MIN_SWIPE_VELOCITY);
        if (swipeFactor > 1.0f) {
            swipeFactor = 1.0f;
        } else if (swipeFactor < 0.0f) {
            swipeFactor = 0.0f;
        }
        this.mDuration = MAX_SWIPE_ANIMATION_DURATION - ((MAX_SWIPE_ANIMATION_DURATION - MIN_SWIPE_ANIMATION_DURATION) * swipeFactor);
        if (velocityX2 > 0.0f) {
            this.mDirectionSign = 1.0f;
        } else {
            this.mDirectionSign = -1.0f;
        }
        float curveDistanceFromSwipeRelease = Math.abs(firstCurvePositionToAnimate - this.mParentTileBehaviour.getCurvePosition());
        this.mDelayStartDuration = this.mDuration * curveDistanceFromSwipeRelease * 0.3f;
        startSwipingOut();
    }
}
