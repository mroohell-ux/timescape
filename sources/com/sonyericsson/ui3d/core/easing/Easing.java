package com.sonyericsson.ui3d.core.easing;

/* loaded from: classes.dex */
public interface Easing {
    public static final int EASEIN = 0;
    public static final int EASEINOUT = 2;
    public static final int EASEOUT = 1;

    double easeIn(double d, double d2, double d3, double d4);

    double easeInOut(double d, double d2, double d3, double d4);

    double easeOut(double d, double d2, double d3, double d4);
}
