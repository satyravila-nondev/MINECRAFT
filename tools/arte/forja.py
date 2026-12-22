"""
Forja dos Povos: bloco, tela, receita, drop e textos. Chamado por gerar_arte.py.

Os niveis e custos ficam em src/main/java/com/povosdomundo/forja/Melhoria.java.
"""
import json
import os

import numpy as np
from PIL import Image, ImageDraw

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
RES = os.path.join(ROOT, 'src/main/resources')
ASSETS = os.path.join(RES, 'assets/povosdomundo')
DATA = os.path.join(RES, 'data/povosdomundo')
ID = 'povosdomundo:forja_povos'
POS = [(26, 38), (62, 38), (90, 38), (138, 38)]          # iguais as de ForjaMenu
TEXTOS = {
    'pt_br': {
        'block.povosdomundo.forja_povos': 'Forja dos Povos',
        'tooltip.povosdomundo.forja_povos': 'Melhora armas, armaduras e escudos do mod com minérios, até o nível 5.',
        'forja.povosdomundo.vazia': 'Coloque uma arma ou peça do mod', 'forja.povosdomundo.nivel': 'Nv. %s', 'forja.povosdomundo.maximo': 'Nível máximo',
        'forja.povosdomundo.dano': '+%s%% de dano', 'forja.povosdomundo.armadura': '+%s de armadura', 'forja.povosdomundo.escudo': '+%s%% de durabilidade',
    },
    'en_us': {
        'block.povosdomundo.forja_povos': 'Forge of the Peoples',
        'tooltip.povosdomundo.forja_povos': "Upgrades the mod's weapons, armor and shields with ores, up to level 5.",
        'forja.povosdomundo.vazia': 'Place a weapon or piece of the mod', 'forja.povosdomundo.nivel': 'Lv. %s', 'forja.povosdomundo.maximo': 'Highest level',
        'forja.povosdomundo.dano': '+%s%% damage', 'forja.povosdomundo.armadura': '+%s armor', 'forja.povosdomundo.escudo': '+%s%% durability',
    },
}


def rgb(s):
    return np.array([int(s[i:i + 2], 16) for i in (0, 2, 4)], float)


def gravar(caminho, dados):
    os.makedirs(os.path.dirname(caminho), exist_ok=True)
    with open(caminho, 'w', encoding='utf-8') as fp:
        json.dump(dados, fp, ensure_ascii=False, indent=2)


def salvar(t, *caminho):
    p = os.path.join(ASSETS, 'textures', *caminho)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    Image.fromarray(np.clip(t, 0, 255).astype(np.uint8), 'RGBA').save(p)


def pedra(rnd):
    """Tijolos de pedra profunda de 8x4, com luz em cima e sombra embaixo de cada um."""
    t = np.zeros((16, 16, 4)); t[..., 3] = 255
    for y in range(16):
        for x in range(16):
            col = (x + 4 * (y // 4 % 2)) % 8
            k = 0.45 if y % 4 == 3 or col == 7 else 1.28 if y % 4 == 0 else 1.0
            t[y, x, :3] = rgb('4A4A50') * k * (1 + 0.16 * (rnd.random() - .5))
    return t


def bloco():
    rnd = np.random.default_rng(31)
    ferro, cobre = [rgb(c) for c in ('26262C', '5C5C66', '9A9AA6')], [rgb(c) for c in ('6A3018', 'B8623A', 'EE9C70')]
    brasa = [rgb(c) for c in ('5A1408', 'B83A0C', 'F27A18', 'FFC24A', 'FFF0B0')]
    lado = pedra(rnd)
    lado[0:3, :, :3] = [[cobre[2 if y == 0 else 1 if y == 1 else 0] * (1 + .1 * (rnd.random() - .5)) for _ in range(16)] for y in range(3)]     # cinta de cobre
    for x in (1, 5, 10, 14):
        lado[1, x, :3] = rgb('FFD0A8')
    for y in range(6, 15):                                                        # boca em arco, com o fogo dentro
        meia = 5 if y > 7 else 4 if y == 7 else 3
        for x in range(8 - meia, 8 + meia):
            beira = x in (8 - meia, 7 + meia) or y in (6, 14)
            if beira:
                lado[y, x, :3] = ferro[1 if y == 6 else 0]
                continue
            alto = 13 - y + (abs(x - 7.5) * .7) + rnd.random() * 1.6
            lado[y, x, :3] = brasa[max(0, 4 - int(alto * .72))]
    lado[14, 3:13, :3] = ferro[2]
    topo = pedra(rnd)
    yy, xx = np.mgrid[0:16, 0:16]; d = np.maximum(abs(xx - 7.5), abs(yy - 7.5))
    topo[d >= 7, :3] = cobre[1]; topo[0, :, :3] = topo[:, 0, :3] = cobre[2]; topo[15, :, :3] = topo[:, 15, :3] = cobre[0]
    topo[(d < 6) & (d >= 5), :3] = ferro[0]
    for y in range(3, 13):
        for x in range(3, 13):
            topo[y, x, :3] = brasa[int(np.clip(1.2 + 2.2 * rnd.random() + .5 * np.sin(x * 1.3 + y), 0, 4))]
    for x in (4, 7, 10):                                                          # grelha
        topo[3:13, x, :3] = ferro[1]; topo[3, x, :3] = ferro[2]
    for x, y in ((1, 1), (14, 1), (1, 14), (14, 14)):
        topo[y, x, :3] = rgb('FFD0A8')
    salvar(lado, 'block', 'forja_povos_lado.png')
    salvar(topo, 'block', 'forja_povos_topo.png')
    gravar(os.path.join(ASSETS, 'blockstates/forja_povos.json'), {'variants': {'': {'model': 'povosdomundo:block/forja_povos'}}})
    gravar(os.path.join(ASSETS, 'models/block/forja_povos.json'), {'parent': 'minecraft:block/cube_bottom_top', 'textures': {
        'top': 'povosdomundo:block/forja_povos_topo', 'bottom': 'minecraft:block/deepslate_bricks', 'side': 'povosdomundo:block/forja_povos_lado'}})
    gravar(os.path.join(ASSETS, 'models/item/forja_povos.json'), {'parent': 'povosdomundo:block/forja_povos'})
    gravar(os.path.join(DATA, 'recipes/forja_povos.json'), {'type': 'minecraft:crafting_shaped', 'category': 'misc', 'pattern': ['III', 'CBC', 'DDD'], 'key': {
        'I': {'item': 'minecraft:iron_ingot'}, 'C': {'item': 'minecraft:copper_ingot'}, 'B': {'item': 'minecraft:anvil'},
        'D': [{'item': 'minecraft:cobbled_deepslate'}, {'item': 'minecraft:deepslate'}]}, 'result': {'item': ID}})
    gravar(os.path.join(DATA, 'loot_tables/blocks/forja_povos.json'), {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [
        {'type': 'minecraft:item', 'name': ID}], 'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})


def tela():
    from cartas_fundo import riscos, ruido
    r = np.random.default_rng(17)
    larg, alt = 176, 180
    yy, xx = np.mgrid[0:alt, 0:larg]
    borda = np.minimum(np.minimum(xx, larg - 1 - xx), np.minimum(yy, alt - 1 - yy))
    liga = 24 + 12 * (yy // 12 % 2)
    junta = (yy % 12 == 11) | ((xx + liga) % 24 == 23)
    luz = np.where(junta, -.42, np.where((yy % 12 == 0) | ((xx + liga) % 24 == 0), .16, 0.0))
    pedra_ = rgb('4C4850') * (1 + luz + .14 * ruido(r, alt, larg, [(30, 2), (7, 1)]) + .06 * r.normal(0, 1, (alt, larg)) - .35 * np.exp(-(borda - 6) / 5.0))[..., None]
    calor = np.exp(-(((xx - 88) / 74.0) ** 2 + ((yy - 84) / 30.0) ** 2))[..., None]
    pedra_ = pedra_ + rgb('A83A0A') * calor * .55
    cobre = rgb('B0603A') * (1 + .18 * riscos(r, alt, larg, 90, 16) + .10 * r.normal(0, 1, (alt, larg)))[..., None]
    cobre = cobre * (1 + np.select([borda == 0, borda == 1, borda == 5, borda == 6], [-.7, .45, -.35, -.7], 0.0))[..., None]
    img = np.where(borda[..., None] < 7, cobre, pedra_)
    g = Image.new('RGBA', (256, 256), (0, 0, 0, 0))
    g.paste(Image.fromarray(np.clip(img, 0, 255).astype(np.uint8)), (0, 0))
    d = ImageDraw.Draw(g)
    for x in (4, 44, 88, 131, larg - 5):                                          # rebites
        for y in (3, alt - 4):
            d.ellipse((x - 2, y - 2, x + 1, y + 1), fill=(70, 34, 20, 255)); d.point((x - 1, y - 1), fill=(255, 214, 178, 255))
    # calha de metal derretido: do item ate o pronto
    d.rectangle((20, 82, 155, 86), fill=(30, 18, 16, 255))
    for x in range(21, 155):
        k = .5 + .5 * np.sin(x * .33) + r.random() * .5
        d.line((x, 83, x, 85), fill=(255, int(110 + 80 * k), int(20 + 50 * k), 255))
    d.line((21, 83, 154, 83), fill=(255, 236, 150, 255))
    d.rectangle((14, 24, 161, 80), fill=(40, 32, 36, 255)); d.rectangle((14, 24, 161, 80), outline=(20, 14, 16, 255)); d.line((15, 81, 161, 81), fill=(150, 90, 60, 255))

    def espaco(x, y, claro=(176, 104, 70, 255)):
        d.rectangle((x - 2, y - 2, x + 17, y + 17), fill=(24, 18, 22, 255)); d.rectangle((x - 1, y - 1, x + 17, y + 17), fill=claro)
        d.rectangle((x - 1, y - 1, x + 16, y + 16), fill=(38, 30, 34, 255)); d.rectangle((x, y, x + 15, y + 15), fill=(98, 88, 92, 255))
    for i, (x, y) in enumerate(POS):
        espaco(x, y, (240, 188, 84, 255) if i == 3 else (176, 104, 70, 255))
    x, y = POS[3]
    d.rectangle((x - 4, y - 4, x + 19, y + 19), outline=(240, 180, 70, 255))
    for x0 in (49, ):                                                             # mais
        d.rectangle((x0, 45, x0 + 6, 46), fill=(240, 200, 150, 255)); d.rectangle((x0 + 2, 43, x0 + 3, 48), fill=(240, 200, 150, 255))
    d.rectangle((82, 45, 85, 46), fill=(240, 200, 150, 255)); d.rectangle((83, 44, 84, 47), fill=(240, 200, 150, 255))
    d.polygon([(112, 44), (121, 44), (121, 40), (128, 46), (121, 52), (121, 48), (112, 48)], fill=(255, 150, 50, 255), outline=(110, 40, 12, 255))
    cx = lambda c: 8 + c * 18
    for l in range(3):
        for c in range(9):
            espaco(cx(c), 98 + l * 18)
    for c in range(9):
        espaco(cx(c), 156)
    os.makedirs(os.path.join(ASSETS, 'textures/gui'), exist_ok=True)
    g.save(os.path.join(ASSETS, 'textures/gui/forja_povos.png'))


def textos():
    for lang, t in TEXTOS.items():
        p = os.path.join(ASSETS, 'lang', lang + '.json')
        d = json.load(open(p, encoding='utf-8'))
        d.update(t)
        gravar(p, d)


def gerar():
    bloco()
    tela()
    textos()


if __name__ == '__main__':
    gerar()
