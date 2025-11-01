package com.sonyericsson.timescape.ui.status;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputFilter;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import com.sonyericsson.timescape.splinelist.SplineListCursorAdapter;
import com.sonyericsson.timescape.ui.R;
import com.sonyericsson.timescape.ui.TimescapeApplication;
import com.sonyericsson.timescape.ui.adapter.utilities.EventStreamContentProvider;
import com.sonyericsson.timescape.ui.adapter.utilities.PluginCache;
import java.util.List;

/* loaded from: classes.dex */
public class StatusUpdateTextActivity extends Activity implements View.OnClickListener {
    private static final String LOG_TAG = "SplineView: StatusUpdateTextActivity";
    private int mEditTextMaxLength;
    private boolean mIsPosting;
    private String[] mPackages;
    private EditText mStatusUpdateEditText;

    @Override // android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!PluginCache.getInstance().isInitialized()) {
            Log.e(LOG_TAG, "onCreate() called hence that plugin cache is not initialized, closing activity.");
            finish();
            return;
        }
        requestWindowFeature(1);
        setContentView(R.layout.status_update_text_input);
        Button postBtn = (Button) findViewById(R.id.status_update_text_post_btn);
        postBtn.setOnClickListener(this);
        Button cancelBtn = (Button) findViewById(R.id.status_update_text_cancel_btn);
        cancelBtn.setOnClickListener(this);
        this.mStatusUpdateEditText = (EditText) findViewById(R.id.status_update_text_edit_field);
        if (getIntent().hasExtra("extra_status_update_services")) {
            this.mPackages = (String[]) getIntent().getExtras().get("extra_status_update_services");
            this.mEditTextMaxLength = getMaxTextSize(this.mPackages);
            if (this.mEditTextMaxLength != 0) {
                InputFilter[] filters = {new InputFilter.LengthFilter(this.mEditTextMaxLength)};
                this.mStatusUpdateEditText.setFilters(filters);
            }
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

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        if (!this.mIsPosting) {
            this.mIsPosting = true;
            if (view.getId() == R.id.status_update_text_post_btn) {
                String statusUpdateMessage = this.mStatusUpdateEditText.getText().toString();
                if (statusUpdateMessage == null || statusUpdateMessage.equals(SplineListCursorAdapter.MAIN_SPLINE_SERVICE_ID)) {
                    Toast.makeText(this, R.string.ts_empty_status_message_error_txt, 0).show();
                    this.mIsPosting = false;
                    return;
                }
                Intent intent = new Intent(EventStreamContentProvider.OutgoingIntents.STATUS_UPDATE_INTENT);
                intent.putExtra(EventStreamContentProvider.IntentData.EXTRA_STATUS_UPDATE_MESSAGE, statusUpdateMessage);
                intent.addFlags(32);
                if (this.mPackages == null || this.mPackages.length == 0) {
                    Log.e(LOG_TAG, "No packages were selected onPost, this shall not be able to happen since the button shall be disabled");
                    this.mIsPosting = false;
                    return;
                }
                String[] arr$ = this.mPackages;
                for (String packageName : arr$) {
                    setPackageAndPluginKey(packageName, intent);
                    sendBroadcast(intent);
                }
                setResult(-1);
                this.mIsPosting = false;
                finish();
                return;
            }
            if (view.getId() == R.id.status_update_text_cancel_btn) {
                setResult(0);
                this.mIsPosting = false;
                finish();
            }
        }
    }

    private void setPackageAndPluginKey(String packageName, Intent intent) {
        List<PluginCache.Plugin> plugins = PluginCache.getInstance().getPlugins();
        PluginCache.Plugin plugin = null;
        for (int i = 0; i < plugins.size(); i++) {
            PluginCache.Plugin plugin2 = plugins.get(i);
            plugin = plugin2;
            if (plugin.packageName != null && plugin.packageName.equals(packageName)) {
                break;
            }
        }
        if (plugin != null) {
            String pluginKey = plugin.pluginKey;
            if (pluginKey != null && !pluginKey.equals(SplineListCursorAdapter.MAIN_SPLINE_SERVICE_ID)) {
                intent.putExtra("plugin_key", pluginKey);
            }
            intent.setPackage(packageName);
        }
    }

    private int getMaxTextSize(String[] packageArray) {
        List<PluginCache.Plugin> plugins = PluginCache.getInstance().getPlugins();
        PluginCache.Plugin foundPlugin = null;
        for (int i = 0; i < plugins.size(); i++) {
            PluginCache.Plugin plugin = plugins.get(i);
            for (String selectedPackage : packageArray) {
                if (selectedPackage.equals(plugin.packageName) && plugin.statusTextMaxLength > 0 && (foundPlugin == null || foundPlugin.statusTextMaxLength > plugin.statusTextMaxLength)) {
                    foundPlugin = plugin;
                }
            }
        }
        if (foundPlugin == null) {
            return 0;
        }
        int maxTextLength = foundPlugin.statusTextMaxLength;
        return maxTextLength;
    }
}
