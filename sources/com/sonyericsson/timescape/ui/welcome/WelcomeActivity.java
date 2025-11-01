package com.sonyericsson.timescape.ui.welcome;

import android.app.Activity;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.view.MotionEvent;
import android.view.View;
import com.sonyericsson.timescape.splinelist.behavior.OnWelcomeBehaviourListener;
import com.sonyericsson.timescape.splinelist.behavior.WelcomeTileBehavior;
import com.sonyericsson.timescape.ui.R;
import com.sonyericsson.timescape.ui.TimescapeApplication;
import com.sonyericsson.timescape.ui.adapter.utilities.PluginCache;
import com.sonyericsson.timescape.ui.settings.SetupServicesActivity;
import com.sonyericsson.ui3d.core.util.UI3DUtil;

/* loaded from: classes.dex */
public class WelcomeActivity extends Activity {
    private boolean isAnimating;
    HandleFromOpenGlInUI mHandle;
    WelcomeTileView mTileView;
    private float xCoordLeftEdge;
    private float xCoordRightEdge;
    private float yCoordLeftEdge;
    private float yCoordRightEdge;

    @Override // android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.xCoordLeftEdge = getResources().getDimension(R.dimen.welcome_x_Left);
        this.yCoordLeftEdge = getResources().getDimension(R.dimen.welcome_y_Left);
        this.xCoordRightEdge = getResources().getDimension(R.dimen.welcome_x_right);
        this.yCoordRightEdge = getResources().getDimension(R.dimen.welcome_y_right);
        setContentView(R.layout.welcome);
        findViewById(R.id.ts_welcome_layout).setVisibility(8);
        this.mHandle = new HandleFromOpenGlInUI();
        this.mTileView = (WelcomeTileView) findViewById(R.id.tileview);
        this.mTileView.setOnTouchListener(new View.OnTouchListener() { // from class: com.sonyericsson.timescape.ui.welcome.WelcomeActivity.1
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View view, MotionEvent event) {
                if (event != null) {
                    float xCoord = event.getX();
                    float yCoord = event.getY();
                    UI3DUtil.enableRedraw();
                    if (!WelcomeActivity.this.isAnimating && WelcomeActivity.this.mTileView != null && WelcomeActivity.this.xCoordLeftEdge < xCoord && xCoord < WelcomeActivity.this.xCoordRightEdge && WelcomeActivity.this.yCoordLeftEdge < yCoord && yCoord < WelcomeActivity.this.yCoordRightEdge) {
                        WelcomeActivity.this.isAnimating = true;
                        WelcomeActivity.this.mTileView.queueEvent(new Runnable() { // from class: com.sonyericsson.timescape.ui.welcome.WelcomeActivity.1.1
                            @Override // java.lang.Runnable
                            public void run() {
                                WelcomeTileBehavior behaviour = WelcomeActivity.this.mTileView.getTileBehaviour();
                                if (behaviour != null) {
                                    behaviour.setOnWelcomeBehaviourListener(WelcomeActivity.this.new WelcomeListener());
                                    WelcomeActivity.this.mTileView.startAnimation();
                                }
                            }
                        });
                        return false;
                    }
                    return false;
                }
                return false;
            }
        });
    }

    class WelcomeListener implements OnWelcomeBehaviourListener {
        WelcomeListener() {
        }

        @Override // com.sonyericsson.timescape.splinelist.behavior.OnWelcomeBehaviourListener
        public void onFinishAnimation() {
            WelcomeActivity.this.runOnUiThread(new Runnable() { // from class: com.sonyericsson.timescape.ui.welcome.WelcomeActivity.WelcomeListener.1
                /* JADX WARN: Type inference failed for: r0v0, types: [com.sonyericsson.timescape.ui.welcome.WelcomeActivity$WelcomeListener$1$1] */
                @Override // java.lang.Runnable
                public void run() {
                    new AsyncTask<Void, Void, Void>() { // from class: com.sonyericsson.timescape.ui.welcome.WelcomeActivity.WelcomeListener.1.1
                        PluginCache mPluginCache;

                        @Override // android.os.AsyncTask
                        protected void onPreExecute() {
                            this.mPluginCache = PluginCache.getInstance();
                            this.mPluginCache.setContext(WelcomeActivity.this.getApplicationContext());
                            super.onPreExecute();
                        }

                        /* JADX INFO: Access modifiers changed from: protected */
                        @Override // android.os.AsyncTask
                        public Void doInBackground(Void... params) {
                            if (!this.mPluginCache.isInitialized()) {
                                this.mPluginCache.init();
                            }
                            Intent intent = new Intent(WelcomeActivity.this.getApplicationContext(), (Class<?>) SetupServicesActivity.class);
                            intent.putExtra(SetupServicesActivity.INTENT_EXTRA_DONE_ACTION, 1);
                            WelcomeActivity.this.startActivity(intent);
                            WelcomeActivity.this.isAnimating = false;
                            WelcomeActivity.this.finish();
                            return null;
                        }
                    }.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, new Void[0]);
                }
            });
        }
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        super.onDestroy();
    }

    @Override // android.app.Activity
    protected void onPause() {
        if (this.mTileView != null) {
            this.mTileView.pauseView();
        }
        TimescapeApplication.stopMonkeyOrientationTimer();
        super.onPause();
    }

    @Override // android.app.Activity
    protected void onResume() {
        if (this.mTileView != null) {
            this.mTileView.resumeView();
        }
        TimescapeApplication.startMonkeyOrientationTimer(this);
        super.onResume();
    }

    public void setWelcomeMsgVisible() {
        Message msg = new Message();
        this.mHandle.sendMessage(msg);
    }

    class HandleFromOpenGlInUI extends Handler {
        HandleFromOpenGlInUI() {
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            WelcomeActivity.this.findViewById(R.id.ts_welcome_layout).setVisibility(0);
        }

        public void sleep(long delayMillis) {
            removeMessages(0);
            sendMessageDelayed(obtainMessage(0), delayMillis);
        }
    }
}
