"""
Bichos pequenos de habitat: caranguejo, tatu-bola, marreco, esquilo, pinguim, escorpiao e ratazana. Modelos, despojos, nascimento e textos.
Chamado por gerar_arte.py.
"""
import json
import math
import os

import criaturas as CK
import feras as FR
from forja import ASSETS, DATA, gravar

C, Part = CK.C, CK.Part
PI = math.pi
MOD = 'povosdomundo:'


def _quatro(x, y, z0, z1):
    return [Part('perna_fe', (-x, y, z0), kind='leg', phase=0.0), Part('perna_fd', (x, y, z0), kind='leg', phase=PI), Part('perna_te', (-x, y, z1), kind='leg', phase=PI), Part('perna_td', (x, y, z1), kind='leg', phase=0.0)]


def caranguejo():
    """Anda de lado de verdade: os olhos ficam para um lado e as pernas empurram para a frente do jogo. Uma pinca bem maior que a outra."""
    parts = [Part('body', (0, 19, 0)), Part('olhos', (0, 19, 0))]
    cubes = [C('body', 'casco', (-5, -3, -6), (9, 4, 12), 'casca'), C('body', 'casco_alto', (-3.5, -4, -4.5), (7, 1, 9), 'casca'), C('body', 'ventre', (-4, 1, -5), (7, 1, 10), 'claro'), C('body', 'beira', (3.4, -2, -5), (2, 2, 10), 'casca'),
             C('body', 'craca_1', (-3, -5.4, 1), (2, 2, 2), 'craca'), C('body', 'craca_2', (0, -5, 3), (2, 1, 1), 'craca'), C('body', 'alga', (-4, -4.6, -3), (4, 1, 3), 'alga')]
    for s in (-1, 1):
        n = 'ed'[s > 0]
        g = s < 0                                                          # a pinca grande
        cubes += [C('olhos', f'haste_{n}', (4, -5, s * 2 - .5), (1, 3, 1), 'casca'), C('olhos', f'olho_{n}', (3.6, -6.4, s * 2 - 1), (2, 2, 2), 'olho'),
                  C('body', f'braco_{n}', (2, -1.5, s * 6.5 - 1), (6, 2, 2), 'casca'),
                  C('body', f'pinca_{n}', (7, -4 if g else -2.6, s * 6.5 - 2), (5 if g else 3, 5 if g else 3, 3), 'casca'),
                  C('body', f'dedo_{n}', (9, -7 if g else -4.6, s * 6.5 - 1.5), (4 if g else 2, 2, 2), 'claro', pose=(0, 0, 0, 0, 0, .12))]
    for i, z in enumerate((-4.5, -1.5, 1.5, 4.5)):
        for lado, sx in (('e', -1), ('d', 1)):
            nome = f'perna_{lado}{i}'
            parts.append(Part(nome, (sx * 3.4, 19.5, z), rot=(0, 0, .75 * sx), kind='spider', phase=(i % 2) * PI + (0 if sx < 0 else PI)))
            cubes.append(C(nome, 'perna', (-7, -.5, -.5) if sx < 0 else (0, -.5, -.5), (7, 1, 1), 'casca', mirror=sx > 0))
    pal = [dict(casca='rubra', claro='ursoclaro', craca='bone', alga='musgo', olho='breu'), dict(casca='couroazul', claro='candle', craca='bone', alga='musgo', olho='breu')]
    return CK.Bicho('caranguejo', 'caranguejo', parts, cubes, pal, scale=(.75, .75, .75), hitbox=(.8, .5))


def tatu():
    """Placas em telha, focinho fino. Com medo vira a bola, que e uma parte a mais do modelo."""
    olho = (["...", ".B.", "..."], {'B': ('breu', 0)})
    parts = [Part('body', (0, 18, 0), kind='corpo'), Part('head', (0, 18, -6), kind='head'), Part('cauda', (0, 18, 7), rot=(-.35, 0, 0), kind='tail'), Part('bola', (0, 18, 0), kind='bola')] + _quatro(3, 20, -4, 4)
    cubes = [C('body', 'miolo', (-4, -3, -6), (8, 6, 13), 'pele')]
    for i, (z, l, a) in enumerate(((-6.6, 9, 6), (-4.2, 10, 7), (-2, 11, 8), (.2, 11, 8), (2.4, 11, 7), (4.6, 10, 6), (6.6, 8, 5))):
        cubes.append(C('body', f'placa_{i}', (-l / 2, 2.4 - a, z), (l, a, 2), 'casca'))
    cubes += [C('head', 'cranio', (-2, -2, -4), (4, 4, 4), 'pele', face={'west': olho, 'east': olho}), C('head', 'capacete', (-2.5, -3, -3.4), (5, 2, 4), 'casca'), C('head', 'focinho', (-1, -.4, -8), (2, 2, 4), 'pele', face={'south': (["NN", ".."], {'N': ('breu', 0)})}),
              C('head', 'orelha_e', (-2.6, -6, -1), (2, 4, 1), 'pele'), C('head', 'orelha_d', (.6, -6, -1), (2, 4, 1), 'pele'),
              C('cauda', 'rabo_1', (-1, -1, 0), (2, 2, 4), 'casca'), C('cauda', 'rabo_2', (-.5, -.5, 4), (1, 1, 5), 'casca'),
              C('bola', 'bola', (-5, -4, -5), (10, 10, 10), 'casca'), C('bola', 'bola_x', (-6, -3, -4), (12, 8, 8), 'casca'), C('bola', 'bola_y', (-4, -5, -4), (8, 11, 8), 'casca'), C('bola', 'bola_z', (-4, -3, -6), (8, 8, 12), 'casca')]
    for p in ('perna_fe', 'perna_fd', 'perna_te', 'perna_td'):
        cubes += [C(p, 'perna', (-1, 0, -1), (2, 3, 2), 'pele'), C(p, 'unha', (-1, 3, -2), (2, 1, 3), 'unha')]
    pal = [dict(casca='cascobicho', pele='dwarfskin', unha='bone'), dict(casca='couropedra', pele='cascobicho', unha='bone')]
    return CK.Bicho('tatu', 'tatu', parts, cubes, pal, scale=(.8, .8, .8), hitbox=(.7, .6))


def marreco():
    """Pato do mato de carancula vermelha, penas desarrumadas e pescoco torto."""
    olho = (["...", ".E.", "..."], {'E': ('breu', 0)})
    parts = [Part('body', (0, 17, 0)), Part('head', (0, 14, -4), kind='head'), Part('cauda', (0, 15.5, 5), rot=(.35, 0, 0), kind='tail'), Part('perna_e', (-1.6, 20, 1), kind='leg', phase=0.0), Part('perna_d', (1.6, 20, 1), kind='leg', phase=PI)]
    cubes = [C('body', 'corpo', (-3, -3, -5), (6, 6, 10), 'pena'), C('body', 'peito', (-2.5, -2, -6.4), (5, 5, 2), 'claro'), C('body', 'asa_e', (-4, -2.5, -3.4), (1, 4, 8), 'asa'), C('body', 'asa_d', (3, -2.5, -3.4), (1, 4, 8), 'asa'),
             C('body', 'espelho_e', (-4.3, -.5, 1), (1, 1, 3), 'brilhopena'), C('body', 'espelho_d', (3.3, -.5, 1), (1, 1, 3), 'brilhopena'), C('body', 'pena_solta', (1, -3.8, 1), (2, 1, 4), 'asa', pose=(0, 0, 0, 0, .3, 0)),
             C('head', 'pescoco', (-1.5, -5, -1.5), (3, 7, 3), 'verde'), C('head', 'colar', (-1.7, -1, -1.7), (3, 1, 3), 'claro'), C('head', 'cabeca', (-2, -8, -3), (4, 4, 5), 'verde', face={'west': olho, 'east': olho}),
             C('head', 'topete', (-.5, -9, -1), (1, 2, 4), 'verde'), C('head', 'carancula', (-2.4, -7, -3.6), (4, 2, 2), 'carne'), C('head', 'bico', (-1.5, -5.6, -6.6), (3, 1, 4), 'bico'), C('head', 'bico_baixo', (-1, -4.8, -6), (2, 1, 3), 'bico'),
             C('cauda', 'leque', (-2, -1, 0), (4, 1, 4), 'asa'), C('cauda', 'leque_2', (-1, -2, 0), (2, 1, 3), 'pena')]
    for p in ('perna_e', 'perna_d'):
        cubes += [C(p, 'canela', (-.5, 0, -.5), (1, 3, 1), 'bico'), C(p, 'pata', (-1.5, 3, -3), (3, 1, 4), 'bico')]
    pal = [dict(pena='breu', asa='courobreu', verde='verdete', claro='beardgrey', carne='rubra', bico='jakbrasa', brilhopena='couroazul'), dict(pena='lobobarro', asa='ursopelo', verde='cloth', claro='ursoclaro', carne='rubra', bico='jakbrasa', brilhopena='bluecloth')]
    return CK.Bicho('marreco', 'marreco', parts, cubes, pal, scale=(.9, .9, .9), hitbox=(.5, .8))


def esquilo():
    """Magro e arisco, orelha rasgada, rabo maior que o corpo e uma noz na boca."""
    olho = (["...", ".B.", "..."], {'B': ('breu', 0)})
    parts = [Part('body', (0, 20, 0)), Part('head', (0, 18.6, -3), kind='head'), Part('cauda', (0, 19, 4), kind='tail')] + _quatro(1.6, 21, -2, 2.6)
    cubes = [C('body', 'corpo', (-2, -2, -4), (4, 4, 5), 'pelo'), C('body', 'garupa', (-2.5, -2.6, 0), (5, 5, 5), 'pelo'), C('body', 'barriga', (-1.5, 1.4, -3.6), (3, 1, 7), 'claro'), C('body', 'listra', (-.5, -3, -3), (1, 1, 7), 'sombra'),
             C('head', 'cabeca', (-2, -2.6, -3.6), (4, 4, 4), 'pelo', face={'west': olho, 'east': olho}), C('head', 'focinho', (-1, -.6, -5), (2, 2, 2), 'claro', face={'south': (["NN", ".."], {'N': ('breu', 0)})}),
             C('head', 'orelha_e', (-2, -5, -1), (1, 3, 1), 'sombra'), C('head', 'orelha_d', (1, -4, -1), (1, 2, 1), 'sombra'), C('head', 'noz', (-1, .8, -5.8), (2, 2, 2), 'noz'),
             C('cauda', 'rabo_1', (-1.5, -2, -.5), (3, 3, 3), 'pelo'), C('cauda', 'rabo_2', (-2, -8, .6), (4, 8, 3), 'pelo'), C('cauda', 'rabo_3', (-2, -10, 2.4), (4, 5, 4), 'pelo'), C('cauda', 'rabo_ponta', (-1.5, -8, 5.4), (3, 3, 2), 'claro'), C('cauda', 'rabo_risco', (-.5, -7.6, .2), (1, 7, 1), 'sombra')]
    for p in ('perna_fe', 'perna_fd'):
        cubes += [C(p, 'perna', (-.5, 0, -.5), (1, 2, 1), 'pelo'), C(p, 'pata', (-.5, 2, -1.5), (1, 1, 2), 'claro')]
    for p in ('perna_te', 'perna_td'):
        cubes += [C(p, 'coxa', (-1, -1.4, -1.4), (2, 3, 3), 'pelo'), C(p, 'pata', (-1, 2, -2.4), (2, 1, 3), 'claro')]
    pal = [dict(pelo='jakfogo', claro='ursoclaro', sombra='ursopelo', noz='darkwood'), dict(pelo='lobocinza', claro='beardgrey', sombra='breu', noz='darkwood')]
    return CK.Bicho('esquilo', 'esquilo', parts, cubes, pal, scale=(.75, .75, .75), hitbox=(.45, .5))


def pinguim():
    """Atarracado e carrancudo, com sobrancelha amarela, cicatriz na barriga e as asas coladas."""
    olho = (["......", ".RB...", "......"], {'B': ('breu', 0), 'R': ('redcloth', 4)})
    parts = [Part('body', (0, 23, 0)), Part('head', (0, 12, 0), kind='head'), Part('perna_e', (-2, 22, 0), kind='leg', phase=0.0), Part('perna_d', (2, 22, 0), kind='leg', phase=PI), Part('cauda', (0, 21, 3), rot=(-.5, 0, 0), kind='tail')]
    cubes = [C('body', 'corpo', (-4, -11, -3.5), (8, 10, 7), 'pena'), C('body', 'barriga', (-3.5, -10, -4), (7, 9, 2), 'claro', face={'south': (["..S....", "...S...", "...SS..", "....S.."], {'S': ('tripa', 2)})}), C('body', 'gola', (-3.5, -12, -3), (7, 2, 6), 'gola'),
             C('body', 'asa_e', (-1, 0, -2), (1, 9, 4), 'pena', pose=(-4, -11, 0, 0, 0, .18)), C('body', 'asa_d', (0, 0, -2), (1, 9, 4), 'pena', pose=(4, -11, 0, 0, 0, -.18)),
             C('head', 'cabeca', (-3, -5, -3), (6, 6, 6), 'pena', face={'west': olho, 'east': olho}), C('head', 'cara', (-2, -3, -3.4), (4, 4, 1), 'claro'), C('head', 'bico', (-1, -2, -6), (2, 2, 4), 'bico'), C('head', 'bico_ponta', (-.5, -.6, -7), (1, 1, 2), 'bico'),
             C('head', 'pluma_e', (-3.6, -5.6, -3), (1, 1, 6), 'pluma', pose=(0, 0, 0, .15, 0, 0)), C('head', 'pluma_d', (2.6, -5.6, -3), (1, 1, 6), 'pluma', pose=(0, 0, 0, .15, 0, 0)), C('head', 'crista', (-1, -7, -1), (2, 2, 3), 'pena'),
             C('cauda', 'rabo', (-1.5, 0, 0), (3, 1, 3), 'pena')]
    for p in ('perna_e', 'perna_d'):
        cubes.append(C(p, 'pata', (-1.5, 1, -3), (3, 1, 4), 'bico'))
    pal = [dict(pena='breu', claro='bone', gola='jakbrasa', bico='jakbrasa', pluma='gold'), dict(pena='couroazul', claro='bone', gola='beardgrey', bico='jakbrasa', pluma='straw')]
    return CK.Bicho('pinguim', 'pinguim', parts, cubes, pal, scale=(.9, .9, .9), hitbox=(.5, .95))


def escorpiao():
    """Achatado, casca rachada, pincas tortas e o rabo armado por cima das costas."""
    olhos = (["E.E.E", ".E.E."], {'E': ('redcloth', 5)})
    parts = [Part('body', (0, 20, 0)), Part('head', (0, 20, -5), kind='head'), Part('cauda', (0, 19, 6), kind='tail')]
    cubes = [C('body', 'dorso', (-4, -2, -5), (8, 3, 11), 'casca'), C('body', 'placa_1', (-4.5, -2.8, -4), (9, 2, 3), 'casca'), C('body', 'placa_2', (-4.5, -2.8, 0), (9, 2, 3), 'casca'), C('body', 'placa_3', (-4, -2.8, 3.6), (8, 2, 3), 'casca'), C('body', 'ventre', (-3, .6, -4), (6, 1, 9), 'claro'),
             C('head', 'cabeca', (-3, -1.6, -3), (6, 3, 3), 'casca', face={'south': olhos}), C('head', 'quelicera_e', (-2, .4, -4.4), (1, 1, 2), 'claro'), C('head', 'quelicera_d', (1, .4, -4.4), (1, 1, 2), 'claro'),
             C('cauda', 'rabo_1', (-2, -2, 0), (4, 3, 3), 'casca'), C('cauda', 'rabo_2', (-1.5, -5, 2), (3, 4, 3), 'casca'), C('cauda', 'rabo_3', (-1.5, -9, 1.4), (3, 4, 3), 'casca'), C('cauda', 'rabo_4', (-1, -11, -1.6), (2, 3, 4), 'casca'),
             C('cauda', 'bolsa', (-1.5, -11, -4.6), (3, 3, 3), 'veneno'), C('cauda', 'ferrao', (-.5, -9.4, -5.6), (1, 4, 1), 'ferrao')]
    for s in (-1, 1):
        n = 'ed'[s > 0]
        cubes += [C('head', f'braco_{n}', (-1 + s * 4, -1, -4), (2, 2, 5), 'casca'), C('head', f'pinca_{n}', (-1.5 + s * 4.6, -1.6, -8), (3, 3, 4), 'casca'), C('head', f'dedo_a_{n}', (-1.4 + s * 4.6, -1, -11), (1, 2, 3), 'casca'), C('head', f'dedo_b_{n}', (.5 + s * 4.6, -1, -10.4), (1, 1, 3), 'claro')]
    for i, z in enumerate((-3.5, -1, 1.5, 4)):
        for lado, sx in (('e', -1), ('d', 1)):
            nome = f'perna_{lado}{i}'
            parts.append(Part(nome, (sx * 3.4, 20.4, z), rot=(0, 0, .5 * sx), kind='spider', phase=(i % 2) * PI + (0 if sx < 0 else PI)))
            cubes.append(C(nome, 'perna', (-7, -.5, -.5) if sx < 0 else (0, -.5, -.5), (7, 1, 1), 'claro', mirror=sx > 0))
    pal = [dict(casca='breu', claro='ferrugem', veneno='amberglass', ferrao='breu'), dict(casca='lizardsand', claro='ursoclaro', veneno='rubra', ferrao='breu')]
    return CK.Bicho('escorpiao', 'escorpiao', parts, cubes, pal, scale=(.85, .85, .85), hitbox=(.8, .5))


def ratazana():
    """Corcunda, pelo falhado, dentes amarelos e um rabo pelado comprido."""
    olho = (["....", ".E..", "...."], {'E': ('redcloth', 5)})
    parts = [Part('body', (0, 19, 0)), Part('head', (0, 19, -6), kind='head'), Part('cauda', (0, 20, 6), kind='tail')] + _quatro(2.4, 21, -4, 4)
    cubes = [C('body', 'corpo', (-3, -3, -6), (6, 5, 6), 'pelo'), C('body', 'corcova', (-3.5, -4.6, -2), (7, 7, 8), 'pelo'), C('body', 'espinha', (-.5, -5.4, -4), (1, 1, 10), 'sombra'), C('body', 'ferida', (2.8, -3, 0), (1, 3, 3), 'carne'), C('body', 'barriga', (-2.5, 1.6, -5), (5, 1, 10), 'claro'),
             C('head', 'cranio', (-2.5, -2.6, -4), (5, 4, 5), 'pelo', face={'west': olho, 'east': olho}), C('head', 'focinho', (-1.5, -1.2, -7.4), (3, 3, 4), 'claro', face={'south': (["NNN", "...", "..."], {'N': ('tripa', 3)})}), C('head', 'dentes', (-1, 1.4, -7.4), (2, 2, 1), 'dente'),
             C('head', 'orelha_e', (-4, -5, -1), (3, 3, 1), 'carne'), C('head', 'orelha_d', (1.4, -4.4, -1), (2, 2, 1), 'carne'), C('head', 'bigode', (-3, .2, -6.4), (6, 1, 1), 'sombra'),
             C('cauda', 'rabo_1', (-1, -1, 0), (2, 2, 4), 'carne'), C('cauda', 'rabo_2', (-.5, -.4, 4), (1, 1, 8), 'carne')]
    for p in ('perna_fe', 'perna_fd', 'perna_te', 'perna_td'):
        cubes += [C(p, 'perna', (-1, -1, -1), (2, 3, 2), 'pelo'), C(p, 'pata', (-1, 2, -2), (2, 1, 3), 'carne')]
    pal = [dict(pelo='lobobarro', claro='mortopalido', sombra='breu', carne='dwarfskin', dente='straw'), dict(pelo='breu', claro='lobocinza', sombra='courobreu', carne='dwarfskin', dente='straw')]
    return CK.Bicho('ratazana', 'ratazana', parts, cubes, pal, scale=(.85, .85, .85), hitbox=(.6, .55))


TODOS = [caranguejo, tatu, marreco, esquilo, pinguim, escorpiao, ratazana]

# ------------------------------------------------------------------ mundo e textos
E, I, D = 'entity.povosdomundo.', 'item.povosdomundo.', 'tooltip.povosdomundo.'
NOMES = {   # id: (pt, en, frase do ovo pt, frase do ovo en)
    'caranguejo': ('Caranguejo', 'Crab', 'Anda de lado. Belisca de frente.', 'Walks sideways. Pinches straight on.'),
    'tatu': ('Tatu-bola', 'Three-banded Armadillo', 'Assustou? Virou bola.', 'Scared? It is a ball now.'),
    'marreco': ('Marreco', 'Wild Duck', 'Mal-humorado de nascença.', 'Born in a bad mood.'),
    'esquilo': ('Esquilo', 'Squirrel', 'Chegue devagar.', 'Approach slowly.'),
    'pinguim': ('Pinguim', 'Penguin', 'No gelo, manda ele.', 'On the ice, it is in charge.'),
    'escorpiao': ('Escorpião', 'Scorpion', 'Sacuda a bota antes de calçar.', 'Shake your boots first.'),
    'ratazana': ('Ratazana', 'Giant Rat', 'Onde tem uma, tem quatro.', 'Where there is one, there are four.'),
}
CAVERNAS = ['plains', 'sunflower_plains', 'forest', 'flower_forest', 'birch_forest', 'dark_forest', 'taiga', 'snowy_taiga', 'swamp', 'savanna', 'jungle', 'desert', 'windswept_hills', 'dripstone_caves', 'lush_caves']


def gerar():
    """As tabelas de despojos precisam existir antes da cozinha, que junta a pata do caranguejo."""
    m = 'minecraft:'
    FR._cai('caranguejo', (m + 'nautilus_shell', 1, 1, .03))
    FR._cai('tatu', (m + 'scute', 1, 1, .35))
    FR._cai('marreco', (m + 'feather', 0, 2, 1), (m + 'chicken', 1, 1, 1))
    FR._cai('esquilo', (m + 'rabbit_hide', 1, 1, .4), (m + 'pumpkin_seeds', 1, 2, .3))
    FR._cai('pinguim', (m + 'feather', 1, 2, 1), (m + 'cod', 1, 1, .25))
    FR._cai('escorpiao', (m + 'spider_eye', 1, 1, .5))
    FR._cai('ratazana', (m + 'rotten_flesh', 0, 1, 1), (m + 'rabbit_hide', 1, 1, .25))
    FR._nasce('caranguejo', 'caranguejo', ['beach', 'mangrove_swamp', 'stony_shore'], 12, 2, 4)
    FR._nasce('tatu', 'tatu', ['savanna', 'savanna_plateau', 'windswept_savanna', 'sparse_jungle'], 8, 1, 2)
    FR._nasce('marreco', 'marreco', ['river', 'swamp', 'mangrove_swamp'], 10, 2, 4)
    FR._nasce('esquilo', 'esquilo', ['forest', 'birch_forest', 'old_growth_birch_forest', 'flower_forest', 'taiga', 'old_growth_pine_taiga', 'old_growth_spruce_taiga'], 8, 1, 3)
    FR._nasce('pinguim', 'pinguim', ['snowy_beach', 'frozen_river', 'ice_spikes'], 12, 3, 6)
    FR._nasce('escorpiao', 'escorpiao', ['desert', 'badlands', 'eroded_badlands', 'wooded_badlands'], 60, 1, 2)
    FR._nasce('ratazana', 'ratazana', CAVERNAS, 35, 2, 4)
    for bicho in NOMES:
        gravar(os.path.join(ASSETS, f'models/item/ovo_{bicho}.json'), {'parent': 'minecraft:item/template_spawn_egg'})
    for lang, k in (('pt_br', 0), ('en_us', 1)):
        p = os.path.join(ASSETS, 'lang', lang + '.json')
        d = json.load(open(p, encoding='utf-8'))
        for bicho, t in NOMES.items():
            d.update({E + bicho: t[k], I + 'ovo_' + bicho: ('Ovo Gerador de ' + t[0], t[1] + ' Spawn Egg')[k], D + 'ovo_' + bicho: t[2 + k]})
        json.dump(d, open(p, 'w', encoding='utf-8'), ensure_ascii=False, indent=2)
