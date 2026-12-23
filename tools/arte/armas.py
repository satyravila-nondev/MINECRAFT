"""Armas das classes de guerreiros. Modelos 3D montados na vertical (girados -45 como os vanilla)
e arcos/bestas 2D com estados de puxar."""
import math

from arte_base import Model3D, sprite
from itens_3d import DIAG, tool_display
import sprites_2d as S2


def _dos_dois_lados(m, nome, x0, y0, x1, y1, frente, mat, fundo=0.15):
    """Enfeite fino colado nas duas faces da arma. frente: z da face da frente."""
    m.box(nome + '_f', [x0, y0, frente], [x1, y1, frente + fundo], mat, hide=('north',))
    m.box(nome + '_t', [x0, y0, 16 - frente - fundo], [x1, y1, 16 - frente], mat, hide=('south',))


def _enfaixado(m, y0, y1, mat, quantas, meia=0.95):
    """Tiras enroladas no cabo, uma mais grossa que a outra."""
    passo = (y1 - y0) / quantas
    for i in range(quantas):
        g = meia + (0.12 if i % 2 else 0.0)
        m.box(f'tira_{i}', [8 - g, y0 + i * passo, 8 - g], [8 + g, y0 + i * passo + passo * 0.8, 8 + g], mat)


def adaga_serrilhada(name, gui=0.82):
    """Pedaco de serra velha amarrado num osso, com fita e um dente pendurado."""
    m = Model3D(name, rotation=DIAG)
    m.box('no_osso_1', [6.3, -3, 7.2], [8, -1.4, 8.8], 'bone')
    m.box('no_osso_2', [8, -3.3, 7.2], [9.7, -1.7, 8.8], 'bone')
    m.box('cabo', [7.2, -1.7, 7.2], [8.8, 4, 8.8], 'bone', hide=('up',))
    _enfaixado(m, -0.6, 3.4, 'leather', 3)
    m.box('guarda_torta', [4.6, 3.9, 7.1], [10.2, 5.2, 8.9], 'ferrugem')
    m.box('guarda_ponta', [9.6, 4.6, 7.3], [11, 6.4, 8.7], 'ferrugem')
    m.box('lamina_1', [6.6, 5.2, 7.5], [9.4, 9, 8.5], 'goblinsteel')
    m.box('lamina_2', [6.9, 9, 7.5], [9.4, 12, 8.5], 'goblinsteel')
    m.box('lamina_3', [7.5, 12, 7.6], [9.2, 13.8, 8.4], 'goblinsteel')
    m.box('ponta', [8.2, 13.8, 7.65], [9.1, 15.2, 8.35], 'steel')
    for i, y in enumerate((5.8, 7.7, 9.6, 11.4)):
        m.box(f'dente_{i}', [5.7 + 0.12 * i, y, 7.7], [6.9, y + 1.1, 8.3], 'steel')
    m.box('fio', [9.4, 6, 7.7], [9.9, 11.5, 8.3], 'steel')
    _dos_dois_lados(m, 'furo_1', 7.6, 6.6, 8.5, 7.5, 8.5, 'black', 0.06)
    _dos_dois_lados(m, 'furo_2', 7.9, 9.7, 8.7, 10.5, 8.5, 'black', 0.06)
    m.box('fita', [10.2, 2.2, 7.7], [11, 5, 8.3], 'redcloth')
    m.box('dente_pendurado', [10.3, 1, 7.75], [10.9, 2.2, 8.25], 'bone')
    return m, tool_display(gui)


def adaga_kobold(name, gui=0.82):
    """Lasca de cristal presa em garras de cobre azinhavrado."""
    m = Model3D(name, rotation=DIAG)
    m.box('pomo', [7, -3, 7], [9, -1.4, 9], 'amethyst')
    m.box('pomo_aro', [6.8, -1.6, 6.8], [9.2, -0.8, 9.2], 'copper')
    m.box('cabo', [7.25, -0.8, 7.25], [8.75, 4, 8.75], 'darkwood', hide=('up', 'down'))
    _enfaixado(m, -0.4, 3.6, 'brownleather', 4, 0.9)
    m.box('guarda', [5, 3.8, 6.9], [11, 5.2, 9.1], 'copper')
    m.box('garra_1', [4.4, 4.6, 7.3], [5.6, 7.2, 8.7], 'copper')
    m.box('garra_2', [10.4, 4.6, 7.3], [11.6, 6.6, 8.7], 'copper')
    m.box('lamina_1', [6.4, 5.2, 7.4], [9.6, 8.5, 8.6], 'copper')
    m.box('lamina_2', [6.9, 8.5, 7.5], [9.4, 11, 8.5], 'copper')
    m.box('lamina_3', [7.4, 11, 7.6], [8.9, 13, 8.4], 'gold')
    m.box('ponta', [7.8, 13, 7.7], [8.6, 14.2, 8.3], 'gold')
    m.box('fio', [5.9, 5.8, 7.7], [6.9, 10.5, 8.3], 'gold')
    _dos_dois_lados(m, 'veio', 7.5, 5.6, 8.4, 10.6, 8.55, 'amethyst', 0.25)
    m.box('cristal_solto', [9.4, 7.2, 7.6], [10.5, 9.2, 8.4], 'amethyst')
    return m, tool_display(gui)


def adaga_elfica(name, gui=0.8):
    """Folha de prata curva com nervura verde e um broto na guarda."""
    m = Model3D(name, rotation=DIAG)
    m.box('pomo', [7.1, -3, 7.1], [8.9, -1.5, 8.9], 'emerald')
    m.box('pomo_folha', [6.6, -1.7, 6.9], [9.4, -0.9, 9.1], 'gold')
    m.box('cabo', [7.3, -0.9, 7.3], [8.7, 4, 8.7], 'swampwood', hide=('up', 'down'))
    _enfaixado(m, -0.5, 3.6, 'hoodgreen', 4, 0.9)
    m.box('guarda', [6, 4, 7], [10, 5.2, 9], 'gold')
    m.box('ramo_1', [4.4, 4.8, 7.4], [6, 5.8, 8.6], 'gold')
    m.box('ramo_2', [10, 3.4, 7.4], [11.6, 4.4, 8.6], 'gold')
    m.box('folha_guarda_1', [3.4, 5.6, 7.5], [5, 7, 8.5], 'leaves')
    m.box('folha_guarda_2', [11, 2.4, 7.5], [12.4, 3.8, 8.5], 'leaves')
    for i, (a, b, y0, y1) in enumerate(((6.8, 9.2, 5.2, 8), (6.5, 9.3, 8, 11), (6.8, 9.1, 11, 13.2), (7.3, 8.7, 13.2, 15), (7.7, 8.4, 15, 16.4))):
        m.box(f'lamina_{i}', [a, y0, 7.5], [b, y1, 8.5], 'silver')
    m.box('fio', [5.9, 6.4, 7.7], [6.8, 11.6, 8.3], 'luar')
    _dos_dois_lados(m, 'nervura', 7.7, 5.6, 8.2, 13, 8.5, 'emerald', 0.12)
    _dos_dois_lados(m, 'veio_1', 7, 7.4, 7.7, 7.9, 8.5, 'emerald', 0.1)
    _dos_dois_lados(m, 'veio_2', 8.2, 9.4, 8.9, 9.9, 8.5, 'emerald', 0.1)
    return m, tool_display(gui)


def espada_elfica(name, gui=0.7):
    """Espada longa de folha: guarda de galhos dourados, sulco escuro e runas verdes."""
    m = Model3D(name, rotation=DIAG)
    m.box('pomo', [7, -5, 7], [9, -3.2, 9], 'emerald')
    m.box('pomo_garra', [6.7, -3.6, 6.7], [9.3, -2.6, 9.3], 'gold')
    m.box('cabo', [7.25, -2.6, 7.25], [8.75, 4, 8.75], 'swampwood', hide=('up', 'down'))
    _enfaixado(m, -2.2, 3.6, 'brownleather', 5, 0.92)
    m.box('guarda', [5.4, 4, 6.9], [10.6, 5.6, 9.1], 'gold')
    m.box('galho_1', [3.4, 4.8, 7.3], [5.4, 6, 8.7], 'gold')
    m.box('galho_2', [10.6, 4.8, 7.3], [12.6, 6, 8.7], 'gold')
    m.box('galho_1_ponta', [2.6, 5.8, 7.4], [3.8, 8.2, 8.6], 'gold')
    m.box('galho_2_ponta', [12.2, 5.8, 7.4], [13.4, 7.4, 8.6], 'gold')
    m.box('folha_1', [3.8, 7, 7.5], [5, 8.4, 8.5], 'leaves')
    _dos_dois_lados(m, 'gema', 7.2, 4.2, 8.8, 5.4, 9.1, 'emerald', 0.25)
    for i, (a, b, y0, y1) in enumerate(((6.9, 9.1, 5.6, 9), (6.6, 9.4, 9, 14), (6.8, 9.2, 14, 17.5), (7.2, 8.8, 17.5, 19.6), (7.6, 8.4, 19.6, 21.2))):
        m.box(f'lamina_{i}', [a, y0, 7.5], [b, y1, 8.5], 'silver')
    m.box('fio_1', [6.1, 8, 7.7], [6.8, 15, 8.3], 'luar')
    m.box('fio_2', [9.2, 9, 7.7], [9.9, 16, 8.3], 'luar')
    _dos_dois_lados(m, 'sulco', 7.6, 5.8, 8.4, 16, 8.5, 'dsteel', 0.06)
    for i, y in enumerate((7, 10, 13)):
        _dos_dois_lados(m, f'runa_{i}', 7.55, y, 8.45, y + 1.3, 8.54, 'emerald', 0.1)
    return m, tool_display(gui)


# o que cada povo amarra na haste do cajado: tiras, fita e penduricalho
HASTE = {'cristal': ('leather', 'copper', 'amethyst'), 'cranio': ('leather', 'redcloth', 'bone'), 'presas': ('brownleather', 'redcloth', 'bone'),
         'almas': ('mortalha', 'mortalha', 'bone'), 'luz': ('purplecloth', 'gold', 'prisma'), 'totem': ('scales', 'lizardcrest', 'bone'),
         'folha': ('hoodgreen', 'leaves', 'emerald')}


def cajado(name, haste, topo, gema, estilo='cristal', gui=0.6):
    m = Model3D(name, rotation=DIAG)
    tira, fita, pendente = HASTE[estilo]
    m.box('ponteira', [7.5, -10.2, 7.5], [8.5, -9, 8.5], topo)
    m.box('base', [7, -9, 7], [9, -7.4, 9], topo)
    if estilo == 'luz':                            # reta e trabalhada
        m.box('haste', [7.35, -7.4, 7.35], [8.65, 15, 8.65], haste, hide=('up', 'down'))
        for i, y in enumerate((-4, 5, 11)):
            m.box(f'aro_{i}', [7, y, 7], [9, y + 1, 9], 'gold')
    else:                                          # galho torto, em pedacos desencontrados
        for i, (y0, y1, dx, dz) in enumerate(((-7.4, -2.6, 0.0, 0.15), (-2.8, 2.6, 0.3, -0.1), (2.4, 7.6, -0.05, -0.25), (7.4, 11.6, -0.35, 0.1), (11.4, 15, 0.0, 0.0))):
            m.box(f'haste_{i}', [7.3 + dx, y0, 7.3 + dz], [8.7 + dx, y1, 8.7 + dz], haste)
        m.box('no_1', [6.8, 7, 7.2], [8.4, 8.4, 9], haste)
        m.box('no_2', [8.4, -3.2, 7.1], [9.5, -1.8, 8.4], haste)
        m.box('toco', [9, 2.6, 7.5], [10.4, 3.5, 8.4], haste)
    for i in range(4):
        g = 0.98 + (0.14 if i % 2 else 0)
        m.box(f'pega_{i}', [8.1 - g, -1.4 + i * 1.05, 7.95 - g], [8.1 + g, -0.5 + i * 1.05, 7.95 + g], tira)
    m.box('cordao', [6.3, 9.6, 7.7], [7.2, 10.4, 8.3], tira)
    m.box('fita', [6.1, 5.6, 7.75], [6.9, 9.8, 8.25], fita)
    m.box('pendente', [5.9, 4.2, 7.6], [7.1, 5.6, 8.4], pendente)
    m.box('anel', [6.8, 13.6, 6.8], [9.2, 15, 9.2], topo)
    m.box('anel_tira', [7, 12.4, 7], [9, 13.6, 9], tira)
    if estilo == 'cristal':
        for i, (x, z) in enumerate(((5.7, 7.4), (9.2, 7.4), (7.4, 5.7), (7.4, 9.2))):
            m.box(f'garra_{i}', [x, 14.6, z], [x + 1.1, 18.2 - 0.5 * i, z + 1.1], topo)
        m.box('cristal', [6.8, 15, 6.8], [9.2, 20, 9.2], gema)
        m.box('cristal_2', [7.3, 20, 7.3], [8.8, 22, 8.8], gema, hide=('down',))
        m.box('cristal_ponta', [7.7, 22, 7.7], [8.5, 23.2, 8.5], gema, hide=('down',))
        m.box('lasca_1', [5.6, 18.4, 7.6], [6.8, 20.8, 8.5], gema)
        m.box('lasca_2', [9.2, 18, 7.2], [10.2, 19.8, 8.1], gema)
    elif estilo == 'cranio':
        m.box('cranio', [6.25, 15.6, 6.25], [9.75, 19, 9.75], topo)
        m.box('mandibula', [6.6, 14.6, 7], [9.4, 15.6, 10.2], topo)
        m.box('nariz', [7.6, 16, 9.75], [8.4, 16.7, 9.85], 'black', hide=('north',))
        m.box('olho_1', [6.6, 16.9, 9.75], [7.7, 18, 9.9], gema, hide=('north',))
        m.box('olho_2', [8.3, 16.9, 9.75], [9.4, 18, 9.9], gema, hide=('north',))
        m.box('dente_1', [6.9, 15.4, 9.75], [7.5, 16.1, 10.2], 'bone')
        m.box('dente_2', [8.6, 15.4, 9.75], [9.2, 16.3, 10.2], 'bone')
        m.box('chifre_1', [5, 17.6, 7.4], [6.25, 19, 8.6], 'ursoclaro')
        m.box('chifre_1_ponta', [4.4, 18.6, 7.6], [5.4, 21.2, 8.4], 'ursoclaro')
        m.box('chifre_2_quebrado', [9.75, 17.6, 7.4], [11.2, 19, 8.6], 'ursoclaro')
        m.box('pena_1', [7, 19, 7.7], [7.8, 22.6, 8.3], 'feather')
        m.box('pena_2', [8.1, 19, 7.4], [8.9, 21.4, 8], 'hoodgreen')
        m.box('costura', [8.6, 18.2, 9.75], [9, 19, 9.85], 'black', hide=('north',))
    elif estilo == 'presas':
        m.box('cranio', [6.25, 15, 6.25], [9.75, 18.5, 9.75], topo)
        m.box('testa', [6, 18.2, 6.4], [10, 19.2, 10.2], topo)
        m.box('focinho', [7, 15, 9.75], [9, 16.75, 11.5], topo, hide=('north',))
        m.box('olho_1', [6.6, 16.75, 9.75], [7.6, 17.75, 9.85], gema, hide=('north',))
        m.box('olho_2', [8.4, 16.75, 9.75], [9.4, 17.75, 9.85], gema, hide=('north',))
        m.box('pintura', [7.7, 17, 9.75], [8.3, 19.2, 10.3], 'redcloth')
        for lado, x in (('e', 4.75), ('d', 9.75)):
            m.box(f'presa_{lado}', [x, 15.5, 7.4], [x + 1.5, 16.75, 8.6], 'bone')
            fora = x - 1 if lado == 'e' else x + 1.5
            m.box(f'presa_{lado}_2', [fora, 15.75, 7.5], [fora + 1, 19.5, 8.5], 'bone')
            m.box(f'presa_{lado}_3', [fora + (0.75 if lado == 'e' else -0.75), 19.5, 7.6], [fora + (1.75 if lado == 'e' else 0.25), 21, 8.4], 'bone')
        m.box('pena_1', [8.8, 8, 7.7], [9.8, 13.5, 8.3], 'feather')
        m.box('pena_2', [9.3, 9.4, 8.2], [10.2, 13.2, 8.6], 'straw')
    elif estilo == 'almas':
        m.box('garra_base', [6.3, 14.5, 6.3], [9.7, 15.7, 9.7], topo)
        for k, (x, z) in enumerate(((5.75, 5.75), (9.25, 5.75), (5.75, 9.25), (9.25, 9.25))):
            alto = (19.5, 18.6, 20.2, 19)[k]
            m.box(f'garra_{k}', [x, 15, z], [x + 1, alto, z + 1], topo)
            dx, dz = (0.75 if x < 8 else -0.75), (0.75 if z < 8 else -0.75)
            m.box(f'garra_ponta_{k}', [x + dx, alto, z + dz], [x + dx + 1, alto + 1.5, z + dz + 1], topo)
        m.box('alma', [6.75, 16, 6.75], [9.25, 18.75, 9.25], gema)
        m.box('alma_topo', [7.4, 18.75, 7.4], [8.6, 20.25, 8.6], gema)
        m.box('alma_fiapo', [8, 20.25, 7.8], [8.6, 22, 8.4], gema)
        for k, y in enumerate((11, 8.6, -5.4)):
            m.box(f'vertebra_{k}', [6.8, y, 6.8], [9.2, y + 0.9, 9.2], topo)
            m.box(f'vertebra_{k}_osso', [7.5, y + 0.1, 9.2], [8.5, y + 0.8, 10.2], topo)
        m.box('trapo_1', [8.9, 6, 7.7], [9.9, 11, 8.3], 'mortalha')
        m.box('trapo_2', [9.6, 4.6, 8], [10.4, 8.6, 8.5], 'purplecloth')
    elif estilo == 'luz':
        m.box('base_gema', [6.3, 14.5, 6.3], [9.7, 15.7, 9.7], topo)
        m.box('arco_1', [4, 15, 7.4], [5.25, 20, 8.6], topo)
        m.box('arco_2', [10.75, 15, 7.4], [12, 20, 8.6], topo)
        m.box('arco_base', [5.25, 15, 7.4], [10.75, 16, 8.6], topo)
        m.box('arco_ponta_1', [5, 20, 7.6], [6.25, 21.5, 8.4], topo)
        m.box('arco_ponta_2', [9.75, 20, 7.6], [11, 21.5, 8.4], topo)
        m.box('gema_1', [3.7, 17, 7.7], [4.2, 18.2, 8.3], 'orbewex')
        m.box('gema_2', [11.8, 17, 7.7], [12.3, 18.2, 8.3], 'orbewex')
        m.box('cristal', [6.9, 16.75, 6.9], [9.1, 21, 9.1], gema)
        m.box('cristal_ponta', [7.4, 21, 7.4], [8.6, 23, 8.6], gema)
        m.box('lasca', [9.1, 16.2, 7.4], [10, 18.6, 8.3], gema)
        m.box('luz', [7.5, 17.5, 9.1], [8.5, 20, 9.2], 'luz', hide=('north',))
        m.box('fita_2', [8.7, 8, 7.7], [9.9, 14, 8.3], 'purplecloth')
    elif estilo == 'totem':
        m.box('totem_1', [6.5, 14.8, 6.5], [9.5, 17, 9.5], haste)
        m.box('totem_2', [6.3, 17, 6.3], [9.7, 20, 9.7], topo)
        m.box('boca', [6.9, 15.4, 9.5], [9.1, 16.4, 9.65], 'black', hide=('north',))
        for i, x in enumerate((6.9, 7.7, 8.5)):
            m.box(f'dente_{i}', [x, 15.9 - 0.4 * (i % 2), 9.6], [x + 0.5, 16.5, 9.8], 'bone')
        m.box('olho_1', [6.7, 18, 9.7], [7.7, 18.9, 9.85], gema, hide=('north',))
        m.box('olho_2', [8.3, 18, 9.7], [9.3, 18.9, 9.85], gema, hide=('north',))
        m.box('pintura', [6.2, 17, 7], [6.3, 19.4, 9], 'lizardcrest', hide=('east',))
        for i, (x, y, c) in enumerate(((5.2, 22, 'lizardcrest'), (6.4, 23.4, 'feather'), (7.6, 24.2, 'straw'), (8.8, 23, 'patina'), (10, 21.6, 'emerald'))):
            m.box(f'pena_{i}', [x - 0.1, 19, 7.6 + 0.12 * (i % 2)], [x + 0.9, y, 8.2 + 0.12 * (i % 2)], c)
    elif estilo == 'folha':
        m.box('galho_1', [5.8, 14.6, 7.5], [7, 19, 8.5], haste)
        m.box('galho_1_ponta', [5, 18.6, 7.6], [6.2, 21.6, 8.4], haste)
        m.box('galho_2', [9, 14.6, 7.5], [10.2, 18.5, 8.5], haste)
        m.box('galho_2_ponta', [9.8, 18.2, 7.6], [10.8, 20.6, 8.4], haste)
        m.box('galho_3', [7.4, 14.6, 5.8], [8.5, 17.6, 7], haste)
        m.box('orbe', [6.9, 16.3, 6.9], [9.1, 18.7, 9.1], gema)
        m.box('orbe_topo', [7.4, 18.7, 7.4], [8.6, 19.3, 8.6], gema)
        for i, (x, y, z, c) in enumerate(((3.8, 20.8, 7.4, 'leaves'), (5.4, 21.6, 7.8, 'hoodgreen'), (10.2, 20.2, 7.5, 'leaves'), (4.8, 17, 7.7, 'leaves'), (9.4, 5.8, 7.6, 'leaves'), (10, 16.8, 7.6, 'straw'))):
            m.box(f'folha_{i}', [x, y, z], [x + 1.5, y + 1.3, z + 0.7], c)
    return m, tool_display(gui)


def martelo(name, cabo, cabeca, detalhe, grande=False, gui=0.72):
    m = Model3D(name, rotation=DIAG)
    m.box('pomo', [6.9, -3.6, 6.9], [9.1, -1.7, 9.1], detalhe)
    m.box('cabo', [7.3, -1.7, 7.3], [8.7, 13, 8.7], cabo, hide=('up', 'down'))
    _enfaixado(m, -1.2, 4.2, 'brownleather', 5, 0.94)
    m.box('aro', [7, 6.4, 7], [9, 7.4, 9], detalhe)
    if grande:
        m.box('gola', [6.6, 10.4, 6.6], [9.4, 12, 9.4], detalhe)
        m.box('cabeca', [3.8, 12, 6], [12.2, 17, 10], cabeca)
        m.box('cinta', [7, 11.7, 5.8], [9, 17.4, 10.2], 'dsteel')
        for lado, (a, b, c, d) in (('e', (2.4, 3.8, 1.7, 2.4)), ('d', (12.2, 13.6, 13.6, 14.3))):
            m.box(f'face_{lado}', [a, 11.4, 5.4], [b, 17.6, 10.6], detalhe)
            m.box(f'bate_{lado}', [c, 12.2, 6.2], [d, 16.8, 9.8], 'dsteel')
        for i, x in enumerate((4.6, 10.4)):
            _dos_dois_lados(m, f'runa_{i}', x - 0.2, 13, x + 1.4, 16, 10, 'rune', 0.2)
        _dos_dois_lados(m, 'rebite_1', 7.6, 12.4, 8.4, 13.2, 10.2, detalhe, 0.25)
        _dos_dois_lados(m, 'rebite_2', 7.6, 15.8, 8.4, 16.6, 10.2, detalhe, 0.25)
        m.box('topo', [7.2, 17.4, 7.2], [8.8, 18.8, 8.8], detalhe)
        m.box('trapo', [9, 4.6, 7.6], [9.9, 8.4, 8.2], 'redcloth')
    else:                                          # o do ferreiro: queimado de brasa, com pinca e chaveiro
        m.box('gola', [6.7, 10.8, 6.7], [9.3, 12, 9.3], 'ferrugem')
        m.box('cabeca', [5, 12, 6.4], [11, 15.6, 9.6], cabeca)
        m.box('cinta', [7, 11.8, 6.2], [9, 15.9, 9.8], detalhe)
        m.box('face_1', [3.7, 11.5, 6], [5, 16.1, 10], 'steel')
        m.box('brasa', [3.3, 12.4, 6.9], [3.7, 15.2, 9.1], 'flame')
        m.box('bico_1', [11, 12.5, 7], [12.6, 15, 9], cabeca)
        m.box('bico_2', [12.6, 13, 7.3], [14.2, 14.4, 8.7], 'steel')
        m.box('cunha', [7.4, 15.9, 7.4], [8.6, 16.8, 8.6], 'wood')
        m.box('corrente', [9, 5.4, 7.7], [9.7, 7.6, 8.3], 'steel')
        m.box('chave', [9, 3.4, 7.8], [10.2, 5.4, 8.2], 'gold')
    return m, tool_display(gui)


def martelo_prisma(name, gui=0.68):
    """Cabeca de cristal bruto presa em garras de ouro."""
    m = Model3D(name, rotation=DIAG)
    m.box('pomo', [6.9, -5, 6.9], [9.1, -3, 9.1], 'prisma')
    m.box('cabo', [7.3, -3, 7.3], [8.7, 13, 8.7], 'silver', hide=('up', 'down'))
    m.box('empunhadura', [7.05, -2.5, 7.05], [8.95, 3, 8.95], 'purplecloth')
    m.box('anel', [6.6, 10.5, 6.6], [9.4, 12, 9.4], 'gold')
    m.box('nucleo', [5.5, 12, 6], [10.5, 17.5, 10], 'silver')
    m.box('friso', [7.25, 11.75, 5.75], [8.75, 17.75, 10.25], 'gold')
    for lado, x in (('e', 2), ('d', 10.5)):
        m.box(f'cristal_{lado}', [x, 12.5, 6.4], [x + 3.5, 17, 9.6], 'prisma')
        fora = x - 1.5 if lado == 'e' else x + 3.5
        m.box(f'cristal_{lado}_ponta', [fora, 13.5, 7.1], [fora + 1.5, 16, 8.9], 'prisma')
    m.box('topo', [7.2, 17.5, 7.2], [8.8, 20, 8.8], 'prisma')
    return m, tool_display(gui)


def lanca_prisma(name, gui=0.58):
    m = Model3D(name, rotation=DIAG)
    m.box('ponteira', [7, -9.5, 7], [9, -7.5, 9], 'prisma')
    m.box('haste', [7.35, -7.5, 7.35], [8.65, 15, 8.65], 'silver', hide=('up', 'down'))
    m.box('empunhadura', [7.1, -1, 7.1], [8.9, 5, 8.9], 'purplecloth')
    m.box('base', [6.5, 14, 6.75], [9.5, 15.5, 9.25], 'gold')
    m.box('asa_1', [4.75, 15, 7.5], [6.25, 19, 8.5], 'gold')
    m.box('asa_2', [9.75, 15, 7.5], [11.25, 19, 8.5], 'gold')
    m.box('lamina_1', [6.5, 15.5, 7.3], [9.5, 20, 8.7], 'prisma')
    m.box('lamina_2', [7, 20, 7.5], [9, 23, 8.5], 'prisma')
    m.box('lamina_3', [7.5, 23, 7.6], [8.5, 25, 8.4], 'prisma')
    return m, tool_display(gui)


def lanca_luar(name, gui=0.56):
    """A lanca da guarda da lua: folha comprida de gelo saindo de uma lua crescente dourada."""
    m = Model3D(name, rotation=DIAG)
    m.box('ponteira', [7, -9.5, 7], [9, -7.5, 9], 'geada')
    m.box('haste', [7.35, -7.5, 7.35], [8.65, 15, 8.65], 'luar', hide=('up', 'down'))
    m.box('empunhadura', [7.1, -1, 7.1], [8.9, 5, 8.9], 'luarlista')
    m.box('anel', [6.9, 9, 6.9], [9.1, 10, 9.1], 'gold')
    m.box('base', [5.5, 14.5, 7], [10.5, 16, 9], 'gold')
    m.box('lua_1', [4, 15.5, 7.2], [5.75, 18.5, 8.8], 'gold')
    m.box('lua_2', [10.25, 15.5, 7.2], [12, 18.5, 8.8], 'gold')
    m.box('ponta_1', [4.75, 18.5, 7.4], [5.75, 21, 8.6], 'gold')
    m.box('ponta_2', [10.25, 18.5, 7.4], [11.25, 21, 8.6], 'gold')
    m.box('folha_1', [6.75, 16, 7.4], [9.25, 21, 8.6], 'geada')
    m.box('folha_2', [7.1, 21, 7.5], [8.9, 24.5, 8.5], 'geada')
    m.box('folha_3', [7.5, 24.5, 7.6], [8.5, 27, 8.4], 'geada')
    return m, tool_display(gui)


def cajado_urso(name, gui=0.58):
    """O cajado do Lone Druid: galho torto com um cranio de urso na ponta e folhas nascendo nele."""
    m = Model3D(name, rotation=DIAG)
    m.box('raiz', [7, -9, 7], [9, -7, 9], 'swampwood')
    m.box('haste', [7.3, -7, 7.3], [8.7, 14, 8.7], 'swampwood', hide=('up', 'down'))
    m.box('no_1', [6.9, 2, 7], [9.1, 4, 9.1], 'darkwood')
    m.box('faixa', [7.05, 7, 7.05], [8.95, 9.5, 8.95], 'ursopelo')
    m.box('folha_1', [8.7, 4, 7.5], [11, 5, 8.7], 'leaves')
    m.box('folha_2', [5.2, 10, 7.4], [7.3, 11, 8.6], 'leaves')
    m.box('garfo_1', [4.5, 14, 7.4], [11.5, 15.5, 8.6], 'swampwood')
    m.box('galho_1', [3.75, 15, 7.5], [5, 21, 8.5], 'swampwood')
    m.box('galho_2', [11, 15, 7.5], [12.25, 19.5, 8.5], 'swampwood')
    m.box('broto_1', [2.75, 20, 7.2], [5.5, 22, 8.8], 'leaves')
    m.box('broto_2', [10.5, 19, 7.2], [13, 20.75, 8.8], 'leaves')
    m.box('cranio', [5.75, 15.5, 6], [10.25, 19.5, 10], 'bone')
    m.box('focinho', [6.75, 15.5, 10], [9.25, 17.5, 12.5], 'bone', hide=('north',))
    m.box('olho_1', [6.2, 17.25, 10], [7.4, 18.5, 10.1], 'emerald', hide=('north',))
    m.box('olho_2', [8.6, 17.25, 10], [9.8, 18.5, 10.1], 'emerald', hide=('north',))
    m.box('presa_1', [6.8, 14.25, 11.5], [7.5, 15.5, 12.3], 'bone')
    m.box('presa_2', [8.5, 14.25, 11.5], [9.2, 15.5, 12.3], 'bone')
    return m, tool_display(gui)


def garras_urso(name, gui=0.85):
    """Luva de pele com tres garras compridas saindo dos dedos."""
    m = Model3D(name, rotation=DIAG)
    m.box('punho', [6.5, -2, 6.5], [9.5, 3.5, 9.5], 'brownleather')
    m.box('pelo', [5.75, 2.5, 5.75], [10.25, 5.5, 10.25], 'ursopelo')
    m.box('placa', [5.25, 5.5, 6.25], [10.75, 7.5, 9.75], 'darkwood')
    m.box('runa', [7.25, 3.25, 10.25], [8.75, 4.75, 10.5], 'emerald', hide=('north',))
    for k, (x, alto) in enumerate(((5.4, 12.5), (7.4, 14), (9.4, 12.5))):
        m.box(f'garra_{k}', [x, 7.5, 7.2], [x + 1.2, alto, 8.8], 'bone')
        m.box(f'garra_ponta_{k}', [x + 0.1, alto, 6.4], [x + 1.1, alto + 2.5, 7.8], 'bone')
        m.box(f'garra_fim_{k}', [x + 0.25, alto + 2.5, 5.8], [x + 0.95, alto + 4, 6.8], 'emerald')
    return m, tool_display(gui)


def cajado_inverno(name, gui=0.56):
    """O cajado do Lich: haste de ferro roxo, gaiola dourada e um cristal de gelo com lascas soltas."""
    m = Model3D(name, rotation=DIAG)
    m.box('ponta_baixo', [7.4, -11, 7.4], [8.6, -8, 8.6], 'geada')
    m.box('base', [7, -8, 7], [9, -7, 9], 'gold')
    m.box('haste', [7.35, -7, 7.35], [8.65, 14, 8.65], 'lichmanto', hide=('up', 'down'))
    m.box('anel_1', [7, 0, 7], [9, 1, 9], 'gold')
    m.box('anel_2', [7, 6, 7], [9, 7, 9], 'gold')
    m.box('copo', [6.25, 13.5, 6.25], [9.75, 15, 9.75], 'gold')
    m.box('braco_1', [4.75, 14.5, 7.4], [6.25, 19, 8.6], 'gold')
    m.box('braco_2', [9.75, 14.5, 7.4], [11.25, 19, 8.6], 'gold')
    m.box('garra_1', [5.25, 19, 7.5], [6.5, 21, 8.5], 'gold')
    m.box('garra_2', [9.5, 19, 7.5], [10.75, 21, 8.5], 'gold')
    m.box('cristal_1', [6.75, 15.5, 6.75], [9.25, 21, 9.25], 'geada')
    m.box('cristal_2', [7.2, 21, 7.2], [8.8, 24, 8.8], 'geada')
    m.box('cristal_3', [7.6, 24, 7.6], [8.4, 26, 8.4], 'geada')
    m.box('lasca_1', [3.5, 21.5, 7.6], [4.5, 24, 8.4], 'geada')
    m.box('lasca_2', [11.5, 22.5, 7.6], [12.5, 25, 8.4], 'geada')
    return m, tool_display(gui)


def cajado_invocador(name, gui=0.56):
    """Haste roxa e branca com um tridente de ouro: uma orbe em cada ponta."""
    m = Model3D(name, rotation=DIAG)
    m.box('pomo', [7, -10, 7], [9, -8, 9], 'gold')
    m.box('pomo_gema', [7.4, -11, 7.4], [8.6, -10, 8.6], 'orbewex')
    m.box('haste', [7.35, -8, 7.35], [8.65, 14, 8.65], 'invroxo', hide=('up', 'down'))
    for i, y in enumerate((-4, 2, 8)):
        m.box(f'faixa_{i}', [7.1, y, 7.1], [8.9, y + 1.5, 8.9], 'invbranco' if i == 1 else 'gold')
    m.box('copo', [6.25, 14, 6.5], [9.75, 15.5, 9.5], 'gold')
    m.box('travessa', [2.5, 15.25, 7.25], [13.5, 16.5, 8.75], 'gold')
    m.box('ponta_1', [2.25, 16.5, 7.4], [3.25, 19, 8.6], 'gold')
    m.box('ponta_2', [12.75, 16.5, 7.4], [13.75, 19, 8.6], 'gold')
    m.box('ponta_3', [7.5, 16.5, 7.4], [8.5, 20.5, 8.6], 'gold')
    m.box('garra_1', [0.9, 18.5, 7.5], [1.7, 21.5, 8.5], 'gold')
    m.box('garra_2', [14.3, 18.5, 7.5], [15.1, 21.5, 8.5], 'gold')
    m.box('quas', [1.5, 19, 6.75], [4, 21.5, 9.25], 'orbequas')
    m.box('exort', [12, 19, 6.75], [14.5, 21.5, 9.25], 'orbeexort')
    m.box('wex', [6.5, 20.5, 6.5], [9.5, 23.5, 9.5], 'orbewex')
    m.box('wex_topo', [7.25, 23.5, 7.25], [8.75, 24.25, 8.75], 'orbewex')
    return m, tool_display(gui)


def foice_geada(name, gui=0.56):
    """Foice comprida: cabo escuro com faixas e uma lamina curva de gelo com dentes pendurados."""
    m = Model3D(name, rotation=DIAG)
    m.box('pomo', [7, -10, 7], [9, -8.5, 9], 'gold')
    m.box('cabo', [7.35, -8.5, 7.35], [8.65, 20, 8.65], 'lichmanto', hide=('up', 'down'))
    m.box('faixa_1', [7.1, -3, 7.1], [8.9, 1, 8.9], 'lichroxo')
    m.box('faixa_2', [7.1, 8, 7.1], [8.9, 11, 8.9], 'lichroxo')
    m.box('soquete', [6.5, 18, 6.75], [9.5, 22, 9.25], 'gold')
    m.box('chifre', [9.5, 19.5, 7.5], [12, 21, 8.5], 'gold')
    m.box('lamina_1', [2.5, 18.5, 7.4], [6.5, 22.5, 8.6], 'geada')
    m.box('lamina_2', [-1, 17.5, 7.5], [2.5, 21.5, 8.5], 'geada')
    m.box('lamina_3', [-3.5, 15, 7.6], [-1, 20, 8.4], 'geada')
    m.box('lamina_4', [-5, 11.5, 7.65], [-3.25, 17, 8.35], 'geada')
    m.box('lamina_5', [-5.5, 9, 7.7], [-4.5, 12, 8.3], 'geada')
    m.box('dente_1', [3.5, 16.5, 7.7], [4.5, 18.5, 8.3], 'geada')
    m.box('dente_2', [0.5, 15.5, 7.7], [1.5, 17.5, 8.3], 'geada')
    return m, tool_display(gui)


def clava(name, cabo, cabeca, pregos, gui=0.75):
    """Toco de madeira com ferro-velho pregado de qualquer jeito: chapa, serra e corrente."""
    m = Model3D(name, rotation=DIAG)
    m.box('cabo', [7.2, -4, 7.2], [8.8, 8, 8.8], cabo, hide=('up',))
    m.box('cabo_no', [6.9, -4.6, 6.9], [9.1, -3.2, 9.1], cabo)
    _enfaixado(m, -2.6, 2.6, 'leather', 4, 1.0)
    m.box('cabeca_1', [6.25, 8, 6.25], [9.75, 12.6, 9.75], cabeca)
    m.box('cabeca_2', [5.6, 12.4, 5.8], [10.2, 17, 10.4], cabeca)
    m.box('cabeca_3', [6.4, 17, 6.2], [9.6, 18.2, 9.8], cabo)
    m.box('chapa', [5.3, 13, 10.4], [9, 16.4, 10.8], 'ferrugem')
    m.box('cinta_1', [6, 9.4, 6], [10, 10.6, 10], pregos)
    m.box('cinta_2', [5.4, 12.2, 5.6], [10.4, 13, 10.6], 'ferrugem')
    m.box('serra', [10.2, 12.8, 7.7], [11.6, 16.6, 8.2], pregos)
    for i, y in enumerate((13, 14.6, 16)):
        m.box(f'serra_dente_{i}', [11.6, y, 7.75], [12.5, y + 0.8, 8.15], 'steel')
    for i, (x, y, z, dx, dz) in enumerate(((3.8, 15.2, 7.4, 1.9, 0.5), (4.2, 13.4, 9, 1.5, 0.5), (7.2, 16, 4, 0.5, 1.9), (9.2, 14, 4.4, 0.5, 1.5), (4.9, 9, 7.6, 1.4, 0.5), (8.6, 11, 10, 0.5, 1.6))):
        m.box(f'prego_{i}', [x, y, z], [x + dx, y + 0.5, z + dz], 'steel')
    for i in range(3):
        m.box(f'elo_{i}', [9.3 + 0.2 * i, 6.6 - i * 1.7, 7.6], [10.3 + 0.2 * i, 8.4 - i * 1.7, 8.3], pregos)
    m.box('sangue', [5.5, 15, 5.7], [8, 17.05, 5.85], 'tripa', hide=('south',))
    return m, tool_display(gui)


def lanca(name, haste, ponta, amarra, gui=0.58):
    """Haste remendada, ponta de cobre em degraus com farpas e um cristal preso na amarra."""
    m = Model3D(name, rotation=DIAG)
    m.box('ponteira', [7.4, -10.4, 7.4], [8.6, -9, 8.6], 'amethyst')
    m.box('ponteira_aro', [7, -9, 7], [9, -7.5, 9], ponta)
    m.box('haste_1', [7.3, -7.5, 7.3], [8.7, 4.4, 8.7], haste, hide=('up', 'down'))
    m.box('haste_2', [7.5, 4, 7.2], [8.9, 16, 8.6], haste, hide=('up', 'down'))
    m.box('remendo', [7, 3, 6.9], [9.1, 5.4, 9], ponta)
    _enfaixado(m, -2.4, 2.4, amarra, 4, 0.95)
    m.box('amarra_1', [7.05, 11.6, 7], [9.1, 12.6, 8.95], amarra)
    m.box('amarra_2', [6.9, 13.2, 6.85], [9.25, 14.2, 9.1], amarra)
    m.box('amarra_3', [7.05, 14.6, 7], [9.1, 15.8, 8.95], amarra)
    m.box('trapo', [9.1, 9, 7.7], [10, 13, 8.2], 'redcloth')
    m.box('trapo_2', [6.2, 10.4, 7.8], [7, 13.4, 8.2], 'purplecloth')
    m.box('cruz', [5.6, 15.8, 7.2], [10.6, 17, 8.8], 'ferrugem')
    m.box('farpa_1', [4.8, 14.4, 7.5], [6, 16.6, 8.5], ponta)
    m.box('farpa_2', [10.2, 14.8, 7.5], [11.3, 16.6, 8.5], ponta)
    m.box('ponta_1', [6.2, 17, 7.4], [9.9, 19.4, 8.6], ponta)
    m.box('ponta_2', [6.6, 19.4, 7.5], [9.4, 22, 8.5], ponta, hide=('down',))
    m.box('ponta_3', [7.2, 22, 7.6], [8.9, 24.2, 8.4], ponta, hide=('down',))
    m.box('ponta_4', [7.7, 24.2, 7.7], [8.5, 25.8, 8.3], 'gold', hide=('down',))
    m.box('fio', [5.6, 18, 7.7], [6.6, 21.4, 8.3], 'gold')
    _dos_dois_lados(m, 'cristal', 7.4, 17.6, 8.6, 20.8, 8.55, 'amethyst', 0.3)
    return m, tool_display(gui)


def maca(name, cabo, cabeca, detalhe, gui=0.72):
    """Casco de tartaruga gigante atravessado no cabo, com espinhos de osso e algas."""
    m = Model3D(name, rotation=DIAG)
    m.box('no', [6.9, -4.2, 6.9], [9.1, -2.8, 9.1], detalhe)
    m.box('cabo', [7.3, -2.8, 7.3], [8.7, 11, 8.7], cabo, hide=('up', 'down'))
    _enfaixado(m, -2.2, 2.8, 'brownleather', 4, 0.97)
    m.box('alga_1', [8.7, 5.4, 7.6], [9.6, 10.6, 8.1], 'leaves')
    m.box('alga_2', [6.4, 7, 7.9], [7.3, 10.8, 8.4], 'hoodgreen')
    m.box('cipo', [7, 9.6, 7], [9, 11, 9], 'straw')
    m.box('cabeca', [5.4, 11, 5.4], [10.6, 16.4, 10.6], cabeca)
    m.box('casco_aba', [4.9, 12.8, 4.9], [11.1, 14, 11.1], 'lizardbrown')
    m.box('casco_topo', [6.3, 16.4, 6.3], [9.7, 17.6, 9.7], cabeca)
    _dos_dois_lados(m, 'placa_1', 6, 14.4, 7.7, 16, 10.6, 'patina', 0.3)
    _dos_dois_lados(m, 'placa_2', 8.3, 11.4, 10, 12.6, 10.6, 'patina', 0.3)
    m.box('placa_3', [10.6, 14.4, 6.4], [10.9, 16, 8.4], 'patina')
    m.box('placa_4', [5.1, 11.3, 7.4], [5.4, 12.6, 9.4], 'patina')
    for i, (a, b) in enumerate((([3, 13, 7.3], [4.9, 14.2, 8.7]), ([11.1, 13, 7.3], [13, 14.2, 8.7]), ([7.3, 12.8, 3.2], [8.7, 14, 4.9]), ([7.3, 12.8, 11.1], [8.7, 14, 12.8]),
                                ([7.2, 17.6, 7.2], [8.8, 19.2, 8.8]), ([2, 13.3, 7.6], [3, 14, 8.4]), ([13, 13.3, 7.6], [13.8, 14, 8.4]), ([7.6, 19.2, 7.6], [8.4, 20.4, 8.4]))):
        m.box(f'espinho_{i}', a, b, detalhe)
    return m, tool_display(gui)


def machado(name, cabo, lamina, fio, enfeite, duplo=False, gui=0.68):
    """Machado de guerra: lamina em degraus, que abre para o fio; duplo tem uma de cada lado."""
    m = Model3D(name, rotation=DIAG)
    alto = 17 if duplo else 15.5
    m.box('pomo', [6.9, -5, 6.9], [9.1, -3.5, 9.1], enfeite)
    m.box('cabo', [7.3, -3.5, 7.3], [8.7, alto + 1, 8.7], cabo, hide=('up',))
    m.box('empunhadura', [7.05, -3, 7.05], [8.95, 3, 8.95], 'brownleather')
    m.box('tira', [7.05, 7, 7.05], [8.95, 8.25, 8.95], 'redcloth')
    m.box('soquete', [6.6, alto - 6, 6.6], [9.4, alto, 9.4], lamina)
    m.box('ponta', [7.4, alto + 1, 7.4], [8.6, alto + 3.5, 8.6], enfeite, hide=('down',))
    for lado in ((-1, 1) if duplo else (-1,)):
        def caixa(nome, a, b, y0, y1, mat, esp):
            xs = sorted((8 + lado * a, 8 + lado * b))
            m.box(f'{nome}_{"d" if lado > 0 else "e"}', [xs[0], y0, 8 - esp], [xs[1], y1, 8 + esp], mat)
        caixa('raiz', 1.4, 3, alto - 5.2, alto - 0.8, lamina, 0.75)
        caixa('meio', 3, 4.6, alto - 6.4, alto + 0.4, lamina, 0.6)
        caixa('aba', 4.6, 6, alto - 8, alto + 1.8, lamina, 0.5)
        caixa('fio', 6, 7, alto - 7.2, alto + 1.0, fio, 0.35)
        caixa('bico', 4.9, 6.3, alto + 1.8, alto + 3, fio, 0.35)
        caixa('barba', 4.9, 6.3, alto - 9.2, alto - 8, fio, 0.35)
    if not duplo:
        m.box('contrapeso', [9.4, alto - 4.5, 7.2], [11.5, alto - 1.5, 8.8], enfeite, hide=('west',))
        m.box('contrapeso_ponta', [11.5, alto - 3.75, 7.5], [13.25, alto - 2.25, 8.5], enfeite, hide=('west',))
    return m, tool_display(gui)


def cutelo(name, cabo, metal, fio, gui=0.8):
    """Cutelo largo e lascado, com furo de pendurar."""
    m = Model3D(name, rotation=DIAG)
    m.box('pomo', [6.9, -1, 6.9], [9.1, 0.5, 9.1], 'bone')
    m.box('cabo', [7.3, 0.5, 7.3], [8.7, 6, 8.7], cabo)
    m.box('guarda', [6.5, 6, 7], [9.5, 7, 9], 'bone')
    m.box('costas', [7.5, 7, 7.5], [9, 17, 8.5], metal)
    m.box('folha', [5, 8, 7.6], [7.5, 17, 8.4], metal)
    m.box('fio_1', [4, 8.5, 7.75], [5, 11.5, 8.25], fio)
    m.box('fio_2', [4, 12.25, 7.75], [5, 14, 8.25], fio)
    m.box('fio_3', [4, 14.5, 7.75], [5, 17, 8.25], fio)
    m.box('gancho', [6.5, 17, 7.6], [9, 18.25, 8.4], metal)
    m.box('mancha', [5.5, 9, 8.4], [7, 12, 8.5], 'redcloth', hide=('north',))
    return m, tool_display(gui)


def espada_tumba(name, gui=0.66):
    """Montante de sepultura: guarda de costelas, caveira na cruz e runas acesas na lamina gasta."""
    m = Model3D(name, rotation=DIAG)
    m.box('pomo', [6.75, -5, 6.75], [9.25, -3, 9.25], 'bone')
    m.box('cabo', [7.3, -3, 7.3], [8.7, 3.5, 8.7], 'mortalha')
    m.box('cruz', [3.5, 3.5, 7.2], [12.5, 5, 8.8], 'verdete')
    m.box('cruz_ponta_1', [2.75, 4, 7], [4, 7, 9], 'bone')
    m.box('cruz_ponta_2', [12, 4, 7], [13.25, 7, 9], 'bone')
    m.box('caveira', [6.5, 3.25, 6.5], [9.5, 6.25, 9.5], 'bone')
    m.box('olho_1', [6.9, 4.6, 9.5], [7.7, 5.4, 9.6], 'alma', hide=('north',))
    m.box('olho_2', [8.3, 4.6, 9.5], [9.1, 5.4, 9.6], 'alma', hide=('north',))
    m.box('lamina_1', [6.25, 6.25, 7.5], [9.75, 15, 8.5], 'verdete')
    m.box('lamina_2', [6.5, 15, 7.5], [9.5, 20, 8.5], 'verdete')
    m.box('ponta', [7.25, 20, 7.6], [8.75, 22.5, 8.4], 'verdete')
    m.box('fio_1', [5.75, 7, 7.75], [6.25, 13, 8.25], 'steel')
    m.box('fio_2', [9.75, 9, 7.75], [10.25, 15, 8.25], 'steel')
    for k, y in enumerate((8, 11, 14, 17)):
        m.box(f'runa_{k}', [7.5, y, 7.4], [8.5, y + 1.5, 8.6], 'alma')
    return m, tool_display(gui)


def cutelo_acougueiro(name, gui=0.62):
    """Cutelo de acougue do tamanho de uma porta: folha larga, fio lascado e cabo enfaixado."""
    m = Model3D(name, rotation=DIAG)
    m.box('pomo', [6.75, -5, 6.75], [9.25, -3.5, 9.25], 'ferrugem')
    m.box('cabo', [7.25, -3.5, 7.25], [8.75, 5, 8.75], 'darkwood')
    m.box('faixa_1', [7, -2.5, 7], [9, -1, 9], 'leather')
    m.box('faixa_2', [7, 0.5, 7], [9, 2, 9], 'leather')
    m.box('gola', [6.25, 5, 6.75], [9.75, 6.5, 9.25], 'ferrugem')
    m.box('costas', [8.25, 6.5, 7.25], [10.25, 21, 8.75], 'ferrugem')
    m.box('folha', [3.25, 7.5, 7.5], [8.25, 21, 8.5], 'dsteel')
    m.box('canto', [4.5, 21, 7.5], [9.75, 22, 8.5], 'dsteel')
    m.box('fio_1', [2, 7.5, 7.75], [3.25, 11.5, 8.25], 'silver')
    m.box('fio_2', [2.5, 11.5, 7.75], [3.25, 12.5, 8.25], 'silver')
    m.box('fio_3', [2, 12.5, 7.75], [3.25, 16.5, 8.25], 'silver')
    m.box('fio_4', [2.4, 17.5, 7.75], [3.25, 21, 8.25], 'silver')
    for z0, z1, h in ((8.5, 8.65, 'north'), (7.35, 7.5, 'south')):
        m.box(f'mancha_1_{h}', [3.5, 8, z0], [6.5, 12, z1], 'tripa', hide=(h,))
        m.box(f'mancha_2_{h}', [3.5, 14, z0], [5, 18, z1], 'tripa', hide=(h,))
        m.box(f'furo_{h}', [6.25, 18, z0], [7.75, 19.5, z1], 'black', hide=(h,))
    return m, tool_display(gui)


def machado_redemoinho(name, gui=0.6):
    """O machado do Axe: meia-lua enorme de um lado, bico do outro, com sangue seco no fio."""
    m = Model3D(name, rotation=DIAG)
    m.box('pomo', [6.7, -7, 6.7], [9.3, -5, 9.3], 'gold')
    m.box('cabo', [7.2, -5, 7.2], [8.8, 20, 8.8], 'darkwood')
    for k, y in enumerate((-4, -1.5, 1)):
        m.box(f'faixa_{k}', [7, y, 7], [9, y + 1.5, 9], 'redcloth')
    m.box('soquete', [6.4, 11, 6.4], [9.6, 18.5, 9.6], 'gold')
    m.box('topo', [7.3, 20, 7.3], [8.7, 22.5, 8.7], 'dsteel')
    m.box('raiz', [4, 12, 7.1], [6.4, 17.5, 8.9], 'dsteel')
    m.box('meio', [2, 10.5, 7.3], [4, 19, 8.7], 'dsteel')
    m.box('aba', [0, 8.5, 7.45], [2, 21, 8.55], 'dsteel')
    m.box('fio', [-1.5, 9.5, 7.65], [0, 20, 8.35], 'silver')
    m.box('ponta_cima', [0, 21, 7.6], [2.5, 22.75, 8.4], 'silver')
    m.box('ponta_baixo', [0, 6.5, 7.6], [2.75, 8.5, 8.4], 'silver')
    m.box('bico', [9.6, 13, 7.3], [12, 16.5, 8.7], 'dsteel')
    m.box('bico_ponta', [12, 14, 7.6], [14.5, 15.75, 8.4], 'silver')
    for z0, z1, h in ((8.55, 8.75, 'north'), (7.25, 7.45, 'south')):
        m.box(f'sangue_1_{h}', [0, 10, z0], [1.2, 14, z1], 'rubra', hide=(h,))
        m.box(f'sangue_2_{h}', [0, 16, z0], [0.8, 19, z1], 'rubra', hide=(h,))
    return m, tool_display(gui)


def machadinha_provocador(name, gui=0.7):
    """Machadinha de uma mao, com penas de guerra e lamina vermelha."""
    m = Model3D(name, rotation=DIAG)
    m.box('pomo', [7, -3.5, 7], [9, -2.25, 9], 'bone')
    m.box('cabo', [7.35, -2.25, 7.35], [8.65, 13.5, 8.65], 'darkwood')
    m.box('faixa', [7.1, -1.5, 7.1], [8.9, 2.5, 8.9], 'brownleather')
    m.box('soquete', [6.8, 8, 6.8], [9.2, 12.5, 9.2], 'gold')
    m.box('raiz', [4.8, 8.5, 7.3], [6.8, 12, 8.7], 'rubra')
    m.box('aba', [3, 7, 7.45], [4.8, 13, 8.55], 'rubra')
    m.box('fio', [1.9, 6.5, 7.65], [3, 13.5, 8.35], 'silver')
    m.box('barba', [2.4, 5, 7.65], [4, 7, 8.35], 'silver')
    m.box('dente', [9.2, 9.25, 7.5], [11.5, 11.25, 8.5], 'bone')
    m.box('pena_1', [8.65, 4, 7.6], [9.9, 7.5, 8.1], 'feather')
    m.box('pena_2', [8.65, 3, 8.1], [9.4, 6, 8.5], 'feather')
    return m, tool_display(gui)


def _anzol(m, y, x=0.0):
    """Gancho de acougue apontado para cima, com farpa. y: onde comeca a haste."""
    m.box('olhal', [7 + x, y, 7], [9 + x, y + 1.5, 9], 'ferrugem')
    m.box('haste', [7.4 + x, y + 1.5, 7.4], [8.6 + x, y + 9, 8.6], 'dsteel')
    m.box('curva_1', [4.5 + x, y + 9, 7.3], [8.9 + x, y + 10.5, 8.7], 'dsteel')
    m.box('curva_2', [2.75 + x, y + 7, 7.3], [4.5 + x, y + 10, 8.7], 'dsteel')
    m.box('ponta', [2.25 + x, y + 3.5, 7.5], [3.75 + x, y + 7, 8.5], 'silver')
    m.box('ponta_fina', [2.6 + x, y + 2, 7.7], [3.4 + x, y + 3.5, 8.3], 'silver')
    m.box('farpa', [3.75 + x, y + 4, 7.7], [5 + x, y + 5, 8.3], 'silver')
    m.box('mancha', [2.5 + x, y + 5.5, 8.5], [3.5 + x, y + 7, 8.6], 'tripa', hide=('north',))


def gancho_acougueiro(name, gui=0.62):
    """Cabo, tres elos de corrente e o gancho."""
    m = Model3D(name, rotation=DIAG)
    m.box('pomo', [6.75, -5, 6.75], [9.25, -3.5, 9.25], 'ferrugem')
    m.box('cabo', [7.2, -3.5, 7.2], [8.8, 3.5, 8.8], 'brownleather')
    m.box('gola', [6.75, 3.5, 6.75], [9.25, 4.75, 9.25], 'ferrugem')
    for i in range(3):
        y, (a, b) = 4.75 + i * 2, ((6.75, 7.6) if i % 2 == 0 else (7.6, 6.75))
        m.box(f'elo_{i}', [a, y, b], [16 - a, y + 2.4, 16 - b], 'dsteel')
    _anzol(m, 11)
    return m, tool_display(gui)


def gancho_ponta(name):
    """So a ponta: o que voa preso na corrente (GanchoRenderer). Nao e um item."""
    m = Model3D(name)
    _anzol(m, 1)
    return m, {}


ARMAS_3D = [
    ('adaga_serrilhada', lambda: adaga_serrilhada('adaga_serrilhada')),
    ('clava_sucata', lambda: clava('clava_sucata', 'darkwood', 'wood', 'goblinsteel')),
    ('cajado_osso', lambda: cajado('cajado_osso', 'darkwood', 'bone', 'emerald', 'cranio')),
    ('lanca_cobre', lambda: lanca('lanca_cobre', 'wood', 'copper', 'leather')),
    ('cajado_cristal', lambda: cajado('cajado_cristal', 'darkwood', 'copper', 'amethyst', 'cristal')),
    ('adaga_kobold', lambda: adaga_kobold('adaga_kobold')),
    ('cajado_totem', lambda: cajado('cajado_totem', 'swampwood', 'bone', 'emerald', 'totem')),
    ('maca_casco', lambda: maca('maca_casco', 'swampwood', 'scales', 'bone')),
    ('martelo_forja', lambda: martelo('martelo_forja', 'darkwood', 'dsteel', 'gold')),
    ('martelo_guerra', lambda: martelo('martelo_guerra', 'darkwood', 'steel', 'gold', grande=True)),
    ('adaga_elfica', lambda: adaga_elfica('adaga_elfica')),
    ('espada_elfica', lambda: espada_elfica('espada_elfica')),
    ('machado_orc', lambda: machado('machado_orc', 'darkwood', 'ferrugem', 'steel', 'bone')),
    ('machado_duplo', lambda: machado('machado_duplo', 'darkwood', 'dsteel', 'silver', 'bone', duplo=True, gui=0.62)),
    ('cajado_presas', lambda: cajado('cajado_presas', 'darkwood', 'bone', 'rune', 'presas')),
    ('espada_tumba', lambda: espada_tumba('espada_tumba')),
    ('cutelo_cripta', lambda: cutelo('cutelo_cripta', 'darkwood', 'ferrugem', 'steel')),
    ('cajado_almas', lambda: cajado('cajado_almas', 'darkwood', 'bone', 'alma', 'almas')),
    ('martelo_prisma', lambda: martelo_prisma('martelo_prisma')),
    ('lanca_prisma', lambda: lanca_prisma('lanca_prisma')),
    ('lanca_luar', lambda: lanca_luar('lanca_luar')),
    ('cajado_urso', lambda: cajado_urso('cajado_urso')),
    ('garras_urso', lambda: garras_urso('garras_urso')),
    ('cajado_inverno', lambda: cajado_inverno('cajado_inverno')),
    ('cajado_invocador', lambda: cajado_invocador('cajado_invocador')),
    ('foice_geada', lambda: foice_geada('foice_geada')),
    ('cajado_luz', lambda: cajado('cajado_luz', 'silver', 'gold', 'prisma', 'luz')),
    ('cutelo_acougueiro', lambda: cutelo_acougueiro('cutelo_acougueiro')),
    ('gancho_acougueiro', lambda: gancho_acougueiro('gancho_acougueiro')),
    ('gancho_ponta', lambda: gancho_ponta('gancho_ponta')),
    ('machado_redemoinho', lambda: machado_redemoinho('machado_redemoinho')),
    ('machadinha_provocador', lambda: machadinha_provocador('machadinha_provocador')),
    ('cajado_mago', lambda: cajado('cajado_mago', 'wood', 'gold', 'emerald', 'folha')),
]


# ------------------------------------------------------------------ arcos 2D
def arco(pal_limb, pal_tip, pal_grip, pull=0, recurvo=True):
    px = {}
    cx, cy = 4.0, 11.0
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - cx, y - cy)
            ang = math.degrees(math.atan2(x - cx, cy - y))
            if 8.3 <= d <= 9.7 and -2 <= ang <= 92:
                px[(x, y)] = pal_tip if (ang < 13 or ang > 77) else (pal_grip if 38 <= ang <= 52 else pal_limb)
    a, b = (4, 3), (12, 11)
    if pull == 0:
        pts = S2.line(a, b)
    else:
        vx, vy = round(8 - 1.3 * pull), round(7 + 1.3 * pull)
        pts = S2.line(a, (vx, vy)) + S2.line((vx, vy), b)
        for i in range(1, 9):
            px[(vx + i, vy - i)] = 'wood' if i < 7 else 'steel'
        px[(vx - 1, vy)] = 'feather'
    for p in pts:
        if p not in px or pull:
            px[p] = 'string'
    return sprite(S2.EMPTY, {}, extra=px)


def besta(pull=0):
    px = {}
    for i in range(11):                       # coronha diagonal
        px[(2 + i, 13 - i)] = 'darkwood'
        px[(3 + i, 13 - i)] = 'wood'
    for k in range(-5, 6):                    # arco atravessado
        x, y = 10 + k, 6 + k
        if 0 <= x < 16 and 0 <= y < 16:
            px[(x, y)] = 'steel' if abs(k) < 4 else 'dsteel'
    if pull:
        for p in S2.line((5, 1), (9, 7)) + S2.line((9, 7), (15, 11)):
            px[p] = 'string'
        for i in range(4):
            px[(9 + i, 7 - i)] = 'steel'
    else:
        for p in S2.line((5, 1), (15, 11)):
            px.setdefault(p, 'string')
    px[(4, 11)] = 'gold'
    return sprite(S2.EMPTY, {}, extra=px)


def zarabatana(pull=0):
    px = {}
    for i in range(13):
        px[(1 + i, 14 - i)] = 'straw' if i % 4 else 'brownleather'
        px[(2 + i, 14 - i)] = 'straw'
    px[(14, 1)] = 'bone'; px[(15, 0)] = 'bone'
    if pull:
        px[(13, 3)] = 'feather'
    return sprite(S2.EMPTY, {}, extra=px)


ARCOS_2D = {
    'arco_goblin': lambda p: arco('darkwood', 'bone', 'leather', p),
    'arco_ossos': lambda p: arco('bone', 'alma', 'mortalha', p),
    'arco_prisma': lambda p: arco('silver', 'prisma', 'gold', p),
    'arco_lunar': lambda p: arco('luar', 'geada', 'luarlista', p),
    'arco_orc': lambda p: arco('dsteel', 'bone', 'redcloth', p),
    'besta_ana': lambda p: besta(p),
    'zarabatana': lambda p: zarabatana(p),
}
