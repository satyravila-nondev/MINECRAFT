"""
Modelos de entidade (mobs) e de armadura 3D.

Cada modelo parte do corpo humanoide padrao do Minecraft (cabeca, corpo, bracos, pernas)
e recebe cubos extras (orelhas, focinho, cauda, barba, ombreiras...). Daqui saem:
  - client/model/GeneratedModels.java  (LayerDefinitions para o Forge)
  - texturas 64x64 (entity/<mob>.png e models/armor/<peca>.png)
  - previa renderizada

Coordenadas no padrao dos modelos de entidade do Minecraft: y cresce para BAIXO,
a frente da cabeca fica em z negativo. Angulos em radianos.
"""
import math

import numpy as np

from arte_base import RAMPS
import sprites_2d as S2

PIVOTS = {'head': (0, 0, 0), 'hat': (0, 0, 0), 'body': (0, 0, 0), 'right_arm': (-5, 2, 0),
          'left_arm': (5, 2, 0), 'right_leg': (-1.9, 12, 0), 'left_leg': (1.9, 12, 0)}
BASE = {  # parte: (origem, tamanho, texOffs, mirror)
    'head': ((-4, -8, -4), (8, 8, 8), (0, 0), False),
    'body': ((-4, 0, -2), (8, 12, 4), (16, 16), False),
    'right_arm': ((-3, -2, -2), (4, 12, 4), (40, 16), False),
    'left_arm': ((-1, -2, -2), (4, 12, 4), (40, 16), True),
    'right_leg': ((-2, 0, -2), (4, 12, 4), (0, 16), False),
    'left_leg': ((-2, 0, -2), (4, 12, 4), (0, 16), True),
}


class Cube:
    def __init__(self, parent, name, origin, size, mat, pose=(0, 0, 0, 0, 0, 0), mirror=False, detail=None):
        assert all(float(s).is_integer() for s in size), f'{name}: tamanho precisa ser inteiro'
        assert sum(1 for a in pose[3:] if a) <= 1, f'{name}: so uma rotacao por cubo'
        self.parent, self.name, self.origin, self.size = parent, name, origin, tuple(int(s) for s in size)
        self.mat, self.pose, self.mirror, self.detail = mat, pose, mirror, detail
        self.uv = None


class EntityModelSpec:
    def __init__(self, name, java_name, cubes, deformation=0.0, base_texture=None, scale=(1, 1, 1)):
        self.name, self.java_name, self.cubes = name, java_name, cubes
        self.deformation, self.base_texture, self.scale = deformation, base_texture, scale

    # ---------------- texturas ----------------
    def allocate(self):
        x = y = rowh = 0
        y = 32
        for c in self.cubes:
            w, h, d = c.size
            fw, fh = 2 * (w + d), d + h
            if x + fw > 64:
                x, y, rowh = 0, y + rowh, 0
            if y + fh > 64:
                raise RuntimeError(f'{self.name}: sem espaco de textura para {c.name}')
            c.uv = (x, y)
            x += fw
            rowh = max(rowh, fh)

    def texture(self, base_painter=None):
        img = np.zeros((64, 64, 4))
        if self.base_texture is not None:
            img[:32] = self.base_texture
        if base_painter:
            base_painter(img)
        for k, c in enumerate(self.cubes):
            w, h, d = c.size
            faces = S2.box_faces(c.uv[0], c.uv[1], w, h, d)
            for j, (face, rect) in enumerate(faces.items()):
                if rect[2] > 0 and rect[3] > 0:
                    S2.fill(img, rect, c.mat, seed=k * 6 + j)
            if c.detail:
                c.detail(img, faces)
        return img

    # ---------------- Java ----------------
    def java_method(self):
        f = lambda v: f'{float(v)}F'
        lines = [f'    public static LayerDefinition {self.java_name}() {{',
                 f'        MeshDefinition mesh = HumanoidModel.createMesh(new CubeDeformation({f(self.deformation)}), 0.0F);',
                 '        PartDefinition root = mesh.getRoot();']
        parents = sorted({c.parent for c in self.cubes})
        for p in parents:
            lines.append(f'        PartDefinition {camel(p)} = root.getChild("{p}");')
        for c in self.cubes:
            ox, oy, oz, rx, ry, rz = c.pose
            mirror = '.mirror()' if c.mirror else ''
            lines.append(
                f'        {camel(c.parent)}.addOrReplaceChild("{c.name}", CubeListBuilder.create().texOffs({c.uv[0]}, {c.uv[1]}){mirror}'
                f'.addBox({f(c.origin[0])}, {f(c.origin[1])}, {f(c.origin[2])}, {f(c.size[0])}, {f(c.size[1])}, {f(c.size[2])}), '
                f'PartPose.offsetAndRotation({f(ox)}, {f(oy)}, {f(oz)}, {f(rx)}, {f(ry)}, {f(rz)}));')
        lines += ['        return LayerDefinition.create(mesh, 64, 64);', '    }']
        return '\n'.join(lines)

    # ---------------- previa ----------------
    def elements(self, tex_key, hidden=(), inflate=None):
        """Converte para o espaco do mundo (y para cima, frente em +z) para o renderizador."""
        sx, sy, sz = self.scale
        infl = self.deformation if inflate is None else inflate
        out = []

        def add(origin, size, uv, mirror, pivot, rotation=None, grow=0.0):
            (x, y, z), (w, h, d) = origin, size
            px, py, pz = pivot
            x0, y0, z0 = px + x - grow, py + y - grow, pz + z - grow
            x1, y1, z1 = px + x + w + grow, py + y + h + grow, pz + z + d + grow
            f = [x0 * sx, (24 - y1) * sy, -z1 * sz]
            t = [x1 * sx, (24 - y0) * sy, -z0 * sz]
            faces = S2.box_faces(uv[0], uv[1], w, h, d)
            uvs = {}
            for face, (fx, fy, fw, fh) in faces.items():
                uvs[face] = (fx, fy, fx + fw, fy + fh)
            if mirror:
                uvs['west'], uvs['east'] = uvs['east'], uvs['west']
                uvs = {k: (v[2], v[1], v[0], v[3]) for k, v in uvs.items()}
            out.append(dict(f=f, t=t, uv=uvs, tex=tex_key, rotation=rotation))

        for part, (origin, size, uv, mirror) in BASE.items():
            if part in hidden:
                continue
            add(origin, size, uv, mirror, PIVOTS[part], grow=infl)
        for c in self.cubes:
            if c.parent in hidden:
                continue
            ox, oy, oz, rx, ry, rz = c.pose
            pv = PIVOTS[c.parent]
            pivot = (pv[0] + ox, pv[1] + oy, pv[2] + oz)
            rot = None
            if rx or ry or rz:
                axis, ang = ('x', math.degrees(rx)) if rx else (('y', -math.degrees(ry)) if ry else ('z', -math.degrees(rz)))
                rot = dict(axis=axis, angle=ang, origin=[pivot[0] * sx, (24 - pivot[1]) * sy, -pivot[2] * sz])
            add(c.origin, c.size, c.uv, c.mirror, pivot, rotation=rot)
        return out


def camel(s):
    p = s.split('_')
    return p[0] + ''.join(x.title() for x in p[1:])


# ==================================================================================
#  Pintura da pele/roupa dos mobs
# ==================================================================================
def paint_parts(img, spec):
    """spec: parte -> lista de (linha_inicial, linha_final, material) aplicada a todas as faces."""
    regions = {'head': S2.HEAD, 'body': S2.BODY, 'arm': S2.ARM, 'leg': S2.LEG}
    for part, bands in spec.items():
        for k, (face, rect) in enumerate(regions[part].items()):
            x0, y0, w, h = rect
            for (r0, r1, mat) in bands:
                if face in ('up', 'down'):
                    if r0 == 0:
                        S2.fill(img, rect, mat, seed=k)
                    continue
                S2.fill(img, rect, mat, rows=(min(r0, h), min(r1, h)), pattern=S2.noise, seed=k)


def put(img, x, y, mat, idx=-1):
    ramp = RAMPS[mat]
    img[y, x, :3] = ramp[idx if idx >= 0 else len(ramp) + idx]
    img[y, x, 3] = 255


FACE = (8, 8)   # canto da face frontal da cabeca na textura


def eyes(img, row, mat, pupil='black', cols=((1, 2), (5, 6)), white=None):
    fx, fy = FACE
    for a, b in cols:
        if white:
            put(img, fx + a, fy + row, white)
            put(img, fx + b, fy + row, pupil, 0)
        else:
            put(img, fx + a, fy + row, mat)
            put(img, fx + b, fy + row, mat)


# ==================================================================================
#  MOBS
# ==================================================================================
def mob_goblin():
    cubes = [
        Cube('head', 'orelha_dir', (-5, -1, -0.5), (5, 2, 1), 'goblinskin', pose=(-4, -5, 0, 0, 0, 0.30)),
        Cube('head', 'orelha_esq', (0, -1, -0.5), (5, 2, 1), 'goblinskin', pose=(4, -5, 0, 0, 0, -0.30), mirror=True),
        Cube('head', 'nariz', (-1, -4, -6), (2, 2, 2), 'goblinskin'),
        Cube('body', 'bolsa', (2, 9, -3), (2, 2, 1), 'brownleather'),
    ]
    m = EntityModelSpec('goblin', 'goblin', cubes, scale=(0.72, 0.72, 0.72))

    def base(img):
        paint_parts(img, {'head': [(0, 8, 'goblinskin')],
                          'body': [(0, 9, 'brownleather'), (9, 10, 'leather'), (10, 12, 'leather')],
                          'arm': [(0, 4, 'brownleather'), (4, 12, 'goblinskin')],
                          'leg': [(0, 8, 'leather'), (8, 12, 'goblinskin')]})
        fx, fy = FACE
        for x in (1, 2, 5, 6):
            put(img, fx + x, fy + 3, 'goblinskin', 0)              # sobrancelha franzida
        put(img, fx + 1, fy + 4, 'eye'); put(img, fx + 2, fy + 4, 'black')
        put(img, fx + 5, fy + 4, 'black'); put(img, fx + 6, fy + 4, 'eye')
        for x in range(2, 6):
            put(img, fx + x, fy + 6, 'black')                      # boca
        put(img, fx + 2, fy + 6, 'bone', 4); put(img, fx + 5, fy + 6, 'bone', 4)   # presas
    return m, base


def mob_kobold():
    cubes = [
        Cube('head', 'focinho', (-2, -4, -7), (4, 3, 3), 'koboldskin'),
        Cube('head', 'chifre_dir', (-3, -10, -1), (1, 2, 2), 'bone'),
        Cube('head', 'chifre_esq', (2, -10, -1), (1, 2, 2), 'bone'),
        Cube('head', 'capacete', (-4.5, -8.75, -4.5), (9, 2, 9), 'copper'),
        Cube('head', 'lanterna', (-1, -9.5, -5.25), (2, 2, 1), 'amethyst'),
        Cube('body', 'cauda', (-1, -1, 0), (2, 2, 7), 'koboldskin', pose=(0, 11, 2, -0.6, 0, 0)),
    ]
    m = EntityModelSpec('kobold', 'kobold', cubes, scale=(0.68, 0.68, 0.68))

    def base(img):
        paint_parts(img, {'head': [(0, 8, 'koboldskin')],
                          'body': [(0, 12, 'brownleather')],
                          'arm': [(0, 3, 'brownleather'), (3, 12, 'koboldskin')],
                          'leg': [(0, 7, 'leather'), (7, 12, 'koboldskin')]})
        fx, fy = FACE
        put(img, fx + 1, fy + 3, 'amethyst', 5); put(img, fx + 2, fy + 3, 'amethyst', 3)
        put(img, fx + 5, fy + 3, 'amethyst', 3); put(img, fx + 6, fy + 3, 'amethyst', 5)
        # correia de mineiro no peito
        bx, by = S2.BODY['south'][:2]
        for i in range(8):
            put(img, bx + i, by + min(11, i + 1), 'copper', 3)
    return m, base


def mob_lizardfolk():
    def crest_detail(img, faces):
        for face, (x0, y0, w, h) in faces.items():
            for x in range(w):
                if x % 2 == 0:
                    put(img, x0 + x, y0, 'lizardcrest', 5)
    cubes = [
        Cube('head', 'focinho', (-2.5, -4.5, -8), (5, 3, 4), 'lizardskin'),
        Cube('head', 'crista', (-0.5, -10, -3), (1, 3, 7), 'lizardcrest', detail=crest_detail),
        Cube('body', 'colar', (-3, 0.5, -2.75), (6, 1, 1), 'bone'),
        Cube('body', 'cauda', (-1.5, -1.5, 0), (3, 3, 10), 'lizardskin', pose=(0, 10.5, 2, -0.5, 0, 0)),
        Cube('body', 'tanga', (-4.25, 10, -2.25), (8, 3, 1), 'leather'),
    ]
    m = EntityModelSpec('lizardfolk', 'lizardfolk', cubes, scale=(0.98, 1.0, 0.98))

    def base(img):
        paint_parts(img, {'head': [(0, 8, 'lizardskin')],
                          'body': [(0, 12, 'lizardskin')],
                          'arm': [(0, 12, 'lizardskin')],
                          'leg': [(0, 12, 'lizardskin')]})
        fx, fy = FACE
        put(img, fx + 1, fy + 3, 'eye'); put(img, fx + 2, fy + 3, 'black')
        put(img, fx + 5, fy + 3, 'black'); put(img, fx + 6, fy + 3, 'eye')
        for part in (S2.BODY, S2.ARM, S2.LEG):          # escamas
            for face, (x0, y0, w, h) in part.items():
                for y in range(h):
                    for x in range(w):
                        if (x + y // 2) % 3 == 0 and y % 2 == 0:
                            img[y0 + y, x0 + x, :3] *= 1.18
    return m, base


def mob_anao():
    cubes = [
        Cube('head', 'barba', (-4, -3, -5), (8, 7, 1), 'beard'),
        Cube('head', 'bigode', (-3, -4, -5.5), (6, 1, 1), 'beard'),
        Cube('head', 'nariz', (-1, -5, -5.5), (2, 2, 1), 'dwarfskin'),
        Cube('head', 'elmo', (-4.5, -9, -4.5), (9, 3, 9), 'steel'),
        Cube('head', 'chifre_dir', (-2, -1, -1), (2, 2, 2), 'bone', pose=(-4.5, -8, 0, 0, 0, 0.45)),
        Cube('head', 'chifre_esq', (0, -1, -1), (2, 2, 2), 'bone', pose=(4.5, -8, 0, 0, 0, -0.45), mirror=True),
        Cube('body', 'fivela', (-1.5, 8.5, -2.75), (3, 2, 1), 'gold'),
    ]
    m = EntityModelSpec('anao', 'anao', cubes, scale=(0.95, 0.72, 0.95))

    def base(img):
        paint_parts(img, {'head': [(0, 8, 'dwarfskin')],
                          'body': [(0, 8, 'redcloth'), (8, 10, 'brownleather'), (10, 12, 'redcloth')],
                          'arm': [(0, 9, 'redcloth'), (9, 12, 'dwarfskin')],
                          'leg': [(0, 8, 'brownleather'), (8, 12, 'darkwood')]})
        fx, fy = FACE
        for x in (1, 2, 5, 6):
            put(img, fx + x, fy + 3, 'beard', 2)                   # sobrancelhas grossas
        put(img, fx + 2, fy + 4, 'black'); put(img, fx + 5, fy + 4, 'black')
    return m, base


def mob_elfo():
    cubes = [
        Cube('head', 'orelha_dir', (-4, -1, -0.5), (4, 1, 1), 'elfskin', pose=(-4, -4, 0, 0, 0, 0.6)),
        Cube('head', 'orelha_esq', (0, -1, -0.5), (4, 1, 1), 'elfskin', pose=(4, -4, 0, 0, 0, -0.6), mirror=True),
        Cube('head', 'cabelo', (-4.25, -8.25, 3.75), (8, 11, 1), 'elfhair'),
        Cube('head', 'tiara', (-1, -7.5, -4.5), (2, 1, 1), 'emerald'),
        Cube('body', 'capa', (-4.5, 0, 2.25), (9, 14, 1), 'cloth'),
    ]
    m = EntityModelSpec('elfo', 'elfo', cubes, scale=(0.9, 1.04, 0.9))

    def base(img):
        paint_parts(img, {'head': [(0, 8, 'elfskin')],
                          'body': [(0, 1, 'silver'), (1, 12, 'cloth')],
                          'arm': [(0, 10, 'cloth'), (10, 12, 'elfskin')],
                          'leg': [(0, 9, 'brownleather'), (9, 12, 'darkwood')]})
        hx, hy, hw, hh = S2.HEAD['up']
        S2.fill(img, (hx, hy, hw, hh), 'elfhair')
        for face in ('west', 'east', 'north'):
            S2.fill(img, S2.HEAD[face], 'elfhair', rows=(0, 8 if face == 'north' else 4))
        fx, fy = FACE
        S2.fill(img, (fx, fy, 8, 8), 'elfhair', rows=(0, 2))
        put(img, fx + 1, fy + 4, 'white'); put(img, fx + 2, fy + 4, 'emerald', 3)
        put(img, fx + 5, fy + 4, 'emerald', 3); put(img, fx + 6, fy + 4, 'white')
        put(img, fx + 3, fy + 6, 'elfskin', 1); put(img, fx + 4, fy + 6, 'elfskin', 1)
    return m, base


MOBS = [mob_goblin, mob_kobold, mob_lizardfolk, mob_anao, mob_elfo]


# ==================================================================================
#  ARMADURA 3D
# ==================================================================================
def armor_capacete_elfo(base):
    def gem(img, faces):
        x0, y0, w, h = faces['south']
        put(img, x0, y0, 'emerald', 6)
    cubes = [
        Cube('head', 'crista', (-0.5, -12.5, -3), (1, 4, 7), 'cloth'),
        Cube('head', 'asa_dir', (-6.25, -10, -0.5), (1, 5, 5), 'cloth'),
        Cube('head', 'asa_dir_ponta', (-6.75, -12, 2.5), (1, 3, 3), 'cloth'),
        Cube('head', 'asa_esq', (5.25, -10, -0.5), (1, 5, 5), 'cloth', mirror=True),
        Cube('head', 'asa_esq_ponta', (5.75, -12, 2.5), (1, 3, 3), 'cloth', mirror=True),
        Cube('head', 'gema', (-1, -8, -5.75), (2, 2, 1), 'emerald', detail=gem),
    ]
    return EntityModelSpec('capacete_elfo', 'capaceteElfo', cubes, deformation=1.0, base_texture=base)


def armor_peitoral_anao(base):
    cubes = [
        Cube('body', 'placa', (-3.5, 1, -3.75), (7, 6, 1), 'steel'),
        Cube('body', 'runa', (-1, 2.5, -4.25), (2, 3, 1), 'rune'),
        Cube('body', 'fivela', (-1.5, 8.25, -3.75), (3, 2, 1), 'gold'),
        Cube('right_arm', 'ombreira_dir', (-4.75, -3.75, -3.5), (6, 3, 7), 'gold'),
        Cube('right_arm', 'ombreira_dir_borda', (-5.0, -1.0, -3.75), (6, 1, 7), 'dsteel'),
        Cube('left_arm', 'ombreira_esq', (-1.25, -3.75, -3.5), (6, 3, 7), 'gold', mirror=True),
        Cube('left_arm', 'ombreira_esq_borda', (-1.0, -1.0, -3.75), (6, 1, 7), 'dsteel', mirror=True),
    ]
    return EntityModelSpec('peitoral_anao', 'peitoralAnao', cubes, deformation=1.0, base_texture=base)


def armor_calcas_lizardfolk(base):
    cubes = [
        Cube('body', 'saiote', (-4.75, 9, -2.75), (9, 4, 5), 'leather'),
        Cube('body', 'cinto_osso', (-4.75, 8.5, -3.0), (9, 1, 1), 'bone'),
        Cube('right_leg', 'joelheira_dir', (-2.25, 4, -3.0), (4, 3, 1), 'scales'),
        Cube('left_leg', 'joelheira_esq', (-1.75, 4, -3.0), (4, 3, 1), 'scales', mirror=True),
    ]
    return EntityModelSpec('calcas_lizardfolk', 'calcasLizardfolk', cubes, deformation=0.5, base_texture=base)


def armor_botas_kobold(base):
    cubes = [
        Cube('right_leg', 'biqueira_dir', (-2.5, 10, -4.5), (5, 2, 2), 'copper'),
        Cube('left_leg', 'biqueira_esq', (-2.5, 10, -4.5), (5, 2, 2), 'copper', mirror=True),
        Cube('right_leg', 'punho_dir', (-3.25, 5.5, -3.25), (6, 1, 6), 'copper'),
        Cube('left_leg', 'punho_esq', (-2.75, 5.5, -3.25), (6, 1, 6), 'copper', mirror=True),
        Cube('right_leg', 'cristal_dir', (-0.5, 7.5, 2.75), (1, 2, 1), 'amethyst'),
        Cube('left_leg', 'cristal_esq', (-0.5, 7.5, 2.75), (1, 2, 1), 'amethyst'),
    ]
    return EntityModelSpec('botas_kobold', 'botasKobold', cubes, deformation=1.0, base_texture=base)


ARMOR_PIECES = [  # (fabrica, raca, camada)
    (armor_capacete_elfo, 'elfo', 0),
    (armor_peitoral_anao, 'anao', 0),
    (armor_calcas_lizardfolk, 'lizardfolk', 1),
    (armor_botas_kobold, 'kobold', 0),
]


# ==================================================================================
#  Java
# ==================================================================================
def java_file(mobs, armors):
    layers = [(m.name, getattr(m, 'java', None) or m.java_name) for m in mobs + armors]
    out = ['package com.povosdomundo.client.model;', '',
           '// ARQUIVO GERADO por tools/arte/gerar_arte.py - nao edite a mao, altere as fichas em entidades.py', '',
           'import com.povosdomundo.PovosDoMundo;',
           'import net.minecraft.client.model.HumanoidModel;',
           'import net.minecraft.client.model.geom.ModelLayerLocation;',
           'import net.minecraft.client.model.geom.PartPose;',
           'import net.minecraft.client.model.geom.builders.CubeDeformation;',
           'import net.minecraft.client.model.geom.builders.CubeListBuilder;',
           'import net.minecraft.client.model.geom.builders.LayerDefinition;',
           'import net.minecraft.client.model.geom.builders.MeshDefinition;',
           'import net.minecraft.client.model.geom.builders.PartDefinition;',
           'import net.minecraft.resources.ResourceLocation;',
           'import net.minecraftforge.client.event.EntityRenderersEvent;', '',
           'public final class GeneratedModels {', '']
    for name, jn in layers:
        out.append(f'    public static final ModelLayerLocation {name.upper()} = '
                   f'new ModelLayerLocation(new ResourceLocation(PovosDoMundo.MOD_ID, "{name}"), "main");')
    out += ['', '    public static ModelLayerLocation armorLayer(String piece) {', '        return switch (piece) {']
    for m in armors:
        out.append(f'            case "{m.name}" -> {m.name.upper()};')
    out += ['            default -> throw new IllegalArgumentException("Peca sem modelo: " + piece);', '        };', '    }', '',
            '    public static void registerAll(EntityRenderersEvent.RegisterLayerDefinitions event) {']
    for name, jn in layers:
        out.append(f'        event.registerLayerDefinition({name.upper()}, GeneratedModels::{jn});')
    out += ['    }', '']
    for m in mobs:
        if hasattr(m, 'java_variants'):
            out.append(m.java_variants())
            out.append(m.java_anim())
    out.append('')
    real = [m for m in mobs if hasattr(m, 'java_variants')]
    for fn, suffix, typ in (('layer', '', 'ModelLayerLocation'), ('variants', '_VARIANTS', 'String[][]'), ('anim', '_ANIM', 'String[][]')):
        out += [f'    public static {typ} {fn}(String id) {{', '        return switch (id) {']
        for m in real:
            out.append(f'            case "{m.name}" -> {m.name.upper()}{suffix};')
        out += ['            default -> throw new IllegalArgumentException("Mob sem modelo: " + id);', '        };', '    }', '']
    for m in mobs + armors:
        out.append(m.java_method())
        out.append('')
    out += ['    private GeneratedModels() {}', '}', '']
    return '\n'.join(out)
