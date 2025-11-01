package com.sonyericsson.timescape.splinelist.behavior;

import android.content.Context;
import com.sonyericsson.timescape.splinelist.SplineListBehaviour;
import com.sonyericsson.timescape.splinelist.SplineListCursorAdapter;
import com.sonyericsson.timescape.splinelist.SplineListItemBehaviour;
import com.sonyericsson.timescape.splinelist.SplineListItemNode;
import com.sonyericsson.timescape.ui.R;
import com.sonyericsson.ui3d.core.math.Vector3f;
import com.sonyericsson.ui3d.core.node.Behaviour;
import com.sonyericsson.ui3d.core.node.Node;
import com.sonyericsson.ui3d.core.util.UI3DUtil;
import com.sonyericsson.ui3d.extended.behaviour.StateBehaviour;
import com.sonyericsson.ui3d.extended.curves.CurveManager;
import com.sonyericsson.ui3d.extended.curves.MixedCurve;
import com.sonyericsson.ui3d.extended.math.TrapezFunction;
import java.text.DecimalFormat;

/* loaded from: classes.dex */
public class SplineStateBehaviour extends StateBehaviour implements SplineListItemBehaviour {
    private static float PREVIEW_TILE_BACKGROUND_LEFT_UV_POS;
    private TrapezFunction mAlphaFunction;
    private float mContentTopUV;
    private float mCurvePosition;
    private float mCurvePositionOffsetContribution;
    private boolean mHasInfiniteViewAction;
    private boolean mHighlighted;
    private float mTimeOffset;
    private static final float NORMAL_TILE_BACKGROUND_UV_TOP = 0.125f;
    private static final float NORMAL_TILE_BACKGROUND_UV_HEIGHT = 0.375f;
    public static final float[] NORMAL_TILE_BACKGROUND_UV_COORDS = UI3DUtil.generatePlaneTextureCoordinates(0.25f, NORMAL_TILE_BACKGROUND_UV_TOP, 0.75f, NORMAL_TILE_BACKGROUND_UV_HEIGHT, null);
    public static final float[] DEFAULT_TILE_PREVIEW_OVERLAY_UV_COORDS = UI3DUtil.generatePlaneTextureCoordinates(0.0f, 0.0f, 0.0f, 0.0f, null);
    private int mIndex = 0;
    private long mId = -1;
    private Node mSelectedNode = null;
    public float mTime = 0.0f;
    private int mThreadSafeTileDataVersion = 0;
    private long mSelectedTime = 0;
    private CurveManager mCurveManager = null;
    private String mTimeStamp = SplineListCursorAdapter.MAIN_SPLINE_SERVICE_ID;
    private SplineListItemNode mSplineListItemTargetNode = null;
    private float mExpansionTCounter = 0.0f;
    private float mExpansionTValue = 0.0f;
    private float mPreviewExpandTextureCoordinateIntervalBegin = -1.0f;
    private float mPreviewExpandTextureCoordinateIntervalEnd = -1.0f;
    private float mReducedExpansionHeightFactor = 0.5f;
    private boolean mWaitingForReducedExpansionHeightFactor = true;
    private float[] mExpandedTileBackgroundPlaneCoords = new float[12];
    private float[] mExpandedTileBackgroundPlaneCoordsInterpolated = new float[12];
    private float[] mExpandedTileContentPlaneCoords = new float[12];
    private float[] mTemporaryTextureCoords = new float[12];

    public SplineStateBehaviour(float offset) {
        this.mTimeOffset = offset;
    }

    public static void initializeUVCoords(Context context) {
        PREVIEW_TILE_BACKGROUND_LEFT_UV_POS = Float.parseFloat(context.getResources().getString(R.string.spline_preview_tile_background_left_uv_pos));
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListItemBehaviour
    public void setCurveManager(CurveManager curveManager) {
        this.mCurveManager = curveManager;
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListItemBehaviour
    public float getTimeOffset() {
        return this.mTimeOffset;
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListItemBehaviour
    public void setTimeOffset(float timeOffset) {
        this.mTimeOffset = timeOffset;
        updateCurvePosition();
    }

    private void updateCurvePosition() {
        this.mCurvePosition = this.mTimeOffset - this.mTime;
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListItemBehaviour
    public int getIndex() {
        return this.mIndex;
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListItemBehaviour
    public void setIndex(int index) {
        this.mIndex = index;
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListItemBehaviour
    public String getTimeStamp() {
        return this.mTimeStamp;
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListItemBehaviour
    public void setTimeStamp(String timeStamp) {
        this.mTimeStamp = timeStamp;
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListItemBehaviour
    public void setScrollTime(float value) {
        this.mTime = value;
        updateCurvePosition();
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListItemBehaviour
    public void setSelected(boolean selected) {
        if (selected) {
            this.mSelectedTime = UI3DUtil.getMilliSecondsAsLong();
            this.mSelectedNode = this.mTarget;
        } else if (this.mSelectedNode == this.mTarget) {
            this.mSelectedNode = null;
        }
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListItemBehaviour
    public long getSelectedTime() {
        return this.mSelectedTime;
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListItemBehaviour
    public boolean isSelected() {
        return this.mTarget == this.mSelectedNode;
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListItemBehaviour
    public float getCurvePosition() {
        MixedCurve curve = null;
        if (this.mCurveManager != null) {
            curve = (MixedCurve) this.mCurveManager.getCurve(2);
        }
        if (curve == null) {
            return 0.0f;
        }
        if (this.mCurvePosition > curve.getBumpBeginT() && this.mCurvePosition < curve.getBumpEndT()) {
            float expandedAmount = this.mReducedExpansionHeightFactor - 0.5f;
            this.mCurvePositionOffsetContribution = this.mExpansionTValue * expandedAmount * 0.3f;
        } else {
            this.mCurvePositionOffsetContribution = 0.0f;
        }
        float adjustmentOffset = 0.0f;
        SplineStateBehaviour maxExpandedBehaviour = (SplineStateBehaviour) ((SplineListBehaviour) this.mTarget.getParent().getBehaviour()).getMaxExpandedNode();
        if (maxExpandedBehaviour != null && maxExpandedBehaviour != this) {
            float curveTransformationValue = curve.getTransformationValue();
            float adjustmentAmount = maxExpandedBehaviour.mCurvePositionOffsetContribution;
            float bumpFactorAdjustmentReduction = 1.0f - curve.getBumpFactor(this.mCurvePosition);
            float extraOffsetAbove = 0.02f * curveTransformationValue * bumpFactorAdjustmentReduction;
            if (this.mCurvePosition < curve.getBumpBeginT()) {
                adjustmentOffset = -adjustmentAmount;
            } else if (this.mCurvePosition > curve.getBumpEndT()) {
                adjustmentOffset = (adjustmentAmount * 0.3f) + extraOffsetAbove;
            } else if (this.mCurvePosition < curve.getBumpCenterT()) {
                adjustmentOffset = (-adjustmentAmount) * bumpFactorAdjustmentReduction;
            } else if (this.mCurvePosition > curve.getBumpCenterT()) {
                adjustmentOffset = (adjustmentAmount * 0.3f * bumpFactorAdjustmentReduction) + extraOffsetAbove;
            }
        }
        return this.mCurvePosition + adjustmentOffset;
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListItemBehaviour
    public CurveManager getCurveManager() {
        return this.mCurveManager;
    }

    @Override // com.sonyericsson.ui3d.core.behaviour.BehaviourCommon, com.sonyericsson.ui3d.core.node.Behaviour, com.sonyericsson.timescape.splinelist.SplineListBehaviour
    public Behaviour setTarget(Node target) {
        if (target instanceof SplineListItemNode) {
            this.mSplineListItemTargetNode = (SplineListItemNode) target;
        }
        return super.setTarget(target);
    }

    @Override // com.sonyericsson.ui3d.extended.behaviour.StateBehaviour, com.sonyericsson.ui3d.core.behaviour.GroupBehaviour, com.sonyericsson.ui3d.core.behaviour.BehaviourCommon, com.sonyericsson.ui3d.core.node.Behaviour
    public void behave(long deltaTime) {
        if (this.mCurrentBehaviour != null) {
            if (!this.mCurrentBehaviour.active()) {
                setCurrentState(1);
            }
            super.behave(deltaTime);
            if (!this.mWaitingForReducedExpansionHeightFactor && this.mCurrentState != 2) {
                MixedCurve mixedCurve = (MixedCurve) this.mCurveManager.getCurve(2);
                if (this.mCurvePosition <= mixedCurve.getBumpBeginT() - 0.1f || this.mCurvePosition >= mixedCurve.getBumpEndT() + 0.1f) {
                    if (this.mExpansionTCounter > 0.01f || this.mExpansionTValue > 0.01f) {
                        resetPreviewStates(false);
                        return;
                    }
                    return;
                }
                this.mExpansionTCounter = mixedCurve.getBumpFactor(this.mCurvePosition);
                this.mExpansionTValue = (float) this.mBehaviourCommonEasing.easeInOut(this.mExpansionTCounter, 0.0d, 1.0d, 1.0d);
                setExpansionScaleAndUV();
                SplineListBehaviour listBehaviour = (SplineListBehaviour) this.mTarget.getParent().getBehaviour();
                SplineStateBehaviour maxExpandedBehaviour = (SplineStateBehaviour) listBehaviour.getMaxExpandedNode();
                if (maxExpandedBehaviour == null || this.mExpansionTValue * this.mReducedExpansionHeightFactor > maxExpandedBehaviour.mExpansionTValue * this.mReducedExpansionHeightFactor) {
                    listBehaviour.setMaxExpandedNode(this);
                }
            }
        }
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListItemBehaviour
    public void updateTransform(boolean force) {
        SplineBehaviour splineBehaviour;
        if (getCurrentState() == 1 && (splineBehaviour = (SplineBehaviour) getCurrentBehaviour()) != null) {
            splineBehaviour.updateTransform(force);
        }
    }

    private void setExpansionScaleAndUV() {
        Vector3f scale = this.mSplineListItemTargetNode.getScale();
        scale.y = (this.mExpansionTValue + 1.0f) * this.mReducedExpansionHeightFactor;
        if (scale.y < 1.0f) {
            scale.y = 1.0f;
        }
        this.mSplineListItemTargetNode.setScale(scale);
        for (int i = 0; i < 12; i++) {
            this.mExpandedTileBackgroundPlaneCoordsInterpolated[i] = (this.mExpandedTileBackgroundPlaneCoords[i] * this.mExpansionTValue) + (NORMAL_TILE_BACKGROUND_UV_COORDS[i] * (1.0f - this.mExpansionTValue));
        }
        Node backgroundNode = this.mSplineListItemTargetNode.getBackgroundNode();
        backgroundNode.getEntity().getMesh().setTextureCoords1Data(this.mExpandedTileBackgroundPlaneCoordsInterpolated);
        this.mContentTopUV = (this.mReducedExpansionHeightFactor - 0.5f) * (1.0f - this.mExpansionTValue);
        float height = this.mReducedExpansionHeightFactor - this.mContentTopUV;
        UI3DUtil.generatePlaneTextureCoordinates(0.0f, this.mContentTopUV, 1.0f, height, this.mExpandedTileContentPlaneCoords);
        Node contentNode = this.mSplineListItemTargetNode.getContentNode();
        contentNode.getEntity().getMesh().setTextureCoords1Data(this.mExpandedTileContentPlaneCoords);
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListItemBehaviour
    public float getExpansionTValue() {
        return this.mExpansionTValue;
    }

    public float getContentTopUV() {
        return this.mContentTopUV;
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListItemBehaviour
    public void setExpansionParameters(float downScaleFactor, float uvIntervalBegin, float uvIntervalEnd) {
        setExpansionParametersInternal(downScaleFactor, uvIntervalBegin, uvIntervalEnd, false);
    }

    private void setExpansionParametersInternal(float downScaleFactor, float uvIntervalBegin, float uvIntervalEnd, boolean resetOnly) {
        this.mReducedExpansionHeightFactor = downScaleFactor;
        this.mPreviewExpandTextureCoordinateIntervalBegin = uvIntervalBegin;
        this.mPreviewExpandTextureCoordinateIntervalEnd = uvIntervalEnd;
        if (!resetOnly) {
            float adjustedHeight = this.mReducedExpansionHeightFactor * 0.75f;
            if (adjustedHeight >= 0.625f && 0.75f >= 0.625f) {
                UI3DUtil.generatePlaneTextureCoordinates(PREVIEW_TILE_BACKGROUND_LEFT_UV_POS, 0.0f, 0.75f, this.mReducedExpansionHeightFactor * 0.75f, this.mExpandedTileBackgroundPlaneCoords);
            } else {
                float adjustedTopPos = NORMAL_TILE_BACKGROUND_UV_TOP - ((adjustedHeight - NORMAL_TILE_BACKGROUND_UV_HEIGHT) / 2.0f);
                UI3DUtil.generatePlaneTextureCoordinates(PREVIEW_TILE_BACKGROUND_LEFT_UV_POS, adjustedTopPos, 0.75f, adjustedHeight, this.mExpandedTileBackgroundPlaneCoords);
            }
            UI3DUtil.generatePlaneTextureCoordinates(0.0f, 0.0f, 1.0f, this.mReducedExpansionHeightFactor, this.mTemporaryTextureCoords);
            Node backgroundNode = this.mSplineListItemTargetNode.getBackgroundNode();
            backgroundNode.getEntity().getMesh().setTextureCoords2Data(this.mTemporaryTextureCoords);
            ((SplineListBehaviour) this.mTarget.getParent().getBehaviour()).requestTileTransformRefresh();
        } else {
            Node backgroundNode2 = this.mSplineListItemTargetNode.getBackgroundNode();
            backgroundNode2.getEntity().getMesh().setTextureCoords2Data(DEFAULT_TILE_PREVIEW_OVERLAY_UV_COORDS);
        }
        setExpansionScaleAndUV();
        this.mWaitingForReducedExpansionHeightFactor = false;
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListItemBehaviour
    public float getReducedExpansionHeightFactor() {
        return this.mReducedExpansionHeightFactor;
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListItemBehaviour
    public void resetPreviewStates(boolean resetTotally) {
        this.mExpansionTCounter = 0.0f;
        this.mExpansionTValue = 0.0f;
        if (resetTotally) {
            this.mReducedExpansionHeightFactor = 0.5f;
            this.mWaitingForReducedExpansionHeightFactor = true;
            setExpansionParametersInternal(0.5f, -1.0f, -1.0f, true);
            this.mHasInfiniteViewAction = false;
        }
        setExpansionScaleAndUV();
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListItemBehaviour
    public float getPreviewExpandTextureCoordinateIntervalBegin() {
        return this.mPreviewExpandTextureCoordinateIntervalBegin;
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListItemBehaviour
    public float getPreviewExpandTextureCoordinateIntervalEnd() {
        return this.mPreviewExpandTextureCoordinateIntervalEnd;
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListItemBehaviour
    public void setAlphaFunction(TrapezFunction alphaFunction) {
        this.mAlphaFunction = alphaFunction;
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListItemBehaviour
    public float getAlpha(int nodeType) {
        if (getCurrentState() == 4) {
            IntroBehaviour introBehaviour = (IntroBehaviour) getBehaviourFromState(4);
            return introBehaviour.getAlpha();
        }
        float curvePosition = getCurvePosition();
        if (this.mAlphaFunction != null) {
            if (nodeType == 1) {
                return this.mAlphaFunction.getValue(0.15f, 0.95f, curvePosition);
            }
            if (nodeType == 2) {
                return this.mAlphaFunction.getValue(0.1f, 0.9f, curvePosition);
            }
            if (nodeType == 3) {
                return this.mAlphaFunction.getValue(0.1f, 0.9f, curvePosition);
            }
            return this.mAlphaFunction.getValue(0.1f, 0.9f, curvePosition);
        }
        return 1.0f;
    }

    public String toString() {
        String msg = "Node: " + getIndex() + ":\n";
        String msg2 = ((msg + "  CP: " + getCurvePosition() + "\n") + "  ExpTValue: " + getExpansionTValue() + "\n") + "  POS: " + this.mTarget.getTranslation().toString() + "\n";
        DecimalFormat df = new DecimalFormat("0.00");
        String xpStr = df.format(this.mReducedExpansionHeightFactor);
        String beginStr = df.format(this.mPreviewExpandTextureCoordinateIntervalBegin);
        String endStr = df.format(this.mPreviewExpandTextureCoordinateIntervalEnd);
        return msg2 + "  CTF: (xpf, ba, be, end): (" + xpStr + ", " + beginStr + ", " + endStr + ")\n";
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListItemBehaviour
    public synchronized long increaseThreadSafeContentDataVersion() {
        int i;
        i = this.mThreadSafeTileDataVersion + 1;
        this.mThreadSafeTileDataVersion = i;
        return i;
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListItemBehaviour
    public synchronized long getThreadSafeContentDataVersion() {
        return this.mThreadSafeTileDataVersion;
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListItemBehaviour
    public void setId(long id) {
        this.mId = id;
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListItemBehaviour
    public long getId() {
        return this.mId;
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListItemBehaviour
    public boolean hasInfiniteViewAction() {
        return this.mHasInfiniteViewAction;
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListItemBehaviour
    public void setHasInfiniteViewAction(boolean hasInfiniteViewAction) {
        this.mHasInfiniteViewAction = hasInfiniteViewAction;
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListItemBehaviour
    public boolean isHighlighted() {
        return this.mHighlighted;
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListItemBehaviour
    public void setHighlighted(boolean highlighted) {
        this.mHighlighted = highlighted;
    }
}
