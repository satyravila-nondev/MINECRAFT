"""
Vozes e sons proprios do mod, criados do zero por sintese (nada e gravado nem copiado).

Uma voz e uma fonte (pregas vocais asperas ou limpas) passando por formantes de vogais; bichos, madeira, cristal e osso
usam ruido, estalos e ressonancias. Rodar: python tools/arte/sons.py   (precisa do ffmpeg)
"""
import json
import math
import os
import subprocess

import numpy as np

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
ASSETS = os.path.join(ROOT, 'src/main/resources/assets/povosdomundo')
SR = 32000
VOGAL = {'a': (730, 1090, 2440), 'e': (530, 1840, 2480), 'i': (270, 2290, 3010), 'o': (570, 840, 2410), 'u': (300, 870, 2240),
         'r': (420, 1250, 1700), 'm': (250, 1100, 2100)}


class Som:
    """Um pedaco de audio em construcao; as sementes deixam tudo sempre igual."""

    def __init__(self, dur, seed):
        self.n = int(dur * SR)
        self.t = np.arange(self.n) / SR
        self.r = np.random.default_rng(seed)
        self.x = np.zeros(self.n)

    # -------------------------------------------------- fontes
    def ruido(self, lo, hi, n=None):
        n = n or self.n
        s = np.fft.rfft(self.r.standard_normal(n))
        f = np.fft.rfftfreq(n, 1 / SR)
        s *= 1 / (1 + (lo / np.maximum(f, 1)) ** 6) / (1 + (f / hi) ** 6)
        y = np.fft.irfft(s, n)
        return y / (np.abs(y).max() + 1e-9)

    def lento(self, hz, n):
        """Curva aleatoria suave entre -1 e 1."""
        k = max(4, int(n / SR * hz) + 3)
        return np.interp(np.linspace(0, k - 1, n), np.arange(k), self.r.uniform(-1, 1, k))

    def soma(self, y, em=0.0, ganho=1.0):
        a = int(em * SR)
        b = min(self.n, a + len(y))
        if b > a:
            self.x[a:b] += y[:b - a] * ganho

    def fala(self, em, dur, vogais, f0, forca=1.0, aspero=0.2, sopro=0.1, corpo=1.0, sub=0.0, ataque=0.03, solta=0.35, tremor=0.0):
        """Uma silaba. vogais: 'oa' muda de o para a. f0: lista de alturas ao longo da silaba. corpo: >1 garganta pequena."""
        n = int(dur * SR)
        u = np.linspace(0, 1, n)
        alt = np.interp(u, np.linspace(0, 1, len(f0)), f0)
        alt = alt * (1 + 0.012 * self.lento(18, n) + aspero * 0.10 * self.lento(70, n) + tremor * np.sin(2 * np.pi * 7 * u * dur))
        fase = np.cumsum(alt / SR)
        p = fase % 1.0
        pulso = np.where(p < 0.62, np.sin(np.pi * p / 0.62) ** 2, 0.0)
        fonte = np.diff(pulso, prepend=0.0) * SR / np.maximum(alt, 20) / 6
        if sub:                                                      # prega dobrada: um pulso sim, um nao
            fonte *= 1 - sub * (np.floor(fase) % 2)
        fonte *= 1 + aspero * 0.9 * self.lento(110, n)
        fonte = fonte + sopro * self.ruido(300, 9000, n) * (0.5 + 0.5 * pulso)
        env = np.minimum(1, u * dur / ataque) * np.minimum(1, (1 - u) / solta) ** 1.3
        y = self.formantes(fonte * env, vogais, corpo)
        self.soma(np.tanh(y * (1 + 2.5 * aspero)) / np.tanh(1 + 2.5 * aspero), em, forca)

    def formantes(self, x, vogais, corpo):
        N, H = 1024, 256
        jan = np.hanning(N)
        f = np.fft.rfftfreq(N, 1 / SR)
        y, peso = np.zeros(len(x) + 2 * N), np.zeros(len(x) + 2 * N)
        x = np.concatenate([np.zeros(N), x, np.zeros(N)])
        total = max(1, len(x) - N)
        for a in range(0, total, H):
            q = min(1.0, max(0.0, (a - N / 2) / max(1, total - N))) * (len(vogais) - 1)
            i = min(len(vogais) - 1, int(q))
            v0, v1 = VOGAL[vogais[i]], VOGAL[vogais[min(len(vogais) - 1, i + 1)]]
            g = 0.02 / (1 + (f / 3000) ** 2)
            for k in range(3):
                c = (v0[k] + (v1[k] - v0[k]) * (q - i)) * corpo
                larg = (90, 120, 190)[k] * (0.7 + 0.3 * corpo)
                g = g + (1.0, 0.62, 0.30)[k] / (1 + ((f - c) / larg) ** 2)
            g = g + 0.10 / (1 + ((f - 3600 * corpo) / 500) ** 2)
            y[a:a + N] += np.fft.irfft(np.fft.rfft(x[a:a + N] * jan) * g, N) * jan
            peso[a:a + N] += jan ** 2
        y = y / np.maximum(peso, 1e-3)
        y = y[N:-N]
        return y / (np.abs(y).max() + 1e-9)

    def chiado(self, em, dur, lo, hi, forca=0.5, ataque=0.05, rufar=0.0, hz=30):
        n = int(dur * SR)
        u = np.linspace(0, 1, n)
        y = self.ruido(lo, hi, n) * np.minimum(1, u * dur / ataque) * (1 - u) ** 1.2
        if rufar:
            y *= 1 - rufar * (0.5 + 0.5 * np.sin(2 * np.pi * hz * u * dur))
        self.soma(y, em, forca)

    def estalo(self, em, freqs, dura=0.05, forca=0.6, ruido=0.3):
        """Batida seca com ressonancias: osso, madeira, pedra."""
        n = int(max(0.03, dura * 5) * SR)
        t = np.arange(n) / SR
        y = sum(np.sin(2 * np.pi * f * t + i) * np.exp(-t / (dura / (1 + 0.4 * i))) for i, f in enumerate(freqs))
        y = y / len(freqs) + ruido * self.ruido(800, 9000, n) * np.exp(-t / 0.006)
        self.soma(y, em, forca)

    def cristal(self, em, f, dura=0.5, forca=0.4):
        """Sino de vidro: parciais que nao sao multiplos."""
        n = int(min(dura * 4, 2.2) * SR)
        t = np.arange(n) / SR
        y = sum(a * np.sin(2 * np.pi * f * m * t + m) * np.exp(-t * m ** 0.7 / dura) for m, a in ((1, 1), (2.76, 0.55), (5.40, 0.30), (8.93, 0.16)) if f * m < SR / 2.2)
        self.soma(y * np.minimum(1, t / 0.002) * 0.5, em, forca)

    def ronco(self, em, dur, f0, forca=1.0, lo=60, hi=1400, vogais='or', corpo=0.75, solta=0.4, ataque=0.08):
        """Rosnado: voz bem baixa, dobrada e com muito ar."""
        self.fala(em, dur, vogais, f0, forca, aspero=0.95, sopro=0.45, corpo=corpo, sub=0.65, ataque=ataque, solta=solta)
        n = int(dur * SR)
        u = np.linspace(0, 1, n)
        fase = np.cumsum(np.interp(u, np.linspace(0, 1, len(f0)), f0) / SR)
        self.soma(self.ruido(lo, hi, n) * (0.35 + 0.65 * (fase % 1.0 < 0.4)) * np.minimum(1, u * dur / ataque) * np.minimum(1, (1 - u) / solta), em, forca * 0.35)

    def ranger(self, em, dur, de, ate, freqs, forca=0.6):
        """Madeira ou couro rangendo: estalinhos cada vez mais (ou menos) juntos."""
        t = 0.0
        while t < dur:
            q = t / dur
            self.estalo(em + t, [f * (1 + 0.05 * self.r.uniform(-1, 1)) for f in freqs], 0.012, forca * (0.4 + 0.6 * math.sin(math.pi * q)) * self.r.uniform(0.6, 1), 0.15)
            t += 1 / (de + (ate - de) * q) * self.r.uniform(0.85, 1.15)

    def bolhas(self, em, dur, quantas, lo=180, hi=700, forca=0.5):
        for _ in range(quantas):
            a, f = self.r.uniform(0, dur), self.r.uniform(lo, hi)
            n = int(self.r.uniform(0.03, 0.09) * SR)
            t = np.arange(n) / SR
            self.soma(np.sin(2 * np.pi * (f * t + f * 6 * t * t)) * np.sin(np.pi * np.arange(n) / n), em + a, forca * self.r.uniform(0.4, 1))

    # -------------------------------------------------- acabamento
    def sala(self, dur=0.8, mistura=0.25, brilho=5000):
        n = int(dur * SR)
        cauda = self.ruido(150, brilho, n) * np.exp(-np.arange(n) / SR * 6.0 / dur)
        m = len(self.x) + n
        y = np.fft.irfft(np.fft.rfft(self.x, m) * np.fft.rfft(cauda, m), m)
        seco = np.concatenate([self.x, np.zeros(n)])
        self.x = seco * (1 - mistura) + y / (np.abs(y).max() + 1e-9) * np.abs(seco).max() * mistura * 1.6
        self.n = len(self.x)
        return self

    def coro(self, atraso=0.013, desafina=0.006, mistura=0.6):
        i = np.arange(self.n)
        for k in (1, -1):
            pos = i - atraso * SR * (1 + 0.3 * k) - desafina * SR * np.sin(2 * np.pi * 0.9 * i / SR + k)
            self.x = self.x + mistura * np.interp(pos, i, self.x, left=0) * 0.6
        return self

    def pronto(self, volume=0.5):
        x = self.x - self.x.mean()
        vivo = np.where(np.abs(x) > 0.004 * np.abs(x).max())[0]
        x = x[max(0, vivo[0] - 64):vivo[-1] + 1]
        rms = np.sqrt(np.mean(np.sort(x ** 2)[-max(1, len(x) // 2):]))        # volume pela metade mais forte
        x = np.tanh(x / (rms + 1e-9) * 0.24 * volume / 0.5)
        fim = min(len(x), int(0.02 * SR))
        x[-fim:] *= np.linspace(1, 0, fim)
        return x * min(1.0, 0.92 / (np.abs(x).max() + 1e-9))


# ==================================================================================
#  Vozes: cada funcao recebe o numero da variacao e devolve o som pronto
# ==================================================================================
def _silabas(s, lista, base, em=0.02, **o):
    """lista: (vogais, duracao, altura no comeco e no fim em relacao a base, forca, pausa depois)."""
    for v, d, a, b, f, pausa in lista:
        s.fala(em, d, v, [base * a, base * (a + b) / 2 * 1.03, base * b], f, **o)
        em += d + pausa


FRASES = {   # jeito de falar de cada povo
    'goblin': [[('ie', .09, 1.0, 1.3, .8, .02), ('ea', .10, 1.3, 1.0, 1, .02), ('i', .08, 1.5, 1.2, .8, .03), ('ae', .16, 1.1, .8, 1, 0)],
               [('e', .07, 1.3, 1.1, 1, .035), ('e', .07, 1.25, 1.05, .9, .035), ('e', .07, 1.15, 1.0, .8, .035), ('ei', .18, 1.1, .85, .8, 0)],
               [('au', .13, .9, 1.4, 1, .03), ('ia', .15, 1.5, 1.0, .9, 0)]],
    'kobold': [[('ae', .08, 1.0, 1.5, 1, .05), ('ai', .10, 1.2, 1.6, .9, .02), ('e', .07, 1.4, 1.1, .8, 0)],
               [('r', .16, .5, .6, .8, .02), ('ia', .10, 1.3, 1.7, 1, 0)], [('i', .06, 1.5, 1.7, .8, .03), ('i', .06, 1.6, 1.8, .8, .03), ('ea', .14, 1.6, 1.0, 1, 0)]],
    'anao': [[('mo', .20, 1.0, 1.1, .8, .04), ('ra', .22, 1.2, .9, 1, .03), ('u', .16, .95, .8, .8, 0)], [('m', .26, 1.0, 1.15, .7, .03), ('m', .22, 1.1, .85, .7, 0)],
             [('oa', .16, 1.2, 1.0, 1, .04), ('ro', .26, 1.05, .8, 1, 0)]],
    'elfo': [[('ie', .20, 1.0, 1.25, .7, .03), ('a', .26, 1.25, 1.12, .8, .02), ('ie', .28, 1.33, 1.0, .7, 0)], [('m', .34, 1.0, 1.2, .6, .02), ('ia', .30, 1.2, 1.5, .7, 0)],
             [('ea', .22, 1.33, 1.12, .8, .04), ('io', .34, 1.12, 1.0, .7, 0)]],
    'orc': [[('ou', .20, 1.0, .9, 1, .05), ('oa', .16, 1.3, 1.1, 1, .02), ('r', .22, 1.0, .75, .8, 0)], [('uo', .30, .9, 1.2, 1, 0)],
            [('a', .13, 1.3, 1.1, 1, .05), ('ur', .34, 1.0, .7, .9, 0)]],
    'exilado': [[('au', .28, 1.0, 1.12, .8, .04), ('ie', .22, 1.2, 1.1, .8, .02), ('oa', .34, 1.0, .85, .9, 0)], [('oe', .40, .9, 1.1, .8, .02), ('u', .30, 1.1, .8, .7, 0)],
                [('i', .16, 1.3, 1.2, .7, .03), ('ao', .40, 1.12, .8, .9, 0)]],
}
TIMBRE = {'goblin': dict(base=300, aspero=.45, sopro=.14, corpo=1.32), 'kobold': dict(base=330, aspero=.35, sopro=.10, corpo=1.45, sub=.25),
          'anao': dict(base=108, aspero=.50, sopro=.12, corpo=.94), 'elfo': dict(base=215, aspero=.03, sopro=.26, corpo=1.08, tremor=.010),
          'orc': dict(base=82, aspero=.85, sopro=.22, corpo=.80, sub=.45), 'exilado': dict(base=118, aspero=.12, sopro=.12, corpo=.92, tremor=.008)}


def _povo(nome):
    t = dict(TIMBRE[nome])
    base = t.pop('base')

    def acaba(s):
        if nome == 'exilado':
            s.coro()
            s.cristal(0.05, 1240, 0.35, 0.10)
            s.sala(0.7, 0.28)
        if nome == 'elfo':
            s.sala(0.6, 0.22)
        return s

    def ambiente(v):
        s = Som(1.7, 100 + v)
        _silabas(s, FRASES[nome][v % 3], base * (1 + 0.05 * (v - 1)), **t)
        return acaba(s).pronto(0.42)

    def dor(v):
        s = Som(0.7, 200 + v)
        s.fala(0.01, 0.20 + 0.06 * v, 'ae' if v else 'oa', [base * 1.5, base * 1.75, base * 1.15], 1, **{**t, 'aspero': t['aspero'] + .25, 'ataque': .008})
        return acaba(s).pronto(0.5)

    def morte(v):
        s = Som(1.6, 300)
        s.fala(0.01, 0.85, 'aeou', [base * 1.55, base * 1.35, base * .9, base * .55], 1, **{**t, 'aspero': t['aspero'] + .2, 'ataque': .01, 'solta': .6})
        s.chiado(0.75, 0.5, 300, 3000, 0.10)
        return acaba(s).pronto(0.5)
    return ambiente, dor, morte


def _lagarto(corpo=1.0, grave=1.0):
    def ambiente(v):
        s = Som(1.5, 110 + v)
        s.chiado(0.0, 0.55 + 0.1 * v, 2200, 7500, 0.55, 0.12, 0.5, 26 + 6 * v)
        s.fala(0.30, 0.35, 'ra' if v else 'uo', [70 * grave, 92 * grave, 60 * grave], 0.9, aspero=.8, sopro=.4, corpo=corpo, sub=.6)
        if v == 2:
            for k in range(5):
                s.estalo(0.75 + k * 0.06, [700 * grave, 1500 * grave], 0.012, 0.5)
        return s.pronto(0.42)

    def dor(v):
        s = Som(0.7, 210 + v)
        s.chiado(0.0, 0.32, 1800, 8000, 0.8, 0.01)
        s.fala(0.01, 0.25, 'ea', [160 * grave, 190 * grave, 110 * grave], 1, aspero=.9, sopro=.4, corpo=corpo, sub=.4, ataque=.01)
        return s.pronto(0.5)

    def morte(v):
        s = Som(1.7, 310)
        s.fala(0.0, 0.9, 'aou', [150 * grave, 110 * grave, 48 * grave], 1, aspero=.95, sopro=.5, corpo=corpo, sub=.6, ataque=.02, solta=.7)
        s.chiado(0.35, 1.1, 1500, 6500, 0.55, 0.3)
        return s.pronto(0.5)
    return ambiente, dor, morte


def _morto():
    def ambiente(v):
        s = Som(2.0, 120 + v)
        s.fala(0.0, 1.0 + .15 * v, ('uou', 'oae', 'mou')[v], ([70, 84, 62], [92, 74, 58], [60, 66, 80])[v], 1, aspero=.55, sopro=.75, corpo=.95, sub=.3, ataque=.25, solta=.6)
        s.chiado(0.15, 1.2, 1200, 5200, 0.22, 0.4)
        for k in range(3 + v):
            s.estalo(0.2 + s.r.uniform(0, .9), [s.r.uniform(900, 1700), s.r.uniform(2100, 3200)], 0.010, 0.35)
        return s.sala(0.9, 0.35, 3000).pronto(0.42)

    def dor(v):
        s = Som(0.8, 220 + v)
        s.fala(0.0, 0.32, 'ao', [120, 140, 84], 1, aspero=.9, sopro=.7, corpo=1.0, sub=.4, ataque=.01)
        for k in range(4):
            s.estalo(k * .035, [1100 + 300 * k, 2600], 0.012, 0.5)
        return s.sala(0.6, 0.25, 3000).pronto(0.5)

    def morte(v):
        s = Som(2.0, 320)
        s.fala(0.0, 1.1, 'aou', [120, 90, 45], 1, aspero=.8, sopro=.9, corpo=.95, sub=.5, ataque=.03, solta=.8)
        for k in range(9):
            s.estalo(0.55 + k * .07 * (1 + k * .06), [s.r.uniform(700, 1900), s.r.uniform(2100, 3300)], 0.014, 0.55 - .04 * k)
        return s.sala(1.0, 0.35, 3000).pronto(0.5)
    return ambiente, dor, morte


def _javali():
    def ambiente(v):
        s = Som(1.2, 130 + v)
        for k in range(2 + v % 2):
            s.ronco(0.02 + k * .26, 0.20, [86 + 10 * v, 70], 1, 150, 2600, 'or', .95, .5, .02)
            s.chiado(0.16 + k * .26, 0.12, 700, 4200, 0.35, 0.01)
        return s.pronto(0.45)

    def dor(v):
        s = Som(0.8, 230 + v)
        s.fala(0.0, 0.34, 'ie', [520, 860 + 90 * v, 430], 1, aspero=.85, sopro=.3, corpo=1.25, sub=.3, ataque=.01)
        return s.pronto(0.5)

    def morte(v):
        s = Som(1.6, 330)
        s.fala(0.0, 0.6, 'iea', [620, 780, 300], 1, aspero=.9, sopro=.35, corpo=1.2, sub=.3, ataque=.01, solta=.5)
        s.ronco(0.55, 0.7, [95, 52], .9, 100, 1800, 'ou', .9)
        return s.pronto(0.5)
    return ambiente, dor, morte


def _aranha():
    def ambiente(v):
        s = Som(1.3, 140 + v)
        t = 0.0
        while t < 0.8:
            s.estalo(t, [s.r.uniform(2400, 4200), s.r.uniform(5200, 7600)], 0.006, s.r.uniform(.4, .9), .6)
            t += s.r.uniform(.018, .06)
        s.cristal(0.25 + .1 * v, 1900 + 240 * v, .22, .35)
        s.chiado(0.0, 0.8, 3000, 9000, .16, .2, .7, 40)
        return s.pronto(0.36)

    def dor(v):
        s = Som(0.7, 240 + v)
        s.chiado(0.0, 0.25, 2500, 9500, .8, .005, .6, 70)
        s.cristal(0.0, 2500 + 400 * v, .12, .7)
        return s.pronto(0.45)

    def morte(v):
        s = Som(1.7, 340)
        s.chiado(0.0, 0.5, 2000, 9000, .7, .01, .7, 50)
        for k in range(14):
            s.cristal(0.12 + k * .04 + s.r.uniform(0, .03), s.r.uniform(1500, 5200), .16, .45)
        return s.pronto(0.5)
    return ambiente, dor, morte


def _bicho(seed, f_amb, f_dor, f_morte, corpo, vog='or', chiado=None, amb_dur=0.9):
    """Bicho grande de rosnado: troll, urso, lobo, pudge por baixo..."""
    def ambiente(v):
        s = Som(2.0, seed + v)
        s.ronco(0.0, amb_dur * (1 + .15 * v), [f * (1 + .08 * (v - 1)) for f in f_amb], 1, vogais=vog, corpo=corpo)
        if chiado:
            s.chiado(0.1, amb_dur, *chiado, 0.25, 0.2)
        return s.pronto(0.45)

    def dor(v):
        s = Som(0.9, seed + 10 + v)
        s.ronco(0.0, 0.36 + .06 * v, [f * (1 + .1 * v) for f in f_dor], 1, 100, 2600, 'ao', corpo, .5, .012)
        return s.pronto(0.5)

    def morte(v):
        s = Som(2.4, seed + 20)
        s.ronco(0.0, 1.4, f_morte, 1, 80, 2200, 'aou', corpo, .7, .03)
        s.chiado(1.0, 0.8, 200, 1800, .25, .2)
        return s.pronto(0.52)
    return ambiente, dor, morte


def _ent():
    F = [210, 480, 910]

    def ambiente(v):
        s = Som(2.0, 150 + v)
        s.ranger(0.0, 1.1 + .15 * v, 16 + 5 * v, 46, [f * (1 + .12 * v) for f in F], .8)
        s.fala(0.3, 0.9, 'uo', [44, 52, 38], .5, aspero=.7, sopro=.5, corpo=.6, sub=.4, ataque=.3, solta=.5)
        s.chiado(0.0, 1.4, 2500, 8000, .10, .5, .5, 5)
        return s.pronto(0.42)

    def dor(v):
        s = Som(0.8, 250 + v)
        s.estalo(0.0, [190, 420, 860], .05, 1, .6)
        s.ranger(0.05, 0.35, 60, 24, [300, 640, 1200], .7)
        return s.pronto(0.5)

    def morte(v):
        s = Som(2.6, 350)
        s.ranger(0.0, 1.2, 14, 70, F, .9)
        s.estalo(1.2, [90, 200, 420], .10, 1.3, .9)
        s.chiado(1.2, 1.0, 1500, 8000, .5, .02, .4, 9)
        for k in range(7):
            s.estalo(1.3 + k * .09, [s.r.uniform(260, 700), s.r.uniform(900, 1700)], .02, .5)
        return s.pronto(0.52)
    return ambiente, dor, morte


def _lobo():
    grave = _bicho(160, [62, 74, 60], [300, 340, 180], [260, 190, 80], .85, 'or', (300, 3000), .8)

    def ambiente(v):
        if v == 0:
            return grave[0](1)
        s = Som(2.4, 165 + v)
        if v == 1:                                                   # uivo rouco
            s.fala(0.0, 1.7, 'uou', [210, 330, 345, 330, 240], 1, aspero=.22, sopro=.16, corpo=.95, ataque=.2, solta=.5, tremor=.006)
            return s.sala(1.0, .3, 3500).pronto(0.42)
        for k in range(2):
            s.fala(0.02 + k * .30, 0.16, 'ao', [170, 250, 130], 1, aspero=.95, sopro=.5, corpo=.95, sub=.5, ataque=.008)
        return s.pronto(0.45)
    return ambiente, grave[1], grave[2]


def _cervo():
    def ambiente(v):
        s = Som(2.0, 170 + v)
        if v < 2:                                                    # bramido: sobe, assobia e cai
            s.fala(0.0, 1.2, 'oieo', [260, 640 + 80 * v, 900, 720, 300], 1, aspero=.35, sopro=.22, corpo=1.05, ataque=.1, solta=.4, tremor=.01)
        else:
            s.chiado(0.0, .22, 500, 4200, .9, .01)
            s.ronco(0.05, .2, [90, 74], .6, corpo=.9)
        return s.sala(.7, .2).pronto(0.4)

    def dor(v):
        s = Som(.8, 270 + v)
        s.fala(0.0, .30, 'ea', [420, 560 + 60 * v, 300], 1, aspero=.55, sopro=.3, corpo=1.1, ataque=.01)
        return s.pronto(.48)

    def morte(v):
        s = Som(1.8, 370)
        s.fala(0.0, 1.0, 'eao', [560, 420, 150], 1, aspero=.5, sopro=.4, corpo=1.05, ataque=.02, solta=.7)
        return s.sala(.7, .2).pronto(.5)
    return ambiente, dor, morte


def _corcel():
    def relincho(s, em, dur, alto, forca=1):
        s.fala(em, dur, 'iea', [alto, alto * 1.15, alto * .8, alto * .5], forca, aspero=.5, sopro=.5, corpo=1.1, sub=.2, ataque=.03, solta=.5, tremor=.11)

    def ossos(s, em, n, passo=.06):
        for k in range(n):
            s.estalo(em + k * passo * s.r.uniform(.8, 1.2), [s.r.uniform(700, 1500), s.r.uniform(1900, 3000)], .013, s.r.uniform(.35, .7))

    def ambiente(v):
        s = Som(1.8, 180 + v)
        if v == 1:
            ossos(s, 0.0, 9)
            s.chiado(.1, .5, 400, 2600, .5, .05)
        else:
            relincho(s, 0.0, 1.0, 430 + 90 * v, .9)
            ossos(s, .7, 4)
        return s.sala(1.0, .38, 3500).pronto(.4)

    def dor(v):
        s = Som(.9, 280 + v)
        relincho(s, 0, .36, 560 + 60 * v)
        ossos(s, 0, 4, .04)
        return s.sala(.7, .3, 3500).pronto(.48)

    def morte(v):
        s = Som(2.2, 380)
        relincho(s, 0, 1.1, 520)
        ossos(s, .7, 14, .065)
        return s.sala(1.1, .4, 3500).pronto(.5)
    return ambiente, dor, morte


def _dragonete():
    def ambiente(v):
        s = Som(1.6, 190 + v)
        if v == 1:
            s.ronco(0, .9, [88, 110, 80], 1, 120, 3000, 'or', 1.0)
            for k in range(10):
                s.estalo(.1 + s.r.uniform(0, .8), [s.r.uniform(1500, 4000)], .004, .4, 1)
        else:
            s.fala(0, .5, 'ae', [380, 760 + 120 * v, 520], 1, aspero=.8, sopro=.35, corpo=1.25, sub=.35, ataque=.03)
            s.chiado(.35, .5, 700, 5000, .35, .05, .4, 22)
        return s.pronto(.42)

    def dor(v):
        s = Som(.8, 290 + v)
        s.fala(0, .30, 'ia', [820, 1050 + 90 * v, 560], 1, aspero=.8, sopro=.3, corpo=1.3, sub=.3, ataque=.008)
        return s.pronto(.48)

    def morte(v):
        s = Som(2.0, 390)
        s.fala(0, 1.0, 'aeo', [900, 680, 210], 1, aspero=.85, sopro=.4, corpo=1.2, sub=.4, ataque=.02, solta=.6)
        s.chiado(.7, 1.0, 300, 3500, .5, .2, .5, 16)
        return s.pronto(.5)
    return ambiente, dor, morte


def _guardiao():
    """Garganta enorme e pedra raspando em pedra."""
    return _bicho(910, [38, 47, 32], [74, 88, 48], [84, 60, 26], .92, 'ou', (90, 900), 1.35)


def _pudge():
    b = _bicho(400, [58, 66, 50], [110, 130, 74], [120, 80, 38], .72, 'ou')

    def ambiente(v):
        s = Som(2.0, 400 + v)
        s.ronco(0, .9 + .2 * v, [56, 70, 48], 1, 60, 1200, ('ou', 'ua', 'mo')[v], .72)
        s.bolhas(.1, 1.1, 14 + 4 * v, 90, 420, .55)
        return s.pronto(.48)

    def dor(v):
        s = Som(.9, 412 + v)
        s.ronco(0, .4, [115, 135, 80], 1, 80, 2000, 'ao', .74, .5, .012)
        s.bolhas(.1, .3, 6, 120, 500, .5)
        return s.pronto(.5)
    return ambiente, dor, b[2]


def _axe():
    def ambiente(v):
        s = Som(1.5, 420 + v)
        l = ([('a', .14, 1.4, 1.2, 1, .06), ('a', .14, 1.35, 1.1, 1, .06), ('a', .22, 1.3, .9, 1, 0)], [('oa', .50, .9, 1.5, 1, 0)], [('r', .5, .8, 1.0, .9, .03), ('a', .20, 1.6, 1.1, 1, 0)])[v]
        _silabas(s, l, 104, aspero=.8, sopro=.2, corpo=.86, sub=.3)
        return s.pronto(.5)

    def dor(v):
        s = Som(.7, 430 + v)
        s.fala(0, .26, 'ao', [190, 215 + 20 * v, 130], 1, aspero=.95, sopro=.25, corpo=.86, sub=.35, ataque=.008)
        return s.pronto(.5)

    def morte(v):
        s = Som(2.0, 440)
        s.fala(0, 1.3, 'aou', [215, 190, 120, 58], 1, aspero=.9, sopro=.3, corpo=.84, sub=.4, ataque=.02, solta=.6)
        return s.sala(.8, .2).pronto(.55)
    return ambiente, dor, morte


def _mirana():
    felino = _bicho(450, [78, 96, 70], [220, 260, 150], [240, 170, 70], 1.0, 'ra', (500, 4500), .7)

    def dor(v):
        s = Som(.6, 456 + v)
        s.fala(0, .20 + .04 * v, 'ae', [330, 410, 270], 1, aspero=.3, sopro=.25, corpo=1.12, ataque=.008)
        return s.sala(.5, .15).pronto(.46)

    def morte(v):
        s = Som(2.0, 460)
        s.fala(0, .9, 'aeo', [400, 330, 200], .9, aspero=.25, sopro=.4, corpo=1.12, ataque=.02, solta=.7)
        s.ronco(.5, .9, [150, 110, 60], .6, vogais='ou', corpo=.95)
        return s.sala(1.0, .3).pronto(.5)
    return felino[0], dor, morte


def _druida():
    def ambiente(v):
        s = Som(1.7, 470 + v)
        l = ([('m', .36, 1.0, .9, .8, .05), ('ur', .34, .95, .75, .8, 0)], [('ao', .22, 1.2, 1.0, .9, .06), ('re', .20, 1.1, 1.0, .8, .03), ('u', .30, .9, .7, .8, 0)], [('mo', .6, .8, 1.0, .8, 0)])[v]
        _silabas(s, l, 96, aspero=.62, sopro=.34, corpo=.95, sub=.2)
        return s.pronto(.44)

    def dor(v):
        s = Som(.7, 480 + v)
        s.fala(0, .28, 'oa', [150, 175 + 15 * v, 110], 1, aspero=.8, sopro=.35, corpo=.95, ataque=.01)
        return s.pronto(.5)

    def morte(v):
        s = Som(2.0, 490)
        s.fala(0, 1.2, 'oau', [160, 120, 58], 1, aspero=.8, sopro=.6, corpo=.92, sub=.3, ataque=.03, solta=.7)
        return s.sala(.9, .25).pronto(.5)
    return ambiente, dor, morte


def _lich():
    def ambiente(v):
        s = Som(2.2, 500 + v)
        s.fala(0, 1.2, ('ue', 'ai', 'ou')[v], ([104, 92, 78], [80, 98, 88], [90, 72, 64])[v], .8, aspero=.25, sopro=.95, corpo=.95, ataque=.2, solta=.6)
        s.chiado(.1, 1.3, 2600, 8000, .30, .3, .35, 7)
        s.cristal(.5, 1480 + 170 * v, .6, .30)
        return s.coro(.021, .008, .5).sala(1.3, .42).pronto(.42)

    def dor(v):
        s = Som(.9, 510 + v)
        s.cristal(0, 1700 + 300 * v, .18, .8)
        s.fala(0, .30, 'ea', [190, 220, 130], .8, aspero=.5, sopro=.8, corpo=1.0, ataque=.01)
        return s.sala(.9, .32).pronto(.48)

    def morte(v):
        s = Som(2.8, 520)
        s.fala(0, 1.5, 'aou', [230, 150, 60], 1, aspero=.4, sopro=1.0, corpo=.95, ataque=.03, solta=.8)
        for k in range(20):
            s.cristal(.5 + k * .06, s.r.uniform(1100, 4600), .3, .35)
        return s.coro().sala(1.5, .4).pronto(.52)
    return ambiente, dor, morte


def _invocador():
    def ambiente(v):
        s = Som(1.8, 530 + v)
        l = ([('ea', .10, 1.5, 1.3, .9, .05), ('a', .10, 1.4, 1.2, .9, .05), ('a', .11, 1.3, 1.1, .8, .05), ('a', .20, 1.15, .85, .8, 0)],
             [('m', .30, 1.0, 1.2, .7, .03), ('ie', .20, 1.3, 1.1, .8, .02), ('o', .26, 1.0, .85, .8, 0)], [('au', .24, 1.25, 1.0, .9, .05), ('ei', .30, 1.0, 1.3, .8, 0)])[v]
        _silabas(s, l, 146, aspero=.08, sopro=.12, corpo=1.0, tremor=.004)
        s.cristal(.1, 990 + 330 * v, .7, .12)
        return s.sala(1.0, .3).pronto(.44)

    def dor(v):
        s = Som(.7, 540 + v)
        s.fala(0, .24, 'ea', [230, 270 + 25 * v, 180], 1, aspero=.25, sopro=.2, corpo=1.0, ataque=.008)
        return s.sala(.6, .2).pronto(.48)

    def morte(v):
        s = Som(2.8, 550)
        s.fala(0, 1.5, 'aeou', [290, 300, 210, 80], 1, aspero=.35, sopro=.3, corpo=1.0, ataque=.02, solta=.6)
        for k, f in enumerate((1320, 990, 660)):
            s.cristal(.5 + .35 * k, f, .9, .5)
        return s.coro().sala(1.6, .4).pronto(.52)
    return ambiente, dor, morte


def _curupira():
    def ambiente(v):
        s = Som(1.5, 960 + v)
        for k, (em, vog, f) in enumerate((((0, 'ie', 300), (.22, 'ea', 260)), ((0, 'ui', 240), (.3, 'iu', 330)), ((0, 'ai', 280), (.16, 'i', 340), (.34, 'o', 210)))[v]):
            s.fala(em, .24, vog, [f, f * 1.25, f * .85], .9, aspero=.5, sopro=.3, corpo=1.25, ataque=.01)
        for k in range(5):
            s.estalo(.5 + k * .09 + s.r.uniform(0, .03), [s.r.uniform(900, 2200), 2900], .01, .25)
        return s.sala(.9, .3).pronto(.46)

    def dor(v):
        s = Som(.6, 970 + v)
        s.fala(0, .24, 'ia', [420 + 40 * v, 520, 300], 1, aspero=.6, sopro=.25, corpo=1.25, ataque=.006)
        return s.sala(.5, .2).pronto(.48)

    def morte(v):
        return curupira_ri()
    return ambiente, dor, morte


def _boitata():
    def ambiente(v):
        s = Som(2.8, 980 + v)
        s.chiado(0, 2.2, 1800, 9000, .7, .5, .35, 14 + 4 * v)
        s.ronco(.2, 1.9, [44, 58 + 6 * v, 40], .8, 40, 1100, 'uou', .6, .6, .4)
        for k in range(26):
            s.estalo(s.r.uniform(0, 2.4), [s.r.uniform(700, 3000), s.r.uniform(2500, 5000)], .008, .4, .7)
        return s.sala(1.2, .3, 4000).pronto(.5)

    def dor(v):
        s = Som(1.0, 985 + v)
        s.chiado(0, .7, 2500, 9500, 1, .01, .3, 40)
        s.ronco(0, .5, [90, 130, 60], .8, 60, 2500, 'ea', .8, .4, .02)
        return s.sala(.5, .2).pronto(.5)

    def morte(v):
        s = Som(3.0, 990)
        s.ronco(0, 1.8, [120, 90, 36], 1, 50, 2500, 'aou', .8, .5, .02)
        s.chiado(.2, 2.5, 1200, 9000, 1, .1)
        for k in range(40):
            s.estalo(s.r.uniform(.2, 2.6), [s.r.uniform(600, 2600), 4000], .01, .45, .8)
        return s.sala(1.4, .35, 4000).pronto(.55)
    return ambiente, dor, morte


def _auroque():
    """Mugido fundo que vem do peito, com bafo."""
    def ambiente(v):
        s = Som(2.8, 1010 + v)
        s.fala(0, 1.5 + .2 * v, ('uoo', 'uou', 'mou')[v], ([62, 84, 80, 58], [70, 66, 92, 54], [58, 74, 70, 50])[v], 1, aspero=.45, sopro=.3, corpo=.62, sub=.6, ataque=.15, solta=.5)
        s.chiado(1.5, .7, 200, 1600, .3, .1)
        return s.sala(1.2, .28, 3000).pronto(.5)

    def dor(v):
        s = Som(1.1, 1020 + v)
        s.fala(0, .5, 'oau', [96 + 8 * v, 120, 70], 1, aspero=.8, sopro=.35, corpo=.64, sub=.5, ataque=.015)
        s.chiado(.3, .4, 200, 2200, .5, .05)
        return s.pronto(.52)

    def morte(v):
        s = Som(3.0, 1030)
        s.fala(0, 1.8, 'oauu', [110, 96, 64, 36], 1, aspero=.75, sopro=.45, corpo=.6, sub=.6, ataque=.03, solta=.6)
        s.chiado(1.4, 1.2, 150, 1400, .5, .2)
        return s.sala(1.2, .3, 3000).pronto(.55)
    return ambiente, dor, morte


def _lebre():
    def ambiente(v):
        s = Som(.9, 1040 + v)
        for k in range(3 + v):
            s.fala(k * .11, .07, 'i', [620 + 40 * v, 780, 560], .7, aspero=.4, sopro=.5, corpo=1.6, ataque=.005)
        return s.pronto(.36)

    def dor(v):
        s = Som(.5, 1050 + v)
        s.fala(0, .2, 'ie', [900 + 90 * v, 1250, 700], 1, aspero=.6, sopro=.3, corpo=1.6, ataque=.005)
        return s.pronto(.46)

    def morte(v):
        s = Som(1.0, 1060)
        s.fala(0, .55, 'iea', [1200, 980, 420], 1, aspero=.6, sopro=.4, corpo=1.5, ataque=.005, solta=.5)
        return s.pronto(.48)
    return ambiente, dor, morte


def _capivara():
    """Assobio curto, estalos de dente e um ronronar satisfeito."""
    def ambiente(v):
        s = Som(1.5, 1070 + v)
        if v == 0:
            for k in range(9):
                s.fala(k * .085, .06, 'o', [190, 230, 170], .8, aspero=.25, sopro=.3, corpo=1.05, ataque=.008)
        elif v == 1:
            s.fala(0, .32, 'ui', [520, 760, 980], .8, aspero=.1, sopro=.45, corpo=1.3, ataque=.02)
        else:
            s.ronco(0, 1.0, [66, 74, 60], .7, 60, 1100, 'ou', 1.0, .4, .2)
        return s.pronto(.38)

    def dor(v):
        s = Som(.6, 1080 + v)
        s.fala(0, .24, 'ai', [420 + 50 * v, 610, 340], 1, aspero=.5, sopro=.3, corpo=1.2, ataque=.008)
        return s.pronto(.46)

    def morte(v):
        s = Som(1.4, 1090)
        s.fala(0, .8, 'aeu', [560, 400, 180], 1, aspero=.45, sopro=.4, corpo=1.15, ataque=.01, solta=.6)
        return s.pronto(.48)
    return ambiente, dor, morte


def trompa_auroque():
    """Chifre sem metal: uma nota rouca que quebra para cima e volta."""
    s = Som(4.0, 1100)
    _trompa(s, 0, 1.3, 73)
    _trompa(s, 1.2, 2.2, 110, .9)
    _trompa(s, 1.24, 2.1, 73, .6)
    return s.sala(2.2, .4, 2600).pronto(.6)


def laco_fecha():
    s = Som(.9, 1110)
    s.chiado(0, .16, 900, 7000, .9, .01)
    s.estalo(.12, [240, 620, 1500], .05, 1)
    s.ranger(.16, .45, 26, 60, [320, 780, 1500], .6)
    return s.pronto(.5)


def moedas():
    """Punhado de cobre caindo na mao: batidas curtas, cada moeda com o seu tom, sem brilho de sino."""
    s = Som(.7, 1125)
    for k, em in enumerate((0, .07, .11, .19, .24, .36, .43)):
        f = 1500 + 260 * ((k * 5) % 4)
        s.estalo(em, [f, f * 1.52, f * 2.31], .06 + .01 * (k % 3), .9 - .09 * k)
        s.chiado(em, .02, 2500, 8000, .25, .002)
    return s.pronto(.4)


def esfolar():
    s = Som(1.0, 1120)
    for k in range(3):
        s.chiado(k * .22, .18, 500 + 200 * k, 6500, .8, .03, .4, 30)
    s.estalo(.7, [180, 420], .05, .7)
    return s.pronto(.42)


def _devorador():
    """Barriga roncando, garganta cheia de saliva e um rosnado que sobra."""
    b = _bicho(1200, [52, 64, 44], [130, 160, 88], [140, 96, 34], .7, 'ou')

    def ambiente(v):
        s = Som(2.2, 1200 + v)
        s.ronco(0, 1.0 + .2 * v, [48, 66, 40], 1, 50, 1300, ('uo', 'ou', 'ua')[v], .7)
        s.bolhas(.2, 1.2, 12 + 5 * v, 80, 520, .6)
        return s.pronto(.46)

    def dor(v):
        s = Som(.9, 1212 + v)
        s.ronco(0, .4, [140 + 14 * v, 170, 90], 1, 90, 3000, 'ea', .8, .4, .01)
        s.bolhas(.15, .3, 6, 150, 700, .4)
        return s.pronto(.5)
    return ambiente, dor, b[2]


def devorador_come():
    s = Som(1.6, 1220)
    for k in range(4):
        em = k * .26
        s.estalo(em, [160, 420, 1100], .05, .9)
        s.chiado(em + .02, .12, 300, 3800, .5, .01)
        s.bolhas(em + .05, .15, 4, 120, 600, .5)
    s.ronco(1.05, .4, [120, 80, 46], .7, 50, 900, 'ou', .7, .4, .05)
    return s.pronto(.5)


def devorador_cresce():
    """Osso estalando, pele esticando e um rugido que desce."""
    s = Som(3.8, 1230)
    for k in range(14):
        s.estalo(k * .07 + s.r.uniform(0, .04), [s.r.uniform(200, 900), s.r.uniform(1200, 2600)], .03, .6)
    s.ranger(0, 1.1, 20, 44, [240, 520, 990], .5)
    s.ronco(.9, 2.0, [78, 128, 96, 42], 1.2, 40, 2600, 'oau', .6, .6, .12)
    s.bolhas(1.2, 1.2, 14, 80, 400, .4)
    return s.sala(1.6, .35, 3000).pronto(.62)


def devorador_suga():
    """Ar puxado para dentro, cada vez mais agudo, e a boca fechando."""
    s = Som(2.6, 1240)
    for k in range(8):
        s.chiado(k * .23, .42, 200 + 130 * k, 1200 + 620 * k, .35 + k * .08, .12, .2, 18)
    s.ronco(0, 1.9, [40, 58, 92], .7, 40, 900, 'uo', .6, .1, .3)
    s.estalo(1.98, [130, 340, 900], .08, 1.6)
    return s.pronto(.56)


def devorador_engasga():
    s = Som(2.6, 1250)
    for k in range(5):
        s.fala(k * .34, .2, 'ea', [150 - 8 * k, 210, 90], 1, aspero=.95, sopro=.5, corpo=.75, sub=.5, ataque=.006)
        s.bolhas(k * .34 + .12, .18, 5, 140, 700, .5)
    s.ronco(1.8, .6, [110, 70, 40], .7, 60, 1000, 'ou', .7, .5, .05)
    return s.pronto(.55)


def assobio_mata():
    """Assobio comprido que sobe, para e desce, como quem chama do meio das arvores."""
    s = Som(3.2, 995)
    for em, dur, alt in ((0, .55, [1150, 1500, 1980]), (.68, 1.25, [2150, 2080, 1500, 1180])):
        n = int(dur * SR)
        u = np.linspace(0, 1, n)
        f = np.interp(u, np.linspace(0, 1, len(alt)), alt) * (1 + .012 * np.sin(2 * np.pi * 6 * u * dur))
        env = np.minimum(1, u * dur / .05) * np.minimum(1, (1 - u) / .25)
        fase = 2 * np.pi * np.cumsum(f) / SR
        s.soma((np.sin(fase) + .12 * np.sin(2 * fase) + .10 * s.ruido(1200, 5000, n)) * env, em, .9)
    return s.sala(2.4, .5, 4500).pronto(.5)


def assobio_montaria():
    """Assobio de dedos na boca, curto e forte: um toque baixo e outro que sobe e cai."""
    s = Som(1.5, 1301)
    for em, dur, alt in ((0, .16, [1500, 1720]), (.22, .46, [1650, 2550, 2620, 1900])):
        n = int(dur * SR)
        u = np.linspace(0, 1, n)
        f = np.interp(u, np.linspace(0, 1, len(alt)), alt)
        env = np.minimum(1, u * dur / .015) * np.minimum(1, (1 - u) / .15)
        fase = 2 * np.pi * np.cumsum(f) / SR
        s.soma((np.sin(fase) + .18 * np.sin(2 * fase) + .14 * s.ruido(1500, 6000, n)) * env, em, .9)
    return s.sala(.8, .25, 5000).pronto(.5)


def curupira_ri():
    """Risada de menino rouca, cada vez mais longe."""
    s = Som(2.4, 997)
    for k in range(8):
        f = 390 - k * 14 + s.r.uniform(-20, 20)
        s.fala(k * .16, .13, 'ia' if k % 2 else 'ea', [f, f * 1.12, f * .8], 1 - k * .08, aspero=.55, sopro=.35, corpo=1.22, ataque=.008)
    return s.coro().sala(1.6, .4).pronto(.52)


def _caranguejo():
    """Sem voz: estalos de pinca e areia raspada."""
    def ambiente(v):
        s = Som(.9, 2100 + v)
        for k in range(3 + v):
            s.estalo(k * .13 + s.r.uniform(0, .04), [1500 + 90 * v, 2350, 3600], .018, .7, .5)
        s.chiado(.05, .5, 900, 5200, .12, .1, .8, 26)
        return s.pronto(.3)

    def dor(v):
        s = Som(.5, 2110 + v)
        s.estalo(0, [980 + 80 * v, 1700, 2900], .04, 1, .7); s.chiado(.03, .25, 1200, 6500, .35, .01, .6, 40)
        return s.pronto(.42)

    def morte(v):
        s = Som(.9, 2120)
        s.estalo(0, [720, 1240, 2100], .07, 1, .9); s.estalo(.12, [1100, 1900], .03, .6, .6); s.chiado(.1, .6, 500, 4200, .4, .02, .5, 18)
        return s.pronto(.45)
    return ambiente, dor, morte


def _tatu():
    """Fuca a terra: fungadas curtas."""
    def ambiente(v):
        s = Som(1.0, 2200 + v)
        for k in range(3 + v):
            s.chiado(k * .17, .12, 420, 2600, .6, .02, .4, 60)
            s.fala(k * .17, .1, 'u', [150 + 12 * v, 120], .35, aspero=.5, sopro=.8, corpo=1.3, ataque=.01)
        return s.pronto(.3)

    def dor(v):
        s = Som(.5, 2210 + v)
        s.fala(0, .22, 'iu', [380 + 40 * v, 520, 260], 1, aspero=.6, sopro=.5, corpo=1.4, ataque=.006)
        return s.pronto(.42)

    def morte(v):
        s = Som(1.0, 2220)
        s.fala(0, .55, 'ieu', [460, 380, 140], 1, aspero=.6, sopro=.6, corpo=1.3, ataque=.01, solta=.6); s.chiado(.35, .4, 300, 1800, .4, .05)
        return s.pronto(.44)
    return ambiente, dor, morte


def _marreco():
    """Grasnido rouco, sempre reclamando."""
    def ambiente(v):
        s = Som(1.1, 2300 + v)
        for k in range(2 + v):
            s.fala(k * .24, .17, 'ea', [250 - 14 * k + 10 * v, 290 - 14 * k, 200], 1 - .15 * k, aspero=.95, sopro=.3, corpo=1.25, sub=.35, ataque=.008)
        return s.pronto(.42)

    def dor(v):
        s = Som(.5, 2310 + v)
        s.fala(0, .24, 'ae', [330 + 30 * v, 420, 240], 1, aspero=1.0, sopro=.35, corpo=1.3, sub=.3, ataque=.005)
        return s.pronto(.48)

    def morte(v):
        s = Som(1.1, 2320)
        s.fala(0, .65, 'eau', [400, 300, 130], 1, aspero=1.0, sopro=.45, corpo=1.2, sub=.45, ataque=.008, solta=.6)
        return s.pronto(.48)
    return ambiente, dor, morte


def _esquilo():
    """Bronca rapida e aguda, com dente batendo."""
    def ambiente(v):
        s = Som(.9, 2400 + v)
        for k in range(5 + v):
            s.fala(k * .085, .045, 'i', [980 + 60 * v, 1240, 840], .8, aspero=.55, sopro=.35, corpo=1.7, ataque=.004)
            s.estalo(k * .085 + .045, [2400, 3700], .01, .25, .4)
        return s.pronto(.32)

    def dor(v):
        s = Som(.4, 2410 + v)
        s.fala(0, .15, 'ie', [1250 + 110 * v, 1600, 1000], 1, aspero=.6, sopro=.3, corpo=1.75, ataque=.004)
        return s.pronto(.42)

    def morte(v):
        s = Som(.8, 2420)
        s.fala(0, .42, 'iea', [1500, 1250, 560], 1, aspero=.6, sopro=.45, corpo=1.7, ataque=.005, solta=.6)
        return s.pronto(.44)
    return ambiente, dor, morte


def _pinguim():
    """Zurro de jumento em corpo pequeno."""
    def ambiente(v):
        s = Som(1.6, 2500 + v)
        for k in range(2 + (v > 0)):
            s.chiado(k * .42, .16, 500, 3000, .3, .06)
            s.fala(k * .42 + .15, .24, 'oa', [300 + 25 * v + 30 * k, 390 + 30 * k, 300], .8 + .1 * k, aspero=.7, sopro=.35, corpo=1.1, sub=.45, ataque=.02)
        return s.pronto(.42)

    def dor(v):
        s = Som(.6, 2510 + v)
        s.fala(0, .28, 'ao', [420 + 40 * v, 540, 300], 1, aspero=.8, sopro=.35, corpo=1.15, sub=.4, ataque=.008)
        return s.pronto(.47)

    def morte(v):
        s = Som(1.3, 2520)
        s.fala(0, .8, 'aou', [480, 360, 140], 1, aspero=.75, sopro=.5, corpo=1.05, sub=.5, ataque=.01, solta=.6)
        return s.pronto(.48)
    return ambiente, dor, morte


def _escorpiao():
    """Chocalho seco de casca e um chiado baixo."""
    def ambiente(v):
        s = Som(1.1, 2600 + v)
        for k in range(9 + 2 * v):
            s.estalo(k * .06 + s.r.uniform(0, .015), [2100 + 70 * k, 3400], .008, .4 + .04 * k, .6)
        s.chiado(.1, .8, 2200, 8000, .3, .2, .7, 34)
        return s.pronto(.32)

    def dor(v):
        s = Som(.5, 2610 + v)
        s.chiado(0, .32, 1800 + 200 * v, 8500, .8, .008, .5, 55); s.estalo(0, [1300, 2200], .03, .8, .6)
        return s.pronto(.44)

    def morte(v):
        s = Som(1.1, 2620)
        s.chiado(0, .8, 1200, 7000, .8, .01, .6, 28)
        for k in range(6):
            s.estalo(.1 + k * k * .022, [900 - 60 * k, 1700], .03, .6, .7)
        return s.pronto(.46)
    return ambiente, dor, morte


def _ratazana():
    """Guincho de rato grande, rouco no fim."""
    def ambiente(v):
        s = Som(.9, 2700 + v)
        for k in range(2 + v):
            s.fala(k * .2, .12, 'ie', [760 + 50 * v, 930, 610], .8, aspero=.75, sopro=.4, corpo=1.45, ataque=.006)
        s.chiado(.1, .4, 700, 4000, .15, .05, .6, 40)
        return s.pronto(.36)

    def dor(v):
        s = Som(.5, 2710 + v)
        s.fala(0, .24, 'ie', [1000 + 90 * v, 1280, 700], 1, aspero=.85, sopro=.35, corpo=1.45, ataque=.005)
        return s.pronto(.46)

    def morte(v):
        s = Som(1.1, 2720)
        s.fala(0, .65, 'ieu', [1200, 900, 300], 1, aspero=.85, sopro=.5, corpo=1.35, sub=.25, ataque=.006, solta=.6)
        return s.pronto(.48)
    return ambiente, dor, morte


def _passarinho():
    """Assobios curtos que sobem e descem, cada variacao com a sua frase."""
    def pio(s, em, dur, alturas, forca=.8):
        n = int(dur * SR)
        u = np.linspace(0, 1, n)
        f = np.interp(u, np.linspace(0, 1, len(alturas)), alturas) * (1 + .02 * np.sin(2 * np.pi * 38 * u * dur))
        fase = 2 * np.pi * np.cumsum(f) / SR
        s.soma((np.sin(fase) + .18 * np.sin(2 * fase)) * np.sin(np.pi * u) ** .7, em, forca)

    def ambiente(v):
        s = Som(1.5, 2800 + v)
        frases = (((0, .12, (3100, 3900, 3300)), (.2, .12, (3100, 3900, 3300)), (.42, .26, (4200, 2900, 3600))),
                  tuple((k * .11, .07, (4300 - 90 * k, 3700 - 90 * k)) for k in range(7)),
                  ((0, .3, (2500, 2700, 2600)), (.36, .16, (3400, 3000)), (.56, .1, (3900, 4400)), (.7, .22, (3500, 2600))))
        for em, dur, alt in frases[v]:
            pio(s, em, dur, alt)
        return s.sala(.5, .12, 6000).pronto(.24)

    def dor(v):
        s = Som(.35, 2810 + v)
        pio(s, 0, .13, (4600 + 200 * v, 5200, 3400), 1)
        return s.pronto(.34)

    def morte(v):
        s = Som(.7, 2820)
        pio(s, 0, .4, (4700, 3900, 1900), 1)
        return s.pronto(.34)
    return ambiente, dor, morte


def _coruja():
    """Pio fundo e redondo, em pares."""
    def ambiente(v):
        s = Som(2.0, 2900 + v)
        for em, dur, f in (((0, .22, 370), (.36, .7, 345)), ((0, .16, 380), (.24, .16, 380), (.5, .75, 340)), ((0, .9, 355),))[v]:
            s.fala(em, dur, 'uu', [f * .94, f, f * .9], .9, aspero=.04, sopro=.12, corpo=.9, ataque=.05, solta=.45, tremor=.012)
        return s.sala(.9, .22, 2500).pronto(.4)

    def dor(v):
        s = Som(.5, 2910 + v)
        s.fala(0, .28, 'ie', [900 + 80 * v, 1150, 700], 1, aspero=.9, sopro=.7, corpo=1.4, ataque=.006)
        return s.pronto(.42)

    def morte(v):
        s = Som(1.0, 2920)
        s.fala(0, .6, 'eou', [820, 520, 230], 1, aspero=.6, sopro=.6, corpo=1.2, ataque=.01, solta=.6)
        return s.pronto(.42)
    return ambiente, dor, morte


def _gaivota():
    """Grito que cai, repetido e cada vez mais curto."""
    def ambiente(v):
        s = Som(1.9, 3000 + v)
        em = 0
        for k in range(2 + v):
            dur = .42 - .08 * k
            s.fala(em, dur, 'iea', [900 + 40 * v, 1280 - 40 * k, 760], .95 - .12 * k, aspero=.45, sopro=.25, corpo=1.5, ataque=.02, solta=.4)
            em += dur + .05
        return s.sala(.6, .14, 5000).pronto(.34)

    def dor(v):
        s = Som(.5, 3010 + v)
        s.fala(0, .24, 'ea', [1300 + 90 * v, 1500, 900], 1, aspero=.7, sopro=.35, corpo=1.5, ataque=.006)
        return s.pronto(.42)

    def morte(v):
        s = Som(1.0, 3020)
        s.fala(0, .6, 'iau', [1400, 1000, 380], 1, aspero=.65, sopro=.45, corpo=1.4, ataque=.008, solta=.6)
        return s.pronto(.42)
    return ambiente, dor, morte


def _cogumelo():
    """Cantarola de boca fechada, com um estalinho de borracha."""
    def ambiente(v):
        s = Som(1.1, 3100 + v)
        for k, f in enumerate(((420, 530, 470), (500, 420, 560, 500), (460, 610))[v]):
            s.fala(k * .19, .15, 'um', [f, f * 1.08], .8, aspero=.05, sopro=.12, corpo=1.7, ataque=.02)
        s.bolhas(.05, .6, 3, 300, 650, .25)
        return s.pronto(.3)

    def dor(v):
        s = Som(.4, 3110 + v)
        s.fala(0, .16, 'ui', [620 + 70 * v, 900], 1, aspero=.1, sopro=.2, corpo=1.8, ataque=.006); s.bolhas(0, .1, 2, 250, 500, .5)
        return s.pronto(.4)

    def morte(v):
        s = Som(.9, 3120)
        s.fala(0, .5, 'iou', [820, 560, 220], 1, aspero=.12, sopro=.3, corpo=1.7, ataque=.008, solta=.6); s.bolhas(.3, .3, 4, 180, 420, .5)
        return s.pronto(.4)
    return ambiente, dor, morte


def _voz_bicho(semente, falas, dor_, morte_, alto=.32):
    """Bicho de garganta simples. falas: por variacao, (quando, dura, vogais, alturas, forca); dor_ e morte_: (dura, vogais, alturas)."""
    def montar(dur, seed, lista, jeito):
        s = Som(dur, seed)
        for em, d, vog, f0, forca in lista:
            s.fala(em, d, vog, f0, forca, **jeito)
        return s

    def fabrica(jeito, extra=None):
        def ambiente(v):
            s = montar(max(e + d for e, d, *_ in falas[v]) + .45, semente + v, falas[v], jeito)
            if extra:
                extra(s, v)
            return s.pronto(alto)

        def dor(v):
            return montar(dor_[0] + .25, semente + 10 + v, [(0, dor_[0], dor_[1], [f * (1 + .07 * v) for f in dor_[2]], 1)], jeito).pronto(.42)

        def morte(v):
            return montar(morte_[0] + .35, semente + 20, [(0, morte_[0], morte_[1], morte_[2], 1)], jeito).pronto(.42)
        return ambiente, dor, morte
    return fabrica


def _tucano():
    """Ronco seco de sapo, em serie, com o bico estalando."""
    falas = [[(k * .24, .15, 'eo', [430 - 8 * k, 520, 360], .9) for k in range(n)] for n in (4, 6, 3)]
    return _voz_bicho(3200, falas, (.2, 'ea', [620, 760, 430]), (.5, 'eou', [640, 460, 200]))(dict(aspero=.75, sopro=.3, corpo=1.3, ataque=.01), lambda s, v: [s.estalo(.05 + k * .24, [1700, 2600], .02, .5, .5) for k in range(3 + v)])


def _mico():
    """Assobio fino que desce, e uma tagarelice."""
    falas = [[(0, .3, 'i', [2300, 2900, 2100], .9), (.36, .24, 'i', [2500, 2800, 2000], .7)], [(k * .09, .06, 'ie', [1900 + 80 * (k % 3), 2200, 1700], .8) for k in range(9)], [(0, .5, 'iu', [2700, 2500, 1700], .9)]]
    return _voz_bicho(3300, falas, (.18, 'ia', [2300, 2900, 1700]), (.5, 'iea', [2500, 1900, 800]))(dict(aspero=.2, sopro=.15, corpo=1.8, ataque=.008))


def _suricato():
    """Latidinho curto e repetido; o de dor e tambem o alarme."""
    falas = [[(k * .17, .07, 'ua', [900, 1150, 760], .8) for k in range(n)] for n in (3, 5, 2)]
    return _voz_bicho(3400, falas, (.16, 'ia', [1500, 1900, 1200]), (.45, 'iau', [1500, 1050, 420]))(dict(aspero=.5, sopro=.3, corpo=1.65, ataque=.005))


def _urubu():
    """Nao canta: so bufa e chia."""
    def ambiente(v):
        s = Som(1.3, 3500 + v)
        s.chiado(0, .8 - .15 * v, 700, 3800, .8, .08, .4, 22); s.fala(.1, .5, 'uo', [120, 105, 90], .35, aspero=1.0, sopro=.9, corpo=.9)
        return s.pronto(.3)

    def dor(v):
        s = Som(.6, 3510 + v)
        s.chiado(0, .3, 900, 5200, .9, .01, .5, 40); s.fala(0, .26, 'ea', [340 + 40 * v, 420, 240], .8, aspero=1.0, sopro=.7, corpo=1.1, ataque=.008)
        return s.pronto(.42)

    def morte(v):
        s = Som(1.1, 3520)
        s.chiado(0, .75, 600, 4000, .8, .02, .5, 26); s.fala(0, .6, 'eou', [380, 240, 110], .8, aspero=1.0, sopro=.7, corpo=1.0, ataque=.01, solta=.6)
        return s.pronto(.42)
    return ambiente, dor, morte


def _calango():
    """Quase mudo: estalinhos de lingua e um sopro."""
    def ambiente(v):
        s = Som(.8, 3600 + v)
        for k in range(3 + v):
            s.estalo(k * .1, [1500 + 200 * k, 2700], .015, .6, .4)
        return s.pronto(.22)

    def dor(v):
        s = Som(.4, 3610 + v)
        s.chiado(0, .18, 2200 + 200 * v, 8000, .8, .006); s.estalo(0, [1800, 2900], .02, .6, .5)
        return s.pronto(.38)

    def morte(v):
        s = Som(.7, 3620)
        s.chiado(0, .45, 1600, 7000, .7, .01); s.estalo(.05, [1200, 2000], .03, .6, .6)
        return s.pronto(.4)
    return ambiente, dor, morte


def _jararaca():
    """Chiado comprido; o rabo treme nas folhas."""
    def ambiente(v):
        s = Som(1.6, 3700 + v)
        s.chiado(0, 1.1 - .2 * v, 2600, 9500, .7, .12); s.chiado(.3, .6, 1800, 5200, .4, .1, .9, 42)
        return s.pronto(.3)

    def dor(v):
        s = Som(.5, 3710 + v)
        s.chiado(0, .3, 2000 + 250 * v, 10000, 1, .005)
        return s.pronto(.44)

    def morte(v):
        s = Som(1.2, 3720)
        s.chiado(0, .9, 1200, 8000, .9, .01, .3, 18)
        return s.pronto(.44)
    return ambiente, dor, morte


def _tsuru():
    """Trombeta rolada, que ecoa longe."""
    falas = [[(0, .55, 'eo', [620, 860, 700], .95), (.6, .4, 'eo', [660, 840, 640], .7)], [(k * .3, .22, 'o', [740, 880, 700], .85) for k in range(3)], [(0, .8, 'oe', [560, 820, 640], .9)]]
    return _voz_bicho(3800, falas, (.25, 'eo', [900, 1150, 700]), (.7, 'eou', [950, 700, 280]))(dict(aspero=.5, sopro=.2, corpo=1.05, ataque=.02, tremor=.05), lambda s, v: s.sala(.8, .18, 4500))


def _caracol():
    """Gosma e borbulha."""
    def ambiente(v):
        s = Som(1.1, 3900 + v)
        s.bolhas(0, .8, 6 + 2 * v, 160, 480, .6); s.chiado(.1, .5, 400, 1600, .25, .1)
        return s.pronto(.26)

    def dor(v):
        s = Som(.5, 3910 + v)
        s.bolhas(0, .2, 5, 220, 700, .8); s.fala(0, .16, 'u', [420 + 50 * v, 300], .5, aspero=.2, sopro=.4, corpo=1.3)
        return s.pronto(.4)

    def morte(v):
        s = Som(1.0, 3920)
        s.bolhas(0, .7, 12, 120, 500, .8); s.fala(0, .45, 'ou', [380, 160], .5, aspero=.3, sopro=.5, corpo=1.2)
        return s.pronto(.42)
    return ambiente, dor, morte


def _ourico():
    """Funga e bufa baixinho."""
    falas = [[(k * .13, .06, 'u', [260 + 20 * (k % 2), 300], .5) for k in range(n)] for n in (5, 7, 4)]
    return _voz_bicho(4000, falas, (.16, 'i', [1300, 1600, 1000]), (.45, 'iu', [1400, 900, 400]), .26)(dict(aspero=.4, sopro=.8, corpo=1.6, ataque=.006), lambda s, v: [s.chiado(k * .13, .07, 900, 4200, .5, .01) for k in range(5 + v)])


def _submerso(semente, quantas, lo, hi, sopro=None, alto=.24):
    """Bicho do mar nao tem voz: so agua mexendo e bolhas. sopro: (de, ate) do chiado abafado."""
    def ambiente(v):
        s = Som(1.2, semente + v)
        s.bolhas(0, .9, quantas + 2 * v, lo, hi, .6)
        if sopro:
            s.chiado(.05, .8, sopro[0], sopro[1], .5, .25)
        return s.sala(.4, .2, 1800).pronto(alto)

    def dor(v):
        s = Som(.6, semente + 10 + v)
        s.chiado(0, .22, 200, 1700 + 200 * v, .8, .01); s.bolhas(0, .35, 6, lo, hi * 1.4, .8)
        return s.pronto(.4)

    def morte(v):
        s = Som(1.1, semente + 20)
        s.chiado(0, .5, 120, 1200, .8, .02); s.bolhas(.05, .9, 14, lo * .7, hi, .8)
        return s.pronto(.42)
    return ambiente, dor, morte


def _foca():
    """Latido rouco, em serie."""
    falas = [[(k * .34, .2, 'oa', [330 + 15 * v, 420, 280], .95) for k in range(n)] for v, n in enumerate((3, 2, 4))]
    return _voz_bicho(4600, falas, (.28, 'oa', [480, 620, 360]), (.7, 'oau', [520, 400, 170]))(dict(aspero=.85, sopro=.35, corpo=1.0, ataque=.012))


def _besouro():
    """Patinhas de pedra e um zumbido grave de casca, com um estalo de brasa no meio."""
    def ambiente(v):
        s = Som(1.2, 4700 + v)
        for k in range(6 + v):
            s.estalo(k * .07 + s.r.uniform(0, .02), [900 + 90 * k, 1700], .012, .5, .5)
        s.chiado(.35, .55, 90, 520, .7, .1, .8, 46); s.estalo(.6 + .08 * v, [2600, 4100], .02, .5, .7)
        return s.pronto(.26)

    def dor(v):
        s = Som(.5, 4710 + v)
        s.estalo(0, [620 + 60 * v, 1300], .04, .9, .6); s.chiado(0, .28, 160, 1500, .8, .008, .7, 60)
        return s.pronto(.42)

    def morte(v):
        s = Som(1.1, 4720)
        s.chiado(0, .5, 120, 1200, .9, .01, .7, 34)
        for k in range(5):
            s.estalo(.12 + k * k * .03, [1100 - 120 * k, 2000], .03, .7, .7)
        return s.pronto(.42)
    return ambiente, dor, morte


def _verme():
    """Ossos que batem em fila, da cabeca ao rabo, com um sopro fundo por baixo."""
    def ambiente(v):
        s = Som(1.5, 4800 + v)
        for k in range(7):
            s.estalo(.05 + k * (.075 + .012 * v), [760 - 55 * k, 1480 - 90 * k], .025, .75 - .05 * k, .6)
        s.fala(.15, .9, 'uo', [95 + 8 * v, 82, 70], .45, aspero=.9, sopro=1.0, corpo=.8)
        return s.pronto(.34)

    def dor(v):
        s = Som(.6, 4810 + v)
        for k in range(4):
            s.estalo(k * .035, [980 - 110 * k + 60 * v, 1900], .025, .9, .6)
        s.fala(0, .26, 'ea', [230 + 30 * v, 290, 170], .7, aspero=1.0, sopro=.8, corpo=.9, ataque=.008)
        return s.pronto(.44)

    def morte(v):
        s = Som(1.6, 4820)
        s.fala(0, .7, 'eou', [280, 180, 70], .8, aspero=1.0, sopro=.9, corpo=.85, ataque=.01, solta=.6)
        for k in range(9):
            s.estalo(.2 + k * k * .014, [900 - 60 * k, 1700 - 80 * k], .03, .8, .7)
        return s.pronto(.44)
    return ambiente, dor, morte


def _mariposa():
    """Asa de veludo batendo devagar e um tinido baixo."""
    def ambiente(v):
        s = Som(1.4, 4900 + v)
        for k in range(4 + v):
            s.chiado(k * .17, .12, 180, 1300, .7, .04)
        s.estalo(.3 + .1 * v, [1760, 2637], .3, .22, .1)
        return s.sala(.4, .2, 3000).pronto(.2)

    def dor(v):
        s = Som(.5, 4910 + v)
        s.chiado(0, .16, 500, 3600, .8, .006); s.estalo(0, [2100 + 160 * v, 3300], .12, .5, .2)
        return s.pronto(.36)

    def morte(v):
        s = Som(1.1, 4920)
        for k in range(5):
            s.chiado(k * (.09 + .02 * k), .1, 300, 2200, .7 - .1 * k, .01)
        s.estalo(.05, [1500, 2240], .4, .4, .15)
        return s.pronto(.38)
    return ambiente, dor, morte


VOZES = {   # nome: (tres funcoes, legenda pt, legenda en)
    'goblin': (_povo('goblin'), 'Goblin', 'Goblin'), 'kobold': (_povo('kobold'), 'Kobold', 'Kobold'), 'lizardfolk': (_lagarto(), 'Lizardfolk', 'Lizardfolk'),
    'anao': (_povo('anao'), 'Anão', 'Dwarf'), 'elfo': (_povo('elfo'), 'Elfo', 'Elf'), 'orc': (_povo('orc'), 'Orc', 'Orc'), 'morto': (_morto(), 'Morto-vivo', 'Undead'),
    'exilado': (_povo('exilado'), 'Exilado', 'Exile'),
    'javali': (_javali(), 'Javali', 'Boar'), 'aranha': (_aranha(), 'Aranha de Cristal', 'Crystal Spider'), 'crocodilo': (_lagarto(.62, .62), 'Crocodilo', 'Crocodile'),
    'troll': (_bicho(600, [46, 58, 42], [92, 108, 60], [100, 74, 34], .66, 'uo'), 'Troll', 'Troll'), 'ent': (_ent(), 'Ent', 'Ent'),
    'lobo': (_lobo(), 'Lobo Gigante', 'Dire Wolf'), 'cervo': (_cervo(), 'Cervo Real', 'Royal Deer'), 'corcel': (_corcel(), 'Corcel Ossudo', 'Bone Steed'),
    'dragonete': (_dragonete(), 'Dragonete', 'Dragonling'), 'urso': (_bicho(650, [58, 72, 54], [130, 160, 90], [150, 105, 45], .78, 'oa', (200, 2200), 1.0), 'Urso', 'Bear'),
    'pudge': (_pudge(), 'Pudge', 'Pudge'), 'axe': (_axe(), 'Axe', 'Axe'), 'mirana': (_mirana(), 'Mirana', 'Mirana'), 'druida': (_druida(), 'Lone Druid', 'Lone Druid'),
    'lich': (_lich(), 'Lich', 'Lich'), 'invocador': (_invocador(), 'Invoker', 'Invoker'),
    'guardiao': (_guardiao(), 'Guardião da Caverna', 'Cave Guardian'),
    'devorador': (_devorador(), 'Devorador', 'Devourer'), 'auroque': (_auroque(), 'Auroque', 'Aurochs'), 'lebre': (_lebre(), 'Lebre Galhada', 'Antlered Hare'), 'capivara': (_capivara(), 'Capivara', 'Capybara'),
    'caranguejo': (_caranguejo(), 'Caranguejo', 'Crab'), 'tatu': (_tatu(), 'Tatu-bola', 'Armadillo'), 'marreco': (_marreco(), 'Marreco', 'Duck'), 'esquilo': (_esquilo(), 'Esquilo', 'Squirrel'),
    'pinguim': (_pinguim(), 'Pinguim', 'Penguin'), 'escorpiao': (_escorpiao(), 'Escorpião', 'Scorpion'), 'ratazana': (_ratazana(), 'Ratazana', 'Rat'),
    'passarinho': (_passarinho(), 'Passarinho', 'Little Bird'), 'coruja': (_coruja(), 'Coruja', 'Owl'), 'gaivota': (_gaivota(), 'Gaivota', 'Seagull'), 'cogumelo': (_cogumelo(), 'Cogumelo Vivo', 'Living Mushroom'),
    'tucano': (_tucano(), 'Tucano', 'Toucan'), 'mico': (_mico(), 'Mico', 'Marmoset'), 'jararaca': (_jararaca(), 'Jararaca', 'Pit Viper'), 'suricato': (_suricato(), 'Suricato', 'Meerkat'), 'urubu': (_urubu(), 'Urubu', 'Vulture'),
    'agua_viva': (_submerso(4100, 3, 300, 900, None, .18), 'Água-viva', 'Jellyfish'), 'arraia': (_submerso(4200, 3, 140, 420, (150, 700)), 'Arraia', 'Stingray'), 'cavalo_marinho': (_submerso(4300, 5, 600, 1500, None, .16), 'Cavalo-marinho', 'Seahorse'),
    'tubarao': (_submerso(4400, 5, 90, 300, (80, 500), .32), 'Tubarão', 'Shark'), 'foca': (_foca(), 'Foca', 'Seal'),
    'calango': (_calango(), 'Calango', 'Desert Lizard'), 'tsuru': (_tsuru(), 'Tsuru', 'Crane'), 'caracol': (_caracol(), 'Caracol-cogumelo', 'Mushroom Snail'), 'ourico': (_ourico(), 'Ouriço', 'Hedgehog'),
    'besouro_brasa': (_besouro(), 'Besouro de Brasa', 'Ember Beetle'), 'verme_ossos': (_verme(), 'Verme de Ossos', 'Bone Worm'), 'mariposa': (_mariposa(), 'Mariposa do End', 'End Moth'),
    'curupira': (_curupira(), 'Curupira', 'Curupira'), 'boitata': (_boitata(), 'Boitatá', 'Boitatá'),
}


# ==================================================================================
#  Sons de acontecimento
# ==================================================================================
def _trompa(s, em, dur, f, forca=1.0):
    n = int(dur * SR)
    u = np.linspace(0, 1, n)
    alt = f * np.interp(u, [0, .08, .8, 1], [.93, 1, 1.01, .96]) * (1 + .004 * np.sin(2 * np.pi * 5 * u * dur))
    fase = 2 * np.pi * np.cumsum(alt) / SR
    env = np.interp(u, [0, .06, .3, .85, 1], [0, .8, 1, .85, 0])
    y = sum(np.sin(k * fase) * (env ** (1 + k * .35)) / k ** .75 for k in range(1, 15) if f * k < SR / 2.3)
    s.soma(y / 3.2 + .05 * s.ruido(200, 2500, n) * env, em, forca)


def trompa_invasao():
    s = Som(4.2, 700)
    _trompa(s, 0, 1.0, 98)
    _trompa(s, 1.05, 2.4, 147)
    _trompa(s, 1.08, 2.3, 98, .6)
    return s.sala(1.8, .34, 3000).pronto(.6)


def horda():
    s = Som(4.0, 710)
    n = s.n
    s.soma(s.ruido(25, 120) * np.interp(s.t, [0, .8, 2.5, 4], [0, 1, .8, 0]), 0, 1.2)
    for k in range(5):
        s.fala(.4 + .5 * k, 1.4, 'uoa'[::(-1) ** k], [55 + 9 * k, 74 + 7 * k, 50], .5, aspero=.7, sopro=.8, corpo=.9, sub=.4, ataque=.3, solta=.6)
    for k in range(16):
        s.estalo(.5 + s.r.uniform(0, 2.8), [s.r.uniform(600, 1700), s.r.uniform(2000, 3000)], .012, .4)
    return s.sala(1.6, .4, 2500).pronto(.58)


def rugido_campeao():
    s = Som(2.4, 720)
    s.ronco(0, 1.5, [70, 130, 120, 62], 1, 80, 3000, 'oao', .74, .4, .05)
    s.fala(0.03, 1.4, 'oao', [105, 190, 170, 80], .8, aspero=.95, sopro=.35, corpo=.78, sub=.4, ataque=.05, solta=.4)
    return s.sala(1.0, .25, 3500).pronto(.62)


def boss_acorda():
    s = Som(4.6, 730)
    s.soma(s.ruido(20, 90) * np.interp(s.t, [0, 1.6, 1.8, 4.6], [0, .8, 1.3, 0]), 0, 1.2)
    s.ranger(0, 1.6, 8, 60, [120, 270, 520], .6)
    s.estalo(1.7, [55, 92, 160], .35, 1.8, .7)
    _trompa(s, 1.75, 2.4, 65, .9)
    _trompa(s, 1.75, 2.4, 92, .6)
    return s.sala(2.0, .4, 2500).pronto(.65)


def boss_furia():
    s = Som(2.8, 740)
    s.ronco(0, 1.9, [60, 150, 140, 90, 50], 1, 60, 3500, 'oaeo', .68, .4, .05)
    s.estalo(0, [60, 110], .25, 1.2, .6)
    return s.sala(1.3, .32, 3000).pronto(.65)


def corrente():
    s = Som(1.1, 750)
    for k in range(13):
        f = s.r.uniform(1500, 3400)
        s.cristal(k * .055 + s.r.uniform(0, .02), f, .035, .7)
        s.estalo(k * .055, [f * .4, f * .73], .012, .5, .8)
    return s.pronto(.5)


def grito_axe():
    s = Som(2.0, 760)
    s.fala(0, 1.2, 'oaa', [120, 235, 245, 190], 1, aspero=.9, sopro=.2, corpo=.84, sub=.3, ataque=.04, solta=.25)
    return s.sala(1.2, .3).pronto(.65)


def flecha_lua():
    s = Som(1.7, 770)
    u = s.t / s.t[-1]
    s.soma(s.ruido(900, 8000) * np.exp(-((u - .25) / .16) ** 2), 0, .7)
    for k, f in enumerate((880, 1320, 1760, 2640)):
        s.cristal(.05 * k, f, .5, .5)
    return s.sala(1.0, .3).pronto(.52)


def raizes():
    s = Som(1.8, 780)
    s.ranger(0, 1.0, 20, 80, [160, 390, 760], .9)
    s.soma(s.ruido(30, 400) * np.interp(s.t, [0, .5, 1.8], [0, 1, 0]), 0, .8)
    for k in range(12):
        s.estalo(.2 + s.r.uniform(0, .9), [s.r.uniform(120, 420), s.r.uniform(500, 1100)], .03, .6, .8)
    return s.pronto(.55)


def gelo():
    s = Som(2.0, 790)
    for k in range(26):
        s.cristal(.015 * k + s.r.uniform(0, .25), s.r.uniform(900, 5200), .22, .4)
    s.chiado(0, 1.3, 2500, 9500, .5, .02, .4, 11)
    s.estalo(0, [180, 340], .06, .8, 1)
    return s.sala(1.1, .3).pronto(.52)


def orbes():
    s = Som(1.6, 800)
    for k, f in enumerate((523, 784, 1175)):
        s.cristal(.09 * k, f, .6, .6)
    u = s.t / s.t[-1]
    s.soma(np.sin(2 * np.pi * np.cumsum(180 + 900 * u ** 2) / SR) * np.interp(u, [0, .5, .7, 1], [0, .5, .2, 0]), 0, .5)
    return s.coro().sala(1.2, .35).pronto(.5)


def escudo_luz():
    s = Som(1.6, 810)
    for k, f in enumerate((660, 990, 1485, 1980)):
        s.cristal(.04 * k, f, .55, .5)
    s.chiado(0, .7, 3000, 9000, .25, .1)
    return s.coro().sala(1.0, .3).pronto(.5)


def pancada():
    """O chao tremendo: golpe sismico e pisadas dos grandes."""
    s = Som(1.4, 820)
    n = s.n
    s.soma(np.sin(2 * np.pi * np.cumsum(95 * np.exp(-s.t * 9) + 34) / SR) * np.exp(-s.t * 5), 0, 1.5)
    s.soma(s.ruido(40, 900) * np.exp(-s.t * 11), 0, 1)
    for k in range(10):
        s.estalo(.08 + s.r.uniform(0, .5), [s.r.uniform(250, 900)], .015, .3, 1)
    return s.pronto(.62)


def alfa_ruge():
    s = Som(3.0, 830)
    s.ronco(0, 2.0, [42, 84, 78, 60, 34], 1.1, 50, 2400, 'oaou', .6, .5, .08)
    s.fala(.05, 1.7, 'oao', [70, 128, 110, 46], .7, aspero=1.0, sopro=.5, corpo=.6, sub=.6, ataque=.08, solta=.5)
    s.soma(s.ruido(25, 110) * np.interp(s.t, [0, .4, 1.6, 3], [0, 1, .5, 0]), 0, .9)
    return s.sala(1.6, .34, 2600).pronto(.64)


def alfa_cansa():
    """Tres folegos pesados e um gemido."""
    s = Som(2.8, 840)
    for k in range(3):
        s.soma(s.ruido(250, 1900) * np.exp(-((s.t - .35 - .6 * k) / .17) ** 2), 0, .7 - .12 * k)
        s.ronco(.2 + .6 * k, .4, [70 - 8 * k, 58 - 8 * k], .6, 60, 1200, 'o', .62, .5, .1)
    s.fala(1.9, .8, 'uo', [82, 50], .6, aspero=.6, sopro=.7, corpo=.6, sub=.5, ataque=.15, solta=.4)
    return s.sala(.8, .2, 2600).pronto(.55)


def boneco():
    """Latas, corrente e um sino rachado sacudidos de qualquer jeito."""
    s = Som(1.5, 860)
    for k, t in enumerate((.02, .16, .27, .45, .58, .74, .83)):
        s.estalo(t, [420 + 90 * (k * 7 % 5), 1130 + 130 * (k * 3 % 4), 2700], .07 + .02 * (k % 3), .5, .5)
    s.cristal(.05, 610, .5, .22)
    s.cristal(.6, 545, .6, .2)
    s.chiado(0, .9, 1800, 6000, .16, .02, .8, 14)
    return s.sala(.4, .15, 4000).pronto(.5)


def eco():
    """Uma batida na pedra e a resposta afinada voltando de longe."""
    s = Som(3.2, 870)
    s.estalo(0, [180, 420, 1500], .09, .8, .5)
    for k in range(5):
        s.cristal(.12 + .34 * k, 880 * (1 - .06 * k), .9, .4 * .68 ** k)
        s.cristal(.14 + .34 * k, 1322 * (1 - .06 * k), .7, .22 * .68 ** k)
    return s.sala(1.6, .45, 5000).pronto(.5)


def corda():
    """Corda desenrolando depressa e um estalo quando estica."""
    s = Som(1.1, 880)
    s.chiado(0, .55, 900, 5200, .6, .02, .7, 45)
    s.estalo(.02, [240, 700], .06, .5, .6)
    s.ranger(.45, .3, 260, 420, [500, 1200], .4)
    return s.pronto(.45)


def cresce():
    """Madeira verde se torcendo e folhas abrindo."""
    s = Som(2.0, 890)
    s.ranger(0, 1.2, 90, 210, [300, 780, 1500], .6)
    s.ranger(.3, 1.1, 130, 300, [420, 1000], .4)
    s.chiado(.1, 1.6, 2200, 8000, .3, .3, .8, 18)
    for k in range(9):
        s.estalo(.12 + .15 * k, [700 + 160 * (k % 4), 2100], .03, .3, .7)
    return s.sala(.5, .2, 5000).pronto(.45)


def ilha_passo():
    """Uma pata do tamanho de uma casa assentando na terra."""
    s = Som(1.8, 910)
    s.soma(np.sin(2 * np.pi * np.cumsum(62 * np.exp(-s.t * 6) + 26) / SR) * np.exp(-s.t * 3.2), 0, 1.6)
    s.soma(s.ruido(30, 500) * np.exp(-s.t * 6), .02, .9)
    s.chiado(.1, 1.0, 500, 3200, .18, .05, .5, 12)
    return s.sala(.9, .25, 1800).pronto(.6)


def ilha_voz():
    """Gemido longo e fundo, de bicho velho e calmo."""
    s = Som(5.5, 920)
    s.fala(.1, 3.6, 'uou', [38, 61, 57, 34], 1.0, aspero=.35, sopro=.35, corpo=.45, sub=.7, ataque=.5, solta=.9)
    s.fala(.3, 3.2, 'oo', [76, 122, 114, 68], .35, aspero=.2, sopro=.4, corpo=.5, sub=.3, ataque=.6, solta=.8)
    s.soma(s.ruido(20, 90) * np.interp(s.t, [0, 1, 3.4, 5.5], [0, .8, .4, 0]), 0, .8)
    return s.sala(2.4, .45, 1800).pronto(.6)


def ilha_sacode():
    """Casco rangendo, pedras rolando e um bufo."""
    s = Som(3.6, 930)
    s.ranger(0, 2.4, 14, 50, [110, 260, 540], .9)
    s.ronco(.3, 2.0, [44, 66, 58, 36], .9, 45, 1500, 'ouo', .5, .5, .2)
    for k in range(28):
        s.estalo(.3 + s.r.uniform(0, 2.4), [s.r.uniform(140, 500), s.r.uniform(600, 1500)], .03, .5, .8)
    s.soma(s.ruido(25, 160) * np.interp(s.t, [0, .8, 2.2, 3.6], [0, 1, .8, 0]), 0, 1)
    return s.sala(1.2, .3, 2600).pronto(.62)


def ilha_altar():
    """Dois sinos iguais, um depois do outro: a carta e a copia."""
    s = Som(3.4, 940)
    for t in (0, .7):
        for k, f in enumerate((392, 588, 784, 1176)):
            s.cristal(t + .03 * k, f, 1.1, .45 - .07 * k)
    s.chiado(.6, 1.6, 2500, 8000, .16, .4, .6, 9)
    return s.coro().sala(1.8, .4).pronto(.52)


def fruto_cresce():
    """Ossos e couro esticando depressa."""
    s = Som(2.0, 950)
    s.ranger(0, 1.3, 40, 160, [180, 430, 900], .8)
    s.ronco(.4, 1.1, [80, 60, 42], .7, 50, 1500, 'eao', .6, .5, .3)
    s.soma(np.sin(2 * np.pi * np.cumsum(60 + 90 * np.clip(s.t / 1.2, 0, 1) ** 2) / SR) * np.interp(s.t, [0, 1.1, 2], [0, .8, 0]), 0, .8)
    return s.sala(.7, .2, 3500).pronto(.55)


EVENTOS = {   # nome: (funcao, legenda pt, legenda en, alcance em blocos)
    'trompa_invasao': (trompa_invasao, 'Trompa de guerra toca', 'War horn sounds', 96), 'horda': (horda, 'Os mortos se levantam', 'The dead rise', 64),
    'rugido_campeao': (rugido_campeao, 'Campeão ruge', 'Champion roars', 40), 'boss_acorda': (boss_acorda, 'Um deus desperta', 'A god awakens', 96),
    'boss_furia': (boss_furia, 'Um deus se enfurece', 'A god rages', 64), 'corrente': (corrente, 'Corrente gira', 'Chain spins', 32),
    'grito_axe': (grito_axe, 'Axe provoca', 'Axe taunts', 64), 'flecha_lua': (flecha_lua, 'Flecha da lua voa', 'Moon arrow flies', 48),
    'raizes': (raizes, 'Raízes rasgam o chão', 'Roots tear the ground', 40), 'gelo': (gelo, 'Gelo estoura', 'Ice bursts', 40),
    'orbes': (orbes, 'Orbes se alinham', 'Orbs align', 48), 'escudo_de_luz': (escudo_luz, 'Escudo de luz se abre', 'Shield of light opens', 24),
    'boneco': (boneco, 'Boneco de sucata chocalha', 'Scrap dummy rattles', 24), 'eco': (eco, 'Pedra responde', 'Stone answers', 24),
    'corda': (corda, 'Corda voa', 'Rope flies', 24), 'cresce': (cresce, 'Trepadeira cresce', 'Vine grows', 24),
    'alfa_ruge': (alfa_ruge, 'Alfa ruge', 'Alpha roars', 64), 'alfa_cansa': (alfa_cansa, 'Alfa perde o fôlego', 'Alpha runs out of breath', 40),
    'ilha_passo': (ilha_passo, 'Casco-Ilha caminha', 'Shell Isle walks', 64), 'ilha_voz': (ilha_voz, 'Casco-Ilha geme', 'Shell Isle groans', 96),
    'ilha_sacode': (ilha_sacode, 'Casco-Ilha se sacode', 'Shell Isle shakes', 64), 'ilha_altar': (ilha_altar, 'Altar copia a carta', 'Altar copies the card', 32),
    'fruto_cresce': (fruto_cresce, 'Algo cresce demais', 'Something grows too much', 32),
    'devorador_come': (devorador_come, 'Devorador mastiga', 'Devourer chews', 24), 'devorador_cresce': (devorador_cresce, 'Devorador cresce', 'Devourer grows', 96), 'devorador_suga': (devorador_suga, 'Devorador suga o ar', 'Devourer inhales', 32), 'devorador_engasga': (devorador_engasga, 'Devorador engasga', 'Devourer chokes', 32),
    'trompa_auroque': (trompa_auroque, 'Trompa de Auroque toca', 'Aurochs horn sounds', 64), 'laco_fecha': (laco_fecha, 'Laço fecha', 'A snare snaps', 24), 'esfolar': (esfolar, 'Pele arrancada', 'A pelt is taken', 12),
    'moedas': (moedas, 'Moedas tilintam', 'Coins clink', 12), 'assobio_mata': (assobio_mata, 'Assobio no mato', 'A whistle in the woods', 40), 'assobio_montaria': (assobio_montaria, 'Assobio chama a montaria', 'A whistle calls a mount', 32), 'curupira_ri': (curupira_ri, 'Curupira ri', 'Curupira laughs', 32),
    'pancada': (pancada, 'O chão treme', 'The ground shakes', 40),
}
ACAO = {'ambiente': ('%s resmunga', '%s mutters', 3), 'dor': ('%s se fere', '%s hurts', 2), 'morte': ('%s morre', '%s dies', 1)}


def ogg(x, caminho):
    os.makedirs(os.path.dirname(caminho), exist_ok=True)
    pcm = (np.clip(x, -1, 1) * 32767).astype('<i2').tobytes()
    subprocess.run(['ffmpeg', '-v', 'error', '-y', '-f', 's16le', '-ar', str(SR), '-ac', '1', '-i', '-', '-map_metadata', '-1', '-fflags', '+bitexact',
                    '-flags:a', '+bitexact', '-c:a', 'libvorbis', '-q:a', '2', caminho], input=pcm, check=True)


def gerar(pasta=None, so=None):
    pasta = pasta or os.path.join(ASSETS, 'sounds')
    lista, legendas = {}, {'pt_br': {}, 'en_us': {}}

    def registrar(evento, arquivos, pt, en, alcance=None):
        chave = 'legenda.povosdomundo.' + evento
        lista[evento] = {'subtitle': chave, 'sounds': [{'name': f'povosdomundo:{a}', **({'attenuation_distance': alcance} if alcance else {})} for a in arquivos]}
        legendas['pt_br'][chave], legendas['en_us'][chave] = pt, en

    for nome, (fs, pt, en) in VOZES.items():
        for (acao, (l_pt, l_en, n)), f in zip(ACAO.items(), fs):
            arquivos = []
            for v in range(n):
                arq = f'voz/{nome}_{acao}_{v + 1}' if n > 1 else f'voz/{nome}_{acao}'
                if so is None or nome in so:
                    ogg(f(v), os.path.join(pasta, arq + '.ogg'))
                arquivos.append(arq)
            registrar(f'{nome}.{acao}', arquivos, l_pt % pt, l_en % en)
    for nome, (f, pt, en, alcance) in EVENTOS.items():
        if so is None or nome in so:
            ogg(f(), os.path.join(pasta, f'evento/{nome}.ogg'))
        registrar('evento.' + nome, [f'evento/{nome}'], pt, en, alcance)
    return lista, legendas


if __name__ == '__main__':
    lista, legendas = gerar()
    json.dump(lista, open(os.path.join(ASSETS, 'sounds.json'), 'w', encoding='utf-8'), indent=2)
    for lang, t in legendas.items():
        p = os.path.join(ASSETS, 'lang', lang + '.json')
        d = {k: v for k, v in json.load(open(p, encoding='utf-8')).items() if not k.startswith('legenda.')}
        d.update(t)
        json.dump(d, open(p, 'w', encoding='utf-8'), ensure_ascii=False, indent=2)
    print(len(lista), 'sons')
