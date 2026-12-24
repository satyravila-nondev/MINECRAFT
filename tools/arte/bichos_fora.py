"""
Bichos do Nether e do End da v0.62.0: besouro de brasa, verme de ossos e mariposa do End. So os modelos; nascimento, despojos
e textos ficam em bichos.py, que importa este arquivo depois de definir as pecas comuns.
"""
import criaturas as CK
from bichos import C, _junta, _oito


def besouro_brasa():
    """Casca de basalto por fora, brasa por dentro. As duas capas das costas abrem e mostram a barriga acesa."""
    olho = (["...", ".F.", "..."], {'F': ('flame', 2)})
    parts = [_junta('body', (0, 20, 0)), _junta('head', (0, -.6, -4), 'body')]
    cubes = [C('body', 'torax', (-3.5, -3, -4), (7, 4, 4), 'casca'), C('body', 'brasa', (-3, -2.4, -.2), (6, 3, 7), 'fogo'), C('body', 'ventre', (-3, .4, -3.6), (6, 1, 10), 'sombra'), C('body', 'escudo', (-1.5, -3.6, -2.4), (3, 1, 3), 'casca'),
             C('head', 'cabeca', (-2.5, -1.8, -3), (5, 3, 3), 'casca', face={'west': olho, 'east': olho}), C('head', 'chifre_base', (-1, -2.8, -3.2), (2, 2, 2), 'casca'), C('head', 'chifre', (-.5, -5, -.5), (1, 5, 1), 'ponta', pose=(0, -2, -2.6, .75, 0, 0)),
             C('head', 'garfo_e', (-.5, -2, -.5), (1, 2, 1), 'ponta', pose=(-.4, -5.4, -5.8, 0, 0, -.6)), C('head', 'garfo_d', (-.5, -2, -.5), (1, 2, 1), 'ponta', pose=(.4, -5.4, -5.8, 0, 0, .6))]
    for s in (-1, 1):
        n = 'ed'[s > 0]
        parts += [_junta('capa_' + n, (s * .1, -2.8, 0), 'body'), _junta('asa_' + n, (s * 1, -2.6, .6), 'body'), _junta('mand_' + n, (s * 1.2, .8, -2.8), 'head'), _junta('ant_' + n, (s * 1.8, -1.4, -2.6), 'head'), _junta(f'ant_{n}2', (0, 0, -3), 'ant_' + n)]
        cubes += [C('capa_' + n, 'capa', (-4 if s < 0 else 0, -1, 0), (4, 3, 8), 'casca'), C('capa_' + n, 'sulco_1', (-1.8 if s < 0 else .8, -1.4, .8), (1, 1, 6), 'sombra'), C('capa_' + n, 'sulco_2', (-3.6 if s < 0 else 2.6, -1.4, 1.6), (1, 1, 5), 'sombra'),
                  C('asa_' + n, 'asa', (-8 if s < 0 else 0, -.5, -1), (8, 1, 4), 'membrana'), C('mand_' + n, 'mand', (-.5, -.5, -2.4), (1, 1, 3), 'ponta'),
                  C('ant_' + n, 'ant', (-.5, -.5, -3), (1, 1, 3), 'sombra'), C(f'ant_{n}2', 'ant_2', (-.5, -.5, -2), (1, 1, 2), 'fogo')]
    p, c = _oito([(f'{lado}{i}', (s * 3, 20.6, z)) for i, z in enumerate((-2.8, .2, 3.2)) for lado, s in (('e', -1), ('d', 1))], 4, 5, 'casca', 'sombra')
    for cubo in c:
        if cubo.name == 'coxa':
            cubo.origin, cubo.size = (-.5, -.5, -4), (1, 1, 4)
    pal = [dict(casca='breu', sombra='couraca', ponta='couropedra', fogo='orbeexort', membrana='jakbrasa'), dict(casca='rubra', sombra='breu', ponta='bone', fogo='flame', membrana='jakbrasa')]
    return CK.Bicho('besouro_brasa', 'besouroBrasa', parts + p, cubes + c, pal, scale=(.85,) * 3, hitbox=(.75, .55))


def verme_ossos():
    """Sete vertebras presas por fogo de alma, com costelas que servem de pata, e um cranio de duas garras."""
    olho = (["BBB.", "BAB.", "BBB."], {'A': ('alma', 4), 'B': ('breu', 1)})
    parts = [_junta('body', (0, 21, -10)), _junta('head', (0, -.2, .2), 'body'), _junta('queixo', (0, 1, -1), 'head')]
    cubes = [C('head', 'cranio', (-2.5, -2.8, -4), (5, 4, 4), 'osso', face={'west': olho, 'east': olho}), C('head', 'testa', (-2, -3.4, -3), (4, 1, 3), 'osso'), C('head', 'focinho', (-1.5, -1.4, -5.4), (3, 2, 2), 'osso'), C('head', 'dentes', (-1.5, .8, -5), (3, 1, 3), 'dente'),
             C('queixo', 'queixo', (-2, .2, -3.6), (4, 1, 4), 'osso'), C('queixo', 'dentes_2', (-1.5, -.6, -3.4), (3, 1, 1), 'dente')]
    for s in (-1, 1):
        n = 'ed'[s > 0]
        parts.append(_junta('garra_' + n, (s * 2.4, .6, -3), 'head'))
        cubes += [C('garra_' + n, 'garra', (-.5, -.5, -3), (1, 1, 3), 'osso'), C('garra_' + n, 'gancho', (-.5 if s < 0 else -1.5, -.5, -4), (2, 1, 1), 'dente')]
    pai = 'body'
    for i, (l, a) in enumerate(((4, 4), (4, 4), (4, 4), (4, 3), (3, 3), (3, 2), (2, 2))):
        nome = 'body' if i == 0 else f'gomo_{i}'
        if i:
            parts.append(_junta(nome, (0, 0, 3.6), pai))
            pai = nome
        cubes += [C(nome, 'vertebra', (-l / 2, 2.6 - a, .4), (l, a, 2), 'osso'), C(nome, 'alma', (-1, .2 if a > 2 else .6, 2.2), (2, 2 if a > 2 else 1, 2), 'fogo')]
        if i < 6:
            cubes.append(C(nome, 'espinho', (-.5, .8 - a, .8), (1, 2, 1), 'dente', pose=(0, 0, 0, -.3, 0, 0)))
            for s in (-1, 1):
                n = 'ed'[s > 0]
                parts.append(_junta(f'costela_{n}{i}', (s * l / 2, 1, 1.2), nome))
                cubes.append(C(f'costela_{n}{i}', 'costela', (-3 if s < 0 else 0, -.5, -.5), (3 if i < 4 else 2, 1, 1), 'dente'))
        else:
            cubes.append(C(nome, 'ponta', (-.5, 1.2, 2.4), (1, 1, 4), 'dente'))
    pal = [dict(osso='bone', dente='candle', fogo='alma'), dict(osso='couraca', dente='bone', fogo='alma')]
    return CK.Bicho('verme_ossos', 'vermeOssos', parts, cubes, pal, scale=(.95,) * 3, hitbox=(.85, .55))


def mariposa():
    """Corpo felpudo e quatro asas largas com um olho aceso em cada, que aparece dos dois lados; as de tras terminam em fita."""
    parts = [_junta('body', (0, 20.7, 0)), _junta('head', (0, -.3, -2.8), 'body'), _junta('cauda', (0, 0, 1.2), 'body')]
    cubes = [C('body', 'torax', (-1.5, -1.5, -2.5), (3, 3, 4), 'claro'), C('body', 'gola', (-2, -1.9, -3), (4, 3, 2), 'claro'), C('cauda', 'barriga', (-1.5, -1, 0), (3, 2, 4), 'pelo'), C('cauda', 'faixa', (-1.5, -1.3, 1.4), (3, 1, 1), 'claro'), C('cauda', 'fim', (-1, -.8, 4), (2, 1, 2), 'pelo'),
             C('head', 'cabeca', (-1.5, -1.2, -1.8), (3, 2, 2), 'claro'), C('head', 'olho_e', (-2, -1, -1.6), (1, 1, 1), 'olho'), C('head', 'olho_d', (1, -1, -1.6), (1, 1, 1), 'olho')]
    for s in (-1, 1):
        n = 'ed'[s > 0]
        lado = lambda x, w: -x - w if s < 0 else x                        # espelha: x e a distancia do corpo
        parts += [_junta('ant_' + n, (s * .6, -1.2, -1.6), 'head'), _junta('asa_' + n, (s * 1.2, -1.4, -1.6), 'body'), _junta('ponta_' + n, (s * 7, 0, 0), 'asa_' + n), _junta('tras_' + n, (s * 1.2, -1, .8), 'body'), _junta('fita_' + n, (s * 4.5, 0, 4.6), 'tras_' + n), _junta('perna_' + n, (s * 1, 1.2, 0), 'body')]
        cubes += [C('ant_' + n, 'ant', (-.5, -.5, -4), (1, 1, 4), 'pelo'), C('ant_' + n, 'pente', (lado(-.5, 2), -.4, -3.4), (2, 1, 2), 'claro'),
                  C('asa_' + n, 'asa', (lado(0, 7), -.5, -3), (7, 1, 6), 'juba'), C('asa_' + n, 'nervo', (lado(0, 7), -.8, -3.4), (7, 1, 1), 'pelo'), C('asa_' + n, 'olho_aceso', (lado(3, 3), -.95, -1.2), (3, 2, 3), 'fogo'), C('asa_' + n, 'pupila', (lado(4, 1), -1.2, -.2), (1, 1, 1), 'olho'),
                  C('ponta_' + n, 'ponta', (lado(0, 4), -.5, -3.4), (4, 1, 5), 'juba'), C('ponta_' + n, 'beira', (lado(3, 2), -.7, -3), (2, 1, 3), 'pelo'),
                  C('tras_' + n, 'asa_2', (lado(0, 6), -.5, -1), (6, 1, 6), 'pelo'), C('tras_' + n, 'olho_aceso', (lado(2.4, 2), -.95, 1.4), (2, 2, 2), 'fogo'), C('fita_' + n, 'fita', (-1, -.5, 0), (2, 1, 4), 'juba'), C('fita_' + n, 'fita_2', (-.5, -.4, 4), (1, 1, 2), 'claro')]
        for i, z in enumerate((-1.8, -.4, 1)):
            cubes.append(C('perna_' + n, f'perna_{i}', (-.5, 0, z), (1, 2, 1), 'olho'))
    pal = [dict(pelo='lichroxo', claro='luarlista', juba='invroxo', olho='breu', fogo='prisma'), dict(pelo='jakgelo', claro='exilclaro', juba='lichmanto', olho='breu', fogo='orbequas')]
    return CK.Bicho('mariposa', 'mariposa', parts, cubes, pal, scale=(.9,) * 3, hitbox=(.7, .45))


TODOS = [besouro_brasa, verme_ossos, mariposa]
