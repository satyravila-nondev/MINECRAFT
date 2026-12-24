"""
Catacumbas dos mortos-vivos: um cemiterio com cripta na superficie, uma escada para o primeiro andar (ossario, capela,
sarcofagos, cadeia, oficina do coveiro) e outra para o segundo (biblioteca, poco das almas, tesouro e a sala do trono,
onde o Campeao espera).

As salas sao sorteadas sem grade e os tuneis procuram caminho entre elas, com curvas. Todo espaco aberto ganha uma casca
de tijolo, para cavernas e agua nao entrarem; o resto do terreno fica intocado.
Chao da superficie em y=0, dos andares em N1 e N2.
"""
import heapq
import math
import random

import casas_racas as CR
import cidades as CI
import estruturas as ES
from casas_racas import barrel, candle, chest, pillar, skull, wpick
from cidades import M, bloco, curto

LADO = 79
C = LADO // 2
N1, N2 = -12, -24
BIOMAS = ["minecraft:plains", "minecraft:sunflower_plains", "minecraft:swamp"]
PRESOS = ('goblin', 'elfo')
LOOT_TUMBA = 'povosdomundo:chests/morto_tumba'
LOOT_TESOURO = 'povosdomundo:chests/morto_tesouro'
LOOT_LIVROS = 'povosdomundo:chests/morto_livros'
PAREDE = {N1: [('stone_bricks', 5), ('cracked_stone_bricks', 3), ('mossy_stone_bricks', 3), ('cobblestone', 1)],
          N2: [('deepslate_bricks', 5), ('cracked_deepslate_bricks', 3), ('deepslate_tiles', 1), ('cobbled_deepslate', 1)]}
PISO = {N1: [('stone_bricks', 3), ('cobblestone', 3), ('gravel', 2), ('mossy_cobblestone', 2), ('coarse_dirt', 1)],
        N2: [('polished_deepslate', 4), ('deepslate_tiles', 3), ('cracked_deepslate_tiles', 2), ('soul_soil', 1)]}
VIZ4 = ((1, 0), (-1, 0), (0, 1), (0, -1))


class Sala:
    def __init__(self, nome, andar, meia_l, meia_p, alto, redonda=False):
        self.nome, self.andar, self.ml, self.mp, self.alto, self.redonda = nome, andar, meia_l, meia_p, alto, redonda
        self.x = self.z = 0

    def girada(self):
        s = Sala(self.nome, self.andar, self.mp, self.ml, self.alto, self.redonda)
        return s

    def celulas(self, folga=0):
        for i in range(-self.ml - folga, self.ml + folga + 1):
            for j in range(-self.mp - folga, self.mp + folga + 1):
                if not self.redonda or math.hypot(i, j) <= self.ml + 0.4 + folga:
                    yield self.x + i, self.z + j


SALAS = [Sala('ossario', N1, 5, 4, 4), Sala('capela', N1, 5, 7, 5), Sala('sarcofagos', N1, 7, 4, 4), Sala('cadeia', N1, 5, 4, 4),
         Sala('oficina', N1, 4, 4, 4), Sala('trono', N2, 9, 12, 8), Sala('biblioteca', N2, 5, 5, 6), Sala('almas', N2, 6, 6, 6, True),
         Sala('tesouro', N2, 3, 3, 4)]


def escada(b, x, z, y, dx, dz, mat, ar):
    """12 degraus de 3 de largura, descendo a partir de (x, y, z) na direcao (dx, dz)."""
    alto = {(0, 1): 'north', (0, -1): 'south', (1, 0): 'west', (-1, 0): 'east'}[(dx, dz)]
    for i in range(12):
        for w in (-1, 0, 1):
            px, pz = x + dx * i + (w if dz else 0), z + dz * i + (w if dx else 0)
            b.set(px, y - i, pz, mat, facing=alto, half='bottom', shape='straight', waterlogged='false')
            for k in range(1, 5):
                ar.add((px, y - i + k, pz))
    return x + dx * 12, z + dz * 12


def rota(ini, fim, proibido, ruido, prontas):
    """Caminho mais barato entre dois pontos; passa por tuneis prontos de graca e desvia das outras salas."""
    fila, veio, custo = [(0, ini)], {ini: None}, {ini: 0}
    while fila:
        _, p = heapq.heappop(fila)
        if p == fim:
            break
        for d in VIZ4:
            q = (p[0] + d[0], p[1] + d[1])
            if not (3 <= q[0] < LADO - 3 and 3 <= q[1] < LADO - 3) or q in proibido:
                continue
            c = custo[p] + (0.4 if q in prontas else 1 + 9 * ruido(*q))
            ant = veio[p]
            if ant and (p[0] - ant[0], p[1] - ant[1]) != d:
                c += 0.6
            if c < custo.get(q, 1e9):
                custo[q], veio[q] = c, p
                heapq.heappush(fila, (c + abs(q[0] - fim[0]) + abs(q[1] - fim[1]), q))
    if fim not in veio:
        raise RuntimeError('mortos: tunel sem passagem')
    cam, p = [], fim
    while p:
        cam.append(p); p = veio[p]
    return cam


# ================================================================== superficie
def cripta(b, rnd):
    """Mausoleu com a boca da escada no fundo. Frente em z menor."""
    par = [('stone_bricks', 5), ('mossy_stone_bricks', 3), ('cracked_stone_bricks', 2)]
    for i in range(-5, 6):
        for j in range(-8, 9):
            x, z = C + i, C + j
            borda = abs(i) == 5 or abs(j) == 8
            bloco(b, x, 0, z, 'polished_andesite' if not borda and (i + j) % 2 else wpick(rnd, par))
            for y in (-1, -2, -3):
                if (x, y, z) not in b.blocks:
                    b.set(x, y, z, 'cobblestone')
            for y in range(1, 7):
                if borda and y <= 5:
                    bloco(b, x, y, z, 'chiseled_stone_bricks' if y == 5 else wpick(rnd, par))
                else:
                    b.set(x, y, z, 'air')
    for j in (-8, -4, 0, 4, 8):                           # contrafortes
        for lado in (-6, 6):
            for y in range(-2, 5):
                bloco(b, C + lado, y, C + j, wpick(rnd, par))
            b.set(C + lado, 5, C + j, 'stone_brick_stairs', facing='east' if lado < 0 else 'west', half='bottom', shape='straight', waterlogged='false')
    for j in (-2, 2, 6):                                  # janelas gradeadas
        for lado in (-5, 5):
            for y in (2, 3):
                b.set(C + lado, y, C + j, 'iron_bars')
    for j in range(-9, 10):                               # telhado de duas aguas
        for k in range(7):
            y = 6 + k
            for lado, f in ((-1, 'east'), (1, 'west')):
                if k < 6:
                    b.set(C + lado * (6 - k), y, C + j, 'deepslate_tile_stairs', facing=f, half='bottom', shape='straight', waterlogged='false')
            if k == 6:
                b.set(C, y, C + j, 'deepslate_tile_slab', type='bottom', waterlogged='false')
            if abs(j) == 8:                               # empena
                for i in range(-(5 - k), 6 - k):
                    if k < 6:
                        bloco(b, C + i, y, C + j, wpick(rnd, par))
            elif abs(j) < 8:
                for i in range(-(5 - k), 6 - k):
                    if k < 6:
                        b.set(C + i, y, C + j, 'air')
    for y in (1, 2, 3, 4):                                # portal da frente
        for i in (-1, 0, 1):
            b.set(C + i, y, C - 8, 'air')
        for i in (-2, 2):
            bloco(b, C + i, y, C - 9, 'polished_deepslate' if y in (1, 4) else 'deepslate_bricks')
    for i in (-2, 0, 2):
        bloco(b, C + i, 5, C - 9, 'chiseled_deepslate')
    for i in (-1, 1):
        b.set(C + i, 5, C - 9, 'deepslate_brick_slab', type='top', waterlogged='false')
        b.set(C + i, 4, C - 8, 'stone_brick_stairs', facing='west' if i < 0 else 'east', half='top', shape='straight', waterlogged='false')
        b.set(C + i * 2, 6, C - 9, 'soul_lantern', hanging='false', waterlogged='false')
    skull(b, C, 6, C - 9, 8)
    for i, j in ((-2, -9), (-1, -9), (0, -9), (1, -9), (2, -9)):
        bloco(b, C + i, 0, C + j, 'polished_andesite')
    for i in (-3, 3):                                     # sarcofagos de cima
        for j in (-5, -4, -3):
            b.set(C + i, 1, C + j, 'polished_andesite')
            b.set(C + i, 2, C + j, 'stone_brick_slab', type='bottom', waterlogged='false')
        candle(b, C + i, 1, C - 6, 'black')
    for i in (-2, 2):                                     # parapeito da escada
        for j in range(-1, 5):
            b.set(C + i, 1, C + j, 'stone_brick_wall')
        b.set(C + i, 2, C - 1, 'soul_lantern', hanging='false', waterlogged='false')
    for i in (-1, 0, 1):
        b.set(C + i, 1, C + 4, 'stone_brick_wall')
    b.set(C, 1, C + 6, 'lectern', facing='north', has_book='false', powered='false')
    for i in (-3, 3):
        bloco(b, C + i, 1, C + 7, 'bone_block'); skull(b, C + i, 2, C + 7, 8)
    for (i, y, j) in ((-4, 5, -7), (4, 5, 3), (4, 5, 7), (-4, 4, 7)):
        b.set(C + i, y, C + j, 'cobweb')
    b.entity(C - 3, 1, C + 6, M + 'morto_cavaleiro'); b.entity(C + 1, 1, C - 6, M + 'morto_carnical')      # dentro, longe do sol


def lapide(b, rnd, x, z):
    tipo = rnd.randrange(4)
    b.set(x, 0, z, 'podzol'); b.set(x, 0, z - 1, 'coarse_dirt'); b.set(x, 0, z - 2, 'coarse_dirt')
    if tipo == 0:
        b.set(x, 1, z, 'stone_brick_wall'); b.set(x, 2, z, 'stone_brick_slab', type='bottom', waterlogged='false')
    elif tipo == 1:
        b.set(x, 1, z, 'mossy_stone_bricks'); b.set(x, 2, z, 'mossy_stone_brick_stairs', facing='south', half='bottom', shape='straight', waterlogged='false')
    elif tipo == 2:
        b.set(x, 1, z, 'polished_andesite'); skull(b, x, 2, z, 8)
    else:
        b.set(x, 1, z, 'mossy_cobblestone_wall'); b.set(x, 2, z, 'cobblestone_wall')
    if rnd.random() < 0.4:
        b.set(x, 1, z - 1, 'dead_bush')
        b.set(x, 0, z - 1, 'podzol')


def arvore_morta(b, rnd, x, z):
    h = rnd.randint(4, 6)
    for y in range(1, h + 1):
        b.set(x, y, z, 'dark_oak_log', axis='y')
    for y in range(3, h + 1):
        dx, dz = rnd.choice(VIZ4)
        eixo = 'x' if dx else 'z'
        b.set(x + dx, y, z + dz, 'dark_oak_wood', axis=eixo)
        if rnd.random() < 0.6:
            b.set(x + 2 * dx, y + 1, z + 2 * dz, 'dark_oak_fence')
            b.set(x + 2 * dx, y, z + 2 * dz, 'dark_oak_fence')
    b.set(x, h + 1, z, 'dark_oak_fence')


def cemiterio(b, rnd):
    f = [rnd.uniform(0, math.tau) for _ in range(2)]

    def borda(x, z):
        t = math.atan2(z - C, x - C)
        return 18 + 1.5 * math.sin(2 * t + f[0]) + 1.2 * math.sin(3 * t + f[1]) - math.hypot(x - C, z - C)
    dentro = {(x, z): borda(x, z) for x in range(LADO) for z in range(LADO) if borda(x, z) >= 0}
    for (x, z) in dentro:
        caminho = abs(x - C + 1.3 * math.sin(z / 3)) <= 1.4 and z < C - 9
        bloco(b, x, 0, z, wpick(rnd, [('gravel', 2), ('cobblestone', 2), ('mossy_cobblestone', 1)]) if caminho else
              wpick(rnd, [('grass_block', 7), ('podzol', 2), ('coarse_dirt', 2)]))
        for y in (-1, -2, -3):
            b.set(x, y, z, 'dirt')
        for y in range(1, 8):
            b.set(x, y, z, 'air')
    grade = [c for c in dentro if any((c[0] + i, c[1] + j) not in dentro for i, j in VIZ4)]
    for (x, z) in grade:
        if abs(x - C) <= 2 and z < C:                     # portao
            if abs(x - C) == 2:
                for y in (1, 2, 3):
                    bloco(b, x, y, z, 'stone_bricks')
                b.set(x, 4, z, 'soul_lantern', hanging='false', waterlogged='false')
            continue
        r = rnd.random()
        if r < 0.10:
            continue                                      # trecho caido
        if (x + z) % 5 == 0:
            b.set(x, 1, z, 'cobblestone_wall'); b.set(x, 2, z, 'mossy_cobblestone_wall')
        else:
            b.set(x, 1, z, 'iron_bars')
    livres = [c for c in dentro if dentro[c] > 2.5 and (abs(c[0] - C) > 8 or c[1] < C - 11) and abs(c[0] - C) > 3]
    usados = []

    def longe(c, d):
        return all(max(abs(c[0] - u[0]), abs(c[1] - u[1])) >= d for u in usados)
    rnd.shuffle(livres)
    n = 0
    for c in livres:
        if n < 3 and longe(c, 5) and dentro[c] > 4:
            arvore_morta(b, rnd, *c); usados.append(c); n += 1
    n = 0
    for c in sorted(livres, key=lambda c: (c[1] % 4, rnd.random())):
        if n < 22 and longe(c, 3) and (c[0], c[1] - 2) in dentro:
            lapide(b, rnd, *c); usados.append(c); n += 1
    for c in sorted(dentro):
        if curto(b.get(c[0], 0, c[1])) == 'grass_block' and curto(b.get(c[0], 1, c[1])) == 'air' and rnd.random() < 0.18:
            b.set(c[0], 1, c[1], rnd.choice(['grass', 'grass', 'fern']))
    return n


# ================================================================== salas (mobilia)
def mobiliar(b, rnd, s, via):
    x0, z0, y = s.x, s.z, s.andar

    def livre(i, j, folga=0):
        return all((x0 + i + a, z0 + j + c) not in via for a in range(-folga, folga + 1) for c in range(-folga, folga + 1))

    def por(i, k, j, nome, **p):
        """k = altura acima do chao. Nao tapa a passagem dos tuneis."""
        if k > 2 or livre(i, j):
            bloco(b, x0 + i, y + k, z0 + j, nome, **p)
            return True

    def luz(i, j, corrente=0):
        for k in range(corrente):
            b.set(x0 + i, y + s.alto - k, z0 + j, 'chain', axis='y', waterlogged='false')
        b.set(x0 + i, y + s.alto - corrente, z0 + j, 'soul_lantern', hanging='true', waterlogged='false')

    def gente(i, j, quem):
        b.entity(x0 + i, y + 1, z0 + j, quem)

    ml, mp = s.ml, s.mp
    cantos = [(a * ml, c * mp) for a in (-1, 1) for c in (-1, 1)]
    if s.nome == 'ossario':
        for i in range(-ml, ml + 1):                      # pilhas de ossos nas paredes
            for j in (-mp, mp):
                h = rnd.choice((1, 2, 2, 3))
                for k in range(1, h + 1):
                    if livre(i, j, 1):
                        por(i, k, j, 'bone_block', axis=rnd.choice('xyz'))
                if h < 3 and rnd.random() < 0.5 and livre(i, j, 1):
                    skull(b, x0 + i, y + h + 1, z0 + j, rnd.randrange(16))
        for i in (-2, 2):
            if livre(i, 0):
                for k in range(1, s.alto + 1):
                    por(i, k, 0, 'bone_block')
        luz(0, 0); luz(-4, 1); luz(4, -1)
        gente(0, 2, M + 'corcel_ossudo')
        gente(1, 1, M + 'morto_carnical'); gente(-1, -1, M + 'morto_carnical'); gente(3, 1, M + 'morto_arqueiro')
    elif s.nome == 'capela':
        g = 1 if mp > ml else 0                           # eixo comprido

        def e(a, c):
            return (c, a) if g else (a, c)
        comp = max(ml, mp); larg = min(ml, mp)
        for c in range(-larg + 1, larg):                  # tablado do altar
            for a in (comp, comp - 1):
                por(*[(v[0], 1, v[1]) for v in [e(a, c)]][0], 'polished_andesite')
        for c in (-1, 0, 1):
            i, j = e(comp - 1, c)
            por(i, 2, j, 'deepslate_brick_slab', type='top', waterlogged='false')
            if livre(i, j):
                candle(b, x0 + i, y + 3, z0 + j, 'black')
        i, j = e(comp, 0)
        for k in (2, 3, 4):
            por(i, k, j, 'polished_blackstone_bricks')
        skull(b, x0 + i, y + 5, z0 + j, 8 if g else 4)
        for a in (-comp + 2, -comp + 4, -comp + 6, -comp + 8):
            for c in (-4, -3, -2, 2, 3, 4):
                i, j = e(a, c)
                if rnd.random() < 0.8:
                    por(i, 1, j, 'dark_oak_stairs', facing=('north' if g else 'west'), half='bottom', shape='straight', waterlogged='false')
        for a in (-4, 0, 4):
            for c in (-larg, larg):
                i, j = e(a, c)
                if livre(i, j, 1):
                    for k in range(1, s.alto + 1):
                        por(i, k, j, 'chiseled_stone_bricks' if k in (1, s.alto) else 'stone_bricks')
        for a in (-3, 1, 5):
            i, j = e(a, 0); luz(i, j, 1)
        i, j = e(comp - 3, 2); gente(i, j, M + 'morto_necromante')
        i, j = e(-1, 0); gente(i, j, M + 'morto_cavaleiro'); i, j = e(0, 1); gente(i, j, M + 'morto_arqueiro')
    elif s.nome == 'sarcofagos':
        deitado = ml > mp
        for a in (-6, -3, 3, 6) if max(ml, mp) >= 7 else (-3, 3):
            for lado in (-1, 1):
                cel = [((a, lado * t) if deitado else (lado * t, a)) for t in (2, 3)]
                if not all(livre(*c, 0) for c in cel):
                    continue
                aberto = rnd.random() < 0.4
                for c in cel:
                    por(c[0], 1, c[1], 'chiseled_stone_bricks' if not aberto else 'polished_andesite')
                    if not aberto:
                        por(c[0], 2, c[1], 'stone_brick_slab', type='bottom', waterlogged='false')
                c = cel[1]
                if aberto:
                    skull(b, x0 + c[0], y + 2, z0 + c[1], rnd.randrange(16))
                elif rnd.random() < 0.6:
                    b.set(x0 + cel[0][0], y + 1, z0 + cel[0][1], 'chest', nbt=ES.chest_loot(LOOT_TUMBA), facing=('south' if deitado and lado < 0 else 'north' if deitado else 'east' if lado < 0 else 'west'),
                          type='single', waterlogged='false')
                    b.set(x0 + cel[0][0], y + 2, z0 + cel[0][1], 'air')
        for a in (-5, 0, 5):
            luz(*((a, 0) if deitado else (0, a)))
        gente(1, 0, M + 'morto_cavaleiro'); gente(*((-4, 0) if deitado else (0, -4)), M + 'morto_carnical')
    elif s.nome == 'oficina':
        por(-ml, 1, 0, 'smithing_table'); por(-ml, 1, 1, 'stonecutter', facing='east'); por(ml, 1, -1, 'cartography_table')
        por(-ml, 1, -2, 'dark_oak_planks'); por(-ml, 1, -3, 'dark_oak_planks')
        for i, j in ((ml, 2), (ml, 3), (ml - 1, 3)):
            if livre(i, j):
                barrel(b, x0 + i, y + 1, z0 + j)
        if livre(-2, mp, 0):
            chest(b, x0 - 2, y + 1, z0 + mp, LOOT_TUMBA)
        for i in (0, 1, 2):                               # caixao em andamento
            por(i, 1, -mp, 'dark_oak_slab', type='top', waterlogged='false')
        por(-2, 1, -mp, 'red_bed', part='foot', facing='west', occupied='false') and livre(-3, -mp) and \
            por(-3, 1, -mp, 'red_bed', part='head', facing='west', occupied='false')
        luz(0, 0); luz(-3, 2); luz(3, -2)
        gente(1, 1, M + 'morto'); gente(-1, 1, M + 'morto')
    elif s.nome == 'trono':
        comp, larg = mp, ml
        sul = s.lado                                      # +1: trono no fundo em z maior
        for i in range(-3, 4):                            # estrado de 3 degraus
            for t in range(4):
                for k in range(1, 4 - t if t < 3 else 1):
                    por(i, k, sul * (comp - t), 'polished_blackstone_bricks')
        for i in range(-3, 4):
            for t in (1, 2, 3):
                bloco(b, x0 + i, y + 4 - t, z0 + sul * (comp - t), 'polished_blackstone_brick_stairs', facing='south' if sul > 0 else 'north', half='bottom', shape='straight', waterlogged='false')
        for k in (4, 5, 6, 7):                            # espaldar de ossos
            for i in (-1, 0, 1):
                if k < 7 or i == 0:
                    bloco(b, x0 + i, y + k, z0 + sul * comp, 'bone_block')
        b.set(x0, y + 4, z0 + sul * comp, 'polished_blackstone_brick_stairs', facing='south' if sul > 0 else 'north', half='bottom', shape='straight', waterlogged='false')
        for i in (-1, 1):
            skull(b, x0 + i, y + 7, z0 + sul * comp, 8 if sul > 0 else 0)
        for i in (-3, 3):
            b.set(x0 + i, y + 4, z0 + sul * comp, 'soul_lantern', hanging='false', waterlogged='false')
        for j in range(-comp + 1, comp - 3):              # tapete
            for i in (-1, 0, 1):
                bloco(b, x0 + i, y, z0 + sul * j, 'purple_wool' if i == 0 else 'gray_wool')
        for j in (-9, -5, -1, 3, 7):                      # colunas com nichos de fogo
            for i in (-6, 6):
                for a in (0, 1):
                    for k in range(1, s.alto + 1):
                        bloco(b, x0 + i + (a if i < 0 else -a), y + k, z0 + sul * j, 'chiseled_deepslate' if k in (1, 4, s.alto) else 'deepslate_bricks')
                bloco(b, x0 + i + (2 if i < 0 else -2), y + s.alto, z0 + sul * j, 'deepslate_brick_stairs', facing='west' if i < 0 else 'east', half='top', shape='straight', waterlogged='false')
                b.set(x0 + i + (2 if i < 0 else -2), y + 4, z0 + sul * j, 'soul_wall_torch', facing='east' if i < 0 else 'west')
        for j in (-7, -3, 1, 5):
            for i in (-ml, ml):                           # armaduras de pe, em pedestais entre as colunas
                if livre(i, sul * j, 1):
                    por(i, 1, sul * j, 'polished_blackstone_bricks'); skull(b, x0 + i, y + 2, z0 + sul * j, 4 if i > 0 else 12)
            luz(0, sul * j, 2)
        b.entity(x0, y + 1, z0 + sul * (comp - 6), M + 'campeao_morto')
        gente(-3, sul * 2, M + 'morto_cavaleiro'); gente(3, sul * 2, M + 'morto_cavaleiro'); gente(3, sul * 5, M + 'morto_arqueiro'); gente(-3, sul * 5, M + 'morto_arqueiro')
    elif s.nome == 'biblioteca':
        for i in range(-ml, ml + 1):
            for j in range(-mp, mp + 1):
                na_parede = abs(i) == ml or abs(j) == mp
                ilha = abs(i) == 2 and abs(j) in (1, 2, 3)
                if (na_parede and livre(i, j, 1)) or (ilha and livre(i, j)):
                    for k in range(1, (5 if na_parede else 3)):
                        r = rnd.random()
                        por(i, k, j, 'bookshelf' if r < 0.8 else 'cobweb' if r < 0.88 and k > 2 else 'dark_oak_planks')
        por(0, 1, mp - 2, 'lectern', facing='north', has_book='false', powered='false'); por(-ml + 1, 1, -mp + 1, 'brewing_stand', has_bottle_0='false', has_bottle_1='false', has_bottle_2='false')
        if livre(ml - 1, mp - 1):
            chest(b, x0 + ml - 1, y + 1, z0 + mp - 1, LOOT_LIVROS, 'west')
        luz(0, 0, 1); luz(-3, 0, 1); luz(3, 0, 1)
        gente(0, 1, M + 'morto_necromante'); gente(0, -2, M + 'morto_necromante')
    elif s.nome == 'almas':
        for (x, z) in s.celulas():
            d = math.hypot(x - x0, z - z0)
            if d <= 2.3:                                  # fogo azul no meio, rente ao chao, com beirada
                b.set(x, y - 1, z, 'soul_soil'); b.set(x, y, z, 'soul_fire'); b.blocks.pop((x, y + 1, z), None); b.set(x, y + 1, z, 'air')
            elif d <= 3.3:
                bloco(b, x, y, z, 'chiseled_deepslate'); b.set(x, y + 1, z, 'iron_bars')
        for k in range(8):
            a = k * math.tau / 8 + 0.39
            i, j = round(5.2 * math.cos(a)), round(5.2 * math.sin(a))
            if livre(i, j):
                for q in range(1, s.alto + 1):
                    por(i, q, j, 'bone_block' if q % 3 else 'chiseled_deepslate')
        gente(3, -3, M + 'corcel_ossudo')
        gente(4, 0, M + 'morto_necromante'); gente(-4, 0, M + 'morto_carnical'); gente(0, 4, M + 'morto_carnical'); gente(0, -4, M + 'morto_carnical')
    elif s.nome == 'tesouro':
        for i, j in cantos:
            if livre(i, j):
                por(i, 1, j, 'bone_block' if rnd.random() < 0.5 else 'chiseled_polished_blackstone'); candle(b, x0 + i, y + 2, z0 + j, 'yellow')
        n = 0
        for i, j, f in ((-1, mp, 'north'), (1, mp, 'north'), (-1, -mp, 'south'), (1, -mp, 'south'), (ml, 1, 'west'), (-ml, -1, 'east')):
            if n < 3 and livre(i, j):
                chest(b, x0 + i, y + 1, z0 + j, LOOT_TESOURO, f); n += 1
        luz(0, 0); gente(1, 0, M + 'morto_cavaleiro')
    elif s.nome == 'cadeia':
        comp_x = ml >= mp
        # duas celas fechadas de pedra, no lado mais longe dos tuneis; o presos nao ficam a vista dos mortos
        lado = max((-1, 1), key=lambda q: sum(livre(*((i, q * j) if comp_x else (q * j, i))) for i in range(-5, 6) for j in range(1, 5)))
        face = {(True, 1): 'north', (True, -1): 'south', (False, 1): 'west', (False, -1): 'east'}[(comp_x, lado)]
        prof = mp if comp_x else ml

        def e(a, c):
            return (a, lado * c) if comp_x else (lado * c, a)
        for a in range(-4, 5):
            for k in range(1, s.alto + 1):
                i, j = e(a, 1); bloco(b, x0 + i, y + k, z0 + j, wpick(rnd, PAREDE[N1]))
                if a in (-4, 0, 4):
                    for c in range(1, prof + 1):
                        i, j = e(a, c); bloco(b, x0 + i, y + k, z0 + j, wpick(rnd, PAREDE[N1]))
        for n, a in enumerate((-2, 2)):
            i, j = e(a, 1)
            for k, h in ((1, 'lower'), (2, 'upper')):
                b.set(x0 + i, y + k, z0 + j, 'iron_door', half=h, facing=face, hinge='left', open='false', powered='false')
            i, j = e(a + 1, 0)
            b.set(x0 + i, y + 2, z0 + j, 'lever', face='wall', facing=face, powered='false')
            i, j = e(a, prof - 1); gente(i, j, M + PRESOS[n])
            i, j = e(a + 1, prof); b.set(x0 + i, y + 1, z0 + j, 'hay_block', axis='x')
            i, j = e(a - 1, prof); b.set(x0 + i, y + 2, z0 + j, 'soul_lantern', hanging='false', waterlogged='false'); b.set(x0 + i, y + 1, z0 + j, 'cobblestone')
        i, j = e(-3, -2); luz(i, j); i, j = e(3, -2); luz(i, j)
        i, j = e(1, -2); gente(i, j, M + 'morto_carnical')
        i, j = e(5, -prof); por(i, 1, j, 'barrel', facing='up', open='false')


# ================================================================== montagem
def tracar(seed):
    rnd = random.Random(seed)
    b = ES.Build('cidade_morto')
    tumulos = cemiterio(b, rnd)
    cripta(b, rnd)
    ar = set()                                            # espaco aberto embaixo da terra
    fim_a = escada(b, C, C - 1, 0, 0, 1, 'stone_brick_stairs', ar)
    ocup = {N1: set(), N2: set()}
    for i in range(-3, 4):
        for j in range(-2, 14):
            ocup[N1].add((C + i, C - 1 + j))

    # escada do segundo andar: longe da primeira, em qualquer direcao
    for _ in range(400):
        d = rnd.choice(VIZ4)
        ex, ez = rnd.randrange(16, LADO - 16), rnd.randrange(16, LADO - 16)
        fx, fz = ex + d[0] * 12, ez + d[1] * 12
        if not (12 <= fx < LADO - 12 and 12 <= fz < LADO - 12) or math.hypot(ex - fim_a[0], ez - fim_a[1]) < 20:
            continue
        cel = {(ex + d[0] * t + i * abs(d[1]) , ez + d[1] * t + i * abs(d[0])) for t in range(-2, 15) for i in range(-3, 4)}
        if not cel & ocup[N1]:
            break
    else:
        raise RuntimeError('mortos: escada nao coube')
    corpo = {(ex + d[0] * t + i * abs(d[1]), ez + d[1] * t + i * abs(d[0])) for t in range(0, 12) for i in range(-3, 4)}
    ocup[N1] |= cel; ocup[N2] |= cel
    escada(b, ex, ez, N1, *d, 'deepslate_brick_stairs', ar)

    salas = []
    for modelo in sorted(SALAS, key=lambda s: -s.ml * s.mp):
        for _ in range(3000):
            s = modelo.girada() if rnd.random() < 0.5 and modelo.nome != 'trono' else Sala(modelo.nome, modelo.andar, modelo.ml, modelo.mp, modelo.alto, modelo.redonda)
            s.x, s.z = rnd.randrange(s.ml + 4, LADO - s.ml - 4), rnd.randrange(s.mp + 4, LADO - s.mp - 4)
            if not any(c in ocup[s.andar] for c in s.celulas(3)):
                break
        else:
            raise RuntimeError(f'mortos: {modelo.nome} nao coube')
        ocup[s.andar] |= set(s.celulas(1)); salas.append(s)

    # ---------- tuneis: arvore minima entre as salas e as escadas, mais um atalho por andar ----------
    tunel = {N1: set(), N2: set()}
    ruido = {N1: CI.Ruido(rnd, 5), N2: CI.Ruido(rnd, 5)}
    topo_b, pe_b = (ex - d[0], ez - d[1]), (ex + d[0] * 12, ez + d[1] * 12)
    linhas = []
    for andar in (N1, N2):
        dela = [s for s in salas if s.andar == andar]
        nos = [((s.x, s.z), s) for s in dela] + ([((fim_a[0], fim_a[1]), None), (topo_b, None)] if andar == N1 else [(pe_b, None)])
        ligados, resto, pares = [nos[-1]], nos[:-1], []
        while resto:
            a, c = min(((p, q) for p in ligados for q in resto), key=lambda pq: math.hypot(pq[0][0][0] - pq[1][0][0], pq[0][0][1] - pq[1][0][1]))
            pares.append((a, c)); ligados.append(c); resto.remove(c)
        soltos = [(p, q) for p in nos for q in nos if p[0] < q[0] and (p, q) not in pares and (q, p) not in pares
                  and not (p[1] and p[1].nome in ('tesouro', 'trono')) and not (q[1] and q[1].nome in ('tesouro', 'trono'))]
        pares.append(min(soltos, key=lambda pq: math.hypot(pq[0][0][0] - pq[1][0][0], pq[0][0][1] - pq[1][0][1])))
        esc = corpo | ({(C + i, C - 1 + j) for i in range(-3, 4) for j in range(-2, 12)} if andar == N1 else set())
        for (p, sp), (q, sq) in pares:
            proib = set(esc)
            for s in dela:
                if s is not sp and s is not sq:
                    proib |= set(s.celulas(2))
            proib -= {p, q}
            cam = rota(p, q, proib, ruido[andar], tunel[andar])
            linhas.append((andar, cam))
            tunel[andar] |= set(cam)
    vias = {N1: set(), N2: set()}
    for andar, cam in linhas:
        for (x, z) in cam:
            for i in (-1, 0, 1):
                for j in (-1, 0, 1):
                    c = (x + i, z + j)
                    vias[andar].add(c)
                    for k in (1, 2, 3) + ((4,) if i == 0 and j == 0 else ()):
                        ar.add((c[0], andar + k, c[1]))
    dono = {}
    for s in salas:
        for (x, z) in s.celulas():
            dono[(s.andar, x, z)] = s
            for k in range(1, s.alto + 1):
                ar.add((x, s.andar + k, z))
    for p in ar:
        if p[1] < 1 and not curto(b.get(*p) or 'x').endswith('_stairs'):
            b.set(*p, 'air')
        elif p[1] >= 1 and curto(b.get(*p) or 'air') not in ('air', 'soul_lantern'):
            b.set(*p, 'air')

    # ---------- casca ----------
    abertos = {p for p in ar if p[1] <= 0}
    for (x, y, z) in sorted(abertos):
        for i in (-1, 0, 1):
            for j in (-1, 0, 1):
                for k in (-1, 0, 1):
                    q = (x + i, y + k, z + j)
                    v = b.blocks.get(q)
                    if q[1] > 0 or q in abertos or (v and curto(v[0]) not in ('dirt',)):
                        continue
                    andar = N1 if q[1] >= N1 - 1 else N2
                    piso = k == -1 and i == j == 0 and q[1] in (N1, N2)
                    bloco(b, *q, wpick(rnd, PISO[andar] if piso else PAREDE[andar]))
    for andar in (N1, N2):                                # pisos que a ordem da casca cobriu com parede
        for (x, y, z) in abertos:
            if y == andar + 1 and curto(b.get(x, andar, z) or '') in {n for n, _ in PAREDE[andar]}:
                bloco(b, x, andar, z, wpick(rnd, PISO[andar]))
    for (x, y, z) in sorted(abertos):                     # cascalho e areia do piso precisam de apoio
        if y in (N1 + 1, N2 + 1) and (x, y - 2, z) not in b.blocks:
            bloco(b, x, y - 2, z, 'cobblestone' if y == N1 + 1 else 'cobbled_deepslate')

    # ---------- mobilia ----------
    for s in salas:
        if s.nome == 'trono':                             # o trono fica do lado oposto da entrada
            ent = [z for (x, z) in vias[N2] if (N2, x, z) not in dono and (x, z) in set(s.celulas(1))]
            s.lado = -1 if sum(ent) / max(1, len(ent)) > s.z else 1
        mobiliar(b, rnd, s, vias[s.andar])

    # ---------- tuneis: luzes, nichos, teias ----------
    n_luz = n_nicho = 0
    for andar, cam in linhas:
        for t, (x, z) in enumerate(cam):
            if (andar, x, z) in dono:
                continue
            if t % 9 == 4 and curto(b.get(x, andar + 4, z) or '') == 'air' and (x, andar + 5, z) in b.blocks:
                b.set(x, andar + 4, z, 'soul_lantern', hanging='true', waterlogged='false'); n_luz += 1
            for dx, dz in VIZ4:
                p = (x + 2 * dx, andar + 2, z + 2 * dz); atras = (x + 3 * dx, andar + 2, z + 3 * dz)
                if p in abertos or atras in abertos or (p[0], andar + 1, p[2]) in abertos or rnd.random() > 0.22 or (andar, p[0] + dx, p[2] + dz) in dono:
                    continue
                if curto(b.get(*p) or '') not in {n for n, _ in PAREDE[andar]}:
                    continue
                bloco(b, *atras, wpick(rnd, PAREDE[andar]))
                for lado in ((dz, dx), (-dz, -dx)):
                    q = (p[0] + lado[0], p[1], p[2] + lado[1])
                    if q not in b.blocks:
                        bloco(b, *q, wpick(rnd, PAREDE[andar]))
                if rnd.random() < 0.7:
                    skull(b, *p, {(0, 1): 8, (0, -1): 0, (1, 0): 4, (-1, 0): 12}[(dx, dz)])
                else:
                    candle(b, *p, 'cyan', 2)
                n_nicho += 1
    for (x, y, z) in sorted(abertos):
        teto = (x, y + 1, z) not in abertos and (x, y + 1, z) in b.blocks
        cantos = sum((x + i, y, z + j) not in abertos for i, j in VIZ4)
        if teto and cantos >= 1 and curto(b.get(x, y, z)) == 'air' and rnd.random() < 0.05 * cantos and y not in (N1 + 1, N2 + 1, N1 + 2, N2 + 2):
            b.set(x, y, z, 'cobweb')
    fora = [c for andar, cam in linhas for c in [(andar, *p) for p in cam] if c not in dono]
    rnd.shuffle(fora)
    for k, (andar, x, z) in enumerate(fora[:6]):
        b.entity(x, andar + 1, z, M + ('morto_carnical', 'morto_arqueiro', 'morto_cavaleiro')[k % 3])
    CI.desviar(b)
    b.resumo = dict(salas=len(salas), tumulos=tumulos, tuneis=sum(len(c) for _, c in linhas), luzes=n_luz, nichos=n_nicho)
    b.salas = salas
    conferir(b, salas)
    return b


def conferir(b, salas):
    """Da para ir a pe do portao do cemiterio ate o meio de toda sala, e ninguem nasce dentro de bloco."""
    passa = CI.PLANTAS | {'air', 'cobweb', 'cave_air'}

    def pisa(x, y, z):
        """Cabe em pe com os pes em y."""
        no_pe = curto(b.get(x, y, z) or 'pedra')
        return no_pe in passa and curto(b.get(x, y + 1, z) or 'pedra') in passa and curto(b.get(x, y - 1, z) or 'pedra') not in passa | {'soul_fire'}
    ini = next((C, 1, z) for z in range(LADO) if pisa(C, 1, z))
    vistos, fila = {ini}, [ini]
    while fila:
        x, y, z = fila.pop()
        for i, j in VIZ4:
            for dy in (0, 1, -1):
                q = (x + i, y + dy, z + j)
                if q not in vistos and pisa(*q):
                    vistos.add(q); fila.append(q)
    for s in salas:
        if not any((s.x + i, s.andar + 1, s.z + j) in vistos for i in range(-4, 5) for j in range(-4, 5)):
            raise RuntimeError(f'mortos: {s.nome} sem acesso')
    for (x, y, z, e) in b.entities:
        if not CI.cabe(b, x, y, z):
            raise RuntimeError(f'mortos: {e} dentro de {b.get(x, y, z)} em {(x, y, z)}')
        if not e.endswith(tuple(PRESOS)) and not any((x + i, y + k, z + j) in vistos for i in (-1, 0, 1) for j in (-1, 0, 1) for k in (-1, 0, 1)):
            raise RuntimeError(f'mortos: {e} isolado em {(x, y, z)}')


def catacumbas(seed=9300):
    erro = None
    for k in range(80):
        try:
            return tracar(seed + k)
        except RuntimeError as e:
            erro = e
    raise erro


def tumulo_solto():
    """Pedaco de cemiterio abandonado, sem catacumba."""
    rnd = random.Random(77)
    b = ES.Build('cemiterio_abandonado')
    for x in range(13):
        for z in range(13):
            if math.hypot(x - 6, z - 6) < 6.6:
                bloco(b, x, 0, z, wpick(rnd, [('grass_block', 6), ('podzol', 3), ('coarse_dirt', 2)])); b.set(x, -1, z, 'dirt')
                for y in range(1, 5):
                    b.set(x, y, z, 'air')
    arvore_morta(b, rnd, 6, 7)
    for x, z in ((3, 4), (9, 4), (3, 9), (9, 9), (6, 11)):
        lapide(b, rnd, x, z)
    b.porta = (6, -1)
    return b


def gerar(data_dir):
    p = tumulo_solto()
    CI.desviar(p)
    p.write(f'{data_dir}/structures/morto/{p.name}.nbt')
    ES.worldgen_race(data_dir, 'morto', [f'morto/{p.name}'], BIOMAS, 734512 + 7 * 1117, spacing=30, separation=10, altura=-1)
    b = catacumbas()
    b.write(f'{data_dir}/structures/morto/cidade.nbt')
    ES.worldgen_race(data_dir, 'morto', ['morto/cidade'], BIOMAS, 99123 + 7 * 7919, structure='cidade_morto', pool='morto/cidade',
                     spacing=48, separation=20, adaptation='none', altura=min(y for (_, y, _) in b.blocks))
    return b
