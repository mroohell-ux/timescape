package com.sonyericsson.timescape.ui.settings;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import com.sonyericsson.timescape.ui.util.TimescapePreferences;

/* loaded from: classes.dex */
public class MasterResetReceiver extends BroadcastReceiver {
    public static final String MASTERRESET_LOG_TAG = "TimescapeMasterReset";

    public static void masterReset(Context context) {
        TimescapePreferences.setFirstTimeStarted(context, true);
    }

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        masterReset(context);
    }
}
