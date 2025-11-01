package com.sonyericsson.timescape.splinelist.shader;

import android.opengl.GLES20;
import com.sonyericsson.timescape.splinelist.behavior.SplineStateBehaviour;
import com.sonyericsson.ui3d.core.engine.UI3DEngine;
import com.sonyericsson.ui3d.core.entity.Entity;
import com.sonyericsson.ui3d.core.light.Light;
import com.sonyericsson.ui3d.core.mesh.Mesh;
import com.sonyericsson.ui3d.core.node.Node;
import com.sonyericsson.ui3d.core.shader.Shader;
import com.sonyericsson.ui3d.core.util.UI3DUtil;
import java.nio.Buffer;
import java.util.HashMap;

/* loaded from: classes.dex */
public class TileShader extends Shader {
    private static final float INFINITY_PULSE_DISABLED = -1.0f;
    private static final float MAX_GLOW_VALUE = 1.0f;
    private static final float MIN_GLOW_VALUE = 0.0f;
    private double mAngle;
    private int mHandleALightAmbient;
    private int mHandleALightDiffuse;
    private int mHandleALightDirection;
    private int mHandleALightSpecular;
    private int mHandleANormal;
    private int mHandleAPosition;
    private int mHandleATextureCoords;
    private int mHandleATextureCoords2;
    private int mHandleInfinityIconPulse;
    private int mHandleSTexture;
    private int mHandleSTexture2;
    private int mHandleSTexture3;
    private int mHandleUExpansionFactor;
    private int mHandleUReducedExpansionHeightFactor;
    private int mHandleUTileOpacity;
    private int mHandleUsingRealTexture;

    public TileShader(HashMap<String, Integer> handlers) {
        super(handlers);
    }

    @Override // com.sonyericsson.ui3d.core.shader.Shader
    public void setupHandles() {
        this.mHandleProgram = getHandle(Shader.HANDLE_PROGRAM);
        this.mHandleAPosition = getHandle(Shader.HANDLE_A_POSITION);
        this.mHandleATextureCoords = getHandle(Shader.HANDLE_A_TEXTURE_COORDS1);
        this.mHandleATextureCoords2 = getHandle(Shader.HANDLE_A_TEXTURE_COORDS2);
        this.mHandleANormal = getHandle(Shader.HANDLE_A_NORMAL);
        this.mHandleALightDirection = getHandle(Shader.HANDLE_LIGHT_DIRECTION);
        this.mHandleALightDiffuse = getHandle(Shader.HANDLE_LIGHT_DIFFUSE);
        this.mHandleALightAmbient = getHandle(Shader.HANDLE_LIGHT_AMBIENT);
        this.mHandleALightSpecular = getHandle(Shader.HANDLE_LIGHT_SPECULAR);
        this.mHandleSTexture = getHandle(Shader.HANDLE_S_TEXTURE);
        this.mHandleSTexture2 = getHandle(Shader.HANDLE_S_TEXTURE_2);
        this.mHandleSTexture3 = getHandle(Shader.HANDLE_S_TEXTURE_3);
        this.mHandleUTileOpacity = getHandle(Shader.HANDLE_U_TILE_OPACITY);
        this.mHandleUExpansionFactor = getHandle(Shader.HANDLE_U_TILE_EXPANSION_FACTOR);
        this.mHandleUReducedExpansionHeightFactor = getHandle(Shader.HANDLE_U_TILE_REDUCED_EXPANSION_HEIGHT_FACTOR);
        this.mHandleUsingRealTexture = getHandle(Shader.HANDLE_U_TILE_USING_REAL_TEXTURE);
        this.mHandleInfinityIconPulse = getHandle(Shader.HANDLE_U_TILE_INFINITY_ICON_PULSE);
        super.setupHandles();
    }

    @Override // com.sonyericsson.ui3d.core.shader.Shader
    public void shaderize(Entity entity) {
        GLES20.glUseProgram(this.mHandleProgram);
        UI3DUtil.checkGlError(UI3DUtil.LOG_TAG, "glUseProgram");
        Mesh mesh = entity.getMesh();
        GLES20.glVertexAttribPointer(this.mHandleAPosition, 3, 5126, false, 0, (Buffer) mesh.getVertices());
        UI3DUtil.checkGlError(UI3DUtil.LOG_TAG, "glVertexAttribPointer maPosition");
        GLES20.glEnableVertexAttribArray(this.mHandleAPosition);
        UI3DUtil.checkGlError(UI3DUtil.LOG_TAG, "glEnableVertexAttribArray maPositionHandle");
        GLES20.glVertexAttribPointer(this.mHandleATextureCoords, 2, 5126, false, 0, (Buffer) mesh.getTextCoords1());
        UI3DUtil.checkGlError(UI3DUtil.LOG_TAG, "glVertexAttribPointer maTextureHandle");
        GLES20.glEnableVertexAttribArray(this.mHandleATextureCoords);
        GLES20.glVertexAttribPointer(this.mHandleATextureCoords2, 2, 5126, false, 0, (Buffer) mesh.getTextCoords2());
        UI3DUtil.checkGlError(UI3DUtil.LOG_TAG, "glVertexAttribPointer maTextureHandle");
        GLES20.glEnableVertexAttribArray(this.mHandleATextureCoords);
        GLES20.glVertexAttribPointer(this.mHandleANormal, 3, 5126, false, 0, (Buffer) mesh.getNormals());
        UI3DUtil.checkGlError(UI3DUtil.LOG_TAG, "glVertexAttribPointer aNormalHandle");
        GLES20.glEnableVertexAttribArray(this.mHandleANormal);
        Light light = UI3DEngine.getSharedObject().getLight();
        light.mDirection.position(0);
        GLES20.glUniform3fv(this.mHandleALightDirection, 1, light.mDirection);
        UI3DUtil.checkGlError(UI3DUtil.LOG_TAG, "glUniform3fv uLightDirection");
        light.mDiffuse.position(0);
        GLES20.glUniform4fv(this.mHandleALightDiffuse, 1, light.mDiffuse);
        UI3DUtil.checkGlError(UI3DUtil.LOG_TAG, "glUniform3fv uLightDiffuse");
        light.mAmbient.position(0);
        GLES20.glUniform4fv(this.mHandleALightAmbient, 1, light.mAmbient);
        UI3DUtil.checkGlError(UI3DUtil.LOG_TAG, "glUniform4fv uLightAmbient");
        light.mSpecular.position(0);
        GLES20.glUniform4fv(this.mHandleALightSpecular, 1, light.mSpecular);
        UI3DUtil.checkGlError(UI3DUtil.LOG_TAG, "glUniform4fv uLightSpecular");
        GLES20.glUniform1i(this.mHandleSTexture, 0);
        GLES20.glUniform1i(this.mHandleSTexture2, 1);
        GLES20.glUniform1i(this.mHandleSTexture3, 2);
    }

    @Override // com.sonyericsson.ui3d.core.shader.Shader
    public void setShaderParameters(Node node) {
        float expansionTValue = 0.0f;
        float reducedExansionHeightFactor = 0.5f;
        float usingRealTexture = 0.0f;
        float infinityPulse = INFINITY_PULSE_DISABLED;
        float alpha = MAX_GLOW_VALUE;
        SplineStateBehaviour behaviour = (SplineStateBehaviour) node.getParent().getBehaviour();
        if (behaviour != null) {
            float pulseValue = (((float) Math.sin(Math.toRadians(this.mAngle))) + MAX_GLOW_VALUE) / 2.0f;
            infinityPulse = behaviour.hasInfiniteViewAction() ? (pulseValue * MAX_GLOW_VALUE) + 0.0f : INFINITY_PULSE_DISABLED;
            this.mAngle += 0.8d;
            expansionTValue = (float) Math.pow(behaviour.getExpansionTValue(), 8.0d);
            reducedExansionHeightFactor = behaviour.getReducedExpansionHeightFactor();
            usingRealTexture = behaviour.getPreviewExpandTextureCoordinateIntervalBegin() > 0.0f ? 1.0f : 0.0f;
            alpha = behaviour.getAlpha(node.getEntity().getType());
        }
        GLES20.glUniform1f(this.mHandleUTileOpacity, alpha);
        GLES20.glUniform1f(this.mHandleUExpansionFactor, expansionTValue);
        GLES20.glUniform1f(this.mHandleUReducedExpansionHeightFactor, reducedExansionHeightFactor);
        GLES20.glUniform1f(this.mHandleUsingRealTexture, usingRealTexture);
        GLES20.glUniform1f(this.mHandleInfinityIconPulse, infinityPulse);
    }
}
