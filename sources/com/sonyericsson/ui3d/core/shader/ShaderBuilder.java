package com.sonyericsson.ui3d.core.shader;

import com.sonyericsson.timescape.splinelist.SplineListCursorAdapter;

/* loaded from: classes.dex */
public class ShaderBuilder {
    private String mVertexShader;
    private String mfragmantShader;
    private boolean mPosition = true;
    private boolean mTextureCoord = false;
    private boolean mNormal = false;

    public void build() {
        setVertexShader(buildVertexShader());
        setfragmantShader(buildFragmentShader());
    }

    private String buildVertexShader() {
        String result = (SplineListCursorAdapter.MAIN_SPLINE_SERVICE_ID + "uniform mat4 uMVPMatrix\n") + "\n";
        if (this.mPosition) {
            result = result + "attribute vec4 aPosition;\n";
        }
        if (this.mTextureCoord) {
            result = result + "attribute vec2 aTextureCoord;\n";
        }
        String result2 = result + "\n";
        if (this.mTextureCoord) {
            result2 = result2 + "varying vec2 vTextureCoord;\n";
        }
        String result3 = (result2 + "\n") + "void main() {\n";
        if (this.mPosition) {
            result3 = result3 + "    gl_Position = uMVPMatrix * aPosition;\n";
        }
        if (this.mTextureCoord) {
            result3 = result3 + "    vTextureCoord = aTextureCoord;\n";
        }
        return result3 + "}";
    }

    private String buildFragmentShader() {
        String result = SplineListCursorAdapter.MAIN_SPLINE_SERVICE_ID + "precision mediump float;\n";
        return (((((result + "uniform sampler2D sTexture;\n") + "varying vec2 vTextureCoord;\n") + "\n") + "void main() {\n") + "gl_FragColor = texture2D(sTexture, vTextureCoord);\n") + "}";
    }

    public void setVertexShader(String vertexShader) {
        this.mVertexShader = vertexShader;
    }

    public String getVertexShader() {
        return this.mVertexShader;
    }

    public void setfragmantShader(String fragmantShader) {
        this.mfragmantShader = fragmantShader;
    }

    public String getfragmantShader() {
        return this.mfragmantShader;
    }

    public void setNormal(boolean mNormal) {
        this.mNormal = mNormal;
    }

    public boolean isNormal() {
        return this.mNormal;
    }
}
