"""
Portal dos povos e arena: Pedras Runicas, textura do portal, selo dos portoes, dimensao e a ilha da arena.

A ilha fica no vazio: praca redonda de raio 30 (piso em y=0), 5 portoes na borda, cada um com o tema do seu boss,
e o portal de volta ao sul. Rodar sozinho: python tools/arte/portal_arena.py
"""
import json
import math
import os
import random

import numpy as np
from PIL import Image

from rustico import envelhecer

import cidades as CI
import estruturas as ES
from casas_racas import wpick
from cidades import bloco, curto
from sprites_2d import GLYPHS

AQUI = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(AQUI, '../../src/main/resources')
M = 'povosdomundo:'
# povo -> pedra, brilho da runa, nome pt, nome en
POVOS = {
    'goblin': ('5E6E42', 'B4FF4A', 'Goblin', 'Goblin'), 'kobold': ('75584A', 'FFA63C', 'Kobold', 'Kobold'),
    'lizardfolk': ('3C6A60', '4AF4CC', 'Lizardfolk', 'Lizardfolk'), 'anao': ('6C6660', 'FFD04A', 'Anã', 'Dwarven'),
    'elfo': ('B8B89A', '3CC85A', 'Élfica', 'Elven'), 'orc': ('5C3B2E', 'FF5A34', 'Orc', 'Orc'),
    'morto': ('3A484A', '5CEAE0', 'dos Mortos', 'Undead'), 'exilado': ('565C9C', 'E09CFF', 'dos Exilados', 'Exile'),
}
FUNDO = 24                     # quanto a rocha desce abaixo do piso; Arena.java usa o mesmo numero
RAIO, META = 30, 48            # praca e metade do lado da estrutura
PORTAO_R = 30


def rgb(h):
    return np.array([int(h[i:i + 2], 16) for i in (0, 2, 4)], float)


def gravar_json(p, d):
    p = os.path.join(RES, p)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    json.dump(d, open(p, 'w', encoding='utf-8'), indent=2, ensure_ascii=False)


def gravar_png(nome, a, anim=None):
    if nome.startswith(('selo_portao', 'pedra_')) and not nome.endswith('_marca'):
        a = envelhecer(a, sum(map(ord, nome)), tom=0.88, quadros=a.shape[0] // a.shape[1])
    p = os.path.join(RES, 'assets/povosdomundo/textures/block', nome + '.png')
    os.makedirs(os.path.dirname(p), exist_ok=True)
    Image.fromarray(np.clip(a, 0, 255).astype('uint8'), 'RGBA' if a.shape[2] == 4 else 'RGB').save(p)
    if anim:
        json.dump({'animation': anim}, open(p + '.mcmeta', 'w'))


# ================================================================== texturas
def pedra(base, rnd):
    """Bloco de pedra com moldura em relevo e centro rebaixado."""
    a = np.zeros((16, 16, 3))
    for y in range(16):
        for x in range(16):
            k = 1 + rnd.uniform(-.09, .09)
            b = min(x, y, 15 - x, 15 - y)
            if b == 0:
                k *= 1.30 if (x == 0 or y == 0) and x != 15 and y != 15 else .58
            elif b == 1:
                k *= 1.08
            elif b == 2:
                k *= .52 if x == 2 or y == 2 else 1.22                    # rebaixo: sombra em cima, luz embaixo
            else:
                k *= .74
            a[y, x] = rgb(base) * k
    for x, y in ((1, 1), (14, 1), (1, 14), (14, 14)):                       # cravos nos cantos
        a[y, x] = rgb(base) * 1.65
    return a


def runa(povo):
    base, luz = POVOS[povo][:2]
    rnd = random.Random(povo)
    chao = pedra(base, rnd)
    linhas = GLYPHS[povo][0]
    alt, larg = len(linhas), max(len(r) for r in linhas)
    pontos = {(8 - larg // 2 + i, 8 - (alt + 1) // 2 + j) for j, r in enumerate(linhas) for i, c in enumerate(r) if c == '#'}
    quadros = []
    for forca in (1.0, .62):
        a = chao.copy()
        for y in range(3, 13):
            for x in range(3, 13):
                d = min(math.hypot(x - i, y - j) for i, j in pontos)
                if d > 0:
                    a[y, x] += rgb(luz) * .34 * forca * max(0, 1 - d / 3)
        for x, y in pontos:
            topo = (x, y - 1) not in pontos
            a[y, x] = rgb(luz) * (.55 + .45 * forca) + (60 * forca if topo else 0)
        quadros.append(a)
    return np.concatenate(quadros)


def juramento():
    """Netherita batida em quatro chapas, com lapis nas juntas e no simbolo do pacto."""
    rnd = random.Random(12)
    a = np.zeros((16, 16, 3))
    for y in range(16):
        for x in range(16):
            k = 1 + rnd.uniform(-.13, .13)
            u, v = x % 8, y % 8
            k *= 1.35 if (u == 0 or v == 0) and u != 7 and v != 7 else .55 if u == 7 or v == 7 else 1.0
            a[y, x] = rgb('4A4246') * k
    veio = {(7, y) for y in range(16)} | {(x, 7) for x in range(16)}
    aro = {(x, y) for x in range(16) for y in range(16) if 3.2 <= math.hypot(x - 7.5, y - 7.5) < 4.5}
    miolo = {(x, y) for x in range(6, 10) for y in range(6, 10)}
    for x, y in veio | {(8, y) for y in range(4, 12)} | {(x, 8) for x in range(4, 12)}:
        a[y, x] = rgb('1E3F8C') * rnd.uniform(.8, 1.15)
    for x, y in aro:
        a[y, x] = rgb('B07A34') * (1.25 if x + y < 14 else .75) * rnd.uniform(.9, 1.1)
    for x, y in miolo:
        a[y, x] = rgb('3C6CF0') * rnd.uniform(.9, 1.05)
    a[6, 6] = a[6, 7] = rgb('9CC0FF')
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):                       # cravos de bronze
        a[y, x] = rgb('D09A4C'); a[y + 1, x] = rgb('2A2022')
    return a


def pranto(n=6):
    """Obsidiana que chora: ametista cravada no olho e lagrimas que descem."""
    rnd = random.Random(31)
    chao = np.zeros((16, 16, 3))
    for y in range(16):
        for x in range(16):
            k = 1 + rnd.uniform(-.22, .22)
            b = min(x, y, 15 - x, 15 - y)
            k *= 1.5 if b == 0 and (x == 0 or y == 0) else .6 if b == 0 else 1
            chao[y, x] = rgb('241638') * k
    for x, y, c in ((1, 3, '5A2E9A'), (2, 3, '5A2E9A'), (12, 1, '4A2488'), (13, 2, '4A2488'), (2, 12, '4A2488'), (13, 11, '5A2E9A'), (14, 12, '3C1C70')):
        chao[y, x] = rgb(c)
    for x in range(2, 14):                                                   # palpebra de osso em volta do cristal
        alto = 3.4 * math.sin((x - 1.5) / 12 * math.pi)
        for y in (round(6.5 - alto), round(6.5 + alto)):
            chao[y, x] = rgb('B8AC90') * rnd.uniform(.7, 1.05)
        for y in range(round(6.5 - alto) + 1, round(6.5 + alto)):
            chao[y, x] = rgb('120A20')
    for y, larg in ((4, 1), (5, 2), (6, 3), (7, 3), (8, 2), (9, 1)):
        for x in range(8 - larg, 8 + larg):
            chao[y, x] = rgb('9A50F0' if x < 8 else '6A2CC0') * (1.2 if y < 6 else 1)
    chao[5, 6] = chao[6, 6] = rgb('F0D0FF')
    fr = []
    for f in range(n):
        a = chao.copy()
        for x, topo, fase in ((5, 10, 0), (8, 10, 3), (11, 10, 5)):
            for y in range(topo, 16):
                a[y, x] = rgb('5A24A8') * .9
            y = topo + (f + fase) % n
            if y < 16:
                a[y, x] = rgb('D890FF')
            if y - 1 >= topo:
                a[y - 1, x] = rgb('A050F0')
        fr.append(a)
    return np.concatenate(fr)


BASES = {'juramento': ('Pedra do Juramento', 'Oathstone', 'Netherita e lápis-lazúli. Fica embaixo, à esquerda, na moldura do portal.',
                       'Netherite and lapis. Goes at the bottom left of the portal frame.'),
         'pranto': ('Pedra do Pranto', 'Weeping Stone', 'Ela chora por quem ficou do outro lado. Fica embaixo, à direita, na moldura do portal.',
                    'It weeps for those left on the other side. Goes at the bottom right of the portal frame.')}


def vortice(n=24):
    """Vortice que gira sem emenda: cada bloco repete o vizinho."""
    fr = []
    for f in range(n):
        t = f / n * math.tau
        a = np.zeros((16, 16, 4))
        for y in range(16):
            for x in range(16):
                u, v = x / 16 * math.tau, y / 16 * math.tau
                s = math.sin(u + 1.5 * math.sin(v + t) + t) + math.sin(v - 1.3 * math.cos(u - t)) + .6 * math.sin(2 * u - v + 2 * t)
                k = (s + 2.6) / 5.2
                c = rgb('2A1064') * (1 - k) + rgb('B060FF') * k
                if k > .80:
                    c = rgb('FFE9A8')
                elif k > .70:
                    c = rgb('E8A8FF')
                a[y, x] = [*c, 150 + 80 * k]
        fr.append(a)
    return np.concatenate(fr)


ROMANOS = {1: ['#'] * 7, 2: ['#.#'] * 7, 3: ['#.#.#'] * 7, 4: ['#.#.#'] * 6 + ['#..#.'],
           5: ['#...#', '#...#', '#...#', '.#.#.', '.#.#.', '.#.#.', '..#..']}
LUZ_SELO = {1: '9CFF5A', 2: 'FF5A34', 3: 'A8C8FF', 4: '6CE07A', 5: '7CF0FF'}


def selo(n, marca):
    rnd = random.Random(n * 7)
    a = np.zeros((16, 16, 3))
    luz = rgb(LUZ_SELO[n])
    for y in range(16):
        for x in range(16):
            a[y, x] = rgb('2C2A38') * (1 + rnd.uniform(-.12, .12)) * (1.35 if x % 8 == 0 else .6 if x % 8 == 7 else 1)
            if y in (0, 8):
                a[y, x] = rgb('4C4A5C') * (1 + rnd.uniform(-.1, .1))
            elif y in (1, 9):
                a[y, x] *= .6
    if not marca:
        for x, y in ((4, 4), (12, 4), (4, 12), (12, 12)):
            a[y, x] = luz * .8
            for i, j in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                a[y + j, x + i] += luz * .22
        return a
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            if d < 6.6:
                a[y, x] = rgb('16141E') + luz * .10
            elif d < 7.8:
                a[y, x] = luz * .75
    r = ROMANOS[n]
    x0 = 8 - (len(r[0]) + 1) // 2 + (1 if len(r[0]) % 2 == 0 else 0)
    for j, l in enumerate(r):
        for i, c in enumerate(l):
            if c == '#':
                a[4 + j, x0 + i] = luz * .7 + 80
    return a


# ================================================================== a ilha
NEUTRO = [('polished_blackstone_bricks', 5), ('deepslate_tiles', 4), ('cracked_polished_blackstone_bricks', 1)]
ROCHA = [('deepslate', 5), ('blackstone', 3), ('tuff', 2), ('cobbled_deepslate', 2)]
# numero, angulo, parede, destaque, chao, luz
TEMAS = {
    1: (-90, [('nether_bricks', 4), ('red_nether_bricks', 3), ('cracked_nether_bricks', 1)], 'crimson_hyphae', [('nether_wart_block', 3), ('netherrack', 2), ('packed_mud', 2)], 'shroomlight'),
    2: (-18, [('red_sandstone', 1), ('bricks', 4), ('granite', 2)], 'iron_block', [('red_sand', 3), ('coarse_dirt', 2), ('terracotta', 2)], 'glowstone'),
    3: (54, [('quartz_bricks', 4), ('smooth_quartz', 3), ('calcite', 1)], 'lapis_block', [('end_stone', 3), ('smooth_quartz', 1), ('light_blue_concrete_powder', 1)], 'sea_lantern'),
    4: (126, [('mossy_stone_bricks', 4), ('stone_bricks', 2), ('mossy_cobblestone', 2)], 'stripped_oak_log', [('grass_block', 5), ('moss_block', 3), ('podzol', 1)], 'ochre_froglight'),
    5: (198, [('packed_ice', 3), ('deepslate_bricks', 3), ('blue_ice', 2)], 'blue_ice', [('snow_block', 4), ('packed_ice', 2)], 'sea_lantern'),
}


def local(x, z, ang):
    """Coordenadas de quem olha o portao: u para o lado, w para fora da arena."""
    c, s = math.cos(math.radians(ang)), math.sin(math.radians(ang))
    return -x * s + z * c, x * c + z * s - PORTAO_R


def por_bloco(b, x, y, z, m, **p):
    if m in ('crimson_hyphae',):
        p.setdefault('axis', 'y')
    if m == 'red_sand':
        m = 'red_sandstone' if curto(b.get(x, y - 1, z) or 'air') == 'air' else m
    if m == 'light_blue_concrete_powder':
        m = 'light_blue_concrete'
    if m == 'grass_block':
        p.setdefault('snowy', 'false')
    if m.endswith('froglight') or m == 'deepslate':
        p.setdefault('axis', 'y')
    bloco(b, x, y, z, m, **p)


def praca(b, rnd):
    f = [rnd.uniform(0, math.tau) for _ in range(3)]
    for x in range(-META, META + 1):
        for z in range(-META, META + 1):
            r, t = math.hypot(x, z), math.atan2(z, x)
            borda = RAIO + 2.2 + .9 * math.sin(5 * t + f[0]) + .7 * math.sin(9 * t + f[1])
            if r > borda:
                continue
            # rocha embaixo: cone invertido com pontas
            prof = 3 + 19 * (1 - r / borda) ** .75 + 2.2 * math.sin(x * .7 + f[2]) * math.cos(z * .6) * (1 - r / borda) ** .3
            for y in range(-max(2, min(FUNDO - 1, int(prof))), 0):
                por_bloco(b, x, y, z, wpick(rnd, ROCHA))
            # piso em aneis e raios
            raio8 = abs((math.degrees(t) + 90 + 36) % 72 - 36) * math.pi / 180 * r
            if r < 1.5:
                m = 'crying_obsidian'
            elif r < 3.4:
                m = 'gold_block' if 2.4 < r else 'obsidian'
            elif 8.4 < r <= 9.4 or 19.4 < r <= 20.4:
                m = 'chiseled_polished_blackstone' if (int(math.degrees(t)) // 6) % 2 else 'polished_deepslate'
            elif 14.0 < r <= 14.8 or 26.4 < r <= 27.2:
                m = 'amethyst_block'
            elif raio8 < .75 and r < 27:
                m = 'gilded_blackstone' if int(r) % 3 == 0 else 'polished_blackstone'
            else:
                m = wpick(rnd, NEUTRO)
            por_bloco(b, x, 0, z, m)
    # luz no chao entre os raios
    for k in range(10):
        a = math.radians(-90 + 36 * k + (0 if k % 2 else 0) + 18)
        for r in (11.6, 23.4):
            b.set(round(r * math.cos(a)), 0, round(r * math.sin(a)), 'sea_lantern')


def terreno_tema(b, rnd, n):
    ang, parede, destaque, chao, luz = TEMAS[n]
    for x in range(-META, META + 1):
        for z in range(-META, META + 1):
            u, w = local(x, z, ang)
            d = math.hypot(u / 1.15, w - 6)
            lim = 9.2 + .8 * math.sin(math.atan2(w - 6, u) * 5 + n)
            if d > lim or w < -1.5:
                continue
            prof = 2 + int(13 * (1 - d / lim) ** .8 + rnd.random())
            for y in range(-prof, 0):
                por_bloco(b, x, y, z, wpick(rnd, ROCHA) if y < -2 else wpick(rnd, chao))
            por_bloco(b, x, 0, z, wpick(rnd, chao))
            # a praca se mistura com o tema na entrada
    for x in range(-RAIO, RAIO + 1):
        for z in range(-RAIO, RAIO + 1):
            u, w = local(x, z, ang)
            if -6 < w <= -1.5 and abs(u) < 6 + w and rnd.random() < .5:
                por_bloco(b, x, 0, z, wpick(rnd, parede))


def portao(b, rnd, n):
    ang, parede, destaque, chao, luz = TEMAS[n]
    frente = []
    for x in range(-META, META + 1):
        for z in range(-META, META + 1):
            u, w = local(x, z, ang)
            au = abs(u)
            if au > 7.6 or abs(w) > 2.2:
                continue
            for y in range(1, 13):
                vao = au <= 2.6 and y <= 6 - max(0, au - 1.4)
                if vao:
                    if abs(w) <= .72:
                        b.set(x, y, z, M + 'selo_portao', numero=n, marca=False)
                        if y == 4:
                            frente.append((au * 1.5 + w, x, z))
                    continue
                torre = 4.4 <= au <= 7.0
                alto = 10 + (rnd.random() < .5 and au > 6.4) if torre else 8.4 - .35 * au
                if y > alto or (not torre and abs(w) > 1.3) or (torre and abs(w) > 1.9):
                    continue
                quina = torre and y in (3, 7)
                arco = not torre and au <= 3.7 and y <= 7.4
                m = destaque if quina or arco else wpick(rnd, parede)
                por_bloco(b, x, y, z, m)
    _, x, z = min(frente)                                    # o numero fica em um bloco so, o do meio e virado para a praca
    b.set(x, 4, z, M + 'selo_portao', numero=n, marca=True)
    # braseiros no alto das torres e luz por dentro da passagem
    for s in (-1, 1):
        c, sn = math.cos(math.radians(ang)), math.sin(math.radians(ang))
        for uu, ww, y in ((s * 5.7, 0, 11), (s * 5.7, -2.6, 1)):
            x, z = round((PORTAO_R + ww) * c - uu * sn), round((PORTAO_R + ww) * sn + uu * c)
            topo = y
            while topo < 13 and curto(b.get(x, topo, z) or 'air') != 'air':
                topo += 1
            por_bloco(b, x, topo, z, luz)


def mundo(ang, u, w):
    c, s = math.cos(math.radians(ang)), math.sin(math.radians(ang))
    return round((PORTAO_R + w) * c - u * s), round((PORTAO_R + w) * s + u * c)


def esfera(b, rnd, x, y, z, r, mats, chance=1.0):
    k = int(r) + 1
    for i in range(-k, k + 1):
        for j in range(-k, k + 1):
            for l in range(-k, k + 1):
                if math.sqrt(i * i + j * j * 1.4 + l * l) <= r and rnd.random() < chance and (x + i, y + j, z + l) not in b.blocks:
                    por_bloco(b, x + i, y + j, z + l, wpick(rnd, mats))


def enfeites(b, rnd):
    def coluna(x, z, h, m, y0=1):
        for y in range(y0, y0 + h):
            por_bloco(b, x, y, z, m if isinstance(m, str) else wpick(rnd, m))
    # 1: ganchos pendurados em costelas de osso
    a = TEMAS[1][0]
    for s in (-1, 1):
        for w in (6, 9.5):
            for k in range(9):
                t = k / 8 * 1.5
                x, z = mundo(a, s * (6.2 * math.cos(t)), w)
                b.set(x, 1 + round(8 * math.sin(t)), z, 'bone_block', axis='y')
                if k == 6:
                    for d in range(1, 4):
                        b.set(x, round(8 * math.sin(t)) + 1 - d, z, 'chain', axis='y', waterlogged='false')
    x, z = mundo(a, 0, 7); esfera(b, rnd, x, 1, z, 2.3, [('nether_wart_block', 4), ('crimson_hyphae', 1)])
    # 2: laminas de ferro cravadas no chao
    a = TEMAS[2][0]
    for u, w, h in ((-5, 6, 7), (4, 8, 9), (0, 11, 6), (-2.5, 9.5, 5), (6, 5, 5)):
        x, z = mundo(a, u, w); coluna(x, z, h, [('iron_block', 3), ('polished_andesite', 2)]); por_bloco(b, x, h + 1, z, 'pointed_dripstone', thickness='tip', vertical_direction='up', waterlogged='false')
        for i, j in ((1, 0), (0, 1)):
            coluna(x + i, z + j, max(2, h - 4), [('magma_block', 1), ('blackstone', 3)])
    # 3: lua crescente
    a = TEMAS[3][0]
    for x in range(-META, META + 1):
        for z in range(-META, META + 1):
            u, w = local(x, z, a)
            if abs(w - 8) > 1.0:
                continue
            for y in range(1, 19):
                if (math.hypot(u, y - 10.5) <= 7.6 and math.hypot(u - 3.4, y - 11) > 6.2) or (abs(u + 2) < 1.6 and y < 5):
                    por_bloco(b, x, y, z, 'sea_lantern' if rnd.random() < .13 else wpick(rnd, [('smooth_quartz', 4), ('quartz_bricks', 1), ('calcite', 1)]))
    # 4: arvore antiga
    a = TEMAS[4][0]
    x, z = mundo(a, 0, 7.5)
    for i in range(-2, 3):
        for j in range(-2, 3):
            if abs(i) + abs(j) <= 2:
                coluna(x + i, z + j, 12 if abs(i) + abs(j) < 2 else 3 + (i * i + j) % 3, 'oak_log')
    for i, y, j, r in ((0, 14, 0, 5.0), (4, 11, 2, 3.4), (-4, 12, -1, 3.6), (1, 11, -4, 3.2), (-1, 12, 4, 3.4)):
        esfera(b, rnd, x + i, y, z + j, r, [('oak_leaves', 5), ('flowering_azalea_leaves', 1), ('azalea_leaves', 2)], .93)
    # 5: agulhas de gelo
    a = TEMAS[5][0]
    for u, w, h, r in ((0, 8, 17, 2.4), (-5, 6, 11, 1.7), (5, 7, 13, 1.9), (3, 11, 8, 1.4), (-3.5, 10.5, 9, 1.5)):
        x, z = mundo(a, u, w)
        for y in range(1, h + 1):
            ra = r * (1 - y / (h + 1)) + .35
            for i in range(-3, 4):
                for j in range(-3, 4):
                    if math.hypot(i, j) <= ra:
                        por_bloco(b, x + i, y, z + j, wpick(rnd, [('packed_ice', 3), ('blue_ice', 3), ('snow_block', 1)]))


def borda(b, rnd):
    """Mureta quebrada e colunas entre os portoes."""
    angs = [t[0] for t in TEMAS.values()] + [90]
    for x in range(-RAIO - 3, RAIO + 4):
        for z in range(-RAIO - 3, RAIO + 4):
            r, t = math.hypot(x, z), math.degrees(math.atan2(z, x))
            if not 28.6 < r <= 30.0 or min(abs((t - a + 180) % 360 - 180) for a in angs[:5]) < 14.5:
                continue
            h = 2 if math.sin(math.radians(t) * 23) > -.55 else 1
            for y in range(1, h + 1):
                bloco(b, x, y, z, wpick(rnd, NEUTRO))
    for k in range(5):
        for d in (-17, 17):
            t = math.radians(TEMAS[k + 1][0] + d)
            x, z = round(27.6 * math.cos(t)), round(27.6 * math.sin(t))
            h = rnd.choice((4, 6, 7, 8))
            for i in range(2):
                for j in range(2):
                    for y in range(1, h + 1 - (rnd.random() < .4)):
                        bloco(b, x + i, y, z + j, 'polished_basalt' if 1 < y < h else 'chiseled_polished_blackstone', **({'axis': 'y'} if 1 < y < h else {}))
            if h >= 6:
                b.set(x - 1, h - 1, z, 'end_rod', facing='west')


MOLDURA = {(1, 4): M + 'pedra_runica_elfo', (2, 4): M + 'pedra_runica_exilado', (0, 3): M + 'pedra_runica_anao', (0, 2): M + 'pedra_runica_lizardfolk',
           (0, 1): M + 'pedra_runica_goblin', (3, 3): M + 'pedra_runica_morto', (3, 2): M + 'pedra_runica_orc', (3, 1): M + 'pedra_runica_kobold',
           (1, 0): M + 'pedra_juramento', (2, 0): M + 'pedra_pranto'}


def volta(b):
    """Portal de volta, ao sul, visto de quem esta na praca. Olhando para o sul, a esquerda e o leste."""
    z, x0 = 24, 2
    for i in range(-3, 5):
        for j in (0, 1, 2):
            for y in range(1, 6):
                if -1 <= i - 0 <= 2 and j == 0:
                    continue
                b.set(i, y, z + j, 'air')
    for (a, y), m in MOLDURA.items():
        b.set(x0 - a, y, z, m)
    for a in (1, 2):
        for y in (1, 2, 3):
            b.set(x0 - a, y, z, M + 'portal_povos', axis='x')
    for x in (-1, 2):
        b.set(x, 0, z, 'gilded_blackstone'); b.set(x, 4, z, 'polished_blackstone_wall')
    for x in (-3, 4):
        for y in range(1, 4):
            b.set(x, y, z, 'polished_blackstone_wall')
        b.set(x, 4, z, 'soul_lantern', hanging='false', waterlogged='false')


def arena(seed=77):
    rnd = random.Random(seed)
    b = ES.Build('arena')
    praca(b, rnd)
    for n in TEMAS:
        terreno_tema(b, rnd, n)
    borda(b, rnd)
    for n in TEMAS:
        portao(b, rnd, n)
    enfeites(b, rnd)
    volta(b)
    # cantos fixos: o centro da estrutura e o centro da praca, e Arena.java conta com isso
    for x, z in ((-META, -META), (META, META)):
        b.set(x, -FUNDO, z, 'air')
    CI.desviar(b)
    conferir(b)
    return b


def conferir(b):
    lados = [(min(p[i] for p in b.blocks), max(p[i] for p in b.blocks)) for i in range(3)]
    if lados[0] != (-META, META) or lados[2] != (-META, META) or lados[1][0] != -FUNDO:
        raise RuntimeError(f'arena fora do tamanho: {lados}')
    livre = lambda x, y, z: curto(b.get(x, y, z) or 'air') == 'air'
    ini = (0, 21)
    vistos, fila = {ini}, [ini]
    while fila:
        x, z = fila.pop()
        for i, j in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            q = (x + i, z + j)
            if q not in vistos and b.get(q[0], 0, q[1]) and livre(q[0], 1, q[1]) and livre(q[0], 2, q[1]):
                vistos.add(q); fila.append(q)
    for n, t in TEMAS.items():
        if mundo(t[0], 0, -4) not in vistos:
            raise RuntimeError(f'portao {n} sem acesso')
        if mundo(t[0], 0, 5) in vistos:
            raise RuntimeError(f'da para passar pelo portao {n} fechado')


# ================================================================== arquivos
def gerar(so_textos=False):
    A, D = 'assets/povosdomundo/', 'data/povosdomundo/'
    for povo in POVOS:
        gravar_png('pedra_runica_' + povo, runa(povo), {'interpolate': True, 'frametime': 24})
    gravar_png('pedra_juramento', juramento())
    gravar_png('pedra_pranto', pranto(), {'interpolate': True, 'frametime': 6})
    gravar_png('portal_povos', vortice(), {'frametime': 2})
    for n in TEMAS:
        gravar_png(f'selo_portao_{n}', selo(n, False)); gravar_png(f'selo_portao_{n}_marca', selo(n, True))
    cubo = lambda t: {'parent': 'minecraft:block/cube_all', 'textures': {'all': M + 'block/' + t}}
    saque = lambda i: {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': M + i}],
                                                             'conditions': [{'condition': 'minecraft:survives_explosion'}]}]}
    for i in ['pedra_runica_' + povo for povo in POVOS] + ['pedra_' + k for k in BASES]:
        gravar_json(A + f'blockstates/{i}.json', {'variants': {'': {'model': M + 'block/' + i}}})
        gravar_json(A + f'models/block/{i}.json', cubo(i))
        gravar_json(A + f'models/item/{i}.json', {'parent': M + 'block/' + i})
        gravar_json(D + f'loot_tables/blocks/{i}.json', saque(i))
    receita = lambda linhas, itens, sai: {'type': 'minecraft:crafting_shaped', 'category': 'building', 'pattern': linhas,
                                          'key': {k: {'item': v} for k, v in itens.items()}, 'result': {'item': M + sai}}
    gravar_json(D + 'recipes/pedra_juramento.json', receita(['DLD', 'LNL', 'DLD'], {'D': M + 'vintem', 'L': 'minecraft:lapis_block', 'N': 'minecraft:netherite_ingot'}, 'pedra_juramento'))
    gravar_json(D + 'recipes/pedra_pranto.json', receita(['OAP', 'ACA', 'PAO'], {'O': M + 'osso_maldito', 'P': M + 'lasca_prisma', 'A': 'minecraft:amethyst_shard', 'C': 'minecraft:crying_obsidian'}, 'pedra_pranto'))
    gravar_json('data/minecraft/tags/blocks/mineable/pickaxe.json', {'replace': False, 'values': [M + 'pedra_runica_' + p for p in POVOS] + [M + 'pedra_' + k for k in BASES] + [M + 'forja_povos']})
    variantes = {}
    for n in TEMAS:
        for m in (False, True):
            t = f'selo_portao_{n}' + ('_marca' if m else '')
            gravar_json(A + f'models/block/{t}.json', cubo(t))
            variantes[f'marca={str(m).lower()},numero={n}'] = {'model': M + 'block/' + t}
    gravar_json(A + 'blockstates/selo_portao.json', {'variants': variantes})
    face = {'texture': '#portal'}
    for eixo, de, ate, lados in (('x', [0, 0, 6], [16, 16, 10], ('north', 'south')), ('z', [6, 0, 0], [10, 16, 16], ('east', 'west'))):
        gravar_json(A + f'models/block/portal_povos_{eixo}.json', {
            'render_type': 'minecraft:translucent', 'textures': {'particle': M + 'block/portal_povos', 'portal': M + 'block/portal_povos'},
            'elements': [{'from': de, 'to': ate, 'faces': {l: dict(face, uv=[0, 0, 16, 16]) for l in lados}}]})
    gravar_json(A + 'blockstates/portal_povos.json', {'variants': {f'axis={e}': {'model': M + f'block/portal_povos_{e}'} for e in 'xz'}})
    gravar_json(D + 'dimension_type/arena.json', {
        'ultrawarm': False, 'natural': False, 'coordinate_scale': 1.0, 'has_skylight': False, 'has_ceiling': False, 'ambient_light': 0.35,
        'fixed_time': 18000, 'piglin_safe': False, 'bed_works': False, 'respawn_anchor_works': False, 'has_raids': False, 'logical_height': 256,
        'min_y': 0, 'height': 256, 'infiniburn': '#minecraft:infiniburn_end', 'effects': 'minecraft:the_end',
        'monster_spawn_light_level': 0, 'monster_spawn_block_light_limit': 0})
    gravar_json(D + 'dimension/arena.json', {'type': M + 'arena', 'generator': {'type': 'minecraft:flat', 'settings': {
        'biome': M + 'arena', 'features': False, 'lakes': False, 'layers': [], 'structure_overrides': []}}})
    gravar_json(D + 'worldgen/biome/arena.json', {
        'has_precipitation': False, 'temperature': 0.5, 'downfall': 0.5,
        'effects': {'sky_color': 0, 'fog_color': 0xA070E0, 'water_color': 4159204, 'water_fog_color': 329011,
                    'particle': {'options': {'type': 'minecraft:end_rod'}, 'probability': 0.0006}},
        'spawners': {}, 'spawn_costs': {}, 'carvers': {}, 'features': []})
    b = arena()
    b.write(os.path.join(RES, D, 'structures/arena.nbt'))
    return b


TEXTOS = {
    'pt_br': {**{f'block.povosdomundo.pedra_{k}': v[0] for k, v in BASES.items()}, **{f'tooltip.povosdomundo.pedra_{k}': v[2] for k, v in BASES.items()},
              **{f'block.povosdomundo.pedra_runica_{k}': f'Pedra Rúnica {v[2]}' for k, v in POVOS.items()},
              **{f'tooltip.povosdomundo.pedra_runica_{k}': 'Uma das oito marcas da moldura do portal.' for k in POVOS},
              'tooltip.povosdomundo.emblema_volta': 'Não se gasta: volta para você depois da receita.',
              'block.povosdomundo.portal_povos': 'Portal dos Povos', 'block.povosdomundo.selo_portao': 'Selo do Portão',
              'portal.povosdomundo.incompleta': 'Moldura incompleta: %s de 10 blocos no lugar', 'portal.povosdomundo.obstruida': 'Tire o que está no meio da moldura',
              'portal.povosdomundo.aceso': 'As oito marcas respondem. O portal está aberto.',
              'arena.povosdomundo.adormecido': 'O selo %s treme, mas quem dorme atrás dele ainda não acordou.',
              'arena.povosdomundo.trancado': 'O selo %s só responde a quem venceu o anterior.',
              'arena.povosdomundo.chamar': 'Encoste um Emblema no selo %s para acordar quem dorme atrás dele.',
              'arena.povosdomundo.ocupada': 'Já tem alguém acordado. Resolva isso primeiro.',
              'arena.povosdomundo.pacifico': 'No modo Pacífico ninguém acorda.',
              'arena.povosdomundo.acordou': '%s acordou!',
              'arena.povosdomundo.vencido': 'O selo %s se rendeu a você. O próximo está ouvindo.',
              'arena.povosdomundo.vencido_todos': 'O selo %s se rendeu a você. Não sobrou ninguém ouvindo: os cinco selos são seus.'},
    'en_us': {**{f'block.povosdomundo.pedra_{k}': v[1] for k, v in BASES.items()}, **{f'tooltip.povosdomundo.pedra_{k}': v[3] for k, v in BASES.items()},
              **{f'block.povosdomundo.pedra_runica_{k}': f'{v[3]} Runestone' for k, v in POVOS.items()},
              **{f'tooltip.povosdomundo.pedra_runica_{k}': 'One of the eight marks of the portal frame.' for k in POVOS},
              'tooltip.povosdomundo.emblema_volta': 'Never used up: you get it back after crafting.',
              'block.povosdomundo.portal_povos': 'Portal of the Peoples', 'block.povosdomundo.selo_portao': 'Gate Seal',
              'portal.povosdomundo.incompleta': 'Incomplete frame: %s of 10 blocks in place', 'portal.povosdomundo.obstruida': 'Clear the middle of the frame',
              'portal.povosdomundo.aceso': 'The eight marks answer. The portal is open.',
              'arena.povosdomundo.adormecido': 'Seal %s trembles, but whoever sleeps behind it has not woken yet.',
              'arena.povosdomundo.trancado': 'Seal %s only answers those who beat the one before.',
              'arena.povosdomundo.chamar': 'Touch seal %s with an Emblem to wake whoever sleeps behind it.',
              'arena.povosdomundo.ocupada': 'Someone is already awake. Deal with that first.',
              'arena.povosdomundo.pacifico': 'Nobody wakes in Peaceful mode.',
              'arena.povosdomundo.acordou': '%s has awoken!',
              'arena.povosdomundo.vencido': 'Seal %s has yielded to you. The next one is listening.',
              'arena.povosdomundo.vencido_todos': 'Seal %s has yielded to you. No one is left listening: all five seals are yours.'},
}


def textos():
    for lang, t in TEXTOS.items():
        p = os.path.join(RES, 'assets/povosdomundo/lang', lang + '.json')
        d = json.load(open(p, encoding='utf-8'))
        d.update(t)
        json.dump(d, open(p, 'w', encoding='utf-8'), indent=2, ensure_ascii=False)


if __name__ == '__main__':
    b = gerar()
    textos()
    print(len(b.blocks), 'blocos na arena')
