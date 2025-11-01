package com.sonyericsson.ui.components.facets;

import android.content.Context;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.database.DataSetObserver;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SpinnerAdapter;
import com.sonyericsson.timescape.ui.R;
import com.sonyericsson.ui.components.facets.CircularAdapter;
import com.sonyericsson.ui.components.facets.ContentArea;
import com.sonyericsson.ui.components.facets.FacetsView;
import com.sonyericsson.ui.components.facets.TitlesGallery;
import com.sonyericsson.ui.components.facets.gallery.AdapterView;

/* loaded from: classes.dex */
public class NavigationArea extends ViewGroup {
    public static final int HORIZONTAL = 0;
    public static final int VERTICAL = 1;
    private DataSetObserver mAdapterObserver;
    protected boolean mAnimatingList;
    private boolean mCallbackDuringFlingEnabled;
    private ContentArea mContentArea;
    private boolean mHorizontalMode;
    private int mItemHeight;
    private int mItemWidth;
    private int mLastContentPos;
    private FacetsView.OnItemSelectedListener mListner;
    private int mPosMarkerMargin;
    private PosMarkers mPosMarkers;
    private int mPosition;
    private boolean mSetSelectionCalled;
    private boolean mSetSelectionSkipCallbackMode;
    private boolean mShowPosMarkers;
    private int mTitleBarMargin;
    private TitlesGallery mTitles;
    protected boolean mTitlesIsBeeingTouched;

    public void setOrientation(int orientation) {
        switch (orientation) {
            case 0:
                this.mHorizontalMode = true;
                break;
            case 1:
                this.mHorizontalMode = false;
                break;
        }
        this.mPosMarkers.setHorizontalMode(this.mHorizontalMode);
        this.mTitles.setOrientation(orientation);
        requestLayout();
    }

    public int getOrientation() {
        return this.mHorizontalMode ? 0 : 1;
    }

    public boolean isSetSelectionSkipCallbackMode() {
        return this.mSetSelectionSkipCallbackMode;
    }

    public void setSetSelectionSkipCallbackMode(boolean setSelectionSkipCallbackMode) {
        this.mSetSelectionSkipCallbackMode = setSelectionSkipCallbackMode;
    }

    public NavigationArea(Context context) throws Resources.NotFoundException {
        super(context);
        this.mContentArea = null;
        this.mPosition = -1;
        this.mLastContentPos = -1;
        this.mTitlesIsBeeingTouched = false;
        this.mSetSelectionCalled = false;
        this.mSetSelectionSkipCallbackMode = false;
        this.mItemHeight = -1;
        this.mItemWidth = -1;
        this.mPosMarkerMargin = 0;
        this.mTitleBarMargin = 0;
        this.mHorizontalMode = true;
        this.mShowPosMarkers = true;
        this.mAdapterObserver = null;
        init(context);
    }

    public NavigationArea(Context context, AttributeSet attrs) throws Resources.NotFoundException {
        TypedArray a;
        super(context, attrs);
        this.mContentArea = null;
        this.mPosition = -1;
        this.mLastContentPos = -1;
        this.mTitlesIsBeeingTouched = false;
        this.mSetSelectionCalled = false;
        this.mSetSelectionSkipCallbackMode = false;
        this.mItemHeight = -1;
        this.mItemWidth = -1;
        this.mPosMarkerMargin = 0;
        this.mTitleBarMargin = 0;
        this.mHorizontalMode = true;
        this.mShowPosMarkers = true;
        this.mAdapterObserver = null;
        init(context);
        if (attrs != null && (a = context.obtainStyledAttributes(attrs, R.styleable.NavigationArea)) != null) {
            setItemHeight(a.getDimensionPixelOffset(1, getItemHeight()));
            setItemWidth(a.getDimensionPixelOffset(2, getItemWidth()));
            setEnlargeSelectionFactor(a.getInteger(3, (int) (getEnlargeSelectionFactor() * 100.0f)) / 100.0f);
            int posMarkerMargin = a.getDimensionPixelOffset(4, -1);
            if (posMarkerMargin != -1) {
                setPosMarkerMargin(posMarkerMargin);
            }
            int titleBarMargin = a.getDimensionPixelOffset(5, -1);
            if (titleBarMargin != -1) {
                setTitleBarMargin(titleBarMargin);
            }
            setOrientation(a.getInt(0, 0));
            Drawable backgroundHorizontal = a.getDrawable(6);
            if (backgroundHorizontal != null) {
                setBackgroundHorizontal(backgroundHorizontal);
            }
            Drawable backgroundVertical = a.getDrawable(7);
            if (backgroundVertical != null) {
                setBackgroundVertical(backgroundVertical);
            }
            Drawable selectionOverlayHorizontal = a.getDrawable(9);
            if (selectionOverlayHorizontal != null) {
                setSelectionOverlayHorizontal(selectionOverlayHorizontal);
            }
            Drawable selectionOverlayVertical = a.getDrawable(8);
            if (selectionOverlayVertical != null) {
                setSelectionOverlayVertical(selectionOverlayVertical);
            }
            Drawable selectedPosMarkerHorizontal = a.getDrawable(10);
            if (selectedPosMarkerHorizontal != null) {
                setSelectedPosMarkerHorizontal(selectedPosMarkerHorizontal);
            }
            Drawable selectedPosMarkerVertical = a.getDrawable(11);
            if (selectedPosMarkerVertical != null) {
                setSelectedPosMarkerVertical(selectedPosMarkerVertical);
            }
            Drawable unselectedPosMarkerHorizontal = a.getDrawable(12);
            if (unselectedPosMarkerHorizontal != null) {
                setUnselectedPosMarkerHorizontal(unselectedPosMarkerHorizontal);
            }
            Drawable unselectedPosMarkerVertical = a.getDrawable(13);
            if (unselectedPosMarkerVertical != null) {
                setUnselectedPosMarkerVertical(unselectedPosMarkerVertical);
            }
            setPosMarkersAlphaWhenIdle(a.getInteger(14, (int) (getPosMarkersAlphaWhenIdle() * 100.0f)) / 100.0f);
            a.recycle();
        }
    }

    private float getPosMarkersAlphaWhenIdle() {
        return this.mPosMarkers.getPosMarkersAlphaWhenIdle();
    }

    private void setPosMarkersAlphaWhenIdle(float alpha) {
        this.mPosMarkers.setPosMarkersAlphaWhenIdle(alpha);
    }

    private void setSelectionOverlayVertical(Drawable selectionOverlayVertical) {
        this.mTitles.setSelectionOverlayVertical(selectionOverlayVertical);
    }

    public void setSelectionOverlayHorizontal(Drawable selectionOverlayHorizontal) {
        this.mTitles.setSelectionOverlayHorizontal(selectionOverlayHorizontal);
    }

    public void setBackgroundVertical(Drawable backgroundVertical) {
        this.mTitles.setBackgroundVertical(backgroundVertical);
    }

    public void setBackgroundHorizontal(Drawable backgroundHorizontal) {
        this.mTitles.setBackgroundHorizontal(backgroundHorizontal);
    }

    public void setUnselectedPosMarkerVertical(Drawable unselectedPosMarkerVertical) {
        this.mPosMarkers.setPosMarkerBitmapDrawable(unselectedPosMarkerVertical, false, false);
    }

    public void setUnselectedPosMarkerHorizontal(Drawable unselectedPosMarkerHorizontal) {
        this.mPosMarkers.setPosMarkerBitmapDrawable(unselectedPosMarkerHorizontal, false, true);
    }

    public void setSelectedPosMarkerVertical(Drawable selectedPosMarkerVertical) {
        this.mPosMarkers.setPosMarkerBitmapDrawable(selectedPosMarkerVertical, true, false);
    }

    public void setSelectedPosMarkerHorizontal(Drawable selectedPosMarkerHorizontal) {
        this.mPosMarkers.setPosMarkerBitmapDrawable(selectedPosMarkerHorizontal, true, true);
    }

    private void setPosMarkerMargin(int posMarkerMargin) {
        this.mPosMarkerMargin = posMarkerMargin;
    }

    private void setTitleBarMargin(int titleBarMargin) {
        this.mTitleBarMargin = titleBarMargin;
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
    }

    private void init(Context context) throws Resources.NotFoundException {
        LayoutInflater.from(context).inflate(R.layout.facets_navigation_area_portrait, (ViewGroup) this, true);
        this.mTitles = (TitlesGallery) findViewById(R.id.facets_titles);
        this.mPosMarkers = (PosMarkers) findViewById(R.id.facets_pos_marker_container);
        Resources r = getResources();
        setPosMarkerMargin(r.getDimensionPixelOffset(R.dimen.facets_pos_marker_margin_top_bottom));
        setTitleBarMargin(r.getDimensionPixelOffset(R.dimen.facets_title_bar_padding_bottom));
        setOrientation(0);
        Drawable backgroundHorizontal = r.getDrawable(R.drawable.semc_facet_bg_h);
        setBackgroundHorizontal(backgroundHorizontal);
        Drawable backgroundVertical = r.getDrawable(R.drawable.semc_facet_bg_v);
        setBackgroundVertical(backgroundVertical);
        Drawable selectionOverlayHorizontal = r.getDrawable(R.drawable.semc_facet_glow_h);
        setSelectionOverlayHorizontal(selectionOverlayHorizontal);
        Drawable selectionOverlayVertical = r.getDrawable(R.drawable.semc_facet_glow_v);
        setSelectionOverlayVertical(selectionOverlayVertical);
        Drawable selectedPosMarkerHorizontal = r.getDrawable(R.drawable.semc_facets_posmarker_selected_horizontal);
        setSelectedPosMarkerHorizontal(selectedPosMarkerHorizontal);
        Drawable selectedPosMarkerVertical = r.getDrawable(R.drawable.semc_facets_posmarker_selected_vertical);
        setSelectedPosMarkerVertical(selectedPosMarkerVertical);
        Drawable unselectedPosMarkerHorizontal = r.getDrawable(R.drawable.semc_facets_posmarker_unselected_horizontal);
        setUnselectedPosMarkerHorizontal(unselectedPosMarkerHorizontal);
        Drawable unselectedPosMarkerVertical = r.getDrawable(R.drawable.semc_facets_posmarker_unselected_vertical);
        setUnselectedPosMarkerVertical(unselectedPosMarkerVertical);
        float integer = r.getInteger(R.integer.facets_position_markers_alpha_at_idle) / 100.0f;
        setPosMarkersAlphaWhenIdle(integer);
        requestLayoutOfTitles();
        initTitles();
        this.mAdapterObserver = new DataSetObserver() { // from class: com.sonyericsson.ui.components.facets.NavigationArea.1
            @Override // android.database.DataSetObserver
            public void onChanged() {
                updatePosMarkers();
                NavigationArea.this.mTitles.updateCircularityAndGradient(NavigationArea.this.mTitles.getAdapter());
                super.onChanged();
            }

            private void updatePosMarkers() {
                int nbrMarkers = 0;
                CircularAdapter adapter = NavigationArea.this.mTitles.getAdapter();
                if (adapter != null) {
                    nbrMarkers = adapter.getNonCircularCount();
                }
                NavigationArea.this.mPosMarkers.onNbrOfItemHasChaged(nbrMarkers);
            }

            @Override // android.database.DataSetObserver
            public void onInvalidated() {
                updatePosMarkers();
                super.onInvalidated();
            }
        };
    }

    private void initTitles() {
        this.mTitles.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() { // from class: com.sonyericsson.ui.components.facets.NavigationArea.2
            @Override // com.sonyericsson.ui.components.facets.gallery.AdapterView.OnItemSelectedListener
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                NavigationArea.this.updateContentAreaSelection(position);
                NavigationArea.this.notifyItemSelectedChanged(view, id, NavigationArea.this.mTitles.getAdapter().getNonCircularPosition(position));
                NavigationArea.this.mPosition = position;
            }

            @Override // com.sonyericsson.ui.components.facets.gallery.AdapterView.OnItemSelectedListener
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        this.mTitles.setOnTouchListener(new View.OnTouchListener() { // from class: com.sonyericsson.ui.components.facets.NavigationArea.3
            /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View v, MotionEvent event) {
                NavigationArea.this.mPosMarkers.onTitlesTouch(event);
                switch (event.getAction()) {
                    case 0:
                        NavigationArea.this.mTitlesIsBeeingTouched = true;
                        return false;
                    case 1:
                        NavigationArea.this.mTitlesIsBeeingTouched = false;
                        NavigationArea.this.mTitles.post(new Runnable() { // from class: com.sonyericsson.ui.components.facets.NavigationArea.3.1
                            @Override // java.lang.Runnable
                            public void run() {
                                if (!NavigationArea.this.mTitles.isFlining()) {
                                    NavigationArea.this.updateContentAreaSelection(NavigationArea.this.mPosition);
                                }
                            }
                        });
                        return false;
                    case 2:
                    default:
                        return false;
                    case 3:
                        NavigationArea.this.mTitlesIsBeeingTouched = false;
                        return false;
                }
            }
        });
        this.mTitles.setOnFlingListener(new TitlesGallery.OnFlingListener() { // from class: com.sonyericsson.ui.components.facets.NavigationArea.4
            @Override // com.sonyericsson.ui.components.facets.TitlesGallery.OnFlingListener
            public void onFlingStarted() {
            }

            @Override // com.sonyericsson.ui.components.facets.TitlesGallery.OnFlingListener
            public void onFlingEnded() {
                if (NavigationArea.this.mContentArea != null) {
                    NavigationArea.this.updateContentAreaSelection(NavigationArea.this.mPosition);
                }
            }
        });
        this.mTitles.setOnDispatchDrawListner(new TitlesGallery.OnDispatchDrawListner() { // from class: com.sonyericsson.ui.components.facets.NavigationArea.5
            @Override // com.sonyericsson.ui.components.facets.TitlesGallery.OnDispatchDrawListner
            public void onDispatchDraw(Canvas canvas) {
                int selectedItemPosition = NavigationArea.this.mTitles.getSelectedItemPosition();
                float selectedTitleRelativeOffset = NavigationArea.this.mTitles.getSelectedTitleRelativeOffset();
                NavigationArea.this.mPosMarkers.onTitlesDraw(selectedItemPosition, selectedTitleRelativeOffset);
            }
        });
    }

    public void setContentArea(ContentArea contentArea) {
        this.mContentArea = contentArea;
        this.mContentArea.setOnSelectedPosChangedListener(new ContentArea.OnSelectedPosChangedListener() { // from class: com.sonyericsson.ui.components.facets.NavigationArea.6
            @Override // com.sonyericsson.ui.components.facets.ContentArea.OnSelectedPosChangedListener
            public void onPositionChanged(int position) {
                if (!NavigationArea.this.mTitles.getTitlesAreBeingTouched()) {
                    boolean update = true;
                    CircularAdapter adapter = NavigationArea.this.mTitles.getAdapter();
                    if (adapter != null && NavigationArea.this.mPosition != -1) {
                        int nonCircularPosition = adapter.getNonCircularPosition(NavigationArea.this.mPosition);
                        update = (nonCircularPosition == -1 || nonCircularPosition == position) ? false : true;
                    }
                    if (update) {
                        NavigationArea.this.mTitles.setCircularSelection(position, true);
                        NavigationArea.this.mPosition = NavigationArea.this.mTitles.getSelectedItemPosition();
                    }
                }
            }

            @Override // com.sonyericsson.ui.components.facets.ContentArea.OnSelectedPosChangedListener
            public void onPositionChangedAbs(int position) {
                NavigationArea.this.mTitles.setSelection(position, true);
                NavigationArea.this.mPosition = NavigationArea.this.mTitles.getSelectedItemPosition();
            }
        });
        this.mContentArea.setOnTranslateListner(new ContentArea.OnTranslateListner() { // from class: com.sonyericsson.ui.components.facets.NavigationArea.7
            @Override // com.sonyericsson.ui.components.facets.ContentArea.OnTranslateListner
            public void onTranslate(float exactPosition) {
                if (!NavigationArea.this.mTitles.getTitlesAreBeingTouched()) {
                    int position = NavigationArea.this.mTitles.getAdapter().getNonCircularPosition(NavigationArea.this.mPosition);
                    float offset = position - exactPosition;
                    NavigationArea.this.mPosMarkers.onContentAreaTranslate(position, offset);
                }
            }
        });
        this.mContentArea.setOnTouchListener(new ContentArea.OnTouchListener() { // from class: com.sonyericsson.ui.components.facets.NavigationArea.8
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View v, MotionEvent event) {
                NavigationArea.this.mPosMarkers.onContentAreaTouch(event);
                return false;
            }
        });
    }

    public void setAdapter(FacetsAdapter adapter, CircularController controller) {
        if (adapter != null) {
            CircularAdapter oldAdapter = this.mTitles.getAdapter();
            if (oldAdapter != null) {
                oldAdapter.getInnerAdapter().unregisterDataSetObserver(this.mAdapterObserver);
            }
            CircularAdapter newAdapter = new CircularAdapter(adapter, CircularAdapter.ViewItemTypes.NAVIGATION_ITEMS, controller) { // from class: com.sonyericsson.ui.components.facets.NavigationArea.9
                @Override // com.sonyericsson.ui.components.facets.CircularAdapter, android.widget.Adapter
                public View getView(int position, View convertView, ViewGroup parent) {
                    View view = super.getView(position, convertView, parent);
                    return view;
                }
            };
            this.mTitles.setAdapter((SpinnerAdapter) newAdapter);
            adapter.registerDataSetObserver(this.mAdapterObserver);
            this.mPosMarkers.onNbrOfItemHasChaged(adapter.getCount());
        }
    }

    public FacetsAdapter getAdapter() {
        CircularAdapter adapter = this.mTitles.getAdapter();
        if (adapter == null) {
            return null;
        }
        FacetsAdapter facetsAdapter = adapter.getInnerAdapter();
        return facetsAdapter;
    }

    public boolean isCircular() {
        return this.mTitles.isCircular();
    }

    public void setCircular(boolean circular) {
        if (circular != isCircular()) {
            this.mTitles.setCircular(circular);
            if (circular) {
                this.mPosMarkers.setEnabled(false);
            } else {
                this.mPosMarkers.setEnabled(this.mShowPosMarkers);
            }
        }
    }

    public void setSelection(int position) {
        this.mSetSelectionCalled = true;
        this.mTitles.setSelection(position);
        this.mPosMarkers.onSetSelection(position);
        this.mPosition = this.mTitles.getSelectedItemPosition();
    }

    public int getSelection() {
        int nonCircularPosition = this.mTitles.getAdapter().getNonCircularPosition(this.mPosition);
        return nonCircularPosition;
    }

    public void setOnItemSelectedListener(FacetsView.OnItemSelectedListener listener) {
        this.mListner = listener;
    }

    public int getSpacing() {
        return this.mTitles.getSpacing();
    }

    public void setSpacing(int spacing) {
        this.mTitles.setSpacing(spacing);
    }

    public void setPosMarkersEnabled(boolean showPosmarkers) {
        if (!this.mTitles.isCircular()) {
            this.mPosMarkers.setEnabled(showPosmarkers);
        }
        this.mShowPosMarkers = showPosmarkers;
    }

    public boolean isPosMarkersEnabled() {
        return this.mPosMarkers.isEnabled();
    }

    public void setTransformationEnabled(boolean transformationEnabled) {
        this.mTitles.setTransformationEnabled(transformationEnabled);
    }

    public boolean isTransformationEnabled() {
        return this.mTitles.isTransformationEnabled();
    }

    public boolean isPosUpdatesDuringTouchEnabeld() {
        return this.mTitles.isPosUpdatesDuringTouchEnabeld();
    }

    public void setPosUpdatesDuringTouchEnabeld(boolean enabled) {
        this.mTitles.setPosUpdatesDuringTouchEnabeld(enabled);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyItemSelectedChanged(View view, long id, int realPos) {
        if (this.mListner != null) {
            this.mListner.onItemSelected(view, realPos, id);
        }
    }

    public void setPosUpdatesDuringFlingEnabeld(boolean enabled) {
        if (this.mCallbackDuringFlingEnabled != enabled) {
            this.mTitles.setCallbackDuringFling(enabled);
            this.mCallbackDuringFlingEnabled = enabled;
        }
    }

    public boolean isPosUpdatesDuringFlingEnabeld() {
        return this.mCallbackDuringFlingEnabled;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateContentAreaSelection(int position) {
        int nonCircularPos = this.mTitles.getAdapter().getNonCircularPosition(position);
        if (this.mContentArea != null && ((!this.mTitlesIsBeeingTouched || this.mTitles.isPosUpdatesDuringTouchEnabeld()) && position != -1 && this.mLastContentPos != position)) {
            int change = this.mLastContentPos != -1 ? position - this.mLastContentPos : 0;
            this.mLastContentPos = position;
            ContentArea.Direction dir = ContentArea.Direction.NO_DIRECTION;
            if (change < 0) {
                dir = ContentArea.Direction.SCROLLED_LEFT;
            } else if (change > 0) {
                dir = ContentArea.Direction.SCROLLED_RIGHT;
            }
            if (!this.mSetSelectionCalled || !this.mSetSelectionSkipCallbackMode) {
                this.mContentArea.setPosition(nonCircularPos, dir);
            }
            this.mSetSelectionCalled = false;
        }
        if (this.mLastContentPos == -1) {
            this.mLastContentPos = position;
        }
    }

    private void requestLayoutOfTitles() {
        if (this.mTitles != null) {
            if (this.mTitles.getOrientation() == 0) {
                if (this.mItemHeight != -1) {
                    ViewGroup.LayoutParams layoutParams = this.mTitles.getLayoutParams();
                    layoutParams.height = this.mItemHeight;
                    this.mTitles.setLayoutParams(layoutParams);
                    this.mTitles.requestLayout();
                    return;
                }
                return;
            }
            if (this.mItemWidth != -1) {
                ViewGroup.LayoutParams layoutParams2 = this.mTitles.getLayoutParams();
                layoutParams2.width = this.mItemWidth;
                this.mTitles.setLayoutParams(layoutParams2);
                this.mTitles.requestLayout();
            }
        }
    }

    public void setItemHeight(int itemHeight) {
        this.mItemHeight = itemHeight;
        requestLayoutOfTitles();
    }

    public int getItemHeight() {
        return this.mItemHeight;
    }

    public void setItemWidth(int itemWidth) {
        this.mItemWidth = itemWidth;
        requestLayoutOfTitles();
    }

    public int getItemWidth() {
        return this.mItemWidth;
    }

    @Override // android.view.View
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int titlesMeasureSpec;
        int titlesMeasureSpec2;
        if (this.mHorizontalMode) {
            int height = View.MeasureSpec.getSize(heightMeasureSpec);
            if (this.mItemHeight != -1) {
                titlesMeasureSpec2 = this.mItemHeight | 1073741824;
            } else {
                titlesMeasureSpec2 = height | 0;
            }
            this.mTitles.measure(widthMeasureSpec, titlesMeasureSpec2);
            int titleHeight = this.mTitleBarMargin + this.mTitles.getMeasuredHeight();
            int posMarkersHeight = 0;
            if (this.mPosMarkers.isEnabled()) {
                int posMarkersHeight2 = height - titleHeight;
                this.mPosMarkers.measure(widthMeasureSpec, posMarkersHeight2 | 0);
                posMarkersHeight = this.mPosMarkerMargin + this.mPosMarkers.getMeasuredHeight() + this.mPosMarkerMargin;
            }
            setMeasuredDimension(View.MeasureSpec.getSize(widthMeasureSpec), titleHeight + posMarkersHeight);
            return;
        }
        int width = View.MeasureSpec.getSize(widthMeasureSpec);
        if (this.mItemHeight != -1) {
            titlesMeasureSpec = this.mItemWidth | 1073741824;
        } else {
            titlesMeasureSpec = width | 0;
        }
        this.mTitles.measure(titlesMeasureSpec, heightMeasureSpec);
        int titleWidth = this.mTitleBarMargin + this.mTitles.getMeasuredWidth();
        int posMarkersWidth = 0;
        if (this.mPosMarkers.isEnabled()) {
            int posMarkersWidth2 = width - titleWidth;
            this.mPosMarkers.measure(posMarkersWidth2 | 0, heightMeasureSpec);
            posMarkersWidth = this.mPosMarkerMargin + this.mPosMarkers.getMeasuredWidth() + this.mPosMarkerMargin;
        }
        setMeasuredDimension(titleWidth + posMarkersWidth, View.MeasureSpec.getSize(heightMeasureSpec));
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        if (this.mHorizontalMode) {
            int titleBarMeasuredHeight = this.mTitles.getMeasuredHeight();
            int width = getWidth();
            int titleBarTop = 0;
            if (this.mPosMarkers.isEnabled()) {
                int posMarkersMeasuredHeight = this.mPosMarkers.getMeasuredHeight();
                this.mPosMarkers.layout(0, this.mPosMarkerMargin, width, this.mPosMarkerMargin + posMarkersMeasuredHeight);
                titleBarTop = this.mPosMarkerMargin + posMarkersMeasuredHeight + this.mPosMarkerMargin;
            }
            this.mTitles.layout(0, titleBarTop, width, titleBarTop + titleBarMeasuredHeight);
            return;
        }
        int titleBarMeasuredWidth = this.mTitles.getMeasuredWidth();
        int height = getHeight();
        int width2 = getWidth();
        int titleBarLeft = (width2 - this.mTitleBarMargin) - titleBarMeasuredWidth;
        this.mTitles.layout(titleBarLeft, 0, width2 - this.mTitleBarMargin, height);
        if (this.mPosMarkers.isEnabled()) {
            int posMarkersMeasuredWidth = this.mPosMarkers.getMeasuredWidth();
            int posMarkerLeft = ((titleBarLeft - this.mPosMarkerMargin) - posMarkersMeasuredWidth) - this.mPosMarkerMargin;
            this.mPosMarkers.layout(posMarkerLeft, 0, posMarkerLeft + posMarkersMeasuredWidth, height);
        }
    }

    @Override // android.view.View, android.view.KeyEvent.Callback
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        boolean keyPressHandled = this.mTitles.onKeyDown(keyCode, event);
        if (keyPressHandled) {
            this.mPosMarkers.onKeyDownWasHandled();
            return keyPressHandled;
        }
        return super.onKeyDown(keyCode, event);
    }

    public void setEnlargeSelectionFactor(float factor) {
        this.mTitles.setEnlargeSelectionFactor(factor);
    }

    public float getEnlargeSelectionFactor() {
        return this.mTitles.getEnlargeSelectionFactor();
    }

    @Override // android.view.ViewGroup, android.view.View
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (this.mTitles.getOrientation() == 0) {
            ev.setLocation(ev.getX(), this.mTitles.getTop() + (this.mTitles.getHeight() / 2));
        } else {
            ev.setLocation(this.mTitles.getLeft() + (this.mTitles.getWidth() / 2), ev.getY());
        }
        return super.dispatchTouchEvent(ev);
    }

    TitlesGallery getTitles() {
        return this.mTitles;
    }
}
