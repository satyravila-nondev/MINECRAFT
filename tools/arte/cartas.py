"""
Cartas: arte (moldura por nivel + retrato da criatura), modelos, receitas de fusao, textos e a tag das armas.

Rodar sozinho: python tools/arte/cartas.py [--previa previa.png]
As criaturas e atributos vem de src/main/java/com/povosdomundo/cartas/TipoCarta.java.
"""
import argparse
import json
import os
import re

import numpy as np
from PIL import Image

import classes as CL
import criaturas as CK
from arte_base import raycast, view

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
RES = os.path.join(ROOT, 'src/main/resources')
ASSETS = os.path.join(RES, 'assets/povosdomundo')
DATA = os.path.join(RES, 'data/povosdomundo')
JAVA = os.path.join(ROOT, 'src/main/java/com/povosdomundo')
NIVEIS = ['comum', 'media', 'rara', 'lendaria']
# nivel -> (borda escura, borda, brilho, fundo de cima, fundo de baixo)
MOLDURA = {
    'comum': ('4A4A4A', '9A9A96', 'D8D8D0', 'C9BFA2', '9C9073'),
    'media': ('1F4A24', '4C9A4E', '9CE08C', 'BFD0A0', '7F9C6A'),
    'rara': ('163A66', '3A86D0', '9ED8FF', 'A9C6DC', '5F86AC'),
    'lendaria': ('6A3E08', 'E0A020', 'FFE890', 'F0D9A0', 'B98540'),
    'campeao': ('3C1258', 'A040D0', 'F0A8FF', 'D8B0E4', '6E3A8C'),
}
CHEFE = {'goblin': 'goblin_bruto', 'kobold': 'kobold_lanceiro', 'lizardfolk': 'lizardfolk_escudeiro',
         'anao': 'anao_guerreiro', 'elfo': 'elfo_guardiao'}
ICONE = {
    'DANO': ('D83A32', ['....#', '...#.', '#.#..', '.#...', '#.#..']),
    'ARMADURA': ('4C8CE0', ['#####', '#####', '#####', '.###.', '..#..']),
    'VELOCIDADE': ('F0D040', ['..##.', '.##..', '####.', '..##.', '.##..']),
    'CAMPEAO': ('FFD850', ['#.#.#', '#####', '#####', '.....', '#####']),
}
TEXTOS = {
    'pt_br': {
        'itemGroup.povosdomundo.cartas': 'Povos do Mundo: Cartas',
        'carta.povosdomundo.nome': 'Carta de %s (%s)',
        'carta.povosdomundo.nivel.comum': 'Comum', 'carta.povosdomundo.nivel.media': 'Média',
        'carta.povosdomundo.nivel.rara': 'Rara', 'carta.povosdomundo.nivel.lendaria': 'Lendária',
        'carta.povosdomundo.nivel.campeao': 'Campeão',
        'carta.povosdomundo.atributo.dano': '+%s de dano', 'carta.povosdomundo.atributo.armadura': '+%s de armadura',
        'carta.povosdomundo.atributo.velocidade': '+%s%% de velocidade',
        'carta.povosdomundo.efeito.campeao_goblin': '+25% de dano pelas costas',
        'carta.povosdomundo.efeito.campeao_kobold': '10% de chance de atordoar',
        'carta.povosdomundo.efeito.campeao_lizardfolk': '20% de chance de envenenar',
        'carta.povosdomundo.efeito.campeao_anao': 'Fura parte da armadura do alvo',
        'carta.povosdomundo.efeito.campeao_elfo': '15% de chance de curar meio coração ao acertar',
        'carta.povosdomundo.como_encaixar': 'Segure a carta e clique com o botão direito na arma',
        'carta.povosdomundo.como_fundir': 'Junte 5 iguais na bancada para subir de nível',
        'carta.povosdomundo.vazio': 'Encaixe vazio',
        'carta.povosdomundo.raridade.comum': 'Arma comum', 'carta.povosdomundo.raridade.rara': 'Arma rara',
        'carta.povosdomundo.raridade.epica': 'Arma épica', 'carta.povosdomundo.raridade.lendaria': 'Arma lendária',
    },
    'en_us': {
        'itemGroup.povosdomundo.cartas': 'Peoples of the World: Cards',
        'carta.povosdomundo.nome': '%s Card (%s)',
        'carta.povosdomundo.nivel.comum': 'Common', 'carta.povosdomundo.nivel.media': 'Uncommon',
        'carta.povosdomundo.nivel.rara': 'Rare', 'carta.povosdomundo.nivel.lendaria': 'Legendary',
        'carta.povosdomundo.nivel.campeao': 'Champion',
        'carta.povosdomundo.atributo.dano': '+%s damage', 'carta.povosdomundo.atributo.armadura': '+%s armor',
        'carta.povosdomundo.atributo.velocidade': '+%s%% speed',
        'carta.povosdomundo.efeito.campeao_goblin': '+25% damage from behind',
        'carta.povosdomundo.efeito.campeao_kobold': '10% chance to stun',
        'carta.povosdomundo.efeito.campeao_lizardfolk': '20% chance to poison',
        'carta.povosdomundo.efeito.campeao_anao': "Pierces part of the target's armor",
        'carta.povosdomundo.efeito.campeao_elfo': '15% chance to heal half a heart on hit',
        'carta.povosdomundo.como_encaixar': 'Hold the card and right-click the weapon',
        'carta.povosdomundo.como_fundir': 'Combine 5 of the same to level up',
        'carta.povosdomundo.vazio': 'Empty socket',
        'carta.povosdomundo.raridade.comum': 'Common weapon', 'carta.povosdomundo.raridade.rara': 'Rare weapon',
        'carta.povosdomundo.raridade.epica': 'Epic weapon', 'carta.povosdomundo.raridade.lendaria': 'Legendary weapon',
    },
}


def hx(s):
    return tuple(int(s[i:i + 2], 16) for i in (0, 2, 4)) + (255,)


def tipos():
    """[(id, atributo ou CAMPEAO)] lidos do enum Java, para os dois lados nunca divergirem."""
    src = open(os.path.join(JAVA, 'cartas/TipoCarta.java'), encoding='utf-8').read()
    achados = re.findall(r'^    ([A-Z_]+)\((?:Atributo\.([A-Z]+)|null)\)[,;]', src, re.M)
    return [(n.lower(), a or 'CAMPEAO') for n, a in achados]


def armas():
    """Armas registradas em ModItems (tudo que e sword/bow/lanca/machado/picareta; sem armadura, escudo e ovos)."""
    src = open(os.path.join(JAVA, 'ModItems.java'), encoding='utf-8').read()
    nomes = re.findall(r'= (?:sword|bow)\("(\w+)"', src)
    nomes += re.findall(r'register\("(\w+)",\s*\(\) -> new (?:SwordItem|PickaxeItem|AxeItem|LizardSpearItem|ElvenBowItem)\(', src)
    return sorted(set(nomes))


def moldura(nivel):
    escuro, borda, brilho, f0, f1 = (hx(c) for c in MOLDURA[nivel])
    img = Image.new('RGBA', (32, 32), (0, 0, 0, 0))
    p = img.load()
    x0, x1, y0, y1 = 4, 27, 1, 30
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            d = min(x - x0, x1 - x, y - y0, y1 - y)
            if d == 0:
                if (x in (x0, x1)) and (y in (y0, y1)):
                    continue
                p[x, y] = escuro
            elif d == 1:
                p[x, y] = brilho if (x == x0 + 1 or y == y0 + 1) else borda
            elif d == 2:
                p[x, y] = escuro if y != 23 else borda
            else:
                t = (y - y0) / (y1 - y0)
                p[x, y] = tuple(int(a * (1 - t) + b * t) for a, b in zip(f0, f1))
    for x in range(x0 + 2, x1 - 1):                 # faixa do atributo
        p[x, 23] = escuro
        for y in range(24, y1 - 2):
            p[x, y] = tuple(int(v * 0.45) for v in borda[:3]) + (255,)
    if nivel in ('rara', 'lendaria', 'campeao'):    # joias nos cantos
        for (x, y) in ((x0 + 1, y0 + 1), (x1 - 1, y0 + 1), (x0 + 1, y1 - 1), (x1 - 1, y1 - 1)):
            p[x, y] = (255, 255, 255, 255)
    return img


def cabeca(mob):
    """Render da cabeca da criatura (textura 0), recortado e reduzido para o retrato."""
    mob.allocate()
    tex = mob.texture(0)
    cubos = mob.cubes
    mob.cubes = [c for c in cubos if c.part in ('head', 'hat') and c.variant in (None, 0)]
    els = mob.elements(0, 't')
    mob.cubes = cubos
    lo = np.min([e['f'] for e in els], 0); hi = np.max([e['t'] for e in els], 0)
    centro, tam = (lo + hi) / 2, float(np.max(hi - lo)) * 1.6
    im = raycast(els, {'t': tex}, view(8, -28), 160, span=tam, center=tuple(centro))
    im = im.crop(im.getbbox())
    k = min(25 / im.width, 18 / im.height)            # orelhas largas passam da janela e sao cortadas
    im = im.resize((max(1, round(im.width * k)), max(1, round(im.height * k))), Image.BOX)
    a = np.array(im)
    a[..., 3] = np.where(a[..., 3] > 110, 255, 0)
    sobra = max(0, a.shape[1] - 18)
    a = a[:, sobra // 2:a.shape[1] - (sobra - sobra // 2)]
    return Image.fromarray(a, 'RGBA')


def retrato(mob, atributo):
    img = Image.new('RGBA', (32, 32), (0, 0, 0, 0))
    c = cabeca(mob)
    x, y = 16 - c.width // 2, 13 - c.height // 2
    sombra = Image.new('RGBA', c.size, (20, 16, 24, 255))
    for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
        img.paste(sombra, (x + dx, y + dy), c)
    img.paste(c, (x, y), c)
    cor, linhas = ICONE[atributo]
    for j, linha in enumerate(linhas):
        for i, ch in enumerate(linha):
            if ch == '#':
                img.putpixel((14 + i, 23 + j), hx(cor))
    return img


def gravar(caminho, dados):
    os.makedirs(os.path.dirname(caminho), exist_ok=True)
    with open(caminho, 'w', encoding='utf-8') as fp:
        json.dump(dados, fp, ensure_ascii=False, indent=2)


def gerar():
    mobs = {s.id: s.build for s in CL.WARRIORS}
    mobs.update({fn.__name__: fn for fn in CK.CRIATURAS + CK.HUMANOIDES})
    tex = os.path.join(ASSETS, 'textures/item/carta')
    os.makedirs(tex, exist_ok=True)
    molduras = {n: moldura(n) for n in MOLDURA}
    for n, im in molduras.items():
        im.save(os.path.join(tex, f'moldura_{n}.png'))
    retratos = {}
    for cid, atributo in tipos():
        origem = CHEFE[cid[len('campeao_'):]] if atributo == 'CAMPEAO' else cid
        retratos[cid] = retrato(mobs[origem](), atributo)
        retratos[cid].save(os.path.join(tex, f'retrato_{cid}.png'))
        for k, n in enumerate(['campeao'] if atributo == 'CAMPEAO' else NIVEIS):
            item = f'carta_{cid}' if atributo == 'CAMPEAO' else f'carta_{cid}_{n}'
            gravar(os.path.join(ASSETS, f'models/item/{item}.json'), {"parent": "item/generated", "textures": {
                "layer0": f"povosdomundo:item/carta/moldura_{n}", "layer1": f"povosdomundo:item/carta/retrato_{cid}"}})
            if atributo != 'CAMPEAO' and k < 3:
                gravar(os.path.join(DATA, f'recipes/cartas/{cid}_{NIVEIS[k + 1]}.json'), {
                    "type": "minecraft:crafting_shapeless", "category": "misc", "group": "povosdomundo_cartas",
                    "ingredients": [{"item": f"povosdomundo:{item}"}] * 5,
                    "result": {"item": f"povosdomundo:carta_{cid}_{NIVEIS[k + 1]}"}})
    gravar(os.path.join(DATA, 'recipes/cartas/retirar_carta.json'), {"type": "povosdomundo:retirar_carta", "category": "misc"})
    gravar(os.path.join(DATA, 'tags/items/armas_com_encaixe.json'),
           {"replace": False, "values": [f'povosdomundo:{a}' for a in armas()]})
    for lang, textos in TEXTOS.items():
        p = os.path.join(ASSETS, 'lang', lang + '.json')
        d = json.load(open(p, encoding='utf-8'))
        d.update(textos)
        gravar(p, d)
    return molduras, retratos


def previa(molduras, retratos, path):
    z = 4
    ids = list(retratos)
    comuns, chefes = [i for i in ids if not i.startswith('campeao')], [i for i in ids if i.startswith('campeao')]
    linhas = [[(i, NIVEIS[(k // 7) % 4]) for k, i in enumerate(comuns)][a:a + 7] for a in range(0, len(comuns), 7)]
    linhas.append([(i, 'campeao') for i in chefes])
    W, H = 7 * 32 * z + 80, len(linhas) * (32 * z + 14) + 30
    s = Image.new('RGBA', (W, H), (34, 36, 44, 255))
    for r, linha in enumerate(linhas):
        for c, (i, n) in enumerate(linha):
            im = molduras[n].copy()
            im.alpha_composite(retratos[i])
            s.alpha_composite(im.resize((32 * z, 32 * z), Image.NEAREST), (20 + c * (32 * z + 6), 18 + r * (32 * z + 14)))
    s.convert('RGB').save(path)


if __name__ == '__main__':
    ap = argparse.ArgumentParser()
    ap.add_argument('--previa')
    a = ap.parse_args()
    m, r = gerar()
    if a.previa:
        previa(m, r, a.previa)
    print(len(r), 'cartas;', len(armas()), 'armas com encaixe')
