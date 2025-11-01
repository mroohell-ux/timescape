package com.sonyericsson.timescape.splinelist.shader;

import android.content.res.Resources;
import android.util.Log;
import com.sonyericsson.timescape.ui.R;
import com.sonyericsson.ui3d.core.shader.Shader;
import com.sonyericsson.ui3d.core.shader.ShaderFactory;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;

/* loaded from: classes.dex */
public class SplineShaderFactory extends ShaderFactory {
    private static final String TAG = "ShaderFactory";

    public static Shader createTileShader(Resources resources) throws IOException {
        int program = getProgram(resources, R.raw.tile_vertex_shader, R.raw.tile_fragment_shader);
        if (program == 0) {
            return null;
        }
        HashMap<String, Integer> handlers = new HashMap<>();
        handlers.put(Shader.HANDLE_PROGRAM, Integer.valueOf(program));
        setupAttributeHandle(program, Shader.HANDLE_A_POSITION, handlers);
        setupAttributeHandle(program, Shader.HANDLE_A_TEXTURE_COORDS1, handlers);
        setupAttributeHandle(program, Shader.HANDLE_A_TEXTURE_COORDS2, handlers);
        setupAttributeHandle(program, Shader.HANDLE_A_NORMAL, handlers);
        setupUniformHandle(program, Shader.HANDLE_UMVP_MATRIX, handlers);
        setupUniformHandle(program, Shader.HANDLE_U_TILE_OPACITY, handlers);
        setupUniformHandle(program, Shader.HANDLE_U_TILE_REDUCED_EXPANSION_HEIGHT_FACTOR, handlers);
        setupUniformHandle(program, Shader.HANDLE_U_TILE_EXPANSION_FACTOR, handlers);
        setupUniformHandle(program, Shader.HANDLE_U_TILE_USING_REAL_TEXTURE, handlers);
        setupUniformHandle(program, Shader.HANDLE_U_TILE_INFINITY_ICON_PULSE, handlers);
        setupUniformHandle(program, Shader.HANDLE_S_TEXTURE, handlers);
        setupUniformHandle(program, Shader.HANDLE_S_TEXTURE_2, handlers);
        setupUniformHandle(program, Shader.HANDLE_S_TEXTURE_3, handlers);
        setupUniformHandle(program, Shader.HANDLE_LIGHT_DIRECTION, handlers);
        setupUniformHandle(program, Shader.HANDLE_LIGHT_DIFFUSE, handlers);
        setupUniformHandle(program, Shader.HANDLE_LIGHT_AMBIENT, handlers);
        setupUniformHandle(program, Shader.HANDLE_LIGHT_SPECULAR, handlers);
        Shader shader = new TileShader(handlers);
        shader.resources = resources;
        return shader;
    }

    public static Shader createContentShader(Resources resources, int rotation) throws IOException {
        int program = getProgram(resources, R.raw.content_vertex_shader, R.raw.content_fragment_shader);
        if (program == 0) {
            return null;
        }
        HashMap<String, Integer> handlers = new HashMap<>();
        handlers.put(Shader.HANDLE_PROGRAM, Integer.valueOf(program));
        setupAttributeHandle(program, Shader.HANDLE_A_POSITION, handlers);
        setupAttributeHandle(program, Shader.HANDLE_A_TEXTURE_COORDS1, handlers);
        setupUniformHandle(program, Shader.HANDLE_S_TEXTURE, handlers);
        setupUniformHandle(program, Shader.HANDLE_UMVP_MATRIX, handlers);
        setupUniformHandle(program, Shader.HANDLE_U_TILE_OPACITY, handlers);
        setupUniformHandle(program, Shader.HANDLE_U_TILE_EXPANSION_FACTOR_POW, handlers);
        setupUniformHandle(program, Shader.HANDLE_U_TILE_EXPANSIoN_TEX_COORD_END, handlers);
        setupUniformHandle(program, Shader.HANDLE_U_TILE_EXPANSION_INTERVAL_BEGIN, handlers);
        setupUniformHandle(program, Shader.HANDLE_U_TILE_EXPANSION_START_OFFSET, handlers);
        setupUniformHandle(program, Shader.HANDLE_U_TILE_EXPANSION_FADE_AWAY_BEGIN, handlers);
        Shader shader = new ContentShader(handlers, rotation != 0);
        shader.resources = resources;
        return shader;
    }

    public static Shader createFrameShader(Resources resources) throws IOException {
        int program = getProgram(resources, R.raw.frame_vertex_shader, R.raw.frame_fragment_shader);
        if (program == 0) {
            return null;
        }
        HashMap<String, Integer> handlers = new HashMap<>();
        handlers.put(Shader.HANDLE_PROGRAM, Integer.valueOf(program));
        setupAttributeHandle(program, Shader.HANDLE_A_POSITION, handlers);
        setupAttributeHandle(program, Shader.HANDLE_A_TEXTURE_COORDS1, handlers);
        setupAttributeHandle(program, Shader.HANDLE_A_TEXTURE_COORDS2, handlers);
        setupAttributeHandle(program, Shader.HANDLE_A_NORMAL, handlers);
        setupUniformHandle(program, Shader.HANDLE_UMVP_MATRIX, handlers);
        setupUniformHandle(program, Shader.HANDLE_U_TILE_HIGHLIGHTED, handlers);
        setupUniformHandle(program, Shader.HANDLE_U_TILE_OPACITY, handlers);
        setupUniformHandle(program, Shader.HANDLE_U_TILE_EXPANSION_FACTOR, handlers);
        Shader shader = new FrameShader(handlers);
        shader.resources = resources;
        return shader;
    }

    private static int getProgram(Resources resources, int resource1, int resource2) throws IOException {
        InputStream is1 = null;
        InputStream is2 = null;
        try {
            is1 = resources.openRawResource(resource1);
            is2 = resources.openRawResource(resource2);
            int program = createProgram(is1, is2);
            return program;
        } finally {
            closeResource(is1);
            closeResource(is2);
        }
    }

    private static void closeResource(InputStream is) throws IOException {
        if (is != null) {
            try {
                is.close();
            } catch (IOException e) {
                Log.d(TAG, "Resource could not be closed: " + e.getMessage());
            }
        }
    }
}
