package com.sonyericsson.timescape.ui;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.util.Log;
import android.util.Pair;
import android.view.View;
import android.view.animation.AlphaAnimation;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import com.sonyericsson.timescape.splinelist.SplineListCursorAdapter;
import com.sonyericsson.timescape.ui.adapter.utilities.IconHandler;
import com.sonyericsson.timescape.ui.adapter.utilities.PluginCache;
import com.sonyericsson.timescape.ui.adapter.utilities.SourceCache;
import com.sonyericsson.timescape.ui.settings.SetupServicesActivity;
import com.sonyericsson.timescape.ui.status.StatusUpdateServicesActivity;
import com.sonyericsson.ui3d.core.util.UI3DUtil;
import java.io.IOException;
import java.util.List;

/* loaded from: classes.dex */
public class StatusHandler {
    private static final int ANIMATE_TO_GONE_TIME = 300;
    private static final int ANIMATE_TO_VISIBLE_TIME = 700;
    private Context mContext;
    String mCurrentStatus = SplineListCursorAdapter.MAIN_SPLINE_SERVICE_ID;
    private Button mSetupBtn;
    private FrameLayout mStatusView;
    private boolean mStatusVisibleMode;

    public StatusHandler(Context context) {
        this.mContext = context;
    }

    public void init() {
        this.mStatusView = (FrameLayout) ((Activity) this.mContext).findViewById(R.id.status_layout);
        this.mStatusView.setVisibility(8);
        this.mStatusView.setOnClickListener(new View.OnClickListener() { // from class: com.sonyericsson.timescape.ui.StatusHandler.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (PluginCache.getInstance().isInitialized()) {
                    Intent statusUpdateIntent = new Intent();
                    statusUpdateIntent.setClass(StatusHandler.this.mContext.getApplicationContext(), StatusUpdateServicesActivity.class);
                    StatusHandler.this.mContext.startActivity(statusUpdateIntent);
                }
            }
        });
    }

    public void updateStatus(int newPos) {
        if (newPos <= 0) {
            updateConfigButton(2, 0);
            setMainSplineStatus();
            return;
        }
        int statusSupport = -1;
        int configState = -1;
        String status = null;
        int pluginId = -1;
        SourceCache.Source source = SourceCache.getInstance().getEnabledSource(newPos - 1);
        if (source != null) {
            pluginId = source.pluginId;
        }
        PluginCache pluginCache = PluginCache.getInstance();
        List<PluginCache.Plugin> plugins = pluginCache.getPlugins();
        PluginCache.Plugin plugin = null;
        for (int i = 0; i < plugins.size(); i++) {
            PluginCache.Plugin plugin2 = plugins.get(i);
            plugin = plugin2;
            if (plugin.id == pluginId) {
                break;
            }
        }
        if (plugin != null) {
            statusSupport = plugin.statusSupport;
            configState = plugin.configState;
            if (source != null) {
                status = source.currentStatus;
            }
        }
        if (statusSupport != 1 || configState == 1 || status == null) {
            this.mCurrentStatus = SplineListCursorAdapter.MAIN_SPLINE_SERVICE_ID;
            animateVisibility(8);
        } else {
            String iconUriString = null;
            if (source != null) {
                iconUriString = source.iconUri;
            }
            Bitmap pluginIconBitmap = null;
            if (iconUriString != null && !iconUriString.equals(SplineListCursorAdapter.MAIN_SPLINE_SERVICE_ID)) {
                pluginIconBitmap = IconHandler.getIcon(this.mContext, Uri.parse(iconUriString));
            }
            if (pluginIconBitmap != null) {
                ((ImageView) ((Activity) this.mContext).findViewById(R.id.status_icon)).setImageBitmap(pluginIconBitmap);
            } else {
                ((ImageView) ((Activity) this.mContext).findViewById(R.id.status_icon)).setImageBitmap(IconHandler.getDefaultIcon(this.mContext));
            }
            TextView tv = (TextView) ((Activity) this.mContext).findViewById(R.id.status);
            this.mCurrentStatus = status;
            tv.setText(status);
            animateVisibility(0);
        }
        updateConfigButton(configState, pluginId);
    }

    protected void animateVisibility(int visibility) {
        if (this.mStatusVisibleMode && visibility == 0 && this.mStatusView.getVisibility() == 8 && this.mCurrentStatus.length() > 0) {
            AlphaAnimation alpha = new AlphaAnimation(0.0f, 1.0f);
            alpha.setFillAfter(false);
            alpha.setDuration(700L);
            alpha.setStartOffset(0L);
            this.mStatusView.setAnimation(alpha);
            this.mStatusView.setVisibility(0);
            return;
        }
        if (visibility == 8 && this.mStatusView.getVisibility() == 0) {
            AlphaAnimation alpha2 = new AlphaAnimation(1.0f, 0.0f);
            alpha2.setFillAfter(false);
            alpha2.setDuration(300L);
            alpha2.setStartOffset(0L);
            this.mStatusView.setAnimation(alpha2);
            this.mStatusView.setVisibility(8);
        }
    }

    private void updateConfigButton(int configState, int pluginId) {
        this.mSetupBtn = (Button) ((Activity) this.mContext).findViewById(R.id.spline_setup_btn);
        if (configState == 1) {
            this.mSetupBtn.setVisibility(0);
            this.mSetupBtn.setFocusable(true);
            this.mSetupBtn.requestFocus();
            final Intent intent = new Intent(this.mContext.getApplicationContext(), (Class<?>) SetupServicesActivity.class);
            intent.putExtra(SetupServicesActivity.INTENT_EXTRA_PLUGIN_ID, pluginId);
            this.mSetupBtn.setOnClickListener(new View.OnClickListener() { // from class: com.sonyericsson.timescape.ui.StatusHandler.2
                @Override // android.view.View.OnClickListener
                public void onClick(View arg0) {
                    try {
                        StatusHandler.this.mContext.startActivity(intent);
                    } catch (ActivityNotFoundException e) {
                        Log.e(UI3DUtil.LOG_TAG, "StatusHandler: SetupServices Activity now found, could not be started");
                    }
                }
            });
            return;
        }
        this.mSetupBtn.setFocusable(false);
        this.mSetupBtn.setVisibility(8);
    }

    private void setMainSplineStatus() throws IOException {
        this.mCurrentStatus = SplineListCursorAdapter.MAIN_SPLINE_SERVICE_ID;
        String iconUriString = null;
        SourceCache.Source source = getMainStatusSource();
        if (source != null) {
            this.mCurrentStatus = source.currentStatus;
            iconUriString = source.iconUri;
        }
        if (this.mCurrentStatus.equals(SplineListCursorAdapter.MAIN_SPLINE_SERVICE_ID)) {
            animateVisibility(8);
            return;
        }
        Bitmap pluginIconBitmap = null;
        if (iconUriString != null && !iconUriString.equals(SplineListCursorAdapter.MAIN_SPLINE_SERVICE_ID)) {
            pluginIconBitmap = IconHandler.getIcon(this.mContext, Uri.parse(iconUriString));
        }
        if (pluginIconBitmap != null) {
            ((ImageView) ((Activity) this.mContext).findViewById(R.id.status_icon)).setImageBitmap(pluginIconBitmap);
        } else {
            ((ImageView) ((Activity) this.mContext).findViewById(R.id.status_icon)).setImageBitmap(IconHandler.getDefaultIcon(this.mContext));
        }
        TextView tv = (TextView) ((Activity) this.mContext).findViewById(R.id.status);
        tv.setText(this.mCurrentStatus);
        animateVisibility(0);
    }

    private SourceCache.Source getMainStatusSource() {
        PluginCache pluginCache = PluginCache.getInstance();
        List<Pair<PluginCache.Plugin, SourceCache.Source>> linkTable = pluginCache.getPluginSourceList();
        SourceCache.Source foundSource = null;
        for (int i = 0; i < linkTable.size(); i++) {
            Pair<PluginCache.Plugin, SourceCache.Source> pair = linkTable.get(i);
            if (((PluginCache.Plugin) pair.first).configState == 0 && ((PluginCache.Plugin) pair.first).statusSupport == 1 && ((SourceCache.Source) pair.second).enabled && ((SourceCache.Source) pair.second).statusTimestamp != 0 && ((SourceCache.Source) pair.second).currentStatus != null && (foundSource == null || foundSource.statusTimestamp < ((SourceCache.Source) pair.second).statusTimestamp)) {
                foundSource = (SourceCache.Source) pair.second;
            }
        }
        return foundSource;
    }

    public void setVisible(boolean visible) {
        this.mStatusVisibleMode = visible;
        if (visible) {
            animateVisibility(0);
        } else {
            animateVisibility(8);
        }
    }
}
