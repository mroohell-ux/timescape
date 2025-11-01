package com.sonyericsson.timescape.splinelist;

import android.content.Context;
import android.database.Cursor;
import android.widget.CursorAdapter;
import com.sonyericsson.ui3d.core.node.Node;

/* loaded from: classes.dex */
public abstract class SplineAdapterCursor extends CursorAdapter {
    public abstract Node getNode(int i, Node node, float f, float f2);

    public SplineAdapterCursor(Context context, Cursor c) {
        super(context, c);
    }

    public SplineAdapterCursor(Context context, Cursor c, boolean autoRequery) {
        super(context, c, autoRequery);
    }
}
