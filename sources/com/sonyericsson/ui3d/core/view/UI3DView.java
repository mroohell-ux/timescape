package com.sonyericsson.ui3d.core.view;

import android.content.Context;
import android.opengl.GLSurfaceView;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import android.view.Surface;
import android.view.SurfaceHolder;
import android.view.View;
import com.sonyericsson.ui3d.core.engine.UI3DEngine;
import com.sonyericsson.ui3d.core.engine.UI3DEngineListener;
import com.sonyericsson.ui3d.core.node.Node;
import com.sonyericsson.ui3d.core.render.UI3DRenderer;
import com.sonyericsson.ui3d.core.util.UI3DUtil;

/* loaded from: classes.dex */
public class UI3DView extends GLSurfaceView implements UI3DEngineListener {
    protected Node mFocusedNode;
    private UI3DViewListener mListener;
    private Node mRoot;
    private UI3DEngine mU3DEngine;

    public UI3DView(Context context) {
        super(context);
        initialize(context);
    }

    public UI3DView(Context context, AttributeSet attrs) {
        super(context, attrs);
        initialize(context);
    }

    @Override // android.opengl.GLSurfaceView, android.view.SurfaceHolder.Callback
    public void surfaceCreated(SurfaceHolder holder) {
        Surface surface = holder.getSurface();
        if (surface != null && surface.isValid()) {
            super.surfaceCreated(holder);
        } else {
            Log.e(UI3DUtil.LOG_TAG, "Surface is invalid");
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    private void initialize(Context context) {
        if (context instanceof UI3DViewListener) {
            this.mListener = (UI3DViewListener) context;
        }
        this.mRoot = new Node();
        if (detectOpenGLES20()) {
            UI3DUtil.setGLView(this);
            setEGLConfigChooser(8, 8, 8, 8, 16, 0);
            this.mU3DEngine = UI3DEngine.getSharedObject();
            this.mU3DEngine.setEngineListener(this);
            this.mU3DEngine.start();
            this.mU3DEngine.setRenderer(new UI3DRenderer(context));
            setEGLContextClientVersion(2);
            this.mU3DEngine.getRenderer().setCamera(this.mU3DEngine.getCamera());
            this.mU3DEngine.getRenderer().setRoot(this.mRoot);
            setRenderer(this.mU3DEngine.getRenderer());
            getHolder().setFormat(-3);
            setZOrderOnTop(true);
        }
        setOnTouchListener(new View.OnTouchListener() { // from class: com.sonyericsson.ui3d.core.view.UI3DView.1
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View v, MotionEvent event) {
                UI3DUtil.enableRedraw();
                if (UI3DView.this.mFocusedNode == null || !(UI3DView.this.mFocusedNode instanceof View.OnTouchListener)) {
                    return false;
                }
                return ((View.OnTouchListener) UI3DView.this.mFocusedNode).onTouch(v, event);
            }
        });
    }

    private boolean detectOpenGLES20() {
        return true;
    }

    protected UI3DEngine get3DEngine() {
        return this.mU3DEngine;
    }

    public void willStartEngine() {
        if (this.mListener != null) {
            this.mListener.willStartEngine();
        }
    }

    public Node getFocusedNode() {
        return this.mFocusedNode;
    }

    public void setFocusedNode(Node node) {
        this.mFocusedNode = node;
    }

    public void hasStartedEngine() {
        if (this.mListener != null) {
            this.mListener.hasStartedEngine();
        }
    }

    public void setViewListener(UI3DViewListener listener) {
        this.mListener = listener;
    }

    public UI3DViewListener getViewListener() {
        return this.mListener;
    }

    public void setRoot(Node root) {
        this.mRoot = root;
        if (this.mFocusedNode == null) {
            this.mFocusedNode = this.mRoot;
        }
        this.mU3DEngine.getRenderer().setRoot(this.mRoot);
    }

    public Node getRoot() {
        return this.mRoot;
    }

    public void afterFirstFrame() {
    }
}
