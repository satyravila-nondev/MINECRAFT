"""
Bichos pequenos de habitat: caranguejo, tatu-bola, marreco, esquilo, pinguim, escorpiao e ratazana. Modelos, despojos, nascimento e textos.
Chamado por gerar_arte.py.
"""
import json
import math
import os

from PIL import Image

import criaturas as CK
import feras as FR
from forja import ASSETS, DATA, gravar
from sprites_2d import box_faces

C, Part = CK.C, CK.Part
PI = math.pi
MOD = 'povosdomundo:'


def _junta(nome, pivo, pai=None, rot=(0, 0, 0)):
    """Parte animada pelo nome em client/PassosBicho.java."""
    return Part(nome, pivo, rot=rot, kind='junta', pai=pai)


def _patas(frente, tras, altura, pai_frente=None):
    """Quatro pernas com o pe solto, para ele ficar deitado no chao enquanto a perna balanca. altura: do quadril ao tornozelo."""
    out = []
    for nome, (x, y, z), pai in (('perna_fe', (-frente[0], *frente[1:]), pai_frente), ('perna_fd', frente, pai_frente), ('perna_te', (-tras[0], *tras[1:]), None), ('perna_td', tras, None)):
        out += [_junta(nome, (x, y, z), pai), _junta(nome.replace('perna', 'pe'), (0, altura, 0), nome)]
    return out


def _oito(pivos, coxa, canela, papel, ponta):
    """Pernas de casca com joelho. Os ossos apontam para -z; quem as abre para os lados e o PassosBicho, que tambem firma a ponta no chao."""
    parts, cubes = [], []
    for nome, pivo in pivos:
        parts += [_junta('coxa_' + nome, pivo), _junta('canela_' + nome, (0, 0, -coxa), 'coxa_' + nome)]
        cubes += [C('coxa_' + nome, 'coxa', (-1, -1, -coxa), (2, 2, coxa), papel), C('canela_' + nome, 'canela', (-.5, -.5, -canela + 2), (1, 1, canela - 2), papel), C('canela_' + nome, 'ponta', (-.5, -.5, -canela), (1, 1, 2), ponta)]
    return parts, cubes


def caranguejo():
    """Anda de lado de verdade: os olhos ficam para +x e as pernas, nos flancos, puxam e empurram para a frente do jogo. Uma pinca bem maior que a outra."""
    parts = [_junta('body', (0, 19, 0))]
    cubes = [C('body', 'casco', (-5, -3, -6), (9, 4, 12), 'casca'), C('body', 'casco_alto', (-3.5, -4, -4.5), (7, 1, 9), 'casca'), C('body', 'ventre', (-4, 1, -5), (7, 1, 10), 'claro'), C('body', 'beira', (3.4, -2, -5), (2, 2, 10), 'casca'),
             C('body', 'craca_1', (-3, -5.4, 1), (2, 2, 2), 'craca'), C('body', 'craca_2', (0, -5, 3), (2, 1, 1), 'craca'), C('body', 'alga', (-4, -4.6, -3), (4, 1, 3), 'alga')]
    for s in (-1, 1):
        n = 'ed'[s > 0]
        g = s < 0                                                          # a pinca grande
        parts += [_junta('olho_' + n, (4.5, -2, s * 2), 'body'), _junta('braco_' + n, (2, -.5, s * 5.5), 'body'), _junta('pinca_' + n, (5.5, 0, s), 'braco_' + n), _junta('dedo_' + n, (0, -3.5 if g else -2, 0), 'pinca_' + n)]
        cubes += [C('olho_' + n, 'haste', (-.5, -3, -.5), (1, 3, 1), 'casca'), C('olho_' + n, 'olho', (-.9, -4.4, -1), (2, 2, 2), 'olho'),
                  C('braco_' + n, 'braco', (0, -1, s - 1), (6, 2, 2), 'casca'),
                  C('pinca_' + n, 'pinca', (-.5, -3.5 if g else -2, -1.5), (5 if g else 3, 5 if g else 3, 3), 'casca'),
                  C('dedo_' + n, 'dedo', (0, -2, -1), (5 if g else 3, 2, 2), 'claro')]
    p, c = _oito([(f'{lado}{i}', (x, 19.5, s * 4.6)) for i, x in enumerate((-4, -2, 0, 2)) for lado, s in (('e', -1), ('d', 1))], 5, 6, 'casca', 'claro')
    pal = [dict(casca='rubra', claro='ursoclaro', craca='bone', alga='musgo', olho='breu'), dict(casca='couroazul', claro='candle', craca='bone', alga='musgo', olho='breu')]
    return CK.Bicho('caranguejo', 'caranguejo', parts + p, cubes + c, pal, scale=(.75, .75, .75), hitbox=(.8, .5))


def tatu():
    """Placas em telha, focinho fino. O casco dobra em tres pedacos; com medo vira a bola, que e uma parte a mais do modelo."""
    olho = (["...", ".B.", "..."], {'B': ('breu', 0)})
    parts = [_junta('body', (0, 18, 0)), _junta('frente', (0, 0, -2), 'body'), _junta('tras', (0, 0, 2.4), 'body'), _junta('head', (0, 0, -4), 'frente'), _junta('focinho', (0, .6, -4), 'head'), _junta('orelha_e', (-1.6, -2, -.5), 'head'), _junta('orelha_d', (1.6, -2, -.5), 'head'),
             _junta('cauda', (0, 0, 4.6), 'tras', (-.35, 0, 0)), _junta('cauda_2', (0, 0, 4), 'cauda'), _junta('bola', (0, 18, 0))] + _patas((3, 20, -4), (3, 20, 4), 3)
    cubes = [C('frente', 'miolo_f', (-4, -3, -4), (8, 6, 4), 'pele'), C('body', 'miolo', (-4, -3, -2.4), (8, 6, 5), 'pele'), C('tras', 'miolo_t', (-4, -3, 0), (8, 6, 4), 'pele')]
    for i, (z, l, a) in enumerate(((-6.6, 9, 6), (-4.2, 10, 7), (-2, 11, 8), (.2, 11, 8), (2.4, 11, 7), (4.6, 10, 6), (6.6, 8, 5))):
        parte, z0 = ('frente', -2) if i < 2 else ('tras', 2.4) if i > 3 else ('body', 0)
        cubes.append(C(parte, f'placa_{i}', (-l / 2, 2.4 - a, z - z0), (l, a, 2), 'casca'))
    cubes += [C('head', 'cranio', (-2, -2, -4), (4, 4, 4), 'pele', face={'west': olho, 'east': olho}), C('head', 'capacete', (-2.5, -3, -3.4), (5, 2, 4), 'casca'), C('focinho', 'focinho', (-1, -1, -4), (2, 2, 4), 'pele', face={'south': (["NN", ".."], {'N': ('breu', 0)})}),
              C('orelha_e', 'orelha', (-1, -4, -.5), (2, 4, 1), 'pele'), C('orelha_d', 'orelha', (-1, -4, -.5), (2, 4, 1), 'pele'),
              C('cauda', 'rabo_1', (-1, -1, 0), (2, 2, 4), 'casca'), C('cauda_2', 'rabo_2', (-.5, -.5, 0), (1, 1, 5), 'casca'),
              C('bola', 'bola', (-5, -4, -5), (10, 10, 10), 'casca'), C('bola', 'bola_x', (-6, -3, -4), (12, 8, 8), 'casca'), C('bola', 'bola_y', (-4, -5, -4), (8, 11, 8), 'casca'), C('bola', 'bola_z', (-4, -3, -6), (8, 8, 12), 'casca')]
    for p in ('fe', 'fd', 'te', 'td'):
        cubes += [C('perna_' + p, 'perna', (-1, 0, -1), (2, 3, 2), 'pele'), C('pe_' + p, 'unha', (-1, 0, -2), (2, 1, 3), 'unha')]
    pal = [dict(casca='cascobicho', pele='dwarfskin', unha='bone'), dict(casca='couropedra', pele='cascobicho', unha='bone')]
    return CK.Bicho('tatu', 'tatu', parts, cubes, pal, scale=(.8, .8, .8), hitbox=(.7, .6))


def marreco():
    """Pato do mato de carancula vermelha, penas desarrumadas e pescoco torto. O pescoco dobra na base e na nuca; as asas abrem."""
    olho = (["...", ".E.", "..."], {'E': ('breu', 0)})
    parts = [_junta('body', (0, 17, 0)), _junta('head', (0, -3, -4), 'body'), _junta('cabeca', (0, -5, 0), 'head'), _junta('bico', (0, .8, -3), 'cabeca'), _junta('asa_e', (-3, -2.5, -3.4), 'body'), _junta('asa_d', (3, -2.5, -3.4), 'body'), _junta('cauda', (0, -1.5, 5), 'body', (.35, 0, 0)),
             _junta('perna_e', (-1.6, 20, 1)), _junta('pe_e', (0, 3, 0), 'perna_e'), _junta('perna_d', (1.6, 20, 1)), _junta('pe_d', (0, 3, 0), 'perna_d')]
    cubes = [C('body', 'corpo', (-3, -3, -5), (6, 6, 10), 'pena'), C('body', 'peito', (-2.5, -2, -6.4), (5, 5, 2), 'claro'), C('asa_e', 'asa', (-1, 0, 0), (1, 4, 8), 'asa'), C('asa_d', 'asa', (0, 0, 0), (1, 4, 8), 'asa'),
             C('asa_e', 'espelho', (-1.3, 2, 4.4), (1, 1, 3), 'brilhopena'), C('asa_d', 'espelho', (.3, 2, 4.4), (1, 1, 3), 'brilhopena'), C('body', 'pena_solta', (1, -3.8, 1), (2, 1, 4), 'asa', pose=(0, 0, 0, 0, .3, 0)),
             C('head', 'pescoco', (-1.5, -5, -1.5), (3, 7, 3), 'verde'), C('head', 'colar', (-1.7, -1, -1.7), (3, 1, 3), 'claro'), C('cabeca', 'cabeca', (-2, -3, -3), (4, 4, 5), 'verde', face={'west': olho, 'east': olho}),
             C('cabeca', 'topete', (-.5, -4, -1), (1, 2, 4), 'verde'), C('cabeca', 'carancula', (-2.4, -2, -3.6), (4, 2, 2), 'carne'), C('cabeca', 'bico_cima', (-1.5, -.6, -6.6), (3, 1, 4), 'bico'), C('bico', 'bico_baixo', (-1, -.6, -3), (2, 1, 3), 'bico'),
             C('cauda', 'leque', (-2, -1, 0), (4, 1, 4), 'asa'), C('cauda', 'leque_2', (-1, -2, 0), (2, 1, 3), 'pena')]
    for p in 'ed':
        cubes += [C('perna_' + p, 'canela', (-.5, 0, -.5), (1, 3, 1), 'bico'), C('pe_' + p, 'pata', (-1.5, 0, -3), (3, 1, 4), 'bico')]
    pal = [dict(pena='breu', asa='courobreu', verde='verdete', claro='beardgrey', carne='rubra', bico='jakbrasa', brilhopena='couroazul'), dict(pena='lobobarro', asa='ursopelo', verde='cloth', claro='ursoclaro', carne='rubra', bico='jakbrasa', brilhopena='bluecloth')]
    return CK.Bicho('marreco', 'marreco', parts, cubes, pal, scale=(.9, .9, .9), hitbox=(.5, .8))


def esquilo():
    """Magro e arisco, orelha rasgada, rabo maior que o corpo e uma noz na boca. A espinha dobra no meio e o rabo, em tres."""
    olho = (["...", ".B.", "..."], {'B': ('breu', 0)})
    parts = [_junta('body', (0, 20, 2.6)), _junta('frente', (0, 0, -2.4), 'body'), _junta('head', (0, -1.4, -3.2), 'frente'), _junta('orelha_e', (-1.5, -2.4, -.5), 'head'), _junta('orelha_d', (1.5, -2.4, -.5), 'head'),
             _junta('cauda', (0, -1, 1.4), 'body'), _junta('cauda_2', (0, -1, 1.5), 'cauda'), _junta('cauda_3', (0, -6.5, .5), 'cauda_2')] + _patas((1.6, 1, -2.2), (1.6, 21, 2.6), 2, 'frente')
    cubes = [C('frente', 'corpo', (-2, -2, -4.2), (4, 4, 5), 'pelo'), C('body', 'garupa', (-2.5, -2.6, -2.6), (5, 5, 5), 'pelo'), C('frente', 'barriga', (-1.5, 1.4, -3.8), (3, 1, 4), 'claro'), C('frente', 'listra', (-.5, -2.6, -4), (1, 1, 4), 'sombra'), C('body', 'listra_2', (-.5, -3.2, -2.4), (1, 1, 4), 'sombra'),
             C('head', 'cabeca', (-2, -2.6, -3.6), (4, 4, 4), 'pelo', face={'west': olho, 'east': olho}), C('head', 'focinho', (-1, -.6, -5), (2, 2, 2), 'claro', face={'south': (["NN", ".."], {'N': ('breu', 0)})}),
             C('orelha_e', 'orelha', (-.5, -2.6, -.5), (1, 3, 1), 'sombra'), C('orelha_d', 'orelha', (-.5, -1.6, -.5), (1, 2, 1), 'sombra'), C('head', 'noz', (-1, .8, -5.8), (2, 2, 2), 'noz'),
             C('cauda', 'rabo_1', (-1.5, -2, -.5), (3, 3, 3), 'pelo'), C('cauda_2', 'rabo_2', (-2, -7, -1), (4, 8, 3), 'pelo'), C('cauda_2', 'rabo_risco', (-.5, -6.6, -1.4), (1, 7, 1), 'sombra'), C('cauda_3', 'rabo_3', (-2, -3.5, -.3), (4, 5, 4), 'pelo'), C('cauda_3', 'rabo_ponta', (-1.5, -1.5, 2.7), (3, 3, 2), 'claro')]
    for p in ('fe', 'fd'):
        cubes += [C('perna_' + p, 'perna', (-.5, 0, -.5), (1, 2, 1), 'pelo'), C('pe_' + p, 'pata', (-.5, 0, -1.5), (1, 1, 2), 'claro')]
    for p in ('te', 'td'):
        cubes += [C('perna_' + p, 'coxa', (-1, -1.4, -1.4), (2, 3, 3), 'pelo'), C('perna_' + p, 'canela', (-.5, 1, -.5), (1, 1, 1), 'pelo'), C('pe_' + p, 'pata', (-1, 0, -2.4), (2, 1, 3), 'claro')]
    pal = [dict(pelo='jakfogo', claro='ursoclaro', sombra='ursopelo', noz='darkwood'), dict(pelo='lobocinza', claro='beardgrey', sombra='breu', noz='darkwood')]
    return CK.Bicho('esquilo', 'esquilo', parts, cubes, pal, scale=(.75, .75, .75), hitbox=(.45, .5))


def pinguim():
    """Atarracado e carrancudo, com sobrancelha amarela e cicatriz na barriga. As asas saem do ombro e ajudam no equilibrio."""
    olho = (["......", ".RB...", "......"], {'B': ('breu', 0), 'R': ('redcloth', 4)})
    parts = [_junta('body', (0, 23, 0)), _junta('head', (0, -11, 0), 'body'), _junta('asa_e', (-4, -11, 0), 'body', (0, 0, .18)), _junta('asa_d', (4, -11, 0), 'body', (0, 0, -.18)), _junta('cauda', (0, -2, 3), 'body', (-.5, 0, 0)), _junta('perna_e', (-2, 22, 0)), _junta('perna_d', (2, 22, 0))]
    cubes = [C('body', 'corpo', (-4, -11, -3.5), (8, 10, 7), 'pena'), C('body', 'barriga', (-3.5, -10, -4), (7, 9, 2), 'claro', face={'south': (["..S....", "...S...", "...SS..", "....S.."], {'S': ('tripa', 2)})}), C('body', 'gola', (-3.5, -12, -3), (7, 2, 6), 'gola'),
             C('asa_e', 'asa', (-1, 0, -2), (1, 9, 4), 'pena'), C('asa_d', 'asa', (0, 0, -2), (1, 9, 4), 'pena'),
             C('head', 'cabeca', (-3, -5, -3), (6, 6, 6), 'pena', face={'west': olho, 'east': olho}), C('head', 'cara', (-2, -3, -3.4), (4, 4, 1), 'claro'), C('head', 'bico', (-1, -2, -6), (2, 2, 4), 'bico'), C('head', 'bico_ponta', (-.5, -.6, -7), (1, 1, 2), 'bico'),
             C('head', 'pluma_e', (-3.6, -5.6, -3), (1, 1, 6), 'pluma', pose=(0, 0, 0, .15, 0, 0)), C('head', 'pluma_d', (2.6, -5.6, -3), (1, 1, 6), 'pluma', pose=(0, 0, 0, .15, 0, 0)), C('head', 'crista', (-1, -7, -1), (2, 2, 3), 'pena'),
             C('cauda', 'rabo', (-1.5, 0, 0), (3, 1, 3), 'pena')]
    for p in ('perna_e', 'perna_d'):
        cubes.append(C(p, 'pata', (-1.5, 1, -3), (3, 1, 4), 'bico'))
    pal = [dict(pena='breu', claro='bone', gola='jakbrasa', bico='jakbrasa', pluma='gold'), dict(pena='couroazul', claro='bone', gola='beardgrey', bico='jakbrasa', pluma='straw')]
    return CK.Bicho('pinguim', 'pinguim', parts, cubes, pal, scale=(.9, .9, .9), hitbox=(.5, .95))


def escorpiao():
    """Achatado, casca rachada, pincas tortas e o rabo armado por cima das costas, com uma junta em cada gomo."""
    olhos = (["E.E.E", ".E.E."], {'E': ('redcloth', 5)})
    parts = [_junta('body', (0, 20, 0)), _junta('head', (0, 0, -5), 'body'), _junta('cauda', (0, -1, 5.6), 'body', (.5, 0, 0)), _junta('cauda_2', (0, 0, 2.8), 'cauda', (.8, 0, 0)), _junta('cauda_3', (0, 0, 3.6), 'cauda_2', (.8, 0, 0)), _junta('cauda_4', (0, 0, 3.6), 'cauda_3', (.6, 0, 0)), _junta('bolsa', (0, 0, 3.6), 'cauda_4', (.4, 0, 0)), _junta('ferrao', (0, 0, 2.6), 'bolsa', (.7, 0, 0))]
    cubes = [C('body', 'dorso', (-4, -2, -5), (8, 3, 11), 'casca'), C('body', 'placa_1', (-4.5, -2.8, -4), (9, 2, 3), 'casca'), C('body', 'placa_2', (-4.5, -2.8, 0), (9, 2, 3), 'casca'), C('body', 'placa_3', (-4, -2.8, 3.6), (8, 2, 3), 'casca'), C('body', 'ventre', (-3, .6, -4), (6, 1, 9), 'claro'),
             C('head', 'cabeca', (-3, -1.6, -3), (6, 3, 3), 'casca', face={'south': olhos}), C('head', 'quelicera_e', (-2, .4, -4.4), (1, 1, 2), 'claro'), C('head', 'quelicera_d', (1, .4, -4.4), (1, 1, 2), 'claro'),
             C('cauda', 'rabo_1', (-2, -1.5, 0), (4, 3, 3), 'casca'), C('cauda_2', 'rabo_2', (-1.5, -1.5, 0), (3, 3, 4), 'casca'), C('cauda_3', 'rabo_3', (-1.5, -1.5, 0), (3, 3, 4), 'casca'), C('cauda_4', 'rabo_4', (-1, -1, 0), (2, 2, 4), 'casca'),
             C('bolsa', 'bolsa', (-1.5, -1.5, 0), (3, 3, 3), 'veneno'), C('ferrao', 'ferrao', (-.5, -.5, 0), (1, 1, 4), 'ferrao')]
    for s in (-1, 1):
        n = 'ed'[s > 0]
        parts += [_junta('braco_' + n, (s * 3, 0, -2), 'head'), _junta('pinca_' + n, (s * 1.6, 0, -3.6), 'braco_' + n), _junta('dedo_' + n, (s * 1, 0, -3.4), 'pinca_' + n)]
        cubes += [C('braco_' + n, 'braco', (s - 1, -1, -4), (2, 2, 5), 'casca'), C('pinca_' + n, 'pinca', (-1.5, -1.6, -4), (3, 3, 4), 'casca'), C('pinca_' + n, 'dedo_fixo', (-1.4 if s > 0 else .4, -1, -7), (1, 2, 3), 'casca'), C('dedo_' + n, 'dedo', (-.5, -1, -3), (1, 1, 3), 'claro')]
    p, c = _oito([(f'{lado}{i}', (s * 3.4, 20.4, z)) for i, z in enumerate((-3.5, -1, 1.5, 4)) for lado, s in (('e', -1), ('d', 1))], 4, 6, 'claro', 'claro')
    for cubo in c:
        if cubo.name == 'coxa':
            cubo.origin, cubo.size = (-.5, -.5, -4), (1, 1, 4)
    pal = [dict(casca='breu', claro='ferrugem', veneno='amberglass', ferrao='breu'), dict(casca='lizardsand', claro='ursoclaro', veneno='rubra', ferrao='breu')]
    return CK.Bicho('escorpiao', 'escorpiao', parts + p, cubes + c, pal, scale=(.85, .85, .85), hitbox=(.8, .5))


def ratazana():
    """Corcunda, pelo falhado, dentes amarelos e um rabo pelado comprido, que ondula em tres pedacos."""
    olho = (["....", ".E..", "...."], {'E': ('redcloth', 5)})
    parts = [_junta('body', (0, 19, 0)), _junta('frente', (0, 0, -2), 'body'), _junta('head', (0, 0, -4), 'frente'), _junta('focinho', (0, 0, -3.6), 'head'), _junta('orelha_e', (-2.5, -2.4, -.5), 'head'), _junta('orelha_d', (2.4, -2.4, -.5), 'head'),
             _junta('cauda', (0, 1, 6), 'body'), _junta('cauda_2', (0, 0, 4), 'cauda'), _junta('cauda_3', (0, 0, 4), 'cauda_2')] + _patas((2.4, 21, -4), (2.4, 21, 4), 2)
    cubes = [C('frente', 'corpo', (-3, -3, -4), (6, 5, 6), 'pelo'), C('body', 'corcova', (-3.5, -4.6, -2), (7, 7, 8), 'pelo'), C('body', 'espinha', (-.5, -5.4, -2), (1, 1, 8), 'sombra'), C('body', 'ferida', (2.8, -3, 0), (1, 3, 3), 'carne'), C('body', 'barriga', (-2.5, 1.6, -3), (5, 1, 8), 'claro'),
             C('head', 'cranio', (-2.5, -2.6, -4), (5, 4, 5), 'pelo', face={'west': olho, 'east': olho}), C('focinho', 'focinho', (-1.5, -1.2, -3.8), (3, 3, 4), 'claro', face={'south': (["NNN", "...", "..."], {'N': ('tripa', 3)})}), C('focinho', 'dentes', (-1, 1.4, -3.8), (2, 2, 1), 'dente'),
             C('orelha_e', 'orelha', (-1.5, -2.6, -.5), (3, 3, 1), 'carne'), C('orelha_d', 'orelha', (-1, -2, -.5), (2, 2, 1), 'carne'), C('focinho', 'bigode', (-3, .2, -2.8), (6, 1, 1), 'sombra'),
             C('cauda', 'rabo_1', (-1, -1, 0), (2, 2, 4), 'carne'), C('cauda_2', 'rabo_2', (-.5, -.5, 0), (1, 1, 4), 'carne'), C('cauda_3', 'rabo_3', (-.5, -.5, 0), (1, 1, 5), 'carne')]
    for p in ('fe', 'fd', 'te', 'td'):
        cubes += [C('perna_' + p, 'perna', (-1, -1, -1), (2, 3, 2), 'pelo'), C('pe_' + p, 'pata', (-1, 0, -2), (2, 1, 3), 'carne')]
    pal = [dict(pelo='lobobarro', claro='mortopalido', sombra='breu', carne='dwarfskin', dente='straw'), dict(pelo='breu', claro='lobocinza', sombra='courobreu', carne='dwarfskin', dente='straw')]
    return CK.Bicho('ratazana', 'ratazana', parts, cubes, pal, scale=(.85, .85, .85), hitbox=(.6, .55))


# ------------------------------------------------------------------ enfeites: so dao vida ao cenario
def _ave(nome, corpo, cabeca, asa, ponta, perna, olho, pal, scale, hitbox, extra=()):
    """Ave deitada, na pose de voo; no chao o PassosBicho ergue o corpo. A ponta da asa dobra para tras por fora da asa.
    corpo e cabeca: (largura, altura, comprimento); asa e ponta: (abertura, comprimento); perna: altura do quadril."""
    (l, a, f), (cl, ca, cf) = corpo, cabeca
    frente, chao = -f * .62, 24 - perna
    parts = [_junta('body', (0, chao, 0)), _junta('head', (0, -a * .72, frente + .4), 'body'), _junta('bico', (0, 0, -cf * .7), 'head'), _junta('cauda', (0, -a * .7, frente + f - .6), 'body')]
    cubes = [C('body', 'corpo', (-l / 2, -a, frente), corpo, 'pelo'), C('body', 'peito', (-l / 2 + .5, -a * .62, frente - .5), (l - 1, max(1, int(a * .6)), max(2, f - 2)), 'claro'),
             C('head', 'cabeca', (-cl / 2, -ca + 1, -cf * .7), cabeca, 'mane', face=olho)]
    for s in (-1, 1):
        n = 'ed'[s > 0]
        parts += [_junta('asa_' + n, (s * l / 2, -a + .4, frente + 1), 'body'), _junta('perna_' + n, (s * l * .25, chao, .4)), _junta('pe_' + n, (0, perna - 1, 0), 'perna_' + n)]
        cubes += [C('asa_' + n, 'asa', (-1 if s < 0 else 0, 0, 0), (1, *asa), 'juba'), C('perna_' + n, 'canela', (-.5, -1, -.5), (1, perna, 1), 'bico'), C('pe_' + n, 'pata', (-.5, 0, -1.5), (1, 1, 2), 'bico')]
        if ponta:
            parts.append(_junta('ponta_' + n, (s * 1, asa[0], 0), 'asa_' + n))
            cubes += [C('ponta_' + n, 'ponta', (0 if s < 0 else -1, 0, .5), (1, *ponta), 'juba'), C('ponta_' + n, 'pena', (.1 if s < 0 else -1.1, ponta[0] - .5, 1), (1, 2, ponta[1] - 1), 'fur')]
    return CK.Bicho(nome, nome, parts, cubes + list(extra), pal, scale=(scale,) * 3, hitbox=hitbox)


def passarinho():
    """Bolinha de pena. Cores: sabia, canario, cardeal e azulao."""
    olho = (["....", ".B..", "...."], {'B': ('breu', 0)})
    extra = [C('head', 'bico_cima', (-.5, -1.2, -4.4), (1, 1, 2), 'bico'), C('bico', 'bico_baixo', (-.5, -.4, -1.4), (1, 1, 1), 'bico'), C('cauda', 'leque', (-1, 0, 0), (2, 1, 5), 'juba'), C('head', 'topete', (-.5, -4, -1.4), (1, 1, 3), 'mane')]
    pal = [dict(pelo='ursopelo', claro='jakbrasa', mane='ursopelo', juba='courobreu', bico='straw'), dict(pelo='gold', claro='luz', mane='gold', juba='lizardsand', bico='jakbrasa'),
           dict(pelo='beardgrey', claro='bone', mane='rubra', juba='lobocinza', bico='candle'), dict(pelo='bluecloth', claro='exilclaro', mane='bluecloth', juba='couroazul', bico='breu')]
    return _ave('passarinho', (4, 4, 6), (4, 4, 4), (4, 6), None, 2, {'west': olho, 'east': olho}, pal, .55, (.35, .4), extra)


def coruja():
    """Cabecuda, com disco claro no rosto e olho que brilha a noite. Dormindo, a palpebra desce."""
    olhos = (["......", ".FF.FF.", ".FB.BF.", "......."], {'F': ('flame', 2), 'B': ('breu', 0)})
    extra = [C('head', 'disco', (-3.5, -4, -5), (7, 6, 1), 'claro', face={'south': olhos}), C('head', 'orelha_e', (-3.6, -7, -3.4), (2, 2, 2), 'juba'), C('head', 'orelha_d', (1.6, -7, -3.4), (2, 2, 2), 'juba'),
             C('bico', 'bico_baixo', (-.5, -1.6, -1.6), (1, 2, 1), 'bico'), C('palpebra', 'pano', (-3.5, -3.2, -5.4), (7, 4, 1), 'pelo'), C('cauda', 'leque', (-2, 0, 0), (4, 1, 4), 'juba')]
    pal = [dict(pelo='ursopelo', claro='ursoclaro', mane='ursopelo', juba='courobreu', fur='ursoclaro', bico='breu'), dict(pelo='beardgrey', claro='bone', mane='beardgrey', juba='lobocinza', fur='bone', bico='breu')]
    b = _ave('coruja', (6, 6, 9), (8, 7, 7), (6, 8), (5, 7), 3, {}, pal, .7, (.5, .8))
    partes = list(b.parts.values()) + [_junta('palpebra', (0, 0, 0), 'head')]
    return CK.Bicho('coruja', 'coruja', partes, b.cubes + extra, pal, scale=(.7,) * 3, hitbox=(.5, .8))


def gaivota():
    """Branca de asa cinza e ponta preta; a nova ainda e malhada de marrom."""
    olho = (["....", ".B..", "...."], {'B': ('breu', 0)})
    extra = [C('head', 'bico_cima', (-.5, -1.4, -6), (1, 1, 4), 'bico'), C('head', 'gancho', (-.5, -.8, -6.4), (1, 1, 1), 'bico'), C('bico', 'bico_baixo', (-.5, -.5, -2.6), (1, 1, 3), 'bico'), C('cauda', 'leque', (-1.5, 0, 0), (3, 1, 4), 'claro')]
    pal = [dict(pelo='whitecloth', claro='whitecloth', mane='whitecloth', juba='beardgrey', fur='breu', bico='jakbrasa'), dict(pelo='ursoclaro', claro='bone', mane='ursoclaro', juba='ursopelo', fur='breu', bico='dwarfskin')]
    return _ave('gaivota', (4, 4, 9), (4, 4, 4), (5, 6), (7, 5), 4, {'west': olho, 'east': olho}, pal, .7, (.5, .55), extra)


class PintaAcesa(CK.Bicho):
    """Os cogumelos do Nether tem as pintas acesas, como os fungos de la."""

    def texture(self, v):
        img, k = super().texture(v), self.HD
        for c in self.cubes:
            if v < 2 or c.role != 'pinta':
                continue
            for x0, y0, w, h in box_faces(c.uv[0], c.uv[1], *c.size).values():
                x0, y0, w, h = (q * k for q in (x0, y0, w, h))
                self.luz[y0:y0 + h, x0:x0 + w] = img[y0:y0 + h, x0:x0 + w] * (.6, .6, .6, 1)
        return img


def cogumelo():
    """Pe gordinho com dois olhos e um chapeu grande demais. Assustado, afunda ate parecer um cogumelo comum. Cores: vermelho, marrom, carmesim e distorcido."""
    rosto = (["......", ".B..B.", ".B..B.", "......"], {'B': ('breu', 0)})
    parts = [_junta('body', (0, 22, 0)), _junta('chapeu', (0, -6, 0), 'body'), _junta('aba', (0, -3, 0), 'chapeu'), _junta('perna_e', (-1.7, 22, 0)), _junta('perna_d', (1.7, 22, 0))]
    cubes = [C('body', 'pe', (-3, -6, -3), (6, 6, 6), 'claro', face={'south': rosto}), C('chapeu', 'chapeu', (-6, -3, -6), (12, 4, 12), 'casca'), C('chapeu', 'lamela', (-5, .6, -5), (10, 1, 10), 'claro'), C('aba', 'topo', (-4, -2, -4), (8, 3, 8), 'casca'),
             C('aba', 'pinta_1', (-3, -2.6, -2), (3, 1, 3), 'pinta'), C('aba', 'pinta_2', (1.4, -2.5, .6), (2, 1, 2), 'pinta'), C('chapeu', 'pinta_3', (-5, -2, -6.4), (3, 2, 1), 'pinta'), C('chapeu', 'pinta_4', (5.4, -2.4, -1), (1, 2, 3), 'pinta'), C('chapeu', 'pinta_5', (1, -2.2, 5.4), (3, 2, 1), 'pinta')]
    for n in 'ed':
        cubes.append(C('perna_' + n, 'pata', (-1, 0, -2), (2, 2, 3), 'claro'))
    pal = [dict(casca='rubra', claro='candle', pinta='bone'), dict(casca='ursopelo', claro='ursoclaro', pinta='ursoclaro'),
           dict(casca='invcapa', claro='mortoroxo', pinta='luz'), dict(casca='scales', claro='exilroxo', pinta='orbeexort')]
    return PintaAcesa('cogumelo', 'cogumelo', parts, cubes, pal, scale=(.75,) * 3, hitbox=(.55, .65))


# desenhos de cima: a metade esquerda e uma asa, a direita e a outra
CORES = {'laranja': ('2A1408', 'E8782A', 'FFD890'), 'amarela': ('6A5010', 'F6D84A', 'FFF6C0'), 'branca': ('6A6A70', 'F0EEE6', 'B8C4D0'), 'azul': ('081428', '2E8CEC', '9EE4FF'), 'rosa': ('4A1838', 'F08CC0', 'FFE0F0')}


def _hex(h, a=255):
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (a,)


def _espelhar(im):
    """A metade direita vira o espelho da esquerda."""
    w = im.width // 2
    im.paste(im.crop((0, 0, w, im.height)).transpose(Image.FLIP_LEFT_RIGHT), (w, 0))
    return im


def _pontos(linhas, cores, lado=16):
    """linhas: so a metade esquerda, encostada no meio."""
    im = Image.new('RGBA', (lado, lado))
    y0 = (lado - len(linhas)) // 2
    for y, l in enumerate(linhas):
        for i, ch in enumerate(reversed(l)):
            if ch in cores:
                im.putpixel((lado // 2 - 1 - i, y0 + y), cores[ch])
    return _espelhar(im)


def particulas():
    """Borboleta, vaga-lume, libelula e o bando ao longe: desenho solto, que nao e criatura."""
    asa = [".AAA....", "ACCCAA..", "ACMMCCA.", "ACMMCCCB", "ACCCCCCB", ".AACCCCB", "..ACCCAB", ".ACMCCAB", ".ACCCA.B", "..AAA..."]
    out = {}
    out['borboleta'] = {f'borboleta_{n}': _pontos(asa, {'A': _hex(a), 'C': _hex(b), 'M': _hex(c), 'B': _hex('140E0C')}) for n, (a, b, c) in CORES.items()}
    lib = [".......O", "......OO", "AAAAAAAV", "AWWWWWWV", ".AAAAAAV", "AWWWWWWV", ".AAAAA.V", ".......V", ".......V", ".......V", ".......V", ".......V", ".......P"]
    out['libelula'] = {f'libelula_{n}': _pontos(lib, {'O': _hex('30180C'), 'V': _hex(c), 'P': _hex(d), 'A': _hex('9CC4CC'), 'W': _hex('DCF2F4')}) for n, c, d in (('verde', '2E9A5A', '124A30'), ('azul', '2C80C8', '123A6A'), ('rubra', 'B8342A', '5A120E'))}
    ave = ["........", "AA......", "AAAA...A", ".AAAAAAA", "..AAAAAA", ".....AAA", "......AA", "......A."]
    out['bando'] = {'bando': _pontos(ave, {'A': _hex('2C3038')})}
    luz = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            a = 255 if d < 1.6 else int(150 * max(0.0, 1 - d / 7.5) ** 2)
            luz.putpixel((x, y), (255, 252, 190, 255) if d < 1.6 else (206, 255, 96, a))
    out['vaga_lume'] = {'vaga_lume': luz}
    for tipo, folhas in out.items():
        for nome, im in folhas.items():
            p = os.path.join(ASSETS, f'textures/particle/{nome}.png')
            os.makedirs(os.path.dirname(p), exist_ok=True)
            im.save(p)
        gravar(os.path.join(ASSETS, f'particles/{tipo}.json'), {'textures': [MOD + n for n in folhas]})
    return out


TODOS = [caranguejo, tatu, marreco, esquilo, pinguim, escorpiao, ratazana, passarinho, coruja, gaivota, cogumelo]

import bichos_terra as BT      # usa as pecas daqui de cima, por isso so entra agora
import bichos_mar as BM
import bichos_fora as BF

TODOS += BT.TODOS + BM.TODOS + BF.TODOS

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
    'passarinho': ('Passarinho', 'Little Bird', 'Canta de dia. Voa quando você chega.', 'Sings by day. Flies off when you come.'),
    'coruja': ('Coruja', 'Owl', 'De dia, não incomode.', 'Do not disturb by day.'),
    'gaivota': ('Gaivota', 'Seagull', 'Cuidado com o lanche.', 'Watch your lunch.'),
    'cogumelo': ('Cogumelo Vivo', 'Living Mushroom', 'Aquele ali acabou de piscar?', 'Did that one just blink?'),
    'tucano': ('Tucano', 'Toucan', 'O bico chega antes.', 'The beak arrives first.'),
    'mico': ('Mico', 'Marmoset', 'Esconda a melancia.', 'Hide the melon.'),
    'jararaca': ('Jararaca', 'Pit Viper', 'Olhe onde pisa.', 'Watch your step.'),
    'suricato': ('Suricato', 'Meerkat', 'Tem sempre um de vigia.', 'One of them is always on watch.'),
    'urubu': ('Urubu', 'Vulture', 'Ele só está de olho.', 'It is only looking.'),
    'calango': ('Calango', 'Desert Lizard', 'Piscou, sumiu.', 'Blink and it is gone.'),
    'tsuru': ('Tsuru', 'Crane', 'Dança quando acha que ninguém vê.', 'Dances when it thinks no one is watching.'),
    'caracol': ('Caracol-cogumelo', 'Mushroom Snail', 'Leva a horta nas costas.', 'Carries its garden on its back.'),
    'ourico': ('Ouriço', 'Hedgehog', 'Não bata com a mão.', 'Do not punch it.'),
    'agua_viva': ('Água-viva', 'Jellyfish', 'Bonita de longe.', 'Pretty from afar.'),
    'arraia': ('Arraia', 'Stingray', 'Voa baixo, só que na água.', 'Flies low, just underwater.'),
    'cavalo_marinho': ('Cavalo-marinho', 'Seahorse', 'Não dá para montar.', 'You cannot ride it.'),
    'tubarao': ('Tubarão', 'Shark', 'Entre na água com a vida cheia.', 'Enter the water at full health.'),
    'foca': ('Foca', 'Seal', 'Aplaude por peixe.', 'Claps for fish.'),
    'besouro_brasa': ('Besouro de Brasa', 'Ember Beetle', 'Come carvão. Não pergunte.', 'Eats coal. Do not ask.'),
    'verme_ossos': ('Verme de Ossos', 'Bone Worm', 'Ninguém sabe de quem eram os ossos.', 'No one knows whose bones they were.'),
    'mariposa': ('Mariposa do End', 'End Moth', 'Os olhos das asas não piscam.', 'The eyes on its wings never blink.'),
}
VISUAIS = {   # onde aparecem os que sao so efeito visual
    'borboletas': ['plains', 'sunflower_plains', 'meadow', 'forest', 'flower_forest', 'birch_forest', 'old_growth_birch_forest', 'cherry_grove', 'jungle', 'sparse_jungle', 'bamboo_jungle'],
    'borboletas_azuis': ['jungle', 'sparse_jungle', 'bamboo_jungle'],
    'vaga_lumes': ['swamp', 'mangrove_swamp', 'forest', 'flower_forest', 'birch_forest', 'old_growth_birch_forest', 'dark_forest'],
    'libelulas': ['river', 'swamp', 'mangrove_swamp'],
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
    # enfeites: tem limite proprio (Bichos.ENFEITE), entao o peso so disputa entre eles
    FR._cai('passarinho', (m + 'feather', 1, 1, .5))
    FR._cai('coruja', (m + 'feather', 1, 1, 1))
    FR._cai('gaivota', (m + 'feather', 1, 1, 1), (m + 'cod', 1, 1, .1))
    FR._cai('cogumelo', (m + 'red_mushroom', 1, 1, .5), (m + 'brown_mushroom', 1, 1, .5), (m + 'crimson_fungus', 1, 1, .7), (m + 'warped_fungus', 1, 1, .7))
    p = os.path.join(DATA, 'loot_tables/entities/cogumelo.json')      # cada cor deixa o fungo dela; a vermelha e a marrom deixam os dois comuns
    d = json.load(open(p, encoding='utf-8'))
    da_cor = lambda c: {'condition': 'minecraft:entity_properties', 'entity': 'this', 'predicate': {'nbt': '{Cor:%d}' % c}}
    for pool, cores in zip(d['pools'], ((0, 1), (0, 1), (2,), (3,))):
        pool['conditions'].append(da_cor(cores[0]) if len(cores) == 1 else {'condition': 'minecraft:any_of', 'terms': [da_cor(c) for c in cores]})
    gravar(p, d)
    FR._nasce('passarinho', 'passarinho', ['forest', 'flower_forest', 'birch_forest', 'old_growth_birch_forest', 'plains', 'sunflower_plains', 'meadow', 'cherry_grove'], 10, 2, 4)
    FR._nasce('coruja', 'coruja', ['taiga', 'snowy_taiga', 'old_growth_pine_taiga', 'old_growth_spruce_taiga', 'dark_forest'], 6, 1, 1)
    FR._nasce('gaivota', 'gaivota', ['beach', 'stony_shore', 'ocean', 'deep_ocean', 'cold_ocean', 'deep_cold_ocean', 'lukewarm_ocean', 'deep_lukewarm_ocean', 'warm_ocean'], 8, 2, 4)
    FR._nasce('cogumelo', 'cogumelo', ['dark_forest', 'mushroom_fields', 'crimson_forest', 'warped_forest'], 10, 1, 3)
    # mar
    FR._cai('agua_viva', (m + 'slime_ball', 1, 1, .5))
    FR._cai('arraia', (m + 'leather', 1, 1, .5), (m + 'prismarine_shard', 1, 1, .15))
    FR._cai('cavalo_marinho', (m + 'bone_meal', 1, 1, .6))
    FR._cai('tubarao', (m + 'cod', 1, 2, 1), (m + 'bone', 1, 2, .5))
    FR._cai('foca', (m + 'leather', 0, 1, 1), (m + 'cod', 1, 1, .4))
    quentes = ['warm_ocean', 'lukewarm_ocean', 'deep_lukewarm_ocean']
    FR._nasce('agua_viva', 'agua_viva', quentes, 8, 1, 3)
    FR._nasce('arraia', 'arraia', quentes, 5, 1, 2)
    FR._nasce('cavalo_marinho', 'cavalo_marinho', quentes, 6, 2, 4)
    FR._nasce('tubarao', 'tubarao', quentes + ['ocean', 'deep_ocean', 'cold_ocean', 'deep_cold_ocean'], 1, 1, 1)
    FR._nasce('foca', 'foca', ['snowy_beach', 'frozen_ocean', 'deep_frozen_ocean'], 12, 2, 4)
    # Nether e End
    FR._cai('besouro_brasa', (m + 'coal', 1, 1, .5), (m + 'magma_cream', 1, 1, .1))
    FR._cai('verme_ossos', (m + 'bone', 1, 2, 1), (m + 'soul_soil', 1, 1, .15))
    FR._cai('mariposa', (m + 'string', 1, 1, .5))
    FR._nasce('besouro_brasa', 'besouro_brasa', ['nether_wastes', 'basalt_deltas'], 40, 2, 3)
    FR._nasce('verme_ossos', 'verme_ossos', ['soul_sand_valley'], 15, 1, 2)
    FR._nasce('mariposa', 'mariposa', ['end_highlands', 'end_midlands'], 10, 1, 3)
    # terra firme
    FR._cai('mico', (m + 'cocoa_beans', 1, 2, .4))
    FR._cai('jararaca', (m + 'spider_eye', 1, 1, .4), (m + 'leather', 1, 1, .25))
    FR._cai('suricato', (m + 'rabbit_hide', 1, 1, .4))
    FR._cai('calango', (m + 'spider_eye', 1, 1, .2))
    FR._cai('caracol', (m + 'red_mushroom', 0, 2, 1), (m + 'slime_ball', 1, 1, .35))
    FR._cai('ourico', (m + 'sweet_berries', 1, 2, .4))
    FR._cai('tucano', (m + 'feather', 1, 1, 1))
    FR._cai('urubu', (m + 'feather', 1, 2, 1), (m + 'bone', 1, 1, .25))
    FR._cai('tsuru', (m + 'feather', 1, 2, 1))
    FR._nasce('mico', 'mico', ['jungle', 'sparse_jungle', 'bamboo_jungle'], 30, 2, 4)
    FR._nasce('jararaca', 'jararaca', ['jungle', 'sparse_jungle', 'bamboo_jungle'], 40, 1, 1)
    FR._nasce('suricato', 'suricato', ['desert'], 8, 3, 5)
    FR._nasce('calango', 'calango', ['desert', 'badlands', 'eroded_badlands', 'wooded_badlands'], 8, 1, 3)
    FR._nasce('caracol', 'caracol', ['mushroom_fields'], 6, 1, 3)
    FR._nasce('ourico', 'ourico', ['forest', 'flower_forest', 'birch_forest', 'windswept_gravelly_hills'], 6, 1, 2)
    FR._nasce('tucano', 'tucano', ['jungle', 'sparse_jungle', 'bamboo_jungle'], 10, 1, 3)
    FR._nasce('urubu', 'urubu', ['badlands', 'eroded_badlands', 'wooded_badlands'], 10, 2, 4)
    FR._nasce('tsuru', 'tsuru', ['cherry_grove'], 8, 2, 3)
    for nome, biomas in VISUAIS.items():
        gravar(os.path.join(DATA, f'tags/worldgen/biome/{nome}.json'), {'replace': False, 'values': [m + b for b in biomas]})
    particulas()
    for bicho in NOMES:
        gravar(os.path.join(ASSETS, f'models/item/ovo_{bicho}.json'), {'parent': 'minecraft:item/template_spawn_egg'})
    for lang, k in (('pt_br', 0), ('en_us', 1)):
        p = os.path.join(ASSETS, 'lang', lang + '.json')
        d = json.load(open(p, encoding='utf-8'))
        for bicho, t in NOMES.items():
            d.update({E + bicho: t[k], I + 'ovo_' + bicho: ('Ovo Gerador de ' + t[0], t[1] + ' Spawn Egg')[k], D + 'ovo_' + bicho: t[2 + k]})
        json.dump(d, open(p, 'w', encoding='utf-8'), ensure_ascii=False, indent=2)
