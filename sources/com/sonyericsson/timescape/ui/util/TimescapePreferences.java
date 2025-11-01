package com.sonyericsson.timescape.ui.util;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.util.Log;
import com.sonyericsson.timescape.ui.adapter.utilities.EventStreamContentProvider;

/* loaded from: classes.dex */
public class TimescapePreferences {
    private static final String EVENTSTREAM_PACKAGE_NAME = "com.sonyericsson.eventstream";
    public static final String FIRST_TIME_STARTED_KEY = "first_time_started";
    private static final String LOG_TAG = "Timescape UI: TimescapePreferences";
    public static final String TSPREFS = "TimescapePreferences";

    public static boolean isFirstTimeStarting(Context context) {
        SharedPreferences preferences = context.getSharedPreferences(TSPREFS, 0);
        if (preferences == null) {
            return true;
        }
        boolean firstTimeStarted = preferences.getBoolean(FIRST_TIME_STARTED_KEY, true);
        return firstTimeStarted;
    }

    public static void markTimescapeAsStarted(Context context) {
        setFirstTimeStarted(context, false);
    }

    public static void setFirstTimeStarted(Context context, boolean isFirstTimeStarted) {
        SharedPreferences preferences = context.getSharedPreferences(TSPREFS, 0);
        if (preferences != null) {
            SharedPreferences.Editor editor = preferences.edit();
            editor.putBoolean(FIRST_TIME_STARTED_KEY, isFirstTimeStarted);
            editor.apply();
        }
    }

    public static int getSyncSettingType(Context context) throws PackageManager.NameNotFoundException {
        try {
            Context eventstreamContext = context.createPackageContext("com.sonyericsson.eventstream", 0);
            SharedPreferences prefs = eventstreamContext.getSharedPreferences(EventStreamContentProvider.EventStreamPreferences.SETTING_PREFERENCE, 4);
            int syncSetting = prefs.getInt("sync_type", 0);
            return syncSetting;
        } catch (PackageManager.NameNotFoundException e) {
            Log.e(LOG_TAG, "Could not access EventStream context");
            return 0;
        }
    }

    public static void setSyncSettingType(Context context, int syncType) {
        Intent intent = new Intent(EventStreamContentProvider.OutgoingIntents.SET_SETTING_INTENT);
        intent.putExtra("sync_type", syncType);
        intent.addFlags(32);
        context.sendBroadcast(intent);
    }
}
