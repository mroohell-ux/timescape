package com.sonyericsson.timescape.splinelist.factory;

import android.content.Context;
import android.graphics.Bitmap;
import android.view.Display;
import android.view.WindowManager;
import com.sonyericsson.timescape.SplineActivityBundle;
import com.sonyericsson.timescape.splinelist.SplineListCursorAdapter;
import com.sonyericsson.timescape.splinelist.SplineListItemFactory;
import com.sonyericsson.timescape.splinelist.SplineListItemNode;
import com.sonyericsson.timescape.splinelist.SplineListNode;
import com.sonyericsson.timescape.splinelist.behavior.ListBehaviourCommon;
import com.sonyericsson.timescape.splinelist.behavior.SplineStateBehaviour;
import com.sonyericsson.timescape.splinelist.behavior.TileNodeBehaviour;
import com.sonyericsson.timescape.splinelist.shader.SplineShaderFactory;
import com.sonyericsson.timescape.ui.R;
import com.sonyericsson.ui3d.core.animation.Tween;
import com.sonyericsson.ui3d.core.easing.Quad;
import com.sonyericsson.ui3d.core.entity.Entity;
import com.sonyericsson.ui3d.core.mesh.FrameMesh;
import com.sonyericsson.ui3d.core.mesh.Mesh;
import com.sonyericsson.ui3d.core.mesh.Plane;
import com.sonyericsson.ui3d.core.node.Node;
import com.sonyericsson.ui3d.core.shader.Shader;
import com.sonyericsson.ui3d.core.texture.MultiTexture;
import com.sonyericsson.ui3d.core.texture.Texture;
import com.sonyericsson.ui3d.core.texture.TextureFactory;
import com.sonyericsson.ui3d.core.util.UI3DUtil;
import java.util.ArrayList;
import java.util.MissingResourceException;

/* loaded from: classes.dex */
public class SplineListFactory implements SplineListItemFactory {
    private static final int NOT_INITIATED = -1;
    private Shader mContentShader;
    private Shader mFrameShader;
    private Texture mFrameTexture;
    private Shader mTileShader;
    private Texture mTileTextureMask;
    private float mTileWidth = -1.0f;
    private float mTileHeight = -1.0f;
    private float mTileEdgeThickness = -1.0f;
    private int mTileTextureWidth = -1;
    private int mRotation = -1;

    public Node createList(Context context, Node parent, SplineListNode splineListNode, SplineListCursorAdapter mAdapter, Bitmap tileMask, Bitmap frame, SplineActivityBundle.GLBundle glBundle) {
        clearShadersAndTextures();
        Display disp = ((WindowManager) context.getSystemService("window")).getDefaultDisplay();
        if (disp != null) {
            this.mRotation = disp.getRotation();
        } else {
            this.mRotation = 0;
        }
        if (splineListNode == null) {
            boolean startInPreviewMode = false;
            if (glBundle != null) {
                startInPreviewMode = glBundle.mPreviewMode;
            }
            SplineListNode splineListNode2 = new SplineListNode(context, this, parent, this.mRotation, startInPreviewMode);
            ListBehaviourCommon listBehaviourCommon = new ListBehaviourCommon(context, this.mRotation);
            listBehaviourCommon.setTarget(splineListNode2);
            splineListNode2.setBehaviour(listBehaviourCommon);
            splineListNode2.setScrollToAnimation(new Tween(new Quad()));
            splineListNode2.setSplineCursorAdapter(mAdapter);
            splineListNode2.createSplineItems(tileMask, frame, glBundle);
            return splineListNode2;
        }
        splineListNode.reinitializeSplineItems(tileMask, frame);
        return splineListNode;
    }

    public void clearShadersInList(SplineListNode splineListNode) {
        ArrayList<Node> listItems = splineListNode.getChildren();
        int size = listItems.size();
        for (int i = 0; i < size; i++) {
            SplineListItemNode tmpSplineListItemNode = (SplineListItemNode) listItems.get(i);
            tmpSplineListItemNode.getBackgroundNode().getEntity().setShader(null);
            tmpSplineListItemNode.getContentNode().getEntity().setShader(null);
            tmpSplineListItemNode.getFrameNode().getEntity().setShader(null);
        }
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListItemFactory
    public SplineListItemNode createTile(Context context, Node parent, float offset, Bitmap tileMaskBitmap, Bitmap frameBitmap) throws MissingResourceException {
        String currentLanguage = context.getResources().getConfiguration().locale.getISO3Language();
        createShadersAndTextures(context, tileMaskBitmap, frameBitmap);
        if (this.mTileWidth == -1.0f || this.mTileHeight == -1.0f) {
            this.mTileWidth = Float.parseFloat(context.getResources().getString(R.string.spline_tile_width));
            this.mTileHeight = Float.parseFloat(context.getResources().getString(R.string.spline_tile_height));
            this.mTileEdgeThickness = Float.parseFloat(context.getResources().getString(R.string.spline_tile_edge_thickness));
            this.mTileTextureWidth = context.getResources().getInteger(R.integer.spline_tile_texture_width);
        }
        SplineListItemNode splineListItemNode = new SplineListItemNode(parent, this.mTileTextureWidth);
        SplineStateBehaviour splineStateBehaviour = new SplineStateBehaviour(offset);
        splineStateBehaviour.setTarget(splineListItemNode);
        splineListItemNode.setBehaviour(splineStateBehaviour);
        Node node = new Node(splineListItemNode);
        Entity bgEntity = new Entity();
        bgEntity.setEnables(3042, 3024, 2929);
        bgEntity.setBlendFunc(770, 771);
        bgEntity.setDepthFunc(515);
        bgEntity.setType(2);
        bgEntity.setMesh(createTilePlane(context, this.mTileWidth, this.mTileHeight));
        bgEntity.setShader(this.mTileShader);
        MultiTexture tileTexture = new MultiTexture();
        tileTexture.willNeedTexture(0);
        tileTexture.willNeedTexture(1);
        tileTexture.willNeedTexture(2);
        bgEntity.setMultiTexture(tileTexture);
        bgEntity.getMultiTexture().setTexture(this.mTileTextureMask, 1);
        bgEntity.setPickable(true);
        node.setEntity(bgEntity);
        TileNodeBehaviour tileNodeBehaviour = new TileNodeBehaviour(true, context);
        tileNodeBehaviour.setTarget(node);
        node.setBehaviour(tileNodeBehaviour);
        Node node2 = new Node(splineListItemNode);
        Entity contentEntity = new Entity();
        contentEntity.setEnables(3042, 3024, 2929);
        contentEntity.setBlendFunc(770, 771);
        contentEntity.setDepthFunc(515);
        contentEntity.setType(1);
        if (currentLanguage.equals("ara") || currentLanguage.equals("heb") || currentLanguage.equals("fas")) {
            contentEntity.setMesh(createTileContentPlane(this.mTileWidth, this.mTileHeight, true));
        } else {
            contentEntity.setMesh(createTileContentPlane(this.mTileWidth, this.mTileHeight));
        }
        contentEntity.setShader(this.mContentShader);
        MultiTexture contentTexture = new MultiTexture();
        contentTexture.willNeedTexture(0);
        contentEntity.setMultiTexture(contentTexture);
        contentEntity.setPickable(false);
        TileNodeBehaviour tileNodeBehaviour2 = new TileNodeBehaviour(false, context);
        tileNodeBehaviour2.setTarget(node2);
        node2.setBehaviour(tileNodeBehaviour2);
        node2.setEntity(contentEntity);
        Node node3 = new Node(splineListItemNode);
        Entity frameEntity = new Entity();
        frameEntity.setEnables(3042, 3024, 2929);
        frameEntity.setBlendFunc(770, 771);
        frameEntity.setDepthFunc(515);
        frameEntity.setType(3);
        frameEntity.setMesh(new FrameMesh(this.mTileWidth, this.mTileHeight, this.mTileEdgeThickness));
        frameEntity.setShader(this.mFrameShader);
        MultiTexture frameTexture = new MultiTexture();
        frameTexture.willNeedTexture(0);
        frameEntity.setMultiTexture(frameTexture);
        frameEntity.getMultiTexture().setTexture(this.mFrameTexture, 0);
        frameEntity.setPickable(false);
        TileNodeBehaviour tileNodeBehaviour3 = new TileNodeBehaviour(true, context);
        tileNodeBehaviour3.setTarget(node3);
        node3.setBehaviour(tileNodeBehaviour3);
        node3.setEntity(frameEntity);
        return splineListItemNode;
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListItemFactory
    public void reinitializeTile(Context context, SplineListItemNode tileNode, Bitmap tileMaskBitmap, Bitmap frameBitmap) {
        createShadersAndTextures(context, tileMaskBitmap, frameBitmap);
        Entity bgEntity = tileNode.getBackgroundNode().getEntity();
        bgEntity.setShader(this.mTileShader);
        MultiTexture tileTexture = new MultiTexture();
        tileTexture.willNeedTexture(0);
        tileTexture.willNeedTexture(1);
        tileTexture.willNeedTexture(2);
        bgEntity.setMultiTexture(tileTexture);
        bgEntity.getMultiTexture().setTexture(this.mTileTextureMask, 1);
        Entity contentEntity = tileNode.getContentNode().getEntity();
        contentEntity.setShader(this.mContentShader);
        MultiTexture contentTexture = new MultiTexture();
        contentTexture.willNeedTexture(0);
        contentEntity.setMultiTexture(contentTexture);
        Entity frameEntity = tileNode.getFrameNode().getEntity();
        frameEntity.setShader(this.mFrameShader);
        MultiTexture frameTexture = new MultiTexture();
        frameTexture.willNeedTexture(0);
        frameEntity.setMultiTexture(frameTexture);
        frameEntity.getMultiTexture().setTexture(this.mFrameTexture, 0);
    }

    public void clearShadersAndTextures() {
        this.mTileTextureMask = null;
        this.mFrameTexture = null;
        this.mTileShader = null;
        this.mContentShader = null;
        this.mFrameShader = null;
    }

    private void createShadersAndTextures(Context context, Bitmap tileMaskBitmap, Bitmap frameBitmap) {
        if (this.mTileTextureMask == null) {
            this.mTileTextureMask = TextureFactory.createTextureFromBitmap(tileMaskBitmap, false);
        }
        if (this.mFrameTexture == null) {
            this.mFrameTexture = TextureFactory.createTextureFromBitmap(frameBitmap, true);
        }
        if (this.mTileShader == null) {
            this.mTileShader = SplineShaderFactory.createTileShader(context.getResources());
        }
        if (this.mContentShader == null) {
            this.mContentShader = SplineShaderFactory.createContentShader(context.getResources(), this.mRotation);
        }
        if (this.mFrameShader == null) {
            this.mFrameShader = SplineShaderFactory.createFrameShader(context.getResources());
        }
    }

    private static Mesh createTileContentPlane(float width, float height) {
        return new Plane(width, height);
    }

    private static Mesh createTileContentPlane(float width, float height, boolean cornerBoxInLeftCorner) {
        return new Plane(width, height, cornerBoxInLeftCorner);
    }

    private Mesh createTilePlane(Context context, float width, float height) {
        Mesh plane = new Plane(width, height);
        SplineStateBehaviour.initializeUVCoords(context);
        plane.setTextureCoords1Data(SplineStateBehaviour.NORMAL_TILE_BACKGROUND_UV_COORDS);
        plane.setTextureCoords2Data(SplineStateBehaviour.DEFAULT_TILE_PREVIEW_OVERLAY_UV_COORDS);
        return plane;
    }

    private Mesh createWelcomeTilePlane(float width, float height) {
        Mesh plane = new Plane(width, height);
        plane.setTextureCoords1Data(UI3DUtil.generatePlaneTextureCoordinates(0.3125f, 0.125f, 0.625f, 0.375f, null));
        plane.setTextureCoords2Data(SplineStateBehaviour.DEFAULT_TILE_PREVIEW_OVERLAY_UV_COORDS);
        return plane;
    }

    public SplineListItemNode createWelcomeTile(Context context, Node parent, float offset, Bitmap tileMaskBitmap, Bitmap frameBitmap) {
        this.mTileTextureMask = TextureFactory.createTextureFromBitmap(tileMaskBitmap, false);
        this.mFrameTexture = TextureFactory.createTextureFromBitmap(frameBitmap, true);
        this.mTileShader = SplineShaderFactory.createTileShader(context.getResources());
        this.mContentShader = SplineShaderFactory.createContentShader(context.getResources(), this.mRotation);
        this.mFrameShader = SplineShaderFactory.createFrameShader(context.getResources());
        if (this.mTileWidth == -1.0f || this.mTileHeight == -1.0f) {
            this.mTileWidth = Float.parseFloat(context.getResources().getString(R.string.spline_tile_width));
            this.mTileHeight = Float.parseFloat(context.getResources().getString(R.string.spline_tile_height));
            this.mTileEdgeThickness = Float.parseFloat(context.getResources().getString(R.string.spline_tile_edge_thickness));
            this.mTileTextureWidth = context.getResources().getInteger(R.integer.spline_tile_texture_width);
        }
        SplineListItemNode splineListItemNode = new SplineListItemNode(parent, this.mTileTextureWidth);
        SplineStateBehaviour splineStateBehaviour = new SplineStateBehaviour(offset);
        splineStateBehaviour.setTarget(splineListItemNode);
        splineListItemNode.setBehaviour(splineStateBehaviour);
        Node node = new Node(splineListItemNode);
        Entity bgEntity = new Entity();
        bgEntity.setEnables(3042, 3024, 2929);
        bgEntity.setBlendFunc(770, 771);
        bgEntity.setDepthFunc(515);
        bgEntity.setType(2);
        bgEntity.setMesh(createWelcomeTilePlane(this.mTileWidth, this.mTileHeight));
        bgEntity.setShader(this.mTileShader);
        MultiTexture tileTexture = new MultiTexture();
        tileTexture.willNeedTexture(0);
        tileTexture.willNeedTexture(1);
        tileTexture.willNeedTexture(2);
        bgEntity.setMultiTexture(tileTexture);
        bgEntity.getMultiTexture().setTexture(TextureFactory.createTextureFromeResource(context.getResources(), R.drawable.welcome_tile), 0);
        bgEntity.getMultiTexture().setTexture(this.mTileTextureMask, 1);
        TileNodeBehaviour tileNodeBehaviour = new TileNodeBehaviour(true, context);
        tileNodeBehaviour.setTarget(node);
        node.setBehaviour(tileNodeBehaviour);
        bgEntity.setPickable(true);
        node.setEntity(bgEntity);
        Node node2 = new Node(splineListItemNode);
        Entity contentEntity = new Entity();
        contentEntity.setEnables(3042, 3024, 2929);
        contentEntity.setBlendFunc(770, 771);
        contentEntity.setDepthFunc(515);
        contentEntity.setType(1);
        contentEntity.setMesh(createTileContentPlane(this.mTileWidth, this.mTileHeight));
        contentEntity.setShader(this.mContentShader);
        MultiTexture contentTexture = new MultiTexture();
        contentTexture.willNeedTexture(0);
        contentEntity.setMultiTexture(contentTexture);
        contentEntity.setPickable(false);
        TileNodeBehaviour tileNodeBehaviour2 = new TileNodeBehaviour(false, context);
        tileNodeBehaviour2.setTarget(node2);
        node2.setBehaviour(tileNodeBehaviour2);
        node2.setEntity(contentEntity);
        Node node3 = new Node(splineListItemNode);
        Entity frameEntity = new Entity();
        frameEntity.setEnables(3042, 3024, 2929);
        frameEntity.setBlendFunc(770, 771);
        frameEntity.setDepthFunc(515);
        frameEntity.setType(3);
        frameEntity.setMesh(new FrameMesh(this.mTileWidth, this.mTileHeight, this.mTileEdgeThickness));
        frameEntity.setShader(this.mFrameShader);
        MultiTexture frameTexture = new MultiTexture();
        frameTexture.willNeedTexture(0);
        frameEntity.setMultiTexture(frameTexture);
        frameEntity.getMultiTexture().setTexture(this.mFrameTexture, 0);
        frameEntity.setPickable(false);
        TileNodeBehaviour tileNodeBehaviour3 = new TileNodeBehaviour(true, context);
        tileNodeBehaviour3.setTarget(node3);
        node3.setBehaviour(tileNodeBehaviour3);
        node3.setEntity(frameEntity);
        return splineListItemNode;
    }
}
