"""
Estruturas (casas) geradas por codigo -> arquivos .nbt do Minecraft 1.20.1 + previa isometrica.

Cada casa e escrita com helpers simples (fill, set, etc.). So blocos vanilla.
"""
import math
import os

import nbtlib
from nbtlib import tag
import numpy as np
from PIL import Image, ImageDraw

DATA_VERSION = 3465  # Minecraft 1.20.1

SOLID_HINT = ('planks', 'log', 'wood', 'stone', 'bricks', 'calcite', 'glass', 'leaves', 'moss_block', 'quartz', 'deepslate')


class Build:
    def __init__(self, name):
        self.name = name
        self.blocks = {}      # (x,y,z) -> (nome, props, nbt)
        self.entities = []

    def set(self, x, y, z, block, nbt=None, **props):
        self.blocks[(x, y, z)] = (block if ':' in block else 'minecraft:' + block,
                                  {k: str(v).lower() for k, v in props.items()}, nbt)

    def fill(self, x0, y0, z0, x1, y1, z1, block, **props):
        for x in range(min(x0, x1), max(x0, x1) + 1):
            for y in range(min(y0, y1), max(y0, y1) + 1):
                for z in range(min(z0, z1), max(z0, z1) + 1):
                    self.set(x, y, z, block, **props)

    def get(self, x, y, z):
        b = self.blocks.get((x, y, z))
        return b[0] if b else None

    def entity(self, x, y, z, entity_id):
        self.entities.append((x, y, z, entity_id))

    # ---------- conexoes de cercas e paineis ----------
    def connect(self):
        for (x, y, z), (name, props, nbt) in list(self.blocks.items()):
            if name.endswith('_fence') or name.endswith('_pane') or name.endswith('iron_bars'):
                for d, (dx, dz) in {'north': (0, -1), 'south': (0, 1), 'east': (1, 0), 'west': (-1, 0)}.items():
                    n = self.get(x + dx, y, z + dz) or ''
                    ok = n.endswith('iron_bars') or n.endswith('_fence') or n.endswith('_pane') or n.endswith('_fence_gate') or \
                        (any(h in n for h in SOLID_HINT) and 'slab' not in n and 'stairs' not in n)
                    props[d] = 'true' if ok else 'false'
                if name.endswith('_pane') or name.endswith('_fence'):
                    props.setdefault('waterlogged', 'false')
            elif name.endswith('_wall'):
                for d, (dx, dz) in {'north': (0, -1), 'south': (0, 1), 'east': (1, 0), 'west': (-1, 0)}.items():
                    n = self.get(x + dx, y, z + dz) or ''
                    ok = n.endswith('_wall') or (any(h in n for h in SOLID_HINT) and 'slab' not in n and 'stairs' not in n)
                    props[d] = 'low' if ok else 'none'
                props.setdefault('up', 'true')
                props.setdefault('waterlogged', 'false')

    # ---------- exportacao ----------
    def write(self, path):
        self.connect()
        xs = [p[0] for p in self.blocks]; ys = [p[1] for p in self.blocks]; zs = [p[2] for p in self.blocks]
        mx, my, mz = min(xs), min(ys), min(zs)
        size = [max(xs) - mx + 1, max(ys) - my + 1, max(zs) - mz + 1]
        palette, index = [], {}
        blocks = []
        for (x, y, z), (name, props, nbt) in sorted(self.blocks.items(), key=lambda kv: (kv[0][1], kv[0][2], kv[0][0])):
            key = (name, tuple(sorted(props.items())))
            if key not in index:
                index[key] = len(palette)
                entry = {'Name': tag.String(name)}
                if props:
                    entry['Properties'] = tag.Compound({k: tag.String(v) for k, v in sorted(props.items())})
                palette.append(tag.Compound(entry))
            b = {'pos': tag.List[tag.Int]([x - mx, y - my, z - mz]), 'state': tag.Int(index[key])}
            if nbt:
                b['nbt'] = nbt
            blocks.append(tag.Compound(b))
        ents = []
        for k, (x, y, z, eid) in enumerate(self.entities):
            ents.append(tag.Compound({
                'pos': tag.List[tag.Double]([x - mx + 0.5, float(y - my), z - mz + 0.5]),
                'blockPos': tag.List[tag.Int]([x - mx, y - my, z - mz]),
                'nbt': tag.Compound({'id': tag.String(eid), 'PersistenceRequired': tag.Byte(1), **getattr(self, 'extra', {}).get(k, {})}),
            }))
        root = tag.Compound({
            'DataVersion': tag.Int(DATA_VERSION),
            'size': tag.List[tag.Int](size),
            'palette': tag.List[tag.Compound](palette),
            'blocks': tag.List[tag.Compound](blocks),
            'entities': tag.List[tag.Compound](ents),
        })
        os.makedirs(os.path.dirname(path), exist_ok=True)
        nbtlib.File(root, root_name='').save(path, gzipped=True)
        return size

    # ---------- previa ----------
    def preview(self, size=520):
        cols = {}
        for (x, y, z), (name, props, nbt) in self.blocks.items():
            if name.endswith(':air'):
                continue
            cols[(x, y, z)] = block_color(name)
        return iso_render(cols, size)


def chest_loot(table):
    return tag.Compound({'LootTable': tag.String(table)})


# ==================================================================================
#  Cores aproximadas para a previa
# ==================================================================================
COLORS = {
    'birch_log': (214, 210, 196), 'stripped_birch_log': (196, 176, 118), 'birch_planks': (200, 183, 122),
    'birch_stairs': (200, 183, 122), 'birch_slab': (200, 183, 122), 'birch_fence': (200, 183, 122),
    'birch_door': (215, 200, 150), 'birch_trapdoor': (215, 200, 150),
    'dark_oak_log': (60, 46, 26), 'dark_oak_planks': (66, 43, 20), 'dark_oak_stairs': (66, 43, 20),
    'oak_leaves': (72, 128, 40), 'azalea_leaves': (98, 140, 48), 'flowering_azalea_leaves': (120, 140, 80),
    'moss_block': (89, 109, 45), 'moss_carpet': (89, 109, 45), 'glass': (190, 220, 235), 'glass_pane': (190, 220, 235),
    'calcite': (223, 224, 220), 'mossy_stone_bricks': (115, 121, 105), 'stone_bricks': (122, 121, 122),
    'lantern': (240, 190, 90), 'green_bed': (84, 109, 27), 'bookshelf': (117, 94, 59), 'chest': (160, 115, 50),
    'ladder': (150, 120, 70), 'flower_pot': (120, 70, 50), 'potted_azure_bluet': (180, 200, 220),
    'liga_exilada': (208, 152, 48), 'povosdomundo:liga_exilada': (208, 152, 48), 'lime_glazed_terracotta': (162, 197, 55), 'purple_glazed_terracotta': (109, 48, 152),
    'chiseled_red_sandstone': (183, 96, 27), 'chiseled_polished_blackstone': (53, 48, 56),
    'end_rod': (240, 235, 220), 'emerald_block': (42, 203, 87), 'lectern': (180, 140, 90),
    'cartography_table': (100, 80, 60), 'green_carpet': (84, 109, 27), 'white_carpet': (230, 230, 230),
    'sea_lantern': (200, 230, 225), 'vine': (60, 110, 30), 'spruce_trapdoor': (100, 75, 45),
    'lily_of_the_valley': (240, 240, 240), 'potted_lily_of_the_valley': (220, 220, 210),
    'grass': (98, 150, 52), 'fern': (80, 130, 48), 'allium': (170, 110, 210), 'azure_bluet': (225, 230, 240),
    'oxeye_daisy': (235, 230, 200), 'cornflower': (80, 110, 210), 'azalea': (96, 130, 50),
    'flowering_azalea': (150, 130, 110), 'sweet_berry_bush': (60, 100, 40), 'lily_pad': (40, 110, 40),
    'potted_allium': (170, 110, 210), 'potted_fern': (80, 130, 48), 'birch_fence_gate': (200, 183, 122),
    'candle': (230, 220, 190), 'loom': (170, 140, 100), 'barrel': (120, 85, 50), 'oak_log': (107, 82, 50),
    'dirt_path': (154, 126, 74), 'water': (58, 98, 200), 'stone_brick_stairs': (122, 121, 122),
    'cobblestone': (122, 122, 122), 'mossy_cobblestone': (110, 116, 104), 'stripped_birch_log': (200, 176, 118),
    'spruce_trapdoor': (110, 80, 48), 'dark_oak_slab': (66, 43, 20), 'birch_slab': (200, 183, 122),
    'mud_bricks': (137, 104, 79), 'mud_brick_stairs': (137, 104, 79), 'mud_brick_slab': (137, 104, 79), 'mud_brick_wall': (137, 104, 79),
    'packed_mud': (142, 106, 80), 'mud': (60, 57, 61), 'coarse_dirt': (119, 85, 59), 'podzol': (91, 63, 24),
    'spruce_log': (58, 37, 16), 'stripped_spruce_log': (115, 89, 52), 'spruce_planks': (115, 85, 49), 'spruce_stairs': (115, 85, 49),
    'spruce_slab': (115, 85, 49), 'spruce_fence': (115, 85, 49), 'spruce_fence_gate': (115, 85, 49), 'spruce_door': (106, 80, 48),
    'mangrove_log': (84, 66, 41), 'mangrove_roots': (74, 59, 38), 'mangrove_planks': (117, 54, 48), 'mangrove_stairs': (117, 54, 48),
    'mangrove_slab': (117, 54, 48), 'mangrove_fence': (117, 54, 48), 'mangrove_door': (112, 48, 46), 'mangrove_trapdoor': (112, 48, 46),
    'bamboo_block': (127, 145, 54), 'bamboo_planks': (194, 173, 80), 'bamboo_fence': (194, 173, 80), 'bamboo_mosaic': (190, 170, 78),
    'hay_block': (166, 136, 38), 'white_wool': (234, 236, 236), 'green_wool': (84, 109, 27), 'brown_wool': (114, 71, 40),
    'purple_wool': (122, 42, 172), 'red_wool': (160, 39, 34), 'lime_wool': (112, 185, 25), 'white_carpet': (234, 236, 236),
    'red_carpet': (160, 39, 34), 'deepslate_bricks': (70, 70, 71), 'deepslate_tiles': (54, 54, 55), 'deepslate_tile_stairs': (54, 54, 55),
    'deepslate_tile_slab': (54, 54, 55), 'polished_deepslate': (72, 72, 73), 'cobbled_deepslate': (77, 77, 80),
    'chiseled_deepslate': (54, 54, 55), 'polished_andesite': (132, 134, 133), 'andesite': (136, 136, 136), 'gravel': (131, 127, 126),
    'stone': (125, 125, 125), 'cut_copper': (191, 106, 80), 'weathered_cut_copper_stairs': (108, 153, 110),
    'weathered_cut_copper': (108, 153, 110), 'copper_block': (192, 107, 79), 'gold_block': (246, 208, 61),
    'amethyst_block': (133, 97, 191), 'amethyst_cluster': (164, 120, 220), 'raw_iron_block': (166, 135, 107),
    'raw_copper_block': (154, 105, 79), 'coal_block': (16, 15, 15), 'iron_ore': (136, 129, 122), 'coal_ore': (105, 105, 105),
    'copper_ore': (124, 125, 120), 'campfire': (130, 90, 50), 'cauldron': (73, 72, 74), 'lava_cauldron': (210, 100, 20),
    'water_cauldron': (60, 90, 190), 'anvil': (68, 68, 68), 'smithing_table': (57, 58, 70), 'blast_furnace': (80, 80, 81),
    'furnace': (110, 110, 110), 'smoker': (85, 83, 81), 'grindstone': (142, 142, 142), 'stonecutter': (123, 118, 111),
    'target': (229, 176, 168), 'fletching_table': (197, 180, 133), 'bone_block': (229, 225, 207), 'skeleton_skull': (200, 200, 200),
    'chain': (60, 65, 80), 'rail': (125, 110, 90), 'iron_bars': (110, 110, 110), 'stone_brick_wall': (122, 121, 122),
    'cobblestone_wall': (122, 122, 122), 'cobblestone_stairs': (122, 122, 122), 'cobblestone_slab': (122, 122, 122),
    'soul_lantern': (90, 200, 210), 'sea_lantern': (172, 199, 190), 'brewing_stand': (120, 100, 80), 'dead_bush': (107, 79, 40),
    'brown_mushroom': (153, 116, 92), 'red_mushroom': (217, 75, 68), 'blue_orchid': (47, 162, 168), 'sugar_cane': (148, 192, 101),
    'turtle_egg': (228, 226, 191), 'sand': (219, 207, 163), 'blue_carpet': (53, 57, 157), 'yellow_carpet': (248, 197, 39),
    'stone_brick_slab': (122, 121, 122), 'oak_planks': (162, 130, 78), 'oak_fence': (162, 130, 78), 'tinted_glass': (44, 38, 46),
    'lectern': (180, 140, 90), 'composter': (110, 80, 40), 'smooth_stone': (158, 158, 158), 'smooth_stone_slab': (158, 158, 158),
    'polished_blackstone_bricks': (48, 42, 49), 'dirt': (134, 96, 67), 'rooted_dirt': (144, 104, 77),
    'tuff': (108, 109, 102), 'terracotta': (152, 94, 67), 'waxed_cut_copper': (191, 106, 80), 'waxed_cut_copper_slab': (191, 106, 80),
    'diorite': (188, 188, 188), 'polished_diorite': (192, 193, 194), 'smooth_sandstone': (223, 214, 170), 'clay': (160, 166, 179),
    'cracked_stone_bricks': (118, 117, 118), 'cracked_deepslate_bricks': (64, 64, 65), 'stripped_mangrove_log': (119, 54, 47),
    'mangrove_fence_gate': (117, 54, 48), 'mangrove_leaves': (90, 130, 45), 'spruce_leaves': (62, 98, 62), 'birch_leaves': (110, 145, 70), 'farmland': (84, 54, 34),
    'wheat': (190, 165, 80), 'carrots': (90, 150, 50), 'potatoes': (90, 145, 60), 'iron_door': (195, 195, 195), 'cobweb': (225, 225, 225),
    'dandelion': (240, 210, 50), 'orange_wool': (240, 118, 19), 'crafting_table': (125, 85, 50), 'lever': (120, 100, 70), 'torch': (250, 210, 90),
    'grass_block': (110, 158, 60), 'orange_bed': (240, 118, 19), 'red_bed': (160, 39, 34), 'emerald_block': (42, 203, 87), 'mud_bricks_wall': (137, 104, 79), 'candle': (230, 220, 190), 'red_candle': (160, 39, 34), 'purple_candle': (122, 42, 172),
}


def block_color(name):
    n = name.split(':')[1]
    for k, c in COLORS.items():
        if n == k:
            return c
    return (180, 120, 200)


def iso_render(cols, size=520):
    """Previa isometrica simples: cada bloco vira 3 losangos com sombreamento por face."""
    if not cols:
        return Image.new('RGBA', (size, size))
    xs = [p[0] for p in cols]; ys = [p[1] for p in cols]; zs = [p[2] for p in cols]
    span = max(max(xs) - min(xs), max(zs) - min(zs)) + 1
    s = size / (span * 2.2 + (max(ys) - min(ys) + 1) * 1.2)
    cx, cz = (max(xs) + min(xs)) / 2, (max(zs) + min(zs)) / 2
    img = Image.new('RGBA', (size, size), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    ox, oy = size / 2, size * 0.78

    def P(x, y, z):
        u = (x - cx) - (z - cz)
        v = (x - cx) + (z - cz)
        return ox + u * s * 0.95, oy + v * s * 0.5 - (y - min(ys)) * s * 1.05

    order = sorted(cols, key=lambda p: (p[1], p[0] + p[2]))
    for (x, y, z) in order:
        c = np.array(cols[(x, y, z)], float)
        top = [P(x, y + 1, z), P(x + 1, y + 1, z), P(x + 1, y + 1, z + 1), P(x, y + 1, z + 1)]
        left = [P(x, y, z + 1), P(x + 1, y, z + 1), P(x + 1, y + 1, z + 1), P(x, y + 1, z + 1)]
        right = [P(x + 1, y, z), P(x + 1, y, z + 1), P(x + 1, y + 1, z + 1), P(x + 1, y + 1, z)]
        for poly, k in ((left, 0.72), (right, 0.58), (top, 1.0)):
            col = tuple(int(min(255, v * k)) for v in c) + (255,)
            d.polygon(poly, fill=col, outline=tuple(int(v * k * 0.8) for v in c) + (255,))
    return img


# ==================================================================================
#  CASAS ELFICAS
# ==================================================================================
LEAF = dict(persistent='true', distance='1', waterlogged='false')
ELF = 'povosdomundo:elfo'
LOOT = 'povosdomundo:chests/elfo_casa'


def roof_leaves(b, cx, cz, y0, radius, height, leaf='azalea_leaves', accent='flowering_azalea_leaves'):
    for dy in range(height):
        r = radius - dy * radius / height
        for x in range(cx - radius - 1, cx + radius + 2):
            for z in range(cz - radius - 1, cz + radius + 2):
                if math.hypot(x - cx, z - cz) <= r + 0.35:
                    b.set(x, y0 + dy, z, accent if (x * 7 + z * 3 + dy) % 5 == 0 else leaf, **LEAF)


def casa_betula():
    """Cabana de betula com telhado vivo de azaleia."""
    b = Build('casa_1')
    W = 9
    b.fill(0, 0, 0, W - 1, 0, W - 1, 'birch_planks')
    b.fill(0, 0, 0, W - 1, 0, 0, 'stripped_birch_log', axis='x'); b.fill(0, 0, W - 1, W - 1, 0, W - 1, 'stripped_birch_log', axis='x')
    b.fill(0, 0, 0, 0, 0, W - 1, 'stripped_birch_log', axis='z'); b.fill(W - 1, 0, 0, W - 1, 0, W - 1, 'stripped_birch_log', axis='z')
    b.fill(1, 1, 1, W - 2, 4, W - 2, 'air')
    for y in range(1, 5):
        for i in range(W):
            for (x, z) in ((i, 0), (i, W - 1), (0, i), (W - 1, i)):
                b.set(x, y, z, 'birch_planks')
    for (x, z) in ((0, 0), (W - 1, 0), (0, W - 1), (W - 1, W - 1)):
        b.fill(x, 1, z, x, 4, z, 'birch_log', axis='y')
    for (x, z) in ((2, 0), (6, 0), (0, 3), (0, 5), (W - 1, 3), (W - 1, 5), (3, W - 1), (5, W - 1)):
        b.set(x, 2, z, 'glass'); b.set(x, 3, z, 'glass')
    b.set(4, 1, 0, 'birch_door', half='lower', facing='south', hinge='left', open='false', powered='false')
    b.set(4, 2, 0, 'birch_door', half='upper', facing='south', hinge='left', open='false', powered='false')
    b.set(4, 0, -1, 'birch_stairs', facing='south', half='bottom', shape='straight', waterlogged='false')
    # interior
    b.set(1, 1, 6, 'green_bed', part='foot', facing='south', occupied='false')
    b.set(1, 1, 7, 'green_bed', part='head', facing='south', occupied='false')
    b.set(7, 1, 7, 'chest', nbt=chest_loot(LOOT), facing='north', type='single', waterlogged='false')
    b.set(7, 1, 6, 'bookshelf'); b.set(7, 2, 6, 'bookshelf'); b.set(7, 2, 7, 'bookshelf')
    b.set(7, 1, 1, 'lectern', facing='west', has_book='false', powered='false')
    b.set(1, 1, 1, 'potted_lily_of_the_valley')
    b.fill(2, 1, 3, 6, 1, 5, 'green_carpet')
    b.set(4, 4, 4, 'lantern', hanging='true', waterlogged='false')
    b.fill(1, 5, 1, W - 2, 5, W - 2, 'birch_slab', type='bottom', waterlogged='false')
    roof_leaves(b, 4, 4, 6, 5, 4)
    b.set(4, 10, 4, 'end_rod', facing='up')
    b.entity(4, 1, 4, ELF)
    return b


def casa_arvore():
    """Casa na arvore: tronco de betula, plataforma com corrimao e cabana sob a copa."""
    b = Build('casa_2')
    C = 5
    for y in range(0, 13):
        for (x, z) in ((C, C), (C + 1, C), (C, C + 1), (C + 1, C + 1)):
            b.set(x, y, z, 'birch_log', axis='y')
    for (x, z) in ((C - 1, C), (C + 2, C + 1), (C, C + 2), (C + 1, C - 1)):
        b.set(x, 0, z, 'birch_log', axis='x' if x != C and x != C + 1 else 'z')     # raizes
    for y in range(1, 6):
        b.set(C, y, C - 1, 'ladder', facing='north', waterlogged='false')
    P = 6   # altura da plataforma
    for x in range(C - 4, C + 6):
        for z in range(C - 4, C + 6):
            if math.hypot(x - C - 0.5, z - C - 0.5) <= 5.0 and b.get(x, P, z) != 'minecraft:birch_log':
                b.set(x, P, z, 'birch_planks')
    b.set(C, P, C - 1, 'birch_trapdoor', facing='north', half='bottom', open='true', powered='false', waterlogged='false')
    for x in range(C - 5, C + 7):
        for z in range(C - 5, C + 7):
            d = math.hypot(x - C - 0.5, z - C - 0.5)
            if 5.0 < d <= 5.9 and b.get(x, P, z) is None:
                b.set(x, P + 1, z, 'birch_fence')
                b.set(x, P, z, 'stripped_birch_log', axis='y')
    # cabana em volta do tronco
    for y in range(P + 1, P + 4):
        for x in range(C - 2, C + 4):
            for z in range(C - 2, C + 4):
                edge = x in (C - 2, C + 3) or z in (C - 2, C + 3)
                if edge and b.get(x, y, z) != 'minecraft:birch_log':
                    b.set(x, y, z, 'birch_planks' if (x + z + y) % 4 else 'stripped_birch_log', axis='y')
                elif not edge and b.get(x, y, z) is None:
                    b.set(x, y, z, 'air')
    for (x, z) in ((C - 2, C), (C + 3, C + 1), (C + 1, C + 3)):
        b.set(x, P + 2, z, 'glass')
    b.set(C + 1, P + 1, C - 2, 'birch_door', half='lower', facing='north', hinge='right', open='false', powered='false')
    b.set(C + 1, P + 2, C - 2, 'birch_door', half='upper', facing='north', hinge='right', open='false', powered='false')
    b.set(C - 1, P + 1, C + 2, 'chest', nbt=chest_loot(LOOT), facing='east', type='single', waterlogged='false')
    b.set(C + 2, P + 1, C + 2, 'potted_azure_bluet')
    b.set(C - 1, P + 3, C - 1, 'lantern', hanging='true', waterlogged='false')
    b.fill(C - 2, P + 4, C - 2, C + 3, P + 4, C + 3, 'birch_planks')
    # copa
    for x in range(C - 6, C + 8):
        for y in range(P + 4, P + 11):
            for z in range(C - 6, C + 8):
                if math.hypot(x - C - 0.5, (y - P - 6) * 1.4, z - C - 0.5) <= 6.2 and b.get(x, y, z) is None:
                    b.set(x, y, z, 'flowering_azalea_leaves' if (x + 2 * y + 3 * z) % 6 == 0 else 'azalea_leaves', **LEAF)
    for (x, z) in ((C - 3, C - 3), (C + 4, C - 3), (C - 3, C + 4), (C + 4, C + 4)):
        b.set(x, P - 1, z, 'lantern', hanging='true', waterlogged='false')
        b.set(x, P, z, 'birch_planks')
    b.entity(C + 2, P + 1, C - 1, ELF)
    return b


def torre_elfica():
    """Torre redonda de calcita com aneis de betula e cupula de folhas."""
    b = Build('casa_3')
    C = 4
    R = 3.6
    H = 11
    for y in range(0, H):
        for x in range(0, 9):
            for z in range(0, 9):
                d = math.hypot(x - C, z - C)
                if d <= R:
                    if y == 0 or y == 5:
                        b.set(x, y, z, 'birch_planks' if y == 5 else 'mossy_stone_bricks')
                    elif d > R - 1.0:
                        mat = 'stripped_birch_log' if y in (4, 10) else 'calcite'
                        b.set(x, y, z, mat, **({'axis': 'y'} if 'log' in mat else {}))
                    else:
                        b.set(x, y, z, 'air')
    for (x, y, z) in ((1, 7, C), (1, 8, C), (7, 7, C), (7, 8, C), (C, 7, 7), (C, 8, 7), (7, 2, C), (7, 3, C), (1, 2, C), (1, 3, C)):
        b.set(x, y, z, 'glass')
    b.set(C, 1, 1, 'birch_door', half='lower', facing='north', hinge='left', open='false', powered='false')
    b.set(C, 2, 1, 'birch_door', half='upper', facing='north', hinge='left', open='false', powered='false')
    b.set(C, 0, 0, 'mossy_stone_bricks')
    for y in range(1, 6):
        b.set(C + 2, y, C, 'ladder', facing='west', waterlogged='false')
    b.set(C - 2, 1, C + 1, 'cartography_table')
    b.set(C - 2, 1, C - 1, 'chest', nbt=chest_loot(LOOT), facing='east', type='single', waterlogged='false')
    b.set(C, 4, C, 'lantern', hanging='true', waterlogged='false')
    b.set(C - 1, 6, C + 1, 'green_bed', part='foot', facing='south', occupied='false')
    b.set(C - 1, 6, C + 2, 'green_bed', part='head', facing='south', occupied='false')
    b.set(C + 1, 6, C - 2, 'bookshelf'); b.set(C, 6, C - 2, 'bookshelf')
    b.set(C, 9, C, 'lantern', hanging='true', waterlogged='false')
    b.fill(1, H, 1, 7, H, 7, 'birch_planks')
    for dy in range(0, 6):
        r = 4.6 - dy * 0.85
        for x in range(-1, 10):
            for z in range(-1, 10):
                if math.hypot(x - C, z - C) <= r and b.get(x, H + 1 + dy, z) is None:
                    b.set(x, H + 1 + dy, z, 'flowering_azalea_leaves' if (x + z + dy) % 4 == 0 else 'azalea_leaves', **LEAF)
    b.set(C, H + 7, C, 'end_rod', facing='up')
    for (x, z) in ((C - 3, C - 3), (C + 3, C - 3), (C - 3, C + 3), (C + 3, C + 3)):
        b.set(x, 0, z, 'moss_block')
        b.set(x, 1, z, 'lily_of_the_valley')
    b.entity(C - 1, 6, C, ELF)
    b.entity(C + 1, 1, C, ELF)
    return b


CASAS_ELFICAS = [casa_betula, casa_arvore, torre_elfica]


def worldgen_files(data_dir):
    """Datapack embutido no mod: as casas aparecem sozinhas em florestas."""
    import json
    files = {
        'worldgen/template_pool/elfos/casas.json': {
            "fallback": "minecraft:empty",
            "elements": [{"weight": 1, "element": {"element_type": "minecraft:single_pool_element",
                                                   "location": f"povosdomundo:elfos/casa_{i}",
                                                   "projection": "rigid", "processors": "minecraft:empty"}}
                         for i in (1, 2, 3)]},
        'worldgen/structure/casa_elfica.json': {
            "type": "minecraft:jigsaw", "biomes": "#povosdomundo:has_structure/casa_elfica",
            "step": "surface_structures", "spawn_overrides": {}, "terrain_adaptation": adaptation,
            "start_pool": "povosdomundo:elfos/casas", "size": 1, "start_height": {"absolute": 0},
            "project_start_to_heightmap": "WORLD_SURFACE_WG", "max_distance_from_center": 80,
            "use_expansion_hack": False},
        'worldgen/structure_set/casas_elficas.json': {
            "structures": [{"structure": "povosdomundo:casa_elfica", "weight": 1}],
            "placement": {"type": "minecraft:random_spread", "spacing": 20, "separation": 6, "salt": 918273645}},
        'tags/worldgen/biome/has_structure/casa_elfica.json': {
            "replace": False,
            "values": ["minecraft:forest", "minecraft:birch_forest", "minecraft:old_growth_birch_forest",
                       "minecraft:flower_forest", "minecraft:dark_forest"]},
    }
    for rel, data in files.items():
        p = os.path.join(data_dir, rel)
        os.makedirs(os.path.dirname(p), exist_ok=True)
        with open(p, 'w') as fp:
            json.dump(data, fp, indent=2)


def worldgen_race(data_dir, race, names, biomes, salt, structure=None, pool=None, spacing=22, separation=7, adaptation='beard_thin', altura=0):
    """Estrutura jigsaw de 1 peca que sorteia uma construcao da raca, nos biomas indicados."""
    import json
    structure = structure or f'{race}_construcao'
    pool = pool or f'{race}/construcoes'
    files = {
        f'worldgen/template_pool/{pool}.json': {
            "fallback": "minecraft:empty",
            "elements": [{"weight": 1, "element": {"element_type": "minecraft:single_pool_element",
                                                   "location": f"povosdomundo:{n}", "projection": "rigid",
                                                   "processors": "minecraft:empty"}} for n in names]},
        f'worldgen/structure/{structure}.json': {
            "type": "minecraft:jigsaw", "biomes": f"#povosdomundo:has_structure/{structure}",
            "step": "surface_structures", "spawn_overrides": {}, "terrain_adaptation": adaptation,
            "start_pool": f"povosdomundo:{pool}", "size": 1, "start_height": {"absolute": altura},
            "project_start_to_heightmap": "WORLD_SURFACE_WG", "max_distance_from_center": 80,
            "use_expansion_hack": False},
        f'worldgen/structure_set/{structure}.json': {
            "structures": [{"structure": f"povosdomundo:{structure}", "weight": 1}],
            "placement": {"type": "minecraft:random_spread", "spacing": spacing, "separation": separation, "salt": salt}},
        f'tags/worldgen/biome/has_structure/{structure}.json': {"replace": False, "values": biomes},
    }
    for rel, data in files.items():
        p = os.path.join(data_dir, rel)
        os.makedirs(os.path.dirname(p), exist_ok=True)
        with open(p, 'w') as fp:
            json.dump(data, fp, indent=2)
