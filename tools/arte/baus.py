"""
O que ha nos baus das cidades, das construcoes soltas e das tavernas: insumos do povo que mora ali, no lugar das tabelas do jogo.

Cada tabela tem o material do povo, uns poucos insumos da cultura dele, as vezes Dobroes e, nos baus guardados, um premio.
Nas cidades com muitos baus cada um rende pouco; nas de tres baus (lizardfolk e exilados), cada um rende mais.
Tabela nova ou trocada: acertar tambem com.povosdomundo.lugares.Baus, que troca os baus ainda fechados de mundos antigos.
"""
import json
import os

DATA = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'src/main/resources/data/povosdomundo')
M = 'povosdomundo:'


def loot(nome):
    return M + 'chests/' + nome


# material: (item, minimo, maximo, chance); insumos: (item, peso, minimo, maximo); premio: (chance, lista como a de insumos)
TABELAS = {
    # ---------------------------------------------------------------- goblins: o que foi roubado ou achado no lixo
    'goblin_saque': dict(material=(M + 'sucata_torta', 1, 3, 0.75), vezes=(3, 5), dobrao=(1, 3, 0.25), insumos=[
        ('iron_nugget', 12, 3, 8), ('copper_ingot', 8, 1, 3), ('gravel', 6, 2, 6), ('string', 8, 1, 4), ('leather', 7, 1, 3), ('rotten_flesh', 8, 2, 5),
        ('arrow', 8, 2, 7), ('gunpowder', 5, 1, 3), ('gold_nugget', 4, 1, 4), (M + 'espetinho_goblin', 5, 1, 2), (M + 'carne_javali', 5, 1, 2)]),
    'goblin_xama': dict(material=(M + 'sucata_torta', 2, 4, 1), vezes=(3, 5), dobrao=(2, 4, 0.5), insumos=[
        ('bone', 10, 2, 5), ('red_mushroom', 8, 1, 4), ('brown_mushroom', 8, 1, 4), ('spider_eye', 7, 1, 3), ('glass_bottle', 6, 1, 3), ('gunpowder', 6, 2, 4),
        ('redstone', 6, 2, 6), ('nether_wart', 4, 1, 3), ('fermented_spider_eye', 4, 1, 1), (M + 'espetinho_goblin', 4, 1, 2)]),
    # ---------------------------------------------------------------- kobolds: mina e cristal
    'kobold_mina': dict(material=(M + 'escama_mina', 1, 2, 0.75), vezes=(3, 5), dobrao=(1, 3, 0.25), insumos=[
        ('raw_copper', 12, 2, 6), ('coal', 12, 2, 6), ('raw_iron', 8, 1, 3), ('amethyst_shard', 7, 1, 3), ('torch', 9, 3, 8), ('rail', 6, 2, 6),
        ('lapis_lazuli', 4, 1, 4), ('redstone', 5, 1, 5), ('glow_berries', 5, 1, 4), (M + 'perna_aranha', 5, 1, 2), (M + 'caldo_cristal', 3, 1, 1)]),
    'kobold_forja': dict(material=(M + 'escama_mina', 2, 4, 1), vezes=(3, 5), dobrao=(2, 4, 0.5), insumos=[
        ('copper_ingot', 12, 3, 7), ('amethyst_shard', 10, 2, 5), ('iron_ingot', 7, 1, 3), ('coal', 9, 3, 7), ('leather', 5, 1, 3), ('lapis_lazuli', 5, 2, 5),
        (M + 'caldo_cristal', 4, 1, 1)]),
    # ---------------------------------------------------------------- lizardfolk: pesca e brejo
    'lizardfolk_pesca': dict(material=(M + 'couro_escamado', 2, 4, 1), vezes=(4, 6), dobrao=(1, 4, 0.5), insumos=[
        ('cod', 10, 2, 5), ('salmon', 9, 1, 4), ('dried_kelp', 8, 2, 6), ('string', 7, 2, 4), ('lily_pad', 6, 1, 3), ('bamboo', 7, 3, 8), ('ink_sac', 5, 1, 3),
        ('fishing_rod', 4, 1, 1), (M + 'cauda_crocodilo', 6, 1, 2), (M + 'pata_caranguejo', 5, 1, 3), (M + 'moqueca_brejo', 3, 1, 1)]),
    'lizardfolk_totem': dict(material=(M + 'couro_escamado', 2, 5, 1), vezes=(4, 6), dobrao=(2, 5, 0.6), insumos=[
        ('slime_ball', 10, 1, 4), ('bone', 9, 2, 5), ('clay_ball', 7, 3, 8), ('scute', 3, 1, 2), ('sugar_cane', 6, 2, 5), ('blue_orchid', 5, 1, 3),
        ('spider_eye', 6, 1, 3), ('glass_bottle', 5, 1, 3), (M + 'cauda_crocodilo', 6, 1, 2), (M + 'moqueca_brejo', 4, 1, 1)]),
    # ---------------------------------------------------------------- anoes: metal, pedra e mesa farta
    'anao_casa': dict(material=(M + 'lingote_runico', 1, 2, 0.6), vezes=(3, 5), dobrao=(1, 3, 0.25), insumos=[
        ('coal', 11, 2, 6), ('iron_nugget', 9, 3, 8), ('iron_ingot', 6, 1, 3), ('bread', 9, 1, 4), ('honey_bottle', 6, 1, 2), ('wheat', 7, 2, 6),
        ('leather', 5, 1, 3), ('candle', 5, 1, 3), ('gold_nugget', 4, 1, 4), (M + 'torta_ana', 4, 1, 1)]),
    'anao_forja': dict(material=(M + 'lingote_runico', 1, 3, 1), vezes=(3, 5), dobrao=(1, 4, 0.4), insumos=[
        ('coal', 12, 3, 8), ('raw_iron', 10, 2, 4), ('iron_ingot', 8, 1, 4), ('stick', 6, 2, 6), ('leather', 5, 1, 3), ('flint', 5, 1, 4), ('lava_bucket', 2, 1, 1),
        ('gold_nugget', 4, 2, 6), (M + 'torta_ana', 3, 1, 1)]),
    # ---------------------------------------------------------------- elfos: arco, seda e mata
    'elfo_casa': dict(material=(M + 'seda_elfica', 1, 2, 0.65), vezes=(3, 5), dobrao=(1, 3, 0.25), insumos=[
        ('arrow', 11, 3, 9), ('string', 9, 1, 4), ('feather', 9, 2, 5), ('sweet_berries', 8, 2, 6), ('glow_berries', 5, 1, 4), ('honeycomb', 5, 1, 3),
        ('apple', 7, 1, 3), ('birch_sapling', 5, 1, 2), ('lily_of_the_valley', 4, 1, 3), ('paper', 5, 1, 4), (M + 'pao_viagem', 5, 1, 2)]),
    # ---------------------------------------------------------------- orcs: caca, couro e guerra
    'orc_tenda': dict(material=(M + 'presa_guerra', 1, 2, 0.75), vezes=(3, 5), dobrao=(1, 3, 0.3), insumos=[
        ('leather', 11, 1, 4), ('bone', 10, 2, 6), ('arrow', 8, 3, 8), ('porkchop', 7, 1, 4), ('string', 6, 1, 3), ('rabbit_hide', 5, 1, 3),
        (M + 'pele_comum', 5, 1, 2), (M + 'carne_javali', 8, 1, 3), (M + 'carne_auroque', 5, 1, 2), (M + 'ensopado_acampamento', 4, 1, 1)]),
    'orc_forja': dict(material=(M + 'presa_guerra', 1, 3, 1), vezes=(3, 5), dobrao=(1, 4, 0.4), insumos=[
        ('coal', 11, 2, 7), ('raw_iron', 10, 1, 4), ('iron_ingot', 7, 1, 3), ('leather', 8, 1, 4), ('flint', 6, 1, 4), ('dark_oak_log', 6, 2, 5), ('bone', 6, 2, 5)]),
    'orc_xama': dict(material=(M + 'presa_guerra', 2, 4, 1), vezes=(3, 5), dobrao=(2, 4, 0.5), insumos=[
        ('bone_meal', 9, 3, 8), ('bone', 9, 2, 5), ('blaze_powder', 3, 1, 2), ('red_mushroom', 7, 1, 4), ('glass_bottle', 6, 1, 3), ('redstone', 6, 2, 6),
        ('nether_wart', 5, 1, 3), (M + 'ensopado_acampamento', 4, 1, 1)]),
    # ---------------------------------------------------------------- mortos: tumbas, livros e a camara guardada
    'morto_tumba': dict(material=(M + 'osso_maldito', 1, 2, 0.75), vezes=(3, 5), dobrao=(1, 3, 0.3), insumos=[
        ('bone', 12, 2, 6), ('rotten_flesh', 10, 2, 5), ('bone_meal', 7, 2, 6), ('soul_sand', 7, 1, 4), ('string', 7, 1, 4), ('cobweb', 4, 1, 2), ('iron_nugget', 7, 2, 7),
        ('candle', 5, 1, 3), ('arrow', 6, 2, 6), ('gold_nugget', 4, 1, 5)]),
    'morto_livros': dict(material=(M + 'osso_maldito', 1, 3, 1), vezes=(3, 5), dobrao=(1, 4, 0.4), insumos=[
        ('book', 10, 1, 4), ('paper', 9, 2, 7), ('ink_sac', 6, 1, 3), ('candle', 6, 1, 4), ('soul_sand', 6, 2, 5), ('glass_bottle', 5, 1, 3), ('experience_bottle', 5, 1, 3),
        ('phantom_membrane', 3, 1, 2)]),
    'morto_tesouro': dict(material=(M + 'osso_maldito', 2, 4, 1), vezes=(3, 5), dobrao=(3, 6, 1), insumos=[
        ('gold_nugget', 9, 3, 9), ('iron_ingot', 8, 1, 4), ('bone', 8, 2, 6), ('soul_sand', 6, 2, 5), ('experience_bottle', 6, 1, 4), ('gold_ingot', 5, 1, 2), ('lapis_lazuli', 5, 2, 6)],
        premio=(0.35, [('diamond', 3, 1, 1), ('ender_pearl', 4, 1, 2), ('golden_apple', 2, 1, 1)])),
    # ---------------------------------------------------------------- exilados: carga, motor e a cabine
    'exilado_carga': dict(material=(M + 'lasca_prisma', 1, 3, 1), vezes=(4, 6), dobrao=(1, 4, 0.5), insumos=[
        ('glowstone_dust', 10, 2, 6), ('quartz', 9, 2, 6), ('bread', 8, 1, 4), ('cooked_salmon', 6, 1, 3), ('leather', 6, 1, 4), ('glass_bottle', 5, 1, 3),
        ('chorus_fruit', 5, 1, 4), ('snowball', 5, 3, 8), ('white_wool', 5, 1, 4)]),
    'exilado_motor': dict(material=(M + 'lasca_prisma', 2, 4, 1), vezes=(4, 6), dobrao=(1, 4, 0.5), insumos=[
        ('amethyst_shard', 11, 2, 6), ('redstone', 9, 2, 7), ('glowstone_dust', 9, 2, 6), ('quartz', 8, 2, 6), ('copper_ingot', 7, 2, 5), ('iron_ingot', 6, 1, 4), ('end_rod', 5, 1, 3)]),
    'exilado_tesouro': dict(material=(M + 'lasca_prisma', 3, 5, 1), vezes=(3, 5), dobrao=(3, 6, 1), insumos=[
        ('amethyst_shard', 9, 3, 7), ('ender_pearl', 6, 1, 2), ('experience_bottle', 7, 2, 5), ('quartz', 8, 3, 8), ('end_rod', 6, 1, 4), ('chorus_fruit', 6, 2, 5), ('gold_ingot', 5, 1, 3)],
        premio=(0.5, [('diamond', 4, 1, 2), ('golden_apple', 3, 1, 1), ('spyglass', 3, 1, 1)])),
}

MATERIAL = {'goblin': 'sucata_torta', 'kobold': 'escama_mina', 'lizardfolk': 'couro_escamado', 'anao': 'lingote_runico', 'elfo': 'seda_elfica', 'orc': 'presa_guerra', 'exilado': 'lasca_prisma'}
# os mesmos povos de taverna/Taverna.java, e o prato da casa
TAVERNAS = {'caneca_rachada': (('orc', 'goblin', 'elfo'), 'espetinho_goblin'), 'brasa_brejo': (('kobold', 'lizardfolk', 'elfo'), 'moqueca_brejo'),
            'ultima_estrela': (('anao', 'exilado', 'elfo'), 'pao_viagem'), 'presa_escama': (('orc', 'lizardfolk', 'anao'), 'ensopado_acampamento'),
            'sem_bandeira': (('goblin', 'kobold', 'exilado'), 'caldo_cristal')}
for _t, (_povos, _prato) in TAVERNAS.items():
    TABELAS['taverna_' + _t] = dict(material=[(M + MATERIAL[p], 1, 2) for p in _povos], vezes=(4, 6), dobrao=(2, 5, 0.75), insumos=[
        ('bread', 10, 1, 4), ('honey_bottle', 7, 1, 2), ('potato', 7, 2, 5), ('cooked_porkchop', 6, 1, 3), ('glass_bottle', 7, 1, 3), ('arrow', 6, 3, 8), ('leather', 5, 1, 3),
        ('candle', 5, 1, 3), (M + _prato, 6, 1, 2)])

# o bau da guarita da prisao, nas cidades muradas
GUARITA = {'kobold': 'kobold_mina', 'anao': 'anao_casa', 'elfos': 'elfo_casa'}


def _item(nome, peso, a, b):
    e = {'type': 'minecraft:item', 'name': nome if ':' in nome else 'minecraft:' + nome}
    if peso != 1:
        e['weight'] = peso
    if (a, b) != (1, 1):
        e['functions'] = [{'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': a, 'max': b}}]
    return e


def _monte(entradas, chance=1, vezes=1):
    p = {'rolls': vezes if isinstance(vezes, int) else {'type': 'minecraft:uniform', 'min': vezes[0], 'max': vezes[1]}, 'entries': entradas}
    if chance < 1:
        p['conditions'] = [{'condition': 'minecraft:random_chance', 'chance': chance}]
    return p


def gerar():
    for nome, t in TABELAS.items():
        m = t['material']
        montes = [_monte([_item(i, 1, a, b)]) for i, a, b in m] if isinstance(m, list) else [_monte([_item(m[0], 1, m[1], m[2])], m[3])]
        montes.append(_monte([_item(*i) for i in t['insumos']], vezes=t['vezes']))
        a, b, chance = t['dobrao']
        montes.append(_monte([_item(M + 'vintem', 1, a, b)], chance))
        if 'premio' in t:
            montes.append(_monte([_item(*i) for i in t['premio'][1]], t['premio'][0]))
        p = os.path.join(DATA, 'loot_tables/chests', nome + '.json')
        with open(p, 'w', encoding='utf-8') as fp:
            json.dump({'type': 'minecraft:chest', 'pools': montes}, fp, indent=2)


if __name__ == '__main__':
    gerar()
