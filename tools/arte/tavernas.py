"""
As 5 tavernas de mercenarios: um salao com balcao, mesas e lareira, cada uma com a cara de quem bebe nela.

Coordenadas iguais as de cidades.py: chao em y=0, uma camada de fundacao em y=-1, frente em z menor.
Quem esta em cada uma tambem aparece em taverna/Taverna.java.
"""
import json
import math
import os
import random

import casas_racas as CR
import cidades as CI
import estruturas as ES
from baus import loot
from casas_elficas import door, slab, stairs
from casas_racas import barrel, campfire, candle, chest, pillar, skull, wpick
from cidades import M, bloco
from forja import ASSETS, DATA
from nbtlib import tag

ELITE = dict(goblin='goblin_bruto', kobold='kobold_lanceiro', lizardfolk='lizardfolk_escudeiro', anao='anao_guerreiro',
             elfo='elfo_guardiao', orc='orc_berserker', exilado='exilado_vindicante')
BIOMAS = ['plains', 'sunflower_plains', 'meadow', 'cherry_grove', 'forest', 'flower_forest', 'birch_forest', 'old_growth_birch_forest', 'dark_forest',
          'taiga', 'old_growth_pine_taiga', 'old_growth_spruce_taiga', 'snowy_plains', 'snowy_taiga', 'savanna', 'savanna_plateau', 'badlands', 'wooded_badlands',
          'desert', 'jungle', 'sparse_jungle', 'bamboo_jungle', 'swamp', 'mangrove_swamp', 'windswept_hills', 'windswept_forest', 'grove']
W, D, H = 17, 13, 5          # salao: x de 0 a 16, z de 0 a 12, paredes de 5
MARGEM = 4


class Taverna(ES.Build):
    def __init__(self, nome):
        super().__init__(nome)
        self.rnd = random.Random(sum(map(ord, nome)) * 7)
        self.extra = {}

    def mercenario(self, x, z, povo, raio=3, y=1):
        self.extra[len(self.entities)] = {'Taverna': tag.String(self.name), 'Raio': tag.Int(raio), 'Invulnerable': tag.Byte(1)}
        self.entity(x, y, z, M + ELITE[povo])


# ================================================================== partes do salao
def terreiro(b, mats, trilha):
    """Chao de terra batida em volta, com a borda irregular, e a fundacao."""
    r = b.rnd
    for x in range(-MARGEM, W + MARGEM):
        for z in range(-MARGEM - 1, D + MARGEM):
            fora = max(-x, x - W + 1, -z, z - D + 1, 0)
            if fora >= 3 and r.random() < 0.3 * (fora - 2):
                continue
            bloco(b, x, -1, z, 'dirt')
            bloco(b, x, 0, z, wpick(r, trilha if z < 0 and abs(x - 8) <= 1 else mats))
            for y in range(1, H + 8):
                b.set(x, y, z, 'air')


def salao(b, piso, parede, poste, base=None, topo=None):
    r = b.rnd
    for x in range(W):
        for z in range(D):
            bloco(b, x, 0, z, wpick(r, piso))
            borda = x in (0, W - 1) or z in (0, D - 1)
            if not borda:
                continue
            coluna = (x in (0, W - 1) and z % 4 == 0) or (z in (0, D - 1) and x % 4 == 0)
            for y in range(1, H + 1):
                bloco(b, x, y, z, poste if coluna else wpick(r, base) if base and y == 1 else topo if topo and y == H else wpick(r, parede))


def janelas(b, vidro):
    for x in (2, 14):
        for y in (2, 3):
            b.set(x, y, 0, vidro)
    for z in (2, 6, 10):
        for x in (0, W - 1):
            for y in (2, 3):
                b.set(x, y, z, vidro)


def entrada(b, madeira):
    """Porta dupla no meio da frente; abre para dentro."""
    door(b, 7, 1, 0, 'south', madeira, 'right')
    door(b, 8, 1, 0, 'south', madeira, 'left')
    b.set(7, 3, 0, b.get(4, 3, 0), **b.blocks[(4, 3, 0)][1])
    b.set(8, 3, 0, b.get(4, 3, 0), **b.blocks[(4, 3, 0)][1])


def duas_aguas(b, mat, empena, viga):
    """Cumeeira ao longo da frente, com beiral. mat: um material ou uma lista com pesos (telhado remendado)."""
    r, k = b.rnd, 0
    while True:
        zn, zs, y = -1 + k, D - k, H + 1 + k
        for x in range(-1, W + 1):
            m = wpick(r, mat)
            if zn == zs:
                slab(b, x, y, zn, m)
                continue
            stairs(b, x, y, zn, m, 'south'); stairs(b, x, y, zs, m, 'north')
        if zn >= zs - 1:
            break
        for z in range(zn + 1, zs):
            for x in range(W):
                if x in (0, W - 1):
                    bloco(b, x, y, z, viga if z == (D - 1) // 2 else wpick(r, empena))
                else:
                    b.set(x, y, z, 'air')
        k += 1
    for x in (4, 8, 12):                       # tirantes, de onde pendem as luzes
        for z in range(1, D - 1):
            bloco(b, x, H + 1, z, viga, axis='z')


def luz(b, x, z, y=H, nome='lantern'):
    b.set(x, y, z, nome, hanging='true', waterlogged='false')


def mesa(b, x, z, madeira, cadeira, copo=True):
    """Mesa de 1x2 com quatro lugares."""
    r = b.rnd
    for i in (0, 1):
        b.set(x + i, 1, z, madeira + '_fence')
        b.set(x + i, 2, z, 'brown_carpet' if madeira != 'mangrove' else 'red_carpet')
        stairs(b, x + i, 1, z - 1, cadeira, 'north'); stairs(b, x + i, 1, z + 1, cadeira, 'south')
    if copo:
        b.set(x + r.randrange(2), 2, z, 'candle', candles=str(r.randint(1, 3)), lit='true', waterlogged='false')


def balcao(b, madeira, tampo):
    """Ao fundo, a esquerda: balcao em L com barris na parede. Quem serve fica atras."""
    for x in range(1, 8):
        bloco(b, x, 1, 8, tampo)
    bloco(b, 7, 1, 9, tampo); bloco(b, 7, 1, 10, tampo)
    b.set(7, 1, 11, madeira + '_fence_gate', facing='east', open='false', powered='false', in_wall='false')
    for x in range(1, 7):
        barrel(b, x, 1, 11, 'north')
        if x % 3:
            barrel(b, x, 2, 11, 'north')
        slab(b, x, 3, 11, madeira, 'top')
    b.set(2, 2, 8, 'flower_pot'); candle(b, 4, 2, 8); b.set(6, 2, 8, 'cake', bites='2')
    for x in (3, 6):
        b.set(x, 4, 11, 'potted_red_mushroom' if x == 3 else 'potted_fern')
    chest(b, 1, 1, 10, loot('taverna_' + b.name), 'east')
    for x in (2, 4, 6):                        # bancos do balcao
        stairs(b, x, 1, 7, madeira, 'north')


def lareira(b, pedra, brasa='campfire'):
    """Na parede da direita, com chamine por fora do telhado."""
    x = W - 1
    for z in (5, 6, 7):
        for y in range(1, H + 7):
            bloco(b, x, y, z, wpick(b.rnd, pedra))
            if z != 6 and y <= 3:
                bloco(b, x - 1, y, z, wpick(b.rnd, pedra))
        bloco(b, x - 1, 4, z, wpick(b.rnd, pedra))
    for y in (1, 2, 3):
        b.set(x, y, 6, 'air'); b.set(x - 1, y, 6, 'air'); bloco(b, x + 1, y, 6, wpick(b.rnd, pedra))
    b.set(x, 0, 6, 'netherrack' if brasa == 'campfire' else 'soul_soil')
    b.set(x, 1, 6, brasa, lit='true', facing='north', signal_fire='false', waterlogged='false')
    b.set(x, H + 7, 6, 'campfire', lit='true', facing='north', signal_fire='false', waterlogged='false')


def bandeira(b, x, z, cor, alto=5, madeira='spruce'):
    pillar(b, x, 1, alto, z, madeira + '_fence')
    if cor:
        b.set(x, alto + 1, z, cor + '_banner', rotation='8')


def fora(b, madeira):
    """Barris, lenha e um banco na frente."""
    for x, z, h in ((-2, 1, 2), (-2, 2, 1), (W + 1, 1, 1), (W + 1, 2, 2)):
        for y in range(1, h + 1):
            barrel(b, x, y, z)
    for x in (2, 3, 13, 14):
        stairs(b, x, 1, -2, madeira, 'south')
    for x in (5, 10):                          # lampioes dos dois lados da porta
        pillar(b, x, 1, 2, -2, madeira + '_fence')
        b.set(x, 3, -2, 'lantern', hanging='false', waterlogged='false')


def gente(b, dupla, perdido):
    """dupla: os dois povos da casa; o primeiro serve no balcao. perdido: o terceiro, sozinho no canto."""
    a, c = dupla
    b.mercenario(4, 9, a, 1)
    b.mercenario(13, 10, a); b.mercenario(8, 4, c); b.mercenario(5, 5, c)
    b.mercenario(13, 2, perdido, 2)


# ================================================================== as cinco
def caneca_rachada():
    """Orcs e goblins: carvalho escuro, pedra bruta e uma caneca gigante no telhado."""
    b = Taverna('caneca_rachada')
    terreiro(b, [('coarse_dirt', 5), ('grass_block', 3), ('packed_mud', 2)], [('dirt_path', 5), ('gravel', 1)])
    salao(b, [('dark_oak_planks', 5), ('spruce_planks', 3)], [('spruce_planks', 4), ('stripped_spruce_log', 1)], 'dark_oak_log', [('cobblestone', 3), ('mossy_cobblestone', 1)], 'dark_oak_planks')
    janelas(b, 'glass_pane'); entrada(b, 'dark_oak')
    duas_aguas(b, 'dark_oak', [('spruce_planks', 1)], 'dark_oak_log')
    lareira(b, [('cobblestone', 4), ('mossy_cobblestone', 1), ('stone', 1)])
    balcao(b, 'dark_oak', 'stripped_dark_oak_log')
    for x, z in ((3, 3), (10, 3), (11, 9)):
        mesa(b, x, z, 'dark_oak', 'spruce')
    for x, z in ((4, 3), (8, 6), (12, 3), (12, 9), (4, 9), (8, 10)):
        luz(b, x, z)
    y0 = H + 5                                 # a caneca, em cima do beiral da frente
    for x in range(5, 11):
        for z in range(-1, 5):
            d = math.hypot(x - 7.5, z - 1.5)
            if d > 3.1:
                continue
            for y in range(y0 - 3 if z > 1 else y0 - 1, y0 + 5):
                if y > y0 - 1 or d > 0:
                    casca = d > 2.0 or y <= y0
                    bloco(b, x, y, z, ('waxed_cut_copper' if y in (y0 + 1, y0 + 3) else 'stripped_oak_log') if casca else 'white_wool')
            if d <= 2.2:
                b.set(x, y0 + 5, z, 'white_wool')
    for y in range(y0 + 1, y0 + 4):            # asa
        bloco(b, 12, y, 1, 'stripped_oak_log')
    for y in (y0 + 1, y0 + 3):
        bloco(b, 11, y, 1, 'stripped_oak_log', axis='x')
    for x, y in ((6, y0 + 4), (6, y0 + 3), (7, y0 + 2), (7, y0 + 1), (6, y0)):      # a rachadura, com a espuma aparecendo
        b.set(x, y, -1, 'black_concrete')
    b.set(5, y0 + 4, 0, 'white_wool'); b.set(5, y0 + 3, 0, 'white_wool')
    fora(b, 'dark_oak')
    bandeira(b, -3, -3, 'red', madeira='dark_oak'); bandeira(b, W + 2, -3, 'lime', madeira='dark_oak')
    gente(b, ('orc', 'goblin'), 'elfo')
    return b


def brasa_brejo():
    """Kobolds e lizardfolk: barro, mangue e cobre, com um braseiro no meio do salao e lama em volta."""
    b = Taverna('brasa_brejo')
    terreiro(b, [('mud', 4), ('packed_mud', 3), ('moss_block', 2), ('grass_block', 2)], [('packed_mud', 3), ('mud_bricks', 2)])
    salao(b, [('mangrove_planks', 4), ('packed_mud', 1)], [('mud_bricks', 5), ('packed_mud', 2)], 'mangrove_log', [('mud_bricks', 1)], 'waxed_cut_copper')
    janelas(b, 'orange_stained_glass_pane'); entrada(b, 'mangrove')
    # telhado de quatro aguas, com abertura para a fumaca
    k = 0
    while D - k - (-1 + k) >= 6:
        y, x0, x1, z0, z1 = H + 1 + k, -1 + k, W - k, -1 + k, D - k
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                m = 'waxed_weathered_cut_copper' if k % 3 == 2 else 'mangrove'
                if z in (z0, z1):
                    stairs(b, x, y, z, m, 'south' if z == z0 else 'north')
                elif x in (x0, x1):
                    stairs(b, x, y, z, m, 'east' if x == x0 else 'west')
                elif (x, z) and k:
                    b.set(x, y, z, 'air')
        k += 1
    y, x0, x1, z0, z1 = H + 1 + k, -1 + k, W - k, -1 + k, D - k
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            if x in (x0, x1) or z in (z0, z1):
                b.set(x, y, z, 'mangrove_fence')
                slab(b, x, y + 1, z, 'waxed_weathered_cut_copper')
            else:
                b.set(x, y, z, 'air'); slab(b, x, y + 1, z, 'waxed_weathered_cut_copper')
    for x in (4, 12):
        for z in range(1, D - 1):
            bloco(b, x, H + 1, z, 'stripped_mangrove_log', axis='z')
    for x in range(7, 10):                     # braseiro
        for z in range(4, 7):
            meio = x == 8 and z == 5
            if meio:
                b.set(x, 0, z, 'magma_block'); campfire(b, x, 1, z)
            else:
                slab(b, x, 1, z, 'mud_brick')
    balcao(b, 'mangrove', 'waxed_cut_copper')
    for x, z in ((3, 3), (12, 3), (12, 9)):
        mesa(b, x, z, 'mangrove', 'mangrove')
    for x, z in ((4, 3), (12, 6), (12, 3), (12, 10), (4, 9), (4, 6)):
        luz(b, x, z)
    for x, z, h in ((15, 11, 3), (15, 10, 1), (1, 1, 2)):       # cristais da mina
        for y in range(1, h):
            b.set(x, y, z, 'amethyst_block')
        b.set(x, h, z, 'amethyst_cluster', facing='up', waterlogged='false')
    for x, z in ((-3, 5), (-3, 6), (-2, 6), (W + 2, 8), (W + 2, 9), (W + 1, 9)):       # poças
        b.set(x, 0, z, 'water', level='0'); b.set(x, -1, z, 'mud')
    b.set(W + 2, 1, 8, 'lily_pad')
    for z in (4, 8):
        skull(b, -2, 1, z, 12)
    fora(b, 'mangrove')
    bandeira(b, -3, -3, 'purple', madeira='mangrove'); bandeira(b, W + 2, -3, 'cyan', madeira='mangrove')
    b.mercenario(4, 9, 'kobold', 1); b.mercenario(12, 5, 'kobold'); b.mercenario(5, 5, 'lizardfolk'); b.mercenario(10, 9, 'lizardfolk'); b.mercenario(14, 2, 'elfo', 2)
    return b


def ultima_estrela():
    """Anoes e exilados: pedra talhada embaixo, cupula de quartzo e prisma em cima."""
    b = Taverna('ultima_estrela')
    terreiro(b, [('grass_block', 5), ('gravel', 2), ('andesite', 1)], [('stone_bricks', 3), ('polished_andesite', 2)])
    salao(b, [('polished_andesite', 4), ('polished_deepslate', 2)], [('stone_bricks', 6), ('cracked_stone_bricks', 1)], 'polished_deepslate', [('deepslate_bricks', 1)], 'smooth_quartz')
    janelas(b, 'purple_stained_glass_pane'); entrada(b, 'spruce')
    for x in range(-1, W + 1):                 # laje com ameias
        for z in range(-1, D + 1):
            beira = x in (-1, W) or z in (-1, D)
            if beira:
                stairs(b, x, H + 1, z, 'deepslate_tile', 'south' if z == -1 else 'north' if z == D else 'east' if x == -1 else 'west')
            else:
                bloco(b, x, H + 1, z, 'smooth_quartz' if x in (0, W - 1) or z in (0, D - 1) else 'deepslate_tiles')
    cx, cz, r = 8, 6, 5.2                      # cupula aberta por dentro
    for dy in range(0, 6):
        for x in range(cx - 6, cx + 7):
            for z in range(cz - 6, cz + 7):
                d = math.sqrt((x - cx) ** 2 + (z - cz) ** 2 + (dy * 1.1) ** 2)
                if d < r - .95:
                    b.set(x, H + 1 + dy, z, 'air')
                elif d < r + .05:
                    b.set(x, H + 1 + dy, z, 'smooth_quartz' if x == cx or z == cz or dy == 0 else b.rnd.choice(['purple_stained_glass', 'glass', 'light_blue_stained_glass']))
    topo = H + 6
    for y in range(topo, topo + 3):
        b.set(cx, y, cz, 'purpur_pillar', axis='y')
    for x, y in ((0, 3), (0, 4), (0, 5), (1, 4), (-1, 4)):       # a estrela
        b.set(cx + x, topo + y, cz, 'amethyst_block')
    b.set(cx, topo + 4, cz - 1, 'sea_lantern'); b.set(cx, topo + 4, cz + 1, 'sea_lantern')
    b.set(cx, topo + 6, cz, 'end_rod', facing='up'); b.set(cx + 2, topo + 4, cz, 'end_rod', facing='east'); b.set(cx - 2, topo + 4, cz, 'end_rod', facing='west')
    lareira(b, [('stone_bricks', 4), ('deepslate_bricks', 1)], 'soul_campfire')
    balcao(b, 'spruce', 'chiseled_stone_bricks')
    for x, z in ((3, 3), (11, 3), (11, 9)):
        mesa(b, x, z, 'spruce', 'spruce')
    for x, z in ((3, 2), (13, 2), (13, 10), (4, 10), (2, 6), (13, 4)):
        luz(b, x, z)
    b.set(cx, H + 4, cz, 'chain', axis='y', waterlogged='false'); b.set(cx, H + 5, cz, 'chain', axis='y', waterlogged='false')
    b.set(cx, H + 3, cz, 'sea_lantern')
    fora(b, 'spruce')
    bandeira(b, -3, -3, 'orange'); bandeira(b, W + 2, -3, 'light_blue')
    gente(b, ('anao', 'exilado'), 'elfo')
    return b


def presa_escama():
    """Orcs, lizardfolk e anoes: salao comprido de abeto com presas gigantes na porta."""
    b = Taverna('presa_escama')
    terreiro(b, [('packed_mud', 3), ('coarse_dirt', 3), ('podzol', 2), ('grass_block', 2)], [('dirt_path', 3), ('packed_mud', 2)])
    salao(b, [('spruce_planks', 4), ('dark_oak_planks', 1)], [('stripped_spruce_log', 3), ('spruce_planks', 3)], 'spruce_log', [('andesite', 2), ('cobblestone', 2)], 'stripped_dark_oak_log')
    janelas(b, 'spruce_fence'); entrada(b, 'spruce')
    duas_aguas(b, 'spruce', [('stripped_spruce_log', 1)], 'spruce_log')
    lareira(b, [('andesite', 3), ('cobblestone', 2)])
    balcao(b, 'spruce', 'stripped_spruce_log')
    for x, z in ((3, 3), (10, 3), (11, 9)):
        mesa(b, x, z, 'spruce', 'spruce')
    for x, z in ((4, 3), (8, 6), (12, 3), (12, 9), (4, 9), (8, 10)):
        luz(b, x, z)
    for lado in (-1, 1):                       # duas presas em arco na frente da porta
        for y, dx in ((1, 5), (2, 5), (3, 5), (4, 4), (5, 4), (6, 3), (7, 2), (7, 3)):
            x = 7.5 + lado * (dx - .5)
            bloco(b, int(x), y, -3, 'bone_block')
            if y < 4:
                bloco(b, int(x + lado), y, -3, 'bone_block')
    for x in range(1, W, 3):                   # espinhos ao longo da cumeeira
        bloco(b, x, H + 8, 6, 'bone_block'); b.set(x, H + 9, 6, 'pointed_dripstone', thickness='tip', vertical_direction='up', waterlogged='false')
    for x, z in ((2, 0), (14, 0)):             # escudos pendurados
        b.set(x, 4, -1, 'spruce_trapdoor', facing='north', half='bottom', open='true', powered='false', waterlogged='false')
    b.set(4, 4, -1, 'green_wall_banner', facing='north'); b.set(12, 4, -1, 'red_wall_banner', facing='north')
    b.set(13, 1, 11, 'grindstone', face='floor', facing='north'); b.set(15, 1, 11, 'target'); b.set(15, 2, 11, 'target')
    fora(b, 'spruce')
    bandeira(b, -3, -3, 'red'); bandeira(b, W + 2, -3, 'cyan')
    gente(b, ('orc', 'lizardfolk'), 'anao')
    return b


def sem_bandeira():
    """Goblins, kobolds e um exilado: tudo remendado, mastros sem pano e um pedaco de nave no telhado."""
    b = Taverna('sem_bandeira')
    terreiro(b, [('coarse_dirt', 4), ('gravel', 3), ('grass_block', 2), ('cobblestone', 1)], [('gravel', 3), ('cobblestone', 2)])
    remendo = [('oak_planks', 4), ('spruce_planks', 3), ('mud_bricks', 2), ('cobblestone', 2), ('birch_planks', 1), ('waxed_exposed_cut_copper', 1)]
    salao(b, [('oak_planks', 4), ('cobblestone', 1), ('spruce_planks', 2)], remendo, 'oak_log', [('cobblestone', 3), ('mossy_cobblestone', 2)])
    janelas(b, 'iron_bars'); entrada(b, 'oak')
    duas_aguas(b, [('oak', 4), ('spruce', 3), ('mangrove', 1), ('waxed_exposed_cut_copper', 2)], remendo, 'oak_log')
    lareira(b, [('bricks', 3), ('cobblestone', 2)])
    balcao(b, 'oak', 'stripped_oak_log')
    for (x, z), (m, c) in zip(((3, 3), (10, 3), (11, 9)), (('oak', 'spruce'), ('spruce', 'oak'), ('birch', 'mangrove'))):
        mesa(b, x, z, m, c)
    for x, z in ((4, 3), (8, 6), (12, 3), (12, 9), (4, 9), (8, 10)):
        luz(b, x, z)
    for i in range(7):                         # casco da nave fincado no telhado
        for j in (0, 1, 2):
            if i + j < 8:
                bloco(b, 2 + j, H + 3 + i, 2 + i // 3 + (j == 1), 'purpur_block' if (i + j) % 4 == 0 else 'smooth_quartz')
    b.set(3, H + 10, 5, 'purple_stained_glass'); b.set(2, H + 10, 4, 'end_rod', facing='up')
    for i, cor in enumerate(('red', 'lime', 'purple', 'orange', 'white')):       # toldo de panos na frente
        for x in range(1 + i * 3, 4 + i * 3):
            if x < W:
                b.set(x, 4, -1, cor + '_wool')
                if not 6 <= x <= 9:
                    b.set(x, 3 if x % 2 else 4, -2, cor + '_carpet' if x % 2 == 0 else 'air')
    fora(b, 'oak')
    for x, z, h in ((-3, -3, 6), (W + 2, -3, 4), (-3, 10, 5), (W + 2, 10, 7)):       # mastros vazios
        bandeira(b, x, z, None, h, 'oak'); b.set(x, h + 1, z, 'lightning_rod', facing='up', powered='false', waterlogged='false')
    gente(b, ('goblin', 'kobold'), 'exilado')
    return b


TODAS = [caneca_rachada, brasa_brejo, ultima_estrela, presa_escama, sem_bandeira]


def conferir(b):
    """Todos cabem de pe e quem esta no salao alcanca a porta."""
    livres = CI.PLANTAS | {'air'}

    def anda(x, z):
        return all(CI.curto(b.get(x, y, z) or 'stone') in livres for y in (1, 2))
    vistos, fila = {(7, 1), (8, 1)}, [(7, 1), (8, 1)]
    while fila:
        x, z = fila.pop()
        for c in ((x + 1, z), (x - 1, z), (x, z + 1), (x, z - 1)):
            if c not in vistos and 0 < c[0] < W - 1 and 0 < c[1] < D - 1 and anda(*c):
                vistos.add(c); fila.append(c)
    assert anda(7, -1) and anda(8, -1), b.name + ': porta tapada'
    for k, (x, y, z, e) in enumerate(b.entities):
        assert all(CI.curto(b.get(x, i, z) or 'air') == 'air' for i in (1, 2, 3)), f'{b.name}: {e} em {(x, z)} dentro de {[b.get(x, i, z) for i in (1, 2, 3)]}'
        assert k == 0 or (x, z) in vistos, f'{b.name}: {e} preso em {(x, z)}'


# ================================================================== textos
T, L = 'taverna.povosdomundo.', 'lugar.povosdomundo.taverna.'
NOMES = [('Caneca Rachada', 'The Cracked Mug'), ('Brasa do Brejo', 'The Bog Ember'), ('Última Estrela', 'The Last Star'), ('Presa e Escama', 'Tusk and Scale'),
         ('Beco dos Sem-Bandeira', 'Flagless Alley')]
TEXTOS = {
    'pt_br': {L + 'sub': 'Taverna de Mercenários', T + 'explica': 'Os de elite só lutam por Aliados do povo deles.', T + 'onde': 'Na taverna %s',
              T + 'longe': 'a %s blocos daqui, para %s', T + 'nenhuma': 'Nas tavernas de mercenários', T + 'nenhuma_perto': 'Nenhuma por perto. Explore terras novas.',
              T + 'so_la': 'Os de elite só se contratam nas tavernas.', T + 'ninguem': 'Não há ninguém desse povo aqui para contratar.'},
    'en_us': {L + 'sub': 'Mercenary Tavern', T + 'explica': 'The elite only fight for Allies of their people.', T + 'onde': 'At the tavern %s',
              T + 'longe': '%s blocks from here, to %s', T + 'nenhuma': 'At the mercenary taverns', T + 'nenhuma_perto': 'None nearby. Explore new lands.',
              T + 'so_la': 'The elite can only be hired at the taverns.', T + 'ninguem': 'Nobody of that people to hire here.'},
}
for _i, (_pt, _en) in enumerate(NOMES):
    TEXTOS['pt_br'][L + str(_i)], TEXTOS['en_us'][L + str(_i)] = _pt, _en


def gerar():
    out = []
    base = DATA if DATA.endswith('povosdomundo') else os.path.join(DATA, 'povosdomundo')
    for fn in TODAS:
        b = fn()
        conferir(b)
        b.write(os.path.join(base, f'structures/taverna/{b.name}.nbt'))
        ES.worldgen_race(base, 'taverna', [f'taverna/{b.name}'], ['minecraft:' + n for n in BIOMAS], 0, structure='taverna_' + b.name, pool='taverna/' + b.name,
                         adaptation='beard_box', altura=-1)
        os.remove(os.path.join(base, f'worldgen/structure_set/taverna_{b.name}.json'))       # as cinco dividem uma grade so
        os.remove(os.path.join(base, f'tags/worldgen/biome/has_structure/taverna_{b.name}.json'))
        p = os.path.join(base, f'worldgen/structure/taverna_{b.name}.json')
        d = json.load(open(p)); d['biomes'] = '#povosdomundo:has_structure/taverna'; json.dump(d, open(p, 'w'), indent=2)
        out.append(b)
    json.dump({'replace': False, 'values': ['minecraft:' + n for n in BIOMAS]}, open(os.path.join(base, 'tags/worldgen/biome/has_structure/taverna.json'), 'w'), indent=2)
    json.dump({'structures': [{'structure': 'povosdomundo:taverna_' + b.name, 'weight': 1} for b in out],
               'placement': {'type': 'minecraft:random_spread', 'spacing': 30, 'separation': 15, 'salt': 520417733}},
              open(os.path.join(base, 'worldgen/structure_set/tavernas.json'), 'w'), indent=2)
    for lang, t in TEXTOS.items():
        p = os.path.join(ASSETS, 'lang', lang + '.json')
        d = json.load(open(p, encoding='utf-8'))
        d.update(t)
        json.dump(d, open(p, 'w', encoding='utf-8'), ensure_ascii=False, indent=2)
    return out


if __name__ == '__main__':
    gerar()
