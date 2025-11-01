package com.sonyericsson.timescape.splinelist;

import com.sonyericsson.ui3d.extended.curves.CurveManager;
import com.sonyericsson.ui3d.extended.math.TrapezFunction;

/* loaded from: classes.dex */
public interface SplineListItemBehaviour {
    void behave(long j);

    float getAlpha(int i);

    CurveManager getCurveManager();

    float getCurvePosition();

    float getExpansionTValue();

    long getId();

    int getIndex();

    float getPreviewExpandTextureCoordinateIntervalBegin();

    float getPreviewExpandTextureCoordinateIntervalEnd();

    float getReducedExpansionHeightFactor();

    long getSelectedTime();

    long getThreadSafeContentDataVersion();

    float getTimeOffset();

    String getTimeStamp();

    boolean hasInfiniteViewAction();

    long increaseThreadSafeContentDataVersion();

    boolean isHighlighted();

    boolean isSelected();

    void resetPreviewStates(boolean z);

    void setAlphaFunction(TrapezFunction trapezFunction);

    void setCurveManager(CurveManager curveManager);

    void setExpansionParameters(float f, float f2, float f3);

    void setHasInfiniteViewAction(boolean z);

    void setHighlighted(boolean z);

    void setId(long j);

    void setIndex(int i);

    void setScrollTime(float f);

    void setSelected(boolean z);

    void setTimeOffset(float f);

    void setTimeStamp(String str);

    void updateTransform(boolean z);
}
