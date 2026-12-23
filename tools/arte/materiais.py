"""
Material de cada povo, bussolas dos reinos, receitas (sempre com algo do jogo base), tabelas de itens dos guerreiros e as tags.
"""
import json
import math
import os

import numpy as np

from arte_base import RAMPS, sprite
import sprites_2d as S2
from rustico import envelhecer

MOD = 'povosdomundo:'
POVOS = ('goblin', 'kobold', 'lizardfolk', 'anao', 'elfo', 'orc', 'morto', 'exilado')
MATERIAL = {'goblin': 'sucata_torta', 'kobold': 'escama_mina', 'lizardfolk': 'couro_escamado', 'anao': 'lingote_runico',
            'elfo': 'seda_elfica', 'orc': 'presa_guerra', 'morto': 'osso_maldito', 'exilado': 'lasca_prisma'}

DESENHOS = {
    'sucata_torta': (["................",
                      "........SSSS....",
                      ".....SSSSSSSS...",
                      "...SSSSRRSSSSS..",
                      "...SSRRRRRSSSS..",
                      "..SSSRR..RSSS...",
                      "..SSSR...SSS....",
                      "..SCCSS.SSS.....",
                      "...CCCSSSS......",
                      "...SCCSSSRR.....",
                      "....SSS.SSRRR...",
                      "....SS...SSRRS..",
                      ".....S....SSSS..",
                      "...........SS...",
                      "................",
                      "................"], {'S': 'dsteel', 'R': 'ferrugem', 'C': 'copper'}),
    'escama_mina': (["................",
                     "......CCC.......",
                     "....CCCCCCC.....",
                     "...CCCCCCCCC....",
                     "...CCCAACCCC....",
                     "...CCAAAACCC....",
                     "...CCCAACCDDD...",
                     "....CCCCCDDDDD..",
                     "....CCCCDDDDDDD.",
                     ".....CCCDDDDDDD.",
                     "......CCDDDDDDD.",
                     ".......CDDDDDD..",
                     "........DDDDD...",
                     ".........DDD....",
                     "..........D.....",
                     "................"], {'C': 'copper', 'D': 'brownleather', 'A': 'amethyst'}),
    'couro_escamado': (["................",
                        "..ZZ......ZZ....",
                        "..ZZZZ..ZZZZ....",
                        "...ZZZZZZZZ.....",
                        "...ZZCZZZZZ.....",
                        "..ZZZCCZZZZZ....",
                        "..ZZZZCZZZZZZ...",
                        ".ZZZZZCCZZZZZZ..",
                        ".ZZZZZZCZZZZZZ..",
                        "..ZZZZZCZZZZZ...",
                        "..ZZZZZCCZZZ....",
                        "...ZZZZZCZZZ....",
                        "..ZZZZZZZZZZZ...",
                        "..ZZZ..ZZ.ZZZ...",
                        "...Z....Z..ZZ...",
                        "................"], {'Z': 'scales', 'C': 'lizardcrest'}),
    'lingote_runico': (["................",
                        "................",
                        "................",
                        "......SSSSSSS...",
                        "....SSSSSSSSSS..",
                        "..SSSSSRSSSSSGG.",
                        ".SSSSSRRRSSSGGG.",
                        ".DSSSSSRSSSGGGD.",
                        ".DDSSSRSRSGGDDD.",
                        ".DDDSSSSSGDDDD..",
                        ".DDDDDDDGDDDD...",
                        "..DDDDDDGDD.....",
                        "...DDDDDG.......",
                        "................",
                        "................",
                        "................"], {'S': 'steel', 'D': 'dsteel', 'G': 'gold', 'R': 'rune'}),
    'seda_elfica': (["................",
                     "....WWWWWWW.....",
                     "...WWWWWWWWW....",
                     "....LLSLLSL.....",
                     "....SLLSLLS.....",
                     "....LSLLSLL.....",
                     "....LLSLLSL.S...",
                     "....SLLSLLS..S..",
                     "....LSLLSLL..S..",
                     "....LLSLLSLSS...",
                     "....SLLSLLS.....",
                     "...WWWWWWWWW....",
                     "....WWWWWWW.....",
                     "................",
                     "................",
                     "................"], {'W': 'wood', 'L': 'cloth', 'S': 'silver'}),
    'presa_guerra': (["................",
                      "...........BB...",
                      "............BB..",
                      ".............BB.",
                      ".............BB.",
                      "............BBB.",
                      "...........BBBB.",
                      "..........BBBB..",
                      "........BBBBB...",
                      "......RRBBBB....",
                      "....RRRRBB......",
                      "...DDRRRR.......",
                      "..DDDDR.R.......",
                      "..DDDD..RR......",
                      "...DD....R......",
                      "................"], {'B': 'bone', 'R': 'redcloth', 'D': 'dsteel'}),
    'osso_maldito': (["................",
                      "...........BB...",
                      "..........BBBB..",
                      "..........BBBBB.",
                      ".........BBBBBB.",
                      "........BABBBB..",
                      ".......BBAB.....",
                      "......BAAB......",
                      ".....BBAB.......",
                      "....BABB........",
                      "..BBBAB.........",
                      ".BBBBBB.........",
                      ".BBBBB..........",
                      "..BBBB..........",
                      "...BB...........",
                      "................"], {'B': 'bone', 'A': 'alma'}),
    'lasca_prisma': (["................",
                      "..........P.....",
                      ".........PPP....",
                      "........PPPP....",
                      ".......PPPPP....",
                      "...G...PPPPP....",
                      "...GG.PPPPP.....",
                      "..GGG.PPPPP.....",
                      "..GGGPPPPP......",
                      "...GGPPPPP..G...",
                      "....PPPPP..GG...",
                      "....PPPPPOOGG...",
                      "...OOPPPOOOO....",
                      "...OOOOOOOO.....",
                      ".....OOOO.......",
                      "................"], {'P': 'prisma', 'G': 'exilroxo', 'O': 'gold'}),
}


def _contorno(im):
    cheio = im[..., 3] > 127
    im[~cheio] = 0
    im[cheio, 3] = 255
    return im


def material(nome, k):
    txt, cores = DESENHOS[nome]
    return _contorno(envelhecer(np.array(sprite(txt, cores)), 910 + k, tom=1.0, rachas=0.5, contraste=0.8))


# ------------------------------------------------------------------ bussolas
CAIXA = {'goblin': ('ferrugem', 'copper'), 'kobold': ('copper', 'amethyst'), 'lizardfolk': ('scales', 'bone'), 'anao': ('steel', 'gold'),
         'elfo': ('silver', 'cloth'), 'orc': ('dsteel', 'redcloth'), 'morto': ('mortalha', 'alma'), 'exilado': ('gold', 'prisma')}
ANGULOS = 16
CENTRO = (15.5, 16.5)


def caixa(povo, k):
    """32x32: aro do povo, mostrador escuro com marcas e uma gema na tampa."""
    aro, det = (RAMPS[m] for m in CAIXA[povo])
    im = np.zeros((32, 32, 4))
    cx, cy = CENTRO
    for y in range(32):
        for x in range(32):
            dx, dy = x - cx, (y - cy) * 1.05
            r, a = math.hypot(dx, dy), math.atan2(dy, dx)
            if r > 13.2:
                continue
            luz = -(dx + dy) / max(1e-6, r) / 1.42
            if r > 9.2:
                v = (len(aro) - 1) * (0.48 + 0.34 * luz * (1 if r > 11.2 else -1))
                cor = aro[int(max(0, min(len(aro) - 1, round(v))))]
                if r > 12.4:
                    cor = aro[0]
            else:
                cor = np.array((38, 34, 40)) * (1.0 - 0.28 * luz) + (6 if r < 4 else 0)
                volta = (math.degrees(a) + 360) % 45
                if r > 7.6 and min(volta, 45 - volta) < 6:
                    cor = det[len(det) - 2]
            im[y, x] = (*cor[:3], 255)
    for x, y, i in ((15, 1, -1), (16, 1, -2), (14, 2, -2), (15, 2, -1), (16, 2, -2), (17, 2, 1), (15, 3, -2), (16, 3, 1)):
        im[y, x] = (*det[i], 255)
    for gx, gy in ((4, 10), (27, 10), (4, 23), (27, 23)):             # rebites
        im[gy, gx] = (*det[-2], 255)
        im[gy + 1, gx] = (*aro[0], 255)
    im = envelhecer(im, 940 + k, escala=1, tom=0.95, rachas=1.3, contraste=0.8)
    return _contorno(im)


def agulha(n):
    """Ponta para cima no angulo 0, girando no sentido do relogio."""
    im = np.zeros((32, 32, 4))
    g = 2 * math.pi * n / ANGULOS
    vx, vy = math.sin(g), -math.cos(g)
    cx, cy = CENTRO
    for y in range(32):
        for x in range(32):
            dx, dy = x - cx, y - cy
            ao_longo, de_lado = dx * vx + dy * vy, dx * -vy + dy * vx
            if -6.2 <= ao_longo <= 7.6:
                larg = 1.9 * (1 - max(0, ao_longo) / 8.6) if ao_longo > 0 else 1.5 * (1 + ao_longo / 8.6)
                if abs(de_lado) <= larg:
                    if ao_longo > 0:
                        im[y, x] = (226, 62, 44, 255) if de_lado < 0 else (164, 30, 30, 255)
                    else:
                        im[y, x] = (196, 198, 204, 255) if de_lado < 0 else (126, 128, 140, 255)
            if math.hypot(dx, dy) < 1.5:
                im[y, x] = (240, 214, 120, 255)
    return im


# ------------------------------------------------------------------ receitas: (desenho, letras alem de M = material do povo)
def _v(x):
    return 'minecraft:' + x


BASE = {  # peca do jogo que vira a do povo, e o reforco (tambem do jogo) de cada um
    'goblin': ('leather', 'iron_nugget'), 'kobold': ('iron', 'copper_ingot'), 'lizardfolk': ('iron', 'slime_ball'), 'anao': ('iron', 'gold_ingot'),
    'elfo': ('diamond', 'emerald'), 'orc': ('diamond', 'iron_ingot'), 'morto': ('diamond', 'soul_sand'), 'exilado': ('diamond', 'amethyst_block')}
NOME_BASE = {'capacete': 'helmet', 'peitoral': 'chestplate', 'calcas': 'leggings', 'botas': 'boots'}
CORTE = {'capacete': ['MXM', ' B '], 'peitoral': ['MXM', 'MBM'], 'calcas': ['MBM', 'X X', 'M M'], 'botas': ['MBM', 'X X']}

ARMAS = {
    'adaga_serrilhada': ('goblin', [' M', 'XM', 'P '], {'X': _v('flint'), 'P': _v('stick')}),
    'clava_sucata': ('goblin', ['MNM', ' M ', ' P '], {'N': _v('iron_nugget'), 'P': _v('stick')}),
    'cajado_osso': ('goblin', [' B ', ' M ', ' P '], {'B': _v('skeleton_skull'), 'P': _v('stick')}),
    'arco_goblin': ('goblin', [' MS', 'P S', ' MS'], {'P': _v('stick'), 'S': _v('string')}),
    'lanca_cobre': ('kobold', ['  C', ' M ', 'P  '], {'C': _v('copper_block'), 'P': _v('stick')}),
    'cajado_cristal': ('kobold', [' A ', ' M ', ' P '], {'A': _v('amethyst_cluster'), 'P': _v('stick')}),
    'adaga_kobold': ('kobold', [' C', 'MC', 'P '], {'C': _v('copper_ingot'), 'P': _v('stick')}),
    'zarabatana': ('lizardfolk', ['BMB', 'B B', '  B'], {'B': _v('bamboo')}),
    'cajado_totem': ('lizardfolk', ['FMF', ' L ', ' L '], {'F': _v('feather'), 'L': _v('mangrove_log')}),
    'maca_casco': ('lizardfolk', ['CMC', ' C ', ' P '], {'C': _v('scute'), 'P': _v('stick')}),
    'besta_ana': ('anao', ['MIM', 'SCS', ' M '], {'I': _v('iron_block'), 'S': _v('string'), 'C': _v('crossbow')}),
    'martelo_forja': ('anao', ['IMI', ' P ', ' P '], {'I': _v('iron_block'), 'P': _v('blaze_rod')}),
    'martelo_guerra': ('anao', ['IMI', 'IMI', ' P '], {'I': _v('iron_block'), 'P': _v('stick')}),
    'adaga_elfica': ('elfo', [' D', 'MD', 'P '], {'D': _v('diamond'), 'P': _v('stick')}),
    'espada_elfica': ('elfo', ['  D', 'MD ', 'EM '], {'D': _v('diamond'), 'E': _v('emerald')}),
    'cajado_mago': ('elfo', ['LEL', ' M ', ' P '], {'L': _v('glow_lichen'), 'E': _v('emerald_block'), 'P': _v('stick')}),
    'machado_duplo': ('orc', ['IMI', 'ILI', ' L '], {'I': _v('iron_block'), 'L': _v('dark_oak_log')}),
    'arco_orc': ('orc', [' MS', 'I S', ' MS'], {'I': _v('iron_ingot'), 'S': _v('string')}),
    'cajado_presas': ('orc', ['MKM', ' P ', ' P '], {'K': _v('skeleton_skull'), 'P': _v('lightning_rod')}),
    'cutelo_cripta': ('morto', ['II', 'MI', 'B '], {'I': _v('iron_ingot'), 'B': _v('bone')}),
    'arco_ossos': ('morto', [' MS', 'B S', ' MS'], {'B': _v('bone_block'), 'S': _v('string')}),
    'cajado_almas': ('morto', ['MLM', ' M ', ' B '], {'L': _v('soul_lantern'), 'B': _v('bone')}),
    'martelo_prisma': ('exilado', ['GMG', 'GMG', ' I '], {'G': _v('gold_block'), 'I': _v('netherite_ingot')}),
    'arco_prisma': ('exilado', [' MS', 'G S', ' MS'], {'G': _v('gold_block'), 'S': _v('string')}),
    'cajado_luz': ('exilado', ['MEM', ' G ', ' G '], {'E': _v('end_crystal'), 'G': _v('gold_ingot')}),
}

# de cada povo, quanto o guerreiro costuma deixar e o que mais cai (do jogo)
DESPOJO = {'goblin': [('iron_nugget', 0, 3)], 'kobold': [('coal', 0, 2)], 'lizardfolk': [('cod', 0, 1)], 'anao': [('raw_iron', 0, 2)],
           'elfo': [('arrow', 0, 3)], 'orc': [('leather', 0, 2)], 'exilado': [('glowstone_dust', 0, 3)]}


def _gravar(p, d):
    os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, 'w', encoding='utf-8') as fp:
        json.dump(d, fp, indent=2, ensure_ascii=False)


def _receita(data, nome, desenho, letras, saida, categoria='equipment', n=1):
    chave = {k: {'item': v} for k, v in letras.items() if any(k in l for l in desenho)}
    _gravar(os.path.join(data, 'recipes', nome + '.json'), {
        'type': 'minecraft:crafting_shaped', 'category': categoria, 'pattern': desenho, 'key': chave,
        'result': {'item': saida, **({'count': n} if n > 1 else {})}})


def receitas(data):
    for p in POVOS:
        base, reforco = BASE[p]
        for s, corte in CORTE.items():
            nome = f'{s}_{p}'
            velha = nome in ('botas_kobold', 'calcas_lizardfolk', 'peitoral_anao', 'capacete_elfo')      # estas ja tinham a do Emblema: ficam as duas
            _receita(data, nome + ('_material' if velha else ''), corte, {'M': MOD + MATERIAL[p], 'X': _v(reforco), 'B': _v(f'{base}_{NOME_BASE[s]}')}, MOD + nome)
        _receita(data, f'bussola_{p}', [' M ', 'RCR', ' M '], {'M': MOD + MATERIAL[p], 'R': _v('redstone'), 'C': _v('compass')}, f'{MOD}bussola_{p}')
    for arma, (povo, desenho, letras) in ARMAS.items():
        _receita(data, arma, desenho, {'M': MOD + MATERIAL[povo], **letras}, MOD + arma)
    _receita(data, 'sucata_torta', ['NCN', ' G '], {'N': _v('iron_nugget'), 'C': _v('copper_ingot'), 'G': _v('gravel')}, MOD + 'sucata_torta', 'misc')


def _entrada(item, a, b, chance=None):
    e = {'type': 'minecraft:item', 'name': item, 'functions': [
        {'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': a, 'max': b}},
        {'function': 'minecraft:looting_enchant', 'count': {'type': 'minecraft:uniform', 'min': 0, 'max': 1}}]}
    pool = {'rolls': 1, 'entries': [e]}
    if chance:
        pool['conditions'] = [{'condition': 'minecraft:random_chance_with_looting', 'chance': chance, 'looting_multiplier': 0.08}]
    return pool


def despojos(data, guerreiros):
    """guerreiros: [(id, povo)]. Nos que ja tinham tabela, so acrescenta o material."""
    pasta = os.path.join(data, 'loot_tables/entities')
    for gid, povo in guerreiros + [('campeao_' + p, p) for p in POVOS]:
        p = os.path.join(pasta, gid + '.json')
        campeao = gid.startswith('campeao_')
        if os.path.exists(p) and (campeao or povo == 'morto'):
            d = json.load(open(p, encoding='utf-8'))
            d['pools'] = [q for q in d['pools'] if q['entries'][0].get('name') != MOD + MATERIAL[povo]]
        else:
            d = {'type': 'minecraft:entity', 'pools': [_entrada(_v(i), a, b) for i, a, b in DESPOJO[povo]]}
        d['pools'].append(_entrada(MOD + MATERIAL[povo], 4, 7) if campeao else _entrada(MOD + MATERIAL[povo], 1, 2, 0.45))
        _gravar(p, d)


def tags(data):
    p = os.path.join(data, 'tags/items/pecas_com_encaixe.json')
    _gravar(p, {'replace': False, 'values': sorted([MOD + 'escudo_goblin'] + [f'{MOD}{s}_{p}' for p in POVOS for s in CORTE])})
    _gravar(os.path.join(os.path.dirname(data), 'forge/tags/items/armors.json'), {'replace': False, 'values': sorted(f'{MOD}{s}_{p}' for p in POVOS for s in CORTE)})


def gerar(modelos, texturas, data, guerreiros, salvar):
    for k, p in enumerate(POVOS):
        nome = MATERIAL[p]
        salvar(material(nome, k), os.path.join(texturas, nome + '.png'))
        _gravar(os.path.join(modelos, nome + '.json'), {'parent': 'item/generated', 'textures': {'layer0': f'{MOD}item/{nome}'}})
        salvar(caixa(p, k), os.path.join(texturas, f'bussola_{p}.png'))
        camadas = lambda n: {'parent': 'item/generated', 'textures': {'layer0': f'{MOD}item/bussola_{p}', 'layer1': f'{MOD}item/bussola_agulha_{n:02d}'}}
        for n in range(1, ANGULOS):
            _gravar(os.path.join(modelos, f'bussola_{p}_{n:02d}.json'), camadas(n))
        raiz = camadas(0)
        raiz['overrides'] = [{'predicate': {'angle': 0.0}, 'model': f'{MOD}item/bussola_{p}'}] + [
            {'predicate': {'angle': (n - 0.5) / ANGULOS}, 'model': f'{MOD}item/bussola_{p}_{n:02d}'} for n in range(1, ANGULOS)] + [
            {'predicate': {'angle': (ANGULOS - 0.5) / ANGULOS}, 'model': f'{MOD}item/bussola_{p}'}]
        _gravar(os.path.join(modelos, f'bussola_{p}.json'), raiz)
    for n in range(ANGULOS):
        salvar(agulha(n), os.path.join(texturas, f'bussola_agulha_{n:02d}.png'))
    receitas(data)
    despojos(data, guerreiros)
    tags(data)
