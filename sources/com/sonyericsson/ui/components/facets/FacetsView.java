package com.sonyericsson.ui.components.facets;

import android.content.Context;
import android.content.res.TypedArray;
import android.util.AttributeSet;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.sonyericsson.timescape.ui.R;

/* loaded from: classes.dex */
public class FacetsView extends ViewGroup {
    public static final int INVALID_POSITION = -1;
    private FacetsAdapter mAdapter;
    private FacetsGallery mContentArea;
    private NavigationArea mNavigationArea;
    private boolean mVerticalNavigationAreaInLandscape;

    public interface OnItemSelectedListener {
        void onItemSelected(View view, int i, long j);
    }

    public FacetsView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.mVerticalNavigationAreaInLandscape = false;
        init(context, attrs);
    }

    public FacetsView(Context context) {
        super(context);
        this.mVerticalNavigationAreaInLandscape = false;
        init(context, null);
    }

    private void init(Context context, AttributeSet attrs) {
        TypedArray atributesArray;
        LayoutInflater.from(context).inflate(R.layout.facets_component_layout, (ViewGroup) this, true);
        this.mContentArea = (FacetsGallery) findViewById(R.id.facets_content_area);
        this.mNavigationArea = (NavigationArea) findViewById(R.id.facets_navigation);
        this.mNavigationArea.setContentArea(this.mContentArea);
        setFocusableInTouchMode(true);
        if (attrs != null && (atributesArray = context.obtainStyledAttributes(attrs, R.styleable.FacetsView)) != null) {
            int spacing = atributesArray.getDimensionPixelOffset(8, getSpacing());
            if (spacing != -1) {
                setSpacing(spacing);
            }
            boolean transformationEnabled = atributesArray.getBoolean(9, isTransformationEnabled());
            setTransformationEnabled(transformationEnabled);
            boolean circular = atributesArray.getBoolean(11, isCircular());
            setCircular(circular);
            boolean showPosmarkers = false;
            if (!circular) {
                showPosmarkers = atributesArray.getBoolean(10, isPosMarkersEnabled());
            }
            setPosMarkersEnabled(showPosmarkers);
            boolean posUpdatesDuringTouchEnabeldInNavigationArea = atributesArray.getBoolean(13, isPosUpdatesDuringTouchEnabeldInNavigationArea());
            setPosUpdatesDuringTouchEnabeldInNavigationArea(posUpdatesDuringTouchEnabeldInNavigationArea);
            boolean posUpdatesDuringFlingEnabeldInNavigationArea = atributesArray.getBoolean(14, isPosUpdatesDuringFlingEnabeldInNavigationArea());
            setPosUpdatesDuringFlingEnabeldInNavigationArea(posUpdatesDuringFlingEnabeldInNavigationArea);
            int itemHeight = atributesArray.getDimensionPixelOffset(0, -1);
            if (itemHeight != -1) {
                setItemHeight(itemHeight);
            }
            int itemWidth = atributesArray.getDimensionPixelOffset(1, -1);
            if (itemWidth != -1) {
                setItemWidth(itemWidth);
            }
            int factor = atributesArray.getInteger(2, getEnlargeSelectionFactor());
            setEnlargeSelectionFactor(factor);
            boolean verticalNavigationAreaInLandscape = atributesArray.getBoolean(16, this.mVerticalNavigationAreaInLandscape);
            setVerticalNavigationAreaInLandscape(verticalNavigationAreaInLandscape);
            atributesArray.recycle();
        }
        requestLayout();
    }

    public void setVerticalNavigationAreaInLandscape(boolean vertical) {
        this.mVerticalNavigationAreaInLandscape = vertical;
        if (isCurrentOrientationIsLandscape() && this.mVerticalNavigationAreaInLandscape) {
            this.mNavigationArea.setOrientation(1);
        } else {
            this.mNavigationArea.setOrientation(0);
        }
        requestLayout();
    }

    public boolean getVerticalNavigationAreaInLandscape() {
        return this.mVerticalNavigationAreaInLandscape;
    }

    public void setPosUpdatesDuringFlingEnabeldInNavigationArea(boolean enabled) {
        this.mNavigationArea.setPosUpdatesDuringFlingEnabeld(enabled);
    }

    public boolean isPosUpdatesDuringFlingEnabeldInNavigationArea() {
        return this.mNavigationArea.isPosUpdatesDuringFlingEnabeld();
    }

    public boolean isPosUpdatesDuringTouchEnabeldInNavigationArea() {
        return this.mNavigationArea.isPosUpdatesDuringTouchEnabeld();
    }

    public void setPosUpdatesDuringTouchEnabeldInNavigationArea(boolean posUpdatesDuringTouchEnabeldInNavigationArea) {
        this.mNavigationArea.setPosUpdatesDuringTouchEnabeld(posUpdatesDuringTouchEnabeldInNavigationArea);
    }

    public FacetsAdapter getAdapter() {
        return this.mAdapter;
    }

    public void setAdapter(FacetsAdapter adapter) {
        setAdapter(adapter, new CircularController());
    }

    public void setAdapter(FacetsAdapter adapter, CircularController controller) {
        if (adapter != null) {
            this.mAdapter = adapter;
            this.mNavigationArea.setAdapter(adapter, controller);
            this.mContentArea.setAdapter(adapter, controller);
            this.mNavigationArea.setSelection(0);
            invalidate();
        }
    }

    public void setOnItemSelectedListener(final OnItemSelectedListener listener) {
        this.mNavigationArea.setOnItemSelectedListener(new OnItemSelectedListener() { // from class: com.sonyericsson.ui.components.facets.FacetsView.1
            @Override // com.sonyericsson.ui.components.facets.FacetsView.OnItemSelectedListener
            public void onItemSelected(View view, int position, long id) {
                CircularAdapter adapter = FacetsView.this.mNavigationArea.getTitles().getAdapter();
                View view2 = FacetsView.this.mContentArea.getCurrentView();
                long id2 = adapter.getItemId(position);
                listener.onItemSelected(view2, position, id2);
            }
        });
    }

    public void setSelection(int position) {
        this.mNavigationArea.setSelection(position);
    }

    public View getSelectedView() {
        if (this.mAdapter == null || getSelection() == -1) {
            return null;
        }
        View selectedView = this.mContentArea.getCurrentView();
        return selectedView;
    }

    public int getSelection() {
        if (this.mAdapter == null) {
            return -1;
        }
        return this.mNavigationArea.getSelection();
    }

    public boolean isCircular() {
        return this.mNavigationArea.isCircular();
    }

    public void setCircular(boolean circular) {
        if (circular != isCircular()) {
            this.mNavigationArea.setCircular(circular);
            this.mContentArea.setCircular(circular);
        }
    }

    public void setTransformationEnabled(boolean transformationEnabled) {
        this.mNavigationArea.setTransformationEnabled(transformationEnabled);
    }

    public boolean isTransformationEnabled() {
        return this.mNavigationArea.isTransformationEnabled();
    }

    public void setPosMarkersEnabled(boolean enabled) {
        this.mNavigationArea.setPosMarkersEnabled(enabled);
    }

    public boolean isPosMarkersEnabled() {
        return this.mNavigationArea.isPosMarkersEnabled();
    }

    private boolean isCurrentOrientationIsLandscape() {
        return getContext().getResources().getConfiguration().orientation == 2;
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        int height = getHeight();
        int width = getWidth();
        int navigationAreaHeight = this.mNavigationArea.getMeasuredHeight();
        int navigationAreaWidth = this.mNavigationArea.getMeasuredWidth();
        if (isCurrentOrientationIsLandscape() && this.mVerticalNavigationAreaInLandscape) {
            int navigationAreaLeft = width - navigationAreaWidth;
            this.mNavigationArea.layout(navigationAreaLeft, 0, width, height);
            if (this.mContentArea != null) {
                this.mContentArea.layout(0, 0, navigationAreaLeft, height);
                return;
            }
            return;
        }
        this.mNavigationArea.layout(0, height - navigationAreaHeight, width, height);
        if (this.mContentArea != null) {
            this.mContentArea.layout(0, 0, width, height - navigationAreaHeight);
        }
    }

    @Override // android.view.View
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        if (isCurrentOrientationIsLandscape() && this.mVerticalNavigationAreaInLandscape) {
            int widthMode = View.MeasureSpec.getMode(widthMeasureSpec);
            this.mNavigationArea.measure(widthMeasureSpec, heightMeasureSpec);
            int navigationAreaMeasuredWidth = this.mNavigationArea.getMeasuredWidth();
            int contentAreaWidthSpec = (View.MeasureSpec.getSize(widthMeasureSpec) - navigationAreaMeasuredWidth) | widthMode;
            this.mContentArea.measure(contentAreaWidthSpec, heightMeasureSpec);
            setMeasuredDimension(measureWidth(widthMeasureSpec), measureHeight(heightMeasureSpec));
            return;
        }
        int heightMode = View.MeasureSpec.getMode(heightMeasureSpec);
        this.mNavigationArea.measure(widthMeasureSpec, heightMeasureSpec);
        int navigationAreaMeasuredHeight = this.mNavigationArea.getMeasuredHeight();
        int contentAreaHeightSpec = (View.MeasureSpec.getSize(heightMeasureSpec) - navigationAreaMeasuredHeight) | heightMode;
        this.mContentArea.measure(widthMeasureSpec, contentAreaHeightSpec);
        setMeasuredDimension(measureWidth(widthMeasureSpec), measureHeight(heightMeasureSpec));
    }

    private int measureWidth(int measureSpec) {
        int measuredWidth;
        int specMode = View.MeasureSpec.getMode(measureSpec);
        int specSize = View.MeasureSpec.getSize(measureSpec);
        if (specMode == 1073741824) {
            return specSize;
        }
        int navigationAreaMeasuredWidth = this.mNavigationArea.getMeasuredWidth();
        int contentAreaMeasuredWidth = this.mContentArea.getMeasuredWidth();
        if (isCurrentOrientationIsLandscape() && this.mVerticalNavigationAreaInLandscape) {
            measuredWidth = navigationAreaMeasuredWidth + contentAreaMeasuredWidth;
        } else {
            measuredWidth = Math.max(navigationAreaMeasuredWidth, contentAreaMeasuredWidth);
        }
        int result = getPaddingLeft() + measuredWidth + getPaddingRight();
        if (specMode == Integer.MIN_VALUE) {
            return Math.min(result, specSize);
        }
        return result;
    }

    private int measureHeight(int measureSpec) {
        int measuredHeight;
        int specMode = View.MeasureSpec.getMode(measureSpec);
        int specSize = View.MeasureSpec.getSize(measureSpec);
        if (specMode == 1073741824) {
            return specSize;
        }
        int navigationAreaMeasuredHeight = this.mNavigationArea.getMeasuredWidth();
        int contentAreaMeasuredHeight = this.mContentArea.getMeasuredHeight();
        if (isCurrentOrientationIsLandscape() && this.mVerticalNavigationAreaInLandscape) {
            measuredHeight = Math.max(navigationAreaMeasuredHeight, contentAreaMeasuredHeight);
        } else {
            measuredHeight = navigationAreaMeasuredHeight + contentAreaMeasuredHeight;
        }
        int result = getPaddingTop() + measuredHeight + getPaddingBottom();
        if (specMode == Integer.MIN_VALUE) {
            return Math.min(result, specSize);
        }
        return result;
    }

    @Override // android.view.View, android.view.KeyEvent.Callback
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        boolean result = this.mNavigationArea.onKeyDown(keyCode, event);
        if (!result && this.mContentArea != null) {
            result = this.mContentArea.onKeyDown(keyCode, event);
        }
        if (result) {
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    public void setEnlargeSelectionFactor(int factor) {
        this.mNavigationArea.setEnlargeSelectionFactor(factor / 100.0f);
    }

    public int getEnlargeSelectionFactor() {
        return (int) (this.mNavigationArea.getEnlargeSelectionFactor() * 100.0f);
    }

    public void setSpacing(int spacing) {
        this.mNavigationArea.setSpacing(spacing);
    }

    public int getSpacing() {
        return this.mNavigationArea.getSpacing();
    }

    public void setItemHeight(int itemHeight) {
        this.mNavigationArea.setItemHeight(itemHeight);
    }

    public int getItemHeight() {
        return this.mNavigationArea.getItemHeight();
    }

    public void setItemWidth(int itemWidth) {
        this.mNavigationArea.setItemWidth(itemWidth);
    }

    public int getItemWidth() {
        return this.mNavigationArea.getItemWidth();
    }
}
