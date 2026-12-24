"""
Bichos do oceano da v0.61.0: agua-viva, arraia, cavalo-marinho, tubarao e foca. So os modelos; nascimento, despojos e textos
ficam em bichos.py, que importa este arquivo depois de definir as pecas comuns.
"""
import numpy as np

import criaturas as CK
from bichos import C, _junta
from bichos_terra import OLHO
from sprites_2d import box_faces


class Gelatina(CK.Bicho):
    """O papel 'gel' fica transparente, mais denso na beira, com quatro aneis que brilham no escuro."""
    TRANSPARENTE = True

    def texture(self, v):
        img, k = super().texture(v), self.HD
        brilho = ((110, 60, 130), (60, 120, 130))[v]
        for c in self.cubes:
            if c.role != 'gel':
                continue
            for face, (x0, y0, w, h) in box_faces(c.uv[0], c.uv[1], *c.size).items():
                x0, y0, w, h = (q * k for q in (x0, y0, w, h))
                if not w or not h:
                    continue
                q, luz = img[y0:y0 + h, x0:x0 + w], self.luz[y0:y0 + h, x0:x0 + w]
                yy, xx = np.mgrid[0:h, 0:w]
                beira = np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))
                q[..., 3] = np.where(beira < 1, 215, np.where(beira < 3, 165, 120))
                if c.name == 'domo_alto' and w == h:
                    for cx, cy in ((.3, .3), (.7, .3), (.3, .7), (.7, .7)):
                        d = np.hypot(xx - cx * w, yy - cy * h)
                        anel = np.abs(d - w * .13) < 1.0
                        q[anel, 3] = 235
                        luz[anel] = brilho + (255,)
                elif c.name == 'saia':
                    luz[(yy >= h - 1) & (xx % 4 < 2)] = brilho + (255,)
        return img


def agua_viva():
    """Domo mole que pulsa, com quatro fitas no meio e oito fios na beira. Cores: roxa e azul."""
    parts = [_junta('body', (0, 12, 0)), _junta('saia', (0, 1, 0), 'body')]
    cubes = [C('body', 'domo', (-4, -4, -4), (8, 5, 8), 'gel'), C('body', 'domo_alto', (-3, -5.4, -3), (6, 2, 6), 'gel'), C('body', 'miolo', (-2, -3, -2), (4, 3, 4), 'miolo'), C('saia', 'saia', (-4.5, -1, -4.5), (9, 2, 9), 'gel')]
    for i, (x, z) in enumerate(((-1.4, -1.4), (1.4, -1.4), (1.4, 1.4), (-1.4, 1.4))):
        parts += [_junta(f'fita_{i}', (x, .4, z), 'body'), _junta(f'fita_{i}b', (0, 4.6, 0), f'fita_{i}')]
        cubes += [C(f'fita_{i}', 'fita', (-1, 0, -.5), (2, 5, 1), 'miolo'), C(f'fita_{i}b', 'fita_b', (-.5, 0, -.5), (1, 4, 1), 'miolo')]
    for i, (x, z) in enumerate(((-3.6, -3.6), (0, -3.9), (3.6, -3.6), (3.9, 0), (3.6, 3.6), (0, 3.9), (-3.6, 3.6), (-3.9, 0))):
        parts += [_junta(f'fio_{i}', (x, .6, z), 'saia'), _junta(f'fio_{i}b', (0, 4.6, 0), f'fio_{i}')]
        cubes += [C(f'fio_{i}', 'fio', (-.5, 0, -.5), (1, 5, 1), 'fio'), C(f'fio_{i}b', 'fio_b', (-.5, 0, -.5), (1, 5, 1), 'fio')]
    pal = [dict(gel='orbewex', miolo='flowers', fio='invroxo'), dict(gel='orbequas', miolo='jakneve', fio='lichpele')]
    return Gelatina('agua_viva', 'agua_viva', parts, cubes, pal, scale=(.85,) * 3, hitbox=(.7, .8))


def arraia():
    """Um losango chato: cada asa tem duas juntas, e a onda vai do ombro ate a ponta. Rabo fino com ferrao."""
    parts = [_junta('body', (0, 21.4, 0)), _junta('cauda', (0, 0, 5), 'body'), _junta('cauda_2', (0, 0, 4.6), 'cauda'), _junta('cauda_3', (0, 0, 5.6), 'cauda_2')]
    cubes = [C('body', 'corpo', (-3, -1.2, -6), (6, 2, 11), 'pelo'), C('body', 'dorso', (-2, -2, -4), (4, 1, 8), 'pelo'), C('body', 'ventre', (-2.5, .6, -5), (5, 1, 9), 'claro'), C('body', 'focinho', (-2, -.8, -7), (4, 1, 2), 'pelo'),
             C('body', 'olho_e', (-2.6, -2.4, -4), (1, 1, 2), 'olho'), C('body', 'olho_d', (1.6, -2.4, -4), (1, 1, 2), 'olho'),
             C('cauda', 'rabo_1', (-1, -.6, 0), (2, 1, 5), 'pelo'), C('cauda_2', 'rabo_2', (-.5, -.5, 0), (1, 1, 6), 'sombra'), C('cauda_3', 'rabo_3', (-.5, -.5, 0), (1, 1, 6), 'sombra'), C('cauda_2', 'ferrao', (-.5, -1.3, 1), (1, 1, 3), 'osso')]
    for i, (x, z) in enumerate(((-1.4, -2), (.6, 0), (-.8, 2.4))):
        cubes.append(C('body', f'pinta_{i}', (x, -2.3, z), (1, 1, 1), 'pinta'))
    for s in (-1, 1):
        n = 'ed'[s > 0]
        parts += [_junta('asa_' + n, (s * 3, -.2, 0), 'body'), _junta('ponta_' + n, (s * 4, 0, 0), 'asa_' + n), _junta('fim_' + n, (s * 3, 0, 0), 'ponta_' + n)]
        cubes += [C('asa_' + n, 'asa', (-4 if s < 0 else 0, -.6, -5), (4, 1, 9), 'pelo'), C('ponta_' + n, 'ponta', (-3 if s < 0 else 0, -.6, -3.6), (3, 1, 6), 'pelo'), C('fim_' + n, 'fim', (-3 if s < 0 else 0, -.6, -2), (3, 1, 3), 'sombra'),
                  C('asa_' + n, 'pinta', (-2.6 if s < 0 else 1.6, -1, -2), (1, 1, 1), 'pinta'), C('ponta_' + n, 'pinta', (-1.8 if s < 0 else .8, -1, -.6), (1, 1, 1), 'pinta')]
    pal = [dict(pelo='couroazul', claro='whitecloth', sombra='dragardosia', olho='breu', osso='bone', pinta='exilclaro'), dict(pelo='ventrepedra', claro='candle', sombra='couropedra', olho='breu', osso='bone', pinta='lizardsand')]
    return CK.Bicho('arraia', 'arraia', parts, cubes, pal, scale=(.95,) * 3, hitbox=(1.1, .35))


def cavalo_marinho():
    """Em pe, focinho de canudo, barbatana nas costas que nao para e o rabo enrolado para a frente."""
    parts = [_junta('body', (0, 14, 0)), _junta('head', (0, -4, .4), 'body'), _junta('cauda', (0, 2, .2), 'body'), _junta('cauda_2', (0, 2.6, 0), 'cauda'), _junta('cauda_3', (0, 2.4, 0), 'cauda_2'), _junta('cauda_4', (0, 1.8, 0), 'cauda_3'), _junta('leque', (0, -.6, 1.6), 'body'),
             _junta('nad_e', (-1.2, -.6, 0), 'head'), _junta('nad_d', (1.2, -.6, 0), 'head')]
    cubes = [C('body', 'barriga', (-1.5, -2.4, -2), (3, 5, 4), 'pelo'), C('body', 'peito', (-1, -4.4, -1), (2, 3, 3), 'pelo'), C('body', 'gomo_1', (-1.7, -1.2, -2.3), (3, 1, 3), 'claro'), C('body', 'gomo_2', (-1.7, .8, -2.3), (3, 1, 3), 'claro'),
             C('head', 'cabeca', (-1.5, -2.6, -2), (3, 3, 4), 'pelo', face={'west': OLHO, 'east': OLHO}), C('head', 'focinho', (-.5, -1.4, -5), (1, 1, 3), 'pelo'), C('head', 'boca', (-.6, -1.6, -5.6), (1, 1, 1), 'claro'),
             C('head', 'crista', (-.5, -4, -.6), (1, 2, 2), 'crista'), C('head', 'crista_2', (-.5, -2.6, 1.6), (1, 2, 1), 'crista'), C('leque', 'leque', (-.5, -1.5, 0), (1, 3, 2), 'crista'),
             C('nad_e', 'nad', (-1, -.5, 0), (1, 1, 2), 'crista'), C('nad_d', 'nad', (0, -.5, 0), (1, 1, 2), 'crista'),
             C('cauda', 'rabo_1', (-1, 0, -1), (2, 3, 2), 'pelo'), C('cauda_2', 'rabo_2', (-.5, 0, -.5), (1, 3, 1), 'pelo'), C('cauda_3', 'rabo_3', (-.5, 0, -.5), (1, 2, 1), 'pelo'), C('cauda_4', 'rabo_4', (-.5, 0, -.5), (1, 2, 1), 'claro')]
    pal = [dict(pelo='jakbrasa', claro='gold', crista='rubra'), dict(pelo='flowers', claro='candle', crista='invroxo'), dict(pelo='scales', claro='straw', crista='jakbrasa')]
    return CK.Bicho('cavalo_marinho', 'cavalo_marinho', parts, cubes, pal, scale=(.75,) * 3, hitbox=(.35, .7))


def tubarao():
    """Cinza por cima, branco por baixo. O corpo dobra em quatro pedacos e a mandibula abre."""
    olho = (["......", "..B...", "......", "......"], {'B': ('breu', 0)})
    guelra = (["......", ".G.G..", ".G.G..", "......"], {'G': ('breu', 2)})
    parts = [_junta('body', (0, 18, 0)), _junta('head', (0, 0, -6), 'body'), _junta('queixo', (0, 1.8, -1.4), 'head'), _junta('tras', (0, 0, 5), 'body'), _junta('cauda', (0, -.4, 7), 'tras'), _junta('leme', (0, -.2, 5.4), 'cauda'),
             _junta('nad_e', (-3.6, 2, -3), 'body'), _junta('nad_d', (3.6, 2, -3), 'body'), _junta('dorsal', (0, -4, -.6), 'body')]
    cubes = [C('body', 'torso', (-4, -4, -6), (8, 6, 11), 'pelo', face={'west': guelra, 'east': guelra}), C('body', 'ventre', (-3.5, 1.6, -6), (7, 2, 11), 'claro'),
             C('head', 'cabeca', (-3.5, -3.4, -6), (7, 5, 6), 'pelo', face={'west': olho, 'east': olho}), C('head', 'focinho', (-2.5, -2.6, -9.6), (5, 3, 4), 'pelo'), C('head', 'nariz', (-1.5, -2.2, -10.8), (3, 2, 2), 'pelo'), C('head', 'dentes', (-2, .2, -8), (4, 1, 2), 'dente'),
             C('queixo', 'queixo', (-2.5, -.6, -5.4), (5, 2, 6), 'claro'), C('queixo', 'dentes_2', (-2, -1.2, -5.2), (4, 1, 2), 'dente'),
             C('tras', 'quadril', (-3, -3.4, -.4), (6, 5, 8), 'pelo'), C('tras', 'ventre_2', (-2.5, 1.2, 0), (5, 1, 7), 'claro'), C('cauda', 'pedunculo', (-1.5, -2, -.4), (3, 3, 6), 'pelo'),
             C('leme', 'leme_alto', (-.5, -7, .6), (1, 8, 3), 'pelo', pose=(0, 0, 0, -.45, 0, 0)), C('leme', 'leme_baixo', (-.5, 0, 0), (1, 5, 2), 'pelo', pose=(0, 0, 0, .45, 0, 0)), C('leme', 'leme_base', (-.5, -1.4, -.4), (1, 3, 3), 'pelo'),
             C('dorsal', 'dorsal', (-.5, -4.6, -.6), (1, 5, 4), 'pelo', pose=(0, 0, 0, -.35, 0, 0)), C('dorsal', 'dorsal_2', (-.5, -2, 1.6), (1, 2, 4), 'pelo'), C('tras', 'dorsal_3', (-.5, -5, 3.6), (1, 2, 2), 'pelo'),
             C('nad_e', 'nad', (-7, -.5, -1), (7, 1, 4), 'pelo'), C('nad_d', 'nad', (0, -.5, -1), (7, 1, 4), 'pelo'), C('head', 'cicatriz', (1.8, -3.7, -4.6), (1, 1, 3), 'tripa')]
    pal = [dict(pelo='orcgrey', claro='whitecloth', dente='bone'), dict(pelo='dragardosia', claro='beardgrey', dente='bone')]
    return CK.Bicho('tubarao', 'tubarao', parts, cubes, pal, scale=(1.15,) * 3, hitbox=(1.3, .8))


def foca():
    """Um charuto gordo de olho grande. Na terra anda aos solavancos; na agua, so o corpo de tras empurra."""
    olho = (["....", ".BB.", ".BB.", "...."], {'B': ('breu', 0)})
    parts = [_junta('body', (0, 20.5, 1)), _junta('frente', (0, 0, -3), 'body'), _junta('head', (0, -1.6, -4.4), 'frente'), _junta('focinho', (0, .4, -3), 'head'), _junta('tras', (0, .4, 3.4), 'body'), _junta('cauda', (0, .6, 4.6), 'tras'),
             _junta('nad_e', (-3, 1.8, -2.4), 'frente'), _junta('nad_d', (3, 1.8, -2.4), 'frente'), _junta('pe_e', (-.8, 0, 2), 'cauda'), _junta('pe_d', (.8, 0, 2), 'cauda')]
    cubes = [C('body', 'barriga', (-3.5, -3, -3.4), (7, 6, 7), 'pelo'), C('frente', 'peito', (-3, -2.8, -5), (6, 5, 6), 'pelo'), C('frente', 'papo', (-2.5, -1.6, -5.4), (5, 4, 2), 'claro'), C('tras', 'quadril', (-2.5, -2.4, -.4), (5, 5, 5), 'pelo'), C('cauda', 'cotoco', (-1.5, -1, -.4), (3, 2, 3), 'pelo'),
             C('head', 'cabeca', (-2.5, -2.6, -3), (5, 4, 4), 'pelo', face={'west': olho, 'east': olho}), C('focinho', 'focinho', (-1.5, -1, -1.6), (3, 2, 2), 'claro', face={'south': ([".N.", "..."], {'N': ('breu', 0)})}), C('focinho', 'bigode', (-2.5, .1, -1), (5, 1, 1), 'claro'),
             C('nad_e', 'nad', (-4, -.5, -1), (4, 1, 3), 'sombra'), C('nad_d', 'nad', (0, -.5, -1), (4, 1, 3), 'sombra'), C('pe_e', 'pe', (-1.5, -.5, 0), (2, 1, 4), 'sombra'), C('pe_d', 'pe', (-.5, -.5, 0), (2, 1, 4), 'sombra'),
             C('body', 'mancha_1', (-3.7, -2, -1), (1, 2, 3), 'sombra'), C('body', 'mancha_2', (.6, -3.3, .4), (2, 1, 2), 'sombra'), C('tras', 'mancha_3', (1.8, -1.6, 1), (1, 2, 2), 'sombra')]
    pal = [dict(pelo='beardgrey', claro='whitecloth', sombra='lobocinza'), dict(pelo='whitecloth', claro='whitecloth', sombra='beardgrey')]
    return CK.Bicho('foca', 'foca', parts, cubes, pal, scale=(.95,) * 3, hitbox=(.8, .65))


TODOS = [agua_viva, arraia, cavalo_marinho, tubarao, foca]
