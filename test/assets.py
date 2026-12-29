import math, struct, wave, sys
def wav(path, notes):
    rate = 22050; data = b''
    for f0, f1, dur in notes:
        n = int(rate*dur); ph = 0
        for i in range(n):
            t = i/n; ph += 2*math.pi*(f0+(f1-f0)*t)/rate
            data += struct.pack('<h', int(9000*math.sin(ph)*min(1, i/120)*(1-t)))
    w = wave.open(path, 'wb'); w.setnchannels(1); w.setsampwidth(2); w.setframerate(rate); w.writeframes(data); w.close()
wav('res/raw/pop.wav', [(420, 820, 0.09)])
wav('res/raw/yay.wav', [(523, 523, 0.12), (659, 659, 0.12), (784, 784, 0.12), (1047, 1047, 0.3)])
