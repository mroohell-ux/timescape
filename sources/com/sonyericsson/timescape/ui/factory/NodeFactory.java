package com.sonyericsson.timescape.ui.factory;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import com.sonyericsson.timescape.splinelist.behavior.BackgroundNodeBehaviour;
import com.sonyericsson.timescape.ui.shader.TimeScapeShaderFactory;
import com.sonyericsson.timescape.ui.texture.TextureHandler;
import com.sonyericsson.timescape.ui.util.BackgroundResourcesManager;
import com.sonyericsson.ui3d.core.camera.Camera;
import com.sonyericsson.ui3d.core.engine.UI3DEngine;
import com.sonyericsson.ui3d.core.entity.Entity;
import com.sonyericsson.ui3d.core.mesh.Plane;
import com.sonyericsson.ui3d.core.node.Node;
import com.sonyericsson.ui3d.core.shader.Shader;
import com.sonyericsson.ui3d.core.texture.MultiTexture;
import com.sonyericsson.ui3d.core.texture.TextureFactory;

/* loaded from: classes.dex */
public class NodeFactory {
    public static final int NODE_TYPE_BACKGROUND = 0;
    public static final int NODE_TYPE_CONTENT = 1;
    public static final int NODE_TYPE_FRAME = 3;
    public static final int NODE_TYPE_TILE = 2;
    private static Shader mBackgroundShader;
    private static Bitmap sBackgroundLandscapeBitmap;
    private static Bitmap sBackgroundPortraitBitmap;
    private static BackgroundResourcesManager sBackgroundResourcesManager = new BackgroundResourcesManager();
    private static int sBackgroundResourceId = -1;

    public static Node createBackground(Context context, Node parentNode, Node backgroundNode) {
        mBackgroundShader = TimeScapeShaderFactory.createBackgroundShader(context.getResources());
        if (backgroundNode == null) {
            int orientation = context.getResources().getConfiguration().orientation;
            Node node = new Node(parentNode);
            Entity entity = new Entity();
            entity.setEnables(3042, 3024, 2929);
            entity.setBlendFunc(770, 771);
            entity.setDepthFunc(515);
            entity.setOrthogonalProjection(true);
            entity.setType(0);
            Camera camera = UI3DEngine.getSharedObject().getCamera();
            entity.setMesh(new Plane(1.0f, camera.getSurfaceWidth() / camera.getSurfaceHeight()));
            entity.setShader(mBackgroundShader);
            entity.setMultiTexture(new MultiTexture());
            setBackgroundTexture(context, entity);
            entity.setDisables(2929);
            node.setEntity(entity);
            if (orientation != 2) {
                BackgroundNodeBehaviour backgroundNodeBehaviour = new BackgroundNodeBehaviour();
                backgroundNodeBehaviour.setTarget(node);
                node.setBehaviour(backgroundNodeBehaviour);
                return node;
            }
            return node;
        }
        Entity entity2 = backgroundNode.getEntity();
        setBackgroundTexture(context, entity2);
        entity2.setShader(mBackgroundShader);
        return backgroundNode;
    }

    private static void setBackgroundTexture(Context context, Entity entity) {
        Bitmap tmpBackgroundBitmap;
        Resources resources = context.getResources();
        Configuration configuration = resources.getConfiguration();
        int tmpBackgroundResourceId = sBackgroundResourcesManager.getBackgroundResourceId(configuration);
        int i = configuration.orientation;
        if (tmpBackgroundResourceId != sBackgroundResourceId) {
            sBackgroundLandscapeBitmap = null;
            sBackgroundPortraitBitmap = null;
        }
        if (configuration.orientation == 2) {
            if (sBackgroundLandscapeBitmap == null) {
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inPreferredConfig = TextureHandler.TEXTURE_TYPE_NON_TRANSPARENT;
                sBackgroundLandscapeBitmap = BitmapFactory.decodeResource(resources, tmpBackgroundResourceId, options);
            }
            tmpBackgroundBitmap = sBackgroundLandscapeBitmap;
        } else {
            if (sBackgroundPortraitBitmap == null) {
                BitmapFactory.Options options2 = new BitmapFactory.Options();
                options2.inPreferredConfig = TextureHandler.TEXTURE_TYPE_NON_TRANSPARENT;
                sBackgroundPortraitBitmap = BitmapFactory.decodeResource(resources, tmpBackgroundResourceId, options2);
            }
            tmpBackgroundBitmap = sBackgroundPortraitBitmap;
        }
        if (tmpBackgroundBitmap != null) {
            entity.getMultiTexture().setTexture(TextureFactory.createTextureFromBitmap(tmpBackgroundBitmap, false), 0);
        }
        sBackgroundResourceId = tmpBackgroundResourceId;
    }
}
