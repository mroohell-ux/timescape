package com.sonyericsson.ui3d.core.shader;

import android.opengl.GLES20;

/* loaded from: classes.dex */
public class Uniform extends ShaderParam {
    private float[] mFloatValues;
    private String mHandleName;
    private int mIndx;
    private int[] mIntValues;

    public Uniform(String handleName, int indx, float... values) {
        if (values.length > 4 || values.length <= 0) {
            throw new IllegalArgumentException("Number of values should be between 1 and 4");
        }
        this.mHandleName = handleName;
        this.mIndx = indx;
        this.mFloatValues = (float[]) values.clone();
    }

    public Uniform(String handleName, int indx, int... values) {
        if (values.length > 4 || values.length <= 0) {
            throw new IllegalArgumentException("Number of values should be between 1 and 4");
        }
        this.mHandleName = handleName;
        this.mIndx = indx;
        this.mIntValues = (int[]) values.clone();
    }

    @Override // com.sonyericsson.ui3d.core.shader.ShaderParam
    public void bind() {
        if (this.mIntValues != null && this.mIntValues.length > 0) {
            bindInt();
        } else if (this.mFloatValues != null && this.mFloatValues.length > 0) {
            bindFloat();
        }
    }

    private void bindInt() {
        switch (this.mIntValues.length) {
            case 1:
                GLES20.glUniform1i(this.mIndx, this.mIntValues[0]);
                break;
            case 2:
                GLES20.glUniform2i(this.mIndx, this.mIntValues[0], this.mIntValues[1]);
                break;
            case 3:
                GLES20.glUniform3i(this.mIndx, this.mIntValues[0], this.mIntValues[1], this.mIntValues[2]);
                break;
            case 4:
                GLES20.glUniform4i(this.mIndx, this.mIntValues[0], this.mIntValues[1], this.mIntValues[2], this.mIntValues[3]);
                break;
        }
    }

    private void bindFloat() {
        switch (this.mFloatValues.length) {
            case 1:
                GLES20.glUniform1f(this.mIndx, this.mFloatValues[0]);
                break;
            case 2:
                GLES20.glUniform2f(this.mIndx, this.mFloatValues[0], this.mFloatValues[1]);
                break;
            case 3:
                GLES20.glUniform3f(this.mIndx, this.mFloatValues[0], this.mFloatValues[1], this.mFloatValues[2]);
                break;
            case 4:
                GLES20.glUniform4f(this.mIndx, this.mFloatValues[0], this.mFloatValues[1], this.mFloatValues[2], this.mFloatValues[3]);
                break;
        }
    }

    @Override // com.sonyericsson.ui3d.core.shader.ShaderParam
    public String getHandleName() {
        return this.mHandleName;
    }
}
