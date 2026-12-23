"""
Armaduras completas dos oito povos: 4 pecas por povo, cada uma com modelo 3D, textura gasta e icone.

A base (corpo pintado) sai do "ponto" do povo: remendo de sucata, escama, placa com rebite, folha, pele, osso ou cristal.
Os cubos por cima dao a silhueta. O icone do inventario e o proprio modelo, desenhado pequeno.
"""
import math
import random

import numpy as np

from arte_base import RAMPS, raycast, view
import entidades as EN
import sprites_2d as S2
from entidades import Cube, EntityModelSpec
from rustico import envelhecer

SLOTS = ('capacete', 'peitoral', 'calcas', 'botas')
POVOS = ('goblin', 'kobold', 'lizardfolk', 'anao', 'elfo', 'orc', 'morto', 'exilado')

# chapa: material principal; borda: arremates; fundo: o que aparece por baixo; gema: detalhe vivo
KITS = {
    'goblin': dict(chapa='ferrugem', borda='copper', fundo='brownleather', gema='goblinsteel', ponto='remendo'),
    'kobold': dict(chapa='copper', borda='brownleather', fundo='leather', gema='amethyst', ponto='escama'),
    'lizardfolk': dict(chapa='scales', borda='bone', fundo='leather', gema='lizardcrest', ponto='escama'),
    'anao': dict(chapa='steel', borda='gold', fundo='dsteel', gema='rune', ponto='placa'),
    'elfo': dict(chapa='cloth', borda='silver', fundo='leaves', gema='emerald', ponto='folha'),
    'orc': dict(chapa='dsteel', borda='bone', fundo='ursopelo', gema='redcloth', ponto='pele'),
    'morto': dict(chapa='mortalha', borda='bone', fundo='mortoroxo', gema='alma', ponto='osso'),
    'exilado': dict(chapa='bluecloth', borda='gold', fundo='exilclaro', gema='prisma', ponto='cristal'),
}


def _px(img, x, y, mat, k):
    r = RAMPS[mat]
    img[y, x, :3] = r[max(0, min(len(r) - 1, k))]
    img[y, x, 3] = 255


def ponto(img, rect, kit, linhas, seed):
    """Pinta uma face do corpo no jeito do povo."""
    x0, y0, w, h = rect
    a, b = max(0, linhas[0]), min(h, linhas[1])
    if a >= b:
        return
    r = random.Random(seed)
    tipo = kit['ponto']
    S2.fill(img, rect, kit['chapa'], rows=(a, b), pattern=S2.noise, seed=seed)
    if tipo == 'remendo':
        for _ in range(max(1, w * (b - a) // 14)):
            mat = r.choice((kit['fundo'], kit['borda'], kit['gema'], 'dsteel'))
            pw, ph = r.randint(2, 4), r.randint(2, 4)
            px, py = r.randint(-1, w - 2), r.randint(a - 1, b - 2)
            for y in range(max(a, py), min(b, py + ph)):
                for x in range(max(0, px), min(w, px + pw)):
                    borda = y == py or x == px
                    _px(img, x0 + x, y0 + y, mat, len(RAMPS[mat]) - 2 if borda else 2)
            if 0 <= px < w and a <= py < b:
                _px(img, x0 + px, y0 + py, 'black', 0)                      # rebite
    elif tipo == 'escama':
        for y in range(a, b):
            for x in range(w):
                fase = (x + (y // 2) * 2) % 4
                if y % 2 == 1 and fase in (0, 3):
                    _px(img, x0 + x, y0 + y, kit['chapa'], 0)
                elif y % 2 == 0 and fase == 1:
                    _px(img, x0 + x, y0 + y, kit['chapa'], len(RAMPS[kit['chapa']]) - 2)
    elif tipo == 'placa':
        for y in range(a, b):
            for x in range(w):
                if (y - a) % 4 == 3:
                    _px(img, x0 + x, y0 + y, kit['fundo'], 1)
                elif (y - a) % 4 == 1 and x in (0, w - 1):
                    _px(img, x0 + x, y0 + y, kit['borda'], 4)
    elif tipo == 'folha':
        for y in range(a, b):
            for x in range(w):
                d = (x + (2 if (y // 3) % 2 else 0)) % 4
                if y % 3 == 2 and d != 1:
                    _px(img, x0 + x, y0 + y, kit['fundo'], 1)
                elif d == 1:
                    _px(img, x0 + x, y0 + y, kit['fundo'], len(RAMPS[kit['fundo']]) - 2)
    elif tipo == 'pele':
        meio = a + (b - a) // 2
        for y in range(a, b):
            for x in range(w):
                if y >= meio:
                    _px(img, x0 + x, y0 + y, kit['fundo'], 1 + (r.random() < 0.45) + 2 * (r.random() < 0.15))
                elif y == meio - 1:
                    _px(img, x0 + x, y0 + y, kit['chapa'], 0)
    elif tipo == 'osso':
        for y in range(a, b):
            for x in range(w):
                if (y - a) % 3 == 1 and x not in (w // 2,) and r.random() < 0.93:
                    _px(img, x0 + x, y0 + y, kit['borda'], 2 + (x % 3 == 0))
                elif (y - a) % 3 == 2 and r.random() < 0.5:
                    _px(img, x0 + x, y0 + y, kit['chapa'], 0)
    elif tipo == 'cristal':
        for y in range(a, b):
            for x in range(w):
                if (x + y) % 6 == 0:
                    _px(img, x0 + x, y0 + y, kit['chapa'], len(RAMPS[kit['chapa']]) - 1)
                if x == w // 2 and (y - a) % 5 in (1, 2):
                    _px(img, x0 + x, y0 + y, kit['gema'], 4)


def _regiao(img, faces, kit, linhas, seed, tampa=None):
    for k, (face, rect) in enumerate(faces.items()):
        if face in ('up', 'down'):
            if tampa and face == tampa:
                S2.fill(img, rect, kit['chapa'], pattern=S2.noise, seed=seed + k)
            continue
        ponto(img, rect, kit, linhas, seed * 7 + k)


def _faixa(img, faces, mat, linha):
    for k, (face, rect) in enumerate(faces.items()):
        if face not in ('up', 'down') and linha < rect[3]:
            S2.fill(img, rect, mat, rows=(linha, linha + 1), seed=k)


def base(povo, slot):
    """A metade de cima da textura (64x32): o que cobre o corpo do jogador."""
    img = np.zeros((32, 64, 4))
    kit, s = KITS[povo], POVOS.index(povo) * 11
    if slot == 'capacete':
        fundo = {'goblin': 5, 'kobold': 4, 'lizardfolk': 4, 'anao': 6, 'elfo': 4, 'orc': 6, 'morto': 7, 'exilado': 5}[povo]
        for k, (face, rect) in enumerate(S2.HEAD.items()):
            if face == 'down':
                continue
            if face == 'up':
                S2.fill(img, rect, kit['chapa'], pattern=S2.noise, seed=s + k)
                continue
            ponto(img, rect, kit, (0, 3 if face == 'south' else fundo), s * 7 + k)
            S2.fill(img, rect, kit['borda'], rows=(2, 3), seed=k)
            if face == 'south':                                                     # laterais do rosto
                for y in range(3, fundo):
                    _px(img, rect[0], rect[1] + y, kit['chapa'], 1)
                    _px(img, rect[0] + 7, rect[1] + y, kit['chapa'], 1)
    elif slot == 'peitoral':
        _regiao(img, S2.BODY, kit, (0, 11), s + 1, 'up')
        _faixa(img, S2.BODY, kit['borda'], 0)
        _faixa(img, S2.BODY, kit['fundo'], 8)
        _faixa(img, S2.BODY, kit['borda'], 9)
        _regiao(img, S2.ARM, kit, (0, 10), s + 2, 'up')
        _faixa(img, S2.ARM, kit['borda'], 4)
        _faixa(img, S2.ARM, kit['borda'], 9)
        x0, y0, _, _ = S2.BODY['south']
        for x, y in ((3, 3), (4, 3), (3, 4), (4, 4)):
            _px(img, x0 + x, y0 + y, kit['gema'], 5 if y == 3 else 3)
    elif slot == 'calcas':
        _regiao(img, S2.BODY, kit, (7, 12), s + 3)
        _faixa(img, S2.BODY, kit['borda'], 7)
        _regiao(img, S2.LEG, kit, (0, 9), s + 4)
        _faixa(img, S2.LEG, kit['borda'], 4)
        _faixa(img, S2.LEG, kit['fundo'], 8)
    else:
        _regiao(img, S2.LEG, kit, (6, 12), s + 5, 'down')
        _faixa(img, S2.LEG, kit['borda'], 6)
        _faixa(img, S2.LEG, kit['fundo'], 11)
    return img


# ------------------------------------------------------------------ silhuetas
def _par(parte, nome, origem, tam, mat, pose=(0, 0, 0, 0, 0, 0), detail=None):
    """O mesmo cubo nos dois lados: braco/perna ou cabeca/corpo (espelhado em x)."""
    (x, y, z), (w, h, d) = origem, tam
    ox, oy, oz, rx, ry, rz = pose
    outro = parte.replace('right', 'left')
    return [Cube(parte, nome + '_dir', origem, tam, mat, pose=pose, detail=detail),
            Cube(outro, nome + '_esq', (-x - w, y, z), tam, mat, pose=(-ox, oy, oz, rx, -ry, -rz), mirror=True, detail=detail)]


def _olhos(mat):
    def pintar(img, faces):
        x0, y0, w, h = faces['south']
        for x in (1, w - 2):
            _px(img, x0 + x, y0 + 1, mat, 5)
        _px(img, x0 + w // 2, y0 + h - 1, 'black', 0)
    return pintar


def _dentes(img, faces):
    for face in ('south', 'west', 'east'):
        x0, y0, w, h = faces[face]
        for x in range(1, w, 2):
            for y in range(h):
                img[y0 + y, x0 + x, 3] = 0


def _rasgado(img, faces):
    """Barra de pano rasgada."""
    for face in ('south', 'north', 'west', 'east'):
        x0, y0, w, h = faces[face]
        for x in range(w):
            for k in range((x * 7 + w) % 3):
                if h - 1 - k > 0:
                    img[y0 + h - 1 - k, x0 + x, 3] = 0


def _runa(img, faces):
    x0, y0, w, h = faces['south']
    for y in range(1, h - 1):
        _px(img, x0 + w // 2, y0 + y, 'rune', 5)
    if h > 3 and w > 2:
        _px(img, x0 + w // 2 - 1, y0 + 2, 'rune', 3)
        _px(img, x0 + min(w - 1, w // 2 + 1), y0 + 1, 'rune', 3)


RL, RA = 'right_leg', 'right_arm'
C = Cube
CUBOS = {
    # ---- goblin: panela na cabeca, chapa torta, um ombro so
    'capacete_goblin': lambda: [
        C('head', 'panela', (-4.5, -9, -4.5), (9, 4, 9), 'ferrugem'), C('head', 'beirada', (-5, -5.5, -5), (10, 1, 10), 'copper'),
        C('head', 'cabo', (-0.5, -7, 4.5), (1, 1, 5), 'darkwood'), C('head', 'remendo', (1, -8, -5), (3, 2, 1), 'goblinsteel')],
    'peitoral_goblin': lambda: [
        C('body', 'chapa', (-2.5, -2.5, -0.5), (5, 5, 1), 'goblinsteel', pose=(-0.5, 4, -3, 0, 0, 0.18)),
        C(RA, 'ombro', (-4.75, -3.75, -3), (6, 3, 6), 'ferrugem'), C(RA, 'espeto_a', (-4, -6, -2), (1, 3, 1), 'dsteel'),
        C(RA, 'espeto_b', (-3, -7, 0), (1, 4, 1), 'dsteel'), C(RA, 'espeto_c', (-4, -5, 1.5), (1, 2, 1), 'copper'),
        C('left_arm', 'trapo', (-1.25, -3.25, -2.5), (5, 2, 5), 'brownleather', detail=_rasgado), C('body', 'bolsa', (1.5, 8, -3.75), (3, 3, 1), 'leather')],
    'calcas_goblin': lambda: [
        C('body', 'saiote', (-4.75, 9, -2.75), (9, 5, 5), 'brownleather', detail=_rasgado), C(RL, 'joelho', (-2.25, 3.5, -3), (4, 3, 1), 'goblinsteel'),
        C('body', 'frigideira', (2.5, 9.5, -3.75), (3, 3, 1), 'dsteel'), C('left_leg', 'atadura', (-2.25, 5, -2.5), (5, 1, 5), 'whitecloth')],
    'botas_goblin': lambda: _par(RL, 'ponta', (-2, 10, -5), (4, 2, 2), 'brownleather') + _par(RL, 'bico', (-1, 8.5, -6), (2, 2, 1), 'copper')
        + _par(RL, 'dobra', (-3, 6, -3), (6, 1, 6), 'ferrugem'),
    # ---- kobold: capacete de mineiro, mochila de escamas, cristais
    'capacete_kobold': lambda: [
        C('head', 'casco', (-4.5, -9.25, -4.5), (9, 4, 9), 'copper'), C('head', 'aba', (-4, -6, -7), (8, 1, 3), 'copper'),
        C('head', 'lanterna', (-1.5, -9, -5.75), (3, 3, 1), 'flame')] + _par('head', 'chifre', (-1, -4, -1), (2, 4, 2), 'bone', pose=(-4, -8, 0, 0, 0, -0.45)),
    'peitoral_kobold': lambda: _par(RA, 'ombro', (-4.5, -3.5, -3), (5, 3, 6), 'copper') + _par(RA, 'cristal', (-3.5, -6, -0.5), (1, 3, 2), 'amethyst') + [
        C('body', 'mochila', (-3, 1, 2.75), (6, 7, 2), 'brownleather'), C('body', 'gema', (-1, 2.5, -3.75), (2, 3, 1), 'amethyst')],
    'calcas_kobold': lambda: _par(RL, 'joelho', (-2.25, 3.5, -3), (4, 3, 1), 'copper') + [
        C('body', 'cinto', (-4.75, 8.5, -2.75), (9, 2, 5), 'brownleather'), C('body', 'bolsa', (2.5, 9.5, -3.75), (3, 3, 1), 'leather'),
        C('body', 'lasca', (-4, 9, -3.75), (2, 3, 1), 'amethyst')],
    # ---- homem-lagarto: cranio de crocodilo, casco nas costas, garras
    'capacete_lizardfolk': lambda: [
        C('head', 'cranio', (-4.5, -9, -4.5), (9, 3, 9), 'scales'), C('head', 'focinho', (-2.5, -8.25, -8), (5, 2, 4), 'scales'),
        C('head', 'dentes', (-2.5, -6.25, -8), (5, 1, 4), 'bone', detail=_dentes), C('head', 'crista', (-0.5, -12, -4), (1, 3, 9), 'lizardcrest')],
    'peitoral_lizardfolk': lambda: [
        C('body', 'casco', (-4, 1, 2.75), (8, 9, 2), 'scales'), C('body', 'costela_a', (-3.5, 2, -3.75), (7, 1, 1), 'bone'),
        C('body', 'costela_b', (-3.5, 4, -3.75), (7, 1, 1), 'bone'), C('body', 'costela_c', (-2.5, 6, -3.75), (5, 1, 1), 'bone')]
        + _par(RA, 'ombro', (-4.5, -3.5, -3), (5, 3, 6), 'scales') + _par(RA, 'garra', (-5.25, -2.5, -1), (1, 3, 2), 'bone'),
    'botas_lizardfolk': lambda: _par(RL, 'pata', (-2.5, 10, -4.5), (5, 2, 2), 'scales') + _par(RL, 'unha_a', (-2.25, 11, -6), (1, 1, 2), 'bone')
        + _par(RL, 'unha_b', (-0.5, 11, -6.25), (1, 1, 2), 'bone') + _par(RL, 'unha_c', (1.25, 11, -6), (1, 1, 2), 'bone'),
    # ---- anao: chifres, nasal, placas largas
    'capacete_anao': lambda: [
        C('head', 'elmo', (-4.5, -9.25, -4.5), (9, 4, 9), 'steel'), C('head', 'crista', (-0.5, -10.25, -5), (1, 2, 10), 'gold'),
        C('head', 'nasal', (-0.5, -6, -5.75), (1, 4, 1), 'gold')] + _par('head', 'chifre', (-4, -1, -1), (4, 2, 2), 'bone', pose=(-4.5, -7.5, 0, 0, 0, 0.3))
        + _par('head', 'ponta', (-1, -4, -0.5), (1, 4, 1), 'bone', pose=(-7.75, -7.5, 0, 0, 0, -0.2)),
    'calcas_anao': lambda: _par(RL, 'coxote', (-2.75, 0.5, -3), (5, 4, 1), 'steel') + _par(RL, 'joelho', (-2.25, 5, -3.25), (4, 2, 1), 'gold') + [
        C('body', 'cinto', (-4.75, 8.5, -2.75), (9, 2, 5), 'dsteel'), C('body', 'fivela', (-1.5, 8, -3.75), (3, 3, 1), 'gold', detail=_runa)],
    'botas_anao': lambda: _par(RL, 'biqueira', (-2.5, 9.5, -4.75), (5, 3, 2), 'steel') + _par(RL, 'punho', (-3.25, 5.5, -3.25), (6, 1, 6), 'gold')
        + _par(RL, 'runa', (-1, 6.5, -3.75), (2, 3, 1), 'dsteel', detail=_runa),
    # ---- elfo: capa de folhas, asas pequenas
    'peitoral_elfo': lambda: [
        C('body', 'capa', (-4.5, 0.5, 2.75), (9, 14, 1), 'leaves', detail=_rasgado), C('body', 'folha', (-2, 1, -3.75), (4, 6, 1), 'silver'),
        C('body', 'gema', (-1, 2.5, -4.25), (2, 2, 1), 'emerald')] + _par(RA, 'ombro', (-4.75, -3.5, -3), (6, 1, 6), 'silver')
        + _par(RA, 'ombro_folha', (-5.5, -2.5, -2.5), (4, 2, 5), 'leaves', detail=_rasgado),
    'calcas_elfo': lambda: [
        C('body', 'cinto', (-4.75, 8.5, -2.75), (9, 1, 5), 'silver'), C('body', 'folha_frente', (-2, 9.5, -3.25), (4, 6, 1), 'leaves', detail=_rasgado),
        C('body', 'fivela', (-1, 8, -3.5), (2, 2, 1), 'emerald')] + _par(RL, 'folha_lado', (-3.25, 0, -2.5), (1, 6, 5), 'leaves', detail=_rasgado),
    'botas_elfo': lambda: _par(RL, 'asa', (-3.75, 4, -0.5), (1, 5, 3), 'leaves', detail=_rasgado) + _par(RL, 'ponta', (-1.5, 11, -4.75), (3, 1, 2), 'silver')
        + _par(RL, 'cano', (-3, 5.5, -3), (6, 1, 6), 'silver'),
    # ---- orc: ferro preto, presas, pele e caveiras
    'capacete_orc': lambda: [
        C('head', 'elmo', (-4.5, -9.25, -4.5), (9, 4, 9), 'dsteel'), C('head', 'juba', (-1, -11.25, -3), (2, 3, 8), 'redcloth', detail=_rasgado)]
        + _par('head', 'presa', (-3.5, -4, -5.5), (1, 3, 1), 'bone') + _par('head', 'chifre', (-5, -1.5, -1), (5, 2, 2), 'bone', pose=(-4.5, -7, 0, 0, 0, 0.15))
        + _par('head', 'ponta', (-10, -12, -1), (2, 5, 2), 'bone'),
    'peitoral_orc': lambda: [
        C('body', 'gola', (-4.75, -1, -3), (9, 2, 6), 'ursopelo'), C('body', 'caveira', (-2, 2.5, -4), (4, 4, 1), 'bone', detail=_olhos('black')),
        C(RA, 'ombro', (-5, -4, -3.5), (6, 4, 7), 'dsteel'), C(RA, 'espeto_a', (-4.5, -7, -2.5), (1, 3, 1), 'bone'),
        C(RA, 'espeto_b', (-4.5, -8, -0.5), (1, 4, 1), 'bone'), C(RA, 'espeto_c', (-4.5, -7, 1.5), (1, 3, 1), 'bone'),
        C('left_arm', 'pele', (-1.25, -3.5, -3), (5, 3, 6), 'ursopelo', detail=_rasgado)],
    'calcas_orc': lambda: [
        C('body', 'pele', (-4.75, 9, -2.75), (9, 5, 5), 'ursopelo', detail=_rasgado), C('body', 'caveira', (-1.5, 8.5, -3.75), (3, 3, 1), 'bone', detail=_olhos('black'))]
        + _par(RL, 'joelho', (-2.25, 4, -3), (4, 3, 1), 'dsteel') + _par(RL, 'espeto', (-0.5, 5, -4.25), (1, 1, 2), 'bone'),
    'botas_orc': lambda: _par(RL, 'pele', (-3.25, 5.5, -3.25), (6, 2, 6), 'ursopelo', detail=_rasgado) + _par(RL, 'ferro', (-2.5, 10, -4.5), (5, 2, 2), 'dsteel')
        + _par(RL, 'garra_a', (-2, 10.5, -6), (1, 1, 2), 'bone') + _par(RL, 'garra_b', (1, 10.5, -6), (1, 1, 2), 'bone'),
    # ---- morto-vivo: coroa enferrujada, costelas, mortalha
    'capacete_morto': lambda: [
        C('head', 'coroa', (-4.5, -9, -4.5), (9, 2, 9), 'ferrugem'), C('head', 'mascara', (-4, -6, -5.25), (8, 4, 1), 'bone', detail=_olhos('alma')),
        C('head', 'veu', (-4, -5, 4.25), (8, 8, 1), 'mortalha', detail=_rasgado), C('head', 'ponta_meio', (-0.5, -13, -4.75), (1, 4, 1), 'ferrugem'),
        C('head', 'alma', (-0.5, -9, -5.25), (1, 1, 1), 'alma')]
        + _par('head', 'ponta', (-4.5, -12, -4.75), (1, 3, 1), 'ferrugem') + _par('head', 'ponta_tras', (-4.5, -11, 3.5), (1, 2, 1), 'ferrugem'),
    'peitoral_morto': lambda: [
        C('body', 'costela_a', (-3.5, 1.5, -3.75), (7, 1, 1), 'bone'), C('body', 'costela_b', (-3.5, 3.5, -3.75), (7, 1, 1), 'bone'),
        C('body', 'costela_c', (-2.5, 5.5, -3.75), (5, 1, 1), 'bone'), C('body', 'alma', (-1, 2, -3.5), (2, 4, 1), 'alma'),
        C('body', 'espinha', (-1, 0, 2.75), (2, 10, 1), 'bone'), C('body', 'mortalha', (-4, 9, 2.25), (8, 7, 1), 'mortalha', detail=_rasgado)]
        + _par(RA, 'cranio', (-4.75, -4.25, -2.75), (5, 4, 5), 'bone', detail=_olhos('alma')),
    'calcas_morto': lambda: [
        C('body', 'trapo_frente', (-3, 10, -3.25), (6, 7, 1), 'mortalha', detail=_rasgado), C('body', 'trapo_tras', (-4, 10, 2), (8, 8, 1), 'mortalha', detail=_rasgado),
        C('body', 'cinto', (-4.75, 8.5, -2.75), (9, 1, 5), 'ferrugem')] + _par(RL, 'femur', (-1, 1, -3), (2, 7, 1), 'bone'),
    'botas_morto': lambda: _par(RL, 'dedo_a', (-2.25, 11, -4.75), (1, 1, 3), 'bone') + _par(RL, 'dedo_b', (-0.5, 11, -5.25), (1, 1, 3), 'bone')
        + _par(RL, 'dedo_c', (1.25, 11, -4.75), (1, 1, 3), 'bone') + _par(RL, 'argola', (-3, 6.5, -3), (6, 1, 6), 'ferrugem') + _par(RL, 'corrente', (-3.5, 7.5, 0), (1, 3, 1), 'dsteel'),
    # ---- exilado: ouro, lascas de prisma que quase flutuam
    'capacete_exilado': lambda: [
        C('head', 'elmo', (-4.5, -9.25, -4.5), (9, 4, 9), 'gold'), C('head', 'crista', (-0.5, -14, -2), (1, 5, 6), 'prisma'),
        C('head', 'testa', (-1.5, -8, -5.5), (3, 3, 1), 'exilclaro'), C('head', 'gema', (-0.5, -7.5, -6), (1, 2, 1), 'prisma')]
        + _par('head', 'aba', (-5.75, -8, -1), (1, 6, 4), 'gold') + _par('head', 'lasca', (-6.75, -11, 1), (1, 5, 2), 'prisma'),
    'peitoral_exilado': lambda: [
        C('body', 'placa', (-3.5, 1, -3.75), (7, 6, 1), 'exilclaro'), C('body', 'gema', (-1, 2, -4.5), (2, 3, 1), 'prisma'),
        C('body', 'motor', (-2.5, 1, 2.75), (5, 6, 2), 'dsteel', detail=_runa)]
        + _par(RA, 'ombro', (-5, -4.25, -3.5), (6, 2, 7), 'gold') + _par(RA, 'lasca', (-4, -8.5, -1), (2, 4, 2), 'prisma'),
    'calcas_exilado': lambda: [
        C('body', 'faixa', (-2, 9.5, -3.25), (4, 9, 1), 'bluecloth'), C('body', 'cinto', (-4.75, 8.5, -2.75), (9, 1, 5), 'gold'),
        C('body', 'gema', (-1, 8, -3.75), (2, 2, 1), 'prisma')] + _par(RL, 'coxote', (-3.25, 0.5, -2), (1, 6, 4), 'gold') + _par(RL, 'joelho', (-2, 4.5, -3), (4, 2, 1), 'exilclaro'),
    'botas_exilado': lambda: _par(RL, 'aleta', (-0.5, 4.5, 2.5), (1, 6, 2), 'prisma') + _par(RL, 'biqueira', (-2.5, 10, -4.5), (5, 2, 2), 'gold')
        + _par(RL, 'punho', (-3.25, 5.5, -3.25), (6, 1, 6), 'gold'),
}
ANTIGAS = {'capacete_elfo': EN.armor_capacete_elfo, 'peitoral_anao': EN.armor_peitoral_anao,
           'calcas_lizardfolk': EN.armor_calcas_lizardfolk, 'botas_kobold': EN.armor_botas_kobold}
VISIVEL = {'capacete': {'head'}, 'peitoral': {'body', 'right_arm', 'left_arm'}, 'calcas': {'body', 'right_leg', 'left_leg'}, 'botas': {'right_leg', 'left_leg'}}
TUDO = {'head', 'body', 'right_arm', 'left_arm', 'right_leg', 'left_leg'}
TOM = {'kobold': 0.88, 'elfo': 0.86, 'lizardfolk': 0.86, 'exilado': 0.84}
RACHAS = {'goblin': 0.7, 'kobold': 0.55, 'lizardfolk': 0.4, 'anao': 0.4, 'elfo': 0.25, 'orc': 0.8, 'morto': 0.9, 'exilado': 0.45}


def peca(povo, slot):
    nome = f'{slot}_{povo}'
    b = base(povo, slot)
    if nome in ANTIGAS:
        s = ANTIGAS[nome](b)
    else:
        s = EntityModelSpec(nome, EN.camel(nome), CUBOS[nome](), deformation=0.5 if slot == 'calcas' else 1.0, base_texture=b)
    s.allocate()
    s.tex = envelhecer(s.texture(), 700 + POVOS.index(povo) * 10 + SLOTS.index(slot), tom=TOM.get(povo, 0.92), rachas=RACHAS[povo], contraste=0.85)
    if povo in ('kobold', 'elfo'):                       # cobre e folha saem vivos demais: um pouco de sujeira por igual
        s.tex[..., :3] = s.tex[..., :3] * 0.80 + np.array((10, 8, 8))
    s.slot, s.povo = slot, povo
    return s


def todas():
    return [peca(p, s) for p in POVOS for s in SLOTS]


def elementos(spec):
    """Para as previas: so as partes que esta peca cobre, com a textura em dobro."""
    els = spec.elements(spec.name, hidden=TUDO - VISIVEL[spec.slot])
    for e in els:
        e['uv'] = {k: tuple(2 * n for n in v) for k, v in e['uv'].items()}
    return els


def icone(spec, lado=32):
    """O modelo de frente, no jeito dos icones do jogo: pernas separadas, mangas curtas, contorno escuro."""
    els = []
    vao = {'botas': 2.0, 'calcas': 1.7, 'peitoral': 0.0, 'capacete': 0.0}[spec.slot]
    for parte in VISIVEL[spec.slot]:
        dx = -vao if parte == 'right_leg' else vao if parte == 'left_leg' else 0.0
        for e in spec.elements(spec.name, hidden=TUDO - {parte}):
            e['uv'] = {k: tuple(2 * n for n in v) for k, v in e['uv'].items()}
            if 'arm' in parte and e['f'][1] < 17:                        # manga curta
                corte = (18.5 - e['f'][1]) / (e['t'][1] - e['f'][1])
                if e['t'][1] <= 18.5:
                    continue
                e['f'] = [e['f'][0], 18.5, e['f'][2]]
                for lado_ in ('north', 'south', 'west', 'east'):
                    u0, v0, u1, v1 = e['uv'][lado_]
                    e['uv'][lado_] = (u0, v0, u1, v0 + (v1 - v0) * (1 - corte))
            if spec.slot in ('botas', 'calcas') and dx:
                if spec.slot == 'botas' and e['t'][1] - e['f'][1] > 11:  # so o cano da bota
                    e['t'] = [e['t'][0], 7.5, e['t'][2]]
                    for lado_ in ('north', 'south', 'west', 'east'):
                        u0, v0, u1, v1 = e['uv'][lado_]
                        e['uv'][lado_] = (u0, v0 + (v1 - v0) * 0.5, u1, v1)
                if spec.slot == 'calcas' and e['f'][1] < 3 and e['t'][1] - e['f'][1] > 11:
                    e['f'] = [e['f'][0], 3.0, e['f'][2]]
                    for lado_ in ('north', 'south', 'west', 'east'):
                        u0, v0, u1, v1 = e['uv'][lado_]
                        e['uv'][lado_] = (u0, v0, u1, v0 + (v1 - v0) * 0.75)
                e['f'], e['t'] = [e['f'][0] + dx, *e['f'][1:]], [e['t'][0] + dx, *e['t'][1:]]
                if e.get('rotation'):
                    o = e['rotation']['origin']
                    e['rotation'] = dict(e['rotation'], origin=[o[0] + dx, o[1], o[2]])
            if 'body' == parte and spec.slot == 'calcas' and e['t'][1] - e['f'][1] > 11:
                e['t'] = [e['t'][0], 16.6, e['t'][2]]                    # so o cos
                for lado_ in ('north', 'south', 'west', 'east'):
                    u0, v0, u1, v1 = e['uv'][lado_]
                    e['uv'][lado_] = (u0, v0 + (v1 - v0) * 0.62, u1, v1)
            els.append(e)
    lo, hi = np.min([e['f'] for e in els], 0), np.max([e['t'] for e in els], 0)
    span = max(hi[0] - lo[0], hi[1] - lo[1], 13) + 2.4
    olho = view(24, -20) if spec.slot == 'botas' else view(8, -12)
    im = np.array(raycast(els, {spec.name: spec.tex}, olho, lado, span=span, center=tuple((lo + hi) / 2))).astype(float)
    cheio = im[..., 3] > 127
    im[~cheio] = 0
    im[cheio, 3] = 255
    im[..., :3] = np.clip(im[..., :3] * 1.18, 0, 255)
    borda = np.zeros_like(cheio)
    livre = np.pad(cheio, 1)
    for dy, dx in ((0, 1), (0, -1), (1, 0), (-1, 0)):
        borda |= livre[1 + dy:1 + dy + lado, 1 + dx:1 + dx + lado]
    borda &= ~cheio
    im[borda] = (20, 16, 18, 255)
    return im
