"""
O Colecionador: o personagem, a casa dele, a bussola que leva ate la e os textos. Chamado por gerar_arte.py.

E com ele que se fundem e se retiram cartas; a Bancada de Cartas antiga ficou so de enfeite.
"""
import json
import os
import random

from nbtlib import tag

from PIL import Image

import estruturas as ES
import materiais as MT
import mobs as MB
from casas_racas import wpick
from forja import ASSETS, DATA, gravar, salvar

C = MB.C
MOD = 'povosdomundo:'


# ------------------------------------------------------------------ personagem
def colecionador():
    """Velho alto e palido: cabelo branco penteado para tras, monoculo de ametista, gola enorme de pele, casacao vinho com cartas nos bolsos e um anel de cada povo."""
    rosto = (["........", "........", ".SS..SS.", ".KW..WK.", ".KK..KK.", "..R..R..", "..MMMM..", "........"],
             {'S': ('hair', 1), 'K': ('breu', 1), 'W': ('white', 0), 'R': ('skin', 1), 'M': ('rubra', 1)})
    colete = (["...GG...", ".O....O.", "...GG...", ".O....O.", "...GG...", "........", "...GG...", "........", "........"], {'G': ('gold', 4), 'O': ('invcapa', 4)})
    carta = (["GGG", "GPG", "GGG"], {'G': ('gold', 4), 'P': ('prisma', 3)})
    cubes = [
        C('body', 'torso', (-4, 0, -2), (8, 11, 4), 'colete', face={'south': colete}),
        C('body', 'casaco_dir', (-5, 0, -3), (3, 12, 6), 'casaco'), C('body', 'casaco_esq', (2, 0, -3), (3, 12, 6), 'casaco'), C('body', 'costas', (-4.5, 0, 2), (9, 12, 1), 'casaco'),
        C('body', 'debrum_dir', (-2.4, 0, -3.3), (1, 12, 1), 'gold'), C('body', 'debrum_esq', (1.4, 0, -3.3), (1, 12, 1), 'gold'),
        C('body', 'cauda_casaco', (-5, 11, 1.2), (10, 10, 2), 'casaco', pose=(0, 0, 0, .05, 0, 0)),
        C('body', 'aba_dir', (-5.4, 11, -3), (4, 9, 5), 'casaco'), C('body', 'aba_esq', (1.4, 11, -3), (4, 9, 5), 'casaco'),
        C('body', 'barra_dir', (-5.6, 19, -3.2), (4, 1, 5), 'gold'), C('body', 'barra_esq', (1.6, 19, -3.2), (4, 1, 5), 'gold'),
        C('body', 'cinto', (-4.2, 9.6, -2.6), (8, 1, 1), 'brownleather'), C('body', 'fivela', (-1, 9, -3), (2, 2, 1), 'gold'),
        # gola de pele: tres rolos por cima dos ombros
        C('body', 'pele_dir', (-7, -2.4, -3.6), (5, 4, 7), 'pele'), C('body', 'pele_esq', (2, -2.4, -3.6), (5, 4, 7), 'pele'), C('body', 'pele_tras', (-5, -3, 1.6), (10, 6, 3), 'pele'),
        C('body', 'pele_ponta_dir', (-4.6, 1, -4.2), (2, 6, 2), 'pele', pose=(0, 0, 0, 0, 0, -.12)), C('body', 'pele_ponta_esq', (2.6, 1, -4.2), (2, 6, 2), 'pele', pose=(0, 0, 0, 0, 0, .12)),
        C('body', 'medalhao', (-1, 2, -3.2), (2, 2, 1), 'prisma'),
        # cartas saindo dos bolsos
        C('body', 'carta_1', (-5, 9.6, -3.8), (3, 3, 1), 'whitecloth', pose=(0, 0, 0, 0, 0, .16), face={'south': carta}), C('body', 'carta_2', (2.4, 9, -3.8), (3, 3, 1), 'whitecloth', pose=(0, 0, 0, 0, 0, -.2), face={'south': carta}),
        C('head', 'cabeca', (-4, -8, -4), (8, 8, 8), 'skin', face={'south': rosto}),
        C('head', 'nariz', (-.5, -4.4, -5.2), (1, 2, 2), 'skin'), C('head', 'queixo', (-1.5, -.6, -4.4), (3, 1, 1), 'hair'),
        C('head', 'monoculo', (1, -5.6, -4.8), (3, 3, 1), 'gold', face={'south': (["GPG", "PLP", "GPG"], {'G': ('gold', 4), 'P': ('prisma', 2), 'L': ('prisma', 4)})}),
        C('head', 'corrente', (3.6, -3, -4.4), (1, 4, 1), 'gold'),
        # cabelo em ondas para tras
        C('head', 'cabelo_base', (-4.4, -8.8, -3.2), (9, 5, 8), 'hair'), C('head', 'nuca', (-4.2, -5, 2.4), (8, 6, 2), 'hair'),
        C('head', 'topete', (-3.6, -3, -1), (7, 3, 5), 'hair', pose=(0, -8, -3.4, .45, 0, 0)), C('head', 'onda_1', (-4, -2.4, 0), (8, 3, 5), 'hair', pose=(0, -8.4, -.4, -.15, 0, 0)),
        C('head', 'onda_2', (-3.4, -1.4, 0), (7, 3, 4), 'hair', pose=(0, -8, 3.4, -.7, 0, 0)), C('head', 'mecha', (-.6, -3.6, -4.2), (2, 2, 7), 'invroxo', pose=(0, -8, 0, .1, 0, 0)),
        C('right_arm', 'braco', (-2, -1.5, -1.5), (3, 9, 3), 'casaco'), C('right_arm', 'manga', (-2.6, 5.6, -2), (4, 3, 4), 'casaco'), C('right_arm', 'punho', (-2.8, 8, -2.2), (4, 1, 4), 'gold'),
        C('right_arm', 'mao', (-2, 9, -1.5), (3, 3, 3), 'skin'), C('right_arm', 'anel_1', (-2.3, 10.6, -1.8), (1, 1, 1), 'emerald'), C('right_arm', 'anel_2', (-.9, 10.6, -1.8), (1, 1, 1), 'rune'), C('right_arm', 'anel_3', (.4, 10.6, -1.8), (1, 1, 1), 'rubra'),
        C('right_leg', 'perna', (-1.5, 0, -1.5), (3, 10, 3), 'calca'), C('right_leg', 'bota', (-2, 8, -2.4), (4, 5, 4), 'breu'), C('right_leg', 'bico', (-1.5, 11, -4), (3, 2, 2), 'breu'), C('right_leg', 'cano', (-2.2, 7.6, -2.5), (4, 1, 4), 'gold'),
    ]
    cubes += [MB.mirrored(c, 'left_arm') for c in cubes if c.part == 'right_arm'] + [MB.mirrored(c, 'left_leg') for c in cubes if c.part == 'right_leg']
    piv = {'head': (0, 0, 0), 'body': (0, 0, 0), 'right_arm': (-5.6, 1.8, 0), 'left_arm': (5.6, 1.8, 0), 'right_leg': (-2, 11, 0), 'left_leg': (2, 11, 0)}
    pal = [dict(skin='elfskin', hair='elfhairsilver', casaco='invcapa', colete='breu', pele='whitecloth', calca='breu')]
    return MB.Mob('colecionador', 'colecionador', piv, cubes, pal, scale=(1.05, 1.05, 1.05), hitbox=(.7, 2.1))


# ------------------------------------------------------------------ casa
CX = 8
PEDRA = [('deepslate_bricks', 5), ('cracked_deepslate_bricks', 2), ('polished_deepslate', 2), ('cobbled_deepslate', 1)]
RUINA = [('stone_bricks', 5), ('mossy_stone_bricks', 3), ('cracked_stone_bricks', 2), ('andesite', 1)]
LESTE, OESTE, SUL, NORTE = 5, 4, 3, 2      # numeros das direcoes no jogo


def _item(nome):
    return tag.Compound({'id': tag.String(nome if ':' in nome else MOD + nome), 'Count': tag.Byte(1)})


def quadro(b, x, y, z, frente, nome):
    """Moldura presa na parede, dentro de um bloco de vitrine, que ninguem quebra. 'Fixed': ninguem tira, gira ou derruba."""
    b.set(x, y, z, MOD + 'vitrine')
    b.moldes.append((x, y, z, tag.Compound({'id': tag.String('minecraft:glow_item_frame'), 'Facing': tag.Byte(frente), 'Fixed': tag.Byte(1), 'Invulnerable': tag.Byte(1),
                                            'ItemDropChance': tag.Float(0.0), 'Item': _item(nome)})))


def manequim(b, x, y, z, giro, povo):
    """Armadura em pe dentro de tres vitrines. Sem peso, para nao cair se cavarem o chao."""
    for i in range(3):
        b.set(x, y + i, z, MOD + 'vitrine')
    pecas = [_item(f'{p}_{povo}') for p in ('botas', 'calcas', 'peitoral', 'capacete')]
    b.moldes.append((x, y, z, tag.Compound({'id': tag.String('minecraft:armor_stand'), 'Invulnerable': tag.Byte(1), 'NoGravity': tag.Byte(1), 'DisabledSlots': tag.Int(4144959), 'NoBasePlate': tag.Byte(1), 'ShowArms': tag.Byte(1),
                                            'Rotation': tag.List[tag.Float]([giro, 0.0]), 'ArmorItems': tag.List[tag.Compound](pecas)})))


CARTAS_OESTE = ['carta_troll_rara', 'carta_elfo_mago_lendaria', 'carta_goblin_xama_media', 'carta_kobold_batedor_comum', 'carta_orc_berserker_lendaria', 'carta_exilado_sentinela_rara', 'carta_morto_cavaleiro_media', 'carta_anao_guarda_comum']
PECAS_LESTE = ['adaga_goblin', 'martelo_kobold', 'lanca_lizardfolk', 'machado_anao', 'espada_elfica', 'machado_orc', 'insignia_rival', 'emblema_exilado']
CARTAS_FUNDO = ['carta_campeao_anao', 'carta_pudge', 'carta_jakiro', 'carta_lich', 'carta_campeao_elfo']


def casa():
    """17 x 17: casarao de pedra velha e carvalho escuro, telhado ingreme, armarios de vidro nas duas paredes e o balcao no fundo. A porta olha para o norte."""
    b, rnd = ES.Build('casa'), random.Random(5001)
    b.moldes = []
    x0, x1, z0, z1, alto = 1, 15, 2, 14, 6
    for x in range(x0 - 1, x1 + 2):
        for z in range(z0 - 1, z1 + 2):
            b.set(x, 0, z, wpick(rnd, PEDRA))
    b.fill(x0 + 1, 0, z0 + 1, x1 - 1, 0, z1 - 1, 'dark_oak_planks')
    b.fill(x0 + 1, 1, z0 + 1, x1 - 1, 13, z1 - 1, 'air')
    for y in range(1, alto + 1):
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                if x in (x0, x1) or z in (z0, z1):
                    b.set(x, y, z, wpick(rnd, PEDRA if y == 1 else RUINA))
    postes = [(x, z) for x in (x0, 5, 11, x1) for z in (z0, z1)] + [(x, z) for x in (x0, x1) for z in (6, 10)]
    for x, z in postes:
        b.fill(x, 1, z, x, alto, z, 'dark_oak_log', axis='y')
    for x in range(x0, x1 + 1):
        for z in (z0, z1):
            b.set(x, alto, z, 'dark_oak_log', axis='x')
    for z in range(z0, z1 + 1):
        for x in (x0, x1):
            b.set(x, alto, z, 'dark_oak_log', axis='z')
    # contrafortes por fora
    for z in (6, 10):
        for x in (x0 - 1, x1 + 1):
            b.fill(x, 1, z, x, 3, z, 'mossy_stone_bricks')
            b.set(x, 4, z, 'mossy_stone_brick_stairs', facing='east' if x < x0 else 'west', half='bottom', shape='straight', waterlogged='false')
    # telhado: sobe dos dois lados ate a cumeeira
    meio = (z0 + z1) // 2
    for i in range(meio - z0 + 2):
        y, zn, zs = alto + i, z0 - 1 + i, z1 + 1 - i
        for x in range(x0 - 1, x1 + 2):
            if zn == zs:
                b.set(x, y, zn, 'deepslate_tiles')
                b.set(x, y + 1, zn, 'deepslate_tile_slab', type='bottom', waterlogged='false')
                continue
            m = 'deepslate_tile_stairs' if rnd.random() > .12 else 'cobbled_deepslate_stairs'
            b.set(x, y, zn, m, facing='south', half='bottom', shape='straight', waterlogged='false')
            b.set(x, y, zs, m, facing='north', half='bottom', shape='straight', waterlogged='false')
        if i:                                                        # oitoes
            for z in range(zn + 1, zs):
                for x in (x0, x1):
                    b.set(x, y, z, 'dark_oak_planks')
    for x in (x0, x1):
        for y, zs in ((8, (7, 8, 9)), (9, (7, 8, 9)), (10, (8,))):
            for z in zs:
                b.set(x, y, z, 'purple_stained_glass')
    # porta dupla, degrau, estandartes e lanternas
    b.fill(7, 1, z0, 9, 4, z0, 'dark_oak_log', axis='y')
    b.set(CX, 3, z0, 'dark_oak_planks'); b.set(CX, 4, z0, 'purple_stained_glass')
    for y, m in ((1, 'lower'), (2, 'upper')):
        b.set(CX, y, z0, 'dark_oak_door', facing='south', half=m, hinge='left', open='false', powered='false')
    for x in (3, 13):
        b.set(x, 2, z0, 'purple_stained_glass'); b.set(x, 3, z0, 'purple_stained_glass')
        b.set(x, 4, z0 - 1, 'dark_oak_trapdoor', facing='north', half='bottom', open='true', powered='false', waterlogged='false')
    for x in (6, 10):
        b.set(x, 3, z0 - 1, 'purple_wall_banner', facing='north')
    for x in (5, 11):
        b.fill(x, 1, z0 - 1, x, 2, z0 - 1, 'dark_oak_fence'); b.set(x, 3, z0 - 1, 'lantern', hanging='false', waterlogged='false')
    # tapete da porta ao balcao
    for z in range(z0 + 1, 10):
        for x in (7, 8, 9):
            b.set(x, 1, z, 'purple_carpet' if x == 8 else 'black_carpet')
    # armarios das paredes: moldura de livros e madeira, vidro com a peca dentro
    for x, frente, pecas in ((x0 + 1, LESTE, CARTAS_OESTE), (x1 - 1, OESTE, PECAS_LESTE)):
        i = 0
        for z in range(z0 + 1, z1):
            b.set(x, 1, z, 'dark_oak_planks')
            b.set(x, 4, z, 'dark_oak_slab', type='bottom', waterlogged='false')
            for y in (2, 3):
                if z % 3 == 1 or z == z0 + 1 or z == z1 - 1:
                    b.set(x, y, z, 'dark_oak_log' if z % 3 == 1 else 'bookshelf', **({'axis': 'y'} if z % 3 == 1 else {}))
        for z in (5, 6, 8, 9):
            for y in (3, 2):
                quadro(b, x, y, z, frente, pecas[i]); i += 1
        for z in (11, 12):
            b.set(x, 2, z, 'bookshelf'); b.set(x, 3, z, 'bookshelf')
        b.set(x, 5, 4, 'candle', candles='3', lit='true', waterlogged='false'); b.set(x, 5, 9, 'candle', candles='2', lit='true', waterlogged='false')
        b.set(x, 5, 6, 'decorated_pot', cracked='false', facing='north', waterlogged='false'); b.set(x, 5, 11, 'potted_wither_rose')
    # fundo: as cartas mais raras, acesas atras dele
    for x in range(4, 13):
        b.set(x, 1, z1 - 1, 'dark_oak_planks'); b.set(x, 4, z1 - 1, 'dark_oak_slab', type='bottom', waterlogged='false')
        for y in (2, 3):
            b.set(x, y, z1 - 1, 'dark_oak_planks' if y == 2 else 'chiseled_bookshelf', **({} if y == 2 else dict(facing='north', **{f'slot_{k}_occupied': 'true' if rnd.random() < .7 else 'false' for k in range(6)})))
    for x, c in zip((4, 6, 8, 10, 12), CARTAS_FUNDO):
        quadro(b, x, 3, z1 - 1, NORTE, c)
    # balcao
    for x in range(5, 12):
        b.set(x, 1, 10, 'dark_oak_planks' if x % 2 else 'polished_deepslate')
        b.set(x, 2, 10, 'dark_oak_slab', type='bottom', waterlogged='false')
    b.set(8, 2, 10, 'purple_carpet')
    b.set(6, 2, 10, 'candle', candles='4', lit='true', waterlogged='false'); b.set(10, 2, 10, 'potted_allium')
    b.set(6, 1, 10, 'dark_oak_planks'); b.set(10, 1, 10, 'dark_oak_planks')
    b.moldes.append((CX, 1, 11, tag.Compound({'id': tag.String(MOD + 'colecionador'), 'PersistenceRequired': tag.Byte(1), 'Rotation': tag.List[tag.Float]([180.0, 0.0])})))
    # manequins com armadura dos povos nos dois lados do balcao
    for x, giro, povo in ((3, 45.0, 'orc'), (13, -45.0, 'exilado')):
        manequim(b, x, 1, 11, giro + 180, povo)
    # vigas e luz pendurada
    for x in (5, 11):
        for z in range(z0 + 1, z1):
            b.set(x, alto, z, 'dark_oak_log', axis='z')
        for z in (5, 10):
            b.set(x, alto - 1, z, 'lantern', hanging='true', waterlogged='false')
    b.fill(CX, 8, 8, CX, 12, 8, 'chain', axis='y', waterlogged='false')
    b.set(CX, 7, 8, 'dark_oak_log', axis='y')
    for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
        b.set(CX + dx, 7, 8 + dz, 'dark_oak_fence'); b.set(CX + dx, 6, 8 + dz, 'lantern', hanging='true', waterlogged='false')
    # mato e abandono por fora
    for x, z in ((0, 4), (0, 8), (16, 5), (16, 12), (0, 13), (16, 8)):
        for y in range(5, 5 - rnd.randint(2, 4), -1):
            if not b.get(x, y, z):
                b.set(x, y, z, 'vine', **{d: 'true' if d == ('east' if x == 0 else 'west') else 'false' for d in ('north', 'south', 'east', 'west', 'up')})
    for x, z in ((3, 1), (13, 1), (2, 15), (9, 15), (14, 15)):
        b.set(x, 1, z, 'azalea' if x % 2 else 'moss_carpet')
    for x in range(6, 11):
        b.set(x, 0, 0, 'dirt_path' if x in (7, 8, 9) else 'coarse_dirt')
    return b


def gravar_casa(b, destino):
    """Como Build.write, com as molduras e os manequins, que levam mais dados que um bicho comum."""
    import nbtlib
    tamanho = b.write(destino)
    mx, my, mz = (min(p[i] for p in b.blocks) for i in range(3))
    f = nbtlib.load(destino)
    for x, y, z, nbt in b.moldes:
        quadro_ = 'item_frame' in nbt['id']
        meia = {LESTE: (-.46875, 0), OESTE: (.46875, 0), SUL: (0, -.46875), NORTE: (0, .46875)}[int(nbt['Facing'])] if quadro_ else (0, 0)
        px, py, pz = x - mx, y - my, z - mz
        f['entities'].append(tag.Compound({'pos': tag.List[tag.Double]([px + .5 + meia[0], py + (.5 if quadro_ else 0), pz + .5 + meia[1]]), 'blockPos': tag.List[tag.Int]([px, py, pz]), 'nbt': nbt}))
    f.save(destino, gzipped=True)
    return tamanho


BIOMAS = ['minecraft:' + n for n in ('plains sunflower_plains meadow snowy_plains forest flower_forest birch_forest old_growth_birch_forest dark_forest taiga snowy_taiga old_growth_pine_taiga '
                                     'old_growth_spruce_taiga savanna savanna_plateau desert jungle sparse_jungle bamboo_jungle swamp badlands wooded_badlands cherry_grove windswept_forest').split()]


def mundo():
    b = casa()
    gravar_casa(b, os.path.join(DATA, 'structures/colecionador/casa.nbt'))
    ES.worldgen_race(DATA, 'colecionador', ['colecionador/casa'], BIOMAS, 604118257, structure='casa_colecionador', pool='colecionador/casa', spacing=40, separation=18)
    # nunca colada numa taverna
    p = os.path.join(DATA, 'worldgen/structure_set/casa_colecionador.json')
    grade = json.load(open(p))
    grade['placement']['exclusion_zone'] = {'other_set': MOD + 'tavernas', 'chunk_count': 5}
    gravar(p, grade)
    return b


# ------------------------------------------------------------------ vitrine
def vitrine():
    """Vidro limpo com cantoneiras de ouro: o contorno avisa que nao e vidro comum."""
    ouro, claro = (0xB8, 0x86, 0x2E, 255), (0xF0, 0xCB, 0x68, 255)
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for i in range(16):
        for p in ((i, 0), (0, i)):
            im.putpixel(p, claro if i < 4 else ouro)
        for p in ((i, 15), (15, i)):
            im.putpixel(p, (0x7E, 0x58, 0x1C, 255) if i > 11 else ouro)
    for p in ((1, 1), (14, 1), (1, 14), (14, 14)):
        im.putpixel(p, claro)
    for p in ((3, 5), (4, 4), (5, 3), (10, 12), (11, 11), (12, 10)):
        im.putpixel(p, (235, 245, 255, 255))
    salvar(im, 'block', 'vitrine.png')
    gravar(os.path.join(ASSETS, 'blockstates/vitrine.json'), {'variants': {'': {'model': MOD + 'block/vitrine'}}})
    gravar(os.path.join(ASSETS, 'models/block/vitrine.json'), {'parent': 'minecraft:block/cube_all', 'render_type': 'minecraft:cutout', 'textures': {'all': MOD + 'block/vitrine'}})
    gravar(os.path.join(ASSETS, 'models/item/vitrine.json'), {'parent': MOD + 'block/vitrine'})
    for quem in ('dragon', 'wither'):
        gravar(os.path.join(DATA, f'../minecraft/tags/blocks/{quem}_immune.json'), {'replace': False, 'values': [MOD + 'vitrine']})


# ------------------------------------------------------------------ bussola
def bussola():
    nome = 'bussola_colecionador'
    MT.CAIXA['colecionador'] = ('invcapa', 'gold')
    salvar(MT.caixa('colecionador', 9), 'item', nome + '.png')
    camadas = lambda n: {'parent': 'item/generated', 'textures': {'layer0': f'{MOD}item/{nome}', 'layer1': f'{MOD}item/bussola_agulha_{n:02d}'}}
    raiz, N = camadas(0), MT.ANGULOS
    raiz['overrides'] = [{'predicate': {'angle': 0.0}, 'model': f'{MOD}item/{nome}'}] + [{'predicate': {'angle': (n - .5) / N}, 'model': f'{MOD}item/{nome}_{n:02d}'} for n in range(1, N)] \
        + [{'predicate': {'angle': (N - .5) / N}, 'model': f'{MOD}item/{nome}'}]
    gravar(os.path.join(ASSETS, f'models/item/{nome}.json'), raiz)
    for n in range(1, N):
        gravar(os.path.join(ASSETS, f'models/item/{nome}_{n:02d}.json'), camadas(n))
    gravar(os.path.join(ASSETS, 'models/item/ovo_colecionador.json'), {'parent': 'minecraft:item/template_spawn_egg'})
    v = lambda i: {'item': 'minecraft:' + i}
    gravar(os.path.join(DATA, f'recipes/{nome}.json'), {'type': 'minecraft:crafting_shaped', 'category': 'misc', 'pattern': ['PAP', 'OCO', 'PAP'],
                                                       'key': {'P': v('paper'), 'A': v('amethyst_shard'), 'O': v('gold_ingot'), 'C': v('compass')}, 'result': {'item': MOD + nome}})
    gravar(os.path.join(DATA, f'recipes/{nome}_da_bancada.json'), {'type': 'minecraft:crafting_shapeless', 'category': 'misc', 'ingredients': [{'item': MOD + 'bancada_cartas'}], 'result': {'item': MOD + nome}})


# ------------------------------------------------------------------ textos
V = 'colecionador.povosdomundo.'
TEXTOS = {
    'pt_br': {
        'entity.povosdomundo.colecionador': 'Valdrik, o Colecionador', V + 'tela': 'O Colecionador',
        'item.povosdomundo.ovo_colecionador': 'Ovo Gerador do Colecionador', 'tooltip.povosdomundo.ovo_colecionador': 'Ele fica onde aparecer. Só sai no modo criativo.',
        'item.povosdomundo.bussola_colecionador': 'Bússola do Colecionador', 'tooltip.povosdomundo.bussola_colecionador': 'Botão direito: acha a casa do Colecionador mais próxima.',
        V + 'bussola.nada': 'A agulha gira à toa. Nenhuma casa do Colecionador por perto.', V + 'bussola.achou': 'Casa do Colecionador a %s blocos, para %s.', V + 'bussola.aponta': 'Aponta para a casa do Colecionador',
        V + 'bancada': 'A bancada virou enfeite: quem mexe com cartas agora é o Colecionador. A casa dele fica a %s blocos, para %s.', V + 'bancada.nada': 'A bancada virou enfeite: quem mexe com cartas agora é o Colecionador.',
        'block.povosdomundo.vitrine': 'Vitrine do Colecionador', 'tooltip.povosdomundo.vitrine': 'Nada a quebra. Só sai no modo criativo.',
        'lugar.povosdomundo.colecionador': 'Casa do Colecionador', 'lugar.povosdomundo.colecionador.sub': 'Cartas e raridades',
    },
    'en_us': {
        'entity.povosdomundo.colecionador': 'Valdrik, the Collector', V + 'tela': 'The Collector',
        'item.povosdomundo.ovo_colecionador': 'Collector Spawn Egg', 'tooltip.povosdomundo.ovo_colecionador': 'He stays where he appears. Only creative mode removes him.',
        'item.povosdomundo.bussola_colecionador': "Collector's Compass", 'tooltip.povosdomundo.bussola_colecionador': "Right-click: finds the nearest Collector's house.",
        V + 'bussola.nada': "The needle spins aimlessly. No Collector's house nearby.", V + 'bussola.achou': "Collector's house %s blocks away, to %s.", V + 'bussola.aponta': "Points to the Collector's house",
        V + 'bancada': 'The bench is only decoration now: the Collector handles cards. His house is %s blocks away, to %s.', V + 'bancada.nada': 'The bench is only decoration now: the Collector handles cards.',
        'block.povosdomundo.vitrine': "Collector's Showcase", 'tooltip.povosdomundo.vitrine': 'Nothing breaks it. Only creative mode removes it.',
        'lugar.povosdomundo.colecionador': "The Collector's House", 'lugar.povosdomundo.colecionador.sub': 'Cards and rarities',
    },
}


def gerar():
    bussola()
    vitrine()
    for lang, t in TEXTOS.items():
        p = os.path.join(ASSETS, 'lang', lang + '.json')
        d = json.load(open(p, encoding='utf-8'))
        d.update(t)
        json.dump(d, open(p, 'w', encoding='utf-8'), ensure_ascii=False, indent=2)
    return mundo()
