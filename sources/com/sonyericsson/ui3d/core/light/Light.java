package com.sonyericsson.ui3d.core.light;

import com.sonyericsson.ui3d.core.math.Vector3f;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

/* loaded from: classes.dex */
public class Light {
    public static final int FLOAT_SIZE_BYTES = 4;
    public FloatBuffer mAmbient;
    public FloatBuffer mDiffuse;
    public FloatBuffer mDirection;
    public FloatBuffer mSpecular;
    public FloatBuffer mTranslation;
    private float[] mTranslationData = new float[3];
    public float[] mDirectionData = new float[3];
    private float[] mDiffuseData = new float[4];
    private float[] mAmbientData = new float[4];
    private float[] mSpecularData = new float[4];

    public Light() {
        setTranslation(0.0f, 0.0f, 0.0f);
        setDirection(-0.2f, 0.2f, -0.1f);
        setDiffuse(0.3f, 0.3f, 0.3f, 0.0f);
        setAmbient(0.6f, 0.6f, 0.6f, 6.0f);
        setSpecular(0.65f, 0.65f, 0.55f, 0.6f);
    }

    public FloatBuffer getTranslation() {
        return this.mTranslation;
    }

    public void setTranslation(Vector3f translation) {
        this.mTranslationData[0] = translation.x;
        this.mTranslationData[1] = translation.y;
        this.mTranslationData[2] = translation.z;
        this.mTranslation = createFloatBuffer(this.mTranslationData);
    }

    public void setTranslation(float x, float y, float z) {
        this.mTranslationData[0] = x;
        this.mTranslationData[1] = y;
        this.mTranslationData[2] = z;
        this.mTranslation = createFloatBuffer(this.mTranslationData);
    }

    public FloatBuffer getDirection() {
        return this.mDirection;
    }

    public void setDirection(Vector3f direction) {
        this.mDirectionData[0] = direction.x;
        this.mDirectionData[1] = direction.y;
        this.mDirectionData[2] = direction.z;
        this.mDirection = createFloatBuffer(this.mDirectionData);
    }

    public void setDirection(float x, float y, float z) {
        this.mDirectionData[0] = x;
        this.mDirectionData[1] = y;
        this.mDirectionData[2] = z;
        this.mDirection = createFloatBuffer(this.mDirectionData);
    }

    public FloatBuffer getDiffuse() {
        return this.mDiffuse;
    }

    public void setDiffuse(float r, float g, float b, float a) {
        this.mDiffuseData[0] = r;
        this.mDiffuseData[1] = g;
        this.mDiffuseData[2] = b;
        this.mDiffuseData[3] = a;
        this.mDiffuse = createFloatBuffer(this.mDiffuseData);
    }

    public FloatBuffer getAmbient() {
        return this.mAmbient;
    }

    public void setAmbient(float r, float g, float b, float a) {
        this.mAmbientData[0] = r;
        this.mAmbientData[1] = g;
        this.mAmbientData[2] = b;
        this.mAmbientData[3] = a;
        this.mAmbient = createFloatBuffer(this.mAmbientData);
    }

    public FloatBuffer getSpecular() {
        return this.mSpecular;
    }

    public void setSpecular(float r, float g, float b, float a) {
        this.mSpecularData[0] = r;
        this.mSpecularData[1] = g;
        this.mSpecularData[2] = b;
        this.mSpecularData[3] = a;
        this.mSpecular = createFloatBuffer(this.mSpecularData);
    }

    private FloatBuffer createFloatBuffer(float[] data) {
        FloatBuffer buffer = ByteBuffer.allocateDirect(data.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        buffer.put(data).position(0);
        return buffer;
    }
}
