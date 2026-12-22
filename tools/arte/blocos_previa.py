"""
Previa isometrica TEXTURIZADA das estruturas (texturas procedurais parecidas com as do jogo).
So para visualizar: dentro do Minecraft as casas usam as texturas reais dos blocos.
"""
import math
import random

import numpy as np
from PIL import Image, ImageDraw


def hx(s):
    return tuple(int(s[i:i + 2], 16) for i in (0, 2, 4))


# ------------------------------------------------------------------ texturas 16x16
def _noise_tex(base, var, seed, spots=None):
    rnd = np.random.default_rng(seed)
    t = np.zeros((16, 16, 4))
    t[..., :3] = np.array(base) * (1 + var * (rnd.random((16, 16, 1)) - 0.5))
    t[..., 3] = 255
    if spots:
        for col, p in spots:
            m = rnd.random((16, 16)) < p
            t[m, :3] = col
    return t


def planks(base):
    t = _noise_tex(base, 0.10, 1)
    for y in (3, 7, 11, 15):
        t[y, :, :3] *= 0.72
    for y0, x in ((0, 5), (4, 12), (8, 3), (12, 9)):
        t[y0:y0 + 3, x, :3] *= 0.78
    return t


def log_side(base, dark):
    t = _noise_tex(base, 0.10, 2)
    rnd = np.random.default_rng(3)
    for x in range(16):
        if rnd.random() < 0.35:
            t[:, x, :3] = np.array(dark) * (0.9 + 0.2 * rnd.random())
    return t


def birch_side():
    t = _noise_tex(hx('DAD6CA'), 0.06, 4)
    rnd = np.random.default_rng(5)
    for _ in range(9):
        x, y, w = rnd.integers(0, 14), rnd.integers(0, 16), rnd.integers(2, 5)
        t[y, x:x + w, :3] = hx('3A3A36')
    return t


def log_top(ring, center):
    t = np.zeros((16, 16, 4))
    t[..., 3] = 255
    for y in range(16):
        for x in range(16):
            d = max(abs(x - 7.5), abs(y - 7.5))
            t[y, x, :3] = ring if d > 6.5 else (np.array(center) * (0.92 if int(d) % 2 else 1.0))
    return t


def bricks(base, mortar, mossy=False):
    t = _noise_tex(base, 0.10, 6)
    for y in (0, 4, 8, 12):
        t[y, :, :3] = mortar
    for y0 in (0, 4, 8, 12):
        off = 0 if (y0 // 4) % 2 == 0 else 4
        for x in (off, off + 8):
            t[y0:y0 + 4, x % 16, :3] = mortar
    if mossy:
        rnd = np.random.default_rng(7)
        m = rnd.random((16, 16)) < 0.28
        t[m, :3] = hx('5E7A34')
    return t


def leaves(base, flowers=None):
    t = _noise_tex(base, 0.45, 8)
    rnd = np.random.default_rng(9)
    holes = rnd.random((16, 16)) < 0.12
    t[holes, :3] = np.array(base) * 0.45
    if flowers:
        m = rnd.random((16, 16)) < 0.10
        t[m, :3] = flowers
    return t


def glass():
    t = np.zeros((16, 16, 4))
    t[..., :3] = hx('A9D2E0')
    t[..., 3] = 255
    for i in range(16):
        t[i, 0, :3] = t[i, 15, :3] = t[0, i, :3] = t[15, i, :3] = hx('E6F2F6')
    for i in range(3, 8):
        t[i, i + 2, :3] = hx('F4FAFC')
    return t


def grass_top():
    return _noise_tex(hx('6E9E3C'), 0.35, 10)


def grass_side():
    t = _noise_tex(hx('866043'), 0.25, 11)
    t[:4, :, :3] = _noise_tex(hx('6E9E3C'), 0.3, 12)[:4, :, :3]
    return t


def flat(col, var=0.08, seed=0):
    return _noise_tex(hx(col) if isinstance(col, str) else col, var, seed)


TEX = {}


def tex_for(name):
    if name in TEX:
        return TEX[name]
    n = name
    top = side = None
    if n in ('spruce_leaves', 'mangrove_leaves', 'birch_leaves'):
        from estruturas import block_color
        side = top = leaves(np.array(block_color('minecraft:' + n)))
    elif n in ('birch_log',):
        side, top = birch_side(), log_top(hx('DAD6CA'), hx('C8B276'))
    elif n == 'stripped_birch_log':
        side, top = log_side(hx('C8AE72'), hx('B39A60')), log_top(hx('C8AE72'), hx('D6C088'))
    elif n in ('oak_log',):
        side, top = log_side(hx('6B5232'), hx('4A3820')), log_top(hx('6B5232'), hx('B08E58'))
    elif n == 'dark_oak_log':
        side, top = log_side(hx('3E2E1A'), hx('2A1E10')), log_top(hx('3E2E1A'), hx('4E3A22'))
    elif 'birch' in n:
        side = top = planks(hx('C8B67C'))
    elif 'dark_oak' in n:
        side = top = planks(hx('4A3018'))
    elif 'spruce' in n:
        side = top = planks(hx('6E4E2E'))
    elif 'oak' in n and 'leaves' not in n:
        side = top = planks(hx('A88A55'))
    elif n in ('mud_bricks', 'mud_brick_stairs', 'mud_brick_slab', 'mud_brick_wall'):
        side = top = bricks(hx('8A684F'), hx('6A4E3A'))
    elif n.startswith('deepslate_tile') or n == 'deepslate_tiles':
        side = top = bricks(hx('3A3A3C'), hx('262628'))
    elif n == 'deepslate_bricks' or n.startswith('polished_blackstone'):
        side = top = bricks(hx('4A4A4C'), hx('303032'))
    elif 'mangrove' in n and 'root' not in n and 'log' not in n:
        side = top = planks(hx('75362F'))
    elif 'bamboo_block' == n:
        side, top = log_side(hx('7F9136'), hx('5E6E22')), log_top(hx('7F9136'), hx('C2AD50'))
    elif 'bamboo' in n:
        side = top = planks(hx('C2AD50'))
    elif n == 'hay_block':
        side, top = log_side(hx('A68826'), hx('7A6018')), flat('B09030', 0.2, 30)
    elif n.endswith('_wool') or n.endswith('_carpet'):
        from estruturas import block_color
        side = top = flat(block_color('minecraft:' + n), 0.08, 31)
    elif n == 'spruce_log':
        side, top = log_side(hx('3A2510'), hx('2A1A0A')), log_top(hx('3A2510'), hx('735934'))
    elif 'cut_copper' in n or n == 'copper_block':
        from estruturas import block_color
        side = top = bricks(np.array(block_color('minecraft:' + n)), np.array(block_color('minecraft:' + n)) * 0.8)
    elif n == 'mossy_stone_bricks':
        side = top = bricks(hx('7A7A76'), hx('5A5A58'), mossy=True)
    elif n in ('stone_bricks', 'stone_brick_stairs', 'stone_brick_slab'):
        side = top = bricks(hx('7E7E7C'), hx('5C5C5A'))
    elif 'mossy_cobblestone' in n:
        side = top = flat('6E7468', 0.4, 13)
    elif 'cobblestone' in n:
        side = top = flat('7A7A7A', 0.45, 14)
    elif n == 'calcite':
        side = top = flat('E2E3DE', 0.06, 15)
    elif 'flowering_azalea' in n:
        side = top = leaves(hx('64883A'), flowers=hx('D69ACB'))
    elif 'leaves' in n:
        side = top = leaves(hx('5C8C34'))
    elif n == 'glass' or 'pane' in n:
        side = top = glass()
    elif n == 'grass_block':
        top, side = grass_top(), grass_side()
    elif n == 'dirt_path':
        top, side = flat('9A7E4A', 0.18, 16), flat('866043', 0.25, 17)
    elif n in ('moss_block', 'moss_carpet'):
        side = top = flat('5E7A34', 0.3, 18)
    elif n == 'bookshelf':
        side = flat('6E4E2E'); top = planks(hx('A88A55'))
        for y0, c in ((2, '8A2A2A'), (9, '2A4A8A')):
            for x in range(1, 15):
                side[y0:y0 + 5, x, :3] = hx(c) if x % 3 else hx('C8A24A')
    elif n == 'lantern':
        side = top = flat('F2C46A', 0.15, 19)
    elif n == 'water':
        side = top = flat('3A62C8', 0.1, 20)
    else:
        from estruturas import block_color
        side = top = flat(block_color('minecraft:' + n), 0.15, 21)
    TEX[name] = (top, side)
    return TEX[name]


# ------------------------------------------------------------------ formatos
CROSS = ('fern', 'grass', 'tall_grass', 'allium', 'azure_bluet', 'oxeye_daisy', 'lily_of_the_valley', 'cornflower',
         'poppy', 'dandelion', 'sweet_berry_bush', 'dandelion', 'blue_orchid', 'dead_bush', 'wheat', 'carrots', 'potatoes', 'cobweb', 'azalea', 'flowering_azalea', 'large_fern')


def shapes(name, props):
    """Caixas [x0,y0,z0,x1,y1,z1] em unidades de bloco."""
    p = props
    if name.endswith('_stairs'):
        f = p.get('facing', 'north')
        top = (0.5, 1.0) if p.get('half') != 'top' else (0.0, 0.5)
        bot = (0.0, 0.5) if p.get('half') != 'top' else (0.5, 1.0)
        half = {'north': (0, 0, 1, 0.5), 'south': (0, 0.5, 1, 1), 'west': (0, 0, 0.5, 1), 'east': (0.5, 0, 1, 1)}[f]
        return [(0, bot[0], 0, 1, bot[1], 1), (half[0], top[0], half[1], half[2], top[1], half[3])]
    if name.endswith('_slab'):
        return [(0, 0.5, 0, 1, 1, 1)] if p.get('type') == 'top' else [(0, 0, 0, 1, 0.5, 1)]
    if name.endswith('carpet'):
        return [(0, 0, 0, 1, 0.07, 1)]
    if name.endswith('_pane') or name.endswith('_fence') or name == 'iron_bars':
        t = 0.06 if name.endswith('_pane') else 0.12
        boxes = [(0.5 - t, 0, 0.5 - t, 0.5 + t, 1 if name.endswith('_pane') else 1.0, 0.5 + t)]
        if p.get('east') == 'true': boxes.append((0.5, 0.3, 0.5 - t * 0.7, 1, 0.9, 0.5 + t * 0.7))
        if p.get('west') == 'true': boxes.append((0, 0.3, 0.5 - t * 0.7, 0.5, 0.9, 0.5 + t * 0.7))
        if p.get('north') == 'true': boxes.append((0.5 - t * 0.7, 0.3, 0, 0.5 + t * 0.7, 0.9, 0.5))
        if p.get('south') == 'true': boxes.append((0.5 - t * 0.7, 0.3, 0.5, 0.5 + t * 0.7, 0.9, 1))
        if name.endswith('_pane'):
            boxes = [(b[0], 0, b[2], b[3], 1, b[5]) for b in boxes]
        return boxes
    if name.endswith('_trapdoor'):
        if p.get('open') == 'true':
            f = p.get('facing', 'north')
            return [{'south': (0, 0, 0, 1, 1, 0.19), 'north': (0, 0, 0.81, 1, 1, 1),
                     'east': (0, 0, 0, 0.19, 1, 1), 'west': (0.81, 0, 0, 1, 1, 1)}[f]]
        return [(0, 0.81, 0, 1, 1, 1)] if p.get('half') == 'top' else [(0, 0, 0, 1, 0.19, 1)]
    if name.endswith('_door'):
        f = p.get('facing', 'north')
        return [{'north': (0, 0, 0.81, 1, 1, 1), 'south': (0, 0, 0, 1, 1, 0.19),
                 'east': (0, 0, 0, 0.19, 1, 1), 'west': (0.81, 0, 0, 1, 1, 1)}[f]]
    if name in ('lantern', 'soul_lantern'):
        return [(0.31, 0.06, 0.31, 0.69, 0.56, 0.69)]
    if name.endswith('candle') or name == 'end_rod':
        return [(0.44, 0, 0.44, 0.56, 0.6 if name.endswith('candle') else 1.0, 0.56)]
    if name.endswith('_bed'):
        return [(0, 0, 0, 1, 0.56, 1)]
    if name == 'chest' or name == 'barrel' and False:
        return [(0.06, 0, 0.06, 0.94, 0.88, 0.94)]
    if name.startswith('potted_') or name == 'flower_pot':
        return [(0.31, 0, 0.31, 0.69, 0.38, 0.69), (0.4, 0.38, 0.4, 0.6, 0.75, 0.6)]
    if name in CROSS or name.endswith('_sapling'):
        h = 0.9 if name not in ('grass', 'fern') else 0.6
        return [(0.2, 0, 0.45, 0.8, h, 0.55), (0.45, 0, 0.2, 0.55, h, 0.8)]
    if name == 'vine' or name == 'ladder':
        for d, b in (('north', (0, 0, 0, 1, 1, 0.07)), ('south', (0, 0, 0.93, 1, 1, 1)),
                     ('east', (0.93, 0, 0, 1, 1, 1)), ('west', (0, 0, 0, 0.07, 1, 1))):
            if p.get(d) == 'true':
                return [b]
        if name == 'ladder':
            f = p.get('facing', 'north')
            return [{'north': (0, 0, 0.88, 1, 1, 1), 'south': (0, 0, 0, 1, 1, 0.12),
                     'east': (0, 0, 0, 0.12, 1, 1), 'west': (0.88, 0, 0, 1, 1, 1)}[f]]
        return [(0, 0, 0, 1, 1, 0.07)]
    if name in ('lectern', 'crafting_table', 'cartography_table', 'loom', 'barrel', 'composter'):
        return [(0, 0, 0, 1, 0.9 if name == 'lectern' else 1, 1)]
    return [(0, 0, 0, 1, 1, 1)]


FULL_SKIP = ('air', 'cave_air', 'structure_void')


def is_full(name, props):
    s = shapes(name, props)
    return len(s) == 1 and s[0] == (0, 0, 0, 1, 1, 1) and 'leaves' not in name and 'glass' not in name


# ------------------------------------------------------------------ render
def render(blocks, px=18):
    """blocks: {(x,y,z): (nome_com_namespace, props)}"""
    bl = {k: (v[0].split(':')[1], v[1]) for k, v in blocks.items() if v[0].split(':')[1] not in FULL_SKIP}
    if not bl:
        return Image.new('RGBA', (10, 10))
    full = {k for k, (n, p) in bl.items() if is_full(n, p)}
    xs = [k[0] for k in bl]; ys = [k[1] for k in bl]; zs = [k[2] for k in bl]
    cx, cz = (min(xs) + max(xs)) / 2, (min(zs) + max(zs)) / 2
    span = (max(xs) - min(xs) + max(zs) - min(zs) + 2)
    W = int(span * px * 0.9) + 40
    H = int(span * px * 0.5 + (max(ys) - min(ys) + 2) * px) + 40
    img = Image.new('RGBA', (W, H), (0, 0, 0, 0))
    y0 = max(ys)

    def P(x, y, z):
        return (W / 2 + ((x - cx) - (z - cz)) * px * 0.866,
                20 + (y0 + 1 - y) * px + ((x - cx) + (z - cz) + span / 2) * px * 0.5)

    def face(texture, quad_uv_src, corners, shade):
        (u0, v0, u1, v1) = quad_uv_src
        tx = texture[int(v0):max(int(v0) + 1, int(math.ceil(v1))), int(u0):max(int(u0) + 1, int(math.ceil(u1)))]
        th, tw = tx.shape[:2]
        tim = Image.fromarray(np.clip(tx[..., :3] * shade, 0, 255).astype(np.uint8), 'RGB').convert('RGBA')
        O, A, B = np.array(corners[0]), np.array(corners[1]) - np.array(corners[0]), np.array(corners[3]) - np.array(corners[0])
        poly = [tuple(c) for c in corners]
        minx = int(math.floor(min(c[0] for c in poly))); miny = int(math.floor(min(c[1] for c in poly)))
        maxx = int(math.ceil(max(c[0] for c in poly))); maxy = int(math.ceil(max(c[1] for c in poly)))
        bw, bh = max(1, maxx - minx), max(1, maxy - miny)
        M = np.array([[A[0] / tw, B[0] / th], [A[1] / tw, B[1] / th]])
        if abs(np.linalg.det(M)) < 1e-6:
            return
        Mi = np.linalg.inv(M)
        off = np.array([minx, miny]) - O
        a, b = Mi[0]; d, e = Mi[1]
        c0 = a * off[0] + b * off[1]; f0 = d * off[0] + e * off[1]
        warped = tim.transform((bw, bh), Image.AFFINE, (a, b, c0, d, e, f0), resample=Image.NEAREST)
        mask = Image.new('L', (bw, bh), 0)
        ImageDraw.Draw(mask).polygon([(x - minx, y - miny) for x, y in poly], fill=255)
        img.paste(warped, (minx, miny), mask)

    order = sorted(bl, key=lambda k: (k[0] + k[1] + k[2], k[1]))
    for (x, y, z) in order:
        name, props = bl[(x, y, z)]
        top, side = tex_for(name)
        for (a0, b0, c0, a1, b1, c1) in shapes(name, props):
            X0, Y0, Z0, X1, Y1, Z1 = x + a0, y + b0, z + c0, x + a1, y + b1, z + c1
            full_box = (a0, b0, c0, a1, b1, c1) == (0, 0, 0, 1, 1, 1)
            if not (full_box and (x, y + 1, z) in full):
                face(top, (a0 * 16, c0 * 16, a1 * 16, c1 * 16),
                     [P(X0, Y1, Z0), P(X1, Y1, Z0), P(X1, Y1, Z1), P(X0, Y1, Z1)], 1.0)
            if not (full_box and (x, y, z + 1) in full):
                face(side, (a0 * 16, (1 - b1) * 16, a1 * 16, (1 - b0) * 16),
                     [P(X0, Y1, Z1), P(X1, Y1, Z1), P(X1, Y0, Z1), P(X0, Y0, Z1)], 0.80)
            if not (full_box and (x + 1, y, z) in full):
                face(side, (c0 * 16, (1 - b1) * 16, c1 * 16, (1 - b0) * 16),
                     [P(X1, Y1, Z1), P(X1, Y1, Z0), P(X1, Y0, Z0), P(X1, Y0, Z1)], 0.62)
    return img
