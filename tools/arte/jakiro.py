"""
Jakiro: o Ender Dragon com duas cabecas, a de fogo (x > 0) e a de gelo (x < 0). As medidas seguem as do dragao original,
porque a caixa de colisao, o voo e o pouso continuam sendo os dele. Quem junta as partes e o JakiroRenderer.
"""
import math

import numpy as np

from arte_base import RAMPS
import criaturas as CK
import mobs as MB
import sprites_2d as S2
from mobs import C

TEX = 512
LADOS = (('fogo', 1), ('gelo', -1))
PAPEL = {'fogo': dict(couro='jakfogo', barriga='jakbrasa', chifre='jakchifre', asa='asafogo', brilho='flame'),
         'gelo': dict(couro='jakgelo', barriga='jakneve', chifre='geada', asa='asagelo', brilho='geada')}


class Dragao(CK.Creature):
    HD = 1               # tem pintura propria

    def allocate(self):
        x, y, alto = 0, 0, 0
        for c in sorted(self.cubes, key=lambda c: -(c.size[2] + c.size[1])):
            w, h, d = c.size
            if x + 2 * (w + d) > TEX:
                x, y, alto = 0, y + alto, 0
            assert y + d + h <= TEX, f'textura cheia em {c.name}'
            c.uv = (x, y)
            x += 2 * (w + d)
            alto = max(alto, d + h)

    def texture(self, v):
        img = np.zeros((TEX, TEX, 4))
        for k, c in enumerate(self.cubes):
            faces = S2.box_faces(c.uv[0], c.uv[1], *c.size)
            mat = self.ramp(c.role, v)
            if c.name.startswith('membrana'):
                for face in ('up', 'down'):
                    membrana(img, faces[face], mat, '_ponta' in c.name, face == 'down', k)
                continue
            for j, (face, rect) in enumerate(faces.items()):
                if rect[2] and rect[3]:
                    escamas(img, rect, mat, face, k * 11 + j, c.pattern)
        return img

    def olhos(self, img):
        """So os olhos e a garganta, para brilharem no escuro."""
        out = np.zeros_like(img)
        for c in self.cubes:
            if c.name.startswith(('olho', 'garganta')):
                w, h, d = c.size
                x, y = c.uv
                out[y:y + d + h, x:x + 2 * (w + d)] = img[y:y + d + h, x:x + 2 * (w + d)]
        return out

    def java_method(self):
        return super().java_method().replace(f'mesh, {CK.TEX}, {CK.TEX}', f'mesh, {TEX}, {TEX}')

    def java_anim(self):
        return f'    public static final String[][] {self.name.upper()}_ANIM = {{}};'

    def elements(self, v, tex_key):
        """Previa e retrato: o dragao montado, pousado e de asas abertas."""
        out = []

        def por(parte, pivo, eixo=None, graus=0.0):
            p = self.parts[parte]
            antes = p.pivot, p.rot
            p.pivot, p.rot = pivo, {None: (0, 0, 0), 'x': (math.radians(graus), 0, 0), 'y': (0, math.radians(graus), 0), 'z': (0, 0, math.radians(graus))}[eixo]
            todos, self.cubes = self.cubes, [c for c in self.cubes if c.part == parte]
            out.extend(CK.Creature.elements(self, v, tex_key))
            self.cubes = todos
            p.pivot, p.rot = antes

        por('corpo', (0, 4, 8))
        for lado, s in LADOS:
            x, y, z = 7.0 * s, 16.0, -10.0
            for i in range(5):
                por('pescoco_' + lado, (x, y, z), 'y', -s * (18 - 8 * i))
                x, y, z = x + s * (3.4 - 1.2 * i), y - 3.5, z - 8.6
            por('cabeca_' + lado, (x, y - 1, z + 3))
            por('mandibula_' + lado, (x, y + 3, z - 5), 'x', 16)
            por('asa_' + lado, (12 * s, 5, 2), 'z', -s * 24)
            c, q = math.cos(math.radians(24)), math.sin(math.radians(24))
            por('asa_ponta_' + lado, (s * (12 + 56 * c), 5 - 56 * q, 2), 'z', s * 14)
            por('braco_' + lado, (12 * s, 20, 2)); por('antebraco_' + lado, (12 * s, 40, 1)); por('mao_' + lado, (12 * s, 63, 1))
            por('coxa_' + lado, (16 * s, 16, 42)); por('canela_' + lado, (16 * s, 48, 38)); por('pe_' + lado, (16 * s, 77, 42))
        y, z = 10.0, 72.0
        for i in range(12):
            por('cauda' if i < 11 else 'cauda_ponta', (0, y, z), 'x', -min(24, i * 4))
            y, z = y + 10 * math.sin(math.radians(min(24, i * 4))), z + 10 * math.cos(math.radians(min(24, i * 4)))
        return out


def escamas(img, rect, mat, face, semente, padrao):
    """Escamas sobrepostas de 4x3, com luz de cima e a borda de baixo escura."""
    x0, y0, w, h = rect
    ramp = RAMPS[mat]
    rnd = np.random.default_rng(semente)
    manchas = rnd.random((h // 6 + 2, w // 6 + 2))
    for y in range(h):
        for x in range(w):
            v = 0.50 + MB.FACE_TONE[face] + (0.18 * (0.5 - y / max(1, h - 1)) if face not in ('up', 'down') else 0)
            v += 0.16 * (manchas[y // 6, x // 6] - 0.5)
            if padrao == 'liso':
                v += 0.05 * (rnd.random() - 0.5) + (0.12 if x % 7 == 2 else 0)
            elif padrao == 'placas':
                v += {0: 0.14, 4: -0.10, 5: -0.22}.get(y % 6, 0.03)
            else:
                col = (x + 2 * (y // 3 % 2)) % 4
                v += 0.16 if y % 3 == 0 and col in (1, 2) else -0.18 if y % 3 == 2 and col in (0, 3) else -0.07 if col == 0 else 0
            if x in (0, w - 1) or y == h - 1:
                v -= 0.10
            img[y0 + y, x0 + x, :3] = ramp[int(round(max(0.0, min(1.0, v)) * (len(ramp) - 1)))]
            img[y0 + y, x0 + x, 3] = 255


def membrana(img, rect, mat, ponta, por_baixo, semente):
    """Couro da asa: dedos que saem do osso, veias entre eles e a borda de tras recortada. No jogo, a primeira linha da textura e a parte de tras."""
    x0, y0, w, h = rect
    ramp = RAMPS[mat]
    rnd = np.random.default_rng(semente)
    dedos = (0.0, 0.30, 0.62, 0.97) if not ponta else (0.0, 0.34, 0.70)
    for y in range(h):
        for x in range(w):
            u, q = x / (w - 1), 1 - y / (h - 1)
            # cada dedo abre um pouco para fora conforme desce
            pos = [d + (q * 0.10 * (1 - d)) for d in dedos] + ([1.0] if not ponta else [])
            comp = (1.0 - 0.10 * u) if not ponta else (0.98 - 0.80 * u ** 1.6)
            perto = min(pos, key=lambda d: abs(d - u))
            ant = max([d for d in pos if d <= u], default=0.0)
            prox = min([d for d in pos if d > u], default=1.15)
            meio = (u - ant) / max(1e-6, prox - ant)
            limite = comp - 0.13 * math.sin(math.pi * max(0.0, min(1.0, meio)))      # recorte entre um dedo e outro
            if q > limite:
                continue
            v = 0.62 - 0.34 * q / max(0.05, limite) + 0.10 * abs(meio - 0.5) + 0.07 * (rnd.random() - 0.5)
            if abs(perto - u) * w < 1.1:
                v = 0.12 if abs(perto - u) * w < 0.6 else 0.22
            elif math.sin(meio * 9 + q * 21 + 3 * math.sin(q * 9)) > 0.95:
                v -= 0.12
            if q > limite - 0.03:
                v -= 0.16
            if por_baixo:
                v -= 0.08
            img[y0 + y, x0 + x, :3] = ramp[int(round(max(0.0, min(1.0, v)) * (len(ramp) - 1)))]
            img[y0 + y, x0 + x, 3] = 255


def jakiro():
    P, cubes, parts = CK.Part, [], [CK.Part('corpo', (0, 4, 8)), CK.Part('cauda', (0, 0, 0)), CK.Part('cauda_ponta', (0, 0, 0))]
    for lado, s in LADOS:
        k = lambda n: f'{n}_{lado}'
        co, ba, ch, br = k('couro'), k('barriga'), k('chifre'), k('brilho')

        def cubo(parte, nome, origem, tam, papel, **kw):
            """Escrito para o lado do fogo (x > 0); o do gelo sai espelhado."""
            c = C(k(parte), k(nome), origem, tam, papel, **kw)
            cubes.append(c if s > 0 else MB.mirrored(c, k(parte)))

        parts += [P(k('pescoco'), (0, 0, 0)), P(k('cabeca'), (0, 0, 0)), P(k('mandibula'), (0, 4, -8)), P(k('asa'), (12 * s, 5, 2)), P(k('asa_ponta'), (56 * s, 0, 0)),
                  P(k('braco'), (12 * s, 20, 2)), P(k('antebraco'), (0, 20, -1)), P(k('mao'), (0, 23, 0)),
                  P(k('coxa'), (16 * s, 16, 42)), P(k('canela'), (0, 32, -4)), P(k('pe'), (0, 31, 4))]
        # corpo: metade de cada lado
        metade = lambda nome, origem, tam, papel, **kw: cubes.append((lambda c: c if s > 0 else MB.mirrored(c, 'corpo'))(C('corpo', k(nome), origem, tam, papel, **kw)))
        metade('tronco', (0, 0, -16), (12, 22, 64), co)
        metade('ventre', (0, 21.5, -13), (10, 3, 56), ba, pattern='placas')
        metade('ombro', (3, -2.5, -15), (10, 10, 20), co)
        metade('peito', (0, 6, -19), (9, 14, 4), ba, pattern='placas')
        for i, z in enumerate((-12, 2, 16, 30)):
            metade(f'crista_{i}', (0.5, -7 + i * .5, z), (2, 8, 9), ch, pattern='liso')
        for i, z in enumerate((-6, 12)):
            metade(f'espinho_{i}', (10, -5, z), (3, 6, 4), ch, pattern='liso')
        # pescoco
        cubo('pescoco', 'gomo', (-5, -5, -5), (10, 10, 11), co)
        cubo('pescoco', 'gomo_ventre', (-4, 4.25, -5), (8, 2, 10), ba, pattern='placas')
        cubo('pescoco', 'gomo_crista', (-1, -9, -3), (2, 5, 7), ch, pattern='liso')
        # cabeca
        cubo('cabeca', 'cranio', (-8, -8, -10), (16, 14, 16), co)
        cubo('cabeca', 'sobrolho', (-9, -7, -11.5), (18, 3, 6), co)
        cubo('cabeca', 'focinho', (-6, -2, -25), (12, 6, 16), co)
        cubo('cabeca', 'focinho_topo', (-4, -4, -22), (8, 3, 13), co)
        for x in (-5, 3):
            n = 'a' if x < 0 else 'b'
            cubo('cabeca', 'narina_' + n, (x, -4, -25), (2, 2, 4), ch, pattern='liso')
            cubo('cabeca', 'presa_' + n, (-5.5 if x < 0 else 3.5, 3.5, -24), (2, 5, 2), 'dente', pattern='liso')
            cubo('cabeca', 'dentes_' + n, (-5.75 if x < 0 else 4.75, 3.5, -20), (1, 2, 10), 'dente', pattern='liso')
            q = -1 if x < 0 else 1
            cubo('cabeca', 'chifre_' + n, (-2, -2, 0), (4, 4, 13), ch, pose=(5.5 * q, -6, 3, 0.45, 0, 0), pattern='liso')
            cubo('cabeca', 'chifre_ponta_' + n, (-1.5, -1.5, 0), (3, 3, 12), ch, pose=(5.5 * q, -11.5, 13.5, 0.05, 0, 0), pattern='liso')
            cubo('cabeca', 'olho_' + n, (-8.75 if x < 0 else 6.75, -4, -10.75), (2, 3, 4), br, pattern='liso')
            cubo('cabeca', 'espinho_queixo_' + n, (6.5 * q - 1, 1, -2), (2, 3, 10), ch, pattern='liso')
        cubo('cabeca', 'crista_cabeca', (-1.5, -13, -7), (3, 6, 11), ch, pattern='liso')
        if lado == 'fogo':                  # labaredas atras da cabeca
            cubo('cabeca', 'labareda_1', (-5, -11, 3), (3, 5, 6), 'flame_fogo', pattern='liso'); cubo('cabeca', 'labareda_2', (2, -11, 3), (3, 5, 6), 'flame_fogo', pattern='liso')
        else:                               # coroa de lascas
            cubo('cabeca', 'lasca_1', (-7, -13, -3), (3, 7, 3), 'geada', pattern='liso'); cubo('cabeca', 'lasca_2', (4, -13, -3), (3, 7, 3), 'geada', pattern='liso')
        cubo('mandibula', 'queixo', (-6, 0, -16), (12, 4, 17), co)
        cubo('mandibula', 'garganta', (-4.5, -0.5, -14), (9, 1, 13), br, pattern='liso')
        for x in (-5.5, 3.5):
            cubo('mandibula', 'dente_' + ('a' if x < 0 else 'b'), (x, -3.5, -15.5), (2, 4, 2), 'dente', pattern='liso')
        # asas
        cubo('asa', 'umero', (0, -4, -4), (56, 8, 8), co)
        cubo('asa', 'membrana', (0, 0, 2), (56, 0, 56), k('asa'))
        cubo('asa', 'garra_asa', (52, -8, -5), (4, 6, 5), ch, pattern='liso')
        cubo('asa_ponta', 'radio', (0, -2, -2), (56, 4, 4), co)
        cubo('asa_ponta', 'membrana_ponta', (0, 0, 2), (56, 0, 56), k('asa'))
        # pernas
        cubo('braco', 'braco', (-4, -4, -4), (8, 24, 8), co); cubo('antebraco', 'antebraco', (-3, -1, -3), (6, 24, 6), co)
        cubo('mao', 'mao', (-4, 0, -12), (8, 4, 16), co)
        cubo('coxa', 'coxa', (-8, -4, -8), (16, 32, 16), co); cubo('canela', 'canela', (-6, -2, 0), (12, 32, 12), co)
        cubo('pe', 'pe', (-9, 0, -20), (18, 6, 24), co)
        for i in range(3):
            cubo('mao', f'unha_mao_{i}', (-4 + i * 3, 1, -15), (2, 3, 4), ch, pattern='liso')
            cubo('pe', f'unha_pe_{i}', (-8.5 + i * 6.5, 2, -25), (4, 4, 6), ch, pattern='liso')
        # cauda: cada lado com a sua cor
        for parte in ('cauda', 'cauda_ponta'):
            c = C(parte, k(parte + '_gomo'), (0, -5, -5), (5, 10, 11), co)
            cubes.append(c if s > 0 else MB.mirrored(c, parte))
        c = C('cauda_ponta', k('leque'), (3, -1, 3), (9, 2, 14), ch, pattern='liso')
        cubes.append(c if s > 0 else MB.mirrored(c, 'cauda_ponta'))
    cubes.append(C('cauda', 'cauda_crista', (-1, -9, -3), (2, 5, 7), 'chifre_gelo', pattern='liso'))
    pal = {'dente': 'bone', 'flame_fogo': 'flame'}
    for lado, _ in LADOS:
        pal.update({f'{n}_{lado}': m for n, m in PAPEL[lado].items()})
    return Dragao('jakiro', 'jakiro', parts, cubes, [pal], scale=(1, 1, 1), hitbox=(16.0, 8.0))
