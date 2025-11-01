package com.sonyericsson.timescape.ui.adapter.utilities;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import com.sonyericsson.timescape.splinelist.SplineListCursorAdapter;
import com.sonyericsson.timescape.ui.adapter.utilities.EventStreamContentProvider;

/* loaded from: classes.dex */
public class DBUtilities {
    private static final int EVENT_QUERY_LIMIT = 150;
    private static DBUtilities mDBUtilitiesInstance;

    public static DBUtilities getInstance() {
        if (mDBUtilitiesInstance == null) {
            mDBUtilitiesInstance = new DBUtilities();
        }
        return mDBUtilitiesInstance;
    }

    public static void setInstance(DBUtilities dbUtilities) {
        mDBUtilitiesInstance = dbUtilities;
    }

    public Cursor querySplineEventCursor(Context context, String sourceId) {
        return (sourceId == null || sourceId.equals(SplineListCursorAdapter.MAIN_SPLINE_SERVICE_ID)) ? eventSourceViewQuery(context) : eventSourceViewQuery(context, sourceId);
    }

    public Cursor queryFriendCursor(Context context, String[] projection, String selection, String[] selectionArgs) {
        return context.getContentResolver().query(EventStreamContentProvider.Uris.FRIENDS_CONTENT_URI, projection, selection, selectionArgs, null);
    }

    private Cursor eventSourceViewQuery(Context context) {
        Uri uri = EventStreamContentProvider.Uris.EVENT_DATA_CONTENT_URI.buildUpon().appendQueryParameter("limit", String.valueOf(EVENT_QUERY_LIMIT)).build();
        return context.getContentResolver().query(uri, null, null, null, null);
    }

    private Cursor eventSourceViewQuery(Context context, String sourceId) {
        Uri uri = EventStreamContentProvider.Uris.EVENT_DATA_CONTENT_URI.buildUpon().appendQueryParameter("limit", String.valueOf(EVENT_QUERY_LIMIT)).build();
        return context.getContentResolver().query(uri, null, "source_id=?", new String[]{sourceId}, null);
    }

    public int updateSourceEnabledValue(Context context, String sourceId, int enabled) {
        ContentValues values = new ContentValues();
        values.put(EventStreamContentProvider.SourceColumns.ENABLED, Integer.valueOf(enabled));
        return context.getContentResolver().update(EventStreamContentProvider.Uris.SOURCE_URI, values, "_id = ? ", new String[]{String.valueOf(sourceId)});
    }
}
