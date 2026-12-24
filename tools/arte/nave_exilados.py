"""
Nave de cristal dos Exilados, caida na neve.

O casco e um cristal comprido e facetado, com a popa rasgada (a entrada) e o bico enterrado: o piso desce aos poucos ate a
ponte, onde o Campeao espera. Da popa ao bico: porao de carga, enfermaria, motor e ponte. Em volta, a cratera, cristais que
brotaram da neve, pedacos do casco, o acampamento de reparo e o modulo da prisao, que se soltou na queda.
Chao de fora em y=0.
"""
import math
import random

import casas_racas as CR
import cidades as CI
import estruturas as ES
from casas_racas import barrel, chest, wpick
from cidades import M, bloco, curto

LADO_X, LADO_Z = 65, 79
CX = 30
POPA, BICO = 14, 68
BIOMAS = ["minecraft:snowy_plains", "minecraft:ice_spikes", "minecraft:snowy_taiga"]            # a nave precisa de terreno sem encosta
PICOS = BIOMAS + ["minecraft:snowy_slopes", "minecraft:grove", "minecraft:frozen_peaks", "minecraft:jagged_peaks"]
PRESOS = ('kobold', 'orc')
LOOT_CARGA = 'povosdomundo:chests/exilado_carga'
LOOT_NAVE = 'povosdomundo:chests/exilado_tesouro'
LOOT_MOTOR = 'povosdomundo:chests/exilado_motor'
CASCO = [('smooth_quartz', 6), ('calcite', 4), ('quartz_bricks', 2), ('purpur_block', 1)]
CRISTAL = [('amethyst_block', 5), ('purple_stained_glass', 3), ('magenta_stained_glass', 1)]
VIZ4 = ((1, 0), (-1, 0), (0, 1), (0, -1))
VIZ6 = ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1))
ANTEPAROS = (24, 36, 50)


def piso(z):
    """Altura do piso da nave: desce um bloco a cada 8."""
    return -((z - POPA) // 8)


def meia(z):
    """Meia largura do casco."""
    t = (z - POPA) / (BICO - POPA)
    return 5.5 + 5.0 * math.sin(math.pi * min(1, (t + 0.12) / 0.95)) if t < 0.62 else 10.2 * (1 - ((t - 0.62) / 0.40) ** 1.7)


def dentro(x, y, z, folga=0.0):
    """Corte facetado: losango achatado de cantos quebrados, mais alto que fundo."""
    if not POPA <= z <= BICO:
        return False
    w = meia(z) - folga
    if w <= 0.4:
        return False
    k = w / 10.5
    dy = y - piso(z) - 1
    h = (9.0 if dy > 0 else 5.0) * k - folga * 0.6
    if h <= 0.3:
        return False
    a, c = abs(x - CX) / w, abs(dy) / h
    return max(a, c, (a + c) / 1.45) <= 1.0


def cristal(b, x, y, z, comp, raio, inc, giro, mat=CRISTAL, rnd=random, cede=()):
    """Cristal grande inclinado: eixo com pontas facetadas. inc = quanto deita (0 em pe)."""
    dx, dz = math.sin(inc) * math.cos(giro), math.sin(inc) * math.sin(giro)
    dy = math.cos(inc)
    r = int(raio) + 1
    postos = {}
    for t in range(-int(raio), comp * 2 + 1):
        s = t / 2
        ra = raio * min(1.0, 0.55 + s / comp * 1.4) * (1.0 if s < comp * 0.6 else max(0.0, (comp - s) / (comp * 0.4)))
        px, py, pz = x + dx * s, y + dy * s, z + dz * s
        for i in range(-r, r + 1):
            for j in range(-r, r + 1):
                q = (round(px) + i, round(py), round(pz) + j)
                d = abs(q[0] - px) + abs(q[2] - pz)
                if max(d / 1.3, abs(q[0] - px), abs(q[2] - pz)) <= ra + 0.25:
                    postos[q] = d < 0.9 and ra > 1.3
    for q, miolo in postos.items():
        if q in cede:
            continue
        bloco(b, *q, 'sea_lantern' if miolo else wpick(rnd, mat))


def broto(b, x, y, z, rnd, virado='up'):
    b.set(x, y, z, rnd.choice(['amethyst_cluster', 'large_amethyst_bud', 'amethyst_cluster']), facing=virado, waterlogged='false')


# ================================================================== terreno
def cratera(b, rnd):
    f = [rnd.uniform(0, math.tau) for _ in range(2)]

    def borda(x, z):
        t = math.atan2((z - 39) / 1.25, x - 32)
        return 28 + 1.6 * math.sin(3 * t + f[0]) + 1.2 * math.sin(5 * t + f[1]) - math.hypot(x - 32, (z - 39) / 1.25)
    chao = {}
    for x in range(LADO_X):
        for z in range(LADO_Z):
            d = borda(x, z)
            if d < 0:
                continue
            perto = min((math.hypot(x - CX, z - zz) for zz in range(POPA, BICO + 1, 3))) - 10
            chao[(x, z)] = d
            marca = perto < 5 + 2.5 * math.sin(x * 0.9 + z * 0.7)
            bloco(b, x, 0, z, wpick(rnd, [('packed_ice', 3), ('snow_block', 4), ('tuff', 2), ('blue_ice', 1), ('coarse_dirt', 2)] if marca
                                    else [('snow_block', 9), ('packed_ice', 1)]))
            for y in range(-5, 0):
                b.set(x, y, z, 'dirt' if y < -1 else wpick(rnd, [('packed_ice', 1), ('dirt', 3)]))
            for y in range(1, 9):
                b.set(x, y, z, 'air')
    # monte de neve empurrado pelo bico
    for (x, z), d in chao.items():
        v = math.hypot((x - CX) / 1.5, z - (BICO - 1))
        h = int(4.4 - abs(v - 8) * 1.1 + 0.5 * math.sin(x * 1.3)) if z > BICO - 6 else 0
        for y in range(1, h + 1):
            bloco(b, x, y, z, 'snow_block' if y == h else wpick(rnd, [('snow_block', 2), ('packed_ice', 2), ('tuff', 1)]))
    return chao


# ================================================================== nave
def nave(b, rnd):
    cheio = {(x, y, z) for z in range(POPA, BICO + 1) for x in range(CX - 12, CX + 13) for y in range(piso(z) - 6, piso(z) + 12) if dentro(x, y, z)}
    # popa rasgada: borda irregular
    for p in list(cheio):
        if p[2] < POPA + 5 and p[1] > piso(p[2]) and (p[2] - POPA) < 2.5 + 2.2 * math.sin(p[0] * 1.7 + p[1] * 0.9):
            cheio.discard(p)
    ar = set()
    for (x, y, z) in cheio:
        if y > piso(z) and dentro(x, y, z, 1.15) and z < BICO - 5:
            ar.add((x, y, z))
    popa_ar = {(x, y, z) for z in range(POPA, POPA + 5) for x in range(CX - 12, CX + 13) for y in range(piso(z) + 1, piso(z) + 11) if dentro(x, y, z)}
    ar |= {p for p in popa_ar if p in cheio and dentro(*p, 1.15)} | (popa_ar - cheio)
    for (x, y, z) in sorted(cheio - ar):
        dy = y - piso(z)
        if dy == 0 and dentro(x, y, z, 1.0):
            m = 'purpur_block' if abs(x - CX) == 2 else 'sea_lantern' if x == CX and z % 6 == 2 else 'smooth_quartz' if abs(x - CX) < 2 else wpick(rnd, [('quartz_bricks', 3), ('smooth_quartz', 2)])
        elif z % 9 == 5:
            m = 'povosdomundo:liga_exilada' if abs(x - CX) <= 1 and dy > 3 else 'purpur_pillar'                 # cavernas do casco
        elif dy in (3, 4) and z % 9 not in (4, 6):
            m = 'purple_stained_glass'                                                          # vigias em faixa
        elif dy > 6 and abs(x - CX) <= 1:
            m = wpick(rnd, CRISTAL)                                                              # quilha de cristal no alto
        else:
            m = wpick(rnd, CASCO)
        bloco(b, x, y, z, m, **({'axis': 'y'} if m == 'purpur_pillar' else {}))
    for p in ar:
        b.set(*p, 'air')
    # anteparos com porta em arco
    for z in ANTEPAROS:
        for (x, y, zz) in sorted(ar):
            if zz == z:
                dy = y - piso(z)
                if abs(x - CX) <= 1 and dy <= 3 or x == CX and dy == 4:
                    continue
                bloco(b, x, y, z, 'povosdomundo:liga_exilada' if (abs(x - CX) == 2 and dy <= 4) or (dy in (4, 5) and abs(x - CX) <= 1) else wpick(rnd, [('purpur_block', 3), ('quartz_bricks', 2)]))
    return cheio, ar


def degraus(b, ar):
    """Escadinha em cada degrau do piso, para andar sem pular."""
    for z in range(POPA + 1, BICO - 5):
        if piso(z) < piso(z - 1):
            for x in range(CX - 12, CX + 13):
                if (x, piso(z) + 1, z) in ar and curto(b.get(x, piso(z) + 1, z)) == 'air':
                    b.set(x, piso(z) + 1, z, 'quartz_stairs', facing='north', half='bottom', shape='straight', waterlogged='false')


def mobilia(b, rnd, ar):
    def livre(x, y, z):
        return (x, y, z) in ar and curto(b.get(x, y, z)) == 'air'

    def chao(x, z):
        return piso(z) + 1

    def por(dx, dz, nome, k=0, **p):
        x, z = CX + dx, dz
        y = chao(x, z) + k
        if livre(x, y, z):
            bloco(b, x, y, z, nome, **p)
            return True

    def gente(dx, z, quem):
        b.entity(CX + dx, chao(0, z), z, M + quem)

    # porao: carga amarrada, bau e mercador de fora
    for dx, z, h in ((-6, 19, 2), (-5, 19, 1), (-6, 20, 1), (6, 18, 2), (6, 20, 1), (5, 21, 1), (-6, 23, 2), (6, 23, 1)):
        for k in range(h):
            por(dx, z, 'barrel', k, facing='up', open='false')
    if livre(CX - 5, chao(0, 21), 21):
        chest(b, CX - 5, chao(0, 21), 21, LOOT_CARGA, 'east')
    por(5, 23, 'loom', facing='north'); por(-5, 23, 'cartography_table')
    gente(2, 20, 'elfo')
    # enfermaria: leitos dos dois lados, cada um com um cristal na cabeceira
    for z in (27, 30, 33):
        for s in (-1, 1):
            w = 0
            while livre(CX + s * (w + 1), chao(0, z), z) and livre(CX + s * (w + 1), chao(0, z) + 1, z):
                w += 1
            x = CX + s * w
            if w >= 5:
                f = 'east' if s > 0 else 'west'
                b.set(x, chao(0, z), z, 'purple_bed', part='head', facing=f, occupied='false'); b.set(x - s, chao(0, z), z, 'purple_bed', part='foot', facing=f, occupied='false')
                if livre(x, chao(0, z), z + 1):
                    bloco(b, x, chao(0, z), z + 1, 'amethyst_block'); broto(b, x, chao(0, z) + 1, z + 1, rnd) if livre(x, chao(0, z) + 1, z + 1) else None
    por(-3, 26, 'brewing_stand', has_bottle_0='true', has_bottle_1='true', has_bottle_2='false'); por(3, 26, 'cauldron')
    gente(0, 29, 'exilado_curandeiro'); gente(1, 33, 'exilado')
    # motor: cristal gigante flutuando dentro de um anel
    zc = 43
    yb = piso(zc)
    for i in range(-3, 4):
        for j in range(-3, 4):
            d = math.hypot(i, j)
            x, z = CX + i, zc + j
            if 2.4 < d <= 3.4:
                y = piso(z) + 1
                if livre(x, y, z):
                    b.set(x, y, z, 'purpur_slab', type='bottom', waterlogged='false')
            elif d <= 2.4:
                for y in range(min(piso(z), yb), yb + 1):
                    bloco(b, x, y, z, 'purple_glazed_terracotta' if d < 1.2 else 'povosdomundo:liga_exilada' if d > 1.9 else 'sea_lantern')
    for k in range(1, 9):
        r = (0.5, 1.2, 1.9, 1.9, 1.9, 1.5, 1.0, 0.4)[k - 1]
        for i in range(-2, 3):
            for j in range(-2, 3):
                q = (CX + i, yb + 1 + k, zc + j)
                if abs(i) + abs(j) <= r * 1.25 and q in ar:
                    bloco(b, *q, 'sea_lantern' if i == j == 0 else wpick(rnd, CRISTAL))
    for dx in (-7, 7):
        for z in (39, 41, 45, 47):
            por(dx, z, 'purpur_pillar', 0, axis='y'); por(dx, z, 'end_rod', 1, facing='up')
    if livre(CX + 6, chao(0, 48), 48):
        chest(b, CX + 6, chao(0, 48), 48, LOOT_MOTOR, 'west')
    por(-6, 48, 'smithing_table'); por(-6, 38, 'anvil', facing='west')
    gente(-4, 40, 'exilado_vindicante'); gente(4, 46, 'exilado')
    # ponte: tapete, consoles, mapa de estrelas e o Campeao
    for z in range(51, 62):
        for i in (-1, 0, 1):
            if (CX + i, piso(z), z) not in ar and curto(b.get(CX + i, piso(z), z) or 'air') != 'air':
                bloco(b, CX + i, piso(z), z, 'purple_wool' if i else 'blue_wool')
    for dx in (-5, -4, 4, 5):
        for z in (54, 57):
            if por(dx, z, 'quartz_block' if abs(dx) == 5 else 'quartz_stairs', 0, **({} if abs(dx) == 5 else dict(facing='east' if dx > 0 else 'west', half='bottom', shape='straight', waterlogged='false'))):
                if abs(dx) == 5:
                    por(dx, z, rnd.choice(['purple_stained_glass', 'end_rod', 'amethyst_cluster']), 1, **{})
    for dx in (-1, 0, 1):
        por(dx, 61, 'quartz_block'); por(dx, 61, 'sea_lantern' if dx == 0 else 'purple_stained_glass', 1)
    for dx, k in ((-2, 0), (2, 0)):
        por(dx, 61, 'amethyst_block', k); por(dx, 61, 'end_rod', k + 1, facing='up')
    if livre(CX + 3, chao(0, 60), 60):
        chest(b, CX + 3, chao(0, 60), 60, LOOT_NAVE, 'west')
    b.entity(CX, chao(0, 56), 56, M + 'campeao_exilado')
    gente(-3, 52, 'exilado_sentinela'); gente(3, 52, 'exilado_sentinela')
    # luz e cristais que cresceram por dentro
    for z in (18, 27, 33, 40, 46, 53, 58):
        topo = max((y for (x, y, zz) in ar if x == CX and zz == z), default=None)
        if topo and livre(CX, topo, z):
            b.set(CX, topo, z, 'end_rod', facing='down')
    for (x, y, z) in sorted(ar):
        if curto(b.get(x, y, z)) != 'air' or z in ANTEPAROS or abs(x - CX) <= 2 or rnd.random() > 0.035:
            continue
        if curto(b.get(x, y + 1, z) or 'air') in ('smooth_quartz', 'calcite', 'quartz_bricks', 'purpur_block'):
            broto(b, x, y, z, rnd, 'down')


# ================================================================== em volta
def tenda(b, x, z):
    """Lona presa em um pedaco do casco: bancada de reparo."""
    for i in range(-2, 3):
        for j in range(-2, 3):
            b.set(x + i, 4 if abs(i) < 2 else 3, z + j, 'purple_wool' if (i + j) % 2 else 'white_wool')
    for i in (-2, 2):
        for j in (-2, 2):
            for y in (1, 2):
                b.set(x + i, y, z + j, 'spruce_fence')
    b.set(x - 1, 1, z + 1, 'smithing_table'); b.set(x, 1, z + 1, 'crafting_table'); b.set(x + 1, 1, z + 1, 'barrel', facing='up', open='false')
    b.set(x, 3, z, 'lantern', hanging='true', waterlogged='false')


def destroco(b, rnd, x, z, r):
    """Pedaco de casco espetado na neve."""
    g = rnd.uniform(0, math.tau)
    nx, nz = math.cos(g), math.sin(g)
    for i in range(-r, r + 1):
        for j in range(-r, r + 1):
            for y in range(0, r + 2):
                lado = i * nx + j * nz
                ao_longo = -i * nz + j * nx
                if abs(math.hypot(ao_longo, y * 1.1) - r) < 0.75 and abs(lado) < 1.3 + 0.8 * math.sin(y * 2 + x):
                    bloco(b, x + i, y, z + j, wpick(rnd, CASCO + [('purple_stained_glass', 2)]))


def prisao(b, rnd, x, z):
    """Modulo solto da nave, meio torto: duas celas fechadas com porta e alavanca. Frente para x menor."""
    for i in range(0, 6):
        for j in range(-5, 6):
            for y in range(0, 6):
                parede = i in (0, 5) or abs(j) in (5,) or j == 0 or y in (0, 5)
                quina = i in (0, 5) and abs(j) == 5
                if y == 5 and quina:
                    continue
                m = 'purpur_pillar' if quina else 'quartz_bricks' if y == 0 else wpick(rnd, CASCO)
                if parede:
                    bloco(b, x + i, y, z + j, m, **({'axis': 'y'} if m == 'purpur_pillar' else {}))
                else:
                    b.set(x + i, y, z + j, 'air')
    for n, j in enumerate((-3, 3)):
        for k, h in ((1, 'lower'), (2, 'upper')):
            b.set(x, k, z + j, 'iron_door', half=h, facing='west', hinge='left', open='false', powered='false')
        b.set(x - 1, 2, z + j + 1, 'lever', face='wall', facing='west', powered='false')
        b.set(x + 5, 3, z + j, 'iron_bars'); b.set(x + 4, 1, z + j - 1, 'hay_block', axis='x')
        b.set(x + 2, 4, z + j, 'lantern', hanging='true', waterlogged='false')
        b.entity(x + 2, 1, z + j, M + PRESOS[n])
        for i in (-1, -2):
            for w in (-1, 0, 1):
                for y in range(1, 4):
                    if (i, y, w) != (-1, 2, 1):
                        b.set(x + i, y, z + j + w, 'air')


def tracar(seed):
    rnd = random.Random(seed)
    b = ES.Build('cidade_exilado')
    chao = cratera(b, rnd)
    cheio, ar = nave(b, rnd)
    # grandes cristais do casco: velas da nave
    for x, y, z, comp, raio, inc, giro in ((CX - 6, 3, 31, 17, 2.2, .55, 3.5), (CX + 6, 3, 34, 20, 2.6, .50, -.4), (CX, 7, 41, 15, 2.0, .35, -1.4),
                                           (CX - 7, 1, 46, 13, 1.8, .70, 2.7), (CX + 7, 0, 50, 12, 1.6, .75, .5)):
        cristal(b, x, y, z, comp, raio, inc, giro, rnd=rnd, cede=ar)
    mobilia(b, rnd, ar)
    degraus(b, ar)
    # rampa da entrada
    for i in range(-2, 3):
        for z in range(POPA - 5, POPA):
            if (CX + i, z) in chao:
                bloco(b, CX + i, 0, z, wpick(rnd, [('quartz_bricks', 2), ('packed_ice', 1), ('snow_block', 1)]))
    tenda(b, CX - 14, 14)
    prisao(b, rnd, CX + 19, 25)
    ocup = [(CX - 14, 14, 5), (CX + 21, 25, 9)]

    def longe(x, z, r):
        naves = min(math.hypot(x - CX, z - zz) for zz in range(POPA - 6, BICO + 3, 3))
        return naves > 12 + r and all(math.hypot(x - a, z - c) > d + r for a, c, d in ocup) and chao.get((x, z), 0) > r + 1
    livres = sorted(chao)
    rnd.shuffle(livres)
    n = [0, 0]
    for (x, z) in livres:
        if n[0] < 5 and longe(x, z, 3):
            destroco(b, rnd, x, z, rnd.choice((2, 3, 3))); ocup.append((x, z, 4)); n[0] += 1
        elif n[1] < 6 and longe(x, z, 2):
            cristal(b, x, 0, z, rnd.randint(5, 9), rnd.choice((1.0, 1.3, 1.6)), rnd.uniform(.1, .5), rnd.uniform(0, math.tau), rnd=rnd); ocup.append((x, z, 3)); n[1] += 1
    for (x, z) in sorted(chao):
        if curto(b.get(x, 1, z) or 'x') == 'air' and curto(b.get(x, 0, z)) in ('snow_block', 'packed_ice'):
            r = rnd.random()
            if r < 0.02:
                broto(b, x, 1, z, rnd)
            elif r < 0.55 and curto(b.get(x, 0, z)) == 'snow_block':
                b.set(x, 1, z, 'snow', layers=str(rnd.choice((1, 1, 2))))
    b.set(CX - 10, 1, 9, 'air'); b.set(CX - 9, 1, 9, 'campfire', facing='north', lit='true', signal_fire='false', waterlogged='false')
    for (dx, z, e) in ((-11, 9, 'exilado'), (-13, 13, 'exilado'), (4, 8, 'exilado_sentinela'), (9, 11, 'exilado_cacador'), (15, 33, 'exilado_vindicante')):
        x = CX + dx
        if curto(b.get(x, 1, z) or 'air') not in ('air', 'snow'):
            raise RuntimeError(f'nave: {e} sem lugar')
        b.set(x, 1, z, 'air'); b.entity(x, 1, z, M + e)
    CI.desviar(b)
    b.resumo = dict(destrocos=n[0], cristais=n[1], blocos=len(b.blocks))
    conferir(b, ar)
    return b


def conferir(b, ar):
    """Da para andar da neve ate a ponte, e ninguem nasce dentro de bloco."""
    passa = CI.PLANTAS | {'air', 'snow', 'end_rod', 'amethyst_cluster', 'large_amethyst_bud'}

    def pisa(x, y, z):
        pe, baixo = curto(b.get(x, y, z) or 'pedra'), curto(b.get(x, y - 1, z) or 'pedra')
        ok = pe in passa or pe in ('quartz_stairs', 'purpur_slab')
        return ok and curto(b.get(x, y + 1, z) or 'air') in passa and baixo not in passa
    ini = (CX, 1, POPA - 4)
    vistos, fila = {ini}, [ini]
    while fila:
        x, y, z = fila.pop()
        for i, j in VIZ4:
            for dy in (0, 1, -1):
                q = (x + i, y + dy, z + j)
                if q not in vistos and pisa(*q):
                    vistos.add(q); fila.append(q)
    for (x, y, z, e) in b.entities:
        if not CI.cabe(b, x, y, z):
            raise RuntimeError(f'nave: {e} dentro de bloco em {(x, y, z)}')
        if not e.endswith(PRESOS) and not any((x + i, y + k, z + j) in vistos for i in (-1, 0, 1) for j in (-1, 0, 1) for k in (-1, 0, 1)):
            raise RuntimeError(f'nave: {e} isolado em {(x, y, z)}')


def nave_caida(seed=4100):
    erro = None
    for k in range(60):
        try:
            return tracar(seed + k)
        except RuntimeError as e:
            erro = e
    raise erro


def cristal_solto():
    """Estilhaco da nave que caiu longe."""
    rnd = random.Random(12)
    b = ES.Build('estilhaco')
    for x in range(13):
        for z in range(13):
            if math.hypot(x - 6, z - 6) < 6.3:
                bloco(b, x, 0, z, wpick(rnd, [('snow_block', 4), ('packed_ice', 2), ('blue_ice', 1)])); b.set(x, -1, z, 'packed_ice')
                for y in range(1, 6):
                    b.set(x, y, z, 'air')
    cristal(b, 6, 0, 6, 12, 1.9, .35, .8, rnd=rnd)
    cristal(b, 3, 0, 8, 6, 1.0, .5, 2.6, rnd=rnd)
    destroco(b, rnd, 9, 4, 2)
    b.entity(5, 1, 2, M + 'exilado_cacador')
    b.set(5, 1, 2, 'air'); b.set(5, 2, 2, 'air'); b.set(5, 3, 2, 'air')
    b.porta = (6, -1)
    return b


def gerar(data_dir):
    p = cristal_solto()
    CI.desviar(p)
    p.write(f'{data_dir}/structures/exilado/{p.name}.nbt')
    ES.worldgen_race(data_dir, 'exilado', [f'exilado/{p.name}'], PICOS, 734512 + 8 * 1117, spacing=32, separation=10, altura=-1)
    b = nave_caida()
    b.write(f'{data_dir}/structures/exilado/cidade.nbt')
    ES.worldgen_race(data_dir, 'exilado', ['exilado/cidade'], BIOMAS, 99123 + 8 * 7919, structure='cidade_exilado', pool='exilado/cidade',
                     spacing=52, separation=22, adaptation='none', altura=min(y for (_, y, _) in b.blocks))
    return b
