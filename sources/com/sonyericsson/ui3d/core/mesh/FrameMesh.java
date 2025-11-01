package com.sonyericsson.ui3d.core.mesh;

/* loaded from: classes.dex */
public class FrameMesh extends Mesh {
    private static final float FRONT_DEPTH = 0.002f;
    public static final int PRIMITIVE_COUNT = 10;
    private float mBaseHeight;
    private float mBaseWidth;
    private float mEdgeThickness;
    private float[] mFrameMaskTextureCoords;
    private float mHalfHeight;
    private float mHalfHeightInner;
    private float mHalfHeightOuter;
    private float mHalfWidth;
    private float mHalfWidthInner;
    private float mHalfWidthOuter;
    private float mTextureOffsetX;
    private float mTextureOffsetY;
    private static final float NORMAL_Z_DIR = 1.0f;
    private static final float[] ANTI_ALIASING_TEXTURE_COORDS = {0.0f, NORMAL_Z_DIR, 0.0f, 0.0f, NORMAL_Z_DIR, NORMAL_Z_DIR, NORMAL_Z_DIR, 0.0f, 0.0f, NORMAL_Z_DIR, 0.0f, 0.0f, NORMAL_Z_DIR, NORMAL_Z_DIR, NORMAL_Z_DIR, 0.0f, 0.0f, NORMAL_Z_DIR, 0.0f, 0.0f};

    public FrameMesh(float width, float height, float edgeThickness) {
        this.mBaseWidth = width;
        this.mBaseHeight = height;
        this.mEdgeThickness = edgeThickness;
        this.mHalfWidth = this.mBaseWidth / 2.0f;
        this.mHalfHeight = this.mBaseHeight / 2.0f;
        this.mHalfWidthOuter = this.mHalfWidth + this.mEdgeThickness;
        this.mHalfWidthInner = this.mHalfWidth - this.mEdgeThickness;
        this.mHalfHeightOuter = this.mHalfHeight + this.mEdgeThickness;
        this.mHalfHeightInner = this.mHalfHeight - this.mEdgeThickness;
        this.mTextureOffsetX = (this.mEdgeThickness * 2.0f) / ((this.mHalfWidth + this.mEdgeThickness) * 2.0f);
        this.mTextureOffsetY = (this.mEdgeThickness * 2.0f) / ((this.mHalfHeight + this.mEdgeThickness) * 2.0f);
        this.mFrameMaskTextureCoords = new float[]{0.0f, NORMAL_Z_DIR, this.mTextureOffsetX, NORMAL_Z_DIR - this.mTextureOffsetY, NORMAL_Z_DIR, NORMAL_Z_DIR, NORMAL_Z_DIR - this.mTextureOffsetX, NORMAL_Z_DIR - this.mTextureOffsetY, NORMAL_Z_DIR, 0.0f, NORMAL_Z_DIR - this.mTextureOffsetX, this.mTextureOffsetY, 0.0f, 0.0f, this.mTextureOffsetX, this.mTextureOffsetY, 0.0f, NORMAL_Z_DIR, this.mTextureOffsetX, NORMAL_Z_DIR - this.mTextureOffsetY};
        float[] vertices = {-this.mHalfWidthOuter, -this.mHalfHeightOuter, FRONT_DEPTH, -this.mHalfWidthInner, -this.mHalfHeightInner, FRONT_DEPTH, this.mHalfWidthOuter, -this.mHalfHeightOuter, FRONT_DEPTH, this.mHalfWidthInner, -this.mHalfHeightInner, FRONT_DEPTH, this.mHalfWidthOuter, this.mHalfHeightOuter, FRONT_DEPTH, this.mHalfWidthInner, this.mHalfHeightInner, FRONT_DEPTH, -this.mHalfWidthOuter, this.mHalfHeightOuter, FRONT_DEPTH, -this.mHalfWidthInner, this.mHalfHeightInner, FRONT_DEPTH, -this.mHalfWidthOuter, -this.mHalfHeightOuter, FRONT_DEPTH, -this.mHalfWidthInner, -this.mHalfHeightInner, FRONT_DEPTH};
        float[] normals = {0.0f, 0.0f, NORMAL_Z_DIR, 0.0f, 0.0f, NORMAL_Z_DIR, 0.0f, 0.0f, NORMAL_Z_DIR, 0.0f, 0.0f, NORMAL_Z_DIR, 0.0f, 0.0f, NORMAL_Z_DIR, 0.0f, 0.0f, NORMAL_Z_DIR, 0.0f, 0.0f, NORMAL_Z_DIR, 0.0f, 0.0f, NORMAL_Z_DIR, 0.0f, 0.0f, NORMAL_Z_DIR, 0.0f, 0.0f, NORMAL_Z_DIR};
        setPrimitiveType(5);
        setVerticeData(vertices);
        setTextureCoords1Data(this.mFrameMaskTextureCoords);
        setTextureCoords2Data(ANTI_ALIASING_TEXTURE_COORDS);
        setNormalData(normals);
        setCount(10);
    }
}
