"""
Fim da historia: Altar dos Povos, orbes, Testemunho do Lich e os textos do Invoker. Chamado por gerar_arte.py.

O modelo do Invoker fica em bosses.py e o cajado dele em armas.py.
"""
import json
import os

import numpy as np

from rustico import envelhecer

from forja import ASSETS, DATA, gravar, rgb, salvar

ID = 'povosdomundo:altar_povos'
POVOS = ('7BC043', 'D9803A', '3FB8A0', 'D0484A', '9A6CE0', 'B06030', '58A8A8', '6C88F0')          # uma cor por Emblema
QUAS, WEX, EXORT = [('1C5CA8', '3A8EDC', '74C4F8', 'BCEBFF', 'FFFFFF'), ('5A1C96', '8C3CD0', 'BC74F4', 'E2B8FF', 'FFFFFF'), ('B03A08', 'E86A14', 'FFA638', 'FFDC80', 'FFFFF0')]
TEXTOS = {
    'pt_br': {
        'block.povosdomundo.altar_povos': 'Altar dos Povos',
        'tooltip.povosdomundo.altar_povos': 'Com o Testemunho do Lich na mão e os 8 Emblemas na mochila, chama o Invoker.',
        'altar.povosdomundo.testemunho': 'O altar espera uma testemunha. Vença o Lich e traga o que ele contar.',
        'altar.povosdomundo.faltam': 'Falta trazer: %s',
        'altar.povosdomundo.overworld': 'Ele não ouve daqui. Leve o altar para o mundo dos povos.',
        'altar.povosdomundo.ceu': 'O altar precisa de céu aberto em cima.',
        'altar.povosdomundo.pacifico': 'No modo Pacífico ele não vem.',
        'altar.povosdomundo.ocupado': 'Ele já foi chamado.',
        'altar.povosdomundo.comecou': 'Os oito Emblemas respondem. Afaste-se.',
        'altar.povosdomundo.chegou': 'O Invoker ouviu.',
        'orbe.povosdomundo.acesa': 'Orbe acesa:',
        'orbe.povosdomundo.quas': 'Quas (Muralha de Gelo)', 'orbe.povosdomundo.wex': 'Wex (Tornado)', 'orbe.povosdomundo.exort': 'Exort (Meteoro)',
        'historia.povosdomundo.lich': 'Lich:', 'historia.povosdomundo.invocador': 'Invoker:',
        'historia.povosdomundo.jakiro': 'Jakiro:',
        'historia.povosdomundo.jakiro.0': 'Acabou o frio... Acabou o calor, você quer dizer. Quieta. Alguém enfim chegou até nós.',
        'historia.povosdomundo.jakiro.1': 'Nós fomos deus de dois povos. Uma cabeça cuidava dos kobolds, a outra dos lizardfolk.',
        'historia.povosdomundo.jakiro.2': 'Um dia nos chamaram para atravessar um portal. Os outros foram para um lado e nós caímos aqui, sozinhos. Sem ninguém para nos lembrar, fomos enfraquecendo.',
        'historia.povosdomundo.jakiro.3': 'Os outros deuses ainda vivem. Ouvimos os gritos deles do outro lado do portal de oito marcas. Eles são mais fortes que nós.',
        'historia.povosdomundo.jakiro.4': 'Quem fez isso? Não vimos o rosto. Pergunte a quem está lá.',
        'historia.povosdomundo.lich.0': 'Chega. Faz muito tempo que ninguém me vence, e mais tempo ainda que ninguém me escuta.',
        'historia.povosdomundo.lich.1': 'Nós cinco, e o dragão de duas cabeças, já fomos deuses. Cada um cuidava de um povo.',
        'historia.povosdomundo.lich.2': 'Um mago queria ser o único. Ele nos atraiu para cá, jogou o dragão no End, longe de nós, e quebrou o portal.',
        'historia.povosdomundo.lich.3': 'Os povos tentaram nos buscar. Falharam, culparam uns aos outros e escolheram Campeões para o nosso lugar.',
        'historia.povosdomundo.lich.4': 'Ele continua lá, no seu mundo, esperando os povos se acabarem sozinhos. Chamam-no de Invoker.',
        'historia.povosdomundo.lich.5': 'Leve o meu testemunho e os oito Emblemas a um altar, sob o céu aberto. E olhe as orbes: elas avisam antes dele.',
        'historia.povosdomundo.invocador.0': 'Dez magias... e nenhuma para isto.',
        'historia.povosdomundo.invocador.1': 'Eles nunca iam me escolher. Por isso tirei os outros da frente.',
        'historia.povosdomundo.invocador.2': 'E no fim os oito Emblemas vieram juntos, na mesma mochila.',
        'historia.povosdomundo.invocador.3': 'Fique com as orbes. Conte aos povos quem quebrou o portal. Eles podem parar de se odiar agora.',
    },
    'en_us': {
        'block.povosdomundo.altar_povos': 'Altar of the Peoples',
        'tooltip.povosdomundo.altar_povos': "With the Lich's Testimony in hand and the 8 Emblems in your inventory, it calls the Invoker.",
        'altar.povosdomundo.testemunho': 'The altar awaits a witness. Defeat the Lich and bring what he tells you.',
        'altar.povosdomundo.faltam': 'Still missing: %s',
        'altar.povosdomundo.overworld': 'He cannot hear you from here. Take the altar to the Overworld.',
        'altar.povosdomundo.ceu': 'The altar needs open sky above it.',
        'altar.povosdomundo.pacifico': 'He does not come in Peaceful mode.',
        'altar.povosdomundo.ocupado': 'He has already been called.',
        'altar.povosdomundo.comecou': 'The eight Emblems answer. Step back.',
        'altar.povosdomundo.chegou': 'The Invoker has heard.',
        'orbe.povosdomundo.acesa': 'Lit orb:',
        'orbe.povosdomundo.quas': 'Quas (Ice Wall)', 'orbe.povosdomundo.wex': 'Wex (Tornado)', 'orbe.povosdomundo.exort': 'Exort (Meteor)',
        'historia.povosdomundo.lich': 'Lich:', 'historia.povosdomundo.invocador': 'Invoker:',
        'historia.povosdomundo.jakiro': 'Jakiro:',
        'historia.povosdomundo.jakiro.0': 'The cold is over... The heat, you mean. Quiet. Someone has finally reached us.',
        'historia.povosdomundo.jakiro.1': 'We were the god of two peoples. One head looked after the kobolds, the other after the lizardfolk.',
        'historia.povosdomundo.jakiro.2': 'One day we were called to cross a portal. The others went one way and we fell here, alone. With no one to remember us, we grew weak.',
        'historia.povosdomundo.jakiro.3': 'The other gods still live. We hear them scream on the far side of the portal of eight marks. They are stronger than we are.',
        'historia.povosdomundo.jakiro.4': 'Who did it? We never saw the face. Ask those who are there.',
        'historia.povosdomundo.lich.0': 'Enough. It has been long since anyone beat me, and longer since anyone listened.',
        'historia.povosdomundo.lich.1': 'The five of us, and the two-headed dragon, were once gods. Each of us looked after a people.',
        'historia.povosdomundo.lich.2': 'A mage wanted to be the only one. He lured us here, threw the dragon into the End, far from us, and broke the portal.',
        'historia.povosdomundo.lich.3': 'The peoples tried to reach us. They failed, blamed each other and chose Champions to take our place.',
        'historia.povosdomundo.lich.4': 'He is still out there, in your world, waiting for the peoples to finish each other off. They call him the Invoker.',
        'historia.povosdomundo.lich.5': 'Take my testimony and the eight Emblems to an altar, under open sky. And watch the orbs: they warn you before he does.',
        'historia.povosdomundo.invocador.0': 'Ten spells... and none of them for this.',
        'historia.povosdomundo.invocador.1': 'They were never going to choose me. So I removed the others.',
        'historia.povosdomundo.invocador.2': 'And in the end the eight Emblems came together, in the same bag.',
        'historia.povosdomundo.invocador.3': 'Keep the orbs. Tell the peoples who broke the portal. They can stop hating each other now.',
    },
}


def orbe(cores, dentro):
    """Esfera de vidro com o elemento girando dentro. `dentro(x, y)` devolve de 0 a 1 o quanto o miolo acende ali."""
    t = np.zeros((16, 16, 4)); c = [rgb(k) for k in cores]
    for y in range(16):
        for x in range(16):
            dx, dy = x - 7.5, y - 7.5; d = np.hypot(dx, dy)
            if d > 6.9:
                continue
            luz = .5 - (dx + dy) / 15.0
            k = .4 + 1.3 * luz + 1.9 * dentro(dx, dy) * (1 - d / 8.5)
            t[y, x, :3] = c[0] * .72 if d > 6.0 else c[int(np.clip(k, 0, 4))]
            t[y, x, 3] = 255
    for x, y in ((5, 3), (4, 4), (4, 5), (5, 4)):
        t[y, x, :3] = 255
    t[12, 10, :3] = t[11, 11, :3] = c[3]
    return t


def orbes():
    floco = lambda x, y: 1.0 if min(abs(x), abs(y), abs(x - y) * .7, abs(x + y) * .7) < .8 else 0.0
    vento = lambda x, y: .5 + .5 * np.sin(np.arctan2(y, x) * 2 + np.hypot(x, y) * 1.25)
    fogo = lambda x, y: 1.0 if abs(x + .8 * np.sin(y * 1.1)) < (y + 5.0) * .42 and y < 4.6 else 0.0
    return {'orbe_quas': orbe(QUAS, floco), 'orbe_wex': orbe(WEX, vento), 'orbe_exort': orbe(EXORT, fogo)}


def testemunho():
    """Pergaminho enrolado nas pontas, com um lacre de gelo."""
    t = np.zeros((16, 16, 4)); papel = [rgb(c) for c in ('8A7048', 'C4A878', 'E8D4A8', 'F8ECCC')]

    def por(x, y, c):
        t[y, x, :3] = c; t[y, x, 3] = 255
    for y in range(3, 14):
        for x in range(3, 13):
            por(x, y, papel[0] if x in (3, 12) else papel[3] if x == 4 else papel[2])
    for y0 in (1, 13):
        for x in range(2, 14):
            for k in range(2):
                por(x, y0 + k, papel[0] if x in (2, 13) else papel[(3, 1)[k]])
    for y, a, b in ((4, 6, 11), (6, 5, 10), (8, 6, 11)):
        for x in range(a, b):
            if (x * 7 + y) % 5:
                por(x, y, rgb('4A4A86'))
    gelo = [rgb(c) for c in ('1C4C88', '3A8EDC', '8CD8FF', 'FFFFFF')]
    for y in range(9, 14):
        for x in range(8, 13):
            d = abs(x - 10) + abs(y - 11)
            if d <= 2:
                por(x, y, gelo[0] if d == 2 else gelo[2])
    por(10, 11, gelo[3]); por(9, 11, gelo[1]); por(10, 12, gelo[1])
    return t


def bloco():
    rnd = np.random.default_rng(77)
    ouro = [rgb(c) for c in ('6A4410', 'C08A2C', 'F0C860', 'FFF0B8')]
    pedra = np.zeros((16, 16, 4)); pedra[..., 3] = 255
    for y in range(16):
        for x in range(16):
            pedra[y, x, :3] = rgb('3A3650') * (1 + .22 * (rnd.random() - .5)) * (1.22 if y % 8 == 0 else .62 if y % 8 == 7 else 1.0)
    base = pedra.copy()
    base[12, :, :3] = [ouro[2] if x % 4 else ouro[3] for x in range(16)]; base[13, :, :3] = ouro[1]
    coluna = pedra.copy()
    for x0, cores in ((3, QUAS), (7, WEX), (11, EXORT)):                          # uma runa por elemento
        for y, xs in ((5, (0, 1)), (6, (0,)), (7, (0, 1)), (8, (1,)), (9, (0, 1)), (10, (0,))):
            for x in xs:
                coluna[y, x0 + x, :3] = rgb(cores[2 if y % 2 else 3])
    mesa = pedra.copy()
    mesa[1, :, :3] = ouro[2]; mesa[2, :, :3] = ouro[1]; mesa[4, :, :3] = ouro[0]
    for i, c in enumerate(POVOS):                                                 # oito pedras na borda
        mesa[3, i * 2, :3] = rgb(c); mesa[3, i * 2 + 1, :3] = rgb('241E34')
    topo = pedra.copy()
    yy, xx = np.mgrid[0:16, 0:16]; d = np.hypot(xx - 7.5, yy - 7.5); q = np.maximum(abs(xx - 7.5), abs(yy - 7.5))
    topo[..., :3] *= np.where(d < 6.2, .72, 1.0)[..., None]
    topo[(d >= 5.6) & (d < 6.6), :3] = ouro[1]
    topo[q >= 6.5, :3] = ouro[1]; topo[(q >= 6.5) & (yy + xx < 15), :3] = ouro[2]; topo[q >= 7.4, :3] = ouro[0]
    for i, c in enumerate(POVOS):
        a = np.pi * 2 * i / 8 + np.pi / 8
        x, y = int(round(7.5 + 6.1 * np.cos(a))), int(round(7.5 + 6.1 * np.sin(a)))
        topo[y, x, :3] = rgb(c)
    for k, cores in enumerate((QUAS, WEX, EXORT)):
        a = np.pi * 2 * k / 3 - np.pi / 2
        x, y = int(round(7 + 2.9 * np.cos(a))), int(round(7 + 2.9 * np.sin(a)))
        for (u, v), n in zip(((0, 0), (1, 0), (0, 1), (1, 1)), (4, 2, 2, 1)):
            topo[y + v, x + u, :3] = rgb(cores[n])
    for n, t in (('base', base), ('coluna', coluna), ('mesa', mesa), ('topo', topo)):
        salvar(envelhecer(t, 60 + len(n)), 'block', f'altar_povos_{n}.png')

    def caixa(de, ate, lado, cima='pedra', baixo='pedra'):
        larg, alt = ate[0] - de[0], ate[1] - de[1]
        v0 = {'base': 12, 'coluna': 4, 'mesa': 1}[lado]
        faces = {f: {'texture': '#' + lado, 'uv': [de[0], v0, ate[0], v0 + alt]} for f in ('north', 'south', 'east', 'west')}
        faces['up'] = {'texture': '#' + cima, 'uv': [de[0], de[2], ate[0], ate[2]]}
        faces['down'] = {'texture': '#' + baixo, 'uv': [de[0], de[2], ate[0], ate[2]]}
        if de[1] == 0:
            faces['down']['cullface'] = 'down'
        return {'from': de, 'to': ate, 'faces': faces}
    p = 'povosdomundo:block/altar_povos'
    gravar(os.path.join(ASSETS, 'blockstates/altar_povos.json'), {'variants': {'': {'model': p}}})
    gravar(os.path.join(ASSETS, 'models/block/altar_povos.json'), {'parent': 'minecraft:block/block', 'textures': {
        'particle': p + '_coluna', 'pedra': p + '_coluna', 'base': p + '_base', 'coluna': p + '_coluna', 'mesa': p + '_mesa', 'topo': p + '_topo'},
        'elements': [caixa([0, 0, 0], [16, 4, 16], 'base'), caixa([3, 4, 3], [13, 11, 13], 'coluna'), caixa([1, 11, 1], [15, 15, 15], 'mesa', 'topo')]})
    gravar(os.path.join(ASSETS, 'models/item/altar_povos.json'), {'parent': p})
    gravar(os.path.join(DATA, 'recipes/altar_povos.json'), {'type': 'minecraft:crafting_shaped', 'category': 'misc', 'pattern': ['OAO', 'DND', 'DDD'], 'key': {
        'O': {'item': 'minecraft:gold_ingot'}, 'A': {'item': 'minecraft:amethyst_block'}, 'N': {'item': 'minecraft:netherite_ingot'},
        'D': {'item': 'minecraft:polished_deepslate'}}, 'result': {'item': ID}})
    gravar(os.path.join(DATA, 'recipes/cajado_invocador.json'), {'type': 'minecraft:crafting_shaped', 'category': 'equipment', 'pattern': ['QWE', ' N ', ' G '], 'key': {
        'Q': {'item': 'povosdomundo:orbe_quas'}, 'W': {'item': 'povosdomundo:orbe_wex'}, 'E': {'item': 'povosdomundo:orbe_exort'},
        'N': {'item': 'minecraft:netherite_ingot'}, 'G': {'item': 'minecraft:gold_block'}}, 'result': {'item': 'povosdomundo:cajado_invocador'}})
    gravar(os.path.join(DATA, 'weapon_attributes/cajado_invocador.json'), {'parent': 'bettercombat:staff'})
    gravar(os.path.join(DATA, 'loot_tables/blocks/altar_povos.json'), {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [
        {'type': 'minecraft:item', 'name': ID}], 'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})


def ovo_de_dragonete():
    """Ovo escamado, com veios em brasa."""
    t = np.zeros((16, 16, 4)); casca = [rgb(c) for c in ('2E120C', '4A1F14', '68301E', '86452A', 'A35E3A', 'C89068')]; brasa = [rgb(c) for c in ('DE7230', 'FFB43A', 'FFE9A0')]
    for y in range(1, 15):
        for x in range(16):
            meia = 5.6 * np.sqrt(max(0.0, 1 - ((y - 8.6) / 6.9) ** 2)) * (0.86 + 0.018 * y)
            d = (x - 7.5) / max(meia, .1)
            if abs(d) > 1:
                continue
            borda = abs(d) > 1 - 1.0 / max(meia, 1) or y in (1, 14)
            escama = ((x + (y // 3 % 2) * 2) % 4 == 0) or y % 3 == 0
            k = 3.4 - 2.0 * d - .16 * (y - 5) - (1.0 if escama else 0)
            t[y, x, :3] = casca[0] if borda else casca[int(np.clip(k, 1, 5))]; t[y, x, 3] = 255
    for x, y, c in ((6, 4, 0), (7, 5, 1), (6, 6, 1), (7, 7, 2), (8, 8, 2), (7, 9, 1), (9, 9, 1), (10, 10, 0), (6, 10, 0), (9, 6, 0), (10, 5, 0), (8, 11, 0)):
        t[y, x, :3] = brasa[c]
    return t


def gerar():
    bloco()
    for nome, t in {**orbes(), 'testemunho_lich': testemunho(), 'ovo_de_dragonete': ovo_de_dragonete()}.items():
        salvar(t, 'item', nome + '.png')
        gravar(os.path.join(ASSETS, f'models/item/{nome}.json'), {'parent': 'item/generated', 'textures': {'layer0': f'povosdomundo:item/{nome}'}})
    for lang, t in TEXTOS.items():
        p = os.path.join(ASSETS, 'lang', lang + '.json')
        d = json.load(open(p, encoding='utf-8'))
        d.update(t)
        gravar(p, d)
