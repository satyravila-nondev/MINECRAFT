"""
Guardioes da mata: a Casco-Ilha, o Fruto do Colosso, a clareira onde ela dorme e os textos.
Chamado por gerar_arte.py. Medidas do casco iguais as de mata/CascoIlha.java (4 unidades do modelo = 1 bloco).
"""
import json
import math
import os
import random

import numpy as np

import criaturas as CK
import estruturas as ES
import materiais as MT
from arte_base import RAMPS
from criaturas import Part
from forja import ASSETS, DATA, gravar, salvar
from mobs import C
from rustico import envelhecer

MOD = 'povosdomundo:'
CAMADAS = [(28, 12, 0), (22, 0, -8), (16, -8, -16)]        # raio, y de baixo e y de cima, em unidades do modelo


# ------------------------------------------------------------------ bicho
def casco_ilha():
    """Jabuti do tamanho de um morro: tres degraus de casco rachado cobertos de musgo, cipos dos lados e atras, patas de elefante."""
    rnd = random.Random(77)
    placa = (["......D.......", ".....D........", "..DDDD........", ".D...DD.......", "......D...D...", "......DDDD....", ".....D....D...", "....D.........", "...D.........."], {'D': ('couraca', 0)})
    olho = (["..BBBB..", ".BLLLLB.", "BLLBBLLB", "BLLBBLLB", ".BLLLLB.", "..BBBB.."], {'B': ('breu', 0), 'L': ('amberglass', 3)})
    parts = [Part('body', (0, 0, 0)), Part('head', (0, 8, -26), kind='head'), Part('cauda', (0, 8, 26), rot=(0.35, 0, 0), kind='tail'),
             Part('perna_fe', (-17, 9, -17), kind='leg'), Part('perna_fd', (17, 9, -17), kind='leg', phase=math.pi),
             Part('perna_te', (-17, 9, 17), kind='leg', phase=math.pi), Part('perna_td', (17, 9, 17), kind='leg')]
    cubes = []
    for n, (r, baixo, cima) in enumerate(CAMADAS):
        h = baixo - cima
        for k, (a, b) in enumerate(((1.0, .4), (.7, .7), (.4, 1.0))):
            w, d = round(r * a) * 2, round(r * b) * 2
            cubes.append(C('body', f'casco_{n}_{k}', (-w / 2, cima + k * .06, -d / 2), (w, h, d), 'casca', face={f: placa for f in ('south', 'north', 'west', 'east')}))
            # musgo por cima, com a beira caindo
            cubes.append(C('body', f'musgo_{n}_{k}', (-w / 2 + .5 - k * .1, cima - .8 - k * .07, -d / 2 + .5 - k * .1), (w - 1, 2, d - 1), 'musgo'))
        for i in range(10 - n * 2):                      # escamas grossas em volta
            a = math.pi * 2 * (i + .5) / (10 - n * 2)
            if min(abs((a - q + math.pi) % (math.pi * 2) - math.pi) for q in (0, math.pi / 2, math.pi, math.pi * 1.5)) < .22:
                continue
            s = rnd.randint(5, 8)
            x, z = math.cos(a) * r * .93, math.sin(a) * r * .93
            cubes.append(C('body', f'escama_{n}_{i}', (-s / 2, -2, -s / 2), (s, rnd.randint(4, max(4, h - 3)), s), 'escama', pose=(x, cima + rnd.uniform(1, 3), z, 0, rnd.uniform(-.6, .6), 0)))
        for lado, (x, z, w, d) in enumerate(((r, 0, 1, 10), (-r - 1, 0, 1, 10), (0, r, 10, 1))):                  # cipos: direita, esquerda e tras
            fundo = 21 if n == 0 else baixo
            for i in range(4):                               # quatro cordas de comprimentos diferentes
                q, a = -5.5 + i * 3, fundo - cima + 1 - (rnd.randint(0, 6) if n == 0 and i % 3 else 0)
                cubes.append(C('body', f'cipo_{n}_{lado}_{i}', (x, cima - 1, q) if lado < 2 else (q, cima - 1, z), (1, a, 2) if lado < 2 else (2, a, 1), 'cipo'))
            for i in range(5 if n == 0 else 4):
                t = rnd.randint(3, 6)
                q = -6 + i * (2.5 if n == 0 else 3)
                ox, oz = (x + (.6 if lado == 0 else -.6), q) if lado < 2 else (q, z + .6)
                cubes.append(C('body', f'folha_{n}_{lado}_{i}', (ox, cima + rnd.uniform(0, fundo - cima - t), oz), (1, t, 2) if lado < 2 else (2, t, 1), 'folha'))
    cubes += [C('body', 'barriga', (-22, 11, -22), (44, 4, 44), 'claro'),
              C('body', 'gola', (-9, 3, -30), (18, 10, 6), 'pele'),
              C('head', 'pescoco', (-6, -5, -12), (12, 11, 14), 'pele'),
              C('head', 'papada', (-4, 5, -11), (8, 3, 12), 'claro'),
              C('head', 'cranio', (-9, -10, -27), (18, 13, 17), 'pele', face={'west': olho, 'east': olho}),
              C('head', 'testa', (-10, -12, -26), (20, 4, 15), 'casca'),
              C('head', 'musgo_testa', (-8, -13, -24), (15, 2, 12), 'musgo'),
              C('head', 'bico', (-7, -6, -31), (14, 7, 5), 'escama', face={'south': (["..............", "...NN....NN...", ".............."], {'N': ('breu', 0)})}),
              C('head', 'bico_ponta', (-4, -1, -32), (8, 4, 3), 'escama'),
              C('head', 'queixo', (-7, 2, -29), (14, 4, 17), 'claro'),
              C('head', 'verruga_1', (-6, -15, -20), (4, 3, 4), 'escama'), C('head', 'verruga_2', (3, -14, -16), (3, 2, 3), 'escama'),
              C('head', 'barba_1', (-5, 6, -24), (2, 6, 1), 'folha'), C('head', 'barba_2', (2, 6, -21), (2, 8, 1), 'folha'), C('head', 'barba_3', (-1, 6, -17), (2, 5, 1), 'folha'),
              C('cauda', 'rabo_1', (-4, -3, 0), (8, 6, 10), 'pele'), C('cauda', 'rabo_2', (-2.5, -1, 9), (5, 4, 9), 'escama')]
    for p in ('perna_fe', 'perna_fd', 'perna_te', 'perna_td'):
        cubes += [C(p, 'coxa', (-7, -2, -7), (14, 13, 14), 'pele'), C(p, 'pata_pe', (-8, 10, -8), (16, 5, 16), 'pele'), C(p, 'joelheira', (-6, 1, -8.5), (12, 6, 2), 'escama')]
        cubes += [C(p, f'pata_unha_{i}', (-7 + i * 5, 11, -9.5), (4, 4, 3), 'bone') for i in range(3)]
    pal = [dict(casca='couraca', escama='ferrugem', musgo='musgo', cipo='musgo', folha='leaves', pele='cascobicho', claro='ventrepedra', bone='bone')]
    return CK.Bicho('casco_ilha', 'cascoIlha', parts, cubes, pal, scale=(4.0, 4.0, 4.0), hitbox=(6.0, 10.0), folha=512)


# ------------------------------------------------------------------ item
def fruto():
    """Fruta grande e pesada, de casca rachada com luz ambar por dentro, 32x32."""
    im = np.zeros((32, 32, 4))
    casca, luz, folha = RAMPS['rubra'], RAMPS['amberglass'], RAMPS['leaves']
    for y in range(32):
        for x in range(32):
            dx, dy = (x - 15.5) / 11.5, (y - 18.5) / 11
            d = math.hypot(dx * (1 + .12 * dy), dy)
            if d > 1:
                continue
            n = 3.6 - d * 2.2 - dx * 1.1 - dy * 1.3 + .35 * math.sin(x * 1.3 + y * .7)
            im[y, x] = (*casca[int(np.clip(round(n), 0, 5))], 255)
    for racha in ([(9, 13), (11, 16), (10, 19), (13, 22), (12, 26)], [(20, 11), (18, 14), (20, 18), (18, 21), (21, 25)], [(13, 22), (16, 20), (18, 21)], [(20, 18), (24, 17)]):
        for (x0, y0), (x1, y1) in zip(racha, racha[1:]):
            for t in np.linspace(0, 1, 12):
                x, y = round(x0 + (x1 - x0) * t), round(y0 + (y1 - y0) * t)
                if im[y, x, 3]:
                    im[y, x, :3] = luz[4]
                    for i in (-1, 1):
                        if im[y, x + i, 3] and tuple(im[y, x + i, :3]) != tuple(luz[4]):
                            im[y, x + i, :3] = luz[2]
    for x, y in ((15, 7), (15, 6), (16, 5), (16, 4), (17, 3)):
        im[y, x] = (*RAMPS['wood'][2], 255); im[y, x + 1] = (*RAMPS['wood'][1], 255)
    for i in range(9):
        for j in range(-2, 3):
            if abs(j) <= 2.4 * math.sin(math.pi * (i + 1) / 10):
                im[int(6 - i * .35 + j * .8), 18 + i] = (*folha[int(np.clip(4 - abs(j) - i * .15 + (j < 0), 0, 5))], 255)
    im = envelhecer(im, 1301, escala=1, tom=1.0, rachas=0.4, contraste=0.5)
    return MT._contorno(im)


# ------------------------------------------------------------------ clareira
def clareira(seed=31):
    """Marca redonda no chao onde ela descansa, com pedras cobertas de musgo empurradas para a beira."""
    rnd = random.Random(seed)
    b, m = ES.Build('casco_ilha'), 11
    for x in range(-m, m + 1):
        for z in range(-m, m + 1):
            d = math.hypot(x, z) + rnd.uniform(-.7, .7)
            if d < m - .3:
                b.set(x + m, 0, z + m, rnd.choices(['coarse_dirt', 'rooted_dirt', 'moss_block', 'podzol', 'mud'], [5, 2, 4, 2, 1])[0] if d < 9 else rnd.choice(['coarse_dirt', 'grass_block', 'moss_block']))
                for y in range(1, 4):
                    b.set(x + m, y, z + m, 'air')
                if d < 9 and rnd.random() < .06:
                    b.set(x + m, 1, z + m, 'moss_carpet')
    for i in range(9):
        a = math.pi * 2 * i / 9 + rnd.uniform(-.2, .2)
        x, z, t = round(m + math.cos(a) * 9.6), round(m + math.sin(a) * 9.6), rnd.randint(1, 3)
        for dx, dy, dz in [(0, 1, 0), (1, 1, 0), (0, 1, 1), (0, 2, 0), (1, 1, 1), (0, 3, 0)][:t * 2]:
            if 0 <= x + dx <= 2 * m and 0 <= z + dz <= 2 * m:
                b.set(x + dx, dy, z + dz, rnd.choice(['mossy_cobblestone', 'mossy_cobblestone', 'cobblestone', 'mossy_stone_bricks']))
    b.entity(m, 1, m, MOD + 'casco_ilha')
    return b


def mundo():
    b = clareira()
    b.write(os.path.join(DATA, 'structures/mata/casco_ilha.nbt'))
    ES.worldgen_race(DATA, 'mata', ['mata/casco_ilha'], ['minecraft:plains', 'minecraft:sunflower_plains', 'minecraft:snowy_plains', 'minecraft:savanna', 'minecraft:savanna_plateau', 'minecraft:meadow', 'minecraft:desert'],
                     60271834, structure='casco_ilha', pool='mata/casco_ilha', spacing=40, separation=20)
    return b


# ------------------------------------------------------------------ textos
V, I, D = 'mata.povosdomundo.', 'item.povosdomundo.', 'tooltip.povosdomundo.'
TEXTOS = {
    'pt_br': {
        'entity.povosdomundo.casco_ilha': 'Casco-Ilha', I + 'ovo_casco_ilha': 'Ovo Gerador de Casco-Ilha', D + 'ovo_casco_ilha': 'Precisa de MUITO espaço.',
        I + 'fruto_colosso': 'Fruto do Colosso', D + 'fruto_colosso': 'Dê na boca de uma montaria sua, de um companheiro ou, se tiver coragem, de um monstro.',
        V + 'perto': 'O chão treme. Alguma coisa enorme está andando por aqui.', V + 'topo': 'Do alto dá para ver longe. Você marcou %s cidades no mapa.', V + 'topo.nada': 'Do alto dá para ver longe, mas nenhuma cidade por perto.',
        V + 'mapa': 'Vista da Casco-Ilha', V + 'mapa.cidade': '%1$s: %2$s blocos, %3$s', V + 'altar.mostre': 'Encoste uma carta no altar. Ele copia uma só, e só uma vez.', V + 'altar.apagado': 'O altar já deu o que tinha.',
        V + 'altar.copiou': 'O altar copiou %s.', V + 'fruto.verde': 'O fruto ainda está pequeno. Volte em alguns dias.', V + 'aviso': 'Ela sentiu. Se continuar batendo no casco, vai derrubar você.', V + 'sacode': 'Ela está se sacudindo!',
        V + 'fruto.montaria': '%s cresceu para sempre! Agachado, abra a bagagem nova.', V + 'fruto.companheiro': '%s virou um gigante por %s segundos!', V + 'fruto.inimigo': '%s cresceu. O prêmio também.',
        V + 'fruto.ja': 'Já está grande demais.', V + 'fruto.nao': 'Nem quis cheirar.', V + 'fruto.dono': 'Essa montaria não é sua.', V + 'gigante': '%s Gigante', V + 'bagagem': 'Bagagem de %s',
    },
    'en_us': {
        'entity.povosdomundo.casco_ilha': 'Shell Isle', I + 'ovo_casco_ilha': 'Shell Isle Spawn Egg', D + 'ovo_casco_ilha': 'Needs A LOT of room.',
        I + 'fruto_colosso': 'Colossus Fruit', D + 'fruto_colosso': 'Feed it to your mount, to a companion or, if you dare, to a monster.',
        V + 'perto': 'The ground shakes. Something huge is walking around here.', V + 'topo': 'You can see far from up here. You marked %s cities on the map.', V + 'topo.nada': 'You can see far from up here, but no city nearby.',
        V + 'mapa': 'View from the Shell Isle', V + 'mapa.cidade': '%1$s: %2$s blocks, %3$s', V + 'altar.mostre': 'Touch the altar with a card. It copies a single one, only once.', V + 'altar.apagado': 'The altar has given all it had.',
        V + 'altar.copiou': 'The altar copied %s.', V + 'fruto.verde': 'The fruit is still small. Come back in a few days.', V + 'aviso': 'It felt that. Keep hitting the shell and it will throw you off.', V + 'sacode': 'It is shaking itself!',
        V + 'fruto.montaria': '%s has grown for good! Sneak to open the new baggage.', V + 'fruto.companheiro': '%s is a giant for %s seconds!', V + 'fruto.inimigo': '%s has grown. So has the reward.',
        V + 'fruto.ja': 'Already too big.', V + 'fruto.nao': 'Did not even sniff it.', V + 'fruto.dono': 'This mount is not yours.', V + 'gigante': 'Giant %s', V + 'bagagem': "%s's Baggage",
    },
}


def gerar():
    salvar(fruto(), 'item', 'fruto_colosso.png')
    gravar(os.path.join(ASSETS, 'models/item/fruto_colosso.json'), {'parent': 'item/generated', 'textures': {'layer0': MOD + 'item/fruto_colosso'}})
    gravar(os.path.join(ASSETS, 'models/item/ovo_casco_ilha.json'), {'parent': 'minecraft:item/template_spawn_egg'})
    mundo()
    gravar(os.path.join(DATA, 'advancements/casco_ilha.json'), {'criteria': {'subiu': {'trigger': 'minecraft:impossible'}}})
    for lang, t in TEXTOS.items():
        p = os.path.join(ASSETS, 'lang', lang + '.json')
        d = json.load(open(p, encoding='utf-8'))
        d.update(t)
        json.dump(d, open(p, 'w', encoding='utf-8'), ensure_ascii=False, indent=2)
