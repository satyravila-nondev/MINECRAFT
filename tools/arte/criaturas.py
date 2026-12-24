"""
Criaturas nao humanoides (quadrupedes, aranha) para os monstros selvagens.
Partes livres ligadas a raiz; cubos sao filhos das partes. O CreatureModel em Java anima:
  head (olha), perna_* (anda: 'leg' balanca para frente/tras, 'spider' para os lados),
  cauda* (balanca), mandibula (abre ao atacar).
Mesmas convencoes de mobs.py (y para baixo, chao em 24, frente em -z).
"""
import math

import numpy as np

import mobs as MB
from mobs import C
import sprites_2d as S2

TEX = 128


class Part:
    """Com pai, a parte e filha dele: o pivo passa a contar do pivo do pai, e ela acompanha o que ele fizer."""

    def __init__(self, name, pivot, rot=(0, 0, 0), kind=None, phase=0.0, pai=None):
        self.name, self.pivot, self.rot, self.kind, self.phase, self.pai = name, pivot, rot, kind, phase, pai


class Creature(MB.Mob):
    def __init__(self, name, java, parts, cubes, palettes, scale, hitbox, folha=MB.TEX):
        self.parts = {p.name: p for p in parts}
        pivots = {p.name: self.pivo(p) for p in parts}
        super().__init__(name, java, pivots, cubes, palettes, scale, hitbox, folha)
        filhos = [(p.pai, p.name) for p in parts if p.pai] + [(c.part, c.java_name) for c in cubes]
        assert len(filhos) == len(set(filhos)), f'{name}: dois filhos com o mesmo nome, um apagaria o outro'

    def pivo(self, p):
        """O pivo contado da raiz, sem girar com os pais (basta para a previa)."""
        return p.pivot if p.pai is None else tuple(a + b for a, b in zip(self.pivo(self.parts[p.pai]), p.pivot))

    def caminho(self, p):
        return p.name if p.pai is None else self.caminho(self.parts[p.pai]) + '/' + p.name

    def java_method(self):
        f = lambda v: f'{round(float(v), 4)}F'
        L = [f'    public static LayerDefinition {self.java}() {{',
             '        MeshDefinition mesh = new MeshDefinition();',
             '        PartDefinition root = mesh.getRoot();']
        for p in self.parts.values():
            (x, y, z), (rx, ry, rz) = p.pivot, p.rot
            L.append(f'        PartDefinition {MB.camel(p.name)} = {MB.camel(p.pai) if p.pai else "root"}.addOrReplaceChild("{p.name}", CubeListBuilder.create(), '
                     f'PartPose.offsetAndRotation({f(x)}, {f(y)}, {f(z)}, {f(rx)}, {f(ry)}, {f(rz)}));')
        for c in self.cubes:
            ox, oy, oz, rx, ry, rz = c.pose
            mir = '.mirror()' if c.mirror else ''
            L.append(f'        {MB.camel(c.part)}.addOrReplaceChild("{c.java_name}", CubeListBuilder.create().texOffs({c.uv[0]}, {c.uv[1]}){mir}'
                     f'.addBox({f(c.origin[0])}, {f(c.origin[1])}, {f(c.origin[2])}, {f(c.size[0])}, {f(c.size[1])}, {f(c.size[2])}), '
                     f'PartPose.offsetAndRotation({f(ox)}, {f(oy)}, {f(oz)}, {f(rx)}, {f(ry)}, {f(rz)}));')
        L += [f'        return LayerDefinition.create(mesh, {self.folha}, {self.folha});', '    }']
        return '\n'.join(L)

    def java_anim(self):
        items = ', '.join(f'{{"{self.caminho(p)}", "{p.kind}", "{p.phase}"}}' for p in self.parts.values() if p.kind)
        return f'    public static final String[][] {self.name.upper()}_ANIM = {{{items}}};'

    def java_variants(self):
        return f'    public static final String[][] {self.name.upper()}_VARIANTS = {{}};'

    def elements(self, v, tex_key):
        """Previa: aplica a rotacao da parte (uma por eixo, so z ou x) e/ou do cubo."""
        sx, sy, sz = self.scale
        out = []
        for c in self.cubes:
            p = self.parts[c.part]
            ox, oy, oz, crx, cry, crz = c.pose
            prx, pry, prz = p.rot
            base = self.pivots[p.name]
            pivot = (base[0] + ox, base[1] + oy, base[2] + oz)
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
            rx, ry, rz = crx + prx, cry + pry, crz + prz
            rot = None
            if rx or ry or rz:
                axis, ang = ('x', math.degrees(rx)) if rx else (('y', -math.degrees(ry)) if ry else ('z', -math.degrees(rz)))
                o = (base if (prx or pry or prz) else pivot)
                rot = dict(axis=axis, angle=ang, origin=[o[0] * sx, (24 - o[1]) * sy, -o[2] * sz])
            out.append(dict(f=fl, t=tl, uv=uvs, tex=tex_key, rotation=rot))
        return out


class Bicho(Creature):
    """Fera: pintura mais suja, com falhas, cicatrizes e rachaduras."""
    FERA = True


# ==================================================================================
#  JAVALI PRESA-DE-FERRO (inimigo dos goblins)
# ==================================================================================
def javali():
    eyes = (["........", ".R....R."], {'R': ('redcloth', -1)})
    snout = ([".....", ".N.N."], {'N': ('black', 0)})
    parts = [Part('body', (0, 13, 0)), Part('head', (0, 12, -8), kind='head'),
             Part('perna_fe', (-3, 18, -5), kind='leg', phase=0.0), Part('perna_fd', (3, 18, -5), kind='leg', phase=math.pi),
             Part('perna_te', (-3, 18, 6), kind='leg', phase=math.pi), Part('perna_td', (3, 18, 6), kind='leg', phase=0.0),
             Part('cauda', (0, 10, 8), rot=(0.5, 0, 0), kind='tail')]
    cubes = [C('body', 'torso', (-5, -4, -8), (10, 9, 16), 'fur'),
             C('body', 'corcova', (-4, -6, -7), (8, 2, 9), 'fur'),
             C('body', 'crina_frente', (-1, -8, -7), (2, 2, 9), 'mane'),
             C('body', 'crina_tras', (-1, -5, 2), (2, 1, 5), 'mane'),
             C('head', 'cranio', (-4, -3, -6), (8, 7, 6), 'fur', face={'south': eyes}),
             C('head', 'focinho', (-2.5, 0, -9), (5, 4, 3), 'snout', face={'south': snout}),
             C('head', 'presa_e', (-3.5, -1, -8.5), (1, 4, 1), 'bone', pose=(0, 0, 0, -0.35, 0, 0)),
             C('head', 'presa_d', (2.5, -1, -8.5), (1, 4, 1), 'bone', pose=(0, 0, 0, -0.35, 0, 0)),
             C('head', 'presa_torta', (-4.5, 0, -8), (1, 3, 1), 'bone', pose=(0, 0, 0, 0, 0, 0.5)),
             C('head', 'queixada', (-2, 3.5, -8.5), (4, 2, 5), 'snout'),
             C('head', 'verruga_1', (1.5, -1, -9.5), (1, 1, 1), 'snout'),
             C('head', 'verruga_2', (-3, -3.5, -6.5), (2, 1, 1), 'fur'),
             C('body', 'tufo_e', (-5.5, 1, -6), (1, 5, 6), 'mane'),
             C('body', 'tufo_d', (4.5, 2, -3), (1, 4, 5), 'mane'),
             C('head', 'orelha_e', (-5, -5, -2), (2, 3, 1), 'fur', pose=(0, 0, 0, 0, 0, -0.3)),
             C('head', 'orelha_d', (2.5, -4, -2), (2, 1, 1), 'fur'),
             C('cauda', 'rabo', (-0.5, 0, 0), (1, 4, 1), 'mane')]
    for leg in ('perna_fe', 'perna_fd', 'perna_te', 'perna_td'):
        cubes += [C(leg, 'perna', (-1.5, 0, -1.5), (3, 5, 3), 'fur'), C(leg, 'casco', (-1.5, 5, -1.5), (3, 1, 3), 'black')]
    pal = [dict(fur='beardbrown', mane='black', snout='dwarfskin'), dict(fur='brownleather', mane='beardgrey', snout='dwarfskin')]
    return Bicho('javali', 'javali', parts, cubes, pal, scale=(1.0, 1.0, 1.0), hitbox=(1.1, 1.0))


# ==================================================================================
#  JAVALI DE GUERRA (montaria dos orcs): o mesmo javali, maior, com sela e placas
# ==================================================================================
def javali_guerra():
    base = javali()
    cubes = [c for c in base.cubes if not c.name.startswith('crina')]
    marca = (["R...R", ".R.R.", "..R..", ".R.R."], {'R': ('feather', 2)})
    cubes += [C('body', 'crina_frente', (-1, -8, -8), (2, 3, 5), 'mane'),
              C('body', 'crina_tras', (-1, -5.5, 5), (2, 2, 3), 'mane'),
              C('sela', 'manta', (-5.5, -4.5, -2), (11, 7, 7), 'cloth'),
              C('sela', 'sela', (-3, -7, -2), (6, 2, 7), 'brownleather'),
              C('sela', 'sela_encosto', (-3, -9, 4), (6, 3, 1), 'leather'),
              C('sela', 'sela_pomo', (-1, -8.5, -2.5), (2, 2, 1), 'bone'),
              C('body', 'peitoral', (-5.5, -3, -8.5), (11, 6, 2), 'metal'),
              C('head', 'testeira', (-3.5, -3.5, -6.75), (7, 3, 1), 'metal'),
              C('head', 'espinho_testa', (-0.5, -5, -7.5), (1, 2, 1), 'bone'),
              C('head', 'presa_grande_e', (-4, -3.5, -9.5), (1, 5, 1), 'bone', pose=(0, 0, 0, -0.35, 0, 0)),
              C('head', 'presa_grande_d', (3, -3.5, -9.5), (1, 5, 1), 'bone', pose=(0, 0, 0, -0.35, 0, 0)),
              C('body', 'pintura_e', (-5.25, -2, -7), (1, 4, 5), 'fur', face={'west': marca, 'east': marca}),
              C('body', 'pintura_d', (4.25, -2, -7), (1, 4, 5), 'fur', face={'west': marca, 'east': marca})]
    partes = list(base.parts.values()) + [Part('sela', (0, 13, 0), kind='sela')]
    pal = [dict(fur='elfhairdark', mane='black', snout='dwarfskin', cloth='redcloth', metal='ferrugem'),
           dict(fur='beardbrown', mane='beardgrey', snout='dwarfskin', cloth='leather', metal='dsteel'),
           dict(fur='beardgrey', mane='elfhairdark', snout='dwarfskin', cloth='redcloth', metal='steel')]
    return Bicho('javali_guerra', 'javaliGuerra', partes, cubes, pal, scale=(1.25, 1.25, 1.25), hitbox=(1.4, 1.4))


# ==================================================================================
#  ARANHA DE CRISTAL (inimiga dos kobolds)
# ==================================================================================
def aranha_cristal():
    eyes = (["      ", ".GGGG.", ".G..G."], {'G': ('amethyst', -1)})
    parts = [Part('body', (0, 16, 0)), Part('head', (0, 16, -4), kind='head', ), Part('mandibula', (0, 17, -8), kind='jaw')]
    cubes = [C('body', 'torax', (-3, -3, -4), (6, 5, 5), 'carapace'),
             C('body', 'abdomen', (-4.5, -5, 1), (9, 7, 10), 'carapace'),
             C('body', 'cristal_1', (-2, -9, 3), (2, 4, 2), 'crystal'),
             C('body', 'cristal_2', (1, -10, 5), (2, 5, 2), 'crystal'),
             C('body', 'cristal_3', (-1, -8, 8), (2, 3, 2), 'crystal'),
             C('body', 'cristal_4', (2.5, -7, 2), (1, 2, 1), 'crystal'),
             C('head', 'cabeca', (-2.5, -2, -4), (5, 4, 4), 'carapace', face={'south': eyes}),
             C('mandibula', 'presa_e', (-2, -1, -1), (1, 2, 1), 'crystal'),
             C('mandibula', 'presa_d', (1, -1, -1), (1, 2, 1), 'crystal')]
    for i, z in enumerate((-4, -1.5, 1, 3.5)):
        for side, sx in (('e', -1), ('d', 1)):
            name = f'perna_{side}{i}'
            parts.append(Part(name, (sx * 3, 16, z), rot=(0, 0, 0.65 * sx), kind='spider',
                              phase=(i % 2) * math.pi + (0 if sx < 0 else math.pi)))
            if sx < 0:
                cubes.append(C(name, 'segmento', (-12, -0.5, -0.5), (12, 1, 1), 'leg'))
            else:
                cubes.append(C(name, 'segmento', (0, -0.5, -0.5), (12, 1, 1), 'leg', mirror=True))
    pal = [dict(carapace='dsteel', crystal='amethyst', leg='koboldskin'), dict(carapace='lizardbrown', crystal='amethyst', leg='black')]
    return Bicho('aranha_cristal', 'aranhaCristal', parts, cubes, pal, scale=(1.0, 1.0, 1.0), hitbox=(1.4, 0.9))


# ==================================================================================
#  CROCODILO DO PANTANO (inimigo dos lizardfolk)
# ==================================================================================
def crocodilo():
    teeth = (["W.W.W.W."], {'W': ('bone', -1)})
    parts = [Part('body', (0, 19, 0)), Part('head', (0, 19, -9), kind='head'), Part('mandibula', (0, 19, -9), kind='jaw'),
             Part('cauda', (0, 18, 9), kind='tail'),
             Part('perna_fe', (-4.5, 21, -6), kind='leg', phase=0.0), Part('perna_fd', (4.5, 21, -6), kind='leg', phase=math.pi),
             Part('perna_te', (-4.5, 21, 6), kind='leg', phase=math.pi), Part('perna_td', (4.5, 21, 6), kind='leg', phase=0.0)]
    cubes = [C('body', 'torso', (-4.5, -3, -9), (9, 5, 18), 'skin', pattern='scales'),
             C('body', 'escamas', (-3, -4, -8), (6, 1, 16), 'ridge', pattern='scales'),
             C('head', 'cranio', (-3.5, -3, -6), (7, 4, 6), 'skin', pattern='scales'),
             C('head', 'focinho', (-2.5, -2, -14), (5, 2, 8), 'skin', face={'down': teeth}),
             C('head', 'olho_e', (-3.5, -4, -4), (2, 1, 2), 'eyes'),
             C('head', 'olho_d', (1.5, -4, -4), (2, 1, 2), 'eyes'),
             C('mandibula', 'queixo', (-2.5, 0, -14), (5, 1, 14), 'belly', face={'up': teeth}),
             C('cauda', 'cauda_1', (-3, -2, 0), (6, 4, 8), 'skin', pattern='scales'),
             C('cauda', 'cauda_2', (-2, -1.5, 8), (4, 3, 7), 'skin', pattern='scales'),
             C('cauda', 'cauda_3', (-1, -1, 15), (2, 2, 6), 'skin')]
    for leg, sx in (('perna_fe', -1), ('perna_fd', 1), ('perna_te', -1), ('perna_td', 1)):
        cubes.append(C(leg, 'pata', (-1.5 + sx * 0.5, 0, -1.5), (3, 3, 3), 'skin'))
    pal = [dict(skin='lizardskin', ridge='scales', belly='lizardsand', eyes='eye'),
           dict(skin='swampwood', ridge='lizardbrown', belly='bone', eyes='eye')]
    return Bicho('crocodilo', 'crocodilo', parts, cubes, pal, scale=(1.1, 1.1, 1.1), hitbox=(1.3, 0.7))


# ==================================================================================
#  Humanoides grandes (usam o RaceModel): TROLL DA MONTANHA e ENT CORROMPIDO
# ==================================================================================
class Selvagem(MB.Mob):
    """Humanoide selvagem, pintado como fera."""
    FERA = True


def troll():
    face = (["........", ".EE..EE.", "........", "........", "..MMMM..", "..T..T.."],
            {'E': ('eye', 0), 'M': ('black', 0), 'T': ('bone', -1)})
    cubes = [
        C('body', 'tronco', (-6, 0, -3.5), (12, 11, 7), 'skin'),
        C('body', 'barriga', (-5, 5, -4.25), (10, 6, 1), 'skin'),
        C('body', 'musgo', (-5, -0.5, 2.5), (10, 6, 2), 'moss', pattern='leaves'),
        C('body', 'tanga', (-5, 10, -3.75), (10, 4, 1), 'hide'),
        C('head', 'cabeca', (-4, -7, -4), (8, 7, 7), 'skin', face={'south': face}),
        C('head', 'nariz', (-1.5, -4, -6), (3, 3, 2), 'skin'),
        C('head', 'presa_dir', (-3, -1.5, -4.5), (1, 3, 1), 'bone'),
        C('head', 'presa_esq', (2, -1.5, -4.5), (1, 3, 1), 'bone'),
        C('head', 'cabelo', (-3, -8.5, -2), (6, 2, 5), 'moss', pattern='leaves'),
        C('right_arm', 'ombro', (-3.5, -2, -2.5), (5, 6, 5), 'skin'),
        C('right_arm', 'antebraco', (-3, 4, -2), (4, 9, 4), 'skin'),
        C('right_arm', 'punho', (-3.5, 12, -2.5), (5, 4, 5), 'skin'),
        C('right_leg', 'coxa', (-2.5, 0, -2.5), (5, 5, 5), 'skin'),
        C('right_leg', 'pe', (-3, 5, -3.5), (6, 2, 6), 'skin'),
    ]
    cubes += [MB.mirrored(c, 'left_arm') for c in cubes if c.part == 'right_arm']
    cubes += [MB.mirrored(c, 'left_leg') for c in cubes if c.part == 'right_leg']
    pal = [dict(skin='bluecloth', moss='leaves', hide='brownleather'), dict(skin='steel', moss='leaves', hide='leather')]
    piv = {'head': (0, 3, -2), 'body': (0, 3, 0), 'right_arm': (-7.5, 4, 0), 'left_arm': (7.5, 4, 0),
           'right_leg': (-3, 17, 0), 'left_leg': (3, 17, 0)}
    return Selvagem('troll', 'troll', piv, cubes, pal, scale=(1.55, 1.55, 1.55), hitbox=(1.4, 2.6))


def ent():
    face = (["......", ".PP.PP", "......", "..MM.."], {'P': ('amethyst', -1), 'M': ('black', 0)})
    cubes = [
        C('body', 'tronco', (-4.5, 0, -3), (9, 12, 6), 'bark'),
        C('body', 'galho_costas', (-1, -3, 2), (2, 5, 2), 'bark', pose=(0, 0, 0, -0.4, 0, 0)),
        C('body', 'musgo', (-4.5, 0, -3.5), (9, 3, 1), 'moss', pattern='leaves'),
        C('body', 'cogumelo', (3.5, 5, -1), (2, 2, 2), 'shroom'),
        C('head', 'cabeca', (-3.5, -8, -3.5), (7, 8, 7), 'bark', face={'south': face}),
        C('head', 'copa', (-4.5, -11, -4.5), (9, 4, 9), 'leafy', pattern='leaves'),
        C('head', 'chifre_dir', (-1, -6, -1), (1, 6, 1), 'bark', pose=(-3, -9, 0, 0, 0, 0.5)),
        C('head', 'chifre_esq', (0, -6, -1), (1, 6, 1), 'bark', pose=(3, -9, 0, 0, 0, -0.5), mirror=True),
        C('head', 'chifre_ponta_dir', (-1, -4, -1), (1, 4, 1), 'bark', pose=(-5.5, -13.5, 0, 0, 0, -0.4)),
        C('head', 'chifre_ponta_esq', (0, -4, -1), (1, 4, 1), 'bark', pose=(5.5, -13.5, 0, 0, 0, 0.4), mirror=True),
        C('right_arm', 'braco', (-2, -2, -2), (3, 14, 3), 'bark'),
        C('right_arm', 'garra_1', (-2, 12, -2), (1, 3, 1), 'bark'),
        C('right_arm', 'garra_2', (0, 12, 0), (1, 3, 1), 'bark'),
        C('right_arm', 'folhas_braco', (-2.5, -2.5, -2.5), (4, 3, 4), 'leafy', pattern='leaves'),
        C('right_leg', 'perna', (-2, 0, -2), (4, 10, 4), 'bark'),
        C('right_leg', 'raiz_1', (-3, 9, -3), (6, 3, 6), 'bark'),
        C('right_leg', 'raiz_2', (-1, 10, -5), (2, 2, 2), 'bark'),
    ]
    cubes += [MB.mirrored(c, 'left_arm') for c in cubes if c.part == 'right_arm']
    cubes += [MB.mirrored(c, 'left_leg') for c in cubes if c.part == 'right_leg']
    pal = [dict(bark='darkwood', moss='leaves', leafy='hoodgreen', shroom='redcloth'),
           dict(bark='swampwood', moss='leaves', leafy='purplecloth', shroom='amethyst')]
    piv = {'head': (0, 0, 0), 'body': (0, 0, 0), 'right_arm': (-6, 1.5, 0), 'left_arm': (6, 1.5, 0),
           'right_leg': (-2.5, 12, 0), 'left_leg': (2.5, 12, 0)}
    return Selvagem('ent', 'ent', piv, cubes, pal, scale=(1.45, 1.45, 1.45), hitbox=(1.0, 2.9))


CRIATURAS = [javali, aranha_cristal, crocodilo, javali_guerra]
HUMANOIDES = [troll, ent]
