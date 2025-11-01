package com.sonyericsson.timescape.ui.adapter.utilities;

import android.content.Context;
import android.database.ContentObserver;
import android.database.Cursor;
import android.os.Handler;
import android.util.Pair;
import com.sonyericsson.timescape.ui.adapter.utilities.EventStreamContentProvider;
import com.sonyericsson.timescape.ui.adapter.utilities.SourceCache;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

/* loaded from: classes.dex */
public class PluginCache {
    private static final int ONCHANGE_DELAY = 500;
    private static PluginCache mInstance = new PluginCache();
    private Context mContext;
    private boolean mInitialized;
    private Timer mTimer;
    private List<Plugin> mPlugins = new ArrayList();
    private final Object mLock = new Object();
    private final List<PluginChangeListener> mListeners = new ArrayList();
    private ContentObserver mObserver = new ContentObserver(new Handler()) { // from class: com.sonyericsson.timescape.ui.adapter.utilities.PluginCache.1
        @Override // android.database.ContentObserver
        public void onChange(boolean selfChange) {
            if (PluginCache.this.mTimer != null) {
                PluginCache.this.mTimer.cancel();
                PluginCache.this.mTimer.purge();
                PluginCache.this.mTimer = null;
            }
            PluginCache.this.mTimer = new Timer();
            PluginCache.this.mTimer.schedule(new TimerTask() { // from class: com.sonyericsson.timescape.ui.adapter.utilities.PluginCache.1.1
                @Override // java.util.TimerTask, java.lang.Runnable
                public void run() {
                    if (PluginCache.this.mContext != null) {
                        Cursor cursor = null;
                        try {
                            cursor = PluginCache.this.getCursor(PluginCache.this.mContext);
                            PluginCache.this.refreshPluginList(cursor);
                            synchronized (PluginCache.this.mLock) {
                                for (PluginChangeListener listener : PluginCache.this.mListeners) {
                                    listener.onPluginChange();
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

    public interface PluginChangeListener {
        void onPluginChange();
    }

    public static class Plugin implements Comparable<Plugin> {
        public final int apiVersion;
        public final String configActivityName;
        public final int configState;
        public final String configurationText;
        public final String iconUri;
        public final int id;
        public final String name;
        public final String packageName;
        public final String pluginKey;
        public final int statusSupport;
        public final int statusTextMaxLength;

        public Plugin(int id, int statusSupport, int configState, int apiVersion, String pluginKey, String packageName, String configActivityName, int statusTextMaxLength, String name, String configurationText, String iconUri) {
            this.id = id;
            this.statusSupport = statusSupport;
            this.configState = configState;
            this.apiVersion = apiVersion;
            this.pluginKey = pluginKey;
            this.packageName = packageName;
            this.configActivityName = configActivityName;
            this.statusTextMaxLength = statusTextMaxLength;
            this.name = name;
            this.configurationText = configurationText;
            this.iconUri = iconUri;
        }

        @Override // java.lang.Comparable
        public int compareTo(Plugin another) {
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
            return (o instanceof Plugin) && compareTo((Plugin) o) == 0;
        }

        public int hashCode() {
            return this.name.hashCode();
        }
    }

    private PluginCache() {
    }

    public static PluginCache getInstance() {
        return mInstance;
    }

    public void setContext(Context context) {
        synchronized (this.mLock) {
            this.mContext = context;
        }
    }

    public void addListener(PluginChangeListener listener) {
        if (listener == null) {
            throw new IllegalArgumentException("listener is null");
        }
        synchronized (this.mLock) {
            if (!this.mListeners.contains(listener)) {
                this.mListeners.add(listener);
            }
        }
    }

    public void removeListener(PluginChangeListener listener) {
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
                refreshPluginList(cursor);
                if (cursor != null) {
                    cursor.close();
                }
                this.mContext.getContentResolver().registerContentObserver(EventStreamContentProvider.Uris.PLUGIN_URI, true, this.mObserver);
                this.mInitialized = true;
            }
            return z;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }

    public boolean isInitialized() {
        return this.mInitialized;
    }

    public List<Plugin> getPlugins() {
        if (!this.mInitialized) {
            throw new IllegalArgumentException("PluginCache not initialized");
        }
        List<Plugin> list = new ArrayList<>();
        synchronized (this.mLock) {
            for (int i = 0; i < this.mPlugins.size(); i++) {
                list.add(this.mPlugins.get(i));
            }
        }
        return list;
    }

    public List<Pair<Plugin, SourceCache.Source>> getPluginSourceList() {
        List<Pair<Plugin, SourceCache.Source>> linkTable = new ArrayList<>();
        SourceCache sourceCache = SourceCache.getInstance();
        List<SourceCache.Source> sources = sourceCache.getSources();
        List<Plugin> plugins = getPlugins();
        int pluginCount = plugins.size();
        int sourceCount = sources.size();
        for (int p = 0; p < pluginCount; p++) {
            Plugin plugin = plugins.get(p);
            for (int s = 0; s < sourceCount; s++) {
                SourceCache.Source source = sources.get(s);
                if (source.pluginId == plugin.id) {
                    linkTable.add(new Pair<>(plugin, source));
                }
            }
        }
        return linkTable;
    }

    public Plugin getPluginFromSource(long sourceId) {
        SourceCache sourceCache = SourceCache.getInstance();
        List<SourceCache.Source> sources = sourceCache.getSources();
        List<Plugin> plugins = getPlugins();
        SourceCache.Source source = null;
        Iterator i$ = sources.iterator();
        while (true) {
            if (!i$.hasNext()) {
                break;
            }
            SourceCache.Source s = i$.next();
            if (s.id == sourceId) {
                source = s;
                break;
            }
        }
        if (source == null) {
            return null;
        }
        for (Plugin p : plugins) {
            if (p.id == source.pluginId) {
                return p;
            }
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public Cursor getCursor(Context context) {
        return this.mContext.getContentResolver().query(EventStreamContentProvider.Uris.PLUGIN_URI, null, null, null, null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refreshPluginList(Cursor cursor) {
        if (cursor != null) {
            synchronized (this.mLock) {
                this.mPlugins.clear();
                if (cursor.moveToFirst()) {
                    do {
                        int id = cursor.getInt(cursor.getColumnIndexOrThrow("_id"));
                        int statusSupport = cursor.getInt(cursor.getColumnIndexOrThrow(EventStreamContentProvider.PluginColumns.STATUS_SUPPORT));
                        int configState = cursor.getInt(cursor.getColumnIndexOrThrow(EventStreamContentProvider.PluginColumns.CONFIGURATION_STATE));
                        int apiVersion = cursor.getInt(cursor.getColumnIndexOrThrow(EventStreamContentProvider.PluginColumns.API_VERSION));
                        String pluginKey = cursor.getString(cursor.getColumnIndexOrThrow("plugin_key"));
                        String packageName = cursor.getString(cursor.getColumnIndexOrThrow(EventStreamContentProvider.PluginColumns.PACKAGE_NAME));
                        String configActivityName = cursor.getString(cursor.getColumnIndexOrThrow(EventStreamContentProvider.PluginColumns.CONFIGURATION_ACTIVITY));
                        int statusTextMaxLength = cursor.getInt(cursor.getColumnIndexOrThrow(EventStreamContentProvider.PluginColumns.STATUS_TEXT_MAX_LENGTH));
                        String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                        String configurationText = cursor.getString(cursor.getColumnIndexOrThrow(EventStreamContentProvider.PluginColumns.CONFIGURATION_TEXT));
                        String iconUri = cursor.getString(cursor.getColumnIndexOrThrow("icon_uri"));
                        Plugin plugin = new Plugin(id, statusSupport, configState, apiVersion, pluginKey, packageName, configActivityName, statusTextMaxLength, name, configurationText, iconUri);
                        this.mPlugins.add(plugin);
                    } while (cursor.moveToNext());
                }
            }
        }
    }
}
