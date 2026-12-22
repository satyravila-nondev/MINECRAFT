"""Fichas dos sprites 2D (16x16) e das texturas de armadura no corpo (64x32)."""
import math
import random

import numpy as np

from PIL import Image

from arte_base import RAMPS, sprite

EMPTY = ['.' * 16] * 16


# ------------------------------------------------------------------ Adaga Goblin
def adaga_goblin():
    px = {}
    for k in range(7):
        x, y = 6 + k, 9 - k
        px[(x, y)] = 'goblinsteel'
        px[(x + 1, y)] = 'goblinsteel'
        px[(x, y - 1)] = 'silver'
    px[(13, 2)] = 'silver'
    px[(14, 1)] = 'silver'
    for (x, y) in [(3, 8), (4, 9), (5, 10), (6, 11), (7, 12)]:
        px[(x, y)] = 'copper'
    for (x, y) in [(4, 11), (3, 12), (2, 13), (4, 12), (3, 13)]:
        px[(x, y)] = 'leather'
    for (x, y) in [(1, 14), (2, 14), (1, 15)]:
        px[(x, y)] = 'bone'
    return sprite(EMPTY, {}, extra=px)


# ------------------------------------------------------------------ Arco Elfico
def arco_elfo(pull=0):
    px = {}
    cx, cy = 4.0, 11.0
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - cx, y - cy)
            ang = math.degrees(math.atan2(x - cx, cy - y))      # 0 = cima, 90 = direita
            if 8.3 <= d <= 9.7 and -2 <= ang <= 92:
                if ang < 13 or ang > 77:
                    px[(x, y)] = 'cloth'                          # pontas em folha
                elif 38 <= ang <= 52:
                    px[(x, y)] = 'brownleather'                   # empunhadura
                else:
                    px[(x, y)] = 'silver'
    a, b = (4, 3), (12, 11)
    if pull == 0:
        pts = line(a, b)
    else:
        vx, vy = round(8 - 1.3 * pull), round(7 + 1.3 * pull)
        pts = line(a, (vx, vy)) + line((vx, vy), b)
        for i in range(1, 9):
            px[(vx + i, vy - i)] = 'wood' if i < 7 else 'silver'
        px[(vx + 8, vy - 7)] = 'silver'
        px[(vx - 1, vy)] = 'bone'
        px[(vx, vy + 1)] = 'bone'
    for p in pts:
        if p not in px or px[p] == 'silver' and pull:
            px[p] = 'string'
    return sprite(EMPTY, {}, extra=px)


def line(a, b):
    (x0, y0), (x1, y1) = a, b
    n = max(abs(x1 - x0), abs(y1 - y0))
    return [(round(x0 + (x1 - x0) * i / n), round(y0 + (y1 - y0) * i / n)) for i in range(n + 1)]


# ------------------------------------------------------------------ Emblemas
GLYPHS = {
    'goblin': (['#.....#',
                '##...##',
                '.#...#.',
                '.##.##.',
                '..###..'], 'bone'),
    'kobold': (['...#...',
                '..###..',
                '.#####.',
                '.#####.',
                '..###..',
                '...#...'], 'amethyst'),
    'lizardfolk': (['..###..',
                    '.##S##.',
                    '###S###',
                    '.##S##.',
                    '..###..'], 'bone'),
    'anao': (['#######',
              '.#####.',
              '..###..',
              '..###..',
              '.#####.'], 'dsteel'),
    'elfo': (['....##.',
              '...###.',
              '..####.',
              '.####..',
              '.###...',
              '#.#....'], 'cloth'),
    'orc': (['##.#.##',
             '#######',
             '##.#.##',
             '...#...',
             '...#...',
             '...#...'], 'bone'),
    'morto': (['.#####.',
               '#######',
               '#SS#SS#',
               '###S###',
               '.#####.',
               '.#S#S#.'], 'bone'),
    'exilado': (['...#...', '..###..', '.##S##.', '###S###', '.##S##.', '..###..', '...#...'], 'prisma'),
}
DISK = {'goblin': 'goblinpaint', 'kobold': 'copper', 'lizardfolk': 'scales', 'anao': 'gold', 'elfo': 'silver', 'orc': 'redcloth', 'morto': 'mortalha', 'exilado': 'bluecloth'}
RING = {'goblin': 'copper', 'kobold': 'gold', 'lizardfolk': 'bone', 'anao': 'dsteel', 'elfo': 'gold', 'orc': 'ferrugem', 'morto': 'alma', 'exilado': 'gold'}


def emblema(race):
    px = {}
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            if d <= 7.3:
                px[(x, y)] = RING[race] if d > 5.8 else DISK[race]
    rows, mat = GLYPHS[race]
    oy, ox = 8 - (len(rows) + 1) // 2, 4
    for y, r in enumerate(rows):
        for x, ch in enumerate(r):
            if ch == '#':
                px[(ox + x, oy + y)] = mat
            elif ch == 'S':
                px[(ox + x, oy + y)] = 'dsteel'
    return sprite(EMPTY, {}, extra=px)


ELO = ["................",
       ".....FFFFFF.....",
       "....FFFFFFFF....",
       "...FFF....FFF...",
       "...FF..TT..FF...",
       "...FF.TTTT.FF...",
       "...FFFTTTTFFF...",
       "....FFFTTFFF....",
       "....FFFTTFFF....",
       "...FFFTTTTFFF...",
       "...FF.TTTT.FF...",
       "...FF..TT..FF...",
       "...FFF....FFF...",
       "....FFFFFFFF....",
       ".....FFFFFF.....",
       "................"]


def elo_maldito():
    """Material do Pudge: dois elos de ferro podre com carne presa no meio."""
    return sprite(ELO, {'F': 'ferrugem', 'T': 'tripa'})


LASCA = ["................",
         "..........SS....",
         ".........SRRS...",
         "........SRRRS...",
         ".......SRRRRS...",
         "......SRRRDRS...",
         ".....SRRRDDRS...",
         "....SRRRRDRS....",
         "...SRRRRDRRS....",
         "...SRRRDDRS.....",
         "..SRRRRDRRS.....",
         "..SRRRDRRS......",
         "..SRRRRRS.......",
         "...SRRRS........",
         "....SSS.........",
         "................"]


def lasca_rubra():
    """Material do Axe: um pedaco da lamina dele, vermelho por dentro."""
    return sprite(LASCA, {'S': 'silver', 'R': 'rubra', 'D': 'tripa'})


CORACAO = ["................",
           ".....GG..GG.....",
           "...GGWGGGGGGG...",
           "..GGWWGGGRGGGG..",
           "..GWWGGGRRGGGG..",
           "..GWGGGRRRRGGG..",
           "..GGGGGRRRRRGG..",
           "..GGGGRRRRRRGG..",
           "...GGGRRRRRGG...",
           "...GGGGRRRRGG...",
           "....GGGRRRGG....",
           ".....GGGRGG.....",
           "......GGGG......",
           ".......GG.......",
           "................",
           "................"]


def coracao_gelido():
    """Material do Lich: o coracao dele, preso no gelo e ainda roxo por dentro."""
    return sprite(CORACAO, {'G': 'geada', 'W': 'white', 'R': 'purplecloth'})


GARRA = ["................",
         "............PP..",
         "..........PPPP..",
         ".......OOPPPPP..",
         "......OOOOPPPP..",
         ".....OOOOOOPP...",
         "....OOOOOOE.....",
         "....OOOOOE......",
         "...OOOOOE.......",
         "...OOOOE........",
         "...OOOE.........",
         "...OOO..........",
         "...OO...........",
         "...OO...........",
         "....O...........",
         "................"]


def garra_ancestral():
    """Material do Lone Druid: garra de urso com o pelo ainda na raiz e uma linha de runa acesa por dentro."""
    return sprite(GARRA, {'P': 'ursopelo', 'O': 'bone', 'E': 'emerald'})


CRESCENTE = ["................",
             ".......LLL......",
             ".....LLLLG......",
             "....LLLG........",
             "...LLLG.........",
             "...LLG.......G..",
             "..LLLG......GGG.",
             "..LLLG.......G..",
             "..LLLG..........",
             "..LLLLG.........",
             "...LLLG.........",
             "...LLLLG....G...",
             "....LLLLGGGGL...",
             ".....LLLLLLL....",
             ".......LLL......",
             "................"]


def fragmento_lunar():
    """Material da Mirana: um pedaco de lua, com o fio de dentro aceso."""
    return sprite(CRESCENTE, {'L': 'luar', 'G': 'geada'})


def flecha_lunar():
    """Textura da Flecha Lunar no formato da flecha do jogo (32x32): haste de lado em cima, penas de frente embaixo."""
    img = Image.new('RGBA', (32, 32), (0, 0, 0, 0))
    claro, meio, fundo = (248, 252, 255, 255), (176, 232, 248, 255), (92, 120, 184, 255)
    for x in range(16):
        img.putpixel((x, 2), claro if x > 10 else meio)
    for x, ys in {0: (0, 4), 1: (0, 1, 3, 4), 2: (1, 3), 3: (1, 3), 12: (1, 3), 13: (1, 3), 11: (0, 4), 14: ()}.items():
        for y in ys:
            img.putpixel((x, y), meio if x > 9 else fundo)
    for i in range(5):
        img.putpixel((i, 5 + i), fundo); img.putpixel((4 - i, 5 + i), fundo)
    img.putpixel((2, 7), claro)
    return img


# ------------------------------------------------------------------ Icones de armadura
BOTAS = ["................",
         "................",
         "................",
         "..CCCC...CCCC...",
         "..LLLL...LLLL...",
         "..LLLL...LLLL...",
         "..LALL...LALL...",
         "..LLLL...LLLL...",
         "..LLLL...LLLL...",
         "..LLLLL..LLLLL..",
         "..LLLLLC.LLLLLC.",
         "..LLLLLC.LLLLLC.",
         "..SSSSSS.SSSSSS.",
         "................",
         "................",
         "................"]
CALCAS = ["................",
          "...KKKKEEKKKK...",
          "...ZZZZZZZZZZ...",
          "...ZZZZZZZZZZ...",
          "...ZZZZZZZZZZ...",
          "...ZZZZ..ZZZZ...",
          "...ZZZZ..ZZZZ...",
          "...ZZZZ..ZZZZ...",
          "...ZZZZ..ZZZZ...",
          "...ZZZZ..ZZZZ...",
          "...ZZZZ..ZZZZ...",
          "...ZZZZ..ZZZZ...",
          "...ZZZZ..ZZZZ...",
          "...KKKK..KKKK...",
          "................",
          "................"]
PEITORAL = ["................",
            ".PPP........PPP.",
            "PPPPP......PPPPP",
            "PPPPSSSSSSSSPPPP",
            ".PPSSSSSSSSSSPP.",
            "..SSSSSRRSSSSS..",
            "...SSSRRRRSSS...",
            "...SSSSRRSSSS...",
            "...GGGGGGGGGG...",
            "...SSSSSSSSSS...",
            "...SSSSSSSSSS...",
            "...DDDDDDDDDD...",
            "....SSSSSSSS....",
            "................",
            "................",
            "................"]
CAPACETE = ["................",
            "................",
            ".......LL.......",
            "......LLLL......",
            ".....SSLLSS.....",
            "....SSSSSSSS....",
            "...SSSSSSSSSS...",
            ".W.SSSSEESSSS.W.",
            "WWWSSSSSSSSSSWWW",
            ".WWSSDDDDDDSSWW.",
            "..WSSD....DSSW..",
            "...SSD....DSS...",
            "...SS......SS...",
            "................",
            "................",
            "................"]


def icones_armadura():
    return {
        'botas_kobold': sprite(BOTAS, {'C': 'copper', 'L': 'brownleather', 'A': 'amethyst', 'S': 'leather'}),
        'calcas_lizardfolk': sprite(CALCAS, {'K': 'bone', 'E': 'emerald', 'Z': 'scales'}),
        'peitoral_anao': sprite(PEITORAL, {'P': 'gold', 'S': 'steel', 'R': 'rune', 'G': 'gold', 'D': 'dsteel'}),
        'capacete_elfo': sprite(CAPACETE, {'L': 'cloth', 'S': 'silver', 'W': 'cloth', 'E': 'emerald', 'D': 'dsteel'}),
    }


# ==================================================================================
#  Armadura no corpo (64x32)
# ==================================================================================
def box_faces(u, v, w, h, d):
    return {'up': (u + d, v, w, d), 'down': (u + d + w, v, w, d), 'west': (u, v + d, d, h),
            'south': (u + d, v + d, w, h), 'east': (u + d + w, v + d, d, h), 'north': (u + 2 * d + w, v + d, w, h)}


HEAD = box_faces(0, 0, 8, 8, 8)
BODY = box_faces(16, 16, 8, 12, 4)
ARM = box_faces(40, 16, 4, 12, 4)
LEG = box_faces(0, 16, 4, 12, 4)


def fill(img, rect, mat, rows=None, tone=None, pattern=None, seed=0):
    x0, y0, w, h = rect
    rnd = random.Random(seed)
    ramp = RAMPS[mat]
    n = len(ramp)
    r0, r1 = rows if rows else (0, h)
    for y in range(r0, r1):
        for x in range(w):
            v = (n - 1) * 0.5 if tone is None else tone
            if y == r0:
                v += 1.1
            if y == r1 - 1:
                v -= 1.0
            if x == 0:
                v += 0.4
            if x == w - 1:
                v -= 0.4
            if pattern:
                v += pattern(x, y, rnd) * (n - 1)
            img[y0 + y, x0 + x, :3] = ramp[int(round(max(0, min(n - 1, v))))]
            img[y0 + y, x0 + x, 3] = 255


def scales_pat(x, y, rnd):
    return 0.14 if (y % 2 == 0 and (x + y // 2) % 2 == 0) else (-0.08 if y % 2 else 0)


def noise(x, y, rnd):
    return 0.06 * (rnd.random() - 0.5)


def armor_kobold():
    l1 = np.zeros((32, 64, 4))
    for k, (face, rect) in enumerate(LEG.items()):
        if face == 'up':
            continue
        if face == 'down':
            fill(l1, rect, 'leather', seed=k)
            continue
        fill(l1, rect, 'brownleather', rows=(6, 12), pattern=noise, seed=k)
        fill(l1, rect, 'copper', rows=(5, 6), seed=k)               # punho de cobre
        x0, y0, w, h = rect
        if face == 'south':
            fill(l1, rect, 'copper', rows=(10, 12), seed=k)          # biqueira
        if face in ('west', 'east'):
            l1[y0 + 8, x0 + 1, :3] = RAMPS['amethyst'][5]            # tacha de ametista
            l1[y0 + 8, x0 + 1, 3] = 255
    return l1, np.zeros((32, 64, 4))


def armor_lizardfolk():
    l2 = np.zeros((32, 64, 4))
    for k, (face, rect) in enumerate(LEG.items()):
        if face in ('up', 'down'):
            continue
        fill(l2, rect, 'scales', pattern=scales_pat, seed=k)
        fill(l2, rect, 'bone', rows=(11, 12), seed=k)
    for k, (face, rect) in enumerate(BODY.items()):
        if face in ('up', 'down'):
            continue
        fill(l2, rect, 'scales', rows=(7, 12), pattern=scales_pat, seed=k)
        fill(l2, rect, 'bone', rows=(7, 8), seed=k)                  # cinto de osso
        if face == 'south':
            x0, y0, w, h = rect
            for dx in (3, 4):
                l2[y0 + 7, x0 + dx, :3] = RAMPS['emerald'][4]
    return np.zeros((32, 64, 4)), l2


def armor_anao():
    l1 = np.zeros((32, 64, 4))
    for k, (face, rect) in enumerate(BODY.items()):
        if face in ('up', 'down'):
            fill(l1, rect, 'gold', seed=k)
            continue
        fill(l1, rect, 'steel', pattern=noise, seed=k)
        fill(l1, rect, 'gold', rows=(0, 1), seed=k)                  # gola
        fill(l1, rect, 'gold', rows=(7, 8), seed=k)                  # faixa
        fill(l1, rect, 'dsteel', rows=(8, 10), seed=k)               # cinto
        if face == 'south':
            x0, y0, w, h = rect
            rune = ["..##..", ".####.", "..##..", ".#..#."]
            for y, r in enumerate(rune):
                for x, ch in enumerate(r):
                    if ch == '#':
                        l1[y0 + 2 + y, x0 + 1 + x, :3] = RAMPS['rune'][4 if y < 2 else 3]
    for k, (face, rect) in enumerate(ARM.items()):
        if face == 'down':
            continue
        if face == 'up':
            fill(l1, rect, 'gold', seed=k)
            continue
        fill(l1, rect, 'gold', rows=(0, 4), seed=k)                  # ombreira
        fill(l1, rect, 'dsteel', rows=(4, 5), seed=k)
        fill(l1, rect, 'steel', rows=(5, 10), pattern=noise, seed=k)
        fill(l1, rect, 'gold', rows=(10, 11), seed=k)
    return l1, np.zeros((32, 64, 4))


def armor_elfo():
    l1 = np.zeros((32, 64, 4))
    for k, (face, rect) in enumerate(HEAD.items()):
        x0, y0, w, h = rect
        if face == 'down':
            continue
        if face == 'up':
            fill(l1, rect, 'silver', seed=k)
            for y in range(h):
                for x in (3, 4):
                    l1[y0 + y, x0 + x, :3] = RAMPS['cloth'][4 if y < 4 else 3]   # crista de folha
            continue
        if face == 'south':
            fill(l1, rect, 'silver', rows=(0, 3), seed=k)
            for y in range(3, 8):
                for x in (0, 7):
                    l1[y0 + y, x0 + x, :3] = RAMPS['silver'][2]
                    l1[y0 + y, x0 + x, 3] = 255
            for x in (3, 4):
                l1[y0 + 1, x0 + x, :3] = RAMPS['emerald'][5 if x == 3 else 4]
            continue
        fill(l1, rect, 'silver', rows=(0, 7) if face != 'north' else (0, 8), seed=k)
        if face in ('west', 'east'):
            wing = [".....##", "...####", ".######", "...####"]
            for y, r in enumerate(wing):
                for x, ch in enumerate(r):
                    if ch == '#':
                        xx = x if face == 'east' else w - 1 - x
                        l1[y0 + 1 + y, x0 + xx, :3] = RAMPS['cloth'][4 if y < 2 else 3]
    return l1, np.zeros((32, 64, 4))


ARMORS = {'kobold': armor_kobold, 'lizardfolk': armor_lizardfolk, 'anao': armor_anao, 'elfo': armor_elfo}
