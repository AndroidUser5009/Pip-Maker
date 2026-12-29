package com.pipmaker.app;

import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.os.Handler;
import android.os.Looper;

/** Runs the microphone on its own thread. Sound stays in memory and is never written to storage. */
final class Mic implements Hearing.Ears {
    interface Listener {
        void claps(int n);
        void speech(short[] sound);
        void level(float level);
        void failed();
    }

    private final Listener listener;
    private final Handler main = new Handler(Looper.getMainLooper());
    private Thread thread;
    private volatile boolean running;

    Mic(Listener l) { listener = l; }

    void start() {
        if (running) return;
        running = true;
        thread = new Thread() {
            @Override public void run() { listen(); }
        };
        thread.start();
    }

    /** Waits for the microphone to be released, so something else can use it straight away. */
    void stop() {
        running = false;
        if (thread != null) {
            try {
                thread.join(600);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            thread = null;
        }
        main.removeCallbacksAndMessages(null);
    }

    private void listen() {
        AudioRecord rec = null;
        try {
            int min = AudioRecord.getMinBufferSize(Hearing.RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT);
            rec = new AudioRecord(MediaRecorder.AudioSource.MIC, Hearing.RATE, AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT, Math.max(min, Hearing.FRAME * 16));
            if (rec.getState() != AudioRecord.STATE_INITIALIZED) throw new IllegalStateException("no microphone");
            rec.startRecording();
            Hearing hearing = new Hearing(this);
            short[] frame = new short[Hearing.FRAME];
            int n = 0, count = 0;
            while (running) {
                int got = rec.read(frame, n, Hearing.FRAME - n);
                if (got <= 0) throw new IllegalStateException("microphone stopped");
                n += got;
                if (n < Hearing.FRAME) continue;
                n = 0;
                if (Ui.noisy()) {   // don't listen to ourselves
                    hearing.reset();
                    continue;
                }
                hearing.frame(frame);
                if (++count % 4 == 0) {
                    final float level = hearing.level();
                    main.post(new Runnable() { public void run() { if (running) listener.level(level); } });
                }
            }
        } catch (RuntimeException e) {
            if (running) main.post(new Runnable() { public void run() { listener.failed(); } });
        } finally {
            if (rec != null) rec.release();
        }
    }

    @Override
    public void claps(final int n) {
        main.post(new Runnable() { public void run() { if (running) listener.claps(n); } });
    }

    @Override
    public void speech(short[] sound, int length) {
        final short[] copy = new short[length];
        System.arraycopy(sound, 0, copy, 0, length);
        main.post(new Runnable() { public void run() { if (running) listener.speech(copy); } });
    }
}
