package com.sonyericsson.ui.components.facets;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.Transformation;
import android.widget.SpinnerAdapter;
import com.sonyericsson.ui.components.facets.gallery.AdapterView;
import com.sonyericsson.ui.components.facets.gallery.Gallery;

/* loaded from: classes.dex */
class TitlesGallery extends Gallery {
    private static final float COMPENSATION_FOR_OVERLAY = 0.8f;
    private static final float DEFAULT_ENLARGEMENT_FACTOR_FOR_SELECTED_ITEM = 0.0f;
    private boolean TransformationEnabled;
    private Drawable mBackgroundHorizontal;
    private Drawable mBackgroundVertical;
    private Bitmap mBitmap;
    private boolean mCircular;
    private Canvas mCopy;
    private float mEnlargeSelectionFactor;
    private Paint mErase;
    FlingFilteringItemSelectedListenerRunnable mFlingFilter;
    private LinearGradient mGradientBegin;
    private Rect mGradientBeginRect;
    private LinearGradient mGradientEnd;
    private Rect mGradientEndRect;
    private boolean mHasBeenLongPressed;
    private MotionEvent mLastActionDownEvent;
    private OnFlingListener mListener;
    private boolean mLongPressCancellationInProgress;
    private int mLongPressTimeOutCounter;
    private OnLongPressTimeOutRunnable mOnLongPressTimeOutRunnable;
    private Paint mPaint;
    private boolean mPosUpdatesDuringTouchEnabeld;
    public int mSelectedPosition;
    private Drawable mSelectionOverlayHorizontal;
    private Drawable mSelectionOverlayVertical;
    private boolean mSingleCallbackMode;
    private int mSpacing;
    private boolean mTitlesAreBeingTouched;
    private boolean mWasFlinging;
    private boolean mWasTapped;
    private OnDispatchDrawListner onDispatchDrawListner;

    public interface OnDispatchDrawListner {
        void onDispatchDraw(Canvas canvas);
    }

    public interface OnFlingListener {
        void onFlingEnded();

        void onFlingStarted();
    }

    static /* synthetic */ int access$608(TitlesGallery x0) {
        int i = x0.mLongPressTimeOutCounter;
        x0.mLongPressTimeOutCounter = i + 1;
        return i;
    }

    static /* synthetic */ int access$610(TitlesGallery x0) {
        int i = x0.mLongPressTimeOutCounter;
        x0.mLongPressTimeOutCounter = i - 1;
        return i;
    }

    public TitlesGallery(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        this.mTitlesAreBeingTouched = false;
        this.onDispatchDrawListner = null;
        this.mFlingFilter = null;
        this.mEnlargeSelectionFactor = 0.0f;
        this.mPosUpdatesDuringTouchEnabeld = false;
        this.mSingleCallbackMode = true;
        this.mWasFlinging = false;
        this.mWasTapped = false;
        this.mHasBeenLongPressed = false;
        this.mLongPressTimeOutCounter = 0;
        this.mLastActionDownEvent = null;
        this.mLongPressCancellationInProgress = false;
        this.mBackgroundHorizontal = null;
        this.mBackgroundVertical = null;
        this.mOnLongPressTimeOutRunnable = null;
        init(attrs);
    }

    public TitlesGallery(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.mTitlesAreBeingTouched = false;
        this.onDispatchDrawListner = null;
        this.mFlingFilter = null;
        this.mEnlargeSelectionFactor = 0.0f;
        this.mPosUpdatesDuringTouchEnabeld = false;
        this.mSingleCallbackMode = true;
        this.mWasFlinging = false;
        this.mWasTapped = false;
        this.mHasBeenLongPressed = false;
        this.mLongPressTimeOutCounter = 0;
        this.mLastActionDownEvent = null;
        this.mLongPressCancellationInProgress = false;
        this.mBackgroundHorizontal = null;
        this.mBackgroundVertical = null;
        this.mOnLongPressTimeOutRunnable = null;
        init(attrs);
    }

    public TitlesGallery(Context context) {
        super(context);
        this.mTitlesAreBeingTouched = false;
        this.onDispatchDrawListner = null;
        this.mFlingFilter = null;
        this.mEnlargeSelectionFactor = 0.0f;
        this.mPosUpdatesDuringTouchEnabeld = false;
        this.mSingleCallbackMode = true;
        this.mWasFlinging = false;
        this.mWasTapped = false;
        this.mHasBeenLongPressed = false;
        this.mLongPressTimeOutCounter = 0;
        this.mLastActionDownEvent = null;
        this.mLongPressCancellationInProgress = false;
        this.mBackgroundHorizontal = null;
        this.mBackgroundVertical = null;
        this.mOnLongPressTimeOutRunnable = null;
        init(null);
    }

    private void init(AttributeSet attrs) {
        setCircular(false);
        this.mPaint = new Paint();
        this.mPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));
        this.mErase = new Paint();
        this.mErase.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
        setDrawingCacheEnabled(true);
        setCallbackDuringFling(false);
        setTransformationEnabled(true);
        setHapticFeedbackEnabled(false);
        this.mOnLongPressTimeOutRunnable = new OnLongPressTimeOutRunnable();
    }

    @Override // com.sonyericsson.ui.components.facets.gallery.Gallery, android.view.ViewGroup, android.view.ViewParent
    public boolean showContextMenuForChild(View originalView) {
        if (getParent() != null) {
            return getParent().showContextMenuForChild(originalView);
        }
        return false;
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (getOrientation() == 0) {
            drawSelectionOverlayHorizontal(canvas);
        } else {
            drawSelectionOverlayVertical(canvas);
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void dispatchDraw(Canvas canvas) {
        if (this.mBitmap != null) {
            this.mCopy.drawPaint(this.mErase);
            super.dispatchDraw(this.mCopy);
            this.mPaint.setShader(this.mGradientBegin);
            this.mCopy.drawRect(this.mGradientBeginRect, this.mPaint);
            this.mPaint.setShader(this.mGradientEnd);
            this.mCopy.drawRect(this.mGradientEndRect, this.mPaint);
            canvas.drawBitmap(this.mBitmap, 0.0f, 0.0f, (Paint) null);
        } else {
            super.dispatchDraw(canvas);
        }
        if (this.onDispatchDrawListner != null) {
            this.onDispatchDrawListner.onDispatchDraw(canvas);
        }
    }

    private void drawSelectionOverlayHorizontal(Canvas canvas) {
        float overlayWidth;
        View selectedView = getSelectedView();
        if (selectedView != null) {
            int selectedViewIndex = -1;
            int childCount = getChildCount();
            int i = 0;
            while (true) {
                if (i >= childCount) {
                    break;
                }
                View view = getChildAt(i);
                if (view != selectedView) {
                    i++;
                } else {
                    selectedViewIndex = i;
                    break;
                }
            }
            int targetViewIndex = selectedViewIndex;
            if (selectedViewIndex != -1) {
                int[] selViewLocation = new int[2];
                selectedView.getLocationInWindow(selViewLocation);
                float selTop = selectedView.getTop();
                float selBottom = selectedView.getBottom();
                float selWidth = selectedView.getWidth() + selectedView.getPaddingLeft() + selectedView.getPaddingRight();
                float selLeft = selViewLocation[0];
                int[] parentLocation = new int[2];
                getLocationInWindow(parentLocation);
                float parentLeft = parentLocation[0];
                float parentWidth = getWidth();
                float centerParent = parentLeft + (parentWidth / 2.0f);
                float centerSelView = selLeft + (selWidth / 2.0f);
                if (centerSelView < centerParent) {
                    if (selectedViewIndex < getCount()) {
                        targetViewIndex = selectedViewIndex + 1;
                    }
                } else if (centerSelView > centerParent && selectedViewIndex > 0) {
                    targetViewIndex = selectedViewIndex - 1;
                }
                if (targetViewIndex != selectedViewIndex && targetViewIndex > 0 && targetViewIndex < getChildCount()) {
                    View targetView = getChildAt(targetViewIndex);
                    int[] targetLocation = new int[2];
                    targetView.getLocationInWindow(targetLocation);
                    float targetWidth = targetView.getWidth() + targetView.getPaddingLeft() + targetView.getPaddingRight();
                    float targetLeft = targetLocation[0];
                    float centerTarget = targetLeft + (targetWidth / 2.0f);
                    overlayWidth = selWidth + (((centerSelView - centerParent) / (centerSelView - centerTarget)) * (targetWidth - selWidth));
                } else {
                    overlayWidth = selWidth;
                }
                float scaleFactorForView = getScaleFactorForView(selectedView);
                float overlayWidth2 = overlayWidth * COMPENSATION_FOR_OVERLAY * scaleFactorForView;
                float overlayLeft = centerParent - (overlayWidth2 / 2.0f);
                float overlayRight = centerParent + (overlayWidth2 / 2.0f);
                Rect drawingRect = new Rect();
                getDrawingRect(drawingRect);
                Rect rect = new Rect((int) overlayLeft, (int) selTop, (int) overlayRight, (int) selBottom);
                this.mSelectionOverlayHorizontal.setBounds(rect);
                this.mSelectionOverlayHorizontal.draw(canvas);
            }
        }
    }

    private void drawSelectionOverlayVertical(Canvas canvas) {
        float overlayHeight;
        View selectedView = getSelectedView();
        if (selectedView != null) {
            int selectedViewIndex = -1;
            int childCount = getChildCount();
            int i = 0;
            while (true) {
                if (i >= childCount) {
                    break;
                }
                View view = getChildAt(i);
                if (view != selectedView) {
                    i++;
                } else {
                    selectedViewIndex = i;
                    break;
                }
            }
            int targetViewIndex = selectedViewIndex;
            if (selectedViewIndex != -1) {
                float selLeft = selectedView.getLeft();
                float selRight = selectedView.getRight();
                float selHeight = selectedView.getPaddingTop() + selectedView.getHeight() + selectedView.getPaddingBottom();
                float selTop = selectedView.getTop() - this.mSpacing;
                float parentTop = getTop();
                float parentHeight = getHeight();
                float centerParent = parentTop + (parentHeight / 2.0f);
                float centerSelView = selTop + (selHeight / 2.0f);
                if (centerSelView < centerParent) {
                    if (selectedViewIndex < getCount()) {
                        targetViewIndex = selectedViewIndex + 1;
                    }
                } else if (centerSelView > centerParent && selectedViewIndex > 0) {
                    targetViewIndex = selectedViewIndex - 1;
                }
                if (targetViewIndex != selectedViewIndex && targetViewIndex > 0 && targetViewIndex < getChildCount()) {
                    View targetView = getChildAt(targetViewIndex);
                    float targetHeight = targetView.getPaddingTop() + targetView.getHeight() + targetView.getPaddingBottom();
                    float targetTop = targetView.getTop();
                    float centerTarget = targetTop + (targetHeight / 2.0f);
                    overlayHeight = selHeight + (((centerSelView - centerParent) / (centerSelView - centerTarget)) * (targetHeight - selHeight));
                } else {
                    overlayHeight = selHeight;
                }
                float scaleFactorForView = getScaleFactorForView(selectedView);
                float overlayHeight2 = overlayHeight * COMPENSATION_FOR_OVERLAY * scaleFactorForView;
                float overlayTop = centerParent - (overlayHeight2 / 2.0f);
                float overlayBottom = centerParent + (overlayHeight2 / 2.0f);
                Rect drawingRect = new Rect();
                getDrawingRect(drawingRect);
                Rect rect = new Rect((int) selLeft, (int) overlayTop, (int) selRight, (int) overlayBottom);
                this.mSelectionOverlayVertical.setBounds(rect);
                this.mSelectionOverlayVertical.draw(canvas);
            }
        }
    }

    public void setOnDispatchDrawListner(OnDispatchDrawListner listner) {
        this.onDispatchDrawListner = listner;
    }

    @Override // android.view.View
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        if (w != 0 && h != 0) {
            recreateGradient();
        }
    }

    private void recreateGradient() {
        int width = getWidth();
        int height = getHeight();
        if (width != 0 && height != 0) {
            if (this.mBitmap != null) {
                this.mBitmap.recycle();
            }
            this.mBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            if (getOrientation() == 0) {
                int paddingLeft = getPaddingLeft();
                int paddingRight = getPaddingRight();
                int gradientLenLeft = (int) ((width - paddingLeft) * 0.4f);
                int gradientLenRight = (int) ((width - paddingRight) * 0.4f);
                this.mGradientBeginRect = new Rect(paddingLeft, 0, paddingLeft + gradientLenLeft, height);
                this.mGradientEndRect = new Rect((width - paddingRight) - gradientLenRight, 0, width - paddingRight, height);
                this.mGradientBegin = new LinearGradient(this.mGradientBeginRect.left, 0.0f, this.mGradientBeginRect.left + gradientLenLeft, 0.0f, new int[]{16777215, -1}, (float[]) null, Shader.TileMode.MIRROR);
                this.mGradientEnd = new LinearGradient(this.mGradientEndRect.left, 0.0f, this.mGradientEndRect.left + gradientLenRight, 0.0f, new int[]{-1, 16777215}, (float[]) null, Shader.TileMode.MIRROR);
            } else {
                int paddingTop = getPaddingTop();
                int paddingBottom = getPaddingBottom();
                int gradientLenTop = (int) ((height - paddingTop) * 0.4f);
                int gradientLenBottom = (int) ((height - paddingBottom) * 0.4f);
                this.mGradientBeginRect = new Rect(0, paddingTop, width, paddingTop + gradientLenTop);
                this.mGradientEndRect = new Rect(0, (height - paddingBottom) - gradientLenBottom, width, height - paddingBottom);
                this.mGradientBegin = new LinearGradient(0.0f, this.mGradientBeginRect.top, 0.0f, this.mGradientBeginRect.top + gradientLenTop, new int[]{16777215, -1}, (float[]) null, Shader.TileMode.MIRROR);
                this.mGradientEnd = new LinearGradient(0.0f, this.mGradientEndRect.top, 0.0f, this.mGradientEndRect.top + gradientLenBottom, new int[]{-1, 16777215}, (float[]) null, Shader.TileMode.MIRROR);
            }
            this.mCopy = new Canvas(this.mBitmap);
        }
    }

    @Override // com.sonyericsson.ui.components.facets.gallery.Gallery, android.view.ViewGroup
    public boolean getChildStaticTransformation(View child, Transformation t) {
        if (isTransformationEnabled()) {
            t.clear();
            t.setTransformationType(Transformation.TYPE_MATRIX);
            Matrix matrix = t.getMatrix();
            float scaleFactor = getScaleFactorForView(child);
            if (scaleFactor != 1.0f) {
                matrix.setScale(scaleFactor, scaleFactor, child.getWidth() / 2.0f, child.getHeight() / 2.0f);
            }
        }
        return isTransformationEnabled();
    }

    public float getScaleFactorForView(View view) {
        int childCenter;
        int galleryCenter;
        float threshold;
        if (!this.TransformationEnabled) {
            return 1.0f;
        }
        if (getOrientation() == 0) {
            childCenter = view.getLeft() + (view.getWidth() / 2);
            galleryCenter = getLeft() + (getWidth() / 2);
            threshold = view.getWidth() / 2.0f;
        } else {
            childCenter = view.getTop() + (view.getHeight() / 2);
            galleryCenter = getTop() + (getHeight() / 2);
            threshold = view.getHeight() / 2.0f;
        }
        float offset = Math.abs(galleryCenter - childCenter);
        if (offset >= threshold) {
            return 1.0f;
        }
        float relOffset = (threshold - offset) / threshold;
        float sinusIncrement = (float) (Math.sin((relOffset * 3.141592653589793d) / 2.0d) * getEnlargeSelectionFactor());
        float scaleFactor = 1.0f + sinusIncrement;
        return scaleFactor;
    }

    public float getSelectedTitleRelativeOffset() {
        float ratio;
        View selectedView = getSelectedView();
        if (selectedView == null) {
            return 0.0f;
        }
        if (getOrientation() == 0) {
            int width = selectedView.getWidth();
            float childCenter = selectedView.getLeft() + (width / 2);
            int galleryCenter = getLeft() + (getWidth() / 2);
            float offset = galleryCenter - childCenter;
            ratio = (offset / width) * (-1.0f);
        } else {
            int height = selectedView.getHeight();
            float childCenter2 = selectedView.getTop() + (height / 2);
            int galleryCenter2 = getTop() + (getHeight() / 2);
            float offset2 = galleryCenter2 - childCenter2;
            ratio = (offset2 / height) * (-1.0f);
        }
        if (ratio > 1.0f) {
            return 1.0f;
        }
        if (ratio < -1.0f) {
            return -1.0f;
        }
        return ratio;
    }

    @Override // com.sonyericsson.ui.components.facets.gallery.Gallery, android.view.View
    public boolean onTouchEvent(MotionEvent event) {
        if (this.mHasBeenLongPressed) {
            overrideStupidLongpressMechanismAndPostEvent(event);
            return true;
        }
        switch (event.getAction()) {
            case 0:
                if (!this.mTitlesAreBeingTouched) {
                    this.mLastActionDownEvent = event;
                }
                this.mTitlesAreBeingTouched = true;
                break;
            case 1:
                this.mSelectedPosition = pointToPosition((int) event.getX(), (int) event.getY());
                this.mTitlesAreBeingTouched = false;
                break;
            case 3:
                this.mTitlesAreBeingTouched = false;
                break;
        }
        boolean handled = super.onTouchEvent(event);
        return handled;
    }

    public boolean getTitlesAreBeingTouched() {
        return this.mTitlesAreBeingTouched;
    }

    private final class FlingFilteringItemSelectedListenerRunnable implements Runnable, AdapterView.OnItemSelectedListener {
        private static final int FLING_FINNISHED_DELAY = 300;
        private boolean mIsFlinging = false;
        private AdapterView.OnItemSelectedListener mListener;

        public FlingFilteringItemSelectedListenerRunnable(AdapterView.OnItemSelectedListener listener) {
            this.mListener = listener;
        }

        @Override // java.lang.Runnable
        public void run() {
            this.mIsFlinging = false;
            if (TitlesGallery.this.mListener != null) {
                TitlesGallery.this.mListener.onFlingEnded();
            }
        }

        @Override // com.sonyericsson.ui.components.facets.gallery.AdapterView.OnItemSelectedListener
        public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
            if (this.mIsFlinging) {
                TitlesGallery.this.removeCallbacks(this);
                TitlesGallery.this.postDelayed(this, 300L);
            }
            if (!TitlesGallery.this.mSingleCallbackMode || TitlesGallery.this.mSelectedPosition == position || TitlesGallery.this.mWasFlinging || !TitlesGallery.this.mWasTapped) {
                this.mListener.onItemSelected(parent, view, position, id);
                TitlesGallery.this.mWasFlinging = false;
                TitlesGallery.this.mWasTapped = false;
            }
        }

        @Override // com.sonyericsson.ui.components.facets.gallery.AdapterView.OnItemSelectedListener
        public void onNothingSelected(AdapterView<?> parent) {
            this.mListener.onNothingSelected(parent);
        }

        public void Start() {
            TitlesGallery.this.removeCallbacks(this);
            TitlesGallery.this.postDelayed(this, 300L);
            this.mIsFlinging = true;
            TitlesGallery.this.mWasFlinging = true;
            if (TitlesGallery.this.mListener != null) {
                TitlesGallery.this.mListener.onFlingStarted();
            }
        }

        public boolean isFlining() {
            return this.mIsFlinging;
        }
    }

    @Override // com.sonyericsson.ui.components.facets.gallery.AdapterView
    public void setOnItemSelectedListener(AdapterView.OnItemSelectedListener listener) {
        this.mFlingFilter = new FlingFilteringItemSelectedListenerRunnable(listener);
        super.setOnItemSelectedListener(this.mFlingFilter);
    }

    @Override // com.sonyericsson.ui.components.facets.gallery.Gallery, android.view.GestureDetector.OnGestureListener
    public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
        if (this.mFlingFilter != null) {
            this.mFlingFilter.Start();
        }
        return super.onFling(e1, e2, velocityX, velocityY);
    }

    public boolean isFlining() {
        if (this.mFlingFilter != null) {
            return this.mFlingFilter.isFlining();
        }
        return false;
    }

    public void setOnFlingListener(OnFlingListener listener) {
        this.mListener = listener;
    }

    @Override // com.sonyericsson.ui.components.facets.gallery.Gallery
    public void setSpacing(int spacing) {
        super.setSpacing(spacing);
        this.mSpacing = spacing;
        requestLayout();
    }

    public int getSpacing() {
        return this.mSpacing;
    }

    public void setTransformationEnabled(boolean mEnableTransformation) {
        this.TransformationEnabled = mEnableTransformation;
        invalidate();
    }

    public boolean isTransformationEnabled() {
        return this.TransformationEnabled;
    }

    public void setCircular(boolean circular) {
        if (this.mCircular != circular) {
            this.mCircular = circular;
            CircularAdapter adapter = getAdapter();
            if (adapter != null) {
                adapter.setCircular(circular);
                setAdapter((SpinnerAdapter) adapter);
            }
        }
    }

    public boolean isCircular() {
        return this.mCircular;
    }

    @Override // com.sonyericsson.ui.components.facets.gallery.AbsSpinner, com.sonyericsson.ui.components.facets.gallery.AdapterView
    public CircularAdapter getAdapter() {
        return (CircularAdapter) super.getAdapter();
    }

    @Override // com.sonyericsson.ui.components.facets.gallery.AbsSpinner, com.sonyericsson.ui.components.facets.gallery.AdapterView
    public void setAdapter(SpinnerAdapter adapter) {
        if (adapter instanceof CircularAdapter) {
            CircularAdapter circularAdapter = (CircularAdapter) adapter;
            circularAdapter.setCircular(this.mCircular);
            updateCircularityAndGradient(circularAdapter);
            super.setAdapter(adapter);
            setSelection(0);
        }
    }

    public void updateCircularityAndGradient(CircularAdapter circularAdapter) {
        int numberOfChildren = circularAdapter.getNonCircularCount();
        if (isCircular()) {
            int extraPadding = circularAdapter.getExtraPadding(numberOfChildren);
            if (getOrientation() == 0) {
                int paddingTop = getPaddingTop();
                int paddingBottom = getPaddingBottom();
                setPadding(extraPadding, paddingTop, extraPadding, paddingBottom);
            } else {
                int paddingLeft = getPaddingLeft();
                int paddingRight = getPaddingRight();
                setPadding(paddingLeft, extraPadding, paddingRight, extraPadding);
            }
        }
        recreateGradient();
        if (isCircular()) {
            boolean circularWasPossible = circularAdapter.isCircularPossible();
            int minNbrItemsForCircularity = circularAdapter.getMinNbrItemsForCircularity();
            boolean circularWillBePossible = numberOfChildren >= minNbrItemsForCircularity;
            int selectedItemPosition = getSelectedItemPosition();
            if (!circularWasPossible && circularWillBePossible) {
                circularAdapter.setCircularPossible(true);
                int position = selectedItemPosition + getOffset(circularAdapter);
                setCircularSelection(position);
            }
            if (circularWasPossible && !circularWillBePossible) {
                int position2 = selectedItemPosition % minNbrItemsForCircularity;
                circularAdapter.setCircularPossible(false);
                setSelection(position2);
            }
        }
    }

    @Override // com.sonyericsson.ui.components.facets.gallery.AdapterView
    public int getSelectedItemPosition() {
        return super.getSelectedItemPosition();
    }

    @Override // com.sonyericsson.ui.components.facets.gallery.AbsSpinner, com.sonyericsson.ui.components.facets.gallery.AdapterView
    public void setSelection(int position) {
        CircularAdapter adapter = getAdapter();
        int offset = getOffset(adapter);
        int position2 = position + offset;
        this.mSelectedPosition = position2;
        super.setSelection(position2);
    }

    private int getOffset(CircularAdapter adapter) {
        int nonCircularCount;
        if (!this.mCircular || adapter == null || !adapter.isCircularPossible() || (nonCircularCount = adapter.getNonCircularCount()) <= 0) {
            return 0;
        }
        int steps = Integer.MAX_VALUE / nonCircularCount;
        int offset = (steps / 2) * nonCircularCount;
        return offset;
    }

    @Override // com.sonyericsson.ui.components.facets.gallery.AbsSpinner
    public void setSelection(int position, boolean animate) {
        setSelection(position);
    }

    void setCircularSelection(int position, boolean animate) {
        setCircularSelection(position);
    }

    void setCircularSelection(int position) {
        this.mSelectedPosition = position;
        super.setSelection(position);
    }

    @Override // com.sonyericsson.ui.components.facets.gallery.Gallery, android.view.GestureDetector.OnGestureListener
    public boolean onSingleTapUp(MotionEvent event) {
        int position = pointToPosition((int) event.getX(), (int) event.getY());
        if (position != -1) {
            this.mSelectedPosition = position;
            this.mWasTapped = true;
        }
        return super.onSingleTapUp(event);
    }

    public boolean isPosUpdatesDuringTouchEnabeld() {
        return this.mPosUpdatesDuringTouchEnabeld;
    }

    public void setPosUpdatesDuringTouchEnabeld(boolean enabled) {
        this.mPosUpdatesDuringTouchEnabeld = enabled;
    }

    public void setSingleCallbackMode(boolean singleCallbackMode) {
        this.mSingleCallbackMode = singleCallbackMode;
    }

    public boolean getSingleCallbackMode() {
        return this.mSingleCallbackMode;
    }

    @Override // com.sonyericsson.ui.components.facets.gallery.Gallery, android.view.GestureDetector.OnGestureListener
    public void onLongPress(MotionEvent e) {
        this.mHasBeenLongPressed = true;
        this.mOnLongPressTimeOutRunnable.startTimer(e);
    }

    private final class OnLongPressTimeOutRunnable implements Runnable {
        private static final int LONGPRESS_TIMEOUT_DELAY = 1000;

        private OnLongPressTimeOutRunnable() {
        }

        @Override // java.lang.Runnable
        public void run() {
            TitlesGallery.this.overrideStupidLongpressMechanismAndPostEventAfterTimeout();
            TitlesGallery.access$610(TitlesGallery.this);
        }

        public void startTimer(MotionEvent event) {
            TitlesGallery.access$608(TitlesGallery.this);
            TitlesGallery.this.postDelayed(this, 1000 - (SystemClock.uptimeMillis() - event.getDownTime()));
        }
    }

    private void overrideStupidLongpressMechanismAndPostEvent(MotionEvent wantedEvent) {
        if (!this.mLongPressCancellationInProgress && wantedEvent != null) {
            this.mLongPressCancellationInProgress = true;
            this.mHasBeenLongPressed = false;
            MotionEvent meDown = MotionEvent.obtain(SystemClock.uptimeMillis(), SystemClock.uptimeMillis(), 0, this.mLastActionDownEvent.getX(), this.mLastActionDownEvent.getY(), this.mLastActionDownEvent.getPressure(), this.mLastActionDownEvent.getSize(), this.mLastActionDownEvent.getMetaState(), this.mLastActionDownEvent.getXPrecision(), this.mLastActionDownEvent.getYPrecision(), this.mLastActionDownEvent.getDeviceId(), this.mLastActionDownEvent.getEdgeFlags());
            onTouchEvent(meDown);
            MotionEvent meMove = MotionEvent.obtain(SystemClock.uptimeMillis(), SystemClock.uptimeMillis(), 2, wantedEvent.getX(), wantedEvent.getY(), wantedEvent.getPressure(), wantedEvent.getSize(), wantedEvent.getMetaState(), wantedEvent.getXPrecision(), wantedEvent.getYPrecision(), wantedEvent.getDeviceId(), wantedEvent.getEdgeFlags());
            onTouchEvent(meMove);
            MotionEvent meWanted = MotionEvent.obtain(SystemClock.uptimeMillis(), SystemClock.uptimeMillis(), wantedEvent.getAction(), wantedEvent.getX(), wantedEvent.getY(), wantedEvent.getPressure(), wantedEvent.getSize(), wantedEvent.getMetaState(), wantedEvent.getXPrecision(), wantedEvent.getYPrecision(), wantedEvent.getDeviceId(), wantedEvent.getEdgeFlags());
            onTouchEvent(meWanted);
            this.mLongPressCancellationInProgress = false;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void overrideStupidLongpressMechanismAndPostEventAfterTimeout() {
        if (this.mLongPressTimeOutCounter == 1 && this.mHasBeenLongPressed && !this.mLongPressCancellationInProgress) {
            this.mLongPressCancellationInProgress = true;
            this.mHasBeenLongPressed = false;
            MotionEvent meDown = MotionEvent.obtain(SystemClock.uptimeMillis(), SystemClock.uptimeMillis(), 0, this.mLastActionDownEvent.getX(), this.mLastActionDownEvent.getY(), this.mLastActionDownEvent.getPressure(), this.mLastActionDownEvent.getSize(), this.mLastActionDownEvent.getMetaState(), this.mLastActionDownEvent.getXPrecision(), this.mLastActionDownEvent.getYPrecision(), this.mLastActionDownEvent.getDeviceId(), this.mLastActionDownEvent.getEdgeFlags());
            onTouchEvent(meDown);
            MotionEvent meWanted = MotionEvent.obtain(SystemClock.uptimeMillis(), SystemClock.uptimeMillis(), 1, this.mLastActionDownEvent.getX(), this.mLastActionDownEvent.getY(), this.mLastActionDownEvent.getPressure(), this.mLastActionDownEvent.getSize(), this.mLastActionDownEvent.getMetaState(), this.mLastActionDownEvent.getXPrecision(), this.mLastActionDownEvent.getYPrecision(), this.mLastActionDownEvent.getDeviceId(), this.mLastActionDownEvent.getEdgeFlags());
            onTouchEvent(meWanted);
            this.mLongPressCancellationInProgress = false;
            this.mLongPressCancellationInProgress = false;
        }
    }

    public void setEnlargeSelectionFactor(float factor) {
        if (0.0f <= factor && factor <= 1.0f) {
            this.mEnlargeSelectionFactor = factor;
            invalidate();
        }
    }

    public float getEnlargeSelectionFactor() {
        return this.mEnlargeSelectionFactor;
    }

    @Override // com.sonyericsson.ui.components.facets.gallery.Gallery
    public void setOrientation(int orientation) {
        Drawable background = orientation == 0 ? this.mBackgroundHorizontal : this.mBackgroundVertical;
        setBackgroundDrawable(background);
        super.setOrientation(orientation);
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // com.sonyericsson.ui.components.facets.gallery.Gallery, android.view.View, android.view.KeyEvent.Callback
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        boolean result = false;
        int orientation = getOrientation();
        switch (keyCode) {
            case 19:
                if (orientation == 1 && (result = movePrevious())) {
                    playSoundEffect(2);
                }
                return result;
            case 20:
                if (orientation == 1 && (result = moveNext())) {
                    playSoundEffect(4);
                }
                return result;
            case 21:
                if (orientation == 0 && (result = movePrevious())) {
                    playSoundEffect(1);
                }
                return result;
            case 22:
                if (orientation == 0 && (result = moveNext())) {
                    playSoundEffect(3);
                }
                return result;
            default:
                return result;
        }
    }

    public void setBackgroundHorizontal(Drawable drawable) {
        this.mBackgroundHorizontal = drawable;
    }

    public void setBackgroundVertical(Drawable drawable) {
        this.mBackgroundVertical = drawable;
    }

    public void setSelectionOverlayHorizontal(Drawable drawable) {
        this.mSelectionOverlayHorizontal = drawable;
    }

    public void setSelectionOverlayVertical(Drawable drawable) {
        this.mSelectionOverlayVertical = drawable;
    }
}
