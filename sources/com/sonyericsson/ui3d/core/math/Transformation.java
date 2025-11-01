package com.sonyericsson.ui3d.core.math;

/* loaded from: classes.dex */
public class Transformation {
    public Vector3f mTranslation = new Vector3f();
    public Vector3f mScale = new Vector3f(1.0f, 1.0f, 1.0f);
    public Quaternion mRotation = new Quaternion();
    public boolean mDirty = false;

    public Vector3f getTranslation() {
        return this.mTranslation;
    }

    public void setTranslation(Vector3f translation) {
        this.mDirty = true;
        this.mTranslation = translation;
    }

    public Vector3f getScale() {
        return this.mScale;
    }

    public void setScale(Vector3f scale) {
        this.mDirty = true;
        this.mScale = scale;
    }

    public Quaternion getRotation() {
        return this.mRotation;
    }

    public void setRotation(Quaternion rotation) {
        this.mDirty = true;
        this.mRotation = rotation;
    }

    public boolean isDirty() {
        return this.mDirty;
    }

    public void setDirty(boolean dirty) {
        this.mDirty = dirty;
    }

    public void clean() {
        this.mDirty = false;
    }
}
