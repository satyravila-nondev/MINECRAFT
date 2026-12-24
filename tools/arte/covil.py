"""
Guardiao da Caverna: o bicho, o covil, o ninho, o Aegis, o queijo, a bussola do covil e os textos.
Chamado por gerar_arte.py.
"""
import json
import math
import os
import random

import numpy as np

import blocos_3d as BL
import estruturas as ES
import materiais as MT
import mobs as MB
import sprites_2d as S2
from arte_base import RAMPS
from forja import ASSETS, DATA, gravar, salvar
from rustico import envelhecer

C = MB.C
MOD = 'povosdomundo:'


# ------------------------------------------------------------------ bicho
def guardiao_caverna():
    """Fera corcunda de couro cor de pedra: queixo enorme com presas, chifres largos de touro, couraca com fileiras de espinhos, bracos ate o chao e rabo curto."""
    olhos = (["..............", "..............", ".BBB......BBB.", ".BEEB....BEEB.", "..BEOB..BOEB..", "...BB....BB...", "..............", "..............", ".............."], {'E': ('flame', 3), 'O': ('flame', 1), 'B': ('breu', 0)})
    dobras = (["......................", "..DDDDDD......DDDDDD..", "........DDDDDD........", "......................", "......................", "...DDDDD......DDDDD...", "........DDDDDD........",
               "......................", "......................", "....DDDD......DDDD....", "........DDDDDD........", "......................"], {'D': ('couropedra', 1)})
    ventre = (["................", ".DDDDDDDDDDDDDD.", "................", "................", "..DDDDDDDDDDDD..", "................", "................", "...DDDDDDDDDD..."], {'D': ('ventrepedra', 1)})
    risco = (["..D.......", "...D......", "...D...D..", "..D...D...", "......DD..", ".D......D.", "..D......."], {'D': ('couropedra', 0)})
    espinho = lambda part, nome, x, y, z, alto, rx=-.5, rz=0.0: [
        C(part, f'{nome}_base', (-1.5, -alto * .55, -1.5), (3, max(2, round(alto * .6)), 3), 'casca', pose=(x, y, z, rx, 0, rz)),
        C(part, f'{nome}_ponta', (-1, -alto, -1), (2, max(2, round(alto * .5)), 2), 'bone', pose=(x, y, z, rx, 0, rz))]
    cubes = [
        # tronco curvado, couraca em telhas e barriga clara
        C('body', 'torso', (-12, -10, -8), (24, 15, 16), 'pele', face={'south': dobras}),
        C('body', 'corcova', (-10, -15, -4), (20, 7, 14), 'casca'),
        C('body', 'pescoco', (-8, -11, -11), (16, 9, 5), 'pele'),
        C('body', 'telha_1', (-11, -2, 0), (22, 3, 9), 'casca', pose=(0, -14, -6, .3, 0, 0)),
        C('body', 'telha_2', (-11.5, -2, 0), (23, 3, 9), 'casca', pose=(0, -14, 2, -.25, 0, 0)),
        C('body', 'telha_3', (-11, 0, -2), (22, 9, 3), 'casca', pose=(0, -11, 9, .2, 0, 0)),
        C('body', 'telha_4', (-9.5, 0, -2), (19, 9, 3), 'casca', pose=(0, -3, 9, .1, 0, 0)),
        C('body', 'barriga', (-9, 4, -7), (18, 8, 14), 'claro', face={'south': ventre}),
        C('body', 'quadril', (-9.5, 10, -5), (19, 5, 12), 'pele'),
        # rabo curto e grosso
        C('body', 'rabo_1', (-4, -3, 0), (8, 6, 8), 'pele', pose=(0, 11, 5, -.45, 0, 0)),
        C('body', 'rabo_2', (-2.5, -2, 0), (5, 4, 8), 'casca', pose=(0, 14, 11.5, -.3, 0, 0)),
        # cabeca baixa: testa pesada, focinho curto, queixo maior que o resto
        C('head', 'cranio', (-7, -7, -8), (14, 9, 11), 'pele', face={'south': olhos}),
        C('head', 'testa', (-8, -3, -1.5), (16, 4, 9), 'casca', pose=(0, -7, -7.5, .12, 0, 0)),
        C('head', 'crista', (-2, -10.5, -8), (4, 3, 9), 'casca'),
        C('head', 'focinho', (-5, -1.5, -11), (10, 3, 4), 'pele', face={'south': (["..........", "..NN..NN..", ".........."], {'N': ('breu', 0)})}),
        C('head', 'goela', (-7, 0, -10), (14, 3, 10), 'carne'),
        C('head', 'queixo', (-9, 2, -13), (18, 5, 14), 'pele', face={'south': (["..................", "...D....DD....D...", "..D......D.....D..", "..................", ".................."], {'D': ('couropedra', 1)})}),
        C('head', 'queixo_placa', (-7, 6, -13.5), (14, 3, 11), 'casca'),
        C('head', 'bochecha_1', (-9, -2, -6), (3, 5, 7), 'pele'), C('head', 'bochecha_2', (6, -2, -6), (3, 5, 7), 'pele'),
        C('head', 'presa_1', (-1, -6, -1), (2, 7, 2), 'bone', pose=(-7.5, 2.5, -12, .12, 0, 0)), C('head', 'presa_2', (-1, -6, -1), (2, 7, 2), 'bone', pose=(7.5, 2.5, -12, .12, 0, 0)),
        # bracos compridos, ombro coberto e antebraco de clava
        C('right_arm', 'ombro', (-8, -4, -6), (9, 12, 11), 'pele', face={'south': risco, 'west': risco}),
        C('right_arm', 'ombreira', (-10, -3, -7), (11, 5, 13), 'casca', pose=(0, -4, 0, 0, 0, -.12)),
        C('right_arm', 'ombreira_2', (-9.5, 0, -6.5), (3, 7, 12), 'casca', pose=(0, 0, 0, 0, 0, .1)),
        C('right_arm', 'antebraco', (-9, 7, -7), (10, 14, 11), 'pele', face={'south': risco, 'west': risco}),
        C('right_arm', 'guarda', (-10.5, 8, -6), (3, 11, 9), 'casca'),
        C('right_arm', 'mao', (-9.5, 20, -8), (11, 6, 11), 'casca'),
        C('right_arm', 'dedao', (0, 20, -9), (3, 5, 4), 'casca'),
        # pernas curtas
        C('right_leg', 'coxa', (-5, -2, -5), (9, 9, 10), 'pele', face={'south': risco}),
        C('right_leg', 'joelho', (-5.5, 1, -6), (10, 4, 3), 'casca'),
        C('right_leg', 'pe', (-5.5, 7, -8), (10, 5, 12), 'casca'),
    ]
    cubes += [C('head', f'dente_{i}', (x, -1 + (abs(x) < 2) * .4, -12.8), (1, 3, 1), 'bone') for i, x in enumerate((-5.4, -3.4, -1.4, .6, 2.6, 4.4))]
    cubes += [C('head', f'dente_cima_{i}', (x, .3, -10.8), (1, 2, 1), 'bone') for i, x in enumerate((-4.4, -2.4, 1.4, 3.4))]
    cubes += [C('head', f'barba_{i}', (x - 1, 0, -1), (2, a, 2), 'casca', pose=(x, 8.5, -10, .35, 0, 0)) for i, (x, a) in enumerate(((-4.5, 3), (0, 5), (4.5, 3)))]
    # chifres: saem de lado, abrem e viram para a frente e para cima
    chifre = [C('head', 'chifre_dir_1', (-6, -2.5, -2.5), (7, 5, 5), 'casca', pose=(-7, -5, -3, 0, 0, .15)),
              C('head', 'chifre_dir_2', (-10, -2, -2), (11, 4, 4), 'bone', pose=(-12.5, -5.8, -3, 0, 0, .25)),
              C('head', 'chifre_dir_3', (-2, -8, -2), (4, 9, 4), 'bone', pose=(-21.5, -7.5, -3, .4, 0, 0)),
              C('head', 'chifre_dir_4', (-1.5, -7, -1.5), (3, 8, 3), 'bone', pose=(-21.3, -14, -6, .15, 0, 0)),
              C('head', 'chifre_dir_5', (-1, -4, -1), (2, 5, 2), 'bone', pose=(-20.8, -20, -7, 0, 0, .35))]
    cubes += chifre + [mirror_ for mirror_ in (MB.mirrored(c, 'head') for c in chifre)]
    for i, (x, y, z, a) in enumerate(((0, -16, -1, 9), (0, -15, 6, 10), (0, -8, 11, 8), (0, 0, 11, 6))):       # fileira do meio, a maior
        cubes += espinho('body', f'espinho_meio_{i}', x, y, z, a, (-.35, -.7, -1.2, -1.4)[i])
    for i, (x, y, z, a) in enumerate(((7, -15, 0, 6), (7.5, -13.5, 7, 7), (7, -6, 11, 5))):
        for s in (-1, 1):
            cubes += espinho('body', f'espinho_{"de"[s > 0]}_{i}', x * s, y, z, a, (-.35, -.7, -1.2)[i])
    cubes += espinho('body', 'espinho_rabo', 0, 12, 14, 5, -.7)
    cubes += espinho('right_arm', 'espinho_ombro_1', -7, -6, -2, 7, 0, -.4) + espinho('right_arm', 'espinho_ombro_2', -3, -6.5, 3, 6, -.5)
    cubes += espinho('right_arm', 'espinho_braco', -10, 11, 0, 5, 0, -1.3)
    cubes += [C('right_arm', f'garra_{i}', (-1, 0, -1.5), (2, 5, 3), 'bone', pose=(-7.5 + i * 3.4, 24, -8, -.7, 0, 0)) for i in range(3)]
    cubes += [C('right_leg', f'unha_{i}', (-4.5 + i * 3.2, 9, -10), (2, 3, 3), 'bone') for i in range(3)]
    cubes += [MB.mirrored(c, 'left_arm') for c in cubes if c.part == 'right_arm']
    cubes += [MB.mirrored(c, 'left_leg') for c in cubes if c.part == 'right_leg']
    piv = {'head': (0, -7, -10), 'body': (0, 0, 0), 'right_arm': (-13, -6, -1), 'left_arm': (13, -6, -1), 'right_leg': (-7, 12, 1), 'left_leg': (7, 12, 1)}
    return MB.Mob('guardiao_caverna', 'guardiaoCaverna', piv, cubes, [dict(pele='couropedra', casca='couraca', claro='ventrepedra', bone='bone', carne='rubra')], scale=(1.25, 1.25, 1.25), hitbox=(2.4, 3.6), folha=256)


# ------------------------------------------------------------------ ninho
def ninho():
    """Cinco modelos: da cinza fria ate a brasa cheia."""
    for brasa in range(5):
        nucleo = ('breu', 'ferrugem', 'rubra', 'flame', 'flame')[brasa]
        uv = BL.folha(f'ninho_guardiao_{brasa}_detalhe', dict(pedra='breu', casca='ferrugem', osso='bone', nucleo=nucleo, racha='flame' if brasa > 1 else 'breu', carne='rubra'))
        b = BL.Bloco(f'ninho_guardiao_{brasa}', uv, {'particle': BL.P + f'ninho_guardiao_{brasa}_detalhe'})
        rnd = random.Random(8)
        b.caixa([-4, 0, -4], [20, 2, 20], 'pedra')
        for i in range(12):                                             # borda de pedras tortas
            a = math.pi * 2 * i / 12
            x, z, h, s = 8 + math.cos(a) * 10, 8 + math.sin(a) * 10, rnd.uniform(5, 9), rnd.uniform(2.4, 3.6)
            b.caixa([x - s, 0, z - s], [x + s, h, z + s], 'pedra' if i % 3 else 'casca', ('y', rnd.choice((-22.5, 0, 22.5))))
        for i in range(8):                                              # costelas em volta
            a = math.pi * 2 * (i + .5) / 8
            x, z, h = 8 + math.cos(a) * 12.5, 8 + math.sin(a) * 12.5, rnd.uniform(9, 16)
            eixo, giro = ('z', 22.5 if math.cos(a) > 0 else -22.5) if abs(math.cos(a)) > abs(math.sin(a)) else ('x', -22.5 if math.sin(a) > 0 else 22.5)
            b.caixa([x - 1, 1, z - 1], [x + 1, h, z + 1], 'osso', (eixo, giro))
        b.caixa([1, 1, 1], [15, 4.4, 15], 'carne')
        b.caixa([2.5, 3.6, 2.5], [13.5, 5.4 + brasa * .5, 13.5], 'nucleo', brilha=brasa > 1)
        b.caixa([5, 4, 5], [11, 6.4 + brasa * .7, 11], 'nucleo', ('y', 45), brilha=brasa > 0)
        for x, z, w, d in ((-3, 7, 6, 1), (13, 9, 6, 1), (6, -3, 1, 6), (10, 13, 1, 6)):
            b.caixa([x, 1.5, z], [x + w, 2.3, z + d], 'racha', brilha=brasa > 1)
        b.gravar()
    gravar(os.path.join(ASSETS, 'blockstates/ninho_guardiao.json'), {'variants': {f'brasa={i}': {'model': f'{BL.P}ninho_guardiao_{i}'} for i in range(5)}})
    gravar(os.path.join(ASSETS, 'models/item/ninho_guardiao.json'), {'parent': BL.P + 'ninho_guardiao_4', 'display': {'gui': {'rotation': [30, 225, 0], 'scale': [.4, .4, .4]}}})


# ------------------------------------------------------------------ itens
def aegis():
    """Escudo de ouro velho com uma gema acesa, 32x32."""
    im = np.zeros((32, 32, 4))
    ouro, aco, gema = RAMPS['gold'], RAMPS['dsteel'], RAMPS['flame']
    for y in range(32):
        for x in range(32):
            dx, dy = (x - 15.5) / 12.5, (y - 14) / 13.5
            meia = 1.0 if dy < .1 else max(0.0, 1 - ((dy - .1) / 1.05) ** 1.7)
            topo = -.86 + .16 * abs(math.cos(dx * math.pi * 1.0))
            if abs(dx) > meia or dy < topo or dy > 1.18:
                continue
            borda = min(meia - abs(dx), dy - topo, (1.18 - dy) * .8)
            claro = -dx * .5 - dy * .6
            if borda < .17:
                v, rampa = 3 + claro * 2.2, ouro
            elif borda < .25:
                v, rampa = 0, aco
            else:
                v, rampa = 2.4 + claro * 1.8 + (.8 if abs(dx) < .07 or abs(dy + .1) < .06 else 0), aco if (abs(dx) + abs(dy + .1)) > .62 else ouro
            d = math.hypot(dx, (dy + .1) * 1.05)
            if d < .3:
                v, rampa = (0 if d > .24 else 3.6 - d * 9 + claro), (ouro if d > .24 else gema)
            im[y, x] = (*rampa[int(np.clip(round(v), 0, len(rampa) - 1))][:3], 255)
    im = envelhecer(im, 1201, escala=1, tom=1.0, rachas=1.1, contraste=0.6)
    return MT._contorno(im)


def queijo():
    """Fatia grossa com furos e casca escura."""
    im = np.zeros((32, 32, 4))
    pal = [np.array([int(c[i:i + 2], 16) for i in (0, 2, 4)]) for c in ('6E4310', 'A8701C', 'D59A2C', 'F0BE48', 'FBDD80')]
    for y in range(32):
        for x in range(32):
            cima = 13 - (x - 3) * .28 + (0 if x < 16 else (x - 16) * .1)
            if not 3 <= x <= 28 or y < cima - 4 * (1 - abs(x - 15) / 14) or y > 26 - (x - 3) * .06:
                continue
            if y < cima:
                v = 4 if (x + y) % 7 else 3
            else:
                v = 2.6 - (y - cima) * .06 + (x < 5) * -1.2 + (y > 24) * -1.4
            im[y, x] = (*pal[int(np.clip(round(v), 0, 4))], 255)
    for cx, cy, r in ((9, 17, 2.4), (17, 21, 2.9), (23, 15, 2.1), (13, 23.5, 1.3), (25, 21, 1.4), (16, 14.5, 1.2)):
        for y in range(32):
            for x in range(32):
                d = math.hypot(x - cx, y - cy)
                if d < r and im[y, x, 3]:
                    im[y, x, :3] = pal[0] if (x - cx) + (y - cy) < 0 else pal[1]
    im = envelhecer(im, 1202, escala=1, tom=0.98, rachas=0.5, contraste=0.5)
    return MT._contorno(im)


def itens():
    for nome, im in (('aegis', aegis()), ('queijo_guardiao', queijo())):
        salvar(im, 'item', nome + '.png')
        gravar(os.path.join(ASSETS, f'models/item/{nome}.json'), {'parent': 'item/generated', 'textures': {'layer0': f'{MOD}item/{nome}'}})
    MT.CAIXA['covil'] = ('breu', 'flame')
    salvar(MT.caixa('covil', 8), 'item', 'bussola_covil.png')
    camadas = lambda n: {'parent': 'item/generated', 'textures': {'layer0': MOD + 'item/bussola_covil', 'layer1': f'{MOD}item/bussola_agulha_{n:02d}'}}
    raiz, N = camadas(0), MT.ANGULOS
    raiz['overrides'] = [{'predicate': {'angle': 0.0}, 'model': MOD + 'item/bussola_covil'}] + [{'predicate': {'angle': (n - 0.5) / N}, 'model': f'{MOD}item/bussola_covil_{n:02d}'} for n in range(1, N)] \
        + [{'predicate': {'angle': (N - 0.5) / N}, 'model': MOD + 'item/bussola_covil'}]
    gravar(os.path.join(ASSETS, 'models/item/bussola_covil.json'), raiz)
    for n in range(1, N):
        gravar(os.path.join(ASSETS, f'models/item/bussola_covil_{n:02d}.json'), camadas(n))
    gravar(os.path.join(ASSETS, 'models/item/ovo_guardiao_caverna.json'), {'parent': 'minecraft:item/template_spawn_egg'})
    gravar(os.path.join(DATA, 'recipes/bussola_covil.json'), {'type': 'minecraft:crafting_shaped', 'category': 'misc', 'pattern': ['LML', 'MCM', 'LML'], 'key': {
        'L': {'item': MOD + 'lingote_runico'}, 'M': {'item': 'minecraft:magma_block'}, 'C': {'item': 'minecraft:compass'}}, 'result': {'item': MOD + 'bussola_covil'}})


# ------------------------------------------------------------------ covil
LADO, MEIO, CHAO = 49, 24, 3
PEDRAS = [('deepslate', 5), ('cobbled_deepslate', 3), ('basalt', 3), ('blackstone', 4), ('smooth_basalt', 2)]


def covil(seed=4242):
    """Uma gruta redonda de teto alto, com quatro tuneis, rachaduras de magma saindo do ninho e ossos de quem ja tentou."""
    rnd = random.Random(seed)
    b = ES.Build('covil_guardiao')
    fases = [(rnd.uniform(0, 6.28), rnd.randint(2, 7), rnd.uniform(.5, 1.5)) for _ in range(6)]

    def raio(a, y):
        r = 17.5 + sum(f * math.sin(n * a + p + y * .23) for p, n, f in fases) * .55
        alto = (y - CHAO) / 15.5
        return r * math.sqrt(max(0.0, 1 - alto ** 2.4)) if y >= CHAO else 0

    vazio = set()
    for x in range(LADO):
        for z in range(LADO):
            dx, dz = x - MEIO, z - MEIO
            d, a = math.hypot(dx, dz), math.atan2(dz, dx)
            for y in range(CHAO, 21):
                if d < raio(a, y):
                    vazio.add((x, y, z))
    for lado, (ux, uz) in enumerate(((1, 0), (-1, 0), (0, 1), (0, -1))):       # tuneis, um pouco tortos
        torto = rnd.uniform(0, 6.28)
        for i in range(12, MEIO + 1):
            desvio = math.sin(i * .35 + torto) * 2.2
            for w in range(-3, 4):
                for y in range(CHAO, CHAO + 6):
                    if (w / 3.3) ** 2 + ((y - CHAO - 1.5) / 4.4) ** 2 < 1.0 + rnd.uniform(-.12, .12):
                        s = round(desvio) + w
                        x, z = MEIO + ux * i + abs(uz) * s, MEIO + uz * i + abs(ux) * s
                        if 0 <= x < LADO and 0 <= z < LADO:
                            vazio.add((x, y, z))
    pedra = lambda: rnd.choices([p for p, _ in PEDRAS], [q for _, q in PEDRAS])[0]
    for (x, y, z) in vazio:                                                    # casca de 2 blocos: agua e lava ficam de fora
        for i in range(-2, 3):
            for j in range(-2, 3):
                for k in range(-2, 3):
                    q = (x + i, y + j, z + k)
                    if abs(i) + abs(j) + abs(k) <= 3 and q not in vazio and q not in b.blocks and 0 <= q[0] < LADO and 0 <= q[2] < LADO:
                        p = pedra()
                        b.set(*q, p, **({'axis': 'y'} if p in ('deepslate', 'basalt') else {}))
    for q in vazio:
        b.set(*q, 'air')
    chao = lambda x, z: (x, CHAO, z) in vazio

    # chao: cinza, e rachaduras de magma que saem do ninho
    for x in range(LADO):
        for z in range(LADO):
            if chao(x, z):
                b.set(x, CHAO - 1, z, rnd.choices(['blackstone', 'gravel', 'tuff', 'cobbled_deepslate', 'soul_soil', 'coarse_dirt'], [6, 2, 3, 4, 1, 1])[0])
    for i in range(7):
        a = math.pi * 2 * i / 7 + rnd.uniform(-.25, .25)
        x, z = MEIO + math.cos(a) * 3, MEIO + math.sin(a) * 3
        for passo in range(rnd.randint(9, 14)):
            if chao(round(x), round(z)):
                b.set(round(x), CHAO - 1, round(z), 'magma_block' if passo % 4 else 'shroomlight')
            a += rnd.uniform(-.45, .45)
            x += math.cos(a); z += math.sin(a)
    # paredes: veios acesos e cristais de pedra
    paredes = [q for q in b.blocks if q not in vazio and any((q[0] + i, q[1], q[2] + k) in vazio for i, k in ((1, 0), (-1, 0), (0, 1), (0, -1))) and q[1] > CHAO]
    for _ in range(9):
        x, y, z = rnd.choice(paredes)
        for _ in range(rnd.randint(4, 9)):
            if (x, y, z) in b.blocks and (x, y, z) not in vazio:
                b.set(x, y, z, rnd.choice(['magma_block', 'magma_block', 'shroomlight']))
            y += rnd.choice((-1, 1, 1)); x += rnd.choice((-1, 0, 0, 1)); z += rnd.choice((-1, 0, 0, 1))
    # teto: estalactites grossas de basalto e finas de espeleotema
    for _ in range(46):
        x, z = rnd.randrange(LADO), rnd.randrange(LADO)
        ys = [y for y in range(CHAO + 7, 21) if (x, y, z) in vazio]
        if not ys or math.hypot(x - MEIO, z - MEIO) > 17:
            continue
        topo = max(ys)
        if rnd.random() < .5:
            for i in range(rnd.randint(2, 5)):
                if topo - i > CHAO + 6:
                    b.set(x, topo - i, z, 'polished_basalt' if i % 3 else 'basalt', axis='y')
                    if i == 0:
                        for i2, k2 in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                            if (x + i2, topo, z + k2) in vazio:
                                b.set(x + i2, topo, z + k2, 'basalt', axis='y')
        else:
            b.set(x, topo + 1, z, 'dripstone_block')
            n = rnd.randint(1, 3)
            for i in range(n):
                esp = 'tip' if i == n - 1 else 'frustum' if i == n - 2 else 'base'
                b.set(x, topo - i, z, 'pointed_dripstone', thickness=esp, vertical_direction='down', waterlogged=False)
    # caixas toracicas de bichos grandes
    for ang, comp in ((.7, 4), (2.6, 5), (4.4, 4)):
        cx, cz = round(MEIO + math.cos(ang) * 11.5), round(MEIO + math.sin(ang) * 11.5)
        for i in range(comp):
            for lado in (-2, 2):
                alto = rnd.choice((2, 3, 3, 4)) if 0 < i < comp - 1 else 2       # costelas finas, quebradas em alturas diferentes
                for y in range(alto):
                    if (cx + i * 2 - comp, CHAO + y, cz + lado) in vazio:
                        b.set(cx + i * 2 - comp, CHAO + y, cz + lado, 'diorite_wall')
        for i in range(comp * 2 - 1):
            if (cx + i - comp, CHAO, cz) in vazio:
                b.set(cx + i - comp, CHAO, cz, 'bone_block', axis='x')
        if (cx + comp, CHAO, cz) in vazio:
            b.set(cx + comp, CHAO, cz, 'skeleton_skull', rotation=rnd.randrange(16))
    # restos de quem tentou: baus encostados na parede, teias e caveiras
    borda = [q for q in vazio if q[1] == CHAO and 13 < math.hypot(q[0] - MEIO, q[2] - MEIO) < 18 and b.get(*q) == 'minecraft:air'
             and sum((q[0] + i, CHAO, q[2] + k) not in vazio for i, k in ((1, 0), (-1, 0), (0, 1), (0, -1))) == 1]
    rnd.shuffle(borda)
    for q in borda[:3]:
        i, k = next((i, k) for i, k in ((1, 0), (-1, 0), (0, 1), (0, -1)) if (q[0] + i, CHAO, q[2] + k) not in vazio)
        b.set(*q, 'chest', nbt=ES.chest_loot('minecraft:chests/ancient_city'), facing={(1, 0): 'west', (-1, 0): 'east', (0, 1): 'north', (0, -1): 'south'}[(i, k)], type='single', waterlogged=False)
    for q in borda[3:12]:
        b.set(*q, *(('cobweb',) if rnd.random() < .5 else ('skeleton_skull',)), **({} if b.get(*q) == 'x' else {}))
    # o ninho, num monte de pedra
    for x in range(-4, 5):
        for z in range(-4, 5):
            d = math.hypot(x, z)
            if d < 4.3:
                b.set(MEIO + x, CHAO - 1, MEIO + z, 'magma_block' if 2.6 < d and rnd.random() < .3 else 'blackstone')
            if d < 2.6:
                b.set(MEIO + x, CHAO, MEIO + z, 'polished_blackstone' if d < 1.6 else rnd.choice(['blackstone', 'polished_blackstone_bricks', 'basalt']))
    b.set(MEIO, CHAO + 1, MEIO, MOD + 'ninho_guardiao', brasa=4)
    return b


def mundo():
    b = covil()
    b.write(os.path.join(DATA, 'structures/covil/covil_guardiao.nbt'))
    ES.worldgen_race(DATA, 'covil', ['covil/covil_guardiao'], ['#minecraft:is_overworld'], 60271815, structure='covil_guardiao', pool='covil/covil', spacing=64, separation=36, adaptation='none')
    p = os.path.join(DATA, 'worldgen/structure/covil_guardiao.json')
    e = json.load(open(p))
    del e['project_start_to_heightmap']
    e.update(step='underground_structures', start_height={'type': 'minecraft:uniform', 'min_inclusive': {'absolute': -52}, 'max_inclusive': {'absolute': -34}},
             spawn_overrides={c: {'bounding_box': 'full', 'spawns': []} for c in ('monster', 'ambient', 'underground_water_creature')})
    gravar(p, e)
    return b


# ------------------------------------------------------------------ textos
V = 'covil.povosdomundo.'
TEXTOS = {
    'pt_br': {
        V + 'covil': 'Covil do Guardião', V + 'covil.sub': 'Tem alguém respirando aqui', V + 'renasce': 'O Guardião renasce em %s', V + 'pronto': 'O ninho está fervendo.',
        V + 'caiu': 'O Guardião da Caverna caiu. Ele renasce em %s de mundo aberto, e volta mais forte.', V + 'voltou': 'O Guardião da Caverna renasceu no covil em %s, %s, %s.', V + 'voltou.curto': 'O Guardião da Caverna renasceu!',
        V + 'bussola.nada': 'A agulha gira à toa. Nenhum covil por perto.', V + 'bussola.achou': 'Covil a %s blocos, na altura %s.', V + 'bussola.aponta': 'Covil na altura %s',
        'block.povosdomundo.ninho_guardiao': 'Ninho do Guardião', 'tooltip.povosdomundo.ninho_guardiao': 'O Guardião sai daqui quando alguém chega perto.',
        'item.povosdomundo.aegis': 'Aegis', 'tooltip.povosdomundo.aegis': 'Na mão, segura a morte uma vez, como o Totem da Imortalidade.',
        'item.povosdomundo.queijo_guardiao': 'Queijo do Guardião', 'tooltip.povosdomundo.queijo_guardiao': 'Uma mordida devolve a vida inteira.',
        'item.povosdomundo.bussola_covil': 'Bússola do Covil', 'tooltip.povosdomundo.bussola_covil': 'Botão direito: acha o covil mais próximo e a altura dele.',
    },
    'en_us': {
        V + 'covil': "Guardian's Lair", V + 'covil.sub': 'Something is breathing in here', V + 'renasce': 'The Guardian returns in %s', V + 'pronto': 'The nest is boiling.',
        V + 'caiu': 'The Cave Guardian has fallen. It returns after %s of open world, and stronger.', V + 'voltou': 'The Cave Guardian has returned to the lair at %s, %s, %s.', V + 'voltou.curto': 'The Cave Guardian has returned!',
        V + 'bussola.nada': 'The needle spins aimlessly. No lair nearby.', V + 'bussola.achou': 'Lair %s blocks away, at height %s.', V + 'bussola.aponta': 'Lair at height %s',
        'block.povosdomundo.ninho_guardiao': "Guardian's Nest", 'tooltip.povosdomundo.ninho_guardiao': 'The Guardian rises from here when someone comes close.',
        'item.povosdomundo.aegis': 'Aegis', 'tooltip.povosdomundo.aegis': 'In hand, it holds back death once, like the Totem of Undying.',
        'item.povosdomundo.queijo_guardiao': "Guardian's Cheese", 'tooltip.povosdomundo.queijo_guardiao': 'One bite restores all your health.',
        'item.povosdomundo.bussola_covil': 'Lair Compass', 'tooltip.povosdomundo.bussola_covil': 'Right-click: finds the nearest lair and its height.',
    },
}


def gerar():
    ninho()
    itens()
    b = mundo()
    for lang, t in TEXTOS.items():
        p = os.path.join(ASSETS, 'lang', lang + '.json')
        d = json.load(open(p, encoding='utf-8'))
        d.update(t)
        json.dump(d, open(p, 'w', encoding='utf-8'), ensure_ascii=False, indent=2)
    return b
