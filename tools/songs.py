"""Dance songs: traditional tunes (and one of our own), synthesised here. Writes res/raw/song_*.ogg,
the game sounds, and SongBook.java with the timing of each line.  usage: python3 songs.py  (numpy, ffmpeg)"""
import numpy as np, wave, subprocess
R = 22050
def hz(n): return 440 * 2 ** ((n - 69) / 12)
NOTE = {'C':0,'D':2,'E':4,'F':5,'G':7,'A':9,'B':11}
def midi(s): return 12 * (int(s[-1]) + 1) + NOTE[s[0]] + (1 if '#' in s else 0)
def env(x, a=.01, r=.05):
    na, nr = int(R*a), int(R*r); x[:na] *= np.linspace(0, 1, na); x[-nr:] *= np.linspace(1, 0, nr); return x
def lead(f, d):
    t = np.arange(int(R*d))/R; v = 1 + .006*np.sin(2*np.pi*6*t)*np.minimum(1, t*5)
    p = 2*np.pi*np.cumsum(f*v)/R
    return env((np.sin(p) + .4*np.sin(2*p) + .18*np.sin(3*p)) * np.exp(-t*1.2))
def bass(f, d):
    t = np.arange(int(R*d))/R; return env((np.sin(2*np.pi*f*t) + .2*np.sin(4*np.pi*f*t)) * np.exp(-t*3))
def clapfx():
    g = np.random.RandomState(3); t = np.arange(int(R*.09))/R; return env(g.randn(len(t))*np.exp(-t*55), .001, .02)*.9
def save(path, x, ogg=True):
    x = x/np.abs(x).max()*.7
    tmp = '/tmp/s.wav' if ogg else path
    w = wave.open(tmp,'wb'); w.setnchannels(1); w.setsampwidth(2); w.setframerate(R)
    w.writeframes((x*32767).astype('<i2').tobytes()); w.close()
    if ogg: subprocess.run(['ffmpeg','-y','-loglevel','error','-i',tmp,'-c:a','libvorbis','-q:a','2',path], check=True)

# each line: (words, "note:beats ...", chord roots one per two beats, claps at these beats within the line, move)
def L(words, notes, roots, move, claps=()): return (words, notes.split(), roots.split(), move, claps)
TWINKLE = [
 L('Twinkle, twinkle, little star,', 'C4:1 C4:1 G4:1 G4:1 A4:1 A4:1 G4:2', 'C C F C', 'SPIN'),
 L('How I wonder what you are!', 'F4:1 F4:1 E4:1 E4:1 D4:1 D4:1 C4:2', 'F C G C', 'WAVE'),
 L('Up above the world so high,', 'G4:1 G4:1 F4:1 F4:1 E4:1 E4:1 D4:2', 'C F C G', 'HOP'),
 L('Like a diamond in the sky.', 'G4:1 G4:1 F4:1 F4:1 E4:1 E4:1 D4:2', 'C F C G', 'DANCE'),
 L('Twinkle, twinkle, little star,', 'C4:1 C4:1 G4:1 G4:1 A4:1 A4:1 G4:2', 'C C F C', 'SPIN'),
 L('How I wonder what you are!', 'F4:1 F4:1 E4:1 E4:1 D4:1 D4:1 C4:2', 'F C G C', 'WAVE')]
def oldman(n, word, thing, start):
    return [
 L('This old man, he played %s,' % word, 'G4:1 E4:1 G4:2 G4:1 E4:1 G4:2', 'C C C C', 'WAVE'),
 L('He played knick-knack %s;' % thing, 'A4:1 G4:1 F4:1 E4:1 D4:1 E4:1 F4:2', 'F C G G', 'GIGGLE'),
 L('With a knick-knack paddywhack, give the dog a bone,', 'E4:.5 F4:.5 G4:1 C4:.5 C4:.5 C4:1 C4:.5 D4:.5 E4:.5 F4:.5 G4:2', 'C C C G', 'HOP', (0,1,2,3)),
 L('This old man came rolling home.', 'G4:1 D4:1 D4:1 F4:1 E4:1 D4:1 C4:2', 'G G G C', 'SPIN')]
MUFFIN = [
 L('Do you know the muffin man,', 'G4:1 C5:1 C5:1 D5:1 E5:1 C5:1 C5:2', 'C C C C', 'WAVE'),
 L('The muffin man, the muffin man?', 'B4:1 A4:1 D5:1 D5:1 C5:1 B4:1 G4:1 G4:1', 'G D G G', 'DANCE'),
 L('Do you know the muffin man', 'G4:1 C5:1 C5:1 D5:1 E5:1 C5:1 C5:2', 'C C C C', 'HOP'),
 L('Who lives on Drury Lane?', 'D5:1 D5:1 G4:1 G4:1 B4:1 C5:4', 'G G C C', 'SPIN')]
ROW = [
 L('Row, row, row your boat,', 'C4:1.5 C4:1.5 C4:1 D4:.5 E4:1.5', 'C C C', 'DANCE'),
 L('Gently down the stream.', 'E4:1 D4:.5 E4:1 F4:.5 G4:3', 'C C C', 'WAVE'),
 L('Merrily, merrily, merrily, merrily,', 'C5:.5 C5:.5 C5:.5 G4:.5 G4:.5 G4:.5 E4:.5 E4:.5 E4:.5 C4:.5 C4:.5 C4:.5', 'C C C', 'GIGGLE'),
 L('Life is but a dream.', 'G4:1 F4:.5 E4:1 D4:.5 C4:3', 'G G C', 'SPIN')]
# our own words and tune
CLAP = [
 L('Pip is here to say hello, so clap along with me!', 'G4:1 E4:1 G4:1 C5:1 A4:1 G4:1 E4:2', 'C C F C', 'WAVE'),
 L('Clap, clap, clap!', 'C5:2 C5:2 C5:2 R:2', 'C C G C', 'CLAP3', (0,2,4)),
 L('Hop up high and wiggle low, as happy as can be!', 'F4:1 A4:1 F4:1 A4:1 G4:1 B4:1 D5:2', 'F F G G', 'HOP'),
 L('Clap, clap, clap!', 'C5:2 C5:2 C5:2 R:2', 'C C G C', 'CLAP3', (0,2,4)),
 L('Spin around and touch your toes, then reach up to a tree!', 'E4:1 G4:1 E4:1 G4:1 F4:1 A4:1 C5:2', 'C C F F', 'SPIN'),
 L('Clap, clap, clap!', 'C5:2 C5:2 C5:2 R:2', 'C C G C', 'CLAP3', (0,2,4))]
FRERE = [
 L('Are you sleeping, are you sleeping,', 'C4:1 D4:1 E4:1 C4:1 C4:1 D4:1 E4:1 C4:1', 'C C C C', 'WAVE'),
 L('Brother John, Brother John?', 'E4:1 F4:1 G4:2 E4:1 F4:1 G4:2', 'C C C C', 'GIGGLE'),
 L('Morning bells are ringing, morning bells are ringing,', 'G4:.5 A4:.5 G4:.5 F4:.5 E4:1 C4:1 G4:.5 A4:.5 G4:.5 F4:.5 E4:1 C4:1', 'C C C C', 'DANCE'),
 L('Ding, dang, dong. Ding, dang, dong.', 'C4:1 G3:1 C4:2 C4:1 G3:1 C4:2', 'C C C C', 'HOP')]
# three beats to the bar
TOGETHER = [
 L('The more we get together, together, together,', 'G4:1.5 A4:.5 G4:1 F4:1 E4:1 C4:1 C4:1 D4:1 G3:1 G3:1 E4:1 C4:1 C4:1', 'C C C G G C', 'DANCE'),
 L('The more we get together, the happier we will be.', 'G4:1.5 A4:.5 G4:1 F4:1 E4:1 C4:1 C4:1 D4:1 G3:1 G3:1 C4:3', 'C C C G G C', 'HOP'),
 L('For your friends are my friends, and my friends are your friends.', 'D4:1 G3:1 G3:1 E4:1 C4:1 C4:1 D4:1 G3:1 G3:1 E4:1 C4:1 C4:1', 'G G C G G C', 'WAVE'),
 L('The more we get together, the happier we will be.', 'G4:1.5 A4:.5 G4:1 F4:1 E4:1 C4:1 C4:1 D4:1 G3:1 G3:1 C4:3', 'C C C G G C', 'SPIN')]
MACDONALD = [
 L('Old MacDonald had a farm, E I E I O!', 'C4:1 C4:1 C4:1 G3:1 A3:1 A3:1 G3:2 E4:1 E4:1 D4:1 D4:1 C4:3 R:1', 'C C F C G C', 'DANCE'),
 L('And on that farm he had a cow, E I E I O!', 'G3:1 C4:1 C4:1 C4:1 G3:1 A3:1 A3:1 G3:2 E4:1 E4:1 D4:1 D4:1 C4:3', 'C C F C G C', 'WAVE'),
 L('With a moo moo here, and a moo moo there,', 'G3:.5 G3:.5 C4:1 C4:1 C4:1 G3:.5 G3:.5 C4:1 C4:1 C4:1', 'C C C C', 'HOP'),
 L('Here a moo, there a moo, everywhere a moo moo!', 'C4:.5 C4:.5 C4:1 C4:.5 C4:.5 C4:1 C4:.5 C4:.5 C4:.5 C4:.5 C4:1 C4:1', 'C C C C', 'GIGGLE'),
 L('Old MacDonald had a farm, E I E I O!', 'C4:1 C4:1 C4:1 G3:1 A3:1 A3:1 G3:2 E4:1 E4:1 D4:1 D4:1 C4:3 R:1', 'C C F C G C', 'SPIN')]
LONDON = [
 L('London Bridge is falling down,', 'G4:1.5 A4:.5 G4:1 F4:1 E4:1 F4:1 G4:2', 'C C C C', 'DANCE'),
 L('Falling down, falling down.', 'D4:1 E4:1 F4:2 E4:1 F4:1 G4:2', 'G G C C', 'GIGGLE'),
 L('London Bridge is falling down,', 'G4:1.5 A4:.5 G4:1 F4:1 E4:1 F4:1 G4:2', 'C C C C', 'HOP'),
 L('My fair lady!', 'D4:2 G4:2 E4:1 C4:3', 'G G C C', 'SPIN')]
MARY = [
 L('Mary had a little lamb,', 'E4:1 D4:1 C4:1 D4:1 E4:1 E4:1 E4:2', 'C C C C', 'WAVE'),
 L('Little lamb, little lamb,', 'D4:1 D4:1 D4:2 E4:1 G4:1 G4:2', 'G G C C', 'HOP'),
 L('Mary had a little lamb,', 'E4:1 D4:1 C4:1 D4:1 E4:1 E4:1 E4:1 E4:1', 'C C C C', 'DANCE'),
 L('Its fleece was white as snow.', 'D4:1 D4:1 E4:1 D4:1 C4:4', 'G G C C', 'SPIN')]
SONGS = [('frere', 'Frere Jacques', 104, FRERE + FRERE),
         ('together', 'Get Together', 132, TOGETHER),
         ('macdonald', 'Old MacDonald', 120, MACDONALD),
         ('london', 'London Bridge', 104, LONDON + LONDON),
         ('mary', 'Mary\'s Lamb', 108, MARY + MARY),
         ('clap', 'Clap With Pip', 112, CLAP),
         ('oldman', 'This Old Man', 118, oldman(1,'one','on my thumb',0) + oldman(2,'two','on my shoe',0)),
         ('muffin', 'The Muffin Man', 108, MUFFIN + MUFFIN),
         ('twinkle', 'Twinkle Twinkle', 100, TWINKLE),
         ('row', 'Row Your Boat', 96, ROW + ROW)]
rows = []
for key, title, bpm, lines in SONGS:
    beat = 60/bpm; intro = 2
    total = intro + sum(sum(float(n.split(':')[1]) for n in l[1]) for l in lines) + 2
    out = np.zeros(int(R*total*beat))
    def add(at, x, g):
        i = int(R*at*beat); x = x[:len(out)-i]; out[i:i+len(x)] += x*g
    for k in range(intro): add(k, clapfx(), .25)
    at = intro; info = []
    for words, notes, roots, move, claps in lines:
        start = at
        for n in notes:
            name, beats = n.split(':'); beats = float(beats)
            if name != 'R': add(at, lead(hz(midi(name)+0), beats*beat*.95), .5)
            at += beats
        assert len(roots) * 2 <= at - start + .01, (title, words, at - start)
        for i, c in enumerate(roots):
            r = midi(c + '2')
            add(start + 2*i, bass(hz(r+12), beat*.9), .35)
            add(start + 2*i + 1, bass(hz(r+19), beat*.6), .2)
        for c in claps: add(start + c, clapfx(), .7)
        info.append((int(start*beat*1000), words, move))
    save('res/raw/song_%s.ogg' % key, out)
    rows.append((key, title, int(beat*1000), info))

# game sounds: four pad tones, a peg tick and the logo jingle
for i, n in enumerate((60, 64, 67, 72)):
    save('res/raw/tone%d.wav' % (i+1), lead(hz(n), .38), False)
t = np.arange(int(R*.05))/R; save('res/raw/tick.wav', env(np.sin(2*np.pi*1500*t)*np.exp(-t*90), .002, .01)*.5, False)
j = np.zeros(int(R*1.8))
for k, (n, at, d) in enumerate(((72,0,.3),(76,.16,.3),(79,.32,.3),(84,.55,1.2))):
    x = lead(hz(n), d); i = int(R*at); j[i:i+len(x)] += x
save('res/raw/logo.wav', j, False)

with open('src/com/pipmaker/app/SongBook.java', 'w') as f:
    f.write('package com.pipmaker.app;\n\n/** Generated by tools/songs.py: when each line starts and how the Pip moves. */\nfinal class SongBook {\n')
    f.write('    static final String[] TITLES = {%s};\n' % ', '.join('"%s"' % r[1] for r in rows))
    f.write('    static final int[] TRACKS = {%s};\n' % ', '.join('R.raw.song_%s' % r[0] for r in rows))
    f.write('    static final int[] BEAT = {%s};\n' % ', '.join(str(r[2]) for r in rows))
    f.write('    static final int[][] AT = {\n%s    };\n' % ''.join('        {%s},\n' % ', '.join(str(a) for a,_,_ in r[3]) for r in rows))
    f.write('    static final String[][] WORDS = {\n%s    };\n' % ''.join('        {%s},\n' % ', '.join('"%s"' % w for _,w,_ in r[3]) for r in rows))
    mv = lambda m: 'Pose.CLAP + 3' if m == 'CLAP3' else 'Pose.' + m
    f.write('    static final int[][] MOVES = {\n%s    };\n}\n' % ''.join('        {%s},\n' % ', '.join(mv(m) for _,_,m in r[3]) for r in rows))
