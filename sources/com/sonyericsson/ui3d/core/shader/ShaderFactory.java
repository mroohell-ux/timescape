package com.sonyericsson.ui3d.core.shader;

import android.opengl.GLES20;
import android.util.Log;
import com.sonyericsson.ui3d.core.util.UI3DUtil;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;

/* loaded from: classes.dex */
public class ShaderFactory {
    private static final String TAG = "ShaderFactory";
    private static final String mFragmentShader = "precision mediump float;\nvarying vec2 vTextureCoord;\nuniform sampler2D sTexture;\nvoid main() {\n  gl_FragColor = texture2D(sTexture, vTextureCoord);\n}\n";
    private static final String mVertexShader = "uniform mat4 uMVPMatrix;\nattribute vec4 aPosition;\nattribute vec2 aTextureCoord;\nvarying vec2 vTextureCoord;\nvoid main() {\n  gl_Position = uMVPMatrix * aPosition;\n  vTextureCoord = aTextureCoord;\n}\n";

    protected static int createProgram(InputStream vertexSource, InputStream fragmentSource) throws IOException {
        String vertexShader = readShaderFromStream(vertexSource);
        String fragmentShader = readShaderFromStream(fragmentSource);
        return createProgram(vertexShader, fragmentShader);
    }

    protected static int createProgram(String vertexSource, String fragmentSource) {
        int pixelShader;
        int vertexShader = loadShader(35633, vertexSource);
        if (vertexShader != 0 && (pixelShader = loadShader(35632, fragmentSource)) != 0) {
            int program = GLES20.glCreateProgram();
            if (program != 0) {
                GLES20.glAttachShader(program, vertexShader);
                UI3DUtil.checkGlError(TAG, "glAttachShader");
                GLES20.glAttachShader(program, pixelShader);
                UI3DUtil.checkGlError(TAG, "glAttachShader");
                GLES20.glLinkProgram(program);
                int[] linkStatus = new int[1];
                GLES20.glGetProgramiv(program, 35714, linkStatus, 0);
                if (linkStatus[0] != 1) {
                    Log.e(TAG, "Could not link program: ");
                    Log.e(TAG, GLES20.glGetProgramInfoLog(program));
                    GLES20.glDeleteProgram(program);
                    return 0;
                }
                return program;
            }
            return program;
        }
        return 0;
    }

    private static int loadShader(int shaderType, String source) {
        int shader = GLES20.glCreateShader(shaderType);
        if (shader != 0) {
            GLES20.glShaderSource(shader, source);
            GLES20.glCompileShader(shader);
            int[] compiled = new int[1];
            GLES20.glGetShaderiv(shader, 35713, compiled, 0);
            if (compiled[0] == 0) {
                Log.e(TAG, "Could not compile shader " + shaderType + ":");
                Log.e(TAG, GLES20.glGetShaderInfoLog(shader));
                GLES20.glDeleteShader(shader);
                return 0;
            }
            return shader;
        }
        return shader;
    }

    protected static String readShaderFromStream(InputStream inputStream) throws IOException {
        StringBuffer stringBuffer = new StringBuffer();
        try {
            byte[] buffer = new byte[32];
            while (true) {
                int bytesRead = inputStream.read(buffer);
                if (bytesRead == -1) {
                    break;
                }
                stringBuffer.append(new String(buffer, 0, bytesRead, "US-ASCII"));
            }
        } catch (IOException e) {
            Log.e(TAG, "Error reading string from stream.", e);
        }
        return stringBuffer.toString();
    }

    protected static void setupUniformHandle(int program, String handleName, HashMap<String, Integer> handlers) {
        int result = GLES20.glGetUniformLocation(program, handleName);
        UI3DUtil.checkGlError(TAG, "glGetUniformLocation " + handleName);
        if (result == -1) {
            throw new RuntimeException("Could not get uniform location for " + handleName);
        }
        handlers.put(handleName, Integer.valueOf(result));
    }

    protected static void setupAttributeHandle(int program, String handleName, HashMap<String, Integer> handlers) {
        int result = GLES20.glGetAttribLocation(program, handleName);
        UI3DUtil.checkGlError(TAG, "glGetUniformLocation " + handleName);
        if (result == -1) {
            throw new RuntimeException("Could not get attribute location for " + handleName);
        }
        handlers.put(handleName, Integer.valueOf(result));
    }
}
