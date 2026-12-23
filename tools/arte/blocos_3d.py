"""Modelos da Bancada de Cartas e da Forja dos Povos, em pecas (antes eram cubos lisos). Chamado por gerar_arte.py."""
import json
import os

import numpy as np
from PIL import Image

import rustico as RU
from arte_base import RAMPS

ASSETS = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..', 'src/main/resources/assets/povosdomundo'))
P = 'povosdomundo:block/'


def folha(nome, quadros):
    """Textura 32x32 com ate 16 amostras de material de 8x8; devolve a uv (0 a 16) de cada uma."""
    t, uv = np.zeros((32, 32, 4)), {}
    for i, (chave, mat) in enumerate(quadros.items()):
        x, y = i % 4 * 8, i // 4 * 8
        t[y:y + 8, x:x + 8] = RU.pintar_gasto(mat, 'south', 8, 8, i * 13 + 5)
        uv[chave] = [x / 2, y / 2]
    Image.fromarray(np.clip(t, 0, 255).astype(np.uint8), 'RGBA').save(os.path.join(ASSETS, 'textures/block', nome + '.png'))
    return uv


class Bloco:
    def __init__(self, nome, uv, texturas):
        self.nome, self.uv, self.elementos = nome, uv, []
        self.texturas = {'d': P + nome + '_detalhe', **texturas}

    def caixa(self, de, ate, mat, giro=None, brilha=False, **faces):
        """mat: amostra da folha; faces: face=(textura, [u0, v0, u1, v1]) para as que tem desenho proprio."""
        tam = [b - a for a, b in zip(de, ate)]
        lados = {'north': (0, 1), 'south': (0, 1), 'east': (2, 1), 'west': (2, 1), 'up': (0, 2), 'down': (0, 2)}
        fs = {}
        for f, (a, b) in lados.items():
            u, v = self.uv[mat]
            fs[f] = {'uv': [u, v, u + min(4, max(.5, tam[a] / 2)), v + min(4, max(.5, tam[b] / 2))], 'texture': '#d'}
        for f, (tex, uv) in faces.items():
            fs[f] = {'uv': uv, 'texture': '#' + tex}
        e = {'from': de, 'to': ate, 'faces': fs}
        if giro:
            e['rotation'] = {'origin': [(a + b) / 2 for a, b in zip(de, ate)], 'axis': giro[0], 'angle': giro[1]}
        if brilha:
            e['forge_data'] = {'block_light': 13, 'sky_light': 13}
        self.elementos.append(e)

    def gravar(self):
        with open(os.path.join(ASSETS, f'models/block/{self.nome}.json'), 'w') as fp:
            json.dump({'parent': 'minecraft:block/block', 'textures': self.texturas, 'elements': self.elementos}, fp, indent=1)


def em_volta(tex, v0, v1, u0=0, u1=16):
    return {f: (tex, [u0, v0, u1, v1]) for f in ('north', 'south', 'east', 'west')}


def bancada():
    uv = folha('bancada_cartas_detalhe', dict(perna='darkwood', tabua='wood', ferro='ferrugem', ouro='gold', cera='candle', gema='amethyst',
                                              livro='redcloth', livro2='bluecloth', papel='bone', chama='flame', pano='purplecloth', osso='bone'))
    b = Bloco('bancada_cartas', uv, {'particle': P + 'bancada_cartas_topo', 'topo': P + 'bancada_cartas_topo', 'lado': P + 'bancada_cartas_lado', 'cartas': P + 'bancada_cartas_cartas'})
    for x in (1, 12):                              # pes torneados
        for z in (1, 12):
            b.caixa([x, 0, z], [x + 3, 2, z + 3], 'ferro')
            b.caixa([x + .5, 2, z + .5], [x + 2.5, 11, z + 2.5], 'perna')
            b.caixa([x + .1, 6, z + .1], [x + 2.9, 7.5, z + 2.9], 'perna')
    b.caixa([2, 3, 2], [14, 4.2, 14], 'tabua')
    for i, (x, z, w, h, m) in enumerate(((3.6, 5, 1.6, 4.4, 'livro'), (5.4, 5.4, 1.3, 5, 'livro2'), (6.9, 5, 2, 4, 'livro'), (10, 6, 3, 1.4, 'livro2'))):
        b.caixa([x, 4.2, z], [x + w, 4.2 + h, z + 5], m)
    b.caixa([10.2, 5.6, 6.4], [12.6, 8.4, 8.8], 'osso')                    # caveira em cima dos livros
    b.caixa([0, 11, 0], [16, 14, 16], 'tabua', up=('topo', [0, 0, 16, 16]), **em_volta('lado', 0, 3))
    for x0, x1, h in ((2, 6, 2.5), (6, 9, 1.4), (9, 14, 3)):               # pano rasgado caindo dos dois lados
        b.caixa([x0, 11 - h, -.3], [x1, 11.2, .1], 'pano')
        b.caixa([16 - x1, 11 - h * .8, 15.9], [16 - x0, 11.2, 16.3], 'pano')
    for x, z in ((0, 0), (14.5, 0), (0, 14.5), (14.5, 14.5)):              # cantoneiras
        b.caixa([x - .25, 10.8, z - .25], [x + 1.75, 14.25, z + 1.75], 'ferro')
    for i, (x, z, a) in enumerate(((3, 8.5, 22.5), (6.6, 9.2, 0), (10.2, 8.5, -22.5))):        # cartas abertas em leque
        b.caixa([x, 14, z], [x + 2.8, 14.25, z + 4], 'papel', ('y', a), up=('cartas', [3 + 3 * i, 3 + (i != 1), 7 + 3 * i, 10 + (i != 1)]))
    b.caixa([11.6, 14, 2.2], [13.8, 17.4, 4.4], 'cera')                    # vela, com cera escorrida
    b.caixa([11.3, 14, 1.9], [14.1, 14.6, 4.7], 'cera')
    b.caixa([11.2, 14.5, 3], [11.7, 16.2, 3.8], 'cera')
    b.caixa([12.45, 17.4, 3.05], [12.95, 18.8, 3.55], 'chama', brilha=True)
    b.caixa([2.4, 14, 2.6], [5, 14.7, 5.2], 'ouro')                        # cristal no suporte
    b.caixa([3, 14.7, 3.2], [4.4, 18.4, 4.6], 'gema', ('y', 45), brilha=True)
    b.caixa([4.4, 14.6, 4.2], [5.3, 16.4, 5.1], 'gema', ('z', -22.5), brilha=True)
    b.gravar()


def forja():
    uv = folha('forja_povos_detalhe', dict(pedra='dsteel', ferro='ferrugem', aco='steel', cobre='copper', cabo='darkwood', brasa='flame', couro='leather', corrente='goblinsteel'))
    b = Bloco('forja_povos', uv, {'particle': P + 'forja_povos_lado', 'topo': P + 'forja_povos_topo', 'lado': P + 'forja_povos_lado', 'pedra': 'minecraft:block/deepslate_bricks'})
    b.caixa([0, 0, 0], [16, 2, 16], 'pedra', down=('pedra', [0, 0, 16, 16]), **em_volta('pedra', 14, 16))
    b.caixa([1, 2, 1], [15, 12, 15], 'pedra', up=('topo', [1, 1, 15, 15]), **em_volta('lado', 5, 15, 1, 15))
    b.caixa([.4, 11, .4], [15.6, 12.4, 2.6], 'cobre'); b.caixa([.4, 11, 13.4], [15.6, 12.4, 15.6], 'cobre')          # beirada
    b.caixa([.4, 11, 2.6], [2.6, 12.4, 13.4], 'cobre'); b.caixa([13.4, 11, 2.6], [15.6, 12.4, 13.4], 'cobre')
    for i, (x, z, s, a) in enumerate(((4, 5, 2.4, 22.5), (7.4, 4, 2, 0), (9.8, 7.2, 2.6, -22.5), (5, 9, 2.8, 45), (8.4, 10, 2, 22.5))):  # carvao em brasa
        b.caixa([x, 11.6, z], [x + s, 12.6 + .3 * (i % 3), z + s], 'brasa' if i % 2 else 'ferro', ('y', a), brilha=i % 2 == 1)
    b.caixa([10.6, 12, 10.6], [15, 14, 15], 'ferro')                       # chamine torta
    b.caixa([11.1, 14, 11.1], [14.5, 19.4, 14.5], 'aco'); b.caixa([10.8, 16, 10.8], [14.8, 17, 14.8], 'cobre')
    b.caixa([10.7, 19.4, 10.7], [14.9, 20.6, 14.9], 'ferro')
    b.caixa([-.6, 4, 4], [1, 9.4, 5.4], 'cabo', ('x', 22.5)); b.caixa([-1.2, 8.2, 3.6], [1.2, 10.8, 7.6], 'aco')     # martelo pendurado
    for i in range(3):                                                     # corrente e tenaz do outro lado
        b.caixa([15, 8.8 - 1.7 * i, 4.2 + .3 * (i % 2)], [15.6, 10.6 - 1.7 * i, 5.2 + .3 * (i % 2)], 'corrente')
    b.caixa([15, 2.4, 3.8], [15.8, 5.6, 4.6], 'aco'); b.caixa([15, 2.4, 5.2], [15.8, 5.6, 6], 'aco')
    for x in (.2, 13.8):                                                   # cantos de pedra gasta
        for z in (.2, 13.8):
            b.caixa([x, 2, z], [x + 2, 7.4 if x + z < 10 else 5, z + 2], 'pedra', **em_volta('pedra', 4, 9, 2, 4))
    b.gravar()


def gerar():
    bancada()
    forja()


if __name__ == '__main__':
    gerar()
