package com.sonyericsson.ui3d.core.texture;

import android.graphics.Bitmap;
import android.opengl.GLES20;
import com.sonyericsson.ui3d.core.util.UI3DUtil;

/* loaded from: classes.dex */
public class MultiTexture {
    private static final int MAX_NUM_OF_TEXTURES = 32;
    private static final String TAG = "MultiTexture";
    private int mMaxPosition = 0;
    private boolean mWaitingForTextures = false;
    private Texture[] mTextures = new Texture[MAX_NUM_OF_TEXTURES];
    private boolean[] mWaitingForTextureIDs = new boolean[MAX_NUM_OF_TEXTURES];

    public MultiTexture() {
        for (int i = 0; i < this.mWaitingForTextureIDs.length; i++) {
            this.mWaitingForTextureIDs[i] = false;
        }
    }

    public int getTextureID(int pos) {
        return this.mTextures[pos].getTextureID();
    }

    public Texture getTexture(int pos) {
        return this.mTextures[pos];
    }

    public Bitmap getBitmap(int pos) {
        return this.mTextures[pos].getBitmap();
    }

    public void setTexture(Texture texture, int position) {
        UI3DUtil.enableRedraw();
        this.mTextures[position] = texture;
        this.mWaitingForTextureIDs[position] = false;
        if (position > this.mMaxPosition) {
            this.mMaxPosition = position;
        } else if (texture == null && position == this.mMaxPosition) {
            int i = position;
            while (i >= 0 && this.mTextures[i] != null) {
                i--;
            }
            this.mMaxPosition = i;
        }
        if (this.mWaitingForTextures) {
            boolean allTexturesLoaded = true;
            for (int i2 = 0; i2 <= this.mMaxPosition && allTexturesLoaded; i2++) {
                if (this.mWaitingForTextureIDs[i2]) {
                    allTexturesLoaded = false;
                }
            }
            this.mWaitingForTextures = allTexturesLoaded ? false : true;
        }
    }

    public boolean waitingForTexturesToGetLoaded() {
        return this.mWaitingForTextures;
    }

    public void willNeedTexture(int position) {
        this.mWaitingForTextureIDs[position] = true;
        this.mWaitingForTextures = true;
    }

    public void texturize() {
        for (int i = 0; i <= this.mMaxPosition; i++) {
            if (this.mTextures[i] != null) {
                GLES20.glActiveTexture(33984 + i);
                GLES20.glBindTexture(3553, this.mTextures[i].getTextureID());
            }
        }
    }

    public void refreshTextures() {
        for (int i = 0; i <= this.mMaxPosition; i++) {
            if (this.mTextures[i] != null && this.mTextures[i].needsRefresh() && GLES20.glGetError() == 0) {
                this.mTextures[i].assignTextureId(false);
            }
        }
    }

    public boolean checkTextures() {
        boolean validTextures = !this.mWaitingForTextures;
        for (int i = 0; i <= this.mMaxPosition && validTextures; i++) {
            if (this.mTextures[i] != null && !GLES20.glIsTexture(this.mTextures[i].getTextureID())) {
                validTextures = false;
            }
        }
        return validTextures;
    }
}
