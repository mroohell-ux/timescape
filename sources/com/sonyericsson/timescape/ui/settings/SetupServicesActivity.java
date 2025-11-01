package com.sonyericsson.timescape.ui.settings;

import android.app.ListActivity;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import com.sonyericsson.timescape.splinelist.SplineListCursorAdapter;
import com.sonyericsson.timescape.ui.R;
import com.sonyericsson.timescape.ui.SplineActivity;
import com.sonyericsson.timescape.ui.TimescapeApplication;
import com.sonyericsson.timescape.ui.adapter.utilities.IconHandler;
import com.sonyericsson.timescape.ui.adapter.utilities.PluginCache;
import com.sonyericsson.timescape.ui.util.TimescapePreferences;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/* loaded from: classes.dex */
public class SetupServicesActivity extends ListActivity implements PluginCache.PluginChangeListener {
    private static final String EXTENSION_SEARCH_STRING = "market://search?q=Timescape";
    private static final String EXTENSION_SEARCH_TAG = "com.sonyericsson.timescape.extensionsearch";
    public static final int FILTER_PLUGIN_ID_NOT_SET = -1;
    public static final String INTENT_EXTRA_DONE_ACTION = "extra_done_action";
    public static final String INTENT_EXTRA_HIDE_DONE_BUTTON = "extra_hide_done_button";
    public static final int INTENT_EXTRA_NEXT_ACTIVITY_SPLINE = 1;
    public static final String INTENT_EXTRA_PLUGIN_ID = "extra_plugin_id";
    private static final String LOG_TAG = "Timescape UI: SetupServicesActivity";
    private static final String MARKET_APP_PACKAGE_NAME = "com.android.vending";
    public static final int SETUP_SERVICES_RESULT = 1;
    private StatusListAdapter mAdapter;
    private View mDoneButton;
    private View mDoneButtonContainer;
    private int mFilterPluginId = -1;
    private boolean mHideDoneButton = false;
    private int mDoneAction = -1;
    private View mExtensionFooterView = null;

    @Override // android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.setup_services);
        getActionBar().setDisplayHomeAsUpEnabled(true);
        intentExtraHandling(getIntent());
        this.mDoneButton = findViewById(R.id.setup_service_done_btn);
        this.mDoneButton.setOnClickListener(new View.OnClickListener() { // from class: com.sonyericsson.timescape.ui.settings.SetupServicesActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (SetupServicesActivity.this.mDoneAction == 1) {
                    Intent intent = new Intent(SetupServicesActivity.this.getApplicationContext(), (Class<?>) SplineActivity.class);
                    SetupServicesActivity.this.startActivity(intent);
                    SetupServicesActivity.this.finish();
                    return;
                }
                SetupServicesActivity.this.finish();
            }
        });
        TimescapePreferences.markTimescapeAsStarted(getApplicationContext());
        addExtensionFooter();
        this.mAdapter = new StatusListAdapter(getApplicationContext(), null);
        setListAdapter(this.mAdapter);
        setAdapter();
        PluginCache.getInstance().addListener(this);
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() != 16908332) {
            return super.onOptionsItemSelected(item);
        }
        Intent intent = new Intent();
        intent.setComponent(new ComponentName(this, (Class<?>) SettingsActivity.class));
        intent.setFlags(67108864);
        startActivity(intent);
        finish();
        return true;
    }

    @Override // android.app.Activity
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        intentExtraHandling(intent);
        getListView().removeFooterView(getExtensionSearchFooterView());
        addExtensionFooter();
        this.mAdapter.setPluginList(null);
        setListAdapter(this.mAdapter);
        setAdapter();
    }

    private void intentExtraHandling(Intent intent) {
        this.mFilterPluginId = -1;
        if (intent.hasExtra(INTENT_EXTRA_PLUGIN_ID)) {
            this.mFilterPluginId = intent.getExtras().getInt(INTENT_EXTRA_PLUGIN_ID);
        }
        this.mDoneAction = -1;
        if (intent.hasExtra(INTENT_EXTRA_DONE_ACTION)) {
            this.mDoneAction = intent.getExtras().getInt(INTENT_EXTRA_DONE_ACTION);
        }
        this.mHideDoneButton = false;
        if (intent.hasExtra(INTENT_EXTRA_HIDE_DONE_BUTTON)) {
            this.mHideDoneButton = intent.getExtras().getBoolean(INTENT_EXTRA_HIDE_DONE_BUTTON);
        }
    }

    @Override // android.app.Activity
    protected void onResume() {
        TimescapeApplication.startMonkeyOrientationTimer(this);
        super.onResume();
    }

    @Override // android.app.Activity
    protected void onPause() {
        TimescapeApplication.stopMonkeyOrientationTimer();
        super.onPause();
    }

    private boolean checkMarketPackage() throws PackageManager.NameNotFoundException {
        try {
            getPackageManager().getPackageInfo(MARKET_APP_PACKAGE_NAME, 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    private View getExtensionSearchFooterView() {
        if (this.mExtensionFooterView == null) {
            View v = getLayoutInflater().inflate(R.layout.settings_plugin_item, (ViewGroup) null);
            ((ImageView) v.findViewById(R.id.plugin_icon)).setImageResource(R.drawable.service_settings_extension_search_icn);
            ((TextView) v.findViewById(R.id.plugin_title)).setText(R.string.ts_set_up_services_extension_search_title_txt);
            ((TextView) v.findViewById(R.id.plugin_summary)).setText(R.string.ts_set_up_services_extension_search_summary_txt);
            v.findViewById(R.id.plugin_checkbox).setVisibility(8);
            v.setTag(EXTENSION_SEARCH_TAG);
            this.mExtensionFooterView = v;
        }
        return this.mExtensionFooterView;
    }

    private void addExtensionFooter() {
        if (this.mFilterPluginId == -1 && checkMarketPackage()) {
            getListView().addFooterView(getExtensionSearchFooterView());
        }
    }

    @Override // android.app.ListActivity, android.app.Activity
    protected void onDestroy() {
        PluginCache.getInstance().removeListener(this);
        super.onDestroy();
    }

    @Override // android.app.ListActivity
    protected void onListItemClick(ListView listView, View view, int position, long id) {
        super.onListItemClick(listView, view, position, id);
        PluginCache.Plugin plugin = (PluginCache.Plugin) getListView().getItemAtPosition(position);
        if (plugin != null) {
            ComponentName componentName = ComponentName.unflattenFromString(plugin.configActivityName);
            Intent intent = new Intent();
            intent.setComponent(componentName);
            try {
                startActivity(intent);
                return;
            } catch (ActivityNotFoundException e) {
                Log.e(LOG_TAG, "Plugin Config Activity not found, could not be started");
                return;
            }
        }
        Intent intent2 = new Intent("android.intent.action.VIEW");
        Uri uri = Uri.parse(EXTENSION_SEARCH_STRING);
        intent2.setData(uri);
        try {
            startActivity(intent2);
        } catch (Exception e2) {
            Log.e(LOG_TAG, "Could not start extension search", e2);
        }
    }

    @Override // com.sonyericsson.timescape.ui.adapter.utilities.PluginCache.PluginChangeListener
    public void onPluginChange() {
        setAdapter();
    }

    private void setAdapter() {
        runOnUiThread(new Runnable() { // from class: com.sonyericsson.timescape.ui.settings.SetupServicesActivity.2
            /* JADX WARN: Type inference failed for: r0v0, types: [com.sonyericsson.timescape.ui.settings.SetupServicesActivity$2$1] */
            @Override // java.lang.Runnable
            public void run() {
                new AsyncTask<Void, Void, Boolean>() { // from class: com.sonyericsson.timescape.ui.settings.SetupServicesActivity.2.1
                    List<PluginCache.Plugin> adapterPluginList;
                    PluginCache pluginCache;
                    List<PluginCache.Plugin> plugins;

                    @Override // android.os.AsyncTask
                    protected void onPreExecute() {
                        this.adapterPluginList = new ArrayList();
                        this.pluginCache = PluginCache.getInstance();
                        this.pluginCache.setContext(SetupServicesActivity.this.getApplicationContext());
                        super.onPreExecute();
                    }

                    /* JADX INFO: Access modifiers changed from: protected */
                    @Override // android.os.AsyncTask
                    public Boolean doInBackground(Void... params) {
                        boolean result = true;
                        if (!this.pluginCache.isInitialized()) {
                            result = this.pluginCache.init();
                        }
                        return Boolean.valueOf(result);
                    }

                    /* JADX INFO: Access modifiers changed from: protected */
                    @Override // android.os.AsyncTask
                    public void onPostExecute(Boolean result) {
                        if (result == null || !result.booleanValue()) {
                            Log.e(SetupServicesActivity.LOG_TAG, "Failed to initialize plugin cache");
                            SetupServicesActivity.this.finish();
                            return;
                        }
                        this.plugins = this.pluginCache.getPlugins();
                        int pluginId = SetupServicesActivity.this.mFilterPluginId;
                        int i = 0;
                        while (true) {
                            if (i >= this.plugins.size()) {
                                break;
                            }
                            PluginCache.Plugin plugin = this.plugins.get(i);
                            if (pluginId != -1 && plugin.configActivityName != null && !plugin.configActivityName.isEmpty() && plugin.id == pluginId) {
                                this.adapterPluginList.add(plugin);
                                break;
                            }
                            if (pluginId == -1 && plugin.configActivityName != null && !plugin.configActivityName.isEmpty()) {
                                this.adapterPluginList.add(plugin);
                            }
                            i++;
                        }
                        Collections.sort(this.adapterPluginList);
                        SetupServicesActivity.this.mAdapter.setPluginList(this.adapterPluginList);
                        if (SetupServicesActivity.this.mHideDoneButton) {
                            SetupServicesActivity.this.mDoneButton.setVisibility(8);
                        } else {
                            SetupServicesActivity.this.mDoneButton.setVisibility(0);
                        }
                    }
                }.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, new Void[0]);
            }
        });
    }

    private static class StatusListAdapter extends BaseAdapter {
        private Context mContext;
        private LayoutInflater mInflater;
        private List<PluginCache.Plugin> mPluginList;

        public StatusListAdapter(Context context, List<PluginCache.Plugin> pluginList) {
            if (context == null) {
                throw new IllegalArgumentException("context is null");
            }
            this.mContext = context;
            this.mInflater = LayoutInflater.from(this.mContext);
            this.mPluginList = pluginList;
        }

        public void setPluginList(List<PluginCache.Plugin> pluginList) {
            this.mPluginList = pluginList;
            notifyDataSetChanged();
        }

        @Override // android.widget.Adapter
        public int getCount() {
            if (this.mPluginList == null) {
                return 0;
            }
            int count = this.mPluginList.size();
            return count;
        }

        @Override // android.widget.Adapter
        public Object getItem(int position) {
            return this.mPluginList.get(position);
        }

        @Override // android.widget.Adapter
        public long getItemId(int position) {
            return this.mPluginList.get(position).id;
        }

        @Override // android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) throws IOException {
            if (convertView == null) {
                convertView = this.mInflater.inflate(R.layout.settings_plugin_item, parent, false);
            }
            PluginCache.Plugin plugin = (PluginCache.Plugin) getItem(position);
            TextView titleView = (TextView) convertView.findViewById(R.id.plugin_title);
            titleView.setText(plugin.name);
            convertView.findViewById(R.id.plugin_checkbox).setVisibility(8);
            TextView summaryView = (TextView) convertView.findViewById(R.id.plugin_summary);
            if (plugin.configurationText == null || plugin.configurationText.equals(SplineListCursorAdapter.MAIN_SPLINE_SERVICE_ID)) {
                summaryView.setVisibility(8);
            } else {
                summaryView.setVisibility(0);
                summaryView.setText(plugin.configurationText);
            }
            Bitmap pluginIconBitmap = null;
            if (plugin.iconUri != null && !plugin.iconUri.equals(SplineListCursorAdapter.MAIN_SPLINE_SERVICE_ID)) {
                pluginIconBitmap = IconHandler.getIcon(this.mContext, Uri.parse(plugin.iconUri));
            }
            if (pluginIconBitmap != null) {
                ((ImageView) convertView.findViewById(R.id.plugin_icon)).setImageBitmap(pluginIconBitmap);
            } else {
                ((ImageView) convertView.findViewById(R.id.plugin_icon)).setImageBitmap(IconHandler.getDefaultIcon(this.mContext));
            }
            return convertView;
        }
    }
}
