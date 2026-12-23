"""
Alfas: olhos em brasa e cicatrizes acesas de cada criatura, o pedestal do trofeu e os textos.
Chamado por gerar_arte.py.
"""
import json
import os

import numpy as np

import blocos_3d as BL
import sprites_2d as S2
from forja import ASSETS, DATA, gravar, salvar

MOD = 'povosdomundo:'
ESPECIES = ('javali', 'aranha_cristal', 'crocodilo', 'troll', 'ent', 'lobo_gigante', 'cervo_real', 'crocodilo_gigante', 'javali_guerra', 'corcel_ossudo', 'dragonete')
NUCLEO, BRASA, BORDA = (255, 226, 130), (255, 118, 24), (120, 26, 4)
# em cada rosto, quais letras do desenho sao olhos; as outras criaturas tem cubos chamados olho_*
LETRAS = {'javali': 'R', 'javali_guerra': 'R', 'aranha_cristal': 'G', 'troll': 'E', 'ent': 'P', 'lobo_gigante': 'A', 'cervo_real': 'K', 'corcel_ossudo': 'A', 'dragonete': 'E'}


def olhos(mob):
    """A folha de luz da criatura: preto nao aparece, porque a camada soma luz ao que ja esta desenhado."""
    k = mob.HD
    alto = max(c.uv[1] + c.size[1] + c.size[2] for c in mob.cubes)
    tam = 128 if alto <= 128 else 256
    img = np.zeros((tam * k, tam * k, 4))
    rnd = np.random.RandomState(sum(map(ord, mob.name)))

    def ponto(x, y, cor):
        if img[y, x, :3].sum() < sum(cor):
            img[y, x] = (*cor, 255)

    def dentro(rect, x, y, cor):
        x0, y0, w, h = rect
        if x0 <= x < x0 + w and y0 <= y < y0 + h:
            ponto(x, y, cor)

    achou = 0
    for c in mob.cubes:
        faces = {f: tuple(a * k for a in r) for f, r in S2.box_faces(c.uv[0], c.uv[1], *c.size).items()}
        if c.name.startswith('olho'):
            for f in ('south', 'east', 'west', 'up'):
                x0, y0, w, h = faces[f]
                for y in range(h):
                    for x in range(w):
                        ponto(x0 + x, y0 + y, NUCLEO if 0 < x < w - 1 else BRASA)
            achou += 1
        if c.part != 'head' or 'south' not in c.face or mob.name not in LETRAS:
            continue
        linhas, legenda = c.face['south']
        x0, y0, w, h = rect = faces['south']
        oy = max(0, (h // k - len(linhas)) // 2)
        for r, linha in enumerate(linhas):
            ox = max(0, (w // k - len(linha)) // 2)
            for q, ch in enumerate(linha):
                if ch != LETRAS[mob.name] or ch not in legenda or legenda[ch][0] == 'black' and mob.name != 'cervo_real':
                    continue
                achou += 1
                px, py = x0 + (ox + q) * k, y0 + (oy + r) * k
                for dy in range(-1, k + 1):
                    for dx in range(-1, k + 1):
                        fora = (dx < 0 or dx >= k) + (dy < 0 or dy >= k)
                        dentro(rect, px + dx, py + dy, NUCLEO if fora == 0 else BRASA if fora == 1 else BORDA)
    assert achou, f'{mob.name}: nenhum olho encontrado'
    # cicatrizes: garras antigas nos flancos do maior cubo do corpo
    corpo = max((c for c in mob.cubes if c.part == 'body' and c.variant is None), key=lambda c: c.size[0] * c.size[1] * c.size[2])
    faces = {f: tuple(a * k for a in r) for f, r in S2.box_faces(corpo.uv[0], corpo.uv[1], *corpo.size).items()}
    for f in ('east', 'west', 'south', 'up'):
        x0, y0, w, h = rect = faces[f]
        if min(w, h) < 8:
            continue
        cx, cy, desce = x0 + rnd.randint(w // 5, max(w // 5 + 1, w // 2)), y0 + rnd.randint(1, max(2, h // 4)), rnd.choice((-1, 1))
        for g in range(3):
            x, y = cx + g * 4 * desce + (0 if desce > 0 else w // 3), cy + rnd.randint(0, 3)
            n = int(min(w, h) * rnd.uniform(.45, .75))
            for i in range(n):
                forca = 1 - abs(2 * i / n - 1)
                cor = tuple(int(a * (.35 + .5 * forca)) for a in BRASA)
                dentro(rect, x, y, cor)
                if forca > .55:
                    dentro(rect, x + 1, y, tuple(int(a * .8) for a in BORDA))
                y += 1
                x += rnd.choice((0, 0, 1)) * desce
    return img


def trofeu():
    """Pedestal de tronco velho com cinta de ferro, presas nos cantos e uma plaquinha."""
    uv = BL.folha('trofeu_alfa_detalhe', dict(tronco='darkwood', tampo='wood', ferro='ferrugem', presa='bone', placa='gold', couro='brownleather', pano='redcloth', escuro='breu'))
    b = BL.Bloco('trofeu_alfa', uv, {'particle': BL.P + 'trofeu_alfa_detalhe'})
    b.caixa([2, 0, 2], [14, 1.6, 14], 'tronco')
    b.caixa([3, 1.6, 3], [13, 5.4, 13], 'tampo')
    for x in (2.6, 11.6):
        for z in (2.6, 11.6):
            b.caixa([x, 1.2, z], [x + 1.8, 5.8, z + 1.8], 'tronco')
    b.caixa([2.8, 3, 2.8], [13.2, 4, 13.2], 'ferro')
    b.caixa([2, 5.4, 2], [14, 6.6, 14], 'tronco')
    b.caixa([2.8, 6.6, 2.8], [13.2, 7, 13.2], 'couro')
    for x, z, g in ((1.6, 1.6, 22.5), (13.2, 1.6, -22.5), (1.6, 13.2, 22.5), (13.2, 13.2, -22.5)):
        b.caixa([x, 5.2, z], [x + 1.2, 9, z + 1.2], 'presa', ('z', g))
        b.caixa([x - .2, 5, z - .2], [x + 1.4, 6.2, z + 1.4], 'ferro')
    b.caixa([5, 1.9, 2.3], [11, 4.9, 2.9], 'placa')
    b.caixa([5.8, 2.6, 2.1], [10.2, 3, 2.4], 'escuro'); b.caixa([5.8, 3.6, 2.1], [9, 4, 2.4], 'escuro')
    b.caixa([5.6, .6, 13.7], [10.4, 6.2, 14.2], 'pano')
    b.gravar()
    gravar(os.path.join(ASSETS, 'blockstates/trofeu_alfa.json'), {'variants': {f'facing={f}': {'model': BL.P + 'trofeu_alfa', **({'y': g} if g else {})} for f, g in
                                                                                       (('north', 0), ('east', 90), ('south', 180), ('west', 270))}})
    gravar(os.path.join(ASSETS, 'models/item/trofeu_alfa.json'), {'parent': BL.P + 'trofeu_alfa'})


A = 'alfa.povosdomundo.'
TEXTOS = {
    'pt_br': {
        A + 'nome': '%s Alfa', A + 'apareceu': 'Um Alfa! %s, %s vezes o tamanho normal.', A + 'cansou': 'O Alfa cansou! Suba nele com o botão direito.',
        A + 'segure': 'Segure firme: %s', A + 'derrubou': 'Ele derrubou você!', A + 'primeiro': 'Seu primeiro Alfa desta espécie: %s, %s vezes o normal. Está no livro.',
        A + 'recorde': 'Novo recorde: %s, %s vezes o normal. O anterior tinha %s.', A + 'vezes': '%s x', A + 'comando': 'Esta criatura não pode ser Alfa.',
        A + 'trofeu': 'Troféu: %s', A + 'trofeu.tamanho': '%s vezes o tamanho normal', A + 'trofeu.quem': 'Vencido por %s',
        'attribute.name.povosdomundo.tamanho': 'Tamanho', 'block.povosdomundo.trofeu_alfa': 'Troféu do Alfa', 'tooltip.povosdomundo.trofeu_alfa': 'Ponha em casa: mostra a miniatura do Alfa vencido.',
    },
    'en_us': {
        A + 'nome': 'Alpha %s', A + 'apareceu': 'An Alpha! %s, %s times the normal size.', A + 'cansou': 'The Alpha is exhausted! Right-click to climb on.',
        A + 'segure': 'Hold on: %s', A + 'derrubou': 'It threw you off!', A + 'primeiro': 'Your first Alpha of this kind: %s, %s times the normal size. It is in the book.',
        A + 'recorde': 'New record: %s, %s times the normal size. The last one was %s.', A + 'vezes': '%s x', A + 'comando': 'This creature cannot be an Alpha.',
        A + 'trofeu': 'Trophy: %s', A + 'trofeu.tamanho': '%s times the normal size', A + 'trofeu.quem': 'Defeated by %s',
        'attribute.name.povosdomundo.tamanho': 'Size', 'block.povosdomundo.trofeu_alfa': 'Alpha Trophy', 'tooltip.povosdomundo.trofeu_alfa': 'Place it at home: it shows a miniature of the defeated Alpha.',
    },
}


def gerar():
    trofeu()
    # conquista escondida, dada pelo codigo e usada pela missao do FTB Quests
    gravar(os.path.join(DATA, 'advancements/alfa.json'), {'criteria': {'venceu': {'trigger': 'minecraft:impossible'}}})
    for lang, t in TEXTOS.items():
        p = os.path.join(ASSETS, 'lang', lang + '.json')
        d = json.load(open(p, encoding='utf-8'))
        d.update(t)
        json.dump(d, open(p, 'w', encoding='utf-8'), ensure_ascii=False, indent=2)
