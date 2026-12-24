"""Liga Dourada dos Exilados: o metal claro das naves, com um filete de cristal. Parece ouro, mas e so enfeite."""
import json
import os

from PIL import Image

RAIZ = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'src/main/resources')
M = 'povosdomundo:'
CORES = {'e': (122, 78, 22), 'd': (168, 113, 33), 'm': (208, 152, 48), 'l': (235, 187, 78), 'b': (255, 226, 140),
         'x': (74, 40, 112), 'p': (126, 74, 184), 'q': (190, 140, 236)}
# chapa rebitada: moldura clara em cima e a esquerda, escura embaixo e a direita, losango de cristal no centro
DESENHO = ['bllllllllllllllm',
           'lbmmmmmmmmmmmmbd',
           'lmllllllllllllmd',
           'lmlmmmmmmmmmmdmd',
           'lmlmmmmxxmmmmdmd',
           'lmlmmmxqpxmmmdmd',
           'lmlmmxqpppxmmdmd',
           'lmlmxqqppppxmdmd',
           'lmlmxqppppxxmdmd',
           'lmlmmxppppxmmdmd',
           'lmlmmmxppxmmmdmd',
           'lmlmmmmxxmmmmdmd',
           'lmlmmmmmmmmmmdmd',
           'lmdddddddddddddd',
           'lbmmmmmmmmmmmmbe',
           'mdddddddddddddde']


def gravar(p, d):
    p = os.path.join(RAIZ, p)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, 'w', encoding='utf-8') as fp:
        json.dump(d, fp, ensure_ascii=False, indent=2)


def gerar():
    im = Image.new('RGB', (16, 16))
    for y, linha in enumerate(DESENHO):
        for x, c in enumerate(linha):
            im.putpixel((x, y), CORES[c])
    n = 'liga_exilada'
    A, D = 'assets/povosdomundo/', 'data/povosdomundo/'
    im.save(os.path.join(RAIZ, A + f'textures/block/{n}.png'))
    gravar(A + f'blockstates/{n}.json', {'variants': {'': {'model': M + 'block/' + n}}})
    gravar(A + f'models/block/{n}.json', {'parent': 'minecraft:block/cube_all', 'textures': {'all': M + 'block/' + n}})
    gravar(A + f'models/item/{n}.json', {'parent': M + 'block/' + n})
    gravar(D + f'loot_tables/blocks/{n}.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': M + n}],
                                                'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})
    p = os.path.join(RAIZ, 'data/minecraft/tags/blocks/mineable/pickaxe.json')
    d = json.load(open(p))
    if M + n not in d['values']:
        d['values'].append(M + n)
        gravar('data/minecraft/tags/blocks/mineable/pickaxe.json', d)
    for lang in ('pt_br', 'en_us'):
        p = A + f'lang/{lang}.json'
        d = json.load(open(os.path.join(RAIZ, p), encoding='utf-8'))
        d['block.povosdomundo.' + n] = 'Liga Dourada dos Exilados'
        gravar(p, d)


if __name__ == '__main__':
    gerar()
