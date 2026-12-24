"""
Acampamento dos orcs: aberto, sem muralha. Arena de duelo no meio, 6 tendas grandes em volta, forja, totem,
cercado de javalis de guerra, gaiolas de presos e a barraca de um mercador de fora.

As tendas olham para a arena e as trilhas de terra batida ligam cada porta a ela. A beirada se desmancha no terreno.
Coordenadas iguais as de cidades.py: chao em y=0, uma camada de fundacao em y=-1.
"""
import math
import random

import casas_racas as CR
import cidades as CI
import estruturas as ES
from baus import loot
from casas_racas import barrel, bed, campfire, candle, chest, pillar, skull, wpick
from cidades import M, bloco, curto

LADO = 92
RAIO = 41
ALTURA_LIVRE = 9
CHAO = [('coarse_dirt', 5), ('packed_mud', 3), ('grass_block', 2), ('rooted_dirt', 2)]
TRILHA = [('dirt_path', 5), ('packed_mud', 2)]
ESTILO = dict(wood='dark_oak', la='red', anel='packed_mud', pedra='cobblestone')
BIOMAS = ["minecraft:savanna", "minecraft:savanna_plateau", "minecraft:badlands", "minecraft:wooded_badlands"]


# ================================================================== pecas (frente = z menor, centro em 0,0)
def lanterna(b, x, y, z, pendurada=True):
    b.set(x, y, z, 'lantern', hanging='true' if pendurada else 'false', waterlogged='false')


def estandarte(b, x, z, alto=4, cor='red'):
    """Mastro com cranio no topo e um pano pendurado."""
    pillar(b, x, 1, alto, z, 'dark_oak_fence')
    skull(b, x, alto + 1, z, 8)
    b.set(x, alto, z - 1, f'{cor}_wall_banner', facing='north')


def tenda(nome, r, couro, faixa, alto=3):
    """Tenda redonda de couro: parede reta, cone por cima, fumaceiro aberto e mastros cruzados no topo."""
    rnd = random.Random(sum(map(ord, nome)))
    b = ES.Build(nome)
    for x in range(-r - 1, r + 2):
        for z in range(-r - 1, r + 2):
            d = math.hypot(x, z)
            if d <= r + 0.4:
                bloco(b, x, 0, z, wpick(rnd, [('packed_mud', 3), ('dark_oak_planks', 2), ('coarse_dirt', 1)]))
            for y in range(1, alto + 1):
                if d <= r - 0.6:
                    b.set(x, y, z, 'air')
                elif d <= r + 0.4:
                    a = round(math.degrees(math.atan2(z, x)) / 45) * 45
                    poste = abs(math.degrees(math.atan2(z, x)) - a) < 28 / r
                    bloco(b, x, y, z, 'stripped_dark_oak_log' if poste else (faixa if y == alto else couro))
    y, q = alto + 1, r + 0.2
    while q > 1.2:
        q -= 0.85 if q > r - 1.5 else 0.7
        for x in range(-r - 1, r + 2):
            for z in range(-r - 1, r + 2):
                d = math.hypot(x, z)
                if q - 0.95 < d <= q + 0.6:
                    a = math.atan2(z, x) * 8 / math.tau
                    b.set(x, y, z, faixa if abs(a - round(a)) < 0.10 + 0.25 / max(d, 1) and d > 1 else couro)
                elif d <= q - 0.95:
                    b.set(x, y, z, 'air')
        y += 1
    b.set(0, y - 1, 0, 'air')
    for i, j in ((1, 0), (-1, 0), (0, 1), (0, -1)):
        pillar_mastro = [(i, y - 1, j), (i * 2, y, j * 2), (i * 2, y + 1, j * 2)]
        for p in pillar_mastro:
            b.set(*p, 'dark_oak_fence')
    # entrada com presas e pele aberta
    for x in (-1, 0, 1):
        for z in range(-r - 1, -r + 2):
            for k in (1, 2, 3):
                b.set(x, k, z, 'air')
        bloco(b, x, 0, -r - 1, 'packed_mud')
    for x in (-2, 2):
        for k in (1, 2, 3):
            bloco(b, x, k, -r, 'bone_block')
        b.set(x, 4, -r, 'dark_oak_fence')
    for x in (-1, 0, 1):
        b.set(x, 4, -r, 'dark_oak_slab', type='bottom', waterlogged='false')
    skull(b, 0, 5, -r, 8)
    lanterna(b, -1, 3, -r + 2)
    b.set(-1, 4, -r + 2, 'stripped_dark_oak_log', axis='x')
    b.porta = (0, -r - 2)
    return b, rnd


def fogo(b):
    """Fogueira de pedra no meio da tenda; o fumaceiro fica em cima."""
    b.set(0, 0, 0, 'cobblestone')
    campfire(b, 0, 1, 0)


def tapete(b, x0, z0, x1, z1, cor):
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            b.set(x, 1, z, cor + '_carpet')


def tenda_chefe():
    b, _ = tenda('tenda_chefe', 7, 'brown_wool', 'red_wool', alto=4)
    fogo(b)
    tapete(b, -1, -5, 1, -2, 'red'); tapete(b, -1, 2, 1, 3, 'red')
    for x in range(-2, 3):                                # tablado e trono de ossos
        for z in (4, 5):
            b.set(x, 1, z, 'dark_oak_slab', type='bottom', waterlogged='false')
    b.set(0, 1, 5, 'dark_oak_stairs', facing='south', half='bottom', shape='straight', waterlogged='false')
    for x in (-1, 1):
        for y in (1, 2, 3):
            bloco(b, x, y, 5, 'bone_block')
        skull(b, x, 4, 5, 8)
    for z in (-1, 1):
        chest(b, 5, 1, z, loot('orc_forja'), 'west'); barrel(b, -5, 1, z)
    b.set(5, 1, 0, 'chiseled_red_sandstone'); b.set(-5, 1, 0, 'cartography_table')
    bed(b, -4, 1, 3, 'red', 'north'); candle(b, 5, 2, 0, 'red')
    b.entity(3, 1, 2, M + 'orc_guerreiro'); b.entity(-3, 1, -2, M + 'orc')
    return b


def tenda_guerreiros():
    b, _ = tenda('tenda_guerreiros', 6, 'brown_wool', 'orange_wool')
    fogo(b)
    for x, z, f in ((-4, 1, 'north'), (-2, 4, 'west'), (4, 1, 'north'), (2, 4, 'east')):
        bed(b, x, 1, z, 'brown', f)
    b.set(4, 1, -3, 'grindstone', face='floor', facing='west'); barrel(b, -4, 1, -2)
    b.set(-4, 1, -3, 'smithing_table'); chest(b, 0, 1, 5, loot('orc_tenda'))
    b.entity(2, 1, 0, M + 'orc_guerreiro'); b.entity(-2, 1, 1, M + 'orc_berserker')
    return b


def tenda_xama():
    b, _ = tenda('tenda_xama_orc', 6, 'black_wool', 'cyan_wool')
    b.set(0, 0, 0, 'soul_soil'); b.set(0, 1, 0, 'soul_campfire', facing='north', lit='true', signal_fire='false', waterlogged='false')
    for x, z in ((-3, 3), (3, 3), (0, 5)):
        bloco(b, x, 1, z, 'bone_block'); skull(b, x, 2, z, 8)
    b.set(-4, 1, 0, 'brewing_stand', has_bottle_0='false', has_bottle_1='false', has_bottle_2='false')
    b.set(4, 1, 0, 'water_cauldron', level='3'); chest(b, 4, 1, 2, loot('orc_xama'), 'west')
    candle(b, -4, 1, 2, 'cyan'); candle(b, 2, 1, 4, 'cyan'); bed(b, -3, 1, -3, 'cyan', 'south')
    b.entity(1, 1, 2, M + 'orc_xama')
    return b


def tenda_cacadores():
    b, _ = tenda('tenda_cacadores', 5, 'white_terracotta', 'brown_wool')
    fogo(b)
    b.set(-3, 1, 2, 'target'); b.set(3, 1, 2, 'fletching_table'); barrel(b, 3, 1, 1)
    bed(b, 1, 1, 4, 'orange', 'west'); chest(b, 3, 1, -2, loot('orc_tenda'), 'west')
    for x in (-4, 4):                                     # couros secando do lado de fora
        for z in (-7, -5):
            for y in (1, 2):
                b.set(x + (3 if x > 0 else -3), y, z, 'dark_oak_fence')
            bloco(b, x + (3 if x > 0 else -3), 0, z, 'coarse_dirt')
        for y in (1, 2):
            b.set(x + (3 if x > 0 else -3), y, -6, 'brown_wool' if y == 2 else 'white_wool')
        bloco(b, x + (3 if x > 0 else -3), 0, -6, 'coarse_dirt')
    b.entity(-2, 1, 0, M + 'orc_cacador'); b.entity(1, 1, -2, M + 'orc')
    return b


def tenda_familia():
    b, _ = tenda('tenda_familia', 5, 'orange_terracotta', 'brown_wool')
    fogo(b)
    bed(b, -3, 1, 1, 'red', 'north'); bed(b, 3, 1, 1, 'brown', 'north'); bed(b, 0, 1, 3, 'orange', 'south')
    b.set(-2, 1, 3, 'crafting_table'); b.set(2, 1, 3, 'smoker', facing='north', lit='false'); barrel(b, 3, 1, -2)
    b.entity(1, 1, 2, M + 'orc'); b.entity(-1, 1, -2, M + 'orc')
    return b


def tenda_despensa():
    b, _ = tenda('tenda_despensa', 5, 'brown_wool', 'yellow_wool')
    for x, z, h in ((-3, 1, 2), (-3, 2, 1), (-2, 3, 2), (3, 1, 1), (2, 3, 2)):
        for y in range(1, h + 1):
            barrel(b, x, y, z)
    for x, z in ((3, 2), (0, 4), (1, 4), (0, 3)):
        b.set(x, 1, z, 'hay_block', axis='y')
    chest(b, -1, 1, 4, loot('orc_tenda')); b.set(3, 1, -2, 'dried_kelp_block'); b.set(-3, 1, -2, 'pumpkin')
    lanterna(b, 0, 4, 0); b.set(0, 5, 0, 'dark_oak_fence')
    b.entity(0, 1, 0, M + 'orc')
    return b


def forja():
    """Forja aberta: braseiro com chamine, bigorna, tina e telhado de tabuas sobre troncos."""
    b = ES.Build('forja_orc')
    rnd = random.Random(61)
    for x in range(-5, 6):
        for z in range(-4, 5):
            bloco(b, x, 0, z, wpick(rnd, [('cobblestone', 4), ('gravel', 2), ('blackstone', 2), ('coarse_dirt', 1)]))
            for y in (1, 2, 3, 4):
                b.set(x, y, z, 'air')
    for x in (-5, 0, 5):
        for z in (-4, 4):
            if x == 0 and z == -4:
                continue
            pillar(b, x, 1, 4, z, 'stripped_dark_oak_log')
    for x in range(-6, 7):                                # telhado de duas aguas
        for z in range(-5, 6):
            k = abs(z)
            y = 5 + (5 - k) // 2
            b.set(x, y, z, 'dark_oak_slab', type='top' if (5 - k) % 2 else 'bottom', waterlogged='false')
    for x in range(-1, 4):                                # braseiro
        for z in (2, 3):
            bloco(b, x, 1, z, 'blackstone' if rnd.random() < .5 else 'cobblestone')
    for x in (0, 1, 2):
        b.set(x, 1, 2, 'lava_cauldron') if x == 1 else b.set(x, 1, 2, 'magma_block')
        b.set(x, 2, 3, 'cobblestone'); b.set(x, 3, 3, 'cobblestone')
    b.set(1, 2, 3, 'blast_furnace', facing='north', lit='true')
    for y in range(4, 10):
        for x, z in ((0, 3), (2, 3), (1, 4), (1, 2)):
            if y < 5 and z == 2:
                continue
            bloco(b, x, y, z, wpick(rnd, [('cobblestone', 3), ('blackstone', 1)]))
        b.set(1, y, 3, 'air')
    b.set(1, 9, 3, 'campfire', facing='north', lit='true', signal_fire='true', waterlogged='false')
    b.set(-1, 1, -1, 'anvil', facing='east'); b.set(3, 1, -1, 'smithing_table'); b.set(-3, 1, -2, 'grindstone', face='floor', facing='north')
    b.set(4, 1, 1, 'water_cauldron', level='3'); barrel(b, -4, 1, 2); barrel(b, -4, 2, 2); barrel(b, -4, 1, 3)
    chest(b, -3, 1, 3, loot('orc_forja')); b.set(-2, 1, 3, 'coal_block'); b.set(4, 1, 3, 'raw_iron_block'); b.set(4, 2, 3, 'raw_iron_block'); b.set(3, 1, 3, 'raw_iron_block')
    lanterna(b, -3, 4, 0); lanterna(b, 3, 4, -2)
    for x, z in ((-3, 0), (3, -2)):
        b.set(x, 5, z, 'dark_oak_planks'); b.set(x, 6, z, 'dark_oak_planks')
    b.entity(1, 1, 0, M + 'orc'); b.entity(-3, 1, 0, M + 'orc_guerreiro')
    b.porta = (0, -6)
    return b


def totem():
    """Totem de 11 blocos: tres rostos empilhados, asas e chifres."""
    b = ES.Build('totem_orc')
    for x in range(-3, 4):
        for z in range(-3, 4):
            if math.hypot(x, z) <= 3.4:
                bloco(b, x, 0, z, 'packed_mud' if math.hypot(x, z) > 2 else 'cobblestone')
    for x in (-1, 0, 1):
        for z in (-1, 0, 1):
            bloco(b, x, 1, z, 'cobblestone')
    corpo = ['stripped_dark_oak_log', 'red_terracotta', 'stripped_acacia_log', 'bone_block', 'stripped_dark_oak_log', 'orange_terracotta',
             'stripped_acacia_log', 'bone_block', 'stripped_dark_oak_log', 'red_terracotta']
    for k, n in enumerate(corpo):
        bloco(b, 0, 2 + k, 0, n)
    for y in (3, 7, 11):                                  # rostos virados para a arena
        b.set(0, y, 0, 'carved_pumpkin', facing='north')
    for lado, f in ((-1, 'east'), (1, 'west')):
        b.set(lado, 7, 0, 'acacia_stairs', facing=f, half='top', shape='straight', waterlogged='false')       # asas
        b.set(lado * 2, 7, 0, 'red_wool'); b.set(lado * 3, 8, 0, 'orange_wool'); b.set(lado * 2, 8, 0, 'red_wool'); b.set(lado * 3, 9, 0, 'orange_wool')
        b.blocks[(lado, 11, 0)] = ('minecraft:bone_block', {'axis': 'x'}, None)                                 # chifres
        b.blocks[(lado * 2, 11, 0)] = ('minecraft:bone_block', {'axis': 'x'}, None)
        bloco(b, lado * 2, 12, 0, 'bone_block'); b.set(lado * 2, 13, 0, 'dark_oak_fence')
        b.set(lado, 3, 0, 'red_wall_banner', facing='east' if lado > 0 else 'west')
    skull(b, 0, 12, 0, 8)
    for x, z in ((-2, -2), (2, -2), (-2, 2), (2, 2)):
        bloco(b, x, 1, z, 'bone_block'); candle(b, x, 2, z, 'red')
    b.porta = (0, -4)
    return b


def cercado():
    """Cercado dos javalis de guerra."""
    b = ES.Build('cercado_javalis')
    rnd = random.Random(62)
    w, d = 11, 9
    for x in range(w):
        for z in range(d):
            if x in (0, w - 1) and z in (0, d - 1):
                pillar(b, x, 1, 2, z, 'stripped_dark_oak_log')
                b.set(x, 3, z, 'skeleton_skull', rotation='8')
            elif x in (0, w - 1) or z in (0, d - 1):
                b.set(x, 1, z, 'dark_oak_fence')
            bloco(b, x, 0, z, wpick(rnd, [('mud', 3), ('coarse_dirt', 3), ('packed_mud', 2)]))
    b.set(5, 1, 0, 'dark_oak_fence_gate', facing='north', open='false', in_wall='false', powered='false')
    b.set(1, 1, d - 2, 'hay_block', axis='x'); b.set(2, 1, d - 2, 'hay_block', axis='x'); b.set(1, 2, d - 2, 'hay_block', axis='x')
    b.set(w - 2, 1, d - 2, 'water_cauldron', level='3'); b.set(w - 3, 1, d - 2, 'composter', level='0')
    for x, z in ((3, 3), (7, 3), (5, 5)):
        b.entity(x, 1, z, M + 'javali_guerra')
    b.entity(5, 1, -2, M + 'orc_cacador')
    b.porta = (5, -1)
    return b


def posto():
    """Posto de vigia de troncos, com escada e um cacador em cima."""
    b = ES.Build('posto_vigia_orc')
    for x in (0, 4):
        for z in (0, 4):
            pillar(b, x, 0, 9, z, 'stripped_dark_oak_log')
    for x in range(5):
        for z in range(5):
            if b.get(x, 0, z) is None:
                bloco(b, x, 0, z, 'coarse_dirt')
            if b.get(x, 6, z) is None:
                b.set(x, 6, z, 'dark_oak_planks')
            borda = x in (0, 4) or z in (0, 4)
            if borda and b.get(x, 7, z) is None:
                b.set(x, 7, z, 'dark_oak_fence')
            b.set(x, 10, z, 'brown_wool' if borda else 'red_wool')
    b.set(2, 11, 2, 'red_wool')
    for y in range(1, 7):
        b.set(3, y, 4, 'dark_oak_planks') if y < 6 else None
        b.set(3, y, 3, 'ladder', facing='north', waterlogged='false')
    b.set(1, 7, 3, 'target'); lanterna(b, 2, 9, 2); skull(b, 0, 11, 0, 2); skull(b, 4, 11, 0, 14)
    b.entity(1, 7, 1, M + 'orc_cacador')
    b.porta = (2, -1)
    return b


TENDAS = [tenda_chefe, tenda_guerreiros, tenda_xama, tenda_cacadores, tenda_familia, tenda_despensa]
SOLTAS = [tenda_guerreiros, tenda_cacadores, tenda_familia, totem, posto]        # aparecem sozinhas pela savana


# ================================================================== acampamento
def arena(b, rnd, cx, cz):
    """Roda de areia vermelha com cerca de ossos, duas entradas, bancos de tronco e bonecos de treino."""
    for x in range(-13, 14):
        for z in range(-13, 14):
            d = math.hypot(x, z)
            if d <= 7.4:
                bloco(b, cx + x, 0, cz + z, wpick(rnd, [('red_sand', 5), ('sand', 1), ('packed_mud', 1)]))
                b.set(cx + x, -1, cz + z, 'red_sandstone')
            elif d <= 8.5:
                bloco(b, cx + x, 0, cz + z, 'red_sandstone')
                if abs(x) > 1 and abs(z) > 1:
                    b.set(cx + x, 1, cz + z, 'dark_oak_fence')
            elif d <= 12.6:
                bloco(b, cx + x, 0, cz + z, wpick(rnd, TRILHA))
    for k in range(12):
        a = (k + 0.5) * math.tau / 12
        x, z = cx + round(8 * math.cos(a)), cz + round(8 * math.sin(a))
        for y in (1, 2):
            bloco(b, x, y, z, 'bone_block')
        if k % 3 == 1:
            skull(b, x, 3, z, round(a * 16 / math.tau + 4) % 16)
        else:
            b.set(x, 3, z, 'dark_oak_fence'); b.set(x, 4, z, 'lantern', hanging='false', waterlogged='false') if k % 3 == 0 else None
    for a in range(30, 390, 60):                          # bancos de tronco em volta
        t = math.radians(a)
        x, z = round(11 * math.cos(t)), round(11 * math.sin(t))
        eixo = 'x' if abs(math.sin(t)) > 0.7 else 'z'
        for i in (-1, 0, 1):
            b.set(cx + x + (i if eixo == 'x' else 0), 1, cz + z + (i if eixo == 'z' else 0), 'stripped_dark_oak_log', axis=eixo)
    for x, z in ((-5, -2), (5, 2)):                       # bonecos de treino
        b.set(cx + x, 1, cz + z, 'dark_oak_fence'); b.set(cx + x, 2, cz + z, 'hay_block', axis='y'); b.set(cx + x, 3, cz + z, 'carved_pumpkin', facing='north')
    b.entity(cx, 1, cz, M + 'campeao_orc')
    b.entity(cx + 3, 1, cz - 3, M + 'orc_berserker'); b.entity(cx - 3, 1, cz + 3, M + 'orc_berserker')


def acacia(b, rnd, x, z):
    h = rnd.randint(4, 6)
    dx, dz = rnd.choice(((1, 0), (-1, 0), (0, 1), (0, -1)))
    px, pz = x, z
    for y in range(1, h + 1):
        if y > h - 2:
            px, pz = px + dx, pz + dz
        b.set(px, y, pz, 'acacia_log', axis='y')
    for y, r in ((h, 3.3), (h + 1, 1.8)):
        for i in range(-4, 5):
            for j in range(-4, 5):
                if math.hypot(i, j) <= r and (px + i, y, pz + j) not in b.blocks:
                    bloco(b, px + i, y, pz + j, 'acacia_leaves')


def tracar(seed):
    rnd = random.Random(seed)
    b = ES.Build('cidade')
    C = LADO // 2
    f = [rnd.uniform(0, math.tau) for _ in range(3)]

    def borda(x, z):
        """> 0 dentro, em blocos ate a beirada (irregular)."""
        t = math.atan2(z - C, x - C)
        return RAIO + 2.6 * math.sin(2 * t + f[0]) + 1.8 * math.sin(5 * t + f[1]) + math.sin(9 * t + f[2]) - math.hypot(x - C, z - C)

    ruido = CI.Ruido(rnd, 6)
    dentro = {}
    for x in range(LADO):
        for z in range(LADO):
            d = borda(x, z)
            if d >= 0 and not (d < 4 and rnd.random() > (d + 0.6) / 4.6):        # a beirada se desmancha
                dentro[(x, z)] = d
    for (x, z) in dentro:
        v = ruido(x, z)
        bloco(b, x, 0, z, wpick(rnd, [('grass_block', 6), ('coarse_dirt', 2)] if v > 0.62 or dentro[(x, z)] < 5 and v > 0.4 else CHAO))
        b.set(x, -1, z, 'dirt')
    arena(b, rnd, C, C)
    reservado = {(x, z) for (x, z) in dentro if math.hypot(x - C, z - C) <= 13}

    # ---------- construcoes viradas para a arena ----------
    presos = CI.gaiolas('orc', ESTILO, rnd)
    visitante = CI.barraca(ESTILO, rnd, CI.VISITANTE['orc'])
    pecas = [fn() for fn in (tenda_chefe, tenda_guerreiros, forja, tenda_xama, tenda_cacadores)] + [presos] \
        + [fn() for fn in (tenda_familia, tenda_despensa, cercado)] + [totem(), visitante, posto(), posto()]
    ocupado, lotes = set(), []
    for p in pecas:
        melhor = None
        giros = []
        for g in range(4):
            q = CI.girar(p, g); q.nucleo = CI.nucleo(q); giros.append(q)
        perto = p.name in ('totem_orc', 'barraca')
        for _ in range(4000):
            g = rnd.randrange(4); q = giros[g]
            x0, z0 = rnd.randrange(LADO), rnd.randrange(LADO)
            ex, ez = q.porta[0] + x0, q.porta[1] + z0
            mx = x0 + sum(c[0] for c in q.nucleo) / len(q.nucleo); mz = z0 + sum(c[1] for c in q.nucleo) / len(q.nucleo)
            dc, de = math.hypot(mx - C, mz - C), math.hypot(ex - C, ez - C)
            nota = (de - dc) * 2.0 + abs(dc - (17 if perto else 34 if p.name.startswith('posto') else 24)) * 0.7 + rnd.uniform(0, 5)
            if melhor and nota >= melhor[0]:
                continue
            cel = [(x + x0, z + z0) for (x, z) in q.nucleo]
            if any(dentro.get(c, 0) < 3 or c in reservado for c in cel) or (ex, ez) in ocupado or dentro.get((ex, ez), 0) < 2:
                continue
            if any((c[0] + i, c[1] + j) in ocupado for c in cel for i in (-2, 0, 2) for j in (-2, 0, 2)):
                continue
            melhor = (nota, q, x0, z0, cel)
        if not melhor:
            raise RuntimeError(f'orc: {p.name} nao coube')
        _, q, x0, z0, cel = melhor
        ocupado.update(cel); lotes.append((q, x0, z0)); reservado.add((q.porta[0] + x0, q.porta[1] + z0))
    portas = []
    for (q, x0, z0) in lotes:
        for (x, y, z), v in q.blocks.items():
            if (x, z) in q.nucleo or (x + x0, z + z0) in dentro:
                if curto(v[0]) == 'air' and (x, z) not in q.nucleo:
                    continue
                b.blocks[(x + x0, y, z + z0)] = v
        for (x, y, z, e) in q.entities:
            b.entity(x + x0, y, z + z0, e)
        portas.append((q.porta[0] + x0, q.porta[1] + z0))

    # ---------- trilhas: curvas suaves de cada porta ate a arena, e tres saidas ----------
    a0 = rnd.uniform(0, math.tau)
    saidas = [(C + 39 * math.cos(a0 + k * 2.1), C + 39 * math.sin(a0 + k * 2.1)) for k in range(3)]
    trilha = set()
    for (x, z) in portas + saidas:
        n = int(math.hypot(x - C, z - C)) * 2
        curva = rnd.uniform(-3, 3)
        for k in range(n + 1):
            u = k / n
            px = x + (C - x) * u + curva * math.sin(math.pi * u) * (z - C) / 30
            pz = z + (C - z) * u - curva * math.sin(math.pi * u) * (x - C) / 30
            for i in (-1, 0, 1):
                for j in (-1, 0, 1):
                    c = (round(px + i * 0.8), round(pz + j * 0.8))
                    if c in dentro and c not in ocupado and math.hypot(c[0] - C, c[1] - C) > 12.6:
                        trilha.add(c)
    for c in trilha:
        bloco(b, c[0], 0, c[1], wpick(rnd, TRILHA))

    # ---------- enfeites ----------
    usados = set()

    def livre(c, r=0):
        return all((c[0] + i, c[1] + j) in dentro and (c[0] + i, c[1] + j) not in ocupado | trilha | usados and
                   math.hypot(c[0] + i - C, c[1] + j - C) > 13.5 and (c[0] + i, 1, c[1] + j) not in b.blocks
                   for i in range(-r, r + 1) for j in range(-r, r + 1))

    def espalhar(n, r, dist, fn, minimo=0, maximo=99):
        cand = [c for c in sorted(dentro) if minimo <= dentro[c] <= maximo and livre(c, r)]
        rnd.shuffle(cand)
        postos = []
        for c in cand:
            if len(postos) >= n:
                break
            if all(math.hypot(c[0] - p[0], c[1] - p[1]) >= dist for p in postos) and livre(c, r):
                fn(*c); postos.append(c)
                usados.update((c[0] + i, c[1] + j) for i in range(-r, r + 1) for j in range(-r, r + 1))
        return len(postos)

    def fogueira(x, z):
        b.set(x, 0, z, 'cobblestone'); campfire(b, x, 1, z)
        b.set(x - 2, 1, z, 'stripped_dark_oak_log', axis='z'); b.set(x + 1, 1, z + 2, 'stripped_dark_oak_log', axis='x')

    def carne(x, z):
        """Varal de carne: dois postes, uma vara e correntes."""
        for i in (-1, 1):
            pillar(b, x + i, 1, 2, z, 'dark_oak_fence')
        for i in (-1, 0, 1):
            b.set(x + i, 3, z, 'stripped_dark_oak_log', axis='x')
        b.set(x, 2, z, 'chain', axis='y', waterlogged='false')

    def ossos(x, z):
        b.set(x, 1, z, 'bone_block', axis=rnd.choice('xz'))
        if rnd.random() < 0.6:
            skull(b, x, 2, z, rnd.randrange(16))

    def lenha(x, z):
        for i in (-1, 0, 1):
            b.set(x, 1, z + i, 'acacia_log', axis='x')
        b.set(x, 2, z, 'acacia_log', axis='x')

    contagem = dict(estandartes=espalhar(9, 1, 12, lambda x, z: estandarte(b, x, z), 2, 9), fogueiras=espalhar(4, 2, 14, fogueira, 4),
                    arvores=espalhar(5, 2, 12, lambda x, z: acacia(b, rnd, x, z), 4), varais=espalhar(4, 1, 9, carne, 4),
                    ossos=espalhar(8, 0, 6, ossos), lenha=espalhar(4, 1, 9, lenha, 3))
    for c in sorted(dentro):
        g = curto(b.get(c[0], 0, c[1]))
        if g in ('grass_block', 'coarse_dirt') and livre(c) and rnd.random() < 0.13:
            b.set(c[0], 1, c[1], 'grass' if g == 'grass_block' else 'dead_bush')

    for (x, z) in saidas:                                 # dupla de guardas em cada saida
        for k, quem in enumerate(CI.GUARDAS['orc']):
            u = 0.84
            b.entity(round(C + (x - C) * u) + k * 2 - 1, 1, round(C + (z - C) * u), M + quem)

    for (x, z), d in dentro.items():
        if d > 1.5:
            for y in range(1, ALTURA_LIVRE + 1):
                if (x, y, z) not in b.blocks:
                    b.set(x, y, z, 'air')
    CI.desviar(b)
    b.name = 'cidade_orc'
    b.resumo = dict(construcoes=len(lotes), **contagem)
    conferir(b, portas, C)
    return b


def conferir(b, portas, C):
    """Toda porta alcanca a arena a pe, sem subir em nada, e ninguem nasce dentro de bloco."""
    livres = CI.PLANTAS | {'air', 'red_carpet'}

    def anda(x, z):
        return all(curto(b.get(x, y, z) or 'air') in livres for y in (1, 2)) and b.get(x, 0, z) is not None
    vistos, fila = {(C, C)}, [(C, C)]
    while fila:
        x, z = fila.pop()
        for c in ((x + 1, z), (x - 1, z), (x, z + 1), (x, z - 1)):
            if c not in vistos and anda(*c):
                vistos.add(c); fila.append(c)
    for p in portas:
        if not any((p[0] + i, p[1] + j) in vistos for i in (-1, 0, 1) for j in (-1, 0, 1)):
            raise RuntimeError(f'orc: porta inacessivel {p}')
    for (x, y, z, e) in b.entities:
        if not CI.cabe(b, x, y, z):
            raise RuntimeError(f'orc: {e} dentro de {b.get(x, y, z)} em {(x, y, z)}')


def acampamento(seed=7100):
    erro = None
    for k in range(60):
        try:
            return tracar(seed + k)
        except RuntimeError as e:
            erro = e
    raise erro


def gerar(data_dir):
    """Acampamento (cidade_orc) e as construcoes soltas (orc_construcao)."""
    nomes = []
    for fn in SOLTAS:
        p = fn()
        CI.desviar(p)
        p.write(f'{data_dir}/structures/orc/{p.name}.nbt')
        nomes.append(f'orc/{p.name}')
    ES.worldgen_race(data_dir, 'orc', nomes, BIOMAS, 734512 + 6 * 1117)
    b = acampamento()
    b.write(f'{data_dir}/structures/orc/cidade.nbt')
    ES.worldgen_race(data_dir, 'orc', ['orc/cidade'], BIOMAS, 99123 + 6 * 7919, structure='cidade_orc', pool='orc/cidade',
                     spacing=48, separation=20, adaptation='beard_box', altura=-1)
    return b
