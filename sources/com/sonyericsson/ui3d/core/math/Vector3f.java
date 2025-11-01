package com.sonyericsson.ui3d.core.math;

/* loaded from: classes.dex */
public class Vector3f {
    public float x;
    public float y;
    public float z;

    public Vector3f() {
        this.x = 0.0f;
        this.y = 0.0f;
        this.z = 0.0f;
    }

    public Vector3f(float x, float y, float z) {
        this.x = 0.0f;
        this.y = 0.0f;
        this.z = 0.0f;
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public Vector3f(Vector3f source) {
        this.x = 0.0f;
        this.y = 0.0f;
        this.z = 0.0f;
        this.x = source.x;
        this.y = source.y;
        this.z = source.z;
    }

    public Vector3f normalize() {
        float len = (float) Math.sqrt((this.x * this.x) + (this.y * this.y) + (this.z * this.z));
        if (len != 0.0f) {
            this.x /= len;
            this.y /= len;
            this.z /= len;
        }
        return this;
    }

    public float length() {
        float len = (float) Math.sqrt((this.x * this.x) + (this.y * this.y) + (this.z * this.z));
        return len;
    }

    public Vector3f set(Vector3f source) {
        this.x = source.x;
        this.y = source.y;
        this.z = source.z;
        return this;
    }

    public Vector3f set(float x, float y, float z) {
        this.x = x;
        this.y = y;
        this.z = z;
        return this;
    }

    public Vector3f cross(Vector3f vector2) {
        float tmpX = (this.y * vector2.z) - (this.z * vector2.y);
        float tmpY = (this.z * vector2.x) - (this.x * vector2.z);
        float tmpZ = (this.x * vector2.y) - (this.y * vector2.x);
        this.x = tmpX;
        this.y = tmpY;
        this.z = tmpZ;
        return this;
    }

    public void add(Vector3f add) {
        this.x += add.x;
        this.y += add.y;
        this.z += add.z;
    }

    public void add(float x, float y, float z) {
        this.x += x;
        this.y += y;
        this.z += z;
    }

    public void sub(Vector3f sub) {
        this.x -= sub.x;
        this.y -= sub.y;
        this.z -= sub.z;
    }

    public void sub(float x, float y, float z) {
        this.x -= x;
        this.y -= y;
        this.z -= z;
    }

    public String toString() {
        return "Vector3f(" + this.x + "f, " + this.y + "f, " + this.z + "f)";
    }
}
