package com.sonyericsson.ui3d.core.shader;

import android.opengl.GLES20;

/* loaded from: classes.dex */
public class VertexAttribute extends ShaderParam {
    private String mHandleName;
    private int mIndx;
    private int mOffset = 0;
    private float[] mValues;

    public VertexAttribute(String handleName, int indx, float... values) {
        this.mIndx = -1;
        if (values.length > 4 || values.length <= 0) {
            throw new IllegalArgumentException("Number of values should be between 1 and 4");
        }
        this.mHandleName = handleName;
        this.mIndx = indx;
        this.mValues = (float[]) values.clone();
    }

    @Override // com.sonyericsson.ui3d.core.shader.ShaderParam
    public void bind() {
        switch (this.mValues.length) {
            case 1:
                GLES20.glVertexAttrib1fv(this.mIndx, this.mValues, this.mOffset);
                break;
            case 2:
                GLES20.glVertexAttrib2fv(this.mIndx, this.mValues, this.mOffset);
                break;
            case 3:
                GLES20.glVertexAttrib3fv(this.mIndx, this.mValues, this.mOffset);
                break;
            case 4:
                GLES20.glVertexAttrib4fv(this.mIndx, this.mValues, this.mOffset);
                break;
        }
    }

    @Override // com.sonyericsson.ui3d.core.shader.ShaderParam
    public String getHandleName() {
        return this.mHandleName;
    }
}
