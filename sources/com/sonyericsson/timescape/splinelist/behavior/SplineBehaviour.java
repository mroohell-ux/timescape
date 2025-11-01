package com.sonyericsson.timescape.splinelist.behavior;

import com.sonyericsson.timescape.splinelist.SplineListItemBehaviour;
import com.sonyericsson.ui3d.core.behaviour.BehaviourCommon;
import com.sonyericsson.ui3d.core.behaviour.GroupBehaviour;
import com.sonyericsson.ui3d.core.math.Quaternion;
import com.sonyericsson.ui3d.core.math.Vector3f;
import com.sonyericsson.ui3d.core.util.UI3DUtil;
import com.sonyericsson.ui3d.extended.curves.MixedCurve;

/* loaded from: classes.dex */
public class SplineBehaviour extends BehaviourCommon {
    private float mLastCurvePosition;
    private Quaternion mTmpOrientation;
    private Vector3f mTmpTranslation;

    public SplineBehaviour(GroupBehaviour parent) {
        super(parent);
        this.mLastCurvePosition = -1.0f;
        this.mTmpTranslation = new Vector3f();
        this.mTmpOrientation = new Quaternion();
    }

    public void updateTransform(boolean force) {
        SplineListItemBehaviour parent = (SplineListItemBehaviour) this.mParent;
        float curvePosition = parent.getCurvePosition();
        MixedCurve curve = (MixedCurve) parent.getCurveManager().getCurve(2);
        if (curve.isActive() || !UI3DUtil.floatsAreEqual(curvePosition, this.mLastCurvePosition) || force) {
            curve.getPosition(curvePosition, this.mTmpTranslation);
            curve.getOrientation(curvePosition, this.mTmpOrientation);
            this.mTarget.setTranslation(this.mTmpTranslation);
            this.mTarget.setRotation(this.mTmpOrientation);
            if (parent.getExpansionTValue() > 0.0f) {
                float amountOfPreviewTileExpansion = parent.getReducedExpansionHeightFactor() - 0.5f;
                if (amountOfPreviewTileExpansion > 0.0f) {
                    this.mTarget.getTranslation().y -= (parent.getExpansionTValue() * amountOfPreviewTileExpansion) * 1.0f;
                }
            }
            this.mLastCurvePosition = curvePosition;
        }
    }

    @Override // com.sonyericsson.ui3d.core.behaviour.BehaviourCommon, com.sonyericsson.ui3d.core.node.Behaviour
    public void behave(long deltaTime) {
        updateTransform(false);
    }
}
