package com.sonyericsson.timescape.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.util.Pair;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.ViewStub;
import com.sonyericsson.timescape.SplineActivityBundle;
import com.sonyericsson.timescape.splinelist.SplineListCursorAdapter;
import com.sonyericsson.timescape.ui.TimescapeApplication;
import com.sonyericsson.timescape.ui.adapter.EventStreamCursorAdapter;
import com.sonyericsson.timescape.ui.adapter.utilities.ChangeSourceEvent;
import com.sonyericsson.timescape.ui.adapter.utilities.EventStreamContentProvider;
import com.sonyericsson.timescape.ui.adapter.utilities.EventStreamSourceManager;
import com.sonyericsson.timescape.ui.adapter.utilities.PluginCache;
import com.sonyericsson.timescape.ui.adapter.utilities.SourceCache;
import com.sonyericsson.timescape.ui.observers.EventStreamObservers;
import com.sonyericsson.timescape.ui.settings.SettingsActivity;
import com.sonyericsson.timescape.ui.settings.SetupServicesActivity;
import com.sonyericsson.timescape.ui.splineview.SplineView;
import com.sonyericsson.timescape.ui.status.StatusUpdateServicesActivity;
import com.sonyericsson.timescape.ui.texture.TextureHandler;
import com.sonyericsson.timescape.ui.util.TimescapePreferences;
import com.sonyericsson.timescape.ui.welcome.WelcomeActivity;
import com.sonyericsson.ui3d.core.util.UI3DUtil;
import java.util.List;
import java.util.concurrent.CountDownLatch;

/* loaded from: classes.dex */
public class SplineActivity extends Activity implements SplineView.SplineViewListener, EventStreamObservers.ChangeListener {
    protected static final int DIALOG_NO_STATUS_UPDATE_ACCOUNT_REGISTERED = 0;
    private static final int MENU_ITEM_REFRESH = 2;
    private static final int MENU_ITEM_SETTINGS = 3;
    private static final int MENU_ITEM_UPDATE_STATUS = 1;
    private static final String TAG = "SplineActivity";
    private EventStreamSourceManager mEventStreamSourceManager;
    private FacetsHandler mFacetsHandler;
    private SplineView mSplineView;
    private boolean mIsSourceTableChanged = false;
    private boolean mIsEventTableChanged = false;
    private boolean mIsPaused = false;
    private Handler mHandler = null;
    private boolean mSendingRefresh = false;
    private final CountDownLatch mSplineCreatedLatch = new CountDownLatch(1);
    private boolean mCachingCommenced = false;

    @Override // android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.mHandler = new Handler();
        boolean firstTimeStarted = TimescapePreferences.isFirstTimeStarting(this);
        if (firstTimeStarted) {
            Intent welcomeActivity = new Intent(this, (Class<?>) WelcomeActivity.class);
            startActivity(welcomeActivity);
            finish();
            return;
        }
        setContentView(R.layout.opengl);
        this.mSplineView = (SplineView) findViewById(R.id.glsurfaceview);
        this.mSplineView.setSplineViewListener(this);
        this.mSplineView.setFocusableInTouchMode(true);
        if (getLastNonConfigurationInstance() == null) {
            SplineActivityBundle.getInstance().reset();
        }
    }

    public void postToGLThread(Runnable runnable) {
        this.mSplineView.queueEvent(runnable);
    }

    @Override // android.app.Activity
    public Object onRetainNonConfigurationInstance() {
        SplineActivityBundle bundle = SplineActivityBundle.getInstance();
        bundle.mConfigurationChanged = true;
        return bundle;
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        EventStreamObservers observers = EventStreamObservers.getInstance();
        if (observers != null) {
            observers.unRegisterObservers(this);
            observers.removeListener(this);
        }
        SplineActivityBundle bundle = SplineActivityBundle.getInstance();
        boolean restart = false;
        if (bundle != null) {
            restart = bundle.mConfigurationChanged;
        }
        if (this.mSplineView != null) {
            this.mSplineView.onDestroy(restart);
        }
        super.onDestroy();
    }

    @Override // android.app.Activity
    protected void onPause() {
        this.mIsPaused = true;
        if (this.mSplineView != null) {
            this.mSplineView.pauseView();
        }
        if (this.mFacetsHandler != null) {
            this.mFacetsHandler.setPaused(true);
        }
        TimescapeApplication.stopMonkeyOrientationTimer();
        super.onPause();
    }

    @Override // android.app.Activity
    protected void onResume() {
        this.mIsPaused = false;
        if (this.mSplineView != null) {
            this.mSplineView.resumeView();
        }
        if (this.mFacetsHandler != null) {
            this.mFacetsHandler.setPaused(false);
        }
        this.mHandler.post(new Runnable() { // from class: com.sonyericsson.timescape.ui.SplineActivity.1
            @Override // java.lang.Runnable
            public void run() {
                if (SplineActivity.this.mHandler != null) {
                    SplineActivity.this.performEventStreamChanges();
                }
            }
        });
        TimescapeApplication.startMonkeyOrientationTimer(this);
        super.onResume();
    }

    @Override // android.app.Activity
    public boolean onCreateOptionsMenu(Menu menu) {
        super.onCreateOptionsMenu(menu);
        menu.add(0, 2, 0, R.string.ts_options_refresh_txt).setIcon(R.drawable.ts_menu_update_spline_icn);
        menu.add(0, 1, 0, R.string.ts_update_status_txt).setIcon(R.drawable.ts_menu_update_status_icn);
        menu.add(0, 3, 0, R.string.ts_options_settings_txt).setIcon(R.drawable.ts_menu_settings_icn);
        return true;
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case 1:
                if (PluginCache.getInstance().isInitialized()) {
                    startStatusUpdateServicesActivity();
                    break;
                }
                break;
            case 2:
                if (!this.mSendingRefresh && PluginCache.getInstance().isInitialized() && SourceCache.getInstance().isInitialized()) {
                    this.mSendingRefresh = true;
                    new AsyncRefreshBroadcastHandler().executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, this);
                    break;
                }
                break;
            case 3:
                if (PluginCache.getInstance().isInitialized() && SourceCache.getInstance().isInitialized()) {
                    Intent intent = new Intent(getApplicationContext(), (Class<?>) SettingsActivity.class);
                    startActivity(intent);
                    break;
                }
                break;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override // android.app.Activity
    public Dialog onCreateDialog(int id) {
        switch (id) {
            case 0:
                DialogInterface.OnClickListener registerAccount = new DialogInterface.OnClickListener() { // from class: com.sonyericsson.timescape.ui.SplineActivity.2
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialog, int which) {
                        Intent intent = new Intent(SplineActivity.this.getApplicationContext(), (Class<?>) SetupServicesActivity.class);
                        SplineActivity.this.startActivity(intent);
                    }
                };
                return new AlertDialog.Builder(this, R.style.SEMCThemeAlertDialog).setNegativeButton(R.string.gui_cancel_txt, (DialogInterface.OnClickListener) null).setPositiveButton(R.string.gui_ok_txt, registerAccount).setMessage(R.string.ts_register_account_txt).setTitle(R.string.ts_no_account_registered_txt).create();
            default:
                throw new IllegalArgumentException("unknown dialog");
        }
    }

    private boolean canSendStatusUpdates() {
        PluginCache pluginCache = PluginCache.getInstance();
        if (!pluginCache.isInitialized()) {
            return false;
        }
        List<PluginCache.Plugin> plugins = pluginCache.getPlugins();
        for (int i = 0; i < plugins.size(); i++) {
            PluginCache.Plugin plugin = plugins.get(i);
            if (plugin.statusSupport == 1 && plugin.configState != 1) {
                return true;
            }
        }
        return false;
    }

    @Override // android.app.Activity, android.view.Window.Callback
    public boolean dispatchKeyEvent(KeyEvent event) {
        UI3DUtil.enableRedraw();
        int keyCode = event.getKeyCode();
        int action = event.getAction();
        if (keyCode == 4 || keyCode == 67 || keyCode == 55) {
            if (action == 1) {
                if (this.mSplineView != null && this.mSplineView.onKeyBack()) {
                    return true;
                }
                if (this.mEventStreamSourceManager != null && !this.mEventStreamSourceManager.getCurrentServiceId().equals(SplineListCursorAdapter.MAIN_SPLINE_SERVICE_ID)) {
                    ChangeSourceEvent changeSourceEvent = new ChangeSourceEvent();
                    changeSourceEvent.eventType = 1;
                    int currentSourcePos = this.mEventStreamSourceManager.getPositionBySourceId(this.mEventStreamSourceManager.getCurrentServiceId());
                    int numberOfSources = this.mEventStreamSourceManager.getServiceCount();
                    if (currentSourcePos < numberOfSources / 2) {
                        changeSourceEvent.direction = 2;
                    } else {
                        changeSourceEvent.direction = 1;
                    }
                    changeSourceEvent.position = 0;
                    this.mEventStreamSourceManager.addChangeSourceEvent(changeSourceEvent);
                    return true;
                }
            }
        } else if (action == 0) {
            switch (keyCode) {
                case 29:
                case 30:
                case 31:
                case 32:
                case 33:
                case 34:
                case 35:
                case 36:
                case 37:
                case 38:
                case 39:
                case 40:
                case 41:
                case 42:
                case 43:
                case 44:
                case 45:
                case 46:
                case 47:
                case 48:
                case 49:
                case TextureHandler.MAX_CACHE_SIZE /* 50 */:
                case 51:
                case 52:
                case 53:
                case 54:
                case 62:
                case 75:
                case 100:
                    if (!PluginCache.getInstance().isInitialized()) {
                        return true;
                    }
                    startStatusUpdateServicesActivity();
                    return true;
                default:
                    if (this.mSplineView.onKeyDown(keyCode, event)) {
                        return true;
                    }
                    break;
            }
        }
        return super.dispatchKeyEvent(event);
    }

    @Override // com.sonyericsson.timescape.ui.splineview.SplineView.SplineViewListener
    public void onBackgroundCreated() {
        runOnUiThread(new Runnable() { // from class: com.sonyericsson.timescape.ui.SplineActivity.3
            @Override // java.lang.Runnable
            public void run() {
                SplineConfigurationTask sct = SplineActivity.this.createSplineConfigurationTask(SplineActivity.this.mCachingCommenced);
                if (sct != null) {
                    sct.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, new Void[0]);
                }
            }
        });
    }

    @Override // com.sonyericsson.timescape.ui.splineview.SplineView.SplineViewListener
    public void onSplineCreated() {
        this.mSplineCreatedLatch.countDown();
    }

    @Override // com.sonyericsson.timescape.ui.observers.EventStreamObservers.ChangeListener
    public void onChange(boolean sourcesChanged, boolean eventsChanged, boolean pluginsChanged) {
        if (sourcesChanged || eventsChanged) {
            if (sourcesChanged) {
                this.mIsSourceTableChanged = sourcesChanged;
            }
            if (eventsChanged) {
                this.mIsEventTableChanged = eventsChanged;
            }
            if (!this.mIsPaused) {
                this.mHandler.post(new Runnable() { // from class: com.sonyericsson.timescape.ui.SplineActivity.4
                    @Override // java.lang.Runnable
                    public void run() {
                        if (SplineActivity.this.mHandler != null) {
                            SplineActivity.this.performEventStreamChanges();
                        }
                    }
                });
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void performEventStreamChanges() {
        if (this.mEventStreamSourceManager != null) {
            if (this.mIsSourceTableChanged) {
                boolean isSourceUpdated = this.mEventStreamSourceManager.updateSources(null);
                if (!isSourceUpdated) {
                    this.mEventStreamSourceManager.updateEvents();
                }
            } else if (this.mIsEventTableChanged) {
                this.mEventStreamSourceManager.updateEvents();
            }
            this.mIsSourceTableChanged = false;
            this.mIsEventTableChanged = false;
        }
    }

    private void startStatusUpdateServicesActivity() {
        if (canSendStatusUpdates()) {
            Intent intent = new Intent(this, (Class<?>) StatusUpdateServicesActivity.class);
            startActivity(intent);
        } else {
            showDialog(0);
        }
    }

    public SplineView getSplineViewAfterCreated() throws InterruptedException {
        try {
            this.mSplineCreatedLatch.await();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return this.mSplineView;
    }

    private class AsyncRefreshBroadcastHandler extends AsyncTask<SplineActivity, Void, Void> {
        private AsyncRefreshBroadcastHandler() {
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public Void doInBackground(SplineActivity... arg0) {
            sendRefreshBroadcast(arg0[0]);
            return null;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(Void arg) {
            SplineActivity.this.mSendingRefresh = false;
        }

        private void sendRefreshBroadcast(SplineActivity activity) {
            Intent broadcast = new Intent(EventStreamContentProvider.OutgoingIntents.REFRESH_REQUEST_INTENT);
            broadcast.addFlags(32);
            PluginCache pluginCache = PluginCache.getInstance();
            List<Pair<PluginCache.Plugin, SourceCache.Source>> linkTable = pluginCache.getPluginSourceList();
            for (int i = 0; i < linkTable.size(); i++) {
                Pair<PluginCache.Plugin, SourceCache.Source> pair = linkTable.get(i);
                if (((SourceCache.Source) pair.second).enabled) {
                    String packageName = ((PluginCache.Plugin) pair.first).packageName;
                    String pluginKey = ((PluginCache.Plugin) pair.first).pluginKey;
                    broadcast.setPackage(packageName);
                    if (pluginKey != null && !pluginKey.equals(SplineListCursorAdapter.MAIN_SPLINE_SERVICE_ID)) {
                        broadcast.putExtra("plugin_key", pluginKey);
                    }
                    SplineActivity.this.sendBroadcast(broadcast);
                }
            }
        }
    }

    private class SplineConfigurationTask extends AsyncTask<Void, Void, Boolean> {
        private PluginCache mPluginCache;
        private SourceCache mSourceCache;

        private SplineConfigurationTask() {
        }

        @Override // android.os.AsyncTask
        protected void onPreExecute() {
            this.mSourceCache = SourceCache.getInstance();
            this.mSourceCache.setContext(SplineActivity.this.getApplicationContext());
            this.mPluginCache = PluginCache.getInstance();
            this.mPluginCache.setContext(SplineActivity.this.getApplicationContext());
            SplineActivity.this.mCachingCommenced = true;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public Boolean doInBackground(Void... params) {
            boolean result = true;
            if (!this.mSourceCache.isInitialized()) {
                result = this.mSourceCache.init();
            }
            if (result && !this.mPluginCache.isInitialized()) {
                result = this.mPluginCache.init();
            }
            return Boolean.valueOf(result);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(Boolean result) {
            if (result == null || !result.booleanValue()) {
                Log.e(TimescapeApplication.Config.LOG_TAG, "Failed to initialize spline caches");
                SplineActivity.this.finish();
                return;
            }
            EventStreamObservers observers = EventStreamObservers.getInstance();
            if (observers != null) {
                observers.registerObservers(SplineActivity.this);
                observers.addListener(SplineActivity.this);
            }
            SplineActivityBundle bundle = SplineActivityBundle.getInstance();
            inflateStubViews();
            EventStreamCursorAdapter adapter = new EventStreamCursorAdapter(SplineActivity.this, null, SplineActivity.this.mSplineView.getTextureHandler());
            SplineActivity.this.mSplineView.setSplineListAdapter(adapter);
            StatusHandler statusHandler = new StatusHandler(SplineActivity.this);
            statusHandler.init();
            statusHandler.updateStatus(0);
            boolean showFacets = false;
            String sourceId = null;
            if (bundle != null && bundle.glBundle != null) {
                showFacets = !bundle.glBundle.mPreviewMode;
                sourceId = bundle.glBundle.mSourceId;
            }
            SplineActivity.this.mFacetsHandler = new FacetsHandler(SplineActivity.this, SplineActivity.this.mSplineView, statusHandler, showFacets);
            SplineActivity.this.mEventStreamSourceManager = new EventStreamSourceManager(SplineActivity.this.mFacetsHandler, SplineActivity.this.mSplineView, SplineActivity.this, sourceId);
            SplineActivity.this.mFacetsHandler.setSourceManager(SplineActivity.this.mEventStreamSourceManager);
            SplineActivity.this.mSplineView.setSourceManager(SplineActivity.this.mEventStreamSourceManager);
            SplineActivity.this.mEventStreamSourceManager.updateSources(sourceId);
            SplineActivity.this.mSplineView.createTheSpline();
            SplineActivity.this.mCachingCommenced = false;
            super.onPostExecute((SplineConfigurationTask) result);
        }

        private void inflateStubViews() {
            ViewStub stubView = (ViewStub) SplineActivity.this.findViewById(R.id.status_row_stub);
            if (stubView != null) {
                stubView.inflate();
            }
            ViewStub stubView2 = (ViewStub) SplineActivity.this.findViewById(R.id.facets_stub);
            if (stubView2 != null) {
                stubView2.inflate();
            }
        }
    }

    SplineConfigurationTask createSplineConfigurationTask(boolean isCaching) {
        if (!isCaching) {
            SplineConfigurationTask configurationTask = new SplineConfigurationTask();
            return configurationTask;
        }
        return null;
    }
}
