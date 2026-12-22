"""
Cidades: um conglomerado das construcoes de cada raca, numa grade 3x3 de lotes
com ruas entre eles, praca central com o Campeao, muralha no estilo da raca e 4 portoes.

Coordenadas: chao da cidade em y=0 (igual ao piso das construcoes), fundacao ate y=-3,
muralha de y=1 para cima.
"""
import random

import estruturas as ES
import casas_racas as CR
import casas_elficas as CE

M = 'povosdomundo:'
CELL, ROAD, RING = 26, 3, 4
W = 2 * RING + 3 * CELL + 2 * ROAD          # 92 blocos de lado

STYLE = {
    'goblin': dict(ground=['coarse_dirt', 'grass_block', 'grass_block', 'podzol'], road='dirt_path', found='dirt',
                   wall='stripped_spruce_log', top='spruce_fence', wall_h=4, post='spruce_fence', lamp='torch',
                   deco=['barrel', 'hay_block', 'composter', 'campfire']),
    'kobold': dict(ground=['stone', 'gravel', 'cobblestone', 'andesite'], road='polished_andesite', found='stone',
                   wall='cobblestone', top='cobblestone_wall', wall_h=4, post='cobblestone_wall', lamp='lantern',
                   deco=['barrel', 'amethyst_cluster', 'iron_ore', 'copper_ore']),
    'lizardfolk': dict(ground=['mud', 'moss_block', 'grass_block', 'muddy_mangrove_roots'], road='mangrove_planks', found='mud',
                       wall='mangrove_log', top='bamboo_fence', wall_h=4, post='mangrove_fence', lamp='lantern',
                       deco=['moss_carpet', 'fern', 'bamboo_block', 'brown_mushroom']),
    'anao': dict(ground=['stone_bricks', 'cobblestone', 'stone_bricks', 'cracked_stone_bricks'], road='polished_deepslate',
                 found='stone', wall='stone_bricks', top='stone_brick_wall', wall_h=6, post='stone_brick_wall', lamp='lantern',
                 deco=['anvil', 'barrel', 'smithing_table', 'blast_furnace']),
    'elfos': dict(ground=['grass_block', 'grass_block', 'moss_block', 'grass_block'], road='dirt_path', found='dirt',
                  wall='azalea_leaves', top='flowering_azalea_leaves', wall_h=3, post='birch_fence', lamp='lantern',
                  deco=['azure_bluet', 'oxeye_daisy', 'lily_of_the_valley', 'flowering_azalea']),
}

# construcao do centro (o palacio) + guardas por raca
CENTRO = {'goblin': 'tenda_xama', 'kobold': 'forja_cristal', 'lizardfolk': 'altar_totem', 'anao': 'salao_rei',
          'elfos': 'salao_conselho'}
GUARDAS = {'goblin': ['goblin_bruto', 'goblin_arqueiro'], 'kobold': ['kobold_lanceiro', 'kobold_batedor'],
           'lizardfolk': ['lizardfolk_escudeiro', 'lizardfolk_lanceiro'], 'anao': ['anao_guerreiro', 'anao_besteiro'],
           'elfos': ['elfo_guardiao', 'elfo_arqueiro']}
CAMPEAO = {'goblin': 'campeao_goblin', 'kobold': 'campeao_kobold', 'lizardfolk': 'campeao_lizardfolk',
           'anao': 'campeao_anao', 'elfos': 'campeao_elfo'}


def predios(race):
    if race == 'elfos':
        return [fn() for fn in CE.ALL + CR.ELFOS_NOVAS]
    return [fn() for fn in CR.POR_RACA[race]]


def cell_origin(i, j):
    return RING + i * (CELL + ROAD), RING + j * (CELL + ROAD)


def props_for(block):
    if block.endswith('_leaves'):
        return dict(persistent='true')
    return {}


def cidade(race, seed):
    st = STYLE[race]
    rnd = random.Random(seed)
    b = ES.Build('cidade')

    # ---------- chao e fundacao ----------
    for x in range(W):
        for z in range(W):
            b.set(x, 0, z, rnd.choice(st['ground']))
            for y in (-1, -2, -3):
                b.set(x, y, z, st['found'])

    # ---------- ruas: anel interno + 2 ruas em cada direcao ----------
    road_lines = [RING + CELL + k for k in range(ROAD)] + [RING + 2 * CELL + ROAD + k for k in range(ROAD)]
    ring = list(range(1, RING)) + list(range(W - RING, W - 1))
    for x in range(1, W - 1):
        for z in range(1, W - 1):
            if x in road_lines or z in road_lines or x in ring or z in ring:
                b.set(x, 0, z, st['road'])

    # ---------- lotes ----------
    pool = predios(race)
    centro = next(p for p in pool if p.name == CENTRO[race])
    outros = [p for p in pool if p is not centro]
    rnd.shuffle(outros)
    lots = [(i, j) for j in range(3) for i in range(3) if (i, j) != (1, 1)]
    plan = {(1, 1): centro}
    for k, lot in enumerate(lots):
        plan[lot] = outros[k % len(outros)]
    for (i, j), p in plan.items():
        xs = [q[0] for q in p.blocks]; zs = [q[2] for q in p.blocks]
        w, d = max(xs) - min(xs) + 1, max(zs) - min(zs) + 1
        cx, cz = cell_origin(i, j)
        ox = cx + (CELL - w) // 2 - min(xs)
        oz = cz + (CELL - d) // 2 - min(zs)
        for (x, y, z), (name, props, nbt) in p.blocks.items():
            if name.endswith(':air') and y <= 0:
                continue
            b.blocks[(x + ox, y, z + oz)] = (name, dict(props), nbt)
        for (x, y, z, eid) in p.entities:
            b.entity(x + ox, y, z + oz, eid)
        # enfeites soltos no lote, fora da construcao
        for _ in range(10):
            x, z = cx + rnd.randrange(CELL), cz + rnd.randrange(CELL)
            if (x, 1, z) not in b.blocks and all((x + dx, 1, z + dz) not in b.blocks for dx in (-1, 0, 1) for dz in (-1, 0, 1)):
                deco = rnd.choice(st['deco'])
                b.set(x, 1, z, deco, **props_for(deco))

    # ---------- postes de luz nos cruzamentos e ao longo das ruas ----------
    lamps = set()
    for a in road_lines[::ROAD]:
        for t in range(RING + 4, W - RING - 4, 9):
            lamps.add((a - 1, t)); lamps.add((t, a - 1))
    for (x, z) in lamps:
        if b.get(x, 0, z) != 'minecraft:' + st['road'] and (x, 1, z) not in b.blocks:
            b.set(x, 1, z, st['post']); b.set(x, 2, z, st['post'])
            b.set(x, 3, z, st['lamp']) if st['lamp'] != 'lantern' else b.set(x, 3, z, 'lantern', hanging='false')

    # ---------- muralha com 4 portoes ----------
    h = st['wall_h']
    gates = {road_lines[1]}   # portao alinhado a rua (centro da primeira rua)
    for t in range(W):
        for (x, z, along) in ((t, 0, t), (t, W - 1, t), (0, t, t), (W - 1, t, t)):
            gate = abs(along - road_lines[1]) <= 1 or abs(along - road_lines[4]) <= 1
            if gate:
                b.set(x, 0, z, st['road'])
                b.set(x, h + 1, z, st['wall'], **props_for(st['wall']))
                continue
            for y in range(1, h + 1):
                b.set(x, y, z, st['wall'], **props_for(st['wall']))
            if t % 2 == 0:
                b.set(x, h + 1, z, st['top'], **props_for(st['top']))
    # torres nos cantos
    for (x, z) in ((0, 0), (W - 1, 0), (0, W - 1), (W - 1, W - 1)):
        for dx in (0, 1, -1):
            for dz in (0, 1, -1):
                xx, zz = x + dx, z + dz
                if 0 <= xx < W and 0 <= zz < W:
                    for y in range(1, h + 4):
                        b.set(xx, y, zz, st['wall'], **props_for(st['wall']))
                    b.set(xx, h + 4, zz, st['top'], **props_for(st['top']))
        b.set(x, h + 5, z, st['post']); b.set(x, h + 6, z, 'lantern', hanging='false')

    # ---------- Campeao, guardas nos portoes e patrulhas ----------
    cx, cz = cell_origin(1, 1)
    b.entity(cx + CELL // 2, 1, road_lines[4], M + CAMPEAO[race])
    g = GUARDAS[race]
    for k, a in enumerate((road_lines[1], road_lines[4])):
        b.entity(a, 1, 2, M + g[k % 2]); b.entity(a, 1, W - 3, M + g[(k + 1) % 2])
        b.entity(2, 1, a, M + g[k % 2]); b.entity(W - 3, 1, a, M + g[(k + 1) % 2])
    for a in (road_lines[1], road_lines[4]):
        for c in (road_lines[1], road_lines[4]):
            b.entity(a, 1, c, M + g[0])
    b.name = f'cidade_{race}'
    return b


def gerar(data_dir):
    out = []
    for k, race in enumerate(STYLE):
        c = cidade(race, 4242 + k)
        size = c.write(f'{data_dir}/structures/{race}/cidade.nbt')
        biomes = CR.BIOMAS.get(race) or ["minecraft:forest", "minecraft:birch_forest", "minecraft:old_growth_birch_forest",
                                         "minecraft:flower_forest", "minecraft:dark_forest"]
        ES.worldgen_race(data_dir, race, [f'{race}/cidade'], biomes, 99123 + k * 7919,
                         structure=f'cidade_{race}', pool=f'{race}/cidade', spacing=64, separation=28,
                         adaptation='beard_box')
        out.append((c, size))
    return out
