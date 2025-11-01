package com.sonyericsson.timescape.ui.status;

import android.app.AlertDialog;
import android.app.Dialog;
import android.app.ListActivity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import com.sonyericsson.timescape.ui.R;
import com.sonyericsson.timescape.ui.TimescapeApplication;
import com.sonyericsson.timescape.ui.adapter.utilities.IconHandler;
import com.sonyericsson.timescape.ui.adapter.utilities.PluginCache;
import com.sonyericsson.timescape.ui.settings.SetupServicesActivity;
import com.sonyericsson.timescape.ui.util.TimescapePreferences;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class StatusUpdateServicesActivity extends ListActivity implements PluginCache.PluginChangeListener {
    protected static final int DIALOG_NO_STATUS_UPDATE_ACCOUNT_REGISTERED = 0;
    protected static final String INTENT_EXTRA_STATUS_UPDATE_SERVICES = "extra_status_update_services";
    private static final String LOG_TAG = "SplineView: StatusUpdateServicesActivity";
    protected static final int PREFERENCE_CHECKED = 1;
    protected static final int PREFERENCE_NOT_CHECKED = 0;
    protected static final String STATUS_UPDATE_PREFERENCE = "status_update_checkbox_";
    protected static final int STATUS_UPDATE_RESULT = 1;
    private Button mContinueButton = null;
    private Dialog mNoAccountAlertDialog = null;
    private View.OnClickListener mCancelOnClickListener = new View.OnClickListener() { // from class: com.sonyericsson.timescape.ui.status.StatusUpdateServicesActivity.1
        @Override // android.view.View.OnClickListener
        public void onClick(View arg0) {
            StatusUpdateServicesActivity.this.finish();
        }
    };
    private View.OnClickListener mContinueOnClickListener = new View.OnClickListener() { // from class: com.sonyericsson.timescape.ui.status.StatusUpdateServicesActivity.2
        @Override // android.view.View.OnClickListener
        public void onClick(View arg0) {
            List<String> packageList = StatusUpdateServicesActivity.this.getSelectedPackages();
            if (packageList == null || packageList.isEmpty()) {
                Log.e(StatusUpdateServicesActivity.LOG_TAG, "No packages were selected when pressing continue, this shall not be able to happen since the button shall be disabled");
                return;
            }
            if (!PluginCache.getInstance().isInitialized()) {
                Log.e(StatusUpdateServicesActivity.LOG_TAG, "Plugin cache is not initialized, failed to launch StatusUpdateTextActivity");
                return;
            }
            Intent intent = new Intent(StatusUpdateServicesActivity.this.getApplicationContext(), (Class<?>) StatusUpdateTextActivity.class);
            String[] packageArray = new String[packageList.size()];
            intent.putExtra(StatusUpdateServicesActivity.INTENT_EXTRA_STATUS_UPDATE_SERVICES, (String[]) packageList.toArray(packageArray));
            StatusUpdateServicesActivity.this.startActivityForResult(intent, 1);
        }
    };

    private static class ConfigurationState {
        private List<StatusListAdapter.ListItem> mItemList;

        private ConfigurationState() {
        }

        public List<StatusListAdapter.ListItem> getList() {
            return this.mItemList;
        }

        public void setList(List<StatusListAdapter.ListItem> list) {
            this.mItemList = list;
        }
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.status_update_service_list);
        this.mContinueButton = (Button) findViewById(R.id.status_update_services_continue_btn);
        Button cancelBtn = (Button) findViewById(R.id.status_update_services_cancel_btn);
        cancelBtn.setOnClickListener(this.mCancelOnClickListener);
        ConfigurationState configurationState = (ConfigurationState) getLastNonConfigurationInstance();
        if (configurationState != null && configurationState.getList() != null) {
            StatusListAdapter adapter = new StatusListAdapter(getApplicationContext());
            adapter.setList(configurationState.getList());
            setListAdapter(adapter);
            this.mContinueButton.setOnClickListener(this.mContinueOnClickListener);
            setContinueBtnState();
        } else {
            createAdaptor();
        }
        PluginCache.getInstance().addListener(this);
    }

    @Override // android.app.Activity
    protected void onResume() {
        StatusListAdapter adapter = (StatusListAdapter) getListAdapter();
        if (adapter != null && adapter.getCount() == 0) {
            showDialog(0);
        }
        TimescapeApplication.startMonkeyOrientationTimer(this);
        super.onResume();
    }

    @Override // android.app.Activity
    protected void onPause() {
        TimescapeApplication.stopMonkeyOrientationTimer();
        super.onPause();
    }

    @Override // android.app.ListActivity, android.app.Activity
    protected void onDestroy() {
        PluginCache.getInstance().removeListener(this);
        if (this.mNoAccountAlertDialog != null) {
            this.mNoAccountAlertDialog.dismiss();
            this.mNoAccountAlertDialog = null;
        }
        super.onDestroy();
    }

    @Override // android.app.Activity
    public Object onRetainNonConfigurationInstance() {
        ConfigurationState state = new ConfigurationState();
        StatusListAdapter adapter = (StatusListAdapter) getListAdapter();
        if (adapter != null) {
            state.setList(adapter.getList());
        }
        return state;
    }

    @Override // com.sonyericsson.timescape.ui.adapter.utilities.PluginCache.PluginChangeListener
    public void onPluginChange() {
        createAdaptor();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setContinueBtnState() {
        if (getSelectedPackages().isEmpty()) {
            this.mContinueButton.setEnabled(false);
        } else {
            this.mContinueButton.setEnabled(true);
        }
    }

    @Override // android.app.Activity
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        switch (requestCode) {
            case 1:
                if (resultCode == -1) {
                    finish();
                    break;
                }
                break;
        }
    }

    @Override // android.app.ListActivity
    protected void onListItemClick(ListView l, View v, int position, long id) {
        super.onListItemClick(l, v, position, id);
        CheckBox checkBox = (CheckBox) v.findViewById(R.id.plugin_checkbox);
        boolean checked = checkBox.isChecked();
        StatusListAdapter adapter = (StatusListAdapter) getListAdapter();
        if (adapter != null) {
            StatusListAdapter.ListItem item = (StatusListAdapter.ListItem) adapter.getItem(position);
            SharedPreferences preferences = getSharedPreferences(TimescapePreferences.TSPREFS, 0);
            if (checked) {
                checkBox.setChecked(false);
                preferences.edit().putInt(STATUS_UPDATE_PREFERENCE + item.pluginId, 0).apply();
            } else {
                checkBox.setChecked(true);
                preferences.edit().putInt(STATUS_UPDATE_PREFERENCE + item.pluginId, 1).apply();
            }
        }
        setContinueBtnState();
    }

    @Override // android.app.Activity
    protected Dialog onCreateDialog(int id) {
        switch (id) {
            case 0:
                DialogInterface.OnClickListener registerAccount = new DialogInterface.OnClickListener() { // from class: com.sonyericsson.timescape.ui.status.StatusUpdateServicesActivity.3
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialog, int which) {
                        Intent intent = new Intent(StatusUpdateServicesActivity.this.getApplicationContext(), (Class<?>) SetupServicesActivity.class);
                        StatusUpdateServicesActivity.this.startActivity(intent);
                    }
                };
                this.mNoAccountAlertDialog = new AlertDialog.Builder(this, R.style.SEMCThemeAlertDialog).setNegativeButton(R.string.gui_cancel_txt, (DialogInterface.OnClickListener) null).setPositiveButton(R.string.gui_ok_txt, registerAccount).setMessage(R.string.ts_register_account_txt).setTitle(R.string.ts_no_account_registered_txt).create();
                return this.mNoAccountAlertDialog;
            default:
                throw new IllegalArgumentException("unknown dialog");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public List<String> getSelectedPackages() {
        List<String> packageList = new ArrayList<>();
        StatusListAdapter adapter = (StatusListAdapter) getListAdapter();
        if (adapter != null) {
            for (StatusListAdapter.ListItem item : adapter.getList()) {
                SharedPreferences preferences = getSharedPreferences(TimescapePreferences.TSPREFS, 0);
                if (preferences.contains(STATUS_UPDATE_PREFERENCE + item.pluginId)) {
                    int isChecked = preferences.getInt(STATUS_UPDATE_PREFERENCE + item.pluginId, -1);
                    if (isChecked == 1) {
                        packageList.add(item.packageName);
                    }
                }
            }
        }
        return packageList;
    }

    private void createAdaptor() {
        runOnUiThread(new Runnable() { // from class: com.sonyericsson.timescape.ui.status.StatusUpdateServicesActivity.4
            /* JADX WARN: Type inference failed for: r0v0, types: [com.sonyericsson.timescape.ui.status.StatusUpdateServicesActivity$4$1] */
            @Override // java.lang.Runnable
            public void run() {
                new AsyncTask<Void, Void, Boolean>() { // from class: com.sonyericsson.timescape.ui.status.StatusUpdateServicesActivity.4.1
                    StatusListAdapter adapter;
                    PluginCache pluginCache;
                    List<PluginCache.Plugin> plugins;

                    @Override // android.os.AsyncTask
                    protected void onPreExecute() {
                        this.adapter = new StatusListAdapter(StatusUpdateServicesActivity.this.getApplicationContext());
                        this.pluginCache = PluginCache.getInstance();
                        this.pluginCache.setContext(StatusUpdateServicesActivity.this.getApplicationContext());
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
                            Log.e(StatusUpdateServicesActivity.LOG_TAG, "Failed to initialize plugin cache");
                            StatusUpdateServicesActivity.this.finish();
                            return;
                        }
                        this.plugins = this.pluginCache.getPlugins();
                        for (int i = 0; i < this.plugins.size(); i++) {
                            PluginCache.Plugin plugin = this.plugins.get(i);
                            if (plugin.statusSupport == 1 && plugin.configState != 1) {
                                this.adapter.addItem(plugin.iconUri, plugin.name, plugin.id, plugin.packageName);
                            }
                        }
                        if (this.adapter.getCount() != 0) {
                            if (StatusUpdateServicesActivity.this.mNoAccountAlertDialog != null) {
                                StatusUpdateServicesActivity.this.mNoAccountAlertDialog.dismiss();
                                StatusUpdateServicesActivity.this.mNoAccountAlertDialog = null;
                            }
                        } else {
                            StatusUpdateServicesActivity.this.showDialog(0);
                        }
                        StatusUpdateServicesActivity.this.setListAdapter(this.adapter);
                        StatusUpdateServicesActivity.this.mContinueButton.setOnClickListener(StatusUpdateServicesActivity.this.mContinueOnClickListener);
                        StatusUpdateServicesActivity.this.setContinueBtnState();
                    }
                }.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, new Void[0]);
            }
        });
    }

    private static class StatusListAdapter extends BaseAdapter {
        private Context mContext;
        private LayoutInflater mInflater;
        private List<ListItem> mList = new ArrayList();

        private static class ListItem {
            String iconUriString;
            String packageName;
            int pluginId;
            String title;

            private ListItem() {
            }
        }

        public StatusListAdapter(Context context) {
            if (context == null) {
                throw new IllegalArgumentException("context is null");
            }
            this.mContext = context;
            this.mInflater = LayoutInflater.from(this.mContext);
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return this.mList.size();
        }

        public void addItem(String iconUriString, String title, int pluginId, String packageName) {
            ListItem item = new ListItem();
            item.iconUriString = iconUriString;
            item.title = title;
            item.pluginId = pluginId;
            item.packageName = packageName;
            this.mList.add(item);
        }

        public List<ListItem> getList() {
            return this.mList;
        }

        public void setList(List<ListItem> itemList) {
            this.mList = itemList;
        }

        @Override // android.widget.Adapter
        public Object getItem(int position) {
            if (position >= getCount()) {
                throw new IndexOutOfBoundsException();
            }
            return this.mList.get(position);
        }

        @Override // android.widget.Adapter
        public long getItemId(int position) {
            if (position >= getCount()) {
                throw new IndexOutOfBoundsException();
            }
            return this.mList.get(position).pluginId;
        }

        @Override // android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) throws IOException {
            if (convertView == null) {
                convertView = this.mInflater.inflate(R.layout.settings_plugin_item, (ViewGroup) null);
            }
            ListItem item = (ListItem) getItem(position);
            convertView.findViewById(R.id.plugin_summary).setVisibility(8);
            if (item.title != null && item.title.length() > 0) {
                TextView titleView = (TextView) convertView.findViewById(R.id.plugin_title);
                titleView.setText(item.title);
            }
            Bitmap pluginIconBitmap = null;
            if (item.iconUriString != null && item.iconUriString.length() > 0) {
                pluginIconBitmap = IconHandler.getIcon(this.mContext, Uri.parse(item.iconUriString));
            }
            if (pluginIconBitmap != null) {
                ((ImageView) convertView.findViewById(R.id.plugin_icon)).setImageBitmap(pluginIconBitmap);
            } else {
                ((ImageView) convertView.findViewById(R.id.plugin_icon)).setImageBitmap(IconHandler.getDefaultIcon(this.mContext));
            }
            CheckBox checkBox = (CheckBox) convertView.findViewById(R.id.plugin_checkbox);
            boolean setCheckedValue = false;
            SharedPreferences preferences = this.mContext.getSharedPreferences(TimescapePreferences.TSPREFS, 0);
            if (preferences.contains(StatusUpdateServicesActivity.STATUS_UPDATE_PREFERENCE + item.pluginId)) {
                int isChecked = preferences.getInt(StatusUpdateServicesActivity.STATUS_UPDATE_PREFERENCE + item.pluginId, -1);
                if (isChecked == 1) {
                    setCheckedValue = true;
                }
            }
            checkBox.setChecked(setCheckedValue);
            return convertView;
        }
    }
}
