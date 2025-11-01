package com.sonyericsson.timescape.ui.observers;

import android.content.ContentResolver;
import android.content.Context;
import android.database.ContentObserver;
import android.os.Handler;
import com.sonyericsson.timescape.ui.adapter.utilities.EventStreamContentProvider;
import com.sonyericsson.timescape.ui.adapter.utilities.PluginCache;
import com.sonyericsson.timescape.ui.adapter.utilities.SourceCache;
import java.util.HashSet;
import java.util.Set;
import java.util.Timer;
import java.util.TimerTask;

/* loaded from: classes.dex */
public class EventStreamObservers implements PluginCache.PluginChangeListener, SourceCache.SourceChangeListener {
    private static final int EVENT_CHANGED_TYPE = 1;
    private static final int ONCHANGE_DELAY = 500;
    private static final int PLUGIN_CHANGED_TYPE = 2;
    private static final int SOURCE_CHANGED_TYPE = 0;
    private static volatile EventStreamObservers mInstance = null;
    private Timer mTimer;
    private final Set<ChangeListener> mListeners = new HashSet();
    private boolean mSourcesChanged = false;
    private boolean mEventsChanged = false;
    private boolean mPluginsChanged = false;
    private ContentObserver mEventTableObserver = new ContentObserver(new Handler()) { // from class: com.sonyericsson.timescape.ui.observers.EventStreamObservers.1
        @Override // android.database.ContentObserver
        public void onChange(boolean selfChange) {
            EventStreamObservers.this.createBulkJob(1);
        }
    };
    private ContentObserver mFriendTableObserver = new ContentObserver(new Handler()) { // from class: com.sonyericsson.timescape.ui.observers.EventStreamObservers.2
        @Override // android.database.ContentObserver
        public void onChange(boolean selfChange) {
            EventStreamObservers.this.createBulkJob(1);
        }
    };

    public interface ChangeListener {
        void onChange(boolean z, boolean z2, boolean z3);
    }

    public static EventStreamObservers getInstance() {
        if (mInstance == null) {
            mInstance = new EventStreamObservers();
        }
        return mInstance;
    }

    private EventStreamObservers() {
    }

    public void registerObservers(Context context) {
        if (context != null && context.getContentResolver() != null) {
            ContentResolver resolver = context.getContentResolver();
            PluginCache.getInstance().addListener(this);
            SourceCache.getInstance().addListener(this);
            if (this.mEventTableObserver != null) {
                resolver.registerContentObserver(EventStreamContentProvider.Uris.EVENTS_CONTENT_URI, true, this.mEventTableObserver);
            }
            if (this.mFriendTableObserver != null) {
                resolver.registerContentObserver(EventStreamContentProvider.Uris.FRIENDS_CONTENT_URI, true, this.mFriendTableObserver);
            }
        }
    }

    public void unRegisterObservers(Context context) {
        if (context != null && context.getContentResolver() != null) {
            ContentResolver resolver = context.getContentResolver();
            PluginCache.getInstance().removeListener(this);
            SourceCache.getInstance().removeListener(this);
            if (this.mEventTableObserver != null) {
                resolver.unregisterContentObserver(this.mEventTableObserver);
            }
            if (this.mFriendTableObserver != null) {
                resolver.unregisterContentObserver(this.mFriendTableObserver);
            }
        }
    }

    public synchronized boolean addListener(ChangeListener listener) {
        return listener != null ? this.mListeners.add(listener) : false;
    }

    public synchronized boolean removeListener(ChangeListener listener) {
        return listener != null ? this.mListeners.remove(listener) : false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void dispatchResult() {
        for (ChangeListener listener : this.mListeners) {
            listener.onChange(this.mSourcesChanged, this.mEventsChanged, this.mPluginsChanged);
        }
        this.mSourcesChanged = false;
        this.mEventsChanged = false;
    }

    class EventChangedTask extends TimerTask {
        EventChangedTask() {
        }

        @Override // java.util.TimerTask, java.lang.Runnable
        public void run() {
            EventStreamObservers.this.dispatchResult();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void createBulkJob(int changedType) {
        if (this.mTimer != null) {
            this.mTimer.cancel();
            this.mTimer.purge();
            this.mTimer = null;
        }
        switch (changedType) {
            case 0:
                this.mSourcesChanged = true;
                break;
            case 1:
                this.mEventsChanged = true;
                break;
            case 2:
                this.mPluginsChanged = true;
                this.mSourcesChanged = true;
                break;
        }
        this.mTimer = new Timer();
        this.mTimer.schedule(new EventChangedTask(), 500L);
    }

    @Override // com.sonyericsson.timescape.ui.adapter.utilities.PluginCache.PluginChangeListener
    public void onPluginChange() {
        createBulkJob(2);
    }

    @Override // com.sonyericsson.timescape.ui.adapter.utilities.SourceCache.SourceChangeListener
    public void onSourceChange() {
        createBulkJob(0);
    }
}
