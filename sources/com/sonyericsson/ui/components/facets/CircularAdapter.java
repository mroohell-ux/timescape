package com.sonyericsson.ui.components.facets;

import android.database.DataSetObserver;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SpinnerAdapter;

/* loaded from: classes.dex */
class CircularAdapter implements SpinnerAdapter {
    protected FacetsAdapter mAdapter;
    protected boolean mCircular = false;
    private CircularController mController;
    private ViewItemTypes mItemTypes;

    public enum ViewItemTypes {
        CONTENT_ITEMS,
        NAVIGATION_ITEMS
    }

    CircularAdapter(FacetsAdapter adapter, ViewItemTypes itemTypes, CircularController controller) {
        this.mController = null;
        this.mAdapter = adapter;
        this.mItemTypes = itemTypes;
        this.mController = controller;
    }

    public boolean getCircular() {
        return this.mCircular;
    }

    @Override // android.widget.Adapter
    public int getCount() {
        if (this.mCircular && (this.mController == null || this.mController.isCircularPossible())) {
            return Integer.MAX_VALUE;
        }
        int count = getNonCircularCount();
        return count;
    }

    @Override // android.widget.SpinnerAdapter
    public View getDropDownView(int position, View convertView, ViewGroup parent) {
        return null;
    }

    public FacetsAdapter getInnerAdapter() {
        return this.mAdapter;
    }

    @Override // android.widget.Adapter
    public Object getItem(int position) {
        if (this.mAdapter == null) {
            return null;
        }
        if (this.mCircular) {
            position = getNonCircularPosition(position);
        }
        Object item = this.mAdapter.getItem(position);
        return item;
    }

    @Override // android.widget.Adapter
    public long getItemId(int position) {
        if (this.mAdapter == null) {
            return -1L;
        }
        if (this.mCircular) {
            position = getNonCircularPosition(position);
        }
        long itemId = this.mAdapter.getItemId(position);
        return itemId;
    }

    @Override // android.widget.Adapter
    public int getItemViewType(int position) {
        if (this.mAdapter == null) {
            return 0;
        }
        if (this.mCircular) {
            position = getNonCircularPosition(position);
        }
        int itemViewType = this.mAdapter.getItemViewType(position);
        return itemViewType;
    }

    public int getNonCircularCount() {
        if (this.mAdapter != null) {
            return this.mAdapter.getCount();
        }
        return 0;
    }

    public int getNonCircularPosition(int position) {
        int count = this.mAdapter.getCount();
        if (!this.mCircular || count <= 0) {
            return position;
        }
        int realPos = position % count;
        return realPos;
    }

    @Override // android.widget.Adapter
    public View getView(int position, View convertView, ViewGroup parent) {
        if (this.mAdapter == null) {
            return null;
        }
        if (this.mCircular) {
            position = getNonCircularPosition(position);
        }
        switch (this.mItemTypes) {
            case CONTENT_ITEMS:
                View view = this.mAdapter.getView(position, convertView, parent);
                break;
            case NAVIGATION_ITEMS:
                View view2 = this.mAdapter.getNavigationView(position, convertView, parent);
                break;
        }
        return null;
    }

    @Override // android.widget.Adapter
    public int getViewTypeCount() {
        if (this.mAdapter == null) {
            return 0;
        }
        int viewTypeCount = this.mAdapter.getViewTypeCount();
        return viewTypeCount;
    }

    @Override // android.widget.Adapter
    public boolean hasStableIds() {
        if (this.mAdapter == null) {
            return false;
        }
        boolean hasStableIds = this.mAdapter.hasStableIds();
        return hasStableIds;
    }

    @Override // android.widget.Adapter
    public boolean isEmpty() {
        if (this.mAdapter == null) {
            return true;
        }
        boolean empty = this.mAdapter.isEmpty();
        return empty;
    }

    @Override // android.widget.Adapter
    public void registerDataSetObserver(DataSetObserver observer) {
        if (this.mAdapter != null) {
            this.mAdapter.registerDataSetObserver(observer);
        }
    }

    public void setCircular(boolean circular) {
        this.mCircular = circular;
    }

    @Override // android.widget.Adapter
    public void unregisterDataSetObserver(DataSetObserver observer) {
        if (this.mAdapter != null) {
            this.mAdapter.unregisterDataSetObserver(observer);
        }
    }

    public void setCircularPossible(boolean b) {
        if (this.mController != null) {
            this.mController.setCircularPossible(b);
        }
    }

    public boolean isCircularPossible() {
        if (this.mController == null) {
            return true;
        }
        boolean result = this.mController.isCircularPossible();
        return result;
    }

    public int getExtraPadding(int nbrOfItems) {
        if (this.mController == null) {
            return 0;
        }
        int extraPadding = this.mController.getExtraPadding(nbrOfItems);
        return extraPadding;
    }

    public int getMinNbrItemsForCircularity() {
        if (this.mController == null) {
            return 0;
        }
        int minNbrItemsForCircularity = this.mController.getMinNbrItemsForCircularity();
        return minNbrItemsForCircularity;
    }
}
