"""
Mobs com esqueleto proprio (proporcoes diferentes por raca) e 3 variacoes cada.

Coordenadas de modelo de entidade do Minecraft: y cresce para BAIXO, chao em y=24,
frente em z negativo, angulos em radianos. Cada cubo e filho de uma das 7 partes do
HumanoidModel (head, hat, body, right_arm, left_arm, right_leg, left_leg), entao a
animacao padrao (andar, olhar) funciona; o RaceModel em Java preserva os pivos.

Papeis de cor ('skin', 'tunic', ...) sao trocados por variacao (paletas).
"""
import math
import random

import numpy as np

from arte_base import RAMPS
import rustico as RU
import sprites_2d as S2

TEX = 128
PARTS = ['head', 'hat', 'body', 'right_arm', 'left_arm', 'right_leg', 'left_leg']


class C:
    """Cubo do mob."""

    def __init__(self, part, name, origin, size, role, pose=(0, 0, 0, 0, 0, 0), variant=None, mirror=False,
                 face=None, holes=None, pattern=None):
        assert all(float(v).is_integer() for v in size), f'{name}: tamanho inteiro'
        assert sum(1 for a in pose[3:] if a) <= 1, f'{name}: uma rotacao por cubo'
        self.part, self.name, self.origin = part, name, tuple(float(v) for v in origin)
        self.size = tuple(int(v) for v in size)
        self.role, self.pose, self.variant, self.mirror = role, tuple(float(v) for v in pose), variant, mirror
        self.face = face or {}        # face -> (linhas, legenda)
        self.holes = holes or {}      # face -> (x, y, w, h) transparente
        self.pattern = pattern
        self.uv = None

    @property
    def java_name(self):
        return (f'v{self.variant}_' if self.variant is not None else '') + self.name


def mirrored(c, part):
    """Copia espelhada (x -> -x) para o lado esquerdo."""
    ox, oy, oz, rx, ry, rz = c.pose
    w = c.size[0]
    m = C(part, c.name.replace('_dir', '_esq'), (-c.origin[0] - w, c.origin[1], c.origin[2]), c.size, c.role,
          pose=(-ox, oy, oz, rx, -ry, -rz), variant=c.variant, mirror=True, face=c.face, holes=c.holes,
          pattern=c.pattern)
    return m


class Mob:
    HD = 2              # pixels de textura por unidade do modelo
    FERA = False

    def __init__(self, name, java, pivots, cubes, palettes, scale, hitbox, folha=TEX):
        self.folha = folha           # lado da folha de textura; bicho enorme pede 256
        self.name, self.java, self.pivots, self.cubes = name, java, pivots, cubes
        self.palettes, self.scale, self.hitbox = palettes, scale, hitbox

    def allocate(self):
        x, y, rowh = 0, 0, 0
        for c in sorted(self.cubes, key=lambda c: -(c.size[2] + c.size[1])):
            w, h, d = c.size
            fw, fh = 2 * (w + d), d + h
            if x + fw > self.folha:
                x, y, rowh = 0, y + rowh, 0
            if y + fh > self.folha:
                return self.encaixar()
            c.uv = (x, y)
            x += fw
            rowh = max(rowh, fh)

    def encaixar(self):
        """Bicho com muita peca: cada caixa vai para o menor canto livre onde cabe (maximal rectangles)."""
        livres = [(0, 0, self.folha, self.folha)]
        for c in sorted(self.cubes, key=lambda c: -(c.size[0] + c.size[2]) * (c.size[1] + c.size[2])):
            w, h, d = c.size
            fw, fh = 2 * (w + d), d + h
            cabem = [(min(lw - fw, lh - fh), y, x) for x, y, lw, lh in livres if lw >= fw and lh >= fh]
            if not cabem:
                raise RuntimeError(f'{self.name}: textura cheia em {c.name}')
            _, y, x = min(cabem)
            c.uv = (x, y)
            novos = []
            for lx, ly, lw, lh in livres:
                if x >= lx + lw or x + fw <= lx or y >= ly + lh or y + fh <= ly:
                    novos.append((lx, ly, lw, lh))
                    continue
                novos += [r for r in ((lx, ly, x - lx, lh), (x + fw, ly, lx + lw - x - fw, lh), (lx, ly, lw, y - ly), (lx, y + fh, lw, ly + lh - y - fh)) if r[2] > 0 and r[3] > 0]
            novos = list(dict.fromkeys(novos))
            livres = [r for r in novos if not any(o != r and o[0] <= r[0] and o[1] <= r[1] and o[0] + o[2] >= r[0] + r[2] and o[1] + o[3] >= r[1] + r[3] for o in novos)]

    def ramp(self, role, v):
        if role in self.palettes[v]:
            return self.palettes[v][role]
        if role in RAMPS:
            return role
        for p in self.palettes:
            if role in p:
                return p[role]
        raise KeyError(f'{self.name}: papel de cor sem rampa: {role}')

    def texture(self, v):
        k = self.HD
        img, self.luz = np.zeros((self.folha * k, self.folha * k, 4)), np.zeros((self.folha * k, self.folha * k, 4))
        brilho = self.palettes[v].get('brilho')
        for i, c in enumerate(self.cubes):
            w, h, d = c.size
            mat = self.ramp(c.role, v)
            faces = {f: tuple(a * k for a in r) for f, r in S2.box_faces(c.uv[0], c.uv[1], w, h, d).items()}
            chao = 0.75 if c.name.startswith(('casco', 'pata')) else 0.45 if c.name.startswith(('canela', 'perna')) else 0.0
            for j, (face, rect) in enumerate(faces.items()):
                if rect[2] > 0 and rect[3] > 0:
                    RU.pintar_bicho(img, rect, mat, face, i * 11 + j + v * 1013, c.role, c.pattern, chao, brilho, self.luz, self.FERA)
            for face, (x0, y0, a, b) in ((f, faces[f]) for f in c.holes):
                hx, hy, hw, hh = (q * k for q in c.holes[face])
                img[y0 + hy:y0 + hy + hh, x0 + hx:x0 + hx + hw, 3] = 0
            for face, (linhas, legenda) in c.face.items():
                self.desenho(img, faces[face], linhas, {ch: (self.ramp(r, v), n) for ch, (r, n) in legenda.items()})
            if c.pattern == 'membrana':
                self.rasgos(img, faces, i + v * 31)
            if c.role == 'fogo':                   # fogo de alma acende inteiro
                for x0, y0, a, b in faces.values():
                    self.luz[y0:y0 + b, x0:x0 + a] = img[y0:y0 + b, x0:x0 + a] * (0.6, 0.6, 0.6, 1)
            for face, (linhas, legenda) in c.face.items():       # olhos
                self.desenho(self.luz, faces[face], linhas, {ch: (self.ramp(r, v), n) for ch, (r, n) in legenda.items() if r in ('flame', 'alma', 'redcloth')})
        self.luz[img[..., 3] == 0] = 0
        return img

    def desenho(self, img, rect, linhas, legenda):
        """Desenha 'linhas' no meio da face, com cada ponto virando HD x HD pixels. legenda: char -> (rampa, indice)."""
        k = self.HD
        x0, y0, w, h = rect
        oy = max(0, (h // k - len(linhas)) // 2)
        for r, linha in enumerate(linhas):
            ox = max(0, (w // k - len(linha)) // 2)
            for q, ch in enumerate(linha):
                if ch in legenda and r + oy < h // k and q + ox < w // k:
                    mat, i = legenda[ch]
                    y, x = y0 + (oy + r) * k, x0 + (ox + q) * k
                    img[y:y + k, x:x + k, :3] = RAMPS[mat][i]
                    img[y:y + k, x:x + k, 3] = 255

    def rasgos(self, img, faces, seed):
        """Asa gasta: beira de tras irregular e buracos. Em 'up' e 'down' a primeira linha e a beira de tras."""
        rnd = np.random.RandomState(seed)
        _, _, w, h = faces['up']
        fora = np.zeros((h, w), bool)
        beira = RU.mancha(w, 1, seed * 7 + 1, 2.2)[0]
        for x in range(w):
            fora[:int(1 + beira[x] * 7), x] = True
        for _ in range(2):
            cx, cy, r = rnd.randint(2, w - 2), rnd.randint(8, h - 4), rnd.uniform(0.9, 1.9)
            yy, xx = np.mgrid[0:h, 0:w]
            fora |= (xx - cx) ** 2 + ((yy - cy) * 0.7) ** 2 < r * r
        for face in ('up', 'down'):
            x0, y0, _, _ = faces[face]
            img[y0:y0 + h, x0:x0 + w, 3][fora] = 0
        for face in ('north', 'east', 'west'):       # a espessura apareceria como um risco nos buracos
            x0, y0, a, b = faces[face]
            img[y0:y0 + b, x0:x0 + a, 3] = 0

    # ---------------- Java ----------------
    def java_method(self):
        f = lambda v: f'{float(v)}F'
        L = [f'    public static LayerDefinition {self.java}() {{',
             '        MeshDefinition mesh = new MeshDefinition();',
             '        PartDefinition root = mesh.getRoot();']
        for p in PARTS:
            px, py, pz = self.pivots['head' if p == 'hat' else p]
            L.append(f'        PartDefinition {camel(p)} = root.addOrReplaceChild("{p}", CubeListBuilder.create(), '
                     f'PartPose.offset({f(px)}, {f(py)}, {f(pz)}));')
        for c in self.cubes:
            ox, oy, oz, rx, ry, rz = c.pose
            mir = '.mirror()' if c.mirror else ''
            L.append(f'        {camel(c.part)}.addOrReplaceChild("{c.java_name}", CubeListBuilder.create().texOffs({c.uv[0]}, {c.uv[1]}){mir}'
                     f'.addBox({f(c.origin[0])}, {f(c.origin[1])}, {f(c.origin[2])}, {f(c.size[0])}, {f(c.size[1])}, {f(c.size[2])}), '
                     f'PartPose.offsetAndRotation({f(ox)}, {f(oy)}, {f(oz)}, {f(rx)}, {f(ry)}, {f(rz)}));')
        L += [f'        return LayerDefinition.create(mesh, {self.folha}, {self.folha});', '    }']
        return '\n'.join(L)

    def anim_parts(self):
        """Partes animadas: cauda balanca, orelhas mexem, capa/cabelo esvoacam."""
        out = []
        for c in self.cubes:
            n = c.name
            if n.startswith('cauda'):
                kind = 'tail'
            elif n.startswith('orelha'):
                kind = 'ear'
            elif n.startswith(('capa', 'cabelo_tras', 'manto_costas', 'tanga')):
                kind = 'cape'
            else:
                continue
            side = -1 if '_esq' in n else 1
            out.append((c.part, c.java_name, kind, side))
        return out

    def java_anim(self):
        items = ', '.join(f'{{"{p}", "{n}", "{k}", "{s}"}}' for p, n, k, s in self.anim_parts())
        return f'    public static final String[][] {self.name.upper()}_ANIM = {{{items}}};'

    def java_variants(self):
        items = ', '.join(f'{{"{c.part}", "{c.java_name}", "{c.variant}"}}' for c in self.cubes if c.variant is not None)
        return f'    public static final String[][] {self.name.upper()}_VARIANTS = {{{items}}};'

    # ---------------- previa ----------------
    def elements(self, v, tex_key):
        sx, sy, sz = self.scale
        out = []
        for c in self.cubes:
            if c.variant is not None and c.variant != v:
                continue
            ox, oy, oz, rx, ry, rz = c.pose
            pv = self.pivots['head' if c.part == 'hat' else c.part]
            pivot = (pv[0] + ox, pv[1] + oy, pv[2] + oz)
            (x, y, z), (w, h, d) = c.origin, c.size
            x0, y0, z0 = pivot[0] + x, pivot[1] + y, pivot[2] + z
            x1, y1, z1 = x0 + w, y0 + h, z0 + d
            fl = [x0 * sx, (24 - y1) * sy, -z1 * sz]
            tl = [x1 * sx, (24 - y0) * sy, -z0 * sz]
            faces = S2.box_faces(c.uv[0], c.uv[1], w, h, d)
            uvs = {k: tuple(q * self.HD for q in (a, b, a + cw, b + ch)) for k, (a, b, cw, ch) in faces.items()}
            if c.mirror:
                uvs['west'], uvs['east'] = uvs['east'], uvs['west']
                uvs = {k: (q[2], q[1], q[0], q[3]) for k, q in uvs.items()}
            rot = None
            if rx or ry or rz:
                axis, ang = ('x', math.degrees(rx)) if rx else (('y', -math.degrees(ry)) if ry else ('z', -math.degrees(rz)))
                rot = dict(axis=axis, angle=ang, origin=[pivot[0] * sx, (24 - pivot[1]) * sy, -pivot[2] * sz])
            out.append(dict(f=fl, t=tl, uv=uvs, tex=tex_key, rotation=rot))
        return out


def camel(s):
    p = s.split('_')
    return p[0] + ''.join(x.title() for x in p[1:])


# ==================================================================================
#  Pintura
# ==================================================================================
SKINS = ('goblinskin', 'koboldskin', 'koboldred', 'koboldblue', 'lizardskin', 'lizardbrown', 'lizardsand',
         'dwarfskin', 'elfskin', 'orcskin', 'orcbrown', 'orcgrey', 'mortoskin', 'mortopalido', 'mortoroxo', 'exilskin', 'exilroxo', 'exilclaro', 'podre', 'tripa')
CLOTH = ('mortalha', 'redcloth', 'bluecloth', 'cloth', 'whitecloth', 'purplecloth', 'hoodgreen', 'goblinpaint')
HAIR = ('beard', 'beardbrown', 'beardgrey', 'elfhair', 'elfhairdark', 'elfhairsilver', 'straw')
METAL = ('steel', 'dsteel', 'ferrugem', 'verdete', 'silver', 'goblinsteel', 'gold', 'copper')
FACE_TONE = {'up': 0.16, 'down': -0.26, 'south': 0.04, 'north': -0.06, 'west': -0.02, 'east': -0.02}


def shade_face(img, rect, mat, face, seed=0, pattern=None):
    x0, y0, w, h = rect
    ramp = RAMPS[mat]
    n = len(ramp)
    rnd = random.Random(seed)
    side = face not in ('up', 'down')
    for y in range(h):
        for x in range(w):
            v = 0.5 + FACE_TONE[face]
            if side and h > 1:
                v += 0.16 * (0.5 - y / (h - 1))
            if y == 0:
                v += 0.12
            if y == h - 1:
                v -= 0.14
            if x == 0 or x == w - 1:
                v -= 0.05
            kind = pattern or ('skin' if mat in SKINS else 'cloth' if mat in CLOTH else 'hair' if mat in HAIR
                               else 'metal' if mat in METAL else 'leather' if 'leather' in mat else 'plain')
            if kind == 'skin':
                v += 0.06 * (rnd.random() - 0.5) + (0.07 if rnd.random() < 0.06 else 0) - (0.07 if rnd.random() < 0.06 else 0)
            elif kind == 'scales':
                v += 0.10 if (y % 2 == 0 and (x + y // 2) % 2 == 0) else (-0.06 if y % 2 else 0)
            elif kind == 'cloth':
                v += 0.05 if (x + y) % 2 == 0 else -0.03
                if y == h - 1 or (h > 6 and y == h - 2 and x % 2 == 0):
                    v -= 0.08
            elif kind == 'hair':
                v += 0.12 * math.sin(x * 2.1 + seed) + 0.05 * (rnd.random() - 0.5)
            elif kind == 'metal':
                v += 0.04 * (rnd.random() - 0.5) + (0.14 if side and abs((x - y * 0.7) % 6 - 3) < 0.6 else 0)
            elif kind == 'leather':
                v += {0: 0.06, 1: 0.0, 2: -0.03, 3: -0.06}[(y + x // 2) % 4]
                if y == 1 and x % 2 == 0 and h > 3:
                    v += 0.12          # costura
            elif kind == 'leaves':
                v += 0.18 * (rnd.random() - 0.5)
            elif kind == 'plain':
                v += 0.05 * (rnd.random() - 0.5)
            idx = int(round(max(0, min(1, v)) * (n - 1)))
            img[y0 + y, x0 + x, :3] = ramp[idx]
            img[y0 + y, x0 + x, 3] = 255


def draw_design(img, rect, rows, legend):
    """Desenha 'rows' centralizado na face. legend: char -> (rampa, indice; negativo conta do fim)."""
    x0, y0, w, h = rect
    oy = max(0, (h - len(rows)) // 2) if len(rows) < h else 0
    for r, row in enumerate(rows):
        ox = max(0, (w - len(row)) // 2)
        for c, ch in enumerate(row):
            if ch in legend and r + oy < h and c + ox < w:
                mat, i = legend[ch]
                ramp = RAMPS[mat]
                img[y0 + oy + r, x0 + ox + c, :3] = ramp[i if i >= 0 else len(ramp) + i]
                img[y0 + oy + r, x0 + ox + c, 3] = 255


# ==================================================================================
#  GOBLIN: cabecao, orelhas enormes, corpo curvado, bracos finos e compridos
# ==================================================================================
def goblin():
    face = (["..........",
             ".DDD..DDD.",
             ".YYP..PYY.",
             "..........",
             "..........",
             "..MMMMMM..",
             "...T..T..."],
            {'D': ('skin', 0), 'Y': ('eye', 0), 'P': ('black', 0), 'M': ('black', 0), 'T': ('bone', -1)})
    ear_in = (["........", ".IIIIII.", "........"], {'I': ('skin', 1)})
    cubes = [
        C('body', 'torso', (-3.5, 0, -2.5), (7, 6, 5), 'tunic', pose=(0, 0, 0, 0.22, 0, 0)),
        C('body', 'barriga', (-3, 2, -3.25), (6, 4, 1), 'tunic', pose=(0, 0, 0, 0.22, 0, 0)),
        C('body', 'quadril', (-3, 6, -2), (6, 2, 4), 'pants'),
        C('body', 'cinto', (-3.5, 5.5, -2.5), (7, 1, 5), 'belt'),
        C('body', 'bolsa', (2.5, 6, -3), (2, 2, 1), 'belt'),
        C('head', 'cranio', (-5, -7, -4.5), (10, 7, 8), 'skin', face={'south': face}),
        C('head', 'topo', (-4, -8, -3.5), (8, 1, 6), 'skin'),
        C('head', 'nariz', (-1, -4.5, -6.5), (2, 2, 2), 'skin'),
        C('head', 'ponta_nariz', (-0.5, -3, -7), (1, 2, 1), 'skin'),
        C('head', 'presa_dir', (-2.5, -1.5, -5), (1, 2, 1), 'bone'),
        C('head', 'presa_esq', (1.5, -1.5, -5), (1, 2, 1), 'bone'),
        C('right_arm', 'braco', (-1, -1, -1), (2, 7, 2), 'skin'),
        C('right_arm', 'manga', (-1.5, -1.5, -1.5), (3, 3, 3), 'tunic'),
        C('right_arm', 'mao', (-1.5, 6, -1.5), (3, 3, 3), 'skin'),
        C('right_leg', 'perna', (-1, 0, -1), (2, 5, 2), 'pants'),
        C('right_leg', 'pe', (-1.5, 5, -3), (3, 2, 4), 'skin'),
    ]
    ear = C('head', 'orelha_dir', (-8, -1.5, -0.5), (8, 3, 1), 'skin', pose=(-5, -4.5, 0, 0, 0, 0.28), face={'south': ear_in})
    tip = C('head', 'orelha_dir_ponta', (-11, -0.5, -0.5), (3, 1, 1), 'skin', pose=(-5, -4.5, 0, 0, 0, 0.28))
    cubes += [ear, tip, mirrored(ear, 'head'), mirrored(tip, 'head')]
    cubes += [mirrored(c, 'left_arm') for c in cubes if c.part == 'right_arm']
    cubes += [mirrored(c, 'left_leg') for c in cubes if c.part == 'right_leg']
    # variacao 0: gorro de couro caido
    cubes += [C('head', 'gorro', (-5.5, -9, -5), (11, 3, 10), 'hat', variant=0),
              C('head', 'gorro_ponta', (-2, -11, -1), (5, 2, 5), 'hat', variant=0, pose=(0, 0, 0, 0, 0, 0.3)),
              C('head', 'gorro_aba', (-5.5, -6.5, -6), (11, 1, 2), 'hat', variant=0)]
    # variacao 1: capuz
    cubes += [C('head', 'capuz', (-5.5, -8.5, -5), (11, 9, 10), 'hood', variant=1, holes={'south': (1, 2, 9, 7)}),
              C('head', 'capuz_ponta', (-2, -10.5, 1), (4, 2, 4), 'hood', variant=1)]
    # variacao 2: elmo de sucata com espinho
    cubes += [C('head', 'elmo', (-5.5, -9, -5), (11, 4, 10), 'metal', variant=2),
              C('head', 'espinho', (-0.5, -12, -0.5), (1, 3, 1), 'metal', variant=2),
              C('head', 'nasal', (-0.5, -5, -5.5), (1, 2, 1), 'metal', variant=2),
              C('right_arm', 'ombreira', (-2, -2.5, -2), (4, 2, 4), 'metal', variant=2)]
    pal = [dict(skin='goblinskin', tunic='brownleather', pants='leather', belt='darkwood', hat='brownleather'),
           dict(skin='goblinskin', tunic='redcloth', pants='brownleather', belt='leather', hood='hoodgreen'),
           dict(skin='goblinskin', tunic='goblinsteel', pants='leather', belt='brownleather', metal='goblinsteel')]
    piv = {'head': (0, 9.5, -1.5), 'body': (0, 9, 0), 'right_arm': (-3.75, 10, -0.5), 'left_arm': (3.75, 10, -0.5),
           'right_leg': (-1.75, 17, 0), 'left_leg': (1.75, 17, 0)}
    return Mob('goblin', 'goblin', piv, cubes, pal, scale=(0.78, 0.78, 0.78), hitbox=(0.5, 1.3))


# ==================================================================================
#  KOBOLD: pequeno reptil-cachorro, focinho comprido, chifres para tras, cauda, pernas digitigradas
# ==================================================================================
def kobold():
    face = (["       ", "       ", ".GG.GG.", ".GW.WG."],
            {'G': ('amethyst', 3), 'W': ('amethyst', -1)})
    snout = ([".....", ".N.N.", "....."], {'N': ('black', 0)})
    teeth = (["W.W.W"], {'W': ('bone', -1)})
    cubes = [
        C('body', 'torso', (-3, 0, -2), (6, 7, 4), 'skin', pattern='scales'),
        C('body', 'peito', (-2, 1, -2.5), (4, 5, 1), 'belly'),
        C('body', 'cauda', (-1.5, -1.5, 0), (3, 3, 4), 'skin', pose=(0, 6, 1.5, -0.7, 0, 0), pattern='scales'),
        C('body', 'cauda_meio', (-1, -1, 4), (2, 2, 4), 'skin', pose=(0, 6, 1.5, -0.7, 0, 0), pattern='scales'),
        C('body', 'cauda_ponta', (-0.5, -0.5, 8), (1, 1, 2), 'skin', pose=(0, 6, 1.5, -0.7, 0, 0)),
        C('head', 'cranio', (-3.5, -6, -3.5), (7, 6, 7), 'skin', face={'south': face}, pattern='scales'),
        C('head', 'focinho', (-2.5, -4, -7.5), (5, 3, 4), 'skin', face={'south': snout}),
        C('head', 'mandibula', (-2, -1, -7), (4, 1, 4), 'belly', face={'south': teeth}),
        C('right_arm', 'braco', (-1, -1, -1), (2, 6, 2), 'skin', pattern='scales'),
        C('right_arm', 'garra', (-1.5, 5, -1.5), (3, 2, 3), 'skin'),
        C('right_leg', 'coxa', (-1.5, 0, -1.5), (3, 3, 3), 'skin', pattern='scales'),
        C('right_leg', 'canela', (-1, 3, 0), (2, 3, 2), 'skin'),
        C('right_leg', 'pe', (-1.5, 6, -2.5), (3, 1, 4), 'skin'),
    ]
    horn = C('head', 'chifre_dir', (-0.5, -0.5, 0), (1, 1, 5), 'bone', pose=(-2.5, -5.5, 0.5, 0.45, 0, 0))
    fin = C('head', 'barbatana_dir', (-1, -1.5, 0), (1, 3, 3), 'belly', pose=(-3.5, -3.5, -0.5, 0, 0.35, 0))
    cubes += [horn, mirrored(horn, 'head'), fin, mirrored(fin, 'head')]
    cubes += [mirrored(c, 'left_arm') for c in cubes if c.part == 'right_arm']
    cubes += [mirrored(c, 'left_leg') for c in cubes if c.part == 'right_leg']
    cubes += [C('head', 'capacete', (-4, -7, -4), (8, 2, 8), 'copper', variant=0),
              C('head', 'aba', (-4.5, -5.5, -5), (9, 1, 2), 'copper', variant=0),
              C('head', 'vela', (-0.5, -10, -2), (1, 3, 1), 'candle', variant=0),
              C('head', 'chama', (-0.5, -11, -2), (1, 1, 1), 'flame', variant=0),
              C('body', 'cinto_ferramentas', (-3.5, 5, -2.5), (7, 1, 5), 'brownleather', variant=0)]
    cubes += [C('head', 'oculos_tira', (-4, -5, -4), (8, 1, 8), 'brownleather', variant=1),
              C('head', 'lente_dir', (-3, -5.5, -4.5), (2, 2, 1), 'amberglass', variant=1),
              C('head', 'lente_esq', (1, -5.5, -4.5), (2, 2, 1), 'amberglass', variant=1),
              C('body', 'avental', (-3, 0.5, -2.75), (6, 7, 1), 'leather', variant=1)]
    cubes += [C('body', 'mochila', (-2.5, 0.5, 2), (5, 5, 2), 'brownleather', variant=2),
              C('body', 'cristal_1', (-1.5, -2, 2.5), (1, 3, 1), 'amethyst', variant=2),
              C('body', 'cristal_2', (0.5, -3, 2.5), (1, 4, 1), 'amethyst', variant=2),
              C('body', 'cristal_3', (1.5, -1, 3), (1, 2, 1), 'amethyst', variant=2),
              C('head', 'bandana', (-4, -6.5, -4), (8, 2, 8), 'redcloth', variant=2)]
    pal = [dict(skin='koboldskin', belly='bone'),
           dict(skin='koboldred', belly='lizardsand'),
           dict(skin='koboldblue', belly='bone')]
    piv = {'head': (0, 10.5, -1), 'body': (0, 10, 0), 'right_arm': (-3.5, 11, 0), 'left_arm': (3.5, 11, 0),
           'right_leg': (-1.5, 17, 0), 'left_leg': (1.5, 17, 0)}
    return Mob('kobold', 'kobold', piv, cubes, pal, scale=(0.8, 0.8, 0.8), hitbox=(0.5, 1.2))


# ==================================================================================
#  LIZARDFOLK: alto e musculoso, focinho longo, crista, cauda grossa
# ==================================================================================
def lizardfolk():
    eyes = (["       ", "       ", ".YP.PY."], {'Y': ('eye', 0), 'P': ('black', 0)})
    nose = ([".....", ".N.N."], {'N': ('black', 0)})
    teeth = (["W.W.W"], {'W': ('bone', -1)})
    cubes = [
        C('body', 'peito', (-4.5, 0, -3), (9, 7, 6), 'skin', pattern='scales'),
        C('body', 'abdomen', (-3.5, 7, -2.5), (7, 5, 5), 'belly'),
        C('body', 'tanga', (-3.5, 10, -3.25), (7, 4, 1), 'cloth'),
        C('body', 'cauda', (-2, -2, 0), (4, 4, 7), 'skin', pose=(0, 10, 2, -0.35, 0, 0), pattern='scales'),
        C('body', 'cauda_meio', (-1.5, -1.5, 7), (3, 3, 6), 'skin', pose=(0, 10, 2, -0.35, 0, 0), pattern='scales'),
        C('body', 'cauda_ponta', (-1, -1, 13), (2, 2, 4), 'skin', pose=(0, 10, 2, -0.35, 0, 0)),
        C('head', 'cranio', (-3.5, -6, -3.5), (7, 6, 7), 'skin', face={'south': eyes}, pattern='scales'),
        C('head', 'focinho', (-2.5, -4.5, -9.5), (5, 3, 6), 'skin', face={'south': nose}, pattern='scales'),
        C('head', 'mandibula', (-2, -1.5, -9), (4, 1, 6), 'belly', face={'south': teeth}),
        C('head', 'crista', (-0.5, -9, -3), (1, 3, 8), 'crest'),
        C('right_arm', 'ombro', (-2, -1.5, -2), (4, 5, 4), 'skin', pattern='scales'),
        C('right_arm', 'antebraco', (-1.5, 3.5, -1.5), (3, 6, 3), 'skin', pattern='scales'),
        C('right_arm', 'mao', (-2, 9, -2), (4, 2, 4), 'skin'),
        C('right_leg', 'coxa', (-2, 0, -2), (4, 6, 4), 'skin', pattern='scales'),
        C('right_leg', 'canela', (-1.5, 6, -0.5), (3, 4, 3), 'skin'),
        C('right_leg', 'pe', (-2, 10, -3.5), (4, 2, 5), 'skin'),
    ]
    frill = C('head', 'aleta_dir', (-1, -2, 0), (1, 4, 3), 'crest', pose=(-3.5, -5, 0.5, 0, 0.4, 0))
    cubes += [frill, mirrored(frill, 'head')]
    cubes += [mirrored(c, 'left_arm') for c in cubes if c.part == 'right_arm']
    cubes += [mirrored(c, 'left_leg') for c in cubes if c.part == 'right_leg']
    cubes += [C('head', 'pena_1', (-2.5, -11, 0), (1, 4, 1), 'feather', variant=0),
              C('head', 'pena_2', (-0.5, -12.5, 1), (1, 5, 1), 'feather', variant=0),
              C('head', 'pena_3', (1.5, -11, 0), (1, 4, 1), 'feather', variant=0),
              C('body', 'colar', (-3.5, -0.5, -3.25), (7, 1, 1), 'bone', variant=0),
              C('body', 'pingente', (-1, 0.5, -3.5), (2, 2, 1), 'emerald', variant=0)]
    pauldron = C('right_arm', 'ombreira_osso', (-2.5, -2.5, -2.5), (5, 2, 5), 'bone', variant=1)
    cubes += [pauldron, mirrored(pauldron, 'left_arm'),
              C('body', 'cinto_guerra', (-4, 6.5, -3.25), (8, 1, 1), 'bone', variant=1),
              C('head', 'cicatriz', (-3.75, -4, -3.75), (1, 1, 1), 'belly', variant=1)]
    cubes += [C('head', 'chapeu', (-5.5, -7, -5.5), (11, 1, 11), 'straw', variant=2),
              C('head', 'chapeu_topo', (-3.5, -9, -3.5), (7, 2, 7), 'straw', variant=2),
              C('body', 'rede', (-2.5, 2, 3), (5, 6, 1), 'brownleather', variant=2)]
    pal = [dict(skin='lizardskin', belly='lizardsand', crest='lizardcrest', cloth='leather'),
           dict(skin='lizardbrown', belly='bone', crest='redcloth', cloth='dsteel'),
           dict(skin='lizardsand', belly='bone', crest='lizardcrest', cloth='bluecloth')]
    piv = {'head': (0, 0.5, -1), 'body': (0, 0, 0), 'right_arm': (-6.5, 2, 0), 'left_arm': (6.5, 2, 0),
           'right_leg': (-2.25, 12, 0), 'left_leg': (2.25, 12, 0)}
    return Mob('lizardfolk', 'lizardfolk', piv, cubes, pal, scale=(0.95, 0.95, 0.95), hitbox=(0.7, 1.95))


# ==================================================================================
#  ANAO: baixo e largo, barba enorme, nariz grande, bracos grossos, botas pesadas
# ==================================================================================
def anao():
    eyes = (["........", ".BB..BB.", "..E..E.."], {'B': ('beard', 1), 'E': ('black', 0)})
    cubes = [
        C('body', 'tronco', (-5, 0, -3), (10, 12, 6), 'tunic'),
        C('body', 'cinto', (-5.5, 8, -3.5), (11, 2, 7), 'belt'),
        C('body', 'fivela', (-1.5, 7.5, -4), (3, 3, 1), 'gold'),
        C('head', 'cabeca', (-4, -8, -4), (8, 8, 8), 'skin', face={'south': eyes}),
        C('head', 'nariz', (-1.5, -5, -5.5), (3, 3, 2), 'skin'),
        C('head', 'barba', (-4.5, -3, -5), (9, 7, 2), 'beard'),
        C('head', 'barba_ponta', (-3, 4, -4.75), (6, 3, 2), 'beard'),
        C('head', 'bigode', (-4, -3.5, -5.5), (8, 1, 1), 'beard'),
        C('right_arm', 'braco', (-3, -1.5, -2), (4, 7, 4), 'tunic'),
        C('right_arm', 'bracadeira', (-3.5, 4.5, -2.5), (5, 1, 5), 'belt'),
        C('right_arm', 'punho', (-3, 5.5, -2), (4, 4, 4), 'skin'),
        C('right_leg', 'perna', (-2, 0, -2), (4, 3, 4), 'pants'),
        C('right_leg', 'bota', (-2.5, 3, -3), (5, 3, 5), 'boots'),
    ]
    cubes += [mirrored(c, 'left_arm') for c in cubes if c.part == 'right_arm']
    cubes += [mirrored(c, 'left_leg') for c in cubes if c.part == 'right_leg']
    horn = C('head', 'chifre_dir', (-3, -1, -1), (3, 2, 2), 'bone', variant=0, pose=(-4.5, -7.5, 0, 0, 0, 0.5))
    hornt = C('head', 'chifre_dir_ponta', (-4, -2.5, -0.5), (1, 2, 1), 'bone', variant=0, pose=(-4.5, -7.5, 0, 0, 0, 0.5))
    cubes += [C('head', 'elmo', (-4.5, -9, -4.5), (9, 4, 9), 'metal', variant=0),
              C('head', 'elmo_crista', (-0.5, -10, -4.5), (1, 1, 9), 'gold', variant=0),
              horn, hornt, mirrored(horn, 'head'), mirrored(hornt, 'head')]
    cubes += [C('head', 'gorro_mineiro', (-4.5, -9, -4.5), (9, 3, 9), 'brownleather', variant=1),
              C('head', 'lanterna', (-1, -9, -5.5), (2, 2, 1), 'flame', variant=1),
              C('body', 'bolsa_pedras', (3, 6, -3.5), (3, 3, 2), 'leather', variant=1)]
    cubes += [C('head', 'tranca_dir', (-3.5, 7, -4.5), (2, 3, 1), 'beard', variant=2),
              C('head', 'tranca_esq', (1.5, 7, -4.5), (2, 3, 1), 'beard', variant=2),
              C('head', 'anel_dir', (-3.75, 6.5, -4.75), (2, 1, 1), 'gold', variant=2),
              C('head', 'anel_esq', (1.75, 6.5, -4.75), (2, 1, 1), 'gold', variant=2),
              C('body', 'ombreira_couro', (-5.5, -0.5, -3.5), (11, 2, 7), 'brownleather', variant=2)]
    pal = [dict(skin='dwarfskin', tunic='redcloth', belt='brownleather', pants='leather', boots='darkwood', beard='beard', metal='steel'),
           dict(skin='dwarfskin', tunic='bluecloth', belt='leather', pants='brownleather', boots='darkwood', beard='beardbrown'),
           dict(skin='dwarfskin', tunic='cloth', belt='darkwood', pants='leather', boots='brownleather', beard='beardgrey')]
    piv = {'head': (0, 6, -0.5), 'body': (0, 6, 0), 'right_arm': (-6.25, 7.5, 0), 'left_arm': (6.25, 7.5, 0),
           'right_leg': (-2.5, 18, 0), 'left_leg': (2.5, 18, 0)}
    return Mob('anao', 'anao', piv, cubes, pal, scale=(0.88, 0.88, 0.88), hitbox=(0.7, 1.4))


# ==================================================================================
#  ELFO: alto e esguio, orelhas longas, cabelo comprido, bracos e pernas finos
# ==================================================================================
def elfo():
    eyes = (["       ", "       ", "       ", ".WE.EW.", "       ", "...M..."],
            {'W': ('white', 0), 'E': ('emerald', 3), 'M': ('skin', 1)})
    cubes = [
        C('body', 'torso', (-3.5, 0, -2), (7, 11, 4), 'tunic'),
        C('body', 'faixa', (-4, 7.5, -2.5), (8, 1, 5), 'sash'),
        C('body', 'gola', (-2.5, -0.5, -2.5), (5, 1, 1), 'trim'),
        C('head', 'cabeca', (-3.5, -8, -3.5), (7, 8, 7), 'skin', face={'south': eyes}),
        C('head', 'cabelo_topo', (-4, -8.5, -4), (8, 3, 8), 'hair', holes={'south': (1, 2, 6, 1)}),
        C('head', 'cabelo_tras', (-4, -6, 3), (8, 12, 1), 'hair'),
        C('right_arm', 'braco', (-1, -1.5, -1), (2, 10, 2), 'tunic'),
        C('right_arm', 'bracelete', (-1.5, 5.5, -1.5), (3, 3, 3), 'belt'),
        C('right_arm', 'mao', (-1, 8.5, -1), (2, 2, 2), 'skin'),
        C('right_leg', 'perna', (-1.5, 0, -1.5), (3, 10, 3), 'pants'),
        C('right_leg', 'bota', (-2, 10, -2.5), (4, 3, 4), 'belt'),
    ]
    ear = C('head', 'orelha_dir', (-4, -1, -0.5), (4, 2, 1), 'skin', pose=(-3.5, -4.5, 0, 0, 0, 0.6))
    tip = C('head', 'orelha_dir_ponta', (-6, -0.5, -0.5), (2, 1, 1), 'skin', pose=(-3.5, -4.5, 0, 0, 0, 0.6))
    cubes += [ear, tip, mirrored(ear, 'head'), mirrored(tip, 'head')]
    cubes += [mirrored(c, 'left_arm') for c in cubes if c.part == 'right_arm']
    cubes += [mirrored(c, 'left_leg') for c in cubes if c.part == 'right_leg']
    cubes += [C('head', 'capuz', (-4.5, -9, -4.5), (9, 9, 9), 'hood', variant=0, holes={'south': (1, 3, 7, 6)}),
              C('body', 'aljava', (0.5, -1, 2), (3, 10, 2), 'brownleather', variant=0, pose=(0, 0, 0, 0, 0, -0.3)),
              C('body', 'flechas', (1, -3.5, 2.5), (2, 3, 1), 'feather', variant=0, pose=(0, 0, 0, 0, 0, -0.3))]
    cubes += [C('body', 'manto', (-4, 10, -2.5), (8, 9, 5), 'tunic', variant=1),
              C('head', 'tiara', (-4, -6.75, -4), (8, 1, 8), 'gold', variant=1),
              C('head', 'gema_tiara', (-0.5, -7.25, -4.5), (1, 1, 1), 'emerald', variant=1)]
    cubes += [C('body', 'capa_folhas', (-4.5, 0, 2), (9, 14, 1), 'leaves', variant=2, pattern='leaves'),
              C('head', 'coroa_flores', (-4.25, -9, -4.25), (9, 1, 9), 'flowers', variant=2, pattern='leaves')]
    pal = [dict(skin='elfskin', tunic='cloth', sash='brownleather', trim='silver', hair='elfhair', belt='brownleather', pants='leather', hood='hoodgreen'),
           dict(skin='elfskin', tunic='purplecloth', sash='gold', trim='gold', hair='elfhairsilver', belt='darkwood', pants='whitecloth'),
           dict(skin='elfskin', tunic='hoodgreen', sash='leather', trim='silver', hair='elfhairdark', belt='brownleather', pants='brownleather')]
    piv = {'head': (0, 0, 0), 'body': (0, 0, 0), 'right_arm': (-4.5, 1.5, 0), 'left_arm': (4.5, 1.5, 0),
           'right_leg': (-1.75, 11, 0), 'left_leg': (1.75, 11, 0)}
    return Mob('elfo', 'elfo', piv, cubes, pal, scale=(0.95, 0.95, 0.95), hitbox=(0.55, 1.95))


# ==================================================================================
#  ORC: enorme, ombros largos, cabeca baixa e para a frente, mandibula com presas
# ==================================================================================
def orc():
    eyes = (["........",
             "........",
             ".DDDDDD.",
             ".YP..PY.",
             "........"],
            {'D': ('skin', 0), 'Y': ('lizardcrest', -1), 'P': ('black', 0)})
    boca = ([".........", ".MMMMMMM.", "........."], {'M': ('black', 0)})
    caveira = (["B.B", "BBB"], {'B': ('black', 0)})
    peito = (["............", "............", ".....DD.....", ".DDDDDDDDDD.", "............", "............"], {'D': ('skin', 1)})
    cubes = [
        C('body', 'peito', (-6, 0, -3.5), (12, 7, 7), 'torso', face={'south': peito}),
        C('body', 'corcova', (-5, -1.5, -2), (10, 2, 5), 'torso'),
        C('body', 'abdomen', (-4.5, 7, -2.5), (9, 4, 5), 'torso'),
        C('body', 'cinto', (-5, 10, -3), (10, 2, 6), 'belt'),
        C('body', 'fivela', (-1.5, 9.5, -3.75), (3, 2, 1), 'bone', face={'south': caveira}),
        C('body', 'tanga', (-3, 12, -3.25), (6, 5, 1), 'cloth'),
        C('body', 'tanga_tras', (-3, 12, 2.25), (6, 5, 1), 'cloth'),
        C('head', 'cranio', (-4, -8, -4), (8, 7, 8), 'skin', face={'south': eyes}),
        C('head', 'testa', (-4.25, -5.75, -4.75), (8, 1, 1), 'skin'),
        C('head', 'nariz', (-1, -4.5, -5), (2, 2, 1), 'skin'),
        C('head', 'mandibula', (-4.5, -2.5, -5), (9, 3, 6), 'skin', face={'south': boca}),
        C('right_arm', 'ombro', (-2.5, -2, -2.5), (5, 6, 5), 'skin'),
        C('right_arm', 'antebraco', (-2, 4, -2), (4, 5, 4), 'skin'),
        C('right_arm', 'munhequeira', (-2.5, 6, -2.5), (5, 2, 5), 'belt'),
        C('right_arm', 'mao', (-2.5, 8, -2.5), (5, 3, 5), 'skin'),
        C('right_leg', 'coxa', (-2.5, 0, -2.5), (5, 6, 5), 'pants'),
        C('right_leg', 'canela', (-2, 6, -2), (4, 3, 4), 'pants'),
        C('right_leg', 'bota', (-2.5, 8, -3.5), (5, 4, 6), 'boots'),
    ]
    presa = C('head', 'presa_dir', (-3.75, -4.75, -5.5), (1, 3, 1), 'bone')
    ear = C('head', 'orelha_dir', (-4, -1, -0.5), (4, 2, 1), 'skin', pose=(-3.75, -4.5, 0, 0, 0, 0.35))
    cubes += [presa, mirrored(presa, 'head'), ear, mirrored(ear, 'head')]
    cubes += [mirrored(c, 'left_arm') for c in cubes if c.part == 'right_arm']
    cubes += [mirrored(c, 'left_leg') for c in cubes if c.part == 'right_leg']
    # variacao 0: coque alto e pele de lobo no ombro
    cubes += [C('head', 'coque', (-1.5, -11, 0), (3, 3, 3), 'hair', variant=0),
              C('head', 'coque_fio', (-0.5, -13, 1), (1, 3, 1), 'hair', variant=0),
              C('body', 'pele_ombro', (-6.5, -2, -4), (13, 3, 8), 'fur', variant=0)]
    # variacao 1: ferreiro careca com avental e brincos
    cubes += [C('body', 'avental', (-4.5, 1, -4), (9, 12, 1), 'brownleather', variant=1),
              C('body', 'avental_tira', (-6.25, 0.5, -3.75), (13, 1, 8), 'leather', variant=1),
              C('head', 'brinco_dir', (-7.5, -3.5, -0.5), (1, 2, 1), 'gold', variant=1),
              C('head', 'brinco_esq', (6.5, -3.5, -0.5), (1, 2, 1), 'gold', variant=1)]
    # variacao 2: trancas, faixa e penas
    cubes += [C('head', 'cabelo', (-4.5, -9, -4), (9, 3, 9), 'hair', variant=2, holes={'south': (1, 2, 7, 1)}),
              C('head', 'cabelo_tras', (-4.5, -6, 3.5), (9, 8, 1), 'hair', variant=2),
              C('head', 'tranca_dir', (-5.25, -4, -3), (1, 9, 2), 'hair', variant=2),
              C('head', 'tranca_esq', (4.25, -4, -3), (1, 9, 2), 'hair', variant=2),
              C('head', 'faixa', (-4.75, -7, -4.5), (9, 1, 9), 'redcloth', variant=2),
              C('head', 'pena', (3.5, -12, 0), (1, 5, 1), 'feather', variant=2),
              C('body', 'colar_presas', (-4.5, 0, -4), (9, 1, 1), 'bone', variant=2)]
    pal = [dict(skin='orcskin', torso='orcskin', belt='brownleather', cloth='redcloth', pants='brownleather', boots='darkwood', hair='black', fur='beardgrey'),
           dict(skin='orcbrown', torso='orcbrown', belt='darkwood', cloth='leather', pants='leather', boots='darkwood'),
           dict(skin='orcskin', torso='leather', belt='brownleather', cloth='redcloth', pants='leather', boots='brownleather', hair='elfhairdark')]
    piv = {'head': (0, 1.5, -3), 'body': (0, 0, 0), 'right_arm': (-8, 2, 0), 'left_arm': (8, 2, 0),
           'right_leg': (-2.75, 12, 0), 'left_leg': (2.75, 12, 0)}
    return Mob('orc', 'orc', piv, cubes, pal, scale=(1.02, 1.02, 1.02), hitbox=(0.8, 2.0))


# ==================================================================================
#  MORTO-VIVO: magro, costelas a mostra, bracos e canelas so de osso, olhos acesos
# ==================================================================================
def morto():
    olhos = (["........",
              ".DDD.DD.",
              ".DGD.DGD",
              ".DDD.DDD",
              "...NN...",
              "........"], {'D': ('black', 0), 'G': ('alma', -2), 'N': ('black', 0)})
    dentes = (["BMBMBM", "MBMBMB"], {'B': ('bone', -1), 'M': ('black', 0)})
    costelas = (["BBBSSBBB",
                 "DDDSSDDD",
                 "BBBSSBBB",
                 "DDDSSDDD",
                 ".BBSSBB.",
                 ".DDSSDD.",
                 "..BSSB.."], {'B': ('bone', 3), 'S': ('bone', 4), 'D': ('black', 0)})
    costas = (["...BB...", "BBBBBBB.", "...BB...", ".BBBBBBB", "...BB...", "..BBBB..", "...BB..."], {'B': ('bone', 2)})
    cubes = [
        C('body', 'costelas', (-4, 0, -2), (8, 7, 4), 'skin', face={'south': costelas, 'north': costas}),
        C('body', 'clavicula', (-4.5, -0.5, -1.5), (9, 1, 3), 'bone'),
        C('body', 'espinha', (-1, 7, -0.75), (2, 4, 2), 'bone'),
        C('body', 'quadril', (-3.5, 9.5, -2.25), (7, 3, 4), 'pants'),
        C('head', 'cranio', (-4, -8, -4), (8, 6, 8), 'skin', face={'south': olhos}),
        C('head', 'mandibula', (-3, -2.25, -3.75), (6, 2, 6), 'bone', face={'south': dentes}),
        C('right_arm', 'umero', (-1.5, -2, -1.5), (3, 5, 3), 'skin'),
        C('right_arm', 'radio', (-1, 3, -1), (2, 6, 2), 'bone'),
        C('right_arm', 'mao', (-1.5, 8, -1.5), (3, 2, 3), 'skin'),
        C('right_leg', 'femur', (-1.75, 0, -1.75), (3, 6, 3), 'pants'),
        C('right_leg', 'tibia', (-1, 6, -1), (2, 5, 2), 'bone'),
        C('right_leg', 'pe', (-1.5, 10, -3), (3, 2, 5), 'skin'),
    ]
    cubes += [mirrored(c, 'left_arm') for c in cubes if c.part == 'right_arm']
    cubes += [mirrored(c, 'left_leg') for c in cubes if c.part == 'right_leg']
    # variacao 0: coveiro, de chapeu velho, sobretudo e lampiao no cinto
    cubes += [C('head', 'aba', (-6, -8, -6), (12, 1, 12), 'chapeu', variant=0),
              C('head', 'copa', (-3.5, -12, -3.5), (7, 4, 7), 'chapeu', variant=0),
              C('head', 'fita', (-3.75, -9.25, -3.75), (8, 1, 8), 'cloth', variant=0),
              C('body', 'casaco', (-4.5, 0, -2.5), (9, 10, 5), 'cloth', variant=0, holes={'south': (2, 0, 5, 9)}),
              C('body', 'capa_casaco', (-4.5, 9.5, 1.75), (9, 8, 1), 'cloth', variant=0),
              C('body', 'lampiao', (-6, 10, -3), (2, 3, 2), 'alma', variant=0),
              C('body', 'lampiao_topo', (-6.25, 9, -3.25), (3, 1, 3), 'dsteel', variant=0)]
    # variacao 1: nobre comido de tracas, com gola de babados e corrente
    cubes += [C('head', 'cabelo', (-4.25, -8.5, -3), (8, 2, 7), 'beardgrey', variant=1),
              C('head', 'cabelo_tras', (-4, -7, 3.5), (8, 8, 1), 'beardgrey', variant=1),
              C('head', 'monoculo', (0.75, -6.25, -4.5), (3, 3, 1), 'gold', variant=1, face={'south': (["GGG", "GAG", "GGG"], {'G': ('gold', 3), 'A': ('alma', -1)})}),
              C('body', 'gola', (-5, -1.25, -3), (10, 2, 6), 'whitecloth', variant=1),
              C('body', 'colete', (-4.5, 1, -2.5), (9, 9, 5), 'cloth', variant=1, holes={'south': (3, 0, 3, 5)}),
              C('body', 'corrente', (-3, 7.5, -3), (6, 1, 1), 'gold', variant=1)]
    # variacao 2: viuva de veu e vestido rasgado
    cubes += [C('head', 'veu', (-4.5, -9, -4.5), (9, 3, 9), 'cloth', variant=2),
              C('head', 'cabelo_tras_veu', (-4.5, -6, 3.5), (9, 12, 1), 'cloth', variant=2),
              C('head', 'flor', (3, -10, -4), (2, 2, 2), 'redcloth', variant=2),
              C('body', 'corpete', (-4.5, 2, -2.5), (9, 8, 5), 'cloth', variant=2),
              C('body', 'saia', (-5, 10, -3.5), (10, 9, 7), 'cloth', variant=2),
              C('body', 'broche', (-1, 1.5, -3), (2, 2, 1), 'alma', variant=2)]
    pal = [dict(skin='mortoskin', pants='brownleather', cloth='leather', chapeu='darkwood'),
           dict(skin='mortopalido', pants='mortalha', cloth='purplecloth'),
           dict(skin='mortoroxo', pants='mortalha', cloth='mortalha')]
    piv = {'head': (0, 0, -0.5), 'body': (0, 0, 0), 'right_arm': (-5.5, 2, 0), 'left_arm': (5.5, 2, 0),
           'right_leg': (-2, 12, 0), 'left_leg': (2, 12, 0)}
    return Mob('morto', 'morto', piv, cubes, pal, scale=(1.0, 1.0, 1.0), hitbox=(0.6, 1.95))


# ==================================================================================
#  EXILADO: alto, chifres para tras, tentaculos no queixo, cauda grossa, pernas de casco
# ==================================================================================
def exilado():
    rosto = (["........",
              "..L..L..",
              ".DD..DD.",
              ".YY..YY.",
              "........",
              "...NN...",
              "........"], {'D': ('skin', 0), 'Y': ('luz', 3), 'N': ('skin', 1), 'L': ('skin', 4)})
    peito = ([".........", "...LLL...", "..L.R.L..", "....R....", "...RRR...", "....R...."], {'L': ('gold', 4), 'R': ('prisma', 3)})
    cubes = [
        C('body', 'peito', (-5, 0, -3), (10, 7, 6), 'cloth', face={'south': peito}),
        C('body', 'cintura', (-4, 7, -2.5), (8, 4, 5), 'cloth'),
        C('body', 'cinto', (-4.5, 9.5, -3), (9, 2, 6), 'belt'),
        C('body', 'cinto_gema', (-1, 9.5, -3.5), (2, 2, 1), 'prisma'),
        C('body', 'cauda', (-2, -2, 0), (4, 4, 6), 'skin', pose=(0, 10, 2, -0.55, 0, 0)),
        C('body', 'cauda_meio', (-1.5, -1.5, 6), (3, 3, 5), 'skin', pose=(0, 10, 2, -0.55, 0, 0)),
        C('body', 'cauda_ponta', (-1, -1, 11), (2, 2, 4), 'skin', pose=(0, 10, 2, -0.55, 0, 0)),
        C('head', 'cranio', (-4, -8, -4), (8, 8, 8), 'skin', face={'south': rosto}),
        C('head', 'crista_1', (-2, -8.75, -4.5), (4, 3, 1), 'skin'),
        C('head', 'crista_2', (-1, -9.5, -4), (2, 2, 6), 'skin'),
        C('right_arm', 'ombro', (-2, -2, -2), (4, 6, 4), 'cloth'),
        C('right_arm', 'antebraco', (-1.75, 4, -1.75), (3, 5, 3), 'skin'),
        C('right_arm', 'bracelete', (-2, 6, -2), (4, 2, 4), 'gold'),
        C('right_arm', 'mao', (-2, 9, -2), (4, 2, 4), 'skin'),
        C('right_leg', 'coxa', (-2.25, 0, -2.5), (5, 5, 5), 'pants'),
        C('right_leg', 'joelho', (-1.75, 4.5, -3), (4, 3, 4), 'pants'),
        C('right_leg', 'canela', (-1.25, 7, -0.5), (3, 4, 3), 'skin'),
        C('right_leg', 'casco', (-1.75, 10, -2), (4, 2, 4), 'casco'),
    ]
    lado = [C('head', 'chifre_dir', (-2, -1.5, 0), (2, 3, 5), 'chifre', pose=(-3.5, -6.5, 0, 0.35, 0, 0)),
            C('head', 'chifre_dir_ponta', (-1.75, -1, 5), (1, 2, 4), 'chifre', pose=(-3.5, -6.5, 0, 0.35, 0, 0)),
            C('head', 'orelha_dir', (-4, -1, 0), (4, 2, 1), 'skin', pose=(-3.75, -4, 0, 0, 0, 0.25)),
            C('head', 'tentaculo_dir', (-3.5, -1, -4.5), (1, 6, 1), 'skin')]
    cubes += lado + [mirrored(c, 'head') for c in lado]
    cubes += [mirrored(c, 'left_arm') for c in cubes if c.part == 'right_arm']
    cubes += [mirrored(c, 'left_leg') for c in cubes if c.part == 'right_leg']
    # variacao 0: artifice, tentaculos longos, avental de ferramentas e cristal no peito
    cubes += [C('head', 'tentaculo_meio', (-2, -1, -4.75), (1, 8, 1), 'skin', variant=0), C('head', 'tentaculo_meio_2', (1, -1, -4.75), (1, 8, 1), 'skin', variant=0),
              C('head', 'argola', (-2.25, 3, -5), (5, 1, 1), 'gold', variant=0),
              C('body', 'avental', (-3.5, 11, -3.25), (7, 7, 1), 'faixa', variant=0), C('body', 'bolsa', (3.5, 10, -2), (2, 4, 4), 'belt', variant=0),
              C('body', 'cristal_costas', (-1, -1, 3), (2, 6, 2), 'prisma', variant=0)]
    # variacao 1: sacerdotisa, cabelo comprido, tiara e tunica clara
    cubes += [C('head', 'cabelo', (-4.5, -9, -3), (9, 3, 8), 'hair', variant=1), C('head', 'cabelo_tras', (-4.5, -6, 3.5), (9, 13, 2), 'hair', variant=1),
              C('head', 'tiara', (-4.5, -7, -4.5), (9, 1, 9), 'gold', variant=1), C('head', 'tiara_gema', (-1, -8, -5), (2, 2, 1), 'prisma', variant=1),
              C('body', 'saia', (-5, 11, -3.25), (10, 8, 7), 'cloth', variant=1), C('body', 'estola', (-1.5, 11, -3.75), (3, 9, 1), 'faixa', variant=1)]
    # variacao 2: piloto, capa curta, ombreira e lente
    cubes += [C('head', 'cabelo_curto', (-4.5, -8.75, -2), (9, 4, 7), 'hair', variant=2), C('head', 'coque', (-1.5, -9, 4.5), (3, 4, 3), 'hair', variant=2),
              C('head', 'lente', (0.5, -5.75, -5), (3, 3, 1), 'gold', variant=2, face={'south': (["GGG", "GPG", "GGG"], {'G': ('gold', 4), 'P': ('prisma', 3)})}),
              C('body', 'capa', (-5, 0, 3.25), (10, 9, 1), 'faixa', variant=2), C('body', 'lenco', (-4.5, -1, -3.25), (9, 2, 6), 'faixa', variant=2),
              C('right_arm', 'ombreira', (-3, -3, -2.5), (5, 3, 5), 'silver', variant=2)]
    pal = [dict(skin='exilskin', cloth='purplecloth', faixa='brownleather', pants='brownleather', belt='leather', chifre='bone', casco='dsteel'),
           dict(skin='exilclaro', cloth='whitecloth', faixa='purplecloth', pants='whitecloth', belt='gold', chifre='exilclaro', casco='dsteel', hair='elfhairsilver'),
           dict(skin='exilroxo', cloth='bluecloth', faixa='redcloth', pants='brownleather', belt='leather', chifre='bone', casco='dsteel', hair='elfhairdark')]
    piv = {'head': (0, 0, -0.5), 'body': (0, 0, 0), 'right_arm': (-7, 2, 0), 'left_arm': (7, 2, 0), 'right_leg': (-2.5, 12, 0), 'left_leg': (2.5, 12, 0)}
    return Mob('exilado', 'exilado', piv, cubes, pal, scale=(1.08, 1.08, 1.08), hitbox=(0.75, 2.15))


ALL = [goblin, kobold, lizardfolk, anao, elfo, orc, morto, exilado]
