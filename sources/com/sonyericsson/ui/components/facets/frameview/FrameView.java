package com.sonyericsson.ui.components.facets.frameview;

import android.content.Context;
import android.database.DataSetObserver;
import android.graphics.Canvas;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Adapter;
import android.widget.LinearLayout;
import java.util.ArrayList;

/* loaded from: classes.dex */
public class FrameView extends ViewGroup {
    private static final float DEFAULT_SPRING_DAMPING_RATIO = 0.75f;
    private static final float DEFAULT_SPRING_STIFFNESS = 250.0f;
    private static final float DEFAULT_THRESHOLD_INTERCEPT = 0.1f;
    private static final float DEFAULT_THRESHOLD_SCROLL = 0.05f;
    private static final float FRAME_MARGIN = 0.1f;
    private static final float MOVE_OUTSIDE_FACTOR = 0.4f;
    private static final float OFFSET_THRESHOLD = 0.5f;
    private static final int TAG_KEY_TYPE = -1412567295;
    private static final float THRESHOLD = 0.5555556f;
    private static final float TIME_CLAMP = 0.1f;
    private static final float VELOCITY_THRESHOLD = 1.0f;
    private static final int VIEW_COUNT = 3;
    private static final int VIEW_CURRENT = 1;
    private static final int VIEW_NEXT = 2;
    private static final int VIEW_PREVIOUS = 0;
    private Adapter mAdapter;
    private boolean mAnimating;
    private float mAnimationMaxStep;
    private long mAnimationTime;
    private float mDamping;
    private final DataSetObserver mDataSetObserver;
    private Derivative[] mDerivatives;
    private boolean mDisallowIntercept;
    private boolean mDispatchToChild;
    private boolean mDragging;
    private boolean mEdgeBounceEnabled;
    private float mFrameDist;
    private final ArrayList<OnPositionChangedListener> mFrameViewListeners;
    private boolean mInGear;
    private boolean mInterceptNextTime;
    private int mItemCount;
    private int mLastUpPosition;
    private boolean mLocked;
    private float mOffset;
    private float mPixToOff;
    private int mPosition;
    private View[][] mRecyclePile;
    private float mSpringStiffness;
    private float mThresholdIntercept;
    private float mThresholdScroll;
    private float mTouchCoord;
    private float mTouchDown;
    private float mVelocity;
    private VelocityTracker mVelocityTracker;
    private boolean mVertical;
    private int mViewTypeCount;
    private final View[] mViews;
    private View.OnTouchListener onTouchListener;
    private OnTranslateListner onTranslateListner;

    public interface OnPositionChangedListener {
        void onPositionChanged(int i);
    }

    public interface OnTranslateListner {
        void onTranslate();
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public FrameView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mDataSetObserver = new DataSetObserver() { // from class: com.sonyericsson.ui.components.facets.frameview.FrameView.1
            @Override // android.database.DataSetObserver
            public void onChanged() {
                FrameView.this.mItemCount = FrameView.this.mAdapter.getCount();
                if (FrameView.this.mPosition >= FrameView.this.mItemCount) {
                    FrameView.this.mPosition = FrameView.this.mItemCount - 1;
                }
                FrameView.this.onPositionChanged();
                if (FrameView.this.mViews[1] != null && (FrameView.this.mViews[1] instanceof Activatable)) {
                    ((Activatable) FrameView.this.mViews[1]).deactivate();
                }
                FrameView.this.recycleAllViews();
                FrameView.this.setView(FrameView.this.mPosition - 1, 0);
                FrameView.this.setView(FrameView.this.mPosition, 1);
                if (FrameView.this.mViews[1] != null && (FrameView.this.mViews[1] instanceof Activatable)) {
                    ((Activatable) FrameView.this.mViews[1]).activate();
                }
                FrameView.this.setView(FrameView.this.mPosition + 1, 2);
                super.onChanged();
            }

            @Override // android.database.DataSetObserver
            public void onInvalidated() {
                FrameView.this.setAdapter(FrameView.this.mAdapter, FrameView.this.mPosition);
                super.onInvalidated();
            }
        };
        this.mInGear = false;
        this.mDispatchToChild = true;
        this.mViews = new View[3];
        this.mFrameViewListeners = new ArrayList<>();
        this.mEdgeBounceEnabled = true;
        this.mDragging = false;
        this.onTranslateListner = null;
        this.mDerivatives = new Derivative[]{new Derivative(), new Derivative(), new Derivative(), new Derivative()};
        this.mVertical = new LinearLayout(context, attributeSet).getOrientation() == 1;
        setThreshold(0.1f, DEFAULT_THRESHOLD_SCROLL);
        setSpring(DEFAULT_SPRING_STIFFNESS, DEFAULT_SPRING_DAMPING_RATIO);
    }

    public void setSpring(float stiffness, float dampingRatio) {
        this.mSpringStiffness = stiffness;
        this.mDamping = (float) (2.0f * dampingRatio * Math.sqrt(this.mSpringStiffness));
        this.mAnimationMaxStep = 20.0f / stiffness;
    }

    public void setThreshold(float thresholdIntercept, float thresholdScroll) {
        this.mThresholdIntercept = thresholdIntercept;
        this.mThresholdScroll = thresholdScroll;
    }

    public int getPosition() {
        return this.mPosition;
    }

    public View getCurrentView() {
        return this.mViews[1];
    }

    public void setAdapter(Adapter adapter, int startPosition) {
        if (this.mAdapter != null) {
            this.mAdapter.unregisterDataSetObserver(this.mDataSetObserver);
        }
        if (this.mViews[1] != null && (this.mViews[1] instanceof Activatable)) {
            ((Activatable) this.mViews[1]).deactivate();
        }
        recycleAllViews();
        this.mAdapter = adapter;
        if (this.mAdapter != null) {
            this.mAdapter.registerDataSetObserver(this.mDataSetObserver);
        }
        this.mItemCount = this.mAdapter != null ? this.mAdapter.getCount() : 0;
        this.mViewTypeCount = this.mAdapter != null ? this.mAdapter.getViewTypeCount() : 0;
        this.mRecyclePile = new View[this.mViewTypeCount][];
        for (int i = 0; i < this.mViewTypeCount; i++) {
            this.mRecyclePile[i] = new View[3];
        }
        if (startPosition < 0) {
            startPosition += this.mItemCount;
        }
        this.mPosition = startPosition;
        this.mLastUpPosition = this.mPosition;
        setView(this.mPosition - 1, 0);
        setView(this.mPosition, 1);
        if (this.mViews[1] != null && (this.mViews[1] instanceof Activatable)) {
            ((Activatable) this.mViews[1]).activate();
        }
        setView(this.mPosition + 1, 2);
        if (this.mAdapter != null) {
            onPositionChanged();
        }
    }

    public Adapter getAdapter() {
        return this.mAdapter;
    }

    public void addOnPositionChangedListener(OnPositionChangedListener onPositionChangedListener) {
        this.mFrameViewListeners.add(onPositionChangedListener);
    }

    public void removeOnPositionChangedListener(OnPositionChangedListener onPositionChangedListener) {
        this.mFrameViewListeners.remove(onPositionChangedListener);
    }

    public void deactivate() {
        if (this.mViews[1] != null && (this.mViews[1] instanceof Activatable)) {
            ((Activatable) this.mViews[1]).deactivate();
        }
    }

    public void activate() {
        if (this.mViews[1] != null && (this.mViews[1] instanceof Activatable)) {
            ((Activatable) this.mViews[1]).activate();
        }
    }

    public boolean setPosition(int position, boolean animate) {
        if (this.mAdapter == null || position < 0 || position >= this.mItemCount) {
            return false;
        }
        if (position == this.mPosition) {
            return true;
        }
        doPosition(position, animate);
        if (!this.mAnimating) {
            this.mAnimating = true;
            this.mAnimationTime = SystemClock.uptimeMillis();
        }
        onPositionChanged();
        this.mLastUpPosition = this.mPosition;
        return true;
    }

    private void doPosition(int position, boolean animate) {
        if (animate) {
            this.mOffset += (this.mPosition - position) / 0.9f;
        } else {
            this.mOffset = 0.0f;
        }
        notifyTranslate();
        this.mPosition = position;
        if (this.mViews[1] instanceof Activatable) {
            ((Activatable) this.mViews[1]).deactivate();
        }
        recycleAllViews();
        setView(this.mPosition - 1, 0);
        setView(this.mPosition, 1);
        if (this.mViews[1] != null && (this.mViews[1] instanceof Activatable)) {
            ((Activatable) this.mViews[1]).activate();
        }
        setView(this.mPosition + 1, 2);
        invalidate();
    }

    public boolean next() {
        if (this.mAdapter == null || this.mPosition + 1 >= this.mAdapter.getCount()) {
            return false;
        }
        doNext();
        if (!this.mAnimating) {
            this.mAnimating = true;
            this.mAnimationTime = SystemClock.uptimeMillis();
        }
        this.mLastUpPosition = this.mPosition;
        onPositionChanged();
        return true;
    }

    private void doNext() {
        if (this.mAdapter != null && this.mPosition + 1 < this.mAdapter.getCount()) {
            this.mPosition++;
            this.mOffset -= 1.1111112f;
            notifyTranslate();
            if (this.mViews[1] instanceof Activatable) {
                ((Activatable) this.mViews[1]).deactivate();
            }
            recycleView(this.mViews[0]);
            this.mViews[0] = this.mViews[1];
            this.mViews[1] = this.mViews[2];
            setView(this.mPosition + 1, 2);
            if (this.mViews[1] instanceof Activatable) {
                ((Activatable) this.mViews[1]).activate();
            }
            invalidate();
        }
    }

    public boolean previous() {
        if (this.mAdapter == null || this.mPosition - 1 < 0) {
            return false;
        }
        doPrevious();
        if (!this.mAnimating) {
            this.mAnimating = true;
            this.mAnimationTime = SystemClock.uptimeMillis();
        }
        this.mLastUpPosition = this.mPosition;
        onPositionChanged();
        return true;
    }

    private void doPrevious() {
        this.mPosition--;
        this.mOffset += 1.1111112f;
        notifyTranslate();
        if (this.mViews[1] instanceof Activatable) {
            ((Activatable) this.mViews[1]).deactivate();
        }
        recycleView(this.mViews[2]);
        this.mViews[2] = this.mViews[1];
        this.mViews[1] = this.mViews[0];
        setView(this.mPosition - 1, 0);
        if (this.mViews[1] instanceof Activatable) {
            ((Activatable) this.mViews[1]).activate();
        }
        invalidate();
    }

    public void setLocked(boolean locked) {
        this.mLocked = locked;
    }

    public boolean getLocked() {
        boolean locked = this.mLocked;
        if (this.mAdapter != null && this.mAdapter.getCount() <= 1) {
            return true;
        }
        return locked;
    }

    public void setEdgeBounceEnabled(boolean edgeBounceEnabled) {
        this.mEdgeBounceEnabled = edgeBounceEnabled;
    }

    @Override // android.view.ViewGroup, android.view.ViewParent
    public void requestDisallowInterceptTouchEvent(boolean disallowIntercept) {
        this.mDisallowIntercept = disallowIntercept;
    }

    @Override // android.view.ViewGroup, android.view.View
    public boolean dispatchTouchEvent(MotionEvent event) {
        if (event.getAction() == 0) {
            this.mDisallowIntercept = false;
            this.mDispatchToChild = true;
            this.mTouchDown = this.mVertical ? event.getY() : event.getX();
            this.mTouchCoord = this.mTouchDown;
        }
        this.mDispatchToChild = this.mDispatchToChild && this.mViews[1] != null;
        if (this.mDispatchToChild && !this.mDisallowIntercept) {
            boolean intercept = onInterceptTouchEvent(event);
            this.mDispatchToChild = intercept ? false : true;
            if (intercept) {
                MotionEvent cancelEvent = MotionEvent.obtain(event);
                cancelEvent.setAction(3);
                this.mViews[1].dispatchTouchEvent(cancelEvent);
                cancelEvent.recycle();
            }
        }
        if (this.mDispatchToChild) {
            MotionEvent childEvent = MotionEvent.obtain(event);
            childEvent.setLocation(event.getX() - this.mViews[1].getLeft(), event.getY() - this.mViews[1].getTop());
            this.mDispatchToChild = this.mViews[1].dispatchTouchEvent(childEvent);
            childEvent.recycle();
        }
        if (this.mDispatchToChild) {
            return true;
        }
        return onTouchEvent(event);
    }

    @Override // android.view.ViewGroup
    public boolean onInterceptTouchEvent(MotionEvent event) {
        if (this.mInterceptNextTime) {
            this.mInterceptNextTime = false;
            return true;
        }
        if (!getLocked()) {
            float correctDelta = this.mPixToOff * (this.mTouchDown - (this.mVertical ? event.getY() : event.getX()));
            boolean isMovingOutside = isMovingBefore(this.mPosition, this.mOffset, correctDelta) || isMovingAfter(this.mPosition, this.mOffset, correctDelta);
            if (isMovingOutside) {
                correctDelta *= MOVE_OUTSIDE_FACTOR;
            }
            if (Math.abs(correctDelta) > this.mThresholdIntercept && (this.mEdgeBounceEnabled || !isMovingOutside)) {
                this.mInterceptNextTime = true;
            }
            notifyOnTouch(event);
        }
        return super.onInterceptTouchEvent(event);
    }

    @Override // android.view.View
    public void setOnTouchListener(View.OnTouchListener onTouchListener) {
        super.setOnTouchListener(onTouchListener);
        this.onTouchListener = onTouchListener;
    }

    private void notifyOnTouch(MotionEvent event) {
        if (this.onTouchListener != null) {
            this.onTouchListener.onTouch(this, event);
        }
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent event) {
        if (getLocked()) {
            return false;
        }
        float touchCoord = this.mVertical ? event.getY() : event.getX();
        int action = event.getAction();
        if (action == 0) {
            this.mTouchCoord = this.mTouchDown;
        }
        switch (action) {
            case 0:
            case 2:
                this.mDragging = true;
                this.mInGear = true;
                if (this.mVelocityTracker == null) {
                    this.mVelocityTracker = VelocityTracker.obtain();
                }
                translate(this.mTouchCoord - touchCoord);
                float interceptDelta = Math.abs(this.mPixToOff * (touchCoord - this.mTouchDown));
                if (interceptDelta > this.mThresholdScroll) {
                    getParent().requestDisallowInterceptTouchEvent(true);
                }
                if (this.mOffset > THRESHOLD && this.mPosition < this.mItemCount - 1) {
                    doNext();
                } else if (this.mOffset < -0.5555556f && this.mPosition > 0) {
                    doPrevious();
                }
                this.mVelocityTracker.addMovement(event);
                this.mTouchCoord = touchCoord;
                postInvalidate();
                notifyOnTouch(event);
                break;
            case 1:
                if (this.mVelocityTracker != null) {
                    this.mVelocityTracker.addMovement(event);
                    this.mVelocityTracker.computeCurrentVelocity(1000);
                    if (this.mVertical) {
                        this.mVelocity = (-this.mVelocityTracker.getYVelocity()) * this.mPixToOff;
                    } else {
                        this.mVelocity = (-this.mVelocityTracker.getXVelocity()) * this.mPixToOff;
                    }
                    if (isMovingBefore(this.mPosition, this.mOffset, this.mVelocity) || isMovingAfter(this.mPosition, this.mOffset, this.mVelocity)) {
                        this.mVelocity = this.mEdgeBounceEnabled ? MOVE_OUTSIDE_FACTOR : 0.0f;
                    }
                    this.mVelocityTracker.recycle();
                    this.mVelocityTracker = null;
                } else {
                    this.mVelocity = 0.0f;
                }
                this.mInGear = false;
                this.mAnimationTime = SystemClock.uptimeMillis();
                this.mAnimating = true;
                if (this.mOffset != 0.0f) {
                    if (this.mOffset > 0.0f && this.mVelocity > VELOCITY_THRESHOLD && this.mPosition < this.mItemCount - 1) {
                        doNext();
                    } else if (this.mOffset < 0.0f && this.mVelocity < -1.0f && this.mPosition > 0) {
                        doPrevious();
                    } else {
                        invalidate();
                    }
                }
                if (this.mPosition != this.mLastUpPosition) {
                    onPositionChanged();
                    this.mLastUpPosition = this.mPosition;
                }
                this.mDragging = false;
                notifyOnTouch(event);
                break;
            case 3:
                this.mInGear = false;
                this.mAnimationTime = SystemClock.uptimeMillis();
                this.mAnimating = true;
                if (this.mVelocityTracker != null) {
                    this.mVelocityTracker.recycle();
                    this.mVelocityTracker = null;
                }
                this.mDragging = false;
                notifyOnTouch(event);
                break;
            default:
                this.mDragging = false;
                break;
        }
        return false;
    }

    public boolean isDragging() {
        return this.mDragging;
    }

    private void translate(float translateDelta) {
        if (translateDelta != 0.0f) {
            float proposedOffset = this.mOffset + (this.mPixToOff * translateDelta);
            if (isMovingBefore(this.mPosition, proposedOffset, translateDelta)) {
                float restrictedTranslateDelta = translateDelta;
                if (this.mOffset > 0.0f) {
                    this.mOffset = 0.0f;
                    restrictedTranslateDelta = translateDelta + this.mOffset;
                }
                if (this.mEdgeBounceEnabled) {
                    this.mOffset += this.mPixToOff * restrictedTranslateDelta * MOVE_OUTSIDE_FACTOR;
                }
            } else if (isMovingAfter(this.mPosition, proposedOffset, translateDelta)) {
                float restrictedTranslateDelta2 = translateDelta;
                if (this.mOffset < 0.0f) {
                    this.mOffset = 0.0f;
                    restrictedTranslateDelta2 = translateDelta + this.mOffset;
                }
                if (this.mEdgeBounceEnabled) {
                    this.mOffset += this.mPixToOff * restrictedTranslateDelta2 * MOVE_OUTSIDE_FACTOR;
                }
            } else {
                this.mOffset = proposedOffset;
            }
            notifyTranslate();
        }
    }

    @Override // android.view.ViewGroup
    protected boolean drawChild(Canvas canvas, View child, long drawingTime) {
        if (child != null) {
            super.drawChild(canvas, child, drawingTime);
            return false;
        }
        return false;
    }

    private void translateCanvas(Canvas canvas, float delta) {
        float f = this.mVertical ? 0.0f : delta;
        if (!this.mVertical) {
            delta = 0.0f;
        }
        canvas.translate(f, delta);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void dispatchDraw(Canvas canvas) {
        if (this.mAdapter != null) {
            long drawingTime = getDrawingTime();
            if (!this.mInGear && this.mAnimating) {
                animateCurrentView();
            }
            if (this.mOffset < 0.0f) {
                translateCanvas(canvas, (-this.mOffset) / this.mPixToOff);
                drawChild(canvas, this.mViews[1], drawingTime);
                translateCanvas(canvas, -this.mFrameDist);
                drawChild(canvas, this.mViews[0], drawingTime);
            } else if (this.mOffset > 0.0f) {
                translateCanvas(canvas, (-this.mOffset) / this.mPixToOff);
                drawChild(canvas, this.mViews[1], drawingTime);
                translateCanvas(canvas, this.mFrameDist);
                drawChild(canvas, this.mViews[2], drawingTime);
            } else {
                drawChild(canvas, this.mViews[1], drawingTime);
            }
            if (!this.mInGear && this.mAnimating) {
                postInvalidate();
            }
        }
    }

    public void setOnTranslateListner(OnTranslateListner listner) {
        this.onTranslateListner = listner;
    }

    private void notifyTranslate() {
        if (this.onTranslateListner != null) {
            this.onTranslateListner.onTranslate();
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        int width = r - l;
        int height = b - t;
        if (this.mVertical) {
            this.mPixToOff = VELOCITY_THRESHOLD / height;
            this.mFrameDist = height / 0.9f;
        } else {
            this.mPixToOff = VELOCITY_THRESHOLD / width;
            this.mFrameDist = width / 0.9f;
        }
        for (int i = 0; i < 3; i++) {
            if (this.mViews[i] != null) {
                int cw = this.mViews[i].getMeasuredWidth();
                int ch = this.mViews[i].getMeasuredHeight();
                int cl = (width - cw) / 2;
                int ct = (height - ch) / 2;
                this.mViews[i].layout(cl, ct, cl + cw, ct + ch);
            }
        }
    }

    @Override // android.view.View
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int maxWidth = 0;
        int maxHeight = 0;
        for (int i = 0; i < 3; i++) {
            if (this.mViews[i] != null) {
                measureChild(this.mViews[i], widthMeasureSpec, heightMeasureSpec);
                maxWidth = Math.max(maxWidth, this.mViews[i].getMeasuredWidth());
                maxHeight = Math.max(maxHeight, this.mViews[i].getMeasuredHeight());
            }
        }
        setMeasuredDimension(resolveSize(maxWidth, widthMeasureSpec), resolveSize(maxHeight, heightMeasureSpec));
    }

    private boolean isMovingBefore(int position, float offset, float translate) {
        return ((float) position) + (0.9f * offset) <= 0.0f && translate < 0.0f;
    }

    private boolean isMovingAfter(int position, float offset, float translate) {
        return ((float) this.mPosition) + (0.9f * offset) >= ((float) (this.mItemCount + (-1))) && translate > 0.0f;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onPositionChanged() {
        for (int i = 0; i < this.mFrameViewListeners.size(); i++) {
            this.mFrameViewListeners.get(i).onPositionChanged(this.mPosition);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void recycleAllViews() {
        for (int i = 0; i < 3; i++) {
            recycleView(this.mViews[i]);
        }
    }

    private void recycleView(View recycleView) {
        if (recycleView != null) {
            Object o = recycleView.getTag(TAG_KEY_TYPE);
            removeView(recycleView);
            if (o != null) {
                int viewType = ((Integer) o).intValue();
                for (int i = 0; i < 3; i++) {
                    if (this.mRecyclePile[viewType][i] == null) {
                        this.mRecyclePile[viewType][i] = recycleView;
                        return;
                    }
                }
            }
        }
    }

    private View getRecycledView(int viewType) {
        for (int i = 2; i >= 0; i--) {
            if (this.mRecyclePile[viewType][i] != null) {
                View recycleView = this.mRecyclePile[viewType][i];
                this.mRecyclePile[viewType][i] = null;
                return recycleView;
            }
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setView(int position, int targetIndex) {
        if (this.mAdapter != null && position >= 0 && position < this.mItemCount) {
            int viewType = this.mAdapter.getItemViewType(position);
            View view = this.mAdapter.getView(position, getRecycledView(viewType), this);
            if (view != null) {
                view.setTag(TAG_KEY_TYPE, Integer.valueOf(viewType));
                addView(view);
                this.mViews[targetIndex] = view;
                return;
            }
            return;
        }
        this.mViews[targetIndex] = null;
    }

    public float getExactPosition() {
        return this.mPosition + (this.mOffset * 0.9f);
    }

    private void animateCurrentView() {
        long t = SystemClock.uptimeMillis();
        float dt = (t - this.mAnimationTime) / 1000.0f;
        if (dt > 0.1f) {
            dt = 0.1f;
        }
        while (dt > 0.0f) {
            float timeStep = Math.min(dt, this.mAnimationMaxStep);
            integrate(timeStep);
            dt -= timeStep;
        }
        if (Math.abs(this.mVelocity) < 0.01f && Math.abs(this.mOffset) < 0.002f) {
            this.mOffset = 0.0f;
            notifyTranslate();
            this.mAnimating = false;
        }
        this.mAnimationTime = t;
    }

    private static class Derivative {
        float dv;
        float dx;

        private Derivative() {
        }
    }

    private void integrate(float dt) {
        evaluate(this.mOffset, this.mVelocity, 0.0f, null, this.mDerivatives[0]);
        evaluate(this.mOffset, this.mVelocity, dt * OFFSET_THRESHOLD, this.mDerivatives[0], this.mDerivatives[1]);
        evaluate(this.mOffset, this.mVelocity, dt * OFFSET_THRESHOLD, this.mDerivatives[1], this.mDerivatives[2]);
        evaluate(this.mOffset, this.mVelocity, dt, this.mDerivatives[2], this.mDerivatives[3]);
        float dxdt = 0.16666667f * (this.mDerivatives[0].dx + (2.0f * (this.mDerivatives[1].dx + this.mDerivatives[2].dx)) + this.mDerivatives[3].dx);
        float dvdt = 0.16666667f * (this.mDerivatives[0].dv + (2.0f * (this.mDerivatives[1].dv + this.mDerivatives[2].dv)) + this.mDerivatives[3].dv);
        this.mOffset += dxdt * dt;
        this.mVelocity += dvdt * dt;
        notifyTranslate();
    }

    private Derivative evaluate(float initialOffset, float initialVelocity, float dt, Derivative d, Derivative output) {
        float offset = initialOffset;
        float velocity = initialVelocity;
        if (d != null) {
            offset += d.dx * dt;
            velocity += d.dv * dt;
        }
        output.dx = velocity;
        output.dv = ((-this.mSpringStiffness) * offset) - (this.mDamping * velocity);
        return output;
    }

    public boolean getVertical() {
        return this.mVertical;
    }
}
