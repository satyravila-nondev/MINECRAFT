"""
Lendas da mata: o Curupira, o Boitata, os itens que vem deles e os textos.
Chamado por gerar_arte.py.
"""
import json
import math
import os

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


# ------------------------------------------------------------------ bichos
def curupira():
    """Menino velho como a mata: pele de casca, cabelo de fogo em pe, dentes verdes, pintura vermelha e os pes virados para tras."""
    rosto = (["..........", ".BBB..BBB.", ".BEEB.BEEB", ".BEOB.BOEB", "..BB...BB.", "R........R", "RR.BBBB.RR", "..BVBVBV..", "...BBBB..."],
             {'E': ('flame', 3), 'O': ('flame', 1), 'B': ('breu', 0), 'R': ('rubra', 3), 'V': ('musgo', 5)})
    peito = (["..R....R..", ".R..RR..R.", "...R..R...", ".R..RR..R.", "..R....R..", "...R..R..."], {'R': ('rubra', 3)})
    faixa = (["RRR", "...", "RRR", "...", "R.R"], {'R': ('rubra', 3)})
    cubes = [
        C('body', 'torso', (-4, 0, -2.5), (8, 7, 5), 'pele', face={'south': peito}),
        C('body', 'barriga', (-3.5, 6, -2.8), (7, 4, 5), 'pele'),
        C('body', 'corcova', (-3, -1, 0), (6, 4, 3), 'casca'),
        C('body', 'colar', (-4.5, -.6, -3), (9, 1, 6), 'cipo'),
        C('body', 'dente_1', (-2.5, .4, -3.6), (1, 2, 1), 'osso'), C('body', 'dente_2', (-.5, .4, -3.8), (1, 3, 1), 'osso'), C('body', 'dente_3', (1.5, .4, -3.6), (1, 2, 1), 'osso'),
        C('body', 'cinto', (-4, 9, -3.2), (8, 1, 6), 'cipo'),
        C('body', 'tanga_1', (-3.8, 9.6, -3.4), (4, 5, 1), 'folha', pose=(0, 0, 0, -.08, 0, 0)), C('body', 'tanga_2', (-.4, 9.6, -3.6), (4, 6, 1), 'folha', pose=(0, 0, 0, -.04, 0, 0)),
        C('body', 'tanga_3', (-3.6, 9.6, 2.3), (7, 5, 1), 'folha', pose=(0, 0, 0, .06, 0, 0)),
        C('head', 'cranio', (-5, -8, -4.5), (10, 9, 8), 'pele', face={'south': rosto}),
        C('head', 'sobrancelha', (-5, -7.4, -5.3), (10, 2, 2), 'casca'),
        C('head', 'nariz', (-1, -4, -6), (2, 2, 2), 'pele'),
        C('head', 'queixo', (-3, .3, -4.8), (6, 2, 5), 'casca'),
        C('head', 'orelha_dir', (-6, -2, -.5), (6, 3, 1), 'pele', pose=(-4.5, -3.5, 0, 0, 0, .35)),
        C('head', 'orelha_dir_ponta', (-9, -1.4, -.5), (3, 2, 1), 'pele', pose=(-4.5, -3.5, 0, 0, 0, .35)),
        # cabelo: brasa embaixo, labaredas em pe
        C('head', 'brasa', (-5.4, -9.4, -4.8), (11, 3, 9), 'brasa'),
        C('head', 'brasa_tras', (-5, -7, 2.6), (10, 7, 2), 'brasa'),
        C('right_arm', 'braco', (-2.5, -1, -1.5), (3, 7, 3), 'pele', face={f: faixa for f in ('south', 'west', 'north')}),
        C('right_arm', 'antebraco', (-3, 5, -2), (4, 6, 4), 'pele'),
        C('right_arm', 'pulseira', (-3.4, 6, -2.4), (5, 1, 5), 'cipo'),
        C('right_arm', 'mao', (-3, 11, -2), (4, 3, 4), 'casca'),
        C('right_leg', 'coxa', (-2, 0, -2), (4, 6, 4), 'pele'),
        C('right_leg', 'canela', (-1.5, 5, -1.5), (3, 4, 3), 'pele', face={f: faixa for f in ('south', 'west')}),
        # o calcanhar na frente, os dedos para tras
        C('right_leg', 'pe', (-2.5, 8, -2), (5, 2, 8), 'casca'),
        C('right_leg', 'dedo_1', (-2.6, 8.4, 6), (2, 2, 2), 'pele'), C('right_leg', 'dedo_2', (-.3, 8.6, 6), (1, 1, 2), 'pele'), C('right_leg', 'dedo_3', (1.2, 8.6, 5.6), (1, 1, 2), 'pele'),
    ]
    for i, (x, y, z, w, h, a, eixo) in enumerate(((0, -8.6, -3, 4, 8, .1, 'x'), (-3.4, -8.6, -2, 3, 7, -.3, 'z'), (3.4, -8.6, -2, 3, 7, .3, 'z'), (-1.6, -8.8, 1, 4, 10, -.35, 'x'), (2, -8.8, 1.5, 3, 9, -.45, 'x'),
                                                   (-3.6, -7.6, 3, 3, 7, -.9, 'x'), (3, -7.4, 3.2, 3, 7, -1.0, 'x'), (0, -6, 3.6, 4, 7, -1.3, 'x'))):
        giro = (a, 0, 0) if eixo == 'x' else (0, 0, a)
        cubes.append(C('head', f'labareda_{i}', (-w / 2, -h * .62, -w / 2), (w, round(h * .7), w), 'fogo', pose=(x, y, z, *giro)))
        cubes.append(C('head', f'ponta_{i}', (-w / 2 + 1, -h - 1, -w / 2 + 1), (max(1, w - 2), round(h * .6), max(1, w - 2)), 'fogo', pose=(x, y, z, *giro)))
    cubes += [C('right_arm', f'garra_{i}', (-2.8 + i * 1.4, 13.4, -2.2), (1, 2, 1), 'osso') for i in range(3)]
    cubes += [MB.mirrored(c, 'head') for c in cubes if c.name.startswith('orelha_dir')]
    cubes += [MB.mirrored(c, 'left_arm') for c in cubes if c.part == 'right_arm'] + [MB.mirrored(c, 'left_leg') for c in cubes if c.part == 'right_leg']
    piv = {'head': (0, 4, -1), 'body': (0, 4, 0), 'right_arm': (-4.5, 5.5, 0), 'left_arm': (4.5, 5.5, 0), 'right_leg': (-2.2, 14, 0), 'left_leg': (2.2, 14, 0)}
    return MB.Mob('curupira', 'curupira', piv, cubes, [dict(pele='cervomato', casca='cascobicho', folha='musgo', cipo='hoodgreen', osso='bone', brasa='asafogo', fogo='flame')], scale=(.95, .95, .95), hitbox=(.8, 1.7))


def boitata():
    """Cobra de fogo: brasa viva por dentro, placas pretas rachadas por fora, crina de labaredas e olhos enormes. O corpo e a cauda se repetem no desenho (BoitataRenderer)."""
    olho = (["..BBBBB..", ".BLLLLLB.", "BLLLBLLLB", "BLLLBLLLB", ".BLLLLLB.", "..BBBBB.."], {'B': ('breu', 0), 'L': ('flame', 3)})
    parts = [Part('head', (0, 18, 0), kind='head'), Part('mandibula', (0, 19.5, 0), kind='jaw'), Part('corpo', (0, 18, 14)), Part('cauda', (0, 18, 28))]
    cubes = [
        C('head', 'cranio', (-6, -5, -11), (12, 7, 12), 'placa', face={'west': olho, 'east': olho}),
        C('head', 'focinho', (-4.5, -3.5, -18), (9, 5, 8), 'placa', face={'south': (["B.......B", ".B.....B.", "........."], {'B': ('flame', 2)})}),
        C('head', 'testa', (-3.5, -6.6, -13), (7, 2, 13), 'risco'),
        C('head', 'arco_dir', (-7, -6, -9), (3, 3, 8), 'risco'), C('head', 'arco_esq', (4, -6, -9), (3, 3, 8), 'risco'),
        C('head', 'goela', (-4, 1, -16), (8, 1, 16), 'fogo'),
        C('head', 'nuca', (-5, -4, 0), (10, 8, 3), 'fogo'),
        C('head', 'presa_dir', (-4, 1.2, -17.4), (1, 4, 1), 'osso'), C('head', 'presa_esq', (3, 1.2, -17.4), (1, 4, 1), 'osso'),
        C('mandibula', 'queixo', (-4.5, 1.4, -16.5), (9, 2, 17), 'placa'), C('mandibula', 'lingua', (-1.5, .6, -15), (3, 1, 13), 'fogo'),
        C('mandibula', 'papo', (-4, 2.6, -7), (8, 2, 8), 'risco'),
        # um gomo do corpo: brasa no meio, tres placas em cima, ventre rachado
        C('corpo', 'brasa', (-4.5, -4.5, -5), (9, 9, 10), 'fogo'),
        C('corpo', 'placa_cima', (-5, -5.6, -4), (10, 5, 7), 'placa'),
        C('corpo', 'placa_dir', (-5.7, -3.4, -4.4), (3, 6, 8), 'placa', pose=(0, 0, 0, 0, 0, 0)), C('corpo', 'placa_esq', (2.7, -3.4, -4.4), (3, 6, 8), 'placa'),
        C('corpo', 'ventre', (-4, 2.6, -4.6), (8, 3, 9), 'risco'),
        C('corpo', 'espinho', (-1, -9, -1), (2, 5, 3), 'risco', pose=(0, 0, 0, -.35, 0, 0)),
        C('corpo', 'chama_1', (-1, -11, 1.4), (2, 7, 2), 'fogo', pose=(0, 0, 0, -.4, 0, 0)),
        C('corpo', 'chama_2', (-1, -9, -1), (2, 5, 2), 'fogo', pose=(-2.5, 0, 0, 0, 0, -.3)), C('corpo', 'chama_3', (-1, -9, -1), (2, 5, 2), 'fogo', pose=(2.5, 0, 0, 0, 0, .3)),
        C('cauda', 'brasa_cauda', (-3.5, -3.5, -5), (7, 7, 8), 'fogo'), C('cauda', 'placa_cauda', (-4, -4.4, -4), (8, 5, 6), 'placa'),
        C('cauda', 'ponta_1', (-2.5, -2.5, 3), (5, 5, 7), 'placa'), C('cauda', 'ponta_2', (-1.5, -1.5, 9), (3, 3, 6), 'fogo'), C('cauda', 'ponta_3', (-.5, -.5, 14), (1, 1, 5), 'fogo'),
    ]
    for i, (x, y, z, h, a) in enumerate(((0, -5, -6, 9, -.6), (-3.4, -5, -4, 8, -.75), (3.4, -5, -4, 8, -.75), (0, -4, 0, 11, -.9), (-4.6, -2, 0, 8, -1.2), (4.6, -2, 0, 8, -1.2), (-3, -4, 1, 8, -1.0), (3, -4, 1, 8, -1.0))):
        cubes += [C('head', f'crina_{i}', (-1.5, -h * .6, -1.5), (3, round(h * .65), 3), 'fogo', pose=(x, y, z, a, 0, 0)), C('head', f'crina_ponta_{i}', (-.5, -h - 1, -.5), (1, round(h * .5), 1), 'fogo', pose=(x, y, z, a, 0, 0))]
    return CK.Bicho('boitata', 'boitata', parts, cubes, [dict(placa='breu', risco='ferrugem', fogo='flame', osso='bone')], scale=(1.15, 1.15, 1.15), hitbox=(1.2, 1.2))


# ------------------------------------------------------------------ itens
def _tela():
    return np.zeros((32, 32, 4))


def escama():
    """Escama preta com a brasa ainda acesa na rachadura."""
    im, pedra, luz = _tela(), RAMPS['breu'], RAMPS['flame']
    for y in range(32):
        for x in range(32):
            dx, dy = (x - 15.5) / 11.5, (y - 16) / 13.5
            meia = math.sqrt(max(0, 1 - dy * dy)) * (1 - .35 * max(0, dy)) if dy < 0 else max(0, 1 - dy ** 1.6)
            if abs(dx) > meia or abs(dy) > 1:
                continue
            aro = (meia - abs(dx)) * 4
            n = 1.6 - dx * 1.4 - dy * 1.2 + (1 if aro < .5 and dx < 0 else 0) + .7 * math.sin((y + abs(x - 15.5) * .8) * .9)
            im[y, x] = (*pedra[int(np.clip(round(n + 1), 0, 5))], 255)
    im = envelhecer(im, 1501, escala=1, tom=1.0, rachas=.3, contraste=.5)
    for racha in ([(15, 4), (17, 8), (14, 12), (17, 17), (15, 22), (16, 27)], [(14, 12), (9, 14), (7, 18)], [(17, 17), (22, 15), (24, 11)], [(15, 22), (20, 23)]):
        for (x0, y0), (x1, y1) in zip(racha, racha[1:]):
            for t in np.linspace(0, 1, 14):
                x, y = round(x0 + (x1 - x0) * t), round(y0 + (y1 - y0) * t)
                if im[y, x, 3]:
                    im[y, x, :3] = luz[3]
                    for i in (-1, 1):
                        if im[y, x + i, 3] and tuple(im[y, x + i, :3]) != tuple(luz[3]):
                            im[y, x + i, :3] = luz[1]
    return MT._contorno(im)


def assobio():
    """Apito de osso amarrado com cipo e uma pena vermelha."""
    im, osso, cipo, pena = _tela(), RAMPS['bone'], RAMPS['musgo'], RAMPS['feather']
    for i in range(23):
        cx, cy = 5 + i * .92, 25 - i * .86
        for j in np.arange(-3.2, 3.3, .5):
            x, y = round(cx + j * .68), round(cy + j * .73)
            if 0 <= x < 32 and 0 <= y < 32:
                im[y, x] = (*osso[int(np.clip(round(3 - j * .8), 0, len(osso) - 1))], 255)
    for i in (7, 11, 15):                                 # furos
        x, y = round(5 + i * .92 - .7), round(25 - i * .86 - .7)
        im[y:y + 2, x:x + 2] = (*RAMPS['breu'][0], 255)
    for i in (3, 4, 18, 19):
        cx, cy = 5 + i * .92, 25 - i * .86
        for j in np.arange(-3.6, 3.7, .5):
            x, y = round(cx + j * .68), round(cy + j * .73)
            im[y, x] = (*cipo[int(np.clip(round(3 - j * .7), 0, 5))], 255)
    for i in range(12):
        cx, cy = 24 + math.sin(i * .25) * 1.5, 14 + i * 1.25
        larg = 2.6 * math.sin(math.pi * (i + 1.5) / 13.5)
        for j in range(-3, 4):
            if abs(j) <= larg:
                im[min(31, round(cy)), round(cx + j)] = (*pena[int(np.clip(3 - abs(j) + (j < 0), 0, 4))], 255)
                im[min(31, round(cy) + 1), round(cx + j)] = (*pena[int(np.clip(2 - abs(j) + (j < 0), 0, 4))], 255)
    return MT._contorno(envelhecer(im, 1502, escala=1, tom=1.0, rachas=.5, contraste=.5))


def lanterna_item():
    """Gaiola de ferro velho com uma escama acesa dentro."""
    im, ferro, luz = _tela(), RAMPS['ferrugem'], RAMPS['flame']
    def caixa(x0, y0, x1, y1, mat, b=3):
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                im[y, x] = (*mat[int(np.clip(round(b + 1.4 - (x - x0) / max(1, x1 - x0) * 2.4 - (y - y0) / max(1, y1 - y0)), 0, len(mat) - 1))], 255)
    for a in np.linspace(math.pi, 2 * math.pi, 40):
        x, y = round(15.5 + math.cos(a) * 5), round(8 + math.sin(a) * 5.5)
        im[y, x] = (*ferro[3], 255); im[y + 1, x] = (*ferro[1], 255)
    caixa(12, 7, 19, 9, ferro); caixa(8, 10, 23, 12, ferro); caixa(9, 13, 22, 25, luz, 2); caixa(7, 26, 24, 28, ferro)
    for y in range(13, 26):
        for x in range(9, 23):
            d = math.hypot((x - 15.5) / 5.2, (y - 19.5) / 6)
            im[y, x, :3] = luz[int(np.clip(round(3.4 - d * 2.4), 0, 3))]
            if d < .62 and abs(x - 15.5) < 3.4 - abs(y - 19.5) * .55:
                im[y, x, :3] = RAMPS['breu'][1 + (x < 15)]
    for x in (9, 14, 17, 22):
        for y in range(13, 26):
            if x in (9, 22) or y < 15 or y > 23:
                im[y, x, :3] = ferro[4 if x < 15 else 2]
    for x in range(9, 23):
        im[19, x, :3] = ferro[3 if x < 16 else 1] if x in (9, 10, 21, 22) else im[19, x, :3]
    return MT._contorno(envelhecer(im, 1503, escala=1, tom=1.0, rachas=.4, contraste=.4))


def tocha():
    """Tocha da agua: haste de osso e cipo com uma lasca de escama que nao apaga. Em pe e na parede."""
    uv = BL.folha('tocha_boitata_detalhe', dict(cabo='darkwood', cipo='musgo', osso='bone', placa='breu', fogo='flame'))
    for nome, base in (('tocha_boitata', None), ('tocha_boitata_parede', ('x', -22.5))):
        b = BL.Bloco(nome, uv, {'particle': BL.P + 'tocha_boitata_detalhe', 'd': BL.P + 'tocha_boitata_detalhe'})
        y, z = (0, 8) if base is None else (3.5, 14)

        def cx(x0, y0, z0, x1, y1, z1, mat, **k):
            b.caixa([8 + x0, y + y0, z + z0], [8 + x1, y + y1, z + z1], mat, base, **k)
            if base:                                      # tudo inclina junto, a partir do pe da tocha
                b.elementos[-1]['rotation']['origin'] = [8, y, z]
        cx(-1, 0, -1, 1, 9, 1, 'cabo')
        cx(-1.4, 5, -1.4, 1.4, 6.4, 1.4, 'cipo')
        cx(-2, 8.4, -2, 2, 9.6, 2, 'osso')
        cx(-1.5, 9.4, -1.5, 1.5, 12.4, 1.5, 'fogo', brilha=True)
        cx(-2.1, 9.2, -.6, -1.3, 12.8, .6, 'placa'); cx(1.3, 9.2, -.6, 2.1, 11.6, .6, 'placa'); cx(-.6, 9.2, 1.3, .6, 12.4, 2.1, 'placa')
        cx(-.8, 12.4, -.8, .8, 14, .8, 'fogo', brilha=True)
        b.gravar()
    gravar(os.path.join(ASSETS, 'blockstates/tocha_boitata.json'), {'variants': {f'face={f}': {'model': BL.P + ('tocha_boitata' if f == 'up' else 'tocha_boitata_parede'), **({'y': g} if g else {})}
                                                                               for f, g in (('up', 0), ('north', 0), ('east', 90), ('south', 180), ('west', 270))}})
    gravar(os.path.join(ASSETS, 'models/item/tocha_boitata.json'), {'parent': BL.P + 'tocha_boitata', 'display': {
        'gui': {'rotation': [20, 35, 0], 'translation': [0, 1, 0], 'scale': [1.1, 1.1, 1.1]}, 'ground': {'translation': [0, 3, 0], 'scale': [.6, .6, .6]},
        'fixed': {'scale': [1, 1, 1]}, 'thirdperson_righthand': {'rotation': [75, 0, 0], 'translation': [0, 3, 1], 'scale': [.7, .7, .7]}, 'firstperson_righthand': {'translation': [0, 4, 0], 'scale': [.7, .7, .7]}}})


def pegada_grande():
    """32x32, para a borda nao ficar em degraus."""
    im = np.zeros((32, 32, 4))
    formas = ((15.5, 25, 4.6, 5), (14.5, 17, 5.2, 7), (9.4, 7.4, 2.4, 2.7), (14, 5, 1.9, 2.3), (18, 5.4, 1.8, 2.1), (21.6, 7.4, 1.6, 1.9), (24.4, 10.4, 1.4, 1.6))
    for y in range(32):
        for x in range(32):
            d = min(((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2 for cx, cy, rx, ry in formas)
            if d <= 1:
                im[y, x] = (*((20, 14, 9) if d < .6 else (46, 33, 21)), 230 if d < .6 else 170)
    return im


def clarao():
    """Luz redonda para somar por cima do que ja esta na tela."""
    y, x = np.mgrid[0:64, 0:64]
    d = np.clip(1 - np.hypot(x - 31.5, y - 31.5) / 31.5, 0, 1)
    f = d ** 2.6 * .85 + np.clip(d - .72, 0, 1) * 2.2
    return np.dstack([np.clip(f * c, 0, 255) for c in (255, 158, 62)] + [np.full((64, 64), 255.0)])


# ------------------------------------------------------------------ textos
V, I, D, E = 'mata.povosdomundo.', 'item.povosdomundo.', 'tooltip.povosdomundo.', 'entity.povosdomundo.'
TEXTOS = {
    'pt_br': {
        E + 'curupira': 'Curupira', E + 'boitata': 'Boitatá', I + 'ovo_curupira': 'Ovo Gerador de Curupira', D + 'ovo_curupira': 'O dono da mata.', I + 'ovo_boitata': 'Ovo Gerador de Boitatá', D + 'ovo_boitata': 'De dia ela se apaga.',
        I + 'assobio_curupira': 'Assobio do Curupira', D + 'assobio_curupira': 'Na mata, chama o Curupira para lutar do seu lado. Ele não vem se você andou caçando demais.',
        I + 'escama_boitata': 'Escama de Boitatá', D + 'escama_boitata': 'Brasa que não apaga. Na fornalha, queima quatro vezes mais que carvão.',
        I + 'lanterna_boitata': 'Lanterna de Boitatá', D + 'lanterna_boitata': 'Em qualquer mão, deixa ver no escuro. O Boitatá não se ofende com ela.',
        'block.povosdomundo.tocha_boitata': 'Tocha de Boitatá', D + 'tocha_boitata': 'Queima até debaixo da água.',
        V + 'caca.1': 'Um assobio atrás de você. Alguém está contando os bichos.', V + 'caca.2': 'Pegadas frescas no chão. Elas não levam a lugar nenhum.', V + 'caca.3': 'A mata ficou quieta. Os bichos se esconderam de você.', V + 'caca.4': 'O Curupira veio cobrar a conta!',
        V + 'oferenda.paz': 'O Curupira aceitou. A mata está em paz com você.', V + 'oferenda.quase': 'O Curupira aceitou, mas ainda está de olho.',
        V + 'curupira.foi': 'O Curupira bufou e foi embora.', V + 'curupira.vencido': 'O Curupira ri e some no mato. Ninguém vence o dono da mata, mas hoje ele deixou passar.', V + 'curupira.presente': 'O Curupira viu que você respeita a mata e deixou um presente.',
        V + 'assobio.longe': 'O som se perde. Só funciona dentro da mata.', V + 'assobio.bravo': 'Ninguém responde. Ele lembra do que você caçou.', V + 'assobio.aperto': 'Ele não tem por onde chegar aqui.', V + 'assobio.veio': 'O Curupira veio ajudar!',
        V + 'boitata.viu': 'O Boitatá viu o seu fogo! Guarde a tocha.', V + 'boitata.esqueceu': 'Sem fogo na mão, o Boitatá perdeu o interesse.',
    },
    'en_us': {
        E + 'curupira': 'Curupira', E + 'boitata': 'Boitatá', I + 'ovo_curupira': 'Curupira Spawn Egg', D + 'ovo_curupira': 'The owner of the woods.', I + 'ovo_boitata': 'Boitatá Spawn Egg', D + 'ovo_boitata': 'It fades by day.',
        I + 'assobio_curupira': "Curupira's Whistle", D + 'assobio_curupira': 'In the woods, calls the Curupira to fight by your side. He will not come if you hunted too much.',
        I + 'escama_boitata': 'Boitatá Scale', D + 'escama_boitata': 'An ember that never dies. In a furnace it burns four times longer than coal.',
        I + 'lanterna_boitata': 'Boitatá Lantern', D + 'lanterna_boitata': 'In either hand, lets you see in the dark. The Boitatá does not mind it.',
        'block.povosdomundo.tocha_boitata': 'Boitatá Torch', D + 'tocha_boitata': 'Burns even underwater.',
        V + 'caca.1': 'A whistle behind you. Someone is counting the animals.', V + 'caca.2': 'Fresh footprints on the ground. They lead nowhere.', V + 'caca.3': 'The woods went quiet. The animals are hiding from you.', V + 'caca.4': 'The Curupira came to collect!',
        V + 'oferenda.paz': 'The Curupira accepted. The woods are at peace with you.', V + 'oferenda.quase': 'The Curupira accepted, but he is still watching.',
        V + 'curupira.foi': 'The Curupira snorted and left.', V + 'curupira.vencido': 'The Curupira laughs and fades into the bushes. No one beats the owner of the woods, but today he let it go.', V + 'curupira.presente': 'The Curupira saw that you respect the woods and left a gift.',
        V + 'assobio.longe': 'The sound fades away. It only works in the woods.', V + 'assobio.bravo': 'No one answers. He remembers what you hunted.', V + 'assobio.aperto': 'He has no way to get here.', V + 'assobio.veio': 'The Curupira came to help!',
        V + 'boitata.viu': 'The Boitatá saw your fire! Put the torch away.', V + 'boitata.esqueceu': 'With no fire in your hand, the Boitatá lost interest.',
    },
}


def gerar():
    for nome, im in (('escama_boitata', escama()), ('assobio_curupira', assobio()), ('lanterna_boitata', lanterna_item())):
        salvar(im, 'item', nome + '.png')
        gravar(os.path.join(ASSETS, f'models/item/{nome}.json'), {'parent': 'item/generated', 'textures': {'layer0': MOD + 'item/' + nome}})
    for bicho in ('curupira', 'boitata'):
        gravar(os.path.join(ASSETS, f'models/item/ovo_{bicho}.json'), {'parent': 'minecraft:item/template_spawn_egg'})
    os.makedirs(os.path.join(ASSETS, 'textures/particle'), exist_ok=True)
    salvar(pegada_grande(), 'particle', 'pegada.png')
    gravar(os.path.join(ASSETS, 'particles/pegada.json'), {'textures': [MOD + 'pegada']})
    salvar(clarao(), 'entity', 'boitata_clarao.png')
    tocha()
    v = lambda i: {'item': 'minecraft:' + i}
    m = lambda i: {'item': MOD + i}
    gravar(os.path.join(DATA, 'recipes/tocha_boitata.json'), {'type': 'minecraft:crafting_shaped', 'category': 'building', 'pattern': ['E', 'V', 'B'], 'key': {'E': m('escama_boitata'), 'V': v('vine'), 'B': v('bone')}, 'result': {'item': MOD + 'tocha_boitata', 'count': 8}})
    gravar(os.path.join(DATA, 'recipes/lanterna_boitata.json'), {'type': 'minecraft:crafting_shaped', 'category': 'equipment', 'pattern': ['FCF', 'EVE', 'FEF'], 'key': {'F': v('iron_ingot'), 'C': v('chain'), 'E': m('escama_boitata'), 'V': v('glass')}, 'result': {'item': MOD + 'lanterna_boitata'}})
    gravar(os.path.join(DATA, 'loot_tables/blocks/tocha_boitata.json'), {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': MOD + 'tocha_boitata'}]}]})
    gravar(os.path.join(DATA, 'loot_tables/entities/boitata.json'), {'type': 'minecraft:entity', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': MOD + 'escama_boitata', 'functions': [
        {'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': 2, 'max': 4}}, {'function': 'minecraft:looting_enchant', 'count': {'type': 'minecraft:uniform', 'min': 0, 'max': 1}}]}]}]})
    gravar(os.path.join(DATA, 'tags/items/oferenda_curupira.json'), {'values': ['minecraft:' + i for i in ('honey_bottle', 'cake', 'pumpkin_pie', 'cookie', 'honeycomb')]})
    gravar(os.path.join(DATA, 'forge/biome_modifier/spawn_boitata.json'), {'type': 'forge:add_spawns', 'biomes': ['minecraft:swamp', 'minecraft:mangrove_swamp'], 'spawners': {'type': MOD + 'boitata', 'weight': 14, 'minCount': 1, 'maxCount': 1}})
    gravar(os.path.join(DATA, 'advancements/assobio_curupira.json'), {'criteria': {'ganhou': {'trigger': 'minecraft:impossible'}}})
    for lang, t in TEXTOS.items():
        p = os.path.join(ASSETS, 'lang', lang + '.json')
        d = json.load(open(p, encoding='utf-8'))
        d.update(t)
        json.dump(d, open(p, 'w', encoding='utf-8'), ensure_ascii=False, indent=2)
