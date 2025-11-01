package com.sonyericsson.timescape.ui.texture;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Paint;
import android.opengl.GLES20;
import com.sonyericsson.timescape.SplineActivityBundle;
import com.sonyericsson.timescape.ui.R;
import com.sonyericsson.timescape.ui.splineview.SplineView;
import com.sonyericsson.ui3d.core.adt.WorkTask;
import com.sonyericsson.ui3d.core.adt.WorkingQueue;
import com.sonyericsson.ui3d.core.texture.Texture;
import com.sonyericsson.ui3d.core.util.UI3DUtil;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;

/* loaded from: classes.dex */
public class TextureHandler {
    private static final boolean DEBUG_INDEX_LABEL_ACTIVATED = false;
    private static final int DEFAULT_TILE_BACKGROUND_RESOURCE = 2130837507;
    public static final int MAX_CACHE_SIZE = 50;
    public static final Bitmap.Config TEXTURE_TYPE_NON_TRANSPARENT = Bitmap.Config.RGB_565;
    public static final Bitmap.Config TEXTURE_TYPE_TRANSPARENT = Bitmap.Config.ARGB_4444;
    private Context mContext;
    private Bitmap mDefaultContactBitmap;
    private Texture mFallbackBackgroundTexture;
    private Texture mFallbackContentTexture;
    private Texture mPreviewOverlayTexture;
    private SplineView mSplineView;
    private WorkingQueue mTextureDelayedDestroyWorkingQueue;
    private boolean mAlive = true;
    private LinkedList<Integer> mTextureIDsToDelete = new LinkedList<>();
    private Map<String, Texture> mCachedBackgroundTextures = Collections.synchronizedMap(new HashMap());
    private Map<String, Texture> mCachedContentTextures = Collections.synchronizedMap(new HashMap());
    private Paint mPaint = new Paint();

    public TextureHandler(Context context, SplineView splineView) {
        this.mContext = context;
        this.mSplineView = splineView;
        this.mPaint.setTextSize(90.0f);
        this.mPaint.setColor(-16777216);
        this.mTextureDelayedDestroyWorkingQueue = new WorkingQueue();
        if (this.mTextureDelayedDestroyWorkingQueue != null) {
            this.mTextureDelayedDestroyWorkingQueue.start();
        }
    }

    public synchronized void initFallbackTextures(Context context, SplineActivityBundle bundle) {
        this.mFallbackBackgroundTexture = new Texture(-1);
        if (bundle != null && bundle.mDefaultContactBitmap != null) {
            this.mDefaultContactBitmap = bundle.mDefaultContactBitmap;
        } else if (this.mDefaultContactBitmap == null) {
            getDefaultContactBitmap(context, true);
        }
        this.mFallbackBackgroundTexture.setBitmap(this.mDefaultContactBitmap);
        this.mFallbackContentTexture = new Texture(-1);
        Bitmap fallbackContentBitmap = Bitmap.createBitmap(2, 1, TEXTURE_TYPE_TRANSPARENT);
        fallbackContentBitmap.eraseColor(0);
        this.mFallbackContentTexture.setBitmap(fallbackContentBitmap);
        this.mAlive = true;
    }

    public synchronized Bitmap getDefaultContactBitmap(Context context, boolean decodeIfPossible) {
        if (this.mDefaultContactBitmap == null && decodeIfPossible) {
            this.mDefaultContactBitmap = BitmapFactory.decodeResource(context.getResources(), getDefaultBackgroundId());
        }
        return this.mDefaultContactBitmap;
    }

    private Texture getFromCache(Map<String, Texture> cachedContentTextures, String textureURL) {
        Texture cachedTexture = cachedContentTextures.get(textureURL);
        if (cachedTexture == null) {
            return null;
        }
        cachedTexture.setLastAccess(UI3DUtil.getMilliSecondsAsLong());
        return cachedTexture;
    }

    public synchronized Texture getTextureForContent(String textureURL) {
        Texture cachedTexture;
        cachedTexture = getFromCache(this.mCachedContentTextures, textureURL);
        return cachedTexture;
    }

    public synchronized Texture getNewTextureForContent(int listPosition, String cacheKey, Bitmap bitmap, Object associatedCustomContent) {
        Texture texture;
        if (!isAlive()) {
            texture = null;
        } else {
            texture = generateTexture(cacheKey, bitmap, false, this.mCachedContentTextures, this.mFallbackContentTexture.getTextureID());
            texture.setCustomData(associatedCustomContent);
        }
        return texture;
    }

    public synchronized Texture getDefaultTextureForContent() {
        return this.mFallbackContentTexture;
    }

    public synchronized Texture getPreviewOverlayTexture() {
        return this.mPreviewOverlayTexture;
    }

    public synchronized Texture getNewPreviewOverlayTexture(Bitmap bitmap) {
        final Texture newTexture;
        if (!isAlive()) {
            newTexture = null;
        } else if (this.mPreviewOverlayTexture != null) {
            newTexture = this.mPreviewOverlayTexture;
        } else {
            newTexture = new Texture(this.mFallbackContentTexture.getTextureID());
            this.mPreviewOverlayTexture = newTexture;
            newTexture.setBitmap(bitmap);
            this.mSplineView.queueEvent(new Runnable() { // from class: com.sonyericsson.timescape.ui.texture.TextureHandler.1
                @Override // java.lang.Runnable
                public void run() {
                    if (GLES20.glGetError() == 0) {
                        newTexture.assignTextureId(true);
                    }
                }
            });
        }
        return newTexture;
    }

    public synchronized Texture getTextureForBackground(String textureURL) {
        Texture cachedTexture;
        cachedTexture = getFromCache(this.mCachedBackgroundTextures, textureURL);
        return cachedTexture;
    }

    public synchronized Texture getNewTextureForBackground(int listPosition, String cacheKey, Bitmap bitmap) {
        Texture cachedTexture;
        if (!isAlive()) {
            cachedTexture = null;
        } else {
            cachedTexture = getFromCache(this.mCachedBackgroundTextures, cacheKey);
            if (cachedTexture == null) {
                Texture texture = generateTexture(cacheKey, bitmap, true, this.mCachedBackgroundTextures, this.mFallbackBackgroundTexture.getTextureID());
                cachedTexture = texture;
            }
        }
        return cachedTexture;
    }

    public synchronized Texture getDefaultTextureForBackground() {
        return this.mFallbackBackgroundTexture;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void deleteTextureID(int textureId, boolean deleteImmediately) {
        this.mTextureIDsToDelete.add(Integer.valueOf(textureId));
        if (deleteImmediately) {
            processTextureIDsToDelete();
        }
    }

    private synchronized void processTextureIDsToDelete() {
        this.mSplineView.queueEvent(new Runnable() { // from class: com.sonyericsson.timescape.ui.texture.TextureHandler.2
            @Override // java.lang.Runnable
            public void run() {
                synchronized (TextureHandler.this) {
                    boolean errorEncountered = false;
                    while (!errorEncountered) {
                        if (TextureHandler.this.mTextureIDsToDelete.size() <= 0) {
                            break;
                        }
                        if (GLES20.glGetError() != 0) {
                            errorEncountered = true;
                        }
                        if (!errorEncountered) {
                            Integer textureID = (Integer) TextureHandler.this.mTextureIDsToDelete.getFirst();
                            int[] textureIDs = {textureID.intValue()};
                            boolean success = UI3DUtil.glDeleteTexturesTraced(1, textureIDs, 0);
                            errorEncountered = !success;
                            if (!errorEncountered) {
                                TextureHandler.this.mTextureIDsToDelete.removeFirst();
                            }
                        }
                    }
                }
            }
        });
    }

    public synchronized void destroy() {
        if (this.mSplineView != null) {
            clearCaches();
            if (this.mTextureDelayedDestroyWorkingQueue != null) {
                this.mTextureDelayedDestroyWorkingQueue.destroy();
                this.mTextureDelayedDestroyWorkingQueue = null;
            }
        }
    }

    public synchronized void clearCaches() {
        this.mCachedBackgroundTextures.clear();
        this.mCachedContentTextures.clear();
        this.mFallbackBackgroundTexture = null;
        this.mFallbackContentTexture = null;
        this.mPreviewOverlayTexture = null;
        this.mAlive = false;
    }

    private void cleanupCache(Map<String, Texture> cache) {
        if (cache.size() > 50) {
            ArrayList<Texture> cachedTextures = new ArrayList<>(cache.values());
            Collections.sort(cachedTextures, new Comparator<Texture>() { // from class: com.sonyericsson.timescape.ui.texture.TextureHandler.3
                @Override // java.util.Comparator
                public int compare(Texture texture, Texture texture1) {
                    return (int) (texture.getLastAccess() - texture1.getLastAccess());
                }
            });
            while (cachedTextures.size() > 50) {
                Texture texture = cachedTextures.remove(0);
                if (texture != null) {
                    if (isValidTileTextureToDeleteDynamically(texture)) {
                        deleteTextureID(texture.getTextureID(), false);
                    }
                    cache.remove(texture.getKey());
                }
            }
            processTextureIDsToDelete();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized boolean isValidTileTextureToDeleteDynamically(Texture texture) {
        boolean needsToBeDeleted;
        needsToBeDeleted = !texture.needsRefresh();
        if (this.mFallbackBackgroundTexture != null && texture.getTextureID() == this.mFallbackBackgroundTexture.getTextureID()) {
            needsToBeDeleted = false;
        }
        if (this.mFallbackContentTexture != null) {
            if (texture.getTextureID() == this.mFallbackContentTexture.getTextureID()) {
                needsToBeDeleted = false;
            }
        }
        return needsToBeDeleted;
    }

    private synchronized Texture generateTexture(final String cacheKey, Bitmap bitmap, final boolean recycleBitmap, final Map<String, Texture> cache, int fallbackTexture) {
        final Texture newTexture;
        final Texture previousTexture = getFromCache(cache, cacheKey);
        int initialTempTextureId = previousTexture != null ? previousTexture.getTextureID() : fallbackTexture;
        newTexture = new Texture(initialTempTextureId);
        newTexture.setKey(cacheKey);
        newTexture.setLastAccess(UI3DUtil.getMilliSecondsAsLong());
        newTexture.setBitmap(bitmap);
        if (bitmap == null) {
            bitmap = BitmapFactory.decodeResource(this.mContext.getResources(), getDefaultBackgroundId());
        }
        newTexture.setBitmap(bitmap);
        this.mSplineView.queueEvent(new Runnable() { // from class: com.sonyericsson.timescape.ui.texture.TextureHandler.4
            @Override // java.lang.Runnable
            public void run() {
                if (GLES20.glGetError() == 0 && newTexture.needsRefresh()) {
                    newTexture.assignTextureId(recycleBitmap);
                }
                if (previousTexture != null) {
                    cache.remove(cacheKey);
                }
                cache.put(cacheKey, newTexture);
            }
        });
        if (previousTexture != null) {
            this.mTextureDelayedDestroyWorkingQueue.addWork(new WorkTask(null) { // from class: com.sonyericsson.timescape.ui.texture.TextureHandler.5
                @Override // com.sonyericsson.ui3d.core.adt.WorkTask
                public void execute() throws InterruptedException {
                    try {
                        Thread.sleep(150L);
                    } catch (InterruptedException e) {
                    }
                    if (TextureHandler.this.isValidTileTextureToDeleteDynamically(previousTexture)) {
                        TextureHandler.this.deleteTextureID(previousTexture.getTextureID(), true);
                    }
                }
            });
        }
        cleanupCache(cache);
        return newTexture;
    }

    private static int getDefaultBackgroundId() {
        return R.drawable.semc_contact_default;
    }

    /* JADX WARN: Removed duplicated region for block: B:10:0x000c  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public synchronized boolean isAlive() {
        /*
            r1 = this;
            monitor-enter(r1)
            boolean r0 = r1.mAlive     // Catch: java.lang.Throwable -> Le
            if (r0 == 0) goto Lc
            com.sonyericsson.ui3d.core.adt.WorkingQueue r0 = r1.mTextureDelayedDestroyWorkingQueue     // Catch: java.lang.Throwable -> Le
            if (r0 == 0) goto Lc
            r0 = 1
        La:
            monitor-exit(r1)
            return r0
        Lc:
            r0 = 0
            goto La
        Le:
            r0 = move-exception
            monitor-exit(r1)
            throw r0
        */
        throw new UnsupportedOperationException("Method not decompiled: com.sonyericsson.timescape.ui.texture.TextureHandler.isAlive():boolean");
    }
}
