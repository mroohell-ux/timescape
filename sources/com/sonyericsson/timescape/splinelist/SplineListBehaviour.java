package com.sonyericsson.timescape.splinelist;

import com.sonyericsson.ui3d.core.node.Behaviour;
import com.sonyericsson.ui3d.core.node.Node;

/* loaded from: classes.dex */
public interface SplineListBehaviour {
    public static final int CURVE_ID_MIXED = 2;
    public static final int CURVE_ID_OVERVIEW = 0;
    public static final int CURVE_ID_OVERVIEW_NEW = 0;
    public static final int CURVE_ID_PREVIEW = 1;
    public static final float ENTER_PREVIEW_ANIMATION_DURATION = 300.0f;
    public static final int INTRO_BEHAVIOUR = 4;
    public static final float LEAVE_PREVIEW_ANIMATION_DURATION = 300.0f;
    public static final int PREVIEW_BEHAVIOUR = 3;
    public static final int SPLINE_BEHAVIOUR = 1;
    public static final int SWIPE_BEHAVIOUR = 2;
    public static final int SWIPE_TO_LEFT = 0;
    public static final int SWIPE_TO_RIGHT = 1;

    boolean addListResetRequest(boolean z);

    void behave(long j);

    void clickOnBackground();

    void createListItemBehaviours(Node node);

    void debugDump();

    SplineListItemBehaviour getMaxExpandedNode();

    int getSelectedNode();

    void hasSnapped(int i);

    void initializeCurves(float f, int i);

    boolean isInPreviewMode();

    boolean isSwiping();

    void itemSelected(int i, boolean z);

    boolean onKeyBack();

    void processInvalidatedNodes(boolean z);

    void requestTileTransformRefresh();

    void setMaxExpandedNode(SplineListItemBehaviour splineListItemBehaviour);

    void setNodeBehaviourHighlight(int i, boolean z);

    void setSelectedNode(int i, boolean z);

    void setSplineCursorAdapter(SplineListCursorAdapter splineListCursorAdapter);

    Behaviour setTarget(Node node);

    void setViewMode(boolean z);

    boolean swipe(float f, float f2, float f3, float f4, boolean z);

    void updateListItems(float f);

    void updateListItems(float f, boolean z, boolean z2);

    void willScroll();

    void willSnap(int i);
}
