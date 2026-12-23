"""
Montarias dos povos: lobo gigante (goblins), cervo real (elfos) e corcel ossudo (mortos-vivos).
O javali de guerra (orcs) continua em criaturas.py. Mesmas convencoes de criaturas.py.
A parte 'sela' (kind 'sela') so aparece quando a montaria esta selada; veja CreatureModel em Java.
Cada paleta e uma cor de pelagem: o filhote puxa a cor de um dos pais.
"""
import math

import criaturas as CK
from mobs import C

PI = math.pi
COURO = dict(couro='brownleather', cobre='copper')


def pernas(x, y, z_frente, z_tras):
    return [CK.Part('perna_fd', (-x, y, z_frente), kind='leg', phase=0.0), CK.Part('perna_fe', (x, y, z_frente), kind='leg', phase=PI),
            CK.Part('perna_td', (-x, y, z_tras), kind='leg', phase=PI), CK.Part('perna_te', (x, y, z_tras), kind='leg', phase=0.0)]


def sela(larg, topo, z, manta, altura=6):
    """Manta, assento, encosto e estribos. topo: y do dorso em relacao ao corpo."""
    m = larg / 2 + 0.5
    return [C('sela', 'manta', (-m, topo - 0.5, z - 1), (larg + 1, altura, 9), manta),
            C('sela', 'assento', (-3, topo - 2, z), (6, 2, 7), 'couro'),
            C('sela', 'encosto', (-3, topo - 4, z + 6), (6, 3, 1), 'couro'),
            C('sela', 'pomo', (-1, topo - 3.5, z - 0.5), (2, 2, 1), 'cobre'),
            C('sela', 'estribo_dir', (-m - 1, topo + 1, z + 2), (1, 6, 2), 'couro'),
            C('sela', 'estribo_esq', (m, topo + 1, z + 2), (1, 6, 2), 'couro'),
            C('sela', 'argola_dir', (-m - 1.5, topo + 7, z + 1.5), (2, 1, 3), 'cobre'),
            C('sela', 'argola_esq', (m - 0.5, topo + 7, z + 1.5), (2, 1, 3), 'cobre')]


def lobo_gigante():
    face = (["........", "........", ".AK..KA.", "........", "........", "........", "........"], {'A': ('flame', 2), 'K': ('black', 0)})
    nariz = ([".NN.", "....", "...."], {'N': ('black', 0)})
    parts = [CK.Part('body', (0, 10, 0)), CK.Part('sela', (0, 10, 0), kind='sela'), CK.Part('head', (0, 7, -10), kind='head'),
             CK.Part('cauda', (0, 7, 9), (0.9, 0, 0), kind='tail')] + pernas(3, 13, -6.5, 7)
    cubes = [
        C('body', 'tronco', (-4.5, -4, -4), (9, 8, 14), 'pelo'),
        C('body', 'peito', (-5.5, -5, -10), (11, 10, 8), 'pelo'),
        C('body', 'juba', (-6, -6.5, -11), (12, 7, 5), 'juba'),
        C('body', 'dorso', (-2, -6, -6), (4, 2, 15), 'juba'),
        C('body', 'barriga', (-3.5, 3.5, -4), (7, 1, 12), 'claro'),
        C('head', 'cranio', (-4, -5, -6), (8, 7, 7), 'pelo', face={'south': face}),
        C('head', 'focinho', (-2, -1, -11), (4, 3, 5), 'pelo', face={'south': nariz}),
        C('head', 'queixo', (-1.5, 2, -10), (3, 1, 4), 'claro'),
        C('head', 'presa_dir', (-1.75, 1.5, -10.75), (1, 2, 1), 'bone'),
        C('head', 'presa_esq', (0.75, 1.5, -10.75), (1, 2, 1), 'bone'),
        C('head', 'bochecha_dir', (-5, -2, -3), (2, 5, 3), 'juba'),
        C('head', 'bochecha_esq', (3, -2, -3), (2, 5, 3), 'juba'),
        C('head', 'presa_baixo_dir', (-2.25, -0.5, -9.5), (1, 3, 1), 'bone'),
        C('head', 'presa_baixo_esq', (1.25, 0.5, -9), (1, 2, 1), 'bone'),
        C('head', 'orelha_dir', (-4, -9, -2), (3, 4, 1), 'pelo'),
        C('head', 'orelha_esq', (1.5, -7, -2), (3, 2, 1), 'pelo'),
        C('head', 'orelha_esq_rasgo', (1.5, -8, -2), (1, 1, 1), 'pelo'),
        C('head', 'testa', (-4.5, -5.5, -6.5), (9, 2, 2), 'juba'),
        C('body', 'tufo_1', (-3, -8, -9), (2, 3, 2), 'juba', pose=(0, 0, 0, 0, 0, 0)),
        C('body', 'tufo_2', (0.5, -7.5, -7.5), (3, 2, 2), 'juba'),
        C('body', 'tufo_3', (-1, -7, 6), (2, 2, 3), 'juba'),
        C('body', 'costela_1', (-5, -2, 0), (10, 5, 1), 'pelo'), C('body', 'costela_2', (-5, -2, 2.5), (10, 5, 1), 'pelo'), C('body', 'costela_3', (-5, -1.5, 5), (10, 4, 1), 'pelo'),
        C('body', 'pelo_peito', (-3, 4.5, -9), (6, 3, 4), 'juba'),
        C('cauda', 'cauda_1', (-1.5, 0, -1.5), (3, 5, 3), 'pelo'),
        C('cauda', 'cauda_2', (-2, 4, -2), (4, 7, 4), 'juba'),
        C('cauda', 'cauda_3', (-1, 11, -1), (2, 2, 2), 'claro'),
    ] + sela(9, -4, -2, 'manta')
    for p in ('fd', 'fe', 'td', 'te'):
        q = 'perna_' + p
        cubes += [C(q, 'coxa_' + p, (-2, -3, -2.5), (4, 7, 5), 'pelo'), C(q, 'canela_' + p, (-1.5, 4, -1.5), (3, 6, 3), 'pelo'),
                  C(q, 'pata_' + p, (-2, 9, -3), (4, 2, 5), 'claro')]
    base = dict(COURO, manta='hoodgreen')
    pal = [dict(base, pelo='lobocinza', juba='breu', claro='beardgrey'), dict(base, pelo='breu', juba='black', claro='dsteel'),
           dict(base, pelo='lobobarro', juba='elfhairdark', claro='ursoclaro'), dict(base, pelo='elfhairsilver', juba='whitecloth', claro='white')]
    return CK.Bicho('lobo_gigante', 'loboGigante', parts, cubes, pal, scale=(1.25, 1.25, 1.25), hitbox=(1.4, 1.6))


def cervo_real():
    face = (["......", ".K..K.", "......", "......", "......"], {'K': ('black', 0)})
    nariz = (["....", "N..N", "...."], {'N': ('black', 0)})
    pintas = (["................", ".P...P....P.....", "...P....P....P..", "......P....P....", "..P.......P.....", "................", "................", "................"], {'P': ('white', 0)})
    parts = [CK.Part('body', (0, 9, 0)), CK.Part('sela', (0, 9, 0), kind='sela'), CK.Part('head', (0, 7, -7), kind='head'),
             CK.Part('cauda', (0, 6, 8), (0.5, 0, 0), kind='tail')] + pernas(2.75, 12, -5.5, 6)
    cubes = [
        C('body', 'tronco', (-4, -4, -8), (8, 8, 16), 'pelo', face={'east': pintas, 'west': pintas}),
        C('body', 'peito', (-4.5, -4.5, -8.5), (9, 8, 5), 'juba'),
        C('body', 'barriga', (-3, 3.5, -7), (6, 1, 14), 'claro'),
        C('head', 'pescoco', (-2.5, -9, -3), (5, 12, 5), 'pelo', pose=(0, 0, 0, 0.35, 0, 0)),
        C('head', 'colar', (-3.5, -3, -4), (7, 5, 6), 'juba', pose=(0, 0, 0, 0.35, 0, 0)),
        C('head', 'cranio', (-3, -14, -8), (6, 5, 7), 'pelo', face={'south': face}),
        C('head', 'focinho', (-2, -12.5, -12), (4, 3, 4), 'claro', face={'south': nariz}),
        C('head', 'orelha_dir', (-6, -14, -2.5), (3, 2, 1), 'pelo'),
        C('head', 'orelha_esq', (3, -14, -2.5), (3, 2, 1), 'pelo'),
        C('head', 'tiara', (-3.25, -14.25, -6.5), (6, 1, 1), 'ouro'),
        C('cauda', 'rabo', (-1.5, 0, -1), (3, 4, 2), 'claro'),
    ]
    cubes += [C('head', 'barba', (-1.5, -9.5, -9), (3, 4, 3), 'juba'), C('body', 'juba_baixo', (-3, 3, -9), (6, 4, 4), 'juba'),
              C('body', 'corcova', (-3, -6, -7), (6, 2, 6), 'juba'), C('head', 'sobrancelha', (-3.5, -14.5, -8.5), (7, 1, 2), 'pelo'),
              C('head', 'musgo_1', (-7, -21, -4), (2, 2, 2), 'musgo'), C('head', 'musgo_2', (4.5, -19, -4), (3, 1, 2), 'musgo'), C('head', 'musgo_fio', (-6.5, -19, -3), (1, 5, 1), 'musgo')]
    for lado, s in (('dir', -1), ('esq', 1)):      # galhada em leque, com ramos para a frente
        esp = s > 0
        cubes += [C('head', 'galho_1_' + lado, (-0.5, -8, -0.5), (1, 8, 1), 'chifre', pose=(s * 1.75, -13.5, -3, 0, 0, s * 0.6), mirror=esp),
                  C('head', 'galho_2_' + lado, (-0.5, -8, -0.5), (1, 8, 1), 'chifre', pose=(s * 6, -20, -3, 0, 0, s * 0.05), mirror=esp),
                  C('head', 'ramo_1_' + lado, (-0.5, -4, -0.5), (1, 4, 1), 'chifre', pose=(s * 3.75, -16.5, -3, 0.9, 0, 0), mirror=esp),
                  C('head', 'ramo_2_' + lado, (-0.5, -5, -0.5), (1, 5, 1), 'chifre', pose=(s * 6, -20, -3, 0.8, 0, 0), mirror=esp),
                  C('head', 'ramo_3_' + lado, (-0.5, -5, -0.5), (1, 5, 1), 'chifre', pose=(s * 6.2, -24, -3, 0, 0, s * 0.8), mirror=esp),
                  C('head', 'ramo_4_' + lado, (-0.5, -4, -0.5), (1, 4, 1), 'chifre', pose=(s * 6, -22.5, -3, 0, 0, -s * 0.6), mirror=esp)]
    cubes = [c for c in cubes if c.name not in ('ramo_3_esq', 'ramo_2_esq', 'orelha_esq', 'tiara')]      # o lado esquerdo ja brigou muito
    cubes.append(C('head', 'orelha_esq', (3, -13.5, -2.5), (2, 1, 1), 'pelo'))
    cubes += sela(8, -4, -3, 'manta', 5)
    for p in ('fd', 'fe', 'td', 'te'):
        q = 'perna_' + p
        cubes += [C(q, 'coxa_' + p, (-1.5, -2, -2), (3, 6, 4), 'pelo'), C(q, 'canela_' + p, (-1, 4, -1), (2, 7, 2), 'claro'),
                  C(q, 'casco_' + p, (-1.5, 10, -1.5), (3, 2, 3), 'black')]
    base = dict(COURO, manta='hoodgreen', ouro='gold', chifre='bone', musgo='leaves')
    pal = [dict(base, pelo='cervomato', juba='ursopelo', claro='ursoclaro'), dict(base, pelo='elfhair', juba='whitecloth', claro='candle', chifre='ursoclaro'),
           dict(base, pelo='ursopelo', juba='breu', claro='mortopalido')]
    return CK.Bicho('cervo_real', 'cervoReal', parts, cubes, pal, scale=(1.3, 1.3, 1.3), hitbox=(1.3, 1.7))


def corcel_ossudo():
    face = ([".......", "KK...KK", "KA...AK", ".K...K.", "......."], {'K': ('black', 0), 'A': ('alma', 4)})
    dentes = (["....", ".KK.", "KWKW"], {'K': ('black', 0), 'W': ('white', 0)})
    parts = [CK.Part('body', (0, 9, 0)), CK.Part('sela', (0, 9, 0), kind='sela'), CK.Part('head', (0, 6, -8), kind='head'),
             CK.Part('cauda', (0, 5, 9), (0.45, 0, 0), kind='tail')] + pernas(3, 12, -6.5, 7)
    cubes = [
        C('body', 'espinha', (-1, -4, -9), (2, 2, 19), 'osso'),
        C('body', 'nucleo', (-2, -2, -6), (4, 5, 8), 'fogo'),
        C('body', 'ombros', (-3.5, -4, -8.5), (7, 5, 4), 'osso'),
        C('body', 'bacia', (-3.5, -4, 5), (7, 4, 4), 'osso'),
        C('body', 'esterno', (-1, 3.5, -8), (2, 1, 11), 'osso'),
        C('body', 'trapo_dir', (-4.5, -4.5, 4.5), (1, 8, 5), 'mortalha'),
        C('body', 'trapo_esq', (3.5, -4.5, 4.5), (1, 8, 5), 'mortalha'),
        C('head', 'pescoco', (-1.5, -9, -2), (3, 11, 3), 'osso', pose=(0, 0, 0, 0.5, 0, 0)),
        C('head', 'cranio', (-3.5, -13, -9), (7, 5, 7), 'osso', face={'south': face}),
        C('head', 'focinho', (-2, -11.5, -15), (4, 3, 6), 'osso', face={'south': dentes}),
        C('head', 'mandibula_osso', (-1.5, -8.25, -14), (3, 1, 8), 'osso'),
        C('head', 'orelha_dir', (-3, -15, -4), (1, 3, 1), 'osso'),
        C('head', 'orelha_esq', (2, -15, -4), (1, 3, 1), 'osso'),
        C('head', 'crina_1', (-0.5, -16, -7), (1, 4, 6), 'fogo'),
        C('head', 'crina_2', (-0.5, -11, 1.5), (1, 11, 4), 'fogo', pose=(0, 0, 0, 0.5, 0, 0)),
        C('cauda', 'cauda_1', (-1, 0, -1), (2, 6, 2), 'osso'),
        C('cauda', 'cauda_2', (-1.5, 5, -1.5), (3, 8, 3), 'fogo'),
    ]
    for k, z in enumerate((-3.5, -0.5, 2.5)):      # costelas
        for lado, x in (('dir', -4), ('esq', 3)):
            cubes.append(C('body', f'costela_{k}_{lado}', (x, -3, z), (1, 7, 1), 'osso'))
        cubes += [C('body', f'costela_{k}_cima', (-3.5, -3.5, z), (7, 1, 1), 'osso'), C('body', f'costela_{k}_baixo', (-3.5, 3, z), (7, 1, 1), 'osso')]
    cubes = [c for c in cubes if c.name not in ('costela_1_esq', 'orelha_esq')]
    cubes += [C('body', 'costela_partida', (3, -3, -0.5), (1, 3, 1), 'osso'), C('body', 'trapo_peito', (-2.5, 1, -9.5), (5, 6, 1), 'mortalha'),
              C('head', 'trapo_pescoco', (-2, -5, -3.5), (4, 3, 6), 'mortalha', pose=(0, 0, 0, 0.5, 0, 0)), C('body', 'flecha', (-0.5, -9, 3), (1, 6, 1), 'couro', pose=(0, 0, 0, 0, 0, 0.5)),
              C('body', 'vertebra_1', (-0.5, -6, -5.5), (1, 2, 1), 'osso'), C('body', 'vertebra_2', (-0.5, -5.5, 6), (1, 2, 1), 'osso'), C('body', 'vertebra_3', (-0.5, -5.5, 8), (1, 2, 1), 'osso')]
    cubes += sela(8, -4, -3, 'mortalha', 5)
    for p in ('fd', 'fe', 'td', 'te'):
        q = 'perna_' + p
        cubes += [C(q, 'coxa_' + p, (-1.5, -2, -1.5), (3, 6, 3), 'osso'), C(q, 'canela_' + p, (-1, 4, -1), (2, 6, 2), 'osso'),
                  C(q, 'casco_' + p, (-1.5, 10, -1.5), (3, 2, 3), 'breu')]
    pal = [dict(COURO, osso='bone', fogo='alma', mortalha='mortalha', breu='breu', brilho='alma'), dict(COURO, osso='breu', fogo='alma', mortalha='redcloth', breu='black', brilho='alma'),
           dict(COURO, osso='mortopalido', fogo='prisma', mortalha='mortalha', breu='breu', brilho='orbewex')]
    return CK.Bicho('corcel_ossudo', 'corcelOssudo', parts, cubes, pal, scale=(1.25, 1.25, 1.25), hitbox=(1.4, 1.6))


def crocodilo_gigante():
    """O crocodilo do pantano, bem maior: placas no dorso, cicatrizes e sela baixa."""
    base = CK.crocodilo()
    cubes = [c for c in base.cubes if c.name != 'escamas']
    for i, z in enumerate((-8, -4.5, 4.5, 7)):      # placas do dorso; o meio fica livre para a sela
        cubes += [C('body', f'placa_{i}_dir', (-3, -5, z), (2, 2, 3), 'ridge'), C('body', f'placa_{i}_esq', (1, -5, z), (2, 2, 3), 'ridge')]
    cubes += [C('body', 'papo', (-4, -1, -10), (8, 3, 3), 'belly'),
              C('head', 'crista_dir', (-3, -5, -1), (1, 2, 3), 'ridge'), C('head', 'crista_esq', (2, -5, -1), (1, 2, 3), 'ridge'),
              C('head', 'narina', (-1.5, -3, -14), (3, 1, 2), 'ridge'),
              C('cauda', 'crista_cauda_1', (-0.5, -4, 1), (1, 2, 7), 'ridge'), C('cauda', 'crista_cauda_2', (-0.5, -3.5, 9), (1, 2, 6), 'ridge'), C('cauda', 'crista_cauda_3', (-0.5, -3, 16), (1, 2, 5), 'ridge')]
    cubes += [C('head', 'dente_torto_1', (-4, -1, -11), (1, 2, 1), 'bone'), C('head', 'dente_torto_2', (3, -1, -8.5), (1, 3, 1), 'bone'), C('head', 'dente_torto_3', (2.5, -1, -12), (1, 2, 1), 'bone'),
              C('body', 'craca_1', (-5, -2, 6), (1, 2, 2), 'bone'), C('body', 'craca_2', (4, -3, -7), (1, 2, 2), 'bone'), C('body', 'alga', (4.5, -2, 4), (1, 5, 3), 'leaves')]
    cubes += [C('sela', 'manta', (-5, -3.5, -2), (10, 4, 7), 'manta'), C('sela', 'assento', (-3, -5, -1.5), (6, 2, 6), 'couro'),
              C('sela', 'encosto', (-3, -7, 3.5), (6, 3, 1), 'couro'), C('sela', 'pomo', (-1, -6.5, -2), (2, 2, 1), 'cobre'),
              C('sela', 'bolsa_dir', (-6.5, -2, 1), (2, 4, 4), 'couro'), C('sela', 'bolsa_esq', (4.5, -2, 1), (2, 4, 4), 'couro')]
    base2 = dict(COURO, manta='lizardcrest', eyes='flame')
    pal = [dict(base2, skin='crocolodo', ridge='courobrejo', belly='lizardsand'), dict(base2, skin='swampwood', ridge='lizardbrown', belly='bone'),
           dict(base2, skin='lizardsand', ridge='lizardbrown', belly='whitecloth', manta='bluecloth'), dict(base2, skin='whitecloth', ridge='elfhairsilver', belly='white', eyes='redcloth')]
    return CK.Bicho('crocodilo_gigante', 'crocodiloGigante', list(base.parts.values()) + [CK.Part('sela', (0, 19, 0), kind='sela')], cubes, pal,
                       scale=(1.8, 1.8, 1.8), hitbox=(1.9, 1.1))


def dragonete():
    """Dragao pequeno das minas: asas de couro, chifres de cristal e barriga clara."""
    face = (["......", ".EK.KE", "......", "......"], {'E': ('flame', 2), 'K': ('black', 0)})
    nariz = (["N..N", "....", "...."], {'N': ('black', 0)})
    parts = [CK.Part('body', (0, 12, 0)), CK.Part('sela', (0, 12, 0), kind='sela'), CK.Part('head', (0, 10, -7), kind='head'),
             CK.Part('cauda', (0, 11, 7), kind='tail'),
             CK.Part('asa_dir', (-3.5, 9, -4), kind='asa'), CK.Part('asa_esq', (3.5, 9, -4), kind='asa')] + pernas(3, 15, -5, 5.5)
    cubes = [
        C('body', 'tronco', (-4, -4, -7), (8, 8, 14), 'pele', pattern='scales'),
        C('body', 'peito', (-4.5, -3.5, -8), (9, 8, 5), 'pele', pattern='scales'),
        C('body', 'barriga', (-3, 3.5, -7.5), (6, 1, 14), 'claro'),
        C('head', 'pescoco', (-2, -8, -2.5), (4, 11, 4), 'pele', pose=(0, 0, 0, 0.45, 0, 0), pattern='scales'),
        C('head', 'garganta', (-1.5, -7, -3), (3, 9, 1), 'claro', pose=(0, 0, 0, 0.45, 0, 0)),
        C('head', 'cranio', (-3, -12, -9), (6, 5, 7), 'pele', face={'south': face}, pattern='scales'),
        C('head', 'focinho', (-2, -10.5, -13), (4, 3, 4), 'pele', face={'south': nariz}, pattern='scales'),
        C('head', 'queixo', (-1.5, -7.75, -12), (3, 1, 6), 'claro'),
        C('head', 'chifre_dir', (-0.5, -0.5, 0), (1, 1, 6), 'cristal', pose=(-2, -11.5, -3, 0.4, 0, 0)),
        C('head', 'chifre_esq', (-0.5, -0.5, 0), (1, 1, 3), 'cristal', pose=(2, -11.5, -3, 0.4, 0, 0)),
        C('head', 'sobrolho', (-3.5, -12.5, -9.5), (7, 2, 3), 'pele', pattern='scales'),
        C('head', 'dente_1', (-2.25, -8, -12.5), (1, 2, 1), 'bone'), C('head', 'dente_2', (1.25, -8.5, -11), (1, 3, 1), 'bone'), C('head', 'dente_3', (-2.25, -8.5, -10), (1, 2, 1), 'bone'),
        C('head', 'espinho_queixo', (-0.5, -7, -11), (1, 2, 2), 'cristal'),
        C('head', 'crista_1', (-0.5, -8, 1.5), (1, 3, 2), 'asa', pose=(0, 0, 0, 0.45, 0, 0)), C('head', 'crista_2', (-0.5, -3, 1.5), (1, 2, 2), 'asa', pose=(0, 0, 0, 0.45, 0, 0)),
        C('body', 'calombo_1', (-5, -3, 2), (1, 3, 4), 'pele', pattern='scales'), C('body', 'calombo_2', (4, -1, -1), (1, 3, 3), 'pele', pattern='scales'),
        C('head', 'bigorna', (-1, -13, -12), (2, 2, 2), 'cristal'),
        C('head', 'orelha_dir', (-6, -11, -3), (3, 3, 1), 'asa'), C('head', 'orelha_esq', (3, -11, -3), (3, 3, 1), 'asa'),
        C('cauda', 'cauda_1', (-2.5, -2, 0), (5, 4, 7), 'pele', pattern='scales'),
        C('cauda', 'cauda_2', (-1.5, -1.5, 7), (3, 3, 7), 'pele', pattern='scales'),
        C('cauda', 'cauda_3', (-1, -1, 14), (2, 2, 6), 'pele', pattern='scales'),
        C('cauda', 'ponta', (-3, -0.5, 18), (6, 1, 5), 'asa'),
    ]
    for i, z in enumerate((-7, 4)):
        cubes.append(C('body', f'espinho_{i}', (-0.5, -6, z), (1, 2, 2), 'cristal'))
    for i, z in enumerate((2, 6, 10)):
        cubes.append(C('cauda', f'espinho_c{i}', (-0.5, -3.5 + i * 0.5, z), (1, 2, 2), 'cristal'))
    for lado, s in (('dir', -1), ('esq', 1)):      # braco, dedos e tres panos de couro
        q, m = 'asa_' + lado, s > 0
        x = (lambda a, w: a if s > 0 else -a - w)
        cubes += [C(q, 'braco_' + lado, (x(0, 11), -1, -1), (11, 2, 2), 'pele', mirror=m), C(q, 'antebraco_' + lado, (x(11, 9), -0.5, -1), (9, 1, 1), 'pele', mirror=m),
                  C(q, 'garra_' + lado, (x(10, 1), -1, -3), (1, 1, 2), 'cristal', mirror=m),
                  C(q, 'pano_1_' + lado, (x(1, 7), 0, 0), (7, 1, 11), 'asa', mirror=m, pattern='membrana'), C(q, 'pano_2_' + lado, (x(8, 6), 0, 0), (6, 1, 13), 'asa', mirror=m, pattern='membrana'),
                  C(q, 'pano_3_' + lado, (x(14, 6), 0, 0), (6, 1, 9), 'asa', mirror=m, pattern='membrana')]
    cubes += sela(8, -4, -3, 'manta', 5)
    for p in ('fd', 'fe', 'td', 'te'):
        q = 'perna_' + p
        cubes += [C(q, 'coxa_' + p, (-2, -2, -2), (4, 6, 4), 'pele', pattern='scales'), C(q, 'canela_' + p, (-1.5, 4, -1), (3, 4, 3), 'pele', pattern='scales'),
                  C(q, 'pata_' + p, (-2, 7, -3), (4, 2, 5), 'claro')]
    base = dict(COURO, manta='bluecloth', cristal='amethyst')
    pal = [dict(base, pele='dragbarro', claro='lizardsand', asa='couroasa', brilho='flame'), dict(base, pele='dragardosia', claro='mortopalido', asa='couroazul', manta='redcloth', cristal='bone', brilho='rune'),
           dict(base, pele='dragmusgo', claro='bone', asa='courobrejo', manta='redcloth', cristal='gold', brilho='straw'), dict(base, pele='dragbreu', claro='mortoroxo', asa='courobreu', brilho='orbewex'),]
    return CK.Bicho('dragonete', 'dragonete', parts, cubes, pal, scale=(1.35, 1.35, 1.35), hitbox=(1.5, 1.7))


MONTARIAS = [lobo_gigante, cervo_real, corcel_ossudo, crocodilo_gigante, dragonete]
