package com.sonyericsson.timescape.splinelist;

import android.content.Context;
import android.database.Cursor;
import android.widget.CursorAdapter;
import com.sonyericsson.timescape.ui.adapter.utilities.SourceChangedListener;
import com.sonyericsson.ui3d.core.node.Node;

/* loaded from: classes.dex */
public abstract class SplineListCursorAdapter extends CursorAdapter {
    public static final int MAIN_SPLINE_POSITION = 0;
    public static final String MAIN_SPLINE_SERVICE_ID = "";
    public static final int NO_COUNT = -1;
    public static final long TIME_IF_NOT_INITIALIZED = -1;

    public abstract void addSourceListener(SourceChangedListener sourceChangedListener);

    public abstract void destroy();

    public abstract Runnable getActivityViewAction(int i);

    public abstract String getCurrentSourceId();

    public abstract long getFirstTileCreatedTime();

    public abstract int getIndexForEvent(long j, Cursor cursor);

    public abstract Runnable getInfiniteViewAction(int i);

    public abstract long getLastTileCreatedTime();

    public abstract Node getNode(int i, Node node);

    public abstract int getTileCount();

    public abstract boolean hasBackgroundWorkForNode(Node node);

    public abstract void updateCursor(String str, int i);

    public SplineListCursorAdapter(Context context, Cursor c) {
        super(context, c);
    }

    public SplineListCursorAdapter(Context context, Cursor c, boolean autoRequery) {
        super(context, c, autoRequery);
    }
}
