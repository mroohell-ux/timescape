package com.sonyericsson.ui.components.facets;

import android.content.Context;
import android.content.res.TypedArray;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Adapter;
import com.sonyericsson.timescape.ui.R;
import com.sonyericsson.ui.components.facets.CircularAdapter;
import com.sonyericsson.ui.components.facets.ContentArea;
import com.sonyericsson.ui.components.facets.frameview.FrameView;

/* loaded from: classes.dex */
class FacetsGallery extends FrameView implements ContentArea {
    private boolean mCircular;
    private float mFirstCoord;
    private ContentArea.OnTouchListener mOnTouchListener;
    private int mScrollingThreshold;

    public FacetsGallery(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.mCircular = false;
        this.mFirstCoord = Float.NaN;
        this.mScrollingThreshold = 0;
        init(context, attrs);
    }

    @Override // com.sonyericsson.ui.components.facets.frameview.FrameView
    public CircularAdapter getAdapter() {
        Adapter adapter = super.getAdapter();
        return (CircularAdapter) adapter;
    }

    private int getOffset(CircularAdapter adapter) {
        if (!this.mCircular || adapter == null || !adapter.isCircularPossible()) {
            return 0;
        }
        int nonCircularCount = adapter.getNonCircularCount();
        int steps = Integer.MAX_VALUE / nonCircularCount;
        int offset = (steps / 2) * nonCircularCount;
        return offset;
    }

    private void init(Context context, AttributeSet attrs) {
        TypedArray atributesArray = null;
        if (attrs != null) {
            atributesArray = context.obtainStyledAttributes(attrs, R.styleable.FacetsView);
        }
        if (atributesArray != null) {
            try {
                boolean circular = atributesArray.getBoolean(11, false);
                setCircular(circular);
                int scrollingThreshold = getResources().getInteger(R.integer.facets_content_area_scrolling_threshold);
                setScrollingThreshold(atributesArray.getInt(15, scrollingThreshold));
            } finally {
                atributesArray.recycle();
            }
        }
    }

    public void setAdapter(FacetsAdapter adapter, CircularController controller) {
        CircularAdapter circularAdapter = new CircularAdapter(adapter, CircularAdapter.ViewItemTypes.CONTENT_ITEMS, controller) { // from class: com.sonyericsson.ui.components.facets.FacetsGallery.1
            @Override // com.sonyericsson.ui.components.facets.CircularAdapter, android.widget.Adapter
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                return view;
            }
        };
        boolean lockContentArea = adapter.getCount() <= 1;
        setLocked(lockContentArea);
        circularAdapter.setCircular(this.mCircular);
        int startPos = getOffset(circularAdapter);
        super.setAdapter(circularAdapter, startPos);
    }

    @Override // com.sonyericsson.ui.components.facets.ContentArea
    public void setCircular(boolean circular) {
        if (this.mCircular != circular) {
            this.mCircular = circular;
            CircularAdapter adapter = getAdapter();
            if (adapter != null) {
                adapter.setCircular(circular);
            }
        }
    }

    @Override // com.sonyericsson.ui.components.facets.ContentArea
    public void setOnSelectedPosChangedListener(final ContentArea.OnSelectedPosChangedListener onSelectedPosChangedListener) {
        addOnPositionChangedListener(new FrameView.OnPositionChangedListener() { // from class: com.sonyericsson.ui.components.facets.FacetsGallery.2
            @Override // com.sonyericsson.ui.components.facets.frameview.FrameView.OnPositionChangedListener
            public void onPositionChanged(int position) {
                onSelectedPosChangedListener.onPositionChanged(position);
            }
        });
    }

    @Override // com.sonyericsson.ui.components.facets.ContentArea
    public void setOnTranslateListner(final ContentArea.OnTranslateListner onTranslateListner) {
        setOnTranslateListner(new FrameView.OnTranslateListner() { // from class: com.sonyericsson.ui.components.facets.FacetsGallery.3
            @Override // com.sonyericsson.ui.components.facets.frameview.FrameView.OnTranslateListner
            public void onTranslate() {
                onTranslateListner.onTranslate(FacetsGallery.this.getExactPosition());
            }
        });
    }

    @Override // com.sonyericsson.ui.components.facets.ContentArea
    public void setPosition(int position, ContentArea.Direction direction) {
        CircularAdapter adapter = getAdapter();
        int offset = getOffset(adapter);
        super.setPosition(position + offset, true);
    }

    @Override // com.sonyericsson.ui.components.facets.ContentArea
    public void setOnTouchListener(ContentArea.OnTouchListener onTouchListener) {
        this.mOnTouchListener = onTouchListener;
        super.setOnTouchListener((View.OnTouchListener) onTouchListener);
    }

    @Override // com.sonyericsson.ui.components.facets.frameview.FrameView, android.view.ViewGroup
    public boolean onInterceptTouchEvent(MotionEvent event) {
        float touchCoord = !getVertical() ? event.getY() : event.getX();
        switch (event.getAction()) {
            case 0:
                this.mFirstCoord = touchCoord;
                break;
            case 1:
            case 3:
                this.mFirstCoord = Float.NaN;
                setLocked(false);
                break;
            case 2:
                int scrollingThreshold = getScrollingThreshold();
                if (scrollingThreshold > 0 && !Float.isNaN(this.mFirstCoord) && Math.abs(this.mFirstCoord - touchCoord) > scrollingThreshold && !getLocked()) {
                    setLocked(true);
                    break;
                }
                break;
        }
        this.mOnTouchListener.onTouch(this, event);
        return super.onInterceptTouchEvent(event);
    }

    public void setScrollingThreshold(int distance) {
        this.mScrollingThreshold = distance;
    }

    public int getScrollingThreshold() {
        return this.mScrollingThreshold;
    }
}
