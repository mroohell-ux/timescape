package com.sonyericsson.timescape.ui.settings;

import android.app.ActionBar;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.preference.PreferenceActivity;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.TextView;
import com.sonyericsson.timescape.splinelist.SplineListCursorAdapter;
import com.sonyericsson.timescape.ui.R;
import com.sonyericsson.timescape.ui.SplineActivity;
import com.sonyericsson.timescape.ui.TimescapeApplication;
import com.sonyericsson.timescape.ui.adapter.utilities.DBUtilities;
import com.sonyericsson.timescape.ui.adapter.utilities.SourceCache;
import com.sonyericsson.timescape.ui.util.TimescapePreferences;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/* loaded from: classes.dex */
public class SettingsActivity extends PreferenceActivity {
    private static final int AUTOMATIC_ITEM_POSITION = 1;
    private static final int FILTER_CONTENT_POSITION = 1;
    private static final String LOG_TAG = "Timescape UI: SettingsActivity";
    private static final int MANUAL_ITEM_POSITION = 0;
    private static final int SCHEDULE_UPDATES_POSITION = 0;
    public static final int SETTINGS_ACTIVITY_RESULT = 1;
    private static final int SETUP_SERVICES_POSITION = 2;
    static final int SYNC_TYPE_NOT_INITIALIZED = -1;
    protected AlertDialog mFilterContentDialog;
    protected boolean[] mFilterDialogCheckedItems;
    private List<FilterItem> mFilters;
    protected AlertDialog mScheduleUpdatesDialog;
    int mSyncType = -1;
    private int mSelectedItem = 0;
    private final Handler mMainHandler = new Handler();

    @Override // android.preference.PreferenceActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.settings);
        ActionBar bar = getActionBar();
        bar.setDisplayHomeAsUpEnabled(true);
        new AsyncFilterDialogHandler().executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, new Void[0]);
        new ManualUpdateInitializationHandler().executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, getApplicationContext());
    }

    @Override // android.preference.PreferenceActivity, android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() != 16908332) {
            return super.onOptionsItemSelected(item);
        }
        Intent intent = new Intent();
        intent.setComponent(new ComponentName(this, (Class<?>) SplineActivity.class));
        intent.setFlags(67108864);
        startActivity(intent);
        finish();
        return true;
    }

    private boolean isFilterChecked() {
        boolean checkFound = false;
        int i = 0;
        while (!checkFound && i < this.mFilters.size()) {
            if (this.mFilterDialogCheckedItems[i]) {
                checkFound = true;
            } else {
                i++;
            }
        }
        return checkFound;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleFilterDialogEnabledOKButton() {
        Button button = this.mFilterContentDialog.getButton(-1);
        if (button != null) {
            button.setEnabled(isFilterChecked());
        }
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        ListAdapter adapter = createSettingsListAdapter();
        setListAdapter(adapter);
        if (this.mFilterContentDialog != null && !this.mFilterContentDialog.isShowing()) {
            new AsyncFilterDialogHandler().executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, new Void[0]);
        }
        TimescapeApplication.startMonkeyOrientationTimer(this);
    }

    @Override // android.app.Activity
    protected void onPause() {
        TimescapeApplication.stopMonkeyOrientationTimer();
        super.onPause();
    }

    @Override // android.preference.PreferenceActivity, android.app.ListActivity, android.app.Activity
    protected void onDestroy() {
        super.onDestroy();
        if (this.mScheduleUpdatesDialog != null) {
            this.mScheduleUpdatesDialog.dismiss();
            this.mScheduleUpdatesDialog = null;
        }
        if (this.mFilterContentDialog != null) {
            this.mFilterContentDialog.dismiss();
            this.mFilterContentDialog = null;
        }
    }

    @Override // android.preference.PreferenceActivity, android.app.ListActivity
    protected void onListItemClick(ListView listView, View view, int position, long id) {
        super.onListItemClick(listView, view, position, id);
        if (position == 0) {
            if (this.mScheduleUpdatesDialog == null) {
                this.mScheduleUpdatesDialog = createScheduleUpdatesDialog(true);
            }
            if (this.mScheduleUpdatesDialog != null) {
                this.mScheduleUpdatesDialog.show();
                return;
            }
            return;
        }
        if (position == 1) {
            if (this.mFilterContentDialog != null) {
                this.mFilterContentDialog.show();
            }
        } else if (position == 2) {
            Intent intent = new Intent(getApplicationContext(), (Class<?>) SetupServicesActivity.class);
            intent.putExtra(SetupServicesActivity.INTENT_EXTRA_DONE_ACTION, 1);
            try {
                startActivity(intent);
            } catch (ActivityNotFoundException e) {
                Log.e(LOG_TAG, "SetupServices Activity not found, could not be started");
            }
        }
    }

    private ListAdapter createSettingsListAdapter() {
        String[] settingFrom = {"title_key", "summary_key"};
        int[] settingTo = {R.id.preference_title, R.id.preference_summary};
        List<Map<String, String>> data = new ArrayList<>();
        Map<String, String> map = new HashMap<>();
        map.put("title_key", getResources().getString(R.string.ts_schedule_updates_txt));
        map.put("summary_key", getResources().getString(R.string.ts_select_when_to_update_txt));
        data.add(map);
        Map<String, String> map2 = new HashMap<>();
        map2.put("title_key", getResources().getString(R.string.ts_filter_timescape_content_txt));
        map2.put("summary_key", getResources().getString(R.string.ts_select_filter_txt));
        data.add(map2);
        Map<String, String> map3 = new HashMap<>();
        map3.put("title_key", getResources().getString(R.string.ts_set_up_services_txt));
        data.add(map3);
        ListAdapter adapter = new SimpleAdapter(this, data, R.layout.settings_preference, settingFrom, settingTo) { // from class: com.sonyericsson.timescape.ui.settings.SettingsActivity.1
            @Override // android.widget.SimpleAdapter, android.widget.Adapter
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, null, parent);
                CharSequence text = ((TextView) view.findViewById(R.id.preference_summary)).getText();
                if (text == null || text.equals(SplineListCursorAdapter.MAIN_SPLINE_SERVICE_ID)) {
                    view.findViewById(R.id.preference_summary).setVisibility(8);
                } else {
                    view.findViewById(R.id.preference_summary).setVisibility(0);
                }
                return view;
            }

            @Override // android.widget.SimpleAdapter, android.widget.Adapter
            public int getCount() {
                return 3;
            }
        };
        return adapter;
    }

    protected AlertDialog createScheduleUpdatesDialog(boolean resetSelectedItem) {
        if (this.mSyncType == -1) {
            return null;
        }
        if (resetSelectedItem) {
            if (this.mSyncType == 0) {
                this.mSelectedItem = 0;
            } else {
                this.mSelectedItem = 1;
            }
        }
        DialogInterface.OnClickListener radioBtnClickListener = new DialogInterface.OnClickListener() { // from class: com.sonyericsson.timescape.ui.settings.SettingsActivity.2
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(final DialogInterface dialog, int which) {
                if (which == 0) {
                    SettingsActivity.this.mSyncType = 0;
                } else {
                    SettingsActivity.this.mSyncType = 1;
                }
                TimescapePreferences.setSyncSettingType(SettingsActivity.this, SettingsActivity.this.mSyncType);
                SettingsActivity.this.mMainHandler.post(new Runnable() { // from class: com.sonyericsson.timescape.ui.settings.SettingsActivity.2.1
                    @Override // java.lang.Runnable
                    public void run() {
                        dialog.dismiss();
                    }
                });
            }
        };
        CharSequence[] scheduleItems = {getResources().getString(R.string.ts_manually_txt), getResources().getString(R.string.ts_automatically_txt)};
        DialogInterface.OnClickListener scheduleUpdatesCancel = new DialogInterface.OnClickListener() { // from class: com.sonyericsson.timescape.ui.settings.SettingsActivity.3
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                SettingsActivity.this.mScheduleUpdatesDialog = null;
            }
        };
        DialogInterface.OnCancelListener scheduleUpdatesOnCancelListener = new DialogInterface.OnCancelListener() { // from class: com.sonyericsson.timescape.ui.settings.SettingsActivity.4
            @Override // android.content.DialogInterface.OnCancelListener
            public void onCancel(DialogInterface arg0) {
                SettingsActivity.this.mScheduleUpdatesDialog = null;
            }
        };
        return new AlertDialog.Builder(this, R.style.SEMCThemeAlertDialog).setSingleChoiceItems(scheduleItems, this.mSelectedItem, radioBtnClickListener).setNegativeButton(R.string.gui_cancel_txt, scheduleUpdatesCancel).setTitle(R.string.ts_schedule_updates_popup_txt).setOnCancelListener(scheduleUpdatesOnCancelListener).create();
    }

    protected AlertDialog createFilterContentDialog() {
        if (this.mFilters == null) {
            return null;
        }
        this.mFilterDialogCheckedItems = new boolean[this.mFilters.size()];
        for (int i = 0; i < this.mFilters.size(); i++) {
            this.mFilterDialogCheckedItems[i] = this.mFilters.get(i).mEnabled;
        }
        CharSequence[] items = new CharSequence[this.mFilters.size()];
        for (int i2 = 0; i2 < this.mFilters.size(); i2++) {
            items[i2] = this.mFilters.get(i2).mSourceName;
        }
        DialogInterface.OnClickListener onClickListener = new DialogInterface.OnClickListener() { // from class: com.sonyericsson.timescape.ui.settings.SettingsActivity.5
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                for (int i3 = 0; i3 < SettingsActivity.this.mFilterDialogCheckedItems.length; i3++) {
                    final FilterItem item = (FilterItem) SettingsActivity.this.mFilters.get(i3);
                    boolean listItemChecked = SettingsActivity.this.mFilterDialogCheckedItems[i3];
                    if (item != null && item.mEnabled != listItemChecked) {
                        final int enableValue = listItemChecked ? 1 : 0;
                        Thread thread = new Thread(new Runnable() { // from class: com.sonyericsson.timescape.ui.settings.SettingsActivity.5.1
                            @Override // java.lang.Runnable
                            public void run() {
                                DBUtilities.getInstance().updateSourceEnabledValue(SettingsActivity.this, String.valueOf(item.mSourceId), enableValue);
                            }
                        });
                        thread.start();
                        ((FilterItem) SettingsActivity.this.mFilters.get(i3)).mEnabled = listItemChecked;
                    }
                }
            }
        };
        DialogInterface.OnMultiChoiceClickListener checkboxClickListener = new DialogInterface.OnMultiChoiceClickListener() { // from class: com.sonyericsson.timescape.ui.settings.SettingsActivity.6
            @Override // android.content.DialogInterface.OnMultiChoiceClickListener
            public void onClick(DialogInterface dialog, int which, boolean isChecked) {
                SettingsActivity.this.handleFilterDialogEnabledOKButton();
            }
        };
        DialogInterface.OnCancelListener onCancelListener = new DialogInterface.OnCancelListener() { // from class: com.sonyericsson.timescape.ui.settings.SettingsActivity.7
            @Override // android.content.DialogInterface.OnCancelListener
            public void onCancel(DialogInterface arg0) {
                SettingsActivity.this.mFilterContentDialog = null;
                SettingsActivity.this.mFilterDialogCheckedItems = null;
                new AsyncFilterDialogHandler().executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, new Void[0]);
            }
        };
        DialogInterface.OnClickListener onNegativeClickListener = new DialogInterface.OnClickListener() { // from class: com.sonyericsson.timescape.ui.settings.SettingsActivity.8
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                SettingsActivity.this.mFilterContentDialog = null;
                SettingsActivity.this.mFilterDialogCheckedItems = null;
                new AsyncFilterDialogHandler().executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, new Void[0]);
            }
        };
        return new AlertDialog.Builder(this, R.style.SEMCThemeAlertDialog).setMultiChoiceItems(items, this.mFilterDialogCheckedItems, checkboxClickListener).setNegativeButton(R.string.gui_cancel_txt, onNegativeClickListener).setPositiveButton(R.string.gui_ok_txt, onClickListener).setOnCancelListener(onCancelListener).setTitle(R.string.ts_filter_timescape_content_txt).create();
    }

    static class FilterItem {
        boolean mEnabled;
        int mSourceId;
        String mSourceName;

        FilterItem() {
        }
    }

    private class AsyncFilterDialogHandler extends AsyncTask<Void, Void, List<FilterItem>> {
        SourceCache mSourceCache;

        private AsyncFilterDialogHandler() {
        }

        @Override // android.os.AsyncTask
        protected void onPreExecute() {
            this.mSourceCache = SourceCache.getInstance();
            this.mSourceCache.setContext(SettingsActivity.this.getApplicationContext());
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public List<FilterItem> doInBackground(Void... arg0) {
            return getFilterItems();
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(List<FilterItem> result) {
            if (result != null) {
                SettingsActivity.this.mFilters = result;
                SettingsActivity.this.mFilterContentDialog = SettingsActivity.this.createFilterContentDialog();
                return;
            }
            SettingsActivity.this.finish();
        }

        private List<FilterItem> getFilterItems() {
            List<FilterItem> filters = new ArrayList<>();
            boolean initialized = this.mSourceCache.isInitialized();
            if (!initialized) {
                initialized = this.mSourceCache.init();
            }
            if (initialized) {
                List<SourceCache.Source> sources = this.mSourceCache.getSources();
                Collections.sort(sources);
                for (int i = 0; i < sources.size(); i++) {
                    SourceCache.Source source = sources.get(i);
                    FilterItem item = new FilterItem();
                    item.mSourceId = source.id;
                    item.mSourceName = source.name;
                    item.mEnabled = source.enabled;
                    filters.add(item);
                }
                return filters;
            }
            return null;
        }
    }

    private class ManualUpdateInitializationHandler extends AsyncTask<Context, Void, Void> {
        private ManualUpdateInitializationHandler() {
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public Void doInBackground(Context... arg0) {
            SettingsActivity.this.mSyncType = TimescapePreferences.getSyncSettingType(arg0[0]);
            return null;
        }
    }
}
