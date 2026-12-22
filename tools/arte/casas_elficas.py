"""
Casas elficas detalhadas (somente blocos vanilla 1.20.1).

1. Casa do Artesao   - enxaimel de calcita e toras de betula, telhado de carvalho escuro com musgo,
                       venezianas, floreiras, varanda, lago com vitorias-regias e jardim cercado.
2. Casa da Grande Arvore - arvore gigante com escada em espiral, plataforma com corrimao,
                       cabana em volta do tronco, galhos e copa com lanternas.
3. Torre de Vigia    - base de pedra musgosa, corpo de calcita com pilares, tres andares,
                       varanda no topo e telhado conico com pinaculo.
"""
import math
import random

from estruturas import Build, chest_loot

LEAF = dict(persistent='true', distance='1', waterlogged='false')
ELF = 'povosdomundo:elfo'
LOOT = 'minecraft:chests/village/village_fletcher'
FLORA = [('allium', 2), ('azure_bluet', 3), ('oxeye_daisy', 2), ('lily_of_the_valley', 2), ('cornflower', 2),
         ('grass', 14), ('fern', 6), ('azalea', 1), ('flowering_azalea', 1)]


# ------------------------------------------------------------------ helpers
def stairs(b, x, y, z, mat, facing, half='bottom'):
    b.set(x, y, z, f'{mat}_stairs', facing=facing, half=half, shape='straight', waterlogged='false')


def slab(b, x, y, z, mat, typ='bottom'):
    b.set(x, y, z, f'{mat}_slab', type=typ, waterlogged='false')


def door(b, x, y, z, facing, mat='birch', hinge='left'):
    b.set(x, y, z, f'{mat}_door', half='lower', facing=facing, hinge=hinge, open='false', powered='false')
    b.set(x, y + 1, z, f'{mat}_door', half='upper', facing=facing, hinge=hinge, open='false', powered='false')


def lantern(b, x, y, z, hanging=True):
    b.set(x, y, z, 'lantern', hanging='true' if hanging else 'false', waterlogged='false')


def leaves(b, x, y, z, rnd, flower=0.25):
    if b.get(x, y, z) is None or b.get(x, y, z) == 'minecraft:air':
        b.set(x, y, z, 'flowering_azalea_leaves' if rnd.random() < flower else 'azalea_leaves', **LEAF)


def blob(b, cx, cy, cz, r, rnd, squash=1.0, flower=0.25):
    for x in range(int(cx - r - 1), int(cx + r + 2)):
        for y in range(int(cy - r - 1), int(cy + r + 2)):
            for z in range(int(cz - r - 1), int(cz + r + 2)):
                d = math.sqrt((x - cx) ** 2 + ((y - cy) * squash) ** 2 + (z - cz) ** 2)
                if d <= r + rnd.uniform(-0.35, 0.35) and b.get(x, y, z) is None:
                    leaves(b, x, y, z, rnd, flower)


def ground(b, x0, z0, x1, z1, y=0, round_r=None):
    cx, cz = (x0 + x1) / 2, (z0 + z1) / 2
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            if round_r and math.hypot(x - cx, z - cz) > round_r:
                continue
            if b.get(x, y, z) is None:
                b.set(x, y, z, 'grass_block', snowy='false')


def flora(b, rnd, x0, z0, x1, z1, y=0, density=0.28):
    names, weights = zip(*FLORA)
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            if b.get(x, y, z) == 'minecraft:grass_block' and b.get(x, y + 1, z) is None and rnd.random() < density:
                b.set(x, y + 1, z, rnd.choices(names, weights)[0])


def vines(b, rnd, cells, p=0.35):
    """cells: (x, y, z, lado_preso). Trepadeira solta em parede."""
    for (x, y, z, side) in cells:
        if b.get(x, y, z) is None and rnd.random() < p:
            props = {d: 'false' for d in ('north', 'south', 'east', 'west', 'up')}
            props[side] = 'true'
            b.set(x, y, z, 'vine', **props)
            if rnd.random() < 0.5 and b.get(x, y - 1, z) is None:
                b.set(x, y - 1, z, 'vine', **props)


def gable_roof_x(b, x0, x1, z0, z1, y, rnd, mat='dark_oak', gable='calcite', moss=0.18, keep=('minecraft:oak_log',)):
    """Telhado de duas aguas com cumeeira no eixo x, beiral de 1 bloco e musgo/folhas."""
    k = 0
    while True:
        zs, zn, yy = z1 + 1 - k, z0 - 1 + k, y + k
        if zs < zn:
            break
        if zs == zn:
            for x in range(x0 - 1, x1 + 2):
                if b.get(x, yy, zs) not in keep:
                    slab(b, x, yy, zs, mat)
            break
        for x in range(x0 - 1, x1 + 2):
            if b.get(x, yy, zs) not in keep:
                stairs(b, x, yy, zs, mat, 'north')
            if b.get(x, yy, zn) not in keep:
                stairs(b, x, yy, zn, mat, 'south')
            for zz in (zs, zn):
                if rnd.random() < moss and k > 0:
                    b.set(x, yy + 1, zz, 'moss_carpet')
        for z in range(zn + 1, zs):
            for xg in (x0, x1):
                if b.get(xg, yy, z) not in keep:
                    b.set(xg, yy, z, gable)
            for x in range(x0 + 1, x1):
                if b.get(x, yy, z) is None:
                    b.set(x, yy, z, 'air')
        k += 1
    return y + k


def window_pane(b, x, y, z, h=2):
    for dy in range(h):
        b.set(x, y + dy, z, 'glass_pane')


def shutters(b, x, y, z, out, h=2, mat='spruce'):
    """Venezianas abertas dos dois lados de uma janela; 'out' = direcao para fora da parede."""
    dx, dz = {'north': (0, -1), 'south': (0, 1), 'east': (1, 0), 'west': (-1, 0)}[out]
    side = [(1, 0), (-1, 0)] if dz else [(0, 1), (0, -1)]
    for sx, sz in side:
        for dy in range(h):
            b.set(x + sx + dx, y + dy, z + sz + dz, f'{mat}_trapdoor', facing=out, half='bottom', open='true',
                  powered='false', waterlogged='false')


# ================================================================== 1. Casa do Artesao
def casa_artesao():
    rnd = random.Random(11)
    b = Build('casa_1')
    X0, X1, Z0, Z1 = 0, 10, 0, 8
    # terreno e fundacao
    for x in range(X0, X1 + 1):
        for z in range(Z0, Z1 + 1):
            b.set(x, 0, z, 'mossy_stone_bricks' if rnd.random() < 0.35 else 'stone_bricks')
            edge = x in (X0, X1) or z in (Z0, Z1)
            b.set(x, 1, z, ('mossy_stone_bricks' if rnd.random() < 0.3 else 'stone_bricks') if edge else 'birch_planks')
    # paredes em enxaimel
    posts = {(X0, Z0), (X1, Z0), (X0, Z1), (X1, Z1), (4, Z0), (6, Z0), (X0, 4), (X1, 4), (5, Z1)}
    for y in range(2, 6):
        for x in range(X0, X1 + 1):
            for z in range(Z0, Z1 + 1):
                edge = x in (X0, X1) or z in (Z0, Z1)
                if not edge:
                    b.set(x, y, z, 'air')
                elif (x, z) in posts:
                    b.set(x, y, z, 'stripped_birch_log', axis='y')
                else:
                    b.set(x, y, z, 'birch_planks' if y == 2 else 'calcite')
    for x in range(X0, X1 + 1):
        for z in (Z0, Z1):
            b.set(x, 6, z, 'stripped_birch_log', axis='x')
    for z in range(Z0 + 1, Z1):
        for x in (X0, X1):
            b.set(x, 6, z, 'stripped_birch_log', axis='z')
    for x in range(X0 + 1, X1):
        for z in range(Z0 + 1, Z1):
            b.set(x, 6, z, 'air')
    # janelas com venezianas
    for (x, z, out) in ((2, Z0, 'north'), (8, Z0, 'north'), (2, Z1, 'south'), (8, Z1, 'south'),
                        (X0, 2, 'west'), (X0, 6, 'west'), (X1, 2, 'east'), (X1, 6, 'east')):
        window_pane(b, x, 3, z)
        shutters(b, x, 3, z, out)
    for x in (2, 8):                                   # floreiras
        slab(b, x, 2, Z0 - 1, 'birch', 'top')
        b.set(x, 3, Z0 - 1, rnd.choice(['potted_azure_bluet', 'potted_allium', 'potted_lily_of_the_valley']))
    door(b, 5, 2, Z0, 'north')
    gable_roof_x(b, X0, X1, Z0, Z1, 7, rnd)
    b.set(X0, 9, 4, 'glass_pane'); b.set(X1, 9, 4, 'glass_pane')
    for x in (3, 7):
        lantern(b, x, 11, 4)
    # varanda
    stairs(b, 5, 1, Z0 - 1, 'birch', 'south')
    stairs(b, 5, 0, Z0 - 2, 'stone_brick', 'south')
    for x in (3, 7):
        b.set(x, 1, Z0 - 2, 'birch_fence'); b.set(x, 2, Z0 - 2, 'birch_fence')
        lantern(b, x, 3, Z0 - 2, hanging=False)
    # interior
    b.fill(2, 2, 2, 8, 2, 6, 'green_carpet')
    b.set(1, 2, 6, 'green_bed', part='foot', facing='south', occupied='false')
    b.set(1, 2, 7, 'green_bed', part='head', facing='south', occupied='false')
    for x in (3, 4, 6, 7):
        for y in (2, 3):
            b.set(x, y, Z1 - 1, 'bookshelf')
    b.set(5, 2, Z1 - 1, 'lectern', facing='north', has_book='false', powered='false')
    b.set(9, 2, 7, 'crafting_table'); b.set(9, 2, 6, 'loom', facing='west')
    b.set(9, 2, 1, 'barrel', facing='up', open='false')
    b.set(1, 2, 1, 'chest', nbt=chest_loot(LOOT), facing='east', type='single', waterlogged='false')
    slab(b, 6, 2, 4, 'birch', 'top'); b.set(6, 3, 4, 'candle', candles='3', lit='true', waterlogged='false')
    stairs(b, 5, 2, 4, 'birch', 'west'); stairs(b, 7, 2, 4, 'birch', 'east')
    b.set(9, 3, 1, 'potted_fern'); b.set(1, 3, 1, 'potted_azure_bluet')
    lantern(b, 5, 5, 4)
    b.entity(4, 2, 3, ELF); b.entity(7, 2, 5, ELF)
    # jardim
    ground(b, -4, -5, 14, 13)
    for z in range(-5, Z0 - 2):
        b.set(5, 0, z, 'dirt_path'); b.set(4 + (z % 2), 0, z, 'dirt_path')
    for (x, z) in ((-2, 10), (-1, 10), (-2, 11), (-1, 11), (-3, 11), (-2, 12), (-1, 12), (0, 11)):
        b.set(x, 0, z, 'water', level='0')
    for (x, z) in ((-2, 11), (-1, 12)):
        b.set(x, 1, z, 'lily_pad')
    for x in range(11, 15):
        b.set(x, 1, 13, 'birch_fence')
    for z in range(9, 14):
        b.set(14, 1, z, 'birch_fence')
    b.set(11, 1, 9, 'birch_fence'); b.set(11, 1, 10, 'birch_fence_gate', facing='west', open='false', in_wall='false', powered='false')
    for (x, z) in ((12, 10), (12, 11), (13, 11), (13, 12)):
        b.set(x, 1, z, 'sweet_berry_bush', age='3')
    for y in range(1, 6):                                # betula do jardim
        b.set(12, y, -3, 'birch_log', axis='y')
    blob(b, 12, 6, -3, 2.3, rnd, flower=0.1)
    flora(b, rnd, -4, -5, 14, 13)
    cells = [(x, y, Z0 - 1, 'south') for x in (X0 + 1, X1 - 1, 3, 7) for y in (4, 5)] + \
            [(X0 - 1, y, z, 'east') for z in (1, 3, 5, 7) for y in (3, 4, 5)] + \
            [(X1 + 1, y, z, 'west') for z in (1, 3, 5, 7) for y in (3, 4, 5)]
    vines(b, rnd, cells, 0.4)
    return b


# ================================================================== 2. Casa da Grande Arvore
def casa_arvore():
    rnd = random.Random(22)
    b = Build('casa_2')
    T0, T1 = 2, 4            # tronco 3x3
    TOP = 27
    for y in range(0, TOP):
        for x in range(T0, T1 + 1):
            for z in range(T0, T1 + 1):
                b.set(x, y, z, 'oak_log', axis='y')
    for (x, z, ax) in ((1, 3, 'x'), (0, 3, 'x'), (5, 3, 'x'), (6, 3, 'x'), (3, 1, 'z'), (3, 0, 'z'), (3, 5, 'z'), (3, 6, 'z'),
                       (1, 1, 'y'), (5, 5, 'y'), (1, 5, 'y'), (5, 1, 'y')):
        b.set(x, 1 if ax == 'y' else 0, z, 'oak_log', axis=ax)              # raizes
    b.set(7, 0, 3, 'oak_log', axis='x'); b.set(3, 0, 7, 'oak_log', axis='z')
    # escada em espiral
    ring = [(x, 1) for x in range(1, 6)] + [(5, z) for z in range(2, 6)] + [(x, 5) for x in range(4, 0, -1)] + \
           [(1, z) for z in range(4, 1, -1)]
    PLAT = 12
    step, y = 0, 1
    path = []
    while y < PLAT:
        x, z = ring[step % len(ring)]
        nx, nz = ring[(step + 1) % len(ring)]
        facing = 'east' if nx > x else 'west' if nx < x else 'south' if nz > z else 'north'
        if b.get(x, y, z) in (None, 'minecraft:oak_log') and not (T0 <= x <= T1 and T0 <= z <= T1):
            stairs(b, x, y, z, 'birch', facing)
            path.append((x, y, z))
            if step % 4 == 0:
                lantern(b, x, y - 1, z) if y > 2 else None
        step += 1
        y += 1
    # plataforma
    C = 3
    for x in range(C - 7, C + 8):
        for z in range(C - 7, C + 8):
            d = math.hypot(x - C, z - C)
            if d <= 6.6 and b.get(x, PLAT, z) is None:
                if d >= 6.0:
                    b.set(x, PLAT, z, 'stripped_birch_log', axis='y')
                    b.set(x, PLAT + 1, z, 'birch_fence')
                else:
                    b.set(x, PLAT, z, 'birch_planks')
    for (x, z) in ((C - 6, C), (C + 6, C), (C, C - 6), (C, C + 6), (C - 4, C - 4), (C + 4, C + 4), (C - 4, C + 4), (C + 4, C - 4)):
        lantern(b, x, PLAT - 1, z)
    # cabana em volta do tronco
    X0, X1, Z0, Z1 = -1, 7, -1, 7
    for yy in range(PLAT + 1, PLAT + 5):
        for x in range(X0, X1 + 1):
            for z in range(Z0, Z1 + 1):
                if T0 <= x <= T1 and T0 <= z <= T1:
                    continue
                edge = x in (X0, X1) or z in (Z0, Z1)
                corner = x in (X0, X1) and z in (Z0, Z1)
                if edge and (corner or x == C or z == C):
                    b.set(x, yy, z, 'stripped_birch_log', axis='y')
                elif edge:
                    b.set(x, yy, z, 'birch_planks' if yy == PLAT + 1 else 'calcite')
                else:
                    b.set(x, yy, z, 'air')
    for (x, z) in ((1, Z0), (5, Z0), (X0, 1), (X0, 5), (X1, 1), (X1, 5), (1, Z1), (5, Z1)):
        window_pane(b, x, PLAT + 2, z)
    door(b, C, PLAT + 1, Z0, 'north')
    for x in range(X0, X1 + 1):
        for z in range(Z0, Z1 + 1):
            if not (T0 <= x <= T1 and T0 <= z <= T1):
                b.set(x, PLAT, z, 'birch_planks')
    for (x, y, z) in path[-2:]:                       # abertura da escada no piso
        for dy in (1, 2):
            if b.get(x, y + dy, z) == 'minecraft:birch_planks':
                b.set(x, y + dy, z, 'air')
    gable_roof_x(b, X0, X1, Z0, Z1, PLAT + 5, rnd, moss=0.25)
    b.set(0, PLAT + 1, 5, 'green_bed', part='foot', facing='south', occupied='false')
    b.set(0, PLAT + 1, 6, 'green_bed', part='head', facing='south', occupied='false')
    b.set(6, PLAT + 1, 6, 'chest', nbt=chest_loot(LOOT), facing='west', type='single', waterlogged='false')
    b.set(6, PLAT + 1, 0, 'barrel', facing='up', open='false')
    b.set(0, PLAT + 1, 0, 'cartography_table')
    b.set(6, PLAT + 1, 5, 'potted_lily_of_the_valley')
    lantern(b, 1, PLAT + 4, 1); lantern(b, 5, PLAT + 4, 5)
    b.entity(1, PLAT + 1, 3, ELF)
    # galhos e copa
    for (dx, dz, ax) in ((1, 0, 'x'), (-1, 0, 'x'), (0, 1, 'z'), (0, -1, 'z')):
        for i in range(2, 8):
            yb = PLAT + 11 + (i // 3)
            b.set(C + dx * i, yb, C + dz * i, 'oak_log', axis=ax)
        blob(b, C + dx * 8, PLAT + 14, C + dz * 8, 2.8, rnd, squash=1.3)
        lantern(b, C + dx * 6, PLAT + 12, C + dz * 6)
    blob(b, C, TOP, C, 5.4, rnd, squash=1.4)
    blob(b, C, PLAT + 12, C, 3.2, rnd, squash=1.6)
    # chao
    ground(b, -6, -6, 12, 12, round_r=9.5)
    for (x, z) in ((-3, 8), (-4, 8), (-3, 9), (9, -2), (10, -2), (9, -1)):
        b.set(x, 1, z, 'mossy_cobblestone')
    flora(b, rnd, -6, -6, 12, 12, density=0.3)
    return b


# ================================================================== 3. Torre de Vigia
def torre_vigia():
    rnd = random.Random(33)
    b = Build('casa_3')
    C, R = 4, 4.3
    FLOORS = (1, 7, 13)
    TOPY = 19

    def d(x, z):
        return math.hypot(x - C, z - C)
    pillars = {(C + 4, C), (C - 4, C), (C, C + 4), (C, C - 4), (C + 3, C + 3), (C - 3, C - 3), (C + 3, C - 3), (C - 3, C + 3)}
    for y in range(0, TOPY):
        for x in range(C - 5, C + 6):
            for z in range(C - 5, C + 6):
                r = d(x, z)
                if r > R:
                    continue
                wall = r > R - 1.0
                if y in FLOORS or y == 0:
                    b.set(x, y, z, ('mossy_stone_bricks' if rnd.random() < 0.4 else 'stone_bricks') if y <= 1 else 'birch_planks')
                elif wall:
                    if (x, z) in pillars and y > 6:
                        b.set(x, y, z, 'stripped_birch_log', axis='y')
                    elif y <= 6:
                        b.set(x, y, z, 'mossy_stone_bricks' if rnd.random() < 0.45 else ('cobblestone' if rnd.random() < 0.3 else 'stone_bricks'))
                    else:
                        b.set(x, y, z, 'calcite')
                else:
                    b.set(x, y, z, 'air')
    for y in (6, 12):
        for x in range(C - 5, C + 6):
            for z in range(C - 5, C + 6):
                if R - 1.0 < d(x, z) <= R:
                    b.set(x, y, z, 'stripped_birch_log', axis='x' if abs(x - C) < abs(z - C) else 'z')
    for (x, y, z) in ((C, 3, C + 4), (C + 4, 3, C), (C - 4, 3, C), (C, 9, C - 4), (C + 4, 9, C), (C - 4, 9, C), (C, 9, C + 4),
                      (C, 15, C - 4), (C + 4, 15, C), (C - 4, 15, C), (C, 15, C + 4)):
        window_pane(b, x, y, z)
    door(b, C, 2, C - 4, 'north')
    stairs(b, C, 1, C - 5, 'stone_brick', 'south')
    for y in range(2, TOPY):
        if b.get(C + 2, y, C + 2) in (None, 'minecraft:air', 'minecraft:birch_planks'):
            b.set(C + 2, y, C + 2, 'ladder', facing='west', waterlogged='false')
    b.set(C + 3, 2, C + 2, 'stone_bricks')
    # varanda
    for x in range(C - 6, C + 7):
        for z in range(C - 6, C + 7):
            r = d(x, z)
            if r <= 5.9 and b.get(x, TOPY, z) is None:
                b.set(x, TOPY, z, 'birch_planks')
            if 5.2 < r <= 5.9:
                b.set(x, TOPY + 1, z, 'birch_fence')
    for x in range(C - 4, C + 5):
        for z in range(C - 4, C + 5):
            if d(x, z) <= R:
                b.set(x, TOPY, z, 'birch_planks')
    b.set(C + 2, TOPY, C + 2, 'birch_trapdoor', facing='west', half='bottom', open='true', powered='false', waterlogged='false')
    for (x, z) in ((C - 3, C - 3), (C + 3, C + 3), (C - 3, C + 3)):
        for yy in range(TOPY + 1, TOPY + 4):
            b.set(x, yy, z, 'birch_fence')
    # telhado conico
    ry = TOPY + 4
    rr = 5.4
    while rr > 0.6:
        for x in range(C - 7, C + 8):
            for z in range(C - 7, C + 8):
                r = d(x, z)
                if r <= rr and b.get(x, ry, z) is None:
                    if r > rr - 1.0:
                        dx, dz = C - x, C - z
                        facing = ('east' if dx > 0 else 'west') if abs(dx) >= abs(dz) else ('south' if dz > 0 else 'north')
                        stairs(b, x, ry, z, 'dark_oak', facing)
                        if rnd.random() < 0.15:
                            b.set(x, ry + 1, z, 'moss_carpet')
                    else:
                        b.set(x, ry, z, 'dark_oak_planks')
        rr -= 0.9
        ry += 1
    for yy in range(ry, ry + 3):
        b.set(C, yy, C, 'stripped_birch_log', axis='y')
    b.set(C, ry + 3, C, 'end_rod', facing='up')
    lantern(b, C - 2, TOPY + 3, C - 2); lantern(b, C + 2, TOPY + 3, C - 2)
    # interior
    b.set(C - 2, 2, C + 1, 'cartography_table'); b.set(C - 2, 2, C - 1, 'chest', nbt=chest_loot(LOOT), facing='east', type='single', waterlogged='false')
    b.set(C - 1, 2, C - 2, 'barrel', facing='up', open='false'); b.set(C + 1, 2, C + 2, 'potted_fern')
    lantern(b, C, 6 - 1, C)
    b.set(C - 2, 8, C, 'green_bed', part='foot', facing='south', occupied='false')
    b.set(C - 2, 8, C + 1, 'green_bed', part='head', facing='south', occupied='false')
    b.set(C + 1, 8, C - 2, 'bookshelf'); b.set(C, 8, C - 2, 'bookshelf'); b.set(C - 1, 8, C - 2, 'bookshelf')
    b.set(C + 2, 8, C - 1, 'loom', facing='west')
    lantern(b, C, 11, C)
    b.set(C, 14, C - 2, 'lectern', facing='south', has_book='false', powered='false')
    b.set(C - 2, 14, C + 1, 'crafting_table'); b.set(C + 1, 14, C - 2, 'potted_azure_bluet')
    lantern(b, C, 17, C)
    b.entity(C - 1, 2, C, ELF); b.entity(C, TOPY + 1, C - 3, ELF)
    # entorno
    ground(b, -5, -6, 13, 13, round_r=9.8)
    for z in range(-6, C - 5):
        b.set(C, 0, z, 'dirt_path')
    for (x, z) in ((C - 3, C - 6), (C + 3, C - 6)):
        b.set(x, 1, z, 'birch_fence'); b.set(x, 2, z, 'birch_fence'); lantern(b, x, 3, z, hanging=False)
    for (x, z) in ((C - 6, C + 1), (C - 6, C + 2), (C + 6, C - 1)):
        stairs(b, x, 1, z, 'birch', 'east' if x < C else 'west')
    for (x, z) in ((C + 6, C + 4), (C + 7, C + 4), (C + 6, C + 5)):
        b.set(x, 1, z, 'mossy_cobblestone')
    for (cx, cz) in ((C - 6, C - 5), (C + 7, C + 7)):
        blob(b, cx, 1.5, cz, 1.6, rnd, flower=0.35)
    flora(b, rnd, -5, -6, 13, 13, density=0.3)
    cells = [(x, y, z, side) for y in range(2, TOPY) for (x, z, side) in
             ((C - 5, C + 1, 'east'), (C + 5, C - 1, 'west'), (C + 1, C + 5, 'north'), (C - 2, C + 5, 'north'),
              (C + 5, C + 2, 'west'), (C - 5, C - 2, 'east'))]
    vines(b, rnd, cells, 0.33)
    return b


ALL = [casa_artesao, casa_arvore, torre_vigia]
