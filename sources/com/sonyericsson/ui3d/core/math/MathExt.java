package com.sonyericsson.ui3d.core.math;

import android.graphics.Rect;

/* loaded from: classes.dex */
public class MathExt {
    private static final float CONVERSION_FACTOR = 20.371832f;
    private static final double DOUBLE_PI_INV = 0.15915494309189535d;
    private static final int TABLE_SIZE = 128;
    private static final int TABLE_SIZE_MASK = 127;
    private static float[] mCosLookupTable;
    private static float[] mSineLookupTable;

    static {
        initialize();
    }

    private static void initialize() {
        mSineLookupTable = new float[TABLE_SIZE];
        for (int i = 0; i < TABLE_SIZE; i++) {
            mSineLookupTable[i] = (float) Math.sin(i / CONVERSION_FACTOR);
        }
        mCosLookupTable = new float[TABLE_SIZE];
        for (int i2 = 0; i2 < TABLE_SIZE; i2++) {
            mCosLookupTable[i2] = (float) Math.cos(i2 / CONVERSION_FACTOR);
        }
    }

    public static float sine(double radians) {
        int res = (int) (DOUBLE_PI_INV * radians * 127.0d);
        return mSineLookupTable[res & TABLE_SIZE_MASK];
    }

    public static float sineSmooth(double radians) {
        int res = (int) (radians * DOUBLE_PI_INV * 127.0d);
        float y1 = mSineLookupTable[res & TABLE_SIZE_MASK];
        float y2 = mSineLookupTable[(res + 1) & TABLE_SIZE_MASK];
        return (float) (y1 + ((y2 - y1) * (((DOUBLE_PI_INV * radians) * 127.0d) - res)));
    }

    public static float cosine(double radians) {
        int res = (int) (DOUBLE_PI_INV * radians * 127.0d);
        return mCosLookupTable[res & TABLE_SIZE_MASK];
    }

    public static float cosineSmooth(double radians) {
        int res = (int) (radians * DOUBLE_PI_INV * 127.0d);
        float y1 = mCosLookupTable[res & TABLE_SIZE_MASK];
        float y2 = mCosLookupTable[(res + 1) & TABLE_SIZE_MASK];
        return (float) (y1 + ((y2 - y1) * (((DOUBLE_PI_INV * radians) * 127.0d) - res)));
    }

    public static Rect scaleHeightAndKeepAspectRatio(Rect source, Rect dest) {
        int originalWidth = source.width();
        int originalHeight = source.height();
        float factorY = originalHeight / dest.height();
        Rect result = new Rect(0, 0, (int) (originalWidth / factorY), (int) (originalHeight / factorY));
        return result;
    }

    public static Rect scaleToMinimumAndKeepAspectRatio(Rect source, Rect dest) {
        int originalWidth = source.width();
        int originalHeight = source.height();
        float factorY = originalHeight / dest.height();
        float factorX = Math.min(originalWidth / dest.width(), factorY);
        Rect result = new Rect(0, 0, (int) (originalWidth / factorX), (int) (originalHeight / factorX));
        return result;
    }

    public static Rect scaleAndKeepAspectRatio(Rect source, Rect dest) {
        int originalWidth = source.width();
        int originalHeight = source.height();
        float factorY = originalHeight / dest.height();
        float factorX = Math.max(originalWidth / dest.width(), factorY);
        Rect result = new Rect(0, 0, (int) (originalWidth / factorX), (int) (originalHeight / factorX));
        return result;
    }
}
