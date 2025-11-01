package com.sonyericsson.timescape.ui.adapter.utilities;

import android.content.Context;
import android.database.ContentObserver;
import android.database.Cursor;
import android.os.Handler;
import com.sonyericsson.timescape.ui.adapter.utilities.EventStreamContentProvider;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

/* loaded from: classes.dex */
public class SourceCache {
    private static final int ONCHANGE_DELAY = 500;
    private static SourceCache mInstance = new SourceCache();
    private Context mContext;
    private boolean mInitialized;
    private Timer mTimer;
    private List<Source> mSources = new ArrayList();
    private final Object mLock = new Object();
    private final List<SourceChangeListener> mListeners = new ArrayList();
    private ContentObserver mObserver = new ContentObserver(new Handler()) { // from class: com.sonyericsson.timescape.ui.adapter.utilities.SourceCache.1
        @Override // android.database.ContentObserver
        public void onChange(boolean selfChange) {
            if (SourceCache.this.mTimer != null) {
                SourceCache.this.mTimer.cancel();
                SourceCache.this.mTimer.purge();
                SourceCache.this.mTimer = null;
            }
            SourceCache.this.mTimer = new Timer();
            SourceCache.this.mTimer.schedule(new TimerTask() { // from class: com.sonyericsson.timescape.ui.adapter.utilities.SourceCache.1.1
                @Override // java.util.TimerTask, java.lang.Runnable
                public void run() {
                    if (SourceCache.this.mContext != null) {
                        Cursor cursor = null;
                        try {
                            cursor = SourceCache.this.getCursor(SourceCache.this.mContext);
                            SourceCache.this.refreshSourceList(cursor);
                            synchronized (SourceCache.this.mLock) {
                                for (SourceChangeListener listener : SourceCache.this.mListeners) {
                                    listener.onSourceChange();
                                }
                            }
                        } finally {
                            if (cursor != null) {
                                cursor.close();
                            }
                        }
                    }
                }
            }, 500L);
        }
    };

    public interface SourceChangeListener {
        void onSourceChange();
    }

    public static class Source implements Comparable<Source> {
        public final String currentStatus;
        public final boolean enabled;
        public final String iconUri;
        public final int id;
        public final String name;
        public final int pluginId;
        public final long statusTimestamp;

        public Source(int id, boolean enabled, int pluginId, String currentStatus, String iconUri, String name, long statusTimestamp) {
            this.id = id;
            this.enabled = enabled;
            this.pluginId = pluginId;
            this.currentStatus = currentStatus;
            this.iconUri = iconUri;
            this.name = name;
            this.statusTimestamp = statusTimestamp;
        }

        @Override // java.lang.Comparable
        public int compareTo(Source another) {
            if (another == null) {
                throw new NullPointerException("comparabel is null");
            }
            if (this.name != null && another.name != null) {
                return this.name.compareTo(another.name);
            }
            if (this.name == null && another.name != null) {
                return -1;
            }
            if (this.name != null && another.name == null) {
                return 1;
            }
            return 0;
        }

        public boolean equals(Object o) {
            return (o instanceof Source) && compareTo((Source) o) == 0;
        }

        public int hashCode() {
            return this.name.hashCode();
        }
    }

    private SourceCache() {
    }

    public static SourceCache getInstance() {
        return mInstance;
    }

    public void setContext(Context context) {
        synchronized (this.mLock) {
            this.mContext = context;
        }
    }

    public void addListener(SourceChangeListener listener) {
        if (listener == null) {
            throw new IllegalArgumentException("listener is null");
        }
        synchronized (this.mLock) {
            if (!this.mListeners.contains(listener)) {
                this.mListeners.add(listener);
            }
        }
    }

    public void removeListener(SourceChangeListener listener) {
        if (listener == null) {
            throw new IllegalArgumentException("listener is null");
        }
        synchronized (this.mLock) {
            this.mListeners.remove(listener);
        }
    }

    public boolean init() {
        boolean z = true;
        Cursor cursor = null;
        if (this.mContext == null) {
            throw new IllegalStateException("Context is null!");
        }
        try {
            cursor = getCursor(this.mContext);
            if (cursor == null) {
                z = false;
            } else {
                refreshSourceList(cursor);
                if (cursor != null) {
                    cursor.close();
                }
                this.mContext.getContentResolver().registerContentObserver(EventStreamContentProvider.Uris.SOURCE_URI, true, this.mObserver);
                this.mInitialized = true;
            }
            return z;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }

    public List<Source> getSources() {
        if (!this.mInitialized) {
            throw new IllegalArgumentException("SourceCache not initialized");
        }
        List<Source> sources = new ArrayList<>();
        synchronized (this.mLock) {
            int count = this.mSources.size();
            for (int i = 0; i < count; i++) {
                sources.add(this.mSources.get(i));
            }
        }
        return sources;
    }

    public Source getEnabledSource(int pos) {
        if (!this.mInitialized) {
            throw new IllegalArgumentException("SourceCache not initialized");
        }
        Source source = null;
        synchronized (this.mLock) {
            int enabledPos = 0;
            for (int i = 0; i < this.mSources.size(); i++) {
                source = this.mSources.get(i);
                if (source.enabled) {
                    if (enabledPos == pos) {
                        break;
                    }
                    enabledPos++;
                }
            }
        }
        return source;
    }

    public int getEnabledSourceCount() {
        if (!this.mInitialized) {
            throw new IllegalArgumentException("SourceCache not initialized");
        }
        int count = 0;
        synchronized (this.mLock) {
            for (int i = 0; i < this.mSources.size(); i++) {
                if (this.mSources.get(i).enabled) {
                    count++;
                }
            }
        }
        return count;
    }

    public boolean isInitialized() {
        return this.mInitialized;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public Cursor getCursor(Context context) {
        return context.getContentResolver().query(EventStreamContentProvider.Uris.SOURCE_URI, null, null, null, "name ASC");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refreshSourceList(Cursor cursor) {
        if (cursor != null) {
            synchronized (this.mLock) {
                this.mSources.clear();
                if (cursor.moveToFirst()) {
                    do {
                        int id = cursor.getInt(cursor.getColumnIndexOrThrow("_id"));
                        boolean enabled = cursor.getShort(cursor.getColumnIndexOrThrow(EventStreamContentProvider.SourceColumns.ENABLED)) == 1;
                        int pluginId = cursor.getInt(cursor.getColumnIndexOrThrow("plugin_id"));
                        String currentStatus = cursor.getString(cursor.getColumnIndexOrThrow(EventStreamContentProvider.SourceColumns.CURRENT_STATUS));
                        String iconUri = cursor.getString(cursor.getColumnIndexOrThrow("icon_uri"));
                        String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                        long statusTimestamp = cursor.getLong(cursor.getColumnIndexOrThrow(EventStreamContentProvider.SourceColumns.STATUS_TIMESTAMP));
                        Source source = new Source(id, enabled, pluginId, currentStatus, iconUri, name, statusTimestamp);
                        this.mSources.add(source);
                    } while (cursor.moveToNext());
                }
            }
        }
    }
}
