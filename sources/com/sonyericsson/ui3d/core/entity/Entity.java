package com.sonyericsson.ui3d.core.entity;

import android.opengl.GLES20;
import com.sonyericsson.ui3d.core.camera.Camera;
import com.sonyericsson.ui3d.core.mesh.AABoundingBox;
import com.sonyericsson.ui3d.core.mesh.Mesh;
import com.sonyericsson.ui3d.core.node.Node;
import com.sonyericsson.ui3d.core.shader.Shader;
import com.sonyericsson.ui3d.core.texture.MultiTexture;
import com.sonyericsson.ui3d.core.util.GLES20Ext;

/* loaded from: classes.dex */
public class Entity {
    private AABoundingBox mBoundingBox;
    private int mDFactor;
    private Mesh mMesh;
    private MultiTexture mMultiTexture;
    private Node mOwner;
    private int mSFactor;
    private Shader mShader;
    private int mType = 1;
    private boolean mOrthog = false;
    private int[] mEnables = new int[0];
    private int[] mDisables = new int[0];
    private boolean mPickable = false;
    private int mDepthFunc = 515;

    public void render(Camera camera, long deltaTime) {
        if (this.mMultiTexture == null || !this.mMultiTexture.waitingForTexturesToGetLoaded()) {
            int length = this.mEnables.length;
            for (int i = 0; i < length; i++) {
                GLES20Ext.glEnable(this.mEnables[i]);
            }
            GLES20Ext.glBlendFunc(770, 771);
            GLES20Ext.glDepthFunc(this.mDepthFunc);
            int length2 = this.mDisables.length;
            for (int i2 = 0; i2 < length2; i2++) {
                GLES20Ext.glDisable(this.mDisables[i2]);
            }
            if (this.mMesh != null) {
                if (this.mMesh != null) {
                    this.mMesh.reset();
                }
                if (this.mShader != null) {
                    this.mShader.shaderize(this);
                }
                boolean validTextures = true;
                if (this.mMultiTexture != null) {
                    this.mMultiTexture.refreshTextures();
                    if (this.mMultiTexture.checkTextures()) {
                        this.mMultiTexture.texturize();
                    } else {
                        validTextures = false;
                    }
                }
                if (this.mShader != null && validTextures) {
                    camera.setOrthogonalProjection(this.mOrthog);
                    this.mShader.setShaderParameters(this.mOwner);
                    this.mOwner.getTranslation().set(this.mOwner.getTranslation());
                    this.mOwner.getScale().set(this.mOwner.getScale());
                    this.mOwner.getRotation().set(this.mOwner.getRotation());
                    float[] mMVPMatrix = camera.getMVPMatrix(this.mOwner.getModelMatrixIncludingParents());
                    GLES20.glUniformMatrix4fv(this.mShader.getUMVPMatrixHandle(), 1, false, mMVPMatrix, 0);
                    GLES20.glDrawArrays(this.mMesh.getPrimiviteType(), 0, this.mMesh.getCount());
                }
            }
        }
    }

    public void reinitialize() {
    }

    public void setMesh(Mesh mMesh) {
        this.mMesh = mMesh;
    }

    public Mesh getMesh() {
        return this.mMesh;
    }

    public void setType(int mType) {
        this.mType = mType;
    }

    public int getType() {
        return this.mType;
    }

    public void setShader(Shader mShader) {
        this.mShader = mShader;
    }

    public Shader getShader() {
        return this.mShader;
    }

    public void setMultiTexture(MultiTexture mMultiTexture) {
        this.mMultiTexture = mMultiTexture;
    }

    public MultiTexture getMultiTexture() {
        return this.mMultiTexture;
    }

    public void setOrthogonalProjection(boolean mOrthog) {
        this.mOrthog = mOrthog;
    }

    public boolean isOrthogonalProjection() {
        return this.mOrthog;
    }

    public void setPickable(boolean mIsPickable) {
        this.mPickable = mIsPickable;
    }

    public boolean isPickable() {
        return this.mPickable;
    }

    public void setEnables(int... mEnables) {
        this.mEnables = mEnables;
    }

    public int[] getEnables() {
        return this.mEnables;
    }

    public void setDisables(int... mDisables) {
        this.mDisables = mDisables;
    }

    public int[] getDisables() {
        return this.mDisables;
    }

    public void setSFactor(int mSFactor) {
        this.mSFactor = mSFactor;
    }

    public int getSFactor() {
        return this.mSFactor;
    }

    public void setDFactor(int mDFactor) {
        this.mDFactor = mDFactor;
    }

    public int getDFactor() {
        return this.mDFactor;
    }

    public void setDepthFunc(int depthFunc) {
        this.mDepthFunc = depthFunc;
    }

    public int getDepthFunc() {
        return this.mDepthFunc;
    }

    public void setBlendFunc(int sFactor, int dFactor) {
        setSFactor(sFactor);
        setDFactor(dFactor);
    }

    public void setBoundingBox(AABoundingBox mBoundingBox) {
        this.mBoundingBox = mBoundingBox;
    }

    public AABoundingBox getBoundingBox() {
        return this.mBoundingBox;
    }

    public void setOwner(Node mOwner) {
        this.mOwner = mOwner;
    }

    public Node getOwner() {
        return this.mOwner;
    }
}
