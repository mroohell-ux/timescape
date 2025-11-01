package com.sonyericsson.ui3d.extended.curves;

import com.sonyericsson.ui3d.core.math.Vector3f;
import java.util.List;

/* loaded from: classes.dex */
public class CatmullRomInterpolator implements CurveInterpolator {
    private boolean mInitialized;
    private CatmullRomGenerationVector3 mPart1;
    private CatmullRomGenerationVector3 mPart2;
    private CatmullRomGenerationVector3 mPart3;
    private CatmullRomGenerationVector3 mTempVec1;
    private CatmullRomGenerationVector3 mTempVec2;
    private CatmullRomGenerationVector3 mTempVec3;
    private CatmullRomGenerationVector3 mTempVec4;
    private int mNbrGraphPoints = 0;
    private int mNbrCRCurves = 0;
    private int mStartPointIdx = 0;
    private float mDeltaPointSize = 0.0f;
    private float m_tLocal = 0.0f;
    private List<Vector3f> mPoints = null;
    private float mPart4 = 0.0f;

    private static class CatmullRomGenerationVector3 extends Vector3f {
        private CatmullRomGenerationVector3() {
        }

        public Vector3f setFromMult(float scalar, Vector3f vec) {
            this.x = vec.x * scalar;
            this.y = vec.y * scalar;
            this.z = vec.z * scalar;
            return this;
        }

        public Vector3f setFromAdd(Vector3f vec1, Vector3f vec2) {
            this.x = vec1.x + vec2.x;
            this.y = vec1.y + vec2.y;
            this.z = vec1.z + vec2.z;
            return this;
        }
    }

    public CatmullRomInterpolator() {
        this.mInitialized = false;
        this.mPart1 = new CatmullRomGenerationVector3();
        this.mPart2 = new CatmullRomGenerationVector3();
        this.mPart3 = new CatmullRomGenerationVector3();
        this.mTempVec1 = new CatmullRomGenerationVector3();
        this.mTempVec2 = new CatmullRomGenerationVector3();
        this.mTempVec3 = new CatmullRomGenerationVector3();
        this.mTempVec4 = new CatmullRomGenerationVector3();
        this.mInitialized = false;
    }

    @Override // com.sonyericsson.ui3d.extended.curves.CurveInterpolator
    public boolean setCurve(List<Vector3f> points) {
        this.mInitialized = false;
        if (points != null && points.size() > 0) {
            this.mPoints = points;
            this.mNbrGraphPoints = points.size();
            this.mNbrCRCurves = this.mNbrGraphPoints - 3;
            this.mDeltaPointSize = 1.0f / this.mNbrCRCurves;
            this.m_tLocal = 0.0f;
            this.mStartPointIdx = 0;
            this.mInitialized = true;
        }
        return this.mInitialized;
    }

    @Override // com.sonyericsson.ui3d.extended.curves.CurveInterpolator
    public boolean getInterpolationPoint(float tDelta, Vector3f resultPoint) {
        boolean active = false;
        if (this.mInitialized && (active = advanceForward(tDelta))) {
            catmullRomInterpolate(resultPoint);
        }
        return active;
    }

    private boolean advanceForward(float tDelta) {
        while (tDelta > this.mDeltaPointSize) {
            tDelta -= this.mDeltaPointSize;
            this.mStartPointIdx++;
        }
        this.m_tLocal += this.mNbrCRCurves * tDelta;
        if (this.m_tLocal > 1.0f) {
            this.m_tLocal -= 1.0f;
            this.mStartPointIdx++;
        }
        return this.mStartPointIdx <= this.mNbrCRCurves + (-1);
    }

    private void catmullRomInterpolate(Vector3f resultPosition) {
        Vector3f p0 = this.mPoints.get(this.mStartPointIdx);
        Vector3f p1 = this.mPoints.get(this.mStartPointIdx + 1);
        Vector3f p2 = this.mPoints.get(this.mStartPointIdx + 2);
        Vector3f p3 = this.mPoints.get(this.mStartPointIdx + 3);
        this.mTempVec1.setFromMult(-1.0f, p0);
        this.mPart1.setFromAdd(this.mTempVec1, p2);
        this.mTempVec1.setFromMult(2.0f, p0);
        this.mTempVec2.setFromMult(5.0f, p1);
        this.mTempVec3.setFromMult(4.0f, p2);
        this.mPart2.set(0.0f, 0.0f, 0.0f);
        this.mPart2.add(this.mTempVec1);
        this.mPart2.sub(this.mTempVec2);
        this.mPart2.add(this.mTempVec3);
        this.mPart2.sub(p3);
        this.mTempVec1.setFromMult(-1.0f, p0);
        this.mTempVec2.setFromMult(3.0f, p1);
        this.mTempVec3.setFromMult(3.0f, p2);
        this.mPart3.set(0.0f, 0.0f, 0.0f);
        this.mPart3.add(this.mTempVec1);
        this.mPart3.add(this.mTempVec2);
        this.mPart3.sub(this.mTempVec3);
        this.mPart3.add(p3);
        this.mPart4 = 0.5f * this.m_tLocal;
        this.mTempVec1.setFromMult(this.m_tLocal, this.mPart3);
        this.mTempVec1.add(this.mPart2);
        this.mTempVec2.setFromMult(this.m_tLocal, this.mTempVec1);
        this.mTempVec3.setFromAdd(this.mPart1, this.mTempVec2);
        this.mTempVec3.setFromMult(this.mPart4, this.mTempVec3);
        this.mTempVec4.setFromAdd(p1, this.mTempVec3);
        resultPosition.set(this.mTempVec4);
    }
}
