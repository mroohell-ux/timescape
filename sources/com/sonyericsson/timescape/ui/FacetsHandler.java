package com.sonyericsson.timescape.ui;

import android.app.Activity;
import android.content.Context;
import android.content.res.Resources;
import android.os.Handler;
import android.os.Message;
import android.view.View;
import android.view.animation.AlphaAnimation;
import com.sonyericsson.timescape.splinelist.behavior.OnListBehaviourListener;
import com.sonyericsson.timescape.ui.adapter.FacetsSourcesAdapter;
import com.sonyericsson.timescape.ui.adapter.utilities.ChangeSourceEvent;
import com.sonyericsson.timescape.ui.adapter.utilities.EventStreamSourceManager;
import com.sonyericsson.timescape.ui.splineview.SplineView;
import com.sonyericsson.ui.components.facets.CircularController;
import com.sonyericsson.ui.components.facets.ContentArea;
import com.sonyericsson.ui.components.facets.NavigationArea;
import com.sonyericsson.ui3d.core.util.UI3DUtil;

/* loaded from: classes.dex */
public class FacetsHandler implements ContentArea, OnListBehaviourListener {
    private Context mContext;
    private View mEnforceRedraw;
    private NavigationArea mNavigationArea;
    private ContentArea.OnSelectedPosChangedListener mOnSelectedPosChangedListener;
    private boolean mShowFacets;
    private EventStreamSourceManager mSourceManager;
    private SplineView mSplineView;
    private StatusHandler mStatusHandler;
    private UpdateFromListHandler mListHandler = new UpdateFromListHandler();
    private boolean mInitialized = false;
    private boolean mIsPaused = false;

    public FacetsHandler(Context context, SplineView splineView, StatusHandler statusHandler, boolean showFacets) {
        this.mShowFacets = true;
        this.mContext = context;
        this.mSplineView = splineView;
        this.mStatusHandler = statusHandler;
        this.mShowFacets = showFacets;
    }

    public void init(FacetsSourcesAdapter adapter) {
        this.mNavigationArea = (NavigationArea) ((Activity) this.mContext).findViewById(R.id.navigation);
        this.mEnforceRedraw = ((Activity) this.mContext).findViewById(R.id.enforce_redraw);
        if (this.mNavigationArea != null) {
            this.mNavigationArea.setSetSelectionSkipCallbackMode(true);
            this.mNavigationArea.setContentArea(this);
            this.mNavigationArea.setCircular(true);
            if (adapter != null) {
                this.mNavigationArea.setAdapter(adapter, new CircularController() { // from class: com.sonyericsson.timescape.ui.FacetsHandler.1
                    @Override // com.sonyericsson.ui.components.facets.CircularController
                    public int getExtraPadding(int nbrOfItems) throws Resources.NotFoundException {
                        int iconWidth = FacetsHandler.this.mContext.getResources().getDimensionPixelOffset(R.dimen.facets_default_iconic_item_width);
                        if (nbrOfItems <= 3) {
                            return iconWidth;
                        }
                        if (nbrOfItems != 4) {
                            return 0;
                        }
                        int extraPadding = (iconWidth / 2) + 0;
                        return extraPadding;
                    }

                    @Override // com.sonyericsson.ui.components.facets.CircularController
                    public int getMinNbrItemsForCircularity() {
                        return 3;
                    }
                });
            }
            this.mSplineView.setListBehaviourListener(this);
            if (!this.mInitialized) {
                this.mInitialized = true;
                onInitialized();
            }
        }
    }

    public boolean isInitialized() {
        return this.mInitialized;
    }

    public int getSelection() {
        return this.mNavigationArea.getSelection();
    }

    public void selectInNavigationArea(int position) {
        if (this.mOnSelectedPosChangedListener != null) {
            this.mOnSelectedPosChangedListener.onPositionChangedAbs(position);
        }
        this.mStatusHandler.updateStatus(position);
    }

    @Override // com.sonyericsson.ui.components.facets.ContentArea
    public void setCircular(boolean circular) {
    }

    @Override // com.sonyericsson.ui.components.facets.ContentArea
    public void setOnSelectedPosChangedListener(ContentArea.OnSelectedPosChangedListener onSelectedPosChangedListener) {
        this.mOnSelectedPosChangedListener = onSelectedPosChangedListener;
    }

    @Override // com.sonyericsson.ui.components.facets.ContentArea
    public void setOnTouchListener(ContentArea.OnTouchListener onTouchListener) {
    }

    @Override // com.sonyericsson.ui.components.facets.ContentArea
    public void setOnTranslateListner(ContentArea.OnTranslateListner onTranslateListner) {
    }

    @Override // com.sonyericsson.ui.components.facets.ContentArea
    public void setPosition(int position, ContentArea.Direction direction) {
        if (!this.mIsPaused) {
            this.mStatusHandler.updateStatus(position);
            ChangeSourceEvent event = new ChangeSourceEvent();
            event.eventType = 1;
            if (direction == ContentArea.Direction.SCROLLED_LEFT) {
                event.direction = 2;
            } else {
                event.direction = 1;
            }
            event.position = position;
            this.mSourceManager.addChangeSourceEvent(event);
            UI3DUtil.enableRedraw();
            return;
        }
        int pos = this.mSourceManager.getPositionBySourceId(this.mSourceManager.getCurrentServiceId());
        selectInNavigationArea(pos);
    }

    @Override // com.sonyericsson.timescape.splinelist.behavior.OnListBehaviourListener
    public void onOverviewMode() {
        Message msg = new Message();
        msg.obj = new Action(1, 1);
        this.mListHandler.sendMessage(msg);
    }

    @Override // com.sonyericsson.timescape.splinelist.behavior.OnListBehaviourListener
    public void onPreviewMode() {
        Message msg = new Message();
        msg.obj = new Action(1, 0);
        this.mListHandler.sendMessage(msg);
    }

    public void onInitialized() {
        Message msg = new Message();
        msg.obj = new Action(2, -1);
        this.mListHandler.sendMessage(msg);
    }

    class UpdateFromListHandler extends Handler {
        UpdateFromListHandler() {
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            Action action = (Action) msg.obj;
            if (action.getType() == 0) {
                int pos = action.getParam();
                FacetsHandler.this.selectInNavigationArea(pos);
                return;
            }
            if (action.getType() == 1) {
                if (action.getParam() == 0) {
                    FacetsHandler.this.mShowFacets = false;
                    FacetsHandler.this.animateVisibility(8);
                    return;
                } else {
                    if (action.getParam() == 1) {
                        FacetsHandler.this.mShowFacets = true;
                        FacetsHandler.this.animateVisibility(0);
                        return;
                    }
                    return;
                }
            }
            if (action.getType() == 2) {
                if (FacetsHandler.this.mNavigationArea.getVisibility() == 0 || !FacetsHandler.this.mShowFacets) {
                    if (FacetsHandler.this.mNavigationArea.getVisibility() != 8 && !FacetsHandler.this.mShowFacets) {
                        FacetsHandler.this.animateVisibility(8);
                        return;
                    }
                    return;
                }
                FacetsHandler.this.animateVisibility(0);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void animateVisibility(int visibility) {
        if (visibility == 0) {
            this.mStatusHandler.setVisible(true);
            AlphaAnimation alpha = new AlphaAnimation(0.0f, 1.0f);
            alpha.setFillAfter(false);
            alpha.setDuration(700L);
            alpha.setStartOffset(0L);
            this.mNavigationArea.setAnimation(alpha);
            this.mNavigationArea.setVisibility(0);
            this.mEnforceRedraw.setVisibility(0);
            return;
        }
        this.mStatusHandler.setVisible(false);
        AlphaAnimation alpha2 = new AlphaAnimation(1.0f, 0.0f);
        alpha2.setFillAfter(false);
        alpha2.setDuration(500L);
        alpha2.setStartOffset(0L);
        this.mNavigationArea.setAnimation(alpha2);
        this.mNavigationArea.setVisibility(4);
        this.mEnforceRedraw.setVisibility(8);
    }

    private static class Action {
        public static final int IN_OVERVIEW_MODE = 1;
        public static final int IN_PREVIEW_MODE = 0;
        public static final int NO_VALUE = -1;
        public static final int TYPE_CHANGED_POSITION = 0;
        public static final int TYPE_CHANGED_VIEW_MODE = 1;
        public static final int TYPE_INITIALIZED = 2;
        private int mParam;
        private int mType;

        public Action(int type, int param) {
            this.mType = -1;
            this.mParam = -1;
            this.mType = type;
            this.mParam = param;
        }

        public int getType() {
            return this.mType;
        }

        public int getParam() {
            return this.mParam;
        }
    }

    @Override // com.sonyericsson.timescape.splinelist.behavior.OnListBehaviourListener
    public void onIntroEnd() {
    }

    @Override // com.sonyericsson.timescape.splinelist.behavior.OnListBehaviourListener
    public void onExitEnd() {
    }

    @Override // com.sonyericsson.timescape.splinelist.behavior.OnListBehaviourListener
    public void onExitStart() {
    }

    @Override // com.sonyericsson.timescape.splinelist.behavior.OnListBehaviourListener
    public void onIntroStart() {
    }

    public void onSourceChanged(int position) {
        Message msg = new Message();
        msg.obj = new Action(0, position);
        this.mListHandler.sendMessage(msg);
    }

    public void setSourceManager(EventStreamSourceManager sourceManager) {
        this.mSourceManager = sourceManager;
    }

    public void setPaused(boolean pause) {
        this.mIsPaused = pause;
    }
}
