package com.sonyericsson.ui3d.core.shader;

import android.opengl.GLES20;
import java.nio.Buffer;

/* loaded from: classes.dex */
public class VertexAttribPointer extends ShaderParam {
    private String mHandleName;
    private int mIndx;
    private boolean mNormalized;
    private Buffer mPtr;
    private int mSize;
    private int mStride;
    private int mType;

    public VertexAttribPointer(String handleName, int indx, int size, int type, boolean normalized, int stride, Buffer ptr) {
        this.mHandleName = handleName;
        this.mIndx = indx;
        this.mSize = size;
        this.mType = type;
        this.mNormalized = normalized;
        this.mStride = stride;
        this.mPtr = ptr;
    }

    @Override // com.sonyericsson.ui3d.core.shader.ShaderParam
    public void bind() {
        if (this.mPtr != null) {
            GLES20.glVertexAttribPointer(this.mIndx, this.mSize, this.mType, this.mNormalized, this.mStride, this.mPtr);
        }
    }

    @Override // com.sonyericsson.ui3d.core.shader.ShaderParam
    public String getHandleName() {
        return this.mHandleName;
    }
}
