import numpy as np, wave
R = 22050
rng = np.random.default_rng(3)
def T(d): return np.arange(int(R * d)) / R
def env(x, a=0.005, rel=0.6):
    n = len(x); e = np.ones(n); na = max(1, int(a * R)); e[:na] = np.linspace(0, 1, na)
    nr = int(n * rel); e[n - nr:] *= np.linspace(1, 0, nr) ** 1.6
    return x * e
def sweep(f0, f1, d, harm=(1.0,)):
    t = T(d); f = f0 + (f1 - f0) * (t / d); ph = 2 * np.pi * np.cumsum(f) / R
    return sum(a * np.sin((i + 1) * ph) for i, a in enumerate(harm))
def voice(points, d, vib=6.0, depth=0.025):
    """a squeaky little Pip voice: gliding pitch, a few harmonics, a bit of wobble"""
    t = T(d); f = np.interp(t / d, np.linspace(0, 1, len(points)), points) * (1 + depth * np.sin(2*np.pi*vib*t))
    ph = 2 * np.pi * np.cumsum(f) / R
    x = np.sin(ph) + 0.45*np.sin(2*ph) + 0.22*np.sin(3*ph) + 0.08*np.sin(4*ph)
    return env(x, 0.015, 0.35)
def bell(f, d): return env(sum(a * np.sin(2*np.pi*f*m*T(d)) for m, a in ((1, 1), (2.76, .35), (5.4, .12))), 0.002, 0.95)
def noise(d, smooth=8):
    x = rng.standard_normal(int(R*d)); return np.convolve(x, np.ones(smooth)/smooth, 'same')
def gap(d): return np.zeros(int(R*d))
def cat(*a): return np.concatenate(a)
def mix(*a):
    n = max(len(x) for x in a); return sum(np.pad(x, (0, n-len(x))) for x in a)
def at(sec, x): return cat(gap(sec), x)
def save(name, x, vol=0.55):
    x = x / (np.max(np.abs(x)) + 1e-9) * vol
    w = wave.open('res/raw/%s.wav' % name, 'wb'); w.setnchannels(1); w.setsampwidth(2); w.setframerate(R)
    w.writeframes((x * 32767).astype('<i2').tobytes()); w.close()
save('pop', env(sweep(320, 900, .09, (1, .2)), rel=.7))
save('click', env(sweep(1300, 700, .045), rel=.8), .4)
save('brush', env(noise(.09, 5) + .25*sweep(600, 750, .09), .02, .6), .25)
save('fill', mix(env(noise(.3, 18), .01, .85)*1.4, env(sweep(180, 620, .28), rel=.6)))
save('undo', env(sweep(900, 260, .22, (1, .3)), rel=.4), .45)
save('sparkle', mix(*[at(i*.055, bell(f, .35)) for i, f in enumerate([1319, 1568, 1976, 2349, 2637, 3136])]), .4)
save('yay', mix(*[at(i*.11, bell(f, .5)) for i, f in enumerate([523, 659, 784, 1047])]), .55)
save('secret', mix(*[at(s, voice([f, f], d, depth=.01)) for s, f, d in [(0,523,.14),(.15,523,.14),(.30,523,.14),(.45,784,.4),(.9,698,.16),(1.08,784,.6)]],
                   *[at(1.08+i*.07, bell(f, .6)*.5) for i, f in enumerate([1568, 1976, 2349, 3136])]), .6)
save('whoosh', env(noise(.28, 12)*np.sin(np.pi*T(.28)/.28)**2, .02, .3), .3)
save('poof', mix(env(noise(.35, 25), .005, .9)*2, env(sweep(500, 90, .3), rel=.7)))
save('place', env(sweep(240, 110, .11, (1, .4)), rel=.7))
save('lift', env(sweep(350, 640, .1), rel=.5), .4)
save('hello', cat(voice([520, 760], .13), gap(.04), voice([820, 700, 900], .24)))
save('giggle', cat(*[cat(voice([f*.9, f*1.15, f], .085, depth=0), gap(.025)) for f in (950, 880, 990, 860, 1040)]))
save('wee', voice([500, 1100, 1350, 900], .65, vib=9, depth=.05))
save('boing', env(sweep(180, 430, .35, (1, .35, .15)) * (1 + .35*np.sin(2*np.pi*22*T(.35))), rel=.5))
save('snore', cat(env(noise(.6, 30)*3 + sweep(95, 120, .6, (1, .5)), .2, .5), gap(.15), voice([600, 420], .35)*.35), .4)
save('nom', cat(*[cat(voice([420, 260], .1), gap(.07)) for _ in range(3)]))
save('door', cat(env(sweep(130, 60, .14, (1, .6)) + noise(.14, 20), rel=.8), env(sweep(70, 72, .4, (1, .2))*.25, .1, .5)))
save('tv', cat(env(sweep(2400, 2400, .02), rel=.3)*.6, env(noise(.22, 2), .005, .7)*.45, env(sweep(700, 1000, .12), rel=.5)), .4)
save('honk', cat(env(sweep(392, 392, .14, (1, .6, .4, .25)), rel=.15), gap(.06), env(sweep(392, 392, .28, (1, .6, .4, .25)), rel=.3)), .45)
save('chime', mix(bell(784, .9), at(.3, bell(622, 1.0))), .5)
save('ring', cat(*[cat(env(sweep(900, 900, .04) + sweep(1150, 1150, .04), rel=.2), gap(.005)) for _ in range(14)]), .35)
save('nope', cat(voice([430, 380], .16, depth=0), gap(.05), voice([330, 270], .24, depth=0)), .45)
tune = [523, 659, 784, 659, 880, 784, 659, 523, 587, 698, 784, 1047]
save('tune', mix(*[at(i*.18, bell(f, .4)) for i, f in enumerate(tune)], *[at(i*.36, env(sweep(f, f, .3), rel=.6)*.4) for i, f in enumerate([131,165,175,165,147,196])]), .5)
save('clap', cat(env(noise(.012, 1), .0005, .5), env(noise(.09, 2), .0005, .95)*.45), .7)
