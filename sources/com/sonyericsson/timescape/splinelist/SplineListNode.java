package com.sonyericsson.timescape.splinelist;

import android.app.Activity;
import android.content.Context;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.util.Log;
import android.view.Display;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import com.sonyericsson.timescape.SplineActivityBundle;
import com.sonyericsson.timescape.ui.R;
import com.sonyericsson.timescape.ui.adapter.EventStreamCursorAdapter;
import com.sonyericsson.timescape.ui.adapter.utilities.ChangeSourceEvent;
import com.sonyericsson.timescape.ui.adapter.utilities.EventStreamContentProvider;
import com.sonyericsson.timescape.ui.adapter.utilities.EventStreamSourceManager;
import com.sonyericsson.timescape.ui.adapter.utilities.SourceChangedListener;
import com.sonyericsson.ui3d.core.animation.Tween;
import com.sonyericsson.ui3d.core.easing.Bounce;
import com.sonyericsson.ui3d.core.easing.Cubic;
import com.sonyericsson.ui3d.core.easing.Easing;
import com.sonyericsson.ui3d.core.easing.Quad;
import com.sonyericsson.ui3d.core.engine.UI3DEngine;
import com.sonyericsson.ui3d.core.mesh.Ray;
import com.sonyericsson.ui3d.core.node.Behaviour;
import com.sonyericsson.ui3d.core.node.Node;
import com.sonyericsson.ui3d.core.util.UI3DUtil;
import java.util.HashMap;
import java.util.Iterator;
import java.util.MissingResourceException;

/* loaded from: classes.dex */
public class SplineListNode extends Node implements View.OnTouchListener, CursorListener, EventStreamSourceManager.EventStreamManagerListener {
    private static final int ACTIVATE_SCROLL_ITEM_LIMIT = 2;
    private static final double APPROX_DISTANCE_BETWEEN_ITEMS_COEFF = 2.0d;
    private static final int BOUNCE_MAX_ITEMS = 0;
    private static final boolean FIRST_ITEM_IS_LATEST = true;
    private static final float FLING_THRESHOLD = 200.0f;
    private static final double FRICTION_COEFF = 1400.0d;
    private static final long IDLE_TIME = 5000;
    private static final int MIN_SWIPE_X_VELOCITY = 1500;
    private static final int NEW_EVENT_ANIMATION_TIME = 11;
    public static final float POS_OF_SELECTED = 2.0f;
    private static final int SCROLLING_AUTOMATICALLY = 1;
    private static final int SCROLLING_MANUALLY = 0;
    private static final int SNAPTIME = 1000;
    private static final int SWIPE_DISTANCE_THRESHOLD = 100;
    private static final String TAG = "SplineListNode";
    private static HashMap<String, MapItem> sCurrentIndexMap;
    private Easing mBounce;
    private Context mContext;
    private Easing mCubic;
    private int mCurrentIndex;
    float mCurrentScrollOffset;
    public long mFlingStart;
    private boolean mForcedUpdate;
    private SplineActivityBundle.GLBundle mGLBundle;
    private boolean mGLBundleHasBeenUsed;
    private GestureDetector mGestureDetector;
    private int mHeight;
    private long mIdleTime;
    private InputMonitorRequest mInputMonitor;
    private EventStreamSourceManager mInputStreamSourceManager;
    private boolean mIsConfigurationRestart;
    private boolean mIsDirty;
    private SplineListBehaviour mListBehaviour;
    private int mListCount;
    private float mMaxScrollValue;
    private float mMinScrollValue;
    private int mNbrOfChildrenNodes;
    private float mOffset;
    private Easing mQuad;
    private int mRotation;
    private Tween mScrollToAnimation;
    private int mSelectedIndex;
    private float mSnapOffset;
    private SplineListCursorAdapter mSplineCursorAdapter;
    private SplineListItemFactory mSplineListFactory;
    private boolean mStartInPreviewMode;
    private int mState;
    private float mStep;
    private int mWidth;
    private boolean mWillScrollSent;

    public SplineListNode(Context context, SplineListItemFactory factory, Node parent, final int rotation, boolean startInPreviewMode) throws MissingResourceException {
        super(parent);
        this.mListCount = -1;
        this.mMaxScrollValue = 0.0f;
        this.mMinScrollValue = 0.0f;
        this.mCurrentScrollOffset = 0.0f;
        this.mIsDirty = true;
        this.mState = 0;
        this.mCurrentIndex = 0;
        this.mSelectedIndex = -1;
        this.mWillScrollSent = false;
        this.mSplineListFactory = null;
        this.mCubic = new Cubic();
        this.mQuad = new Quad();
        this.mForcedUpdate = false;
        this.mIdleTime = 5000L;
        this.mStartInPreviewMode = false;
        this.mIsConfigurationRestart = false;
        this.mContext = context;
        this.mSplineListFactory = factory;
        this.mStartInPreviewMode = startInPreviewMode;
        this.mRotation = rotation;
        this.mSnapOffset = Float.parseFloat(context.getResources().getString(R.string.spline_snap_offset));
        Display display = ((WindowManager) this.mContext.getSystemService("window")).getDefaultDisplay();
        this.mContext.getResources().getConfiguration().locale.getISO3Language();
        this.mNbrOfChildrenNodes = this.mContext.getResources().getInteger(R.integer.spline_nbr_of_tiles);
        this.mWidth = display.getWidth();
        this.mHeight = display.getHeight();
        this.mStep = 1.0f / this.mNbrOfChildrenNodes;
        initialize();
        this.mInputMonitor = new InputMonitorRequest();
        ((Activity) this.mContext).runOnUiThread(new Runnable() { // from class: com.sonyericsson.timescape.splinelist.SplineListNode.1
            @Override // java.lang.Runnable
            public void run() {
                SplineListNode.this.mGestureDetector = new GestureDetector(new SplineListGestureListener(SplineListNode.this.mInputMonitor, SplineListNode.this.mHeight, rotation));
            }
        });
    }

    private void initialize() {
        setMaxScrollValue((((this.mListCount - this.mNbrOfChildrenNodes) + 0) * this.mStep) - (this.mSnapOffset * this.mStep));
        this.mMinScrollValue = ((-((this.mNbrOfChildrenNodes - 2.0f) + 0.0f)) * this.mStep) - (this.mSnapOffset * this.mStep);
    }

    public void reinitializeSplineItems(Bitmap tileMask, Bitmap frame) {
        if (this.mChildren != null) {
            int size = this.mChildren.size();
            for (int i = 0; i < size; i++) {
                SplineListItemNode child = (SplineListItemNode) this.mChildren.get(i);
                this.mSplineListFactory.reinitializeTile(this.mContext, child, tileMask, frame);
                child.setBackgroundInvalidated(true);
                child.setContentInvalidated(true);
            }
            this.mListBehaviour.updateListItems(this.mCurrentScrollOffset, true, true);
        }
    }

    public void createSplineItems(Bitmap tileMask, Bitmap frame, SplineActivityBundle.GLBundle glBundle) throws IllegalArgumentException {
        EventStreamCursorAdapter.ContentTextureInfo temp;
        boolean currentLanguageIsRtl = isRtlLanguage(this.mContext.getResources().getConfiguration().locale.getISO3Language());
        int currentOrientation = this.mContext.getResources().getConfiguration().orientation;
        this.mCurrentScrollOffset = getTheTopOfTheList();
        int realListCount = this.mSplineCursorAdapter.getCount();
        this.mGLBundle = glBundle;
        this.mGLBundleHasBeenUsed = this.mGLBundle == null;
        if (realListCount != -1 && glBundle != null && glBundle.mSplineItemIndex <= this.mListCount) {
            this.mIsConfigurationRestart = true;
            this.mCurrentIndex = glBundle.mSplineItemIndex;
            if (glBundle.mLastOrientation != currentOrientation && glBundle.mLastOrientation != 0) {
                if (currentLanguageIsRtl) {
                    this.mCurrentIndex = (this.mListCount - this.mCurrentIndex) - 1;
                }
            } else if (currentOrientation == 2 && currentLanguageIsRtl != glBundle.mLastLanguageWasRtl) {
                this.mCurrentIndex = (this.mListCount - this.mCurrentIndex) - 1;
            }
            this.mGLBundleHasBeenUsed = true;
        }
        int item = 0;
        while (item < this.mNbrOfChildrenNodes) {
            int index = item;
            float itemScrollOffset = (this.mCurrentScrollOffset + 1.0f) - (this.mStep * item);
            SplineListItemNode child = this.mSplineListFactory.createTile(this.mContext, this, itemScrollOffset, tileMask, frame);
            child.setVisible(item < this.mListCount);
            this.mListBehaviour.createListItemBehaviours(child);
            SplineListItemBehaviour behaviour = (SplineListItemBehaviour) child.getBehaviour();
            child.setBackgroundInvalidated(true);
            child.setContentInvalidated(true);
            behaviour.setIndex(index);
            behaviour.setTimeOffset(itemScrollOffset);
            behaviour.setScrollTime(this.mCurrentScrollOffset);
            if (glBundle != null && glBundle.mTextureInfo != null && index < glBundle.mTextureInfo.size() && (temp = glBundle.mTextureInfo.get(index)) != null) {
                behaviour.setExpansionParameters(temp.mReducedExpansionFactor, temp.mPreviewExpandTextureCoordinateIntervalBegin, temp.mPreviewExpandTextureCoordinateIntervalEnd);
            }
            item++;
        }
        if (glBundle == null) {
            snapToInitialPosition();
        } else {
            snapToItem(this.mCurrentIndex);
        }
    }

    private void resetSplineItems(boolean setHighlight) throws IllegalArgumentException {
        if (this.mGLBundle != null) {
            if (this.mGLBundle.mSourceId != null && this.mGLBundle.mSourceId.equals(this.mSplineCursorAdapter.getCurrentSourceId())) {
                if (this.mGLBundleHasBeenUsed) {
                    this.mGLBundle = null;
                    return;
                }
            } else {
                this.mGLBundleHasBeenUsed = true;
                this.mGLBundle = null;
            }
        } else {
            this.mGLBundleHasBeenUsed = true;
        }
        this.mCurrentScrollOffset = getTheTopOfTheList();
        if (this.mScrollToAnimation != null) {
            this.mScrollToAnimation.setDone(true);
        }
        this.mState = 0;
        int index = 0;
        while (index < this.mChildren.size()) {
            float itemScrollOffset = (this.mCurrentScrollOffset + 1.0f) - (this.mStep * index);
            SplineListItemNode child = (SplineListItemNode) this.mChildren.get(index);
            child.setVisible(index < this.mListCount);
            SplineListItemBehaviour behaviour = (SplineListItemBehaviour) child.getBehaviour();
            behaviour.resetPreviewStates(true);
            child.setBackgroundInvalidated(true);
            child.setContentInvalidated(true);
            this.mSplineCursorAdapter.getNode(index, child);
            behaviour.setIndex(index);
            behaviour.setTimeOffset(itemScrollOffset);
            behaviour.setScrollTime(this.mCurrentScrollOffset);
            behaviour.setHighlighted(false);
            index++;
        }
        if (this.mGLBundleHasBeenUsed) {
            snapToInitialPosition();
        } else {
            snapToItem(this.mGLBundle.mSplineItemIndex);
            this.mGLBundleHasBeenUsed = true;
        }
        if (setHighlight) {
            Node selectedNode = get(this.mCurrentIndex % this.mChildren.size());
            SplineListItemBehaviour splineListItemBehaviour = (SplineListItemBehaviour) selectedNode.getBehaviour();
            splineListItemBehaviour.setHighlighted(true);
        }
        this.mListBehaviour.updateListItems(this.mCurrentScrollOffset, true, false);
    }

    public void scrollToItem(int index) {
        scrollToItem(index, 300);
    }

    private void scrollToItem(int index, int time) {
        int easingMode;
        int index2 = Math.max(Math.min(index, this.mListCount + 0), 0);
        if (this.mCurrentIndex == index2) {
            time = SNAPTIME;
        }
        if (this.mScrollToAnimation != null) {
            if (index2 < 0 || index2 > this.mListCount) {
                this.mBounce = new Bounce(this.mMinScrollValue, getMaxScrollValue(), this.mQuad);
                this.mScrollToAnimation.setEasing(this.mBounce);
                easingMode = 2;
            } else {
                easingMode = 1;
                this.mScrollToAnimation.setEasing(this.mCubic);
            }
            this.mState = 1;
            this.mScrollToAnimation.initialize(this.mCurrentScrollOffset, indexToSelectedOffset(index2), time, easingMode);
            this.mWillScrollSent = false;
            this.mCurrentIndex = index2;
        }
    }

    public void setHighlightToItem(int index, boolean highlight) {
        if (this.mListBehaviour != null) {
            this.mListBehaviour.setNodeBehaviourHighlight(index, highlight);
        }
    }

    public void snapToItem(int index) {
        setScrollOffset(indexToSelectedOffset(index));
        this.mCurrentIndex = index;
        this.mWillScrollSent = false;
    }

    private float indexToSelectedOffset(int index) {
        return (getTheTopOfTheList() - (index * this.mStep)) + (this.mStep * 2.0f) + (this.mSnapOffset * this.mStep);
    }

    private void snapToInitialPosition() throws IllegalArgumentException {
        int initialPos;
        if ((this.mRotation == 1 || this.mRotation == 3) && this.mListCount == 1) {
            initialPos = 0;
        } else {
            initialPos = getStoredPosition();
        }
        snapToItem(initialPos);
        this.mListBehaviour.setViewMode(getStoredIsInPreviewMode());
    }

    @Override // com.sonyericsson.ui3d.core.node.Node
    public void update(long deltaTime) {
        if (this.mListBehaviour != null && !this.mListBehaviour.isSwiping()) {
            if (this.mInputStreamSourceManager != null) {
                this.mInputStreamSourceManager.processChangeSourceEvent();
            }
        } else {
            this.mInputMonitor.reset();
        }
        this.mIdleTime -= deltaTime;
        if (this.mInputMonitor.isDownRequested()) {
            setHighlightToItem(this.mCurrentIndex, false);
            this.mOffset = this.mCurrentScrollOffset;
            this.mInputMonitor.getDownRequestedValue();
            this.mScrollToAnimation.setDone(true);
            this.mState = 0;
        }
        if (this.mInputMonitor.isSingleTapUpRequested()) {
            selectItemUnderLoc(this.mInputMonitor.getSingleTapUpRequestedXValue(), this.mInputMonitor.getSingleTapUpRequestedYValue());
        }
        if (this.mInputMonitor.isKeyboardScrollToItemRequested()) {
            InputMonitorRequest.ScrollToItemValue toItem = this.mInputMonitor.getKeyboardScrollToItemRequestedValue();
            switch (toItem) {
                case SCROLL_TO_NEXT_ITEM:
                    setHighlightToItem(this.mCurrentIndex, false);
                    scrollToItem(this.mCurrentIndex + 1);
                    setHighlightToItem(this.mCurrentIndex, true);
                    break;
                case SCROLL_TO_PREVIUOS_ITEM:
                    setHighlightToItem(this.mCurrentIndex, false);
                    scrollToItem(this.mCurrentIndex - 1);
                    setHighlightToItem(this.mCurrentIndex, true);
                    break;
            }
        }
        if (this.mInputMonitor.isKeyboardEnterPreviewModeRequested()) {
            boolean forceInfiniteView = this.mInputMonitor.getKeyboardEnterPreviewModeRequestedValue();
            setSelectedIndex(this.mCurrentIndex, forceInfiniteView);
            setHighlightToItem(this.mCurrentIndex, true);
        }
        if (this.mInputMonitor.isScrollRequested()) {
            this.mIdleTime = 5000L;
            float diff = this.mInputMonitor.getScrollRequestedValue();
            setScrollOffset(this.mOffset + diff);
        } else if (this.mInputMonitor.isFlingRequested()) {
            processFling();
        }
        switch (this.mState) {
            case 1:
                boolean done = this.mScrollToAnimation.update(deltaTime);
                setScrollOffset(this.mScrollToAnimation.getValue());
                if (done) {
                    snaped();
                    break;
                }
                break;
        }
        if (this.mBehaviour != null && this.mListBehaviour != null && this.mIsDirty) {
            this.mIsDirty = false;
            if (!this.mWillScrollSent) {
                this.mListBehaviour.willScroll();
                this.mWillScrollSent = true;
            }
            this.mListBehaviour.updateListItems(this.mCurrentScrollOffset, this.mForcedUpdate, this.mIsConfigurationRestart);
            this.mIsConfigurationRestart = false;
            this.mForcedUpdate = false;
        }
        super.update(deltaTime);
    }

    public boolean motionSwipe(float xVelocity, float yVelocity, float distance, float yPosition) {
        return this.mListBehaviour.swipe(xVelocity, yVelocity, distance, yPosition, false);
    }

    public void setScrollOffset(float value) {
        this.mCurrentScrollOffset = value;
        this.mIsDirty = true;
    }

    private void processFling() {
        double nbrOfItems;
        double initialVelocity = this.mInputMonitor.getFlingRequestedValue();
        int adjustedCurrentIndex = this.mCurrentIndex - Math.round((this.mCurrentScrollOffset - this.mOffset) / this.mStep);
        double distance = Math.pow(initialVelocity, APPROX_DISTANCE_BETWEEN_ITEMS_COEFF) / 2800.0d;
        if (initialVelocity < 0.0d) {
            distance = -distance;
        }
        double timeInMilliSeconds = (distance / (initialVelocity / APPROX_DISTANCE_BETWEEN_ITEMS_COEFF)) * 1000.0d;
        double nbrOfItems2 = (APPROX_DISTANCE_BETWEEN_ITEMS_COEFF * distance) / this.mHeight;
        if (nbrOfItems2 < 0.0d && nbrOfItems2 > -1.0d) {
            nbrOfItems = -1.0d;
        } else if (nbrOfItems2 > 0.0d && nbrOfItems2 < 1.0d) {
            nbrOfItems = 1.0d;
        } else {
            nbrOfItems = Math.round(nbrOfItems2);
        }
        if (adjustedCurrentIndex < 3 && nbrOfItems > 0.0d) {
            scrollToItem(0, 500);
        } else if (adjustedCurrentIndex > this.mListCount - 3 && nbrOfItems < 0.0d) {
            scrollToItem(this.mListCount - 1, 500);
        } else {
            scrollToItem((int) (adjustedCurrentIndex - nbrOfItems), (int) timeInMilliSeconds);
        }
    }

    private void snaped() {
        this.mState = 0;
        this.mListBehaviour.hasSnapped(this.mCurrentIndex);
    }

    public void snap() {
        float dist = (this.mCurrentScrollOffset - this.mMinScrollValue) / (getMaxScrollValue() - this.mMinScrollValue);
        int index = Math.max(0, Math.min(this.mListCount, (int) ((this.mListCount - (this.mListCount * dist)) + 0.5d)));
        this.mListBehaviour.willSnap(index);
        this.mCurrentIndex = -1;
        scrollToItem(index, SNAPTIME);
    }

    @Override // com.sonyericsson.timescape.ui.adapter.utilities.EventStreamSourceManager.EventStreamManagerListener
    public void onPrepareSourceChange(SourceChangedListener.PrepareSourceCursorChangeInfo sourceInfo) {
        HashMap<String, MapItem> currentIndexMap = getIndexMapInstance();
        if (this.mSplineCursorAdapter != null) {
            String key = sourceInfo.sourceId;
            MapItem item = currentIndexMap.get(key);
            if (item == null) {
                item = new MapItem();
            }
            item.position = this.mCurrentIndex;
            item.isInPreviewMode = this.mListBehaviour.isInPreviewMode();
            item.firstEventCreatedTime = sourceInfo.firstEventCreatedTime;
            item.lastEventCreatedTime = sourceInfo.lastEventCreatedTime;
            item.numberOfEvents = sourceInfo.numberOfEvents;
            currentIndexMap.put(key, item);
        }
    }

    public void resetStoredPositions() {
        HashMap<String, MapItem> currentIndexMap = getIndexMapInstance();
        currentIndexMap.clear();
    }

    private int getStoredPosition() throws IllegalArgumentException {
        HashMap<String, MapItem> currentIndexMap = getIndexMapInstance();
        String key = this.mSplineCursorAdapter.getCurrentSourceId();
        MapItem item = currentIndexMap.get(key);
        if (item == null) {
            return 1;
        }
        if (hasEventsChanged(item)) {
            item.isInPreviewMode = false;
            return 1;
        }
        int position = item.position;
        return position;
    }

    private int getCount(Cursor cursor) {
        int count = cursor.getCount();
        if (count == 0) {
            return 1;
        }
        return count;
    }

    private boolean hasEventsChanged(MapItem item) throws IllegalArgumentException {
        long firstEventCreatedTime = -1;
        long lastEventCreatedTime = -1;
        Cursor cursor = this.mSplineCursorAdapter.getCursor();
        if (cursor == null || cursor.isClosed()) {
            return false;
        }
        try {
            if (cursor.moveToFirst()) {
                firstEventCreatedTime = cursor.getLong(cursor.getColumnIndexOrThrow(EventStreamContentProvider.EventDataColumns.PUBLISHED_TIME));
            }
            if (cursor.moveToLast()) {
                lastEventCreatedTime = cursor.getLong(cursor.getColumnIndexOrThrow(EventStreamContentProvider.EventDataColumns.PUBLISHED_TIME));
            }
            int numberOfEvents = getCount(cursor);
            if (firstEventCreatedTime <= item.firstEventCreatedTime && numberOfEvents >= item.numberOfEvents) {
                if (numberOfEvents != item.numberOfEvents) {
                    return false;
                }
                if (lastEventCreatedTime >= item.lastEventCreatedTime) {
                    return false;
                }
            }
            return true;
        } catch (Exception e) {
            Log.d(UI3DUtil.LOG_TAG, "Could not get values from cursor:" + e);
            return true;
        }
    }

    private boolean getStoredIsInPreviewMode() {
        HashMap<String, MapItem> currentIndexMap = getIndexMapInstance();
        String key = this.mSplineCursorAdapter.getCurrentSourceId();
        MapItem item = currentIndexMap.get(key);
        if (item == null) {
            return false;
        }
        boolean isInPreviewMode = item.isInPreviewMode;
        return isInPreviewMode;
    }

    private static HashMap<String, MapItem> getIndexMapInstance() {
        if (sCurrentIndexMap == null) {
            sCurrentIndexMap = new HashMap<>();
        }
        return sCurrentIndexMap;
    }

    public boolean onKeyDown(int keyCode) {
        switch (keyCode) {
            case 19:
            case 104:
                this.mInputMonitor.setKeyboardSwipeInDirectionRequested(2);
                return true;
            case 20:
            case 105:
                this.mInputMonitor.setKeyboardSwipeInDirectionRequested(1);
                return true;
            case 21:
            case 102:
                this.mInputMonitor.setKeyboardScrollToItemRequestedValue(InputMonitorRequest.ScrollToItemValue.SCROLL_TO_PREVIUOS_ITEM);
                return true;
            case 22:
            case 103:
                this.mInputMonitor.setKeyboardScrollToItemRequestedValue(InputMonitorRequest.ScrollToItemValue.SCROLL_TO_NEXT_ITEM);
                return true;
            case 23:
            case 66:
            case 68:
            case 77:
            case 108:
                this.mInputMonitor.setKeyboardEnterPreviewModeRequestedValue(false);
                return false;
            case 56:
            case 94:
            case 99:
            case 109:
                this.mInputMonitor.setKeyboardEnterPreviewModeRequestedValue(true);
                return true;
            default:
                return false;
        }
    }

    @Override // android.view.View.OnTouchListener
    public boolean onTouch(View v, MotionEvent event) {
        if (this.mGestureDetector == null) {
            return false;
        }
        boolean result = this.mGestureDetector.onTouchEvent(event);
        if (event.getAction() == 1 && !result && !this.mInputMonitor.isSingleTapUpRequested()) {
            snap();
            return result;
        }
        return result;
    }

    int itemUnderLoc(float x, float y) {
        Ray ray = UI3DEngine.getSharedObject().getCamera().calculatePickRay(x, y);
        Node node = getNodesUnderRay(ray);
        if (node == null) {
            return -1;
        }
        SplineListItemBehaviour behaviour = (SplineListItemBehaviour) node.getBehaviour();
        return behaviour.getIndex();
    }

    public void selectItemUnderLoc(float x, float y) {
        int index = itemUnderLoc(x, y);
        if (index != -1) {
            setSelectedIndex(index, false);
            return;
        }
        if (this.mCurrentIndex == 0) {
            scrollToItem(1);
        }
        this.mListBehaviour.clickOnBackground();
    }

    @Override // com.sonyericsson.ui3d.core.node.Node
    public Node getNodesUnderRay(Ray ray) {
        Node result = null;
        float z = Float.NEGATIVE_INFINITY;
        Iterator i$ = this.mChildren.iterator();
        while (i$.hasNext()) {
            Node child = i$.next();
            if (child.getNodesUnderRay(ray) != null) {
                SplineListItemBehaviour splineListItemBehaviour = (SplineListItemBehaviour) child.getBehaviour();
                if (splineListItemBehaviour.getIndex() == this.mCurrentIndex) {
                    return child;
                }
                if (child.getTranslation().z > z) {
                    z = child.getTranslation().z;
                    result = child;
                }
            }
        }
        return result;
    }

    public void invalidateViews(boolean setHighlight) throws IllegalArgumentException {
        UI3DUtil.enableRedraw();
        this.mListCount = this.mSplineCursorAdapter.getCount();
        if (this.mListCount == -1) {
            this.mListCount = this.mNbrOfChildrenNodes;
        }
        initialize();
        resetSplineItems(setHighlight);
    }

    public void setStep(float step) {
        this.mStep = step;
    }

    public float getStep() {
        return this.mStep;
    }

    public int getListSize() {
        return this.mListCount;
    }

    public int getNumberOfVisibleItems() {
        return this.mNbrOfChildrenNodes;
    }

    public float getTheTopOfTheList() {
        return (this.mListCount - this.mNbrOfChildrenNodes) * this.mStep;
    }

    public Tween getScrollToAnimation() {
        return this.mScrollToAnimation;
    }

    public void setScrollToAnimation(Tween scrollToAnimation) {
        this.mScrollToAnimation = scrollToAnimation;
    }

    @Override // com.sonyericsson.ui3d.core.node.Node
    public void setBehaviour(Behaviour behaviour) {
        super.setBehaviour(behaviour);
        this.mListBehaviour = (SplineListBehaviour) behaviour;
        int curveId = 0;
        if (this.mStartInPreviewMode) {
            curveId = 1;
        }
        this.mListBehaviour.initializeCurves(1.0f - (this.mStep * 2.0f), curveId);
    }

    public float getScrollOffset(float value) {
        return this.mCurrentScrollOffset;
    }

    public void setSelectedIndex(int selectedIndex, boolean forceInfiniteView) {
        this.mSelectedIndex = selectedIndex;
        this.mListBehaviour.itemSelected(selectedIndex, forceInfiniteView);
        scrollToItem(this.mSelectedIndex);
    }

    public int getSelectedIndex() {
        return this.mSelectedIndex;
    }

    public boolean isBusyScrolling() {
        return !this.mScrollToAnimation.isDone();
    }

    public void setSplineCursorAdapter(SplineListCursorAdapter splineCursorAdapter) {
        this.mSplineCursorAdapter = splineCursorAdapter;
        this.mListCount = this.mSplineCursorAdapter.getCount();
        if (this.mListCount == -1) {
            this.mListCount = this.mNbrOfChildrenNodes;
        }
        initialize();
        this.mListBehaviour.setSplineCursorAdapter(this.mSplineCursorAdapter);
    }

    public int getWidth() {
        return this.mWidth;
    }

    public int getHeight() {
        return this.mHeight;
    }

    public void setWidth(int width) {
        this.mWidth = width;
    }

    public void setHeight(int height) {
        this.mHeight = height;
    }

    public void swipeWithDirection(int swipeDirection, boolean setHighlight) {
        if (swipeDirection == 1) {
            this.mListBehaviour.swipe(-1500.0f, 230.0f, 320.0f, 400.0f, setHighlight);
        } else if (swipeDirection == 2) {
            this.mListBehaviour.swipe(1500.0f, -230.0f, 320.0f, 400.0f, setHighlight);
        }
    }

    private boolean isRtlLanguage(String theLanguage) {
        if (theLanguage == null) {
            return false;
        }
        if (!theLanguage.equals("ara") && !theLanguage.equals("heb") && !theLanguage.equals("fas")) {
            return false;
        }
        return true;
    }

    private static class InputMonitorRequest {
        private boolean mDownRequested;
        private float mDownValue;
        private boolean mFlingRequested;
        private float mFlingValue;
        private boolean mKeyboardEnterPreviewModeRequested;
        private boolean mKeyboardEnterPreviewModeRequestedValue;
        private boolean mKeyboardScrollToItemRequested;
        private ScrollToItemValue mKeyboardScrollToItemValue;
        private boolean mScrollRequested;
        private float mScrollValue;
        private boolean mSingleTapUpRequested;
        private float mSingleTapUpXValue;
        private float mSingleTapUpYValue;
        private EventStreamSourceManager mSourceManager;

        private enum ScrollToItemValue {
            SCROLL_TO_NEXT_ITEM,
            SCROLL_TO_PREVIUOS_ITEM
        }

        private InputMonitorRequest() {
            this.mDownRequested = false;
            this.mDownValue = 0.0f;
            this.mSingleTapUpRequested = false;
            this.mSingleTapUpXValue = 0.0f;
            this.mSingleTapUpYValue = 0.0f;
            this.mKeyboardScrollToItemRequested = false;
            this.mKeyboardScrollToItemValue = ScrollToItemValue.SCROLL_TO_NEXT_ITEM;
            this.mScrollRequested = false;
            this.mScrollValue = 0.0f;
            this.mFlingRequested = false;
            this.mFlingValue = 0.0f;
            this.mKeyboardEnterPreviewModeRequested = false;
            this.mKeyboardEnterPreviewModeRequestedValue = false;
        }

        synchronized void reset() {
            this.mDownRequested = false;
            this.mSingleTapUpRequested = false;
            this.mScrollRequested = false;
            this.mFlingRequested = false;
        }

        synchronized void setDownRequestedValue(float value) {
            this.mDownRequested = true;
            this.mDownValue = value;
        }

        synchronized float getDownRequestedValue() {
            this.mDownRequested = false;
            return this.mDownValue;
        }

        synchronized boolean isDownRequested() {
            return this.mDownRequested;
        }

        synchronized void setSingleTapUpRequestedValue(float xValue, float yValue) {
            this.mSingleTapUpRequested = true;
            this.mSingleTapUpXValue = xValue;
            this.mSingleTapUpYValue = yValue;
        }

        synchronized float getSingleTapUpRequestedYValue() {
            this.mSingleTapUpRequested = false;
            return this.mSingleTapUpYValue;
        }

        synchronized float getSingleTapUpRequestedXValue() {
            this.mSingleTapUpRequested = false;
            return this.mSingleTapUpXValue;
        }

        synchronized boolean isSingleTapUpRequested() {
            return this.mSingleTapUpRequested;
        }

        synchronized void setKeyboardScrollToItemRequestedValue(ScrollToItemValue toItem) {
            this.mKeyboardScrollToItemRequested = true;
            this.mKeyboardScrollToItemValue = toItem;
        }

        synchronized ScrollToItemValue getKeyboardScrollToItemRequestedValue() {
            this.mKeyboardScrollToItemRequested = false;
            return this.mKeyboardScrollToItemValue;
        }

        synchronized boolean isKeyboardScrollToItemRequested() {
            return this.mKeyboardScrollToItemRequested;
        }

        synchronized void setScrollRequestedValue(float value) {
            this.mScrollRequested = true;
            this.mScrollValue = value;
        }

        synchronized float getScrollRequestedValue() {
            this.mScrollRequested = false;
            return this.mScrollValue;
        }

        synchronized boolean isScrollRequested() {
            return this.mScrollRequested;
        }

        synchronized void setFlingRequestedValue(float value) {
            this.mFlingRequested = true;
            this.mFlingValue = value;
        }

        synchronized float getFlingRequestedValue() {
            this.mFlingRequested = false;
            return this.mFlingValue;
        }

        synchronized boolean isFlingRequested() {
            return this.mFlingRequested;
        }

        synchronized void setSourceManager(EventStreamSourceManager sourceManager) {
            this.mSourceManager = sourceManager;
        }

        synchronized void setSwipeRequested(float xVelocity, float yVelocity, float distance, float yPos) {
            ChangeSourceEvent event = new ChangeSourceEvent();
            event.xVelocity = xVelocity;
            event.yVelocity = yVelocity;
            event.distance = distance;
            event.yPos = yPos;
            event.eventType = 2;
            if (this.mSourceManager != null) {
                this.mSourceManager.addChangeSourceEvent(event);
            }
        }

        synchronized void setKeyboardSwipeInDirectionRequested(int direction) {
            ChangeSourceEvent event = new ChangeSourceEvent();
            event.direction = direction;
            event.eventType = 3;
            if (this.mSourceManager != null) {
                this.mSourceManager.addChangeSourceEvent(event);
            }
        }

        synchronized void setKeyboardEnterPreviewModeRequestedValue(boolean forceInfiniteView) {
            this.mKeyboardEnterPreviewModeRequestedValue = forceInfiniteView;
            this.mKeyboardEnterPreviewModeRequested = true;
        }

        synchronized boolean getKeyboardEnterPreviewModeRequestedValue() {
            this.mKeyboardEnterPreviewModeRequested = false;
            return this.mKeyboardEnterPreviewModeRequestedValue;
        }

        synchronized boolean isKeyboardEnterPreviewModeRequested() {
            return this.mKeyboardEnterPreviewModeRequested;
        }
    }

    private static class SplineListGestureListener implements GestureDetector.OnGestureListener {
        private final int mHeight;
        private final InputMonitorRequest mMonitor;
        private int mRotation;

        public SplineListGestureListener(InputMonitorRequest inputMonitor, int height, int rotation) {
            this.mMonitor = inputMonitor;
            this.mHeight = height;
            this.mRotation = rotation;
        }

        @Override // android.view.GestureDetector.OnGestureListener
        public boolean onDown(MotionEvent motionEvent) {
            this.mMonitor.setDownRequestedValue(motionEvent.getY() / this.mHeight);
            return true;
        }

        @Override // android.view.GestureDetector.OnGestureListener
        public boolean onSingleTapUp(MotionEvent motionEvent) {
            this.mMonitor.setSingleTapUpRequestedValue(motionEvent.getX(), motionEvent.getY());
            return true;
        }

        @Override // android.view.GestureDetector.OnGestureListener
        public boolean onScroll(MotionEvent e1, MotionEvent e2, float distanceX, float distanceY) {
            if (this.mRotation == 0) {
                this.mMonitor.setScrollRequestedValue((e2.getY() - e1.getY()) / this.mHeight);
                return true;
            }
            this.mMonitor.setScrollRequestedValue((e2.getX() - e1.getX()) / this.mHeight);
            return true;
        }

        @Override // android.view.GestureDetector.OnGestureListener
        public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
            float velocityHorizontal;
            float velocityVertical;
            float horizontalCord;
            float horizontalCord2;
            float verticalCord2;
            if (this.mRotation == 1 || this.mRotation == 3) {
                velocityHorizontal = velocityY;
                velocityVertical = velocityX;
                horizontalCord = e1.getY();
                horizontalCord2 = e2.getY();
                verticalCord2 = e2.getX();
            } else {
                velocityHorizontal = velocityX;
                velocityVertical = velocityY;
                horizontalCord = e1.getX();
                horizontalCord2 = e2.getX();
                verticalCord2 = e2.getY();
            }
            if (Math.abs(velocityHorizontal) > Math.abs(velocityVertical)) {
                if (Math.abs(horizontalCord2 - horizontalCord) > 5.0f) {
                    float distance = Math.abs(horizontalCord2 - horizontalCord);
                    if (distance > 100.0f) {
                        this.mMonitor.setSwipeRequested(velocityHorizontal, velocityVertical, distance, verticalCord2);
                        return true;
                    }
                }
            } else if (Math.abs(velocityVertical) > SplineListNode.FLING_THRESHOLD) {
                this.mMonitor.setFlingRequestedValue(velocityVertical);
                return true;
            }
            return false;
        }

        @Override // android.view.GestureDetector.OnGestureListener
        public void onShowPress(MotionEvent motionEvent) {
        }

        @Override // android.view.GestureDetector.OnGestureListener
        public void onLongPress(MotionEvent motionEvent) {
        }
    }

    public void setSourceManager(EventStreamSourceManager sourceManager) {
        this.mInputStreamSourceManager = sourceManager;
        this.mInputMonitor.setSourceManager(sourceManager);
        this.mInputStreamSourceManager.setEventStreamManagerListener(this);
    }

    public void setMaxScrollValue(float mMaxScrollValue) {
        this.mMaxScrollValue = mMaxScrollValue;
    }

    public float getMaxScrollValue() {
        return this.mMaxScrollValue + (this.mStep * 2.0f);
    }

    public long getSelectedNodeId() {
        Iterator i$ = this.mChildren.iterator();
        while (i$.hasNext()) {
            Node child = i$.next();
            SplineListItemNode item = (SplineListItemNode) child;
            if (item.getIndex() == this.mCurrentIndex) {
                return item.getId();
            }
        }
        return 0L;
    }

    public int getCurrentItemIndex() {
        return this.mCurrentIndex;
    }

    @Override // com.sonyericsson.timescape.splinelist.CursorListener
    public void onNewEvent(int numOfAddedItems) {
        updateList();
    }

    @Override // com.sonyericsson.timescape.splinelist.CursorListener
    public void onDeleteEvent(int numOfDeletedItems) {
        updateList();
    }

    @Override // com.sonyericsson.timescape.splinelist.CursorListener
    public void onUpdateEvent() {
        this.mInputStreamSourceManager.requestRequery(new Runnable() { // from class: com.sonyericsson.timescape.splinelist.SplineListNode.2
            @Override // java.lang.Runnable
            public void run() {
                Iterator i$ = SplineListNode.this.mChildren.iterator();
                while (i$.hasNext()) {
                    Node child = (Node) i$.next();
                    SplineListItemNode item = (SplineListItemNode) child;
                    item.setBackgroundInvalidated(true);
                    item.setContentInvalidated(true);
                }
                SplineListNode.this.mListBehaviour.processInvalidatedNodes(false);
            }
        });
    }

    private void updateList() {
        this.mInputStreamSourceManager.requestRequery(new Runnable() { // from class: com.sonyericsson.timescape.splinelist.SplineListNode.3
            @Override // java.lang.Runnable
            public void run() throws IllegalArgumentException {
                long hashId = SplineListNode.this.getSelectedNodeId();
                int index = SplineListNode.this.mSplineCursorAdapter.getIndexForEvent(hashId, SplineListNode.this.mSplineCursorAdapter.getCursor());
                Iterator i$ = SplineListNode.this.mChildren.iterator();
                while (i$.hasNext()) {
                    Node child = (Node) i$.next();
                    SplineListItemNode item = (SplineListItemNode) child;
                    item.setBackgroundInvalidated(true);
                    item.setContentInvalidated(true);
                }
                SplineListNode.this.mGLBundle = null;
                SplineListNode.this.mGLBundleHasBeenUsed = true;
                SplineListNode.this.invalidateViews(false);
                if (index < 0) {
                    index = 0;
                }
                SplineListNode.this.snapToItem(index);
                if (SplineListNode.this.mIdleTime <= 0 && !SplineListNode.this.mListBehaviour.isInPreviewMode()) {
                    SplineListNode.this.scrollToItem(0);
                }
            }
        });
    }
}
