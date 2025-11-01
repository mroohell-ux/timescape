package com.sonyericsson.ui3d.core.camera;

import android.opengl.GLES20;
import android.opengl.Matrix;
import com.sonyericsson.ui3d.core.math.Vector3f;
import com.sonyericsson.ui3d.core.mesh.Ray;

/* loaded from: classes.dex */
public class Camera {
    private static float[] mVMatrix = new float[16];
    private int mHeight;
    private float[] mOrthoMatrix;
    private boolean mOrthogonalProj;
    private float mRatio;
    private int mWidth;
    private float[] mPMatrix = new float[16];
    private float[] mVPMatrix = new float[16];
    private float[] mMVPMatrix = new float[16];

    public float[] getMVPMatrix(float[] mMMatrix) {
        if (this.mOrthogonalProj) {
            return this.mOrthoMatrix;
        }
        Matrix.multiplyMM(this.mMVPMatrix, 0, this.mVPMatrix, 0, mMMatrix, 0);
        return this.mMVPMatrix;
    }

    public void surfaceChanged(int width, int height) {
        this.mWidth = width;
        this.mHeight = height;
        GLES20.glViewport(0, 0, this.mWidth, this.mHeight);
        this.mRatio = width / height;
        Matrix.frustumM(this.mPMatrix, 0, -this.mRatio, this.mRatio, -1.0f, 1.0f, 1.0f, 50.0f);
        Matrix.setLookAtM(mVMatrix, 0, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, -1.0f, 0.0f, 1.0f, 0.0f);
        Matrix.multiplyMM(this.mVPMatrix, 0, this.mPMatrix, 0, mVMatrix, 0);
        float aspect = this.mWidth / this.mHeight;
        this.mOrthoMatrix = new float[]{2.0f, 0.0f, 0.0f, 0.0f, 0.0f, 2.0f / aspect, 0.0f, 0.0f, 0.0f, 0.0f, -1.0f, 0.0f, 0.0f, 0.0f, 0.0f, 1.0f};
    }

    public void setOrthogonalProjection(boolean value) {
        if (this.mOrthogonalProj != value) {
            this.mOrthogonalProj = value;
        }
    }

    public Ray calculatePickRay(float pickX, float pickY) {
        float halfWidth = this.mWidth / 2.0f;
        float halfHeight = this.mHeight / 2.0f;
        float ratio = this.mWidth / this.mHeight;
        float unit_x = (pickX - halfWidth) / halfWidth;
        float unit_y = ((this.mHeight - pickY) - halfHeight) / halfHeight;
        float[] rayRawPos = {0.0f, 0.0f, 0.0f, 1.0f};
        float tan_fovy_half = (float) Math.tan(Math.toRadians(90.0f) / 2.0d);
        float mNearHeight = 1.0f * tan_fovy_half;
        float[] rayRawDir = {unit_x * mNearHeight * ratio, unit_y * mNearHeight, -1.0f, 0.0f};
        float[] rayPos = new float[4];
        float[] rayDir = new float[4];
        float[] mInvModel = new float[16];
        Matrix.invertM(mInvModel, 0, mVMatrix, 0);
        Matrix.multiplyMV(rayPos, 0, mInvModel, 0, rayRawPos, 0);
        Matrix.multiplyMV(rayDir, 0, mInvModel, 0, rayRawDir, 0);
        return new Ray(new Vector3f(rayPos[0], rayPos[1], rayPos[2]), new Vector3f(rayDir[0], rayDir[1], rayDir[2]));
    }

    public int getSurfaceWidth() {
        return this.mWidth;
    }

    public int getSurfaceHeight() {
        return this.mHeight;
    }
}
