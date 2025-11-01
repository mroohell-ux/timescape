package com.sonyericsson.ui.components.facets;

/* loaded from: classes.dex */
public class CircularController {
    private boolean circularPossible = true;

    boolean isCircularPossible() {
        return this.circularPossible;
    }

    void setCircularPossible(boolean possible) {
        this.circularPossible = possible;
    }

    public int getMinNbrItemsForCircularity() {
        return 0;
    }

    public int getExtraPadding(int nbrOfItems) {
        return 0;
    }
}
