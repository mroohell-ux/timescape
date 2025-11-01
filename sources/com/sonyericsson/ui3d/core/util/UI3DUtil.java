package com.sonyericsson.ui3d.core.util;

import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.os.SystemClock;
import android.util.Pair;
import java.util.HashMap;
import java.util.LinkedList;

/* loaded from: classes.dex */
public class UI3DUtil {
    public static final boolean CHECK_GL_ERRORS = false;
    public static final boolean CHECK_PERFORMANCE = false;
    public static final boolean DEBUG = false;
    public static final boolean ENABLE_REDRAW_OPTIMIZATION = true;
    public static final float FLOAT_ACCURACY = 0.001f;
    public static final long IDLE_TIME_BEFORE_PAUSING_REDRAW = 5000;
    public static final boolean LOG_FPS = false;
    public static final String LOG_TAG = "Timescape Spline";
    public static final boolean SPLINE_DETAILED_DEBUG = false;
    private static GLSurfaceView sGLView;
    private static float sCurrentMilliSecondsf = SystemClock.uptimeMillis();
    private static long sCurrentMilliSecondsl = SystemClock.uptimeMillis();
    private static long sCurrentMilliSecondsSinceEnablingRedraw = SystemClock.uptimeMillis();
    private static long sPerfLogLastPrintTime = SystemClock.uptimeMillis();
    private static HashMap<String, Long> sPerformanceMeasurements = new HashMap<>();
    private static HashMap<String, Pair<Long, Long>> sSummedPerformanceMeasurements = new HashMap<>();
    private static LinkedList<Integer> mTracedTextureHandles = new LinkedList<>();

    public static void perfStartMeasure(String measureId) {
    }

    public static void perfStopMeasure(String measureId) {
    }

    public static void perfPrintTimeDebug(String message) {
    }

    public static void perfCheckDeltaTime(String message, int minTime) {
    }

    public static void perfResetCheckDeltaTime() {
        sPerfLogLastPrintTime = SystemClock.uptimeMillis();
    }

    public static void checkGlError(String tag, String op) {
    }

    private static String errorNumToString(int error) {
        switch (error) {
            case 1280:
                return "GL_INVALID_ENUM (" + error + ")";
            case 1281:
                return "GL_INVALID_VALUE (" + error + ")";
            case 1282:
                return "GL_INVALID_OPERATION (" + error + ")";
            case 1283:
                return " GL_STACK_OVERFLOW (" + error + ")";
            case 1284:
                return " GL_STACK_UNDERFLOW (" + error + ")";
            case 1285:
                return " GL_OUT_OF_MEMORY (" + error + ")";
            default:
                return Integer.toString(error);
        }
    }

    public static void tmpLog(String msg) {
    }

    public static float getMilliSecondsAsFloat() {
        return sCurrentMilliSecondsf;
    }

    public static long getMilliSecondsAsLong() {
        return sCurrentMilliSecondsl;
    }

    public static void updateTime() {
        sCurrentMilliSecondsf = SystemClock.uptimeMillis();
        sCurrentMilliSecondsl = SystemClock.uptimeMillis();
    }

    public static float[] generatePlaneTextureCoordinates(float left, float top, float width, float height, float[] outCoordinates) {
        float[] targetCoordinates;
        if (outCoordinates == null) {
            targetCoordinates = new float[12];
        } else {
            targetCoordinates = outCoordinates;
        }
        float right = left + width;
        float bottom = top + height;
        targetCoordinates[0] = left;
        targetCoordinates[1] = top;
        targetCoordinates[2] = left;
        targetCoordinates[3] = bottom;
        targetCoordinates[4] = right;
        targetCoordinates[5] = bottom;
        targetCoordinates[6] = left;
        targetCoordinates[7] = top;
        targetCoordinates[8] = right;
        targetCoordinates[9] = bottom;
        targetCoordinates[10] = right;
        targetCoordinates[11] = top;
        return targetCoordinates;
    }

    private static void addTracedTextureHandle(int handle) {
    }

    private static void removeTracedTextureHandle(int handle) {
    }

    public static boolean glGenTexturesTraced(int count, int[] ids, int arg2) {
        boolean success = true;
        GLES20.glGenTextures(count, ids, arg2);
        if (GLES20.glGetError() != 0) {
            success = false;
        }
        if (success) {
            for (int id : ids) {
                if (!GLES20.glIsTexture(id)) {
                    GLES20.glBindTexture(3553, id);
                    boolean isTexture = GLES20.glIsTexture(id);
                    if (!isTexture) {
                        success = false;
                    }
                }
            }
            if (success) {
                for (int i : ids) {
                }
            } else {
                GLES20.glDeleteTextures(count, ids, 0);
            }
        }
        return success;
    }

    public static boolean glDeleteTexturesTraced(int arg0, int[] arg1, int arg2) {
        GLES20.glDeleteTextures(arg0, arg1, arg2);
        if (GLES20.glGetError() == 0) {
            return true;
        }
        return false;
    }

    public static void dumpRemainingTextureHandles() {
    }

    public static void enableRedraw() {
        if (sGLView != null) {
            sCurrentMilliSecondsSinceEnablingRedraw = SystemClock.uptimeMillis();
            if (sGLView.getRenderMode() == 0) {
                sGLView.setRenderMode(1);
            }
        }
    }

    public static void pauseRedrawIfIdle(boolean forceStop) {
        if (sGLView != null) {
            if (SystemClock.uptimeMillis() - sCurrentMilliSecondsSinceEnablingRedraw > IDLE_TIME_BEFORE_PAUSING_REDRAW || forceStop) {
                sGLView.setRenderMode(0);
            }
        }
    }

    public static void setGLView(GLSurfaceView view) {
        sGLView = view;
    }

    public static boolean floatsAreEqual(float value1, float value2) {
        return value1 > value2 - 0.001f && value1 < value2 + 0.001f;
    }
}
