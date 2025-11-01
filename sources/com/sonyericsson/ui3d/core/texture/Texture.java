package com.sonyericsson.ui3d.core.texture;

import android.graphics.Bitmap;
import android.opengl.GLES20;
import android.opengl.GLUtils;
import com.sonyericsson.ui3d.core.util.UI3DUtil;

/* loaded from: classes.dex */
public class Texture {
    private static final String TAG = "Texture";
    private Bitmap mBitmap;
    private String mKey;
    private long mLastAccess;
    private int mTextureID;
    private boolean mNeedsRefresh = true;
    private int mWrapS = 33071;
    private int mWrapT = 33071;
    private Object mCustomData = null;
    private int mResourceId = 0;

    public Texture(int textureID) {
        this.mTextureID = -1;
        this.mTextureID = textureID;
    }

    public int getTextureID() {
        return this.mTextureID;
    }

    public boolean needsRefresh() {
        return this.mNeedsRefresh;
    }

    public void setBitmap(Bitmap bitmap) {
        this.mBitmap = bitmap;
    }

    public void recycleBitmap() {
        this.mBitmap.recycle();
        this.mBitmap = null;
    }

    public Bitmap getBitmap() {
        return this.mBitmap;
    }

    public void setWrapS(int wrapS) {
        this.mWrapS = wrapS;
    }

    public void setWrapT(int wrapT) {
        this.mWrapT = wrapT;
    }

    public int getWrapS() {
        return this.mWrapS;
    }

    public int getWrapT() {
        return this.mWrapT;
    }

    public void delete() {
        int[] textureIds = {this.mTextureID};
        if (GLES20.glIsTexture(textureIds[0])) {
            UI3DUtil.glDeleteTexturesTraced(1, textureIds, 0);
        }
    }

    public void assignTextureId(boolean recycleBitmap) {
        if (this.mBitmap != null && this.mNeedsRefresh) {
            int[] textures = new int[1];
            if (UI3DUtil.glGenTexturesTraced(1, textures, 0)) {
                UI3DUtil.checkGlError(TAG, "genTextures");
                int textureId = textures[0];
                GLES20.glBindTexture(3553, textureId);
                if (GLES20.glGetError() == 0) {
                    GLES20.glTexParameterf(3553, 10241, 9729.0f);
                    UI3DUtil.checkGlError(TAG, "texParameterf");
                    GLES20.glTexParameterf(3553, 10240, 9729.0f);
                    UI3DUtil.checkGlError(TAG, "texParameterf");
                    GLES20.glTexParameteri(3553, 10242, getWrapS());
                    UI3DUtil.checkGlError(TAG, "texParameteri");
                    GLES20.glTexParameteri(3553, 10243, getWrapT());
                    UI3DUtil.checkGlError(TAG, "texParameteri");
                    GLUtils.texImage2D(3553, 0, this.mBitmap, 0);
                    if (GLES20.glGetError() == 0) {
                        if (recycleBitmap) {
                            recycleBitmap();
                        } else {
                            this.mBitmap = null;
                        }
                        this.mTextureID = textureId;
                        this.mNeedsRefresh = false;
                        return;
                    }
                    UI3DUtil.glDeleteTexturesTraced(1, textures, 0);
                    return;
                }
                UI3DUtil.glDeleteTexturesTraced(1, textures, 0);
            }
        }
    }

    public String getKey() {
        return this.mKey;
    }

    public void setKey(String textureURL) {
        this.mKey = textureURL;
    }

    public void setLastAccess(long lastAccess) {
        this.mLastAccess = lastAccess;
    }

    public long getLastAccess() {
        return this.mLastAccess;
    }

    public void texturize() {
        GLES20.glActiveTexture(33984);
        GLES20.glBindTexture(3553, getTextureID());
    }

    public void setCustomData(Object customData) {
        this.mCustomData = customData;
    }

    public Object getCustomData() {
        return this.mCustomData;
    }

    public int getResourceId() {
        return this.mResourceId;
    }

    public void setResourceId(int resourceId) {
        this.mResourceId = resourceId;
    }
}
