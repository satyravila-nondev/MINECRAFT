"""
Cartas: arte (moldura por nivel + retrato da criatura), modelos, Bancada de Cartas, textos e a tag das armas.

Rodar sozinho: python tools/arte/cartas.py [--previa previa.png]
As criaturas e atributos vem de src/main/java/com/povosdomundo/cartas/TipoCarta.java.
"""
import argparse
import json
import os
import re

import numpy as np
from PIL import Image, ImageDraw

import classes as CL
import criaturas as CK
from rustico import envelhecer
import bichos as BC
import bosses as BO
import jakiro as JK
import materiais
import cartas_fundo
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
    'boss': ('300808', 'A82A20', 'FF9A7A', 'D8B498', '7E3A2C'),
}
CHEFE = {'goblin': 'goblin_bruto', 'kobold': 'kobold_lanceiro', 'lizardfolk': 'lizardfolk_escudeiro',
         'anao': 'anao_guerreiro', 'elfo': 'elfo_guardiao', 'orc': 'orc_berserker', 'morto': 'morto_cavaleiro', 'exilado': 'exilado_vindicante'}
ICONE = {
    'DANO': ('D83A32', ['....#', '...#.', '#.#..', '.#...', '#.#..']),
    'ARMADURA': ('4C8CE0', ['#####', '#####', '#####', '.###.', '..#..']),
    'VELOCIDADE': ('F0D040', ['..##.', '.##..', '####.', '..##.', '.##..']),
    'PERFURACAO': ('E8E8F0', ['##...', '###..', '.###.', '..#.#', '...#.']),
    'VELOCIDADE_ATAQUE': ('FF9A3C', ['#.#..', '.#.#.', '..#.#', '.#.#.', '#.#..']),
    'CRITICO': ('FFE94A', ['#...#', '.#.#.', '..#..', '.#.#.', '#...#']),
    'ROUBO_VIDA': ('C81E3A', ['..#..', '..#..', '.###.', '#####', '.###.']),
    'PILHAGEM': ('F0C030', ['.###.', '#.#.#', '##.##', '#.#.#', '.###.']),
    'RAPTO': ('E8DCC0', ['..#..', '.###.', '#####', '#####', '.###.']),
    'VIDA': ('F04A5A', ['.#.#.', '#####', '#####', '.###.', '..#..']),
    'REGENERACAO': ('6EE07A', ['..#..', '..#..', '#####', '..#..', '..#..']),
    'ESPINHOS': ('7FC24A', ['#.#.#', '.###.', '#####', '.###.', '#.#.#']),
    'RESPIRACAO': ('8AD8FF', ['.##..', '#..#.', '.##..', '...##', '...##']),
    'DANO_CRITICO': ('FF7A2A', ['..#..', '#.#.#', '.###.', '#.#.#', '..#..']),
    'ARQUEIRO': ('C8E890', ['..###', '...##', '..#.#', '.#...', '#....']),
    'FIRMEZA': ('C8A070', ['..#..', '..#..', '.###.', '#####', '#####']),
    'PROTECAO_MAGIA': ('B88CFF', ['..#..', '.#.#.', '#.#.#', '.#.#.', '..#..']),
    'CACADOR': ('E8F0F0', ['.###.', '#.#.#', '#####', '.###.', '.#.#.']),
    'SABEDORIA': ('9CFF5A', ['..#..', '.###.', '#####', '.###.', '..#..']),
    'PROTECAO_FLECHAS': ('7FD0D8', ['#...#', '##.##', '.###.', '..#..', '#####']),
    'QUEDA_LEVE': ('F4F4FF', ['...##', '..###', '.###.', '.##..', '#....']),
    'ALCANCE': ('FFB0E8', ['....#', '...#.', '#.#..', '##...', '###..']),
    'COLECIONADOR': ('FFD24A', ['###..', '#.###', '#.#.#', '###.#', '..###']),
    'MINERACAO': ('B0C4D8', ['.###.', '#.#.#', '..#..', '..#..', '..#..']),
    'VEIO': ('FFC24A', ['..#..', '.#.#.', '#.#.#', '.#.#.', '..#..']),
    'FARO': ('7AF0E0', ['#..#.', '.#..#', '..#.#', '.#..#', '#..#.']),
    'CAMPEAO': ('FFD850', ['#.#.#', '#####', '#####', '.....', '#####']),
    'BOSS': ('9CFF5A', ['.###.', '#.#.#', '##.##', '.###.', '.#.#.']),
}
TEXTOS = {
    'pt_br': {
        'itemGroup.povosdomundo.cartas': 'Povos do Mundo: Cartas',
        'carta.povosdomundo.nome': 'Carta de %s (%s)',
        'carta.povosdomundo.nivel.comum': 'Comum', 'carta.povosdomundo.nivel.media': 'Média',
        'carta.povosdomundo.nivel.rara': 'Rara', 'carta.povosdomundo.nivel.lendaria': 'Lendária',
        'carta.povosdomundo.nivel.campeao': 'Campeão', 'carta.povosdomundo.nivel.boss': 'Boss',
        'carta.povosdomundo.atributo.dano': '+%s de dano', 'carta.povosdomundo.atributo.armadura': '+%s de armadura',
        'carta.povosdomundo.atributo.velocidade': '+%s%% de velocidade',
        'carta.povosdomundo.atributo.perfuracao': 'Ignora %s%% da armadura',
        'carta.povosdomundo.atributo.velocidade_ataque': '+%s%% de velocidade de ataque',
        'carta.povosdomundo.atributo.critico': '%s%% de chance de crítico',
        'carta.povosdomundo.atributo.roubo_vida': 'Rouba %s%% do dano em vida',
        'carta.povosdomundo.atributo.pilhagem': '%s%% de chance de saque maior',
        'carta.povosdomundo.atributo.rapto': '%s%% de chance de cair o ovo',
        'carta.povosdomundo.atributo.vida': '+%s de vida',
        'carta.povosdomundo.atributo.regeneracao': '+%s de vida por minuto',
        'carta.povosdomundo.atributo.espinhos': 'Devolve %s%% do dano',
        'carta.povosdomundo.atributo.respiracao': '+%s s de fôlego',
        'carta.povosdomundo.atributo.dano_critico': '+%s%% de dano no crítico',
        'carta.povosdomundo.atributo.arqueiro': 'Flechas %s%% mais rápidas',
        'carta.povosdomundo.atributo.firmeza': '%s%% menos empurrão',
        'carta.povosdomundo.atributo.protecao_magia': '-%s%% de dano de magia e fogo',
        'carta.povosdomundo.atributo.cacador': '+%s%% de dano em mortos-vivos',
        'carta.povosdomundo.atributo.sabedoria': '+%s%% de experiência',
        'carta.povosdomundo.atributo.protecao_flechas': '-%s%% de dano de flechas',
        'carta.povosdomundo.atributo.queda_leve': '-%s%% de dano de queda',
        'carta.povosdomundo.atributo.alcance': '+%s blocos de alcance',
        'carta.povosdomundo.atributo.colecionador': '+%s%% de chance de carta',
        'carta.povosdomundo.atributo.mineracao': '+%s%% ao quebrar blocos',
        'carta.povosdomundo.atributo.veio': '%s%% de minério em dobro', 'carta.povosdomundo.atributo.faro': 'Eco da picareta: +%s blocos',
        **{f'carta.povosdomundo.nome_atributo.{k}': v for k, v in {
            'dano': 'Dano', 'armadura': 'Armadura', 'velocidade': 'Velocidade', 'perfuracao': 'Perfuração',
            'velocidade_ataque': 'Velocidade de ataque', 'critico': 'Crítico', 'roubo_vida': 'Roubo de vida',
            'pilhagem': 'Pilhagem', 'rapto': 'Rapto', 'vida': 'Vida', 'regeneracao': 'Regeneração',
            'espinhos': 'Espinhos', 'respiracao': 'Respiração aquática', 'dano_critico': 'Dano crítico', 'arqueiro': 'Arqueiro',
            'firmeza': 'Firmeza', 'protecao_magia': 'Proteção contra magia e fogo',
            'cacador': 'Caçador', 'sabedoria': 'Sabedoria', 'protecao_flechas': 'Proteção contra flechas', 'queda_leve': 'Queda leve',
            'alcance': 'Alcance', 'colecionador': 'Colecionador', 'mineracao': 'Mineração', 'veio': 'Veio farto', 'faro': 'Faro de minério'}.items()},
        'carta.povosdomundo.local.arma': 'Encaixa em: armas', 'carta.povosdomundo.local.corpo_a_corpo': 'Encaixa em: armas corpo a corpo',
        'carta.povosdomundo.local.a_distancia': 'Encaixa em: arcos e bestas', 'carta.povosdomundo.tela.a_distancia': 'Arco ou besta:',
        'carta.povosdomundo.local.peca': 'Encaixa em: armaduras e escudo', 'carta.povosdomundo.local.ambos': 'Encaixa em: armas, armaduras e escudo',
        'carta.povosdomundo.efeito.campeao_goblin': '+25% de dano pelas costas',
        'carta.povosdomundo.efeito.campeao_kobold': '10% de chance de atordoar',
        'carta.povosdomundo.efeito.campeao_lizardfolk': '20% de chance de envenenar',
        'carta.povosdomundo.efeito.campeao_anao': 'Fura parte da armadura do alvo',
        'carta.povosdomundo.efeito.campeao_elfo': '15% de chance de curar meio coração ao acertar',
        'carta.povosdomundo.efeito.campeao_orc': 'Até +30% de dano ao perder vida',
        'carta.povosdomundo.efeito.campeao_morto': 'Cada vitória cura 1 coração',
        'carta.povosdomundo.efeito.campeao_exilado': 'Com pouca vida, -25% de dano',
        'carta.povosdomundo.efeito.pudge': '20% de chance de puxar o alvo',
        'carta.povosdomundo.efeito.axe': 'Executa abaixo de 15% da vida',
        'carta.povosdomundo.efeito.mirana': 'De longe, 25% de atordoar',
        'carta.povosdomundo.efeito.lone_druid': '8% de chamar um urso',
        'carta.povosdomundo.efeito.lich': 'Golpes congelam em volta',
        'carta.povosdomundo.efeito.invocador': '15% de soltar um elemento',
        'carta.povosdomundo.efeito.jakiro': 'Cada golpe queima ou gela',
        'tooltip.povosdomundo.ovo_jakiro': 'Duas cabeças, dois sopros. Uma queima o que a outra congela.',
        'carta.povosdomundo.como_encaixar': 'Segure a carta e clique com o botão direito na arma ou armadura',
        'carta.povosdomundo.como_fundir': 'Junte 3 iguais na Bancada de Cartas para subir de nível',
        'carta.povosdomundo.como_ver': 'Botão direito com a carta na mão: ver a carta',
        'block.povosdomundo.bancada_cartas': 'Bancada de Cartas',
        'tooltip.povosdomundo.bancada_cartas': 'Funde cartas iguais e retira cartas de armas e armaduras.',
        'carta.povosdomundo.bancada.retirar': 'Retirar',
        'carta.povosdomundo.tela.vida': 'PV %s', 'carta.povosdomundo.tela.criatura': 'Ataque %s   Defesa %s',
        'carta.povosdomundo.tela.arma': 'Arma:', 'carta.povosdomundo.tela.corpo_a_corpo': 'Arma:',
        'carta.povosdomundo.tela.peca': 'Armadura:', 'carta.povosdomundo.tela.ambos': 'Arma ou armadura:',
        'carta.povosdomundo.vazio': 'Encaixe vazio',
        'carta.povosdomundo.raridade.comum': 'Arma comum', 'carta.povosdomundo.raridade.rara': 'Arma rara',
        'carta.povosdomundo.raridade.epica': 'Arma épica', 'carta.povosdomundo.raridade.lendaria': 'Arma lendária',
        'carta.povosdomundo.raridade.comum.peca': 'Peça comum', 'carta.povosdomundo.raridade.rara.peca': 'Peça rara',
        'carta.povosdomundo.raridade.epica.peca': 'Peça épica', 'carta.povosdomundo.raridade.lendaria.peca': 'Peça lendária',
    },
    'en_us': {
        'itemGroup.povosdomundo.cartas': 'Peoples of the World: Cards',
        'carta.povosdomundo.nome': '%s Card (%s)',
        'carta.povosdomundo.nivel.comum': 'Common', 'carta.povosdomundo.nivel.media': 'Uncommon',
        'carta.povosdomundo.nivel.rara': 'Rare', 'carta.povosdomundo.nivel.lendaria': 'Legendary',
        'carta.povosdomundo.nivel.campeao': 'Champion', 'carta.povosdomundo.nivel.boss': 'Boss',
        'carta.povosdomundo.atributo.dano': '+%s damage', 'carta.povosdomundo.atributo.armadura': '+%s armor',
        'carta.povosdomundo.atributo.velocidade': '+%s%% speed',
        'carta.povosdomundo.atributo.perfuracao': 'Ignores %s%% of armor',
        'carta.povosdomundo.atributo.velocidade_ataque': '+%s%% attack speed',
        'carta.povosdomundo.atributo.critico': '%s%% critical chance',
        'carta.povosdomundo.atributo.roubo_vida': 'Steals %s%% of damage as health',
        'carta.povosdomundo.atributo.pilhagem': '%s%% chance of better loot',
        'carta.povosdomundo.atributo.rapto': '%s%% chance to drop the egg',
        'carta.povosdomundo.atributo.vida': '+%s health',
        'carta.povosdomundo.atributo.regeneracao': '+%s health per minute',
        'carta.povosdomundo.atributo.espinhos': 'Returns %s%% of damage',
        'carta.povosdomundo.atributo.respiracao': '+%s s of breath',
        'carta.povosdomundo.atributo.dano_critico': '+%s%% critical damage',
        'carta.povosdomundo.atributo.arqueiro': '%s%% faster arrows',
        'carta.povosdomundo.atributo.firmeza': '%s%% less knockback',
        'carta.povosdomundo.atributo.protecao_magia': '-%s%% magic and fire damage',
        'carta.povosdomundo.atributo.cacador': '+%s%% damage to undead',
        'carta.povosdomundo.atributo.sabedoria': '+%s%% experience',
        'carta.povosdomundo.atributo.protecao_flechas': '-%s%% arrow damage',
        'carta.povosdomundo.atributo.queda_leve': '-%s%% fall damage',
        'carta.povosdomundo.atributo.alcance': '+%s blocks of reach',
        'carta.povosdomundo.atributo.colecionador': '+%s%% card chance',
        'carta.povosdomundo.atributo.mineracao': '+%s%% block breaking',
        'carta.povosdomundo.atributo.veio': '%s%% chance of double ore', 'carta.povosdomundo.atributo.faro': 'Pickaxe echo: +%s blocks',
        **{f'carta.povosdomundo.nome_atributo.{k}': v for k, v in {
            'dano': 'Damage', 'armadura': 'Armor', 'velocidade': 'Speed', 'perfuracao': 'Piercing',
            'velocidade_ataque': 'Attack speed', 'critico': 'Critical', 'roubo_vida': 'Life steal',
            'pilhagem': 'Looting', 'rapto': 'Abduction', 'vida': 'Health', 'regeneracao': 'Regeneration',
            'espinhos': 'Thorns', 'respiracao': 'Water breathing', 'dano_critico': 'Critical damage', 'arqueiro': 'Archer',
            'firmeza': 'Steadiness', 'protecao_magia': 'Magic and fire protection',
            'cacador': 'Hunter', 'sabedoria': 'Wisdom', 'protecao_flechas': 'Arrow protection', 'queda_leve': 'Soft landing',
            'alcance': 'Reach', 'colecionador': 'Collector', 'mineracao': 'Mining', 'veio': 'Rich vein', 'faro': 'Ore sense'}.items()},
        'carta.povosdomundo.local.arma': 'Fits: weapons', 'carta.povosdomundo.local.corpo_a_corpo': 'Fits: melee weapons',
        'carta.povosdomundo.local.a_distancia': 'Fits: bows and crossbows', 'carta.povosdomundo.tela.a_distancia': 'Bow or crossbow:',
        'carta.povosdomundo.local.peca': 'Fits: armor and shield', 'carta.povosdomundo.local.ambos': 'Fits: weapons, armor and shield',
        'carta.povosdomundo.efeito.campeao_goblin': '+25% damage from behind',
        'carta.povosdomundo.efeito.campeao_kobold': '10% chance to stun',
        'carta.povosdomundo.efeito.campeao_lizardfolk': '20% chance to poison',
        'carta.povosdomundo.efeito.campeao_anao': "Pierces part of the target's armor",
        'carta.povosdomundo.efeito.campeao_elfo': '15% chance to heal half a heart on hit',
        'carta.povosdomundo.efeito.campeao_orc': 'Up to +30% damage as you lose health',
        'carta.povosdomundo.efeito.campeao_morto': 'Each kill heals 1 heart',
        'carta.povosdomundo.efeito.campeao_exilado': 'At low health, -25% damage',
        'carta.povosdomundo.efeito.pudge': '20% chance to pull the target',
        'carta.povosdomundo.efeito.axe': 'Executes targets below 15% health',
        'carta.povosdomundo.efeito.mirana': 'From afar, 25% to stun',
        'carta.povosdomundo.efeito.lone_druid': '8% to call a bear',
        'carta.povosdomundo.efeito.lich': 'Hits freeze all around',
        'carta.povosdomundo.efeito.invocador': '15% to unleash an element',
        'carta.povosdomundo.efeito.jakiro': 'Every hit burns or chills',
        'tooltip.povosdomundo.ovo_jakiro': 'Two heads, two breaths. One burns what the other freezes.',
        'carta.povosdomundo.como_encaixar': 'Hold the card and right-click the weapon or armor',
        'carta.povosdomundo.como_fundir': 'Combine 3 of the same at the Card Bench to level up',
        'carta.povosdomundo.como_ver': 'Right-click with the card in hand to view it',
        'block.povosdomundo.bancada_cartas': 'Card Bench',
        'tooltip.povosdomundo.bancada_cartas': 'Fuses equal cards and removes cards from weapons and armor.',
        'carta.povosdomundo.bancada.retirar': 'Remove',
        'carta.povosdomundo.tela.vida': 'HP %s', 'carta.povosdomundo.tela.criatura': 'Attack %s   Defense %s',
        'carta.povosdomundo.tela.arma': 'Weapon:', 'carta.povosdomundo.tela.corpo_a_corpo': 'Weapon:',
        'carta.povosdomundo.tela.peca': 'Armor:', 'carta.povosdomundo.tela.ambos': 'Weapon or armor:',
        'carta.povosdomundo.vazio': 'Empty socket',
        'carta.povosdomundo.raridade.comum': 'Common weapon', 'carta.povosdomundo.raridade.rara': 'Rare weapon',
        'carta.povosdomundo.raridade.epica': 'Epic weapon', 'carta.povosdomundo.raridade.lendaria': 'Legendary weapon',
        'carta.povosdomundo.raridade.comum.peca': 'Common piece', 'carta.povosdomundo.raridade.rara.peca': 'Rare piece',
        'carta.povosdomundo.raridade.epica.peca': 'Epic piece', 'carta.povosdomundo.raridade.lendaria.peca': 'Legendary piece',
    },
}


def hx(s):
    return tuple(int(s[i:i + 2], 16) for i in (0, 2, 4)) + (255,)


def tipos():
    """[(id, atributo, CAMPEAO ou BOSS)] lidos do enum Java, para os dois lados nunca divergirem."""
    src = open(os.path.join(JAVA, 'cartas/TipoCarta.java'), encoding='utf-8').read()
    achados = re.findall(r'^    ([A-Z_]+)\((?:Atributo\.([A-Z_]+)|null)\)[,;]', src, re.M)
    return [(n.lower(), a or ('CAMPEAO' if n.startswith('CAMPEAO_') else 'BOSS')) for n, a in achados]


def armas():
    """Armas registradas em ModItems (tudo que e sword/bow/lanca/machado/picareta; sem armadura, escudo e ovos)."""
    src = open(os.path.join(JAVA, 'ModItems.java'), encoding='utf-8').read()
    nomes = re.findall(r'= (?:sword|bow)\("(\w+)"', src)
    nomes += re.findall(r'register\("(\w+)",\s*\(\) -> new (?:ElvenBowItem\(|ArcoLunarItem\(|\w+\(ModTiers\.)', src)
    return sorted(set(nomes))


def pecas():
    """Armaduras e escudo registrados em ModItems."""
    src = open(os.path.join(JAVA, 'ModItems.java'), encoding='utf-8').read()
    return sorted(set(re.findall(r'register\("(\w+)",\s*\(\) -> new (?:RaceArmorItem|GoblinShieldItem)\(', src))
                  | {f'{s}_{p}' for p in materiais.POVOS for s in materiais.CORTE})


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
    rnd = np.random.default_rng(5)                    # desgaste: grao, ranhuras e lascas na borda
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            if p[x, y][3]:
                k = 1 + 0.10 * rnd.normal()
                p[x, y] = tuple(int(max(0, min(255, v * k))) for v in p[x, y][:3]) + (255,)
    for (x, y, n) in ((x0 + 1, 9, 3), (x1 - 1, 16, 4), (x0 + 1, 25, 2), (x0 + 13, y0 + 1, 3), (x0 + 6, y1 - 1, 4)):
        for i in range(n):
            q = (x, y + i) if x in (x0 + 1, x1 - 1) else (x + i, y)
            p[q] = tuple(int(v * 0.55) for v in p[q][:3]) + (255,)
    for (x, y) in ((x0, 12), (x1, 6), (x1, 22), (x0 + 9, y1), (x0 + 16, y0)):
        p[x, y] = (0, 0, 0, 0)
    for x in range(x0 + 2, x1 - 1):                 # faixa do atributo
        p[x, 23] = escuro
        for y in range(24, y1 - 2):
            p[x, y] = tuple(int(v * 0.45) for v in borda[:3]) + (255,)
    if nivel in ('rara', 'lendaria', 'campeao', 'boss'):    # joias nos cantos
        for (x, y) in ((x0 + 1, y0 + 1), (x1 - 1, y0 + 1), (x0 + 1, y1 - 1), (x1 - 1, y1 - 1)):
            p[x, y] = (255, 255, 255, 255)
    return img


def cabeca(mob):
    """Render da cabeca da criatura (textura 0), recortado e reduzido para o retrato."""
    mob.allocate()
    tex = mob.texture(0)
    cubos = mob.cubes
    partes = ('head', 'body', 'cauda') if mob.name == 'escorpiao' else ('head', 'hat', 'cabeca_', 'mandibula_')      # sem o ferrao ninguem reconhece
    mob.cubes = [c for c in cubos if c.part.startswith(partes) and c.variant in (None, 0)]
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


def povo(cid):
    """Cenario da criatura: o do povo dela ou, nos monstros, o do povo de quem sao inimigos."""
    return {'javali': 'goblin', 'aranha_cristal': 'kobold', 'crocodilo': 'lizardfolk', 'troll': 'anao', 'ent': 'elfo',
            'javali_guerra': 'orc', 'escorpiao': 'orc', 'ratazana': 'kobold'}.get(cid) \
        or (cid if cid.startswith('campeao_') or cid in cartas_fundo.BOSSES else cid.split('_')[0])


def retrato(mob, atributo, cenario):
    img = Image.new('RGBA', (32, 32), (0, 0, 0, 0))
    mini = cenario.crop((38, 0, 210, 163)).resize((18, 19), Image.BOX)               # cenario reduzido atras da cabeca
    mini = Image.fromarray(np.clip(np.asarray(mini, float) * 0.62 + 22, 0, 255).astype(np.uint8)).convert('RGBA')
    img.paste(mini, (7, 4))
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


def tela_gasta(g, espacos, seed, tom):
    """Tela em dobro de resolucao, gasta e rachada; os espacos dos itens ficam sem rachadura, para ler bem."""
    livre = np.zeros((g.height, g.width), bool)
    for x, y in espacos:
        livre[y - 1:y + 17, x - 1:x + 17] = True
    return Image.fromarray(envelhecer(np.array(g), seed, tom=tom, rachas=0.45, poupar=livre).astype(np.uint8), 'RGBA')


def bancada():
    """Bloco, textura da tela, receita, drop e tag da Bancada de Cartas."""
    rnd = np.random.default_rng(7)

    def madeira(base):
        t = np.zeros((16, 16, 4)); t[..., 3] = 255
        t[..., :3] = np.array(hx(base)[:3]) * (1 + 0.12 * (rnd.random((16, 16, 1)) - 0.5))
        t[[3, 7, 11, 15], :, :3] *= 0.72
        return t
    lado, topo = madeira('4A3018'), madeira('5A3C20')
    lado[0:3, :, :3] = np.array(hx('5B2A86')[:3]); lado[2, ::2, :3] = np.array(hx('E0A020')[:3])     # toalha roxa com franja
    lado[:, [0, 15], :3] *= 0.7
    topo[1:15, 1:15, :3] = np.array(hx('5B2A86')[:3]) * (1 + 0.08 * (rnd.random((14, 14, 1)) - 0.5))
    for k in range(1, 15):
        topo[1, k, :3] = topo[14, k, :3] = topo[k, 1, :3] = topo[k, 14, :3] = hx('E0A020')[:3]
    mesa = topo.copy()                                                                                  # a mesa vazia; as cartas sao pecas do modelo
    for x0, y0, c in ((3, 4, 'D8D8D0'), (6, 3, '3A86D0'), (9, 4, 'E0A020')):                             # tres cartas na mesa
        topo[y0:y0 + 7, x0:x0 + 4, :3] = hx('2A2420')[:3]
        topo[y0 + 1:y0 + 6, x0 + 1:x0 + 3, :3] = hx(c)[:3]
    base = os.path.join(ASSETS, 'textures/block'); os.makedirs(base, exist_ok=True)
    for nome, t in (('lado', lado), ('topo', mesa), ('cartas', topo)):
        Image.fromarray(envelhecer(t, 40 + len(nome)).astype(np.uint8), 'RGBA').save(os.path.join(base, f'bancada_cartas_{nome}.png'))
    gravar(os.path.join(ASSETS, 'blockstates/bancada_cartas.json'), {"variants": {"": {"model": "povosdomundo:block/bancada_cartas"}}})
    gravar(os.path.join(ASSETS, 'models/item/bancada_cartas.json'), {"parent": "povosdomundo:block/bancada_cartas"})
    gravar(os.path.join(DATA, 'recipes/bancada_cartas.json'), {"type": "minecraft:crafting_shaped", "category": "misc",
           "pattern": ["PPP", "AGA", "TTT"], "key": {"P": {"item": "minecraft:paper"}, "A": {"item": "minecraft:amethyst_shard"},
           "G": {"item": "minecraft:gold_ingot"}, "T": {"tag": "minecraft:planks"}}, "result": {"item": "povosdomundo:bancada_cartas"}})
    gravar(os.path.join(DATA, 'loot_tables/blocks/bancada_cartas.json'), {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [
        {"type": "minecraft:item", "name": "povosdomundo:bancada_cartas"}], "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
    gravar(os.path.join(RES, 'data/minecraft/tags/blocks/mineable/axe.json'), {"replace": False, "values": ["povosdomundo:bancada_cartas", "povosdomundo:trofeu_alfa"]})

    # tela: 176x180, posicoes iguais as de BancadaCartasMenu
    from cartas_fundo import gema, riscos, rgb, ruido
    r2 = np.random.default_rng(11)
    larg, alt = 176, 180
    yy, xx = np.mgrid[0:alt, 0:larg]
    borda = np.minimum(np.minimum(xx, larg - 1 - xx), np.minimum(yy, alt - 1 - yy))
    papel = rgb('D9C79E') * (1 + 0.10 * ruido(r2, alt, larg, [(40, 2), (12, 1)]) + 0.03 * r2.normal(0, 1, (alt, larg))
                             + 0.09 * riscos(r2, alt, larg, 130, 18) - 0.30 * np.exp(-(borda - 6) / 4.0))[..., None]
    veio = np.where((borda == xx) | (borda == larg - 1 - xx), xx * 1.7 + 0.03 * yy, yy * 1.7 + 0.03 * xx)
    madeira_ = rgb('6A4424') * (1 + 0.14 * np.sin(veio * 2.1 + 2 * ruido(r2, alt, larg, [(18, 1)])) + 0.12 * ruido(r2, alt, larg, [(9, 1), (3, 1)])
                                + 0.30 * riscos(r2, alt, larg, 90, 12))[..., None]
    perfil = np.select([borda == 0, borda == 1, borda == 5, borda == 6], [-.8, .35, -.35, -.65], 0.0)[..., None]
    madeira_ = madeira_ * (1 + perfil)
    img = np.where(borda[..., None] < 7, madeira_, papel)
    px0, py0, px1, py1 = 9, 18, 103, 85                                                                      # pano roxo da fusao
    h_, w_ = py1 - py0 + 1, px1 - px0 + 1
    bd = np.minimum(np.minimum(*np.mgrid[0:h_, 0:w_]), np.minimum(np.arange(h_)[::-1, None], np.arange(w_)[None, ::-1]))
    pano = rgb('5B2A86') * (1 + 0.14 * ruido(r2, h_, w_, [(22, 2), (7, 1)]) + 0.05 * ((np.add(*np.mgrid[0:h_, 0:w_]) % 2) - .5)
                            + 0.14 * riscos(r2, h_, w_, 40, 14) - 0.25 * np.exp(-bd / 5.0))[..., None]
    pano = np.where((bd == 0)[..., None], rgb('2A1040'), np.where((bd == 2)[..., None], rgb('C8902C'), pano))
    img[py0:py1 + 1, px0:px1 + 1] = pano
    g = Image.new('RGBA', (256, 256), (0, 0, 0, 0))
    g.paste(Image.fromarray(np.clip(img, 0, 255).astype(np.uint8)), (0, 0))
    d = ImageDraw.Draw(g)
    for x in (4, larg - 5):
        for y in (4, alt - 5):
            gema(d, x, y, 3, rgb('B060F0'))
    for x, y in ((0, 0), (larg - 1, 0), (0, alt - 1), (larg - 1, alt - 1)):
        g.putpixel((x, y), (0, 0, 0, 0))
    pos = [(18, 38), (48, 24), (78, 38)]
    for x, y in pos:                                                                                        # raios ate o resultado
        d.line((x + 8, y + 8, 56, 68), fill=hx('B98AE0'), width=2)
    d.ellipse((41, 53, 71, 83), fill=hx('6A4408')); d.ellipse((42, 54, 70, 82), fill=hx('E8B040')); d.ellipse((44, 56, 68, 80), fill=hx('3A1658'))
    for k in range(20):                                                                                     # runas no aro
        a_ = k * np.pi / 10; g.putpixel((round(56 + 13.4 * np.cos(a_)), round(68 + 13.4 * np.sin(a_))), hx('7A4A08'))

    espacos = []

    def espaco(x, y):
        espacos.append((x, y))
        d.rectangle((x - 1, y - 1, x + 16, y + 16), fill=(74, 52, 30, 255)); d.rectangle((x, y, x + 16, y + 16), fill=(240, 224, 184, 255))
        d.rectangle((x, y, x + 15, y + 15), fill=(158, 134, 98, 255))
    for x, y in pos + [(48, 60), (116, 48), (148, 48)]:
        espaco(x, y)
    d.polygon([(136, 53), (141, 53), (141, 50), (146, 56), (141, 62), (141, 59), (136, 59)], fill=(110, 78, 42, 255))
    for r in range(3):
        for c in range(9):
            espaco(8 + c * 18, 98 + r * 18)
    for c in range(9):
        espaco(8 + c * 18, 156)
    os.makedirs(os.path.join(ASSETS, 'textures/gui'), exist_ok=True)
    tela_gasta(g, espacos, 21, 0.80).save(os.path.join(ASSETS, 'textures/gui/bancada_cartas.png'))


def gerar():
    mobs = {s.id: s.build for s in CL.WARRIORS}
    mobs.update({fn.__name__: fn for fn in CK.CRIATURAS + CK.HUMANOIDES + BO.BOSSES + BC.TODOS + [JK.jakiro]})
    tex = os.path.join(ASSETS, 'textures/item/carta')
    os.makedirs(tex, exist_ok=True)
    molduras = {n: moldura(n) for n in MOLDURA}
    for n, im in molduras.items():
        im.save(os.path.join(tex, f'moldura_{n}.png'))
    retratos = {}
    _, cenarios = cartas_fundo.gerar(ASSETS)
    for cid, atributo in tipos():
        origem = CHEFE[cid[len('campeao_'):]] if atributo == 'CAMPEAO' else cid
        retratos[cid] = retrato(mobs[origem](), atributo, cenarios[povo(cid)])
        retratos[cid].save(os.path.join(tex, f'retrato_{cid}.png'))
        unica = atributo in ('CAMPEAO', 'BOSS')
        for n in [atributo.lower()] if unica else NIVEIS:
            item = f'carta_{cid}' if unica else f'carta_{cid}_{n}'
            gravar(os.path.join(ASSETS, f'models/item/{item}.json'), {"parent": "item/generated", "textures": {
                "layer0": f"povosdomundo:item/carta/moldura_{n}", "layer1": f"povosdomundo:item/carta/retrato_{cid}"}})
    bancada()
    gravar(os.path.join(DATA, 'tags/items/armas_com_encaixe.json'),
           {"replace": False, "values": [f'povosdomundo:{a}' for a in armas()]})
    gravar(os.path.join(DATA, 'tags/items/pecas_com_encaixe.json'),
           {"replace": False, "values": [f'povosdomundo:{a}' for a in pecas()]})
    for lang, textos in TEXTOS.items():
        p = os.path.join(ASSETS, 'lang', lang + '.json')
        d = json.load(open(p, encoding='utf-8'))
        d.pop('carta.povosdomundo.tela.efeito', None)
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
    print(len(r), 'cartas;', len(armas()), 'armas e', len(pecas()), 'pecas com encaixe')
