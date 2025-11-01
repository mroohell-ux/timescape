package com.sonyericsson.timescape;

import android.graphics.Bitmap;
import com.sonyericsson.timescape.ui.adapter.EventStreamCursorAdapter;
import java.util.ArrayList;

/* loaded from: classes.dex */
public class SplineActivityBundle {
    private static SplineActivityBundle oneInstance = new SplineActivityBundle();
    public boolean mCanSendStatusUpdates;
    public boolean mConfigurationChanged = false;
    public Bitmap mFrameBitmap = null;
    public Bitmap mDefaultContactBitmap = null;
    public GLBundle glBundle = null;

    private SplineActivityBundle() {
    }

    public static SplineActivityBundle getInstance() {
        if (oneInstance.glBundle == null) {
            oneInstance.glBundle = new GLBundle();
        }
        return oneInstance;
    }

    public static class GLBundle {
        public boolean mLastLanguageWasRtl;
        public int mLastOrientation;
        public boolean mPreviewMode;
        public String mSourceId;
        public int mSplineItemIndex;
        public ArrayList<EventStreamCursorAdapter.ContentTextureInfo> mTextureInfo;

        public GLBundle() {
            this.mPreviewMode = false;
            this.mSplineItemIndex = 0;
            this.mSourceId = null;
            this.mTextureInfo = null;
            this.mLastLanguageWasRtl = false;
            this.mLastOrientation = 0;
            this.mTextureInfo = new ArrayList<>();
            this.mPreviewMode = false;
            this.mSplineItemIndex = 0;
            this.mSourceId = null;
            this.mLastLanguageWasRtl = false;
            this.mLastOrientation = 0;
        }
    }

    public void reset() {
        this.mConfigurationChanged = false;
        this.mFrameBitmap = null;
        this.mDefaultContactBitmap = null;
        this.glBundle.mTextureInfo = null;
        this.glBundle = null;
        this.mCanSendStatusUpdates = false;
    }
}
