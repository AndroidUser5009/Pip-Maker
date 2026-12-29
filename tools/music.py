"""Original looping background tunes, synthesised here. usage: python3 music.py  (needs numpy and ffmpeg)"""
import numpy as np, wave, subprocess, os
R = 22050
def note(n): return 440 * 2 ** ((n - 69) / 12)
def tone(f, d, kind):
    t = np.arange(int(R * d)) / R
    if kind == 'bell': x = np.sin(2*np.pi*f*t) + .3*np.sin(4*np.pi*f*t) + .1*np.sin(8*np.pi*f*t); e = np.exp(-t * 5)
    elif kind == 'bass': x = np.sin(2*np.pi*f*t) + .25*np.sin(4*np.pi*f*t); e = np.exp(-t * 2.5)
    else: x = np.sin(2*np.pi*f*t) + np.sin(2*np.pi*f*1.004*t); e = np.minimum(1, t / .25) * np.minimum(1, (d - t) / .25) * .25
    na = min(len(t), 200); e[:na] *= np.linspace(0, 1, na)
    return x * e
def song(name, bpm, chords, melody, air=0.0):
    beat = 60 / bpm; n = int(R * beat * 4 * len(chords)); out = np.zeros(n)
    def add(start, x, g):
        i = int(R * start); idx = (np.arange(len(x)) + i) % n; np.add.at(out, idx, x * g)   # tails wrap, so it loops
    for bar, chord in enumerate(chords):
        at = bar * 4 * beat
        for c in chord: add(at, tone(note(c), beat * 4, 'pad'), .10)
        for b, c in ((0, chord[0]), (2, chord[0] + 7)): add(at + b * beat, tone(note(c - 12), beat * 1.6, 'bass'), .30)
        for k, m in enumerate(melody[bar % len(melody)]):
            if m: add(at + k * beat / 2, tone(note(m), beat * 1.3, 'bell'), .20)
    out = out / np.abs(out).max() * .6
    w = wave.open('/tmp/%s.wav' % name, 'wb'); w.setnchannels(1); w.setsampwidth(2); w.setframerate(R)
    w.writeframes((out * 32767).astype('<i2').tobytes()); w.close()
    subprocess.run(['ffmpeg', '-y', '-loglevel', 'error', '-i', '/tmp/%s.wav' % name, '-c:a', 'libvorbis', '-q:a', '2',
                    'res/raw/%s.ogg' % name], check=True)
C, F, G, Am, Dm, Em = [60,64,67], [53,57,60], [55,59,62], [57,60,64], [50,53,57], [52,55,59]
song('music_menu', 112, [C, Am, F, G, C, Em, F, G], [
    [76,0,79,0,84,0,79,0], [81,0,0,76,0,0,72,0], [77,0,81,0,84,0,81,0], [79,0,0,74,0,77,0,0],
    [76,76,79,0,72,0,0,0], [71,0,76,0,79,0,0,0], [81,0,77,0,72,74,76,77], [79,0,0,0,74,0,0,0]])
song('music_paint', 92, [F, C, Dm, C, F, G, Em, Am], [
    [81,0,0,0,77,0,72,0], [79,0,0,0,76,0,0,0], [77,0,0,74,0,0,81,0], [76,0,0,0,0,0,72,0]])
song('music_house', 80, [C, F, C, G, Am, F, Dm, G], [
    [0,0,76,0,0,0,72,0], [0,0,77,0,81,0,0,0], [0,0,79,0,0,76,0,0], [74,0,0,0,0,0,0,0]])
