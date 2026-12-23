"""
Bichos de caca e de amizade: Auroque das Brumas, Lebre Galhada, Capivara do Brejo, a faca, as peles, o laco e os textos.
Chamado por gerar_arte.py.
"""
import json
import math
import os
import random

import numpy as np

import blocos_3d as BL
import criaturas as CK
import materiais as MT
import mobs as MB
from arte_base import RAMPS
from criaturas import Part
from forja import ASSETS, DATA, gravar, salvar
from rustico import envelhecer

C = MB.C
MOD = 'povosdomundo:'
PI = math.pi


def _pernas(x, y, frente, tras):
    return [Part('perna_fe', (-x, y, frente), kind='leg', phase=0.0), Part('perna_fd', (x, y, frente), kind='leg', phase=PI), Part('perna_te', (-x, y, tras), kind='leg', phase=PI), Part('perna_td', (x, y, tras), kind='leg', phase=0.0)]


# ------------------------------------------------------------------ bichos
def auroque():
    """Boi do tempo das cavernas: corcova alta, pelo ate o joelho com pingentes de gelo, franja sobre os olhos e chifres largos trincados."""
    rnd = random.Random(12)
    olho = (["...", ".E.", "..."], {'E': ('flame', 2)})
    venta = (["........", ".NN..NN.", ".N....N.", "........"], {'N': ('breu', 0)})
    parts = [Part('body', (0, 6, 0)), Part('head', (0, 6, -12), kind='head'), Part('cauda', (0, 1, 12), rot=(.3, 0, 0), kind='tail')] + _pernas(5, 13, -8, 9)
    cubes = [
        C('body', 'tronco', (-8, -7, -12), (16, 14, 14), 'pelo'), C('body', 'garupa', (-7, -5, 2), (14, 12, 11), 'pelo'),
        C('body', 'corcova', (-6.5, -12, -11), (13, 6, 12), 'juba'), C('body', 'corcova_2', (-4.5, -14, -9), (9, 3, 7), 'juba'),
        C('body', 'manto', (-8.6, -8, -11), (17, 9, 10), 'juba'), C('body', 'dorso', (-3, -6.4, 0), (6, 2, 12), 'juba'),
        C('head', 'pescoco', (-5.5, -6, -3), (11, 12, 7), 'juba'),
        C('head', 'cranio', (-5, -5, -11), (10, 9, 9), 'pelo', face={'west': olho, 'east': olho}),
        C('head', 'focinho', (-4, -1, -16), (8, 6, 6), 'focinho', face={'south': venta}),
        C('head', 'topete', (-5.5, -7.6, -11), (11, 4, 8), 'juba'), C('head', 'franja', (-4.5, -5, -12), (9, 5, 2), 'juba', pose=(0, 0, 0, -.12, 0, 0)),
        C('head', 'barba', (-3, 4, -13), (6, 7, 6), 'juba'), C('head', 'barba_2', (-2, 10, -11), (4, 4, 3), 'juba'),
        C('head', 'base_chifre', (-7, -7, -8), (14, 3, 4), 'casco'),
        C('head', 'orelha_e', (-9, -3, -5), (5, 3, 2), 'pelo', pose=(0, 0, 0, 0, 0, -.2)), C('head', 'orelha_d', (4, -3, -5), (5, 3, 2), 'pelo', pose=(0, 0, 0, 0, 0, .2)),
        C('cauda', 'rabo', (-1, 0, 0), (2, 9, 2), 'pelo'), C('cauda', 'vassoura', (-1.5, 8, -.5), (3, 6, 3), 'juba'),
    ]
    for s in (-1, 1):
        n = 'ed'[s > 0]
        cubes += [C('head', f'chifre_1_{n}', (-5 if s < 0 else -1, -2, -2), (6, 4, 4), 'chifre', pose=(s * 7, -5.5, -6, 0, 0, s * .12)),
                  C('head', f'chifre_2_{n}', (-6 if s < 0 else 0, -1.5, -1.5), (6, 3, 3), 'chifre', pose=(s * 11.6, -5.4, -6, 0, 0, -s * .55)),
                  C('head', f'chifre_3_{n}', (-1.5, -7, -1.5), (3, 7, 3), 'chifre', pose=(s * 16.4, -8, -6, .35, 0, 0)),
                  C('head', f'chifre_4_{n}', (-1, -5, -1), (2, 6, 2), 'chifre', pose=(s * 16.4, -14, -8.4, .1, 0, 0))]
    cubes = [c for c in cubes if c.name != 'chifre_4_e'] + [C('head', 'chifre_4_e', (-1, -2, -1), (2, 3, 2), 'casco', pose=(-16.4, -14, -8.4, .1, 0, 0))]      # um deles quebrou numa briga
    for i in range(8):                                                    # pelo comprido dos lados, com gelo na ponta
        z = -11 + i * 3
        a = rnd.randint(6, 10) - (i > 4) * 2
        for s in (-1, 1):
            cubes.append(C('body', f'pelo_{i}_{"ed"[s > 0]}', (s * 8.4 - 1, 2, z), (2, a, 3), 'juba' if (i + (s > 0)) % 3 else 'pelo'))
            if (i * 3 + s) % 4 == 0:
                cubes.append(C('body', f'gelo_{i}_{"ed"[s > 0]}', (s * 8.4 - .5, 2 + a - 1, z + 1), (1, 3, 1), 'gelo'))
    for leg in ('perna_fe', 'perna_fd', 'perna_te', 'perna_td'):
        cubes += [C(leg, 'coxa', (-3, -4, -3), (6, 8, 6), 'juba' if leg[6] == 'f' else 'pelo'), C(leg, 'canela', (-2, 4, -2), (4, 5, 4), 'pelo'), C(leg, 'casco', (-2.5, 9, -3), (5, 2, 5), 'casco')]
    pal = [dict(pelo='ursopelo', juba='lobobarro', focinho='couropedra', chifre='bone', casco='breu', gelo='geada'), dict(pelo='breu', juba='lobocinza', focinho='couraca', chifre='bone', casco='breu', gelo='geada')]
    return CK.Bicho('auroque', 'auroque', parts, cubes, pal, scale=(1.2, 1.2, 1.2), hitbox=(1.7, 1.9), folha=256)


def lebre_galhada():
    """Lebre magra de olho aceso, com galhada de cervo grande demais para a cabeca."""
    olho = (["....", ".EE.", ".EE.", "...."], {'E': ('amberglass', 4)})
    parts = [Part('body', (0, 16, 2), rot=(0, 0, 0)), Part('head', (0, 13, -4), kind='head'), Part('cauda', (0, 15, 8), rot=(.4, 0, 0), kind='tail'),
             Part('perna_fe', (-2, 17, -3), kind='leg', phase=0.0), Part('perna_fd', (2, 17, -3), kind='leg', phase=.4), Part('perna_te', (-2.6, 16, 5), kind='leg', phase=PI), Part('perna_td', (2.6, 16, 5), kind='leg', phase=PI + .4)]
    cubes = [C('body', 'tronco', (-3, -3, -6), (6, 6, 7), 'pelo'), C('body', 'garupa', (-3.5, -4, 0), (7, 7, 7), 'pelo'), C('body', 'costelas', (-3.3, -1, -5), (7, 2, 5), 'claro'), C('body', 'peito', (-2.5, 0, -7), (5, 4, 3), 'claro'),
             C('body', 'crina', (-1, -4.6, -5), (2, 2, 9), 'sombra'),
             C('head', 'cranio', (-2.5, -4, -5), (5, 5, 6), 'pelo', face={'west': olho, 'east': olho}), C('head', 'focinho', (-1.5, -2, -7), (3, 3, 3), 'claro', face={'south': (["N.N", "...", ".N."], {'N': ('breu', 0)})}),
             C('head', 'dente', (-1, .6, -7.3), (2, 2, 1), 'osso'), C('head', 'bigode', (-3, -.6, -6.6), (6, 1, 1), 'claro'),
             C('head', 'orelha_e', (-1, -9, -.5), (2, 9, 1), 'pelo', pose=(-1.6, -3, .5, -.5, 0, 0)), C('head', 'orelha_d', (-1, -6, -.5), (2, 6, 1), 'pelo', pose=(1.6, -3, .5, -.75, 0, 0)),
             C('cauda', 'rabo', (-1.5, -2, 0), (3, 3, 3), 'claro')]
    for s in (-1, 1):
        n = 'ed'[s > 0]
        cubes += [C('head', f'galho_1_{n}', (-.5, -6, -.5), (1, 6, 1), 'galho', pose=(s * 1.4, -3.6, -2, 0, 0, s * .5)), C('head', f'galho_2_{n}', (-.5, -6, -.5), (1, 6, 1), 'galho', pose=(s * 4.2, -8.6, -2, 0, 0, -s * .1)),
                  C('head', f'ramo_1_{n}', (-.5, -4, -.5), (1, 4, 1), 'galho', pose=(s * 2.8, -6.2, -2, 1.0, 0, 0)), C('head', f'ramo_2_{n}', (-.5, -4, -.5), (1, 4, 1), 'galho', pose=(s * 4.2, -9.4, -2, .9, 0, 0)),
                  C('head', f'ramo_3_{n}', (-.5, -4, -.5), (1, 4, 1), 'galho', pose=(s * 4.3, -11, -2, 0, 0, s * .8))]
    cubes = [c for c in cubes if c.name != 'ramo_3_e'] + [C('head', 'musgo', (-5.5, -10, -2.8), (2, 2, 2), 'musgo')]
    for leg in ('perna_fe', 'perna_fd'):
        cubes += [C(leg, 'perna', (-1, -1, -1), (2, 6, 2), 'pelo'), C(leg, 'pata', (-1, 5, -2), (2, 2, 3), 'claro')]
    for leg in ('perna_te', 'perna_td'):
        cubes += [C(leg, 'coxa', (-1.5, -2, -2), (3, 6, 5), 'pelo'), C(leg, 'pata', (-1, 5, -5), (2, 3, 7), 'claro')]
    pal = [dict(pelo='lobobarro', claro='ursoclaro', sombra='ursopelo', osso='bone', galho='bone', musgo='musgo'), dict(pelo='lobocinza', claro='beardgrey', sombra='breu', osso='bone', galho='ursoclaro', musgo='musgo')]
    return CK.Bicho('lebre_galhada', 'lebreGalhada', parts, cubes, pal, scale=(.9, .9, .9), hitbox=(.6, .8))


def capivara():
    """Capivara gorda e calma, pelo molhado, com barro nas patas, aguape nas costas e um matinho na boca."""
    olho = (["....", "BBB.", ".OW.", "...."], {'O': ('breu', 1), 'W': ('bone', 4), 'B': ('ursopelo', 1)})
    parts = [Part('body', (0, 14, 0)), Part('head', (0, 11, -8), kind='head')] + _pernas(3.4, 18, -6, 7)
    cubes = [C('body', 'tronco', (-5.5, -5, -9), (11, 10, 10), 'pelo'), C('body', 'garupa', (-6, -5.6, 0), (12, 11, 10), 'pelo'), C('body', 'barriga', (-5, 4, -8), (10, 2, 17), 'claro'),
             C('body', 'anca', (-5, -4, 9), (10, 8, 2), 'pelo'), C('body', 'lombo', (-3, -6.4, -6), (6, 2, 14), 'sombra'),
             C('body', 'aguape', (-4, -7.4, 1), (6, 1, 5), 'folha'), C('body', 'aguape_2', (-1, -8.2, 3), (4, 1, 4), 'folha'), C('body', 'flor', (0, -10, 4), (2, 2, 2), 'flor'),
             C('head', 'pescoco', (-4, -3, -2), (8, 8, 5), 'pelo'), C('head', 'cranio', (-4, -5, -8), (8, 7, 8), 'pelo', face={'west': olho, 'east': olho}),
             C('head', 'focinho', (-3.5, -4.6, -13), (7, 8, 6), 'pelo', face={'south': (["N...N..", ".......", ".......", "...B...", ".BBBBB."], {'N': ('breu', 0), 'B': ('ursopelo', 0)})}),
             C('head', 'beico', (-3, 1.4, -13.4), (6, 2, 5), 'sombra'),
             C('head', 'orelha_e', (-4, -7, -2), (2, 2, 1), 'sombra'), C('head', 'orelha_d', (2, -7, -2), (2, 2, 1), 'sombra'),
             C('head', 'capim_1', (-6, 2, -12.6), (8, 1, 1), 'folha', pose=(0, 0, 0, 0, 0, -.12)), C('head', 'capim_2', (-5, 1.6, -12), (5, 1, 1), 'folha', pose=(0, 0, 0, 0, 0, .2))]
    for leg in ('perna_fe', 'perna_fd', 'perna_te', 'perna_td'):
        cubes += [C(leg, 'perna', (-1.5, -2, -1.5), (3, 6, 3), 'pelo'), C(leg, 'pata', (-2, 4, -2.4), (4, 2, 4), 'barro')]
    pal = [dict(pelo='cervomato', claro='ursoclaro', sombra='ursopelo', folha='leaves', flor='flowers', barro='couropedra'), dict(pelo='lobobarro', claro='straw', sombra='ursopelo', folha='musgo', flor='flowers', barro='couropedra')]
    return CK.Bicho('capivara', 'capivara', parts, cubes, pal, scale=(1.0, 1.0, 1.0), hitbox=(1.0, 1.1))


# ------------------------------------------------------------------ itens
def _ponto(im, x, y, cor):
    if 0 <= x < 32 and 0 <= y < 32:
        im[int(y), int(x)] = (*cor, 255)


def pele(nota):
    """Couro esticado: a comum rasgada, a boa inteira, a perfeita com brilho e fio de ouro na borda."""
    rnd = random.Random(40 + nota)
    im, k = np.zeros((32, 32, 4)), RAMPS[('ursopelo', 'cervomato', 'lobobarro')[nota]]
    borda = [1 + (.10 if nota else .22) * rnd.uniform(-1, 1) for _ in range(24)]
    for y in range(32):
        for x in range(32):
            dx, dy = x - 15.5, y - 16
            a = math.atan2(dy, dx)
            pernas = .24 * max(0, math.cos(4 * (a - PI / 4))) ** 3
            r = math.hypot(dx / 10.8, dy / 12.2)
            lim = (.86 + pernas) * borda[int((a + PI) / (2 * PI) * 23.99)]
            if r > lim:
                continue
            n = 2.5 - dx * .05 - dy * .06 + .8 * math.sin(x * .9 + y * 1.7) * math.sin(y * .8)
            if lim - r < .11:
                im[y, x] = (*(RAMPS['gold'][3] if nota == 2 and (x + y) % 3 == 0 else RAMPS['ursoclaro'][4]), 255)
            else:
                im[y, x] = (*k[int(np.clip(round(n), 0, 5))], 255)
    if nota == 0:
        for x, y, r in ((11, 12, 2), (20, 20, 3), (18, 9, 1)):
            for i in range(-r, r + 1):
                for j in range(-r, r + 1):
                    if abs(i) + abs(j) <= r:
                        im[y + j, x + i] = 0
    im = envelhecer(im, 1600 + nota, escala=1, tom=1.0, rachas=(.7, .4, .1)[nota], contraste=.5)
    if nota == 2:
        for i in range(7):
            for j in (0, 1):
                _ponto(im, 9 + i + j, 13 - i // 2 + j * 0, RAMPS['ursoclaro'][5])
    return MT._contorno(im)


def couro():
    """Rolo de couro grosso amarrado."""
    im, k, claro, corda = np.zeros((32, 32, 4)), RAMPS['lobobarro'], RAMPS['ursoclaro'], RAMPS['string'] if 'string' in RAMPS else RAMPS['bone']
    for y in range(7, 27):
        for x in range(3, 29):
            n = 4 - abs(y - 12) * .32 + .6 * math.sin(x * 1.2 + y * .5)
            im[y, x] = (*k[int(np.clip(round(n), 0, 5))], 255)
    for y in range(6, 28):
        for x in range(20, 31):
            d = math.hypot((x - 25) / 5.2, (y - 17) / 10.2)
            if d <= 1:
                im[y, x] = (*(claro if int(d * 7) % 2 else k)[int(np.clip(round(4 - d * 1.6 - (x - 25) * .12), 0, 5))], 255)
    for x in (8, 9, 15, 16):
        for y in range(7, 27):
            im[y, x] = (*corda[min(len(corda) - 1, 3 if x % 2 == 0 else 1)], 255)
    return MT._contorno(envelhecer(im, 1610, escala=1, tom=1.0, rachas=.6, contraste=.5))


def trompa():
    """Chifre curvo com boca de ferro."""
    im, osso, ferro = np.zeros((32, 32, 4)), RAMPS['bone'], RAMPS['ferrugem']
    q = lambda t: (4.5 + t * 20 - math.sin(t * PI) * 1.5, 4 + math.sin(t * 2.3) * 21 - t * 3.5)
    for i in range(140):
        t = i / 139
        (x0, y0), (x1, y1) = q(t - .01), q(t + .01)
        n = math.hypot(x1 - x0, y1 - y0)
        px, py, r = -(y1 - y0) / n, (x1 - x0) / n, 1 + t * 4.4
        cx, cy = q(t)
        for j in np.arange(-r, r + .1, .4):
            mat = ferro if t > .92 or .30 < t < .36 or .62 < t < .68 else osso
            _ponto(im, round(cx + px * j), round(cy + py * j), mat[int(np.clip(round(2.6 - j * 2.2 / r), 0, len(mat) - 1))])
    return MT._contorno(envelhecer(im, 1620, escala=1, tom=1.0, rachas=.6, contraste=.5))


def faca():
    """Lamina curva e curta, cabo de osso com tira de couro."""
    im, aco, osso, tira = np.zeros((32, 32, 4)), RAMPS['steel'], RAMPS['bone'], RAMPS['ferrugem']
    for i in range(34):                                 # lamina
        t = i / 33
        cx, cy, r = 13 + t * 13, 18 - t * 13 - math.sin(t * PI) * 2.6, 2.9 * (1 - t ** 3) + .3
        for j in np.arange(-r, r + .1, .4):
            _ponto(im, round(cx + j * .7), round(cy + j * .7), aco[int(np.clip(round(3 + (2 if j > r - .9 else -j * .5)), 0, len(aco) - 1))])
    for i in range(24):                                 # cabo
        cx, cy = 13 - i * .4, 18.5 + i * .4
        for j in np.arange(-1.9, 2, .4):
            _ponto(im, round(cx + j * .7), round(cy + j * .7), (tira if i % 7 < 2 or i > 21 else osso)[int(np.clip(round(3 - j), 0, 4))])
    for j in np.arange(-4, 4.1, .4):
        for k in (0, 1):
            _ponto(im, round(13 + j * .7 + k), round(18.5 + j * .7 - k * .4), tira[int(np.clip(round(3 - j * .4), 0, 5))])
    return MT._contorno(envelhecer(im, 1630, escala=1, tom=1.0, rachas=.5, contraste=.5))


def pe_lebre():
    im, pelo, claro, ouro = np.zeros((32, 32, 4)), RAMPS['lobobarro'], RAMPS['ursoclaro'], RAMPS['gold']
    for y in range(9, 30):
        t = (y - 9) / 20
        cx, r = 14 + t * 3 + (max(0, t - .6) * 6), 3 + t * 1.6 + (1.2 if t > .75 else 0)
        for x in range(32):
            if abs(x - cx) <= r:
                im[y, x] = (*(claro if x - cx > r * .1 + math.sin(y) * .8 else pelo)[int(np.clip(round(3.4 - (x - cx) * .4 + math.sin(y * 1.9 + x) * .6), 0, 5))], 255)
    for y in range(7, 11):
        for x in range(10, 19):
            im[y, x] = (*ouro[int(np.clip(4 - (x - 10) // 3 - (y == 10), 0, len(ouro) - 1))], 255)
    for a in np.linspace(0, 2 * PI, 40):
        _ponto(im, round(14 + math.cos(a) * 3), round(4 + math.sin(a) * 2.6), ouro[2])
    for x in (18, 20, 22):
        _ponto(im, x, 29, RAMPS['breu'][1])
    return MT._contorno(envelhecer(im, 1640, escala=1, tom=1.0, rachas=.2, contraste=.4))


def fera_presa():
    """Saco de corda trancada com um olho aceso la dentro."""
    im, corda, fundo = np.zeros((32, 32, 4)), RAMPS['straw'], RAMPS['breu']
    for y in range(32):
        for x in range(32):
            dx, dy = (x - 15.5) / 12, (y - 19) / 10.5
            if dx * dx + dy * dy > 1:
                continue
            fio = min((x + y) % 7, (x - y) % 7)
            n = 3.4 - dx * 1.2 - dy * 1.3
            im[y, x] = (*(corda if fio == 0 or (fio == 1 and (x + y) % 2) else fundo)[int(np.clip(round(n if fio == 0 else n - 1.4), 0, 5))], 255)
    for x, y in ((12, 18), (13, 18), (18, 18), (19, 18), (12, 19), (19, 19)):
        _ponto(im, x, y, RAMPS['flame'][3])
    for y in range(3, 10):
        r = 2.5 + abs(y - 8) * .7
        for x in range(32):
            if abs(x - 15.5) <= r:
                im[y, x] = (*corda[int(np.clip(round(3.2 - (x - 15.5) * .4), 0, 5))], 255)
    for x in range(12, 20):
        im[8, x] = (*RAMPS['ferrugem'][3], 255); im[9, x] = (*RAMPS['ferrugem'][1], 255)
    return MT._contorno(envelhecer(im, 1650, escala=1, tom=1.0, rachas=.4, contraste=.4))


def laco():
    """Aro de corda no chao, estacas tortas e uma vara vergada que puxa o no. Desarmado, a vara fica em pe e o aro, fechado."""
    for armado in (True, False):
        nome = 'laco' if armado else 'laco_solto'
        uv = BL.folha(nome + '_detalhe', dict(corda='straw', pau='darkwood', casca='swampwood' if 'swampwood' in RAMPS else 'darkwood', ferro='ferrugem', folha='musgo'))
        b = BL.Bloco(nome, uv, {'particle': BL.P + nome + '_detalhe'})
        r = 5.6 if armado else 2.4
        for i in range(12):
            a = 2 * PI * i / 12
            x, z = 8 + math.cos(a) * r, 8 + math.sin(a) * r
            m = 1.7 if armado else .8
            b.caixa([x - m, .1 + (i % 2) * .15, z - .45], [x + m, 1 + (i % 2) * .15, z + .45], 'corda', ('y', {0: -45, 1: -22.5, 2: 0, 3: 22.5, 4: 45, 5: 22.5}[i % 6] if False else (45, 22.5, 0, -22.5, -45, 45)[(i + 1) % 6]))
        for x, z, h, g in ((1.4, 1.6, 5, 22.5), (14.4, 2.4, 4, -22.5), (2, 14, 4.4, -22.5)):
            b.caixa([x - .7, 0, z - .7], [x + .7, h, z + .7], 'pau', ('z', g))
            b.caixa([x - 1, h * .5, z - 1], [x + 1, h * .5 + .8, z + 1], 'corda', ('z', g))
        if armado:                                                        # vara vergada ate o chao
            b.caixa([13, 0, 13], [14.6, 6, 14.6], 'casca'); b.caixa([8.6, 5.2, 13.2], [14.4, 6.6, 14.4], 'casca', ('z', 22.5)); b.caixa([7.6, .6, 13.4], [8.2, 4.4, 14], 'corda')
            b.caixa([7, 0, 12.8], [9, 1.4, 14.6], 'ferro')
        else:
            b.caixa([13, 0, 13], [14.6, 15.6, 14.6], 'casca', ('x', 22.5)); b.caixa([13.4, 6, 9], [14, 14, 9.6], 'corda', ('x', 22.5))
        for x, z in ((4, 11), (10.6, 4), (11, 11.4)):
            b.caixa([x, 0, z], [x + 2.4, .25, z + 1.6], 'folha', ('y', 22.5))
        b.gravar()
    gravar(os.path.join(ASSETS, 'blockstates/laco.json'), {'variants': {f'armado={str(a).lower()}': {'model': BL.P + ('laco' if a else 'laco_solto')} for a in (True, False)}})
    gravar(os.path.join(ASSETS, 'models/item/laco.json'), {'parent': BL.P + 'laco', 'display': {'gui': {'rotation': [40, 225, 0], 'translation': [0, 3, 0], 'scale': [.72, .72, .72]}}})


# ------------------------------------------------------------------ textos
E, I, D, F = 'entity.povosdomundo.', 'item.povosdomundo.', 'tooltip.povosdomundo.', 'feras.povosdomundo.'
TEXTOS = {
    'pt_br': {
        E + 'auroque': 'Auroque das Brumas', E + 'lebre_galhada': 'Lebre Galhada', E + 'capivara': 'Capivara do Brejo',
        I + 'ovo_auroque': 'Ovo Gerador de Auroque', D + 'ovo_auroque': 'Mexeu com um, mexeu com todos.', I + 'ovo_lebre_galhada': 'Ovo Gerador de Lebre Galhada', D + 'ovo_lebre_galhada': 'Boa sorte.',
        I + 'ovo_capivara': 'Ovo Gerador de Capivara', D + 'ovo_capivara': 'Paz.',
        I + 'faca_esfolar': 'Faca de Esfolar', D + 'faca_esfolar': 'Em qualquer mão, tira a pele do bicho no último golpe. Quanto menos golpes, melhor a pele.',
        'block.povosdomundo.laco': 'Armadilha de Laço', D + 'laco': 'Ponha comida de isca e se afaste. Pega vivo bicho pequeno ou com menos de 40% da vida.',
        I + 'fera_presa': 'Bicho Amarrado', I + 'fera_presa.de': '%s (amarrado)', D + 'fera_presa': 'Use no chão para soltar.',
        I + 'pele_comum': 'Pele Comum', I + 'pele_comum.de': 'Pele Comum de %s', D + 'pele_comum': 'Toda furada.',
        I + 'pele_boa': 'Pele Boa', I + 'pele_boa.de': 'Pele Boa de %s', D + 'pele_boa': 'Um rasgo ou outro.',
        I + 'pele_perfeita': 'Pele Perfeita', I + 'pele_perfeita.de': 'Pele Perfeita de %s', D + 'pele_perfeita': 'Sem um arranhão.',
        I + 'couro_auroque': 'Couro de Auroque', D + 'couro_auroque': 'Grosso como tábua. Rende quatro couros comuns ou a corda do laço.',
        I + 'trompa_auroque': 'Trompa de Auroque', D + 'trompa_auroque': 'A manada por perto segue você por um minuto e investe contra o que você atacar.',
        I + 'pe_lebre': 'Pé de Lebre', D + 'pe_lebre': 'Na mochila, dá sorte. As cartas caem mais.',
        F + 'quadro.leve': 'O quadro de missões compra: use nele com isto na mão.', F + 'quadro.nada': '%s: o quadro não paga. Bicho de criação não vale, e pele fraca só em monte.',
        F + 'quadro.vivo': '%s: pagaram %s esmeraldas. %s chegou vivo!', F + 'quadro.pele': '%s: pagaram %s esmeraldas por %s.',
        F + 'trompa.ninguem': 'Nenhum auroque respondeu.', F + 'trompa.vieram': 'A manada vem com você: %s.',
        F + 'laco.pegou': 'O laço pegou: %s!', F + 'laco.fugiu': '%s arrebentou o laço. Estava forte demais.', F + 'presa.aperto': 'Não cabe aqui.',
        F + 'capivara.magoa': 'As capivaras viram. Por um dia, elas não protegem mais você.',
    },
    'en_us': {
        E + 'auroque': 'Mist Aurochs', E + 'lebre_galhada': 'Antlered Hare', E + 'capivara': 'Marsh Capybara',
        I + 'ovo_auroque': 'Aurochs Spawn Egg', D + 'ovo_auroque': 'Mess with one, mess with all.', I + 'ovo_lebre_galhada': 'Antlered Hare Spawn Egg', D + 'ovo_lebre_galhada': 'Good luck.',
        I + 'ovo_capivara': 'Capybara Spawn Egg', D + 'ovo_capivara': 'Peace.',
        I + 'faca_esfolar': 'Skinning Knife', D + 'faca_esfolar': 'In either hand, takes the pelt on the last blow. Fewer hits, better pelt.',
        'block.povosdomundo.laco': 'Snare Trap', D + 'laco': 'Add food as bait and step away. Catches small animals alive, or any below 40% health.',
        I + 'fera_presa': 'Bound Animal', I + 'fera_presa.de': '%s (bound)', D + 'fera_presa': 'Use on the ground to release.',
        I + 'pele_comum': 'Common Pelt', I + 'pele_comum.de': 'Common %s Pelt', D + 'pele_comum': 'Full of holes.',
        I + 'pele_boa': 'Good Pelt', I + 'pele_boa.de': 'Good %s Pelt', D + 'pele_boa': 'A tear here and there.',
        I + 'pele_perfeita': 'Perfect Pelt', I + 'pele_perfeita.de': 'Perfect %s Pelt', D + 'pele_perfeita': 'Not a scratch.',
        I + 'couro_auroque': 'Aurochs Hide', D + 'couro_auroque': 'Thick as a plank. Makes four leather, or the cord of a snare.',
        I + 'trompa_auroque': 'Aurochs Horn', D + 'trompa_auroque': 'The nearby herd follows you for a minute and charges what you attack.',
        I + 'pe_lebre': "Hare's Foot", D + 'pe_lebre': 'Brings luck while carried. Cards drop more often.',
        F + 'quadro.leve': 'The mission board buys it: use the board while holding this.', F + 'quadro.nada': '%s: the board will not pay. Farm animals are worthless, and poor pelts only sell in bulk.',
        F + 'quadro.vivo': '%s: paid %s emeralds. %s arrived alive!', F + 'quadro.pele': '%s: paid %s emeralds for %s.',
        F + 'trompa.ninguem': 'No aurochs answered.', F + 'trompa.vieram': 'The herd comes with you: %s.',
        F + 'laco.pegou': 'The snare caught: %s!', F + 'laco.fugiu': '%s broke the snare. It was too strong.', F + 'presa.aperto': 'It does not fit here.',
        F + 'capivara.magoa': 'The capybaras saw it. For one day they will not protect you.',
    },
}


def _cai(nome, *itens):
    """itens: (item, minimo, maximo, chance)."""
    pools = []
    for item, a, b, chance in itens:
        e = {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': item, 'functions': [{'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': a, 'max': b}}]}]}
        if chance < 1:
            e['conditions'] = [{'condition': 'minecraft:random_chance_with_looting', 'chance': chance, 'looting_multiplier': .08}]
        else:
            e['entries'][0]['functions'].append({'function': 'minecraft:looting_enchant', 'count': {'type': 'minecraft:uniform', 'min': 0, 'max': 1}})
        pools.append(e)
    gravar(os.path.join(DATA, f'loot_tables/entities/{nome}.json'), {'type': 'minecraft:entity', 'pools': pools})


def _nasce(nome, bicho, biomas, peso, a, b):
    gravar(os.path.join(DATA, f'forge/biome_modifier/spawn_{nome}.json'), {'type': 'forge:add_spawns', 'biomes': ['minecraft:' + x for x in biomas], 'spawners': {'type': MOD + bicho, 'weight': peso, 'minCount': a, 'maxCount': b}})


def gerar():
    itens = {'pele_comum': pele(0), 'pele_boa': pele(1), 'pele_perfeita': pele(2), 'couro_auroque': couro(), 'trompa_auroque': trompa(), 'faca_esfolar': faca(), 'pe_lebre': pe_lebre(), 'fera_presa': fera_presa()}
    for nome, im in itens.items():
        salvar(im, 'item', nome + '.png')
        gravar(os.path.join(ASSETS, f'models/item/{nome}.json'), {'parent': 'item/handheld' if nome == 'faca_esfolar' else 'item/generated', 'textures': {'layer0': MOD + 'item/' + nome}})
    for bicho in ('auroque', 'lebre_galhada', 'capivara'):
        gravar(os.path.join(ASSETS, f'models/item/ovo_{bicho}.json'), {'parent': 'minecraft:item/template_spawn_egg'})
    laco()
    v = lambda i: {'item': 'minecraft:' + i}
    m = lambda i: {'item': MOD + i}
    fixo = lambda nome, de, sai, n, cat='misc': gravar(os.path.join(DATA, f'recipes/{nome}.json'), {'type': 'minecraft:crafting_shapeless', 'category': cat, 'ingredients': de, 'result': {'item': sai, 'count': n}})
    forma = lambda nome, pad, chave, n=1: gravar(os.path.join(DATA, f'recipes/{nome}.json'), {'type': 'minecraft:crafting_shaped', 'category': 'equipment', 'pattern': pad, 'key': chave, 'result': {'item': MOD + nome, 'count': n}})
    forma('faca_esfolar', [' F', 'P '], {'F': m('sucata_torta'), 'P': v('bone')})
    forma('laco', ['LTL', 'GCG', 'LTL'], {'L': v('string'), 'T': v('stick'), 'G': v('tripwire_hook'), 'C': m('couro_auroque')}, 4)
    forma_simples = {'type': 'minecraft:crafting_shaped', 'category': 'equipment', 'pattern': ['LTL', 'TCT', 'LTL'], 'key': {'L': v('string'), 'T': v('stick'), 'C': v('leather')}, 'result': {'item': MOD + 'laco', 'count': 1}}
    gravar(os.path.join(DATA, 'recipes/laco_simples.json'), forma_simples)
    for i, nome in enumerate(('pele_comum', 'pele_boa', 'pele_perfeita')):
        fixo('couro_de_' + nome, [m(nome)], 'minecraft:leather', 2 ** i)
    fixo('couro_de_auroque', [m('couro_auroque')], 'minecraft:leather', 4)
    gravar(os.path.join(DATA, 'weapon_attributes/faca_esfolar.json'), {'parent': 'bettercombat:dagger'})
    gravar(os.path.join(DATA, 'loot_tables/blocks/laco.json'), {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': MOD + 'laco'}]}]})
    _cai('auroque', ('minecraft:beef', 4, 8, 1), (MOD + 'couro_auroque', 2, 4, 1), (MOD + 'trompa_auroque', 1, 1, .35))
    _cai('lebre_galhada', ('minecraft:rabbit', 1, 1, 1), (MOD + 'pe_lebre', 1, 1, 1))
    _cai('capivara')
    _nasce('auroque', 'auroque', ['taiga', 'snowy_taiga', 'old_growth_pine_taiga', 'old_growth_spruce_taiga', 'snowy_plains', 'grove'], 5, 4, 6)
    _nasce('lebre_galhada', 'lebre_galhada', ['plains', 'sunflower_plains', 'forest', 'flower_forest', 'birch_forest', 'meadow'], 1, 1, 1)
    _nasce('capivara', 'capivara', ['swamp', 'mangrove_swamp'], 12, 2, 4)
    for lang, t in TEXTOS.items():
        p = os.path.join(ASSETS, 'lang', lang + '.json')
        d = json.load(open(p, encoding='utf-8'))
        d.update(t)
        json.dump(d, open(p, 'w', encoding='utf-8'), ensure_ascii=False, indent=2)
