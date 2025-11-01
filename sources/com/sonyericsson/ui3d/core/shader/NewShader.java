package com.sonyericsson.ui3d.core.shader;

import android.opengl.GLES20;
import com.sonyericsson.ui3d.core.entity.Entity;
import com.sonyericsson.ui3d.core.util.UI3DUtil;
import java.util.ArrayList;
import java.util.Iterator;

/* loaded from: classes.dex */
public abstract class NewShader {
    private int mHandleProgram = -1;
    private ArrayList<ShaderParam> mShaderParams = new ArrayList<>();

    public boolean addAttribute(VertexAttribPointer attribute) {
        if (this.mShaderParams.contains(attribute)) {
            return false;
        }
        this.mShaderParams.add(attribute);
        return true;
    }

    public void shaderize(Entity entity) {
        GLES20.glUseProgram(this.mHandleProgram);
        UI3DUtil.checkGlError(UI3DUtil.LOG_TAG, "glUseProgram");
        Iterator i$ = this.mShaderParams.iterator();
        while (i$.hasNext()) {
            ShaderParam param = i$.next();
            param.bind();
        }
    }
}
