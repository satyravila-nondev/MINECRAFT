"""
Cidades: tracado organico, sem grade.

- contorno irregular (muralha curva, torres e 3 portoes em angulos desiguais);
- construcoes giradas, com lotes do tamanho real de cada uma, em posicoes livres;
- praca fora do centro, ligada aos portoes e a cada porta por caminhos que desviam dos obstaculos;
- calcamento claro com meio-fio, pontes sobre o riacho, postes, bancos, canteiros e arvores;
- prisao com moradores de racas rivais e um animal, e barraca de um mercador visitante.

Coordenadas: chao da cidade em y=0 (igual ao piso das construcoes), uma camada de fundacao em y=-1.
"""
import heapq
import math
import random

import baus as BA
import casas_elficas as CE
import casas_racas as CR
import estruturas as ES

M = 'povosdomundo:'
LADO = 100                       # area de trabalho; a cidade ocupa de 80 a 96 blocos
FUNDACAO = 1                     # camadas abaixo do chao
AR = 7                           # altura livre acima do chao (limpa relevo e arvores)

E_GRASS = ('grass_block', 'moss_block', 'podzol')

STYLE = {
    'goblin': dict(
        raio=40, ground=['grass_block', 'grass_block', 'podzol', 'coarse_dirt', 'rooted_dirt'],
        via=[('dirt_path', 6), ('packed_mud', 2), ('gravel', 1)], meio_fio=[('stripped_spruce_log', 3), ('cobblestone', 2), (None, 5)],
        praca=[('packed_mud', 3), ('dirt_path', 3), ('mud_bricks', 2)], anel='mud_bricks', found='dirt',
        wall=[('spruce_log', 3), ('stripped_spruce_log', 2)], top='spruce_fence', wall_h=5, esp=1, irregular=2,
        post='spruce_fence', lamp='lantern', wood='spruce', pedra='cobblestone', monumento='bone_block', topo='skeleton_skull',
        plantas=[('grass', 6), ('fern', 4), ('dead_bush', 1), ('sweet_berry_bush', 1)], dens=0.12, arvore='spruce',
        riacho=False, la='brown'),
    'kobold': dict(
        raio=41, ground=['stone', 'andesite', 'tuff', 'moss_block', 'coarse_dirt', 'gravel'],
        via=[('mud_bricks', 5), ('packed_mud', 3), ('terracotta', 1)], meio_fio=[('waxed_cut_copper', 2), ('polished_andesite', 3), (None, 2)],
        praca=[('mud_bricks', 3), ('packed_mud', 1), ('waxed_cut_copper', 1)], anel='waxed_cut_copper', found='stone',
        wall=[('cobblestone', 4), ('stone_bricks', 3), ('andesite', 2), ('mossy_cobblestone', 1)], top='cobblestone_wall', wall_h=5, esp=2,
        irregular=1, post='cobblestone_wall', lamp='lantern', wood='spruce', pedra='stone_bricks', monumento='amethyst_block',
        topo='amethyst_cluster', plantas=[('grass', 4), ('fern', 1)], dens=0.14, arvore='cristal', riacho=False, la='orange'),
    'lizardfolk': dict(
        raio=42, ground=['mud', 'grass_block', 'moss_block', 'grass_block', 'mud'],
        via=[('bamboo_planks', 5), ('bamboo_mosaic', 3)], meio_fio=[('stripped_mangrove_log', 3), ('mangrove_planks', 2)],
        praca=[('mud_bricks', 3), ('bamboo_mosaic', 2)], anel='stripped_mangrove_log', found='mud',
        wall=[('mangrove_log', 3), ('stripped_mangrove_log', 1), ('bamboo_block', 2)], top='bamboo_fence', wall_h=4, esp=1, irregular=2,
        post='mangrove_fence', lamp='lantern', wood='mangrove', pedra='mud_bricks', monumento='bone_block', topo='soul_lantern',
        plantas=[('grass', 6), ('fern', 4), ('blue_orchid', 2)], dens=0.2, arvore='mangrove', riacho=True, la='lime'),
    'anao': dict(
        raio=45, ground=['grass_block', 'grass_block', 'coarse_dirt', 'mossy_cobblestone', 'gravel'],
        via=[('polished_diorite', 4), ('diorite', 3), ('calcite', 2), ('smooth_sandstone', 2)], meio_fio=[('polished_deepslate', 4), ('deepslate_bricks', 2)],
        praca=[('polished_diorite', 3), ('smooth_sandstone', 2), ('calcite', 1)], anel='polished_deepslate', found='stone',
        wall=[('stone_bricks', 6), ('cracked_stone_bricks', 1), ('mossy_stone_bricks', 1), ('polished_andesite', 1)], top='stone_brick_wall',
        wall_h=6, esp=2, irregular=0, post='stone_brick_wall', lamp='lantern', wood='spruce', pedra='stone_bricks',
        monumento='waxed_cut_copper', topo='anvil', plantas=[('grass', 6), ('fern', 2), ('cornflower', 1), ('dandelion', 1)], dens=0.16,
        arvore='spruce', riacho=False, la='red'),
    'elfos': dict(
        raio=45, ground=['grass_block', 'grass_block', 'moss_block', 'grass_block'],
        via=[('calcite', 4), ('diorite', 2), ('mossy_stone_bricks', 2), ('birch_planks', 1)], meio_fio=[('moss_block', 4), ('stripped_birch_log', 2), (None, 2)],
        praca=[('calcite', 3), ('polished_diorite', 3)], anel='stripped_birch_log', found='dirt',
        wall=[('azalea_leaves', 5), ('flowering_azalea_leaves', 2), ('birch_log', 1)], top='flowering_azalea_leaves', wall_h=4, esp=2, irregular=1,
        post='birch_fence', lamp='lantern', wood='birch', pedra='mossy_stone_bricks', monumento='calcite', topo='end_rod',
        plantas=[('grass', 5), ('azure_bluet', 2), ('oxeye_daisy', 2), ('allium', 1), ('lily_of_the_valley', 1), ('cornflower', 1)],
        dens=0.22, arvore='birch', riacho=True, la='green'),
}

# palacio + guardas por raca
CENTRO = {'goblin': 'tenda_xama', 'kobold': 'forja_cristal', 'lizardfolk': 'altar_totem', 'anao': 'salao_rei',
          'elfos': 'salao_conselho'}
GUARDAS = {'goblin': ['goblin_bruto', 'goblin_arqueiro'], 'kobold': ['kobold_lanceiro', 'kobold_batedor'],
           'lizardfolk': ['lizardfolk_escudeiro', 'lizardfolk_lanceiro'], 'anao': ['anao_guerreiro', 'anao_besteiro'],
           'elfos': ['elfo_guardiao', 'elfo_arqueiro'], 'orc': ['orc_guerreiro', 'orc_cacador']}
CAMPEAO = {'goblin': 'campeao_goblin', 'kobold': 'campeao_kobold', 'lizardfolk': 'campeao_lizardfolk',
           'anao': 'campeao_anao', 'elfos': 'campeao_elfo'}

# relacoes entre os povos: quem fica preso (2 rivais + 1 animal), quem visita como mercador e o gado
PRESOS = {'goblin': ('anao', 'elfo', 'minecraft:pig'), 'kobold': ('goblin', 'lizardfolk', 'minecraft:chicken'),
          'lizardfolk': ('kobold', 'goblin', 'minecraft:sheep'), 'anao': ('elfo', 'goblin', 'minecraft:chicken'),
          'elfos': ('goblin', 'anao', 'minecraft:pig'), 'orc': ('elfo', 'anao', 'minecraft:goat')}
VISITANTE = {'goblin': 'kobold', 'kobold': 'anao', 'lizardfolk': 'elfo', 'anao': 'kobold', 'elfos': 'lizardfolk', 'orc': 'goblin'}
GADO = {'goblin': 'minecraft:pig', 'kobold': 'minecraft:goat', 'lizardfolk': 'minecraft:chicken',
        'anao': 'minecraft:goat', 'elfos': 'minecraft:sheep'}

PLANTAS = {'grass', 'fern', 'dead_bush', 'brown_mushroom', 'red_mushroom', 'allium', 'azure_bluet', 'oxeye_daisy', 'cornflower',
           'lily_of_the_valley', 'blue_orchid', 'dandelion', 'poppy', 'moss_carpet', 'sweet_berry_bush'}
LOG = ('_log', 'bamboo_block', 'bone_block', 'hay_block')


# ================================================================== utilidades
def curto(name):
    return name.split(':')[-1]


def bloco(b, x, y, z, name, **props):
    if name.endswith('_leaves'):
        props = dict(ES.LEAF, **props)
    elif name.endswith(LOG) and 'axis' not in props:
        props['axis'] = 'y'
    elif name == 'lantern' or name == 'soul_lantern':
        props.setdefault('hanging', 'false')
    b.set(x, y, z, name, **props)


GIRO = {'north': 'east', 'east': 'south', 'south': 'west', 'west': 'north'}


def girar(b, vezes):
    """Copia da construcao girada em passos de 90 graus (posicao, orientacao dos blocos e entidades)."""
    n = ES.Build(b.name)
    n.blocks, n.entities = dict(b.blocks), list(b.entities)
    n.porta = getattr(b, 'porta', None)
    for _ in range(vezes % 4):
        novo = {}
        for (x, y, z), (name, props, nbt) in n.blocks.items():
            p = {}
            for k, v in props.items():
                if k in GIRO:
                    p[GIRO[k]] = v
                elif k == 'facing' and v in GIRO:
                    p[k] = GIRO[v]
                elif k == 'axis' and v in 'xz':
                    p[k] = 'z' if v == 'x' else 'x'
                elif k == 'rotation':
                    p[k] = str((int(v) + 4) % 16)
                elif k == 'shape' and v in ('north_south', 'east_west'):
                    p[k] = 'east_west' if v == 'north_south' else 'north_south'
                else:
                    p[k] = v
            novo[(-z, y, x)] = (name, p, nbt)
        n.blocks = novo
        n.entities = [(-z, y, x, e) for (x, y, z, e) in n.entities]
        if n.porta:
            n.porta = (-n.porta[1], n.porta[0])
    return n


class Ruido:
    """Ruido suave 0..1, para o chao formar manchas em vez de pontos soltos."""

    def __init__(self, rnd, passo=7):
        self.p = passo
        self.g = [[rnd.random() for _ in range(LADO // passo + 4)] for _ in range(LADO // passo + 4)]

    def __call__(self, x, z):
        fx, fz = x / self.p, z / self.p
        i, j = int(fx), int(fz)
        u, v = fx - i, fz - j
        u, v = u * u * (3 - 2 * u), v * v * (3 - 2 * v)
        g = self.g
        return (g[i][j] * (1 - u) + g[i + 1][j] * u) * (1 - v) + (g[i][j + 1] * (1 - u) + g[i + 1][j + 1] * u) * v


def nucleo(p):
    """Celulas realmente ocupadas pela construcao (sem o quintal quadrado em volta)."""
    ocupadas = set()
    for (x, y, z), (name, _, _) in p.blocks.items():
        n = curto(name)
        if n == 'air' or (y >= 1 and n in PLANTAS):
            continue
        if y >= 1 or n in ('water', 'lily_pad'):
            ocupadas.add((x, z))
    return ocupadas


# ================================================================== pecas pequenas (frente = z menor)
def poco(st, rnd):
    b = ES.Build('poco')
    for x in range(5):
        for z in range(5):
            if (x in (0, 4)) and (z in (0, 4)):
                continue
            borda = x in (0, 4) or z in (0, 4)
            bloco(b, x, 0, z, st['anel'])
            if not borda:
                if x == 2 and z == 2:
                    b.set(x, 0, z, 'water')
                else:
                    bloco(b, x, 1, z, st['pedra'])
    for x in (1, 3):
        for y in (2, 3):
            b.set(x, y, 2, st['wood'] + '_fence')
    for x in range(0, 5):
        for z in (1, 2, 3):
            b.set(x, 4, z, st['wood'] + '_slab', type='bottom', waterlogged='false')
    b.set(2, 3, 2, 'chain', axis='y')
    b.porta = (2, -1)
    return b


def horta(st, rnd):
    b = ES.Build('horta')
    w, d = rnd.choice(((8, 6), (7, 7), (9, 5)))
    cultura = rnd.choice(('wheat', 'carrots', 'potatoes'))
    for x in range(w):
        for z in range(d):
            if x in (0, w - 1) or z in (0, d - 1):
                eixo = 'x' if z in (0, d - 1) else 'z'
                b.set(x, 0, z, f"stripped_{st['wood']}_log", axis=eixo)
            elif x == w // 2:
                b.set(x, 0, z, 'water')
            else:
                b.set(x, 0, z, 'farmland', moisture='7')
                b.set(x, 1, z, cultura, age=str(rnd.choice((4, 6, 7, 7))))
    b.set(0, 1, 0, 'composter')
    b.set(w - 1, 1, d - 1, 'hay_block', axis='y')
    b.porta = (w // 2, -1)
    return b


def curral(st, rnd, animal):
    b = ES.Build('curral')
    w, d = rnd.choice(((7, 6), (6, 8), (8, 6)))
    for x in range(w):
        for z in range(d):
            b.set(x, 0, z, rnd.choice(('coarse_dirt', 'grass_block', 'coarse_dirt')))
            if x in (0, w - 1) or z in (0, d - 1):
                b.set(x, 1, z, st['wood'] + '_fence')
    b.set(w // 2, 1, 0, st['wood'] + '_fence_gate', facing='north', open='false', in_wall='false', powered='false')
    b.set(1, 1, d - 2, 'hay_block', axis='x')
    b.set(w - 2, 1, d - 2, 'water_cauldron', level='3')
    for x, z in ((2, 2), (w - 3, 2), (w // 2, d - 3)):
        b.entity(x, 1, z, animal)
    b.porta = (w // 2, -1)
    return b


def barraca(st, rnd, visitante):
    """Barraca do mercador que veio de outra cidade."""
    b = ES.Build('barraca')
    for x in range(6):
        for z in range(5):
            bloco(b, x, 0, z, st['wood'] + '_planks')
    for x in (0, 5):
        for z in (0, 4):
            for y in (1, 2, 3):
                b.set(x, y, z, st['wood'] + '_fence')
    for x in range(6):
        for z in range(5):
            b.set(x, 4, z, (st['la'] if x % 2 else 'white') + '_wool')
    for x in (1, 2, 3):
        b.set(x, 1, 1, st['wood'] + '_slab', type='top', waterlogged='false')
    b.set(1, 1, 4, 'barrel', facing='up'); b.set(1, 2, 4, 'barrel', facing='up'); b.set(4, 1, 4, 'barrel', facing='north')
    b.set(2, 3, 2, 'lantern', hanging='true')
    b.entity(2, 1, 2, M + visitante)
    b.porta = (2, -1)
    return b


def pilha(st, rnd):
    b = ES.Build('pilha')
    log = {'spruce': 'spruce_log', 'mangrove': 'mangrove_log', 'birch': 'birch_log'}[st['wood']]
    for x in range(4):
        for z in range(2):
            b.set(x, 1, z, log, axis='z')
            if x in (1, 2):
                b.set(x, 2, z, log, axis='z')
            b.set(x, 0, z, 'coarse_dirt')
    b.set(4, 0, 0, 'coarse_dirt'); b.set(4, 1, 0, 'barrel', facing='up')
    b.porta = (2, -1)
    return b


def porta_cela(b, x, z, facing):
    for y, h in ((1, 'lower'), (2, 'upper')):
        b.set(x, y, z, 'iron_door', half=h, facing=facing, hinge='left', open='false', powered='false')


def prisao(race, st, rnd):
    """Cadeia de 3 celas: dois rivais e um animal. A alavanca ao lado de cada porta de ferro solta o preso."""
    b = ES.Build('prisao')
    W, D = 13, 9
    parede = {'anao': [('deepslate_bricks', 4), ('cracked_deepslate_bricks', 1)],
              'kobold': [('stone_bricks', 3), ('cobblestone', 2)],
              'elfos': [('mossy_stone_bricks', 3), ('stone_bricks', 2)]}[race]
    canto = {'anao': 'polished_deepslate', 'kobold': 'waxed_cut_copper', 'elfos': 'stripped_birch_log'}[race]
    teto = {'anao': 'deepslate_tile', 'kobold': 'waxed_cut_copper', 'elfos': 'dark_oak'}[race]
    for x in range(W):
        for z in range(D):
            bloco(b, x, 0, z, 'smooth_stone' if z < 4 else CR.wpick(rnd, [('cobblestone', 3), ('gravel', 1), ('mossy_cobblestone', 1)]))
            for y in (1, 2, 3):
                b.set(x, y, z, 'air')
    for y in (1, 2, 3):
        for x in range(W):
            bloco(b, x, y, D - 1, CR.wpick(rnd, parede))
            bloco(b, x, y, 4, CR.wpick(rnd, parede))
        for z in range(4, D):
            for x in (0, 4, 8, 12):
                bloco(b, x, y, z, CR.wpick(rnd, parede))
        for x in (0, 12):
            for z in (0, 4, D - 1):
                bloco(b, x, y, z, canto)
        for x in (4, 8):
            bloco(b, x, y, 0, canto)
    for c in range(3):
        x0 = 1 + 4 * c
        porta_cela(b, x0, 4, 'north')
        for x in (x0 + 1, x0 + 2):
            for y in (1, 2):
                b.set(x, y, 4, 'iron_bars')
        b.set(x0 - 1, 2, 3, 'lever', face='wall', facing='north', powered='false')
        b.set(x0 + 1, 2, D - 1, 'iron_bars')
        b.set(x0 + 2, 1, D - 2, 'hay_block', axis='x')
        b.set(x0 + 2, 3, D - 2, 'cobweb')
        b.set(x0 + 1, 3, 2, 'lantern', hanging='true')
    b.set(11, 1, 1, 'barrel', facing='up'); b.set(11, 1, 2, 'chest', nbt=ES.chest_loot(BA.loot(BA.GUARITA[race])), facing='west', type='single', waterlogged='false')
    b.set(1, 1, 1, st['wood'] + '_stairs', facing='west', half='bottom', shape='straight', waterlogged='false')
    # telhado de uma agua, com beiral
    for x in range(-1, W + 1):
        for z in range(-1, D + 1):
            b.set(x, 4, z, teto + '_slab', type='bottom' if z < 4 else 'top', waterlogged='false')
            if 0 <= x < W and 4 < z < D - 1:
                b.set(x, 5, z, teto + '_slab', type='bottom', waterlogged='false')
    for k, quem in enumerate(PRESOS[race]):
        b.entity(2 + 4 * k, 1, 6, quem if ':' in quem else M + quem)
    b.entity(6, 1, 2, M + GUARDAS[race][0])
    b.porta = (6, -1)
    return b


def gaiolas(race, st, rnd):
    """Povos tribais prendem em gaiolas soltas em volta de uma fogueira. O portao abre com a mao."""
    b = ES.Build('prisao')
    w = st['wood']
    for (x0, z0, quem) in ((0, 1, PRESOS[race][0]), (8, 0, PRESOS[race][1]), (4, 7, PRESOS[race][2])):
        for x in range(x0, x0 + 5):
            for z in range(z0, z0 + 5):
                bloco(b, x, 0, z, rnd.choice(('coarse_dirt', 'packed_mud', 'podzol')))
                canto = x in (x0, x0 + 4) and z in (z0, z0 + 4)
                borda = x in (x0, x0 + 4) or z in (z0, z0 + 4)
                for y in (1, 2, 3):
                    if canto:
                        b.set(x, y, z, f'stripped_{w}_log', axis='y')
                    elif borda:
                        b.set(x, y, z, w + '_fence' if y != 2 or (x + z) % 2 else 'iron_bars')
                    else:
                        b.set(x, y, z, 'air')
                if borda and not canto:
                    b.set(x, 4, z, f'stripped_{w}_log', axis='x' if z in (z0, z0 + 4) else 'z')
                else:
                    b.set(x, 4, z, w + '_slab', type='bottom', waterlogged='false')
        gz = z0 if z0 == 7 else z0 + 4            # portao virado para a fogueira
        for y in (1, 2):
            b.set(x0 + 2, y, gz, w + '_fence_gate', facing='north' if gz == z0 else 'south', open='false', in_wall='false', powered='false')
        b.set(x0 + 1, 1, z0 + 2, 'hay_block', axis='z')
        b.entity(x0 + 2, 1, z0 + 2, quem if ':' in quem else M + quem)
    b.set(6, 0, 5, 'cobblestone'); b.set(6, 1, 5, 'campfire', facing='north', lit='true', signal_fire='false', waterlogged='false')
    for (x, z) in ((1, 9), (11, 9)):
        b.set(x, 0, z, 'coarse_dirt')
        for y in (1, 2):
            b.set(x, y, z, w + '_fence')
        b.set(x, 3, z, 'skeleton_skull', rotation='8')
    b.entity(9, 1, 7, M + GUARDAS[race][0])
    b.porta = (6, -1)
    return b


# ================================================================== arvores e enfeites
def arvore(b, rnd, x, z, tipo):
    if tipo == 'cristal':
        h = rnd.randint(2, 4)
        for (dx, dz, hh) in ((0, 0, h), (1, 0, h - 2), (0, 1, h - 1), (-1, 0, 1)):
            for y in range(1, hh + 1):
                b.set(x + dx, y, z + dz, 'amethyst_block' if rnd.random() < 0.7 else 'calcite')
            if hh > 0:
                b.set(x + dx, hh + 1, z + dz, 'amethyst_cluster', facing='up', waterlogged='false')
        return
    folha = {'spruce': 'spruce_leaves', 'mangrove': 'mangrove_leaves', 'birch': rnd.choice(('birch_leaves', 'azalea_leaves'))}[tipo]
    tronco = tipo + '_log'
    if tipo == 'spruce':
        h = rnd.randint(7, 11)
        for y in range(3, h + 2):
            r = 0 if y == h + 1 else min(2.6, (h + 1 - y) * 0.45) * (1 if (h - y) % 2 else 0.65) + 0.5
            for dx in range(-3, 4):
                for dz in range(-3, 4):
                    if math.hypot(dx, dz) <= r and (x + dx, y, z + dz) not in b.blocks:
                        bloco(b, x + dx, y, z + dz, folha)
    else:
        h = rnd.randint(5, 7)
        for y in range(h - 2, h + 3):
            for dx in range(-3, 4):
                for dz in range(-3, 4):
                    if math.hypot(dx, dz, (y - h) * 1.25) <= 2.7 + rnd.uniform(-0.4, 0.3) and (x + dx, y, z + dz) not in b.blocks:
                        bloco(b, x + dx, y, z + dz, folha)
    for y in range(1, h + 1):
        b.set(x, y, z, tronco, axis='y')


def poste(b, st, x, z, alto=3):
    for y in range(1, alto):
        b.set(x, y, z, st['post'])
    bloco(b, x, alto, z, st['lamp'])


# ================================================================== cidade
def cidade(race, seed):
    """Tenta variacoes do tracado ate todas as construcoes caberem e todos os caminhos fecharem."""
    erro = None
    for k in range(40):
        try:
            return tracar(race, seed + 100 * k)
        except RuntimeError as e:
            erro = e
    raise erro


def tracar(race, seed):
    st = STYLE[race]
    rnd = random.Random(seed)
    b = ES.Build('cidade')
    C = LADO / 2
    fases = [(k, rnd.uniform(0, math.tau), a) for k, a in ((2, 3.2), (3, 2.4), (5, 1.3))]

    def raio(t):
        return st['raio'] + sum(a * math.sin(k * t + f) for k, f, a in fases)

    dentro = {(x, z) for x in range(LADO) for z in range(LADO)
              if math.hypot(x - C, z - C) <= raio(math.atan2(z - C, x - C))}

    # distancia ate a borda (1 = celula do contorno)
    dist, frente = {}, [c for c in dentro if any((c[0] + i, c[1] + j) not in dentro for i in (-1, 0, 1) for j in (-1, 0, 1))]
    for c in frente:
        dist[c] = 1
    while frente:
        prox = []
        for (x, z) in frente:
            for d in ((x + 1, z), (x - 1, z), (x, z + 1), (x, z - 1)):
                if d in dentro and d not in dist:
                    dist[d] = dist[(x, z)] + 1
                    prox.append(d)
        frente = prox

    # ---------- chao em manchas ----------
    ruido, ruido2 = Ruido(rnd, 9), Ruido(rnd, 4)
    for (x, z) in dentro:
        v = 0.6 * ruido(x, z) + 0.4 * ruido2(x, z) + rnd.uniform(-0.07, 0.07)
        g = st['ground']
        bloco(b, x, 0, z, g[max(0, min(len(g) - 1, int((v - 0.22) / 0.56 * len(g))))])
        for y in range(1, FUNDACAO + 1):
            b.set(x, -y, z, st['found'])

    # ---------- portoes em angulos desiguais ----------
    a0 = rnd.uniform(0, math.tau)
    portoes = []
    for passo in (0, rnd.uniform(1.7, 2.2), rnd.uniform(3.7, 4.4)):
        t = a0 + passo
        portoes.append((C + math.cos(t) * raio(t), C + math.sin(t) * raio(t), t))

    # ---------- praca fora do centro ----------
    t = rnd.uniform(0, math.tau)
    px, pz = int(C + 6 * math.cos(t)), int(C + 6 * math.sin(t))
    RP = 7
    praca = {(x, z) for (x, z) in dentro if math.hypot(x - px, z - pz) <= RP + 0.8 * math.sin(3 * math.atan2(z - pz, x - px) + a0)}
    ocupado = {}                                   # celula -> nome da construcao
    reservado = set(praca)
    for (gx, gz, t) in portoes:                    # entrada livre atras de cada portao
        for k in range(0, 11):
            for i in range(-3, 4):
                reservado.add((round(gx - math.cos(t) * k - math.sin(t) * i), round(gz - math.sin(t) * k + math.cos(t) * i)))

    # ---------- riacho ----------
    agua = set()
    if st['riacho']:
        t = portoes[0][2] + rnd.uniform(0.75, 1.0)
        dx, dz = math.cos(t), math.sin(t)
        lado = 15 if (px - C) * -dz + (pz - C) * dx < 0 else -15
        f = rnd.uniform(0, math.tau)
        for k in range(-LADO, LADO):
            s = k / 2
            o = lado + 4.5 * math.sin(s / 9 + f)
            cx, cz = C + dx * s - dz * o, C + dz * s + dx * o
            for x in range(int(cx) - 3, int(cx) + 4):
                for z in range(int(cz) - 3, int(cz) + 4):
                    if math.hypot(x - cx, z - cz) <= 1.7 and dist.get((x, z), 0) >= 6 and (x, z) not in reservado:
                        agua.add((x, z))

    # ---------- construcoes em posicoes livres ----------
    lotes = []

    def testar(p, x0, z0, folga):
        cel = [(x + x0, z + z0) for (x, z) in p.nucleo]
        for c in cel:
            if dist.get(c, 0) < 5 or c in reservado or c in agua or c in ocupado:
                return None
        for (x, z) in p.contorno:
            for (i, j) in ((folga, 0), (-folga, 0), (0, folga), (0, -folga), (folga - 1, folga - 1), (1 - folga, folga - 1),
                           (folga - 1, 1 - folga), (1 - folga, 1 - folga)):
                if (x + x0 + i, z + z0 + j) in ocupado:
                    return None
        ex, ez = p.porta[0] + x0, p.porta[1] + z0
        if dist.get((ex, ez), 0) < 4 or (ex, ez) in ocupado or (ex, ez) in agua:
            return None
        return cel

    def preparar(p, giro):
        q = girar(p, giro)
        q.nucleo = nucleo(q)
        q.contorno = [c for c in q.nucleo if any((c[0] + i, c[1] + j) not in q.nucleo for i, j in ((1, 0), (-1, 0), (0, 1), (0, -1)))]
        return q

    def colocar(p, folga=3, perto=None, tentativas=2500):
        if not getattr(p, 'porta', None):
            nuc = nucleo(p)
            portas = [c for c, v in p.blocks.items() if v[0].endswith('_door') and v[1].get('half') == 'lower' and c[1] <= 2]
            fx = portas[0][0] if portas else round((min(c[0] for c in nuc) + max(c[0] for c in nuc)) / 2)
            p.porta = (fx, min((c[1] for c in nuc if abs(c[0] - fx) <= 1), default=min(c[1] for c in nuc)) - 1)
        giros = [preparar(p, g) for g in range(4)]
        melhor = None
        for _ in range(tentativas):
            g = rnd.randrange(4)
            q = giros[g]
            if perto:
                x0, z0 = perto[0] + rnd.randint(-17, 17), perto[1] + rnd.randint(-17, 17)
            else:
                x0, z0 = rnd.randrange(LADO), rnd.randrange(LADO)
            cx = x0 + sum(c[0] for c in q.contorno) / len(q.contorno)
            cz = z0 + sum(c[1] for c in q.contorno) / len(q.contorno)
            ex, ez = q.porta[0] + x0, q.porta[1] + z0
            alvo = min([(px, pz)] + [(u, v) for u, v, _ in portoes], key=lambda a: math.hypot(a[0] - cx, a[1] - cz))
            if perto:
                alvo = (px, pz)
            frente_ok = math.hypot(ex - alvo[0], ez - alvo[1]) - math.hypot(cx - alvo[0], cz - alvo[1])
            nota = rnd.uniform(0, 9) + frente_ok * 0.9
            nota += math.hypot(cx - px, cz - pz) * (1.0 if perto else 0.10)
            if melhor and nota >= melhor[0]:
                continue
            cel = testar(q, x0, z0, folga)
            if cel:
                melhor = (nota, q, x0, z0, cel)
        if not melhor:
            return False
        _, q, x0, z0, cel = melhor
        for c in cel:
            ocupado[c] = p.name
        lotes.append((q, x0, z0))
        reservado.add((q.porta[0] + x0, q.porta[1] + z0))
        return True

    predios = [fn() for fn in (CE.ALL + CR.ELFOS_NOVAS if race == 'elfos' else CR.POR_RACA[race])]
    centro = next(p for p in predios if p.name == CENTRO[race])
    outros = sorted((p for p in predios if p is not centro), key=lambda p: -len(nucleo(p)))
    faltou = []
    if not colocar(centro, perto=(px, pz)):
        raise RuntimeError(f'{race}: palacio nao coube')
    cadeia = gaiolas(race, st, rnd) if race in ('goblin', 'lizardfolk') else prisao(race, st, rnd)
    for p in outros[:3] + [cadeia] + outros[3:]:
        if not colocar(p):
            faltou.append(p.name)
    if faltou:
        raise RuntimeError(f'{race}: nao couberam {faltou}')
    pequenas = [barraca(st, rnd, VISITANTE[race]), poco(st, rnd), curral(st, rnd, GADO[race]), horta(st, rnd)]
    for p in pequenas:
        if not colocar(p, folga=2):
            raise RuntimeError(f'{race}: {p.name} nao coube')
    casas = [p for p in outros if len(nucleo(p)) < 190]
    rnd.shuffle(casas)
    for p in casas[:3]:                            # repete ate 3 casas, em outra rotacao
        colocar(ES_copia(p), tentativas=1500)
    for fn in (horta, pilha, pilha, horta):
        colocar(fn(st, rnd), folga=2, tentativas=1200)

    ruas_de = []
    for (q, x0, z0) in lotes:
        perto_nuc = {(x + i, z + j) for (x, z) in q.nucleo for i in (-1, 0, 1) for j in (-1, 0, 1)}
        for (x, y, z), (name, props, nbt) in q.blocks.items():
            n = curto(name)
            c = (x + x0, z + z0)
            if c not in dentro or (n == 'air' and y <= 0):
                continue
            if (x, z) not in q.nucleo:             # quintal: so uma borda irregular
                if (x, z) not in perto_nuc or c in ocupado or c in praca or c in agua or rnd.random() < 0.35:
                    continue
            b.blocks[(c[0], y, c[1])] = (name, dict(props), nbt)
        for (x, y, z, eid) in q.entities:
            b.entity(x + x0, y, z + z0, eid)
        ruas_de.append((q.porta[0] + x0, q.porta[1] + z0))

    # ---------- caminhos: do portao a praca, e de cada porta ate a rua mais proxima ----------
    custo = {}
    for c in dentro:
        if c in ocupado or dist[c] < 2:
            continue
        colado = any((c[0] + i, c[1] + j) in ocupado for i in (-1, 0, 1) for j in (-1, 0, 1))
        custo[c] = 1 + 2.2 * ruido2(*c) + (5 if colado else 0) + (7 if c in agua else 0) + (4 if dist[c] < 4 else 0)
    vias = set(praca)

    def rota(ini, larg):
        ini = min(custo, key=lambda c: (c[0] - ini[0]) ** 2 + (c[1] - ini[1]) ** 2)
        fila, ant, g = [(0, ini)], {ini: None}, {ini: 0}
        fim = None
        while fila:
            d, c = heapq.heappop(fila)
            if c in vias:
                fim = c
                break
            if d > g[c]:
                continue
            for (i, j, k) in ((1, 0, 1), (-1, 0, 1), (0, 1, 1), (0, -1, 1), (1, 1, 1.42), (1, -1, 1.42), (-1, 1, 1.42), (-1, -1, 1.42)):
                n = (c[0] + i, c[1] + j)
                if n not in custo or (i and j and ((c[0] + i, c[1]) not in custo or (c[0], c[1] + j) not in custo)):
                    continue
                nd = d + custo[n] * k
                if nd < g.get(n, 1e9):
                    g[n], ant[n] = nd, c
                    heapq.heappush(fila, (nd, n))
        if fim is None:
            raise RuntimeError(f'{race}: porta sem caminho em {ini}')
        linha = []
        while fim:
            linha.append(fim)
            fim = ant[fim]
        nova = set()
        for (x, z) in linha:
            for i in range(-2, 3):
                for j in range(-2, 3):
                    if math.hypot(i, j) <= larg and (x + i, z + j) in custo:
                        nova.add((x + i, z + j))
        vias.update(nova)
        return linha

    linhas = [rota((gx - 2 * math.cos(t), gz - 2 * math.sin(t)), 1.5) for (gx, gz, t) in portoes]
    for e in sorted(ruas_de, key=lambda e: math.hypot(e[0] - px, e[1] - pz)):
        linhas.append(rota(e, 1.0))

    def limpar(c, ate=3):
        for y in range(1, ate + 1):
            if (c[0], y, c[1]) in b.blocks and curto(b.blocks[(c[0], y, c[1])][0]) in PLANTAS | {'air'}:
                del b.blocks[(c[0], y, c[1])]

    for c in agua:
        b.set(c[0], 0, c[1], 'water')
        b.set(c[0], -1, c[1], 'clay' if ruido2(*c) > 0.5 else 'gravel')
        limpar(c)
    for c in vias:
        limpar(c)
        if c in agua:
            b.set(c[0], 0, c[1], st['wood'] + '_planks')
        elif c in praca:
            d = math.hypot(c[0] - px, c[1] - pz)
            raiz = 3.4 < d <= 4.4
            bloco(b, c[0], 0, c[1], st['anel'] if raiz else CR.wpick(rnd, st['praca']))
        else:
            bloco(b, c[0], 0, c[1], CR.wpick(rnd, st['via']))
    # meio-fio, guarda-corpo das pontes e borda da praca
    beira = {(x + i, z + j) for (x, z) in vias for (i, j) in ((1, 0), (-1, 0), (0, 1), (0, -1))} - vias
    for c in beira:
        if c not in dentro or c in ocupado or dist[c] < 3:
            continue
        if c in agua:
            if any((c[0] + i, c[1] + j) in vias for i, j in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                b.set(c[0], 0, c[1], st['wood'] + '_planks')
                b.set(c[0], 1, c[1], st['wood'] + '_fence')
            continue
        m = CR.wpick(rnd, st['meio_fio'])
        if m:
            limpar(c)
            bloco(b, c[0], 0, c[1], m)

    # ---------- monumento e Campeao na praca ----------
    for x in range(-1, 2):
        for z in range(-1, 2):
            bloco(b, px + x, 1, pz + z, st['pedra'])
    for y in (2, 3):
        bloco(b, px, y, pz, st['monumento'])
    b.set(px, 4, pz, st['topo'], **({'facing': 'up'} if st['topo'] in ('end_rod', 'amethyst_cluster') else
                                   {'facing': 'north'} if st['topo'] == 'anvil' else {'rotation': '6'} if 'skull' in st['topo'] else
                                   {'hanging': 'false'}))
    for (i, j) in ((1, 1), (-1, 1), (1, -1), (-1, -1)):
        bloco(b, px + i, 2, pz + j, st['lamp'])
    b.entity(px + 3, 1, pz, M + CAMPEAO[race])

    livre = lambda c, r=0: all((c[0] + i, c[1] + j) in dentro and dist[(c[0] + i, c[1] + j)] >= 3 and (c[0] + i, c[1] + j) not in ocupado
                               and (c[0] + i, c[1] + j) not in vias and (c[0] + i, c[1] + j) not in agua and (c[0] + i, c[1] + j) not in usados
                               for i in range(-r, r + 1) for j in range(-r, r + 1))
    usados = set()

    # ---------- postes, bancos e canteiros na beira dos caminhos ----------
    cand = [c for c in sorted(beira) if livre(c)]
    rnd.shuffle(cand)
    postes = []
    for c in cand:
        if all(math.hypot(c[0] - p[0], c[1] - p[1]) >= 8.5 for p in postes):
            postes.append(c); usados.add(c)
            limpar(c)
            poste(b, st, *c, alto=rnd.choice((3, 3, 4)))
    bancos = 0
    for c in cand:
        if bancos >= 7 or not livre(c) or min(math.hypot(c[0] - p[0], c[1] - p[1]) for p in postes) < 2:
            continue
        for (i, j, f) in ((1, 0, 'west'), (-1, 0, 'east'), (0, 1, 'north'), (0, -1, 'south')):
            lado2 = (c[0] + (j != 0), c[1] + (i != 0))
            if (c[0] + i, c[1] + j) in vias and lado2 in beira and livre(lado2) and (lado2[0] + i, lado2[1] + j) in vias:
                for d in (c, lado2):
                    limpar(d); usados.add(d)
                    b.set(d[0], 1, d[1], st['wood'] + '_stairs', facing=f, half='bottom', shape='straight', waterlogged='false')
                bancos += 1
                break

    # ---------- arvores nos vazios, depois plantas ----------
    cand = [c for c in sorted(dentro) if livre(c, 2)]
    rnd.shuffle(cand)
    plantadas = []
    for c in cand:
        if len(plantadas) >= 22:
            break
        if all(math.hypot(c[0] - p[0], c[1] - p[1]) >= 5.5 for p in plantadas) and livre(c, 2):
            plantadas.append(c)
            usados.update((c[0] + i, c[1] + j) for i in (-1, 0, 1) for j in (-1, 0, 1))
            for i in (-1, 0, 1):
                for j in (-1, 0, 1):
                    limpar((c[0] + i, c[1] + j))
            if st['arvore'] != 'cristal':
                b.set(c[0], 0, c[1], 'grass_block' if race != 'lizardfolk' else 'mud')
            arvore(b, rnd, c[0], c[1], st['arvore'])
    for c in sorted(dentro):
        if c not in ocupado and c not in vias and c not in agua and dist[c] > st['esp'] and (c[0], 1, c[1]) not in b.blocks:
            if curto(b.get(c[0], 0, c[1])) in E_GRASS and rnd.random() < st['dens'] * (0.4 + 1.6 * ruido(*c)):
                b.set(c[0], 1, c[1], CR.wpick(rnd, [p for p in st['plantas'] if p[0] != 'dead_bush']))

    # ---------- muralha, torres e portoes ----------
    h = st['wall_h']

    def torre(x, z, r, alt):
        for i in range(-r, r + 1):
            for j in range(-r, r + 1):
                if math.hypot(i, j) > r + 0.3:
                    continue
                c = (x + i, z + j)
                if c not in b_chao:
                    b.set(c[0], -1, c[1], st['found'])
                bloco(b, c[0], 0, c[1], CR.wpick(rnd, st['wall']))
                for y in range(1, alt + 1):
                    bloco(b, c[0], y, c[1], CR.wpick(rnd, st['wall']))
                if math.hypot(i, j) > r - 0.8:
                    bloco(b, c[0], alt + 1, c[1], st['top'])
        b.set(x, alt + 1, z, st['post'])
        bloco(b, x, alt + 2, z, st['lamp'])

    b_chao = dentro
    vao = {}
    for (gx, gz, t) in portoes:
        for c in dentro:
            u = (c[0] - gx) * math.cos(t) + (c[1] - gz) * math.sin(t)
            v = -(c[0] - gx) * math.sin(t) + (c[1] - gz) * math.cos(t)
            if abs(v) <= 1.9 and -5 <= u <= 5:
                vao[c] = v
    alturas = Ruido(rnd, 5)
    for c in sorted(dentro):
        if dist[c] > st['esp']:
            continue
        if c in vao:
            limpar(c, 4)
            bloco(b, c[0], 0, c[1], CR.wpick(rnd, st['via']))
            for y in (h, h + 1):
                bloco(b, c[0], y, c[1], CR.wpick(rnd, st['wall']))
            continue
        alt = h + (int(alturas(*c) * (st['irregular'] + 1)) if st['irregular'] else 0)
        for y in range(1, alt + 1):
            bloco(b, c[0], y, c[1], CR.wpick(rnd, st['wall']))
        if dist[c] == 1 and (c[0] + c[1]) % 2 == 0:
            bloco(b, c[0], alt + 1, c[1], st['top'])
    for c in vao:
        if dist[c] > st['esp']:
            limpar(c, 4)
            if c in custo and dist[c] <= 6:
                bloco(b, c[0], 0, c[1], CR.wpick(rnd, st['via']))
    for (gx, gz, t) in portoes:                    # torre baixa de cada lado do portao
        for s in (-1, 1):
            torre(round(gx - math.cos(t) - s * 4.1 * math.sin(t)), round(gz - math.sin(t) + s * 4.1 * math.cos(t)), 1, h + 2)
    angs = [t for (_, _, t) in portoes]
    t = a0 + 0.5
    while t < a0 + math.tau - 0.3:                 # torres maiores, com espacamento desigual
        if all(abs(math.atan2(math.sin(t - a), math.cos(t - a))) > 0.3 for a in angs):
            torre(round(C + math.cos(t) * (raio(t) - 1.5)), round(C + math.sin(t) * (raio(t) - 1.5)), 2, h + rnd.randint(3, 5))
        t += rnd.uniform(0.75, 1.15)

    # ---------- guardas ----------
    g = GUARDAS[race]
    for (gx, gz, t) in portoes:
        for k, s in enumerate((-1, 1)):
            b.entity(round(gx - 6 * math.cos(t) - s * math.sin(t)), 1, round(gz - 6 * math.sin(t) + s * math.cos(t)), M + g[k])
    for linha in linhas[:3]:                       # patrulha no meio de cada rua principal
        c = linha[len(linha) // 2]
        b.entity(c[0], 1, c[1], M + g[0])

    # ---------- espaco livre acima do chao ----------
    for (x, z) in dentro:
        for y in range(1, AR + 1):
            if (x, y, z) not in b.blocks:
                b.set(x, y, z, 'air')

    desviar(b)
    b.name = f'cidade_{race}'
    b.resumo = dict(construcoes=len(lotes), arvores=len(plantadas), postes=len(postes), bancos=bancos, portoes=len(portoes))
    conferir(b, race, ocupado, vias, ruas_de, portoes, (px, pz))
    return b


def ES_copia(p):
    n = ES.Build(p.name)
    n.blocks, n.entities, n.porta = dict(p.blocks), list(p.entities), None
    return n


def conferir(b, race, ocupado, vias, portas, portoes, praca):
    """Garante que da para andar de cada portao e de cada porta ate a praca, e que ninguem nasce dentro de bloco."""
    passa = PLANTAS | {'air', 'white_carpet'}

    def anda(x, z):
        return all(curto(b.get(x, y, z) or 'air') in passa for y in (1, 2)) and curto(b.get(x, 0, z) or 'air') not in ('air', 'water')

    ini = (praca[0] + 3, praca[1])
    vistos, fila = {ini}, [ini]
    while fila:
        x, z = fila.pop()
        for c in ((x + 1, z), (x - 1, z), (x, z + 1), (x, z - 1)):
            if c not in vistos and anda(*c):
                vistos.add(c); fila.append(c)
    for (x, z) in portas:
        if not any((x + i, z + j) in vistos for i in (-1, 0, 1) for j in (-1, 0, 1)):
            raise RuntimeError(f'{race}: porta inacessivel {(x, z)}')
    for (gx, gz, t) in portoes:
        if not any((round(gx + i), round(gz + j)) in vistos for i in (-1, 0, 1) for j in (-1, 0, 1)):
            raise RuntimeError(f'{race}: portao fechado {(gx, gz)}')
    for (x, y, z, e) in b.entities:
        if not cabe(b, x, y, z):
            raise RuntimeError(f'{race}: {e} dentro de {b.get(x, y, z)} em {(x, y, z)}')


def cabe(b, x, y, z):
    """Dois blocos livres para uma criatura nascer em (x, y, z)."""
    livres = PLANTAS | {'air', 'cobweb', 'water', 'torch', 'candle', 'rail'}
    return all((n := curto(b.get(x, y + k, z) or 'air')) in livres or (k == 0 and n.endswith(('carpet', 'slab'))) for k in (0, 1))


def desviar(b):
    """Quem ficaria preso num poste ou arvore vai para a celula livre mais proxima, no mesmo andar."""
    ordem = sorted(((i, j) for i in range(-3, 4) for j in range(-3, 4)), key=lambda c: c[0] ** 2 + c[1] ** 2)
    for k, (x, y, z, e) in enumerate(b.entities):
        for (i, j) in ordem:
            if cabe(b, x + i, y, z + j) and curto(b.get(x + i, y - 1, z + j) or 'air') not in ('air', 'water'):
                b.entities[k] = (x + i, y, z + j, e)
                break


def gerar(data_dir):
    out = []
    for k, race in enumerate(STYLE):
        c = cidade(race, 4242 + k)
        size = c.write(f'{data_dir}/structures/{race}/cidade.nbt')
        biomes = CR.BIOMAS.get(race) or ["minecraft:forest", "minecraft:birch_forest", "minecraft:old_growth_birch_forest",
                                         "minecraft:flower_forest", "minecraft:dark_forest"]
        ES.worldgen_race(data_dir, race, [f'{race}/cidade'], biomes, 99123 + k * 7919,
                         structure=f'cidade_{race}', pool=f'{race}/cidade', spacing=64, separation=28,
                         adaptation='beard_box', altura=-FUNDACAO)
        out.append((c, size))
    return out
