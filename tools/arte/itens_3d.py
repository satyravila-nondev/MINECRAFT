"""Fichas dos itens 3D. Cada funcao devolve um Model3D montado na vertical; a rotacao -45 em Z
coloca o item na mesma diagonal dos itens vanilla, entao as poses de mao padrao funcionam."""
from arte_base import Model3D, RAMPS, paint_face
from rustico import pintar_gasto
import numpy as np

DIAG = dict(angle=-45, axis='z', origin=[8, 8, 8])

TOOL_DISPLAY = {
    "thirdperson_righthand": {"rotation": [0, -90, 55], "translation": [0, 4.0, 0.5], "scale": [0.85, 0.85, 0.85]},
    "thirdperson_lefthand": {"rotation": [0, 90, -55], "translation": [0, 4.0, 0.5], "scale": [0.85, 0.85, 0.85]},
    "firstperson_righthand": {"rotation": [0, -90, 25], "translation": [1.13, 3.2, 1.13], "scale": [0.68, 0.68, 0.68]},
    "firstperson_lefthand": {"rotation": [0, 90, -25], "translation": [1.13, 3.2, 1.13], "scale": [0.68, 0.68, 0.68]},
    "gui": {"rotation": [-20, 30, 0], "translation": [0, 0, 0], "scale": [0.78, 0.78, 0.78]},
    "ground": {"rotation": [0, 0, 0], "translation": [0, 2, 0], "scale": [0.5, 0.5, 0.5]},
    "fixed": {"rotation": [0, 180, 0], "translation": [0, 0, 0], "scale": [0.85, 0.85, 0.85]},
}


def tool_display(gui_scale=0.78):
    d = {k: dict(v) for k, v in TOOL_DISPLAY.items()}
    d['gui'] = {"rotation": [-20, 30, 0], "translation": [0, 0, 0], "scale": [gui_scale] * 3}
    return d


# ------------------------------------------------------------------ Martelo-Picareta Kobold
def martelo_kobold():
    m = Model3D('martelo_kobold', rotation=DIAG)
    m.box('pomo', [6.75, -3.5, 6.75], [9.25, -2, 9.25], 'copper')
    m.box('cabo', [7.25, -2, 7.25], [8.75, 12, 8.75], 'wood', hide=('up', 'down'))
    m.box('empunhadura', [7.0, -1.5, 7.0], [9.0, 4.5, 9.0], 'leather')
    m.box('anel', [7.0, 8, 7.0], [9.0, 9, 9.0], 'copper')
    m.box('soquete', [6.5, 11.5, 6.5], [9.5, 16, 9.5], 'copper')
    m.box('cabeca_martelo', [2.5, 12, 6.25], [6.5, 15.5, 9.75], 'steel', hide=('east',))
    m.box('face_martelo', [1.5, 11.5, 5.75], [2.5, 16, 10.25], 'dsteel')
    m.box('gema_frente', [3.5, 12.75, 9.75], [5.5, 14.75, 10.25], 'amethyst', hide=('north',))
    m.box('gema_tras', [3.5, 12.75, 5.75], [5.5, 14.75, 6.25], 'amethyst', hide=('south',))
    m.box('braco_picareta', [9.5, 12.5, 7.0], [12.5, 15, 9.0], 'steel', hide=('west',))
    m.box('cristal_1', [12.5, 12.75, 7.25], [15, 14.5, 8.75], 'amethyst', hide=('west',))
    m.box('cristal_2', [15, 12.6, 7.5], [17, 13.85, 8.5], 'amethyst', hide=('west',))
    m.box('cristal_ponta', [17, 12.6, 7.75], [18.5, 13.3, 8.25], 'amethyst', hide=('west',))
    m.box('cristal_topo', [7.25, 16, 7.25], [8.75, 18.75, 8.75], 'amethyst', hide=('down',))
    m.box('rebite_frente', [7.5, 13.25, 9.5], [8.5, 14.25, 9.85], 'steel', hide=('north',))
    m.box('rebite_tras', [7.5, 13.25, 6.15], [8.5, 14.25, 6.5], 'steel', hide=('south',))
    return m, tool_display(0.78)


# ------------------------------------------------------------------ Machado Runico Anao
def rune_painter(mat, face, w, h, seed, e=None):
    """Placa de aco escuro com runa brilhante gravada."""
    img = pintar_gasto('dsteel', face, w, h, seed)
    glyph = ["..#..",
             ".###.",
             "#.#.#",
             "..#..",
             ".#.#.",
             "#...#"]
    gh, gw = len(glyph), len(glyph[0])
    oy, ox = max(0, (h - gh) // 2), max(0, (w - gw) // 2)
    for y, r in enumerate(glyph):
        for x, ch in enumerate(r):
            if ch == '#' and 0 <= oy + y < h and 0 <= ox + x < w:
                img[oy + y, ox + x, :3] = RAMPS['rune'][4 if y < 3 else 3]
    return img


def machado_anao():
    m = Model3D('machado_anao', rotation=DIAG)
    m.box('pomo', [6.75, -3.5, 6.75], [9.25, -2, 9.25], 'gold')
    m.box('cabo', [7.25, -2, 7.25], [8.75, 15, 8.75], 'darkwood', hide=('up', 'down'))
    m.box('empunhadura', [7.0, -1.5, 7.0], [9.0, 4.5, 9.0], 'brownleather')
    m.box('anel', [7.0, 7.5, 7.0], [9.0, 8.5, 9.0], 'gold')
    m.box('soquete', [6.5, 11.5, 6.5], [9.5, 15.5, 9.5], 'steel')
    m.box('tampa', [7.0, 16, 7.0], [9.0, 17, 9.0], 'gold', hide=('down',))
    # lamina em degraus: afina e cresce em direcao ao fio (forma de meia-lua)
    m.box('lamina_base', [4.0, 11, 7.3], [6.5, 16, 8.7], 'steel', hide=('east',))
    m.box('lamina_2', [2.0, 10, 7.45], [4.0, 17, 8.55], 'steel', hide=('east',))
    m.box('lamina_3', [0.0, 9, 7.6], [2.0, 18, 8.4], 'steel', hide=('east',))
    m.box('fio', [-1.25, 8, 7.75], [0.0, 19, 8.25], 'silver', hide=('east',))
    m.box('ponta_baixo', [-1.0, 6.75, 7.8], [0.25, 8, 8.2], 'silver', hide=('up',))
    m.box('ponta_cima', [-1.0, 19, 7.8], [0.25, 20.25, 8.2], 'silver', hide=('down',))
    m.box('runa_frente', [2.25, 11.5, 8.55], [5.75, 15.5, 8.8], 'rune', hide=('north',), painter=rune_painter)
    m.box('runa_tras', [2.25, 11.5, 7.2], [5.75, 15.5, 7.45], 'rune', hide=('south',), painter=rune_painter)
    m.box('espigao', [9.5, 12.5, 7.5], [11.5, 14.5, 8.5], 'dsteel', hide=('west',))
    m.box('espigao_ponta', [11.5, 13, 7.75], [12.75, 14, 8.25], 'steel', hide=('west',))
    return m, tool_display(0.74)


# ------------------------------------------------------------------ Lanca Lizardfolk
def lanca_lizardfolk():
    m = Model3D('lanca_lizardfolk', rotation=DIAG)
    m.box('ponteira', [7.0, -9, 7.0], [9.0, -7.5, 9.0], 'bone')
    m.box('haste', [7.25, -7.5, 7.25], [8.75, 16, 8.75], 'swampwood', hide=('up', 'down'))
    m.box('amarra_baixo', [7.1, -3, 7.1], [8.9, 2, 8.9], 'scales')
    m.box('amarra_cima', [7.1, 13, 7.1], [8.9, 16, 8.9], 'scales')
    m.box('anel_osso', [6.9, 15.5, 6.9], [9.1, 16.5, 9.1], 'bone')
    m.box('ponta_1', [6.5, 16.5, 7.4], [9.5, 18.5, 8.6], 'bone')
    m.box('ponta_2', [6.0, 18.5, 7.5], [10.0, 21, 8.5], 'bone', hide=('down',))
    m.box('ponta_3', [6.5, 21, 7.6], [9.5, 23, 8.4], 'bone', hide=('down',))
    m.box('ponta_4', [7.25, 23, 7.7], [8.75, 24.5, 8.3], 'bone', hide=('down',))
    m.box('ponta_5', [7.6, 24.5, 7.8], [8.4, 25.5, 8.2], 'bone', hide=('down',))
    m.box('gema', [7.4, 19, 8.5], [8.6, 20.5, 8.75], 'emerald', hide=('north',))
    m.box('gema_tras', [7.4, 19, 7.25], [8.6, 20.5, 7.5], 'emerald', hide=('south',))
    m.box('farpa_esq', [5.25, 16.75, 7.65], [6.5, 17.5, 8.35], 'bone', hide=('east',))
    m.box('farpa_dir', [9.5, 16.75, 7.65], [10.75, 17.5, 8.35], 'bone', hide=('west',))
    return m, tool_display(0.58)


# ------------------------------------------------------------------ Escudo Goblin
def shield_halfwidth(y):
    """Meia-largura do escudo (formato heater) na altura y, centro em x=8."""
    if y > 15.5 or y < 0.5:
        return 0.0
    if y >= 7:
        return 6.0
    return 6.0 * ((y - 0.5) / 6.5) ** 0.8


def shield_inside(x, y):
    return abs(x - 8) <= shield_halfwidth(y)


def shield_painter(mat, face, w, h, seed, e=None):
    """Frente/verso: tabuas pintadas, aro de ferro seguindo a silhueta, rebites. Laterais: ferro."""
    if face not in ('south', 'north'):
        return paint_face('goblinsteel', face, w, h, seed)
    rnd = np.random.default_rng(seed)
    img = np.zeros((h, w, 4))
    img[..., 3] = 255
    f, t = e['f'], e['t']
    steel = RAMPS['goblinsteel']
    for py in range(h):
        for px in range(w):
            u = (px + 0.5) / w
            gx = f[0] + (u if face == 'south' else 1 - u) * (t[0] - f[0])
            gy = t[1] - (py + 0.5) / h * (t[1] - f[1])
            shade = 3 + (1 if gy > 12 else 0) - (1 if gy < 4 else 0) + (1 if rnd.random() < 0.12 else 0) \
                - (1 if rnd.random() < 0.1 else 0)
            img[py, px, :3] = RAMPS['goblinpaint'][max(0, min(5, shade))]
            if int(gx * 2) % 5 == 0:
                img[py, px, :3] = RAMPS['goblinpaint'][1]          # junta das tabuas
            d = 0.9
            if not (shield_inside(gx - d, gy) and shield_inside(gx + d, gy) and shield_inside(gx, gy + d) and shield_inside(gx, gy - d)):
                top = shield_inside(gx, gy - d) and not shield_inside(gx, gy + d)
                img[py, px, :3] = steel[4 if top else 3]
            elif rnd.random() < 0.035:
                img[py, px, :3] = RAMPS['wood'][3]                  # arranhao
    return img


def escudo_goblin():
    m = Model3D('escudo_goblin', rotation=None)
    bands = [(0.5, 2.0), (2.0, 3.5), (3.5, 5.0), (5.0, 6.5), (6.5, 15.5)]
    for k, (y0, y1) in enumerate(bands):
        hw = shield_halfwidth(min(y1, 7.0) if y1 <= 7 else 7.0) if k < 4 else 6.0
        hw = max(1.0, round(hw * 2) / 2)
        m.box(f'placa_{k}', [8 - hw, y0, 7], [8 + hw, y1, 9], 'goblinpaint', painter=shield_painter)
    m.box('umbo', [6, 7, 9], [10, 11, 10.5], 'goblinsteel', hide=('north',))
    m.box('espinho', [7, 8, 10.5], [9, 10, 11.75], 'steel', hide=('north',))
    m.box('espinho_ponta', [7.5, 8.5, 11.75], [8.5, 9.5, 12.5], 'silver', hide=('north',))
    m.box('chifre_esq_1', [1.9, 15.5, 7.6], [2.9, 17, 8.4], 'bone', hide=('down',))
    m.box('chifre_esq_2', [1.15, 17, 7.7], [2.15, 18.25, 8.3], 'bone', hide=('down',))
    m.box('chifre_dir_1', [13.1, 15.5, 7.6], [14.1, 17, 8.4], 'bone', hide=('down',))
    m.box('chifre_dir_2', [13.85, 17, 7.7], [14.85, 18.25, 8.3], 'bone', hide=('down',))
    m.box('alca', [6.5, 5.5, 5.75], [9.5, 12.5, 7], 'brownleather', hide=('south',))
    display = {
        "thirdperson_righthand": {"rotation": [0, 90, 0], "translation": [0, 3, -1], "scale": [0.9, 0.9, 0.9]},
        "thirdperson_lefthand": {"rotation": [0, 90, 0], "translation": [0, 3, -1], "scale": [0.9, 0.9, 0.9]},
        "firstperson_righthand": {"rotation": [0, 180, 5], "translation": [-3, 1, -2], "scale": [0.9, 0.9, 0.9]},
        "firstperson_lefthand": {"rotation": [0, 180, 5], "translation": [3, 1, -2], "scale": [0.9, 0.9, 0.9]},
        "gui": {"rotation": [15, -25, -5], "translation": [0, 0, 0], "scale": [0.72, 0.72, 0.72]},
        "ground": {"rotation": [0, 0, 0], "translation": [0, 2, 0], "scale": [0.5, 0.5, 0.5]},
        "fixed": {"rotation": [0, 180, 0], "translation": [0, 0, 0], "scale": [0.8, 0.8, 0.8]},
    }
    blocking = {
        "thirdperson_righthand": {"rotation": [45, 135, 0], "translation": [0, 4, -1], "scale": [0.9, 0.9, 0.9]},
        "thirdperson_lefthand": {"rotation": [45, 135, 0], "translation": [0, 4, -1], "scale": [0.9, 0.9, 0.9]},
        "firstperson_righthand": {"rotation": [0, 180, -5], "translation": [-6, 4, -4], "scale": [0.9, 0.9, 0.9]},
        "firstperson_lefthand": {"rotation": [0, 180, -5], "translation": [6, 4, -4], "scale": [0.9, 0.9, 0.9]},
    }
    return m, display, blocking


ALL_3D = [martelo_kobold, machado_anao, lanca_lizardfolk]
