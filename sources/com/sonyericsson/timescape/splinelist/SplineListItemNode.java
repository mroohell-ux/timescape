package com.sonyericsson.timescape.splinelist;

import android.graphics.Bitmap;
import com.sonyericsson.timescape.ui.texture.TextureHandler;
import com.sonyericsson.ui3d.core.entity.Entity;
import com.sonyericsson.ui3d.core.mesh.AABoundingBox;
import com.sonyericsson.ui3d.core.mesh.Ray;
import com.sonyericsson.ui3d.core.node.Node;
import com.sonyericsson.ui3d.core.texture.MultiTexture;
import com.sonyericsson.ui3d.core.texture.Texture;

/* loaded from: classes.dex */
public class SplineListItemNode extends Node {
    private SplineListItemBehaviour behaviour;
    private boolean mBackgroundInvalidated;
    private boolean mContentInvalidated;
    private Bitmap mContentTextureBitmap;
    private boolean mHasProperBackgroundLoaded;
    private boolean mHasProperContentLoaded;
    private Ray mLastRay;
    private int mTextureSize;

    public SplineListItemNode(Node parent, int textureSize) {
        super(parent);
        this.mHasProperContentLoaded = false;
        this.mHasProperBackgroundLoaded = false;
        this.mContentInvalidated = false;
        this.mBackgroundInvalidated = false;
        this.mContentTextureBitmap = null;
        this.mTextureSize = textureSize;
        this.mEntity.setPickable(true);
    }

    public Node getBackgroundNode() {
        return get(0);
    }

    public Node getContentNode() {
        return get(1);
    }

    public Node getFrameNode() {
        return get(2);
    }

    public Bitmap getContentTextureBitmap() {
        if (this.mContentTextureBitmap == null) {
            try {
                this.mContentTextureBitmap = Bitmap.createBitmap(this.mTextureSize, this.mTextureSize, TextureHandler.TEXTURE_TYPE_TRANSPARENT);
            } catch (OutOfMemoryError e) {
            }
        }
        return this.mContentTextureBitmap;
    }

    private boolean setTextureForNode(Node node, Texture texture, int position) {
        Entity entity = null;
        MultiTexture multiTexture = null;
        if (node != null) {
            entity = node.getEntity();
        }
        if (entity != null) {
            multiTexture = entity.getMultiTexture();
        }
        if (multiTexture == null) {
            return false;
        }
        multiTexture.setTexture(texture, position);
        return true;
    }

    public void setContentTexture(Texture texture, boolean properTexture) {
        Node contentNode = getContentNode();
        this.mHasProperContentLoaded = false;
        if (contentNode != null && setTextureForNode(contentNode, texture, 0)) {
            this.mHasProperContentLoaded = properTexture;
        }
    }

    public void setBackgroundTexture(Texture texture, boolean properTexture) {
        Node bgNode = getBackgroundNode();
        this.mHasProperBackgroundLoaded = false;
        if (bgNode != null && setTextureForNode(bgNode, texture, 0)) {
            this.mHasProperBackgroundLoaded = properTexture;
        }
    }

    public void setBackgroundPreviewOverlayTexture(Texture texture) {
        Node bgNode = getBackgroundNode();
        if (bgNode != null) {
            setTextureForNode(bgNode, texture, 2);
        }
    }

    public void setIndex(int index) {
        if (this.behaviour == null) {
            this.behaviour = (SplineListItemBehaviour) getBehaviour();
        }
        this.behaviour.setIndex(index);
    }

    public void setContentInvalidated(boolean state) {
        this.mContentInvalidated = state;
        if (state) {
            this.mHasProperContentLoaded = false;
        }
    }

    public boolean hasInvalidatedContent() {
        return this.mContentInvalidated;
    }

    public void setBackgroundInvalidated(boolean state) {
        this.mBackgroundInvalidated = state;
        if (state) {
            this.mHasProperBackgroundLoaded = false;
        }
    }

    public boolean hasInvalidatedBackground() {
        return this.mBackgroundInvalidated;
    }

    public boolean hasProperContentLoaded() {
        return this.mHasProperContentLoaded;
    }

    public boolean hasProperBackgroundLoaded() {
        return this.mHasProperBackgroundLoaded;
    }

    public int getIndex() {
        if (this.behaviour == null) {
            this.behaviour = (SplineListItemBehaviour) getBehaviour();
        }
        return this.behaviour.getIndex();
    }

    @Override // com.sonyericsson.ui3d.core.node.Node
    public Node getNodesUnderRay(Ray ray) {
        if (this.mVisible && this.mEntity.isPickable()) {
            this.mLastRay = ray;
            float[] distance = new float[1];
            AABoundingBox bb = new AABoundingBox();
            bb.transform(getModelMatrixIncludingParents(), get(1).getEntity().getMesh().getBoundingBox());
            if (bb.intersects(ray, distance)) {
                return this;
            }
        }
        return null;
    }

    public boolean isCornerIntersected() {
        if (this.mVisible && this.mEntity.isPickable()) {
            float[] distance = new float[1];
            AABoundingBox cornerBox = new AABoundingBox();
            cornerBox.transform(getModelMatrixIncludingParents(), get(1).getEntity().getMesh().getCornerBoundingBox());
            if (cornerBox.intersects(this.mLastRay, distance)) {
                return true;
            }
        }
        return false;
    }

    public void setItemScrollOffset(float itemScrollOffset) {
    }

    public long getId() {
        if (this.behaviour == null) {
            this.behaviour = (SplineListItemBehaviour) getBehaviour();
        }
        return this.behaviour.getId();
    }
}
