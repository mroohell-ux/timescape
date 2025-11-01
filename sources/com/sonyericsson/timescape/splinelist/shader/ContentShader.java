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
public class ContentShader extends Shader {
    private static final String TAG = "BackgroundShader";
    private int mHandleAPosition;
    private int mHandleATextureCoord;
    private int mHandleSTexture;
    private int mHandleUExpansionFactorPow;
    private int mHandleUExpansionFadeAwayBegin;
    private int mHandleUExpansionIntervalBegin;
    private int mHandleUExpansionStartOffset;
    private int mHandleUExpansionTexCoordEnd;
    private int mHandleUTileOpacity;
    private boolean mIsInLandscape;

    public ContentShader(HashMap<String, Integer> handlers, boolean isInLandscape) {
        super(handlers);
        this.mIsInLandscape = isInLandscape;
    }

    @Override // com.sonyericsson.ui3d.core.shader.Shader
    public void setupHandles() {
        this.mHandleProgram = getHandle(Shader.HANDLE_PROGRAM);
        this.mHandleAPosition = getHandle(Shader.HANDLE_A_POSITION);
        this.mHandleATextureCoord = getHandle(Shader.HANDLE_A_TEXTURE_COORDS1);
        this.mHandleSTexture = getHandle(Shader.HANDLE_S_TEXTURE);
        this.mHandleUTileOpacity = getHandle(Shader.HANDLE_U_TILE_OPACITY);
        this.mHandleUExpansionFactorPow = getHandle(Shader.HANDLE_U_TILE_EXPANSION_FACTOR_POW);
        this.mHandleUExpansionTexCoordEnd = getHandle(Shader.HANDLE_U_TILE_EXPANSIoN_TEX_COORD_END);
        this.mHandleUExpansionIntervalBegin = getHandle(Shader.HANDLE_U_TILE_EXPANSION_INTERVAL_BEGIN);
        this.mHandleUExpansionStartOffset = getHandle(Shader.HANDLE_U_TILE_EXPANSION_START_OFFSET);
        this.mHandleUExpansionFadeAwayBegin = getHandle(Shader.HANDLE_U_TILE_EXPANSION_FADE_AWAY_BEGIN);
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
        GLES20.glVertexAttribPointer(this.mHandleATextureCoord, 2, 5126, false, 0, (Buffer) mesh.getTextCoords1());
        UI3DUtil.checkGlError(TAG, "glVertexAttribPointer maTextureHandle");
        GLES20.glEnableVertexAttribArray(this.mHandleATextureCoord);
        GLES20.glUniform1i(this.mHandleSTexture, 0);
    }

    @Override // com.sonyericsson.ui3d.core.shader.Shader
    public void setShaderParameters(Node node) {
        SplineStateBehaviour behaviour = (SplineStateBehaviour) node.getParent().getBehaviour();
        float expansionTValue = 0.0f;
        float expansionTexCoordEnd = -1.0f;
        float expansionFadeAwayBegin = 0.0f;
        float expansionStartOffset = 0.0f;
        float expansionIntervalBegin = 0.0f;
        float alpha = 1.0f;
        if (behaviour != null) {
            expansionTValue = behaviour.getExpansionTValue();
            float expansionTexCoordBegin = behaviour.getPreviewExpandTextureCoordinateIntervalBegin();
            expansionTexCoordEnd = behaviour.getPreviewExpandTextureCoordinateIntervalEnd();
            alpha = behaviour.getAlpha(node.getEntity().getType());
            float expansionIntervalLength = expansionTexCoordEnd - expansionTexCoordBegin;
            float expansionProgressLength = expansionIntervalLength * expansionTValue;
            expansionIntervalBegin = expansionTexCoordEnd - expansionProgressLength;
            if (this.mIsInLandscape) {
                expansionStartOffset = behaviour.getContentTopUV();
                expansionFadeAwayBegin = expansionTexCoordBegin;
            } else {
                expansionStartOffset = expansionIntervalLength - expansionProgressLength;
                expansionFadeAwayBegin = expansionIntervalBegin;
            }
        }
        GLES20.glUniform1f(this.mHandleUTileOpacity, alpha);
        GLES20.glUniform1f(this.mHandleUExpansionFactorPow, (float) Math.pow(expansionTValue, 8.0d));
        GLES20.glUniform1f(this.mHandleUExpansionIntervalBegin, expansionIntervalBegin);
        GLES20.glUniform1f(this.mHandleUExpansionStartOffset, expansionStartOffset);
        GLES20.glUniform1f(this.mHandleUExpansionFadeAwayBegin, expansionFadeAwayBegin);
        GLES20.glUniform1f(this.mHandleUExpansionTexCoordEnd, expansionTexCoordEnd);
    }
}
