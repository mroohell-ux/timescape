package com.sonyericsson.timescape.ui.welcome;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.AttributeSet;
import com.sonyericsson.timescape.splinelist.SplineListItemNode;
import com.sonyericsson.timescape.splinelist.behavior.WelcomeTileBehavior;
import com.sonyericsson.timescape.splinelist.factory.SplineListFactory;
import com.sonyericsson.timescape.ui.R;
import com.sonyericsson.ui3d.core.entity.Entity;
import com.sonyericsson.ui3d.core.math.Quaternion;
import com.sonyericsson.ui3d.core.math.Vector3f;
import com.sonyericsson.ui3d.core.node.Node;
import com.sonyericsson.ui3d.core.texture.TextureFactory;
import com.sonyericsson.ui3d.core.util.UI3DUtil;
import com.sonyericsson.ui3d.core.view.UI3DView;

/* loaded from: classes.dex */
public class WelcomeTileView extends UI3DView {
    private Context mContext;
    private Quaternion mDefaultTileOrientation;
    private Vector3f mDefaultTilePosition;
    private Node mRoot;
    private SplineListFactory mSplineListFactory;
    private SplineListItemNode mTileNode;
    private WelcomeTileBehavior mWelcomeTileBehaviour;

    public WelcomeTileView(Context context) throws NumberFormatException {
        super(context);
        this.mDefaultTileOrientation = new Quaternion().setFromAxisAngle(-((float) Math.toRadians(25.0d)), new Vector3f(1.0f, 0.0f, 0.0f));
        initializeWelcomeView(context);
    }

    public WelcomeTileView(Context context, AttributeSet attrs) throws NumberFormatException {
        super(context, attrs);
        this.mDefaultTileOrientation = new Quaternion().setFromAxisAngle(-((float) Math.toRadians(25.0d)), new Vector3f(1.0f, 0.0f, 0.0f));
        initializeWelcomeView(context);
    }

    private void initializeWelcomeView(Context context) throws NumberFormatException {
        this.mContext = context;
        this.mSplineListFactory = new SplineListFactory();
        float x = Float.parseFloat(getResources().getString(R.string.spline_welcome_tile_position_x));
        float y = Float.parseFloat(getResources().getString(R.string.spline_welcome_tile_position_y));
        float z = Float.parseFloat(getResources().getString(R.string.spline_welcome_tile_position_z));
        this.mDefaultTilePosition = new Vector3f(x, y, z);
    }

    @Override // com.sonyericsson.ui3d.core.view.UI3DView, com.sonyericsson.ui3d.core.engine.UI3DEngineListener
    public void willStartEngine() {
        super.willStartEngine();
    }

    @Override // com.sonyericsson.ui3d.core.view.UI3DView, com.sonyericsson.ui3d.core.engine.UI3DEngineListener
    public void hasStartedEngine() {
        get3DEngine().getRenderer().setClearColor(0.0f, 0.0f, 0.0f, 0.0f);
        if (this.mRoot == null) {
            super.hasStartedEngine();
            this.mRoot = new Node();
            Entity rootEntity = new Entity();
            rootEntity.setEnables(3042, 3024, 2929);
            rootEntity.setBlendFunc(770, 771);
            rootEntity.setDepthFunc(515);
            this.mRoot.setEntity(rootEntity);
            setRoot(this.mRoot);
            return;
        }
        if (this.mTileNode != null) {
            this.mTileNode.getBackgroundNode().getEntity().setShader(null);
            this.mTileNode.getContentNode().getEntity().setShader(null);
            this.mTileNode.getFrameNode().getEntity().setShader(null);
        }
    }

    public void pauseView() {
        onPause();
    }

    public void resumeView() {
        onResume();
        UI3DUtil.enableRedraw();
    }

    /* JADX WARN: Type inference failed for: r0v0, types: [com.sonyericsson.timescape.ui.welcome.WelcomeTileView$1] */
    @Override // com.sonyericsson.ui3d.core.view.UI3DView, com.sonyericsson.ui3d.core.engine.UI3DEngineListener
    public void afterFirstFrame() {
        new Thread() { // from class: com.sonyericsson.timescape.ui.welcome.WelcomeTileView.1
            @Override // java.lang.Thread, java.lang.Runnable
            public void run() {
                final Bitmap tileMaskBitmap = BitmapFactory.decodeResource(WelcomeTileView.this.mContext.getResources(), R.drawable.tile_mask);
                final Bitmap frameBitmap = BitmapFactory.decodeResource(WelcomeTileView.this.mContext.getResources(), R.drawable.ts_tile_frame);
                WelcomeTileView.this.queueEvent(new Runnable() { // from class: com.sonyericsson.timescape.ui.welcome.WelcomeTileView.1.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (WelcomeTileView.this.mTileNode != null) {
                            WelcomeTileView.this.mSplineListFactory.clearShadersAndTextures();
                            WelcomeTileView.this.mSplineListFactory.reinitializeTile(WelcomeTileView.this.mContext, WelcomeTileView.this.mTileNode, tileMaskBitmap, frameBitmap);
                            WelcomeTileView.this.mTileNode.getBackgroundNode().getEntity().getMultiTexture().setTexture(TextureFactory.createTextureFromeResource(WelcomeTileView.this.mContext.getResources(), R.drawable.welcome_tile), 0);
                            return;
                        }
                        WelcomeTileView.this.mTileNode = WelcomeTileView.this.mSplineListFactory.createWelcomeTile(WelcomeTileView.this.mContext, WelcomeTileView.this.getRoot(), 0.5f, tileMaskBitmap, frameBitmap);
                        WelcomeTileView.this.resetTile();
                        WelcomeTileView.this.mWelcomeTileBehaviour = new WelcomeTileBehavior(0.5f);
                        WelcomeTileView.this.mWelcomeTileBehaviour.setTarget(WelcomeTileView.this.mTileNode);
                        WelcomeTileView.this.mTileNode.setBehaviour(WelcomeTileView.this.mWelcomeTileBehaviour);
                        ((WelcomeActivity) WelcomeTileView.this.mContext).setWelcomeMsgVisible();
                    }
                });
            }
        }.start();
    }

    public void startAnimation() {
        UI3DUtil.updateTime();
        this.mWelcomeTileBehaviour.init();
    }

    public void resetTile() {
        this.mTileNode.setTranslation(this.mDefaultTilePosition);
        this.mTileNode.setRotation(this.mDefaultTileOrientation);
    }

    public WelcomeTileBehavior getTileBehaviour() {
        return this.mWelcomeTileBehaviour;
    }
}
