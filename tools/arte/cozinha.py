"""
Cozinha: carnes que os bichos deixam, pratos que misturam coisas do mod com as do jogo, o Banquete dos Povos e os textos.
Chamado por gerar_arte.py, depois das tabelas de despojos dos bichos.
"""
import json
import math
import os

import numpy as np

import blocos_3d as BL
import feras as FR
import materiais as MT
from arte_base import RAMPS
from forja import ASSETS, DATA, gravar, salvar
from rustico import envelhecer

MOD = 'povosdomundo:'
P = FR._ponto


# ------------------------------------------------------------------ desenho
def _massa(im, cx, cy, rx, ry, rampa, giro=0.0, ruido=0.0, base=3.0, seed=1):
    """Mancha oval com luz de cima e da esquerda. giro em radianos."""
    c, s, rampa = math.cos(giro), math.sin(giro), RAMPS[rampa]
    rnd = np.random.RandomState(seed)
    for y in range(32):
        for x in range(32):
            dx, dy = x - cx, y - cy
            a, b = (dx * c + dy * s) / rx, (dy * c - dx * s) / ry
            d = a * a + b * b
            if d <= 1 + ruido * math.sin(math.atan2(b, a) * 5 + seed):
                n = base - (dx / rx + dy / ry) * .95 - (d > .72) * .8 + rnd.uniform(-.45, .45)
                im[y, x] = (*rampa[int(np.clip(round(n), 0, len(rampa) - 1))], 255)


def _risco(im, x0, y0, x1, y1, rampa, grosso=1, tom=3):
    n = int(max(abs(x1 - x0), abs(y1 - y0)) * 2) + 1
    for k in range(n + 1):
        x, y = x0 + (x1 - x0) * k / n, y0 + (y1 - y0) * k / n
        for g in range(grosso):
            for h in range(grosso):
                P(im, round(x + g), round(y + h), RAMPS[rampa][int(np.clip(tom - (g + h > 0) + (k % 5 == 0), 0, len(RAMPS[rampa]) - 1))])


def _fim(im, seed):
    return MT._contorno(envelhecer(im, seed, escala=1, tom=1.0, rachas=.25, contraste=.35))


def _grelha(im):
    """Marcas escuras da grelha sobre o que ja esta pintado de carne."""
    for y in range(32):
        for x in range(32):
            if im[y, x, 3] and (x + y) % 6 == 0:
                im[y, x, :3] *= .55


def auroque(assada):
    im, carne, gordura = np.zeros((32, 32, 4)), 'jakfogo' if assada else 'tripa', 'ursoclaro' if assada else 'candle'
    _massa(im, 15.5, 16, 13, 11, gordura, -.4, .07, 2.2 if assada else 1.8)
    _massa(im, 15.5, 16, 11, 9, carne, -.4, .07, 3)
    if assada:
        _grelha(im)
    for k in range(4):                                                    # veios de gordura
        _risco(im, 8 + k * 3, 20 - k, 11 + k * 3, 15 - k, gordura, 1, 2)
    _risco(im, 13, 9, 17, 20, 'bone', 3, 4); _risco(im, 9, 12, 18, 9, 'bone', 3, 4)
    P(im, 14, 14, RAMPS['tripa'][1]); P(im, 15, 15, RAMPS['tripa'][1])
    return _fim(im, 2001)


def javali(assada):
    im = np.zeros((32, 32, 4))
    _risco(im, 20, 20, 27, 27, 'bone', 3, 4); _massa(im, 28, 25, 2.4, 2, 'bone'); _massa(im, 25, 28, 2, 2.4, 'bone')
    _massa(im, 13, 13, 11.5, 9, 'jakfogo' if assada else 'tripa', .78, .05, 3.2 if assada else 2.8, 4)
    if assada:
        _grelha(im)
    _massa(im, 8, 8, 4, 6, 'ursoclaro' if assada else 'candle', .78, 0, 2.4); _massa(im, 8, 8, 2.6, 4.4, 'jakfogo' if assada else 'tripa', .78, 0, 4)
    _massa(im, 8, 8, 1.2, 1.6, 'bone', .78, 0, 4)
    if not assada:                                                        # cerdas que sobraram
        for x, y in ((14, 6), (18, 9), (20, 13), (12, 20), (16, 21), (9, 18)):
            _risco(im, x, y, x + 1, y - 2, 'breu', 1, 2)
    return _fim(im, 2002)


def crocodilo(assada):
    im = np.zeros((32, 32, 4))
    for cx, cy, r, a in ((21, 10, 8, 7), (14, 16, 8.5, 7.5), (8, 22, 7, 6.5)):      # tres postas da cauda
        _massa(im, cx + 1.5, cy - 1.5, r, a, 'lobobarro' if assada else 'crocolodo', .7, .06, 2.6)
        _massa(im, cx, cy + .6, r - 1.6, a - 1.8, 'ursoclaro' if assada else 'candle', .7, 0, 3.4 if assada else 2.4)
        _massa(im, cx, cy + .6, (r - 1.6) * .55, (a - 1.8) * .5, 'cascobicho' if assada else 'dwarfskin', .7, 0, 4)
        P(im, round(cx), round(cy + .6), RAMPS['bone'][5]); P(im, round(cx) + 1, round(cy + .6), RAMPS['bone'][3])
    for k, (x, y) in enumerate(((13, 5), (17, 2), (24, 2), (28, 6), (6, 12), (2, 17))):      # crista
        _risco(im, x, y, x + 1, y + 2, 'crocolodo' if not assada else 'lobobarro', 2, 1)
    return _fim(im, 2003)


def perna_aranha(assada):
    im = np.zeros((32, 32, 4))
    casca = 'rubra' if assada else 'courobreu'
    _massa(im, 9, 22, 6.5, 3.6, casca, -.9, 0, 3); _massa(im, 14, 11, 7, 3, casca, -.55, 0, 3); _massa(im, 23, 12, 7, 2.2, casca, .9, 0, 3); _massa(im, 28, 20, 1.6, 5, casca, -.1, 0, 3)
    _massa(im, 6, 27, 3.4, 2.4, 'ursoclaro' if assada else 'candle', -.9, 0, 4)
    for x, y, t in ((11, 15, 4), (18, 7, 4), (26, 14, 3)):                 # cristais nas juntas
        for k in range(t):
            _risco(im, x - k // 2, y - t + k, x + k // 2, y - t + k, 'amethyst', 1, 5 - k)
    for x, y in ((8, 18), (12, 24), (13, 13), (20, 14), (25, 9)):
        P(im, x, y, RAMPS['breu'][0])
    return _fim(im, 2004)


def troll(assada):
    im = np.zeros((32, 32, 4))
    _massa(im, 15, 17, 13, 10, 'jakfogo' if assada else 'bluecloth', .2, .12, 2.6 if assada else 3.2, 7)
    _massa(im, 18, 19, 8, 6, 'jakfogo' if assada else 'exilskin', .2, .1, 4, 3)
    if assada:
        _grelha(im)
    for x, y, r in ((9, 13, 2.2), (20, 11, 1.8), (13, 22, 1.8), (23, 19, 1.5)):      # verrugas
        _massa(im, x, y, r, r, 'orcbrown' if assada else 'couroazul', 0, 0, 4)
    if not assada:
        for x in range(4, 16):
            for y in range(6, 10):
                if im[y, x, 3] or (y == 8 and x > 6):
                    P(im, x, y + (x % 3 == 0), RAMPS['musgo'][2 + (x * y) % 3])
    _risco(im, 24, 23, 28, 27, 'bone', 3, 4)
    return _fim(im, 2005)


def caranguejo(assada):
    im, casca = np.zeros((32, 32, 4)), 'jakfogo' if assada else 'rubra'
    _massa(im, 7, 25, 5, 3.4, casca, -.8, 0, 3); _massa(im, 12, 18, 5.4, 4, casca, -.9, 0, 3)
    _massa(im, 4, 28, 2.4, 2, 'ursoclaro' if assada else 'candle', 0, 0, 4)
    _massa(im, 20, 13, 8.5, 6.4, casca, -.6, .05, 3, 3); _massa(im, 26, 6, 5.4, 2.6, casca, -1.0, 0, 3); _massa(im, 17, 6, 5, 2.2, casca, -1.2, 0, 3)
    for x, y in ((20, 8), (22, 6), (18, 9), (24, 9)):                      # dentes da pinca
        _massa(im, x, y, 1.1, 1.1, 'bone', 0, 0, 4)
    if assada:
        _grelha(im)
    for x, y in ((18, 15), (22, 12), (24, 15), (11, 17), (15, 13)):
        P(im, x, y, RAMPS['bone'][3])
    return _fim(im, 2006)


def _tigela(im, conteudo, tom=3):
    """Tigela de madeira lascada, com o caldo ate a borda."""
    for y in range(15, 29):
        r = 13 - max(0, y - 18) ** 1.7 * .22
        for x in range(32):
            if abs(x - 15.5) <= r:
                im[y, x] = (*RAMPS['darkwood'][int(np.clip(round(3.4 - (x - 15.5) * .13 - (y - 15) * .12 + math.sin(y * 2 + x * .3) * .5), 0, 5))], 255)
    _massa(im, 15.5, 15, 13.5, 5.4, 'wood', 0, 0, 3)
    _massa(im, 15.5, 15, 11.8, 4.2, conteudo, 0, 0, tom, 9)


def ensopado():
    im = np.zeros((32, 32, 4)); _tigela(im, 'jakfogo', 2.4)
    for x, y, m in ((8, 14, 'jakbrasa'), (13, 12, 'rubra'), (18, 16, 'straw'), (22, 13, 'jakbrasa'), (12, 17, 'straw'), (24, 16, 'rubra')):
        _massa(im, x, y, 2.6, 1.9, m, 0, 0, 3)
    _risco(im, 16, 2, 19, 13, 'bone', 3, 4); _massa(im, 16, 3, 2.6, 1.8, 'bone')
    for x, y in ((10, 11), (20, 11), (15, 15), (23, 18)):
        P(im, x, y, RAMPS['musgo'][5])
    return _fim(im, 2010)


def moqueca():
    im = np.zeros((32, 32, 4)); _tigela(im, 'jakbrasa', 2)
    for x, y in ((9, 13), (17, 11), (21, 15)):
        _massa(im, x, y, 3.6, 2.4, 'candle', .3, 0, 2.4); P(im, x, y, RAMPS['bone'][5])
    for x, y in ((13, 15), (24, 12), (16, 17)):
        _massa(im, x, y, 1.8, 1.4, 'rubra', 0, 0, 4)
    _risco(im, 4, 10, 12, 4, 'leaves', 2, 3); _risco(im, 12, 4, 14, 9, 'leaves', 2, 2)
    for x, y in ((12, 11), (19, 18), (7, 16), (20, 12)):
        P(im, x, y, RAMPS['leaves'][5])
    return _fim(im, 2011)


def caldo():
    im = np.zeros((32, 32, 4)); _tigela(im, 'amethyst', 2.6)
    _massa(im, 12, 9, 6, 2, 'rubra', -.8, 0, 3); _massa(im, 21, 9, 6, 1.8, 'rubra', .9, 0, 3)
    for x, y in ((15, 14), (9, 16), (22, 15)):
        for k in range(3):
            _risco(im, x - k // 2, y - 3 + k, x + k // 2, y - 3 + k, 'prisma', 1, 5 - k)
    _massa(im, 18, 17, 2.4, 1.5, 'gold', 0, 0, 4)
    return _fim(im, 2012)


def espetinho():
    im = np.zeros((32, 32, 4))
    _risco(im, 2, 29, 29, 2, 'darkwood', 2, 4)
    for x, y, m, r in ((9, 22, 'jakfogo', 4.4), (13.5, 17.5, 'cloth', 2.6), (17.5, 13.5, 'jakfogo', 4.4), (22, 9, 'rubra', 2.8), (25, 6, 'jakfogo', 2.8)):
        _massa(im, x, y, r, r * .85, m, -.78, .08, 3.4, int(x))
    _massa(im, 13.5, 17.5, 1.2, 1.2, 'ursoclaro', 0, 0, 4)
    for x, y in ((8, 20), (17, 11), (19, 15), (24, 5)):
        P(im, x, y, RAMPS['breu'][1])
    return _fim(im, 2013)


def torta():
    im = np.zeros((32, 32, 4))
    for y in range(16, 27):
        for x in range(32):
            if abs(x - 15.5) <= 13 - (y - 16) * .35:
                im[y, x] = (*RAMPS['ferrugem'][int(np.clip(round(3 - (x - 15.5) * .12 - (x % 4 == 0) * 1.4), 0, 5))], 255)
    _massa(im, 15.5, 14, 14, 8, 'jakbrasa', 0, .03, 2.6)
    _massa(im, 15.5, 13.4, 11.4, 5.8, 'straw', 0, 0, 3.4)
    for k in (-6, 0, 6):                                                  # tiras da massa
        _risco(im, 9 + k, 18, 17 + k, 8, 'ursoclaro', 2, 4); _risco(im, 14 + k, 8, 21 + k, 18, 'ursoclaro', 2, 3)
    _massa(im, 21, 10, 5, 3.4, 'jakfogo', 0, .1, 2.4); _massa(im, 22, 10, 2, 1.4, 'jakfogo', 0, 0, 4)      # a fatia que faltou
    return _fim(im, 2014)


def pao():
    im = np.zeros((32, 32, 4))
    _massa(im, 16, 15, 12.5, 8, 'jakbrasa', -.35, .02, 2.8)
    _massa(im, 15, 13, 9, 4.6, 'straw', -.35, 0, 4)
    for k in range(3):
        _risco(im, 9 + k * 5, 17 - k * 2, 13 + k * 5, 10 - k * 2, 'jakfogo', 2, 2)
    for t in range(26):                                                   # folha enrolada e fio dourado
        x = 3 + t
        for g in range(6):
            y = 20 - t * .36 + g
            if im[int(y), x, 3] or g < 5:
                P(im, x, round(y), RAMPS['cloth'][int(np.clip(4 - g * .6 - (t % 6 == 0), 0, 5))])
    for k in range(12):
        P(im, 14 + (k % 2), 11 + k, RAMPS['gold'][4 - k % 2])
    for x, y in ((12, 9), (18, 7), (22, 8)):
        P(im, x, y, RAMPS['flame'][2])
    return _fim(im, 2015)


def assado():
    im = np.zeros((32, 32, 4))
    for y in range(20, 28):
        for x in range(2, 30):
            if not (y in (20, 27) and x in (2, 29)):
                im[y, x] = (*RAMPS['wood'][int(np.clip(3 - (y - 20) * .3 + math.sin(x * .7) * .7, 0, 5))], 255)
    _massa(im, 15, 15, 11.5, 8, 'jakfogo', .1, .08, 3.4, 5); _grelha(im)
    _massa(im, 13, 12, 6, 2.6, 'jakbrasa', .1, 0, 3.6)                    # mel escorrendo
    for x, a in ((8, 5), (12, 7), (17, 4)):
        _risco(im, x, 13, x, 13 + a, 'gold', 1, 4)
    _massa(im, 24, 21, 3.4, 3.2, 'rubra', 0, 0, 3.6); _risco(im, 24, 18, 25, 16, 'darkwood', 1, 3)
    _massa(im, 6, 22, 2.8, 2.4, 'straw', 0, 0, 3)
    for x, y in ((10, 22), (19, 23), (14, 24), (21, 25)):
        _massa(im, x, y, 1.8, 1, 'leaves', .4, 0, 4)
    return _fim(im, 2016)


CARNES = {'carne_auroque': auroque, 'carne_javali': javali, 'cauda_crocodilo': crocodilo, 'perna_aranha': perna_aranha, 'carne_troll': troll, 'pata_caranguejo': caranguejo}
PRATOS = {'ensopado_acampamento': ensopado, 'moqueca_brejo': moqueca, 'caldo_cristal': caldo, 'espetinho_goblin': espetinho, 'torta_ana': torta, 'pao_viagem': pao, 'assado_troll': assado}


def banquete():
    """Quatro modelos: a mesa vai esvaziando de duas em duas porcoes."""
    for n in range(1, 5):
        nome = f'banquete_{n}'
        uv = BL.folha(nome + '_detalhe', dict(tabua='darkwood', borda='wood', carne='jakfogo', osso='bone', pao='jakbrasa', miolo='straw', maca='rubra', folha='leaves', caneca='ferrugem', caldo='jakbrasa', queijo='gold', vela='candle', fogo='flame', uva='amethyst'))
        b = BL.Bloco(nome, uv, {'particle': BL.P + nome + '_detalhe'})
        b.caixa([1, 2, 1], [15, 3.4, 15], 'tabua'); b.caixa([.4, 1.6, 2], [15.6, 3, 4], 'borda'); b.caixa([.4, 1.6, 12], [15.6, 3, 14], 'borda')
        for x in (1.6, 12.4):
            for z in (1.6, 12.4):
                b.caixa([x, 0, z], [x + 2, 2, z + 2], 'borda')
        r = (1.6, 2.6, 3.6, 4.4)[n - 1]                                    # assado do meio
        b.caixa([8 - r, 3.4, 8 - r * .7], [8 + r, 3.4 + r * 1.1, 8 + r * .7], 'carne'); b.caixa([8 - r * .7, 3.4 + r * .9, 8 - r * .5], [8 + r * .7, 3.4 + r * 1.45, 8 + r * .5], 'carne')
        b.caixa([8 + r, 4.4, 7.4], [8 + r + 2.2, 5.6, 8.6], 'osso'); b.caixa([8 + r + 1.6, 4, 7], [8 + r + 2.8, 6, 9], 'osso')
        for x, z, g in ((4, 5.2, 22.5), (11, 10, -22.5), (5, 10.4, 45)):
            b.caixa([x, 3.4, z], [x + 2.4, 3.9, z + 1.4], 'folha', ('y', g))
        if n >= 2:
            b.caixa([2, 3.4, 10.4], [6, 5.6, 13], 'pao', ('y', 22.5)); b.caixa([2.6, 5.4, 11], [5.4, 6, 12.4], 'miolo', ('y', 22.5))
            b.caixa([11.6, 3.4, 2.4], [13.8, 5.4, 4.6], 'maca'); b.caixa([12.4, 5.4, 3.2], [12.9, 6.4, 3.7], 'tabua')
        if n >= 3:
            b.caixa([2, 3.4, 2.4], [4.6, 6.6, 5], 'caneca'); b.caixa([2.4, 6.2, 2.8], [4.2, 6.9, 4.6], 'vela'); b.caixa([4.6, 4.2, 3.4], [5.4, 5.8, 4], 'caneca')
            b.caixa([10.4, 3.4, 11.2], [14, 5.2, 13.6], 'queijo', ('y', -22.5))
        if n == 4:
            for x, y, z in ((6.4, 3.4, 2), (7.6, 3.4, 2.4), (7, 3.4, 3.2), (7, 4.4, 2.5)):
                b.caixa([x, y, z], [x + 1.2, y + 1.2, z + 1.2], 'uva')
            b.caixa([12.6, 3.4, 7], [13.8, 7.4, 8.2], 'vela'); b.caixa([12.95, 7.4, 7.35], [13.45, 8.4, 7.85], 'fogo', brilha=True)
        b.gravar()
    gravar(os.path.join(ASSETS, 'blockstates/banquete.json'), {'variants': {f'porcoes={i}': {'model': f'{BL.P}banquete_{(i + 1) // 2}'} for i in range(1, 9)}})
    gravar(os.path.join(ASSETS, 'models/item/banquete.json'), {'parent': BL.P + 'banquete_4', 'display': {'gui': {'rotation': [35, 225, 0], 'translation': [0, 2, 0], 'scale': [.66, .66, .66]}}})


# ------------------------------------------------------------------ textos
I, D, K = 'item.povosdomundo.', 'tooltip.povosdomundo.', 'cozinha.povosdomundo.'
TEXTOS = {
    'pt_br': {
        **{I + a: b for a, b in {
            'carne_auroque': 'Costela de Auroque', 'carne_auroque_assada': 'Costela de Auroque Assada', 'carne_javali': 'Pernil de Javali', 'carne_javali_assada': 'Pernil de Javali Assado',
            'cauda_crocodilo': 'Cauda de Crocodilo', 'cauda_crocodilo_assada': 'Cauda de Crocodilo Assada', 'perna_aranha': 'Perna de Aranha de Cristal', 'perna_aranha_assada': 'Perna de Aranha Assada',
            'carne_troll': 'Carne de Troll', 'carne_troll_assada': 'Carne de Troll Assada', 'pata_caranguejo': 'Pata de Caranguejo', 'pata_caranguejo_assada': 'Pata de Caranguejo Assada', 'ensopado_acampamento': 'Ensopado do Acampamento', 'moqueca_brejo': 'Moqueca do Brejo', 'caldo_cristal': 'Caldo de Cristal',
            'espetinho_goblin': 'Espetinho Goblin', 'torta_ana': 'Torta Anã', 'pao_viagem': 'Pão de Viagem Élfico', 'assado_troll': 'Assado de Troll'}.items()},
        **{D + a: b for a, b in {
            'carne_auroque': 'Alimenta uma família. Ou um orc.', 'carne_javali': 'Ainda tem cerda.', 'cauda_crocodilo': 'Tem gosto de galinha. Dizem.', 'perna_aranha': 'Crua, faz mal.', 'carne_troll': 'Continua se mexendo. Não coma crua.', 'pata_caranguejo': 'Quebre a casca antes.',
            'ensopado_acampamento': 'Ferve desde ontem.', 'moqueca_brejo': 'O brejo inteiro numa tigela.', 'caldo_cristal': 'Brilha no escuro. Você também.', 'espetinho_goblin': 'Come-se correndo. Melhor não perguntar o que é.',
            'torta_ana': 'Um pedaço vale um turno na mina.', 'pao_viagem': 'Leve, doce e dura a estrada inteira.', 'assado_troll': 'A carne ainda cicatriza. Dentro de você.', 'banquete': 'Coloque no chão e chame os amigos: 8 porções.'}.items()},
        'block.povosdomundo.banquete': 'Banquete dos Povos', K + 'cheio': 'Você não aguenta mais nem uma garfada.',
    },
    'en_us': {
        **{I + a: b for a, b in {
            'carne_auroque': 'Raw Aurochs Rib', 'carne_auroque_assada': 'Roast Aurochs Rib', 'carne_javali': 'Raw Boar Ham', 'carne_javali_assada': 'Roast Boar Ham',
            'cauda_crocodilo': 'Raw Crocodile Tail', 'cauda_crocodilo_assada': 'Roast Crocodile Tail', 'perna_aranha': 'Crystal Spider Leg', 'perna_aranha_assada': 'Roast Spider Leg',
            'carne_troll': 'Raw Troll Meat', 'carne_troll_assada': 'Roast Troll Meat', 'pata_caranguejo': 'Crab Claw', 'pata_caranguejo_assada': 'Roast Crab Claw', 'ensopado_acampamento': 'Camp Stew', 'moqueca_brejo': 'Marsh Moqueca', 'caldo_cristal': 'Crystal Broth',
            'espetinho_goblin': 'Goblin Skewer', 'torta_ana': 'Dwarven Pie', 'pao_viagem': 'Elven Travel Bread', 'assado_troll': 'Troll Roast'}.items()},
        **{D + a: b for a, b in {
            'carne_auroque': 'Feeds a family. Or one orc.', 'carne_javali': 'Bristles included.', 'cauda_crocodilo': 'Tastes like chicken. They say.', 'perna_aranha': 'Harmful when raw.', 'carne_troll': 'Still moving. Do not eat it raw.', 'pata_caranguejo': 'Crack the shell first.',
            'ensopado_acampamento': 'Boiling since yesterday.', 'moqueca_brejo': 'The whole marsh in a bowl.', 'caldo_cristal': 'Glows in the dark. So will you.', 'espetinho_goblin': 'Eaten on the run. Better not ask.',
            'torta_ana': 'One slice is worth a shift in the mine.', 'pao_viagem': 'Light, sweet, and lasts the whole road.', 'assado_troll': 'The meat still heals. Inside you.', 'banquete': 'Place it and call your friends: 8 servings.'}.items()},
        'block.povosdomundo.banquete': 'Feast of the Peoples', K + 'cheio': 'You cannot take another bite.',
    },
}


def _despojo(bicho, item, a, b):
    """Junta a carne aos despojos que o bicho ja tem; quem morre queimando ja sai assado."""
    p = os.path.join(DATA, f'loot_tables/entities/{bicho}.json')
    t = json.load(open(p, encoding='utf-8'))
    t['pools'] = [q for q in t.get('pools', []) if MOD + item not in json.dumps(q)] + [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': MOD + item, 'functions': [
        {'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': a, 'max': b}},
        {'function': 'minecraft:furnace_smelt', 'conditions': [{'condition': 'minecraft:entity_properties', 'entity': 'this', 'predicate': {'flags': {'is_on_fire': True}}}]},
        {'function': 'minecraft:looting_enchant', 'count': {'type': 'minecraft:uniform', 'min': 0, 'max': 1}}]}]}]
    gravar(p, t)


def receitas():
    r = lambda nome, d: gravar(os.path.join(DATA, f'recipes/{nome}.json'), d)
    v, m, tag = (lambda i: {'item': 'minecraft:' + i}), (lambda i: {'item': MOD + i}), (lambda i: {'tag': i})
    for c in CARNES:
        for tipo, tempo, fim in (('smelting', 200, ''), ('smoking', 100, '_defumador'), ('campfire_cooking', 600, '_fogueira')):
            r(c + '_assada' + fim, {'type': 'minecraft:' + tipo, 'category': 'food', 'ingredient': m(c), 'result': MOD + c + '_assada', 'experience': .35, 'cookingtime': tempo})
    gravar(os.path.join(DATA, 'tags/items/carnes_assadas.json'), {'values': [MOD + c + '_assada' for c in CARNES if c != 'perna_aranha']})
    s = lambda nome, n, *de: r(nome, {'type': 'minecraft:crafting_shapeless', 'category': 'misc', 'ingredients': list(de), 'result': {'item': MOD + nome, 'count': n}})
    s('ensopado_acampamento', 1, m('carne_auroque_assada'), v('baked_potato'), v('carrot'), v('brown_mushroom'), v('bowl'))
    s('moqueca_brejo', 1, m('cauda_crocodilo_assada'), v('beetroot'), v('kelp'), v('cod'), v('bowl'))
    s('caldo_cristal', 1, m('perna_aranha_assada'), v('amethyst_shard'), v('golden_carrot'), v('bowl'))
    s('espetinho_goblin', 3, tag(MOD + 'carnes_assadas'), v('red_mushroom'), v('carrot'), v('stick'), v('stick'), v('stick'))
    s('torta_ana', 2, m('carne_javali_assada'), v('wheat'), v('egg'), v('brown_mushroom'), v('potato'))
    s('pao_viagem', 2, m('seda_elfica'), v('wheat'), v('wheat'), v('honey_bottle'), v('glow_berries'))
    s('assado_troll', 1, m('carne_troll_assada'), v('honey_bottle'), v('apple'), v('baked_potato'))
    r('banquete', {'type': 'minecraft:crafting_shaped', 'category': 'misc', 'pattern': ['PCT', 'MJB', 'SSS'], 'key': {
        'P': m('pao_viagem'), 'C': v('candle'), 'T': m('torta_ana'), 'M': v('apple'), 'J': m('carne_auroque_assada'), 'B': m('carne_javali_assada'), 'S': tag('minecraft:wooden_slabs')}, 'result': {'item': MOD + 'banquete'}})


def gerar():
    sprites = {n + f: fn(a) for n, fn in CARNES.items() for f, a in (('', False), ('_assada', True))} | {n: fn() for n, fn in PRATOS.items()}
    for nome, im in sprites.items():
        salvar(im, 'item', nome + '.png')
        gravar(os.path.join(ASSETS, f'models/item/{nome}.json'), {'parent': 'item/generated', 'textures': {'layer0': MOD + 'item/' + nome}})
    banquete()
    receitas()
    gravar(os.path.join(DATA, 'loot_tables/blocks/banquete.json'), {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': MOD + 'banquete'}],
           'conditions': [{'condition': 'minecraft:block_state_property', 'block': MOD + 'banquete', 'properties': {'porcoes': '8'}}]}]})
    for bicho, item, a, b in (('auroque', 'carne_auroque', 2, 4), ('javali', 'carne_javali', 1, 2), ('crocodilo', 'cauda_crocodilo', 1, 2), ('aranha_cristal', 'perna_aranha', 1, 3), ('troll', 'carne_troll', 1, 3), ('caranguejo', 'pata_caranguejo', 1, 2)):
        _despojo(bicho, item, a, b)
    for lang, t in TEXTOS.items():
        p = os.path.join(ASSETS, 'lang', lang + '.json')
        d = json.load(open(p, encoding='utf-8'))
        d.update(t)
        json.dump(d, open(p, 'w', encoding='utf-8'), ensure_ascii=False, indent=2)
