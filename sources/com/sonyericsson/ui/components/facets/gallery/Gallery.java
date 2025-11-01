package com.sonyericsson.ui.components.facets.gallery;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.view.ContextMenu;
import android.view.GestureDetector;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.animation.Transformation;
import android.widget.Scroller;
import com.sonyericsson.timescape.ui.R;
import com.sonyericsson.ui.components.facets.gallery.AdapterView;

/* loaded from: classes.dex */
public class Gallery extends AbsSpinner implements GestureDetector.OnGestureListener {
    public static final int HORIZONTAL = 0;
    private static final int SCROLL_TO_FLING_UNCERTAINTY_TIMEOUT = 250;
    private static final String TAG = "Gallery";
    public static final int VERTICAL = 1;
    private static final boolean localLOGV = false;
    private int mAnimationDuration;
    private int mBottomMost;
    private AdapterView.AdapterContextMenuInfo mContextMenuInfo;
    private Runnable mDisableSuppressSelectionChangedRunnable;
    private int mDownTouchPosition;
    private View mDownTouchView;
    private FlingRunnable mFlingRunnable;
    private GestureDetector mGestureDetector;
    private int mGravity;
    private boolean mIsFirstScroll;
    private int mLeftMost;
    private int mOrientation;
    private boolean mReceivedInvokeKeyDown;
    private int mRightMost;
    private View mSelectedChild;
    private boolean mShouldCallbackDuringFling;
    private boolean mShouldCallbackOnUnselectedItemClick;
    private boolean mShouldStopFling;
    private int mSpacing;
    private boolean mSuppressSelectionChanged;
    private int mTopMost;
    private float mUnselectedAlpha;

    public Gallery(Context context) {
        this(context, null);
    }

    public Gallery(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public Gallery(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        this.mSpacing = 0;
        this.mAnimationDuration = 400;
        this.mFlingRunnable = new FlingRunnable();
        this.mDisableSuppressSelectionChangedRunnable = new Runnable() { // from class: com.sonyericsson.ui.components.facets.gallery.Gallery.1
            @Override // java.lang.Runnable
            public void run() {
                Gallery.this.mSuppressSelectionChanged = false;
                Gallery.this.selectionChanged();
            }
        };
        this.mShouldCallbackDuringFling = true;
        this.mShouldCallbackOnUnselectedItemClick = true;
        this.mGestureDetector = new GestureDetector(context, this);
        this.mGestureDetector.setIsLongpressEnabled(true);
        TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.Gallery, defStyle, 0);
        int index = a.getInt(0, -1);
        if (index >= 0) {
            setGravity(index);
        }
        int animationDuration = a.getInt(3, -1);
        if (animationDuration > 0) {
            setAnimationDuration(animationDuration);
        }
        int spacing = a.getDimensionPixelOffset(2, 0);
        setSpacing(spacing);
        float unselectedAlpha = a.getFloat(4, 0.5f);
        setUnselectedAlpha(unselectedAlpha);
        int orientation = a.getInt(1, 0);
        if (orientation >= 0) {
            setOrientation(orientation);
        }
        a.recycle();
        setChildrenDrawingOrderEnabled(true);
        setStaticTransformationsEnabled(true);
    }

    public void setCallbackDuringFling(boolean shouldCallback) {
        this.mShouldCallbackDuringFling = shouldCallback;
    }

    public void setCallbackOnUnselectedItemClick(boolean shouldCallback) {
        this.mShouldCallbackOnUnselectedItemClick = shouldCallback;
    }

    public void setAnimationDuration(int animationDurationMillis) {
        this.mAnimationDuration = animationDurationMillis;
    }

    public void setSpacing(int spacing) {
        this.mSpacing = spacing;
    }

    public void setUnselectedAlpha(float unselectedAlpha) {
        this.mUnselectedAlpha = unselectedAlpha;
    }

    public void setOrientation(int orientation) {
        if (this.mOrientation != orientation) {
            this.mOrientation = orientation;
            requestLayout();
        }
    }

    public int getOrientation() {
        return this.mOrientation;
    }

    @Override // android.view.ViewGroup
    protected boolean getChildStaticTransformation(View child, Transformation t) {
        t.clear();
        t.setAlpha(child == this.mSelectedChild ? 1.0f : this.mUnselectedAlpha);
        return true;
    }

    @Override // android.view.View
    protected int computeHorizontalScrollExtent() {
        return 1;
    }

    @Override // android.view.View
    protected int computeHorizontalScrollOffset() {
        return this.mSelectedPosition;
    }

    @Override // android.view.View
    protected int computeHorizontalScrollRange() {
        return this.mItemCount;
    }

    @Override // android.view.ViewGroup
    protected boolean checkLayoutParams(ViewGroup.LayoutParams p) {
        return p instanceof LayoutParams;
    }

    @Override // android.view.ViewGroup
    protected ViewGroup.LayoutParams generateLayoutParams(ViewGroup.LayoutParams p) {
        return new LayoutParams(p);
    }

    @Override // android.view.ViewGroup
    public ViewGroup.LayoutParams generateLayoutParams(AttributeSet attrs) {
        return new LayoutParams(getContext(), attrs);
    }

    @Override // com.sonyericsson.ui.components.facets.gallery.AbsSpinner, android.view.ViewGroup
    protected ViewGroup.LayoutParams generateDefaultLayoutParams() {
        return new LayoutParams(-2, -2);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        this.mInLayout = true;
        layout(0, false);
        this.mInLayout = false;
    }

    @Override // com.sonyericsson.ui.components.facets.gallery.AbsSpinner
    int getChildHeight(View child) {
        return child.getMeasuredHeight();
    }

    @Override // com.sonyericsson.ui.components.facets.gallery.AbsSpinner
    int getChildWidth(View child) {
        return child.getMeasuredWidth();
    }

    @Override // android.view.View
    protected int computeVerticalScrollExtent() {
        return 1;
    }

    @Override // android.view.View
    protected int computeVerticalScrollOffset() {
        return this.mSelectedPosition;
    }

    @Override // android.view.View
    protected int computeVerticalScrollRange() {
        return this.mItemCount;
    }

    void trackMotionScroll(int delta) {
        if (getChildCount() != 0) {
            if (this.mOrientation == 1) {
                boolean toTop = delta < 0;
                int limitedDeltaY = getLimitedMotionScrollAmount(toTop, delta);
                if (limitedDeltaY != delta) {
                    this.mFlingRunnable.endFling(false);
                    onFinishedMovement();
                }
                localOffsetChildrenTopAndBottom(limitedDeltaY);
                detachOffScreenChildren(toTop);
                if (toTop) {
                    fillToGalleryBottom();
                } else {
                    fillToGalleryTop();
                }
            } else {
                boolean toLeft = delta < 0;
                int limitedDeltaX = getLimitedMotionScrollAmount(toLeft, delta);
                if (limitedDeltaX != delta) {
                    this.mFlingRunnable.endFling(false);
                    onFinishedMovement();
                }
                offsetChildrenLeftAndRight(limitedDeltaX);
                detachOffScreenChildren(toLeft);
                if (toLeft) {
                    fillToGalleryRight();
                } else {
                    fillToGalleryLeft();
                }
            }
            this.mRecycler.clear();
            setSelectionToCenterChild();
            invalidate();
        }
    }

    int getLimitedMotionScrollAmount(boolean motionToLeftOrToTop, int delta) {
        int extremeItemPosition = motionToLeftOrToTop ? this.mItemCount - 1 : 0;
        View extremeChild = getChildAt(extremeItemPosition - this.mFirstPosition);
        if (extremeChild == null) {
            return delta;
        }
        int extremeChildCenter = getCenterOfView(extremeChild, this.mOrientation);
        int galleryCenter = getCenterOfGallery();
        if (motionToLeftOrToTop) {
            if (extremeChildCenter <= galleryCenter) {
                return 0;
            }
        } else if (extremeChildCenter >= galleryCenter) {
            return 0;
        }
        int centerDifference = galleryCenter - extremeChildCenter;
        return motionToLeftOrToTop ? Math.max(centerDifference, delta) : Math.min(centerDifference, delta);
    }

    private void offsetChildrenLeftAndRight(int offset) {
        for (int i = getChildCount() - 1; i >= 0; i--) {
            getChildAt(i).offsetLeftAndRight(offset);
        }
    }

    private void localOffsetChildrenTopAndBottom(int offset) {
        for (int i = getChildCount() - 1; i >= 0; i--) {
            getChildAt(i).offsetTopAndBottom(offset);
        }
    }

    private int getCenterOfGallery() {
        return this.mOrientation == 1 ? (((getHeight() - getPaddingTop()) - getPaddingBottom()) / 2) + getPaddingBottom() : (((getWidth() - getPaddingLeft()) - getPaddingRight()) / 2) + getPaddingLeft();
    }

    private static int getCenterOfView(View view, int orientation) {
        return orientation == 1 ? view.getTop() + (view.getHeight() / 2) : view.getLeft() + (view.getWidth() / 2);
    }

    private void detachOffScreenChildren(boolean toLeftOrTop) {
        int numChildren = getChildCount();
        int firstPosition = this.mFirstPosition;
        int start = 0;
        int count = 0;
        boolean breakLoop = false;
        if (toLeftOrTop) {
            int galleryLeft = getPaddingLeft();
            int galleryTop = getPaddingTop();
            for (int i = 0; i < numChildren; i++) {
                View child = getChildAt(i);
                if (this.mOrientation == 1) {
                    if (child.getBottom() >= galleryTop) {
                        breakLoop = true;
                    }
                } else if (child.getRight() >= galleryLeft) {
                    breakLoop = true;
                }
                if (breakLoop) {
                    break;
                }
                count++;
                this.mRecycler.put(firstPosition + i, child);
            }
        } else {
            int galleryRight = getWidth() - getPaddingRight();
            int galleryBottom = getHeight() - getPaddingBottom();
            for (int i2 = numChildren - 1; i2 >= 0; i2--) {
                View child2 = getChildAt(i2);
                if (this.mOrientation == 1) {
                    if (child2.getTop() <= galleryBottom) {
                        breakLoop = true;
                    }
                } else if (child2.getLeft() <= galleryRight) {
                    breakLoop = true;
                }
                if (breakLoop) {
                    break;
                }
                start = i2;
                count++;
                this.mRecycler.put(firstPosition + i2, child2);
            }
        }
        detachViewsFromParent(start, count);
        if (toLeftOrTop) {
            this.mFirstPosition += count;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void scrollIntoSlots() {
        if (getChildCount() != 0 && this.mSelectedChild != null) {
            int selectedCenter = getCenterOfView(this.mSelectedChild, this.mOrientation);
            int targetCenter = getCenterOfGallery();
            int scrollAmount = targetCenter - selectedCenter;
            if (scrollAmount != 0) {
                this.mFlingRunnable.startUsingDistance(scrollAmount);
            } else {
                onFinishedMovement();
            }
        }
    }

    private void onFinishedMovement() {
        if (this.mSuppressSelectionChanged) {
            this.mSuppressSelectionChanged = false;
            super.selectionChanged();
        }
        invalidate();
    }

    @Override // com.sonyericsson.ui.components.facets.gallery.AdapterView
    void selectionChanged() {
        if (!this.mSuppressSelectionChanged) {
            super.selectionChanged();
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:30:0x0075  */
    /* JADX WARN: Removed duplicated region for block: B:42:0x0077 A[SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private void setSelectionToCenterChild() {
        /*
            r11 = this;
            r10 = 1
            android.view.View r7 = r11.mSelectedChild
            android.view.View r8 = r11.mSelectedChild
            if (r8 != 0) goto L8
        L7:
            return
        L8:
            int r3 = r11.getCenterOfGallery()
            int r8 = r11.mOrientation
            if (r8 != r10) goto L50
            int r8 = r7.getTop()
            if (r8 > r3) goto L1c
            int r8 = r7.getBottom()
            if (r8 >= r3) goto L7
        L1c:
            r2 = 2147483647(0x7fffffff, float:NaN)
            r6 = 0
            int r8 = r11.getChildCount()
            int r4 = r8 + (-1)
        L26:
            if (r4 < 0) goto L3e
            r1 = 0
            android.view.View r0 = r11.getChildAt(r4)
            int r8 = r11.mOrientation
            if (r8 != r10) goto L7a
            int r8 = r0.getTop()
            if (r8 > r3) goto L5d
            int r8 = r0.getBottom()
            if (r8 < r3) goto L5d
            r6 = r4
        L3e:
            int r8 = r11.mFirstPosition
            int r5 = r8 + r6
            int r8 = r11.mSelectedPosition
            if (r5 == r8) goto L7
            r11.setSelectedPositionInt(r5)
            r11.setNextSelectedPositionInt(r5)
            r11.checkSelectionChanged()
            goto L7
        L50:
            int r8 = r7.getLeft()
            if (r8 > r3) goto L1c
            int r8 = r7.getRight()
            if (r8 < r3) goto L1c
            goto L7
        L5d:
            int r8 = r0.getTop()
            int r8 = r8 - r3
            int r8 = java.lang.Math.abs(r8)
            int r9 = r0.getBottom()
            int r9 = r9 - r3
            int r9 = java.lang.Math.abs(r9)
            int r1 = java.lang.Math.min(r8, r9)
        L73:
            if (r1 >= r2) goto L77
            r2 = r1
            r6 = r4
        L77:
            int r4 = r4 + (-1)
            goto L26
        L7a:
            int r8 = r0.getLeft()
            if (r8 > r3) goto L88
            int r8 = r0.getRight()
            if (r8 < r3) goto L88
            r6 = r4
            goto L3e
        L88:
            int r8 = r0.getLeft()
            int r8 = r8 - r3
            int r8 = java.lang.Math.abs(r8)
            int r9 = r0.getRight()
            int r9 = r9 - r3
            int r9 = java.lang.Math.abs(r9)
            int r1 = java.lang.Math.min(r8, r9)
            goto L73
        */
        throw new UnsupportedOperationException("Method not decompiled: com.sonyericsson.ui.components.facets.gallery.Gallery.setSelectionToCenterChild():void");
    }

    @Override // com.sonyericsson.ui.components.facets.gallery.AbsSpinner
    void layout(int delta, boolean animate) {
        int childrenLeft = this.mSpinnerPadding.left;
        int childrenWidth = ((getRight() - getLeft()) - this.mSpinnerPadding.left) - this.mSpinnerPadding.right;
        int childrenTop = this.mSpinnerPadding.top;
        int childrenHeight = ((getBottom() - getTop()) - this.mSpinnerPadding.top) - this.mSpinnerPadding.bottom;
        if (this.mDataChanged) {
            handleDataChanged();
        }
        if (this.mItemCount == 0) {
            resetList();
            return;
        }
        if (this.mNextSelectedPosition >= 0) {
            setSelectedPositionInt(this.mNextSelectedPosition);
        }
        recycleAllViews();
        detachAllViewsFromParent();
        this.mRightMost = 0;
        this.mLeftMost = 0;
        this.mTopMost = 0;
        this.mBottomMost = 0;
        this.mFirstPosition = this.mSelectedPosition;
        View sel = makeAndAddView(this.mSelectedPosition, 0, 0, true);
        if (this.mOrientation == 1) {
            int selectedOffset = ((childrenHeight / 2) + childrenTop) - (sel.getHeight() / 2);
            sel.offsetTopAndBottom(selectedOffset);
            fillToGalleryBottom();
            fillToGalleryTop();
        } else {
            int selectedOffset2 = ((childrenWidth / 2) + childrenLeft) - (sel.getWidth() / 2);
            sel.offsetLeftAndRight(selectedOffset2);
            fillToGalleryRight();
            fillToGalleryLeft();
        }
        this.mRecycler.clear();
        invalidate();
        checkSelectionChanged();
        this.mDataChanged = false;
        this.mNeedSync = false;
        setNextSelectedPositionInt(this.mSelectedPosition);
        updateSelectedItemMetadata();
    }

    private void fillToGalleryLeft() {
        int curPosition;
        int curRightEdge;
        int itemSpacing = this.mSpacing;
        int galleryLeft = getPaddingLeft();
        View prevIterationView = getChildAt(0);
        if (prevIterationView != null) {
            curPosition = this.mFirstPosition - 1;
            curRightEdge = prevIterationView.getLeft() - itemSpacing;
        } else {
            curPosition = 0;
            curRightEdge = (getRight() - getLeft()) - getPaddingRight();
            this.mShouldStopFling = true;
        }
        while (curRightEdge > galleryLeft && curPosition >= 0) {
            View prevIterationView2 = makeAndAddView(curPosition, curPosition - this.mSelectedPosition, curRightEdge, false);
            this.mFirstPosition = curPosition;
            curRightEdge = prevIterationView2.getLeft() - itemSpacing;
            curPosition--;
        }
    }

    private void fillToGalleryRight() {
        int curPosition;
        int curLeftEdge;
        int itemSpacing = this.mSpacing;
        int galleryRight = (getRight() - getLeft()) - getPaddingRight();
        int numChildren = getChildCount();
        int numItems = this.mItemCount;
        View prevIterationView = getChildAt(numChildren - 1);
        if (prevIterationView != null) {
            curPosition = this.mFirstPosition + numChildren;
            curLeftEdge = prevIterationView.getRight() + itemSpacing;
        } else {
            curPosition = this.mItemCount - 1;
            this.mFirstPosition = curPosition;
            curLeftEdge = getPaddingLeft();
            this.mShouldStopFling = true;
        }
        while (curLeftEdge < galleryRight && curPosition < numItems) {
            curLeftEdge = makeAndAddView(curPosition, curPosition - this.mSelectedPosition, curLeftEdge, true).getRight() + itemSpacing;
            curPosition++;
        }
    }

    private void fillToGalleryTop() {
        int curPosition;
        int curBottomEdge;
        int itemSpacing = this.mSpacing;
        int galleryTop = getPaddingTop();
        View prevIterationView = getChildAt(0);
        if (prevIterationView != null) {
            curPosition = this.mFirstPosition - 1;
            curBottomEdge = prevIterationView.getTop() - itemSpacing;
        } else {
            curPosition = 0;
            curBottomEdge = (getBottom() - getTop()) - getPaddingBottom();
            this.mShouldStopFling = true;
        }
        while (curBottomEdge > galleryTop && curPosition >= 0) {
            View prevIterationView2 = makeAndAddView(curPosition, curPosition - this.mSelectedPosition, curBottomEdge, false);
            this.mFirstPosition = curPosition;
            curBottomEdge = prevIterationView2.getTop() - itemSpacing;
            curPosition--;
        }
    }

    private void fillToGalleryBottom() {
        int curPosition;
        int curTopEdge;
        int itemSpacing = this.mSpacing;
        int galleryBottom = (getBottom() - getTop()) - getPaddingBottom();
        int numChildren = getChildCount();
        int numItems = this.mItemCount;
        View prevIterationView = getChildAt(numChildren - 1);
        if (prevIterationView != null) {
            curPosition = this.mFirstPosition + numChildren;
            curTopEdge = prevIterationView.getBottom() + itemSpacing;
        } else {
            curPosition = this.mItemCount - 1;
            this.mFirstPosition = curPosition;
            curTopEdge = getPaddingTop();
            this.mShouldStopFling = true;
        }
        while (curTopEdge < galleryBottom && curPosition < numItems) {
            curTopEdge = makeAndAddView(curPosition, curPosition - this.mSelectedPosition, curTopEdge, true).getBottom() + itemSpacing;
            curPosition++;
        }
    }

    private View makeAndAddView(int position, int offset, int xy, boolean fromLeftOrTop) {
        View child;
        if (!this.mDataChanged && (child = this.mRecycler.get(position)) != null) {
            if (this.mOrientation == 1) {
                int childTop = child.getTop();
                this.mBottomMost = Math.max(this.mBottomMost, child.getMeasuredHeight() + childTop);
                this.mTopMost = Math.min(this.mTopMost, childTop);
                setUpChild(child, offset, xy, fromLeftOrTop);
                return child;
            }
            int childLeft = child.getLeft();
            this.mRightMost = Math.max(this.mRightMost, child.getMeasuredWidth() + childLeft);
            this.mLeftMost = Math.min(this.mLeftMost, childLeft);
            setUpChild(child, offset, xy, fromLeftOrTop);
            return child;
        }
        View child2 = this.mAdapter.getView(position, null, this);
        if (child2 != null) {
            setUpChild(child2, offset, xy, fromLeftOrTop);
        }
        return child2;
    }

    private void setUpChild(View child, int offset, int xy, boolean fromLeftOrTop) {
        int childTop;
        int childBottom;
        int childLeft;
        int childRight;
        LayoutParams lp = (LayoutParams) child.getLayoutParams();
        if (lp == null) {
            lp = (LayoutParams) generateDefaultLayoutParams();
        }
        addViewInLayout(child, fromLeftOrTop ? -1 : 0, lp);
        child.setSelected(offset == 0);
        int childHeightSpec = ViewGroup.getChildMeasureSpec(this.mHeightMeasureSpec, this.mSpinnerPadding.top + this.mSpinnerPadding.bottom, lp.height);
        int childWidthSpec = ViewGroup.getChildMeasureSpec(this.mWidthMeasureSpec, this.mSpinnerPadding.left + this.mSpinnerPadding.right, lp.width);
        child.measure(childWidthSpec, childHeightSpec);
        if (this.mOrientation == 1) {
            childLeft = calculateLeft(child, true);
            childRight = childLeft + child.getMeasuredWidth();
            int height = child.getMeasuredHeight();
            if (fromLeftOrTop) {
                childTop = xy;
                childBottom = childTop + height;
            } else {
                childTop = xy - height;
                childBottom = xy;
            }
        } else {
            childTop = calculateTop(child, true);
            childBottom = childTop + child.getMeasuredHeight();
            int width = child.getMeasuredWidth();
            if (fromLeftOrTop) {
                childLeft = xy;
                childRight = childLeft + width;
            } else {
                childLeft = xy - width;
                childRight = xy;
            }
        }
        child.layout(childLeft, childTop, childRight, childBottom);
    }

    private int calculateTop(View child, boolean duringLayout) {
        int myHeight = duringLayout ? getMeasuredHeight() : getHeight();
        int childHeight = duringLayout ? child.getMeasuredHeight() : child.getHeight();
        switch (this.mGravity) {
            case R.styleable.FacetsView_verticalNavigationAreaInLandscape /* 16 */:
                int availableSpace = ((myHeight - this.mSpinnerPadding.bottom) - this.mSpinnerPadding.top) - childHeight;
                int childTop = this.mSpinnerPadding.top + (availableSpace / 2);
                return childTop;
            case 48:
                int childTop2 = this.mSpinnerPadding.top;
                return childTop2;
            case 80:
                int childTop3 = (myHeight - this.mSpinnerPadding.bottom) - childHeight;
                return childTop3;
            default:
                return 0;
        }
    }

    private int calculateLeft(View child, boolean duringLayout) {
        int myWidth = duringLayout ? getMeasuredWidth() : getWidth();
        int childWidth = duringLayout ? child.getMeasuredWidth() : child.getWidth();
        switch (this.mGravity) {
            case 1:
                int availableSpace = ((myWidth - this.mSpinnerPadding.left) - this.mSpinnerPadding.right) - childWidth;
                int childLeft = this.mSpinnerPadding.left + (availableSpace / 2);
                return childLeft;
            case 2:
            case 4:
            default:
                return 0;
            case 3:
                int childLeft2 = this.mSpinnerPadding.left;
                return childLeft2;
            case 5:
                int childLeft3 = (myWidth - this.mSpinnerPadding.right) - childWidth;
                return childLeft3;
        }
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent event) {
        boolean retValue = this.mGestureDetector.onTouchEvent(event);
        int action = event.getAction();
        if (action == 1) {
            onUp();
        } else if (action == 3) {
            onCancel();
        }
        return retValue;
    }

    public boolean onSingleTapUp(MotionEvent e) {
        if (this.mDownTouchPosition < 0) {
            return false;
        }
        scrollToChild(this.mDownTouchPosition - this.mFirstPosition);
        if (this.mShouldCallbackOnUnselectedItemClick || this.mDownTouchPosition == this.mSelectedPosition) {
            performItemClick(this.mDownTouchView, this.mDownTouchPosition, this.mAdapter.getItemId(this.mDownTouchPosition));
        }
        return true;
    }

    public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
        if (!this.mShouldCallbackDuringFling) {
            removeCallbacks(this.mDisableSuppressSelectionChangedRunnable);
            if (!this.mSuppressSelectionChanged) {
                this.mSuppressSelectionChanged = true;
            }
        }
        this.mFlingRunnable.startUsingVelocity((int) (-velocityX), (int) (-velocityY));
        return true;
    }

    @Override // android.view.GestureDetector.OnGestureListener
    public boolean onScroll(MotionEvent e1, MotionEvent e2, float distanceX, float distanceY) {
        getParent().requestDisallowInterceptTouchEvent(true);
        if (!this.mShouldCallbackDuringFling) {
            if (this.mIsFirstScroll) {
                if (!this.mSuppressSelectionChanged) {
                    this.mSuppressSelectionChanged = true;
                }
                postDelayed(this.mDisableSuppressSelectionChangedRunnable, 250L);
            }
        } else if (this.mSuppressSelectionChanged) {
            this.mSuppressSelectionChanged = false;
        }
        if (this.mOrientation == 1) {
            trackMotionScroll(((int) distanceY) * (-1));
        } else {
            trackMotionScroll(((int) distanceX) * (-1));
        }
        this.mIsFirstScroll = false;
        return true;
    }

    @Override // android.view.GestureDetector.OnGestureListener
    public boolean onDown(MotionEvent e) {
        this.mFlingRunnable.stop(false);
        this.mDownTouchPosition = pointToPosition((int) e.getX(), (int) e.getY());
        if (this.mDownTouchPosition >= 0) {
            this.mDownTouchView = getChildAt(this.mDownTouchPosition - this.mFirstPosition);
            this.mDownTouchView.setPressed(true);
        }
        this.mIsFirstScroll = true;
        return true;
    }

    void onUp() {
        if (this.mFlingRunnable.mScroller.isFinished()) {
            scrollIntoSlots();
        }
        dispatchUnpress();
    }

    void onCancel() {
        onUp();
    }

    public void onLongPress(MotionEvent e) {
        if (this.mDownTouchPosition >= 0) {
            performHapticFeedback(0);
            long id = getItemIdAtPosition(this.mDownTouchPosition);
            dispatchLongPress(this.mDownTouchView, this.mDownTouchPosition, id);
        }
    }

    @Override // android.view.GestureDetector.OnGestureListener
    public void onShowPress(MotionEvent e) {
    }

    private void dispatchPress(View child) {
        if (child != null) {
            child.setPressed(true);
        }
        setPressed(true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void dispatchUnpress() {
        for (int i = getChildCount() - 1; i >= 0; i--) {
            getChildAt(i).setPressed(false);
        }
        setPressed(false);
    }

    @Override // android.view.ViewGroup, android.view.View
    public void dispatchSetSelected(boolean selected) {
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void dispatchSetPressed(boolean pressed) {
        if (this.mSelectedChild != null) {
            this.mSelectedChild.setPressed(pressed);
        }
    }

    @Override // android.view.View
    protected ContextMenu.ContextMenuInfo getContextMenuInfo() {
        return this.mContextMenuInfo;
    }

    @Override // android.view.ViewGroup, android.view.ViewParent
    public boolean showContextMenuForChild(View originalView) {
        int longPressPosition = getPositionForView(originalView);
        if (longPressPosition < 0) {
            return false;
        }
        long longPressId = this.mAdapter.getItemId(longPressPosition);
        return dispatchLongPress(originalView, longPressPosition, longPressId);
    }

    @Override // android.view.View
    public boolean showContextMenu() {
        if (!isPressed() || this.mSelectedPosition < 0) {
            return false;
        }
        int index = this.mSelectedPosition - this.mFirstPosition;
        View v = getChildAt(index);
        return dispatchLongPress(v, this.mSelectedPosition, this.mSelectedRowId);
    }

    private boolean dispatchLongPress(View view, int position, long id) {
        boolean handled = false;
        if (this.mOnItemLongClickListener != null) {
            handled = this.mOnItemLongClickListener.onItemLongClick(this, this.mDownTouchView, this.mDownTouchPosition, id);
        }
        if (!handled) {
            this.mContextMenuInfo = new AdapterView.AdapterContextMenuInfo(view, position, id);
            handled = super.showContextMenuForChild(this);
        }
        if (handled) {
            performHapticFeedback(0);
        }
        return handled;
    }

    @Override // android.view.ViewGroup, android.view.View
    public boolean dispatchKeyEvent(KeyEvent event) {
        return event.dispatch(this, null, null);
    }

    @Override // android.view.View, android.view.KeyEvent.Callback
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        switch (keyCode) {
            case 21:
                if (!movePrevious()) {
                    return true;
                }
                playSoundEffect(1);
                return true;
            case 22:
                if (!moveNext()) {
                    return true;
                }
                playSoundEffect(3);
                return true;
            case 23:
            case 66:
                this.mReceivedInvokeKeyDown = true;
                break;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override // android.view.View, android.view.KeyEvent.Callback
    public boolean onKeyUp(int keyCode, KeyEvent event) {
        switch (keyCode) {
            case 23:
            case 66:
                if (this.mReceivedInvokeKeyDown && this.mItemCount > 0) {
                    dispatchPress(this.mSelectedChild);
                    postDelayed(new Runnable() { // from class: com.sonyericsson.ui.components.facets.gallery.Gallery.2
                        @Override // java.lang.Runnable
                        public void run() {
                            Gallery.this.dispatchUnpress();
                        }
                    }, ViewConfiguration.getPressedStateDuration());
                    int selectedIndex = this.mSelectedPosition - this.mFirstPosition;
                    performItemClick(getChildAt(selectedIndex), this.mSelectedPosition, this.mAdapter.getItemId(this.mSelectedPosition));
                }
                this.mReceivedInvokeKeyDown = false;
                return true;
            default:
                return super.onKeyUp(keyCode, event);
        }
    }

    public boolean movePrevious() {
        if (this.mItemCount <= 0 || this.mSelectedPosition <= 0) {
            return false;
        }
        scrollToChild((this.mSelectedPosition - this.mFirstPosition) - 1);
        return true;
    }

    public boolean moveNext() {
        if (this.mItemCount <= 0 || this.mSelectedPosition >= this.mItemCount - 1) {
            return false;
        }
        scrollToChild((this.mSelectedPosition - this.mFirstPosition) + 1);
        return true;
    }

    public boolean scrollToChild(int childPosition) {
        View child = getChildAt(childPosition);
        if (child == null) {
            return false;
        }
        int distance = getCenterOfGallery() - getCenterOfView(child, this.mOrientation);
        this.mFlingRunnable.startUsingDistance(distance);
        return true;
    }

    @Override // com.sonyericsson.ui.components.facets.gallery.AdapterView
    void setSelectedPositionInt(int position) {
        super.setSelectedPositionInt(position);
        updateSelectedItemMetadata();
    }

    private void updateSelectedItemMetadata() {
        View oldSelectedChild = this.mSelectedChild;
        this.mSelectedChild = getChildAt(this.mSelectedPosition - this.mFirstPosition);
        View child = this.mSelectedChild;
        if (child != null) {
            child.setSelected(true);
            child.setFocusable(true);
            if (hasFocus()) {
                child.requestFocus();
            }
            if (oldSelectedChild != null) {
                oldSelectedChild.setSelected(false);
                oldSelectedChild.setFocusable(false);
            }
        }
    }

    public void setGravity(int gravity) {
        if (this.mGravity != gravity) {
            this.mGravity = gravity;
            requestLayout();
        }
    }

    @Override // android.view.ViewGroup
    protected int getChildDrawingOrder(int childCount, int i) {
        int selectedIndex = this.mSelectedPosition - this.mFirstPosition;
        if (selectedIndex >= 0) {
            if (i == childCount - 1) {
                return selectedIndex;
            }
            if (i >= selectedIndex) {
                return i + 1;
            }
            return i;
        }
        return i;
    }

    @Override // android.view.View
    protected void onFocusChanged(boolean gainFocus, int direction, Rect previouslyFocusedRect) {
        super.onFocusChanged(gainFocus, direction, previouslyFocusedRect);
        if (gainFocus && this.mSelectedChild != null) {
            this.mSelectedChild.requestFocus(direction);
        }
    }

    private class FlingRunnable implements Runnable {
        private int mLastFlingX;
        private int mLastFlingY;
        private Scroller mScroller;

        public FlingRunnable() {
            this.mScroller = new Scroller(Gallery.this.getContext());
        }

        private void startCommon() {
            Gallery.this.removeCallbacks(this);
        }

        public void startUsingVelocity(int initialVelocityX, int initialVelocityY) {
            if (Gallery.this.mOrientation != 0 || initialVelocityX != 0) {
                if (Gallery.this.mOrientation != 1 || initialVelocityY != 0) {
                    startCommon();
                    if (Gallery.this.mOrientation == 1) {
                        int initialY = initialVelocityY < 0 ? Integer.MAX_VALUE : 0;
                        this.mLastFlingY = initialY;
                        this.mScroller.fling(0, initialY, 0, initialVelocityY, 0, Integer.MAX_VALUE, 0, Integer.MAX_VALUE);
                    } else {
                        int initialX = initialVelocityX < 0 ? Integer.MAX_VALUE : 0;
                        this.mLastFlingX = initialX;
                        this.mScroller.fling(initialX, 0, initialVelocityX, 0, 0, Integer.MAX_VALUE, 0, Integer.MAX_VALUE);
                    }
                    Gallery.this.post(this);
                }
            }
        }

        public void startUsingDistance(int distance) {
            if (distance != 0) {
                startCommon();
                if (Gallery.this.mOrientation == 1) {
                    this.mLastFlingY = 0;
                    this.mScroller.startScroll(0, 0, 0, -distance, Gallery.this.mAnimationDuration);
                } else {
                    this.mLastFlingX = 0;
                    this.mScroller.startScroll(0, 0, -distance, 0, Gallery.this.mAnimationDuration);
                }
                Gallery.this.post(this);
            }
        }

        public void stop(boolean scrollIntoSlots) {
            Gallery.this.removeCallbacks(this);
            endFling(scrollIntoSlots);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void endFling(boolean scrollIntoSlots) {
            this.mScroller.forceFinished(true);
            if (scrollIntoSlots) {
                Gallery.this.scrollIntoSlots();
            }
        }

        @Override // java.lang.Runnable
        public void run() {
            int delta;
            int delta2;
            if (Gallery.this.mItemCount != 0) {
                Gallery.this.mShouldStopFling = false;
                Scroller scroller = this.mScroller;
                boolean more = scroller.computeScrollOffset();
                if (Gallery.this.mOrientation == 1) {
                    int y = scroller.getCurrY();
                    int delta3 = this.mLastFlingY - y;
                    if (delta3 > 0) {
                        Gallery.this.mDownTouchPosition = Gallery.this.mFirstPosition;
                        delta2 = Math.min(((Gallery.this.getHeight() - Gallery.this.getPaddingTop()) - Gallery.this.getPaddingBottom()) - 1, delta3);
                    } else {
                        int offsetToLast = Gallery.this.getChildCount() - 1;
                        Gallery.this.mDownTouchPosition = Gallery.this.mFirstPosition + offsetToLast;
                        delta2 = Math.max(-(((Gallery.this.getHeight() - Gallery.this.getPaddingBottom()) - Gallery.this.getPaddingTop()) - 1), delta3);
                    }
                    Gallery.this.trackMotionScroll(delta2);
                    if (more && !Gallery.this.mShouldStopFling) {
                        this.mLastFlingY = y;
                        Gallery.this.post(this);
                        return;
                    } else {
                        endFling(true);
                        return;
                    }
                }
                int x = scroller.getCurrX();
                int delta4 = this.mLastFlingX - x;
                if (delta4 > 0) {
                    Gallery.this.mDownTouchPosition = Gallery.this.mFirstPosition;
                    delta = Math.min(((Gallery.this.getWidth() - Gallery.this.getPaddingLeft()) - Gallery.this.getPaddingRight()) - 1, delta4);
                } else {
                    int offsetToLast2 = Gallery.this.getChildCount() - 1;
                    Gallery.this.mDownTouchPosition = Gallery.this.mFirstPosition + offsetToLast2;
                    delta = Math.max(-(((Gallery.this.getWidth() - Gallery.this.getPaddingRight()) - Gallery.this.getPaddingLeft()) - 1), delta4);
                }
                Gallery.this.trackMotionScroll(delta);
                if (more && !Gallery.this.mShouldStopFling) {
                    this.mLastFlingX = x;
                    Gallery.this.post(this);
                    return;
                } else {
                    endFling(true);
                    return;
                }
            }
            endFling(true);
        }
    }

    public static class LayoutParams extends ViewGroup.LayoutParams {
        public LayoutParams(Context c, AttributeSet attrs) {
            super(c, attrs);
        }

        public LayoutParams(int w, int h) {
            super(w, h);
        }

        public LayoutParams(ViewGroup.LayoutParams source) {
            super(source);
        }
    }
}
