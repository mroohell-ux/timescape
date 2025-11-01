package com.sonyericsson.timescape.ui;

import android.app.Activity;
import android.app.Application;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;

/* loaded from: classes.dex */
public class TimescapeApplication extends Application {
    private static Timer mMonkeyOrientationTimer;

    public interface Config {
        public static final boolean DEBUG = false;
        public static final String LOG_TAG = "TimescapeSpline";
        public static final long MONKEY_ORIENTATION_DELAY = 3000;
        public static final boolean USE_MONKEY_ORIENTATION = false;
    }

    public static void startMonkeyOrientationTimer(Activity activity) {
    }

    /* renamed from: com.sonyericsson.timescape.ui.TimescapeApplication$1, reason: invalid class name */
    static class AnonymousClass1 extends TimerTask {
        final Random mRandom = new Random();
        final /* synthetic */ Activity val$activity;

        AnonymousClass1(Activity activity) {
            this.val$activity = activity;
        }

        @Override // java.util.TimerTask, java.lang.Runnable
        public void run() {
            this.val$activity.setRequestedOrientation(this.mRandom.nextBoolean() ? 0 : 1);
        }
    }

    public static void stopMonkeyOrientationTimer() {
    }
}
