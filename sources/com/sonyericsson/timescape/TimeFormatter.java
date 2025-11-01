package com.sonyericsson.timescape;

import android.content.Context;
import android.text.format.DateUtils;
import com.sonyericsson.timescape.ui.R;
import java.util.Calendar;

/* loaded from: classes.dex */
public class TimeFormatter {
    private static final long LAST_WEEKDAY_LIMIT = 432000000;
    private static final long ONE_DAY = 86400000;
    private static final long ONE_HOUR = 3600000;
    private static final long ONE_MINUTE = 60000;
    private static final long ONE_YEAR = 31536000000L;

    public static String toRelativeTimeText(Context context, long currentTime, long timestamp) {
        long elapsedTime = currentTime - timestamp;
        if (elapsedTime < ONE_HOUR) {
            return getMinutesAgo(context, elapsedTime);
        }
        if (elapsedTime < ONE_DAY) {
            return getHoursAgo(context, elapsedTime);
        }
        if (elapsedTime < LAST_WEEKDAY_LIMIT) {
            return getWeekday(context, timestamp);
        }
        if (elapsedTime < ONE_YEAR) {
            return getDate(context, timestamp);
        }
        return context.getString(R.string.ts_tile_1yr_txt);
    }

    private static String getDate(Context context, long timestamp) {
        return DateUtils.formatDateTime(context, timestamp, 65544);
    }

    private static String getMinutesAgo(Context context, long elapsedTime) {
        int minutesAgo = (int) (elapsedTime / ONE_MINUTE);
        return minutesAgo <= 1 ? context.getString(R.string.ts_tile_1min_txt) : context.getString(R.string.ts_tile_nminutes_ago_txt, Integer.valueOf(minutesAgo));
    }

    private static String getHoursAgo(Context context, long elapsedTime) {
        int hoursAgo = (int) (elapsedTime / ONE_HOUR);
        return hoursAgo <= 1 ? context.getString(R.string.ts_tile_1hr_txt) : context.getString(R.string.ts_tile_nhours_ago_txt, Integer.valueOf(hoursAgo));
    }

    private static String getWeekday(Context context, long time) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(time);
        int weekday = cal.get(7);
        switch (weekday) {
            case 2:
                return context.getString(R.string.ts_tile_on_monday_txt);
            case 3:
                return context.getString(R.string.ts_tile_on_tuesday_txt);
            case 4:
                return context.getString(R.string.ts_tile_on_wednesday_txt);
            case 5:
                return context.getString(R.string.ts_tile_on_thursday_txt);
            case 6:
                return context.getString(R.string.ts_tile_on_friday_txt);
            case 7:
                return context.getString(R.string.ts_tile_on_saturday_txt);
            default:
                return context.getString(R.string.ts_tile_on_sunday_txt);
        }
    }
}
