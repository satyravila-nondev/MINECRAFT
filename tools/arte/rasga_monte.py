"""
Rasga-Monte, a fera do contrato: um gigante faminto da serra. Caveira de carneiro com um chifre quebrado, costelas de fora,
juba de pelo seco (e o que pega fogo), lajes de pedra cravadas nas costas e bracos ate o chao com garras de lasca.
Na cintura, uma corda com o que sobrou dos rebanhos.
"""
import mobs as MB

C = MB.C


def _tufos(part, nome, pontos, z=0.0, rx=0.0, grosso=2):
    """Mechas soltas, cada uma de um tamanho: a beira do pelo nunca fica reta. pontos: (x, y, largura, comprimento)."""
    return [C(part, f'{nome}_{i}', (-w / 2, 0, -grosso / 2), (w, a, grosso), 'pelo', pose=(x, y, z, rx, 0, 0)) for i, (x, y, w, a) in enumerate(pontos)]


def rasga_monte():
    orbita = (["..........", "..........", "BBBB..BBBB", "BEEB..BEEB", "BBBB..BBBB", ".BB....BB.", "..........", ".........."], {'B': ('breu', 0), 'E': ('flame', 2), 'R': ('breu', 1)})
    costelas = (["......LL......", ".LLLL.DD.LLLL.", ".DDDDDLLDDDDD.", "..LLLLDDLLLL..", ".DDDDDLLDDDDD.", ".LLLLLDDLLLLL.", ".DDDDDLLDDDDD.", "..LLLLDDLLLL..", "..DDDD..DDDD..", "...LLL..LLL...", "...DDD..DDD..."],
                {'L': ('mortopalido', 4), 'D': ('mortopalido', 0)})
    fundo = (["..DDDDDD..", ".D......D.", "...DDDD...", "..D....D..", "....DD...."], {'D': ('mortopalido', 0)})
    dentes = (["B.BB.BB.B", "O.OO.OO.O", "O..O.O..O"], {'O': ('bone', 5), 'B': ('breu', 0)})
    cubes = [
        # tronco: bacia seca, cintura fina, caixa das costelas larga e corcova de pelo
        C('body', 'bacia', (-6, 4, -4), (12, 6, 9), 'pele'),
        C('body', 'cintura', (-4, -4, -3), (8, 9, 6), 'pele', face={'south': fundo}),
        C('body', 'peito', (-9, -16, -6), (18, 13, 11), 'pele', face={'south': costelas}),
        C('body', 'corcova', (-10, -21, -3), (20, 11, 12), 'pelo'),
        C('body', 'espinhaco', (-1, -10, 5), (2, 16, 2), 'bone'),
        C('body', 'pescoco', (-4, -18, -10), (8, 8, 8), 'pelo'),
        C('body', 'clavicula', (-8, -17, -7), (16, 2, 2), 'bone'),
        # lajes da serra cravadas nas costas
        C('body', 'laje_1', (-4, -12, -2), (8, 13, 3), 'pedra', pose=(-4, -18, 6, -.45, 0, 0)),
        C('body', 'laje_2', (-3, -16, -1), (6, 17, 3), 'pedra', pose=(3, -17, 7, -.7, 0, 0)),
        C('body', 'laje_3', (-4, -9, -1), (8, 10, 3), 'pedra', pose=(-1, -9, 9, -1.0, 0, 0)),
        C('body', 'laje_4', (-2, -10, -2), (4, 11, 3), 'pedra', pose=(-9, -18, 2, 0, 0, -.5)),
        C('body', 'laje_5', (-2, -7, -2), (4, 8, 3), 'pedra', pose=(9, -18, 3, 0, 0, .6)),
        # corda dos trofeus
        C('body', 'corda', (-7, 5, -5), (14, 2, 11), 'corda'),
        C('body', 'tanga', (-5, 6, -5), (10, 9, 1), 'pelo'),
        C('body', 'tanga_tras', (-6, 6, 5), (12, 11, 1), 'pelo'),
        C('body', 'trofeu_boi', (-2, 0, -2), (4, 5, 3), 'bone', pose=(-3.5, 7, -5.5, 0, 0, .15), face={'south': (["....", "B..B", "....", ".BB."], {'B': ('breu', 0)})}),
        C('body', 'trofeu_chifre', (-4, 0, -1), (8, 1, 1), 'chifre', pose=(-3.5, 7, -5.5, 0, 0, .15)),
        C('body', 'trofeu_ovelha', (-1.5, 0, -2), (3, 4, 3), 'bone', pose=(3.5, 7, -5.5, 0, 0, -.2), face={'south': (["...", "B.B", "..."], {'B': ('breu', 0)})}),
        C('body', 'sino', (-1, 0, -1), (3, 3, 3), 'sino', pose=(7, 7, -2, 0, 0, .2)),
        C('body', 'osso_pendurado', (-1, 0, -1), (1, 6, 1), 'bone', pose=(-7.5, 7, -1, 0, 0, -.15)),
        # cabeca: so osso
        C('head', 'cranio', (-5, -7, -7), (10, 8, 9), 'bone', face={'south': orbita}),
        C('head', 'sobrancelha', (-6, -6, -8), (12, 2, 3), 'bone'),
        C('head', 'focinho', (-3, -2, -15), (6, 5, 9), 'bone', face={'south': (["......", ".B..B.", ".BB.B.", "......"], {'B': ('breu', 0)}), 'east': dentes, 'west': dentes}),
        C('head', 'ponte', (-1, -3, -14), (2, 1, 8), 'bone'),
        C('head', 'goela', (-3, 1, -7), (6, 4, 7), 'carne'),
        C('head', 'queixo', (-3, 0, -13), (6, 2, 13), 'bone', pose=(0, 4, -1, .28, 0, 0)),
        C('head', 'nuca', (-5, -6, 1), (10, 11, 4), 'pelo'),
    ]
    cubes += [C('head', f'dente_baixo_{i}', (x, -2, z), (1, 2, 1), 'bone', pose=(0, 4, -1, .28, 0, 0)) for i, (x, z) in enumerate(((-3, -13), (-1, -13), (2, -13), (-3, -10), (2, -10), (-3, -7), (2, -7)))]
    # chifre inteiro: sai da testa, faz a volta por tras da orelha e a ponta vira para a frente
    chifre = [C('head', 'chifre_dir_1', (-6, -3, -3), (7, 6, 6), 'chifre', pose=(-4.5, -6, -3, 0, 0, .25)),
              C('head', 'chifre_dir_2', (-3, -3, -1), (5, 5, 8), 'chifre', pose=(-10, -7.5, -3, .35, 0, 0))]
    cubes += chifre + [MB.mirrored(c, 'head') for c in chifre]
    cubes += [C('head', 'chifre_dir_3', (-3, -1, -2), (5, 9, 5), 'chifre', pose=(-10.5, -10, 4, -.15, 0, 0)),
              C('head', 'chifre_dir_4', (-2, -2, -8), (4, 4, 9), 'chifre', pose=(-11, -1, 4, -.1, 0, 0)),
              C('head', 'chifre_dir_5', (-2, -5, -2), (3, 6, 3), 'chifre', pose=(-11, -1.5, -4, .45, 0, 0)),
              C('head', 'lasca_chifre', (-1, -1, 0), (3, 3, 3), 'bone', pose=(10, -8.5, 3.5, .35, 0, 0))]      # o outro quebrou aqui
    cubes += _tufos('head', 'barba', ((-2, 5, 2, 3), (0, 5.5, 2, 5), (2, 5, 2, 3)), z=-8, rx=.15)
    # juba: camadas de mechas no peito, nos ombros e nas costas
    cubes += _tufos('body', 'juba', ((-8.5, -15, 4, 12), (-5.5, -15, 3, 7), (-2.5, -16, 3, 4), (.5, -16, 3, 5), (3.5, -16, 3, 4), (6, -15, 3, 8), (9, -15, 3, 13)), z=-6.6, rx=-.08)
    cubes += _tufos('body', 'crina', ((-8, -12, 5, 12), (-3, -11, 4, 15), (2, -11, 5, 13), (7.5, -12, 4, 11)), z=8, rx=.12)
    cubes += [
        C('right_arm', 'ombro', (-8, -4, -5), (9, 10, 10), 'pelo'),
        C('right_arm', 'braco', (-6, 4, -3), (5, 13, 6), 'pele'),
        C('right_arm', 'cotovelo', (-6.5, 14, 0), (6, 4, 5), 'bone'),
        C('right_arm', 'antebraco', (-7, 16, -5), (7, 11, 8), 'pele'),
        C('right_arm', 'laje_braco', (-9, 14, -6), (3, 13, 9), 'pedra'),
        C('right_arm', 'laje_punho', (-3, 0, -2), (8, 6, 3), 'pedra', pose=(-4.5, 19, -6, .12, 0, 0)),
        C('right_arm', 'mao', (-8, 26, -6), (9, 4, 9), 'pedra'),
        C('right_leg', 'coxa', (-4, -3, -4), (8, 10, 8), 'pelo'),
        C('right_leg', 'canela', (-2.5, 6, -1), (5, 8, 5), 'pele'),
        C('right_leg', 'joelho', (-3, 4, -3), (6, 4, 3), 'bone'),
        C('right_leg', 'casco', (-3.5, 13, -5), (7, 3, 9), 'pedra'),
    ]
    cubes += _tufos('right_arm', 'franja', ((-6.5, 5, 3, 7), (-3.5, 5, 3, 9), (-1, 5, 2, 6)), z=-4, rx=-.05)
    cubes += _tufos('right_arm', 'franja_tras', ((-6, 5, 4, 10), (-2, 5, 4, 7)), z=4, rx=.08)
    cubes += _tufos('right_leg', 'franja_perna', ((-2.5, 6, 3, 5), (1.5, 6, 3, 4)), z=3.4, rx=.1)
    cubes += [C('right_arm', f'garra_{i}', (-1, 0, -1.5), (2, a, 3), 'lasca', pose=(-7 + i * 3.2, 28, -5, -.35, 0, 0)) for i, a in enumerate((6, 8, 7))]
    cubes += [C('right_arm', 'dedao', (-1, 0, -1), (2, 5, 2), 'lasca', pose=(1.5, 27, -4, 0, 0, -.35))]
    cubes += [MB.mirrored(c, 'left_arm') for c in cubes if c.part == 'right_arm']
    cubes += [MB.mirrored(c, 'left_leg') for c in cubes if c.part == 'right_leg']
    piv = {'head': (0, -18, -9), 'body': (0, 0, 0), 'right_arm': (-11, -14, -1), 'left_arm': (11, -14, -1), 'right_leg': (-5, 8, 1), 'left_leg': (5, 8, 1)}
    return MB.Mob('rasga_monte', 'rasgaMonte', piv, cubes, [dict(pele='mortopalido', pelo='lobobarro', pedra='serra', lasca='breu', bone='bone', chifre='cascobicho', corda='brownleather', sino='verdete', carne='tripa')],
                  scale=(1.0, 1.0, 1.0), hitbox=(1.5, 2.7), folha=256)
