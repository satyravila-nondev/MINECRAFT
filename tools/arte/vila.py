"""
Vila propria: o Marco da Vila, os predios que so o construtor dos exilados faz e os textos. Chamado por gerar_arte.py.

Os predios dos outros povos sao os das cidades deles; a lista do que cada construtor faz fica em vila/Construcao.java.
"""
import json
import math
import os
import random

import blocos_3d as BL
import estruturas as ES
from casas_racas import wpick
from forja import ASSETS, DATA, gravar

MOD = 'povosdomundo:'
P = MOD + 'block/'


# ------------------------------------------------------------------ o Marco
def marco():
    uv = BL.folha('marco_vila_detalhe', dict(pedra='dsteel', pedra2='steel', poste='darkwood', pano='bluecloth', pano2='redcloth', ouro='gold', ferro='ferrugem', corda='straw',
                                             gema='amethyst', escuro='breu', osso='bone'))
    b = BL.Bloco('marco_vila', uv, {'particle': P + 'marco_vila_detalhe'})
    b.caixa([0, 0, 0], [16, 2, 16], 'pedra'); b.caixa([1.4, 2, 1.4], [14.6, 4, 14.6], 'pedra2'); b.caixa([.4, 1.6, 6], [1.8, 3.2, 10.4], 'pedra', ('z', 22.5))
    b.caixa([3.4, 4, 3.4], [12.6, 14, 12.6], 'pedra'); b.caixa([3, 5, 3], [13, 6.2, 13], 'ferro')                # pedestal com cinta
    for x0, z0, x1, z1 in ((5, 2.9, 11, 3.5), (5, 12.5, 11, 13.1), (2.9, 5, 3.5, 11), (12.5, 5, 13.1, 11)):       # placa entalhada nos quatro lados
        b.caixa([x0, 7, z0], [x1, 12.6, z1], 'escuro')
    for lado in (2.6, 12.9):                                                                                     # casinha em relevo
        b.caixa([6.4, 7.6, lado], [9.6, 10, lado + .5], 'ouro'); b.caixa([7, 9.4, lado - .05], [9, 11.4, lado + .45], 'ouro', ('z', 45)); b.caixa([7.5, 7.6, lado - .1], [8.5, 9, lado + .6], 'escuro')
        b.caixa([lado, 7.6, 6.4], [lado + .5, 10, 9.6], 'ouro'); b.caixa([lado - .05, 9.4, 7], [lado + .45, 11.4, 9], 'ouro', ('x', 45)); b.caixa([lado - .1, 7.6, 7.5], [lado + .6, 9, 8.5], 'escuro')
    b.caixa([2.4, 14, 2.4], [13.6, 15.6, 13.6], 'pedra2'); b.caixa([4, 15.6, 4], [12, 16.8, 12], 'pedra')
    b.caixa([7, 16.8, 7], [9, 31, 9], 'poste'); b.caixa([6.6, 17, 6.6], [9.4, 18.4, 9.4], 'ferro'); b.caixa([6.7, 24, 6.7], [9.3, 25, 9.3], 'corda')
    b.caixa([6.5, 30.4, 6.5], [9.5, 31.6, 9.5], 'ouro'); b.caixa([7.1, 29.6, 7.1], [8.9, 32, 8.9], 'gema', ('y', 45), brilha=True)
    b.caixa([-1, 28.2, 7.5], [17, 29.2, 8.5], 'poste')                                                            # travessa com duas flamulas rasgadas
    for x, m, h in ((-.4, 'pano', 9), (1.8, 'pano', 11), (4, 'pano', 8), (10, 'pano2', 8.6), (12.2, 'pano2', 11), (14.4, 'pano2', 7.4)):
        b.caixa([x, 28.4 - h, 7.7], [x + 2.2, 28.6, 8.3], m)
    b.caixa([1.6, 23, 7.5], [4, 25.4, 8.5], 'ouro', ('z', 45)); b.caixa([12.2, 23, 7.5], [14.6, 25.4, 8.5], 'osso', ('z', 45))
    b.gravar()
    gravar(os.path.join(ASSETS, 'blockstates/marco_vila.json'), {'variants': {'': {'model': P + 'marco_vila'}}})
    gravar(os.path.join(ASSETS, 'models/item/marco_vila.json'), {'parent': P + 'marco_vila', 'display': {
        'gui': {'rotation': [22, 35, 0], 'translation': [0, -3.4, 0], 'scale': [.42, .42, .42]},
        'ground': {'translation': [0, 2, 0], 'scale': [.25, .25, .25]},
        'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 1.5, 0], 'scale': [.3, .3, .3]},
        'firstperson_righthand': {'rotation': [0, 45, 0], 'translation': [0, -1, 0], 'scale': [.32, .32, .32]}}})
    gravar(os.path.join(DATA, 'loot_tables/blocks/marco_vila.json'), {'type': 'minecraft:block', 'pools': [
        {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': MOD + 'marco_vila'}]}]})
    gravar(os.path.join(DATA, 'recipes/marco_vila.json'), {
        'type': 'minecraft:crafting_shaped', 'category': 'misc', 'pattern': [' E ', 'VSV', 'PPP'],
        'key': {'E': {'tag': 'minecraft:banners'}, 'V': {'item': MOD + 'vintem'}, 'S': {'item': 'minecraft:chiseled_stone_bricks'}, 'P': {'item': 'minecraft:polished_andesite'}},
        'result': {'item': MOD + 'marco_vila'}})
    p = os.path.join(os.path.dirname(DATA), 'minecraft/tags/blocks/mineable/pickaxe.json')
    d = json.load(open(p))
    if MOD + 'marco_vila' not in d['values']:
        d['values'].append(MOD + 'marco_vila')
        json.dump(d, open(p, 'w'), indent=2)


# ------------------------------------------------------------------ predios dos exilados
CLARO = [('smooth_quartz', 6), ('calcite', 3), ('quartz_bricks', 3), ('diorite', 1)]
PISO = [('polished_deepslate', 5), ('deepslate_tiles', 2), ('cracked_deepslate_bricks', 1)]


def _redondo(b, rnd, c, raio, y, mats, dentro=0.0):
    for x in range(int(c - raio - 1), int(c + raio + 2)):
        for z in range(int(c - raio - 1), int(c + raio + 2)):
            if dentro <= math.hypot(x - c, z - c) < raio:
                b.set(x, y, z, wpick(rnd, mats))


def _ar(b, c, raio, y0, y1):
    for y in range(y0, y1 + 1):
        for x in range(int(c - raio), int(c + raio) + 1):
            for z in range(int(c - raio), int(c + raio) + 1):
                if math.hypot(x - c, z - c) < raio and not b.get(x, y, z):
                    b.set(x, y, z, 'air')


def _porta(b, c, z, y1=2):
    for x in (c - 1, c + 1):
        for y in range(1, y1 + 1):
            b.set(x, y, z, 'purpur_pillar', axis='y')
    b.fill(c, 1, z, c, y1, z, 'air')
    b.set(c - 1, y1 + 1, z, 'smooth_quartz'); b.set(c, y1 + 1, z, 'chiseled_quartz_block'); b.set(c + 1, y1 + 1, z, 'smooth_quartz')


def _cama(b, x, y, z, cor='purple'):
    b.set(x, y, z, cor + '_bed', facing='north', part='foot', occupied='false'); b.set(x, y, z - 1, cor + '_bed', facing='north', part='head', occupied='false')


def _cupula(b, rnd, c, raio, y, vidro, nervura='smooth_quartz', alto=1.0):
    """Meia esfera de vidro com nervuras de quartzo."""
    for dy in range(0, int(raio * alto) + 1):
        for x in range(int(c - raio - 1), int(c + raio + 2)):
            for z in range(int(c - raio - 1), int(c + raio + 2)):
                d = math.sqrt((x - c) ** 2 + (z - c) ** 2 + (dy / alto) ** 2)
                if raio - .95 <= d < raio + .05:
                    b.set(x, y + dy, z, nervura if x == c or z == c else rnd.choice(vidro))


def _cristal(b, rnd, x, y, z, h):
    for i in range(h):
        b.set(x, y + i, z, 'amethyst_block' if i < h - 1 else 'purple_stained_glass')
    b.set(x, y + h, z, 'amethyst_cluster', facing='up', waterlogged='false')


def abrigo():
    b, rnd, c = ES.Build('abrigo_prisma'), random.Random(4701), 5
    _redondo(b, rnd, c, 5.4, 0, PISO)
    for y in (1, 2, 3):
        _redondo(b, rnd, c, 4.6, y, CLARO, 3.6)
    for x, z in ((1, 5), (9, 5), (5, 9)):
        b.set(x, 2, z, 'magenta_stained_glass')
    for x, z in ((2, 2), (8, 2), (2, 8), (8, 8)):                          # quatro contrafortes de purpur
        for y in range(1, 5):
            b.set(x, y, z, 'purpur_pillar', axis='y')
        b.set(x, 5, z, 'end_rod', facing='up')
    _cupula(b, rnd, c, 4.2, 4, ['purple_stained_glass', 'purple_stained_glass', 'magenta_stained_glass'], alto=.75)
    _porta(b, c, 1)
    _ar(b, c, 3.7, 1, 6)
    _cama(b, 3, 1, 7); _cama(b, 7, 1, 7)
    b.set(5, 1, 8, 'chest', facing='north', type='single', waterlogged='false')
    b.set(3, 1, 4, 'brewing_stand', has_bottle_0='true', has_bottle_1='false', has_bottle_2='true'); b.set(7, 1, 4, 'crafting_table')
    b.set(5, 1, 5, 'purple_carpet'); b.set(5, 1, 4, 'purple_carpet'); b.set(5, 1, 6, 'purple_carpet')
    b.set(5, 6, 5, 'lantern', hanging='true', waterlogged='false')
    _cristal(b, rnd, 0, 0, 3, 2); _cristal(b, rnd, 10, 0, 7, 3)
    return b


def farol():
    b, rnd, c = ES.Build('farol_prisma'), random.Random(4702), 5
    _redondo(b, rnd, c, 5.3, 0, PISO); _redondo(b, rnd, c, 4.4, 1, [('polished_deepslate', 1)], 3.4)
    for y in range(2, 13):
        _redondo(b, rnd, c, 3.6 if y < 6 else 3.1, y, CLARO if y % 4 else [('purpur_block', 1)], 2.55 if y < 6 else 2.2)
    for y in (4, 7, 10):
        for x, z in ((c, 8 if y < 6 else 7), (8 if y < 6 else 7, c), (2 if y < 6 else 3, c)):
            b.set(x, y, z, 'magenta_stained_glass')
    b.fill(4, 1, 0, 6, 3, 2, 'smooth_quartz'); b.fill(5, 1, 0, 5, 2, 3, 'air')
    b.set(4, 3, 0, 'air'); b.set(6, 3, 0, 'air')
    _redondo(b, rnd, c, 4.4, 13, [('smooth_quartz', 3), ('purpur_block', 1)])                      # sacada
    for x in range(11):
        for z in range(11):
            if 3.5 <= math.hypot(x - c, z - c) < 4.4:
                b.set(x, 14, z, 'purple_stained_glass_pane')
    for x, z in ((3, 3), (7, 3), (3, 7), (7, 7)):
        b.fill(x, 14, z, x, 16, z, 'purpur_pillar', axis='y')
    _redondo(b, rnd, c, 3.4, 17, [('smooth_quartz', 1)]); _redondo(b, rnd, c, 2.3, 18, [('purpur_block', 1)])
    b.set(c, 19, c, 'amethyst_block'); b.set(c, 20, c, 'amethyst_block'); b.set(c, 21, c, 'end_rod', facing='up')
    b.set(c, 14, c, 'chiseled_quartz_block'); b.set(c, 15, c, 'sea_lantern'); b.set(c, 16, c, 'purple_stained_glass')
    _ar(b, c, 2.6, 1, 12)
    for y in range(1, 14):                                                                         # escada por dentro
        b.set(c, y, 7 if y < 6 else 6, 'ladder', facing='north', waterlogged='false')
        if y >= 6 and not b.get(c, y, 7).endswith('glass'):
            b.set(c, y, 7, 'smooth_quartz')
    for y in range(1, 6):
        b.set(c, y, 8, 'smooth_quartz')
        b.set(c, y, 7, 'air'); b.set(c, y, 7, 'ladder', facing='north', waterlogged='false')
    b.fill(c, 6, 7, c, 12, 7, 'smooth_quartz')
    b.set(c, 5, 6, 'ladder', facing='north', waterlogged='false'); b.fill(c, 1, 6, c, 4, 6, 'ladder', facing='north', waterlogged='false'); b.fill(c, 1, 7, c, 5, 7, 'smooth_quartz')
    _cristal(b, rnd, 1, 0, 1, 2); _cristal(b, rnd, 9, 0, 9, 3)
    return b


def estufa():
    b, rnd, c = ES.Build('estufa_cristal'), random.Random(4703), 6
    _redondo(b, rnd, c, 6.6, 0, PISO); _redondo(b, rnd, c, 6.1, 1, CLARO, 5.0)
    _cupula(b, rnd, c, 5.6, 2, ['light_blue_stained_glass', 'glass', 'glass', 'white_stained_glass'], 'purpur_block', .95)
    _porta(b, c, 1)
    _ar(b, c, 5.2, 1, 7)
    for x0, x1 in ((2, 4), (8, 10)):                                                               # canteiros com plantas de outro mundo
        for z in range(4, 9):
            for x in range(x0, x1 + 1):
                if math.hypot(x - c, z - c) < 5.0:
                    b.set(x, 1, z, 'moss_block')
                    b.set(x, 2, z, *(('allium',) if rnd.random() < .35 else ('potted_allium',) if rnd.random() < .1 else ('azalea',) if rnd.random() < .3 else ('blue_orchid',)))
    for z in (4, 8):
        for x in (3, 9):
            _cristal(b, rnd, x, 1, z, 2)
    b.fill(5, 1, 9, 7, 1, 10, 'smooth_quartz'); b.set(6, 2, 10, 'brewing_stand', has_bottle_0='true', has_bottle_1='true', has_bottle_2='false')
    b.set(5, 2, 9, 'potted_allium'); b.set(7, 2, 10, 'purple_candle', candles='3', lit='true', waterlogged='false')
    b.set(6, 1, 6, 'cauldron'); b.set(6, 7, 6, 'sea_lantern'); b.set(6, 6, 6, 'amethyst_cluster', facing='down', waterlogged='false')
    return b


def observatorio():
    b, rnd, c = ES.Build('observatorio'), random.Random(4704), 8
    _redondo(b, rnd, c, 8.6, 0, PISO)
    for y in range(1, 6):
        _redondo(b, rnd, c, 7.6, y, CLARO if y not in (1, 5) else [('purpur_block', 1)], 6.6)
    for a in range(8):                                                                             # oito colunas por fora
        x, z = round(c + 7.9 * math.cos(math.pi * (a + .5) / 4)), round(c + 7.9 * math.sin(math.pi * (a + .5) / 4))
        for y in range(1, 6):
            b.set(x, y, z, 'purpur_pillar', axis='y')
        b.set(x, 6, z, 'chiseled_quartz_block'); b.set(x, 7, z, 'end_rod', facing='up')
    for x, z in ((1, 8), (15, 8), (8, 15)):
        for d in (-1, 0, 1):
            for y in (2, 3):
                b.set(x + (d if x == 8 else 0), y, z + (d if x != 8 else 0), 'magenta_stained_glass')
    _redondo(b, rnd, c, 7.6, 6, [('smooth_quartz', 1)], 5.8)
    _cupula(b, rnd, c, 6.6, 7, ['purple_stained_glass', 'purple_stained_glass', 'magenta_stained_glass', 'blue_stained_glass'], alto=.85)
    for y in range(8, 14):                                                                         # a fenda da cupula, por onde sai a luneta
        for z in range(0, 8):
            if b.get(c, y, z):
                b.set(c, y, z, 'air')
    _porta(b, c, 1, 3)
    b.fill(c, 1, 0, c, 3, 0, 'air')
    _ar(b, c, 6.7, 1, 6); _ar(b, c, 5.8, 7, 11)
    b.fill(6, 1, 8, 10, 1, 11, 'smooth_quartz'); b.fill(7, 1, 7, 9, 1, 7, 'quartz_stairs', facing='south', half='bottom', shape='straight', waterlogged='false')
    b.set(8, 2, 10, 'chiseled_quartz_block'); b.set(8, 3, 10, 'purpur_block')                       # a luneta, apontada para a fenda
    for i, m in enumerate(('polished_deepslate', 'cut_copper', 'cut_copper', 'cut_copper', 'polished_deepslate')):
        b.set(8, 4 + i, 10 - i, m)
        if i:
            b.set(8, 3 + i, 10 - i, m)
    b.set(8, 9, 5, 'light_blue_stained_glass')
    for x in (3, 13):
        for z in (6, 7, 9, 10):
            b.set(x, 1, z, 'bookshelf'); b.set(x, 2, z, 'bookshelf')
        b.set(x, 1, 8, 'lectern', facing='east' if x == 3 else 'west', has_book='false', powered='false')
        b.set(x, 3, 7, 'lantern', hanging='false', waterlogged='false'); b.set(x, 3, 10, 'purple_candle', candles='3', lit='true', waterlogged='false')
    b.set(6, 2, 11, 'cartography_table'); b.set(10, 2, 11, 'purple_candle', candles='4', lit='true', waterlogged='false')
    _redondo(b, rnd, c, 2.2, 0, [('purple_glazed_terracotta', 0), ('amethyst_block', 2), ('purpur_block', 1)])
    for x, z, h in ((0, 2, 3), (16, 14, 4), (1, 14, 2)):
        _cristal(b, rnd, x, 0, z, h)
    return b


def predios():
    out = [abrigo(), farol(), estufa(), observatorio()]
    for b in out:
        b.write(os.path.join(DATA, f'structures/exilado/{b.name}.nbt'))
    return out


# ------------------------------------------------------------------ textos
V, C = 'vila.povosdomundo.', 'construcao.povosdomundo.'
NOMES = {
    'toca': ('Toca', 'Burrow'), 'cabana_lama': ('Cabana de lama', 'Mud hut'), 'palafita_tosca': ('Palafita tosca', 'Crude stilt hut'), 'tenda_xama': ('Tenda do xamã', "Shaman's tent"),
    'deposito_saque': ('Depósito de saque', 'Loot store'), 'torre_vigia': ('Torre de vigia', 'Watchtower'), 'acampamento': ('Acampamento', 'Camp'),
    'casa_encosta': ('Casa na encosta', 'Hillside house'), 'poco_mina': ('Poço da mina', 'Mine shaft'), 'deposito_minerio': ('Depósito de minério', 'Ore store'),
    'forja_cristal': ('Forja de cristal', 'Crystal forge'), 'torre_lanterna': ('Torre da lanterna', 'Lantern tower'), 'entrada_mina': ('Entrada da mina', 'Mine entrance'),
    'cabana_junco': ('Cabana de junco', 'Reed hut'), 'defumadouro': ('Defumadouro', 'Smokehouse'), 'ninhal': ('Ninhal', 'Hatchery'), 'altar_totem': ('Altar do totem', 'Totem altar'),
    'palafita_grande': ('Palafita grande', 'Great stilt house'), 'casa_pedra': ('Casa de pedra', 'Stone house'), 'cervejaria': ('Cervejaria', 'Brewery'),
    'oficina_pedreiro': ('Oficina do pedreiro', "Mason's workshop"), 'torre_guarda': ('Torre da guarda', 'Guard tower'), 'forja_grande': ('Forja grande', 'Great forge'),
    'salao_rei': ('Salão do rei', "King's hall"), 'casa_1': ('Casa élfica', 'Elven house'), 'casa_2': ('Casa da copa', 'Treetop house'), 'casa_3': ('Casa do mirante', 'Lookout house'),
    'arquearia': ('Arquearia', 'Archery range'), 'mercado': ('Mercado', 'Market'), 'santuario': ('Santuário', 'Shrine'), 'salao_conselho': ('Salão do conselho', 'Council hall'),
    'tenda_familia': ('Tenda da família', 'Family tent'), 'tenda_cacadores': ('Tenda dos caçadores', "Hunters' tent"), 'totem_orc': ('Totem', 'Totem'),
    'posto_vigia_orc': ('Posto de vigia', 'Lookout post'), 'tenda_guerreiros': ('Tenda dos guerreiros', "Warriors' tent"),
    'abrigo_prisma': ('Abrigo de prisma', 'Prism shelter'), 'farol_prisma': ('Farol de prisma', 'Prism lighthouse'), 'estufa_cristal': ('Estufa de cristal', 'Crystal greenhouse'),
    'observatorio': ('Observatório', 'Observatory'),
}
TEXTOS = {
    'pt_br': {
        'block.povosdomundo.marco_vila': 'Marco da Vila', 'tooltip.povosdomundo.marco_vila': 'Marca a sua vila, 48 blocos em volta. Toque nele para contratar um construtor.',
        V + 'titulo': 'Vila de %s', V + 'fundada': 'Vila fundada! Ela vai até %s blocos do Marco, para cada lado.', V + 'de_volta': 'O Marco voltou. A vila continua como estava.',
        V + 'overworld': 'O Marco só fica de pé no mundo dos povos.', V + 'ja_tem': 'Você já tem uma vila, em %s, %s, %s.', V + 'ja_divide': 'Você divide a vila de %s. Saia dela primeiro, no Marco.',
        V + 'perto_de_outra': 'Muito perto da vila de %s.', V + 'longe': 'As suas obras estão perto de %s, %s, %s. Ponha o Marco lá, ou agache para começar outra vila do zero.',
        V + 'nao_dono': 'Só %s pode tirar este Marco.', V + 'em_obra': 'Há uma obra em andamento. Espere terminar.', V + 'de_outro': 'Esta vila é de %s.',
        V + 'dividir': 'Dividir com %s', V + 'tirar': 'Tirar %s', V + 'sair': 'Sair da vila', V + 'entrou': '%s agora divide a vila com %s.', V + 'saiu': '%s não divide mais a vila.',
        V + 'aba_moradores': 'Moradores: %s de %s casas', V + 'aba_construtor': 'Voltar ao construtor', V + 'sem_casas': 'Nenhuma casa pronta. Peça ao construtor uma das marcadas como Casa.',
        V + 'casa_vazia': 'vazia', V + 'preco_morador': 'Para vir morar', V + 'loja': 'Abre a loja do povo dele aqui, com preço de Aliado. Se cair em batalha, é preciso chamar outro.',
        V + 'precisa_100': 'Reputação %s de %s', V + 'chamar': 'Chamar para cá', V + 'dispensar': 'Mandar embora', V + 'mora_aqui': 'Mora aqui', V + 'chegou': 'Morador novo na vila: %s, %s. Casa: %s.',
        V + 'morador_caiu': '%s morreu. Ficou vazia: %s.', V + 'loja_fechada': 'A loja está fechada. Volte a ser Aliado (%s) dos %s para ele abrir.', V + 'sem_morador': 'Faltam Dobrões: o morador pede %s.',
        V + 'casa_ruim': 'Não há espaço livre dentro da casa.', V + 'tamanho.p': 'Pequena', V + 'tamanho.m': 'Média', V + 'tamanho.g': 'Grande', V + 'casa': 'Casa',
        V + 'mede': '%s x %s, %s de altura', V + 'mao_de_obra': 'Mão de obra', V + 'escolher': 'Ver no chão', V + 'so_aliado': 'Só para Aliados: %s de %s',
        V + 'material.madeira': 'Madeira', V + 'material.pedra': 'Pedra', V + 'material.barro': 'Barro', V + 'material.pano': 'Lã ou feno', V + 'material.vidro': 'Vidro', V + 'material.metal': 'Metal',
        V + 'entregar': 'Entregar', V + 'cancelar': 'Cancelar', V + 'certeza': 'Certeza?', V + 'falta': 'Traga os materiais', V + 'bau': 'Vale o que está com você e nos baús encostados no Marco.',
        V + 'erguendo': 'Em obra: %s%%', V + 'fique_perto': 'O construtor só trabalha com alguém da vila a até %s blocos.',
        V + 'sombra': '%s: cabe aqui. Entrada para o %s.', V + 'olhe': 'Olhe para o chão, perto do Marco.', V + 'botoes': 'Usar: contratar | Atacar: girar | Agachar + atacar: desistir',
        V + 'botoes_marcar': 'Usar: marcar e nivelar | Atacar: girar | Agachar + atacar: desistir', V + 'botoes_plano': 'Agachar + usar: contratar a obra | Tocar no Marco: outro lugar', V + 'lado.north': 'norte', V + 'lado.south': 'sul', V + 'lado.east': 'leste', V + 'lado.west': 'oeste',
        V + 'desnivel': 'O terreno não está plano: tapar %s (azul), tirar %s (vermelho).', V + 'plano': 'Terreno plano!',
        V + 'nivelar': 'Nivele com os blocos que quiser | Tocar no Marco: outro lugar',
        V + 'so_esquadro': 'Precisa do %s', V + 'sem_esquadro': 'Faltam Dobrões: o próximo esquadro custa %s.', V + 'por_segundo': '%s blocos/s', V + 'subir': 'Melhorar: %s Dobrões', V + 'esquadro_ultimo': 'Já é o melhor.',
        V + 'subiu': '%s, construtor %s da vila, agora trabalha com %s.',
        'item.povosdomundo.esquadro_ferro': 'Esquadro de ferro', 'item.povosdomundo.esquadro_ouro': 'Esquadro de ouro', 'item.povosdomundo.esquadro_diamante': 'Esquadro de diamante', V + 'fora': 'Fora da área da vila.', V + 'ocupado': 'Em cima de outra obra.',
        V + 'agua': 'Tem água demais aqui.',
        V + 'altura': 'Alto demais para construir.', V + 'sem_dinheiro': 'Faltam Dobrões: a mão de obra custa %s.', V + 'uma_por_vez': 'O construtor faz uma obra por vez.', V + 'combinado': '%s combinada por %s Dobrões. Agora traga os materiais ao Marco.',
        V + 'nada': 'Você não trouxe nada que falte na obra.', V + 'recebido': 'Materiais entregues: %s.', V + 'comecou': 'Está tudo aqui. O construtor já vai começar.', V + 'devolvido': 'Obra cancelada. Está tudo de volta com você.',
        V + 'pronta': '%s: obra pronta!', V + 'licenca': 'O construtor espera você sair do lugar.', V + 'andamento': '%s: %s%% pronta',
    },
    'en_us': {
        'block.povosdomundo.marco_vila': 'Village Marker', 'tooltip.povosdomundo.marco_vila': 'Marks your village, 48 blocks around. Touch it to hire a builder.',
        V + 'titulo': "%s's village", V + 'fundada': 'Village founded! It reaches %s blocks from the Marker each way.', V + 'de_volta': 'The Marker is back. The village is just as it was.',
        V + 'overworld': 'The Marker only stands in the Overworld.', V + 'ja_tem': 'You already have a village, at %s, %s, %s.', V + 'ja_divide': "You share %s's village. Leave it first, at the Marker.",
        V + 'perto_de_outra': "Too close to %s's village.", V + 'longe': 'Your buildings are near %s, %s, %s. Place the Marker there, or sneak to start another village from scratch.',
        V + 'nao_dono': 'Only %s can take this Marker.', V + 'em_obra': 'A building is under way. Wait until it is done.', V + 'de_outro': 'This village belongs to %s.',
        V + 'dividir': 'Share with %s', V + 'tirar': 'Remove %s', V + 'sair': 'Leave village', V + 'entrou': '%s now shares the village with %s.', V + 'saiu': '%s no longer shares the village.',
        V + 'aba_moradores': 'Residents: %s of %s houses', V + 'aba_construtor': 'Back to the builder', V + 'sem_casas': 'No finished house. Ask the builder for one marked House.',
        V + 'casa_vazia': 'empty', V + 'preco_morador': 'To move in', V + 'loja': 'Opens the shop of that people here, at Ally prices. If killed, you must call another.',
        V + 'precisa_100': 'Reputation %s of %s', V + 'chamar': 'Call here', V + 'dispensar': 'Send away', V + 'mora_aqui': 'Lives here', V + 'chegou': 'New resident in the village: %s, %s. House: %s.',
        V + 'morador_caiu': '%s died. Now empty: %s.', V + 'loja_fechada': 'The shop is closed. Become an Ally (%s) of the %s again to open it.', V + 'sem_morador': 'Not enough Doubloons: the resident asks for %s.',
        V + 'casa_ruim': 'There is no free space inside the house.', V + 'tamanho.p': 'Small', V + 'tamanho.m': 'Medium', V + 'tamanho.g': 'Large', V + 'casa': 'House',
        V + 'mede': '%s x %s, %s high', V + 'mao_de_obra': 'Labour', V + 'escolher': 'See it in place', V + 'so_aliado': 'Allies only: %s of %s',
        V + 'material.madeira': 'Wood', V + 'material.pedra': 'Stone', V + 'material.barro': 'Clay', V + 'material.pano': 'Wool or hay', V + 'material.vidro': 'Glass', V + 'material.metal': 'Metal',
        V + 'entregar': 'Deliver', V + 'cancelar': 'Cancel', V + 'certeza': 'Sure?', V + 'falta': 'Bring the materials', V + 'bau': 'Counts what you carry and what is in chests touching the Marker.',
        V + 'erguendo': 'Building: %s%%', V + 'fique_perto': 'The builder only works with someone of the village within %s blocks.',
        V + 'sombra': '%s: fits here. Entrance to the %s.', V + 'olhe': 'Look at the ground, near the Marker.', V + 'botoes': 'Use: hire | Attack: rotate | Sneak + attack: give up',
        V + 'botoes_marcar': 'Use: mark and level | Attack: rotate | Sneak + attack: give up', V + 'botoes_plano': 'Sneak + use: hire the builder | Touch the Marker: another spot', V + 'lado.north': 'north', V + 'lado.south': 'south', V + 'lado.east': 'east', V + 'lado.west': 'west',
        V + 'desnivel': 'The ground is not flat: fill %s (blue), remove %s (red).', V + 'plano': 'Flat ground!',
        V + 'nivelar': 'Level it with any blocks you like | Touch the Marker: another spot',
        V + 'so_esquadro': 'Needs the %s', V + 'sem_esquadro': 'Not enough Doubloons: the next square costs %s.', V + 'por_segundo': '%s blocks/s', V + 'subir': 'Upgrade: %s Doubloons', V + 'esquadro_ultimo': 'Already the best.',
        V + 'subiu': '%s, the village builder (%s), now works with: %s.',
        'item.povosdomundo.esquadro_ferro': 'Iron square', 'item.povosdomundo.esquadro_ouro': 'Golden square', 'item.povosdomundo.esquadro_diamante': 'Diamond square', V + 'fora': 'Outside the village area.', V + 'ocupado': 'On top of another building.',
        V + 'agua': 'Too much water here.',
        V + 'altura': 'Too high to build.', V + 'sem_dinheiro': 'Not enough Doubloons: labour costs %s.', V + 'uma_por_vez': 'The builder takes one job at a time.', V + 'combinado': '%s agreed for %s Doubloons. Now bring the materials to the Marker.',
        V + 'nada': 'You brought nothing the building still needs.', V + 'recebido': 'Materials delivered: %s.', V + 'comecou': 'Everything is here. The builder is about to start.', V + 'devolvido': 'Building cancelled. You got everything back.',
        V + 'pronta': '%s: building finished!', V + 'licenca': 'The builder is waiting for you to step aside.', V + 'andamento': '%s: %s%% done',
    },
}
for _id, (_pt, _en) in NOMES.items():
    TEXTOS['pt_br'][C + _id], TEXTOS['en_us'][C + _id] = _pt, _en


def esquadros():
    """O esquadro do construtor, um por nivel: dois bracos em L com marcas de medida e um cabo de madeira."""
    from PIL import Image
    tons = {'ferro': ((68, 68, 72), (168, 168, 172), (226, 226, 228)), 'ouro': ((112, 72, 14), (226, 170, 40), (255, 232, 110)), 'diamante': ((14, 84, 88), (52, 190, 186), (172, 250, 240))}
    for nome, (escuro, meio, claro) in tons.items():
        im = Image.new('RGBA', (16, 16))
        px = im.load()
        for y in range(1, 15):
            for x in range(2, 6):
                px[x, y] = (*(escuro if x in (2, 5) or y in (1, 14) else claro if x == 3 else meio), 255)
        for x in range(2, 15):
            for y in range(11, 15):
                px[x, y] = (*(escuro if y in (11, 14) and x > 4 or x in (2, 14) or y == 14 else claro if y == 12 and x > 3 or x == 3 else meio), 255)
        for i in range(3):
            px[4, 3 + i * 3] = px[6 + i * 3, 13] = (*escuro, 255)
        for i in range(5):                                # a travessa que firma o canto
            px[6 + i, 6 + i] = (92, 60, 30, 255)
            if i < 4:
                px[6 + i, 7 + i] = (150, 104, 56, 255)
        im.save(os.path.join(ASSETS, f'textures/item/esquadro_{nome}.png'))
        json.dump({'parent': 'item/handheld', 'textures': {'layer0': f'povosdomundo:item/esquadro_{nome}'}}, open(os.path.join(ASSETS, f'models/item/esquadro_{nome}.json'), 'w'), indent=2)


def textos():
    for lang, t in TEXTOS.items():
        p = os.path.join(ASSETS, 'lang', lang + '.json')
        d = json.load(open(p, encoding='utf-8'))
        d.update(t)
        for k in ('construido', 'buraco', 'morro', 'marcar'):       # avisos de antes do terreno plano
            d.pop(V + k, None)
        json.dump(d, open(p, 'w', encoding='utf-8'), ensure_ascii=False, indent=2)


def gerar():
    marco()
    esquadros()
    textos()
    return predios()


if __name__ == '__main__':
    gerar()
