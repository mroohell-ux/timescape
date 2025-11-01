package com.sonyericsson.timescape.splinelist.behavior;

import android.content.Context;
import android.content.res.Resources;
import android.util.Log;
import android.util.Pair;
import com.sonyericsson.timescape.splinelist.SplineListBehaviour;
import com.sonyericsson.timescape.splinelist.SplineListCursorAdapter;
import com.sonyericsson.timescape.splinelist.SplineListItemBehaviour;
import com.sonyericsson.timescape.splinelist.SplineListItemNode;
import com.sonyericsson.timescape.splinelist.SplineListNode;
import com.sonyericsson.timescape.ui.R;
import com.sonyericsson.ui3d.core.behaviour.BehaviourCommon;
import com.sonyericsson.ui3d.core.math.Quaternion;
import com.sonyericsson.ui3d.core.math.Vector3f;
import com.sonyericsson.ui3d.core.node.Behaviour;
import com.sonyericsson.ui3d.core.node.Node;
import com.sonyericsson.ui3d.core.texture.MultiTexture;
import com.sonyericsson.ui3d.core.util.UI3DUtil;
import com.sonyericsson.ui3d.extended.curves.CachedCurve;
import com.sonyericsson.ui3d.extended.curves.CachedCurveFactory;
import com.sonyericsson.ui3d.extended.curves.Curve;
import com.sonyericsson.ui3d.extended.curves.CurveManager;
import com.sonyericsson.ui3d.extended.curves.MixedCurve;
import com.sonyericsson.ui3d.extended.math.CatmullRomTrapezFunction;
import com.sonyericsson.ui3d.extended.math.MixedTrapezFunction;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedList;

/* loaded from: classes.dex */
public class ListBehaviourCommon extends BehaviourCommon implements SplineListBehaviour, OnTileBehaviourListener {
    private static final int DELAY_BETWEEN_TIME_REFRESH = 25000;
    private static final int IDLE_LOAD_FREQUENCY = 6;
    private static final int INITIAL_DELAY_BETWEEN_INVALID_NODE_FIX = 1000;
    private static final int MAX_IDLE_CACHE_INDEX_DISTANCE = 12;
    private MixedTrapezFunction mAlphaFunction;
    private Context mContext;
    private CurveManager mCurveManager;
    private float mPreviewCurvePosition;
    private int mRotation;
    private int mSelectedNodeIndex;
    private SplineListCursorAdapter mSplineCursorAdapter;
    private ArrayList<Node> mTargetChildren;
    private SplineListNode mTargetList;
    private ArrayList<Node> mSortedTargetChildren = new ArrayList<>();
    private Comparator<Node> mNodeComparator = new NodeIndexComparator();
    private ArrayList<OnListBehaviourListener> mListBehaviourListeners = new ArrayList<>();
    private int mNbrListResetRequestsToWaitFor = 0;
    private int mIdleCacheIndexDistance = 1;
    private int mFrameCount = 0;
    private long mNbrOfIntroStarted = 0;
    private long mNbrOfIntroFinished = 0;
    private float mLastFrameTime = UI3DUtil.getMilliSecondsAsFloat();
    private MixedCurve mMixedCurve = null;
    private long mLastTimeRefresh = UI3DUtil.getMilliSecondsAsLong();
    private long mLastInvalidNodeFix = UI3DUtil.getMilliSecondsAsLong();
    private boolean mRefreshTileTransformsRequested = false;
    private float mDelayUntilNextInvalidNodeFix = 1000.0f;
    private SplineListItemBehaviour mMaxExpandedNode = null;

    public ListBehaviourCommon(Context context, int rotation) {
        this.mCurveManager = null;
        this.mRotation = 0;
        this.mCurveManager = new CurveManager(context);
        this.mContext = context;
        this.mRotation = rotation;
        initializeAlphaFunctions();
    }

    private void initializeAlphaFunctions() {
        this.mAlphaFunction = new MixedTrapezFunction(new CatmullRomTrapezFunction(CachedCurveFactory.createCachedCurveFromId(0)), new CatmullRomTrapezFunction(CachedCurveFactory.createCachedCurveFromId(1)));
    }

    private void createNewAlphaFunctions() throws Throwable {
        LinkedList<Vector3f> alphaEntriesOverview = new LinkedList<>();
        alphaEntriesOverview.add(new Vector3f(0.0f, 0.0f, 0.0f));
        alphaEntriesOverview.add(new Vector3f(0.1f, 0.2f, 0.0f));
        alphaEntriesOverview.add(new Vector3f(0.2f, 0.9f, 0.0f));
        alphaEntriesOverview.add(new Vector3f(0.3f, 1.0f, 0.0f));
        alphaEntriesOverview.add(new Vector3f(0.4f, 1.0f, 0.0f));
        alphaEntriesOverview.add(new Vector3f(0.5f, 1.0f, 0.0f));
        alphaEntriesOverview.add(new Vector3f(0.6f, 0.7f, 0.0f));
        alphaEntriesOverview.add(new Vector3f(0.7f, 0.2f, 0.0f));
        alphaEntriesOverview.add(new Vector3f(0.8f, 0.05f, 0.0f));
        alphaEntriesOverview.add(new Vector3f(0.9f, 0.0f, 0.0f));
        CatmullRomTrapezFunction alphaFunctionOverview = new CatmullRomTrapezFunction(alphaEntriesOverview);
        alphaFunctionOverview.dump("0");
        LinkedList<Vector3f> alphaEntriesPreview = new LinkedList<>();
        alphaEntriesPreview.add(new Vector3f(0.0f, 0.0f, 0.0f));
        alphaEntriesPreview.add(new Vector3f(0.1f, 0.2f, 0.0f));
        alphaEntriesPreview.add(new Vector3f(0.2f, 0.5f, 0.0f));
        alphaEntriesPreview.add(new Vector3f(0.3f, 1.0f, 0.0f));
        alphaEntriesPreview.add(new Vector3f(0.4f, 1.0f, 0.0f));
        alphaEntriesPreview.add(new Vector3f(0.5f, 1.0f, 0.0f));
        alphaEntriesPreview.add(new Vector3f(0.6f, 0.7f, 0.0f));
        alphaEntriesPreview.add(new Vector3f(0.7f, 0.2f, 0.0f));
        alphaEntriesPreview.add(new Vector3f(0.8f, 0.05f, 0.0f));
        alphaEntriesPreview.add(new Vector3f(0.9f, 0.0f, 0.0f));
        CatmullRomTrapezFunction alphaFunctionPreview = new CatmullRomTrapezFunction(alphaEntriesPreview);
        alphaFunctionPreview.dump("1");
        this.mAlphaFunction = new MixedTrapezFunction(alphaFunctionOverview, alphaFunctionPreview);
    }

    @Override // com.sonyericsson.ui3d.core.behaviour.BehaviourCommon, com.sonyericsson.ui3d.core.node.Behaviour, com.sonyericsson.timescape.splinelist.SplineListBehaviour
    public Behaviour setTarget(Node target) {
        super.setTarget(target);
        if (target instanceof SplineListNode) {
            this.mTargetList = (SplineListNode) target;
        }
        this.mTargetChildren = target.getChildren();
        return this;
    }

    @Override // com.sonyericsson.ui3d.core.behaviour.BehaviourCommon, com.sonyericsson.ui3d.core.node.Behaviour
    public void behave(long deltaTime) {
        long currentTime = UI3DUtil.getMilliSecondsAsLong();
        SplineListNode listNode = (SplineListNode) this.mTarget;
        this.mFrameCount++;
        if (this.mMixedCurve != null) {
            this.mMixedCurve.update(currentTime - this.mLastFrameTime);
            this.mAlphaFunction.setMixFactor(this.mMixedCurve.getTransformationValue());
        }
        this.mLastFrameTime = currentTime;
        if (currentTime - this.mLastTimeRefresh > 25000) {
            if (!listNode.isBusyScrolling()) {
                refreshTimeStamps();
            }
            this.mLastTimeRefresh = currentTime;
        }
        if (currentTime - this.mLastInvalidNodeFix > this.mDelayUntilNextInvalidNodeFix) {
            if (!listNode.isBusyScrolling()) {
                fixInvalidNodes();
            }
            this.mLastInvalidNodeFix = currentTime;
            if (this.mDelayUntilNextInvalidNodeFix < 1.1342745E38f) {
                this.mDelayUntilNextInvalidNodeFix *= 2.0f;
            }
        }
        refreshTileTransformsIfNeeded();
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListBehaviour
    public void createListItemBehaviours(Node child) {
        SplineStateBehaviour childBehaviour = (SplineStateBehaviour) child.getBehaviour();
        childBehaviour.setAlphaFunction(this.mAlphaFunction);
        IntroBehaviour introBehaviour = new IntroBehaviour(childBehaviour);
        introBehaviour.setStateId(4);
        introBehaviour.setTarget(child);
        introBehaviour.setListener(this);
        new SplineBehaviour(childBehaviour).setStateId(1).setTarget(child);
        new SwipeBehaviour(childBehaviour, this.mRotation).setStateId(2).setTarget(child);
        childBehaviour.setCurrentState(1);
        childBehaviour.setCurveManager(this.mCurveManager);
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListBehaviour
    public void updateListItems(float currentScrollOffset) {
        updateListItems(currentScrollOffset, false, false);
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListBehaviour
    public void updateListItems(float currentScrollOffset, boolean forceUpdate, boolean isResuming) {
        int times;
        int numberOfVisibleItems = this.mTargetList.getNumberOfVisibleItems();
        int listSize = this.mTargetList.getListSize();
        if (listSize > 0) {
            int size = this.mTargetChildren.size();
            for (int i = 0; i < size; i++) {
                Node child = this.mTargetChildren.get(i);
                SplineListItemBehaviour behaviour = (SplineListItemBehaviour) child.getBehaviour();
                SplineListItemNode itemNode = (SplineListItemNode) child;
                int index = behaviour.getIndex();
                float timeOffset = behaviour.getTimeOffset();
                float offset = timeOffset - currentScrollOffset;
                if (offset < 0.0f) {
                    times = (int) (offset - 1.0f);
                } else {
                    times = (int) offset;
                }
                if (times != 0) {
                    float itemOffset = timeOffset - times;
                    index += numberOfVisibleItems * times;
                    behaviour.setIndex(index);
                    boolean selected = index == this.mSelectedNodeIndex;
                    behaviour.setSelected(selected);
                    itemNode.setBackgroundInvalidated(true);
                    itemNode.setContentInvalidated(true);
                    behaviour.setTimeOffset(itemOffset);
                    behaviour.setScrollTime(currentScrollOffset);
                    if (!isResuming) {
                        behaviour.resetPreviewStates(true);
                        this.mSplineCursorAdapter.getNode(index, child);
                    }
                }
                child.setVisible(index >= 0 && index < listSize);
                behaviour.setScrollTime(currentScrollOffset);
            }
        }
        processInvalidatedNodes(isResuming);
        if (this.mNbrOfIntroStarted == 0) {
            runIntro();
        } else if (isResuming) {
            applyBehaviourOnChildren(4, null, false, new float[0]);
        }
    }

    private void refreshTimeStamps() {
        SplineListItemBehaviour behaviour;
        for (int idx = 0; idx < this.mTargetChildren.size(); idx++) {
            Node child = this.mTargetChildren.get(idx);
            SplineListItemNode listNode = null;
            if (child != null) {
                listNode = (SplineListItemNode) child;
            }
            if (listNode != null && (behaviour = (SplineListItemBehaviour) listNode.getBehaviour()) != null) {
                listNode.setContentInvalidated(true);
                this.mSplineCursorAdapter.getNode(behaviour.getIndex(), listNode);
            }
        }
    }

    private void cacheItemsInAdvance() {
        if (this.mIdleCacheIndexDistance > 0 && this.mIdleCacheIndexDistance < 12) {
            int minIndex = Integer.MAX_VALUE;
            int maxIndex = Integer.MIN_VALUE;
            Iterator i$ = this.mTargetChildren.iterator();
            while (i$.hasNext()) {
                Node child = i$.next();
                SplineListItemBehaviour behaviour = (SplineListItemBehaviour) child.getBehaviour();
                int nodeIndex = behaviour.getIndex();
                if (nodeIndex < minIndex) {
                    minIndex = nodeIndex;
                }
                if (nodeIndex > maxIndex) {
                    maxIndex = nodeIndex;
                }
            }
            this.mSplineCursorAdapter.getNode(this.mIdleCacheIndexDistance + maxIndex, null);
            this.mSplineCursorAdapter.getNode(minIndex - this.mIdleCacheIndexDistance, null);
            this.mIdleCacheIndexDistance++;
        }
    }

    public void runIntro() {
        applyBehaviourOnChildren(4, null, false, new float[0]);
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListBehaviour
    public void processInvalidatedNodes(boolean sort) {
        ArrayList<Node> tmpArray;
        int count;
        SplineListNode listNode = (SplineListNode) this.mTarget;
        if (!listNode.isBusyScrolling()) {
            if (sort) {
                tmpArray = this.mSortedTargetChildren;
                this.mSortedTargetChildren.clear();
                this.mSortedTargetChildren.addAll(this.mTargetChildren);
                Collections.sort(this.mSortedTargetChildren, this.mNodeComparator);
                count = this.mSortedTargetChildren.size();
            } else {
                tmpArray = this.mTargetChildren;
                count = this.mTargetChildren.size();
            }
            for (int i = 0; i < count; i++) {
                SplineListItemNode node = (SplineListItemNode) tmpArray.get(i);
                SplineListItemBehaviour behaviour = (SplineListItemBehaviour) node.getBehaviour();
                if (node.isVisible() && behaviour.getIndex() >= 0 && (node.hasInvalidatedContent() || node.hasInvalidatedBackground())) {
                    this.mSplineCursorAdapter.getNode(behaviour.getIndex(), node);
                }
            }
        }
    }

    private void refreshTileTransformsIfNeeded() {
        if (this.mRefreshTileTransformsRequested) {
            this.mRefreshTileTransformsRequested = false;
            int count = this.mTargetChildren.size();
            for (int i = 0; i < count; i++) {
                SplineListItemNode node = (SplineListItemNode) this.mTargetChildren.get(i);
                SplineListItemBehaviour behaviour = (SplineListItemBehaviour) node.getBehaviour();
                if (behaviour != null) {
                    behaviour.updateTransform(true);
                }
            }
        }
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListBehaviour
    public void requestTileTransformRefresh() {
        this.mRefreshTileTransformsRequested = true;
    }

    private void fixInvalidNodes() {
        MultiTexture texture;
        MultiTexture texture2;
        if (!isIntroOngoing() && !isSwiping()) {
            for (int i = 0; i < this.mTargetChildren.size(); i++) {
                Node child = this.mTargetChildren.get(i);
                SplineListItemBehaviour behaviour = null;
                SplineListItemNode splineListItemNode = null;
                if (child != null) {
                    behaviour = (SplineListItemBehaviour) child.getBehaviour();
                    splineListItemNode = (SplineListItemNode) child;
                }
                if (splineListItemNode != null && behaviour != null && splineListItemNode.isVisible() && behaviour.getIndex() >= 0) {
                    Node contentNode = splineListItemNode.getContentNode();
                    Node bgNode = splineListItemNode.getBackgroundNode();
                    boolean needsNewContent = false;
                    boolean needsNewBackground = false;
                    if (contentNode != null && (texture2 = contentNode.getEntity().getMultiTexture()) != null && !texture2.checkTextures() && !texture2.waitingForTexturesToGetLoaded()) {
                        needsNewContent = true;
                    }
                    if (bgNode != null && (texture = bgNode.getEntity().getMultiTexture()) != null && !texture.checkTextures() && !texture.waitingForTexturesToGetLoaded()) {
                        needsNewBackground = true;
                    }
                    if (!needsNewContent && !splineListItemNode.hasProperContentLoaded() && !splineListItemNode.hasInvalidatedContent() && !this.mSplineCursorAdapter.hasBackgroundWorkForNode(splineListItemNode)) {
                        needsNewContent = true;
                    }
                    if (!needsNewBackground && !splineListItemNode.hasProperBackgroundLoaded() && !splineListItemNode.hasInvalidatedBackground() && !this.mSplineCursorAdapter.hasBackgroundWorkForNode(splineListItemNode)) {
                        needsNewBackground = true;
                    }
                    if (needsNewContent) {
                        splineListItemNode.setContentInvalidated(true);
                    }
                    if (needsNewBackground) {
                        splineListItemNode.setBackgroundInvalidated(true);
                    }
                }
            }
            processInvalidatedNodes(false);
        }
    }

    public boolean switchToOverviewMode(boolean initiateTransform) {
        if (!isInPreviewMode()) {
            return false;
        }
        if (!isIntroOngoing()) {
            if (initiateTransform) {
                this.mMixedCurve.switchToOverview(false);
            }
            this.mCurveManager.setCurrentCurve(0);
            if (initiateTransform) {
                sendCallbackOverviewMode();
            }
        }
        return true;
    }

    private boolean switchToPreviewMode() {
        if (isInPreviewMode()) {
            return false;
        }
        this.mCurveManager.setCurrentCurve(1);
        this.mMixedCurve.switchToPreview(false);
        sendCallbackPreviewMode();
        return true;
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListBehaviour
    public void clickOnBackground() {
        switchToOverviewMode(true);
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListBehaviour
    public void setSelectedNode(int nodeIndex, boolean forceInfiniteView) {
        if (nodeIndex != -1) {
            SplineListItemNode selectedNode = (SplineListItemNode) getNodeFromIndex(nodeIndex);
            SplineStateBehaviour selectedNodeBehaviour = selectedNode != null ? (SplineStateBehaviour) selectedNode.getBehaviour() : null;
            Curve curve = this.mCurveManager.getCurve(2);
            if (selectedNodeBehaviour == null || curve == null) {
                return;
            }
            if (curve.getBumpFactor(selectedNodeBehaviour.getCurvePosition()) > 0.9f) {
                Runnable infiniteViewAction = null;
                if (forceInfiniteView || selectedNode.isCornerIntersected()) {
                    infiniteViewAction = this.mSplineCursorAdapter.getInfiniteViewAction(nodeIndex);
                }
                if (infiniteViewAction != null) {
                    infiniteViewAction.run();
                    return;
                }
                Runnable activityViewAction = this.mSplineCursorAdapter.getActivityViewAction(nodeIndex);
                if (activityViewAction != null) {
                    activityViewAction.run();
                    return;
                }
                return;
            }
            if (this.mSelectedNodeIndex != nodeIndex) {
                setNodeBehaviourSelected(this.mSelectedNodeIndex, false);
            }
            setNodeBehaviourSelected(nodeIndex, true);
            this.mSelectedNodeIndex = nodeIndex;
            if (!isInPreviewMode()) {
                switchToPreviewMode();
            }
        }
    }

    private Node getNodeFromIndex(int nodeIndex) {
        if (nodeIndex >= 0) {
            return this.mTargetChildren.get(nodeIndex % this.mTargetChildren.size());
        }
        return null;
    }

    private void setNodeBehaviourSelected(int nodeIndex, boolean selected) {
        Node nodeToSelect = getNodeFromIndex(nodeIndex);
        if (nodeToSelect != null) {
            SplineListItemBehaviour behaviour = (SplineListItemBehaviour) nodeToSelect.getBehaviour();
            behaviour.setSelected(selected);
        }
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListBehaviour
    public void setNodeBehaviourHighlight(int nodeIndex, boolean highlighted) {
        Node nodeToSelect = getNodeFromIndex(nodeIndex);
        if (nodeToSelect != null) {
            SplineListItemBehaviour behaviour = (SplineListItemBehaviour) nodeToSelect.getBehaviour();
            behaviour.setHighlighted(highlighted);
        }
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListBehaviour
    public int getSelectedNode() {
        return this.mSelectedNodeIndex;
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListBehaviour
    public void initializeCurves(float previewCurvePosition, int curveId) {
        int initCurveId = 0;
        if (curveId == 1) {
            initCurveId = 1;
        }
        this.mPreviewCurvePosition = previewCurvePosition;
        Resources resources = this.mContext.getResources();
        this.mCurveManager.addCurve(CachedCurveFactory.createCachedCurveFromId(resources.getInteger(R.integer.spline_overview_curve_id)), 0);
        this.mCurveManager.addCurve(CachedCurveFactory.createCachedCurveFromId(resources.getInteger(R.integer.spline_preview_curve_id)), 1);
        this.mCurveManager.setCurrentCurve(initCurveId);
        this.mMixedCurve = new MixedCurve(this.mCurveManager.getCurve(0), this.mCurveManager.getCurve(1), 300.0f);
        if (initCurveId == 1) {
            this.mMixedCurve.switchToPreview(true);
        } else {
            this.mMixedCurve.switchToOverview(true);
        }
        this.mCurveManager.addCurve(this.mMixedCurve, 2);
    }

    private void defineNewCurves(float previewCurvePosition) throws Resources.NotFoundException, NumberFormatException {
        this.mPreviewCurvePosition = previewCurvePosition;
        LinkedList<Pair<Float, Quaternion>> orientationPoints = new LinkedList<>();
        String[] directionStringArray = this.mContext.getResources().getStringArray(R.array.spline_state_default_orientation_direction);
        String[] upStringArray = this.mContext.getResources().getStringArray(R.array.spline_state_default_orientation_up);
        Float[] directionArray = new Float[15];
        Float[] upArray = new Float[15];
        for (int i = 0; i < directionStringArray.length; i++) {
            directionArray[i] = Float.valueOf(Float.parseFloat(directionStringArray[i]));
            upArray[i] = Float.valueOf(Float.parseFloat(upStringArray[i]));
        }
        orientationPoints.add(new Pair<>(Float.valueOf(0.0f), new Quaternion().lookAt(new Vector3f(directionArray[0].floatValue(), directionArray[1].floatValue(), directionArray[2].floatValue()).normalize(), new Vector3f(upArray[0].floatValue(), upArray[1].floatValue(), upArray[2].floatValue()).normalize())));
        orientationPoints.add(new Pair<>(Float.valueOf(0.25f), new Quaternion().lookAt(new Vector3f(directionArray[3].floatValue(), directionArray[4].floatValue(), directionArray[5].floatValue()).normalize(), new Vector3f(upArray[3].floatValue(), upArray[4].floatValue(), upArray[5].floatValue()).normalize())));
        orientationPoints.add(new Pair<>(Float.valueOf(0.5f), new Quaternion().lookAt(new Vector3f(directionArray[6].floatValue(), directionArray[7].floatValue(), directionArray[8].floatValue()).normalize(), new Vector3f(upArray[6].floatValue(), upArray[7].floatValue(), upArray[8].floatValue()).normalize())));
        orientationPoints.add(new Pair<>(Float.valueOf(0.75f), new Quaternion().lookAt(new Vector3f(directionArray[9].floatValue(), directionArray[10].floatValue(), directionArray[11].floatValue()).normalize(), new Vector3f(upArray[9].floatValue(), upArray[10].floatValue(), upArray[11].floatValue()).normalize())));
        orientationPoints.add(new Pair<>(Float.valueOf(1.0f), new Quaternion().lookAt(new Vector3f(directionArray[12].floatValue(), directionArray[13].floatValue(), directionArray[14].floatValue()).normalize(), new Vector3f(upArray[12].floatValue(), upArray[13].floatValue(), upArray[14].floatValue()).normalize())));
        Curve overviewCurve = new CachedCurve();
        this.mCurveManager.addAndParseCurve(overviewCurve, 0, R.xml.spline_state_default, 0, orientationPoints, null);
        orientationPoints.clear();
        String[] directionStringArray2 = this.mContext.getResources().getStringArray(R.array.spline_state_landscape_orientation_direction);
        String[] upStringArray2 = this.mContext.getResources().getStringArray(R.array.spline_state_landscape_orientation_up);
        for (int i2 = 0; i2 < directionStringArray2.length; i2++) {
            directionArray[i2] = Float.valueOf(Float.parseFloat(directionStringArray2[i2]));
            upArray[i2] = Float.valueOf(Float.parseFloat(upStringArray2[i2]));
        }
        orientationPoints.add(new Pair<>(Float.valueOf(0.0f), new Quaternion().lookAt(new Vector3f(directionArray[0].floatValue(), directionArray[1].floatValue(), directionArray[2].floatValue()).normalize(), new Vector3f(upArray[0].floatValue(), upArray[1].floatValue(), upArray[2].floatValue()).normalize())));
        orientationPoints.add(new Pair<>(Float.valueOf(0.25f), new Quaternion().lookAt(new Vector3f(directionArray[3].floatValue(), directionArray[4].floatValue(), directionArray[5].floatValue()).normalize(), new Vector3f(upArray[3].floatValue(), upArray[4].floatValue(), upArray[5].floatValue()).normalize())));
        orientationPoints.add(new Pair<>(Float.valueOf(0.5f), new Quaternion().lookAt(new Vector3f(directionArray[6].floatValue(), directionArray[7].floatValue(), directionArray[8].floatValue()).normalize(), new Vector3f(upArray[6].floatValue(), upArray[7].floatValue(), upArray[8].floatValue()).normalize())));
        Quaternion previewOrientation = new Quaternion();
        orientationPoints.add(new Pair<>(Float.valueOf(this.mPreviewCurvePosition - 0.03f), previewOrientation));
        orientationPoints.add(new Pair<>(Float.valueOf(this.mPreviewCurvePosition - 0.015f), previewOrientation));
        orientationPoints.add(new Pair<>(Float.valueOf(this.mPreviewCurvePosition), previewOrientation));
        orientationPoints.add(new Pair<>(Float.valueOf(this.mPreviewCurvePosition + 0.015f), previewOrientation));
        orientationPoints.add(new Pair<>(Float.valueOf(this.mPreviewCurvePosition + 0.03f), previewOrientation));
        orientationPoints.add(new Pair<>(Float.valueOf(0.8f), new Quaternion().lookAt(new Vector3f(directionArray[9].floatValue(), directionArray[10].floatValue(), directionArray[11].floatValue()).normalize(), new Vector3f(upArray[9].floatValue(), upArray[10].floatValue(), upArray[11].floatValue()).normalize())));
        orientationPoints.add(new Pair<>(Float.valueOf(1.0f), new Quaternion().lookAt(new Vector3f(directionArray[12].floatValue(), directionArray[13].floatValue(), directionArray[14].floatValue()).normalize(), new Vector3f(upArray[12].floatValue(), upArray[13].floatValue(), upArray[14].floatValue()).normalize())));
        Curve previewCurve = new CachedCurve();
        this.mCurveManager.addAndParseCurve(previewCurve, 1, R.xml.spline_state_preview, 0, orientationPoints, new Vector3f(0.0f, 0.0f, 0.0f));
        Resources resources = this.mContext.getResources();
        float bumpOffsetX = Float.parseFloat(resources.getString(R.string.spline_preview_curve_bump_offset_x));
        float bumpOffsetY = Float.parseFloat(resources.getString(R.string.spline_preview_curve_bump_offset_y));
        float bumpOffsetZ = Float.parseFloat(resources.getString(R.string.spline_preview_curve_bump_offset_z));
        float bumpRadius = Float.parseFloat(resources.getString(R.string.spline_preview_curve_bump_radius));
        previewCurve.addBump(this.mPreviewCurvePosition, bumpRadius, new Vector3f(bumpOffsetX, bumpOffsetY, bumpOffsetZ));
        this.mCurveManager.dumpCurves(new String[]{SplineListCursorAdapter.MAIN_SPLINE_SERVICE_ID + resources.getInteger(R.integer.spline_overview_curve_id), SplineListCursorAdapter.MAIN_SPLINE_SERVICE_ID + resources.getInteger(R.integer.spline_preview_curve_id)});
        this.mCurveManager.setCurrentCurve(0);
        this.mMixedCurve = new MixedCurve(overviewCurve, previewCurve, 300.0f);
        this.mMixedCurve.switchToOverview(true);
        this.mCurveManager.addCurve(this.mMixedCurve, 2);
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListBehaviour
    public boolean isSwiping() {
        boolean swipeAlreadyActive = false;
        for (int idx = 0; !swipeAlreadyActive && idx < this.mTargetChildren.size(); idx++) {
            if (((SplineStateBehaviour) this.mTargetChildren.get(idx).getBehaviour()).getCurrentState() == 2) {
                swipeAlreadyActive = true;
            }
        }
        return swipeAlreadyActive;
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListBehaviour
    public boolean swipe(float velocityX, float velocityY, float distance, float yPos, boolean setHighlight) {
        boolean swipeAlreadyActive = isSwiping();
        if (!swipeAlreadyActive) {
            float swipeCurvePosition = 1.0f - (yPos / this.mTargetList.getHeight());
            float shortestDistanceFromSwipePosition = Float.MAX_VALUE;
            float firstCurvePositionToAnimate = swipeCurvePosition;
            Iterator i$ = this.mTargetChildren.iterator();
            while (i$.hasNext()) {
                Node tileNode = i$.next();
                SplineListItemBehaviour tileBehaviour = (SplineListItemBehaviour) tileNode.getBehaviour();
                float distanceFromSwipePosition = Math.abs(tileBehaviour.getCurvePosition() - swipeCurvePosition);
                if (distanceFromSwipePosition < shortestDistanceFromSwipePosition) {
                    shortestDistanceFromSwipePosition = distanceFromSwipePosition;
                    firstCurvePositionToAnimate = tileBehaviour.getCurvePosition();
                }
            }
            this.mNbrListResetRequestsToWaitFor = 1;
            applyBehaviourOnChildren(2, null, setHighlight, velocityX, velocityY, firstCurvePositionToAnimate);
            switchToOverviewMode(true);
            return true;
        }
        return true;
    }

    private void resetSplineList(boolean setHighlight) throws IllegalArgumentException {
        this.mTargetList.invalidateViews(setHighlight);
    }

    public void addListBehaviourListener(OnListBehaviourListener listBehaviourListener) {
        this.mListBehaviourListeners.add(listBehaviourListener);
    }

    private void applyBehaviourOnChildren(int behaviour, Node excludedNode, boolean setHighlight, float... params) {
        if (this.mNbrOfIntroFinished < this.mNbrOfIntroStarted) {
            this.mNbrOfIntroFinished = this.mNbrOfIntroStarted;
        }
        if (behaviour == 4) {
            this.mNbrOfIntroStarted++;
        }
        Iterator i$ = this.mTargetChildren.iterator();
        while (i$.hasNext()) {
            Node node = i$.next();
            if (node != excludedNode) {
                SplineListItemNode tileNode = (SplineListItemNode) node;
                SplineStateBehaviour tileBehaviour = (SplineStateBehaviour) tileNode.getBehaviour();
                if (behaviour == 2) {
                    SwipeBehaviour swipeBehaviour = (SwipeBehaviour) tileBehaviour.getBehaviourFromState(behaviour);
                    swipeBehaviour.initialize(params[0], params[1], params[2], setHighlight);
                } else if (behaviour == 4) {
                    IntroBehaviour introBehaviour = (IntroBehaviour) tileBehaviour.getBehaviourFromState(behaviour);
                    introBehaviour.initialize(this.mAlphaFunction.getValue(0.1f, 0.9f, tileBehaviour.getCurvePosition()));
                    sendCallbackIntroStart();
                }
                tileBehaviour.setCurrentState(behaviour);
            }
        }
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListBehaviour
    public boolean isInPreviewMode() {
        return this.mCurveManager.getCurrentCurveId() == 1;
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListBehaviour
    public void setViewMode(boolean enablePreviewMode) {
        if (enablePreviewMode) {
            switchToPreviewMode();
        } else {
            switchToOverviewMode(true);
        }
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListBehaviour
    public void itemSelected(int selectedIndex, boolean forceInfiniteView) {
        setSelectedNode(selectedIndex, forceInfiniteView);
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListBehaviour
    public void hasSnapped(int index) {
        processInvalidatedNodes(false);
        this.mIdleCacheIndexDistance = 1;
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListBehaviour
    public void willSnap(int index) {
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListBehaviour
    public void willScroll() {
        this.mIdleCacheIndexDistance = 12;
        this.mDelayUntilNextInvalidNodeFix = 1000.0f;
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListBehaviour
    public void setSplineCursorAdapter(SplineListCursorAdapter splineCursorAdapter) {
        this.mSplineCursorAdapter = splineCursorAdapter;
    }

    public float getPreviewCurvePosition() {
        return this.mPreviewCurvePosition;
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListBehaviour
    public boolean addListResetRequest(boolean setHighlight) throws IllegalArgumentException {
        if (this.mNbrListResetRequestsToWaitFor > 0) {
            this.mNbrListResetRequestsToWaitFor--;
            if (this.mNbrListResetRequestsToWaitFor == 0) {
                resetSplineList(setHighlight);
                return true;
            }
        }
        return false;
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListBehaviour
    public boolean onKeyBack() {
        return switchToOverviewMode(true);
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListBehaviour
    public void debugDump() {
        Log.d(UI3DUtil.LOG_TAG, "\nListBehaviourCommon, dumping nodes\n");
        Iterator i$ = this.mTargetChildren.iterator();
        while (i$.hasNext()) {
            Node node = i$.next();
            SplineListItemNode tileNode = (SplineListItemNode) node;
            SplineListItemBehaviour tileBehaviour = (SplineListItemBehaviour) tileNode.getBehaviour();
            String msg = tileBehaviour.toString();
            Log.d(UI3DUtil.LOG_TAG, msg);
        }
    }

    private void sendCallbackIntroFinished() {
        Iterator i$ = this.mListBehaviourListeners.iterator();
        while (i$.hasNext()) {
            OnListBehaviourListener listListener = i$.next();
            listListener.onIntroEnd();
        }
    }

    private void sendCallbackIntroStart() {
        Iterator i$ = this.mListBehaviourListeners.iterator();
        while (i$.hasNext()) {
            OnListBehaviourListener listListener = i$.next();
            listListener.onIntroStart();
        }
    }

    private void sendCallbackPreviewMode() {
        Iterator i$ = this.mListBehaviourListeners.iterator();
        while (i$.hasNext()) {
            OnListBehaviourListener listListener = i$.next();
            listListener.onPreviewMode();
        }
    }

    private void sendCallbackOverviewMode() {
        Iterator i$ = this.mListBehaviourListeners.iterator();
        while (i$.hasNext()) {
            OnListBehaviourListener swipeListener = i$.next();
            swipeListener.onOverviewMode();
        }
    }

    @Override // com.sonyericsson.timescape.splinelist.behavior.OnTileBehaviourListener
    public void onTileIntroEnd() {
        if (this.mNbrOfIntroFinished == 0) {
            sendCallbackIntroFinished();
        }
        this.mNbrOfIntroFinished = this.mNbrOfIntroStarted;
    }

    @Override // com.sonyericsson.timescape.splinelist.behavior.OnTileBehaviourListener
    public void onTileIntroStart() {
    }

    private boolean isIntroOngoing() {
        return this.mNbrOfIntroStarted != this.mNbrOfIntroFinished;
    }

    private static class NodeIndexComparator implements Comparator<Node>, Serializable {
        private static final long serialVersionUID = 1;

        private NodeIndexComparator() {
        }

        @Override // java.util.Comparator
        public int compare(Node firstNode, Node secondNode) {
            if (!(firstNode instanceof SplineListItemNode) || !(secondNode instanceof SplineListItemNode)) {
                return 0;
            }
            int firstIndex = ((SplineListItemBehaviour) ((SplineListItemNode) firstNode).getBehaviour()).getIndex();
            int secondIndex = ((SplineListItemBehaviour) ((SplineListItemNode) secondNode).getBehaviour()).getIndex();
            return firstIndex - secondIndex;
        }
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListBehaviour
    public SplineListItemBehaviour getMaxExpandedNode() {
        return this.mMaxExpandedNode;
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListBehaviour
    public void setMaxExpandedNode(SplineListItemBehaviour node) {
        this.mMaxExpandedNode = node;
    }
}
