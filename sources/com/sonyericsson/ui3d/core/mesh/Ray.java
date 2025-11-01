package com.sonyericsson.ui3d.core.mesh;

import com.sonyericsson.ui3d.core.math.Vector3f;

/* loaded from: classes.dex */
public class Ray {
    private Vector3f mRayOrigin = new Vector3f();
    private Vector3f mDirection = new Vector3f();

    public Ray(Vector3f origin, Vector3f direction) {
        this.mRayOrigin.set(origin);
        this.mDirection.set(direction);
    }

    public void setRayOrigin(Vector3f mRayOrigin) {
        this.mRayOrigin = mRayOrigin;
    }

    public Vector3f getRayOrigin() {
        return this.mRayOrigin;
    }

    public void setDirection(Vector3f mDirection) {
        this.mDirection = mDirection;
    }

    public Vector3f getDirection() {
        return this.mDirection;
    }
}
