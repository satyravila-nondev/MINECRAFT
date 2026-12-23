"""
Bosses da arena. Um por portao, na ordem do plano: Pudge, Axe, Mirana, Lone Druid e Lich.
Usam o RaceModel (humanoide), com as mesmas convencoes de mobs.py (y para baixo, chao em 24, frente em -z).
"""
import math

import criaturas as CK
import mobs as MB
from mobs import C


def pudge():
    """Acougueiro enorme: barriga costurada, avental de couro, correntes no corpo e costelas a mostra nas costas."""
    face = (["........", "........", ".EE..EE.", ".EB..BE.", "........", ".DDDDDD.", ".KKKKKK.", ".DDDDDD."],
            {'E': ('eye', 0), 'B': ('black', 0), 'K': ('black', 0), 'D': ('bone', -1)})
    barriga = (["................", "..K..K..K..K....", ".TTTTTTTTTTTT...", "..K..K..K..K.TK.", "..............T.", ".............KTK", "..............T.", "...M.........KT.", "..MM............", "................"],
               {'K': ('black', 0), 'T': ('tripa', 2), 'M': ('tripa', 1)})
    avental = (["..............", "..M......M....", ".MMM....MM....", "..MM.....M..M.", ".........M.MM.", "...M........M.", "..MM.........."], {'M': ('tripa', 0)})
    cubes = [
        C('body', 'tronco', (-7, 0, -4), (14, 9, 9), 'skin'),
        C('body', 'barriga', (-8, 5, -7.5), (16, 10, 13), 'skin', face={'south': barriga}),
        C('body', 'pelanca', (-6, 14, -8), (12, 2, 3), 'skin'),
        C('body', 'tanga_avental', (-7, 13.5, -8.25), (14, 7, 1), 'couro', face={'south': avental}),
        C('body', 'cinto', (-8.5, 12.5, -8), (17, 2, 14), 'cinto'),
        C('body', 'fivela', (-2, 12, -8.75), (4, 3, 1), 'metal'),
        C('body', 'corrente_peito', (-1, -6, -0.5), (2, 12, 1), 'metal', pose=(-1.5, 3, -4.25, 0, 0, 0.95)),
        C('body', 'corcova', (-5, -2.5, -1), (10, 5, 7), 'skin'),
        C('body', 'ferida', (-5, 2, 4.75), (10, 7, 1), 'tripa'),
        C('body', 'costela_1', (-5.5, 2.5, 5.25), (11, 1, 1), 'bone'),
        C('body', 'costela_2', (-5.5, 4.75, 5.25), (11, 1, 1), 'bone'),
        C('body', 'costela_3', (-4.5, 7, 5.25), (9, 1, 1), 'bone'),
        C('body', 'espinha', (-1, -2, 5.5), (2, 11, 1), 'bone'),
        C('body', 'gancho_costas', (-4, -7, 3), (1, 6, 1), 'metal'),
        C('body', 'gancho_costas_ponta', (-4, -8, 1), (1, 2, 3), 'metal'),
        C('head', 'cabeca', (-4, -7, -4), (8, 8, 8), 'skin', face={'south': face}),
        C('head', 'papada', (-4.5, 0, -4.75), (9, 3, 7), 'skin'),
        C('head', 'testa', (-4, -6, -4.6), (8, 1, 1), 'skin'),
        C('head', 'nariz', (-1, -4, -5), (2, 2, 1), 'skin'),
        C('head', 'presa_dir', (-3.5, -3, -4.75), (1, 2, 1), 'bone'),
        C('head', 'presa_esq', (2.5, -3, -4.75), (1, 2, 1), 'bone'),
        C('head', 'orelha_dir', (-5, -4.5, -1), (1, 3, 2), 'skin'),
        C('head', 'orelha_esq', (4, -4.5, -1), (1, 3, 2), 'skin'),
        C('head', 'argola', (4.5, -2, -0.5), (1, 2, 1), 'metal'),
        C('head', 'coque', (-1, -9, 0), (2, 2, 2), 'hair'),
        C('head', 'cabelo_tras', (-0.5, -8.5, 1.5), (1, 7, 1), 'hair', pose=(0, 0, 1, 0.35, 0, 0)),
        # braco direito: o do cutelo
        C('right_arm', 'ombro', (-4, -3, -3), (6, 7, 6), 'skin'),
        C('right_arm', 'braco', (-3.5, 3, -2.5), (5, 6, 5), 'skin'),
        C('right_arm', 'punho', (-3.75, 8, -2.75), (5, 2, 5), 'cinto'),
        C('right_arm', 'mao', (-3.5, 10, -2.5), (5, 3, 5), 'skin'),
        # braco esquerdo: ombreira e a corrente do gancho enrolada
        C('left_arm', 'ombro_esq', (-2, -3, -3), (6, 7, 6), 'skin'),
        C('left_arm', 'ombreira', (-1.5, -4, -3.5), (7, 4, 7), 'couro'),
        C('left_arm', 'ombreira_ponta_1', (1, -6.5, -2), (1, 3, 1), 'metal'),
        C('left_arm', 'ombreira_ponta_2', (3, -6, 1), (1, 3, 1), 'metal'),
        C('left_arm', 'braco_esq', (-1.5, 3, -2.5), (5, 7, 5), 'skin'),
        C('left_arm', 'volta_1', (-2, 4, -3), (6, 1, 6), 'metal'),
        C('left_arm', 'volta_2', (-2, 6, -3), (6, 1, 6), 'metal'),
        C('left_arm', 'volta_3', (-2, 8, -3), (6, 1, 6), 'metal'),
        C('left_arm', 'mao_esq', (-1.5, 10, -2.5), (5, 3, 5), 'couro'),
        C('right_leg', 'coxa', (-3.5, 0, -3), (6, 5, 6), 'calca'),
        C('right_leg', 'bota', (-3.5, 4.5, -3.5), (6, 3, 7), 'cinto'),
    ]
    cubes += [MB.mirrored(c, 'left_leg') for c in cubes if c.part == 'right_leg']
    pal = [dict(skin='podre', couro='brownleather', cinto='leather', metal='ferrugem', hair='black', calca='orcbrown')]
    piv = {'head': (0, 1, -3), 'body': (0, 1.5, 0), 'right_arm': (-9, 4, 0), 'left_arm': (9, 4, 0),
           'right_leg': (-3.5, 16.5, 0), 'left_leg': (3.5, 16.5, 0)}
    return MB.Mob('pudge', 'pudge', piv, cubes, pal, scale=(1.75, 1.75, 1.75), hitbox=(1.9, 3.1))


def axe():
    """Guerreiro vermelho: peito largo, barba e crista negras, ombreira de espinhos e saia de placas."""
    face = (["........", "KKK..KKK", ".EB..BE.", "..D..D..", "........", "KKKKKKKK", "KKTTTTKK", "KKKKKKKK"],
            {'E': ('eye', 0), 'B': ('black', 0), 'K': ('hair', 1), 'D': ('skin', 1), 'T': ('bone', -1)})
    peito = (["................", "................", ".DDDDDD..DDDDDD.", "........DD......", ".......D..D.....", "...L........L...", "..LL.......L....", ".L..............", "................"],
             {'D': ('skin', 1), 'L': ('skin', 5)})
    ventre = (["............", ".....DD.....", ".DDDDDDDDDD.", ".....DD.....", ".....DD.....", ".DDDDDDDDDD.", ".....DD....."], {'D': ('skin', 1)})
    caveira = (["BBBBBB", "BKBBKB", "BBKKBB", ".BKBK."], {'B': ('bone', -2), 'K': ('black', 0)})
    cubes = [
        C('body', 'peito', (-8, 0, -4.5), (16, 8, 9), 'skin', face={'south': peito}),
        C('body', 'ventre', (-6, 8, -3.5), (12, 6, 7), 'skin', face={'south': ventre}),
        C('body', 'nuca', (-6, -2.5, -2), (12, 4, 6), 'skin'),
        C('body', 'pele', (-7, -1.5, 2.5), (14, 4, 3), 'pelo'),
        C('body', 'pele_ponta', (-4, 2, 3.5), (8, 4, 2), 'pelo'),
        C('body', 'correia', (-1, -8, -0.5), (2, 15, 1), 'couro', pose=(0, 4.5, -4.75, 0, 0, -0.85)),
        C('body', 'argola_peito', (-1.5, 3, -5.5), (3, 3, 1), 'metal'),
        C('body', 'cinto', (-7, 13, -4.5), (14, 3, 9), 'couro'),
        C('body', 'caveira', (-3, 12.25, -5.5), (6, 4, 1), 'bone', face={'south': caveira}),
        C('body', 'tanga_frente', (-2.5, 15.5, -4.75), (5, 7, 1), 'pano'),
        C('body', 'tanga_costas', (-4, 15.5, 3.75), (8, 6, 1), 'pano'),
        C('body', 'placa_dir', (-7.75, 15, -3.5), (4, 5, 7), 'metal'),
        C('body', 'placa_esq', (3.75, 15, -3.5), (4, 5, 7), 'metal'),
        C('head', 'cabeca', (-4, -7, -4.5), (8, 8, 8), 'skin', face={'south': face}),
        C('head', 'sobrancelha', (-4.25, -6.25, -5.1), (9, 1, 1), 'hair'),
        C('head', 'nariz', (-1, -4.5, -5.5), (2, 2, 1), 'skin'),
        C('head', 'orelha_dir', (-5, -4.5, -1), (1, 3, 2), 'skin'),
        C('head', 'orelha_esq', (4, -4.5, -1), (1, 3, 2), 'skin'),
        C('head', 'crista_1', (-1, -10.5, -4.5), (2, 4, 3), 'hair'),
        C('head', 'crista_2', (-1, -12, -1.5), (2, 6, 3), 'hair'),
        C('head', 'crista_3', (-1, -10.5, 1.5), (2, 9, 3), 'hair'),
        C('head', 'cabelo_tras', (-1, -2, 0), (2, 8, 2), 'hair', pose=(0, 0, 3, 0.3, 0, 0)),
        C('head', 'barba', (-4.5, -1.75, -5.25), (9, 4, 4), 'hair'),
        C('head', 'barba_meio', (-2.5, 2, -5.25), (5, 4, 3), 'hair'),
        C('head', 'barba_ponta', (-1, 6, -4.75), (2, 3, 2), 'hair'),
        C('head', 'barba_anel', (-1.5, 5, -5.25), (3, 1, 3), 'ouro'),
        # braco direito: nu, com braceleira
        C('right_arm', 'ombro', (-4, -3, -3), (6, 7, 6), 'skin'),
        C('right_arm', 'biceps', (-3.75, 3.5, -2.75), (5, 4, 5), 'skin'),
        C('right_arm', 'braceleira', (-4, 7, -3), (6, 4, 6), 'metal'),
        C('right_arm', 'mao', (-3.5, 11, -2.5), (5, 3, 5), 'skin'),
        # braco esquerdo: a ombreira
        C('left_arm', 'ombro_esq', (-2, -3, -3), (6, 7, 6), 'skin'),
        C('left_arm', 'ombreira', (-2, -4.5, -4), (8, 5, 8), 'metal'),
        C('left_arm', 'ombreira_borda', (-1.5, 0.25, -4.25), (8, 1, 8), 'ouro'),
        C('left_arm', 'espinho_1', (-0.5, -7.5, -1), (2, 3, 2), 'bone'),
        C('left_arm', 'espinho_2', (3, -8.5, -1), (2, 4, 2), 'bone'),
        C('left_arm', 'espinho_3', (6, -3.5, -1), (3, 2, 2), 'bone'),
        C('left_arm', 'biceps_esq', (-1.25, 3.5, -2.75), (5, 4, 5), 'skin'),
        C('left_arm', 'faixa_esq', (-1.5, 7.5, -3), (6, 3, 6), 'couro'),
        C('left_arm', 'mao_esq', (-1.5, 11, -2.5), (5, 3, 5), 'skin'),
        C('right_leg', 'coxa', (-3, 0, -3), (6, 5, 6), 'calca'),
        C('right_leg', 'greva', (-3.25, 4, -3.5), (6, 4, 6), 'metal'),
        C('right_leg', 'bota', (-3.25, 7.5, -4.5), (6, 2, 7), 'couro'),
    ]
    cubes += [MB.mirrored(c, 'left_leg') for c in cubes if c.part == 'right_leg']
    pal = [dict(skin='rubra', hair='breu', metal='dsteel', couro='leather', pano='redcloth', pelo='orcbrown', ouro='gold', calca='orcbrown')]
    piv = {'head': (0, -1.5, -2), 'body': (0, -0.5, 0), 'right_arm': (-10, 2.5, 0), 'left_arm': (10, 2.5, 0),
           'right_leg': (-3.75, 14.5, 0), 'left_leg': (3.75, 14.5, 0)}
    return MB.Mob('axe', 'axe', piv, cubes, pal, scale=(1.6, 1.6, 1.6), hitbox=(1.6, 3.3))


def lich():
    """Mago morto que flutua: manto comprido que termina em farrapos, gola alta, coroa de gelo e maos de osso."""
    face = (["........", "........", ".GG..GG.", ".GW..WG.", "...DD...", ".D....D.", ".BDBBDB.", "..DBBD.."],
            {'G': ('gelo', 1), 'W': ('gelo', 4), 'D': ('skin', 0), 'B': ('bone', -1)})
    frente = (["............", "O..........O", ".O...GG...O.", "..O.GWWG.O..", "...O.GG.O...", "....O..O....", ".....OO.....", ".....OO....."],
              {'O': ('ouro', 3), 'G': ('gelo', 1), 'W': ('gelo', 4)})
    saia = (["..O......O..", "..O......O..", "..O..GG..O..", "..O.GG...O..", "..O..GG..O..", "..O......O..", "..O......O.."], {'O': ('ouro', 2), 'G': ('gelo', 2)})
    cubes = [
        C('body', 'peito', (-6, 0, -3.5), (12, 8, 7), 'manto', face={'south': frente}),
        C('body', 'costelas', (-4, 8, -2.5), (8, 3, 5), 'skin'),
        C('body', 'cinto', (-5, 10, -3.5), (10, 2, 7), 'ouro'),
        C('body', 'joia', (-1.5, 9.5, -4.25), (3, 3, 1), 'gelo'),
        C('body', 'saia_1', (-6, 12, -4), (12, 7, 8), 'manto', face={'south': saia}),
        C('body', 'capa_costas', (-6.5, 0.5, 3.75), (13, 21, 1), 'forro', pose=(0, 0, 0, 0.10, 0, 0)),
        C('body', 'gola_tras', (-6, -7, 3), (12, 8, 1), 'forro', pose=(0, 0, 0, -0.18, 0, 0)),
        C('body', 'gola_dir', (-7, -5, -1.5), (1, 6, 5), 'forro', pose=(0, 0, 0, 0, 0, -0.22)),
        C('body', 'gola_esq', (6, -5, -1.5), (1, 6, 5), 'forro', pose=(0, 0, 0, 0, 0, 0.22)),
        C('body', 'colar', (-5, -0.75, -4.25), (10, 2, 8), 'ouro'),
        C('body', 'corrente_dir', (-4.5, 12, -4.75), (1, 8, 1), 'metal'),
        C('body', 'corrente_esq', (3.5, 12, -4.75), (1, 6, 1), 'metal'),
        C('head', 'cranio', (-4, -8, -4), (8, 8, 8), 'skin', face={'south': face}),
        C('head', 'queixo', (-2.5, 0, -4), (5, 2, 4), 'skin'),
        C('head', 'barba_gelo_1', (-2, 1.5, -4.25), (1, 4, 1), 'gelo'),
        C('head', 'barba_gelo_2', (-0.5, 1.5, -4.5), (1, 6, 1), 'gelo'),
        C('head', 'barba_gelo_3', (1, 1.5, -4.25), (1, 3, 1), 'gelo'),
        C('head', 'aro', (-4.5, -7.5, -4.5), (9, 2, 9), 'ouro'),
        C('head', 'coroa_meio', (-1, -13.5, -4.5), (2, 6, 2), 'gelo'),
        C('head', 'coroa_dir', (-4.25, -12, -4.25), (2, 5, 2), 'gelo', pose=(0, 0, 0, 0, 0, -0.10)),
        C('head', 'coroa_esq', (2.25, -12, -4.25), (2, 5, 2), 'gelo', pose=(0, 0, 0, 0, 0, 0.10)),
        C('head', 'chifre_dir', (-6, -14.5, -1), (2, 9, 3), 'gelo', pose=(0, 0, 0, 0, 0, -0.30)),
        C('head', 'chifre_esq', (4, -14.5, -1), (2, 9, 3), 'gelo', pose=(0, 0, 0, 0, 0, 0.30)),
        C('head', 'coroa_tras', (-1.5, -12, 2.5), (3, 5, 2), 'gelo'),
        C('right_arm', 'ombreira', (-5, -3.5, -3.5), (7, 4, 7), 'forro'),
        C('right_arm', 'ombreira_ouro', (-5.25, 0, -3.75), (7, 1, 7), 'ouro'),
        C('right_arm', 'cristal_1', (-4, -8, -1), (2, 5, 2), 'gelo'),
        C('right_arm', 'cristal_2', (-1.5, -6, 0), (2, 3, 2), 'gelo'),
        C('right_arm', 'manga', (-3.5, 1, -2.5), (4, 5, 5), 'manto'),
        C('right_arm', 'manga_boca', (-4.5, 6, -3.5), (6, 5, 7), 'manto'),
        C('right_arm', 'punho', (-4.75, 10, -3.75), (6, 1, 7), 'ouro'),
        C('right_arm', 'mao', (-3, 10.5, -1.5), (3, 4, 3), 'skin'),
        C('right_arm', 'garra_1', (-3, 14, -1.5), (1, 3, 1), 'bone'),
        C('right_arm', 'garra_2', (-1, 14, -1.5), (1, 3, 1), 'bone'),
        C('right_arm', 'garra_3', (-2, 14, 0.5), (1, 2, 1), 'bone'),
        # a barra do manto fica nas pernas: balanca quando ele desliza
        C('right_leg', 'barra', (-3.5, 0, -4), (6, 4, 9), 'manto'),
        C('right_leg', 'farrapo_1', (-3.5, 4, -3.5), (2, 3, 2), 'manto'),
        C('right_leg', 'farrapo_2', (-0.5, 4, -3), (2, 4, 2), 'forro'),
        C('right_leg', 'farrapo_3', (-3, 4, 2), (3, 4, 2), 'manto'),
    ]
    cubes += [MB.mirrored(c, 'left_arm') for c in cubes if c.part == 'right_arm']
    cubes += [MB.mirrored(c, 'left_leg') for c in cubes if c.part == 'right_leg']
    for c in cubes:
        if c.part == 'left_arm':
            c.name += '_e'
    pal = [dict(skin='lichpele', manto='lichmanto', forro='lichroxo', ouro='gold', gelo='geada', metal='dsteel')]
    piv = {'head': (0, -8, -1), 'body': (0, -7, 0), 'right_arm': (-8, -4.5, 0), 'left_arm': (8, -4.5, 0),
           'right_leg': (-3, 11.5, 0), 'left_leg': (3, 11.5, 0)}
    return MB.Mob('lich', 'lich', piv, cubes, pal, scale=(1.55, 1.55, 1.55), hitbox=(1.5, 3.6))


def mirana():
    """Arqueira da lua: armadura prateada curta, capa azul, tiara de lua crescente e cabelo branco comprido."""
    face = (["........", "........", ".LL..LL.", ".WE..EW.", "........", "...DD...", "...RR...", "........"],
            {'L': ('hair', 1), 'E': ('capa', 2), 'W': ('white', 0), 'D': ('skin', 2), 'R': ('redcloth', 4)})
    lua = (["..........", "...LLL....", "..LL......", "..L.......", "..LL......", "...LLL...."], {'L': ('ouro', -1)})
    cubes = [
        C('body', 'torso', (-4, 0, -2), (8, 5, 4), 'metal'),
        C('body', 'busto', (-4, 1, -3), (8, 3, 1), 'metal'),
        C('body', 'gema', (-1, 0, -3.5), (2, 2, 1), 'geada'),
        C('body', 'cintura', (-3, 5, -2), (6, 4, 4), 'capa'),
        C('body', 'cinto', (-4, 8.5, -2.5), (8, 2, 5), 'ouro'),
        C('body', 'tanga_frente', (-2, 10.5, -2.75), (4, 6, 1), 'capa'),
        C('body', 'tassel_dir', (-4.75, 10, -2), (2, 4, 4), 'metal'),
        C('body', 'tassel_esq', (2.75, 10, -2), (2, 4, 4), 'metal'),
        C('body', 'capa_costas', (-5, 0, 2.25), (10, 15, 1), 'capa', face={'north': lua}, pose=(0, 0, 0, 0.16, 0, 0)),
        C('body', 'aljava', (1, -3, 3), (3, 9, 3), 'couro', pose=(0, 0, 0.5, 0, 0, 0.35)),
        C('body', 'flecha_1', (1.25, -6, 3.5), (1, 3, 1), 'white', pose=(0, 0, 0.5, 0, 0, 0.35)),
        C('body', 'flecha_2', (2.75, -5.5, 4), (1, 3, 1), 'geada', pose=(0, 0, 0.5, 0, 0, 0.35)),
        C('head', 'cabeca', (-4, -8, -4), (8, 8, 8), 'skin', face={'south': face}),
        C('head', 'franja', (-4.25, -8.5, -4.5), (9, 2, 9), 'hair'),
        C('head', 'mecha_dir', (-4.75, -7, -4.25), (1, 9, 3), 'hair'),
        C('head', 'mecha_esq', (3.75, -7, -4.25), (1, 9, 3), 'hair'),
        C('head', 'cabelo_nuca', (-4.5, -7, 1), (9, 8, 4), 'hair'),
        C('head', 'cabelo_tras', (-3, 0, 3), (6, 11, 2), 'hair', pose=(0, 0, 0.5, 0.20, 0, 0)),
        C('head', 'orelha_dir', (-7.5, -5.5, -1), (4, 2, 1), 'skin', pose=(0, 0, 0, 0, 0, 0.18)),
        C('head', 'orelha_esq', (3.5, -5.5, -1), (4, 2, 1), 'skin', pose=(0, 0, 0, 0, 0, -0.18)),
        C('head', 'tiara', (-4.5, -7, -5), (9, 1, 1), 'ouro'),
        C('head', 'lua_base', (-1.5, -8.5, -5.5), (3, 2, 1), 'ouro'),
        C('head', 'lua_dir', (-3, -11, -5.5), (2, 3, 1), 'ouro'),
        C('head', 'lua_esq', (1, -11, -5.5), (2, 3, 1), 'ouro'),
        C('right_arm', 'braco', (-2.5, -2, -2), (3, 7, 4), 'skin'),
        C('right_arm', 'ombreira', (-3.75, -3, -2.5), (5, 3, 5), 'metal'),
        C('right_arm', 'ombreira_pena', (-5.25, -4, -1), (2, 3, 2), 'geada'),
        C('right_arm', 'avambraco', (-2.75, 4, -2.25), (4, 5, 4), 'metal'),
        C('right_arm', 'mao', (-2.5, 8.5, -1.5), (3, 2, 3), 'skin'),
        C('right_leg', 'coxa', (-2, 0, -2), (4, 5, 4), 'skin'),
        C('right_leg', 'bota', (-2.25, 5, -2.25), (4, 6, 4), 'metal'),
        C('right_leg', 'joelheira', (-1.5, 4, -3), (3, 3, 1), 'ouro'),
        C('right_leg', 'pe', (-2.25, 10, -3.25), (4, 2, 5), 'metal'),
    ]
    cubes += [MB.mirrored(c, 'left_arm') for c in cubes if c.part == 'right_arm']
    cubes += [MB.mirrored(c, 'left_leg') for c in cubes if c.part == 'right_leg']
    for c in cubes:
        if c.part in ('left_arm', 'left_leg'):
            c.name += '_e'
    pal = [dict(skin='elfskin', hair='elfhairsilver', metal='luar', capa='luarlista', ouro='gold', couro='brownleather')]
    piv = {'head': (0, 0, 0), 'body': (0, 0, 0), 'right_arm': (-5, 2, 0), 'left_arm': (5, 2, 0), 'right_leg': (-2, 12, 0), 'left_leg': (2, 12, 0)}
    return MB.Mob('mirana', 'mirana', piv, cubes, pal, scale=(1.15, 1.15, 1.15), hitbox=(1.0, 2.3))


def felino():
    """A montaria da Mirana: felino branco do tamanho de um cavalo, listras azuis, sela e armadura no peito."""
    face = (["..........", ".LL....LL.", "..........", ".GG....GG.", ".GK....KG.", "..........", "..........", ".........."],
            {'L': ('lista', 2), 'G': ('geada', 3), 'K': ('black', 0)})
    listras = (["....................", "..LL...LL...LL...L..", "...LL...LL...LL..L..", "...LL....L....LL....", "....L....LL....L....", "....L.....L.........", "....................", "....................", "....................", "...................."],
               {'L': ('lista', 2)})
    parts = [CK.Part('body', (0, 9, 0)), CK.Part('head', (0, 5.5, -10), kind='head'), CK.Part('cauda', (0, 5.5, 9.5), (1.2, 0, 0), kind='tail'), CK.Part('cauda_ponta', (0, 8, 16.5), (2.5, 0, 0), kind='tail'),
             CK.Part('perna_fd', (-4, 12, -7), kind='leg', phase=0.0), CK.Part('perna_fe', (4, 12, -7), kind='leg', phase=math.pi),
             CK.Part('perna_td', (-4, 12, 7.5), kind='leg', phase=math.pi), CK.Part('perna_te', (4, 12, 7.5), kind='leg', phase=0.0)]
    cubes = [
        C('body', 'tronco', (-5, -5, -10), (10, 10, 20), 'pelo', face={'east': listras, 'west': listras}),
        C('body', 'peito', (-5.5, -5.5, -11), (11, 10, 7), 'pelo'),
        C('body', 'juba', (-5, -7, -11.5), (10, 4, 6), 'lista'),
        C('body', 'placa', (-4, -2, -12), (8, 6, 1), 'metal'),
        C('body', 'placa_gema', (-1.5, -0.5, -12.75), (3, 3, 1), 'geada'),
        C('body', 'manta', (-5.5, -5.75, -4), (11, 7, 9), 'manta'),
        C('body', 'sela', (-3.5, -7, -3.5), (7, 2, 8), 'couro'),
        C('body', 'sela_encosto', (-3.5, -9, 3.5), (7, 3, 1), 'ouro'),
        C('head', 'cabeca', (-5, -6, -7), (10, 8, 8), 'pelo', face={'south': face}),
        C('head', 'focinho', (-2.5, -1.5, -9.5), (5, 3, 3), 'pelo'),
        C('head', 'nariz', (-1, -1.75, -10), (2, 1, 1), 'lista'),
        C('head', 'queixo', (-2, 1.25, -9), (4, 1, 3), 'pelo'),
        C('head', 'presa_dir', (-2.25, 1, -9.75), (1, 3, 1), 'bone'),
        C('head', 'presa_esq', (1.25, 1, -9.75), (1, 3, 1), 'bone'),
        C('head', 'orelha_dir', (-5, -9, -3), (3, 4, 2), 'pelo'),
        C('head', 'orelha_esq', (2, -9, -3), (3, 4, 2), 'pelo'),
        C('head', 'bochecha_dir', (-6, -2, -4), (1, 4, 4), 'pelo'),
        C('head', 'bochecha_esq', (5, -2, -4), (1, 4, 4), 'pelo'),
        C('head', 'testeira', (-2, -7, -7.5), (4, 3, 1), 'metal'),
        C('head', 'testeira_lua', (-1, -9.5, -7.5), (2, 3, 1), 'ouro'),
        C('cauda', 'cauda_1', (-1.5, -1, -1), (3, 9, 3), 'pelo'),
        C('cauda_ponta', 'cauda_2', (-1, -1, -1), (2, 8, 2), 'lista'),
    ]
    for p in ('fd', 'fe', 'td', 'te'):
        cubes += [C('perna_' + p, 'coxa_' + p, (-2.5, -3, -3), (5, 8, 6), 'pelo'), C('perna_' + p, 'canela_' + p, (-2, 5, -2), (4, 5, 4), 'pelo'),
                  C('perna_' + p, 'faixa_' + p, (-2.25, 6, -2.25), (4, 2, 4), 'metal'), C('perna_' + p, 'pata_' + p, (-2.5, 10, -3.5), (5, 2, 6), 'pelo')]
    pal = [dict(pelo='luar', lista='luarlista', manta='purplecloth', metal='silver', ouro='gold', couro='brownleather')]
    return CK.Creature('felino', 'felino', parts, cubes, pal, scale=(1.35, 1.35, 1.35), hitbox=(1.6, 1.7))


def lone_druid():
    """Druida velho e curvado: capuz de urso inteiro na cabeca, barba enorme, manto de folhas e contas de osso."""
    face = (["........", "........", ".BB..BB.", ".WE..EW.", "...DD...", "..BBBB..", ".BBBBBB.", "BBBBBBBB"],
            {'B': ('barba', 3), 'E': ('emerald', 3), 'W': ('white', 0), 'D': ('skin', 2)})
    contas = (["............", "O..........O", ".C........C.", "..O......O..", "...C.OO.C...", "....O..O....", "............", "............"], {'O': ('bone', 4), 'C': ('emerald', 3)})
    urso = (["..........", ".EE....EE.", ".........."], {'E': ('black', 0)})
    cubes = [
        C('body', 'torso', (-5.5, 0, -3), (11, 9, 6), 'manto', face={'south': contas}),
        C('body', 'barriga', (-5, 8, -3.5), (10, 5, 7), 'manto'),
        C('body', 'cinto', (-5.5, 10, -4), (11, 2, 8), 'couro'),
        C('body', 'bolsa', (3, 11, -4.5), (3, 4, 2), 'couro'),
        C('body', 'garra_cinto_1', (-3.5, 12, -4.5), (1, 3, 1), 'bone'),
        C('body', 'garra_cinto_2', (-1.5, 12, -4.5), (1, 3, 1), 'bone'),
        C('body', 'tanga_frente', (-4, 12.5, -3.75), (8, 7, 1), 'folha'),
        C('body', 'tanga_tras', (-4.5, 12.5, 2.75), (9, 7, 1), 'folha'),
        C('body', 'pele_ombros', (-8, -2, -4), (16, 4, 9), 'pele'),
        C('body', 'capa_costas', (-7, 1, 3.5), (14, 18, 2), 'pele', pose=(0, 0, 0, 0.12, 0, 0)),
        C('head', 'cabeca', (-4, -7, -4), (8, 8, 8), 'skin', face={'south': face}),
        C('head', 'nariz', (-1, -3.5, -5), (2, 2, 1), 'skin'),
        C('head', 'bigode', (-3.5, -1.5, -5), (7, 2, 1), 'barba'),
        C('head', 'barba_1', (-4.5, 0, -5), (9, 5, 4), 'barba'),
        C('head', 'barba_2', (-3.5, 5, -4.75), (7, 5, 3), 'barba'),
        C('head', 'barba_3', (-2, 10, -4.5), (4, 3, 2), 'barba'),
        C('head', 'barba_conta', (-1, 9, -5.25), (2, 2, 1), 'emerald'),
        C('head', 'capuz', (-5, -9.5, -4.5), (10, 5, 10), 'pele'),
        C('head', 'capuz_nuca', (-5, -5, 2), (10, 8, 4), 'pele'),
        C('head', 'urso_cara', (-5, -11.5, -7), (10, 3, 6), 'pele', face={'south': urso}),
        C('head', 'urso_focinho', (-2.5, -10.5, -10), (5, 3, 4), 'claro'),
        C('head', 'urso_nariz', (-1, -11, -10.5), (2, 1, 1), 'black'),
        C('head', 'urso_dente_1', (-2.25, -7.5, -9.75), (1, 2, 1), 'bone'),
        C('head', 'urso_dente_2', (1.25, -7.5, -9.75), (1, 2, 1), 'bone'),
        C('head', 'orelha_dir', (-5.5, -14, -3), (3, 3, 2), 'pele'),
        C('head', 'orelha_esq', (2.5, -14, -3), (3, 3, 2), 'pele'),
        C('right_arm', 'manga', (-3.5, -2, -2.5), (4, 7, 5), 'manto'),
        C('right_arm', 'pele_braco', (-4, -3, -3), (5, 4, 6), 'pele'),
        C('right_arm', 'antebraco', (-3, 5, -2), (3, 4, 4), 'skin'),
        C('right_arm', 'faixa', (-3.25, 5.5, -2.25), (4, 2, 4), 'couro'),
        C('right_arm', 'mao', (-3, 9, -2), (3, 3, 4), 'skin'),
        C('right_leg', 'coxa', (-2.5, 0, -2.5), (5, 5, 5), 'calca'),
        C('right_leg', 'bota', (-2.75, 4.5, -3), (5, 5, 6), 'pele'),
        C('right_leg', 'pe', (-2.75, 7.5, -4.25), (5, 2, 7), 'couro'),
    ]
    cubes += [MB.mirrored(c, 'left_arm') for c in cubes if c.part == 'right_arm']
    cubes += [MB.mirrored(c, 'left_leg') for c in cubes if c.part == 'right_leg']
    for c in cubes:
        if c.part in ('left_arm', 'left_leg'):
            c.name += '_e'
    pal = [dict(skin='dwarfskin', barba='beardgrey', manto='hoodgreen', folha='leaves', pele='ursopelo', claro='ursoclaro', couro='leather', calca='orcbrown')]
    piv = {'head': (0, 0, -3), 'body': (0, 1.5, 0), 'right_arm': (-7, 4.5, 0), 'left_arm': (7, 4.5, 0), 'right_leg': (-2.75, 14.5, 0), 'left_leg': (2.75, 14.5, 0)}
    return MB.Mob('lone_druid', 'loneDruid', piv, cubes, pal, scale=(1.35, 1.35, 1.35), hitbox=(1.2, 2.7))


def urso_espiritual():
    """O urso do Lone Druid: enorme, com runas verdes acesas no pelo e placas de casca nos ombros."""
    face = (["............", "..RR....RR..", "............", "..GG....GG..", "..GK....KG..", "............", ".....RR.....", "............", "............"],
            {'G': ('emerald', 5), 'K': ('black', 0), 'R': ('emerald', 3)})
    runas = (["......................", "....R......RRR........", "...R.R....R...R...R...", "..R...R...R.R.R..R.R..", "...R.R....R...R...R...", "....R......RRR........", "....R.................", "......................"],
             {'R': ('emerald', 4)})
    parts = [CK.Part('body', (0, 6, 0)), CK.Part('head', (0, 4, -12), kind='head'), CK.Part('cauda', (0, 2, 12), (0.6, 0, 0), kind='tail'),
             CK.Part('perna_fd', (-5.5, 11, -8), kind='leg', phase=0.0), CK.Part('perna_fe', (5.5, 11, -8), kind='leg', phase=math.pi),
             CK.Part('perna_td', (-5, 11, 8), kind='leg', phase=math.pi), CK.Part('perna_te', (5, 11, 8), kind='leg', phase=0.0)]
    cubes = [
        C('body', 'tronco', (-7, -6, -11), (14, 13, 22), 'pelo', face={'east': runas, 'west': runas}),
        C('body', 'corcova', (-6, -9, -10), (12, 4, 10), 'pelo'),
        C('body', 'casca_dir', (-8.5, -8, -10), (3, 6, 7), 'casca'),
        C('body', 'casca_esq', (5.5, -8, -10), (3, 6, 7), 'casca'),
        C('body', 'galho_dir', (-8, -12, -7), (2, 5, 2), 'casca'),
        C('body', 'galho_esq', (6, -13, -7), (2, 6, 2), 'casca'),
        C('body', 'folhas_dir', (-9, -10, -9), (3, 2, 5), 'folha'),
        C('body', 'folhas_esq', (6, -10, -9), (3, 2, 5), 'folha'),
        C('head', 'cabeca', (-6, -6, -8), (12, 9, 9), 'pelo', face={'south': face}),
        C('head', 'focinho', (-3, -1.5, -12), (6, 4, 5), 'claro'),
        C('head', 'nariz', (-1.5, -2, -12.5), (3, 2, 1), 'black'),
        C('head', 'mandibula', (-2.5, 2.5, -11), (5, 1, 4), 'claro'),
        C('head', 'presa_dir', (-2.5, 2, -11.75), (1, 2, 1), 'bone'),
        C('head', 'presa_esq', (1.5, 2, -11.75), (1, 2, 1), 'bone'),
        C('head', 'orelha_dir', (-6.5, -9, -3), (3, 4, 2), 'pelo'),
        C('head', 'orelha_esq', (3.5, -9, -3), (3, 4, 2), 'pelo'),
        C('cauda', 'rabo', (-1.5, -1, 0), (3, 4, 3), 'pelo'),
    ]
    for p in ('fd', 'fe', 'td', 'te'):
        cubes += [C('perna_' + p, 'coxa_' + p, (-3.5, -3, -3.5), (7, 9, 7), 'pelo'), C('perna_' + p, 'pata_' + p, (-3, 6, -3), (6, 5, 6), 'pelo'),
                  C('perna_' + p, 'pe_' + p, (-3.5, 11, -4.5), (7, 2, 8), 'claro')]
        cubes += [C('perna_' + p, f'garra_{k}_{p}', (x, 11.75, -5.75), (1, 1, 2), 'bone') for k, x in enumerate((-3, -0.5, 2))]
    pal = [dict(pelo='ursopelo', claro='ursoclaro', casca='swampwood', folha='leaves')]
    return CK.Bicho('urso_espiritual', 'ursoEspiritual', parts, cubes, pal, scale=(1.45, 1.45, 1.45), hitbox=(2.0, 2.1))


def invocador():
    """Mago vaidoso de cabelo comprido: casaca branca e roxa com filetes de ouro, gola enorme e capa. As tres orbes sao desenhadas pelo jogo."""
    face = (["........", "........", ".DD..DD.", ".WE..EW.", "........", "...SS...", "..DDDD..", "........"],
            {'D': ('hair', 0), 'W': ('eye', 4), 'E': ('eye', 1), 'S': ('skin', 1)})
    frente = (["OOO......OOO", "RROO....OORR", "RRROO..OORRR", ".RRROOOORRR.", "..RRROORRR..", "...RROORR...", "....ROOR....", "....ROOR...."],
              {'O': ('ouro', 3), 'R': ('roxo', 3)})
    aba = (["O..ROOR..O", "O..ROOR..O", "O..ROOR..O", "O..RR.R..O", "O..R..R..O", "O..R..R..O", "OO.R..R.OO", ".OOR..ROO."], {'O': ('ouro', 3), 'R': ('roxo', 3)})
    cubes = [
        C('body', 'peito', (-5.5, 0, -3), (11, 8, 6), 'branco', face={'south': frente}),
        C('body', 'cintura', (-4.5, 8, -2.5), (9, 3, 5), 'roxo'),
        C('body', 'cinto', (-5, 10, -3), (10, 2, 6), 'ouro'),
        C('body', 'fivela', (-1.5, 9.5, -3.75), (3, 3, 1), 'gema'),
        C('body', 'casaca', (-5.5, 12, -3.5), (11, 5, 7), 'branco', face={'south': aba}),
        C('body', 'aba_dir', (-5.75, 16, -3.75), (4, 6, 1), 'branco', pose=(0, 0, 0, -0.06, 0, 0)),
        C('body', 'aba_esq', (1.75, 16, -3.75), (4, 6, 1), 'branco', pose=(0, 0, 0, -0.06, 0, 0)),
        C('body', 'aba_dir_ouro', (-5.75, 21.5, -4), (4, 1, 1), 'ouro', pose=(0, 0, 0, -0.06, 0, 0)),
        C('body', 'aba_esq_ouro', (1.75, 21.5, -4), (4, 1, 1), 'ouro', pose=(0, 0, 0, -0.06, 0, 0)),
        C('body', 'capa_costas', (-7, 0.5, 3.25), (14, 22, 1), 'capa', pose=(0, 0, 0, 0.10, 0, 0)),
        C('body', 'capa_ombros', (-7.5, -1, -2.5), (15, 3, 6), 'capa'),
        C('body', 'gola_tras', (-7, -9, 3), (14, 10, 1), 'capa', pose=(0, 0, 0, -0.30, 0, 0)),
        C('body', 'gola_tras_ouro', (-7.5, -10, 2.9), (15, 1, 1), 'ouro', pose=(0, 0, 0, -0.30, 0, 0)),
        C('body', 'gola_dir', (-7.5, -7, -2), (1, 8, 6), 'capa', pose=(0, 0, 0, 0, 0, -0.30)),
        C('body', 'gola_esq', (6.5, -7, -2), (1, 8, 6), 'capa', pose=(0, 0, 0, 0, 0, 0.30)),
        C('body', 'broche', (-1.5, -0.75, -3.75), (3, 3, 1), 'ouro'),
        C('body', 'broche_gema', (-0.5, 0.25, -4.25), (1, 1, 1), 'gema'),
        C('head', 'cabeca', (-4, -8, -4), (8, 8, 8), 'skin', face={'south': face}),
        C('head', 'nariz', (-0.5, -4.25, -5), (1, 2, 1), 'skin'),
        C('head', 'cabelo_topo', (-4.5, -9.5, -4.25), (9, 3, 9), 'hair'),
        C('head', 'topete_1', (-3.5, -11.5, -5), (4, 3, 5), 'hair', pose=(0, 0, 0, 0, 0, -0.12)),
        C('head', 'topete_2', (0, -11, -4.5), (4, 2, 5), 'hair', pose=(0, 0, 0, 0, 0, 0.14)),
        C('head', 'cabelo_dir', (-5, -8, -2.5), (1, 12, 6), 'hair', pose=(0, 0, 0, 0, 0, 0.05)),
        C('head', 'cabelo_esq', (4, -8, -2.5), (1, 12, 6), 'hair', pose=(0, 0, 0, 0, 0, -0.05)),
        C('head', 'mecha_dir', (-4.75, -8, -4.75), (1, 9, 2), 'hair'),
        C('head', 'mecha_esq', (3.75, -8, -4.75), (1, 9, 2), 'hair'),
        C('head', 'cabelo_tras', (-4.5, -8, 2.5), (9, 6, 2), 'hair', pose=(0, 0, 0, 0.08, 0, 0)),
        C('head', 'cavanhaque', (-1, 0, -4.25), (2, 2, 1), 'hair'),
        C('head', 'tiara', (-4.75, -7, -4.75), (9, 1, 1), 'ouro'),
        C('head', 'tiara_gema', (-1, -7.75, -5.25), (2, 2, 1), 'gema'),
        C('head', 'orelha_dir', (-6, -5.5, -1), (2, 3, 1), 'skin', pose=(0, 0, 0, 0, 0.3, 0)),
        C('head', 'orelha_esq', (4, -5.5, -1), (2, 3, 1), 'skin', pose=(0, 0, 0, 0, -0.3, 0)),
        C('right_arm', 'ombreira', (-5, -3.5, -3.5), (6, 4, 7), 'roxo'),
        C('right_arm', 'ombreira_ouro', (-5.25, 0, -3.75), (6, 1, 7), 'ouro'),
        C('right_arm', 'ombreira_ponta', (-6.5, -5, -1), (3, 3, 2), 'ouro', pose=(0, 0, 0, 0, 0, 0.35)),
        C('right_arm', 'manga', (-3.5, 1, -2.25), (4, 5, 4), 'branco'),
        C('right_arm', 'manga_boca', (-4.25, 6, -3), (5, 4, 6), 'roxo'),
        C('right_arm', 'punho', (-4.5, 9, -3.25), (5, 1, 6), 'ouro'),
        C('right_arm', 'mao', (-3.25, 10, -1.75), (3, 4, 3), 'luva'),
        C('right_leg', 'coxa', (-2.5, 0, -2.5), (5, 6, 5), 'roxo'),
        C('right_leg', 'bota', (-2.75, 5.5, -2.75), (5, 7, 5), 'luva'),
        C('right_leg', 'bota_ouro', (-3, 5, -3), (5, 1, 6), 'ouro'),
        C('right_leg', 'bota_bico', (-2.5, 10, -4.5), (4, 2, 2), 'luva'),
    ]
    cubes += [MB.mirrored(c, 'left_arm') for c in cubes if c.part == 'right_arm']
    cubes += [MB.mirrored(c, 'left_leg') for c in cubes if c.part == 'right_leg']
    for c in cubes:
        if c.part in ('left_arm', 'left_leg'):
            c.name += '_e'
    pal = [dict(skin='invpele', hair='invcabelo', branco='invbranco', roxo='invroxo', capa='invcapa', ouro='gold', gema='orbewex', luva='leather', eye='orbequas')]
    piv = {'head': (0, -1, 0), 'body': (0, -0.5, 0), 'right_arm': (-7, 2.5, 0), 'left_arm': (7, 2.5, 0),
           'right_leg': (-2.75, 11.5, 0), 'left_leg': (2.75, 11.5, 0)}
    return MB.Mob('invocador', 'invocador', piv, cubes, pal, scale=(1.4, 1.4, 1.4), hitbox=(1.1, 2.9))


from covil import guardiao_caverna

BOSSES = [pudge, axe, mirana, felino, lone_druid, urso_espiritual, lich, invocador, guardiao_caverna]      # o felino so existe embaixo da Mirana

# id: (pt, en, descricao, drops [(item, min, max)])
FICHAS = {
    'pudge': ('Pudge', 'Pudge', 'O açougueiro do primeiro portão. Puxa a presa com um gancho.',
              [('povosdomundo:carta_pudge', 1, 1), ('povosdomundo:elo_maldito', 2, 3), ('minecraft:rotten_flesh', 6, 12), ('minecraft:chain', 2, 5), ('minecraft:diamond', 3, 6)]),
    'axe': ('Axe', 'Axe', 'O guerreiro do segundo portão. Quanto mais apanha, mais gira.',
            [('povosdomundo:carta_axe', 1, 1), ('povosdomundo:lasca_rubra', 2, 3), ('minecraft:iron_block', 2, 4), ('minecraft:cooked_beef', 6, 12), ('minecraft:diamond', 4, 7)]),
    'mirana': ('Mirana', 'Mirana', 'A arqueira da lua. Quanto mais longe a flecha voa, mais dói.',
               [('povosdomundo:carta_mirana', 1, 1), ('povosdomundo:fragmento_lunar', 2, 3), ('minecraft:arrow', 16, 32), ('minecraft:amethyst_shard', 6, 12), ('minecraft:diamond', 4, 8)]),
    'lone_druid': ('Lone Druid', 'Lone Druid', 'Nunca lutou sozinho. O urso é tão velho quanto ele, e tem menos paciência.',
                   [('povosdomundo:carta_lone_druid', 1, 1), ('povosdomundo:garra_ancestral', 2, 3), ('minecraft:honey_bottle', 4, 8), ('minecraft:emerald', 8, 16), ('minecraft:diamond', 5, 8)]),
    'lich': ('Lich', 'Lich', 'O senhor do último portão. Quem ouve o gelo estalar já está preso nele.',
             [('povosdomundo:carta_lich', 1, 1), ('povosdomundo:coracao_gelido', 2, 3), ('minecraft:blue_ice', 8, 16), ('minecraft:netherite_ingot', 1, 2), ('minecraft:diamond', 8, 12), ('povosdomundo:testemunho_lich', 1, 1)]),
    'invocador': ('Invoker', 'Invoker', 'Três orbes, dez magias e nenhum amigo. Olhe a cor das orbes antes de ele levantar as mãos.',
                  [('povosdomundo:carta_invocador', 1, 1), ('povosdomundo:orbe_quas', 1, 1), ('povosdomundo:orbe_wex', 1, 1), ('povosdomundo:orbe_exort', 1, 1),
                   ('minecraft:nether_star', 1, 1), ('minecraft:netherite_ingot', 3, 5), ('minecraft:experience_bottle', 16, 32)]),
    'guardiao_caverna': ('Guardião da Caverna', 'Cave Guardian', 'Mora no fundo do mundo e não fica morto. Volta depois de um tempo, mais forte.',
                         [('povosdomundo:aegis', 1, 1), ('minecraft:magma_block', 6, 12), ('minecraft:diamond', 4, 8), ('minecraft:netherite_scrap', 1, 2), ('minecraft:experience_bottle', 8, 16)]),
}
