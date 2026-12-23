"""
Simula a jornada inteira com os numeros medidos no jogo (medidas.txt.gz, feito pelo fluxo "Simulacao da progressao").
MEDIDO: dano de cada golpe, vida, despojos, precos, missoes e distancias. ESTIMADO: tudo o que esta em SUPOSTO.
Uso: python3 progressao.py [jornadas]
"""
import collections
import gzip
import json
import math
import os
import random
import statistics as st
import sys

AQUI = os.path.dirname(os.path.abspath(__file__))
LINHAS = [l.split('|')[1:] for l in gzip.open(os.path.join(AQUI, 'medidas.txt.gz'), 'rt').read().splitlines()]
MOEDA = 'povosdomundo:vintem'

SUPOSTO = dict(
    metros_por_segundo=(3.4, 4.8),        # corrida e 5,6; terreno, noite e desvio comem o resto
    inicio_horas=(1.5, 3.0),              # do zero ate ferro completo, casa e comida
    cidade_minutos=(12, 30),              # andar, saquear baus, achar o Campeao
    missao_minutos=(4, 12),
    missoes_por_cidade=3,
    diamantes_hora=(10, 20), ferro_hora=(50, 90), ouro_hora=(20, 35), detritos_hora=(7, 13),
    acerto=.60,                           # parte dos golpes possiveis que o jogador consegue dar
    golpe_inimigo=(1.4, .35),             # segundos entre golpes do chefe e parte que acerta
    cura_segundo=.5,
    morte_minutos=(8, 20),                # voltar, recuperar as coisas, se curar
    preparo_boss_minutos=(15, 35),
    mortes_hora=25,                       # monstros comuns por hora de estrada
)
POVOS = ['goblin', 'kobold', 'lizardfolk', 'anao', 'elfo', 'orc', 'morto', 'exilado']
CIDADE = {p: 'cidade_' + ('elfos' if p == 'elfo' else p) for p in POVOS}
MATERIAIS = 12                            # armadura e arma, pelas receitas
DIAMANTES = {'anao': 1, 'elfo': 23, 'orc': 24, 'morto': 24, 'exilado': 24}
FERRO = {'goblin': 2, 'kobold': 31, 'lizardfolk': 21, 'anao': 34, 'orc': 33, 'morto': 18, 'exilado': 18}
OURO = {'anao': 14, 'exilado': 18}
BOSSES = ['pudge', 'axe', 'mirana', 'lone_druid', 'lich']

LUTA = {(l[1].split(':')[1], l[2]): (float(l[3]), float(l[4])) for l in LINHAS if l[0] == 'LUTA'}
KIT = {l[1]: [float(x) for x in l[2:]] for l in LINHAS if l[0] == 'KIT'}
VIDA = {l[1].split(':')[1]: float(l[2]) for l in LINHAS if l[0] == 'BICHO'}
DEIXA = {l[1].split(':')[1]: float(l[2]) for l in LINHAS if l[0] == 'MOEDA'}
LUGAR = collections.defaultdict(list)
for l in LINHAS:
    if l[0] == 'LUGAR':
        LUGAR[l[1], l[2]].append((int(l[3]), int(l[4])))
NASCE = {l[1]: (int(l[2]), int(l[3])) for l in LINHAS if l[0] == 'NASCE'}


def entre(r, nome):
    return r.uniform(*SUPOSTO[nome])


def duelo(r, chefe, kit, frascos):
    """Devolve (venceu, segundos). frascos: curas de emergencia de 12 de vida."""
    dou, levo = LUTA[chefe, kit]
    vida, dele, t = 20.0, VIDA[chefe], 0.0
    passo, chance = SUPOSTO['golpe_inimigo']
    por_segundo = dou * KIT[kit][1] * SUPOSTO['acerto']
    while dele > 0:
        t += passo
        dele -= por_segundo * passo * r.uniform(.7, 1.3)
        furia = 1.2 if dele < VIDA[chefe] / 2 else 1
        if r.random() < chance:
            vida -= levo * furia
        if vida <= 0:
            return False, t
        vida = min(20, vida + SUPOSTO['cura_segundo'] * passo)
        if vida < 8 and frascos:
            frascos -= 1
            vida = min(20, vida + 12)
    return True, t


def jornada(r, perfil):
    semente = r.choice(list(NASCE))
    x, z = NASCE[semente]
    h, marcos, moedas, caixa = entre(r, 'inicio_horas'), {}, 0.0, []
    ganho = gasto = 0.0
    kit, mortes, onde = 'ferro', 0, collections.Counter(inicio=h)

    def soma(nome, horas):
        nonlocal h
        h += horas
        onde[nome] += horas

    def lutar(chefe, frascos):
        nonlocal mortes
        for _ in range(40):
            ok, seg = duelo(r, chefe, kit, frascos)
            soma('lutas', seg / 3600)
            if ok:
                return
            mortes += 1
            soma('mortes', entre(r, 'morte_minutos') / 60)

    fazer = POVOS if perfil == 'completo' else ['anao', 'orc', 'exilado']
    for p in POVOS:
        a, b = min(LUGAR.get((semente, CIDADE[p])) or [(x + 9000, z)], key=lambda q: math.hypot(q[0] - x, q[1] - z))
        horas = math.hypot(a - x, b - z) / entre(r, 'metros_por_segundo') / 3600
        soma('estrada', horas)
        n = horas * SUPOSTO['mortes_hora'] * DEIXA['zombie']
        moedas += n; ganho += n
        x, z = a, b
        soma('cidades', entre(r, 'cidade_minutos') / 60)
        if p != 'morto':
            for _ in range(SUPOSTO['missoes_por_cidade']):
                soma('missoes', entre(r, 'missao_minutos') / 60)
            moedas += 19; ganho += 19
        if p in fazer:
            preco = 3 * MATERIAIS
            while moedas < preco:                      # falta dinheiro: mais um dia de missoes, ou pele e contrato
                soma('missoes', 3 * entre(r, 'missao_minutos') / 60)
                moedas += 19; ganho += 19
            moedas -= preco; gasto += preco
            soma('minerar', DIAMANTES.get(p, 0) / entre(r, 'diamantes_hora') + FERRO.get(p, 0) / entre(r, 'ferro_hora') + OURO.get(p, 0) / entre(r, 'ouro_hora'))
            kit = p + '_1'
        moedas -= min(moedas, 8); gasto += 8
        lutar('campeao_' + p, 1)
        moedas += DEIXA['campeao_' + p]; ganho += DEIXA['campeao_' + p]
        marcos['Campeão ' + p] = h
        caixa.append((p, ganho, gasto))
    soma('netherita', 36 / entre(r, 'detritos_hora') + 36 / entre(r, 'ouro_hora'))        # o bloco do portal
    marcos['Portal aberto'] = h
    soma('minerar', 15 / entre(r, 'ferro_hora') + 25 / entre(r, 'ouro_hora') + (25 if perfil == 'completo' else 5) / entre(r, 'diamantes_hora'))
    kit = 'exilado_3'
    for i, b in enumerate(BOSSES):
        if i == 2:
            n = 5 if perfil == 'completo' else 2
            soma('netherita', 4 * n / entre(r, 'detritos_hora'))
            soma('minerar', 5 * n / entre(r, 'diamantes_hora'))
            kit = 'exilado_5'
        soma('cidades', entre(r, 'preparo_boss_minutos') / 60)
        lutar(b, 3)
        ganho += DEIXA[b]
        marcos['Boss ' + b] = h
    soma('netherita', 4 / entre(r, 'detritos_hora'))
    soma('cidades', entre(r, 'preparo_boss_minutos') / 60)
    lutar('invocador', 4)
    ganho += DEIXA['invocador']
    marcos['Invoker'] = h
    return marcos, onde, caixa, mortes


def chance(chefe, kit, frascos, vezes=1500):
    r = random.Random(3)
    v = [duelo(r, chefe, kit, frascos) for _ in range(vezes)]
    ganhos = [t for ok, t in v if ok]
    return 100 * len(ganhos) / vezes, st.median(ganhos) if ganhos else 0


def main():
    vezes = int(sys.argv[1]) if len(sys.argv) > 1 else 4000
    saida = {'suposto': SUPOSTO, 'perfis': {}, 'lutas': []}
    for perfil in ('completo', 'direto'):
        r = random.Random(11)
        js = [jornada(r, perfil) for _ in range(vezes)]
        marcos = {}
        for m in js[0][0]:
            v = sorted(j[0][m] for j in js)
            marcos[m] = [round(v[int(vezes * q)], 1) for q in (.1, .5, .9)]
        onde = {k: round(st.mean(j[1][k] for j in js), 1) for k in js[0][1] | js[1][1]}
        caixa = {p: [round(st.mean(j[2][i][k] for j in js)) for k in (1, 2)] for i, p in enumerate(POVOS)}
        saida['perfis'][perfil] = dict(marcos=marcos, onde=onde, caixa=caixa, mortes=round(st.mean(j[3] for j in js), 1))
        print('==', perfil, 'mortes em chefes', saida['perfis'][perfil]['mortes'])
        for m, (a, b, c) in marcos.items():
            print(f'{m:22} {a:6} {b:6} {c:6} h   {b / 5:5.1f} a {b / 3:5.1f} semanas')
        print(onde); print(caixa)
    ordem = ['ferro'] + [p + '_1' for p in POVOS]
    print('== chance de vencer cada chefe: com o equipamento da etapa anterior, o do povo dele e ferro')
    for i, p in enumerate(POVOS):
        c = 'campeao_' + p
        t = [c] + [(k, *(round(v) for v in chance(c, k, 1))) for k in (ordem[i], ordem[i + 1], 'ferro', 'diamante')]
        saida['lutas'].append(t); print(t)
    for b in BOSSES + ['invocador', 'guardiao_caverna']:
        t = [b] + [(k, *(round(v) for v in chance(b, k, 3))) for k in ('exilado_1', 'exilado_3', 'exilado_5', 'netherita')]
        saida['lutas'].append(t); print(t)
    json.dump(saida, open(os.path.join(AQUI, 'resultado.json'), 'w', encoding='utf-8'), ensure_ascii=False, indent=1)


if __name__ == '__main__':
    main()
