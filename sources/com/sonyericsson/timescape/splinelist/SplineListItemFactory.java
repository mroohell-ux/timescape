package com.sonyericsson.timescape.splinelist;

import android.content.Context;
import android.graphics.Bitmap;
import com.sonyericsson.ui3d.core.node.Node;

/* loaded from: classes.dex */
public interface SplineListItemFactory {
    SplineListItemNode createTile(Context context, Node node, float f, Bitmap bitmap, Bitmap bitmap2);

    void reinitializeTile(Context context, SplineListItemNode splineListItemNode, Bitmap bitmap, Bitmap bitmap2);
}
