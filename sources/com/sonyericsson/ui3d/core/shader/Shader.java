package com.sonyericsson.ui3d.core.shader;

import android.content.res.Resources;
import com.sonyericsson.ui3d.core.entity.Entity;
import com.sonyericsson.ui3d.core.node.Node;
import java.util.HashMap;

/* loaded from: classes.dex */
public abstract class Shader {
    public static final String HANDLE_A_NORMAL = "aNormal";
    public static final String HANDLE_A_POSITION = "aPosition";
    public static final String HANDLE_A_TEXTURE_COORDS1 = "aTextureCoord";
    public static final String HANDLE_A_TEXTURE_COORDS2 = "aTextureCoord2";
    public static final String HANDLE_LIGHT_AMBIENT = "uLightAmbient";
    public static final String HANDLE_LIGHT_DIFFUSE = "uLightDiffuse";
    public static final String HANDLE_LIGHT_DIRECTION = "uLightDirection";
    public static final String HANDLE_LIGHT_SPECULAR = "uLightSpecular";
    public static final String HANDLE_PROGRAM = "HANDLE_PROGRAM";
    public static final String HANDLE_S_TEXTURE = "sTexture";
    public static final String HANDLE_S_TEXTURE_2 = "sTexture2";
    public static final String HANDLE_S_TEXTURE_3 = "sTexture3";
    public static final String HANDLE_UMVP_MATRIX = "uMVPMatrix";
    public static final String HANDLE_U_SELECTED = "uSelected";
    public static final String HANDLE_U_TILE_EDGE_GLOW = "uTileEdgeGlow";
    public static final String HANDLE_U_TILE_EXPANSION_FACTOR = "uTileExpansionFactor";
    public static final String HANDLE_U_TILE_EXPANSION_FACTOR_POW = "uTileExpansionFactorPow";
    public static final String HANDLE_U_TILE_EXPANSION_FADE_AWAY_BEGIN = "uTileExpansionFadeAwayBegin";
    public static final String HANDLE_U_TILE_EXPANSION_INTERVAL_BEGIN = "uTileExpansionIntervalBegin";
    public static final String HANDLE_U_TILE_EXPANSION_START_OFFSET = "uTileExpansionStartOffset";
    public static final String HANDLE_U_TILE_EXPANSIoN_TEX_COORD_END = "uTileExpansionTexCoordEnd";
    public static final String HANDLE_U_TILE_HIGHLIGHTED = "uTileHighlighted";
    public static final String HANDLE_U_TILE_INFINITY_ICON_PULSE = "uTileInfinityIconPulse";
    public static final String HANDLE_U_TILE_OPACITY = "uTileOpacity";
    public static final String HANDLE_U_TILE_REDUCED_EXPANSION_HEIGHT_FACTOR = "uTileReducedExpansionHeightFactor";
    public static final String HANDLE_U_TILE_USING_REAL_TEXTURE = "uTileUsingRealTexture";
    public static final String HANDLE_U_TIME = "uTime";
    private static final String TAG = "Shader";
    public HashMap<String, Integer> mHandlers;
    public Resources resources;
    public int mHandleUMVPMatrix = -1;
    public int mHandleProgram = -1;
    public boolean mPaused = false;

    public abstract void setShaderParameters(Node node);

    public abstract void shaderize(Entity entity);

    public Shader(HashMap<String, Integer> handlers) {
        this.mHandlers = new HashMap<>();
        this.mHandlers = handlers;
        setupHandles();
    }

    public int getProgramHandle() {
        return this.mHandleProgram;
    }

    public int getUMVPMatrixHandle() {
        return this.mHandleUMVPMatrix;
    }

    public int getHandle(String handle) {
        return this.mHandlers.get(handle).intValue();
    }

    public void setupHandles() {
        this.mHandleUMVPMatrix = getHandle(HANDLE_UMVP_MATRIX);
        this.mHandleProgram = getHandle(HANDLE_PROGRAM);
    }

    protected void copySettings(Shader shader) {
        this.mHandlers = shader.mHandlers;
        setupHandles();
    }
}
