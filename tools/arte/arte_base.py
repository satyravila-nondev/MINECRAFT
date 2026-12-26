"""
Base do gerador de arte do Crônicas de Octária.

- Paletas (rampas de cor) por material
- Pintura de faces com iluminacao embutida (modelos 3D)
- Montagem do atlas de textura e do JSON de modelo do Minecraft
- Sprites 2D com sombreamento automatico (bevel) e contorno colorido
- Renderizador de previa por ray casting (mesmo sombreamento por face do Minecraft)
"""
import json
import math
import os
import random

import numpy as np
from PIL import Image


def hx(s):
    s = s.lstrip('#')
    return np.array([int(s[i:i + 2], 16) for i in (0, 2, 4)], float)


# Rampas do mais escuro para o mais claro
RAMPS_HEX = {
    'wood':      ['24130A', '3E2211', '5A3319', '784723', '96602F', 'B47F4A'],
    'darkwood':  ['180D08', '2A170D', '3D2314', '54321D', '6E4428', '8A5A38'],
    'swampwood': ['141A12', '22301E', '33462A', '4A5E37', '647A47', '82985C'],
    'leather':   ['1A0C0A', '331713', '4F241C', '6B3325', '874530', 'A35E45'],
    'brownleather': ['1C120B', '332015', '4C3120', '66442D', '81593B', '9C714D'],
    'copper':    ['451C0E', '733114', 'A04B1F', 'C66B2C', 'E08E43', 'F5BA79'],
    'patina':    ['1D4741', '2C685C', '428B7A', '63B09A'],
    'gold':      ['4A2E08', '7A4E10', 'A9741A', 'D39F2A', 'EEC54C', 'FFE69A'],
    'steel':     ['20242C', '373D48', '535B68', '757E8C', '9AA3B0', 'C6CDD7'],
    'dsteel':    ['14161C', '23272F', '333844', '474F5E', '5F6879', '7D869B'],
    'silver':    ['2B3138', '48525C', '6A7682', '919CA7', 'BAC3CB', 'E6ECF0'],
    'amethyst':  ['28113F', '421E68', '613190', '834DBB', 'A677DA', 'CFB0F4', 'F2E8FF'],
    'emerald':   ['0A2E1A', '0F4A28', '17703A', '24994F', '43C26C', '8CEBA6', 'E4FFEC'],
    'rune':      ['0B3A44', '12606F', '1E8FA3', '35BDD2', '7AE6F2', 'D8FBFF'],
    'bone':      ['3D3423', '5E5338', '847856', 'A89D78', 'CBC29E', 'EBE5C8'],
    'scales':    ['0C2B26', '154339', '1F5E50', '2B7B69', '3F9A84', '6CC2A8'],
    'goblinpaint': ['13250C', '1F3A13', '2E541C', '416F27', '578C34', '78AE4A'],
    'goblinsteel': ['1E2620', '323E35', '4A584D', '687867', '8C9C88', 'B9C8B2'],
    'cloth':     ['1D3B26', '2A5636', '3A7349', '50925E', '6DB279', '97D19E'],
    'string':    ['8A8A8A', 'B5B5B5', 'D8D8D8', 'F2F2F2'],
    'white':     ['FFFFFF'],
    'goblinskin': ['1F3311', '2F4C1A', '426826', '578533', '6FA343', '8FC25C'],
    'koboldskin': ['2A1A2E', '402845', '58395E', '714D78', '8C6493', 'AA80B0'],
    'lizardskin': ['0F2A22', '1A4034', '275A49', '357561', '48927A', '68B097'],
    'lizardcrest': ['5A1E0C', '8A3214', 'B84E1E', 'DE7230', 'F29A50', 'FFC888'],
    'dwarfskin': ['4A2A1C', '6E4030', '925A44', 'B4765A', 'D09474', 'E8B494'],
    'elfskin':   ['5E4A40', '857062', 'AC9584', 'CCB6A4', 'E4D2C2', 'F6EADF'],
    'beard':     ['3A140A', '5A2010', '7E3016', 'A2441E', 'C25E2C', 'DA7E44'],
    'elfhair':   ['6E6248', '958866', 'BDB088', 'DCD2A8', 'EEE8C8', 'FBF8E6'],
    'redcloth':  ['3A0E10', '5A1618', '7E2224', 'A23032', 'C24646', 'DA6A66'],
    'bluecloth': ['10203A', '182E54', '243F70', '33548E', '4A6EAA', '6E90C6'],
    'eye':       ['F5E35A'],
    'black':     ['101014'],
    'koboldred':  ['2E120C', '4A1F14', '68301E', '86452A', 'A35E3A', 'C07C52'],
    'koboldblue': ['121C2E', '1E2E48', '2C4264', '3D5A82', '5476A0', '7296BC'],
    'lizardbrown': ['231A0E', '3A2C17', '544022', '6E562F', '8A6F40', 'A88C58'],
    'lizardsand':  ['3A3014', '5A4B22', '7C6932', 'A08A46', 'BFA95C', 'D8C67C'],
    'beardbrown': ['1E120A', '33200F', '4A3016', '62421F', '7C562A', '976E3A'],
    'beardgrey':  ['3A3A3E', '58585E', '7A7A80', '9C9CA2', 'BEBEC2', 'DEDEE0'],
    'elfhairdark':   ['120E0C', '221A16', '342822', '4A3A30', '624E40', '7C6654'],
    'elfhairsilver': ['5A6068', '7E868E', 'A2AAB2', 'C2C8CE', 'DCE0E4', 'F2F4F6'],
    'whitecloth': ['6E6C66', '96938C', 'B8B5AE', 'D2CFC8', 'E6E4DE', 'F6F5F0'],
    'purplecloth': ['1E1030', '2E1A4A', '422666', '583484', '7046A2', '8E62C0'],
    'straw':      ['5A4614', '7E6420', 'A2832E', 'C2A140', 'DCBE5A', 'EED880'],
    'flame':      ['C04A10', 'E87A1C', 'FFB43A', 'FFE07A'],
    'candle':     ['B8A88A', 'D6C8A8', 'EDE2C6', 'FAF4E2'],
    'amberglass': ['5A3008', '8A4E10', 'C27A1E', 'E8A83A', 'FFD27A'],
    'leaves':     ['1A3A12', '24521A', '306C22', '3E862C', '529F3A', '6EB852'],
    'flowers':    ['8A2A5A', 'B8427A', 'DE6A9E', 'F49CC2', 'FFD0E4'],
    'feather':    ['6A1810', '9A2818', 'C8402A', 'E8683E', 'FF9A62'],
    'mortoskin':  ['1B201E', '2B3431', '414E48', '5C6B62', '7C8B7E', 'A0AC9C'],
    'mortopalido':['24221F', '3C3833', '5B554C', '7B7467', '9C9484', 'BDB6A5'],
    'mortoroxo':  ['1C1A24', '2D2938', '453E54', '60576F', '80768C', 'A49BAC'],
    'mortalha':   ['15121C', '231E2E', '352E44', '4A415C', '615775', '7C728F'],
    'alma':       ['0C3B3A', '14625C', '1F9684', '45CDB0', '8DF2D3', 'DDFFF2'],
    'exilskin':   ['1B2347', '2B376A', '40508E', '5A6DB0', '7C90CC', 'A8B8E6'],
    'exilroxo':   ['261A40', '3B2A60', '554082', '735CA4', '957FC2', 'BCA9DE'],
    'exilclaro':  ['3A4A68', '566A8C', '768CAE', '98AECB', 'BACCE2', 'DCE8F4'],
    'prisma':     ['3A1C78', '6A34C0', 'A25CF0', 'D48CFF', 'F2C4FF', 'FFFFFF'],
    'luz':        ['8A5A10', 'D09A28', 'FFD65A', 'FFF0A8', 'FFFFFF'],
    'jakfogo':    ['1C0906', '34120B', '541E10', '7C3016', 'A6481E', 'CC6A2C'],
    'jakbrasa':   ['5A2410', '8A3E18', 'B86226', 'DE8C3C', 'F2B45C'],
    'jakchifre':  ['1E1410', '3A2A20', '5C4634', '86694C', 'B4936A', 'DCC096'],
    'jakgelo':    ['08141F', '102A3E', '1A4560', '2A6684', '418CA8', '6AB6CC'],
    'jakneve':    ['3C6A80', '6498AC', '92C0CE', 'BEDEE6', 'E4F4F8'],
    'asafogo':    ['3A0E08', '6A1C0C', '9E3410', 'CE5818', 'EE8A2E', 'FFC258'],
    'asagelo':    ['0A2438', '144464', '226C92', '3E9ABE', '74C6DE', 'BCEEF8'],
    'rubra':      ['330C0A', '561512', '7E211B', 'A53227', 'C54D3A', 'E07A5E'],
    'lichpele':   ['16283E', '24466A', '356A96', '5092BE', '7EBBDC', 'B8E4F4'],
    'lichmanto':  ['0E1030', '191C4C', '262C6C', '37418E', '4F5FB2', '7487D0'],
    'lichroxo':   ['1C0F34', '301A54', '482A78', '64409E', '8660C0', 'AE8CDE'],
    'invpele':    ['6E4A34', '96694A', 'BE8E66', 'DAAF86', 'EDCBA4', 'FBE4C6'],
    'invcabelo':  ['8A5A1E', 'B9832E', 'DDAE4A', 'F2D078', 'FCE9AC', 'FFF8DC'],
    'invbranco':  ['5E5A6E', '8C889A', 'B6B2C0', 'D8D5DE', 'EFEDF2', 'FFFFFF'],
    'invroxo':    ['1E1030', '34194E', '50266F', '6E3892', '9152B4', 'B67AD6'],
    'invcapa':    ['2A0A1C', '45102C', '66183E', '8A2552', 'AE3C6C', 'CF6490'],
    'orbequas':   ['1C5CA8', '3A8EDC', '74C4F8', 'BCEBFF', 'FFFFFF'],
    'orbewex':    ['5A1C96', '8C3CD0', 'BC74F4', 'E2B8FF', 'FFFFFF'],
    'orbeexort':  ['B03A08', 'E86A14', 'FFA638', 'FFDC80', 'FFFFF0'],
    'geada':      ['2A6C94', '4AA0C8', '7CCCE8', 'B0E8F8', 'E2FAFF', 'FFFFFF'],
    'luar':       ['4A5478', '6E7CA2', '98A8C6', 'BECCE0', 'DEE8F2', 'F8FCFF'],
    'luarlista':  ['1C2850', '2C3E74', '40589A', '5C78B8', '84A0D2', 'B0C6E8'],
    'ursopelo':   ['1C100A', '311D12', '4A2E1C', '65432A', '82593B', 'A27552'],
    'ursoclaro':  ['4A3420', '6A4E32', '8C6C48', 'AC8A60', 'C8A87C', 'E2C89E'],
    'breu':       ['0C0A0C', '181518', '262226', '373137', '4B444A', '645B62'],
    'podre':      ['25261C', '414430', '636848', '878C62', 'A9AB80', 'CBC9A2'],
    'tripa':      ['3A0C12', '641822', '942A34', 'C04A50', 'DC7A78'],
    'verdete':    ['14211F', '20352F', '355148', '4F7264', '739686', 'A3BDAE'],
    'orcskin':    ['1C2519', '2C3A27', '3F5237', '566B49', '6F8560', '8FA47D'],
    'orcbrown':   ['261C14', '3C2D20', '554331', '6F5A43', '8B7459', 'A99173'],
    'orcgrey':    ['1C2226', '2D363B', '414D52', '58666B', '728287', '93A3A6'],
    'couropedra': ['22150D', '3C2616', '5C3C22', '7E5632', 'A07346', 'C2945E'],
    'cascobicho': ['1D1A12', '332E20', '4B4430', '675E43', '857A59', 'A69A75'],
    'musgo':      ['1A240E', '2A3A16', '3F5520', '58722C', '738E3C', '93AB55'],
    'couraca':    ['151211', '272220', '3C3532', '544B46', '6F645C', '8F8277'],
    'ventrepedra': ['3A2A1B', '594330', '7C6047', '9E7F61', 'BB9C7B', 'D6BC9A'],
    'ferrugem':   ['1A1614', '2E2622', '463832', '604A40', '7C5F50', '9C7D6A'],
    'couroasa':   ['1E0F0B', '381B12', '54291A', '733A22', '8F4E2C', 'A8683E'],
    'couroazul':  ['0F151C', '1B2630', '2A3A46', '3D515D', '556B76', '74898F'],
    'courobrejo': ['14180E', '252C18', '394225', '505A34', '6A7347', '888F62'],
    'courobreu':  ['100A12', '1D1420', '2D2030', '403042', '554356', '6E5B6E'],
    'dragbarro':  ['1E0E0A', '351A12', '4E2A1B', '683C27', '815238', '9C6E50'],
    'dragardosia': ['0F151E', '1B2532', '2B3948', '3E4F60', '54687A', '708597'],
    'dragmusgo':  ['11170E', '1F2A18', '313E24', '455533', '5C6D46', '7A8960'],
    'dragbreu':   ['0A080C', '161218', '241E26', '342C36', '473D49', '5E525F'],
    'lobocinza':  ['17161A', '29282C', '3E3C40', '565357', '726E70', '928D8C'],
    'lobobarro':  ['1A110A', '2E1F13', '45301E', '5E442C', '785A3E', '967656'],
    'cervomato':  ['1B1109', '302012', '47311D', '61452A', '7C5B3A', '997750'],
    'crocolodo':  ['10160F', '1D271A', '2E3B27', '425137', '5A694A', '778463'],
    'serra':      ['17191C', '282B2F', '3D4146', '555A5F', '71767A', '909598'],
    'hoodgreen':  ['0E1C10', '16301A', '204426', '2C5A32', '3A7240', '4E8C54'],
}
RAMPS = {k: [hx(c) for c in v] for k, v in RAMPS_HEX.items()}

# Sombreamento por face aplicado pelo proprio Minecraft (para a previa ficar fiel)
MC_SHADE = {'up': 1.0, 'down': 0.5, 'north': 0.8, 'south': 0.8, 'east': 0.6, 'west': 0.6}
FACES = ['north', 'south', 'east', 'west', 'up', 'down']


# ===================================================================================
#  Modelos 3D
# ===================================================================================
def ajustar_display(model):
    """Poses das armas na diagonal: icone que preenche o espaco do inventario e tamanho certo na primeira pessoa."""
    els = [e for e in model['elements'] if e.get('rotation', {}).get('axis') == 'z']
    if not els:
        return
    pts = np.array([[e[a][0], e[b][1], e[c][2]] for e in els for a in ('from', 'to') for b in ('from', 'to') for c in ('from', 'to')], float) - 8
    comprimento = np.ptp(pts[:, 1])
    ang = np.radians(els[0]['rotation']['angle'])
    pts = pts @ np.array([[np.cos(ang), -np.sin(ang), 0], [np.sin(ang), np.cos(ang), 0], [0, 0, 1]]).T
    d = model['display']
    rx, ry, rz = np.radians(d['gui']['rotation'])
    X = np.array([[1, 0, 0], [0, np.cos(rx), -np.sin(rx)], [0, np.sin(rx), np.cos(rx)]])
    Y = np.array([[np.cos(ry), 0, np.sin(ry)], [0, 1, 0], [-np.sin(ry), 0, np.cos(ry)]])
    Z = np.array([[np.cos(rz), -np.sin(rz), 0], [np.sin(rz), np.cos(rz), 0], [0, 0, 1]])
    tela = pts @ (X @ Y @ Z).T
    lo, hi = tela.min(0), tela.max(0)
    s = min(1.35, 15.6 / max(hi[0] - lo[0], hi[1] - lo[1]))
    meio = (lo + hi) / 2 * s
    d['gui']['scale'] = [round(float(s), 3)] * 3
    d['gui']['translation'] = [round(float(-meio[0]), 2), round(float(-meio[1]), 2), 0]
    p = round(float(np.interp(comprimento, [14, 22, 34], [0.58, 0.48, 0.42])), 2)
    for lado in ('firstperson_righthand', 'firstperson_lefthand'):
        d[lado]['scale'] = [p] * 3
        d[lado]['translation'] = [-0.6, 3.4, -1.6]


class Model3D:
    """Lista de cubos (elementos) no espaco 0-16 do Minecraft."""

    def __init__(self, name, atlas=64, ppu=2, rotation=None):
        self.name = name
        self.atlas_size = atlas
        self.ppu = ppu                      # pixels de textura por unidade do modelo
        self.rotation = rotation            # rotacao comum a todos os elementos (pose de item na mao)
        self.elements = []
        self.pintor = paint_face            # quem pinta as faces sem pintor proprio

    def box(self, name, f, t, mat, hide=(), painter=None, rotation=None):
        self.elements.append(dict(name=name, f=[float(v) for v in f], t=[float(v) for v in t], mat=mat,
                                  hide=set(hide), painter=painter, rotation=rotation or self.rotation, uv={}))
        return self

    # ------------------------- textura -------------------------
    def build_atlas(self):
        tiles = []
        for i, e in enumerate(self.elements):
            for face in FACES:
                if face in e['hide']:
                    continue
                fw, fh = face_dims(e, face)
                w, h = max(1, round(fw * self.ppu)), max(1, round(fh * self.ppu))
                tiles.append((h, w, i, face))
        tiles.sort(key=lambda t: (-t[0], -t[1]))
        A = self.atlas_size
        while True:
            placed, cx, cy, rowh, ok = {}, 0, 0, 0, True
            for h, w, i, face in tiles:
                if cx + w > A:
                    cx, cy, rowh = 0, cy + rowh, 0
                if cy + h > A or w > A:
                    ok = False
                    break
                placed[(i, face)] = (cx, cy, w, h)
                cx += w
                rowh = max(rowh, h)
            if ok:
                break
            A *= 2
            if A > 256:
                raise RuntimeError(f'modelo {self.name} grande demais para o atlas')
        self.atlas_size = A
        atlas = np.zeros((A, A, 4))
        for (i, face), (x, y, w, h) in placed.items():
            e = self.elements[i]
            painter = e['painter'] or self.pintor
            atlas[y:y + h, x:x + w] = painter(e['mat'], face, w, h, i * 7 + FACES.index(face), e)
            e['uv'][face] = (x, y, x + w, y + h)
        self.atlas = atlas
        return atlas

    # ------------------------- exportacao -------------------------
    def write(self, models_dir, textures_dir, display, parent=None, extra_models=None):
        self.build_atlas()
        Image.fromarray(self.atlas.astype(np.uint8), 'RGBA').save(os.path.join(textures_dir, self.name + '.png'))
        k = 16.0 / self.atlas_size
        tex = f'povosdomundo:item/{self.name}'
        model = {
            "credit": "Crônicas de Octária - gerado por tools/arte",
            "texture_size": [self.atlas_size, self.atlas_size],
            "textures": {"0": tex, "particle": tex},
            "elements": [],
            "display": display,
        }
        if parent:
            model = {"parent": parent, **model}
        for e in self.elements:
            el = {"name": e['name'], "from": e['f'], "to": e['t'],
                  "faces": {f: {"uv": [round(v * k, 4) for v in uv], "texture": "#0"} for f, uv in e['uv'].items()}}
            if e['rotation']:
                el["rotation"] = e['rotation']
            model["elements"].append(el)
        ajustar_display(model)
        if extra_models:
            model.update(extra_models)
        with open(os.path.join(models_dir, self.name + '.json'), 'w') as fp:
            json.dump(model, fp, indent=2)
        return model

    def render(self, view_rot, size=640, span=28.0, bg=(0, 0, 0, 0)):
        if not hasattr(self, 'atlas'):
            self.build_atlas()
        return raycast(self.elements, {'atlas': self.atlas}, view_rot, size=size, span=span, bg=bg)


def face_dims(e, face):
    f, t = e['f'], e['t']
    dx, dy, dz = t[0] - f[0], t[1] - f[1], t[2] - f[2]
    return {'north': (dx, dy), 'south': (dx, dy), 'east': (dz, dy), 'west': (dz, dy),
            'up': (dx, dz), 'down': (dx, dz)}[face]


FACE_LIGHT = {'up': 0.20, 'south': 0.08, 'east': 0.0, 'west': -0.05, 'north': -0.03, 'down': -0.28}


def paint_face(mat, face, w, h, seed, e=None):
    """Pinta uma face com luz de cima/esquerda, brilho nas arestas e padrao do material."""
    rnd = random.Random(seed)
    ramp = RAMPS[mat]
    n = len(ramp)
    img = np.zeros((h, w, 4))
    side = face not in ('up', 'down')
    for y in range(h):
        for x in range(w):
            v = 0.52 + FACE_LIGHT[face]
            if side and h > 1:
                v += 0.14 * (0.5 - y / (h - 1))
            if w > 1:
                v += 0.06 * (0.5 - x / (w - 1))
            if y == 0:
                v += 0.16
            if x == 0:
                v += 0.07
            if y == h - 1:
                v -= 0.16
            if x == w - 1:
                v -= 0.09
            v += material_pattern(mat, x, y, w, h, seed, rnd, side)
            idx = int(round(max(0.0, min(1.0, v)) * (n - 1)))
            col = ramp[idx]
            if mat == 'copper' and rnd.random() < 0.07 and 0 < x < w - 1 and 0 < y < h - 1:
                col = RAMPS['patina'][min(3, max(0, idx - 2))]
            img[y, x, :3] = col
            img[y, x, 3] = 255
    if mat in ('amethyst', 'emerald', 'rune') and w >= 3 and h >= 3:
        img[1, 1, :3] = RAMPS[mat][-1]
    return img


def material_pattern(mat, x, y, w, h, seed, rnd, side):
    if mat in ('wood', 'darkwood', 'swampwood'):
        return 0.07 * math.sin(x * 2.3 + seed) + (0.07 if (x + seed) % 3 == 0 and rnd.random() < 0.6 else 0) \
            - (0.1 if rnd.random() < 0.06 else 0)
    if mat in ('leather', 'brownleather'):
        return {0: 0.14, 1: 0.03, 2: -0.04, 3: -0.14}[(y + x // 2) % 4]
    if mat in ('steel', 'dsteel', 'silver', 'goblinsteel'):
        v = 0.05 * (rnd.random() - 0.5)
        if side and abs((x - y * 0.6) % 7 - 3.5) < 0.6:
            v += 0.10
        return v
    if mat in ('copper', 'gold'):
        v = 0.05 * (rnd.random() - 0.5)
        if mat == 'gold' and side and abs((x - y * 0.8) % 6 - 3) < 0.6:
            v += 0.12
        return v
    if mat in ('amethyst', 'emerald'):
        return (0.12 if (x + y) < (w + h) / 2 else -0.06) + (0.3 if rnd.random() < 0.05 else 0)
    if mat == 'rune':
        return 0.15 * math.sin(x * 1.7 + y * 0.9 + seed)
    if mat == 'bone':
        return -0.12 if rnd.random() < 0.05 else 0.03 * (rnd.random() - 0.5)
    if mat == 'scales':
        return 0.12 if (y % 2 == 0 and (x + (y // 2) % 2) % 2 == 0) else (-0.08 if y % 2 else 0.0)
    if mat == 'goblinpaint':
        return (-0.15 if rnd.random() < 0.08 else 0) + 0.04 * (rnd.random() - 0.5)
    return 0.0


# ===================================================================================
#  Render de previa (ortografico)
# ===================================================================================
def rot(axis, deg):
    a = math.radians(deg)
    c, s = math.cos(a), math.sin(a)
    return {'x': np.array([[1, 0, 0], [0, c, -s], [0, s, c]]),
            'y': np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]]),
            'z': np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])}[axis]


def view(rx, ry, rz=0):
    return rot('x', rx) @ rot('y', ry) @ rot('z', rz)


def raycast(elements, textures, view_rot, size=640, span=28.0, center=(8, 8, 8), bg=(0, 0, 0, 0)):
    """Cada elemento: f, t, rotation (opcional, eixo unico), uv {face: (x0,y0,x1,y1) px}, tex (chave)."""
    c = np.array(center, float)
    xs = np.linspace(-span / 2, span / 2, size)
    ys = np.linspace(span / 2, -span / 2, size)
    X, Y = np.meshgrid(xs, ys)
    P = np.stack([X, Y, np.full_like(X, 80.0)], -1).reshape(-1, 3)
    D = np.array([0, 0, -1.0])
    Pm = P @ view_rot + c             # espaco do modelo (view_rot ortonormal: inversa = transposta)
    Dm = view_rot.T @ D
    best = np.full(len(P), np.inf)
    col = np.zeros((len(P), 4))
    for e in elements:
        R = np.eye(3)
        o = np.zeros(3)
        r = e.get('rotation')
        if r:
            R = rot(r['axis'], r['angle'])
            o = np.array(r['origin'], float)
        Pl = (Pm - o) @ R + o          # R^T aplicado a (Pm - o)
        Dl = R.T @ Dm
        lo, hi = np.array(e['f']), np.array(e['t'])
        with np.errstate(divide='ignore', invalid='ignore'):
            t1 = (lo - Pl) / Dl
            t2 = (hi - Pl) / Dl
        tmin = np.nan_to_num(np.minimum(t1, t2), nan=-np.inf)
        tmax = np.nan_to_num(np.maximum(t1, t2), nan=np.inf)
        tn = tmin.max(1)
        tf = tmax.min(1)
        ax = tmin.argmax(1)
        hit = (tn <= tf) & (tf > 0) & (tn < best)
        if not hit.any():
            continue
        tex = textures[e.get('tex', 'atlas')]
        TH, TW = tex.shape[:2]
        for i in np.where(hit)[0]:
            p = Pl[i] + tn[i] * Dl
            a = ax[i]
            if a == 0:
                face = 'west' if Dl[0] > 0 else 'east'
            elif a == 1:
                face = 'down' if Dl[1] > 0 else 'up'
            else:
                face = 'north' if Dl[2] > 0 else 'south'
            uv = e['uv'].get(face)
            if uv is None:
                continue
            x, y, z = p
            f, t = e['f'], e['t']

            def nrm(val, a0, a1):
                return 0.0 if a1 == a0 else min(0.999, max(0.0, (val - a0) / (a1 - a0)))
            if face == 'north':
                u, v = 1 - nrm(x, f[0], t[0]), 1 - nrm(y, f[1], t[1])
            elif face == 'south':
                u, v = nrm(x, f[0], t[0]), 1 - nrm(y, f[1], t[1])
            elif face == 'west':
                u, v = nrm(z, f[2], t[2]), 1 - nrm(y, f[1], t[1])
            elif face == 'east':
                u, v = 1 - nrm(z, f[2], t[2]), 1 - nrm(y, f[1], t[1])
            elif face == 'up':
                u, v = nrm(x, f[0], t[0]), nrm(z, f[2], t[2])
            else:
                u, v = nrm(x, f[0], t[0]), 1 - nrm(z, f[2], t[2])
            x0, y0, x1, y1 = uv
            px = int(x0 + u * (x1 - x0))
            py = int(y0 + v * (y1 - y0))
            cc = tex[min(TH - 1, max(0, py)), min(TW - 1, max(0, px))].copy()
            if cc[3] < 128:
                continue                   # pixel transparente (ex.: visor do capacete)
            cc[:3] *= MC_SHADE[face]
            best[i] = tn[i]
            col[i] = cc
    img = Image.fromarray(np.clip(col, 0, 255).reshape(size, size, 4).astype(np.uint8), 'RGBA')
    out = Image.new('RGBA', (size, size), bg)
    out.alpha_composite(img)
    return out


# ===================================================================================
#  Sprites 2D com bevel automatico
# ===================================================================================
def sprite(rows, legend, light=(-1, -1), outline=True, extra=None):
    """
    rows: 16 strings de 16 caracteres. legend: caractere -> material (ou ('material', indice_fixo)).
    Sombreia cada regiao de material com luz vindo de cima/esquerda e gera contorno colorido.
    """
    H, W = len(rows), len(rows[0])
    grid = [[None] * W for _ in range(H)]
    fixed = {}
    for y, r in enumerate(rows):
        assert len(r) == W, f'linha {y} com {len(r)} colunas'
        for x, ch in enumerate(r):
            if ch in legend:
                m = legend[ch]
                if isinstance(m, tuple):
                    grid[y][x] = m[0]
                    fixed[(x, y)] = m[1]
                else:
                    grid[y][x] = m
    if extra:
        for (x, y), m in extra.items():
            grid[y][x] = m

    def same(x, y, m):
        return 0 <= x < W and 0 <= y < H and grid[y][x] == m

    def filled(x, y):
        return 0 <= x < W and 0 <= y < H and grid[y][x] is not None

    img = np.zeros((H, W, 4))
    for y in range(H):
        for x in range(W):
            m = grid[y][x]
            if m is None:
                continue
            ramp = RAMPS[m]
            n = len(ramp)
            if (x, y) in fixed:
                idx = fixed[(x, y)] if fixed[(x, y)] >= 0 else n + fixed[(x, y)]
            else:
                v = (n - 1) * 0.5
                v += (7.5 - y) * 0.05 + (7.5 - x) * 0.025
                if not same(x, y - 1, m):
                    v += 1.15
                if not same(x - 1, y, m):
                    v += 0.55
                if not same(x, y + 1, m):
                    v -= 1.05
                if not same(x + 1, y, m):
                    v -= 0.55
                v += pattern_2d(m, x, y) * (n - 1)
                idx = int(round(max(0, min(n - 1, v))))
            img[y, x, :3] = ramp[idx]
            img[y, x, 3] = 255
    if outline:
        for y in range(H):
            for x in range(W):
                if grid[y][x] is not None:
                    continue
                nb = [grid[y + dy][x + dx] for dx, dy in ((0, 1), (1, 0), (0, -1), (-1, 0))
                      if 0 <= x + dx < W and 0 <= y + dy < H and grid[y + dy][x + dx] is not None]
                if nb:
                    m = nb[0]
                    img[y, x, :3] = RAMPS[m][0] * 0.55
                    img[y, x, 3] = 255
    return img


def pattern_2d(m, x, y):
    if m == 'scales':
        return 0.12 if (y % 2 == 0 and (x + (y // 2)) % 2 == 0) else (-0.06 if y % 2 else 0)
    if m in ('leather', 'brownleather'):
        return {0: 0.08, 1: 0.0, 2: -0.03, 3: -0.08}[(y + x) % 4]
    if m in ('wood', 'darkwood'):
        return 0.06 if (x * 3 + y) % 5 == 0 else 0
    return 0.0


def save_sprite(img, path, scale=1):
    im = Image.fromarray(img.astype(np.uint8), 'RGBA')
    if scale != 1:
        im = im.resize((im.width * scale, im.height * scale), Image.NEAREST)
    im.save(path)
    return im
