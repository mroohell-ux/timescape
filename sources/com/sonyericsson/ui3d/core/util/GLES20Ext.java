package com.sonyericsson.ui3d.core.util;

import android.opengl.GLES20;

/* loaded from: classes.dex */
public class GLES20Ext {
    private static boolean gl_blend = true;
    private static boolean gl_dither = true;
    private static boolean gl_depth_test = true;
    private static int sFactor = -1;
    private static int dFactor = -1;
    private static int depthFunc = -1;

    public static void reset() {
        disableDepthTest();
        disableBlend();
        disableDither();
        glBlendFunc(1, 0);
        glDepthFunc(513);
    }

    public static void glEnable(int cap) {
        switch (cap) {
            case 2929:
                enableDepthTest();
                break;
            case 3024:
                enableDither();
                break;
            case 3042:
                enableBlend();
                break;
        }
    }

    public static void glDisable(int cap) {
        switch (cap) {
            case 2929:
                disableDepthTest();
                break;
            case 3024:
                disableDither();
                break;
            case 3042:
                disableBlend();
                break;
        }
    }

    public static void glBlendFunc(int sFactor2, int dFactor2) {
        if (sFactor2 != sFactor || dFactor2 != dFactor) {
            sFactor = sFactor2;
            dFactor = dFactor2;
            GLES20.glBlendFunc(sFactor, dFactor);
        }
    }

    public static void glDepthFunc(int depthFunc2) {
        if (depthFunc2 != depthFunc) {
            depthFunc = depthFunc2;
            GLES20.glDepthFunc(depthFunc);
        }
    }

    private static void enableBlend() {
        if (!gl_blend) {
            GLES20.glEnable(3042);
            gl_blend = true;
        }
    }

    private static void disableBlend() {
        if (gl_blend) {
            GLES20.glDisable(3042);
            gl_blend = false;
        }
    }

    private static void enableDither() {
        if (!gl_dither) {
            GLES20.glEnable(3024);
            gl_dither = true;
        }
    }

    private static void disableDither() {
        if (gl_dither) {
            GLES20.glDisable(3024);
            gl_dither = false;
        }
    }

    private static void enableDepthTest() {
        if (!gl_depth_test) {
            GLES20.glEnable(2929);
            gl_depth_test = true;
        }
    }

    private static void disableDepthTest() {
        if (gl_depth_test) {
            GLES20.glDisable(2929);
            gl_depth_test = false;
        }
    }
}
