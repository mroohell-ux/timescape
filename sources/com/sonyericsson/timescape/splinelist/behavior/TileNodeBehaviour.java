package com.sonyericsson.timescape.splinelist.behavior;

import android.content.Context;
import com.sonyericsson.timescape.splinelist.SplineListItemBehaviour;
import com.sonyericsson.timescape.ui.R;
import com.sonyericsson.ui3d.core.behaviour.BehaviourCommon;
import com.sonyericsson.ui3d.core.math.Quaternion;
import com.sonyericsson.ui3d.core.math.Vector3f;
import com.sonyericsson.ui3d.core.node.Behaviour;
import com.sonyericsson.ui3d.core.node.Node;
import com.sonyericsson.ui3d.extended.curves.MixedCurve;

/* loaded from: classes.dex */
public class TileNodeBehaviour extends BehaviourCommon {
    private static final float PLANE_ANGLE = 0.7853982f;
    private static final Vector3f ROTATION_AXIS = new Vector3f(1.0f, 0.0f, 0.0f);
    private final boolean mIsBackgroundPlaneBehaviour;
    private float mTileHeightScaleFactor;
    private boolean mUseTileTextTranslation;
    private Quaternion mTileContentPlaneRotation = new Quaternion();
    private SplineListItemBehaviour mParentBehaviour = null;

    public TileNodeBehaviour(boolean isBackgroundPlaneBehaviour, Context context) {
        this.mIsBackgroundPlaneBehaviour = isBackgroundPlaneBehaviour;
        this.mUseTileTextTranslation = Boolean.parseBoolean(context.getResources().getString(R.string.spline_tile_use_text_translation));
        this.mTileHeightScaleFactor = Float.parseFloat(context.getResources().getString(R.string.spline_tile_height_scale_factor));
    }

    @Override // com.sonyericsson.ui3d.core.behaviour.BehaviourCommon, com.sonyericsson.ui3d.core.node.Behaviour, com.sonyericsson.timescape.splinelist.SplineListBehaviour
    public Behaviour setTarget(Node target) {
        return super.setTarget(target);
    }

    @Override // com.sonyericsson.ui3d.core.behaviour.BehaviourCommon, com.sonyericsson.ui3d.core.node.Behaviour
    public void behave(long deltaTime) {
        if (!this.mIsBackgroundPlaneBehaviour && this.mUseTileTextTranslation) {
            Node tileNode = this.mTarget.getParent();
            if (this.mParentBehaviour == null) {
                this.mParentBehaviour = (SplineListItemBehaviour) tileNode.getBehaviour();
            }
            if (this.mParentBehaviour != null && this.mParentBehaviour.getCurveManager() != null) {
                MixedCurve curve = (MixedCurve) this.mParentBehaviour.getCurveManager().getCurve(2);
                float inversedExpansionFactor = 1.0f - curve.getBumpFactor(this.mParentBehaviour.getCurvePosition());
                this.mTileContentPlaneRotation.setFromAxisAngle(PLANE_ANGLE * inversedExpansionFactor, ROTATION_AXIS);
                this.mTarget.setRotation(this.mTileContentPlaneRotation);
                this.mTarget.setTranslation(new Vector3f(0.0f, (-0.28f) * inversedExpansionFactor * this.mTileHeightScaleFactor, 0.01f + (0.95f * ((float) Math.cos(0.7853981852531433d)) * inversedExpansionFactor * this.mTileHeightScaleFactor)));
            }
        }
    }
}
