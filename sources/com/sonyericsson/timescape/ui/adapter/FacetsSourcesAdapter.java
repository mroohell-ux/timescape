package com.sonyericsson.timescape.ui.adapter;

import android.content.Context;
import android.database.DataSetObserver;
import android.graphics.Bitmap;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import com.sonyericsson.timescape.ui.R;
import com.sonyericsson.timescape.ui.adapter.utilities.IconHandler;
import com.sonyericsson.timescape.ui.adapter.utilities.SourceCache;
import com.sonyericsson.ui.components.facets.FacetsAdapter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class FacetsSourcesAdapter implements FacetsAdapter {
    private Context mContext;
    private LayoutInflater mInflater;
    private List<SourceCache.Source> mSourceList = new ArrayList();

    public FacetsSourcesAdapter(Context context) {
        this.mContext = context;
        List<SourceCache.Source> list = SourceCache.getInstance().getSources();
        for (int i = 0; i < list.size(); i++) {
            SourceCache.Source source = list.get(i);
            if (source.enabled) {
                this.mSourceList.add(source);
            }
        }
        this.mInflater = LayoutInflater.from(this.mContext);
    }

    @Override // android.widget.Adapter
    public int getCount() {
        return this.mSourceList.size() + 1;
    }

    @Override // com.sonyericsson.ui.components.facets.FacetsAdapter
    public View getNavigationView(int position, View convertView, ViewGroup parent) throws IOException {
        if (convertView == null) {
            convertView = this.mInflater.inflate(R.layout.facets_titlebar_item_using_icons, (ViewGroup) null);
        }
        ImageView iv = (ImageView) convertView.findViewById(R.id.facets_icon);
        if (position == 0) {
            if (iv != null) {
                iv.setImageResource(R.drawable.main_center);
            }
        } else if (iv != null) {
            int sourcePosition = position - 1;
            SourceCache.Source source = null;
            if (sourcePosition >= 0 && sourcePosition < this.mSourceList.size()) {
                source = this.mSourceList.get(sourcePosition);
            }
            String serviceIconUriString = null;
            if (source != null) {
                serviceIconUriString = source.iconUri;
            }
            Bitmap serviceIconBitmap = null;
            if (serviceIconUriString != null) {
                serviceIconBitmap = IconHandler.getIcon(this.mContext, Uri.parse(serviceIconUriString));
            }
            if (serviceIconBitmap == null) {
                serviceIconBitmap = IconHandler.getDefaultIcon(this.mContext);
            }
            if (serviceIconBitmap != null) {
                iv.setImageBitmap(serviceIconBitmap);
            }
        }
        return convertView;
    }

    @Override // android.widget.Adapter
    public void registerDataSetObserver(DataSetObserver observer) {
    }

    @Override // android.widget.Adapter
    public void unregisterDataSetObserver(DataSetObserver observer) {
    }

    @Override // android.widget.Adapter
    public Object getItem(int position) {
        int sourcePosition = position - 1;
        if (sourcePosition < 0 || sourcePosition >= this.mSourceList.size()) {
            return null;
        }
        return this.mSourceList.get(sourcePosition);
    }

    @Override // android.widget.Adapter
    public long getItemId(int position) {
        int sourcePosition = position - 1;
        if (sourcePosition < 0 || sourcePosition >= this.mSourceList.size()) {
            return 0L;
        }
        return this.mSourceList.get(sourcePosition).id;
    }

    @Override // android.widget.Adapter
    public boolean hasStableIds() {
        return true;
    }

    @Override // android.widget.Adapter
    public View getView(int position, View convertView, ViewGroup parent) {
        return null;
    }

    @Override // android.widget.Adapter
    public int getItemViewType(int position) {
        return -1;
    }

    @Override // android.widget.Adapter
    public int getViewTypeCount() {
        return 1;
    }

    @Override // android.widget.Adapter
    public boolean isEmpty() {
        return this.mSourceList.isEmpty();
    }
}
