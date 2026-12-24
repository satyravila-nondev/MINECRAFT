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
    detritos_hora_eco=(25, 45),           # o eco ouve 1,26 detrito por batida na altura 15 (medido); aqui conta menos da metade do ritmo possivel
    vezes_eco=2.0,                        # quanto o eco acelera ferro, ouro e diamante; so estimado, o mundo de teste e plano
    vida_por_jogador=.6,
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
ATACA = {l[1].split(':')[1]: (float(l[3]), float(l[4])) for l in LINHAS if l[0] == 'BICHO'}       # armadura e ataque, com a arma
DEIXA = {l[1].split(':')[1]: float(l[2]) for l in LINHAS if l[0] == 'MOEDA'}
LUGAR = collections.defaultdict(list)
for l in LINHAS:
    if l[0] == 'LUGAR':
        LUGAR[l[1], l[2]].append((int(l[3]), int(l[4])))
NASCE = {l[1]: (int(l[2]), int(l[3])) for l in LINHAS if l[0] == 'NASCE'}


# o que muda de uma conta para outra: preco do portal em detritos, picareta do eco, chance de minerio em dobro e numero de jogadores
ANTES, V44 = dict(portal=36, eco=False, veio=0, dupla=False), dict(portal=4, eco=False, veio=0, dupla=False)
CENARIOS = {'portal antigo': ANTES, 'portal novo': V44, 'com eco': dict(V44, eco=True), 'eco e cartas': dict(V44, eco=True, veio=.4),
            'sozinho com reforço': dict(V44, eco=True, veio=.4, reforco=True),
            'dupla sem eco': dict(V44, dupla=True), 'dupla com eco e cartas': dict(V44, eco=True, veio=.4, dupla=True)}


def entre(r, nome):
    return r.uniform(*SUPOSTO[nome])


def ritmo(r, nome, c, tem_eco):
    """Minerio por hora. A picareta vem dos kobolds: antes deles, cava as cegas."""
    if not (c['eco'] and tem_eco):
        return entre(r, nome)
    por = entre(r, 'detritos_hora_eco') if nome == 'detritos_hora' else entre(r, nome) * SUPOSTO['vezes_eco']
    return por * (1 + c['veio'])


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


def duelo_dupla(r, chefe, kit, frascos):
    """Os dois batem, o chefe divide os golpes, e tem 60% a mais de vida. Perdem se os dois caem."""
    dou, levo = LUTA[chefe, kit]
    vida, f = [20.0, 20.0], [frascos, frascos]
    cheia = VIDA[chefe] * (1 + SUPOSTO['vida_por_jogador'])
    dele, t = cheia, 0.0
    passo, chance = SUPOSTO['golpe_inimigo']
    por_segundo = dou * KIT[kit][1] * SUPOSTO['acerto']
    while dele > 0:
        vivos = [i for i in (0, 1) if vida[i] > 0]
        if not vivos:
            return False, t
        t += passo
        dele -= por_segundo * len(vivos) * passo * r.uniform(.7, 1.3)
        if r.random() < chance:
            vida[r.choice(vivos)] -= levo * (1.2 if dele < cheia / 2 else 1)
        for i in vivos:
            if vida[i] > 0:
                vida[i] = min(20, vida[i] + SUPOSTO['cura_segundo'] * passo)
                if vida[i] < 8 and f[i]:
                    f[i] -= 1
                    vida[i] = min(20, vida[i] + 12)
    return True, t


# quem se contrata para cada Campeao: povo de uma cidade ja visitada, que nao seja o do proprio Campeao
ELITE = dict(goblin='goblin_bruto', lizardfolk='lizardfolk_escudeiro', anao='anao_guerreiro', orc='orc_berserker')
REFORCO = dict(kobold='goblin', lizardfolk='goblin', anao='lizardfolk', elfo='anao', orc='anao', morto='orc', exilado='orc')
CONTRATO = dict(vida=2.0, preco=20, puxa=.35, volta=.16, acerta=(.6, 1.0), chefe_acerta=.85)      # vida, preco e puxa sao os da config do mod; o resto e estimado


def protegido(dano, armadura):
    """A conta de armadura do jogo, sem couraca."""
    return dano * (1 - min(20, max(armadura / 5, armadura - dano / 2)) / 25)


def duelo_reforco(quem):
    """Dois guerreiros de elite do povo dado lutam junto e dividem com o jogador a atencao do chefe."""
    def lutar(r, chefe, kit, frascos):
        dou, levo = LUTA[chefe, kit]
        minha, cheia, t, alvo = 20.0, VIDA[chefe], 0.0, -1
        dele, nome = cheia, ELITE[quem]
        bate, leva = protegido(ATACA[nome][1], ATACA[chefe][0]), protegido(ATACA[chefe][1], ATACA[nome][0])
        vida = [VIDA[nome] * CONTRATO['vida']] * 2
        passo, chance = SUPOSTO['golpe_inimigo']
        por_segundo = dou * KIT[kit][1] * SUPOSTO['acerto']
        while dele > 0:
            t += passo
            dele -= por_segundo * passo * r.uniform(.7, 1.3)
            if r.random() < CONTRATO['volta']:
                alvo = -1
            for i in (0, 1):
                if vida[i] > 0:
                    dele -= bate * r.uniform(*CONTRATO['acerta'])
                    if alvo < 0 and r.random() < CONTRATO['puxa']:
                        alvo = i
            if alvo >= 0 and vida[alvo] <= 0:
                alvo = -1
            furia = 1.2 if dele < cheia / 2 else 1
            if alvo >= 0:
                if r.random() < CONTRATO['chefe_acerta']:
                    vida[alvo] -= leva * furia
            elif r.random() < chance:
                minha -= levo * furia
            if minha <= 0:
                return False, t
            minha = min(20, minha + SUPOSTO['cura_segundo'] * passo)
            if minha < 8 and frascos:
                frascos -= 1
                minha = min(20, minha + 12)
        return True, t
    return lutar


def jornada(r, perfil, c=V44):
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
        nonlocal mortes, moedas, gasto
        quem = REFORCO.get(chefe.replace('campeao_', ''), 'orc') if c.get('reforco') and chefe != 'campeao_goblin' else None
        luta = duelo_dupla if c['dupla'] else duelo_reforco(quem) if quem else duelo
        for _ in range(40):
            if quem:                                        # paga os dois a cada tentativa; sem dinheiro, faz missoes
                while moedas < 2 * CONTRATO['preco']:
                    soma('missoes', 3 * entre(r, 'missao_minutos') / 60)
                    moedas += 19
                moedas -= 2 * CONTRATO['preco']
                gasto += 2 * CONTRATO['preco']
            ok, seg = luta(r, chefe, kit, frascos)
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
            soma('minerar', sum(q.get(p, 0) / ritmo(r, n, c, POVOS.index(p) > 1) for q, n in ((DIAMANTES, 'diamantes_hora'), (FERRO, 'ferro_hora'), (OURO, 'ouro_hora'))))
            kit = p + '_1'
        moedas -= min(moedas, 8); gasto += 8
        lutar('campeao_' + p, 1)
        moedas += DEIXA['campeao_' + p]; ganho += DEIXA['campeao_' + p]
        marcos['Campeão ' + p] = h
        caixa.append((p, ganho, gasto))
    soma('netherita', c['portal'] * (1 / ritmo(r, 'detritos_hora', c, True) + 1 / ritmo(r, 'ouro_hora', c, True)))        # o portal
    marcos['Portal aberto'] = h
    soma('minerar', 15 / ritmo(r, 'ferro_hora', c, True) + 25 / ritmo(r, 'ouro_hora', c, True) + (25 if perfil == 'completo' else 5) / ritmo(r, 'diamantes_hora', c, True))
    kit = 'exilado_3'
    for i, b in enumerate(BOSSES):
        if i == 2:
            n = 5 if perfil == 'completo' else 2
            soma('netherita', 4 * n / ritmo(r, 'detritos_hora', c, True))
            soma('minerar', 5 * n / ritmo(r, 'diamantes_hora', c, True))
            kit = 'exilado_5'
        soma('cidades', entre(r, 'preparo_boss_minutos') / 60)
        lutar(b, 3)
        ganho += DEIXA[b]
        moedas += DEIXA[b]
        marcos['Boss ' + b] = h
    soma('netherita', 4 / ritmo(r, 'detritos_hora', c, True))
    soma('cidades', entre(r, 'preparo_boss_minutos') / 60)
    lutar('invocador', 4)
    ganho += DEIXA['invocador']
    marcos['Invoker'] = h
    return marcos, onde, caixa, mortes


def chance(chefe, kit, frascos, vezes=1500, luta=duelo):
    r = random.Random(3)
    v = [luta(r, chefe, kit, frascos) for _ in range(vezes)]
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
    saida['cenarios'] = {}
    for nome, c in CENARIOS.items():
        for perfil in ('completo', 'direto'):
            r = random.Random(11)
            js = [jornada(r, perfil, c) for _ in range(max(1, vezes // 4))]
            m = {k: round(st.median(j[0][k] for j in js), 1) for k in ('Campeão exilado', 'Portal aberto', 'Invoker')}
            m.update({k: round(st.mean(j[1][k] for j in js), 1) for k in ('minerar', 'netherita', 'mortes')}, vezes_morto=round(st.mean(j[3] for j in js), 1))
            saida['cenarios'][nome + ', ' + perfil] = m
            print(f'{nome:24} {perfil:9}', m)
    ordem = ['ferro'] + [p + '_1' for p in POVOS]
    print('== chance de vencer cada chefe: com o equipamento da etapa anterior, o do povo dele e ferro')
    for i, p in enumerate(POVOS):
        c = 'campeao_' + p
        t = [c] + [(k, *(round(v) for v in chance(c, k, 1))) for k in (ordem[i], ordem[i + 1], 'ferro', 'diamante')]
        saida['lutas'].append(t); print(t)
    for b in BOSSES + ['invocador', 'guardiao_caverna']:
        t = [b] + [(k, *(round(v) for v in chance(b, k, 3))) for k in ('exilado_1', 'exilado_3', 'exilado_5', 'netherita')]
        saida['lutas'].append(t); print(t)
    print('== sozinho, com dois guerreiros de elite contratados')
    for i, p in enumerate(POVOS[1:], 1):
        t = ['reforco campeao_' + p] + [(k, *(round(v) for v in chance('campeao_' + p, k, 1, luta=duelo_reforco(REFORCO[p])))) for k in (ordem[i], ordem[i + 1])]
        saida['lutas'].append(t); print(t)
    for b in BOSSES + ['invocador']:
        t = ['reforco ' + b] + [(k, *(round(v) for v in chance(b, k, 3, luta=duelo_reforco('orc')))) for k in ('exilado_1', 'exilado_3', 'exilado_5')]
        saida['lutas'].append(t); print(t)
    print('== em dupla')
    for i, p in enumerate(POVOS):
        t = ['dupla campeao_' + p] + [(k, *(round(v) for v in chance('campeao_' + p, k, 1, luta=duelo_dupla))) for k in (ordem[i], ordem[i + 1])]
        saida['lutas'].append(t); print(t)
    for b in BOSSES + ['invocador', 'guardiao_caverna']:
        t = ['dupla ' + b] + [(k, *(round(v) for v in chance(b, k, 3, luta=duelo_dupla))) for k in ('exilado_1', 'exilado_3', 'exilado_5')]
        saida['lutas'].append(t); print(t)
    json.dump(saida, open(os.path.join(AQUI, 'resultado.json'), 'w', encoding='utf-8'), ensure_ascii=False, indent=1)


if __name__ == '__main__':
    main()
