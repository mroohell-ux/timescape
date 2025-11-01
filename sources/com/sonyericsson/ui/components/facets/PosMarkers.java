package com.sonyericsson.ui.components.facets;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.AlphaAnimation;
import com.sonyericsson.timescape.ui.R;

/* loaded from: classes.dex */
class PosMarkers extends View {
    private int[] mAlphaFactors;
    private Paint mBgPaint;
    private boolean mEnabled;
    private AlphaAnimation mFadeFormOpaqueToTransparent;
    private Paint mFgPaint;
    private boolean mHorizontalMode;
    private int mLastTrigger;
    private int mMarkerSize;
    private float mPositionMarkersAlphaAtIdle;
    private Bitmap mSelectedMarkerHorizontal;
    private Bitmap mSelectedMarkerVertical;
    private Bitmap mUnselectedMarkerHorizontal;
    private Bitmap mUnselectedMarkerVertical;
    private static int NONE = 0;
    private static int TITLES = 1;
    private static int CONTENT_AREA = 2;

    public PosMarkers(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.mPositionMarkersAlphaAtIdle = 0.0f;
        this.mFadeFormOpaqueToTransparent = null;
        this.mAlphaFactors = null;
        this.mHorizontalMode = true;
        this.mMarkerSize = 0;
        this.mLastTrigger = NONE;
        init();
    }

    public PosMarkers(Context context) {
        super(context);
        this.mPositionMarkersAlphaAtIdle = 0.0f;
        this.mFadeFormOpaqueToTransparent = null;
        this.mAlphaFactors = null;
        this.mHorizontalMode = true;
        this.mMarkerSize = 0;
        this.mLastTrigger = NONE;
        init();
    }

    private void init() {
        this.mBgPaint = new Paint();
        this.mFgPaint = new Paint();
        this.mPositionMarkersAlphaAtIdle = getContext().getResources().getInteger(R.integer.facets_position_markers_alpha_at_idle) / 100.0f;
        this.mFadeFormOpaqueToTransparent = new AlphaAnimation(1.0f, this.mPositionMarkersAlphaAtIdle);
        this.mFadeFormOpaqueToTransparent.setFillBefore(true);
        this.mFadeFormOpaqueToTransparent.setFillAfter(true);
        this.mFadeFormOpaqueToTransparent.setDuration(1500L);
        this.mFadeFormOpaqueToTransparent.setStartOffset(1500L);
        AlphaAnimation keepTransparent = new AlphaAnimation(this.mPositionMarkersAlphaAtIdle, this.mPositionMarkersAlphaAtIdle);
        keepTransparent.setFillAfter(true);
        keepTransparent.setDuration(0L);
        setAnimation(keepTransparent);
        this.mEnabled = true;
    }

    public void setPosMarkerBitmapDrawable(Drawable drawable, boolean selected, boolean horizontal) {
        if (drawable instanceof BitmapDrawable) {
            Bitmap bitmap = ((BitmapDrawable) drawable).getBitmap();
            if (selected && horizontal) {
                this.mSelectedMarkerHorizontal = bitmap;
            } else if (!selected && horizontal) {
                this.mUnselectedMarkerHorizontal = bitmap;
            } else if (selected && !horizontal) {
                this.mSelectedMarkerVertical = bitmap;
            } else if (!selected && !horizontal) {
                this.mUnselectedMarkerVertical = bitmap;
            }
            int height = bitmap.getHeight();
            int width = bitmap.getWidth();
            int size = Math.max(height, width);
            this.mMarkerSize = Math.max(this.mMarkerSize, size);
        }
    }

    private void addMarkers(int nbrMarkers) {
        this.mAlphaFactors = new int[nbrMarkers];
        updateMarkers(0, 0.0f);
    }

    public void updateMarkers(int selectedItemPosition, float offset) {
        if (isEnabled()) {
            int destPos = -1;
            int compare = Float.compare(offset, 0.0f);
            if (compare < 0) {
                destPos = selectedItemPosition + 1;
            } else if (compare > 0) {
                destPos = selectedItemPosition - 1;
            }
            float absOffset = Math.abs(offset);
            float origAlpha = 255.0f * (1.0f - absOffset);
            float destAlpha = 255.0f - origAlpha;
            for (int i = 0; i < this.mAlphaFactors.length; i++) {
                float alphaFactorForMarker = 0.0f;
                if (i == selectedItemPosition) {
                    alphaFactorForMarker = origAlpha;
                } else if (i == destPos) {
                    alphaFactorForMarker = destAlpha;
                }
                this.mAlphaFactors[i] = (int) alphaFactorForMarker;
            }
            invalidate();
        }
    }

    private void fadeFromOpaqueToTransparent() {
        if (isEnabled()) {
            this.mFadeFormOpaqueToTransparent.reset();
            startAnimation(this.mFadeFormOpaqueToTransparent);
        }
    }

    private void keepOpaque() {
        if (isEnabled()) {
            clearAnimation();
        }
    }

    @Override // android.view.View
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int height;
        int width;
        if (this.mHorizontalMode) {
            width = View.MeasureSpec.getSize(widthMeasureSpec);
            int specMode = View.MeasureSpec.getMode(heightMeasureSpec);
            int specSize = View.MeasureSpec.getSize(heightMeasureSpec);
            if (specMode == 1073741824) {
                height = specSize;
            } else {
                height = this.mMarkerSize;
                if (specMode == Integer.MIN_VALUE) {
                    height = Math.min(height, specSize);
                }
            }
        } else {
            height = View.MeasureSpec.getSize(heightMeasureSpec);
            int specMode2 = View.MeasureSpec.getMode(widthMeasureSpec);
            int specSize2 = View.MeasureSpec.getSize(widthMeasureSpec);
            if (specMode2 == 1073741824) {
                width = specSize2;
            } else {
                width = this.mMarkerSize;
                if (specMode2 == Integer.MIN_VALUE) {
                    width = Math.min(width, specSize2);
                }
            }
        }
        setMeasuredDimension(width, height);
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        if (isEnabled()) {
            int totalSize = this.mAlphaFactors.length * this.mMarkerSize;
            int offset = ((isHorizontalMode() ? getWidth() : getHeight()) - totalSize) / 2;
            for (int i = 0; i < this.mAlphaFactors.length; i++) {
                int x = offset + (this.mMarkerSize * i) + ((this.mMarkerSize - (isHorizontalMode() ? this.mSelectedMarkerHorizontal.getWidth() : this.mSelectedMarkerHorizontal.getHeight())) / 2);
                int y = (this.mMarkerSize - this.mSelectedMarkerHorizontal.getHeight()) / 2;
                if (isHorizontalMode()) {
                    drawMarker(canvas, i, x, y);
                } else {
                    drawMarker(canvas, i, y, x);
                }
            }
        }
    }

    private void drawMarker(Canvas canvas, int i, int x, int y) {
        Bitmap markerUnselected = this.mHorizontalMode ? this.mUnselectedMarkerHorizontal : this.mUnselectedMarkerVertical;
        canvas.drawBitmap(markerUnselected, x, y, this.mBgPaint);
        int alphaFactor = this.mAlphaFactors[i];
        this.mFgPaint.setAlpha(alphaFactor);
        if (alphaFactor != 0) {
            Bitmap markerSelected = this.mHorizontalMode ? this.mSelectedMarkerHorizontal : this.mSelectedMarkerVertical;
            canvas.drawBitmap(markerSelected, x, y, this.mFgPaint);
        }
    }

    public void setHorizontalMode(boolean horizontalMode) {
        this.mHorizontalMode = horizontalMode;
    }

    public boolean isHorizontalMode() {
        return this.mHorizontalMode;
    }

    @Override // android.view.View
    public int getVisibility() {
        if (!isEnabled()) {
            return 8;
        }
        int visibility = super.getVisibility();
        return visibility;
    }

    @Override // android.view.View
    public void setEnabled(boolean mEnabled) {
        this.mEnabled = mEnabled;
        requestLayout();
    }

    @Override // android.view.View
    public boolean isEnabled() {
        return this.mEnabled;
    }

    public float getPosMarkersAlphaWhenIdle() {
        return this.mPositionMarkersAlphaAtIdle;
    }

    public void setPosMarkersAlphaWhenIdle(float alpha) {
        this.mPositionMarkersAlphaAtIdle = alpha;
    }

    public void onContentAreaTouch(MotionEvent event) {
        switch (event.getAction()) {
            case 0:
                keepOpaque();
                this.mLastTrigger = CONTENT_AREA;
                break;
            case 1:
            case 3:
                fadeFromOpaqueToTransparent();
                break;
        }
    }

    public void onContentAreaTranslate(int position, float offset) {
        if (this.mLastTrigger == CONTENT_AREA) {
            updateMarkers(position, offset);
        }
    }

    public void onTitlesTouch(MotionEvent event) {
        switch (event.getAction()) {
            case 0:
                keepOpaque();
                this.mLastTrigger = TITLES;
                break;
            case 1:
            case 3:
                fadeFromOpaqueToTransparent();
                break;
        }
    }

    public void onQuickNavigationListOpen() {
        keepOpaque();
    }

    public void onQuickNavigationListClose() {
        fadeFromOpaqueToTransparent();
    }

    public void onTitlesDraw(int selectedItemPosition, float selectedTitleRelativeOffset) {
        if (this.mLastTrigger == TITLES) {
            updateMarkers(selectedItemPosition, selectedTitleRelativeOffset);
            invalidate();
        }
    }

    public void onNbrOfItemHasChaged(int nbrMarkers) {
        addMarkers(nbrMarkers);
    }

    public void onSetSelection(int position) {
        updateMarkers(position, 0.0f);
    }

    public void onKeyDownWasHandled() {
        this.mLastTrigger = TITLES;
        fadeFromOpaqueToTransparent();
    }
}
