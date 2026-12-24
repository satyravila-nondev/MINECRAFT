"""
Bichos de terra firme da v0.60.0: tucano, mico, jararaca, suricato, urubu, calango, tsuru, caracol e ourico. So os modelos;
nascimento, despojos e textos ficam em bichos.py, que importa este arquivo depois de definir as pecas comuns.
"""
import criaturas as CK
from bichos import C, _ave, _junta, _oito, _patas

OLHO = (["....", ".B..", "...."], {'B': ('breu', 0)})


def tucano():
    """Bico quase do tamanho do corpo. Cores: o toco e o de bico verde."""
    olho = (["....", ".BL.", ".LL."], {'B': ('breu', 0), 'L': ('jakbrasa', 3)})
    extra = [C('head', 'bico_cima', (-1, -1.8, -8.8), (2, 2, 6), 'bicao'), C('head', 'bico_ponta', (-1, -1.4, -9.8), (2, 2, 1), 'ponta'), C('bico', 'bico_baixo', (-.5, .1, -5.4), (1, 1, 5), 'bicao'),
             C('cauda', 'leque', (-1.5, 0, 0), (3, 1, 6), 'juba'), C('cauda', 'coberta', (-1, .6, 0), (2, 1, 3), 'rubro')]
    pal = [dict(pelo='breu', claro='candle', mane='breu', juba='breu', bico='couroazul', bicao='jakbrasa', ponta='breu', rubro='rubra'),
           dict(pelo='breu', claro='gold', mane='breu', juba='couroazul', bico='couroazul', bicao='goblinpaint', ponta='rubra', rubro='rubra')]
    return _ave('tucano', (4, 5, 7), (4, 4, 4), (5, 7), None, 3, {'west': olho, 'east': olho}, pal, .75, (.4, .55), extra)


def urubu():
    """Preto, de cabeca pelada e asa comprida com a ponta clara. Cores: cabeca preta e cabeca vermelha."""
    extra = [C('head', 'nuca', (-1, -1, 0), (2, 3, 3), 'mane'), C('head', 'gola', (-2, .2, 1), (4, 3, 2), 'pelo'), C('head', 'bico_cima', (-.5, -1.2, -5.6), (1, 1, 3), 'bico'), C('head', 'gancho', (-.5, -.6, -6), (1, 2, 1), 'bico'),
             C('bico', 'bico_baixo', (-.5, -.2, -2), (1, 1, 2), 'bico'), C('cauda', 'leque', (-2, 0, 0), (4, 1, 4), 'juba')]
    pal = [dict(pelo='breu', claro='courobreu', mane='lobocinza', juba='breu', fur='beardgrey', bico='cascobicho'), dict(pelo='breu', claro='ursopelo', mane='rubra', juba='ursopelo', fur='beardgrey', bico='bone')]
    return _ave('urubu', (5, 5, 9), (3, 3, 4), (6, 7), (8, 6), 4, {'west': OLHO, 'east': OLHO}, pal, .95, (.6, .75), extra)


def tsuru():
    """Branco de pescoco preto e coroa vermelha, em pernas de vara. O pescoco dobra na base e na nuca. A segunda cor e o novo, ainda pardo."""
    pal = [dict(pelo='whitecloth', claro='whitecloth', mane='whitecloth', juba='whitecloth', fur='breu', bico='verdete', pescoco='breu', coroa='rubra'),
           dict(pelo='whitecloth', claro='candle', mane='ursoclaro', juba='ursoclaro', fur='lobobarro', bico='verdete', pescoco='ursoclaro', coroa='ursopelo')]
    b = _ave('tsuru', (4, 5, 9), (3, 3, 4), (6, 7), (7, 6), 9, {'west': OLHO, 'east': OLHO}, pal, .85, (.6, 1.4))
    partes, cubos = [], []
    for p in b.parts.values():
        partes.append(_junta('bico', (0, 0, -2.8), 'cabeca') if p.name == 'bico' else p)
        if p.name == 'head':
            partes.append(_junta('cabeca', (0, -8, 0), 'head'))
    for c in b.cubes:
        if c.part == 'head':
            c.part = 'cabeca'
        cubos.append(c)
    cubos += [C('head', 'pescoco_1', (-1, -5, -1), (2, 7, 2), 'claro'), C('head', 'pescoco_2', (-1, -9, -1), (2, 4, 2), 'pescoco'), C('cabeca', 'coroa', (-1, -2.6, -2.4), (2, 1, 3), 'coroa'),
              C('cabeca', 'bico_cima', (-.5, -1, -7.4), (1, 1, 5), 'bico'), C('bico', 'bico_baixo', (-.5, -.1, -4.2), (1, 1, 4), 'bico'), C('cauda', 'leque', (-1.5, 0, 0), (3, 1, 3), 'juba'), C('cauda', 'penacho', (-2, .8, -1), (4, 2, 5), 'fur')]
    return CK.Bicho('tsuru', 'tsuru', partes, cubos, pal, scale=(.85,) * 3, hitbox=(.6, 1.4))


def mico():
    """Juba dourada em volta da cara escura e um rabo mais comprido que o corpo. A segunda cor e o sagui de tufo branco."""
    cara = (["B.B", "...", ".N."], {'B': ('breu', 0), 'N': ('breu', 1)})
    parts = [_junta('body', (0, 18.5, 3)), _junta('frente', (0, 0, -3), 'body'), _junta('head', (0, -1.6, -3.6), 'frente'), _junta('orelha_e', (-3, -1.6, -1), 'head'), _junta('orelha_d', (3, -1.6, -1), 'head'),
             _junta('cauda', (0, -1, 1.8), 'body'), _junta('cauda_2', (0, 0, 4.6), 'cauda'), _junta('cauda_3', (0, 0, 4.6), 'cauda_2'), _junta('cauda_4', (0, 0, 3.6), 'cauda_3')] + _patas((1.6, 1.5, -2.6), (1.6, 20, 3.4), 3, 'frente')
    cubes = [C('frente', 'peito', (-2, -2, -4), (4, 4, 5), 'pelo'), C('body', 'garupa', (-2, -1.8, -3), (4, 4, 5), 'pelo'), C('frente', 'barriga', (-1.5, 1.3, -3.6), (3, 1, 5), 'cara'),
             C('head', 'cabeca', (-2, -3, -3), (4, 4, 4), 'pelo'), C('head', 'juba', (-3, -4, -2.2), (6, 6, 3), 'juba'), C('head', 'cara', (-1.5, -2.4, -3.8), (3, 3, 1), 'cara', face={'south': cara}),
             C('orelha_e', 'tufo', (-1, -1.4, -.5), (1, 3, 2), 'tufo'), C('orelha_d', 'tufo', (0, -1.4, -.5), (1, 3, 2), 'tufo'),
             C('cauda', 'rabo_1', (-.5, -.5, 0), (1, 1, 5), 'pelo'), C('cauda_2', 'rabo_2', (-.5, -.5, 0), (1, 1, 5), 'pelo'), C('cauda_3', 'rabo_3', (-.5, -.5, 0), (1, 1, 4), 'juba'), C('cauda_4', 'rabo_4', (-1, -1, 0), (2, 2, 3), 'juba')]
    for p in ('fe', 'fd', 'te', 'td'):
        cubes += [C('perna_' + p, 'perna', (-.5, -1, -.5) if p[0] == 'f' else (-1, -1, -1), (1, 4, 1) if p[0] == 'f' else (2, 3, 2), 'pelo'), C('pe_' + p, 'mao', (-.5, 0, -1.6), (1, 1, 2), 'cara')]
        if p[0] == 't':
            cubes.append(C('perna_' + p, 'canela', (-.5, 2, -.5), (1, 1, 1), 'pelo'))
    pal = [dict(pelo='jakbrasa', juba='gold', cara='lobobarro', tufo='gold'), dict(pelo='beardgrey', juba='lobocinza', cara='ursoclaro', tufo='whitecloth')]
    return CK.Bicho('mico', 'mico', parts, cubes, pal, scale=(.8,) * 3, hitbox=(.5, .6))


def jararaca():
    """Oito gomos em corrente, cabeca de flecha e o desenho em V no dorso. Quem a enrola e o PassosBicho."""
    olho = (["....", ".E..", "...."], {'E': ('amberglass', 4)})
    larguras = (2, 3, 3, 3, 3, 2, 1)
    parts = [_junta('body', (0, 23, -11)), _junta('head', (0, 0, .4), 'body'), _junta('queixo', (0, .2, -.4), 'head'), _junta('lingua', (0, .2, -3.6), 'head')]
    cubes = [C('head', 'cabeca', (-1.5, -1.2, -3), (3, 2, 3), 'pelo', face={'west': olho, 'east': olho}), C('head', 'focinho', (-1, -.9, -4.4), (2, 1, 2), 'pelo'), C('head', 'marca', (-1, -1.5, -2.4), (2, 1, 2), 'marca'),
             C('queixo', 'queixo', (-1, 0, -3.6), (2, 1, 4), 'claro'), C('queixo', 'presa_e', (-.9, -.6, -3.4), (1, 1, 1), 'claro'), C('lingua', 'lingua', (-.5, -.5, -2.4), (1, 1, 3), 'lingua')]
    pai = 'body'
    for i, l in enumerate(larguras):
        nome = 'body' if i == 0 else f'gomo_{i}'
        if i:
            parts.append(_junta(nome, (0, 0, 4), pai))
        a = min(l, 2)
        cubes += [C(nome, 'corpo', (-l / 2, 1 - a, -.3), (l, a, 5), 'pelo')]
        if l > 1:
            cubes += [C(nome, 'marca_1', (-l / 2 - .15, .8 - a, .2), (2 if l > 2 else 1, 1, 2), 'marca'), C(nome, 'marca_2', (l / 2 + .15 - (2 if l > 2 else 1), .8 - a, 2.2), (2 if l > 2 else 1, 1, 2), 'marca')]
        pai = nome
    pal = [dict(pelo='lobobarro', marca='breu', claro='ursoclaro', lingua='rubra'), dict(pelo='courobrejo', marca='dragbreu', claro='podre', lingua='rubra')]
    return CK.Bicho('jararaca', 'jararaca', parts, cubes, pal, scale=(.85,) * 3, hitbox=(.8, .35))


def suricato():
    """Comprido e fino, de olheira preta. De vigia, o corpo inteiro se ergue nas patas de tras."""
    olho = (["....", ".BB.", ".B.."], {'B': ('breu', 0)})
    parts = [_junta('body', (0, 19.5, 3)), _junta('frente', (0, 0, -3), 'body'), _junta('head', (0, -.8, -4), 'frente'), _junta('focinho', (0, 0, -2.6), 'head'), _junta('orelha_e', (-1.5, -1.4, -.6), 'head'), _junta('orelha_d', (1.5, -1.4, -.6), 'head'),
             _junta('cauda', (0, -.6, 1.6), 'body'), _junta('cauda_2', (0, 0, 4.6), 'cauda'), _junta('cauda_3', (0, 0, 3.6), 'cauda_2')] + _patas((1.4, 1.5, -3), (1.5, 21, 3.2), 2, 'frente')
    cubes = [C('frente', 'peito', (-2, -1.8, -4.6), (4, 4, 5), 'pelo'), C('body', 'garupa', (-2.5, -2, -3), (5, 4, 5), 'pelo'), C('frente', 'barriga', (-1.5, 1.4, -4.2), (3, 1, 5), 'claro'), C('body', 'barriga_2', (-2, 1.2, -2.6), (4, 1, 4), 'claro'),
             C('frente', 'listra_1', (-1.5, -2.2, -2), (3, 1, 1), 'sombra'), C('body', 'listra_2', (-2, -2.4, -2), (4, 1, 1), 'sombra'), C('body', 'listra_3', (-2, -2.4, .2), (4, 1, 1), 'sombra'),
             C('head', 'cabeca', (-2, -2.4, -2.8), (4, 4, 4), 'pelo', face={'west': olho, 'east': olho}), C('focinho', 'focinho', (-1, -.6, -2), (2, 2, 2), 'claro', face={'south': (["NN", ".."], {'N': ('breu', 0)})}),
             C('orelha_e', 'orelha', (-1, -.6, -.5), (1, 2, 1), 'sombra'), C('orelha_d', 'orelha', (0, -.6, -.5), (1, 2, 1), 'sombra'),
             C('cauda', 'rabo_1', (-1, -1, 0), (2, 2, 5), 'pelo'), C('cauda_2', 'rabo_2', (-.5, -.5, 0), (1, 1, 4), 'pelo'), C('cauda_3', 'rabo_3', (-.5, -.5, 0), (1, 1, 3), 'sombra')]
    for p in ('fe', 'fd', 'te', 'td'):
        cubes += [C('perna_' + p, 'perna', (-.5, -1, -.5) if p[0] == 'f' else (-1, -1, -1.2), (1, 3, 1) if p[0] == 'f' else (2, 3, 2), 'pelo'), C('pe_' + p, 'pata', (-.5, 0, -1.5) if p[0] == 'f' else (-1, 0, -2.4), (1, 1, 2) if p[0] == 'f' else (2, 1, 3), 'claro')]
    pal = [dict(pelo='ursoclaro', claro='candle', sombra='lobobarro'), dict(pelo='lizardsand', claro='candle', sombra='ursopelo')]
    return CK.Bicho('suricato', 'suricato', parts, cubes, pal, scale=(.8,) * 3, hitbox=(.45, .6))


def calango():
    """Baixo, de pernas abertas e rabo comprido. As pernas tem joelho e o corpo faz um S para andar."""
    olho = (["....", ".B..", "...."], {'B': ('breu', 0)})
    parts = [_junta('body', (0, 21.6, 0)), _junta('frente', (0, 0, -1.6), 'body'), _junta('tras', (0, 0, 1.6), 'body'), _junta('head', (0, -.3, -3), 'frente'), _junta('papo', (0, .8, -1), 'head'),
             _junta('cauda', (0, 0, 3), 'tras'), _junta('cauda_2', (0, 0, 4.6), 'cauda'), _junta('cauda_3', (0, 0, 4.6), 'cauda_2')]
    cubes = [C('body', 'meio', (-2, -1.4, -2), (4, 3, 4), 'pelo'), C('frente', 'ombro', (-2, -1.2, -3), (4, 3, 3), 'pelo'), C('tras', 'quadril', (-1.5, -1.2, 0), (3, 3, 4), 'pelo'), C('body', 'ventre', (-1, 1.1, -4), (2, 1, 8), 'claro'),
             C('body', 'listra', (-.5, -1.7, -2), (1, 1, 4), 'listra'), C('frente', 'listra_f', (-.5, -1.5, -3), (1, 1, 3), 'listra'), C('tras', 'listra_t', (-.5, -1.5, 0), (1, 1, 4), 'listra'),
             C('head', 'cabeca', (-1.5, -1.4, -3), (3, 2, 4), 'cabeca', face={'west': olho, 'east': olho}), C('head', 'focinho', (-1, -1, -4.4), (2, 2, 2), 'cabeca'), C('papo', 'papo', (-1, -.6, -1.6), (2, 1, 3), 'claro'),
             C('cauda', 'rabo_1', (-1, -1, 0), (2, 2, 5), 'rabo'), C('cauda_2', 'rabo_2', (-.5, -.5, 0), (1, 1, 5), 'rabo'), C('cauda_3', 'rabo_3', (-.5, -.5, 0), (1, 1, 6), 'rabo')]
    p, c = _oito([('fe', (-1.8, 22, -3.4)), ('fd', (1.8, 22, -3.4)), ('te', (-1.4, 22, 3.6)), ('td', (1.4, 22, 3.6))], 3, 3, 'cabeca', 'claro')
    for cubo in c:
        if cubo.name == 'coxa':
            cubo.origin, cubo.size = (-.5, -.5, -3), (1, 1, 3)
    pal = [dict(pelo='lizardbrown', cabeca='musgo', listra='cloth', claro='lizardsand', rabo='leaves'), dict(pelo='ferrugem', cabeca='rubra', listra='ursoclaro', claro='dwarfskin', rabo='dragbarro')]
    return CK.Bicho('calango', 'calango', parts + p, cubes + c, pal, scale=(.8,) * 3, hitbox=(.5, .3))


def caracol():
    """Lesma mole, casco em espiral e tres cogumelos que cresceram em cima. Assustado, some para dentro do casco."""
    volta = (["CCCC.", "C..C.", "C.CC.", "C....", ".CCCC"], {'C': ('breu', 3)})
    parts = [_junta('body', (0, 23, 0)), _junta('frente', (0, -.4, -5), 'body'), _junta('haste_e', (-1.2, -2.6, -2), 'frente'), _junta('haste_d', (1.2, -2.6, -2), 'frente'), _junta('cauda', (0, 0, 5), 'body'),
             _junta('casco', (0, 22, 1)), _junta('cogu_1', (.8, -9, -.6), 'casco'), _junta('cogu_2', (-2, -8, 2), 'casco'), _junta('cogu_3', (2, -7.4, 3), 'casco')]
    cubes = [C('body', 'sola', (-2.5, -1, -5), (5, 2, 10), 'pele'), C('frente', 'pescoco', (-2, -2.6, -3), (4, 4, 4), 'pele'), C('frente', 'boca', (-1, -.4, -3.6), (2, 1, 1), 'claro'), C('cauda', 'cauda', (-1.5, 0, -.4), (3, 1, 4), 'pele'),
             C('casco', 'concha', (-3, -9, -4), (6, 9, 9), 'casca', face={'west': volta, 'east': volta}), C('casco', 'concha_x', (-3.5, -8, -3), (7, 7, 7), 'casca', face={'west': volta, 'east': volta}), C('casco', 'miolo', (-4, -6, -1), (8, 3, 3), 'claro')]
    for n in 'ed':
        cubes += [C('haste_' + n, 'haste', (-.5, -4, -.5), (1, 4, 1), 'pele'), C('haste_' + n, 'olho', (-.7, -5, -.7), (1, 1, 1), 'olho')]
    for n, h, l in ((1, 4, 5), (2, 3, 4), (3, 2, 3)):
        cubes += [C(f'cogu_{n}', 'pe', (-.5, -h, -.5), (1, h + 1, 1), 'talo'), C(f'cogu_{n}', 'chapeu', (-l / 2, -h - 1.6, -l / 2), (l, 2, l), 'chapeu'), C(f'cogu_{n}', 'pinta', (-l / 2 + .6, -h - 2, -.6), (1, 1, 1), 'pinta')]
    pal = [dict(casca='couropedra', pele='ursoclaro', claro='candle', olho='breu', chapeu='rubra', talo='candle', pinta='bone'), dict(casca='mortoroxo', pele='mortopalido', claro='candle', olho='breu', chapeu='ursopelo', talo='candle', pinta='ursoclaro')]
    return CK.Bicho('caracol', 'caracol', parts, cubes, pal, scale=(.9,) * 3, hitbox=(.7, .8))


def ourico():
    """Focinho comprido e o lombo todo em pe. Assustado, vira uma bola so de espinho, que e uma parte a mais do modelo."""
    olho = (["...", ".B.", "..."], {'B': ('breu', 0)})
    parts = [_junta('body', (0, 20.4, 0)), _junta('head', (0, .4, -3.6), 'body'), _junta('focinho', (0, .4, -2.4), 'head'), _junta('orelha_e', (-1.6, -1.4, -.8), 'head'), _junta('orelha_d', (1.6, -1.4, -.8), 'head'), _junta('bola', (0, 20, 0))] + _patas((1.8, 21.6, -2.4), (1.8, 21.6, 2.6), 1.4)
    cubes = [C('body', 'corpo', (-2.5, -2, -4), (5, 4, 8), 'claro'), C('body', 'lombo', (-3.5, -4, -3), (7, 5, 7), 'espinho'), C('body', 'lombo_alto', (-2.5, -4.8, -2.4), (5, 1, 6), 'espinho'),
             C('head', 'cabeca', (-2, -1.8, -2.4), (4, 3, 3), 'claro', face={'west': olho, 'east': olho}), C('focinho', 'focinho', (-1, -.8, -2), (2, 2, 2), 'cara', face={'south': (["NN", ".."], {'N': ('breu', 0)})}),
             C('orelha_e', 'orelha', (-.6, -1.2, -.5), (1, 2, 1), 'cara'), C('orelha_d', 'orelha', (-.4, -1.2, -.5), (1, 2, 1), 'cara'),
             C('bola', 'bola', (-3, -3, -3), (6, 6, 6), 'espinho'), C('bola', 'bola_x', (-4, -2, -2), (8, 4, 4), 'espinho'), C('bola', 'bola_y', (-2, -4, -2), (4, 8, 4), 'espinho'), C('bola', 'bola_z', (-2, -2, -4), (4, 4, 8), 'espinho')]
    for i, x in enumerate((-3.2, -1, 1, 3.2)):      # fileiras desencontradas de espinhos
        for k in range(4):
            z = -2.6 + 2 * k + (i % 2) * .8
            cubes.append(C('body', f'esp_{i}{k}', (x - .5, -6 if abs(x) < 2 else -5, z - .5), (1, 2, 1), 'ponta', pose=(0, 0, 0, -.35, 0, 0)))
    for k, (a, b) in enumerate(((-2.6, -2.4), (1.6, -2.6), (-.5, -.5), (-2.4, 1.6), (1.4, 1.5))):      # cinco por lado, mais fundos perto da borda porque a bola e redonda
        meio = k == 2
        for s, n in ((-1, 'a'), (1, 'b')):
            d = (3.6 if meio else 2.6) if s > 0 else (-5.6 if meio else -4.6)
            cubes += [C('bola', f'px{n}{k}', (d, a, b), (2, 1, 1), 'ponta'), C('bola', f'py{n}{k}', (b, d, a), (1, 2, 1), 'ponta'), C('bola', f'pz{n}{k}', (a, b, d), (1, 1, 2), 'ponta')]
    for p in ('fe', 'fd', 'te', 'td'):
        cubes += [C('perna_' + p, 'perna', (-.5, -1, -.5), (1, 2, 1), 'cara'), C('pe_' + p, 'pata', (-.5, 0, -1.4), (1, 1, 2), 'cara')]
    pal = [dict(claro='ursoclaro', cara='lobobarro', espinho='lobobarro', ponta='bone'), dict(claro='candle', cara='ursoclaro', espinho='ferrugem', ponta='candle')]
    return CK.Bicho('ourico', 'ourico', parts, cubes, pal, scale=(.75,) * 3, hitbox=(.5, .45))


TODOS = [tucano, mico, jararaca, suricato, urubu, calango, tsuru, caracol, ourico]
