package com.sonyericsson.timescape.ui.shader;

import android.opengl.GLES20;
import com.sonyericsson.ui3d.core.entity.Entity;
import com.sonyericsson.ui3d.core.mesh.Mesh;
import com.sonyericsson.ui3d.core.node.Node;
import com.sonyericsson.ui3d.core.shader.Shader;
import java.nio.Buffer;
import java.util.HashMap;

/* loaded from: classes.dex */
public class BackgroundShader extends Shader {
    private static final float OPACITY_DELTA = 0.03f;
    private static final float START_OPACITY = 0.5f;
    private static final String TAG = "BackgroundShader";
    int mHandleAPosition;
    int mHandleATextureCoord;
    int mHandleUTileOpacity;
    private float opacity;

    public BackgroundShader(HashMap<String, Integer> handlers) {
        super(handlers);
        this.opacity = START_OPACITY;
    }

    @Override // com.sonyericsson.ui3d.core.shader.Shader
    public void setupHandles() {
        this.mHandleAPosition = getHandle(Shader.HANDLE_A_POSITION);
        this.mHandleATextureCoord = getHandle(Shader.HANDLE_A_TEXTURE_COORDS1);
        this.mHandleUTileOpacity = getHandle(Shader.HANDLE_U_TILE_OPACITY);
        super.setupHandles();
    }

    @Override // com.sonyericsson.ui3d.core.shader.Shader
    public void shaderize(Entity entity) {
        GLES20.glUseProgram(this.mHandleProgram);
        Mesh mesh = entity.getMesh();
        GLES20.glVertexAttribPointer(this.mHandleAPosition, 3, 5126, false, 0, (Buffer) mesh.getVertices());
        GLES20.glEnableVertexAttribArray(this.mHandleAPosition);
        GLES20.glVertexAttribPointer(this.mHandleATextureCoord, 2, 5126, false, 0, (Buffer) mesh.getTextCoords1());
        GLES20.glEnableVertexAttribArray(this.mHandleATextureCoord);
    }

    @Override // com.sonyericsson.ui3d.core.shader.Shader
    public void setShaderParameters(Node node) {
        if (this.opacity < 1.0f) {
            this.opacity += OPACITY_DELTA;
            if (this.opacity > 1.0f) {
                this.opacity = 1.0f;
            }
        }
        GLES20.glUniform1f(this.mHandleUTileOpacity, this.opacity);
    }
}
