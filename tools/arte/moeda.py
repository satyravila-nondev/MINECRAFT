"""
Vintem, a moeda dos povos: um disco de bronze velho batido a martelo, torto, com um pedaco cortado, azinhavre nas reentrancias e um furo quadrado no meio.
"""
import json
import math
import os

import numpy as np

from arte_base import RAMPS
from forja import ASSETS, gravar, salvar
import materiais as MT
from rustico import envelhecer

MOD = 'povosdomundo:'
N = 32


BRONZE = [(33, 20, 12), (70, 43, 22), (112, 72, 34), (152, 104, 50), (190, 141, 76), (226, 190, 124)]
MEIO = (14.6, 16.4)                                                # o furo saiu fora do centro


def _relevo(x, y):
    """Altura do cunho em cada ponto: o aro, a moldura do furo e oito marcas, uma por povo."""
    dx, dy = x - MEIO[0], y - MEIO[1]
    r, a, q = math.hypot(x - 15.3, y - 15.7), math.atan2(dy, dx), max(abs(dx), abs(dy))
    if 10.9 < r < 12.7 or 2.4 < q < 4.1:
        return 1.0
    if 5.6 < math.hypot(dx, dy) < 9.2 and abs((a / (math.pi / 4)) % 1 - .5) < .13:
        return .9
    return 0.0


def vintem():
    im = np.zeros((N, N, 4))
    rnd = np.random.default_rng(77)
    pontos = rnd.uniform(-1, .5, 15)
    pontos[-1] = pontos[0]
    borda = np.interp(np.linspace(0, 1, 361), np.linspace(0, 1, 15), pontos)
    verde = RAMPS['patina']
    for y in range(N):
        for x in range(N):
            dx, dy = x - 15.5, y - 15.7
            r, lim = math.hypot(dx * 1.02, dy * .97), 13.9 + 1.0 * borda[int(math.degrees(math.atan2(dy, dx)) + 180) % 360]
            if r > lim or x - y > 15 or max(abs(x - MEIO[0]), abs(y - MEIO[1])) < 2.4:
                continue                                           # fora, no pedaco cortado do canto ou no furo
            h = _relevo(x, y)
            v = 2.1 + 1.1 * h - dx * .04 - dy * .05 + 1.1 * (h - _relevo(x - 1, y - 1)) - .5 * (_relevo(x + 1, y + 1) < h)
            if r > lim - 1.2 or x - y > 14:
                v += .8 if dx + dy < -4 else -1.4 if dx + dy > 3 else -.4
            suja = math.sin(x * .5 + 2.2) * math.sin(y * .43 + 1.1)
            cor = verde[int(np.clip(round(v - 1), 0, 2))] if h == 0 and r < 11 and suja > .5 else BRONZE[int(np.clip(round(v), 0, 5))]
            im[y, x] = (*cor, 255)
    for x, y in ((25, 21), (24, 21), (23, 20), (22, 20), (21, 19), (20, 19)):       # rachadura que entra da borda
        im[y, x] = (*BRONZE[0], 255)
    return MT._contorno(envelhecer(im, 1777, escala=1, tom=1.0, rachas=.25, contraste=.35))


def gerar():
    salvar(vintem(), 'item', 'vintem.png')
    gravar(os.path.join(ASSETS, 'models/item/vintem.json'), {'parent': 'item/generated', 'textures': {'layer0': MOD + 'item/vintem'}})
    for lang, nome, frase in (('pt_br', 'Vintém', 'A moeda dos povos. Batida a martelo: nenhuma sai igual à outra.'), ('en_us', 'Pact Penny', 'The coin of the peoples. Struck by hammer: no two are alike.')):
        p = os.path.join(ASSETS, 'lang', lang + '.json')
        d = json.load(open(p, encoding='utf-8'))
        d.update({'item.povosdomundo.vintem': nome, 'tooltip.povosdomundo.vintem': frase})
        json.dump(d, open(p, 'w', encoding='utf-8'), ensure_ascii=False, indent=2)
