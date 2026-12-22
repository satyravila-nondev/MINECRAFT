"""
Bosses da arena. Um por portao, na ordem do plano: Pudge, Axe, Mirana, Lone Druid e Lich.
Usam o RaceModel (humanoide), com as mesmas convencoes de mobs.py (y para baixo, chao em 24, frente em -z).
"""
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


BOSSES = [pudge, axe]

# id: (pt, en, descricao, drops [(item, min, max)])
FICHAS = {
    'pudge': ('Pudge', 'Pudge', 'O açougueiro do primeiro portão. Puxa a presa com um gancho.',
              [('povosdomundo:carta_pudge', 1, 1), ('povosdomundo:elo_maldito', 2, 3), ('minecraft:rotten_flesh', 6, 12), ('minecraft:chain', 2, 5), ('minecraft:diamond', 3, 6)]),
    'axe': ('Axe', 'Axe', 'O guerreiro do segundo portão. Quanto mais apanha, mais gira.',
            [('povosdomundo:carta_axe', 1, 1), ('povosdomundo:lasca_rubra', 2, 3), ('minecraft:iron_block', 2, 4), ('minecraft:cooked_beef', 6, 12), ('minecraft:diamond', 4, 7)]),
}
