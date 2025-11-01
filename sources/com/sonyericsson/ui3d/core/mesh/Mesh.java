package com.sonyericsson.ui3d.core.mesh;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

/* loaded from: classes.dex */
public class Mesh {
    public static final int FLOAT_SIZE_BYTES = 4;
    public static final int VERTICES_DATA_POS_OFFSET = 0;
    public static final int VERTICES_DATA_STRIDE_BYTES = 0;
    public static final int VERTICES_DATA_UV_OFFSET = 0;
    private AABoundingBox mBoundingBox = new AABoundingBox();
    private AABoundingBox mCornerBoundingBox = new AABoundingBox();
    private int mCount;
    private FloatBuffer mNormals;
    private int mPrimitiveType;
    private FloatBuffer mTextCoords1;
    private FloatBuffer mTextCoords2;
    private FloatBuffer mVertices;

    public void reset() {
        this.mVertices.position(0);
        if (this.mTextCoords1 != null) {
            this.mTextCoords1.position(0);
        }
        if (this.mTextCoords2 != null) {
            this.mTextCoords2.position(0);
        }
        if (this.mNormals != null) {
            this.mNormals.position(0);
        }
    }

    public void setVerticeData(float[] vertices) {
        if (vertices != null) {
            int newCapacityNeeded = vertices.length;
            if (this.mVertices == null || this.mVertices.limit() < newCapacityNeeded) {
                this.mVertices = ByteBuffer.allocateDirect(vertices.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
            }
            this.mVertices.limit(newCapacityNeeded);
            this.mVertices.position(0);
            this.mVertices.put(vertices).position(0);
        }
    }

    public Mesh setTextureCoords1Data(float[] textureCoords) {
        if (textureCoords != null) {
            int newCapacityNeeded = textureCoords.length;
            if (this.mTextCoords1 == null || this.mTextCoords1.limit() < newCapacityNeeded) {
                this.mTextCoords1 = ByteBuffer.allocateDirect(textureCoords.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
            }
            this.mTextCoords1.limit(newCapacityNeeded);
            this.mTextCoords1.position(0);
            this.mTextCoords1.put(textureCoords).position(0);
        }
        return this;
    }

    public Mesh setTextureCoords2Data(float[] textureCoords) {
        if (textureCoords != null) {
            int newCapacityNeeded = textureCoords.length;
            if (this.mTextCoords2 == null || this.mTextCoords2.limit() < newCapacityNeeded) {
                this.mTextCoords2 = ByteBuffer.allocateDirect(textureCoords.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
            }
            this.mTextCoords2.limit(newCapacityNeeded);
            this.mTextCoords2.position(0);
            this.mTextCoords2.put(textureCoords).position(0);
        }
        return this;
    }

    public void setNormalData(float[] normal) {
        if (normal != null) {
            int newCapacityNeeded = normal.length;
            if (this.mNormals == null || this.mNormals.limit() < newCapacityNeeded) {
                this.mNormals = ByteBuffer.allocateDirect(normal.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
            }
            this.mNormals.limit(newCapacityNeeded);
            this.mNormals.position(0);
            this.mNormals.put(normal).position(0);
        }
    }

    public FloatBuffer getTextCoords1() {
        return this.mTextCoords1;
    }

    public FloatBuffer getTextCoords2() {
        return this.mTextCoords2;
    }

    public FloatBuffer getNormals() {
        return this.mNormals;
    }

    public FloatBuffer getVertices() {
        return this.mVertices;
    }

    public void setPrimitiveType(int primitiveType) {
        this.mPrimitiveType = primitiveType;
    }

    public int getPrimiviteType() {
        return this.mPrimitiveType;
    }

    public void setCount(int count) {
        this.mCount = count;
    }

    public int getCount() {
        return this.mCount;
    }

    public AABoundingBox getBoundingBox() {
        return this.mBoundingBox;
    }

    public void setBoundingBox(AABoundingBox boundingBox) {
        this.mBoundingBox = boundingBox;
    }

    public void setCornerBoundingBox(AABoundingBox cornerBoundingBox) {
        this.mCornerBoundingBox = cornerBoundingBox;
    }

    public AABoundingBox getCornerBoundingBox() {
        return this.mCornerBoundingBox;
    }
}
