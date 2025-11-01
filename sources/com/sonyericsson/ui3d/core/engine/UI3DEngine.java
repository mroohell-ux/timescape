package com.sonyericsson.ui3d.core.engine;

import com.sonyericsson.ui3d.core.camera.Camera;
import com.sonyericsson.ui3d.core.light.Light;
import com.sonyericsson.ui3d.core.render.UI3DRenderListener;
import com.sonyericsson.ui3d.core.render.UI3DRenderer;

/* loaded from: classes.dex */
public class UI3DEngine implements UI3DRenderListener {
    private static UI3DEngine mU3DSharedObject;
    private Camera mCamera;
    private Light mLight;
    private UI3DEngineListener mListener;
    private UI3DRenderer mRenderer;

    public static UI3DEngine getSharedObject() {
        if (mU3DSharedObject == null) {
            mU3DSharedObject = new UI3DEngine();
        }
        return mU3DSharedObject;
    }

    public void setRenderer(UI3DRenderer renderer) {
        this.mRenderer = renderer;
        this.mRenderer.setListener(this);
    }

    public UI3DRenderer getRenderer() {
        return this.mRenderer;
    }

    @Override // com.sonyericsson.ui3d.core.render.UI3DRenderListener
    public void onSurfaceChanged(int width, int height) {
        if (this.mListener != null) {
            this.mListener.hasStartedEngine();
        }
    }

    @Override // com.sonyericsson.ui3d.core.render.UI3DRenderListener
    public void onSurfaceCreated() {
    }

    public void setEngineListener(UI3DEngineListener listener) {
        this.mListener = listener;
    }

    public UI3DEngineListener getEngineListener() {
        return this.mListener;
    }

    public void start() {
        if (this.mListener != null) {
            this.mListener.willStartEngine();
        }
    }

    public void setCamera(Camera camera) {
        this.mCamera = camera;
    }

    public Camera getCamera() {
        if (this.mCamera == null) {
            this.mCamera = new Camera();
        }
        return this.mCamera;
    }

    public void setLight(Light light) {
        this.mLight = light;
    }

    public Light getLight() {
        if (this.mLight == null) {
            this.mLight = new Light();
        }
        return this.mLight;
    }

    @Override // com.sonyericsson.ui3d.core.render.UI3DRenderListener
    public void onFirstFrame() {
        if (this.mListener != null) {
            this.mListener.afterFirstFrame();
        }
    }
}
