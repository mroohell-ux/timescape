package com.sonyericsson.timescape.splinelist.shader;

import android.opengl.GLES20;
import com.sonyericsson.timescape.splinelist.behavior.SplineStateBehaviour;
import com.sonyericsson.ui3d.core.entity.Entity;
import com.sonyericsson.ui3d.core.mesh.Mesh;
import com.sonyericsson.ui3d.core.node.Node;
import com.sonyericsson.ui3d.core.shader.Shader;
import com.sonyericsson.ui3d.core.util.UI3DUtil;
import java.nio.Buffer;
import java.util.HashMap;

/* loaded from: classes.dex */
public class FrameShader extends Shader {
    private static final String TAG = "FrameShader";
    private static final float TILE_HIGHLIGHTED_COLOR_BLUE = 0.99607843f;
    private static final float TILE_HIGHLIGHTED_COLOR_GREEN = 0.8745098f;
    private static final float TILE_HIGHLIGHTED_COLOR_RED = 0.34117648f;
    private int mHandleANormal;
    private int mHandleAPosition;
    private int mHandleATextureCoords1;
    private int mHandleATextureCoords2;
    private int mHandleUExpansionFactor;
    private int mHandleUTileHighlighted;
    private int mHandleUTileOpacity;
    private float[] mTileHighlightedData;

    public FrameShader(HashMap<String, Integer> handlers) {
        super(handlers);
        this.mTileHighlightedData = new float[]{1.0f, 1.0f, 1.0f};
    }

    @Override // com.sonyericsson.ui3d.core.shader.Shader
    public void setupHandles() {
        this.mHandleProgram = getHandle(Shader.HANDLE_PROGRAM);
        this.mHandleAPosition = getHandle(Shader.HANDLE_A_POSITION);
        this.mHandleATextureCoords1 = getHandle(Shader.HANDLE_A_TEXTURE_COORDS1);
        this.mHandleATextureCoords2 = getHandle(Shader.HANDLE_A_TEXTURE_COORDS2);
        this.mHandleANormal = getHandle(Shader.HANDLE_A_NORMAL);
        this.mHandleUTileHighlighted = getHandle(Shader.HANDLE_U_TILE_HIGHLIGHTED);
        this.mHandleUTileOpacity = getHandle(Shader.HANDLE_U_TILE_OPACITY);
        this.mHandleUExpansionFactor = getHandle(Shader.HANDLE_U_TILE_EXPANSION_FACTOR);
        super.setupHandles();
    }

    @Override // com.sonyericsson.ui3d.core.shader.Shader
    public void shaderize(Entity entity) {
        GLES20.glUseProgram(this.mHandleProgram);
        UI3DUtil.checkGlError(TAG, "glUseProgram");
        Mesh mesh = entity.getMesh();
        GLES20.glVertexAttribPointer(this.mHandleAPosition, 3, 5126, false, 0, (Buffer) mesh.getVertices());
        UI3DUtil.checkGlError(TAG, "glVertexAttribPointer maPosition");
        GLES20.glEnableVertexAttribArray(this.mHandleAPosition);
        UI3DUtil.checkGlError(TAG, "glEnableVertexAttribArray maPositionHandle");
        GLES20.glVertexAttribPointer(this.mHandleATextureCoords1, 2, 5126, false, 0, (Buffer) mesh.getTextCoords1());
        UI3DUtil.checkGlError(TAG, "glVertexAttribPointer maTextureHandle");
        GLES20.glEnableVertexAttribArray(this.mHandleATextureCoords1);
        GLES20.glVertexAttribPointer(this.mHandleATextureCoords2, 2, 5126, false, 0, (Buffer) mesh.getTextCoords2());
        UI3DUtil.checkGlError(TAG, "glVertexAttribPointer maTextureHandle");
        GLES20.glEnableVertexAttribArray(this.mHandleATextureCoords2);
        GLES20.glVertexAttribPointer(this.mHandleANormal, 3, 5126, false, 0, (Buffer) mesh.getNormals());
        UI3DUtil.checkGlError(TAG, "glVertexAttribPointer aNormalHandle");
        GLES20.glEnableVertexAttribArray(this.mHandleANormal);
    }

    @Override // com.sonyericsson.ui3d.core.shader.Shader
    public void setShaderParameters(Node node) {
        SplineStateBehaviour behaviour = (SplineStateBehaviour) node.getParent().getBehaviour();
        float powerXpFactor = 1.0f;
        float opacity = 1.0f;
        if (behaviour != null) {
            opacity = behaviour.getAlpha(node.getEntity().getType());
            if (behaviour.isHighlighted()) {
                this.mTileHighlightedData[0] = 0.34117648f;
                this.mTileHighlightedData[1] = 0.8745098f;
                this.mTileHighlightedData[2] = 0.99607843f;
            } else {
                this.mTileHighlightedData[0] = 1.0f;
                this.mTileHighlightedData[1] = 1.0f;
                this.mTileHighlightedData[2] = 1.0f;
            }
            powerXpFactor = (float) Math.pow(behaviour.getExpansionTValue(), 8.0d);
        }
        GLES20.glUniform1f(this.mHandleUTileOpacity, opacity);
        GLES20.glUniform3f(this.mHandleUTileHighlighted, this.mTileHighlightedData[0], this.mTileHighlightedData[1], this.mTileHighlightedData[2]);
        GLES20.glUniform1f(this.mHandleUExpansionFactor, powerXpFactor);
    }
}
