package com.sonyericsson.ui3d.extended.curves;

import android.util.Log;
import android.util.Pair;
import com.sonyericsson.ui3d.core.math.MathExt;
import com.sonyericsson.ui3d.core.math.Quaternion;
import com.sonyericsson.ui3d.core.math.Vector3f;
import com.sonyericsson.ui3d.core.util.UI3DUtil;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

/* loaded from: classes.dex */
public class CachedCurve extends Curve {
    private static final int TABLE_SIZE = 400;
    private static Vector3f sResultPoint = new Vector3f();
    private float mBumpTBegin;
    private float mBumpTEnd;
    private float mBumpTOffset;
    private float mBumpTRadius;
    private Quaternion[] mCurveOrientationTable;
    private Vector3f[] mCurvePositionTable;
    private boolean mInitialized;
    private CurveInterpolator mInterpolator;
    private Vector3f mPosition;

    public CachedCurve() {
        this.mInterpolator = null;
        this.mCurvePositionTable = new Vector3f[TABLE_SIZE];
        this.mCurveOrientationTable = new Quaternion[TABLE_SIZE];
        this.mInitialized = false;
        this.mBumpTOffset = 0.0f;
        this.mBumpTRadius = 0.0f;
        this.mBumpTBegin = -1.0f;
        this.mBumpTEnd = -1.0f;
        this.mPosition = new Vector3f();
        for (int i = 0; i < TABLE_SIZE; i++) {
            this.mCurvePositionTable[i] = new Vector3f();
        }
    }

    public CachedCurve(float bumpTOffset, float bumpTRadius, float bumpTBegin, float bumpTEnd, Vector3f[] curvePositionTable, Quaternion[] curveOrientationTable) {
        this.mInterpolator = null;
        this.mCurvePositionTable = new Vector3f[TABLE_SIZE];
        this.mCurveOrientationTable = new Quaternion[TABLE_SIZE];
        this.mInitialized = false;
        this.mBumpTOffset = 0.0f;
        this.mBumpTRadius = 0.0f;
        this.mBumpTBegin = -1.0f;
        this.mBumpTEnd = -1.0f;
        this.mPosition = new Vector3f();
        this.mInitialized = true;
        this.mBumpTOffset = bumpTOffset;
        this.mBumpTRadius = bumpTRadius;
        this.mBumpTBegin = bumpTBegin;
        this.mBumpTEnd = bumpTEnd;
        for (int i = 0; i < TABLE_SIZE; i++) {
            this.mCurvePositionTable[i] = curvePositionTable[i];
            this.mCurveOrientationTable[i] = curveOrientationTable[i];
        }
    }

    private void createPointTable(List<Vector3f> positionPoints) {
        for (Vector3f point : positionPoints) {
            point.add(this.mPosition);
        }
        for (int i = 0; i < TABLE_SIZE; i++) {
            this.mInterpolator.getInterpolationPoint(0.0025f, sResultPoint);
            this.mCurvePositionTable[i].x = sResultPoint.x;
            this.mCurvePositionTable[i].y = sResultPoint.y;
            this.mCurvePositionTable[i].z = sResultPoint.z;
        }
    }

    private void createOrientationTable(LinkedList<Pair<Float, Quaternion>> orientationPoints) {
        if (orientationPoints.size() > 1) {
            Iterator<Pair<Float, Quaternion>> pointsIterator = orientationPoints.iterator();
            Pair<Float, Quaternion> segmentStartOrientation = pointsIterator.next();
            Pair<Float, Quaternion> segmentEndOrientation = pointsIterator.next();
            float currentSegmentLength = ((Float) segmentEndOrientation.first).floatValue() - ((Float) segmentStartOrientation.first).floatValue();
            float currentSegmentPoint = 0.0f;
            boolean hasValidData = true;
            for (int i = 0; i < TABLE_SIZE; i++) {
                Quaternion quaternion = new Quaternion();
                if (hasValidData) {
                    float t = currentSegmentPoint / currentSegmentLength;
                    quaternion.slerp((Quaternion) segmentStartOrientation.second, (Quaternion) segmentEndOrientation.second, t);
                    currentSegmentPoint += 0.0025f;
                    if (currentSegmentPoint > currentSegmentLength) {
                        if (pointsIterator.hasNext()) {
                            segmentStartOrientation = segmentEndOrientation;
                            segmentEndOrientation = pointsIterator.next();
                            currentSegmentPoint = 0.0f;
                            currentSegmentLength = ((Float) segmentEndOrientation.first).floatValue() - ((Float) segmentStartOrientation.first).floatValue();
                        } else {
                            hasValidData = false;
                        }
                    }
                }
                this.mCurveOrientationTable[i] = quaternion;
            }
        }
    }

    @Override // com.sonyericsson.ui3d.extended.curves.Curve
    public void addBump(float bumpTOffset, float bumpTRadius, Vector3f positionAdjustmentMultiplier) {
        this.mBumpTOffset = 1.0f - bumpTOffset;
        this.mBumpTRadius = bumpTRadius;
        this.mBumpTBegin = this.mBumpTOffset - this.mBumpTRadius;
        this.mBumpTEnd = this.mBumpTOffset + this.mBumpTRadius;
        int firstIndex = getIndexFromT(this.mBumpTBegin);
        int secondIndex = getIndexFromT(this.mBumpTEnd);
        int interval = secondIndex - firstIndex;
        for (int i = 0; i < interval; i++) {
            float t = i / interval;
            float offset = MathExt.sineSmooth(t * 3.141592653589793d);
            this.mCurvePositionTable[i + firstIndex].x += positionAdjustmentMultiplier.x * offset;
            this.mCurvePositionTable[i + firstIndex].y += positionAdjustmentMultiplier.y * offset;
            this.mCurvePositionTable[i + firstIndex].z += positionAdjustmentMultiplier.z * offset;
        }
    }

    @Override // com.sonyericsson.ui3d.extended.curves.Curve
    public float getBumpFactor(float t) {
        float t2 = 1.0f - t;
        if (t2 <= this.mBumpTBegin || t2 >= this.mBumpTEnd) {
            return 0.0f;
        }
        float dt = (t2 - this.mBumpTBegin) / (this.mBumpTRadius * 2.0f);
        return MathExt.sineSmooth(dt * 3.141592653589793d);
    }

    @Override // com.sonyericsson.ui3d.extended.curves.Curve
    public float getBumpBeginT() {
        return 1.0f - this.mBumpTEnd;
    }

    @Override // com.sonyericsson.ui3d.extended.curves.Curve
    public float getBumpEndT() {
        return 1.0f - this.mBumpTBegin;
    }

    @Override // com.sonyericsson.ui3d.extended.curves.Curve
    public float getBumpCenterT() {
        return 1.0f - this.mBumpTOffset;
    }

    @Override // com.sonyericsson.ui3d.extended.curves.Curve
    public void define(CurveInterpolator interpolator, List<Vector3f> positionPoints, LinkedList<Pair<Float, Quaternion>> orientationPoints, Vector3f position) {
        this.mInterpolator = interpolator;
        this.mInterpolator.setCurve(positionPoints);
        if (position != null) {
            this.mPosition.set(position);
        }
        createPointTable(positionPoints);
        if (orientationPoints != null && !orientationPoints.isEmpty()) {
            createOrientationTable(orientationPoints);
        }
        this.mInitialized = true;
    }

    protected final int getIndexFromT(float t) {
        int idx = (int) (400.0f * t);
        if (idx > 399) {
            return 399;
        }
        if (idx < 0) {
            return 0;
        }
        return idx;
    }

    @Override // com.sonyericsson.ui3d.extended.curves.Curve
    public void getPosition(float t, Vector3f result) {
        if (this.mInitialized) {
            Vector3f pos = this.mCurvePositionTable[getIndexFromT(1.0f - t)];
            result.set(pos);
        }
    }

    @Override // com.sonyericsson.ui3d.extended.curves.Curve
    public void getOrientation(float t, Quaternion result) {
        if (this.mInitialized) {
            Quaternion orientation = this.mCurveOrientationTable[getIndexFromT(t)];
            result.set(orientation);
        }
    }

    @Override // com.sonyericsson.ui3d.extended.curves.Curve
    public Vector3f getPositionOfCurve() {
        return this.mPosition;
    }

    @Override // com.sonyericsson.ui3d.extended.curves.Curve
    public void debugDump() {
        Vector3f pos = new Vector3f();
        Log.d(UI3DUtil.LOG_TAG, "\nDumping curve:");
        if (this.mInitialized) {
            for (float t = 0.0f; t <= 1.0f; t += 0.05f) {
                getPosition(t, pos);
                Log.d(UI3DUtil.LOG_TAG, "Point at " + t + " is: " + pos.toString());
            }
        } else {
            Log.d(UI3DUtil.LOG_TAG, "Curve not initialized.");
        }
        Log.d(UI3DUtil.LOG_TAG, "\n");
    }

    @Override // com.sonyericsson.ui3d.extended.curves.Curve
    public void dumpToMethod(String name) throws Throwable {
        File file = new File("/mnt/sdcard/cached_curve_" + name + ".txt");
        Writer writer = null;
        try {
            try {
                if (file.createNewFile()) {
                    Writer writer2 = new OutputStreamWriter(new FileOutputStream(file), "utf-8");
                    try {
                        writer2.write("\n private static CachedCurve getFixedCurve" + name + "() {");
                        writer2.write("\n \t float bumpTOffset = " + this.mBumpTOffset + "f;");
                        writer2.write("\n \t float bumpTRadius = " + this.mBumpTRadius + "f;");
                        writer2.write("\n \t float bumpTBegin = " + this.mBumpTBegin + "f;");
                        writer2.write("\n \t float bumpTEnd = " + this.mBumpTEnd + "f;");
                        writer2.write("\n \t Vector3f[] curvePositionTable = new Vector3f[400];");
                        writer2.write("\n \t Quaternion[] curveOrientationTable = new Quaternion[400];");
                        for (int i = 0; i < TABLE_SIZE; i++) {
                            Vector3f position = this.mCurvePositionTable[i];
                            Quaternion orientation = this.mCurveOrientationTable[i];
                            if (position != null) {
                                writer2.write("\n \t curvePositionTable[" + i + "] = new " + position + ";");
                            }
                            if (orientation != null) {
                                writer2.write("\n \t curveOrientationTable[" + i + "] = new " + orientation + ";");
                            }
                        }
                        writer2.write("\n \t return new CachedCurve(bumpTOffset, bumpTRadius, bumpTBegin, bumpTEnd, curvePositionTable, curveOrientationTable);");
                        writer2.write("\n }");
                        writer2.flush();
                        writer = writer2;
                    } catch (Throwable th) {
                        th = th;
                        writer = writer2;
                        if (writer != null) {
                            try {
                                writer.close();
                            } catch (IOException e) {
                                Log.d(UI3DUtil.LOG_TAG, "Failed to write curves");
                            }
                        }
                        throw th;
                    }
                }
                if (writer != null) {
                    try {
                        writer.close();
                    } catch (IOException e2) {
                        Log.d(UI3DUtil.LOG_TAG, "Failed to write curves");
                    }
                }
            } catch (Throwable th2) {
                th = th2;
            }
        } catch (Throwable th3) {
        }
    }
}
