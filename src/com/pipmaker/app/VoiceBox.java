package com.pipmaker.app;

import android.Manifest;
import android.content.DialogInterface;
import android.content.pm.PackageManager;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.os.Build;
import android.os.Handler;
import android.speech.tts.TextToSpeech;

import java.util.HashMap;
import java.util.Locale;

/** A listening, talking, clapping Pip that any screen can use. Music rests while it listens. */
final class VoiceBox implements Mic.Listener {
    interface Stage {
        void move(int anim);
        void talk(long ms);
        void show(String text);
        void level(float level);
        void micBroken();
        boolean busy();   // something else is using the microphone
    }

    static final int PERMISSION = 2;
    private final BaseActivity a;
    private final Stage stage;
    private final Handler handler = new Handler();
    private final Mic mic = new Mic(this);
    private TextToSpeech voice;
    private boolean voiceReady;
    private AudioTrack echo;
    private boolean on, resumed;
    boolean copyMe;

    VoiceBox(BaseActivity activity, Stage s) {
        a = activity;
        stage = s;
        voice = new TextToSpeech(a, new TextToSpeech.OnInitListener() {
            public void onInit(int result) {
                if (result != TextToSpeech.SUCCESS || voice == null) return;
                voiceReady = voice.setLanguage(Locale.US) >= TextToSpeech.LANG_AVAILABLE;
                voice.setPitch(1.8f);
                voice.setSpeechRate(1.05f);
            }
        });
    }

    boolean allowed() {
        return Build.VERSION.SDK_INT < 23
                || a.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED;
    }

    boolean isOn() { return on; }

    /** A grown-up decides whether the Pip may use the microphone. */
    void askForMic() {
        a.ask("Ask a grown-up to let your Pip listen.")
                .setPositiveButton("Grown-up here", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        Gate.open(a, new Runnable() {
                            public void run() {
                                if (Build.VERSION.SDK_INT >= 23) {
                                    a.requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, PERMISSION);
                                }
                            }
                        });
                    }
                }).setNegativeButton("Not now", null).show();
    }

    void setOn(boolean listen) {
        on = listen;
        if (on && !allowed()) askForMic();
        update();
    }

    /** Start or stop the microphone to match the current state. */
    void update() {
        Music.rest(this, on && resumed && allowed());
        if (on && resumed && allowed() && !stage.busy()) mic.start();
        else mic.stop();
    }

    /** Let something else (the word recogniser) have the microphone. */
    void release() { mic.stop(); }

    void resume() { resumed = true; update(); }

    void pause() {
        resumed = false;
        update();
        if (voice != null) voice.stop();
        stopEcho();
        handler.removeCallbacksAndMessages(null);
    }

    /** One button that steps through: off, chat, copy me. */
    void step(Ui.Button b) {
        if (!on) { copyMe = false; setOn(true); }
        else if (!allowed()) askForMic();
        else if (!copyMe) copyMe = true;
        else setOn(false);
        dress(b);
        if (on && allowed()) stage.show(copyMe ? "Say something and I'll copy you!" : "I'm listening. Talk or clap!");
    }

    void dress(Ui.Button b) {
        b.label = !on ? "Voice" : copyMe ? "Copying" : "Chatting";
        b.chosen = on;
        b.iconScale = 1;   // the mic picture stopped growing with the voice
        b.invalidate();
    }

    void destroy() {
        Music.rest(this, false);
        if (voice != null) voice.shutdown();
        voice = null;
    }

    @Override public void level(float level) { stage.level(level); }

    @Override public void failed() { stage.micBroken(); }

    @Override
    public void claps(int n) {
        if (stage.busy() || speaking()) return;
        n = Math.min(5, n);
        stage.move(Pose.CLAP + n);
        Ui.quiet((long) (Pose.length(Pose.CLAP + n) * 1000) + 300);
        for (int i = 0; i < n; i++) {
            handler.postDelayed(new Runnable() { public void run() { Ui.play(Ui.CLAP); } },
                    (long) ((i + 0.5f) * Pose.CLAP_TIME * 1000));
        }
        stage.show(n == 1 ? "Clap!" : "Clap! \u00d7 " + n);
    }

    @Override
    public void speech(short[] sound) {
        if (stage.busy() || speaking()) return;
        if (copyMe) copy(sound);
        else say(Replies.toSound(sound.length / (float) Hearing.RATE, Replies.loudness(sound, sound.length),
                Replies.rising(sound, sound.length)));
    }

    private boolean speaking() { return voice != null && voice.isSpeaking(); }

    /** Play the child's words back faster, which makes them high and squeaky. */
    private void copy(short[] sound) {
        stopEcho();
        int rate = (int) (Hearing.RATE * 1.55f);
        int peak = 1;
        for (short s : sound) peak = Math.max(peak, Math.abs(s));
        float gain = Math.min(4f, 26000f / peak), volume = Settings.dialog;
        for (int i = 0; i < sound.length; i++) sound[i] = (short) (sound[i] * gain);
        long ms = sound.length * 1000L / rate;
        try {
            echo = new AudioTrack(AudioManager.STREAM_MUSIC, rate, AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT, sound.length * 2, AudioTrack.MODE_STATIC);
            echo.write(sound, 0, sound.length);
            echo.setStereoVolume(volume, volume);
            echo.play();
        } catch (RuntimeException e) {
            stopEcho();
            return;
        }
        Ui.quiet(ms + 350);
        stage.talk(ms);
        stage.show("Hee hee!");
    }

    private void stopEcho() {
        if (echo != null) echo.release();
        echo = null;
    }

    void say(Replies.Reply r) {
        stage.show(r.text);
        if (r.anim != Pose.IDLE) stage.move(r.anim);
        long ms = read(r.text);
        if (ms > 0) stage.talk(ms);
        else Ui.play(Ui.HELLO);
    }

    /** Reads text aloud; returns roughly how long it takes, or 0 if the device stayed silent. */
    long read(String text) {
        if (!voiceReady || voice == null || Settings.dialog <= 0) return 0;
        HashMap<String, String> how = new HashMap<String, String>();
        how.put("embeddedTts", "true");   // use the voice stored on the device
        how.put("volume", String.valueOf(Settings.dialog));
        if (voice.speak(text, TextToSpeech.QUEUE_FLUSH, how) != TextToSpeech.SUCCESS) return 0;
        long ms = 700 + text.length() * 65L;
        Ui.quiet(ms);
        handler.removeCallbacks(whileSpeaking);
        handler.postDelayed(whileSpeaking, 200);
        return ms;
    }

    /** Some devices take a while to start talking, so keep the microphone shut until they finish. */
    private final Runnable whileSpeaking = new Runnable() {
        public void run() {
            if (speaking()) {
                Ui.quiet(600);
                handler.postDelayed(this, 200);
            }
        }
    };
}
