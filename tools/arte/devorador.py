"""
Devorador: o bicho que cresce com o que come, os itens que saem dele e os textos.
Chamado por gerar_arte.py.
"""
import json
import math
import os
import random

import numpy as np

import criaturas as CK
import feras as FR
import materiais as MT
import mobs as MB
from arte_base import RAMPS
from criaturas import Part
from forja import ASSETS, DATA, gravar, salvar
from rustico import envelhecer

C = MB.C
MOD = 'povosdomundo:'
PI = math.pi


def devorador():
    """Quase todo boca: mandibula que arrasta no chao, dentes tortos de tamanhos diferentes, barriga pelada remendada e restos de quem ele comeu espetados nas costas."""
    rnd = random.Random(31)
    olhos = (["......", ".E..E.", "..EE..", "......"], {'E': ('flame', 2)})
    corte = (["......", "S.....", ".SS...", "...SS.", "......"], {'S': ('tripa', 2)})
    parts = [Part('body', (0, 11, 0)), Part('head', (0, 9, -5), kind='head'), Part('boca', (0, 13, -5), kind='jaw'), Part('cauda', (0, 9, 11), rot=(.5, 0, 0), kind='tail'),
             Part('espinhos', (0, 11, 0), kind='espinho'), Part('restos', (0, 11, 0), kind='espolio')] + FR._pernas(5.5, 16, -3, 8)
    cubes = [
        C('body', 'tronco', (-7, -7, -6), (14, 12, 12), 'couro', face={'east': corte}), C('body', 'garupa', (-6, -5, 5), (12, 10, 7), 'couro'),
        C('body', 'pelanca', (-6, 3, -4), (12, 6, 13), 'barriga'), C('body', 'giba', (-5, -10, -5), (10, 4, 9), 'dorso'), C('body', 'giba_2', (-3.5, -8, 3), (7, 4, 7), 'dorso'),
        C('head', 'cranio', (-6.5, -6, -11), (13, 7, 12), 'couro', face={'west': olhos, 'east': olhos}),
        C('head', 'beico', (-7, 0, -12), (14, 2, 12), 'gengiva'), C('head', 'ceu_da_boca', (-5.5, 1.4, -10), (11, 1, 10), 'garganta'),
        C('head', 'testa', (-5, -8, -8), (10, 3, 8), 'dorso'), C('head', 'nariz', (-3, -4, -13), (6, 3, 2), 'gengiva', face={'south': (["......", ".N..N.", "......"], {'N': ('breu', 0)})}),
        C('head', 'sobrolho_e', (-7.5, -5.5, -9), (2, 2, 6), 'dorso', pose=(0, 0, 0, .15, 0, 0)), C('head', 'sobrolho_d', (5.5, -5.5, -9), (2, 2, 6), 'dorso', pose=(0, 0, 0, .15, 0, 0)),
        C('boca', 'queixo', (-7.5, 0, -14), (15, 4, 15), 'couro'), C('boca', 'gengiva', (-7, -1.4, -13.4), (14, 2, 13), 'gengiva'),
        C('boca', 'lingua', (-3, -2, -12), (6, 1, 10), 'lingua'), C('boca', 'lingua_2', (-2.5, -1.8, -17), (5, 1, 6), 'lingua', pose=(0, 0, 0, .12, 0, 0)), C('boca', 'papo', (-6, 3, -9), (12, 3, 9), 'barriga'),
        C('cauda', 'rabo', (-2, 0, 0), (4, 7, 4), 'couro'), C('cauda', 'rabo_2', (-1, 6, .5), (2, 5, 2), 'dorso'),
    ]
    for i, x in enumerate((-6.6, -4.4, -2.2, .4, 2.8, 5)):                # dentes de cima, de comprimentos diferentes
        cubes.append(C('head', f'dente_c{i}', (x, 1, -11.8), (2 - i % 2, (3, 5, 2, 4, 3, 5)[i], 2), 'dente'))
    for i, (x, h) in enumerate(((-7, 6), (-4.6, 3), (-1.4, 4), (1.2, 2), (3.2, 4), (5.4, 7))):      # os de baixo passam por fora
        cubes.append(C('boca', f'dente_b{i}', (x, -h, -13.8), (2, h, 2), 'dente', pose=(0, 0, 0, -.10, 0, 0)))
    for s in (-1, 1):
        n = 'ed'[s > 0]
        for i, z in enumerate((-9, -6, -3)):
            cubes.append(C('head', f'dente_l{i}{n}', (s * 6.4 - .75, 1, z), (1, 3 - i % 2, 2), 'dente'))
        cubes += [C('head', f'orelha_{n}', (-1, -5, -1), (2, 6, 3), 'dorso', pose=(s * 6, -5, -2, 0, 0, s * .6)), C('boca', f'presa_{n}', (-1, -8, -1), (2, 8, 2), 'dente', pose=(s * 7.4, 0, -8, 0, 0, s * .22))]
    for leg in ('perna_fe', 'perna_fd', 'perna_te', 'perna_td'):
        frente = leg[6] == 'f'
        cubes += [C(leg, 'coxa', (-2.5, -5, -2.5), (5, 8, 5), 'couro'), C(leg, 'pe', (-3, 3, -4), (6, 5, 6), 'dorso' if frente else 'couro')]
        for k in (-1, 0, 1):
            cubes.append(C(leg, f'garra_{k}', (k * 2 - .7, 6, -5.4), (1, 2, 2), 'dente'))
    for i, (z, h) in enumerate(((-4, 5), (-1, 7), (2, 6), (5, 5), (8, 4))):  # crescem do terceiro estagio em diante
        cubes.append(C('espinhos', f'espinho_{i}', (-1, -h, -1), (2, h, 2), 'dente', pose=(rnd.uniform(-1.5, 1.5), -9 + max(0, i - 2) * 1.6, z, -.35, 0, 0)))
    cubes += [      # do quarto em diante: flechas, uma cerca, um escudo e uma espada que ninguem veio buscar
        C('restos', 'flecha_1', (-.5, -9, -.5), (1, 9, 1), 'madeira', pose=(-5, -7, -2, 0, 0, -.6)), C('restos', 'pena_1', (-1.5, -10.6, -.5), (3, 3, 1), 'pena', pose=(-5, -7, -2, 0, 0, -.6)),
        C('restos', 'flecha_2', (-.5, -8, -.5), (1, 8, 1), 'madeira', pose=(4, -6, 6, 0, 0, .5)), C('restos', 'pena_2', (-1.5, -9.6, -.5), (3, 3, 1), 'pena', pose=(4, -6, 6, 0, 0, .5)),
        C('restos', 'lamina', (-1, -12, -.5), (2, 11, 1), 'ferro', pose=(3.4, -8, 1, 0, 0, .45)), C('restos', 'guarda', (-2.5, -13, -1), (5, 1, 2), 'ferro', pose=(3.4, -8, 1, 0, 0, .45)), C('restos', 'cabo', (-.7, -16, -.7), (1, 3, 1), 'madeira', pose=(3.4, -8, 1, 0, 0, .45)),
        C('restos', 'escudo', (-.5, -4, -4), (1, 9, 7), 'madeira', pose=(-7.4, -1, 5, .3, 0, 0)), C('restos', 'umbigo', (-1.2, -.8, -1.6), (1, 3, 3), 'ferro', pose=(-7.4, -1, 5, .3, 0, 0)),
        C('restos', 'osso', (-.8, -7, -.8), (2, 7, 2), 'dente', pose=(-2, -9, 4, -.7, 0, 0)), C('restos', 'corda', (-7.5, -3, -1), (15, 1, 1), 'madeira'),
    ]
    pal = [dict(couro='courobreu', dorso='breu', barriga='mortoroxo', gengiva='tripa', garganta='breu', lingua='rubra', dente='bone', madeira='darkwood', pena='mortopalido', ferro='ferrugem'),
           dict(couro='couraca', dorso='courobreu', barriga='mortopalido', gengiva='tripa', garganta='breu', lingua='rubra', dente='bone', madeira='darkwood', pena='mortopalido', ferro='ferrugem'),
           dict(couro='breu', dorso='couropedra', barriga='tripa', gengiva='tripa', garganta='breu', lingua='rubra', dente='podre', madeira='wood', pena='redcloth', ferro='ferrugem')]
    return CK.Bicho('devorador', 'devorador', parts, cubes, pal, scale=(1.0, 1.0, 1.0), hitbox=(1.2, 1.2), folha=256)


# ------------------------------------------------------------------ itens
def dente():
    im, osso = np.zeros((32, 32, 4)), RAMPS['bone']
    for i in range(90):
        t = i / 89
        cx, cy, r = 8 + t * 15 - math.sin(t * PI) * 5, 27 - t * 22, 5 * (1 - t) ** .7 + .4
        for j in np.arange(-r, r + .1, .4):
            m = RAMPS['tripa'] if t < .16 else osso
            FR._ponto(im, round(cx + j), round(cy + j * .4), m[int(np.clip(round(3.4 - j * .7 - t * .5), 0, 4))])
    return MT._contorno(envelhecer(im, 1710, escala=1, tom=1.0, rachas=.9, contraste=.5))


def bucho():
    """Estomago costurado, com a boca amarrada e uns dentes que sobraram."""
    im, carne, linha = np.zeros((32, 32, 4)), RAMPS['tripa'], RAMPS['straw']
    for y in range(32):
        for x in range(32):
            dx, dy = (x - 15 - (y - 18) * .12) / 11.5, (y - 20) / 9.5
            if dx * dx + dy * dy <= 1 + .1 * math.sin(math.atan2(dy, dx) * 5):
                veia = math.sin(x * .9 + math.sin(y * .7) * 2) > .86
                im[y, x] = (*carne[int(np.clip(round(3.2 - dx * 1.2 - dy * 1.3 - veia * 1.4), 0, 4))], 255)
    for y in range(4, 13):
        r = 2.4 + abs(y - 9) * .55
        for x in range(32):
            if abs(x - 18) <= r:
                im[y, x] = (*carne[int(np.clip(round(3 - (x - 18) * .5), 0, 4))], 255)
    for x in range(14, 23):
        im[9, x] = (*linha[3], 255); im[10, x] = (*linha[1], 255)
    for k in range(6):
        FR._ponto(im, 9 + k * 2, 17 + k, linha[4]); FR._ponto(im, 10 + k * 2, 16 + k, linha[2]); FR._ponto(im, 8 + k * 2, 18 + k, linha[2])
    for x in (15, 18, 21):
        FR._ponto(im, x, 3, RAMPS['bone'][4]); FR._ponto(im, x, 2, RAMPS['bone'][3])
    return MT._contorno(envelhecer(im, 1720, escala=1, tom=1.0, rachas=.4, contraste=.45))


def maca():
    """Tronco escuro com dentes cravados e amarrados com tripa."""
    im, pau, osso, tira = np.zeros((32, 32, 4)), RAMPS['darkwood'], RAMPS['bone'], RAMPS['tripa']
    for i in range(120):
        t = i / 119
        cx, cy, r = 4 + t * 21, 28 - t * 21, 1.1 if t < .5 else 1.1 + math.sin((t - .5) * 2 * PI * .62) * 3.6
        for j in np.arange(-r, r + .1, .4):
            m = tira if t < .22 and i % 9 < 5 or .50 < t < .55 or .78 < t < .82 else pau
            FR._ponto(im, round(cx + j * .7), round(cy + j * .7), m[int(np.clip(round(2.6 - j * .5), 0, 4))])
    for x, y, dx, dy, n in ((17, 12, -1, -.7, 5), (21, 8, -.7, -1, 5), (26, 5, .5, -1, 4), (28, 10, 1, .2, 4), (25, 15, 1, .7, 5), (21, 19, .7, 1, 5)):
        for k in range(n):
            for w in range(3 if k < n - 3 else 2 if k < n - 1 else 1):
                FR._ponto(im, round(x + dx * k + w * (dy != -1)), round(y + dy * k), osso[int(np.clip(2 + k // 1 - w, 1, 5))])
    return MT._contorno(envelhecer(im, 1730, escala=1, tom=1.0, rachas=.6, contraste=.5))


# ------------------------------------------------------------------ textos
E, I, D, V = 'entity.povosdomundo.', 'item.povosdomundo.', 'tooltip.povosdomundo.', 'devorador.povosdomundo.'
TEXTOS = {
    'pt_br': {
        E + 'devorador': 'Devorador', I + 'ovo_devorador': 'Ovo Gerador de Devorador', D + 'ovo_devorador': 'Por enquanto, cabe no colo.',
        I + 'dente_devorador': 'Dente de Devorador', D + 'dente_devorador': 'Ainda tenta morder.',
        I + 'bucho_devorador': 'Bucho sem Fundo', D + 'bucho_devorador': 'Use para engolir a comida da mochila (a da barra fica). Quando a fome aperta, ele alimenta você sozinho.',
        I + 'maca_dentes': 'Maça de Dentes', D + 'maca_dentes': 'Continua com fome: quanto mais mata, mais forte bate.',
        V + 'barra': '%s, estágio %s de 5',
        V + 'cresceu.2': 'Os bichos daqui estão sumindo. Alguma coisa anda comendo bem.', V + 'cresceu.3': 'O Devorador cresceu. Já não foge de ninguém.',
        V + 'cresceu.4': 'O Devorador está enorme. Cerca nenhuma segura.', V + 'cresceu.5': 'O Devorador está adulto. O que ele guarda na barriga vale uma fortuna.',
        V + 'rumo': 'O Devorador sentiu o cheiro de %s, a %s blocos daqui!', V + 'chegou': 'O Devorador chegou a %s!', V + 'fartou': 'O Devorador comeu até se fartar em %s e sumiu debaixo da terra.',
        V + 'salvou': '%s viu quem parou o Devorador.', V + 'engasgou': 'O Devorador engasgou! Bata agora.',
        V + 'bucho.comeu': 'O bucho engoliu tudo: %s de %s.', V + 'bucho.cheio': 'O bucho está cheio.', V + 'bucho.nada': 'Não há comida na mochila.', V + 'bucho.tem': 'Guardado: %s de %s',
        V + 'maca.cresceu': 'A maça está mais forte: +%s de dano.', V + 'maca.conta': '+%s de dano. Próximo: %s de %s mortes.', V + 'maca.cheia': '+%s de dano. Está satisfeita.',
    },
    'en_us': {
        E + 'devorador': 'Devourer', I + 'ovo_devorador': 'Devourer Spawn Egg', D + 'ovo_devorador': 'For now, it fits in your lap.',
        I + 'dente_devorador': 'Devourer Tooth', D + 'dente_devorador': 'Still trying to bite.',
        I + 'bucho_devorador': 'Bottomless Belly', D + 'bucho_devorador': 'Use to swallow the food in your backpack (the hotbar is spared). When you get hungry, it feeds you by itself.',
        I + 'maca_dentes': 'Tooth Mace', D + 'maca_dentes': 'Still hungry: the more it kills, the harder it hits.',
        V + 'barra': '%s, stage %s of 5',
        V + 'cresceu.2': 'The animals here are vanishing. Something is eating well.', V + 'cresceu.3': 'The Devourer grew. It no longer runs from anyone.',
        V + 'cresceu.4': 'The Devourer is huge. No fence can hold it.', V + 'cresceu.5': 'The Devourer is full grown. What it keeps in its belly is worth a fortune.',
        V + 'rumo': 'The Devourer caught the scent of %s, %s blocks away!', V + 'chegou': 'The Devourer has reached %s!', V + 'fartou': 'The Devourer ate its fill in %s and vanished underground.',
        V + 'salvou': '%s saw who stopped the Devourer.', V + 'engasgou': 'The Devourer is choking! Strike now.',
        V + 'bucho.comeu': 'The belly swallowed it all: %s of %s.', V + 'bucho.cheio': 'The belly is full.', V + 'bucho.nada': 'There is no food in the backpack.', V + 'bucho.tem': 'Stored: %s of %s',
        V + 'maca.cresceu': 'The mace got stronger: +%s damage.', V + 'maca.conta': '+%s damage. Next: %s of %s kills.', V + 'maca.cheia': '+%s damage. It is satisfied.',
    },
}


def gerar():
    for nome, im in {'dente_devorador': dente(), 'bucho_devorador': bucho(), 'maca_dentes': maca()}.items():
        salvar(im, 'item', nome + '.png')
        gravar(os.path.join(ASSETS, f'models/item/{nome}.json'), {'parent': 'item/handheld' if nome == 'maca_dentes' else 'item/generated', 'textures': {'layer0': MOD + 'item/' + nome}})
    gravar(os.path.join(ASSETS, 'models/item/ovo_devorador.json'), {'parent': 'minecraft:item/template_spawn_egg'})
    gravar(os.path.join(DATA, 'recipes/maca_dentes.json'), {'type': 'minecraft:crafting_shaped', 'category': 'equipment', 'pattern': ['DDD', 'DPD', ' C '], 'key': {
        'D': {'item': MOD + 'dente_devorador'}, 'P': {'item': 'minecraft:iron_block'}, 'C': {'item': MOD + 'presa_guerra'}}, 'result': {'item': MOD + 'maca_dentes'}})
    gravar(os.path.join(DATA, 'weapon_attributes/maca_dentes.json'), {'parent': 'bettercombat:mace'})
    gravar(os.path.join(DATA, 'loot_tables/entities/devorador.json'), {'type': 'minecraft:entity', 'pools': []})
    achado = lambda item, peso, a=1, b=1: {'type': 'minecraft:item', 'name': item if ':' in item else 'minecraft:' + item, 'weight': peso, 'functions': [{'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': a, 'max': b}}]}
    gravar(os.path.join(DATA, 'loot_tables/gameplay/barriga_devorador.json'), {'type': 'minecraft:chest', 'pools': [{'rolls': 1, 'entries': [
        achado('leather', 10, 2, 5), achado('iron_ingot', 14, 2, 6), achado('gold_ingot', 10, 2, 5), achado(MOD + 'vintem', 14, 3, 8), achado('diamond', 6, 1, 3), achado('golden_apple', 5, 1, 2), achado('saddle', 4), achado('name_tag', 4),
        achado('experience_bottle', 8, 3, 8), achado('enchanted_golden_apple', 1), achado(MOD + 'sucata_torta', 6, 2, 5), achado(MOD + 'lingote_runico', 5, 1, 3), achado(MOD + 'presa_guerra', 5, 1, 3), achado(MOD + 'osso_maldito', 5, 1, 3)]}]})
    gravar(os.path.join(DATA, 'tags/items/indigesto.json'), {'values': ['minecraft:' + i for i in ('pufferfish', 'spider_eye', 'fermented_spider_eye', 'poisonous_potato', 'magma_block')]})
    for lang, t in TEXTOS.items():
        p = os.path.join(ASSETS, 'lang', lang + '.json')
        d = json.load(open(p, encoding='utf-8'))
        d.update(t)
        json.dump(d, open(p, 'w', encoding='utf-8'), ensure_ascii=False, indent=2)
