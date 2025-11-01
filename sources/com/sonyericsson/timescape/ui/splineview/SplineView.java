package com.sonyericsson.timescape.ui.splineview;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Message;
import android.util.AttributeSet;
import android.util.Log;
import android.view.KeyEvent;
import com.sonyericsson.timescape.SplineActivityBundle;
import com.sonyericsson.timescape.splinelist.SplineListCursorAdapter;
import com.sonyericsson.timescape.splinelist.SplineListNode;
import com.sonyericsson.timescape.splinelist.behavior.ListBehaviourCommon;
import com.sonyericsson.timescape.splinelist.behavior.OnListBehaviourListener;
import com.sonyericsson.timescape.splinelist.behavior.SplineStateBehaviour;
import com.sonyericsson.timescape.splinelist.factory.SplineListFactory;
import com.sonyericsson.timescape.ui.R;
import com.sonyericsson.timescape.ui.SplineActivity;
import com.sonyericsson.timescape.ui.TimescapeApplication;
import com.sonyericsson.timescape.ui.adapter.EventStreamCursorAdapter;
import com.sonyericsson.timescape.ui.adapter.utilities.EventStreamSourceManager;
import com.sonyericsson.timescape.ui.texture.TextureHandler;
import com.sonyericsson.ui3d.core.entity.Entity;
import com.sonyericsson.ui3d.core.node.Node;
import com.sonyericsson.ui3d.core.texture.TextureFactory;
import com.sonyericsson.ui3d.core.util.UI3DUtil;
import com.sonyericsson.ui3d.core.view.UI3DView;
import java.util.ArrayList;

/* loaded from: classes.dex */
public class SplineView extends UI3DView {
    private static final boolean TRACE_ENABLED = false;
    private static final int WAIT_UNTIL_LOAD_BACKGROUND_TIME = 2000;
    private SplineListCursorAdapter mAdapter;
    private Context mContext;
    private boolean mCurrentLanguageIsRtl;
    private int mCurrentOrientation;
    private EventStreamSourceManager mEventStreamSourceManager;
    private Bitmap mFrameBitmap;
    private OnListBehaviourListener mListBehaviourListener;
    private boolean mOnDestroyCalled;
    private Node mRoot;
    private SplineListNode mSplineList;
    private SplineListFactory mSplineListFactory;
    private SplineViewListener mSplineViewListener;
    private TextureHandler mTextureHandler;
    private Bitmap mTileMaskBitmap;
    private RunUIThreadJob mUIThreadHandler;

    public interface SplineViewListener {
        void onBackgroundCreated();

        void onSplineCreated();
    }

    public SplineView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.mUIThreadHandler = new RunUIThreadJob();
        this.mOnDestroyCalled = false;
        initializeSplineView(context);
    }

    public SplineView(Context context) {
        super(context);
        this.mUIThreadHandler = new RunUIThreadJob();
        this.mOnDestroyCalled = false;
        initializeSplineView(context);
    }

    public void setSplineViewListener(SplineViewListener splineViewListener) {
        this.mSplineViewListener = splineViewListener;
    }

    public TextureHandler getTextureHandler() {
        return this.mTextureHandler;
    }

    static class RunUIThreadJob extends Handler {
        RunUIThreadJob() {
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            Runnable job;
            if (msg != null && (job = (Runnable) msg.obj) != null) {
                job.run();
            }
        }
    }

    public void runUIJob(Runnable job) {
        Message msg = new Message();
        msg.obj = job;
        this.mUIThreadHandler.sendMessage(msg);
    }

    private void initializeSplineView(Context context) {
        this.mContext = context;
        this.mTextureHandler = new TextureHandler(context, this);
        this.mSplineListFactory = new SplineListFactory();
        this.mCurrentOrientation = this.mContext.getResources().getConfiguration().orientation;
        this.mCurrentLanguageIsRtl = isRtlLanguage(this.mContext.getResources().getConfiguration().locale.getISO3Language());
    }

    @Override // com.sonyericsson.ui3d.core.view.UI3DView, com.sonyericsson.ui3d.core.engine.UI3DEngineListener
    public void willStartEngine() {
        super.willStartEngine();
    }

    @Override // com.sonyericsson.ui3d.core.view.UI3DView, com.sonyericsson.ui3d.core.engine.UI3DEngineListener
    public void hasStartedEngine() {
        get3DEngine().getRenderer().setClearColor(0.0f, 0.0f, 0.0f, 0.0f);
        if (this.mRoot == null) {
            super.hasStartedEngine();
            this.mRoot = getRoot();
            setRoot(this.mRoot);
            Entity rootEntity = new Entity();
            rootEntity.setEnables(3042, 3024, 2929, 6406, 3413);
            rootEntity.setBlendFunc(770, 771);
            rootEntity.setDepthFunc(515);
            this.mRoot.setEntity(rootEntity);
        }
        UI3DUtil.enableRedraw();
    }

    /* JADX WARN: Type inference failed for: r1v1, types: [com.sonyericsson.timescape.ui.splineview.SplineView$1] */
    @Override // com.sonyericsson.ui3d.core.view.UI3DView, com.sonyericsson.ui3d.core.engine.UI3DEngineListener
    public void afterFirstFrame() {
        if (this.mSplineList == null) {
            final SplineViewListener listener = this.mSplineViewListener;
            if (listener != null) {
                new Thread() { // from class: com.sonyericsson.timescape.ui.splineview.SplineView.1
                    @Override // java.lang.Thread, java.lang.Runnable
                    public void run() {
                        listener.onBackgroundCreated();
                    }
                }.start();
                return;
            }
            return;
        }
        createTheSpline();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Type inference failed for: r2v9, types: [com.sonyericsson.timescape.ui.splineview.SplineView$2] */
    public void createSpline(Bitmap tileMask, Bitmap frame) {
        if (this.mSplineList == null) {
            SplineActivityBundle bundle = SplineActivityBundle.getInstance();
            SplineActivityBundle.GLBundle glBundle = null;
            if (bundle.mConfigurationChanged && bundle.glBundle != null) {
                glBundle = bundle.glBundle;
            }
            this.mSplineList = (SplineListNode) this.mSplineListFactory.createList(this.mContext, this.mRoot, null, this.mAdapter, tileMask, frame, glBundle);
            setFocusedNode(this.mSplineList);
            if (this.mListBehaviourListener != null) {
                ListBehaviourCommon behaviour = (ListBehaviourCommon) this.mSplineList.getBehaviour();
                behaviour.addListBehaviourListener(this.mListBehaviourListener);
            }
            if (this.mEventStreamSourceManager != null) {
                this.mSplineList.setSourceManager(this.mEventStreamSourceManager);
            }
            final SplineViewListener listener = this.mSplineViewListener;
            if (this.mSplineViewListener != null) {
                new Thread() { // from class: com.sonyericsson.timescape.ui.splineview.SplineView.2
                    @Override // java.lang.Thread, java.lang.Runnable
                    public void run() {
                        listener.onSplineCreated();
                    }
                }.start();
                return;
            }
            return;
        }
        this.mSplineListFactory.createList(this.mContext, this.mRoot, this.mSplineList, this.mAdapter, tileMask, frame, null);
    }

    public void onDestroy(boolean saveGLBundle) {
        if (!this.mOnDestroyCalled) {
            this.mOnDestroyCalled = true;
            if (this.mAdapter != null) {
                this.mAdapter.destroy();
            }
            final SplineActivityBundle bundle = SplineActivityBundle.getInstance();
            bundle.mFrameBitmap = getFrameBitmap(this.mContext, false);
            bundle.mDefaultContactBitmap = this.mTextureHandler.getDefaultContactBitmap(this.mContext, false);
            if (this.mSplineList != null && saveGLBundle) {
                Runnable runnable = new Runnable() { // from class: com.sonyericsson.timescape.ui.splineview.SplineView.3
                    @Override // java.lang.Runnable
                    public void run() {
                        if (bundle != null) {
                            bundle.glBundle.mSplineItemIndex = SplineView.this.mSplineList.getCurrentItemIndex();
                            bundle.glBundle.mSourceId = SplineView.this.mAdapter.getCurrentSourceId();
                            bundle.glBundle.mLastOrientation = SplineView.this.mCurrentOrientation;
                            bundle.glBundle.mLastLanguageWasRtl = SplineView.this.mCurrentLanguageIsRtl;
                            ListBehaviourCommon behaviour = (ListBehaviourCommon) SplineView.this.mSplineList.getBehaviour();
                            if (behaviour != null) {
                                bundle.glBundle.mPreviewMode = behaviour.isInPreviewMode();
                            }
                            bundle.glBundle.mTextureInfo.clear();
                            ArrayList<Node> nodes = SplineView.this.mSplineList.getChildren();
                            for (int index = 0; index < nodes.size(); index++) {
                                SplineStateBehaviour ssb = (SplineStateBehaviour) nodes.get(index).getBehaviour();
                                if (ssb != null) {
                                    EventStreamCursorAdapter.ContentTextureInfo temp = new EventStreamCursorAdapter.ContentTextureInfo(ssb.getExpansionTValue(), ssb.getPreviewExpandTextureCoordinateIntervalBegin(), ssb.getPreviewExpandTextureCoordinateIntervalEnd());
                                    bundle.glBundle.mTextureInfo.add(temp);
                                }
                            }
                        }
                    }
                };
                ((SplineActivity) this.mContext).postToGLThread(runnable);
            }
            if (this.mSplineList != null) {
                queueEvent(new Runnable() { // from class: com.sonyericsson.timescape.ui.splineview.SplineView.4
                    @Override // java.lang.Runnable
                    public void run() {
                        SplineView.this.mSplineList.resetStoredPositions();
                    }
                });
            }
        }
    }

    public void pauseView() {
        onPause();
        get3DEngine().getRenderer().pauseRendering();
        if (this.mTextureHandler != null) {
            this.mTextureHandler.clearCaches();
        }
        TextureFactory.destroy(this, true);
    }

    public void resumeView() {
        onResume();
        setRenderMode(1);
    }

    public SplineListNode getSplineListNode() {
        return this.mSplineList;
    }

    public void setSplineListAdapter(SplineListCursorAdapter adapter) {
        if (this.mAdapter != null) {
            this.mAdapter.destroy();
        }
        this.mAdapter = adapter;
    }

    public SplineListCursorAdapter getSplineListAdapter() {
        return this.mAdapter;
    }

    public void setListBehaviourListener(OnListBehaviourListener listBehaviourListener) {
        this.mListBehaviourListener = listBehaviourListener;
    }

    public boolean onKeyBack() {
        ListBehaviourCommon behaviour;
        if (this.mSplineList == null || (behaviour = (ListBehaviourCommon) this.mSplineList.getBehaviour()) == null) {
            return false;
        }
        return behaviour.onKeyBack();
    }

    public void setSourceManager(EventStreamSourceManager sourceManager) {
        this.mEventStreamSourceManager = sourceManager;
        if (this.mSplineList != null) {
            this.mSplineList.setSourceManager(this.mEventStreamSourceManager);
        }
    }

    @Override // android.opengl.GLSurfaceView
    public void queueEvent(Runnable r) {
        super.queueEvent(r);
    }

    /* JADX WARN: Type inference failed for: r0v0, types: [com.sonyericsson.timescape.ui.splineview.SplineView$5] */
    public void createTheSpline() {
        new Thread() { // from class: com.sonyericsson.timescape.ui.splineview.SplineView.5
            @Override // java.lang.Thread, java.lang.Runnable
            public void run() {
                final Bitmap tileMaskBitmap = SplineView.this.getTileMaskBitmap(SplineView.this.mContext);
                final Bitmap frameBitmap = SplineView.this.getFrameBitmap(SplineView.this.mContext, true);
                if (tileMaskBitmap != null && frameBitmap != null) {
                    SplineView.this.mTextureHandler.initFallbackTextures(SplineView.this.mContext, SplineActivityBundle.getInstance());
                    SplineView.this.queueEvent(new Runnable() { // from class: com.sonyericsson.timescape.ui.splineview.SplineView.5.1
                        @Override // java.lang.Runnable
                        public void run() {
                            SplineView.this.createSpline(tileMaskBitmap, frameBitmap);
                        }
                    });
                }
            }
        }.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized Bitmap getFrameBitmap(Context context, boolean decodeIfPossible) {
        if (this.mFrameBitmap == null) {
            SplineActivityBundle bundle = SplineActivityBundle.getInstance();
            if (bundle.mConfigurationChanged && bundle.mFrameBitmap != null) {
                this.mFrameBitmap = bundle.mFrameBitmap;
            } else if (decodeIfPossible) {
                try {
                    this.mFrameBitmap = BitmapFactory.decodeResource(context.getResources(), R.drawable.ts_tile_frame);
                } catch (OutOfMemoryError e) {
                    Log.e(TimescapeApplication.Config.LOG_TAG, "Failed to create mFrameBitmap", e);
                }
            }
        }
        return this.mFrameBitmap;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized Bitmap getTileMaskBitmap(Context context) {
        if (this.mTileMaskBitmap == null) {
            try {
                this.mTileMaskBitmap = BitmapFactory.decodeResource(context.getResources(), R.drawable.tile_mask);
            } catch (OutOfMemoryError e) {
                Log.e(TimescapeApplication.Config.LOG_TAG, "Failed to create mTileMaskBitmap", e);
            }
        }
        return this.mTileMaskBitmap;
    }

    @Override // android.view.View, android.view.KeyEvent.Callback
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (this.mSplineList == null || !this.mSplineList.onKeyDown(keyCode)) {
            return super.onKeyDown(keyCode, event);
        }
        return true;
    }

    private boolean isRtlLanguage(String theLanguage) {
        if (theLanguage == null) {
            return false;
        }
        if (!theLanguage.equals("ara") && !theLanguage.equals("heb") && !theLanguage.equals("fas")) {
            return false;
        }
        return true;
    }
}
