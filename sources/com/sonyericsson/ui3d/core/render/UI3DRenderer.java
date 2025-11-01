package com.sonyericsson.ui3d.core.render;

import android.content.Context;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import com.sonyericsson.ui3d.core.camera.Camera;
import com.sonyericsson.ui3d.core.node.Node;
import com.sonyericsson.ui3d.core.util.GLES20Ext;
import com.sonyericsson.ui3d.core.util.UI3DUtil;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/* loaded from: classes.dex */
public class UI3DRenderer implements GLSurfaceView.Renderer {
    private Camera mCamera;
    private long mLastTime;
    private UI3DRenderListener mListener;
    private Node[] mSceneGraph;
    private int mFrameCount = 0;
    private float mFrameCountStartTime = UI3DUtil.getMilliSecondsAsFloat();
    private int mNbrOfDraws = 0;
    private boolean mInitialized = false;
    private AtomicBoolean mPauseRendering = new AtomicBoolean();
    private Node mRoot = null;
    private SimpleRenderList mRenderList = new SimpleRenderList();

    public UI3DRenderer(Context context) {
    }

    @Override // android.opengl.GLSurfaceView.Renderer
    public void onSurfaceCreated(GL10 glUnused, EGLConfig config) {
        GLES20Ext.reset();
        GLES20.glClearColor(0.0f, 0.0f, 0.0f, 0.0f);
        this.mNbrOfDraws = 0;
        this.mPauseRendering.set(false);
        if (this.mListener != null) {
            this.mListener.onSurfaceCreated();
        }
    }

    @Override // android.opengl.GLSurfaceView.Renderer
    public void onSurfaceChanged(GL10 glUnused, int width, int height) {
        GLES20Ext.reset();
        if (this.mCamera != null) {
            this.mCamera.surfaceChanged(width, height);
        }
        if (this.mListener != null) {
            this.mListener.onSurfaceChanged(width, height);
        }
        this.mFrameCountStartTime = UI3DUtil.getMilliSecondsAsFloat();
        this.mInitialized = true;
    }

    @Override // android.opengl.GLSurfaceView.Renderer
    public void onDrawFrame(GL10 glUnused) {
        if (!this.mPauseRendering.get()) {
            long currentTime = System.currentTimeMillis();
            long deltaTime = currentTime - this.mLastTime;
            this.mLastTime = currentTime;
            if (this.mInitialized) {
                if (this.mListener != null && this.mNbrOfDraws == 1) {
                    this.mListener.onFirstFrame();
                }
                UI3DUtil.pauseRedrawIfIdle(false);
                UI3DUtil.updateTime();
                GLES20.glClear(16640);
                if (this.mRoot != null) {
                    if (this.mRoot.isDirty()) {
                        this.mSceneGraph = this.mRoot.asArray();
                        refreshRenderList();
                    }
                    if (this.mSceneGraph != null) {
                        int length = this.mSceneGraph.length;
                        for (int i = 0; i < length; i++) {
                            this.mSceneGraph[i].update(deltaTime);
                        }
                    }
                    this.mRenderList.sort();
                    int size = this.mRenderList.size();
                    for (int i2 = 0; i2 < size; i2++) {
                        this.mRenderList.get(i2).render(this.mCamera, deltaTime);
                    }
                }
                if (this.mNbrOfDraws < 2) {
                    this.mNbrOfDraws++;
                }
            }
        }
    }

    public void pauseRendering() {
        this.mPauseRendering.set(true);
    }

    private void logFpsStatistics() {
        float currentTime = UI3DUtil.getMilliSecondsAsFloat();
        this.mFrameCount++;
        if (currentTime - this.mFrameCountStartTime >= 5000.0f) {
            int fps = this.mFrameCount / 5;
            if (fps < 25) {
            }
            this.mFrameCountStartTime = currentTime;
            this.mFrameCount = 0;
        }
    }

    public void setClearColor(float red, float green, float blue, float alpha) {
        GLES20.glClearColor(red, green, blue, alpha);
    }

    public void setCamera(Camera camera) {
        this.mCamera = camera;
    }

    public void setRoot(Node root) {
        this.mRoot = root;
        if (this.mRoot != null) {
            this.mRoot.reinitialize();
        }
    }

    public Node getRoot() {
        return this.mRoot;
    }

    public void setListener(UI3DRenderListener listener) {
        this.mListener = listener;
    }

    private void refreshRenderList() {
        if (this.mRoot == null) {
            return;
        }
        this.mRenderList.clear();
        Iterator<Node> it = this.mRoot.iterator();
        while (it.hasNext()) {
            Node node = it.next();
            if (node.isLeaf()) {
                this.mRenderList.addNode(node);
            }
        }
        this.mRoot.setDirty(false);
    }

    private static class SimpleRenderList {
        private ArrayList<Node> mList;

        private SimpleRenderList() {
            this.mList = new ArrayList<>();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clear() {
            this.mList.clear();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void addNode(Node node) {
            if (node.getEntity().getType() == 0) {
                this.mList.add(0, node);
            } else {
                this.mList.add(node);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public Node get(int index) {
            return this.mList.get(index);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public int size() {
            return this.mList.size();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void sort() {
            int size = this.mList.size();
            for (int i = 2; i < size; i++) {
                Node tmp = this.mList.get(i);
                float tmpValue = tmp.getParent().getTranslation().z;
                int j = i;
                while (j > 1 && this.mList.get(j - 1).getParent().getTranslation().z > tmpValue) {
                    this.mList.set(j, this.mList.get(j - 1));
                    j--;
                }
                this.mList.set(j, tmp);
            }
        }
    }
}
