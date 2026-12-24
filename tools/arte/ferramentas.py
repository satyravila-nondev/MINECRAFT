"""
Uma ferramenta por povo: modelos, icones, trepadeira, cova, receitas, tesouro e textos.
Chamado por gerar_arte.py.
"""
import json
import math
import os
import random

import numpy as np

import armas as AR
import blocos_3d as BL
import materiais as MT
import mobs as MB
import rustico as RU
from arte_base import RAMPS, Model3D, raycast, view
from forja import ASSETS, DATA, gravar, salvar
from itens_3d import DIAG, tool_display
from rustico import envelhecer

C = MB.C
MOD = 'povosdomundo:'


# ------------------------------------------------------------------ ferramentas em 3D
def _cabo(m, madeira, tira, aro, topo=13.0):
    m.box('pomo', [6.9, -3.6, 6.9], [9.1, -1.9, 9.1], aro)
    m.box('cabo', [7.25, -1.9, 7.25], [8.75, topo, 8.75], madeira, hide=('up', 'down'))
    AR._enfaixado(m, -1.4, 3.8, tira, 5, 0.96)


def picareta_eco():
    """Bico de cobre azinhavrado com um cristal afinado que vibra na forquilha."""
    m = Model3D('picareta_eco', rotation=DIAG)
    _cabo(m, 'darkwood', 'brownleather', 'copper')
    m.box('gola', [6.4, 10.6, 6.6], [9.6, 14.2, 9.4], 'patina')
    m.box('braco_1', [2.6, 11.6, 7], [6.4, 13.8, 9], 'copper')
    m.box('braco_2', [9.6, 11.6, 7], [13.4, 13.8, 9], 'copper')
    m.box('bico_1', [0.2, 10.2, 7.2], [2.8, 12.6, 8.8], 'patina')
    m.box('bico_2', [13.2, 10.2, 7.2], [15.8, 12.6, 8.8], 'patina')
    m.box('ponta_1', [-1.4, 8.4, 7.5], [0.4, 10.6, 8.5], 'steel')
    m.box('ponta_2', [15.6, 8.4, 7.5], [17.4, 10.6, 8.5], 'steel')
    m.box('forquilha_1', [6.2, 14.2, 7.4], [7.1, 18.2, 8.6], 'copper')
    m.box('forquilha_2', [8.9, 14.2, 7.4], [9.8, 18.2, 8.6], 'copper')
    m.box('cristal', [7.2, 14.4, 7.2], [8.8, 18.8, 8.8], 'amethyst')
    m.box('cristal_ponta', [7.6, 18.8, 7.6], [8.4, 20.2, 8.4], 'amethyst')
    m.box('lasca', [9.8, 13.6, 7.6], [10.8, 15.4, 8.4], 'amethyst')
    m.box('fio', [9.1, 5.2, 7.7], [9.8, 9, 8.3], 'string')
    m.box('conta', [9, 4, 7.6], [10, 5.2, 8.4], 'amethyst')
    return m, tool_display(0.7)


def marreta_tunel():
    """Bloco de aco quase do tamanho de quem a carrega, com runas e uma face marcada de tanto bater."""
    m = Model3D('marreta_tunel', rotation=DIAG)
    _cabo(m, 'darkwood', 'leather', 'gold', 12)
    m.box('aro_cabo', [6.9, 6.2, 6.9], [9.1, 7.4, 9.1], 'dsteel')
    m.box('gola', [6.4, 9.8, 6.4], [9.6, 11.4, 9.6], 'gold')
    m.box('cabeca', [2.4, 11.4, 4.6], [13.6, 18.4, 11.4], 'dsteel')
    m.box('cinta_1', [4.4, 11.1, 4.3], [5.8, 18.7, 11.7], 'gold')
    m.box('cinta_2', [10.2, 11.1, 4.3], [11.6, 18.7, 11.7], 'gold')
    m.box('face_1', [0.6, 10.8, 4], [2.4, 19, 12], 'steel')
    m.box('face_2', [13.6, 10.8, 4], [15.4, 19, 12], 'steel')
    m.box('dente_1', [-0.4, 11.8, 5], [0.6, 14.4, 7.4], 'dsteel')
    m.box('dente_2', [-0.4, 15.4, 8.6], [0.6, 18, 11], 'dsteel')
    m.box('dente_3', [15.4, 12.2, 8.4], [16.4, 14.8, 10.8], 'dsteel')
    m.box('dente_4', [15.4, 15.2, 5], [16.4, 17.8, 7.4], 'dsteel')
    AR._dos_dois_lados(m, 'runa_1', 6.8, 12.6, 7.6, 17.2, 11.4, 'rune', 0.25)
    AR._dos_dois_lados(m, 'runa_2', 8.4, 12.6, 9.2, 14.8, 11.4, 'rune', 0.25)
    AR._dos_dois_lados(m, 'runa_3', 8.4, 16.2, 9.2, 17.2, 11.4, 'rune', 0.25)
    m.box('tampa', [7, 18.4, 7], [9, 19.8, 9], 'gold')
    m.box('trapo', [9.1, 3.4, 7.6], [10, 6.8, 8.2], 'redcloth')
    return m, tool_display(0.6)


def pa_coveiro():
    """Haste de femur, lamina roida e uma lanterna de alma pendurada."""
    m = Model3D('pa_coveiro', rotation=DIAG)
    m.box('punho_1', [5.4, -5, 7.2], [10.6, -3.6, 8.8], 'darkwood')
    m.box('punho_2', [5.4, -3.6, 7.3], [6.6, -2, 8.7], 'bone')
    m.box('punho_3', [9.4, -3.6, 7.3], [10.6, -2, 8.7], 'bone')
    m.box('junta', [6.4, -2.2, 7.1], [9.6, -0.8, 8.9], 'bone')
    m.box('haste', [7.3, -0.8, 7.3], [8.7, 9.6, 8.7], 'bone', hide=('up', 'down'))
    m.box('no', [6.9, 3.6, 6.9], [9.1, 4.8, 9.1], 'bone')
    AR._enfaixado(m, 0, 3.2, 'mortalha', 3, 0.92)
    m.box('gola', [6.7, 9, 6.9], [9.3, 11.2, 9.1], 'ferrugem')
    m.box('ombro', [4.2, 11.2, 7.3], [11.8, 12.6, 8.7], 'ferrugem')
    m.box('lamina_1', [4.6, 12.6, 7.5], [11.4, 17.6, 8.5], 'dsteel')
    m.box('lamina_2', [5.2, 17.6, 7.6], [11, 19.4, 8.4], 'dsteel')
    m.box('ponta', [6.4, 19.4, 7.65], [9.6, 20.8, 8.35], 'steel')
    m.box('fio_1', [4, 13, 7.7], [4.6, 17, 8.3], 'steel')
    m.box('fio_2', [11.4, 13.6, 7.7], [12, 16.2, 8.3], 'steel')
    AR._dos_dois_lados(m, 'cranio', 6.8, 13.4, 9.2, 15.8, 8.5, 'bone', 0.4)
    AR._dos_dois_lados(m, 'olho_1', 7.1, 14.4, 7.7, 15.1, 8.9, 'alma', 0.1)
    AR._dos_dois_lados(m, 'olho_2', 8.3, 14.4, 8.9, 15.1, 8.9, 'alma', 0.1)
    m.box('corrente', [9.1, 7, 7.75], [9.7, 9.4, 8.25], 'dsteel')
    m.box('lanterna', [8.8, 4.8, 7.2], [10.6, 7, 8.8], 'alma')
    return m, tool_display(0.64)


def _ponta_arpao(m, y):
    m.box('soquete', [7, y, 7], [9, y + 2, 9], 'bone')
    m.box('dente_1', [7.2, y + 2, 7.4], [8.8, y + 5, 8.6], 'bone')
    m.box('dente_2', [7.6, y + 5, 7.6], [8.4, y + 7.4, 8.4], 'bone')
    m.box('farpa_1', [5.4, y + 1, 7.6], [7.2, y + 2.4, 8.4], 'bone')
    m.box('farpa_2', [5, y - 0.6, 7.6], [6, y + 1.4, 8.4], 'bone')
    m.box('farpa_3', [8.8, y + 2.2, 7.6], [10.6, y + 3.6, 8.4], 'bone')
    m.box('farpa_4', [10, y + 0.6, 7.6], [11, y + 2.6, 8.4], 'bone')


def arpao_corda():
    """Haste de mangue, ponta de osso farpada e um rolo de corda na altura da mao."""
    m = Model3D('arpao_corda', rotation=DIAG)
    m.box('ponteira', [7.2, -8, 7.2], [8.8, -6.6, 8.8], 'bone')
    m.box('haste', [7.35, -6.6, 7.35], [8.65, 14.6, 8.65], 'swampwood', hide=('up', 'down'))
    for i, (g, y) in enumerate(((1.9, 3), (2.2, 4.1), (2.3, 5.2), (2.1, 6.3), (1.8, 7.4))):
        m.box(f'rolo_{i}', [8 - g, y, 8 - g], [8 + g, y + 1, 8 + g], 'straw' if i % 2 else 'leather')
    m.box('volta', [10, 4.4, 7.5], [11.2, 8.8, 8.5], 'straw')
    m.box('corda_sobe', [8.65, 8.4, 7.7], [9.25, 13.4, 8.3], 'straw')
    AR._enfaixado(m, 11.4, 14.4, 'scales', 3, 1.0)
    m.box('pena_1', [5.8, 9.4, 7.8], [7.3, 12.8, 8.2], 'lizardcrest')
    m.box('pena_2', [5, 8.2, 7.85], [6, 11, 8.15], 'feather')
    _ponta_arpao(m, 14.6)
    return m, tool_display(0.62)


def arpao_ponta():
    m = Model3D('arpao_ponta')
    _ponta_arpao(m, 8)
    m.box('no', [7.2, 6.6, 7.2], [8.8, 8, 8.8], 'straw')
    return m, {}


def _garra(m, y):
    m.box('miolo', [7, y, 7], [9, y + 3, 9], 'prisma')
    m.box('anel', [6.5, y + 0.8, 6.5], [9.5, y + 1.8, 9.5], 'gold')
    for nome, (dx, dz) in {'l': (1, 0), 'o': (-1, 0), 's': (0, 1), 'n': (0, -1)}.items():
        def cx(a, b, y0, y1, meia, mat, k):
            xs = sorted((8 + dx * a - (meia if dz else 0), 8 + dx * b + (meia if dz else 0)))
            zs = sorted((8 + dz * a - (meia if dx else 0), 8 + dz * b + (meia if dx else 0)))
            m.box(f'garra_{nome}_{k}', [xs[0], y0, zs[0]], [xs[1], y1, zs[1]], mat)
        cx(1, 4, y + 2.6, y + 3.8, .55, 'gold', 1)
        cx(3.2, 4.4, y - 0.4, y + 2.8, .5, 'silver', 2)
        cx(3.5, 4.2, y - 1.8, y - 0.4, .3, 'prisma', 3)


def arpeu_prisma():
    """Lancador de ouro com um carretel de luz e a garra de quatro dedos armada na ponta."""
    m = Model3D('arpeu_prisma', rotation=DIAG)
    m.box('pomo', [6.8, -3.4, 6.8], [9.2, -1.8, 9.2], 'gold')
    m.box('punho', [7.2, -1.8, 7.2], [8.8, 3.6, 8.8], 'bluecloth')
    AR._enfaixado(m, -1.4, 3.2, 'purplecloth', 4, 0.95)
    m.box('corpo', [6.2, 3.6, 6.4], [9.8, 10.4, 9.6], 'gold')
    m.box('trilho', [6.8, 10.4, 6.8], [9.2, 13, 9.2], 'silver')
    m.box('carretel_1', [9.8, 4.4, 6.6], [10.6, 9, 9.4], 'silver')
    m.box('carretel_2', [10.6, 5, 7], [12, 8.4, 9], 'prisma')
    m.box('carretel_3', [12, 4.4, 6.6], [12.8, 9, 9.4], 'silver')
    m.box('gatilho', [5, 3.2, 7.5], [6.2, 5.6, 8.5], 'silver')
    AR._dos_dois_lados(m, 'veio', 7.4, 4.6, 8.6, 9.4, 9.6, 'prisma', 0.25)
    m.box('asa_1', [4.6, 8.6, 7.5], [6.2, 11.4, 8.5], 'gold')
    _garra(m, 13)
    return m, tool_display(0.7)


def arpeu_ponta():
    m = Model3D('arpeu_ponta')
    _garra(m, 8)
    return m, {}


TRES_D = [picareta_eco, marreta_tunel, pa_coveiro, arpao_corda, arpao_ponta, arpeu_prisma, arpeu_ponta]


# ------------------------------------------------------------------ boneco
def boneco_sucata():
    """Espantalho de sucata: balde na cabeca, lata no peito, bracos de cano e sinos pendurados. Um pavio sai do balde."""
    rosto = (["..........", ".OO....OO.", ".OF....FO.", ".OO...OOO.", "..........", ".B.B..B.B.", ".BBBBBBBB.", "..B.BB.B..", ".........."], {'O': ('black', 0), 'F': ('flame', 3), 'B': ('black', 0)})
    alvo = (["............", "....RRRR....", "...R....R...", "..R..RR..R..", "..R..RR..R..", "...R....R...", "....RRRR....", "............", ".R........R.", "............"], {'R': ('redcloth', 2)})
    cubes = [
        C('body', 'lata', (-6, 0, -4), (12, 10, 8), 'chapa', face={'south': alvo}),
        C('body', 'cinta', (-6.5, 7, -4.5), (13, 2, 9), 'couro'),
        C('body', 'remendo', (2, 1, -4.5), (4, 4, 1), 'cobre'),
        C('body', 'mola', (-3, 10, -3), (6, 3, 6), 'ferro'),
        C('body', 'travessa', (-9, 1, -1), (18, 2, 2), 'pau'),
        C('head', 'balde', (-5, -9, -5), (10, 9, 10), 'ferro', face={'south': rosto}),
        C('head', 'aba', (-6, -1, -6), (12, 2, 12), 'chapa'),
        C('head', 'orelha_1', (-7, -8, -1), (2, 4, 3), 'cobre'), C('head', 'orelha_2', (5, -6, -1), (2, 4, 3), 'cobre'),
        C('head', 'pavio', (-0.5, -13, -0.5), (1, 4, 1), 'corda'), C('head', 'fogo_pavio', (-1, -15, -1), (2, 2, 2), 'fogo'),
        C('right_arm', 'cano', (-1.5, -1, -1.5), (3, 9, 3), 'ferro'), C('right_arm', 'panela', (-3.5, 8, -2.5), (7, 3, 5), 'chapa'),
        C('right_arm', 'sino', (-1, 11, -1), (2, 3, 2), 'cobre'),
        C('left_arm', 'cano', (-1.5, -1, -1.5), (3, 8, 3), 'pau'), C('left_arm', 'garfo_1', (-2.5, 7, -0.5), (1, 5, 1), 'ferro'),
        C('left_arm', 'garfo_2', (-0.5, 7, -0.5), (1, 6, 1), 'ferro'), C('left_arm', 'garfo_3', (1.5, 7, -0.5), (1, 5, 1), 'ferro'),
        C('right_leg', 'estaca', (-1.5, 0, -1.5), (3, 9, 3), 'pau'),
        C('left_leg', 'base', (-4, 8, -4), (8, 2, 8), 'couro'), C('left_leg', 'pedra', (1, 6, 0), (3, 3, 3), 'chapa'),
    ]
    piv = {'head': (0, 1, 0), 'body': (0, 1, 0), 'right_arm': (-7, 3, 0), 'left_arm': (7, 3, 0), 'right_leg': (0, 14, 0), 'left_leg': (0, 14, 0)}
    return MB.Mob('boneco_sucata', 'bonecoSucata', piv, cubes, [dict(chapa='goblinsteel', ferro='ferrugem', cobre='copper', couro='brownleather', pau='darkwood', corda='string', fogo='flame')], scale=(1, 1, 1), hitbox=(.7, 1.9))


# ------------------------------------------------------------------ icones 2D
def _bola(im, cx, cy, r, rampa):
    for y in range(32):
        for x in range(32):
            dx, dy = (x - cx) / r, (y - cy) / r
            d = math.hypot(dx, dy)
            if d <= 1:
                v = (len(rampa) - 1) * min(1, max(0, .62 - .38 * (dx + dy) - .25 * d))
                im[y, x] = (*rampa[int(round(v))][:3], 255)


def _fio(im, a, b, rampa, barriga=0.0):
    n = int(max(abs(a[0] - b[0]), abs(a[1] - b[1])) * 1.5) + 2
    for i in range(n):
        t = i / (n - 1)
        x, y = a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t + math.sin(t * math.pi) * barriga
        for ox in (0, 1):
            if 0 <= int(x) + ox < 32 and 0 <= int(y) < 32:
                im[int(y), int(x) + ox] = (*rampa[(3 if i % 3 else 1) - ox][:3], 255)


def boleadeira():
    im = np.zeros((32, 32, 4))
    for p, barriga in (((6, 24), 3), ((25, 25), 2), ((23, 6), -2)):
        _fio(im, (15, 15), p, RAMPS['leather'], barriga)
    _bola(im, 15.5, 15.5, 2.4, RAMPS['bone'])
    for (x, y), m in (((6, 24.5), 'steel'), ((25.5, 25), 'dsteel'), ((24, 6), 'steel')):
        _bola(im, x, y, 5, RAMPS[m])
        im[int(y) - 1:int(y) + 1, int(x) - 4:int(x) + 5, :3] = np.array(RAMPS['leather'][1][:3])
    return MT._contorno(envelhecer(im, 1301, escala=1, tom=1.0, rachas=1.0, contraste=0.6))


def semente():
    im = np.zeros((32, 32, 4))
    casca, folha = RAMPS['swampwood'], RAMPS['leaves']
    for y in range(32):
        for x in range(32):
            dx, dy = (x - 14) / 7.5, (y - 20) / 9.0
            if (dx * (1.15 if dy < 0 else 1)) ** 2 + dy ** 2 <= 1:
                v = 2.4 - dx * 1.5 - dy * 1.2 + math.sin((dx * 3 + dy) * 5) * .7
                im[y, x] = (*casca[int(np.clip(round(v), 0, len(casca) - 1))][:3], 255)
    _fio(im, (14, 11), (19, 3), RAMPS['emerald'], -1)
    for cx, cy, ang in ((21, 6, -.5), (15, 4, 2.4), (22, 12, .6)):
        for y in range(32):
            for x in range(32):
                u, w = (x - cx) * math.cos(ang) + (y - cy) * math.sin(ang), -(x - cx) * math.sin(ang) + (y - cy) * math.cos(ang)
                if (u / 5.2) ** 2 + (w / (2.6 * (1 - .12 * u))) ** 2 <= 1:
                    im[y, x] = (*folha[int(np.clip(round(2.5 - w * .6 - (abs(w) < .5) * 1.5), 0, len(folha) - 1))][:3], 255)
    for x, y in ((12, 17), (13, 18), (13, 19), (14, 20), (14, 21), (13, 22)):
        im[y, x] = (*RAMPS['emerald'][-1][:3], 255)
    return MT._contorno(envelhecer(im, 1302, escala=1, tom=1.0, rachas=0.7, contraste=0.6))


def mapa():
    rnd = random.Random(5)
    im, pele = np.zeros((32, 32, 4)), [np.array([int(c[i:i + 2], 16) for i in (0, 2, 4)]) for c in ('4A3420', '7A5A34', 'A8834E', 'C6A468', 'DBC188')]
    for x in range(3, 29):
        de, ate = 5 + rnd.choice((0, 0, 1, 2)) + (x < 6) * 1, 27 - rnd.choice((0, 0, 1, 2))
        for y in range(de, ate):
            v = 3.2 + math.sin(x * .7) * .5 - (y in (de, ate - 1)) * 1.6 - (x in (3, 28)) * 1.4 - ((x - 16) ** 2 + (y - 16) ** 2) / 220 + rnd.uniform(-.3, .3)
            im[y, x] = (*pele[int(np.clip(round(v), 0, 4))], 255)
    tinta = np.array((58, 34, 26, 255.0))
    for y, trechos in ((9, ((7, 15), (17, 21))), (12, ((7, 11), (13, 20))), (15, ((7, 17),))):      # tres versos
        for a, b in trechos:
            for x in range(a, b):
                im[y + (x % 4 == 0), x] = tinta
    for y, linha in enumerate(('.XXXXX.', 'XXXXXXX', 'X..X..X', 'X..X..X', 'XXX.XXX', '.XXXXX.', '.X.X.X.')):
        for x, ch in enumerate(linha):
            if ch == 'X':
                im[17 + y, 18 + x] = (120, 40, 32, 255)
    return MT._contorno(envelhecer(im, 1303, escala=1, tom=0.95, rachas=1.0, contraste=0.5))


def icone_boneco(m):
    t = np.clip(m.texs[0], 0, 255)
    im = raycast(m.elements(0, 't'), {'t': t}, view(12, -28), 32, span=43, center=(0, 18, 0))
    return MT._contorno(np.array(im, float))


# ------------------------------------------------------------------ trepadeira e cova
def _folhagem(nome, seco, seed):
    """32x32 com transparencia: caules que se cruzam, folhas e gavinhas."""
    rnd, im = random.Random(seed), np.zeros((32, 32, 4))
    caule = RAMPS['brownleather' if seco else 'swampwood']
    folha = [np.array([int(c[i:i + 2], 16) for i in (0, 2, 4)]) for c in (('2E2214', '4A3820', '6B5230', '8A6C40') if seco else ('16280F', '274218', '3C6124', '5A8434'))]
    for k in range(4):
        f, x0 = rnd.uniform(0, 6.28), 4 + k * 8
        for y in range(32):
            x = int(round(x0 + math.sin(y / 32 * 2 * math.pi + f) * 3.4))
            for o, v in ((0, 3), (1, 2), (2, 0)):
                im[y, (x + o) % 32] = (*caule[v][:3], 255)
    for _ in range(26 if not seco else 15):
        cx, cy, a, t = rnd.randrange(32), rnd.randrange(32), rnd.uniform(0, 6.28), rnd.uniform(2.2, 3.8)
        for dy in range(-5, 6):
            for dx in range(-5, 6):
                u, w = dx * math.cos(a) + dy * math.sin(a), -dx * math.sin(a) + dy * math.cos(a)
                if (u / t) ** 2 + (w / (t * .52)) ** 2 <= 1:
                    v = 0 if abs(w) < .45 else int(np.clip(round(1.8 - (dx + dy) * .3), 0, 3))
                    im[(cy + dy) % 32, (cx + dx) % 32] = (*folha[v], 255)
    salvar(im, 'block', nome + '.png')


def trepadeira():
    for seco in (False, True):
        s = '_seca' if seco else ''
        _folhagem('trepadeira' + s, seco, 31 + seco)
        uv = BL.folha(f'trepadeira{s}_caule', dict(a='brownleather' if seco else 'swampwood', b='darkwood', c='straw' if seco else 'leaves'))
        comum = {'particle': BL.P + 'trepadeira' + s, 'd': BL.P + f'trepadeira{s}_caule', 'folha': BL.P + 'trepadeira' + s}
        plano = lambda *f: {k: {'uv': [0, 0, 16, 16], 'texture': '#folha'} for k in f}
        # parede: agarrada ao norte
        b = BL.Bloco('trepadeira_parede' + s, uv, comum)
        for i, x in enumerate((2.5, 7.5, 12)):
            b.caixa([x, -1, .2], [x + 1.6, 17, 1.8], 'ab'[i % 2])
        for x, y, z in ((1, 3, 1.6), (6, 10, 1.6), (11, 5, 1.6), (9, 13.5, 1.4), (4, 14, 1.5)):
            b.caixa([x, y, z], [x + 3, y + .5, z + 2], 'c', ('x', 22.5))
        for z in (1.0, 2.2):
            b.elementos.append({'from': [0, 0, z], 'to': [16, 16, z], 'faces': plano('north', 'south'), 'shade': False})
        _cutout(b)
        # ponte: cresce para o norte, tres caules trancados e travessas
        b = BL.Bloco('trepadeira_ponte' + s, uv, comum)
        for i, x in enumerate((1, 6.6, 12.2)):
            b.caixa([x, 12.4 + (i % 2) * .4, 0], [x + 2.8, 15.2 + (i % 2) * .4, 16], 'ab'[i % 2])
        for i, z in enumerate((1.5, 6.5, 11.5)):
            b.caixa([-.4, 13.4, z], [16.4, 15, z + 2], 'ba'[i % 2], ('y', 22.5 if i % 2 else -22.5))
        b.elementos.append({'from': [0, 15.98, 0], 'to': [16, 15.98, 16], 'faces': plano('up', 'down')})
        b.elementos.append({'from': [.6, 9, 0], 'to': [.6, 16, 16], 'faces': {k: {'uv': [0, 0, 16, 7], 'texture': '#folha'} for k in ('east', 'west')}})
        b.elementos.append({'from': [15.4, 9, 0], 'to': [15.4, 16, 16], 'faces': {k: {'uv': [0, 5, 16, 12], 'texture': '#folha'} for k in ('east', 'west')}})
        _cutout(b)
    v = {}
    for lado, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270)):
        for ponte in ('false', 'true'):
            for fase in range(3):
                nome = f"trepadeira_{'ponte' if ponte == 'true' else 'parede'}{'_seca' if fase == 2 else ''}"
                v[f'facing={lado},fase={fase},ponte={ponte}'] = {'model': BL.P + nome, **({'y': y} if y else {})}
    gravar(os.path.join(ASSETS, 'blockstates/trepadeira.json'), {'variants': v})


def _cutout(b):
    b.gravar()
    p = os.path.join(ASSETS, f'models/block/{b.nome}.json')
    d = json.load(open(p))
    gravar(p, {'parent': d['parent'], 'render_type': 'minecraft:cutout', 'ambientocclusion': False, **{k: d[k] for k in ('textures', 'elements')}})


def cova():
    uv = BL.folha('cova_detalhe', dict(terra='brownleather', terra2='darkwood', pedra='dsteel', osso='bone', pau='wood', corda='leather'))
    b = BL.Bloco('cova', uv, {'particle': BL.P + 'cova_detalhe'})
    b.caixa([1, 0, -2], [15, 1.6, 18], 'terra2')
    b.caixa([2.4, 1.2, 0], [13.6, 3.2, 16], 'terra', ('y', 0))
    b.caixa([4, 2.6, 2], [12, 4.4, 13], 'terra')
    b.caixa([5.4, 4, 4], [10.4, 5.2, 10], 'terra2', ('y', 22.5))
    b.caixa([7.3, 2, -.8], [8.7, 15, .6], 'pau', ('z', 22.5))
    b.caixa([3.6, 9.4, -1], [11.6, 10.8, .4], 'pau', ('z', 22.5))
    b.caixa([6, 9, -1.2], [8, 11.2, .7], 'corda', ('z', 22.5))
    for x, z, t in ((0, 3, 2), (14, 8, 2.4), (1, 13, 1.8), (12.5, 16, 2), (13.6, 1, 1.6)):
        b.caixa([x, 0, z], [x + t, t, z + t], 'pedra', ('y', 22.5))
    b.caixa([9.6, 3.6, 11], [13.4, 4.8, 12], 'osso', ('y', -22.5))
    b.caixa([9, 3.4, 10.4], [10, 5.2, 12.4], 'osso', ('y', -22.5))
    b.gravar()
    gravar(os.path.join(ASSETS, 'blockstates/cova.json'), {'variants': {'': {'model': BL.P + 'cova'}}})


# ------------------------------------------------------------------ receitas e tesouro
v = lambda i: 'minecraft:' + i
RECEITAS = {   # ferramenta: (povo, desenho, letras, quantas). M e o material do povo
    'boneco_sucata': ('goblin', [' C ', 'MPM', ' E '], {'C': v('carved_pumpkin'), 'P': v('gunpowder'), 'E': v('stick')}, 2),
    'picareta_eco': ('kobold', ['MAM', ' E ', ' E '], {'A': v('amethyst_block'), 'E': v('stick')}, 1),
    'arpao_corda': ('lizardfolk', [' MF', ' LM', 'E  '], {'F': v('iron_ingot'), 'L': v('lead'), 'E': v('stick')}, 1),
    'marreta_tunel': ('anao', ['MBM', 'MBM', ' E '], {'B': v('iron_block'), 'E': v('stick')}, 1),
    'semente_trepadeira': ('elfo', [' V ', 'SMS', ' F '], {'V': v('vine'), 'S': v('wheat_seeds'), 'F': v('bone_meal')}, 4),
    'boleadeira': ('orc', ['C C', 'LML', ' C '], {'C': v('cobblestone'), 'L': v('string')}, 2),
    'pa_coveiro': ('morto', [' M ', 'SMS', ' E '], {'S': v('soul_sand'), 'E': v('stick')}, 1),
    'arpeu_prisma': ('exilado', ['MGM', ' T ', ' L '], {'G': v('gold_ingot'), 'T': v('tripwire_hook'), 'L': v('lead')}, 1),
}


def receitas():
    for nome, jeito in (('picareta_eco', 'pickaxe'), ('marreta_tunel', 'hammer'), ('pa_coveiro', 'hammer')):
        gravar(os.path.join(DATA, f'weapon_attributes/{nome}.json'), {'parent': 'bettercombat:' + jeito})
    for nome, (povo, desenho, letras, n) in RECEITAS.items():
        gravar(os.path.join(DATA, f'recipes/{nome}.json'), {
            'type': MOD + 'ensinada', 'povo': povo, 'category': 'equipment', 'pattern': desenho,
            'key': {'M': {'item': MOD + MT.MATERIAL[povo]}, **{k: {'item': i} for k, i in letras.items()}},
            'result': {'item': MOD + nome, **({'count': n} if n > 1 else {})}})
    um = lambda i, a, b, peso=1: {'type': 'minecraft:item', 'name': i, 'weight': peso, 'functions': [{'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': a, 'max': b}}]}
    gravar(os.path.join(DATA, 'loot_tables/chests/cova.json'), {'type': 'minecraft:chest', 'pools': [
        {'rolls': 1, 'entries': [um(v('diamond'), 2, 4, 5), um(MOD + 'vintem', 10, 20, 5), um(v('netherite_scrap'), 1, 1, 1), um(v('golden_apple'), 1, 2, 3)]},
        {'rolls': 2, 'entries': [um(MOD + MT.MATERIAL[p], 3, 6) for p in MT.POVOS]},
        {'rolls': {'type': 'minecraft:uniform', 'min': 2, 'max': 4}, 'entries': [um(v('gold_ingot'), 3, 8, 4), um(v('iron_ingot'), 4, 10, 4), um(v('lapis_lazuli'), 5, 12, 3), um(v('experience_bottle'), 3, 8, 3), um(v('ender_pearl'), 1, 3, 2), um(v('name_tag'), 1, 1, 2), um(v('bone'), 3, 7, 3)]},
        {'rolls': 1, 'conditions': [{'condition': 'minecraft:random_chance', 'chance': 0.5}], 'entries': [{'type': 'minecraft:item', 'name': v('book'), 'functions': [
            {'function': 'minecraft:enchant_with_levels', 'levels': {'type': 'minecraft:uniform', 'min': 20, 'max': 30}, 'treasure': True}]}]}]})


# ------------------------------------------------------------------ textos
F, I, D = 'ferramentas.povosdomundo.', 'item.povosdomundo.', 'tooltip.povosdomundo.'
TEXTOS = {
    'pt_br': {
        I + 'boneco_sucata': 'Boneco de Sucata', D + 'boneco_sucata': 'Chocalha e atrai os monstros por 45 segundos. Se quebrarem, explode. Agachado, pega de volta.',
        'eco.povosdomundo.detrito': 'O eco achou detrito ancestral: %s, o mais perto a %s blocos',
        I + 'picareta_eco': 'Picareta do Eco', D + 'picareta_eco': 'Botão direito: os minérios em volta brilham através da pedra. No Nether, avisa quando há detrito ancestral.',
        I + 'arpao_corda': 'Arpão de Corda', D + 'arpao_corda': 'Fisga e puxa itens, bichos e amigos. Preso em algo grande, puxa você. No barco, puxa o barco até a margem.',
        I + 'marreta_tunel': 'Marreta de Túnel', D + 'marreta_tunel': 'Quebra 3x3. Agachado, um bloco só.',
        I + 'semente_trepadeira': 'Semente Trepadeira', D + 'semente_trepadeira': 'Na parede vira escada. No chão, na beira de um buraco, vira ponte. Seca em 1 minuto.',
        I + 'boleadeira': 'Boleadeira', D + 'boleadeira': 'Arremesse em quem foge: prende as pernas por alguns segundos. Dá para pegar de volta.',
        I + 'pa_coveiro': 'Pá do Coveiro', D + 'pa_coveiro': 'Botão direito para o ar: mostra onde você morreu. Só ela abre as covas dos Mapas-Charada.',
        I + 'arpeu_prisma': 'Arpéu de Prisma', D + 'arpeu_prisma': 'Segure o botão direito: crava, puxa e deixa você pendurado. Solte para cair.',
        I + 'mapa_charada': 'Mapa-Charada', D + 'mapa_charada': 'Alguém enterrou alguma coisa e ficou com preguiça de desenhar.',
        'block.povosdomundo.trepadeira': 'Trepadeira', 'block.povosdomundo.cova': 'Cova Mexida',
        'entity.povosdomundo.boneco_sucata': 'Boneco de Sucata', 'entity.povosdomundo.boleadeira': 'Boleadeira', 'entity.povosdomundo.corda': 'Corda',
        F + 'ensinou': '%s: você é de casa. Já pode fazer %s na bancada.', F + 'coveiro_ensinou': 'O coveiro gostou de você e mostrou como se faz: %2$s.',
        F + 'semente.sem_buraco': 'Olhe para a beira de um buraco.', F + 'semente.sem_parede': 'Não há onde se agarrar aqui.',
        F + 'pa.nunca': 'A pá não aponta para lugar nenhum. Você ainda não morreu.', F + 'pa.outro_mundo': 'A pá treme e aponta para baixo. Você morreu em outra dimensão.',
        F + 'pa.aponta': 'Você morreu a %s blocos, para %s, na altura %s.',
        F + 'cova.precisa': 'A terra se fecha de novo. Só a Pá do Coveiro abre isto.', F + 'cova.acordou': 'O dono ainda estava em casa!',
        F + 'mapa.so_na_superficie': 'As letras só aparecem na superfície.', F + 'mapa.abra': 'Use para ler.', F + 'mapa.aqui': 'É aqui. Procure a terra mexida.',
        **{F + 'direcao.' + k: t for k, t in dict(n='o norte', ne='o nordeste', l='o leste', se='o sudeste', s='o sul', so='o sudoeste', o='o oeste', no='o noroeste').items()},
        F + 'charada.neve': 'Onde o chão é branco e o bafo vira nuvem,', F + 'charada.barro': 'Onde a terra é vermelha e listrada como bolo,', F + 'charada.deserto': 'Onde nada faz sombra, só o que espeta,',
        F + 'charada.selva': 'Onde as árvores são altas demais e os papagaios fofocam,', F + 'charada.pantano': 'Onde a água é verde e o chão afunda,', F + 'charada.savana': 'Onde as árvores nasceram tortas e o capim é seco,',
        F + 'charada.pinheiros': 'Onde os pinheiros espetam o céu e os lobos cantam,', F + 'charada.floresta': 'Onde as folhas tapam o sol e tudo faz cléc,', F + 'charada.praia': 'Onde a terra acaba e a areia molha o pé,',
        F + 'charada.montanha': 'Onde só cabra gosta de morar,', F + 'charada.campo': 'Onde dá para ver longe e as flores não têm onde se esconder,',
        F + 'rumo.n': 'siga a estrela que nunca sai do lugar.', F + 'rumo.s': 'dê as costas para a estrela que nunca sai do lugar.', F + 'rumo.l': 'vá para onde o sol acorda.', F + 'rumo.o': 'vá para onde o sol se deita.',
        F + 'rumo.ne': 'ande entre a estrela parada e o sol que acorda.', F + 'rumo.no': 'ande entre a estrela parada e o sol que se deita.', F + 'rumo.se': 'de costas para a estrela parada, incline para onde o sol acorda.', F + 'rumo.so': 'de costas para a estrela parada, incline para onde o sol se deita.',
        F + 'passos': 'Conte uns %s passos desde onde você abriu este mapa.',
    },
    'en_us': {
        I + 'boneco_sucata': 'Scrap Dummy', D + 'boneco_sucata': 'Rattles and lures monsters for 45 seconds. Explodes if they break it. Sneak to pick it up.',
        'eco.povosdomundo.detrito': 'The echo found ancient debris: %s, the closest %s blocks away',
        I + 'picareta_eco': 'Echo Pickaxe', D + 'picareta_eco': 'Right-click: nearby ores glow through the stone. In the Nether, it warns you of ancient debris.',
        I + 'arpao_corda': 'Rope Harpoon', D + 'arpao_corda': 'Hooks and pulls items, creatures and friends. Stuck in something big, it pulls you. In a boat, it pulls the boat ashore.',
        I + 'marreta_tunel': 'Tunnel Sledge', D + 'marreta_tunel': 'Breaks 3x3. Sneaking, a single block.',
        I + 'semente_trepadeira': 'Climbing Seed', D + 'semente_trepadeira': 'On a wall it becomes a ladder. On the ground, at the edge of a gap, a bridge. Withers in 1 minute.',
        I + 'boleadeira': 'Bolas', D + 'boleadeira': 'Throw at whoever runs: binds the legs for a few seconds. Can be picked up again.',
        I + 'pa_coveiro': "Gravedigger's Shovel", D + 'pa_coveiro': 'Right-click the air: shows where you died. Only it opens the graves of Riddle Maps.',
        I + 'arpeu_prisma': 'Prism Grapple', D + 'arpeu_prisma': 'Hold right-click: it bites, pulls and keeps you hanging. Release to drop.',
        I + 'mapa_charada': 'Riddle Map', D + 'mapa_charada': 'Someone buried something and was too lazy to draw.',
        'block.povosdomundo.trepadeira': 'Climbing Vine', 'block.povosdomundo.cova': 'Disturbed Grave',
        'entity.povosdomundo.boneco_sucata': 'Scrap Dummy', 'entity.povosdomundo.boleadeira': 'Bolas', 'entity.povosdomundo.corda': 'Rope',
        F + 'ensinou': '%s: you are one of us now. You can craft the %s.', F + 'coveiro_ensinou': 'The gravedigger likes you and showed you how it is made: %2$s.',
        F + 'semente.sem_buraco': 'Face the edge of a gap.', F + 'semente.sem_parede': 'There is nothing to cling to here.',
        F + 'pa.nunca': 'The shovel points nowhere. You have not died yet.', F + 'pa.outro_mundo': 'The shovel trembles and points down. You died in another dimension.',
        F + 'pa.aponta': 'You died %s blocks away, to the %s, at height %s.',
        F + 'cova.precisa': "The soil closes again. Only the Gravedigger's Shovel opens this.", F + 'cova.acordou': 'The owner was still home!',
        F + 'mapa.so_na_superficie': 'The letters only show in the Overworld.', F + 'mapa.abra': 'Use to read.', F + 'mapa.aqui': 'It is here. Look for disturbed soil.',
        **{F + 'direcao.' + k: t for k, t in dict(n='north', ne='northeast', l='east', se='southeast', s='south', so='southwest', o='west', no='northwest').items()},
        F + 'charada.neve': 'Where the ground is white and breath becomes cloud,', F + 'charada.barro': 'Where the earth is red and striped like cake,', F + 'charada.deserto': 'Where nothing gives shade but what stings,',
        F + 'charada.selva': 'Where the trees are too tall and the parrots gossip,', F + 'charada.pantano': 'Where the water is green and the ground sinks,', F + 'charada.savana': 'Where the trees grew crooked and the grass is dry,',
        F + 'charada.pinheiros': 'Where the pines prick the sky and wolves sing,', F + 'charada.floresta': 'Where leaves cover the sun and everything goes crack,', F + 'charada.praia': 'Where the land ends and the sand wets your feet,',
        F + 'charada.montanha': 'Where only goats like to live,', F + 'charada.campo': 'Where you can see far and flowers have nowhere to hide,',
        F + 'rumo.n': 'follow the star that never moves.', F + 'rumo.s': 'turn your back on the star that never moves.', F + 'rumo.l': 'go where the sun wakes.', F + 'rumo.o': 'go where the sun lies down.',
        F + 'rumo.ne': 'walk between the still star and the waking sun.', F + 'rumo.no': 'walk between the still star and the sun lying down.', F + 'rumo.se': 'back to the still star, lean to where the sun wakes.', F + 'rumo.so': 'back to the still star, lean to where the sun lies down.',
        F + 'passos': 'Count some %s steps from where you opened this map.',
    },
}


def gerar(boneco):
    modelos, texturas = os.path.join(ASSETS, 'models/item'), os.path.join(ASSETS, 'textures/item')
    for fn in TRES_D:
        m, display = fn()
        m.pintor = RU.pintar_gasto
        m.write(modelos, texturas, display)
    for nome, im in (('boneco_sucata', icone_boneco(boneco)), ('boleadeira', boleadeira()), ('semente_trepadeira', semente()), ('mapa_charada', mapa())):
        salvar(im, 'item', nome + '.png')
        gravar(os.path.join(ASSETS, f'models/item/{nome}.json'), {'parent': 'item/generated', 'textures': {'layer0': f'{MOD}item/{nome}'}})
    trepadeira()
    cova()
    receitas()
    for lang, t in TEXTOS.items():
        p = os.path.join(ASSETS, 'lang', lang + '.json')
        d = json.load(open(p, encoding='utf-8'))
        d.update(t)
        json.dump(d, open(p, 'w', encoding='utf-8'), ensure_ascii=False, indent=2)
