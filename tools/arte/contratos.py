"""
Contratos de fera: o cartaz e os textos (nomes, charadas, pistas).
Chamado por gerar_arte.py.
"""
import json
import math
import os

import numpy as np

import feras as FR
import materiais as MT
from arte_base import RAMPS
from forja import ASSETS, DATA, gravar, salvar
from rustico import envelhecer

MOD = 'povosdomundo:'


def cartaz():
    """Papel rasgado com um cranio desenhado a carvao, tres riscos de garra e um prego."""
    im, papel, sangue, tinta = np.zeros((32, 32, 4)), RAMPS['mortopalido'], RAMPS['tripa'], RAMPS['breu']
    for y in range(2, 31):
        esq, dir_ = 5 + (math.sin(y * 1.7) > .5), 26 - (math.sin(y * 2.3 + 1) > .4) - (y > 26) * (y - 26)
        for x in range(esq, dir_ + 1):
            if y > 28 and (x * 7) % 5 < 2:
                continue
            borda = x in (esq, dir_) or y == 2
            im[y, x] = (*papel[int(np.clip(4 - borda * 2 - (math.sin(x * .8 + y * .5) > .8) - (y > 24), 0, 5))], 255)
    for x in range(9, 23):
        im[5, x] = (*tinta[1], 255) if x % 4 else im[5, x]
        im[27, x] = (*tinta[2], 255) if x % 5 > 1 else im[27, x]
    for y in range(9, 24):                                                # cranio com chifres
        for x in range(8, 25):
            dx, dy = x - 15.5, y - 15
            if dx * dx / 22 + dy * dy / 18 <= 1 or 17 <= y <= 21 and abs(dx) < 2.6:
                olho = 1.2 < abs(dx) < 3.4 and 13.5 < y < 17
                dente = y >= 20 and int(abs(dx) * 2) % 2 == 0
                im[y, x] = (*(papel[5] if not (olho or dente) else tinta[0]), 255)
    for s in (-1, 1):
        for k, (x, y) in enumerate(((5, 11), (6, 10), (7, 9), (7, 8), (7, 7))):
            FR._ponto(im, int(15.5 + s * x), y, tinta[1])
    for r in range(3):                                                    # garra
        for k in range(11):
            FR._ponto(im, 13 + r * 4 + k // 2, 11 + k + r, sangue[1 + (k % 3 == 0)])
    for x, y, c in ((15, 2, 4), (16, 2, 3), (15, 3, 2), (16, 3, 1)):
        FR._ponto(im, x, y, RAMPS['ferrugem'][c])
    return MT._contorno(envelhecer(im, 1810, escala=1, tom=1.0, rachas=.5, contraste=.4))


I, D, V = 'item.povosdomundo.', 'tooltip.povosdomundo.', 'contrato.povosdomundo.'
# id: (nome, versos da charada, como acorda)
PT = {
    'rasga_monte': ('Rasga-Monte', ['Doze irmãos do mesmo pasto,', 'um atrás do outro, sem trocar de rastro.', 'O cheiro sobe, a serra escuta,', 'e quem tem fome desce à luta.'], 'Doze do mesmo pasto. Lá longe, alguma coisa farejou o ar.'),
    'viuva': ('Viúva de Vidro', ['Limpe a casa dela sem ver o dia:', 'quinze vezes, na pedra fria.', 'Quem olha o céu começa de novo.', 'Quem não olha, conhece o povo.'], 'A caverna ficou quieta demais. Um tilintar de vidro vem descendo.'),
    'mordida': ('Velho Mordida', ['De noite a água guarda um segredo:', 'puxe quatro peixes sem ter medo.', 'O quinto que morder a linha', 'não cabe em nenhuma cozinha.'], 'A linha deu um puxão. Isso não é peixe.'),
    'quebra_cerca': ('Quebra-Cerca', ['Ele não planta, mas sabe a hora', 'em que o trigo maduro vai embora.', 'Vinte e quatro pés no mesmo chão', 'e a cerca vira palito na mão.'], 'A colheita terminou, e alguém não gostou de ficar sem a parte dele.'),
    'raiz_negra': ('Raiz Negra', ['Na mesma noite, dezesseis pedaços', 'da mata que cresce devagar nos braços.', 'O machado canta, a raiz desperta', 'e deixa a floresta de porta aberta.'], 'O chão rangeu. A floresta contou cada tronco.'),
    'conde': ('Conde sem Reino', ['Quando a lua está bem no meio', 'e o morto não acha recreio,', 'uma só badalada de bronze', 'acorda quem dorme desde as onze.'], 'O sino ainda soava quando a terra respondeu.'),
}
EN = {
    'rasga_monte': ('Hillrender', ['Twelve brothers from a single herd,', 'one by one, without a word.', 'The scent climbs up, the mountain hears,', 'and something hungry pricks its ears.'], 'Twelve from the same herd. Far away, something sniffed the air.'),
    'viuva': ('The Glass Widow', ['Clean her house without the day:', 'fifteen times, in stone and clay.', 'Look at the sky and start anew.', 'Do not look, and she finds you.'], 'The cave went too quiet. A tinkle of glass is coming down.'),
    'mordida': ('Old Bite', ['At night the water keeps a tale:', 'pull four fish and do not fail.', 'The fifth to bite upon your line', 'is not a thing on which you dine.'], 'The line jerked. That is no fish.'),
    'quebra_cerca': ('Fencebreaker', ['He never sows, but knows the day', 'the ripened wheat is hauled away.', 'Twenty-four stalks from out the ground', 'and splinters where the fence was found.'], 'The harvest is over, and someone did not get his share.'),
    'raiz_negra': ('Blackroot', ['Within one night, sixteen in all,', 'the logs that took so long, so tall.', 'The axe will sing, the root will wake,', 'and count each trunk you dared to take.'], 'The ground creaked. The forest counted every trunk.'),
    'conde': ('The Count of Nowhere', ['When the moon stands in the middle', 'and the dead still guess the riddle,', 'one bronze toll, and only one,', 'wakes a sleeper from his stone.'], 'The bell was still ringing when the earth answered.'),
}
TEXTOS = {
    'pt_br': {
        I + 'cartaz_contrato': 'Cartaz de Contrato', D + 'cartaz_contrato': 'Use para saber em que pé está a caçada.', V + 'cartaz': 'Procura-se: %s', V + 'cartaz.livro': 'A fraqueza dela está no Livro dos Povos.',
        V + 'titulo': 'Contrato: %s', V + 'quadro.leia': 'Passe o mouse para ler a charada', V + 'quadro.aceito': 'A charada está no cartaz',
        V + 'metade': 'Alguma coisa está prestando atenção.', V + 'ceu': 'A luz do céu espantou o que vinha. Comece de novo lá embaixo.',
        V + 'pista.1': 'Um osso roído, ainda quente. As pegadas seguem.', V + 'pista.2': 'Árvores raspadas na altura da sua cabeça. Está perto.', V + 'pista.3': 'O mato está amassado e o silêncio é total. É logo ali.',
        V + 'apareceu': '%s apareceu!', V + 'duro': 'O golpe quase não entrou. %s tem uma fraqueza.', V + 'fraco': 'Acertou a fraqueza! %s sentiu.',
        V + 'situacao.morta': '%s está morto. Volte ao quadro para receber.', V + 'situacao.nada': 'Este contrato não é mais seu.', V + 'situacao.solta': '%s está à solta por aqui.',
        V + 'situacao.sumiu': '%s sumiu sem deixar rastro. Resolva a charada outra vez.', V + 'situacao.rastro': 'O rastro segue para o %s, a uns %s blocos.',
        **{V + 'rumo.' + k: v for k, v in dict(norte='norte', sul='sul', leste='leste', oeste='oeste', nordeste='nordeste', noroeste='noroeste', sudeste='sudeste', sudoeste='sudoeste').items()},
    },
    'en_us': {
        I + 'cartaz_contrato': 'Contract Poster', D + 'cartaz_contrato': 'Use to check how the hunt is going.', V + 'cartaz': 'Wanted: %s', V + 'cartaz.livro': 'Its weakness is in the Book of Peoples.',
        V + 'titulo': 'Contract: %s', V + 'quadro.leia': 'Hover to read the riddle', V + 'quadro.aceito': 'The riddle is on the poster',
        V + 'metade': 'Something is paying attention.', V + 'ceu': 'The light of the sky scared it off. Start again down below.',
        V + 'pista.1': 'A gnawed bone, still warm. The tracks go on.', V + 'pista.2': 'Trees scraped at the height of your head. It is close.', V + 'pista.3': 'Crushed bushes and total silence. It is right there.',
        V + 'apareceu': '%s has appeared!', V + 'duro': 'The blow barely went in. %s has a weakness.', V + 'fraco': 'You hit the weak spot! %s felt it.',
        V + 'situacao.morta': '%s is dead. Return to the board to get paid.', V + 'situacao.nada': 'This contract is no longer yours.', V + 'situacao.solta': '%s is loose around here.',
        V + 'situacao.sumiu': '%s vanished without a trace. Solve the riddle again.', V + 'situacao.rastro': 'The trail goes %s, about %s blocks.',
        **{V + 'rumo.' + k: v for k, v in dict(norte='north', sul='south', leste='east', oeste='west', nordeste='northeast', noroeste='northwest', sudeste='southeast', sudoeste='southwest').items()},
    },
}
for _lang, _feras in (('pt_br', PT), ('en_us', EN)):
    for _id, (_nome, _versos, _acorda) in _feras.items():
        TEXTOS[_lang].update({V + _id: _nome, V + _id + '.charada': '\n'.join(_versos), V + _id + '.acordou': _acorda, **{V + f'{_id}.verso.{i + 1}': v for i, v in enumerate(_versos)}})


def gerar():
    salvar(cartaz(), 'item', 'cartaz_contrato.png')
    gravar(os.path.join(ASSETS, 'models/item/cartaz_contrato.json'), {'parent': 'item/generated', 'textures': {'layer0': MOD + 'item/cartaz_contrato'}})
    gravar(os.path.join(DATA, 'advancements/contrato.json'), {'criteria': {'cumpriu': {'trigger': 'minecraft:impossible'}}})
    for fera, especie in (('rasga_monte', 'troll'), ('viuva', 'aranha_cristal'), ('mordida', 'crocodilo'), ('quebra_cerca', 'javali'), ('raiz_negra', 'ent'), ('conde', 'morto_cavaleiro')):      # o mesmo que a especie deixa
        despojos = json.load(open(os.path.join(DATA, f'loot_tables/entities/{especie}.json')))
        gravar(os.path.join(DATA, f'loot_tables/entities/{fera}.json'), {**despojos, 'pools': [q for q in despojos['pools'] if 'ovo_' not in json.dumps(q)]})
    for lang, t in TEXTOS.items():
        t.update({'entity.povosdomundo.' + fera: t[V + fera] for fera in PT})
        p = os.path.join(ASSETS, 'lang', lang + '.json')
        d = json.load(open(p, encoding='utf-8'))
        d.update(t)
        json.dump(d, open(p, 'w', encoding='utf-8'), ensure_ascii=False, indent=2)
