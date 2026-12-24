"""
Reputacao: quadro de recompensas e caixa de entrega de cada povo, tela de madeira, Bandeira de Paz, trompas dos aliados e os textos.
Chamado por gerar_arte.py.
"""
import json
import os

import numpy as np

import blocos_3d as BL
from arte_base import RAMPS, sprite
from forja import ASSETS, DATA, gravar, rgb, salvar
from rustico import envelhecer

MOD = 'povosdomundo:'
P = MOD + 'block/'
# madeira do poste, tabua, metal das ferragens, pano da faixa e enfeite do alto
POVOS = {'goblin': ('darkwood', 'wood', 'ferrugem', 'redcloth', 'copper'), 'kobold': ('brownleather', 'copper', 'copper', 'purplecloth', 'amethyst'),
         'lizardfolk': ('crocolodo', 'lizardbrown', 'bone', 'scales', 'lizardcrest'), 'anao': ('dsteel', 'darkwood', 'steel', 'bluecloth', 'gold'),
         'elfo': ('whitecloth', 'wood', 'silver', 'leaves', 'cloth'), 'orc': ('darkwood', 'brownleather', 'dsteel', 'redcloth', 'bone'),
         'exilado': ('exilclaro', 'exilroxo', 'gold', 'bluecloth', 'prisma')}
GIRO = {'north': 0, 'east': 90, 'south': 180, 'west': 270}


def _pixel(t, x, y, c):
    if 0 <= y < t.shape[0] and 0 <= x < t.shape[1]:
        t[y, x] = (*c[:3], 255)


def papeis():
    """Quatro avisos rabiscados numa folha de 32x32, cada um em um quarto. Servem para todos os quadros."""
    t = np.zeros((32, 32, 4))
    rnd = np.random.default_rng(71)
    papel, tinta = [rgb(c) for c in ('8A7048', 'C9AE7C', 'E6D2A2', 'F4E6C2')], rgb('4A3420')
    for q in range(4):
        ox, oy = q % 2 * 16, q // 2 * 16
        for y in range(16):
            for x in range(16):
                rasgo = rnd.random() < .5 and (x in (0, 15) or y == 15)
                if not rasgo:
                    _pixel(t, ox + x, oy + y, papel[1] if x in (0, 15) or y in (0, 15) else papel[2] if rnd.random() < .8 else papel[3])
        for y in range(8, 14, 2):
            for x in range(3, 13 - int(rnd.integers(0, 5))):
                if rnd.random() < .85:
                    _pixel(t, ox + x, oy + y, tinta)
        if q == 0:                                                  # caveira
            for x, y in ((6, 2), (7, 2), (8, 2), (9, 2), (5, 3), (6, 3), (7, 3), (8, 3), (9, 3), (10, 3), (5, 4), (7, 4), (8, 4), (10, 4), (6, 5), (7, 5), (8, 5), (9, 5), (7, 6), (9, 6)):
                _pixel(t, ox + x, oy + y, tinta)
        elif q == 1:                                                # espadas cruzadas
            for i in range(6):
                _pixel(t, ox + 5 + i, oy + 1 + i, rgb('7A2E1E')); _pixel(t, ox + 10 - i, oy + 1 + i, rgb('7A2E1E'))
        elif q == 2:                                                # saco de itens
            for y in range(1, 7):
                for x in range(6 - y // 2, 10 + y // 2):
                    _pixel(t, ox + x, oy + y, rgb('8A5A2A') if y > 2 else rgb('5A3A1A'))
        else:                                                       # selo de cera
            for y in range(1, 7):
                for x in range(5, 11):
                    if (x - 7.5) ** 2 + (y - 3.5) ** 2 < 8:
                        _pixel(t, ox + x, oy + y, rgb('B03428') if x + y < 11 else rgb('7A1E18'))
    salvar(envelhecer(t, 72, escala=1, tom=0.95, rachas=0.3, contraste=0.4), 'block', 'quadro_papeis.png')


def _uv(povo):
    poste, tabua, metal, pano, enfeite = POVOS[povo]
    return BL.folha(f'quadro_{povo}_detalhe', dict(poste=poste, tabua=tabua, tabua2=tabua, metal=metal, pano=pano, enfeite=enfeite, escuro='breu', corda='straw'))


def _bloco(nome, povo, uv, **tex):
    b = BL.Bloco(nome, uv, tex)
    b.texturas = {'d': f'{P}quadro_{povo}_detalhe', 'particle': f'{P}quadro_{povo}_detalhe', **tex}
    return b


def quadro(povo, uv):
    b = _bloco(f'quadro_{povo}', povo, uv, papel=P + 'quadro_papeis')
    for x in (-3.5, 16.5):                                          # postes, com base de ferro e corda
        b.caixa([x, 0, 6.5], [x + 3, 28, 9.5], 'poste')
        b.caixa([x - .5, 0, 6], [x + 3.5, 2.4, 10], 'metal')
        b.caixa([x - .3, 23, 6.2], [x + 3.3, 24.6, 9.8], 'corda')
    for i, (y, h) in enumerate(((8, 5.4), (13.6, 5.6), (19.4, 5))):   # tres tabuas, um pouco tortas
        b.caixa([-1 - .4 * (i % 2), y, 7.2 + .2 * (i % 2)], [17 + .4 * (i != 1), y + h, 8.8], 'tabua' if i % 2 else 'tabua2')
    b.caixa([-1, 7.2, 6.8], [17, 8.2, 9.2], 'metal'); b.caixa([-1, 24.2, 6.8], [17, 25.2, 9.2], 'metal')
    b.caixa([-5, 27.2, 4.4], [21, 28.4, 8.4], 'poste', ('x', 22.5))   # telhadinho de duas aguas
    b.caixa([-5, 27.2, 7.6], [21, 28.4, 11.6], 'poste', ('x', -22.5))
    b.caixa([-5.4, 28.2, 7.2], [21.4, 29.4, 8.8], 'metal')
    b.caixa([5, 25.2, 6.6], [11, 28.6, 7], 'pano'); b.caixa([6, 24, 6.5], [10, 25.4, 6.9], 'pano')
    b.caixa([6.8, 26, 6.1], [9.2, 28.2, 6.7], 'enfeite', ('z', 45))
    # avisos presos na tabua
    for i, (x, y, w, h, a) in enumerate(((0, 16, 5, 6.6, 0), (5.8, 14.8, 5.4, 7, 22.5 * 0), (11.8, 17, 4.6, 6, 0), (1.4, 9, 4.6, 5.6, 0), (7.6, 8.8, 5.6, 5.2, 0))):
        q = i % 4
        z = 6.9 - .12 * i
        b.caixa([x, y, z], [x + w, y + h, z + .1], 'corda', north=('papel', [q % 2 * 8, q // 2 * 8, q % 2 * 8 + 8, q // 2 * 8 + 8]))
        b.caixa([x + w / 2 - .4, y + h - 1, z - .4], [x + w / 2 + .4, y + h - .2, z], 'metal')
    for i, x in enumerate((1.5, 9, 13)):                             # as costas tambem tem um aviso velho
        b.caixa([x, 11 + 3 * i % 7, 8.9], [x + 3.6, 16 + 3 * i % 7, 9], 'corda', south=('papel', [8, 8, 16, 16]))
    b.gravar()


def caixa(povo, uv):
    b = _bloco(f'caixa_{povo}', povo, uv, papel=P + 'quadro_papeis')
    b.caixa([6, 0, 6], [10, 6, 10], 'poste'); b.caixa([4.6, 0, 4.6], [11.4, 1.4, 11.4], 'metal')
    b.caixa([2.4, 5.6, 3], [13.6, 13, 13], 'tabua')
    for y in (5.4, 9, 12.4):                                         # cintas
        b.caixa([2.1, y, 2.7], [13.9, y + .8, 13.3], 'metal')
    b.caixa([2, 13, 2.4], [14, 14.6, 13.6], 'poste'); b.caixa([3.2, 14.6, 4], [12.8, 15.6, 12], 'poste')
    b.caixa([4.4, 10.2, 2.5], [11.6, 11.8, 2.8], 'escuro')            # abertura, com uma carta saindo
    b.caixa([5.6, 10.6, 1.4], [9.8, 10.9, 3], 'corda', up=('papel', [8, 8, 16, 16]))
    b.caixa([5.4, 6, 2.6], [10.6, 8.8, 2.9], 'pano'); b.caixa([7.1, 6.5, 2.2], [8.9, 8.3, 2.7], 'enfeite', ('z', 45))
    b.caixa([13.6, 9, 9.6], [14.4, 14, 10.4], 'metal'); b.caixa([13.7, 12.2, 6.6], [14.3, 14.2, 9.8], 'pano')   # bandeirinha
    b.gravar()


def blocos():
    papeis()
    for povo in POVOS:
        uv = _uv(povo)
        quadro(povo, uv)
        caixa(povo, uv)
    for bloco, modelo in (('quadro_recompensas', 'quadro'), ('caixa_entrega', 'caixa')):
        gravar(os.path.join(ASSETS, f'blockstates/{bloco}.json'), {'variants': {
            f'facing={f},povo={p}': {'model': f'{P}{modelo}_{p}', **({'y': g} if g else {})} for p in POVOS for f, g in GIRO.items()}})


# ------------------------------------------------------------------ tela
def tela():
    """276x206 de tabua escura com moldura de ferro e, embaixo, a folha de papel de cada missao (244x46). Folha de 512x256."""
    t = np.zeros((256, 512, 4))
    rnd = np.random.default_rng(44)
    madeira = [rgb(c) for c in ('1E120A', '2C1B10', '3B2517', '4A301E', '5A3B25')]
    ferro = [rgb(c) for c in ('16130F', '2C2722', '46403A', '625A50', '8A7E6C')]
    L, A = 276, 206
    veio = np.cumsum(rnd.normal(0, .35, (A, L)), 1)
    for y in range(A):
        tabua, dy = y // 26, y % 26
        for x in range(L):
            v = 2.1 + .8 * np.sin(veio[y, x] * .25 + dy * .75 + tabua * 2) + rnd.normal(0, .18) + (.5 if dy == 1 else 0)
            if dy == 0 or dy == 25:
                v = 0
            if (x + tabua * 97) % 139 == 0:
                v = 0
            t[y, x] = (*madeira[int(np.clip(v, 0, 4))], 255)
    for y in range(A):                                              # moldura
        for x in range(L):
            d = min(x, y, L - 1 - x, A - 1 - y)
            if d < 8:
                claro = (y == d or x == d) and d in (1, 6)
                escuro = d in (0, 7)
                t[y, x] = (*(ferro[0] if escuro else ferro[4] if claro else ferro[2 if (x * 7 + y * 13) % 11 else 3]), 255)
    for cx, cy in [(4, 4), (L - 5, 4), (4, A - 5), (L - 5, A - 5)] + [(L * k // 4, y) for k in (1, 2, 3) for y in (4, A - 5)] + [(x, A * k // 3) for k in (1, 2) for x in (4, L - 5)]:
        for y in range(-2, 3):                                      # rebites
            for x in range(-2, 3):
                if x * x + y * y < 6:
                    t[cy + y, cx + x] = (*(ferro[4] if x + y < -1 else ferro[3] if x + y < 1 else ferro[1]), 255)
    poupa = np.zeros((256, 512), bool)
    poupa[40:200, 14:262] = False
    im = envelhecer(t, 45, escala=1, tom=1.0, rachas=0.6, contraste=0.6)
    # papel
    papel = np.zeros((256, 512, 4))
    base = rgb('E2CD9C')
    for y in range(46):
        esq, dirr = int(rnd.integers(0, 3)), int(rnd.integers(0, 3))
        for x in range(244):
            if x < esq or x >= 244 - dirr or (y in (0, 45) and rnd.random() < .45):
                continue
            borda = min(x - esq, 243 - dirr - x, y, 45 - y)
            k = (.62 if borda == 0 else .84 if borda == 1 else .95 if borda < 4 else 1.0) * (1 + .03 * rnd.normal())
            papel[208 + y, x] = (*(np.array(base) * k), 255)
    livre = np.zeros((256, 512), bool)
    livre[212:250, 6:238] = True
    papel = envelhecer(papel, 46, escala=1, tom=0.98, rachas=0.35, contraste=0.25, poupar=livre)
    for cx in (5, 238):                                             # pregos
        for y in range(3):
            for x in range(3):
                papel[211 + y, cx - 1 + x] = (*ferro[4 if x + y < 2 else 2], 255)
    im[208:254] = papel[208:254]
    vazio = np.ones((256, 512), bool)
    vazio[:A, :L] = False
    vazio[208:254, :244] = papel[208:254, :244, 3] < 128
    im[vazio] = 0
    salvar(im, 'gui', 'quadro_recompensas.png')


# ------------------------------------------------------------------ itens
def _trompa():
    """Chifre curvo: bocal fino no alto, boca larga embaixo, duas cintas e um cordao."""
    g = [['.'] * 16 for _ in range(16)]
    pontos = [(k / 60, *(np.array((13.5, 1.8)) * (1 - k / 60) ** 2 + 2 * k / 60 * (1 - k / 60) * np.array((14.6, 14.6)) + (k / 60) ** 2 * np.array((2.6, 7.6)))) for k in range(61)]
    for y in range(16):
        for x in range(16):
            t, px, py = min(pontos, key=lambda p: (p[1] - x) ** 2 + (p[2] - y) ** 2 - p[0] * .4)
            if (px - x) ** 2 + (py - y) ** 2 <= (.75 + 3.3 * t ** 1.7) ** 2 and x < 15 and (px - x) * .86 + (py - y) * .5 < 1.6:
                g[y][x] = 'D' if t < .10 else 'E' if t > .955 else 'M' if .36 < t < .43 or .70 < t < .77 else 'B'
    for x, y in ((12, 12), (13, 13), (13, 14), (12, 14)):
        g[y][x] = 'C'
    return [''.join(l) for l in g]


TROMPA = _trompa()
CHIFRE = {'goblin': 'bone', 'kobold': 'brownleather', 'lizardfolk': 'jakchifre', 'anao': 'dsteel', 'elfo': 'whitecloth', 'orc': 'bone', 'exilado': 'exilclaro'}
BANDEIRA = ["................",
            "..G.............",
            ".GGG............",
            "..PWWWWW........",
            "..PWWWWWWWWW....",
            "..PWWWWWWWWWWW..",
            "..PWWWVVWWWWWW..",
            "..PWWVVVVWWWWW..",
            "..PWWWVVWWWWW...",
            "..PWWWWWWWWWWW..",
            "..PSSSWWWWWWW...",
            "..P...SSSSSW....",
            "..P.............",
            "..P.............",
            "..P.............",
            "................"]


def itens():
    for k, (povo, m) in enumerate(POVOS.items()):
        im = np.array(sprite(TROMPA, {'B': CHIFRE[povo], 'M': m[2], 'D': m[4], 'E': m[4], 'C': m[3]}), float)
        salvar(envelhecer(im, 980 + k, tom=1.0, rachas=0.5, contraste=0.8), 'item', f'trompa_{povo}.png')
        gravar(os.path.join(ASSETS, f'models/item/trompa_{povo}.json'), {'parent': 'item/handheld', 'textures': {'layer0': f'{MOD}item/trompa_{povo}'}})
    im = np.array(sprite(BANDEIRA, {'P': 'darkwood', 'G': 'gold', 'W': 'whitecloth', 'S': 'silver', 'V': 'leaves'}), float)
    salvar(envelhecer(im, 990, tom=1.0, rachas=0.4, contraste=0.7), 'item', 'bandeira_paz.png')
    gravar(os.path.join(ASSETS, 'models/item/bandeira_paz.json'), {'parent': 'item/handheld', 'textures': {'layer0': MOD + 'item/bandeira_paz'}})
    pequeno = np.zeros((18, 18, 4))
    pequeno[1:17, 1:17] = im
    salvar(pequeno, 'mob_effect', 'tregua.png')
    gravar(os.path.join(DATA, 'recipes/bandeira_paz.json'), {'type': 'minecraft:crafting_shaped', 'category': 'misc', 'pattern': ['SDS', 'GBG', ' S '], 'key': {
        'S': {'item': MOD + 'seda_elfica'}, 'D': {'item': 'minecraft:diamond'}, 'G': {'item': 'minecraft:gold_ingot'}, 'B': {'item': 'minecraft:white_banner'}},
        'result': {'item': MOD + 'bandeira_paz'}})


# ------------------------------------------------------------------ textos
R, M = 'reputacao.povosdomundo.', 'missao.povosdomundo.'
C = R + 'contratado.'
TEXTOS = {
    'pt_br': {
        'block.povosdomundo.quadro_recompensas': 'Quadro de Recompensas', 'block.povosdomundo.caixa_entrega': 'Caixa de Entrega',
        'effect.povosdomundo.tregua': 'Trégua', 'key.povosdomundo.reputacao': 'Reputação com os povos',
        R + 'nivel.inimigo': 'Inimigo', R + 'nivel.neutro': 'Neutro', R + 'nivel.amigo': 'Amigo', R + 'nivel.aliado': 'Aliado',
        R + 'nivel.inimigo.explica': 'Os guerreiros atacam ao ver você e ninguém negocia. O quadro de recompensas continua valendo.',
        R + 'nivel.neutro.explica': 'Eles deixam você em paz e negociam.',
        R + 'nivel.amigo.explica': 'Preços menores, e os guardas defendem você.',
        R + 'nivel.aliado.explica': 'Preços ainda menores, itens só para aliados e um guerreiro que anda com você.',
        R + 'subiu': '%s agora veem você como: %s.', R + 'desceu': '%s agora veem você como: %s.',
        R + 'tela': 'Reputação', R + 'tela.sem_missoes': 'Nenhuma missão aceita. Procure o quadro perto de cada cidade.',
        R + 'quadro.pegar': 'Pegar', R + 'quadro.entregar': 'Entregar', R + 'quadro.largar': 'Desistir', R + 'quadro.feita': 'Entregue', R + 'quadro.reputacao': 'reputação',
        R + 'quadro.cacados': 'Feito: %s de %s', R + 'quadro.na_mochila': 'Na mochila: %s de %s', R + 'quadro.antiga': 'De outro dia',
        R + 'quadro.cheio': 'Você já tem %s missões. Termine ou desista de alguma.',
        R + 'caixa.nada': 'Nada pronto para entregar aqui: %s.', R + 'caixa.entregou': 'Missões entregues: %s',
        R + 'missao.andou': '%s: %s de %s', R + 'missao.pronta': '%s: %s de %s. Leve ao quadro!',
        R + 'presente.pouco': 'Para um presente, traga %s x %s.', R + 'presente.chega': '%s já ganharam presentes demais por hoje.', R + 'presente.obrigado': '%s gostaram do presente.',
        R + 'mediacao.inimigo': 'Por você? Nem por todos os dobrões do mundo.', R + 'mediacao.ninguem': 'Nenhum amigo nosso está bravo com você.',
        R + 'mediacao.pouco': 'Por %s dobrões, falamos por você com: %s.', R + 'mediacao.chega': 'Já falamos hoje com: %s. Volte amanhã.', R + 'mediacao.feita': '%s falaram bem de você para: %s.',
        R + 'fala.nivel': '%s: %s (%s pontos)', R + 'fala.presente': 'Agachado, com o item na mão, dê de presente: %s x %s.', R + 'fala.mediacao': 'Agachado, com %s dobrões na mão, peça que falem por você com: %s.',
        R + 'sem_negocio': '%s não negociam com inimigos.',
        R + 'bandeira.comecou': 'Trégua por %s segundos. Não bata em ninguém!', R + 'bandeira.quebrada': 'Você quebrou a trégua. Eles vão se lembrar disso.',
        R + 'bandeira.recusada': 'Ninguém aceita trégua agora. Ainda estão com raiva: %s.',
        R + 'trompa.nao_aliado': 'Só atende a aliados. Povo: %s.', R + 'trompa.arena': 'Na arena, a luta é só sua.', R + 'trompa.sem_lugar': 'Não há espaço para ele aqui.',
        R + 'trompa.espera': 'Eles precisam de mais %s min para mandar outro.',
        R + 'companheiro': '%s de %s', R + 'companheiro.foi_embora': 'Seu companheiro foi embora: você não é mais aliado do povo dele.',
        R + 'companheiro.morreu': '%s caiu lutando por você. Outro pode vir em %s min.',
        R + 'quadro.aba_guerreiros': 'Guerreiros', R + 'quadro.aba_missoes': 'Missões', R + 'quadro.contratar': 'Contratar',
        C + 'elite': 'De elite', C + 'ficha': 'Vida %s, ataque %s', C + 'dura': 'por %s min', C + 'quantos': 'Contratados: %s de %s',
        C + 'so_amigo': 'Só para Amigos. Povo: %s.', C + 'so_aliado': 'Só para Aliados. Povo: %s.', C + 'cheio': 'Você só pode ter %s por vez.', C + 'caro': 'São %s dobrões.',
        C + 'contratou': '%s luta com você por %s min de jogo.', C + 'acabou': '%s cumpriu o contrato e foi embora.', C + 'aviso': '%s: faltam %s min de contrato.',
        C + 'morreu': '%s caiu lutando por você. O contrato acabou.', C + 'parado': '%s espera sua vez: com mais gente no mundo, o limite é menor. O tempo dele não corre.',
        C + 'inteiro': '%s não está ferido.', C + 'resta': '%s: vida %s de %s, %s min de contrato',
        M + 'entrega': 'Entregar %s x %s', M + 'caca': 'Caçar %s x %s', M + 'guerreiros': 'Guerreiros: %s',
        'item.povosdomundo.bandeira_paz': 'Bandeira de Paz', 'tooltip.povosdomundo.bandeira_paz': 'Gasta ao usar: 15 segundos sem que os guerreiros dos povos ataquem. Não vale para mortos, invasores e bosses.',
    },
    'en_us': {
        'block.povosdomundo.quadro_recompensas': 'Bounty Board', 'block.povosdomundo.caixa_entrega': 'Delivery Box',
        'effect.povosdomundo.tregua': 'Truce', 'key.povosdomundo.reputacao': 'Reputation with the peoples',
        R + 'nivel.inimigo': 'Enemy', R + 'nivel.neutro': 'Neutral', R + 'nivel.amigo': 'Friend', R + 'nivel.aliado': 'Ally',
        R + 'nivel.inimigo.explica': 'Warriors attack on sight and no one trades with you. The bounty board still works.',
        R + 'nivel.neutro.explica': 'They leave you alone and trade with you.',
        R + 'nivel.amigo.explica': 'Lower prices, and the guards defend you.',
        R + 'nivel.aliado.explica': 'Even lower prices, items for allies only and a warrior who walks with you.',
        R + 'subiu': '%s now see you as: %s.', R + 'desceu': '%s now see you as: %s.',
        R + 'tela': 'Reputation', R + 'tela.sem_missoes': 'No bounties taken. Look for the board near each city.',
        R + 'quadro.pegar': 'Take', R + 'quadro.entregar': 'Deliver', R + 'quadro.largar': 'Give up', R + 'quadro.feita': 'Delivered', R + 'quadro.reputacao': 'reputation',
        R + 'quadro.cacados': 'Done: %s of %s', R + 'quadro.na_mochila': 'In your bag: %s of %s', R + 'quadro.antiga': 'From another day',
        R + 'quadro.cheio': 'You already have %s bounties. Finish or give one up.',
        R + 'caixa.nada': 'Nothing ready to deliver here: %s.', R + 'caixa.entregou': 'Bounties delivered: %s',
        R + 'missao.andou': '%s: %s of %s', R + 'missao.pronta': '%s: %s of %s. Take it to the board!',
        R + 'presente.pouco': 'For a gift, bring %s x %s.', R + 'presente.chega': '%s have had enough gifts for today.', R + 'presente.obrigado': '%s liked the gift.',
        R + 'mediacao.inimigo': 'For you? Not for all the doubloons in the world.', R + 'mediacao.ninguem': 'None of our friends are angry with you.',
        R + 'mediacao.pouco': 'For %s doubloons, we will speak for you to: %s.', R + 'mediacao.chega': 'We already spoke today to: %s. Come back tomorrow.', R + 'mediacao.feita': '%s put in a good word for you with: %s.',
        R + 'fala.nivel': '%s: %s (%s points)', R + 'fala.presente': 'Sneaking, with the item in hand, give as a gift: %s x %s.', R + 'fala.mediacao': 'Sneaking, with %s doubloons in hand, ask them to speak for you to: %s.',
        R + 'sem_negocio': '%s do not trade with enemies.',
        R + 'bandeira.comecou': 'Truce for %s seconds. Do not hit anyone!', R + 'bandeira.quebrada': 'You broke the truce. They will remember this.',
        R + 'bandeira.recusada': 'No one accepts a truce now. Still angry: %s.',
        R + 'trompa.nao_aliado': 'It only answers to allies. People: %s.', R + 'trompa.arena': 'In the arena, the fight is yours alone.', R + 'trompa.sem_lugar': 'There is no room for him here.',
        R + 'trompa.espera': 'They need %s more min to send another.',
        R + 'companheiro': '%s of %s', R + 'companheiro.foi_embora': "Your companion left: you are no longer an ally of their people.",
        R + 'companheiro.morreu': '%s fell fighting for you. Another can come in %s min.',
        R + 'quadro.aba_guerreiros': 'Warriors', R + 'quadro.aba_missoes': 'Bounties', R + 'quadro.contratar': 'Hire',
        C + 'elite': 'Elite', C + 'ficha': 'Health %s, attack %s', C + 'dura': 'for %s min', C + 'quantos': 'Hired: %s of %s',
        C + 'so_amigo': 'Friends only. People: %s.', C + 'so_aliado': 'Allies only. People: %s.', C + 'cheio': 'You can only have %s at a time.', C + 'caro': 'That is %s doubloons.',
        C + 'contratou': '%s fights with you for %s min of play.', C + 'acabou': '%s finished the contract and left.', C + 'aviso': '%s: %s min of contract left.',
        C + 'morreu': '%s fell fighting for you. The contract is over.', C + 'parado': '%s waits: with more people in the world, the limit is lower. The time does not run.',
        C + 'inteiro': '%s is not hurt.', C + 'resta': '%s: health %s of %s, %s min of contract',
        M + 'entrega': 'Deliver %s x %s', M + 'caca': 'Hunt %s x %s', M + 'guerreiros': 'Warriors: %s',
        'item.povosdomundo.bandeira_paz': 'Flag of Peace', 'tooltip.povosdomundo.bandeira_paz': 'Used up: for 15 seconds the warriors of the peoples do not attack. No effect on the dead, invaders and bosses.',
    },
}
NOMES = {'goblin': ('dos Goblins', 'Goblin'), 'kobold': ('dos Kobolds', 'Kobold'), 'lizardfolk': ('dos Lizardfolk', 'Lizardfolk'), 'anao': ('dos Anões', 'Dwarven'),
         'elfo': ('dos Elfos', 'Elven'), 'orc': ('dos Orcs', 'Orc'), 'exilado': ('dos Exilados', 'Exile')}
for _p, (_pt, _en) in NOMES.items():
    TEXTOS['pt_br'][f'item.povosdomundo.trompa_{_p}'] = f'Trompa {_pt}'
    TEXTOS['en_us'][f'item.povosdomundo.trompa_{_p}'] = f'{_en} Horn'
    TEXTOS['pt_br'][f'tooltip.povosdomundo.trompa_{_p}'] = 'Vendida só a aliados. Chama um guerreiro para andar com você. Agachado: ele vai embora.'
    TEXTOS['en_us'][f'tooltip.povosdomundo.trompa_{_p}'] = 'Sold only to allies. Calls a warrior to walk with you. Sneaking: he leaves.'


def gerar():
    blocos()
    tela()
    itens()
    for lang, t in TEXTOS.items():
        p = os.path.join(ASSETS, 'lang', lang + '.json')
        d = json.load(open(p, encoding='utf-8'))
        d.update(t)
        json.dump(d, open(p, 'w', encoding='utf-8'), ensure_ascii=False, indent=2)


if __name__ == '__main__':
    gerar()
