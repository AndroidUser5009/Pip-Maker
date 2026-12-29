package com.pipmaker.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.SystemClock;
import android.media.AudioManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

/** Full screen, sounds, music, play-time limits and playful screen changes for every page. */
public class BaseActivity extends Activity {
    private final Handler clock = new Handler();

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setVolumeControlStream(AudioManager.STREAM_MUSIC);
        Ui.init(this);
    }

    /** Screens whose Pips fall over when the device is shaken hard. */
    interface Tumbler {
        void tumble();
    }

    private final Shake shake = new Shake();
    private final SensorEventListener shaken = new SensorEventListener() {
        public void onSensorChanged(SensorEvent e) {
            if (shake.feel(e.values[0], e.values[1], e.values[2], SystemClock.uptimeMillis())) {
                Ui.play(Ui.WEE);
                clock.postDelayed(thud, 550);
                ((Tumbler) BaseActivity.this).tumble();
            }
        }
        public void onAccuracyChanged(Sensor s, int accuracy) { }
    };
    private final Runnable thud = new Runnable() { public void run() { Ui.play(Ui.BOING); } };

    private void sense(boolean on) {
        if (!(this instanceof Tumbler)) return;
        SensorManager m = (SensorManager) getSystemService(SENSOR_SERVICE);
        if (m == null) return;
        Sensor s = m.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        if (!on) m.unregisterListener(shaken);
        else if (s != null) m.registerListener(shaken, s, SensorManager.SENSOR_DELAY_GAME);
    }

    /** Which tune this screen plays. */
    int music() { return Music.MENU; }

    /** Is this a play screen that time limits apply to? */
    private boolean play() {
        return !(this instanceof LockActivity || this instanceof SettingsActivity || this instanceof ParentActivity
                || this instanceof PhoneActivity || this instanceof MailActivity
                || this instanceof SetupActivity || this instanceof CreditsActivity
                || this instanceof ParentGuideActivity);
    }

    private final Runnable tick = new Runnable() {
        public void run() {
            Limits.tick(BaseActivity.this);
            if (Limits.reason(BaseActivity.this) != null) {
                startActivity(new Intent(BaseActivity.this, LockActivity.class));
            } else {
                clock.postDelayed(this, 10000);
            }
        }
    };

    @Override
    protected void onResume() {
        super.onResume();
        Music.show(this, music());
        sense(true);
        if (play()) tick.run();
    }

    @Override
    protected void onPause() {
        super.onPause();
        sense(false);
        clock.removeCallbacks(thud);
        clock.removeCallbacks(tick);
        if (play()) Limits.stop(this);
        Music.hide();
    }

    @Override
    public void onWindowFocusChanged(boolean focus) {
        super.onWindowFocusChanged(focus);
        // hide the navigation bar so little fingers stay in the app (Android 4.4+)
        if (focus && Build.VERSION.SDK_INT >= 19) {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        }
    }

    void go(Intent i) {
        Ui.play(Ui.WHOOSH);
        startActivity(i);
        overridePendingTransition(R.anim.open_in, R.anim.open_out);
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.close_in, R.anim.close_out);
    }

    AlertDialog.Builder ask(String title) {
        return new AlertDialog.Builder(this).setCustomTitle(padded(Ui.text(this, title, 24, Pen.ROUND)));
    }

    private View padded(View v) {
        int p = Ui.dp(this, 16);
        v.setPadding(p, p, p, p);
        v.setBackgroundColor(0xFFFFFFFF);
        return v;
    }
}
