package com.sonyericsson.timescape.ui.shader;

import android.content.res.Resources;
import com.sonyericsson.timescape.ui.R;
import com.sonyericsson.ui3d.core.shader.Shader;
import com.sonyericsson.ui3d.core.shader.ShaderFactory;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;

/* loaded from: classes.dex */
public class TimeScapeShaderFactory extends ShaderFactory {
    public static Shader createBackgroundShader(Resources resources) throws IOException {
        Shader shader;
        InputStream vertexStream = null;
        InputStream fragmentStream = null;
        try {
            vertexStream = resources.openRawResource(R.raw.bg_vertex_shader);
            fragmentStream = resources.openRawResource(R.raw.bg_fragment_shader);
            int program = createProgram(vertexStream, fragmentStream);
            if (program == 0) {
                shader = null;
            } else {
                HashMap<String, Integer> handlers = new HashMap<>();
                handlers.put(Shader.HANDLE_PROGRAM, Integer.valueOf(program));
                setupAttributeHandle(program, Shader.HANDLE_A_POSITION, handlers);
                setupAttributeHandle(program, Shader.HANDLE_A_TEXTURE_COORDS1, handlers);
                setupUniformHandle(program, Shader.HANDLE_UMVP_MATRIX, handlers);
                setupUniformHandle(program, Shader.HANDLE_U_TILE_OPACITY, handlers);
                shader = new BackgroundShader(handlers);
                shader.resources = resources;
                if (vertexStream != null) {
                    try {
                        vertexStream.close();
                    } catch (IOException e) {
                    }
                }
                if (fragmentStream != null) {
                    fragmentStream.close();
                }
            }
            return shader;
        } finally {
            if (vertexStream != null) {
                try {
                    vertexStream.close();
                } catch (IOException e2) {
                }
            }
            if (fragmentStream != null) {
                fragmentStream.close();
            }
        }
    }
}
