package com.sonyericsson.timescape.splinelist.behavior;

import android.graphics.Bitmap;
import com.sonyericsson.ui3d.core.animation.Tween;
import com.sonyericsson.ui3d.core.behaviour.BehaviourCommon;
import com.sonyericsson.ui3d.core.easing.Cubic;
import com.sonyericsson.ui3d.core.texture.MultiTexture;
import com.sonyericsson.ui3d.core.texture.Texture;
import com.sonyericsson.ui3d.core.texture.TextureFactory;

/* loaded from: classes.dex */
public class BackgroundNodeBehaviour extends BehaviourCommon {
    private static final int DURATION = 8000;
    private static final int DURATION_STEP = 200;
    private static final int STATE_ANIMATING = 1;
    private static final int STATE_FINISHED = 2;
    private static final int STATE_UNINITIALIZED = 0;
    private static final float X_INCREMENT = 0.1f;
    private int mBackgroundResourceId;
    private Bitmap mNewBitmap;
    private float mXCoord = 1.0f;
    private int mState = 0;
    Tween textureCoordTween = new Tween(new Cubic());
    float[] mTextCoord = {0.0f, 0.0f, 0.0f, 1.0f, 0.0f, 1.0f, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f, 0.0f};

    @Override // com.sonyericsson.ui3d.core.behaviour.BehaviourCommon, com.sonyericsson.ui3d.core.node.Behaviour
    public void behave(long deltaTime) {
        MultiTexture multiTexture;
        if (this.mNewBitmap != null && (multiTexture = this.mTarget.getEntity().getMultiTexture()) != null) {
            Texture oldTexture = multiTexture.getTexture(0);
            Texture newTexture = TextureFactory.createTextureFromBitmap(this.mNewBitmap, false);
            newTexture.setResourceId(this.mBackgroundResourceId);
            if (newTexture != null) {
                multiTexture.setTexture(newTexture, 0);
                this.mNewBitmap = null;
                TextureFactory.deleteTexture(oldTexture);
            }
        }
        if (this.textureCoordTween.isDone()) {
            this.mState = 2;
            return;
        }
        if (this.mState == 1) {
            this.textureCoordTween.update(200L);
            this.mXCoord = this.textureCoordTween.getValue();
            if (this.mXCoord > 1.0f) {
                this.mXCoord -= 1.0f;
            }
            if (this.mXCoord < 0.0f) {
                this.mXCoord += 1.0f;
            }
            this.mTextCoord[0] = this.mXCoord - 1.0f;
            this.mTextCoord[2] = this.mXCoord - 1.0f;
            this.mTextCoord[6] = this.mXCoord - 1.0f;
            this.mTextCoord[4] = this.mXCoord;
            this.mTextCoord[8] = this.mXCoord;
            this.mTextCoord[10] = this.mXCoord;
            this.mTarget.getEntity().getMesh().setTextureCoords1Data(this.mTextCoord);
        }
    }

    public void move(int direction) {
        float endValue;
        if (direction == 1) {
            endValue = this.mXCoord + X_INCREMENT;
        } else {
            endValue = this.mXCoord - X_INCREMENT;
        }
        this.textureCoordTween.initialize(this.mXCoord, endValue, 8000L, 1);
        this.mState = 1;
    }

    @Override // com.sonyericsson.ui3d.core.behaviour.BehaviourCommon, com.sonyericsson.ui3d.core.node.Behaviour
    public boolean active() {
        return this.mState != 2;
    }

    public void setNewBackground(Bitmap bitmap, int resourceId) {
        this.mNewBitmap = bitmap;
        this.mBackgroundResourceId = resourceId;
    }
}
