"""
Construcoes de todas as racas (blocos vanilla 1.20.1).

ELFOS (+4)   : santuario da lua, mercado, arquearia, salao do conselho
GOBLINS (7)  : cabana de lama, palafita tosca, torre de vigia, acampamento, tenda do xama, deposito de saque, toca
KOBOLDS (6)  : entrada de mina, casa da encosta, forja de cristal, deposito de minerio, torre-lanterna, poco da mina
LIZARDFOLK(6): palafita grande, cabana de junco, altar-totem, cais de pesca, defumadouro, ninhal
ANOES (7)    : casa de pedra, forja grande, salao do rei, torre de guarda, cervejaria, portao da montanha, oficina do pedreiro
"""
import math
import random

from estruturas import Build, chest_loot
from casas_elficas import (LEAF, stairs, slab, door, lantern, leaves, blob, ground, vines, gable_roof_x,
                           window_pane, shutters, flora as elf_flora)

M = 'povosdomundo:'
LOOT_VILA = 'minecraft:chests/village/village_weaponsmith'
LOOT_MINA = 'minecraft:chests/abandoned_mineshaft'
LOOT_SAQUE = 'minecraft:chests/pillager_outpost'
LOOT_TEMPLO = 'minecraft:chests/jungle_temple'
LOOT_FORJA = 'minecraft:chests/village/village_toolsmith'


# ================================================================== helpers
def wpick(rnd, opts):
    if isinstance(opts, str):
        return opts
    names, weights = zip(*opts)
    return rnd.choices(names, weights)[0]


def ground_mix(b, rnd, x0, z0, x1, z1, mats, y=0, round_r=None):
    cx, cz = (x0 + x1) / 2, (z0 + z1) / 2
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            if round_r and math.hypot(x - cx, z - cz) > round_r + rnd.uniform(-0.6, 0.6):
                continue
            if b.get(x, y, z) is None:
                name = wpick(rnd, mats)
                b.set(x, y, z, name, **({'snowy': 'false'} if name in ('grass_block', 'podzol') else {}))


GROUNDS = ('grass_block', 'podzol', 'coarse_dirt', 'mud', 'moss_block', 'dirt', 'sand', 'rooted_dirt')


def flora_mix(b, rnd, x0, z0, x1, z1, plants, density=0.25, y=0):
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            g = (b.get(x, y, z) or '').split(':')[-1]
            if g in GROUNDS and b.get(x, y + 1, z) is None and rnd.random() < density:
                name = wpick(rnd, plants)
                if name in ('brown_mushroom', 'red_mushroom') and g != 'podzol':
                    continue
                if name == 'dead_bush' and g not in ('coarse_dirt', 'podzol', 'dirt', 'sand'):
                    continue
                b.set(x, y + 1, z, name)


def walls(b, rnd, x0, x1, z0, z1, y0, y1, wall, post=None, gaps=0.0, gap_block=None):
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                edge = x in (x0, x1) or z in (z0, z1)
                corner = x in (x0, x1) and z in (z0, z1)
                if not edge:
                    if b.get(x, y, z) is None:
                        b.set(x, y, z, 'air')
                elif corner and post:
                    b.set(x, y, z, post, **({'axis': 'y'} if 'log' in post or 'bamboo_block' in post else {}))
                elif gaps and rnd.random() < gaps:
                    if gap_block:
                        b.set(x, y, z, gap_block)
                    else:
                        b.set(x, y, z, 'air')
                else:
                    name = wpick(rnd, wall)
                    b.set(x, y, z, name, **({'axis': 'y'} if 'log' in name or 'bamboo_block' in name else {}))


def floor(b, rnd, x0, x1, z0, z1, y, mat):
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            b.set(x, y, z, wpick(rnd, mat))


def hay_roof(b, x0, x1, z0, z1, y, mat='hay_block'):
    k = 0
    while x0 - 1 + k <= x1 + 1 - k and z0 - 1 + k <= z1 + 1 - k:
        for x in range(x0 - 1 + k, x1 + 2 - k):
            for z in range(z0 - 1 + k, z1 + 2 - k):
                edge = x in (x0 - 1 + k, x1 + 1 - k) or z in (z0 - 1 + k, z1 + 1 - k)
                if edge or k > 0:
                    b.set(x, y + k, z, mat, axis='y')
        k += 1
    return y + k


def cone_roof(b, rnd, cx, cz, r, y, mat, moss=0.1):
    rr = r
    while rr > 0.6:
        for x in range(int(cx - rr - 1), int(cx + rr + 2)):
            for z in range(int(cz - rr - 1), int(cz + rr + 2)):
                d = math.hypot(x - cx, z - cz)
                if d <= rr and b.get(x, y, z) in (None, 'minecraft:air'):
                    if d > rr - 1.0:
                        dx, dz = cx - x, cz - z
                        facing = ('east' if dx > 0 else 'west') if abs(dx) >= abs(dz) else ('south' if dz > 0 else 'north')
                        stairs(b, x, y, z, mat, facing)
                    else:
                        b.set(x, y, z, mat + '_planks' if mat in ('spruce', 'dark_oak', 'mangrove', 'oak') else mat + 's')
        rr -= 0.9
        y += 1
    return y


def crenels(b, x0, x1, z0, z1, y, wall='stone_brick_wall', block='stone_bricks'):
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            if x in (x0, x1) or z in (z0, z1):
                b.set(x, y, z, block)
                if (x + z) % 2 == 0:
                    b.set(x, y + 1, z, block)
            else:
                b.set(x, y, z, 'stone_brick_slab', type='bottom', waterlogged='false')


def tent(b, cx, z0, z1, y, half, wool):
    """Tenda em A: prisma triangular de la, aberta na frente (z0) e fechada no fundo (z1)."""
    for z in range(z0, z1 + 1):
        for dy in range(half + 1):
            w = half - dy
            b.set(cx - w, y + dy, z, wool)
            b.set(cx + w, y + dy, z, wool)
            for x in range(cx - w + 1, cx + w):
                if z == z1:
                    b.set(x, y + dy, z, wool)
                elif b.get(x, y + dy, z) is None:
                    b.set(x, y + dy, z, 'air')


def chest(b, x, y, z, loot, facing='north'):
    b.set(x, y, z, 'chest', nbt=chest_loot(loot), facing=facing, type='single', waterlogged='false')


def campfire(b, x, y, z, lit=True):
    b.set(x, y, z, 'campfire', lit='true' if lit else 'false', facing='north', signal_fire='false', waterlogged='false')


def barrel(b, x, y, z, facing='up'):
    b.set(x, y, z, 'barrel', facing=facing, open='false')


def bed(b, x, y, z, color='red', facing='south'):
    dx, dz = {'south': (0, 1), 'north': (0, -1), 'east': (1, 0), 'west': (-1, 0)}[facing]
    b.set(x, y, z, f'{color}_bed', part='foot', facing=facing, occupied='false')
    b.set(x + dx, y, z + dz, f'{color}_bed', part='head', facing=facing, occupied='false')


def candle(b, x, y, z, color='', n=3):
    b.set(x, y, z, (color + '_' if color else '') + 'candle', candles=str(n), lit='true', waterlogged='false')


def skull(b, x, y, z, rot=0):
    b.set(x, y, z, 'skeleton_skull', rotation=str(rot))


def pillar(b, x, y0, y1, z, mat):
    for y in range(y0, y1 + 1):
        b.set(x, y, z, mat, **({'axis': 'y'} if 'log' in mat or 'bamboo_block' in mat or 'bone_block' in mat or 'hay' in mat else {}))


# ================================================================== ELFOS (+4)
ELF_FLORA = [('allium', 2), ('azure_bluet', 3), ('oxeye_daisy', 2), ('lily_of_the_valley', 2), ('cornflower', 2),
             ('grass', 12), ('fern', 5)]


def elfo_santuario():
    rnd = random.Random(101)
    b = Build('santuario')
    C, R = 7, 6.2
    for x in range(0, 15):
        for z in range(0, 15):
            d = math.hypot(x - C, z - C)
            if d <= R:
                b.set(x, 0, z, 'calcite' if d > 2.2 else 'mossy_stone_bricks')
    for x in range(C - 2, C + 3):
        for z in range(C - 2, C + 3):
            d = math.hypot(x - C, z - C)
            if 1.5 < d <= 2.3:
                b.set(x, 1, z, 'mossy_stone_bricks')
            elif d <= 1.5:
                b.set(x, 1, z, 'water', level='0')
    pillar(b, C, 0, 2, C, 'mossy_stone_bricks')
    b.set(C, 3, C, 'sea_lantern'); b.set(C, 4, C, 'amethyst_cluster', facing='up', waterlogged='false')
    for i in range(8):
        a = i * math.pi / 4
        x, z = round(C + 5 * math.cos(a)), round(C + 5 * math.sin(a))
        pillar(b, x, 1, 5, z, 'birch_log')
        lantern(b, x, 6, z, hanging=False)
    for x in range(C - 7, C + 8):
        for y in range(6, 11):
            for z in range(C - 7, C + 8):
                d = math.sqrt((x - C) ** 2 + ((y - 5) * 1.4) ** 2 + (z - C) ** 2)
                if 5.0 <= d <= 6.3 and b.get(x, y, z) is None and rnd.random() < 0.92:
                    leaves(b, x, y, z, rnd, 0.35)
    for x in range(C - 4, C + 5):
        for z in range(C - 4, C + 5):
            if 3.2 < math.hypot(x - C, z - C) < 4.0 and b.get(x, 1, z) is None:
                b.set(x, 1, z, rnd.choice(['lily_of_the_valley', 'azure_bluet', 'allium', 'oxeye_daisy']))
    ground_mix(b, rnd, -3, -3, 17, 17, [('grass_block', 1)], round_r=10)
    elf_flora(b, rnd, -3, -3, 17, 17)
    b.entity(C + 3, 1, C, M + 'elfo_mago')
    return b


def elfo_mercado():
    rnd = random.Random(102)
    b = Build('mercado')
    floor(b, rnd, 0, 18, 0, 14, 0, [('dirt_path', 3), ('mossy_stone_bricks', 1), ('stone_bricks', 1)])
    stalls = [(1, 1, 'green_wool', 'white_wool'), (7, 1, 'white_wool', 'lime_wool'), (13, 1, 'lime_wool', 'green_wool'),
              (1, 9, 'white_wool', 'green_wool'), (13, 9, 'green_wool', 'white_wool')]
    for (sx, sz, c1, c2) in stalls:
        for (px, pz) in ((sx, sz), (sx + 4, sz), (sx, sz + 3), (sx + 4, sz + 3)):
            pillar(b, px, 1, 3, pz, 'birch_fence')
        for x in range(sx - 1, sx + 6):
            for z in range(sz - 1, sz + 5):
                b.set(x, 4, z, c1 if (x - sx) % 2 == 0 else c2)
        for x in range(sx + 1, sx + 4):
            slab(b, x, 1, sz + 3, 'birch', 'top')
        barrel(b, sx + 1, 1, sz + 1); chest(b, sx + 3, 1, sz + 1, 'minecraft:chests/village/village_fletcher', 'south')
        b.set(sx + 2, 2, sz + 3, rnd.choice(['potted_azure_bluet', 'potted_allium', 'potted_fern']))
        lantern(b, sx + 2, 3, sz + 1)
    for x in (9,):
        pillar(b, x, 1, 1, 7, 'mossy_stone_bricks'); b.set(x, 2, 7, 'birch_fence'); lantern(b, x, 3, 7, hanging=False)
    ground_mix(b, rnd, -2, -2, 20, 16, [('grass_block', 1)])
    elf_flora(b, rnd, -2, -2, 20, 16, density=0.15)
    b.entity(3, 1, 6, M + 'elfo'); b.entity(15, 1, 6, M + 'elfo'); b.entity(9, 1, 3, M + 'elfo')
    return b


def elfo_arquearia():
    rnd = random.Random(103)
    b = Build('arquearia')
    ground_mix(b, rnd, 0, 0, 22, 14, [('grass_block', 1)])
    for x in range(0, 23):
        b.set(x, 1, 0, 'birch_fence'); b.set(x, 1, 14, 'birch_fence')
    for z in range(0, 15):
        b.set(22, 1, z, 'birch_fence')
    for z in (3, 7, 11):
        b.set(20, 1, z, 'hay_block', axis='y'); b.set(20, 2, z, 'target', power='0')
        b.set(19, 1, z, 'hay_block', axis='x')
    for z in range(2, 13):
        b.set(6, 0, z, 'dirt_path')
    # abrigo
    floor(b, rnd, 0, 4, 3, 11, 0, 'birch_planks')
    for (x, z) in ((0, 3), (0, 11), (4, 3), (4, 11)):
        pillar(b, x, 1, 3, z, 'stripped_birch_log')
    walls(b, rnd, 0, 0, 3, 11, 1, 3, [('birch_planks', 3), ('calcite', 1)])
    gable_x = None
    for z in range(2, 13):
        for k, x in enumerate(range(-1, 6)):
            pass
    for z in range(2, 13):
        stairs(b, -1, 4, z, 'dark_oak', 'east'); stairs(b, 0, 4, z, 'dark_oak', 'east')
        stairs(b, 1, 5, z, 'dark_oak', 'east'); stairs(b, 2, 5, z, 'dark_oak', 'west')
        stairs(b, 3, 4, z, 'dark_oak', 'west'); stairs(b, 4, 4, z, 'dark_oak', 'west'); stairs(b, 5, 4, z, 'dark_oak', 'west')
    b.set(1, 1, 5, 'fletching_table'); barrel(b, 1, 1, 6); chest(b, 1, 1, 8, 'minecraft:chests/village/village_fletcher', 'east')
    b.set(1, 1, 9, 'hay_block', axis='y'); lantern(b, 2, 3, 7)
    for (x, z) in ((10, 2), (14, 12), (16, 2)):
        for y in range(1, 5):
            b.set(x, y, z, 'birch_log', axis='y')
        blob(b, x, 5, z, 2.0, rnd, flower=0.15)
    elf_flora(b, rnd, 0, 0, 22, 14, density=0.2)
    b.entity(7, 1, 7, M + 'elfo_arqueiro'); b.entity(8, 1, 4, M + 'elfo_arqueiro')
    return b


def elfo_conselho():
    rnd = random.Random(104)
    b = Build('salao_conselho')
    X0, X1, Z0, Z1 = 0, 14, 0, 9
    floor(b, rnd, X0, X1, Z0, Z1, 0, [('mossy_stone_bricks', 1), ('stone_bricks', 2)])
    floor(b, rnd, X0 + 1, X1 - 1, Z0 + 1, Z1 - 1, 1, 'birch_planks')
    for x in range(X0, X1 + 1):
        for z in (Z0, Z1):
            b.set(x, 1, z, 'stone_bricks')
    for z in range(Z0, Z1 + 1):
        for x in (X0, X1):
            b.set(x, 1, z, 'stone_bricks')
    walls(b, rnd, X0, X1, Z0, Z1, 2, 7, [('calcite', 4)], post='stripped_birch_log')
    for x in (4, 7, 10):
        for z in (Z0, Z1):
            pillar(b, x, 2, 7, z, 'stripped_birch_log')
    for x in range(X0, X1 + 1):
        for z in (Z0, Z1):
            b.set(x, 5, z, 'stripped_birch_log', axis='x')
    for (x, z, out) in ((2, Z0, 'north'), (12, Z0, 'north'), (2, Z1, 'south'), (6, Z1, 'south'), (8, Z1, 'south'), (12, Z1, 'south')):
        window_pane(b, x, 3, z); window_pane(b, x, 6, z)
    for z in (3, 6):
        window_pane(b, X0, 3, z); window_pane(b, X1, 3, z)
    door(b, 7, 2, Z0, 'north'); b.set(6, 2, Z0, 'calcite'); b.set(8, 2, Z0, 'calcite')
    stairs(b, 7, 1, Z0 - 1, 'birch', 'south')
    gable_roof_x(b, X0, X1, Z0, Z1, 8, rnd, moss=0.2)
    # mesa do conselho
    for x in range(4, 11):
        slab(b, x, 2, 4, 'birch', 'top'); slab(b, x, 2, 5, 'birch', 'top')
    for x in range(4, 11, 2):
        stairs(b, x, 2, 3, 'birch', 'south'); stairs(b, x, 2, 6, 'birch', 'north')
    candle(b, 5, 3, 4, 'purple'); candle(b, 9, 3, 5, 'purple'); b.set(7, 3, 4, 'potted_azure_bluet')
    b.set(7, 2, Z1 - 1, 'lectern', facing='north', has_book='false', powered='false')
    for x in (1, 2, 12, 13):
        for y in (2, 3, 4):
            b.set(x, y, Z1 - 1, 'bookshelf')
    b.fill(2, 2, 2, 12, 2, 2, 'green_carpet')
    for x in (4, 10):
        lantern(b, x, 9, 4); lantern(b, x, 9, 5)
    ground_mix(b, rnd, -3, -4, 17, 13, [('grass_block', 1)])
    elf_flora(b, rnd, -3, -4, 17, 13, density=0.25)
    vines(b, rnd, [(x, y, -1, 'south') for x in (1, 3, 5, 9, 11, 13) for y in (3, 4, 5)], 0.35)
    b.entity(7, 2, 7, M + 'elfo_mago'); b.entity(5, 2, 2, M + 'elfo'); b.entity(9, 2, 2, M + 'elfo_guardiao')
    return b


ELFOS_NOVAS = [elfo_santuario, elfo_mercado, elfo_arquearia, elfo_conselho]


# ================================================================== GOBLINS
G_GROUND = [('coarse_dirt', 3), ('podzol', 3), ('grass_block', 2), ('dirt', 1)]
G_FLORA = [('fern', 5), ('grass', 6), ('dead_bush', 2), ('brown_mushroom', 2), ('red_mushroom', 1)]
G_WALL = [('mud_bricks', 4), ('packed_mud', 3), ('coarse_dirt', 1), ('cobblestone', 1)]
G_WOOD = [('spruce_planks', 4), ('dark_oak_planks', 2), ('oak_planks', 1)]


def goblin_base(name, seed, size=(-4, -4, 16, 16)):
    rnd = random.Random(seed)
    b = Build(name)
    x0, z0, x1, z1 = size
    return b, rnd, (x0, z0, x1, z1)


def finish_goblin(b, rnd, area, density=0.3):
    ground_mix(b, rnd, *area, G_GROUND)
    flora_mix(b, rnd, *area, G_FLORA, density)


def goblin_cabana():
    b, rnd, area = goblin_base('cabana_lama', 201)
    floor(b, rnd, 0, 8, 0, 7, 0, [('cobblestone', 2), ('mossy_cobblestone', 1)])
    floor(b, rnd, 1, 7, 1, 6, 0, [('coarse_dirt', 2), ('packed_mud', 1)])
    walls(b, rnd, 0, 8, 0, 7, 1, 3, G_WALL, post='spruce_log')
    b.set(4, 1, 0, 'air'); b.set(4, 2, 0, 'air')
    b.set(4, 1, 0, 'spruce_door', half='lower', facing='north', hinge='left', open='true', powered='false')
    b.set(4, 2, 0, 'spruce_door', half='upper', facing='north', hinge='left', open='true', powered='false')
    for (x, z) in ((2, 0), (6, 0), (0, 3), (8, 4), (2, 7)):
        b.set(x, 2, z, 'iron_bars' if rnd.random() < 0.5 else 'air')
    for z in range(-1, 9):
        for k, x in enumerate((-1, 0, 1, 2, 3)):
            stairs(b, x, 4 + k, z, wpick(rnd, [('dark_oak', 3), ('spruce', 2)]), 'east')
        for k, x in enumerate((9, 8, 7, 6, 5)):
            stairs(b, x, 4 + k, z, wpick(rnd, [('dark_oak', 3), ('spruce', 2)]), 'west')
        b.set(4, 8, z, 'spruce_slab', type='bottom', waterlogged='false')
        if rnd.random() < 0.15:
            b.set(rnd.choice([1, 7]), 6, z, 'moss_carpet')
    for x in range(0, 9):
        for y in range(4, 8):
            for z in (0, 7):
                if b.get(x, y, z) is None and abs(x - 4) < 8 - y:
                    b.set(x, y, z, wpick(rnd, G_WOOD))
    b.set(1, 1, 5, 'hay_block', axis='y'); b.set(1, 1, 6, 'hay_block', axis='y')
    b.set(7, 1, 6, 'crafting_table'); barrel(b, 7, 1, 1); chest(b, 1, 1, 1, LOOT_SAQUE, 'east')
    lantern(b, 4, 3, 4)
    campfire(b, 4, 1, -3); b.set(2, 1, -3, 'spruce_log', axis='z'); b.set(6, 1, -3, 'spruce_log', axis='z')
    skull(b, 0, 4, -1, 8)
    finish_goblin(b, rnd, area)
    b.entity(3, 1, 3, M + 'goblin'); b.entity(4, 1, -2, M + 'goblin_saqueador')
    return b


def goblin_palafita():
    b, rnd, area = goblin_base('palafita_tosca', 202)
    for (x, z) in ((0, 0), (7, 0), (0, 6), (7, 6), (3, 0), (3, 6)):
        pillar(b, x, 0, 4, z, 'spruce_log')
    floor(b, rnd, 0, 7, 0, 6, 4, G_WOOD)
    walls(b, rnd, 0, 7, 0, 6, 5, 7, G_WOOD, post='spruce_log', gaps=0.12)
    b.set(3, 5, 0, 'air'); b.set(3, 6, 0, 'air')
    for y in range(1, 5):
        b.set(3, y, -1, 'ladder', facing='north', waterlogged='false')
    b.set(3, 0, -1, 'spruce_log', axis='y')
    for x in range(-1, 9):
        for z in range(-1, 8):
            b.set(x, 8, z, wpick(rnd, [('spruce_slab', 3), ('dark_oak_slab', 2)]), type='bottom', waterlogged='false')
            if rnd.random() < 0.1:
                b.set(x, 9, z, 'moss_carpet')
    for x in range(-1, 9):
        b.set(x, 5, -2, 'spruce_fence') if x not in (3,) else None
    b.set(1, 5, 5, 'hay_block', axis='y'); chest(b, 6, 5, 5, LOOT_SAQUE, 'west'); lantern(b, 3, 7, 3)
    skull(b, 7, 9, 0, 6)
    finish_goblin(b, rnd, area)
    b.entity(4, 5, 3, M + 'goblin'); b.entity(2, 1, -3, M + 'goblin_arqueiro')
    return b


def goblin_torre():
    b, rnd, area = goblin_base('torre_vigia', 203, (-5, -5, 9, 9))
    for x in (1, 3):
        for z in (1, 3):
            pillar(b, x, 0, 11, z, 'spruce_log')
    for y in (4, 8):
        for x in range(1, 4):
            for z in range(1, 4):
                if b.get(x, y, z) is None:
                    b.set(x, y, z, 'spruce_planks')
    for y in range(1, 12):
        b.set(2, y, 0, 'ladder', facing='north', waterlogged='false')
    floor(b, rnd, -1, 5, -1, 5, 12, G_WOOD)
    b.set(2, 12, 0, 'spruce_trapdoor', facing='north', half='bottom', open='false', powered='false', waterlogged='false')
    for x in range(-1, 6):
        for z in range(-1, 6):
            if x in (-1, 5) or z in (-1, 5):
                b.set(x, 13, z, 'spruce_fence')
    for (x, z) in ((-1, -1), (5, 5)):
        pillar(b, x, 13, 15, z, 'spruce_fence'); skull(b, x, 16, z, 8)
    lantern(b, -1, 14, 5, hanging=False); lantern(b, 5, 14, -1, hanging=False)
    barrel(b, 4, 13, 4); b.set(0, 13, 4, 'hay_block', axis='y')
    for (x, z) in ((0, 0), (4, 4), (0, 4), (4, 0)):
        b.set(x, 4, z, 'spruce_fence'); b.set(x, 3, z, 'spruce_fence')
    finish_goblin(b, rnd, area)
    b.entity(2, 13, 2, M + 'goblin_arqueiro'); b.entity(1, 1, -2, M + 'goblin_saqueador')
    return b


def goblin_acampamento():
    b, rnd, area = goblin_base('acampamento', 204, (-3, -3, 19, 17))
    tent(b, 3, 0, 4, 1, 3, 'brown_wool')
    tent(b, 13, 0, 4, 1, 3, 'green_wool')
    tent(b, 8, 10, 14, 1, 3, 'brown_wool')
    campfire(b, 8, 1, 6)
    for (x, z, ax) in ((6, 6, 'z'), (10, 6, 'z'), (8, 4, 'x'), (8, 8, 'x')):
        b.set(x, 1, z, 'spruce_log', axis=ax)
    barrel(b, 1, 1, 7); barrel(b, 1, 1, 8); barrel(b, 2, 1, 8, 'north')
    chest(b, 15, 1, 8, LOOT_SAQUE, 'west'); b.set(15, 1, 9, 'hay_block', axis='y'); b.set(14, 1, 9, 'hay_block', axis='x')
    for (x, z) in ((0, 12), (16, 12)):
        pillar(b, x, 1, 3, z, 'spruce_fence'); skull(b, x, 4, z, 4)
    for t in (3, 13):
        b.set(t, 1, 3, 'hay_block', axis='y')
    finish_goblin(b, rnd, area, density=0.25)
    b.entity(8, 1, 4, M + 'goblin'); b.entity(5, 1, 8, M + 'goblin_saqueador'); b.entity(11, 1, 8, M + 'goblin_bruto')
    return b


def goblin_xama():
    b, rnd, area = goblin_base('tenda_xama', 205, (-4, -4, 16, 18))
    tent(b, 6, 2, 10, 1, 5, 'purple_wool')
    for (x, z) in ((1, 1), (11, 1)):
        pillar(b, x, 1, 4, z, 'bone_block'); skull(b, x, 5, z, 8)
    b.set(6, 1, 8, 'cauldron'); b.set(5, 1, 9, 'brewing_stand', has_bottle_0='false', has_bottle_1='false', has_bottle_2='false')
    candle(b, 4, 1, 7, 'purple'); candle(b, 8, 1, 7, 'purple'); candle(b, 6, 1, 6, 'red', 2)
    chest(b, 8, 1, 9, LOOT_TEMPLO, 'west'); b.set(4, 1, 9, 'bone_block', axis='y'); skull(b, 4, 2, 9, 8)
    lantern(b, 6, 4, 6)
    for (x, z) in ((3, 13), (9, 13), (6, 15)):
        b.set(x, 1, z, 'bone_block', axis='y')
    campfire(b, 6, 1, 0)
    finish_goblin(b, rnd, area)
    b.entity(6, 1, 5, M + 'goblin_xama')
    return b


def goblin_deposito():
    b, rnd, area = goblin_base('deposito_saque', 206, (-3, -3, 17, 15))
    for x in range(0, 15):
        for z in (0, 12):
            if not (z == 0 and x == 7):
                b.set(x, 1, z, 'spruce_fence')
    for z in range(0, 13):
        b.set(0, 1, z, 'spruce_fence'); b.set(14, 1, z, 'spruce_fence')
    b.set(7, 1, 0, 'spruce_fence_gate', facing='north', open='false', in_wall='false', powered='false')
    floor(b, rnd, 1, 13, 1, 11, 0, [('coarse_dirt', 2), ('gravel', 1), ('packed_mud', 1)])
    for (x, z) in ((2, 2), (3, 2), (2, 3), (12, 10), (11, 10)):
        chest(b, x, 1, z, LOOT_SAQUE, 'south')
    for (x, z, h) in ((12, 2, 2), (11, 2, 1), (12, 3, 1), (2, 10, 2), (3, 10, 1)):
        for y in range(1, h + 1):
            barrel(b, x, y, z)
    for (x, z) in ((6, 6), (7, 6), (6, 7), (8, 7), (7, 7)):
        b.set(x, 1, z, 'hay_block', axis='y')
    b.set(7, 2, 7, 'hay_block', axis='x')
    for (x, z) in ((4, 8), (9, 4)):
        b.set(x, 1, z, 'cobblestone'); b.set(x, 2, z, 'iron_bars')
    for (x, z) in ((0, 0), (14, 0), (0, 12), (14, 12)):
        pillar(b, x, 1, 3, z, 'spruce_fence'); lantern(b, x, 4, z, hanging=False)
    finish_goblin(b, rnd, area)
    b.entity(7, 1, 3, M + 'goblin_bruto'); b.entity(10, 1, 6, M + 'goblin')
    return b


def goblin_toca():
    b, rnd, area = goblin_base('toca', 207, (-5, -5, 17, 17))
    C = 6
    for x in range(-2, 15):
        for z in range(-2, 15):
            for y in range(1, 8):
                d = math.sqrt((x - C) ** 2 + ((y) * 1.05) ** 2 + (z - C) ** 2)
                if d <= 7.0 + rnd.uniform(-0.4, 0.4):
                    b.set(x, y, z, wpick(rnd, [('coarse_dirt', 3), ('podzol', 2), ('dirt', 2), ('mossy_cobblestone', 1)]))
    for x in range(C - 3, C + 4):
        for z in range(C - 3, C + 4):
            for y in range(1, 4):
                if math.hypot(x - C, z - C) <= 3.2:
                    b.set(x, y, z, 'air')
    for z in range(-2, C - 2):
        for y in (1, 2):
            b.set(C, y, z, 'air'); b.set(C + 1, y, z, 'air')
    for (x, z) in ((C - 1, -2), (C + 2, -2)):
        pillar(b, x, 1, 3, z, 'spruce_log')
    for x in range(C - 1, C + 3):
        b.set(x, 3, -2, 'spruce_log', axis='x')
    b.set(C - 2, 1, C + 1, 'hay_block', axis='y'); b.set(C - 2, 1, C + 2, 'hay_block', axis='y')
    chest(b, C + 2, 1, C + 2, LOOT_SAQUE, 'west'); barrel(b, C + 2, 1, C - 2)
    lantern(b, C, 3, C); lantern(b, C - 1, 3, -2, hanging=False)
    for y in range(4, 9):
        b.set(C + 2, y, C + 1, 'cobblestone')
    campfire(b, C + 2, 8, C + 1)
    finish_goblin(b, rnd, area)
    b.entity(C, 1, C, M + 'goblin'); b.entity(C - 1, 1, C + 1, M + 'goblin_xama')
    return b


GOBLINS = [goblin_cabana, goblin_palafita, goblin_torre, goblin_acampamento, goblin_xama, goblin_deposito, goblin_toca]


# ================================================================== KOBOLDS
K_GROUND = [('stone', 3), ('andesite', 2), ('gravel', 2), ('cobblestone', 1), ('coarse_dirt', 1)]
K_STONE = [('stone_bricks', 3), ('cobblestone', 2), ('polished_andesite', 1), ('andesite', 1)]


def finish_kobold(b, rnd, area):
    ground_mix(b, rnd, *area, K_GROUND)
    for x in range(area[0], area[2] + 1):
        for z in range(area[1], area[3] + 1):
            g = (b.get(x, 0, z) or '').split(':')[-1]
            if g in ('stone', 'andesite') and b.get(x, 1, z) is None:
                r = rnd.random()
                if r < 0.03:
                    b.set(x, 1, z, 'amethyst_cluster', facing='up', waterlogged='false')
                elif r < 0.08:
                    b.set(x, 1, z, 'grass') if False else None


def mound(b, rnd, cx, cz, r, h, mats):
    for x in range(int(cx - r - 1), int(cx + r + 2)):
        for z in range(int(cz - r - 1), int(cz + r + 2)):
            for y in range(1, h + 1):
                d = math.sqrt((x - cx) ** 2 + ((y) * r / h) ** 2 + (z - cz) ** 2)
                if d <= r + rnd.uniform(-0.5, 0.3):
                    b.set(x, y, z, wpick(rnd, mats))


def kobold_mina():
    rnd = random.Random(301)
    b = Build('entrada_mina')
    mound(b, rnd, 8, 10, 8, 7, [('stone', 5), ('andesite', 2), ('cobblestone', 2), ('iron_ore', 1), ('copper_ore', 1), ('coal_ore', 1)])
    for z in range(0, 14):
        for x in (7, 8, 9):
            for y in (1, 2, 3):
                b.set(x, y, z, 'air')
        if z % 4 == 0:
            for y in (1, 2, 3):
                b.set(6, y, z, 'spruce_log', axis='y'); b.set(10, y, z, 'spruce_log', axis='y')
            for x in range(6, 11):
                b.set(x, 4, z, 'spruce_log', axis='x')
            lantern(b, 8, 3, z)
        b.set(8, 1, z, 'rail', shape='north_south', waterlogged='false')
    for x in range(5, 12):
        b.set(x, 0, -1, 'gravel')
    barrel(b, 5, 1, -1); barrel(b, 11, 1, -1); b.set(11, 2, -1, 'raw_iron_block'); chest(b, 5, 2, -1, LOOT_MINA, 'south')
    finish_kobold(b, rnd, (-2, -4, 18, 20))
    b.entity(8, 1, 2, M + 'kobold'); b.entity(9, 1, -2, M + 'kobold_lanceiro')
    return b


def kobold_casa():
    rnd = random.Random(302)
    b = Build('casa_encosta')
    floor(b, rnd, 0, 8, 0, 7, 0, K_STONE)
    floor(b, rnd, 1, 7, 1, 6, 1, 'spruce_planks')
    walls(b, rnd, 0, 8, 0, 7, 1, 4, K_STONE, post='spruce_log')
    for (x, z) in ((2, 0), (6, 0), (0, 3), (8, 3), (4, 7)):
        b.set(x, 3, z, 'glass_pane')
    door(b, 4, 2, 0, 'north', mat='spruce'); stairs(b, 4, 1, -1, 'cobblestone', 'south')
    for z in range(-1, 9):
        for k, x in enumerate((-1, 0, 1, 2, 3)):
            stairs(b, x, 5 + k, z, 'weathered_cut_copper', 'east')
        for k, x in enumerate((9, 8, 7, 6, 5)):
            stairs(b, x, 5 + k, z, 'weathered_cut_copper', 'west')
        b.set(4, 9, z, 'weathered_cut_copper')
    for x in range(0, 9):
        for y in range(5, 9):
            for z in (0, 7):
                if b.get(x, y, z) is None and abs(x - 4) < 9 - y:
                    b.set(x, y, z, 'cut_copper')
    for y in range(5, 11):
        b.set(7, y, 5, 'cobblestone')
    campfire(b, 7, 11, 5)
    b.set(1, 2, 6, 'furnace', facing='east', lit='false'); b.set(7, 2, 6, 'crafting_table')
    bed(b, 1, 2, 3, 'orange', 'south'); chest(b, 7, 2, 1, LOOT_MINA, 'west'); lantern(b, 4, 4, 4)
    mound(b, rnd, 4, 12, 7, 6, [('stone', 3), ('andesite', 2), ('gravel', 1)])
    finish_kobold(b, rnd, (-3, -4, 12, 18))
    b.entity(4, 2, 3, M + 'kobold')
    return b


def kobold_forja():
    rnd = random.Random(303)
    b = Build('forja_cristal')
    floor(b, rnd, 0, 10, 0, 8, 0, [('polished_andesite', 2), ('stone_bricks', 2), ('cobbled_deepslate', 1)])
    for (x, z) in ((0, 0), (10, 0), (0, 8), (10, 8), (5, 0), (5, 8)):
        pillar(b, x, 1, 4, z, 'stone_bricks')
    for x in range(-1, 12):
        for z in range(-1, 10):
            b.set(x, 5, z, 'weathered_cut_copper_slab' if False else 'stone_brick_slab', type='bottom', waterlogged='false')
    for x in (2, 3, 4):
        b.set(x, 1, 7, 'blast_furnace', facing='north', lit='true')
    b.set(6, 1, 7, 'furnace', facing='north', lit='true'); b.set(8, 1, 7, 'lava_cauldron')
    b.set(7, 1, 3, 'anvil', facing='east'); b.set(3, 1, 3, 'smithing_table')
    for (x, z) in ((9, 2), (1, 5)):
        b.set(x, 1, z, 'amethyst_block'); b.set(x, 2, z, 'amethyst_cluster', facing='up', waterlogged='false')
    for y in range(1, 9):
        b.set(5, y, 9, 'cobblestone')
    campfire(b, 5, 9, 9)
    lantern(b, 3, 4, 4); lantern(b, 7, 4, 4)
    chest(b, 9, 1, 6, LOOT_FORJA, 'west')
    finish_kobold(b, rnd, (-3, -3, 13, 12))
    b.entity(5, 1, 4, M + 'kobold_xama'); b.entity(7, 1, 2, M + 'kobold')
    return b


def kobold_deposito():
    rnd = random.Random(304)
    b = Build('deposito_minerio')
    floor(b, rnd, 0, 9, 0, 6, 0, K_STONE)
    walls(b, rnd, 0, 9, 0, 6, 1, 3, [('spruce_planks', 3), ('stripped_spruce_log', 1)], post='spruce_log')
    for x in (3, 4, 5, 6):
        b.set(x, 1, 0, 'air'); b.set(x, 2, 0, 'air')
    for x in range(-1, 11):
        for z in range(-1, 8):
            b.set(x, 4, z, 'spruce_slab', type='bottom', waterlogged='false')
    for (x, z, blk) in ((1, 5, 'raw_iron_block'), (2, 5, 'raw_copper_block'), (3, 5, 'coal_block'), (8, 5, 'raw_iron_block'),
                        (8, 4, 'coal_block'), (1, 4, 'raw_copper_block')):
        b.set(x, 1, z, blk)
    for (x, z) in ((7, 5), (6, 5), (8, 3)):
        barrel(b, x, 1, z); barrel(b, x, 2, z)
    chest(b, 1, 1, 1, LOOT_MINA, 'east'); chest(b, 8, 1, 1, LOOT_MINA, 'west')
    for z in range(-4, 1):
        b.set(4, 0, z, 'gravel'); b.set(4, 1, z, 'rail', shape='north_south', waterlogged='false')
    lantern(b, 4, 3, 3)
    finish_kobold(b, rnd, (-3, -5, 12, 9))
    b.entity(4, 1, 3, M + 'kobold'); b.entity(6, 1, -2, M + 'kobold_batedor')
    return b


def kobold_torre():
    rnd = random.Random(305)
    b = Build('torre_lanterna')
    C, R = 4, 3.3
    for y in range(0, 14):
        for x in range(0, 9):
            for z in range(0, 9):
                d = math.hypot(x - C, z - C)
                if d <= R:
                    if y in (0, 7):
                        b.set(x, y, z, 'polished_andesite')
                    elif d > R - 1.0:
                        b.set(x, y, z, wpick(rnd, [('polished_andesite', 3), ('stone_bricks', 2), ('andesite', 1)]))
                    else:
                        b.set(x, y, z, 'air')
    for (x, y, z) in ((C, 3, C - 3), (C + 3, 9, C), (C - 3, 9, C), (C, 9, C + 3), (C, 12, C - 3)):
        b.set(x, y, z, 'glass_pane')
    door(b, C, 1, C - 3, 'north', mat='spruce')
    for y in range(1, 14):
        b.set(C + 1, y, C + 1, 'ladder', facing='west', waterlogged='false')
    b.set(C + 2, 1, C + 1, 'polished_andesite')
    for x in range(0, 9):
        for z in range(0, 9):
            d = math.hypot(x - C, z - C)
            if d <= 4.3:
                b.set(x, 14, z, 'cut_copper')
            if 3.5 < d <= 4.3:
                b.set(x, 15, z, 'iron_bars')
    b.set(C + 1, 14, C + 1, 'spruce_trapdoor', facing='west', half='bottom', open='true', powered='false', waterlogged='false')
    for (x, z) in ((C - 3, C - 3), (C + 3, C + 3), (C - 3, C + 3), (C + 3, C - 3)):
        lantern(b, x, 15, z, hanging=False)
    for y in range(15, 18):
        b.set(C, y, C, 'chain', axis='y', waterlogged='false')
    lantern(b, C, 18, C, hanging=False); b.set(C, 19, C, 'copper_block')
    for y in (4, 10):
        lantern(b, C - 1, y, C - 1)
    chest(b, C - 2, 1, C + 1, LOOT_MINA, 'east'); bed(b, C - 2, 8, C, 'orange', 'south')
    finish_kobold(b, rnd, (-4, -4, 12, 12))
    b.entity(C, 15, C - 2, M + 'kobold_batedor'); b.entity(C - 1, 1, C, M + 'kobold')
    return b


def kobold_poco():
    rnd = random.Random(306)
    b = Build('poco_mina')
    for x in range(0, 7):
        for z in range(0, 7):
            b.set(x, 0, z, wpick(rnd, K_STONE))
    for x in range(2, 5):
        for z in range(2, 5):
            for y in range(-1, 1):
                b.set(x, y, z, 'air')
    for y in range(-1, 1):
        for x in range(1, 6):
            for z in range(1, 6):
                if (x in (1, 5) or z in (1, 5)) and b.get(x, y, z) is None:
                    b.set(x, y, z, wpick(rnd, [('stone', 3), ('cobblestone', 2), ('iron_ore', 1)]))
        b.set(3, y, 4, 'ladder', facing='north', waterlogged='false')
    for (x, z) in ((1, 1), (5, 1), (1, 5), (5, 5)):
        pillar(b, x, 1, 4, z, 'spruce_log')
    for x in range(1, 6):
        b.set(x, 5, 1, 'spruce_log', axis='x'); b.set(x, 5, 5, 'spruce_log', axis='x')
    for z in range(2, 5):
        b.set(3, 5, z, 'spruce_log', axis='z')
    for y in range(1, 5):
        b.set(3, y, 3, 'chain', axis='y', waterlogged='false')
    lantern(b, 3, 0, 3, hanging=True)
    for x in range(1, 6):
        b.set(x, 1, 1, 'spruce_fence') if x != 3 else None
        b.set(x, 1, 5, 'spruce_fence')
    barrel(b, 6, 1, 3); chest(b, 0, 1, 3, LOOT_MINA, 'east')
    b.set(3, -1, 3, 'raw_iron_block')
    finish_kobold(b, rnd, (-4, -4, 10, 10))
    b.entity(6, 1, 1, M + 'kobold_sapador')
    return b


KOBOLDS = [kobold_mina, kobold_casa, kobold_forja, kobold_deposito, kobold_torre, kobold_poco]


# ================================================================== LIZARDFOLK
L_GROUND = [('mud', 3), ('grass_block', 3), ('moss_block', 1), ('coarse_dirt', 1)]
L_FLORA = [('grass', 8), ('fern', 4), ('blue_orchid', 3)]


def pool(b, rnd, x0, z0, x1, z1, y=0, lily=0.1):
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            b.set(x, y, z, 'water', level='0')
            b.set(x, y - 1, z, 'mud')
            if rnd.random() < lily and b.get(x, y + 1, z) is None:
                b.set(x, y + 1, z, 'lily_pad')


def finish_lizard(b, rnd, area, density=0.3):
    ground_mix(b, rnd, *area, L_GROUND)
    for x in range(area[0], area[2] + 1):
        for z in range(area[1], area[3] + 1):
            if (b.get(x, 0, z) or '').endswith(('grass_block', 'mud')) and b.get(x, 1, z) is None:
                near = any((b.get(x + dx, 0, z + dz) or '').endswith('water') for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)))
                if near and rnd.random() < 0.35:
                    for y in range(1, rnd.randint(2, 4)):
                        b.set(x, y, z, 'sugar_cane', age='0')
    flora_mix(b, rnd, *area, L_FLORA, density)


def lizard_palafita():
    rnd = random.Random(401)
    b = Build('palafita_grande')
    pool(b, rnd, -2, -2, 12, 12)
    for (x, z) in ((0, 0), (10, 0), (0, 10), (10, 10), (5, 0), (5, 10), (0, 5), (10, 5)):
        for y in range(0, 4):
            b.set(x, y, z, 'mangrove_roots', waterlogged='false')
    floor(b, rnd, 0, 10, 0, 10, 4, [('mangrove_planks', 4), ('bamboo_mosaic', 1)])
    walls(b, rnd, 2, 8, 2, 8, 5, 7, [('bamboo_block', 3), ('mangrove_planks', 1)], post='mangrove_log')
    for (x, z) in ((5, 2),):
        b.set(x, 5, z, 'mangrove_door', half='lower', facing='north', hinge='left', open='false', powered='false')
        b.set(x, 6, z, 'mangrove_door', half='upper', facing='north', hinge='left', open='false', powered='false')
    for (x, z) in ((2, 5), (8, 5), (5, 8)):
        b.set(x, 6, z, 'air')
    for x in range(0, 11):
        for z in range(0, 11):
            if x in (0, 10) or z in (0, 10):
                b.set(x, 5, z, 'mangrove_fence') if not (z == 0 and x == 5) else None
    hay_roof(b, 2, 8, 2, 8, 8)
    for y in range(0, 5):
        b.set(5, y, -1, 'ladder', facing='north', waterlogged='false')
    b.set(3, 5, 7, 'hay_block', axis='y'); barrel(b, 7, 5, 7); chest(b, 7, 5, 3, LOOT_TEMPLO, 'west'); lantern(b, 5, 7, 5)
    for (x, z) in ((0, 0), (10, 10)):
        lantern(b, x, 6, z, hanging=False)
    finish_lizard(b, rnd, (-5, -5, 15, 15))
    b.entity(5, 5, 5, M + 'lizardfolk'); b.entity(1, 5, 8, M + 'lizardfolk_lanceiro')
    return b


def lizard_junco():
    rnd = random.Random(402)
    b = Build('cabana_junco')
    floor(b, rnd, 0, 7, 0, 7, 0, [('mud', 2), ('packed_mud', 1)])
    floor(b, rnd, 1, 6, 1, 6, 0, 'bamboo_mosaic')
    walls(b, rnd, 0, 7, 0, 7, 1, 3, [('bamboo_block', 4), ('mud_bricks', 1)], post='mangrove_log')
    b.set(3, 1, 0, 'air'); b.set(3, 2, 0, 'air'); b.set(4, 1, 0, 'air'); b.set(4, 2, 0, 'air')
    for (x, z) in ((0, 3), (7, 4), (3, 7)):
        b.set(x, 2, z, 'bamboo_fence')
    hay_roof(b, 0, 7, 0, 7, 4)
    b.set(1, 1, 5, 'hay_block', axis='y'); b.set(1, 1, 6, 'hay_block', axis='y')
    barrel(b, 6, 1, 6); b.set(6, 1, 1, 'composter', level='3'); lantern(b, 3, 3, 3)
    pool(b, rnd, 9, 1, 12, 5)
    finish_lizard(b, rnd, (-4, -4, 15, 11))
    b.entity(3, 1, 3, M + 'lizardfolk')
    return b


def lizard_altar():
    rnd = random.Random(403)
    b = Build('altar_totem')
    for x in range(0, 11):
        for z in range(0, 11):
            d = max(abs(x - 5), abs(z - 5))
            b.set(x, 0, z, 'mud_bricks' if d <= 5 else 'mud')
            if d <= 3:
                b.set(x, 1, z, 'mud_bricks')
            if d <= 1:
                b.set(x, 2, z, 'mud_bricks')
    for (x, z) in ((2, 2), (8, 2), (2, 8), (8, 8)):
        pillar(b, x, 2, 5, z, 'bone_block'); skull(b, x, 6, z, 0)
    pillar(b, 5, 3, 7, 5, 'mud_bricks'); b.set(5, 8, 5, 'emerald_block'); b.set(5, 9, 5, 'skeleton_skull', rotation='8')
    for (x, z) in ((4, 5), (6, 5), (5, 4), (5, 6)):
        candle(b, x, 3, z, 'red', 3)
    campfire(b, 5, 1, 0); campfire(b, 5, 1, 10)
    chest(b, 3, 2, 5, LOOT_TEMPLO, 'east')
    pool(b, rnd, 12, 3, 15, 7)
    finish_lizard(b, rnd, (-4, -4, 18, 14))
    b.entity(5, 3, 3, M + 'lizardfolk_xama'); b.entity(1, 1, 5, M + 'lizardfolk_escudeiro')
    return b


def lizard_cais():
    rnd = random.Random(404)
    b = Build('cais_pesca')
    pool(b, rnd, 0, 4, 16, 14, lily=0.06)
    for x in range(6, 11):
        for z in range(4, 14):
            b.set(x, 1, z, 'mangrove_planks')
    for (x, z) in ((6, 6), (10, 6), (6, 10), (10, 10), (6, 13), (10, 13)):
        b.set(x, 0, z, 'mangrove_roots', waterlogged='false'); b.set(x, 2, z, 'mangrove_fence')
    for z in (6, 10, 13):
        lantern(b, 6, 3, z, hanging=False)
    walls(b, rnd, 6, 10, 0, 4, 1, 3, [('bamboo_block', 3), ('mangrove_planks', 1)], post='mangrove_log')
    floor(b, rnd, 6, 10, 0, 4, 0, 'mangrove_planks')
    b.set(8, 1, 4, 'air'); b.set(8, 2, 4, 'air')
    hay_roof(b, 6, 10, 0, 4, 4)
    for (x, z) in ((9, 12), (7, 12)):
        barrel(b, x, 2, z)
    chest(b, 9, 1, 1, 'minecraft:chests/village/village_fisher', 'west'); barrel(b, 7, 1, 1)
    finish_lizard(b, rnd, (-3, -4, 19, 17))
    b.entity(8, 2, 9, M + 'lizardfolk'); b.entity(8, 1, 2, M + 'lizardfolk_cacador')
    return b


def lizard_defumadouro():
    rnd = random.Random(405)
    b = Build('defumadouro')
    floor(b, rnd, 0, 8, 0, 6, 0, [('mud_bricks', 2), ('packed_mud', 1)])
    for (x, z) in ((0, 0), (8, 0), (0, 6), (8, 6)):
        pillar(b, x, 1, 4, z, 'mangrove_log')
    hay_roof(b, 0, 8, 0, 6, 5)
    for x in (2, 6):
        campfire(b, x, 1, 3)
        for y in (3,):
            for dx in (-1, 0, 1):
                b.set(x + dx, y, 3, 'mangrove_trapdoor', facing='north', half='bottom', open='false', powered='false', waterlogged='false')
    b.set(4, 1, 5, 'smoker', facing='north', lit='true'); barrel(b, 4, 1, 1); barrel(b, 7, 1, 5)
    finish_lizard(b, rnd, (-4, -4, 12, 10))
    b.entity(4, 1, 3, M + 'lizardfolk')
    return b


def lizard_ninhal():
    rnd = random.Random(406)
    b = Build('ninhal')
    C = 5
    for x in range(0, 11):
        for z in range(0, 11):
            d = math.hypot(x - C, z - C)
            if d <= 5:
                b.set(x, 0, z, 'sand' if d <= 3.2 else 'mud')
            if 4.2 < d <= 5:
                b.set(x, 1, z, 'bamboo_fence')
    b.set(C, 1, C + 5, 'air')
    for (x, z) in ((4, 4), (6, 5), (5, 6), (4, 6)):
        b.set(x, 1, z, 'turtle_egg', eggs=str(rnd.randint(2, 4)), hatch='0')
    for (x, z) in ((3, 5), (7, 4), (6, 7)):
        b.set(x, 1, z, 'hay_block', axis='y')
    lantern(b, C, 2, C - 5 + 1, hanging=False) if False else None
    for (x, z) in ((C - 5, C), (C + 5, C)):
        pillar(b, x, 1, 2, z, 'bamboo_fence'); lantern(b, x, 3, z, hanging=False)
    pool(b, rnd, 12, 2, 15, 8)
    finish_lizard(b, rnd, (-4, -4, 18, 14))
    b.entity(C + 2, 1, C + 3, M + 'lizardfolk_escudeiro')
    return b


LIZARDS = [lizard_palafita, lizard_junco, lizard_altar, lizard_cais, lizard_defumadouro, lizard_ninhal]


# ================================================================== ANOES
A_GROUND = [('grass_block', 3), ('gravel', 1), ('stone', 1), ('coarse_dirt', 1)]
A_WALL = [('stone_bricks', 5), ('cobblestone', 1), ('polished_andesite', 1)]
A_FLORA = [('grass', 6), ('fern', 2)]


def finish_anao(b, rnd, area, density=0.2):
    ground_mix(b, rnd, *area, A_GROUND)
    flora_mix(b, rnd, *area, A_FLORA, density)


def deepslate_roof(b, x0, x1, z0, z1, y, gable='stone_bricks'):
    k = 0
    while True:
        zs, zn, yy = z1 + 1 - k, z0 - 1 + k, y + k
        if zs < zn:
            break
        if zs == zn:
            for x in range(x0 - 1, x1 + 2):
                b.set(x, yy, zs, 'deepslate_tile_slab', type='bottom', waterlogged='false')
            break
        for x in range(x0 - 1, x1 + 2):
            stairs(b, x, yy, zs, 'deepslate_tile', 'north'); stairs(b, x, yy, zn, 'deepslate_tile', 'south')
        for z in range(zn + 1, zs):
            b.set(x0, yy, z, gable); b.set(x1, yy, z, gable)
            for x in range(x0 + 1, x1):
                if b.get(x, yy, z) is None:
                    b.set(x, yy, z, 'air')
        k += 1
    return y + k


def anao_casa():
    rnd = random.Random(501)
    b = Build('casa_pedra')
    floor(b, rnd, 0, 10, 0, 8, 0, [('cobblestone', 2), ('stone_bricks', 2)])
    floor(b, rnd, 1, 9, 1, 7, 0, 'spruce_planks')
    walls(b, rnd, 0, 10, 0, 8, 1, 4, A_WALL, post='polished_deepslate')
    for (x, z) in ((2, 0), (8, 0), (0, 4), (10, 4), (3, 8), (7, 8)):
        b.set(x, 2, z, 'glass_pane'); b.set(x, 3, z, 'glass_pane')
    door(b, 5, 1, 0, 'north', mat='spruce'); stairs(b, 5, 0, -1, 'stone_brick', 'south')
    deepslate_roof(b, 0, 10, 0, 8, 5)
    for y in range(5, 11):
        b.set(9, y, 6, 'cobblestone')
    campfire(b, 9, 11, 6)
    b.set(9, 1, 6, 'furnace', facing='west', lit='true'); b.set(9, 1, 7, 'smoker', facing='west', lit='false')
    bed(b, 1, 1, 5, 'red', 'south'); chest(b, 1, 1, 1, LOOT_VILA, 'east'); b.set(8, 1, 1, 'crafting_table')
    slab(b, 5, 1, 4, 'spruce', 'top'); candle(b, 5, 2, 4); stairs(b, 4, 1, 4, 'spruce', 'east'); stairs(b, 6, 1, 4, 'spruce', 'west')
    b.fill(3, 1, 2, 7, 1, 2, 'red_carpet'); lantern(b, 5, 4, 4)
    finish_anao(b, rnd, (-4, -4, 14, 12))
    b.entity(4, 1, 3, M + 'anao')
    return b


def anao_forja():
    rnd = random.Random(502)
    b = Build('forja_grande')
    floor(b, rnd, 0, 14, 0, 10, 0, [('polished_deepslate', 2), ('deepslate_bricks', 2), ('cobbled_deepslate', 1)])
    for x in (0, 5, 9, 14):
        for z in (0, 10):
            pillar(b, x, 1, 5, z, 'deepslate_bricks')
    for x in range(0, 15):
        for z in (0, 10):
            b.set(x, 6, z, 'deepslate_bricks')
    for z in range(0, 11):
        b.set(0, 6, z, 'deepslate_bricks'); b.set(14, 6, z, 'deepslate_bricks')
    deepslate_roof(b, 0, 14, 0, 10, 7, gable='deepslate_bricks')
    walls(b, rnd, 0, 14, 10, 10, 1, 5, [('deepslate_bricks', 3), ('stone_bricks', 1)])
    for x in (2, 3, 11, 12):
        b.set(x, 1, 9, 'blast_furnace', facing='north', lit='true')
    for x in (6, 7, 8):
        b.set(x, 1, 9, 'lava_cauldron')
        for y in range(2, 12):
            b.set(7, y, 9, 'deepslate_bricks') if x == 7 else None
    campfire(b, 7, 12, 9)
    b.set(4, 1, 4, 'anvil', facing='east'); b.set(10, 1, 4, 'anvil', facing='west'); b.set(7, 1, 3, 'smithing_table')
    b.set(4, 1, 6, 'grindstone', face='floor', facing='north'); chest(b, 13, 1, 1, LOOT_FORJA, 'west')
    barrel(b, 1, 1, 1); barrel(b, 1, 2, 1); barrel(b, 1, 1, 2)
    for x in (4, 10):
        lantern(b, x, 6, 5)
    finish_anao(b, rnd, (-3, -4, 17, 13))
    b.entity(7, 1, 5, M + 'anao_ferreiro'); b.entity(4, 1, 2, M + 'anao_ferreiro')
    return b


def anao_salao():
    rnd = random.Random(503)
    b = Build('salao_rei')
    X0, X1, Z0, Z1 = 0, 16, 0, 14
    floor(b, rnd, X0, X1, Z0, Z1, 0, [('polished_deepslate', 3), ('deepslate_tiles', 1)])
    walls(b, rnd, X0, X1, Z0, Z1, 1, 7, [('stone_bricks', 4), ('deepslate_bricks', 1)], post='polished_deepslate')
    for x in (4, 8, 12):
        for z in (Z0, Z1):
            pillar(b, x, 1, 7, z, 'polished_deepslate')
    for x in (4, 12):
        for z in (4, 8, 11):
            pillar(b, x, 1, 7, z, 'polished_deepslate')
    for (x, z) in ((2, Z0), (6, Z0), (10, Z0), (14, Z0)):
        window_pane(b, x, 3, z, 3)
    for z in (4, 9):
        window_pane(b, X0, 3, z, 3); window_pane(b, X1, 3, z, 3)
    for x in (7, 8, 9):
        for y in (1, 2, 3):
            b.set(x, y, Z0, 'air')
    for x in range(7, 10):
        b.set(x, 4, Z0, 'chiseled_deepslate')
    deepslate_roof(b, X0, X1, Z0, Z1, 8)
    for z in range(1, 13):
        b.set(8, 1, z, 'red_carpet')
    b.set(8, 1, 12, 'gold_block'); stairs(b, 8, 2, 12, 'deepslate_tile', 'south')
    b.set(7, 1, 12, 'gold_block'); b.set(9, 1, 12, 'gold_block'); b.set(7, 2, 13, 'gold_block'); b.set(9, 2, 13, 'gold_block')
    for z in (3, 6, 9):
        for x in (6, 10):
            lantern(b, x, 7, z)
    for x in (2, 14):
        for z in (2, 12):
            barrel(b, x, 1, z)
    chest(b, 10, 1, 13, LOOT_VILA, 'north'); chest(b, 6, 1, 13, LOOT_VILA, 'north')
    finish_anao(b, rnd, (-3, -4, 19, 17))
    b.entity(8, 2, 11, M + 'anao_guarda'); b.entity(6, 1, 6, M + 'anao_guarda'); b.entity(10, 1, 6, M + 'anao')
    return b


def anao_torre():
    rnd = random.Random(504)
    b = Build('torre_guarda')
    floor(b, rnd, 0, 6, 0, 6, 0, A_WALL)
    walls(b, rnd, 0, 6, 0, 6, 1, 14, A_WALL, post='polished_deepslate')
    for y in (5, 10):
        floor(b, rnd, 1, 5, 1, 5, y, 'spruce_planks')
    for y in range(1, 15):
        b.set(5, y, 5, 'ladder', facing='north', waterlogged='false')
    for (x, y, z) in ((3, 3, 0), (0, 7, 3), (6, 7, 3), (3, 12, 6), (3, 12, 0)):
        b.set(x, y, z, 'iron_bars')
    door(b, 3, 1, 0, 'north', mat='spruce')
    floor(b, rnd, -1, 7, -1, 7, 15, 'stone_bricks')
    for x in range(-1, 8):
        for z in range(-1, 8):
            if x in (-1, 7) or z in (-1, 7):
                b.set(x, 16, z, 'stone_bricks')
                if (x + z) % 2 == 0:
                    b.set(x, 17, z, 'stone_brick_wall', up='true', north='none', south='none', east='none', west='none', waterlogged='false')
    b.set(5, 15, 5, 'spruce_trapdoor', facing='north', half='bottom', open='true', powered='false', waterlogged='false')
    for (x, z) in ((0, 0), (6, 6)):
        lantern(b, x, 16, z, hanging=False)
    bed(b, 1, 6, 1, 'red', 'south'); chest(b, 1, 11, 1, LOOT_VILA, 'south'); barrel(b, 1, 1, 4)
    finish_anao(b, rnd, (-4, -4, 10, 10))
    b.entity(3, 16, 3, M + 'anao_besteiro'); b.entity(3, 1, 3, M + 'anao_guarda')
    return b


def anao_cervejaria():
    rnd = random.Random(505)
    b = Build('cervejaria')
    floor(b, rnd, 0, 12, 0, 8, 0, A_WALL)
    floor(b, rnd, 1, 11, 1, 7, 0, 'spruce_planks')
    walls(b, rnd, 0, 12, 0, 8, 1, 4, [('spruce_planks', 2), ('stone_bricks', 3)], post='spruce_log')
    for (x, z) in ((3, 0), (9, 0), (0, 4), (12, 4)):
        b.set(x, 2, z, 'glass_pane'); b.set(x, 3, z, 'glass_pane')
    door(b, 6, 1, 0, 'north', mat='spruce')
    deepslate_roof(b, 0, 12, 0, 8, 5)
    for x in range(1, 12):
        for (z, h) in ((7, 3), (6, 1)):
            for y in range(1, h + 1):
                barrel(b, x, y, z, 'north' if z == 6 else 'up')
    for x in range(2, 11):
        slab(b, x, 1, 3, 'spruce', 'top')
    for x in range(2, 11, 2):
        stairs(b, x, 1, 2, 'spruce', 'south')
    b.set(4, 2, 3, 'brewing_stand', has_bottle_0='false', has_bottle_1='false', has_bottle_2='false')
    candle(b, 8, 2, 3); lantern(b, 3, 4, 4); lantern(b, 9, 4, 4); chest(b, 11, 1, 1, LOOT_VILA, 'west')
    finish_anao(b, rnd, (-3, -4, 15, 11))
    b.entity(6, 1, 4, M + 'anao'); b.entity(3, 1, 2, M + 'anao')
    return b


def anao_portao():
    rnd = random.Random(506)
    b = Build('portao_montanha')
    C = 8
    mound(b, rnd, C, 12, 10, 10, [('stone', 5), ('andesite', 1), ('cobblestone', 1), ('iron_ore', 1)])
    for z in range(0, 16):
        for x in range(C - 2, C + 3):
            for y in range(1, 6):
                b.set(x, y, z, 'air')
        for x in (C - 3, C + 3):
            for y in range(1, 6):
                b.set(x, y, z, 'polished_deepslate' if z % 4 == 0 else 'deepslate_bricks')
        for x in range(C - 3, C + 4):
            b.set(x, 6, z, 'deepslate_bricks'); b.set(x, 0, z, 'polished_deepslate')
        if z % 4 == 0:
            lantern(b, C, 5, z)
    for x in range(C - 4, C + 5):
        for y in range(0, 9):
            if abs(x - C) >= 3 or y >= 6:
                b.set(x, y, -1, 'chiseled_deepslate' if (x + y) % 3 == 0 else 'polished_deepslate')
    for x in range(C - 2, C + 3):
        for y in range(1, 6):
            b.set(x, y, -1, 'air')
    for (x, z) in ((C - 5, -3), (C + 5, -3)):
        pillar(b, x, 1, 4, z, 'polished_deepslate'); lantern(b, x, 5, z, hanging=False)
    for z in range(-6, -1):
        for x in range(C - 2, C + 3):
            b.set(x, 0, z, 'polished_deepslate' if x in (C - 2, C + 2) else 'deepslate_tiles')
    finish_anao(b, rnd, (-4, -7, 20, 24))
    b.entity(C - 2, 1, -3, M + 'anao_guarda'); b.entity(C + 2, 1, -3, M + 'anao_guarda'); b.entity(C, 1, 6, M + 'anao_guerreiro')
    return b


def anao_pedreiro():
    rnd = random.Random(507)
    b = Build('oficina_pedreiro')
    floor(b, rnd, 0, 10, 0, 7, 0, [('smooth_stone', 2), ('stone_bricks', 2)])
    for (x, z) in ((0, 0), (10, 0), (0, 7), (10, 7)):
        pillar(b, x, 1, 4, z, 'spruce_log')
    walls(b, rnd, 0, 10, 7, 7, 1, 4, A_WALL)
    walls(b, rnd, 0, 0, 0, 7, 1, 4, A_WALL)
    for x in range(-1, 12):
        for z in range(-1, 9):
            b.set(x, 5, z, 'deepslate_tile_slab', type='bottom', waterlogged='false')
    b.set(3, 1, 5, 'stonecutter', facing='north'); b.set(5, 1, 5, 'grindstone', face='floor', facing='north')
    b.set(7, 1, 6, 'crafting_table'); chest(b, 9, 1, 6, LOOT_FORJA, 'west')
    for (x, z, blk) in ((2, 2, 'stone_bricks'), (3, 2, 'polished_andesite'), (2, 3, 'deepslate_bricks'), (8, 2, 'calcite'),
                        (8, 3, 'smooth_stone'), (9, 2, 'stone'), (2, 2, 'stone_bricks')):
        b.set(x, 1, z, blk)
    b.set(2, 2, 2, 'stone_bricks'); b.set(8, 2, 2, 'calcite')
    lantern(b, 5, 4, 3)
    for (x, z) in ((13, 2), (14, 3), (13, 4), (14, 1)):
        b.set(x, 1, z, wpick(rnd, [('stone', 2), ('cobblestone', 1), ('andesite', 1)]))
    finish_anao(b, rnd, (-3, -4, 16, 11))
    b.entity(5, 1, 3, M + 'anao_ferreiro')
    return b


ANOES = [anao_casa, anao_forja, anao_salao, anao_torre, anao_cervejaria, anao_portao, anao_pedreiro]

POR_RACA = {
    'goblin': GOBLINS, 'kobold': KOBOLDS, 'lizardfolk': LIZARDS, 'anao': ANOES,
}
BIOMAS = {
    'goblin': ["minecraft:dark_forest", "minecraft:taiga", "minecraft:old_growth_pine_taiga", "minecraft:old_growth_spruce_taiga"],
    'kobold': ["minecraft:windswept_hills", "minecraft:windswept_gravelly_hills", "minecraft:windswept_forest", "minecraft:stony_shore"],
    'lizardfolk': ["minecraft:swamp", "minecraft:mangrove_swamp"],
    'anao': ["minecraft:meadow", "minecraft:grove", "minecraft:cherry_grove", "minecraft:savanna_plateau"],
}
