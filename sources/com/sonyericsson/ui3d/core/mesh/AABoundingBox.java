package com.sonyericsson.ui3d.core.mesh;

import com.sonyericsson.ui3d.core.math.Vector3f;

/* loaded from: classes.dex */
public class AABoundingBox {
    private Vector3f mMinVert = new Vector3f();
    private Vector3f mMaxVert = new Vector3f();

    public AABoundingBox() {
    }

    public AABoundingBox(Vector3f minVert, Vector3f maxVert) {
        this.mMinVert.set(minVert);
        this.mMaxVert.set(maxVert);
    }

    public void reset() {
        this.mMinVert.set(0.0f, 0.0f, 0.0f);
        this.mMaxVert.set(0.0f, 0.0f, 0.0f);
    }

    public void transform(float[] matrix, AABoundingBox other) {
        float[] oldMin = {other.mMinVert.x, other.mMinVert.y, other.mMinVert.z};
        float[] oldMax = {other.mMaxVert.x, other.mMaxVert.y, other.mMaxVert.z};
        float[] newMin = new float[3];
        newMin[0] = matrix[12];
        newMin[1] = matrix[13];
        newMin[2] = matrix[14];
        float[] newMax = new float[3];
        newMax[0] = matrix[12];
        newMax[1] = matrix[13];
        newMax[2] = matrix[14];
        for (int col = 0; col < 3; col++) {
            for (int row = 0; row < 3; row++) {
                float av = matrix[(col * 4) + row] * oldMin[row];
                float bv = matrix[(col * 4) + row] * oldMax[row];
                if (av < bv) {
                    newMin[col] = newMin[col] + av;
                    newMax[col] = newMax[col] + bv;
                } else {
                    newMin[col] = newMin[col] + bv;
                    newMax[col] = newMax[col] + av;
                }
            }
        }
        this.mMinVert.set(newMin[0], newMin[1], newMin[2]);
        this.mMaxVert.set(newMax[0], newMax[1], newMax[2]);
    }

    public String toString() {
        return "BoundingBox minVert =" + this.mMinVert.toString() + " maxVert=" + this.mMaxVert.toString();
    }

    public Vector3f getMinVert() {
        return this.mMinVert;
    }

    public Vector3f getMaxVert() {
        return this.mMaxVert;
    }

    public boolean intersects(Ray ray, float[] distance) {
        float xMin;
        float xMax;
        float yMin;
        float yMax;
        float zMin;
        float zMax;
        if (ray == null) {
            return false;
        }
        Vector3f mRayOrigin = ray.getRayOrigin();
        Vector3f mDirection = ray.getDirection();
        if (mDirection.x >= 0.0f) {
            xMin = (this.mMinVert.x - mRayOrigin.x) / mDirection.x;
            xMax = (this.mMaxVert.x - mRayOrigin.x) / mDirection.x;
        } else {
            xMin = (this.mMaxVert.x - mRayOrigin.x) / mDirection.x;
            xMax = (getMinVert().x - mRayOrigin.x) / mDirection.x;
        }
        if (mDirection.y >= 0.0f) {
            yMin = (this.mMinVert.y - mRayOrigin.y) / mDirection.y;
            yMax = (this.mMaxVert.y - mRayOrigin.y) / mDirection.y;
        } else {
            yMin = (this.mMaxVert.y - mRayOrigin.y) / mDirection.y;
            yMax = (this.mMinVert.y - mRayOrigin.y) / mDirection.y;
        }
        if (mDirection.z >= 0.0f) {
            zMin = (this.mMinVert.z - mRayOrigin.z) / mDirection.z;
            zMax = (this.mMaxVert.z - mRayOrigin.z) / mDirection.z;
        } else {
            zMin = (this.mMaxVert.z - mRayOrigin.z) / mDirection.z;
            zMax = (this.mMinVert.z - mRayOrigin.z) / mDirection.z;
        }
        if (xMin > yMax || yMin > xMax) {
            return false;
        }
        if (yMin > xMin) {
            xMin = yMin;
        }
        if (yMax < xMax) {
            xMax = yMax;
        }
        if (xMin > zMax || zMin > xMax) {
            return false;
        }
        if (zMin > xMin) {
            xMin = zMin;
        }
        if (zMax < xMax) {
        }
        if (distance != null && distance.length > 0) {
            distance[0] = xMin;
        }
        return true;
    }
}
