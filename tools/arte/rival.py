"""
Rival com memoria: as cicatrizes (camadas por cima da pele), a insignia e os textos.
Chamado por gerar_arte.py.
"""
import json
import os

import numpy as np

import feras as FR
import materiais as MT
from arte_base import RAMPS
from forja import ASSETS, DATA, gravar, salvar
from rustico import envelhecer

MOD = 'povosdomundo:'
L = 256


def _ruido(rng, escala):
    """Ruido suave que se repete nas bordas, de 0 a 1."""
    n = L // escala
    g = rng.random((n, n))
    p = np.arange(L) / escala
    i = p.astype(int)
    f = p - i
    f = f * f * (3 - 2 * f)
    a, b = i % n, (i + 1) % n
    topo = g[np.ix_(a, a)] * (1 - f) + g[np.ix_(a, b)] * f
    baixo = g[np.ix_(b, a)] * (1 - f) + g[np.ix_(b, b)] * f
    return topo * (1 - f[:, None]) + baixo * f[:, None]


def _vazio():
    return np.zeros((L, L, 4))


def _ponto(im, x, y, cor):
    """Um pixel; o que passa da beirada volta do outro lado."""
    im[int(y) % L, int(x) % L] = (*cor, 255)


def fogo():
    """Pele queimada: manchas de carvao com a beirada em carne viva e brasas presas nas rachaduras."""
    rng, im = np.random.default_rng(390), _vazio()
    n = _ruido(rng, 16) * .6 + _ruido(rng, 8) * .4
    fino, racha = rng.random((L, L)), np.abs(_ruido(rng, 8) - .5)
    carvao, carne, brasa = RAMPS['breu'], RAMPS['tripa'], RAMPS['ferrugem']
    for y in range(L):
        for x in range(L):
            v = n[y, x]
            if v < .57:
                continue
            if v < .60:
                im[y, x] = (*carne[2 + (fino[y, x] > .6)], 200)
            elif v < .62:
                im[y, x] = (*carne[0], 235)
            else:
                im[y, x] = (*carvao[int(fino[y, x] * 2.6)], 240)
                if racha[y, x] < .035 and v > .64:
                    im[y, x] = (*brasa[4 if fino[y, x] > .5 else 3], 255)
    return im


def flecha():
    """Buracos fundos com sangue escorrido e tocos de haste quebrada."""
    rng, im = np.random.default_rng(391), _vazio()
    sangue, breu, osso = RAMPS['tripa'], RAMPS['breu'], RAMPS['bone']
    for cy in range(8, L, 16):
        for cx in range(8, L, 16):
            x, y = cx + int(rng.integers(-4, 5)), cy + int(rng.integers(-4, 5))
            for dy in range(-2, 4):
                for dx in range(-2, 4):
                    if (dx - .5) ** 2 + (dy - .5) ** 2 < 6.4:
                        _ponto(im, x + dx, y + dy, sangue[1])
            for dy in range(2):
                for dx in range(2):
                    _ponto(im, x + dx, y + dy, breu[0])
            for k in range(int(rng.integers(4, 11))):
                _ponto(im, x + (k > 5), y + 3 + k, sangue[2 if k % 3 else 1])
            if rng.random() < .45:
                _ponto(im, x, y, osso[4]); _ponto(im, x + 1, y, osso[2]); _ponto(im, x, y + 1, osso[3])
    return im


def lamina():
    """Cortes longos mal fechados, com pontos de costura."""
    rng, im = np.random.default_rng(392), _vazio()
    sangue, linha = RAMPS['tripa'], RAMPS['breu']
    for cy in range(8, L, 17):
        for cx in range(8, L, 20):
            x, y = cx + rng.integers(-5, 6), cy + rng.integers(-5, 6)
            s, comp = rng.choice((-1, 1)), int(rng.integers(12, 24))
            for k in range(comp):
                px, py = int(x + s * k * .75), int(y + k)
                ponta = k < 2 or k > comp - 3
                _ponto(im, px, py, sangue[0])
                if not ponta:
                    _ponto(im, px + 1, py, sangue[3])
                    _ponto(im, px - 1, py, sangue[2])
                if k % 5 == 3 and not ponta:
                    for d in (-3, -2, 2, 3):
                        _ponto(im, px + d, py - (d > 0), linha[1])
    return im


def magia():
    """Veias roxas que ainda brilham por baixo da pele."""
    rng, im = np.random.default_rng(393), _vazio()
    a, b, fino = np.abs(_ruido(rng, 32) - .5), np.abs(_ruido(rng, 16) - .5), rng.random((L, L))
    onde, roxo = _ruido(rng, 32), RAMPS['amethyst']
    for y in range(L):
        for x in range(L):
            v = min(a[y, x] * 1.7, b[y, x])
            if onde[y, x] < .38 or v > .05:
                continue
            im[y, x] = (*roxo[5 if v < .012 and fino[y, x] > .3 else 3 if v < .028 else 1], 255 if v < .028 else 170)
    return im


def insignia():
    """Placa de comando arrancada da armadura: escudo amassado, caveira e um corte que atravessa tudo; tira de pano presa embaixo."""
    im, ferro, ouro, pano, breu = np.zeros((32, 32, 4)), RAMPS['steel'], RAMPS['gold'], RAMPS['tripa'], RAMPS['breu']
    for x0, fim in ((9, 30), (15, 28), (20, 31)):                        # tiras rasgadas
        for y in range(18, fim):
            for x in range(x0, x0 + 4):
                if y > fim - 3 and (x + y) % 2:
                    continue
                im[y, x] = (*pano[1 + (x - x0 == 1) + (y % 5 == 0)], 255)
    for y in range(3, 24):                                                # escudo
        meia = 10 if y < 13 else 10 - (y - 13) ** 1.25 * .52
        for x in range(32):
            d = abs(x - 15.5)
            if d > meia:
                continue
            borda = d > meia - 1.6 or y < 5
            im[y, x] = (*(ouro[int(np.clip(4 - (x > 17) - (y > 14), 0, 5))] if borda else ferro[int(np.clip(3 - (x > 18) - (y > 16) + (x < 10), 0, 5))]), 255)
    for y in range(8, 18):                                                # caveira
        for x in range(9, 23):
            dx, dy = x - 15.5, y - 11.5
            if dx * dx / 21 + dy * dy / 13 <= 1 or 14 <= y <= 17 and abs(dx) < 2.6:
                buraco = 1 < abs(dx) < 3.2 and 10.4 < y < 13.6 or y >= 15 and int(abs(dx) * 2) % 2 == 0
                im[y, x] = (*(breu[0] if buraco else RAMPS['bone'][5 if y < 10 else 4]), 255)
    for k in range(15):                                                   # o corte
        FR._ponto(im, 8 + k, 20 - k, breu[0])
        if 2 < k < 13:
            FR._ponto(im, 8 + k, 21 - k, ferro[5])
    for x, y in ((7, 6), (24, 6), (15, 21)):
        FR._ponto(im, x, y, ouro[5])
    return MT._contorno(envelhecer(im, 1901, escala=1, tom=1.0, rachas=.7, contraste=.45))


I, D, V = 'item.povosdomundo.', 'tooltip.povosdomundo.', 'rival.povosdomundo.'
NOMES = {
    'goblin': ['Snikk', 'Grizna', 'Bolgo', 'Tikrat', 'Zub', 'Murg', 'Fiksha', 'Krenk'],
    'kobold': ['Yipka', 'Drekk', 'Sizzo', 'Kurmak', 'Ratsu', 'Vikk', 'Meepra', 'Tozz'],
    'lizardfolk': ['Ssarak', 'Tzikal', 'Hesska', 'Ozzar', 'Ixtli', 'Skarn', 'Zethra', 'Uxmo'],
    'anao': ['Durgan', 'Brokka', 'Thrain', 'Helgrim', 'Oddvar', 'Mundra', 'Kargan', 'Balgrid'],
    'elfo': ['Aelith', 'Vaeron', 'Sylmar', 'Ithrel', 'Naeris', 'Calathor', 'Eldwen', 'Faelar'],
    'orc': ['Grask', 'Urzog', 'Morgha', 'Thokk', 'Ragdush', 'Shurka', 'Bolgrat', 'Karguk'],
    'morto': ['Malrec', 'Osgrim', 'Vesna', 'Corvan', 'Ulfar', 'Drusk', 'Nehemar', 'Sorga'],
    'exilado': ['Akuun', 'Velaan', 'Doraan', 'Ishara', 'Nobuun', 'Maraad', 'Tulesh', 'Orenaa'],
}
TEXTOS = {
    'pt_br': {
        I + 'insignia_rival': 'Insígnia do Rival', D + 'insignia_rival': 'Arrancada do guerreiro que jurou acabar com você.',
        V + 'insignia.mortes': 'Matou você %s vez(es)', V + 'insignia.quadro': 'Venda no quadro de um povo que não seja amigo do dele', V + 'insignia.amigo': 'O povo %s conhecia o dono disto. Eles não vão pagar.',
        V + 'nome': '%s %s, %s', V + 'patente.1': 'Soldado', V + 'patente.2': 'Sargento', V + 'patente.3': 'Capitão', V + 'patente.4': 'General', V + 'patente.5': 'Senhor da Guerra',
        V + 'apelido.matador': 'Algoz', V + 'apelido.fogo': 'Pele de Cinza', V + 'apelido.flecha': 'Mil Flechas', V + 'apelido.lamina': 'Cara Cortada', V + 'apelido.magia': 'Sangue Roxo',
        V + 'fala': '%s: "%s"', V + 'corra': 'Ele está fugindo! Acabe com ele antes que escape',
        V + 'escapou': '%s escapou ferido. Ele vai voltar, e vai lembrar do que você fez.', V + 'fim': '%s caiu de vez. A história de vocês termina aqui.',
        V + 'venceu.1': 'Guarde o meu nome. Hoje ele vale mais do que ontem.', V + 'venceu.2': 'Duas vezes, e a patente é minha. Continue assim!', V + 'venceu.3': 'Já são %s vezes. Estou ficando mal-acostumado.',
        V + 'volta.matou': 'Lembra de mim? Já matei você %s vez(es). Vim buscar mais uma.', V + 'volta.fogo': 'Sente o cheiro? É a pele que você queimou. Fogo não me assusta mais.',
        V + 'volta.flecha': 'Ainda tiro ponta de flecha das costas. Tente de perto, covarde.', V + 'volta.lamina': 'Olhe bem para a cicatriz que você me deu. Hoje eu devolvo.', V + 'volta.magia': 'A sua magia ainda corre nas minhas veias. Agora ela é minha.',
        V + 'foge': 'Hoje não! Isto não acabou!',
        V + 'conhece.fogo': 'Fogo de novo? Dessa eu já me curei.', V + 'conhece.flecha': 'Flechas! Aprendi a virar o ombro.', V + 'conhece.lamina': 'Esse golpe eu conheço.', V + 'conhece.magia': 'Esse truque não funciona duas vezes.',
        V + 'morre.1': 'Cheguei tão perto...', V + 'morre.2': 'Ninguém mais vai lembrar de você como eu.', V + 'morre.3': 'Foi uma boa guerra.',
    },
    'en_us': {
        I + 'insignia_rival': "Rival's Insignia", D + 'insignia_rival': 'Torn from the warrior who swore to end you.',
        V + 'insignia.mortes': 'Killed you %s time(s)', V + 'insignia.quadro': 'Sell at the board of a people not friendly to theirs', V + 'insignia.amigo': 'The %s people knew the owner of this. They will not pay.',
        V + 'nome': '%s %s, %s', V + 'patente.1': 'Soldier', V + 'patente.2': 'Sergeant', V + 'patente.3': 'Captain', V + 'patente.4': 'General', V + 'patente.5': 'Warlord',
        V + 'apelido.matador': 'the Slayer', V + 'apelido.fogo': 'Ashskin', V + 'apelido.flecha': 'Thousand Arrows', V + 'apelido.lamina': 'Cutface', V + 'apelido.magia': 'Purpleblood',
        V + 'fala': '%s: "%s"', V + 'corra': 'He is running! Finish him before he escapes',
        V + 'escapou': '%s escaped wounded. He will return, and he will remember what you did.', V + 'fim': '%s is down for good. Your story together ends here.',
        V + 'venceu.1': 'Keep my name. Today it is worth more than yesterday.', V + 'venceu.2': 'Twice, and the rank is mine. Keep it up!', V + 'venceu.3': '%s times now. You are spoiling me.',
        V + 'volta.matou': 'Remember me? I killed you %s time(s). I came for one more.', V + 'volta.fogo': 'Smell that? It is the skin you burned. Fire no longer scares me.',
        V + 'volta.flecha': 'I still pull arrowheads from my back. Try it up close, coward.', V + 'volta.lamina': 'Look closely at the scar you gave me. Today I return it.', V + 'volta.magia': 'Your magic still runs in my veins. Now it is mine.',
        V + 'foge': 'Not today! This is not over!',
        V + 'conhece.fogo': 'Fire again? I healed from that one.', V + 'conhece.flecha': 'Arrows! I learned to turn my shoulder.', V + 'conhece.lamina': 'I know that strike.', V + 'conhece.magia': 'That trick does not work twice.',
        V + 'morre.1': 'I was so close...', V + 'morre.2': 'No one else will remember you like I did.', V + 'morre.3': 'It was a good war.',
    },
}
for _t in TEXTOS.values():
    _t.update({V + f'nome.{povo}.{i}': n for povo, nomes in NOMES.items() for i, n in enumerate(nomes)})


def gerar():
    for nome, pele in (('fogo', fogo), ('flecha', flecha), ('lamina', lamina), ('magia', magia)):
        salvar(pele(), 'entity', f'cicatriz_{nome}.png')
    salvar(insignia(), 'item', 'insignia_rival.png')
    gravar(os.path.join(ASSETS, 'models/item/insignia_rival.json'), {'parent': 'item/generated', 'textures': {'layer0': MOD + 'item/insignia_rival'}})
    gravar(os.path.join(DATA, 'advancements/rival.json'), {'criteria': {'venceu': {'trigger': 'minecraft:impossible'}}})
    for lang, t in TEXTOS.items():
        p = os.path.join(ASSETS, 'lang', lang + '.json')
        d = json.load(open(p, encoding='utf-8'))
        d.update(t)
        json.dump(d, open(p, 'w', encoding='utf-8'), ensure_ascii=False, indent=2)
