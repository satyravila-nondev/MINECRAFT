"""
Livro dos Povos: textos, textura do livro aberto, icone, receita e o capitulo de missoes do FTB Quests.

Rodar: python tools/arte/guia.py
O indice (capitulos e paginas) fica em src/main/java/com/povosdomundo/guia/GuiaConteudo.java.
"""
import lugares
import os

import numpy as np
from PIL import Image, ImageDraw

from rustico import envelhecer

from cartas import ASSETS, DATA, RES, ROOT, gravar, hx
import json

T = 'guia.povosdomundo.'

INTERFACE = {
    'pt_br': {'item.povosdomundo.livro_dos_povos': 'Livro dos Povos',
              'tooltip.povosdomundo.livro_dos_povos': 'Tudo sobre os povos, as criaturas e as cartas.',
              'conjunto.povosdomundo.goblin': 'Conjunto Goblin (%s/4)', 'conjunto.povosdomundo.goblin.bonus': 'Agachado: quase o dobro da velocidade e difícil de notar',
              'conjunto.povosdomundo.kobold': 'Conjunto Kobold (%s/4)', 'conjunto.povosdomundo.kobold.bonus': 'Enxerga no escuro debaixo da terra',
              'conjunto.povosdomundo.lizardfolk': 'Conjunto Lizardfolk (%s/4)', 'conjunto.povosdomundo.lizardfolk.bonus': "Respira debaixo d'água e nada mais rápido",
              'conjunto.povosdomundo.anao': 'Conjunto Anão (%s/4)', 'conjunto.povosdomundo.anao.bonus': 'Quase não é empurrado',
              'conjunto.povosdomundo.elfo': 'Conjunto Élfico (%s/4)', 'conjunto.povosdomundo.elfo.bonus': 'Flechas 25% mais fortes',
              'conjunto.povosdomundo.orc': 'Conjunto Orc (%s/4)', 'conjunto.povosdomundo.orc.bonus': '35% mais dano com menos da metade da vida',
              'conjunto.povosdomundo.morto': 'Conjunto dos Mortos (%s/4)', 'conjunto.povosdomundo.morto.bonus': 'Recupera 2 corações ao matar',
              'conjunto.povosdomundo.exilado': 'Conjunto dos Exilados (%s/4)', 'conjunto.povosdomundo.exilado.bonus': 'Com pouca vida, um escudo de luz: 4 corações, uma vez por minuto',
              'bussola.povosdomundo.achou': '%s: %s blocos',
              'bussola.povosdomundo.aponta': 'Aponta para %s',
              'bussola.povosdomundo.nada': 'Nenhuma cidade deste povo por perto.',
              'bussola.povosdomundo.longe': 'A agulha gira à toa. As cidades ficam no mundo normal.',
              'guerra.povosdomundo.horda.comeca': 'O chão se mexe. Os mortos sentiram o seu cheiro.',
              'guerra.povosdomundo.horda.barra': 'Horda dos Mortos',
              'guerra.povosdomundo.horda.venceu': 'A horda caiu. A noite volta a ficar quieta.',
              'guerra.povosdomundo.invasao.comeca': '%s estão marchando contra %s!',
              'guerra.povosdomundo.invasao.barra': 'Invasão: %s (onda %s de %s)',
              'guerra.povosdomundo.invasao.onda': 'Onda %s de %s',
              'guerra.povosdomundo.invasao.capitao': 'Última onda: o capitão chegou!',
              'guerra.povosdomundo.invasao.reforco': '%s mandaram reforço!',
              'guerra.povosdomundo.invasao.venceu': 'A cidade resistiu. %s não vão esquecer a sua ajuda.',
              'guerra.povosdomundo.invasao.venceu_sem_voce': 'A cidade resistiu.',
              'guerra.povosdomundo.invasao.derrota': 'A cidade caiu. %s levaram o que quiseram. Amanhã os moradores recomeçam.',
              'guerra.povosdomundo.capitao': 'Capitão %s',
              'guerra.povosdomundo.comando.fora': 'Você precisa estar dentro de uma cidade.',
              'guerra.povosdomundo.comando.povo': 'Povo inválido para esta cidade.',
              'guerra.povosdomundo.comando.ocupado': 'Não dá para começar um ataque aqui agora.',
              T + 'indice': 'Índice', T + 'vida': 'Vida %s', T + 'ataque': 'Ataque %s', T + 'defesa': 'Defesa %s',
              T + 'carta_unica': 'Efeito único',
              T + 'capitulo.comeco': 'O começo', T + 'capitulo.goblin': 'Goblins', T + 'capitulo.kobold': 'Kobolds',
              T + 'capitulo.lizardfolk': 'Lizardfolk', T + 'capitulo.anao': 'Anões', T + 'capitulo.elfo': 'Elfos',
              T + 'capitulo.orc': 'Orcs', T + 'capitulo.morto': 'Mortos-vivos', T + 'capitulo.exilado': 'Exilados', T + 'capitulo.fim': 'O último inimigo', T + 'capitulo.arena': 'A arena',
              T + 'capitulo.cartas': 'Cartas', T + 'capitulo.montarias': 'Montarias', T + 'capitulo.itens': 'Armaduras e bússolas', T + 'capitulo.guerra': 'Paz e guerra', T + 'capitulo.cacada': 'A caçada', T + 'capitulo.mata': 'Guardiões da mata', T + 'capitulo.feras': 'Bichos e caça', T + 'capitulo.campo': 'Vida no campo', T + 'capitulo.vila': 'A sua vila',
              'montaria.povosdomundo.sem_sela': 'Coloque uma sela primeiro. Agachado, você abre a bagagem.',
              'montaria.povosdomundo.selvagem.lobo_gigante': 'Ele fareja a sua mão. Ofereça carne crua.',
              'montaria.povosdomundo.selvagem.javali_guerra': 'Ele bufa. Ofereça cenoura, batata ou beterraba.',
              'montaria.povosdomundo.selvagem.cervo_real': 'Ele observa você. Ofereça maçã ou frutinhas.',
              'montaria.povosdomundo.selvagem.corcel_ossudo': 'Os olhos dele acendem. Ofereça um osso.',
              'montaria.povosdomundo.selvagem.crocodilo_gigante': 'Ele abre um olho. Ofereça peixe cru.',
              'montaria.povosdomundo.selvagem.dragonete': 'Ele solta fumaça. Ofereça carne assada.',
              'montaria.povosdomundo.folego': 'Fôlego', 'montaria.povosdomundo.ovo_frio': 'O ovo precisa de calor. Use em cima de um bloco de magma.'},
    'en_us': {'item.povosdomundo.livro_dos_povos': 'Book of the Peoples',
              'tooltip.povosdomundo.livro_dos_povos': 'All about the peoples, the creatures and the cards.',
              'conjunto.povosdomundo.goblin': 'Goblin Set (%s/4)', 'conjunto.povosdomundo.goblin.bonus': 'Sneaking: almost twice the speed and hard to notice',
              'conjunto.povosdomundo.kobold': 'Kobold Set (%s/4)', 'conjunto.povosdomundo.kobold.bonus': 'Sees in the dark underground',
              'conjunto.povosdomundo.lizardfolk': 'Lizardfolk Set (%s/4)', 'conjunto.povosdomundo.lizardfolk.bonus': 'Breathes underwater and swims faster',
              'conjunto.povosdomundo.anao': 'Dwarven Set (%s/4)', 'conjunto.povosdomundo.anao.bonus': 'Barely gets knocked back',
              'conjunto.povosdomundo.elfo': 'Elven Set (%s/4)', 'conjunto.povosdomundo.elfo.bonus': 'Arrows hit 25% harder',
              'conjunto.povosdomundo.orc': 'Orc Set (%s/4)', 'conjunto.povosdomundo.orc.bonus': '35% more damage below half health',
              'conjunto.povosdomundo.morto': 'Undead Set (%s/4)', 'conjunto.povosdomundo.morto.bonus': 'Kills restore 2 hearts',
              'conjunto.povosdomundo.exilado': 'Exile Set (%s/4)', 'conjunto.povosdomundo.exilado.bonus': 'At low health, a shield of light: 4 hearts, once a minute',
              'bussola.povosdomundo.achou': '%s: %s blocks',
              'bussola.povosdomundo.aponta': 'Points to %s',
              'bussola.povosdomundo.nada': 'No city of this people nearby.',
              'bussola.povosdomundo.longe': 'The needle spins aimlessly. The cities are in the Overworld.',
              'guerra.povosdomundo.horda.comeca': 'The ground stirs. The dead caught your scent.',
              'guerra.povosdomundo.horda.barra': 'Undead Horde',
              'guerra.povosdomundo.horda.venceu': 'The horde has fallen. The night is quiet again.',
              'guerra.povosdomundo.invasao.comeca': '%s are marching on %s!',
              'guerra.povosdomundo.invasao.barra': 'Invasion: %s (wave %s of %s)',
              'guerra.povosdomundo.invasao.onda': 'Wave %s of %s',
              'guerra.povosdomundo.invasao.capitao': 'Last wave: the captain is here!',
              'guerra.povosdomundo.invasao.reforco': '%s sent reinforcements!',
              'guerra.povosdomundo.invasao.venceu': 'The city held. %s will not forget your help.',
              'guerra.povosdomundo.invasao.venceu_sem_voce': 'The city held.',
              'guerra.povosdomundo.invasao.derrota': 'The city fell. %s took what they wanted. Tomorrow its people start over.',
              'guerra.povosdomundo.capitao': 'Captain %s',
              'guerra.povosdomundo.comando.fora': 'You need to be inside a city.',
              'guerra.povosdomundo.comando.povo': 'Invalid people for this city.',
              'guerra.povosdomundo.comando.ocupado': 'An attack cannot start here right now.',
              T + 'indice': 'Contents', T + 'vida': 'Health %s', T + 'ataque': 'Attack %s', T + 'defesa': 'Defense %s',
              T + 'carta_unica': 'Unique effect',
              T + 'capitulo.comeco': 'The beginning', T + 'capitulo.goblin': 'Goblins', T + 'capitulo.kobold': 'Kobolds',
              T + 'capitulo.lizardfolk': 'Lizardfolk', T + 'capitulo.anao': 'Dwarves', T + 'capitulo.elfo': 'Elves',
              T + 'capitulo.orc': 'Orcs', T + 'capitulo.morto': 'Undead', T + 'capitulo.exilado': 'Exiles', T + 'capitulo.arena': 'The arena', T + 'capitulo.fim': 'The last enemy',
              T + 'capitulo.cartas': 'Cards', T + 'capitulo.montarias': 'Mounts', T + 'capitulo.itens': 'Armour and compasses', T + 'capitulo.guerra': 'Peace and war', T + 'capitulo.cacada': 'The hunt', T + 'capitulo.mata': 'Guardians of the wild', T + 'capitulo.feras': 'Beasts and hunting', T + 'capitulo.campo': 'Country life', T + 'capitulo.vila': 'Your village',
              'montaria.povosdomundo.sem_sela': 'It needs a saddle first. Sneak to open its inventory.',
              'montaria.povosdomundo.selvagem.lobo_gigante': 'It sniffs your hand. Offer raw meat.',
              'montaria.povosdomundo.selvagem.javali_guerra': 'It snorts. Offer a carrot, potato or beetroot.',
              'montaria.povosdomundo.selvagem.cervo_real': 'It watches you. Offer an apple or berries.',
              'montaria.povosdomundo.selvagem.corcel_ossudo': 'Its eyes light up. Offer a bone.',
              'montaria.povosdomundo.selvagem.crocodilo_gigante': 'It opens one eye. Offer raw fish.',
              'montaria.povosdomundo.selvagem.dragonete': 'It puffs smoke. Offer cooked meat.',
              'montaria.povosdomundo.folego': 'Breath', 'montaria.povosdomundo.ovo_frio': 'The egg needs heat. Use it on top of a magma block.'},
}

ABERTURA = ('Oito povos dividem este mundo e nenhum confia no outro. Todos contam a mesma história: um portal se abriu, um portal se fechou, e a culpa foi do vizinho.')

# id -> (titulo, texto)
PAGINAS = {
    'pacto': ('O Pacto Quebrado',
              'Antes das muralhas, cada povo tinha um deus que andava entre eles. Cinco povos assinaram um pacto e construíram juntos um portal, com lugar para oito marcas.\n\n'
              'Um dia os deuses atravessaram e o portal se partiu atrás deles. Os povos tentaram trazê-los de volta e falharam. Ninguém viu quem o quebrou, então cada um culpou o vizinho.\n\n'
              'Sem deuses, os povos escolheram Campeões. Cada Campeão guarda um Emblema, a marca do seu povo na moldura.\n\n'
              'Quem reunir os oito poderá atravessar e perguntar aos deuses o que aconteceu.'),
    'jornada': ('A jornada',
                'Os povos ficam mais fortes nesta ordem:\n\n1. Goblins\n2. Kobolds\n3. Lizardfolk\n4. Anões\n5. Elfos\n6. Orcs\n7. Mortos-vivos\n8. Exilados\n\n'
                'O Emblema de um povo libera as receitas do seguinte. Vença o Campeão goblin para forjar as peças kobold, e assim por diante.\n\n'
                'Guerreiros não atacam quem os respeita, mas revidam em grupo. Só os mortos-vivos atacam primeiro.\n\n'
                'Com os oito Emblemas, procure o Jakiro no End antes de abrir o portal. Ele tem algo a contar.'),
    'cidades': ('Cidades',
                'Cada povo do pacto tem uma cidade murada no seu ambiente. Os orcs acampam em campo aberto, os mortos-vivos moram embaixo da terra e os exilados, na nave que caiu com eles. Neles há guardas, casas, um mercador visitante de outro povo e o Campeão.\n\n'
                'Procure também a prisão: moradores de povos rivais ficam presos nela. Nas de pedra, a alavanca ao lado da porta solta o preso.\n\n'
                'Cada cidade tem nome próprio, que aparece na tela quando você chega.\n\n'
                'Onde procurar:\n- Goblins: florestas escuras e taigas\n- Kobolds: colinas de vento\n- Lizardfolk: pântanos e manguezais\n'
                '- Anões: prados e bosques de altitude\n- Elfos: florestas claras\n- Orcs: savanas e badlands\n- Mortos-vivos: cemitérios em planícies e pântanos\n- Exilados: campos de neve. Estilhaços da nave caíram também nos picos'),
    'set': ('Misturar povos',
            'Usar peças de povos diferentes, contando o escudo goblin, dá bônus:\n\n'
            '2 povos: a vida volta aos poucos fora de combate\n3 povos: +2 corações\n4 povos: armadura mais resistente\n'
            '5 povos: Bênção dos Povos, com chance de aplicar um efeito a cada golpe\n\n'
            'Quem prefere um povo só ganha outro bônus com as quatro peças. Veja a página Armaduras.\n\n'
            'As peças podem ser fabricadas ou caem dos guerreiros e Campeões. As que caem podem ter encaixes para cartas.'),
    'reputacao': ('Reputação',
                  'A tecla K abre a lista completa.\n\n'
                  '§lPara subir§r\nmissões do quadro, defender a cidade, negociar, dar presentes e matar monstros dentro da cidade. Defesas e missões também agradam aos amigos do povo e aborrecem os inimigos dele.\n\n'
                  '§lPara cair§r\nbater e matar. Morador pesa mais que guerreiro. O Campeão não conta: é um duelo de honra.\n\n'
                  '§lInimigo§r\nos guerreiros atacam ao ver você e ninguém negocia.\n\n§lNeutro§r\neles deixam você em paz.\n\n'
                  '§lAmigo§r\npreços 20% menores, e os guardas defendem você.\n\n§lAliado§r\npreços 30% menores, itens só para aliados e um companheiro.\n\n'
                  'Os mortos-vivos não têm conversa.'),
    'quadro': ('Quadro de Recompensas',
               'Fica fora de cada cidade, a uns 20 blocos da borda, com uma caixa ao lado. São três missões por dia: uma entrega, uma caçada e uma entrega difícil.\n\n'
               'Pegue no quadro, faça e entregue ali mesmo. A caixa recebe de uma vez tudo o que estiver pronto. Você pode carregar até 6 missões, e elas não vencem.\n\n'
               'Em volta do quadro ninguém dos povos ataca você, nem se for inimigo. Mas quem bate em alguém perde essa proteção por um tempo. Monstros não ligam para ela.\n\n'
               'A cripta dos mortos não tem quadro.'),
    'falar': ('Presentes e paz',
              'Fale agachado com um morador, de mão vazia, e ele conta o que o povo acha de você.\n\n'
              '§lPresentes§r (até 3 por dia)\nGoblins: 2 barras de ouro\nKobolds: 6 lápis-lazúlis\nLizardfolk: 3 salmões assados\nAnões: 1 frasco de mel\nElfos: 4 bagas luminosas\nOrcs: 4 bifes assados\nExilados: 6 quartzos\n\n'
              '§lPedir ajuda§r\nAgachado, com 12 dobrões na mão, peça a um povo que fale por você com um amigo dele que esteja bravo.\n\n'
              '§lBandeira de Paz§r\nEstandarte branco, diamante, 2 ouros e 3 Sedas Élficas. São 15 segundos sem que os povos ataquem: o tempo de chegar a um morador. Se você bater em alguém, a trégua acaba e eles demoram a aceitar outra. Mortos, invasores e chefões não respeitam.'),
    'companheiro': ('Companheiro',
                    'Os moradores vendem aos aliados a trompa do povo. Toque, e um guerreiro vem andar com você.\n\n'
                    'Ele segue, defende você e ataca quem você atacar. Fora da luta, se cura aos poucos. Tocar de novo traz ele para perto; agachado, manda ele embora.\n\n'
                    'Só um de cada vez. Se ele cair, outro demora 10 minutos. Ele não entra na arena e não luta contra os amigos do povo dele.'),
    'aliancas': ('Alianças',
                 'O pacto acabou, mas alguns povos ainda se entendem. Guerreiros inimigos se atacam ao se ver. Amigos se ajudam nas brigas.\n\n'
                 '§lGoblins§r\namigos: orcs e elfos\ninimigos: anões e lizardfolk\n\n§lKobolds§r\namigos: lizardfolk e elfos\ninimigos: anões\n\n'
                 '§lLizardfolk§r\namigos: kobolds e elfos\ninimigos: goblins\n\n§lAnões§r\namigos: exilados e elfos\ninimigos: goblins e kobolds\n\n'
                 '§lElfos§r\namigos: todos os vivos\n\n§lOrcs§r\namigos: goblins e elfos\ninimigos: exilados\n\n'
                 '§lExilados§r\namigos: anões e elfos\ninimigos: orcs\n\n§lMortos-vivos§r\nninguém gosta deles, e eles não gostam de ninguém.'),
    'invasoes': ('Invasões',
                 'Um povo inimigo pode atacar a cidade em que você está. Uma trompa toca e uma barra vermelha mostra a onda.\n\n'
                 'São 3 ondas, e a última traz um capitão, mais forte e com nome dourado. Na segunda, um povo amigo da cidade manda reforço.\n\n'
                 'Quem ajudar a defender ganha dobrões e o material do povo salvo. Os invasores também deixam o deles.\n\n'
                 'Nada é destruído. Quem morrer na defesa é substituído no dia seguinte. Quando sobram dois invasores, eles brilham através das paredes.\n\n'
                 'Isso só começa depois que você vence o primeiro Campeão. Os mortos-vivos só invadem à noite, e ninguém invade a cripta.'),
    'hordas': ('Hordas',
               'À noite, longe das cidades, os mortos podem sentir o seu cheiro. Um bando sai do chão e vem atrás de você, e só de você.\n\n'
               'São pelo menos 5, quase todos carniçais. O bando cresce com o número de Campeões que você já venceu e com os amigos por perto.\n\n'
               'Eles queimam ao sol, então resistir até o amanhecer também serve. Debaixo da terra eles não acham você.\n\n'
               'É um bom jeito de juntar Osso Maldito.\n\nComo as invasões, só acontece depois do primeiro Campeão.'),
    'alfas': ('Alfas',
              'Uma em cada 60 criaturas selvagens nasce gigante, com os olhos em brasa. É um Alfa.\n\n'
              'Monstros chegam a duas vezes e meia o tamanho normal. Quanto maior, mais vida, mais força e mais longe você voa. Eles também derrubam as folhas do caminho.\n\n'
              '§lO que ele deixa§r\nmais itens, o dobro de experiência ou mais, quatro vezes mais chance de carta e sempre um Troféu, com a miniatura dele para pôr em casa.\n\n'
              'A lista acima guarda o maior de cada um que você venceu.\n\n'
              '§lMontarias Alfa§r\nsão mansas e se domam como as outras. Vêm com até uma vez e meia o tamanho, e continuam assim.'),
    'montar_alfa': ('Nas costas do Alfa',
                    'Com pouca vida, o monstro Alfa perde o fôlego e para por 10 segundos.\n\n'
                    'Chegue perto e use o botão direito nele. Você tem 20 segundos lá em cima.\n\n'
                    'Olhe para onde quer ir e ande para a frente. Ele dá coices e puxa para os lados, então corrija o rumo.\n\n'
                    'Jogue o Alfa contra paredes: cada batida tira boa parte da vida dele. Contra outros monstros também funciona, e eles saem voando.\n\n'
                    'Quando o tempo acaba, ele derruba você e volta à luta. Para descer antes, agache.'),
    'covil': ('O Covil',
              'Bem fundo, perto de onde as pedras são mais duras, há poucas grutas redondas com o chão rachado de magma. São longe umas das outras, como as Cidades Antigas.\n\n'
              'No meio fica um ninho que não se quebra. Quando você chega perto, o dono sai dele.\n\n'
              '§lComo achar§r\na Bússola do Covil aponta para o mais próximo e mostra a altura. Ela é feita com 1 bússola, 4 Lingotes Rúnicos e 4 blocos de magma.\n\n'
              '§lRenascimento§r\ndepois de vencido, ele volta em 2 horas com o mundo aberto. Perto do ninho aparece quanto falta, e a brasa vai acendendo. Quem lutou recebe um aviso na hora em que ele renasce.\n\n'
              'Cada covil tem o seu tempo, então dá para ir a outro enquanto espera.'),
    'guardiao_caverna': (None,
                         'Os anões dizem que ele já estava aqui quando a pedra ainda era mole. Não guarda nada para ninguém. Só não gosta de visita.\n\n'
                         '§lPancada§r\nele levanta os dois punhos e bate no chão. Pule na hora em que os punhos descem.\n\n'
                         '§lDesabamento§r\na poeira mostra onde o teto vai cair. Saia de baixo.\n\n'
                         '§lCouraça§r\na cada 5 segundos ela segura a primeira flecha ou magia. Gaste uma flecha qualquer antes do tiro bom.\n\n'
                         'A cada vitória no seu mundo ele volta com mais vida e mais força, até a décima.'),
    'aegis': ('Aegis e Queijo',
              'O Guardião sempre deixa um §lAegis§r. Com ele em qualquer uma das mãos, um golpe mortal não mata: o escudo se parte e você continua de pé, como com o Totem da Imortalidade.\n\n'
              'Só não salva de cair no vazio.\n\n'
              'Da segunda vitória em diante ele deixa também um §lQueijo§r. Uma mordida devolve a vida toda na hora, e não precisa estar com fome. Guarde para o pior momento.'),
    'casco_ilha': ('Casco-Ilha',
                   'Se o chão tremer num campo aberto, olhe em volta. Ela parece um morro com uma árvore em cima, até o morro dar um passo.\n\n'
                   'Não ataca ninguém. Mora em planícies, savanas, desertos e campinas, e são poucas.\n\n'
                   '§lComo subir§r\nhá cipós dos dois lados e atrás. Encoste e ande para a frente. Agache para ficar parado. São três degraus, e ela continua andando enquanto você sobe.\n\n'
                   '§lDo alto§r\nna primeira vez que chega lá em cima você ganha um mapa com as cidades próximas marcadas.\n\n'
                   '§lSem bater§r\nela aguenta um pouco. Depois avisa. Depois se sacode e derruba todo mundo.'),
    'altar_ilha': ('O altar nas costas',
                   'Alguém construiu um templo em cima dela, ou ela passou por baixo de um. Sobraram as colunas e o altar.\n\n'
                   'Enquanto a carta de luz estiver girando sobre a pedra, toque o altar com uma carta sua. Você fica com a sua e ganha uma igual, até de Campeão ou de chefão.\n\n'
                   'Só funciona uma vez em cada Casco-Ilha. Escolha bem, ou ache outra.'),
    'fruto': ('Fruto do Colosso',
              'Nasce na árvore da Casco-Ilha, um de cada vez. Depois de colhido, leva 7 dias para nascer outro.\n\n'
              '§lNa sua montaria§r\nela cresce para sempre, com mais vida e uma bagagem de 27 espaços. Agachado, clique nela para abrir.\n\n'
              '§lNo companheiro§r\no guerreiro que anda com você fica gigante por 1 minuto.\n\n'
              '§lEm um inimigo§r\nele também cresce, bate mais forte, e deixa o dobro de coisas. Por sua conta e risco.'),
    'curupira': (None,
                 'Dono de toda floresta, selva e taiga. Os pés são virados para trás: a pegada aponta para onde ele não foi.\n\n'
                 'Ele conta os bichos que você mata em cada mata. Filhote vale dois. Bicho que você criou não conta.\n\n'
                 '§l5§r assobio\n§l8§r pegadas falsas\n§l11§r os bichos somem\n§l14§r ele vem\n\n'
                 'A conta diminui com o tempo. Pule quando ele erguer os braços: as raízes só pegam quem está no chão. Vencido, ele ri e some.'),
    'respeito': ('Em paz com a mata',
                 '§lOferenda§r\ndeixe mel, bolo, torta de abóbora ou biscoito em cima de um tronco ou de musgo. Se ele já apareceu, ofereça na mão.\n\n'
                 '§lRespeito§r\nem cada dia do jogo, fique 5 minutos na mata sem caçar. Plantar mudas ajuda. Depois de uns 4 dias ele aparece com um presente.\n\n'
                 '§lAssobio§r\ntoque dentro da mata e o Curupira luta do seu lado por 45 segundos. Depois precisa de 10 minutos de descanso. Se você andou caçando demais, ele finge que não ouviu.'),
    'boitata': (None,
                'De noite, no pântano, uma luz anda sozinha entre as árvores. Não é um viajante com lanterna.\n\n'
                'Ela só ataca quem leva fogo na mão: tocha, lampião, lava. Guarde a luz e ela esquece você em poucos segundos.\n\n'
                'Se for lutar, não encare. Quem olha nos olhos dela na hora do bote fica cego. Ela morde, passa direto e faz a volta: bata nessa hora.\n\nDe dia ela se apaga.'),
    'fogo': ('Fogo que não apaga',
             'O Boitatá deixa escamas ainda em brasa.\n\n'
             '§lTocha de Boitatá§r\nescama, cipó e osso. Faz 8, e queimam até debaixo da água.\n\n'
             '§lLanterna de Boitatá§r\nquatro ferros, uma corrente, um vidro e três escamas. Em qualquer mão, você enxerga no escuro. E o Boitatá não se ofende com ela.\n\n'
             '§lNa fornalha§r\numa escama assa 32 itens.'),
    'auroque': (None,
                'Boi peludo do tempo das cavernas, em manadas de 4 a 6 nas florestas frias e na neve.\n\n'
                'Bater em um chama todos. Se houver bezerro, os adultos fecham um círculo em volta dele e só o maior investe. Sem bezerro, investem todos.\n\n'
                'Eles raspam o chão antes de correr. Saia da frente na última hora.'),
    'trompa_auroque': ('A trompa',
                       'O Auroque deixa muita carne, couro grosso e, às vezes, a trompa.\n\n'
                       'Toque perto de uma manada e ela segue você por um minuto. O que você atacar, ela atropela. Dá para levar a manada até um inimigo.\n\n'
                       'Se eles estiverem bravos com você, a trompa não adianta. Trigo faz os auroques terem filhotes.'),
    'lebre_galhada': (None,
                      'Quase ninguém viu uma de perto. Ela corre mais que você, desvia de flecha e, enquanto foge, imita um creeper bem nas suas costas.\n\n'
                      'Correr não resolve. Arme um laço com cenoura dourada, afaste-se uns dez blocos e espere quieto. Agachado, você assusta menos.\n\n'
                      'Viva, ela vale um bom dinheiro no quadro. Morta, deixa o §lPé de Lebre§r: na mochila, dá sorte e as cartas caem mais.'),
    'caca': ('Faca, laço e quadro',
             '§lFaca de Esfolar§r\nem qualquer mão, tira a pele no último golpe. Poucos golpes, pele perfeita. Muitos golpes ou fogo, pele comum.\n\n'
             '§lLaço§r\nponha comida de isca e saia de perto. Pega vivo bicho pequeno, ou grande com menos de 40% da vida. Forte demais, ele arrebenta.\n\n'
             '§lQuadro de missões§r\nuse a pele ou o bicho amarrado nele para vender. Vivo vale muito mais, e bicho grande rende reputação. Bicho de criação não vale nada.'),
    'capivara': (None,
                 'Vive em família no pântano e é amiga de todo mundo. Não se caça: não deixa nada.\n\n'
                 'Perto de uma capivara nenhum monstro comum ataca você. Dentro da água, ao lado dela, a vida volta devagar. É o único lugar seguro do brejo.\n\n'
                 'A paz some por 10 segundos se você bater em alguém, e por um dia inteiro se você matar uma. Chefes não ligam para capivaras.\n\nMelancia faz com que elas sigam você.'),
    'devorador': (None,
                  'Começa do tamanho de um cachorro e foge de você. Mas come. A cada quatro bichos ele cresce, até o quinto tamanho.\n\n'
                  'Pequeno, morre fácil e deixa quase nada. Adulto, é uma briga de chefe, e a barriga guarda tudo o que ele engoliu pelo caminho. Você decide quando parar.\n\n'
                  'Só não espere demais: adulto, ele vai para a cidade mais próxima, come por 5 minutos e some com o prêmio.'),
    'engasgo': ('Como engasgar',
                'Do terceiro estágio em diante ele abre a boca e puxa tudo o que está na frente. Corra para o lado: ele vira devagar.\n\n'
                '§lA fraqueza§r\njogue no chão, na frente da boca, algo que faça mal: baiacu, olho de aranha, batata venenosa, bloco de magma ou dinamite. Ele engasga e apanha em dobro.\n\n'
                'Ferido, ele corre atrás de comida para se curar. Lute longe do rebanho.\n\n'
                '§lBucho sem Fundo§r\nsó o adulto deixa. Engole a comida da mochila e alimenta você sozinho.\n\n'
                '§lMaça de Dentes§r\ncinco dentes, bloco de ferro e uma Presa de Guerra. Fica mais forte a cada 30 mortes, até +4 de dano.'),
    'contratos': ('Contratos de fera',
                  'Cada quadro tem um cartaz especial, trocado a cada 4 dias do jogo. Ele procura uma fera com nome e traz uma charada: é o que você precisa fazer para ela aparecer. Use o cartaz para saber como vai a caçada.\n\n'
                  'Algumas surgem ali mesmo. Outras deixam um rastro: siga as pegadas por três pistas até a toca.\n\n'
                  'O couro delas segura quase metade do dano. Use a fraqueza:\n\n'
                  '§lRasga-Monte§r\nfogo. Em chamas, qualquer golpe entra.\n\n'
                  '§lViúva de Vidro§r\nvidro se quebra com picareta.\n\n'
                  '§lVelho Mordida§r\nsó é duro dentro da água. Traga-o para a margem.\n\n'
                  '§lQuebra-Cerca§r\nflechas e outros tiros.\n\n'
                  '§lRaiz Negra§r\nmachado.\n\n'
                  '§lConde sem Reino§r\narmas de ouro, que ele não pode mais ter.\n\n'
                  'Paga 24 dobrões e 30 de reputação, e ela sempre deixa a carta rara da espécie. Amigos por perto com o mesmo cartaz também recebem.'),
    'rival': ('O rival',
              'O guerreiro que mata você não some na multidão: ganha nome, sobe de patente e, uns 25 minutos depois, volta para repetir. Você ouve a trompa antes de vê-lo.\n\n'
              'Cada vez que ele vence, sobe uma patente: Soldado, Sargento, Capitão, General e Senhor da Guerra. Fica maior, mais forte e traz mais gente.\n\n'
              '§lA fuga§r\nquase morto, ele corre. Você tem 8 segundos para acabar com ele. Boleadeira e gelo seguram o fugitivo. Depois de duas fugas ele luta até o fim.\n\n'
              '§lA cicatriz§r\nse escapar, volta marcado pelo que quase o matou: fogo, flecha, lâmina ou magia. Esse tipo de golpe passa a valer metade. Mude de arma.\n\n'
              '§lO fim§r\nele deixa a arma, dobrões, a carta do tipo dele e a Insígnia com o nome. Venda a Insígnia no quadro de um povo que não seja amigo do dele: 10 dobrões e 8 de reputação por patente.\n\n'
              'Só existe um rival por vez, e ele não entra nas cidades.'),
    'carnes': ('Carnes de caça',
               'Seis bichos deixam carne própria. Asse na fornalha, no defumador ou na fogueira. Bicho que morre queimando já deixa a carne assada.\n\n'
               '§lAuroque§r\na costela é a carne que mais alimenta do jogo.\n\n'
               '§lJavali e Crocodilo§r\npernil e cauda, boas para receitas.\n\n'
               '§lAranha de Cristal§r\na perna crua envenena. Assada, deixa ver no escuro por um tempo.\n\n'
               '§lTroll§r\ncrua, dá enjoo e fome. Assada, ainda cicatriza: cura um pouco.\n\n'
               '§lCaranguejo§r\na pata é petisco: pouca, mas fácil de achar na praia.'),
    'pratos': ('Pratos',
               'Misturam a caça com a horta. Dá para comer de barriga cheia, por causa do bônus.\n\n'
               '§lEnsopado do Acampamento§r\ncostela assada, batata assada, cenoura, cogumelo marrom e tigela. Força por 2 minutos.\n\n'
               '§lMoqueca do Brejo§r\ncauda assada, beterraba, alga, bacalhau e tigela. Respirar na água por 4 minutos, e nadar depressa por 1.\n\n'
               '§lCaldo de Cristal§r\nperna assada, fragmento de ametista, cenoura dourada e tigela. Visão no escuro por 8 minutos e sorte por 4.\n\n'
               '§lEspetinho Goblin§r\nqualquer carne de caça assada, cogumelo vermelho, cenoura e 3 gravetos. Rende 3. Come-se em menos de um segundo.\n\n'
               '§lTorta Anã§r\npernil assado, trigo, ovo, cogumelo marrom e batata. Rende 2. Minerar mais rápido por 4 minutos.\n\n'
               '§lPão de Viagem Élfico§r\nSeda Élfica, 2 trigos, mel e frutas brilhantes. Rende 2. Andar mais rápido por 3 minutos.\n\n'
               '§lAssado de Troll§r\ncarne de troll assada, mel, maçã e batata assada. Regeneração por 20 segundos e corações extras por 2 minutos.'),
    'banquete': ('Banquete dos Povos',
                 'Uma mesa posta com 8 porções. Coloque no chão e cada um se serve clicando.\n\n'
                 'Cada porção enche metade da fome, dá 4 corações extras e Força por 3 minutos. Sirva antes de um chefe, de uma invasão ou do seu rival.\n\n'
                 '§lReceita§r\nem cima, Pão de Viagem, vela e Torta Anã. No meio, maçã, costela de auroque assada e pernil de javali assado. Embaixo, três lajes de madeira.\n\n'
                 'Só dá para recolher a mesa enquanto ninguém mexeu nela.'),
    'caranguejo': (None,
                   'Anda pela areia, pelas pedras do litoral e entre as raízes do mangue, sempre de lado.\n\n'
                   'Não procura briga, mas quem bate nele leva um beliscão. Entra na água e não se afoga.\n\n'
                   'Deixa uma ou duas patas, boas de assar, e muito de vez em quando uma concha de náutilo.\n\nAlga faz com que ele siga você e crie família.'),
    'tatu': (None,
             'Cava pela savana e pela selva rala. Se você chegar correndo ou bater nele, vira uma bola.\n\n'
             'Fechado, só um quarto do golpe passa. Fogo passa inteiro. Fique quieto por perto e em poucos segundos ele abre.\n\n'
             'Às vezes deixa um escudo de casco, a mesma peça do capacete de tartaruga.\n\nOlho de aranha ou frutas doces fazem com que ele siga você.'),
    'marreco': (None,
                'Vive em bando na beira dos rios e no pântano. Nada bem e desce de lugar alto batendo as asas, sem se machucar.\n\n'
                'Deixa carne de ave e penas, longe de qualquer galinheiro.\n\nSementes ou pão fazem com que ele siga você.'),
    'esquilo': (None,
                'Vive nas florestas e sobe por tronco e parede. Foge de quem chega andando.\n\n'
                'Agachado, ou com comida na mão, dá para chegar perto: frutas doces, sementes de abóbora ou maçã.\n\n'
                'Deixa às vezes uma pele de coelho ou sementes. O Curupira conta esquilo também.'),
    'pinguim': (None,
                'Fica em bando nas praias geladas, nos rios congelados e nos picos de gelo. Na terra é lento, na água é um dos mais rápidos.\n\n'
                'Deixa penas e, às vezes, o peixe que estava guardando.\n\nBacalhau ou salmão fazem com que ele siga você.'),
    'escorpiao': (None, 'Praga fraca do deserto e dos ermos, que sai à noite. A ferroada envenena por 3 segundos. De dia só ataca quem mexe com ele.\n\n'
                  'Costuma deixar olho de aranha e, de vez em quando, a carta que faz o eco da picareta ir mais longe.'),
    'ratazana': (None, 'Vive embaixo da terra, em bandos de até quatro. Morde pouco, mas pula em você e chama as outras. Foge de gato e de jaguatirica: leve um para a mina.\n\n'
                 'De vez em quando deixa a carta que faz o minério render em dobro.'),
    'enfeites': ('Vida miúda',
                 'Borboletas, vaga-lumes e libélulas aparecem sozinhos em volta de você. São só para ver: não dá para bater nem pegar.\n\n'
                 '§lBorboletas§r\nde dia, onde tem flor. Na selva, a maioria é azul.\n\n§lVaga-lumes§r\nde noite, no pântano e nas florestas.\n\n§lLibélulas§r\nde dia, em cima da água dos rios e do pântano.\n\n'
                 'Na chuva, todos se escondem. A opção Partículas do jogo diminui ou desliga.'),
    'passarinho': (None, 'Canta de dia nas florestas, nas planícies e nas cerejeiras. Tem quatro cores: sabiá, canário, cardeal e azulão.\n\n'
                   'Cisca no chão e pousa na copa das árvores. Se um se assusta, o bando inteiro levanta. Agachado, dá para chegar perto.'),
    'coruja': (None, 'Vive nas taigas e na floresta negra. Aparece de noite, voa em silêncio e vira a cabeça quase para trás.\n\nDe dia, dorme no galho. Se você passar em pé por perto, ela acorda e muda de árvore.'),
    'gaivota': (None, 'Plana em círculos sobre as praias e o mar, e descansa boiando. As malhadas de marrom são as mais novas.\n\nAvistou gaivota no mar aberto? Não quer dizer que tem terra: ela vai longe.'),
    'cogumelo': (None, 'Mora na floresta negra e no campo de cogumelos. No Nether, vive nas florestas carmesim e distorcida, com as pintas acesas. Anda gingando e às vezes dança sozinho.\n\nQuando alguém chega perto, ele se enterra e finge que é só um cogumelo. Espere quieto que ele volta.'),
    'tucano': (None, 'Pula de galho em galho nas selvas, com um bico quase do tamanho do corpo. Existe o de bico laranja e o de bico verde.\n\nVoa em rajadas curtas. Se um se assusta, os outros vão atrás.'),
    'mico': (None, 'Vive em bando nas selvas e sobe por tronco e parede. Senta para se coçar, entorta a cabeça e olha para tudo.\n\n'
             'Não foge de gente. Melancia, cacau ou maçã fazem com que ele siga você e crie família.'),
    'jararaca': (None, 'Fica enrolada no chão das selvas e sai à noite. Só dá o bote em quem passa a menos de 5 blocos em pé: agachado, dá para passar.\n\n'
                 'A mordida envenena por 4 segundos. Leite cura.'),
    'suricato': (None, 'Mora em família no deserto. Um fica em pé, de vigia, enquanto os outros cavam.\n\n'
                 'Quando vê um monstro, grita e o bando corre. Bom vizinho para quem acampa no deserto.\n\nOvo ou olho de aranha fazem com que ele siga você.'),
    'urubu': (None, 'Plana em círculos bem alto sobre os ermos de terracota, quase sem bater as asas, e desce para descansar.\n\nNão ataca ninguém. Existe o de cabeça preta e o de cabeça vermelha.'),
    'calango': (None, 'Toma sol no deserto e na terracota, levantando um pé de cada vez da areia quente. De vez em quando faz flexão, para mostrar de quem é o lugar.\n\n'
                'Foge de quem chega em pé. Agachado, ou com melancia ou olho de aranha na mão, dá para chegar perto.'),
    'tsuru': (None, 'Passeia de dia entre as cerejeiras, em pernas de vara. O novo ainda é pardo.\n\nFique longe e espere: de vez em quando ele abre as asas e dança no lugar.'),
    'caracol': (None, 'Anda devagar pelo campo de cogumelos, com três cogumelos crescendo no casco.\n\n'
                'Se você bater nele ou chegar correndo, ele some no casco, e só um quarto do golpe passa.\n\nDeixa cogumelo e, às vezes, uma bola de slime. Cogumelo faz com que ele siga você.'),
    'ourico': (None, 'Fareja o chão das florestas e das colinas de cascalho.\n\nAssustado, vira uma bola de espinhos. Quem bate de perto se espeta: 1 coração. Flecha não volta.\n\nFrutas doces ou maçã fazem com que ele siga você.'),
    'agua_viva': (None, 'Flutua nas águas mornas e quentes, abrindo e fechando. Os anéis brilham no escuro.\n\nNão persegue ninguém, mas encostar queima: meio coração e um pouco de veneno. Desvie. Às vezes deixa uma bola de slime.'),
    'arraia': (None, 'Plana rente à areia do fundo, nas águas mornas e quentes.\n\nSe você chegar perto, ela se afasta. Agachado, ela não liga. Deixa couro e, raramente, um fragmento de prismarinho.'),
    'cavalo_marinho': (None, 'Nada em pé, em grupos pequenos, nas águas mornas e quentes. Vem em laranja, rosa e verde.\n\nÉ frágil: tem 3 de vida. Melhor só olhar.'),
    'tubarao': (None, 'Ronda quase todos os oceanos, sempre sozinho.\n\n§lSó ataca quem está ferido.§r Com a vida cheia, dá para nadar do lado dele. Se ele vier, saia da água, suba no barco ou se cure: ele desiste.\n\n'
                'Se você bater nele, ele vai embora.'),
    'foca': (None, 'Descansa nas praias nevadas e no gelo dos mares congelados. Na terra vai aos solavancos, na água é rápida.\n\nSe curva feito banana e bate palma. Peixe faz com que ela siga você e crie família.'),
    'besouro_brasa': (None, 'Anda pelo deserto do Nether e pelos deltas de basalto. Não ataca ninguém e não se queima.\n\n'
                      'De vez em quando abre a casca, mostra a brasa da barriga e tenta voar. Nunca sai do chão.\n\nCarvão faz com que ele siga você e crie família.'),
    'verme_ossos': (None, 'Ronda o vale das almas. Anda depressa na areia que segura você, e morde: 1 coração e meio.\n\n'
                    'Lute em chão firme. Ele ergue a frente do corpo antes do bote: é a hora de sair.\n\nDeixa ossos e, às vezes, terra das almas.'),
    'mariposa': (None, 'Vive nas ilhas de fora do End. Pousada, abre e fecha as asas devagar, e os olhos delas brilham no escuro.\n\nVoa se você chegar em pé. Agachado, dá para ver de perto. Às vezes deixa uma linha.'),
    'materiais': ('Materiais',
                  'Os guerreiros de cada povo deixam o material dele, os moradores vendem e os baús das cidades guardam um pouco.\n\n'
                  'Goblins: Sucata Torta\nKobolds: Escama de Mina\nLizardfolk: Couro Escamado\nAnões: Lingote Rúnico\n'
                  'Elfos: Seda Élfica\nOrcs: Presa de Guerra\nMortos-vivos: Osso Maldito\nExilados: Lasca de Prisma\n\n'
                  'Com o material e itens comuns do mundo você faz as armaduras, as bússolas e as armas dos guerreiros. Todas as receitas aparecem no livro de receitas da bancada de trabalho.\n\n'
                  'Dá para fazer Sucata Torta em casa: 2 pepitas de ferro, 1 cobre e 1 cascalho.'),
    'ferramentas': ('Ferramentas dos povos',
                    'Quem chega a Amigo de um povo aprende a fazer a ferramenta dele. Sem aprender, a bancada não monta nada.\n\n'
                    '§lGoblins: Boneco de Sucata§r\nchocalha e os monstros esquecem de você. Se quebrarem, explode. Abóbora esculpida, pólvora, graveto e sucata.\n\n'
                    '§lKobolds: Picareta do Eco§r\nbotão direito e os minérios em volta brilham através da pedra. Bloco de ametista, gravetos e escama.\n\n'
                    '§lLizardfolk: Arpão de Corda§r\npuxa itens, bichos e amigos até você. Preso em algo grande, você é que vai. No barco, crave na margem. Ferro, laço, graveto e couro.\n\n'
                    '§lAnões: Marreta de Túnel§r\nabre 3x3 de uma vez, mais devagar que uma picareta. Agachado, quebra um só. Dois blocos de ferro, graveto e lingotes.'),
    'ferramentas_2': ('Mais ferramentas',
                      '§lElfos: Semente Trepadeira§r\nnuma parede vira escada. No chão, olhando para um buraco, vira ponte. Seca em 1 minuto. Trepadeira, sementes de trigo, farinha de osso e seda.\n\n'
                      '§lOrcs: Boleadeira§r\narremesse em bicho que foge e ele fica preso por 5 segundos. Cai no chão e dá para pegar de volta. Pedregulho, linha e presa.\n\n'
                      '§lExilados: Arpéu de Prisma§r\nsegure o botão direito: ele crava em qualquer bloco, puxa e deixa você pendurado. Solte para cair ou se lançar adiante. Ouro, gancho de armadilha, laço e lascas.\n\n'
                      '§lMortos-vivos: Pá do Coveiro§r\no coveiro das catacumbas não tem amigos, mas ensina a quem faz uma troca com ele. Areia das almas, graveto e ossos.'),
    'vintem': ('Dobrão',
               'A moeda dos povos do pacto: bronze batido a martelo, com um furo no meio para levar no barbante e oito marcas, uma por povo. Todos aceitam. Esmeralda, para eles, é só pedra bonita.\n\n'
               '§lComo ganhar§r\nmissões e contratos dos quadros, peles e bichos vivos, defender cidades, a Insígnia do rival e o que você vence em luta.\n\n'
               '§lQuem deixa§r\nmonstros do mundo, de vez em quando, um. Guerreiros e feras dos povos, mais. Alfas, Campeões, chefões e o Guardião sempre deixam uma boa quantia.\n\n'
               '§lO que não rende§r\nbicho manso, gerador de monstros e luta que não foi sua. Depois de uns 24 achados no mesmo dia, inimigo comum para de deixar.\n\n'
               '§lNas lojas§r\ncada morador compra a mesma coisa só 3 vezes por dia, e vende até 8.'),
    'contratar': ('Guerreiros pagos',
                  'No quadro de cada cidade, a aba Guerreiros mostra quem luta por Dobrões.\n\n'
                  '§lQuem contrata§r\nAmigo do povo: os comuns, na cidade, por 10. Aliado: os de elite, nas tavernas, por 20, com mais vida.\n\n'
                  '§lO contrato§r\ndura 1 hora de jogo. Sozinho, você tem até 2. Com mais gente no mundo, 1 por pessoa. Se ele cair, acabou, sem devolução.\n\n'
                  '§lNa luta§r\nele entra na arena com você e ataca quem você atacar. Os golpes dele fazem o Campeão ou o chefão virar para ele: aproveite para se curar. Só não enfrenta o Campeão do próprio povo.\n\n'
                  'Dê comida na mão dele para curar. De mão vazia, ele diz quanto falta. Cada um tem nome próprio, e uma etiqueta troca.'),
    'tavernas': ('Tavernas de mercenários',
                 'Os guerreiros de elite não esperam em cidade. Bebem em cinco tipos de taverna, espalhadas pelo mundo. Fale com qualquer um deles para contratar.\n\n'
                 '§lCaneca Rachada§r\norcs, goblins e um elfo.\n'
                 '§lBrasa do Brejo§r\nkobolds, lizardfolk e um elfo.\n'
                 '§lÚltima Estrela§r\nanões, exilados e um elfo.\n'
                 '§lPresa e Escama§r\norcs, lizardfolk e um anão.\n'
                 '§lBeco dos Sem-Bandeira§r\ngoblins, kobolds e um exilado.\n\n'
                 '§lComo achar§r\nno quadro da cidade, o guerreiro de elite mostra a taverna mais próxima do povo dele. Elas só nascem em terras que ninguém explorou ainda.\n\n'
                 'Lá dentro ninguém briga, e nem adianta tentar.'),
    'marco': ('Marco da Vila',
              'Um marco de pedra com duas flâmulas. Onde ele fica de pé, a vila é sua, até 48 blocos para cada lado.\n\n'
              '§lReceita§r\n1 estandarte de qualquer cor, 2 Dobrões, 1 tijolo de pedra talhado e 3 andesitos polidos.\n\n'
              '§lEm dupla§r\nchegue perto do Marco com quem joga com você e aperte Dividir. Os dois contratam, entregam materiais e fazem o construtor trabalhar.\n\n'
              '§lMudar de lugar§r\nsó o dono tira o Marco. Se já há construções, ele volta para perto delas. Agachado, você começa outra vila do zero.'),
    'construtor': ('O construtor',
                   'Quem é Aliado de um povo contrata o construtor dele, que ergue só as construções daquele povo. Toque no Marco, escolha o povo e a construção.\n\n'
                   '§lMão de obra§r\npequena 24 Dobrões, média 48, grande 96. Uma obra por vez.\n\n'
                   '§lEsquadro§r\né o nível dele, um por povo. No Marco você paga para melhorar.\nFerro: obras pequenas, 4 blocos por segundo.\nOuro, 30 Dobrões: também as médias, 8 por segundo.\nDiamante, mais 60: todas, 12 por segundo.\n\n'
                   '§lA obra§r\nele ergue bloco por bloco, com alguém da vila a até 64 blocos. Os baús chegam vazios.'),
    'terreno_obra': ('Lugar e entrada',
                     'Em "Ver no chão", a sombra da construção anda para onde você olha. Verde serve.\n\n'
                     '§lEntrada§r\na seta amarela mostra por onde se entra. Atacar gira para os outros lados.\n\n'
                     '§lTerreno plano§r\nse estiver vermelha com marcas, aperte usar: o lugar fica marcado e você nivela com os blocos que quiser. Azul é para tapar, vermelho é para tirar. Mato e árvore ficam por conta dele.\n\n'
                     '§lContratar§r\nplano o chão, agache e use. O chão que você fez com pedra, tábua ou outro bloco trabalhado fica como está. Terra e pedra natural dão lugar ao piso da casa.\n\n'
                     '§lMudar de ideia§r\nagachar e atacar desiste. Se já marcou, toque no Marco.'),
    'materiais_obra': ('Materiais da obra',
                       'Depois de escolher o lugar, abra o Marco e aperte Entregar. Vale o que está com você e o que estiver em baús encostados no Marco.\n\n'
                       '§lMadeira§r\nqualquer tábua vale 1, qualquer tronco vale 4.\n'
                       '§lPedra§r\npedregulho, pedra, ardósia, tijolo de pedra, arenito.\n'
                       '§lBarro§r\nargila, lama, tijolos ou terracota, em bloco.\n'
                       '§lLã ou feno§r\nqualquer lã ou fardo de feno.\n'
                       '§lVidro§r\nqualquer bloco de vidro.\n'
                       '§lMetal§r\nlingote de ferro ou de cobre.\n\n'
                       'Terra, planta e enfeite ficam por conta dele. Antes de completar, Cancelar devolve tudo, até a mão de obra.'),
    'moradores': ('Moradores',
                  'Com reputação 100 com um povo, alguém dele aceita viver na sua vila. Abra o Marco e aperte Moradores.\n\n'
                  '§lUma casa para cada§r\nserve qualquer construção marcada como Casa, já pronta, de qualquer povo. Cada morador tem nome próprio e pede 30 Dobrões. Povos inimigos aceitam ser vizinhos.\n\n'
                  '§lA loja§r\nele vende e compra como na cidade dele, com preço de Aliado. Se a sua reputação cair abaixo de 70, a loja fecha para você até recuperar. Agachado, dá para levar presente.\n\n'
                  '§lCuidado§r\nde noite ele volta para casa, e nela se cura. Se morrer, a casa fica vazia e é preciso pagar outro. Cerque e ilumine a vila.'),
    'charadas': ('Pá e charadas',
                 'Use a Pá do Coveiro olhando para o ar: uma linha de fogo azul aponta para onde você morreu, com a distância e a altura.\n\n'
                 '§lMapa-Charada§r\nos guerreiros mortos-vivos às vezes carregam um, e o coveiro vende por 10 dobrões. Em vez de um X, ele tem três versos: como é o lugar, para que lado fica e quantos passos dar a partir de onde você abriu o mapa.\n\n'
                 'Leve o mapa junto. Chegando perto, ele começa a brilhar e almas sobem da terra mexida.\n\n'
                 'Só a Pá do Coveiro abre a cova. Dentro há diamantes, material dos povos e outras coisas. De vez em quando, também o dono.'),
    'conjuntos': ('Armaduras',
                  'Cada povo tem as quatro peças. Todas partem de uma peça comum: couro para os goblins; ferro para kobolds, lizardfolk e anões; diamante para os demais.\n\n'
                  '§lBônus das quatro§r\n'
                  'Goblin: agachado, anda rápido e quase não é notado\nKobold: enxerga no escuro debaixo da terra\nLizardfolk: respira e nada melhor na água\nAnão: quase não é empurrado\n'
                  'Elfo: flechas 25% mais fortes\nOrc: 35% mais dano com menos da metade da vida\nMortos: recupera 2 corações ao matar\nExilado: com pouca vida, um escudo de luz de 4 corações, uma vez por minuto'),
    'bussolas': ('As bússolas',
                 'Cada povo tem a sua. Segure e use o botão direito: ela acha a cidade mais próxima daquele povo, diz o nome e a distância, e a agulha passa a apontar para lá.\n\n'
                 'Receita: uma bússola comum no meio, 2 materiais do povo e 2 redstones em volta.\n\n'
                 'Os moradores também vendem a bússola do povo seguinte da jornada. Goblins vendem a dos kobolds, kobolds a dos lizardfolk, e assim por diante.\n\n'
                 'Para achar os primeiros goblins, faça Sucata Torta em casa e monte a bússola deles.\n\n'
                 'Quando quiser procurar outra cidade, use de novo em outro lugar.'),
    'portal': ('O portal adormecido',
               '§lMontagem§r\nEm pé, 10 blocos, sem os cantos. Cada Campeão deixa a Pedra Rúnica do seu povo. Embaixo vão a Pedra do Juramento e a Pedra do Pranto, feitas na bancada. Bloco de netherita e obsidiana chorona, o jeito antigo, ainda servem.\n\n'
               '§lAcender§r\nUse qualquer Emblema na moldura pronta. Ele não é gasto. Se faltar algo, a mensagem diz quantos blocos estão no lugar.\n\n'
               'A ordem é a do desenho. Vale também espelhada.'),
    'minerar': ('Minerar melhor',
                'Falta minério? Ninguém precisa cavar às cegas.\n\n'
                '§lAchar§r\nA Picareta do Eco, dos kobolds, mostra os minérios através da pedra. No Nether, por volta da altura 15, ela avisa quantos detritos ancestrais ouviu e a que distância. Cada um rende sucata de netherita.\n\n'
                '§lRender mais§r\nA Carta da Ratazana, em armaduras e escudo, dá chance de o minério sair em dobro. A Carta do Escorpião faz o eco ir mais longe. Várias peças somam.\n\n'
                'Kobolds vendem a primeira e anões, a segunda. Os dois bichos também deixam as suas.\n\n'
                'Minério que alguém pôs de volta não rende em dobro.'),
    'forja': ('Forja dos Povos',
              'Receita: 3 ferros em cima; cobre, bigorna e cobre no meio; 3 ardósias profundas embaixo.\n\n'
              'Coloque uma arma, armadura ou escudo dos povos e os minérios que ela pede. A melhoria nunca falha, e o item guarda as cartas e os encantamentos.\n\n'
              '§lNível 2§r\n5 ferros e 5 carvões\n+10% de dano ou +0,5 de armadura\n\n'
              '§lNível 3§r\n5 ouros e 10 redstones\n+20% ou +1\n\n'
              '§lNível 4§r\n5 diamantes e 10 lápis-lazúlis\n+35% ou +1,5\n\n'
              '§lNível 5§r\n1 netherita e 5 diamantes\n+50% ou +2\n\n'
              'Nos arcos, o dano vai para as flechas. O escudo ganha durabilidade: 25% por nível.'),
    'arena': ('A arena',
              'O portal leva a uma ilha no vazio, com cinco portões lacrados em volta de uma praça. Cada selo guarda um deus esquecido, e só responde a quem venceu o anterior.\n\n'
              '§lAcordar um chefão§r\nEncoste um Emblema no selo. Ele não é gasto, e você pode lutar de novo quando quiser. Só um chefão fica de pé por vez.\n\n'
              'A vitória vale para todos que estiverem na luta.\n\n'
              'Nada se quebra nem se constrói ali. Quem cai da ilha volta ao centro, machucado. O portal ao sul leva de volta ao lugar de onde você veio.'),

    'goblin': (None, 'Pequenos, barulhentos e donos de um faro incrível para o lixo dos outros. Um goblin nunca joga nada fora: troca, remenda ou transforma em armadilha.\n\n'
               'Compram carne podre e vendem flechas e couro.'),
    'goblin_saqueador': (None, 'Vive de passar a mão no que não é dele. Ataca rápido, com adagas serrilhadas, e some no mato.\n\nMantenha distância e use o escudo: ele tem pouca vida.'),
    'goblin_arqueiro': (None, 'Passa horas imóvel entre as folhas. O arco é torto, a mira não.\n\nFaça zigue-zague e chegue perto: de perto ele fica perdido.'),
    'goblin_xama': (None, 'Conversa com ossos e jura que eles respondem. Lança poções de veneno e sabe prender espíritos de criaturas, de onde vem o poder do Rapto.\n\nLeite cura o veneno.'),
    'goblin_bruto': (None, 'O maior da ninhada, vestido de sucata. É lento, mas a clava dele abre portões.\n\nAtaque e recue: ele demora para acertar.'),
    'javali': (None, 'O Presa-de-Ferro destrói hortas e tocas goblins desde sempre. Abaixa a cabeça e investe em linha reta.\n\nSaia da frente na hora da investida e ataque pelo lado.'),
    'campeao_goblin': (None, 'O chefe não foi eleito: sobreviveu a todos os outros. Usa golpe sísmico, que atinge tudo em volta, e entra em fúria com metade da vida.\n\n'
                       'Afaste-se quando ele erguer a arma. Deixa o Emblema Goblin, que libera as receitas kobold.'),

    'kobold': (None, 'Mineiros que juram descender de dragões. Moram em túneis iluminados por cristais e conhecem cada veio da montanha.\n\n'
               'Compram carvão e vendem ametista e cobre.'),
    'kobold_lanceiro': (None, 'Guarda a entrada das minas em formação cerrada. A lança de cobre alcança mais longe que uma espada.\n\nEntre no alcance dele depois da estocada.'),
    'kobold_sapador': (None, 'Mistura explosivos melhor do que explica como faz. Arremessa frascos que ferem quem estiver em volta.\n\nLute em espaço aberto e fique em movimento.'),
    'kobold_xama': (None, 'Ouve o canto dos cristais e tira deles a fraqueza que joga nos inimigos.\n\nDerrube primeiro: com fraqueza, seus golpes quase não ferem.'),
    'kobold_batedor': (None, 'O mais veloz da tribo. Quando ele corre, a mina inteira já sabe que você chegou.\n\nTem a menor vida entre os guerreiros. Um golpe certeiro resolve.'),
    'aranha_cristal': (None, 'Tece nos túneis e cobre o corpo com lascas de cristal. A mordida envenena e, ao morrer, ela estilhaça.\n\nAcabe com ela de longe ou recue no último golpe.'),
    'campeao_kobold': (None, 'Carrega nas costas o nome de todos os que cavaram antes dele. Usa golpe sísmico e entra em fúria com metade da vida.\n\n'
                       'Lute longe das paredes. Deixa o Emblema Kobold, que libera as receitas lizardfolk.'),

    'lizardfolk': (None, 'O povo do pântano fala pouco e observa muito. Mede o tempo pelas cheias e nunca esquece um favor.\n\n'
                   'Compram bacalhau e vendem bolas de slime e vitórias-régias.'),
    'lizardfolk_lanceiro': (None, 'Pesca, caça e guerreia com a mesma lança. A ponta procura a falha da armadura.\n\nNão confie só na defesa: esquive.'),
    'lizardfolk_cacador': (None, 'Segue a presa por dias sem quebrar um galho. Atira dardos com a zarabatana.\n\nUse árvores como cobertura.'),
    'lizardfolk_xama': (None, 'Guarda os espíritos do pântano no cajado-totem. O que ele tira dos feridos, devolve aos seus.\n\nLança veneno. Mantenha leite por perto.'),
    'lizardfolk_escudeiro': (None, 'Carrega o casco de uma tartaruga ancestral. É o guerreiro mais resistente do pântano.\n\nTenha paciência ou use uma arma que perfura armadura.'),
    'crocodilo': (None, 'Um tronco boiando no pântano nem sempre é um tronco. Vive na água e na terra, e a mordida prende a vítima.\n\nLute em terra firme.'),
    'campeao_lizardfolk': (None, 'Diz a lenda que nunca deu um passo para trás. Usa golpe sísmico e entra em fúria com metade da vida.\n\n'
                           'Não lute dentro da água. Deixa o Emblema Lizardfolk, que libera as receitas anãs.'),

    'anao': (None, 'Para um anão, toda pedra tem nome e toda dívida tem prazo. Suas forjas não se apagam há gerações.\n\n'
             'Compram ferro e vendem ouro e diamante.'),
    'anao_guerreiro': (None, 'Machado em punho e muita armadura. Não corre porque não precisa.\n\nUse a velocidade: ele é lento para virar.'),
    'anao_besteiro': (None, 'Do alto da muralha, escolhe o alvo e o ponto fraco. O virote procura a junta da armadura.\n\nQuebre a linha de visão antes de subir.'),
    'anao_ferreiro': (None, 'Faz armaduras com espinhos porque acha que bater em anão deve doer. Luta com o martelo da forja.\n\nRespeite o alcance do martelo.'),
    'anao_guarda': (None, 'Vigia os portões e decora o rosto de quem passa. O martelo de guerra é a arma mais pesada dos povos.\n\nNunca enfrente dois ao mesmo tempo.'),
    'troll': (None, 'Dorme em cavernas e acorda com fome. No escuro, as feridas dele se fecham sozinhas. Bate no chão e derruba quem está perto.\n\nLute de dia: o sol o enfraquece.'),
    'campeao_anao': (None, 'O Senhor da Forja veste a própria obra: é o Campeão com mais armadura. Usa golpe sísmico e entra em fúria com metade da vida.\n\n'
                     'Leve perfuração. Deixa o Emblema Anão, que libera as receitas élficas.'),

    'elfo': (None, 'Plantaram a floresta em que moram e ainda chamam as árvores mais velhas pelo nome. São educados até a primeira flecha.\n\n'
             'Compram bagas doces e vendem flechas e penas.'),
    'elfo_arqueiro': (None, 'Treina acertando folhas que caem. O arco élfico que carrega é cobiçado: na mão do jogador, a flecha atravessa vários inimigos.\n\nCorte a linha de visão e chegue perto.'),
    'elfo_duelista': (None, 'Duas adagas e nenhuma paciência. Golpeia mais rápido do que os olhos acompanham.\n\nBloqueie a primeira sequência e responda.'),
    'elfo_guardiao': (None, 'Jurou proteger a floresta e fez disso a vida inteira. Equilibra defesa, força e fôlego.\n\nAtaque de longe antes do duelo.'),
    'elfo_mago': (None, 'Estuda a magia que faz a floresta se curar. Lança poções que deixam o alvo lento.\n\nDerrube antes dos arqueiros: lento, você vira alvo.'),
    'ent': (None, 'Já foi guardião da floresta. A corrupção trocou a memória dele por raiva. Suas raízes prendem os pés de quem chega perto.\n\nTeme o fogo, que causa o dobro de dano.'),
    'campeao_elfo': (None, 'O mais antigo dos Campeões estava presente quando o pacto foi quebrado. Usa golpe sísmico e entra em fúria com metade da vida.\n\n'
                     'É o Campeão com mais vida. Deixa o Emblema Élfico, o último dos cinco.'),

    'orc': (None, 'Não assinaram o pacto porque ninguém os chamou. Vivem em tendas, mudam com as manadas e resolvem brigas na arena, na frente de todos.\n\n'
            'Compram carne de porco e vendem couro, osso e quartzo.'),
    'orc_guerreiro': (None, 'Forja a própria couraça e se orgulha de cada amassado. É a linha de frente do acampamento.\n\nBata depois do golpe dele: o machado é lento para voltar.'),
    'orc_berserker': (None, 'Tirou a armadura porque ela atrapalhava. Pinta o corpo de vermelho para ninguém ver se está ferido.\n\nTem a arma mais pesada de todos, mas quase nenhuma defesa.'),
    'orc_cacador': (None, 'Veste a pele do primeiro javali que venceu. Segue rastros por dias e acerta em movimento, montado ou a pé.\n\nUse o relevo como cobertura.'),
    'orc_xama': (None, 'Diz que o trovão fala com ele, e ninguém discute. Arremessa frascos que ferem na hora.\n\nA magia ignora a armadura. A carta dele protege contra ela.'),
    'javali_guerra': (None, 'Criado desde filhote no acampamento. Leva um orc nas costas e investe contra quem o montador atacar.\n\n'
                      'Patrulhas de 3 ou 4 percorrem a savana e as badlands. Elas caçam monstros e só enfrentam quem as ataca. Sozinho, o javali é manso até ser ferido.\n\n'
                      'Sem montador, pode ser seu: ofereça cenoura, batata ou beterraba. Com você na sela, a tecla de pulo faz a investida, que atropela quem estiver na frente.'),
    'campeao_orc': (None, 'O Quebra-Crânios nunca perdeu um duelo e espera o próximo no meio da arena. É o Campeão que bate mais forte. Usa golpe sísmico e entra em fúria com metade da vida.\n\n'
                    'Lute dentro da roda e olho nos machados. Deixa o Emblema Orc, a primeira marca de fora do pacto.'),

    'morto': (None, 'Um rei que não aceitou morrer levou a corte inteira com ele. Quase todos atacam sem conversa. Os coveiros são a exceção: ainda fazem negócio, lá embaixo.\n\n'
              'Compram carne podre e vendem farinha de osso, areia das almas e frascos de experiência.'),
    'morto_cavaleiro': (None, 'Foi enterrado de armadura e se levantou com ela. Ainda guarda o rei que o enterrou vivo.\n\nÉ o mais lento da cripta: bata e saia do alcance da espada.'),
    'morto_carnical': (None, 'Corre curvado e fareja quem ainda respira. Costuma vir em bando.\n\nTem pouca vida e nenhuma armadura. Fique de costas para uma parede.'),
    'morto_arqueiro': (None, 'Perdeu os olhos e a mira melhorou. O arco é feito das costelas de alguém.\n\nUse as curvas dos túneis: sem ver você, ele não atira.'),
    'morto_necromante': (None, 'A cada poucos segundos ergue o cajado e puxa um Carniçal do chão. O erguido não deixa nada ao cair.\n\nDerrube primeiro. Poções de dano curam mortos-vivos.'),
    'campeao_morto': (None, 'O Rei da Cripta guarda o trono no segundo andar das catacumbas. Ele não precisa ser provocado: ataca quem entrar na sala. Usa golpe sísmico e entra em fúria com metade da vida.\n\n'
                      'As colunas do salão protegem das flechas da guarda. Deixa o Emblema dos Mortos, a segunda marca de fora do pacto.'),

    'exilado': (None, 'Fugiram de um mundo que não existe mais. A nave de cristal deles atravessou o portal antes de ele ser desfeito e caiu na neve.\n\n'
                'São poucos, educados e muito fortes. Compram ametista e vendem pó de glowstone, bastões do End e pérolas do End.'),
    'exilado_vindicante': (None, 'O guerreiro mais resistente de todos os povos. O martelo tem um pedaço do motor na ponta e quebra pedra como se fosse pão.\n\nNão troque golpes com ele: bata e recue.'),
    'exilado_sentinela': (None, 'Vigia o casco dia e noite, com escudo de luz e uma lança que chega antes do inimigo.\n\nPasse da ponta da lança e lute colado nela.'),
    'exilado_cacador': (None, 'Guarda um troféu de cada mundo que visitou e procura o deste. Atira flechas de prisma.\n\nA carta dele ajuda a conseguir outras cartas.'),
    'exilado_curandeiro': (None, 'A cada poucos segundos ergue o cajado e fecha as feridas de todos os exilados por perto.\n\nEnquanto ele estiver de pé, a luta não acaba. Derrube primeiro.'),
    'campeao_exilado': (None, 'O Comandante pousou a nave quebrada e salvou quem estava dentro. Desde então não sai da ponte. É o Campeão com mais vida. Usa golpe sísmico e entra em fúria com metade dela.\n\n'
                        'Afaste-o dos curandeiros. Deixa o Emblema dos Exilados, a última marca da moldura.'),

    'pudge': (None, 'Foi o deus dos goblins, que nunca passavam fome perto dele. Preso do outro lado, a comida acabou. Ele não parou de trabalhar.\n\n'
              '§lGancho§r\nGira a corrente antes de lançar. Ande para o lado, levante o escudo ou fique atrás de um pilar.\n\n'
              '§lNuvem§r\nDe perto, solta um gás que envenena e deixa lento. Recue até passar. Leite ajuda.\n\n'
              '§lFúria§r\nCom metade da vida fica rápido e morde quem o gancho trouxer, recuperando vida. Bata nele para se soltar.\n\n'
              'Deixa sempre a carta dele e 2 ou 3 Elos Malditos, que forjam o Cutelo e o Gancho do Açougueiro.'),
    'axe': (None, 'Foi o deus dos orcs e nunca recusou um desafio. Alguém disse a ele que atrás do portão estavam os piores inimigos dos dois mundos. Ele entrou correndo.\n\n'
            '§lProvocação§r\nErgue os braços e grita. Quem estiver perto e à vista é arrastado até ele por 3 segundos. Afaste-se antes do grito ou use um pilar.\n\n'
            '§lGiro§r\nA cada 4 golpes que leva de perto, gira o machado. Quando soltar faíscas, falta um: recue. Flechas não contam.\n\n'
            '§lExecução§r\nSe você tiver menos de 30% da vida, ele salta para acabar com a luta. Saia de baixo, cure-se ou levante o escudo.\n\n'
            '§lFúria§r\nCom metade da vida corre mais, grita mais vezes e gira a cada 3 golpes.\n\n'
            'Deixa sempre a carta dele e 2 ou 3 Lascas Rubras, que forjam o Machado do Redemoinho e a Machadinha do Provocador.'),
    'mirana': (None, 'Foi a deusa dos elfos e guardava as estradas à noite. Quando o portal se partiu, ela estava do lado errado, e as estrelas de lá não são as dela.\n\n'
               '§lRonda§r\nCavalga em volta de você, atirando. Use os pilares e leve um arco.\n\n'
               '§lSalto§r\nSe alguém encosta, o felino se abaixa e salta para o outro lado da praça. Depois do salto ele cansa: corra atrás e bata.\n\n'
               '§lFlecha da lua§r\nEla para e mira. Quando a linha acender no ar, saia dela. Atordoa, e quanto mais longe você estiver, mais dói. O escudo segura.\n\n'
               '§lFúria§r\nCom metade da vida atira 3 flechas em leque e salta mais vezes.\n\n'
               'Deixa sempre a carta dela e 2 ou 3 Fragmentos Lunares, que forjam o Arco da Lua e a Lança do Luar.'),
    'lone_druid': (None, 'Foi o deus dos anões e ensinou a eles que montanha também é bicho. Preso longe de casa, sobraram ele, o urso e a raiva.\n\n'
                   '§lUrso§r\nLuta ao lado dele e investe em linha reta depois de rugir. Derrube o urso: o druida sente a dor, perde vida e fica parado por 3 segundos. Depois de um tempo ele chama outro.\n\n'
                   '§lRaízes§r\nErgue os braços e o chão racha embaixo de você. Saia do círculo em 1 segundo ou fica preso.\n\n'
                   '§lForma de urso§r\nCom metade da vida ele mesmo vira urso, maior e mais rápido. Não chama mais ninguém, mas o urso que estiver de pé continua lutando.\n\n'
                   'Deixa sempre a carta dele e 2 ou 3 Garras Ancestrais, que forjam o Cajado do Urso e as Garras do Urso.'),
    'lich': (None, 'Foi o deus dos mortos-vivos, e os povos juram que foi ele quem fechou o portal. Ele nunca respondeu. Diz que só fala com quem conseguir vencê-lo.\n\n'
             '§lChão gelado§r\nUm anel branco aparece embaixo de você. Saia antes de ele fechar ou fica preso. O gelo continua liso por 8 segundos.\n\n'
             '§lEsfera§r\nPersegue e ricocheteia de jogador em jogador, cada vez mais rápida. Bata nela ou acerte uma flecha para mandá-la de volta: é o que mais dói nele. Pilares também a quebram.\n\n'
             '§lNova§r\nNão fique colado nele: o gelo estoura e empurra.\n\n'
             '§lFúria§r\nCom metade da vida congela também o chão em volta dele, e a esfera ricocheteia mais.\n\n'
             'Deixa sempre a carta dele e 2 ou 3 Corações Gélidos, que forjam o Cajado do Inverno e a Foice da Geada. Deixa também o Testemunho do Lich.'),

    'testemunho': ('O Testemunho do Lich',
                   '"Eu não fechei portal nenhum. Eu estava do lado de cá quando ele quebrou, como os outros.\n\n'
                   'Havia um mago que os povos nunca escolheram para nada. Ele sabia dez magias e queria um templo só dele. Chamou cada um de nós para atravessar, com uma mentira diferente. Depois partiu a moldura.\n\n'
                   'Achou que, sem deuses, os povos iriam até ele. Eles escolheram Campeões. Então ele se sentou para esperar que se matassem.\n\n'
                   'Vocês o chamam de Invoker. Ele ainda está no mundo de vocês e não resiste a uma plateia: junte os oito Emblemas em um altar, a céu aberto, leia isto em voz alta e ele virá."'),
    'altar': ('O Altar dos Povos',
              'Receita: ouro, bloco de ametista e ouro em cima; netherita no meio; ardósia polida em volta e embaixo.\n\n'
              '§lChamar§r\nPonha o altar no mundo normal, a céu aberto. Com o Testemunho do Lich na mão e os 8 Emblemas na mochila, clique nele com o botão direito. Nada é gasto, e você pode chamar de novo depois.\n\n'
              '§lOnde§r\nEscolha um campo plano e longe de casa. As magias dele não quebram blocos, mas a luta se espalha por uns 40 blocos. Pedras e árvores servem de abrigo.\n\n'
              'Se todos forem embora, ele também vai. É só chamar de novo.'),
    'invocador': (None, 'Quebrou o portal, prendeu os deuses e deixou os povos brigarem. Só queria ser o escolhido.\n\n'
                  '§lAs orbes§r\nTrês orbes giram em volta dele. Antes de cada magia elas trocam de cor e sobem. Azul é Quas, o gelo. Roxo é Wex, a tempestade. Laranja é Exort, o fogo. A combinação diz o que vem: veja a página As dez magias.\n\n'
                  '§lFase 1§r\nUsa só as magias de uma cor, uma por vez.\n\n'
                  '§lFase 2§r\nCom 60% da vida, usa as dez. Se o Tornado pegar você, o Meteoro vem logo atrás: corra ao cair.\n\n'
                  '§lFase 3§r\nCom 25%, solta duas magias seguidas, e o Raio Solar cai em todos ao mesmo tempo.\n\n'
                  'Ele foge de perto. Leve um arco e guarde o fôlego para depois das magias.\n\n'
                  'Deixa sempre a carta dele e as três orbes, que forjam o Cajado das Três Orbes.'),
    'magias': ('As dez magias',
               '§l3 azuis: Estalo Gélido§r\nPor 5 segundos, cada golpe trava você. Fuja.\n\n'
               '§l2 azuis, 1 roxa: Andar Fantasma§r\nSome. Siga a neve no chão e bata.\n\n'
               '§l2 azuis, 1 laranja: Muralha de Gelo§r\nDê a volta.\n\n'
               '§l3 roxas: Pulso§r\nSaia do círculo. Tira a comida e os efeitos bons.\n\n'
               '§l2 roxas, 1 azul: Tornado§r\nAnda reto. Vá para o lado.\n\n'
               '§l2 roxas, 1 laranja: Prontidão§r\nEle fica rápido. Use o escudo.\n\n'
               '§l3 laranjas: Raio Solar§r\nSaia do círculo em 1 segundo.\n\n'
               '§l2 laranjas, 1 azul: Espíritos§r\nDois blazes pequenos. Derrube logo.\n\n'
               '§l2 laranjas, 1 roxa: Meteoro§r\nCai e rola para a frente. Vá para o lado.\n\n'
               '§lUma de cada: Explosão§r\nOnda que empurra e enfraquece. Fique atrás de um bloco.'),

    'jakiro': (None, 'No Fim, onde o jogo guardava um dragão, moram dois no mesmo corpo. Uma cabeça nasceu do fogo e a outra do gelo, e as duas discordam de tudo, menos de você.\n\nFoi deus de dois povos: a cabeça de fogo cuidava dos kobolds e a de gelo, dos lizardfolk. No dia em que os deuses sumiram, ele caiu aqui sozinho, e sozinho enfraqueceu.\n\n§lQuando ir§r\nDepois dos oito Campeões e antes da arena: os deuses de lá são bem mais fortes. Não é obrigatório para abrir o portal, mas ele sabe onde estão os outros.\n\n'
               'O caminho até ele é o de sempre: olhos do End, a fortaleza e o portal. Os cristais das torres o curam: quebre-os primeiro.\n\n'
               '§lSopro§r\nPousado, sopra uma cabeça de cada vez. O fogo deixa você em chamas. O gelo prende os pés e congela. Saia da nuvem.\n\n'
               '§lBolas§r\nVoando, cospe magma ou gelo. A nuvem que fica no chão tem o mesmo elemento da bola.\n\n'
               '§lOnde bater§r\nQualquer uma das cabeças vale o dano inteiro. No corpo, vale um quarto.\n\n'
               'Frascos vazios ainda recolhem o sopro. Deixa a experiência, o ovo e a passagem de sempre, e também a carta dele, ao lado da fonte.'),

    'montarias': ('Domar e criar', 'Ofereça a comida favorita até aparecerem corações. Uma em cada três costuma bastar.\n\n'
                  'Depois, ponha uma sela. Ela também pode ser feita: 5 couros, 1 linha e 2 cobres. Agachado, você abre a bagagem do animal. A mesma comida cura.\n\n'
                  'Dois animais domados, adultos e com a vida cheia, alimentados, têm um filhote. Ele herda a cor de um dos pais e fica perto da média deles em vida, velocidade e pulo, com sorte um pouco melhor. '
                  'Cruze os melhores e a família melhora, até o limite da espécie.\n\nSegure a tecla de pulo e solte para usar a habilidade.'),
    'lobo_gigante': (None, 'Vive em matilha nas taigas e na floresta escura. Os goblins dividem a comida com ele, e é a única coisa que dividem.\n\n'
                     'Doma com carne crua de boi, porco, ovelha, galinha ou coelho. É o mais rápido em distância curta: a tecla de pulo dá uma arrancada. Mexeu com um, a matilha inteira vem.'),
    'cervo_real': (None, 'Os elfos dizem que ele escolhe o cavaleiro. O dourado é o mais orgulhoso de todos.\n\n'
                   'Vive em florestas claras e prados. Doma com maçã ou frutinhas. Pula muros altos e cai do próprio salto sem se machucar. Foge de briga.'),
    'corcel_ossudo': (None, 'Puxou a carruagem do Rei da Cripta e nunca recebeu ordem de parar.\n\n'
                      'Está nas catacumbas, no ossário e no poço das almas. Doma com osso. Não cansa, anda no fundo da água e não tem filhotes. Poções de cura o machucam.'),
    'crocodilo_gigante': (None, 'Primo enorme do crocodilo do pântano, e bem mais calmo. Os lizardfolk atravessam o mangue em cima dele.\n\n'
                          'Vive em pântanos e mangues. Doma com peixe cru. Lento na terra, é o mais rápido na água. Fica na superfície; olhe para baixo para mergulhar. A tecla de pulo dá um bote que morde quem estiver na frente.'),
    'dragonete': (None, 'Os kobolds juram que descendem de dragões. O dragonete nunca confirmou.\n\n'
                  '§lO ovo§r\nÉ raro. Às vezes está com o Campeão kobold e, muito de vez em quando, com uma Aranha de Cristal. Use o ovo em cima de um bloco de magma: o filhote já nasce seu. Carne assada o faz crescer mais depressa.\n\n'
                  '§lVoar§r\nA tecla de pulo levanta voo. Ele vai para onde você olha. O fôlego dura uns 25 segundos e volta no chão, no mesmo tempo. Sem fôlego, ele desce planando, e ninguém se machuca na queda.\n\n'
                  '§lFamília§r\nUm casal alimentado deixa um ovo, que já guarda o que o filhote herdou.'),

    'cartas': ('Como conseguir',
               'Toda criatura dos povos pode deixar a sua carta ao ser derrotada. É raro, e quanto maior o nível, mais raro.\n\n'
               'Níveis: Comum, Média, Rara e Lendária.\n\nSegure a carta e clique com o botão direito para vê-la de perto.'),
    'encaixes': ('Encaixes',
                 'A raridade da arma ou da peça diz quantas cartas cabem:\n\nComum: nenhuma\nRara: 1\nÉpica: 2\nLendária: 3\n\n'
                 'O que você fabrica sai comum. As melhores são carregadas por guerreiros e, principalmente, Campeões.\n\n'
                 'Para encaixar, segure a carta no inventário e clique com o botão direito no item.\n\n'
                 'Duas cartas do mesmo atributo não ficam no mesmo item. Uma de nível maior toma o lugar da antiga, que volta para você. '
                 'Em peças diferentes, os efeitos somam.'),
    'colecionador': ('O Colecionador',
                     'Valdrik junta cartas e raridades numa casa perdida, longe das cidades. É só com ele que se mexe em cartas: clique nele com o botão direito.\n\n'
                     'Do lado esquerdo, 3 cartas iguais viram 1 do nível seguinte.\n\n'
                     'Do lado direito, coloque uma arma ou peça e pegue de volta a última carta encaixada. Nada se perde.\n\n'
                     '§lComo achar§r\nA Bússola do Colecionador leva até a casa mais próxima: bússola no centro, ouro dos lados, ametista em cima e embaixo, papel nos cantos.\n\n'
                     'As Bancadas de Cartas antigas são só enfeite. Uma delas, na mesa de trabalho, vira a bússola.'),
    'atributos_arma': ('Atributos de arma', None),
    'atributos_peca': ('Atributos de armadura', None),
    'cartas_campeao': ('Cartas de Campeão',
                       'Só os Campeões deixam estas cartas, e elas não podem ser fundidas. Encaixam em armas.\n\n'
                       'Goblin: +25% de dano pelas costas\nKobold: 10% de chance de atordoar\nLizardfolk: 20% de chance de envenenar\n'
                       'Anão: fura parte da armadura\nElfo: 15% de chance de curar meio coração\nOrc: até +30% de dano ao perder vida\nMorto-vivo: cura 1 coração por inimigo derrotado\nExilado: -25% de dano recebido com pouca vida'),
    'cartas_boss': ('Cartas de Chefão',
                    'Cada chefão da arena deixa sempre a sua carta. Não podem ser fundidas e encaixam em armas.\n\n'
                    'Pudge: 20% de chance de puxar o alvo e deixá-lo lento. Combina bem com arcos.\n\nAxe: derruba na hora quem está com menos de 15% da vida. Não vale para jogadores nem chefões.\n\nMirana: a mais de 15 blocos, 25% de chance de atordoar por 2 segundos. Não vale para chefões.\n\nLone Druid: 8% de chance por golpe de chamar um urso que luta com você por 15 segundos.\n\nLich: cada golpe deixa lentos o alvo e os monstros colados nele.\n\nJakiro: cada golpe queima por 4 segundos ou gela e deixa lento, metade das vezes cada um.\n\nInvoker: 15% de chance por golpe de soltar um elemento: o gelo prende, a tempestade joga para o alto e o fogo queima.'),
}
DESCRICAO = {
    'DANO': 'mais dano por golpe ou flecha', 'PERFURACAO': 'ignora parte da armadura', 'VELOCIDADE_ATAQUE': 'golpes mais rápidos, só corpo a corpo',
    'CRITICO': 'chance de causar 50% a mais', 'ROUBO_VIDA': 'cura parte do dano', 'PILHAGEM': 'chance de saque maior',
    'RAPTO': 'chance de cair o ovo da criatura', 'ARMADURA': 'mais armadura', 'VELOCIDADE': 'anda mais rápido',
    'VIDA': 'mais vida (2 = 1 coração)', 'REGENERACAO': 'vida por minuto fora de combate',
    'ESPINHOS': 'devolve parte do dano', 'RESPIRACAO': 'segundos a mais de fôlego',
    'DANO_CRITICO': 'o crítico fere mais', 'ARQUEIRO': 'flechas mais rápidas e fortes, só arcos e bestas',
    'FIRMEZA': 'menos empurrão', 'PROTECAO_MAGIA': 'menos dano de magia e fogo',
    'CACADOR': 'mais dano em mortos-vivos', 'SABEDORIA': 'mais experiência', 'PROTECAO_FLECHAS': 'menos dano de flechas', 'QUEDA_LEVE': 'menos dano de queda',
    'ALCANCE': 'golpe alcança mais longe, em blocos', 'COLECIONADOR': 'mais chance de cair carta', 'MINERACAO': 'quebra blocos mais rápido',
    'VEIO': 'chance de o minério render em dobro', 'FARO': 'a Picareta do Eco alcança mais longe, em blocos',
}
NOMES = {'DANO': 'Dano', 'PERFURACAO': 'Perfuração', 'VELOCIDADE_ATAQUE': 'Velocidade de ataque', 'CRITICO': 'Crítico', 'ROUBO_VIDA': 'Roubo de vida',
         'PILHAGEM': 'Pilhagem', 'RAPTO': 'Rapto', 'ARMADURA': 'Armadura', 'VELOCIDADE': 'Velocidade', 'VIDA': 'Vida',
         'REGENERACAO': 'Regeneração', 'ESPINHOS': 'Espinhos', 'RESPIRACAO': 'Respiração aquática', 'DANO_CRITICO': 'Dano crítico',
         'ARQUEIRO': 'Arqueiro', 'FIRMEZA': 'Firmeza', 'PROTECAO_MAGIA': 'Magia e fogo',
         'CACADOR': 'Caçador', 'SABEDORIA': 'Sabedoria', 'PROTECAO_FLECHAS': 'Flechas', 'QUEDA_LEVE': 'Queda leve',
         'ALCANCE': 'Alcance', 'COLECIONADOR': 'Colecionador', 'MINERACAO': 'Mineração', 'VEIO': 'Veio farto', 'FARO': 'Faro de minério'}


def atributos():
    """{nome: (local, unidade, [valores])} lido de Atributo.java, para o livro nunca mentir."""
    import re
    src = open(os.path.join(ROOT, 'src/main/java/com/povosdomundo/cartas/Atributo.java'), encoding='utf-8').read()
    return {n: (loc, un, [float(v) for v in re.findall(r'[\d.]+(?=D)', vs)])
            for n, loc, un, vs in re.findall(r'^    ([A-Z_]+)\(Local\.([A-Z_]+), "(.*?)", (.+?)\)[,;]', src, re.M)}


def tabela(locais):
    linhas = []
    for n, (loc, un, vs) in atributos().items():
        if loc in locais:
            f = lambda v: f'{v:g}'.replace('.', ',')
            linhas.append(f'§9{NOMES[n]}:§r {DESCRICAO[n]} ({f(vs[0])} a {f(vs[-1])}{' s' if un == 's' else un})')
    return 'Do nível Comum ao Lendário:\n\n' + '\n'.join(linhas)


def textos():
    d = {T + 'abertura': ABERTURA}
    for k, (titulo, texto) in PAGINAS.items():
        if titulo:
            d[f'{T}{k}.titulo'] = titulo
        if k == 'atributos_arma':
            texto = tabela(('ARMA', 'CORPO_A_CORPO', 'A_DISTANCIA', 'AMBOS'))
        elif k == 'atributos_peca':
            texto = tabela(('PECA', 'AMBOS'))
        d[f'{T}{k}.texto'] = texto.replace('%', '%%')          # % e especial nos textos do jogo
    return d


# ------------------------------------------------------------------ arte
def livro():
    """Livro aberto 292x190 em uma folha de 512x256."""
    rnd = np.random.default_rng(3)
    g = Image.new('RGBA', (512, 256), (0, 0, 0, 0))
    d = ImageDraw.Draw(g)
    d.rectangle((2, 0, 289, 189), fill=hx('2A1408')); d.rectangle((0, 2, 291, 187), fill=hx('2A1408'))
    d.rectangle((2, 2, 289, 187), fill=hx('6E2A1C')); d.rectangle((3, 3, 288, 4), fill=hx('9A4630'))
    for x, y in ((2, 2), (278, 2), (2, 176), (278, 176)):                                    # cantoneiras douradas
        d.rectangle((x, y, x + 11, y + 11), fill=hx('8A6018')); d.rectangle((x + 1, y + 1, x + 10, y + 10), fill=hx('E0A83A'))
    d.rectangle((7, 7, 284, 182), fill=hx('B89A6C'))
    for k, c in enumerate(('CDB184', 'D8BE92', 'E2CB9F')):                                   # folhas empilhadas
        d.rectangle((8 + k, 7, 283 - k, 181 - k), fill=hx(c))
    a = np.array(g).astype(float)
    papel = np.array(hx('F0E0BC')[:3], float)
    yy, xx = np.mgrid[8:178, 11:281]
    meio = np.abs(xx - 145.5)
    luz = 1 - 0.30 * np.exp(-meio / 5.0) - 0.05 * (np.abs(yy - 93) / 85) ** 3 + 0.012 * (rnd.random(xx.shape) - 0.5)
    a[8:178, 11:281, :3] = papel * luz[..., None]
    a[8:178, 145:147, :3] = np.array(hx('8A6A42')[:3])
    g = Image.fromarray(np.clip(a, 0, 255).astype(np.uint8), 'RGBA')
    d = ImageDraw.Draw(g)
    d.polygon([(262, 4), (270, 4), (270, 24), (266, 20), (262, 24)], fill=hx('A02828'))      # fita
    folhas = np.zeros((g.height, g.width), bool)
    folhas[14:172, 16:276] = True                       # sem rachadura onde fica o texto
    g = Image.fromarray(envelhecer(np.array(g), 33, tom=0.97, rachas=0.5, contraste=0.28, poupar=folhas).astype(np.uint8), 'RGBA')
    g.save(os.path.join(ASSETS, 'textures/gui/livro_dos_povos.png'))


ICONE = """
................
..kkkkkkkkkkk...
.krrrrrrrrrrRk..
.krgrrrrrrrgRk..
.krrrrrgrrrrRk..
.krrrrgbgrrrRk..
.krrrgbwbgrrRk..
.krrgbwywbgrRk..
.krrrgbwbgrrRk..
.krrrrgbgrrrRk..
.krrrrrgrrrrRk..
.krgrrrrrrrgRk..
.krrrrrrrrrrRk..
.kppppppppppRk..
..kkkkkkkkkkk...
................
"""
CORES = {'k': '2A1408', 'r': '7A2E1E', 'R': '4E1C12', 'g': 'E0A83A', 'b': '1E5A8C', 'w': '7CC4E8', 'y': 'FFFFFF', 'p': 'F0E0BC'}


def icone():
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y, linha in enumerate(ICONE.strip('\n').split('\n')):
        for x, c in enumerate(linha):
            if c in CORES:
                im.putpixel((x, y), hx(CORES[c]))
    im.save(os.path.join(ASSETS, 'textures/item/livro_dos_povos.png'))
    gravar(os.path.join(ASSETS, 'models/item/livro_dos_povos.json'),
           {"parent": "item/generated", "textures": {"layer0": "povosdomundo:item/livro_dos_povos"}})
    gravar(os.path.join(DATA, 'recipes/livro_dos_povos.json'), {"type": "minecraft:crafting_shapeless", "category": "misc",
           "ingredients": [{"item": "minecraft:book"}, {"item": "minecraft:emerald"}], "result": {"item": "povosdomundo:livro_dos_povos"}})


# ------------------------------------------------------------------ FTB Quests
MOD = 'povosdomundo:'
POVOS = [   # id, cidade, nome no plural, inimigo, nome do inimigo, chegada, sobre o inimigo, sobre o Campeao
    ('goblin', 'goblin', 'Goblins', 'javali', 'Javalis Presa-de-Ferro',
     'Os goblins guardam a primeira parte do pacto. A cidade deles fica entre florestas escuras e taigas. Entre com calma: eles só revidam.',
     'Os javalis destroem as hortas goblins todas as noites. Ajude e talvez parem de olhar torto para você.',
     'O chefe goblin não entrega o Emblema por bem. Quando ele erguer a clava, afaste-se: o golpe atinge tudo em volta.'),
    ('kobold', 'kobold', 'Kobolds', 'aranha_cristal', 'Aranhas de Cristal',
     'O Emblema goblin tem riscos na borda. São mapas de túneis. Procure os kobolds nas colinas de vento.',
     'As aranhas tomaram as galerias mais antigas. Cuidado: elas estilhaçam ao morrer.',
     'O Campeão kobold jura que o pacto foi traído pelos povos da superfície. Ele não quer conversa.'),
    ('lizardfolk', 'lizardfolk', 'Lizardfolk', 'crocodilo', 'Crocodilos do Pântano',
     'Nos cristais kobolds há o reflexo de um pântano. Os lizardfolk lembram de tudo, até do que preferiam esquecer.',
     'Os crocodilos cercaram a aldeia. Lute em terra firme.',
     'O Campeão lizardfolk viu o portal ser desmontado, pedra por pedra. Vença e ele contará o que viu.'),
    ('anao', 'anao', 'Anões', 'troll', 'Trolls da Montanha',
     '"Foram os anões que cortaram as pedras", disse o Campeão lizardfolk. A cidade deles fica nos prados de altitude.',
     'Os trolls quebram o que os anões constroem. De dia eles ficam fracos.',
     'O Senhor da Forja fez a moldura do portal com as próprias mãos. Leve uma arma que perfure armadura.'),
    ('elfo', 'elfos', 'Elfos', 'ent', 'Ents Corrompidos',
     'Falta uma marca. Dizem que os elfos foram os últimos a assinar o pacto e os primeiros a rompê-lo. Dizem. Procure nas florestas claras.',
     'A corrupção que saiu do portal tomou os guardiões da floresta. O fogo dá descanso a eles.',
     'Todos juram que o Campeão élfico fechou o portal. Ele só diz que tentou segurá-lo aberto. Ninguém acreditou.'),
]


DE_FORA = [
    ('orc', 'orc', 'Orcs', 'javali_guerra', 'Javalis de Guerra',
     'Os cinco Emblemas apontam para o descampado. Os orcs nunca assinaram o pacto, mas guardam uma marca igual às outras. Procure nas savanas e badlands.',
     'Patrulhas montadas percorrem a região. Elas não começam a briga. Se você começar, prepare-se para a investida.',
     'O Quebra-Crânios não entrega a marca: ele a aposta. Entre na arena e vença o duelo.'),
    ('morto', 'morto', 'Mortos-vivos', 'morto_carnical', 'Carniçais',
     'A marca orc está fria. Os velhos contam de um rei que gravou a dele e levou para o túmulo. Procure um cemitério nas planícies e nos pântanos, e desça.',
     'À noite eles saem da cripta para caçar. O sol os queima, mas lá embaixo nunca amanhece.',
     'O Rei da Cripta não quer duelo nem conversa. Desça até o segundo andar, passe pela guarda e tome a marca.'),
    ('exilado', 'exilado', 'Exilados', 'aranha_cristal', 'Aranhas de Cristal',
     'O rei guardava um mapa do céu com um ponto riscado: o lugar onde algo caiu. Procure na neve uma torre de cristal roxo.',
     'O brilho da nave atraiu aranhas de cristal das montanhas. Os exilados agradecem a ajuda.',
     'O Comandante viu o outro lado do portal e não quer que ele abra de novo. Para levar a última marca, será preciso vencê-lo na ponte.'),
]

LUGARES = {'orc': ('O acampamento', 'A patrulha'), 'morto': ('As catacumbas', 'Caça noturna'), 'exilado': ('A nave', 'Pragas do casco')}


def snbt(v, n=0):
    t = '\t' * n
    if isinstance(v, dict):
        return '{\n' + ''.join(f'{t}\t{k}: {snbt(x, n + 1)}\n' for k, x in v.items()) + t + '}'
    if isinstance(v, list):
        return '[]' if not v else '[\n' + ''.join(f'{t}\t{snbt(x, n + 1)}\n' for x in v) + t + ']'
    if isinstance(v, bool):
        return 'true' if v else 'false'
    if isinstance(v, float):
        return f'{v}d'
    if isinstance(v, int):
        return str(v)
    if isinstance(v, Longo):
        return f'{v.v}L'
    return json.dumps(v, ensure_ascii=False)


class Longo:
    def __init__(self, v):
        self.v = v


def missoes():
    contador = [0]

    def novo():
        contador[0] += 1
        return f'{0x50564D0000000000 + contador[0]:016X}'          # "PVM": nao bate com os ids aleatorios de outros capitulos

    def item(nome, n=1):
        return {'id': novo(), 'type': 'item', 'item': nome, **({'count': n} if n > 1 else {})}

    def item_tarefa(nome, n=1):
        return {'id': novo(), 'type': 'item', 'item': nome, **({'count': Longo(n)} if n > 1 else {})}

    def matar(quem, n):
        return {'id': novo(), 'type': 'kill', 'entity': MOD + quem, 'value': Longo(n)}

    def xp(n):
        return {'id': novo(), 'type': 'xp', 'xp': n}

    quests = []

    def quest(titulo, x, y, texto, tarefas, premios, antes=(), icone=None, forma=None, tamanho=None):
        q = {'id': novo(), 'title': titulo, 'x': float(x), 'y': float(y)}
        if icone:
            q['icon'] = icone
        if forma:
            q['shape'] = forma
        if tamanho:
            q['size'] = float(tamanho)
        q['description'] = texto
        if antes:
            q['dependencies'] = list(antes)
        q['tasks'], q['rewards'] = tarefas, premios
        quests.append(q)
        return q['id']

    inicio = quest('O Livro dos Povos', 0, 0, ['Um livro velho, com páginas arrancadas, fala de cinco povos e de um pacto quebrado.', '',
                   'Leia com atenção. Ele diz quem você vai encontrar e como sobreviver.'],
                   [item_tarefa(MOD + 'livro_dos_povos')], [item('minecraft:bread', 16), xp(50)], forma='gear', tamanho=1.5)
    antes = inicio
    for i, (povo, cidade, nome, ini, nome_ini, chegada, sobre_ini, sobre_chefe) in enumerate(POVOS):
        x = 3 + i * 4
        visita = quest(f'A cidade dos {nome}', x, 0, [chegada], [{'id': novo(), 'type': 'structure', 'structure': f'{MOD}cidade_{cidade}'}],
                       [item(MOD + 'vintem', 4 + 2 * i), xp(100 + 50 * i)], [antes], 'minecraft:filled_map')
        quest(f'Inimigo natural: {nome_ini}', x, 2, [sobre_ini], [matar(ini, 5)],
              [item(f'{MOD}carta_{ini}_comum', 2), item(MOD + 'vintem', 6 + 2 * i), xp(100 + 50 * i)], [visita], f'{MOD}ovo_{ini}')
        antes = quest(f'O Campeão dos {nome}', x + 2, 0, [sobre_chefe], [matar('campeao_' + povo, 1), item_tarefa(f'{MOD}emblema_{povo}')],
                      [item('minecraft:diamond', 2 + i), xp(300 + 150 * i)], [visita], f'{MOD}emblema_{povo}', 'diamond', 1.5)
    cinco = quest('Os cinco Emblemas', 24, 0, ['Lado a lado, os Emblemas vibram. As bordas se encaixam como peças de uma moldura.', '',
          'O que foi fechado pode ser aberto. Mas a moldura tem mais três lugares, e eles estão vazios.'], [item_tarefa(f'{MOD}emblema_{p[0]}') for p in POVOS],
          [item(MOD + 'carta_campeao_elfo'), xp(1500)], [antes], MOD + 'pedra_pranto', 'gear', 2)
    banca = quest('O Colecionador', 0, -2, ['Criaturas dos povos podem deixar cartas. Na casa do Colecionador, 3 cartas iguais viram 1 mais forte. A bússola dele mostra o caminho.'],
                  [item_tarefa(MOD + 'bussola_colecionador')], [item(MOD + 'carta_troll_comum', 3), xp(50)], [inicio])
    quest('Primeira fusão', 2, -2, ['Use as 3 cartas de Troll que você ganhou e faça uma de nível Médio.', '',
          'Ela encaixa em armaduras e escudos de raridade Rara ou melhor.'], [item_tarefa(MOD + 'carta_troll_media')],
          [item('minecraft:amethyst_shard', 8), xp(100)], [banca])
    capitulo_id = novo()
    # ---- povos de fora do pacto: sempre no fim, para os numeros das missoes antigas (e o progresso delas) nao mudarem
    for i, (povo, cidade, nome, ini, nome_ini, chegada, sobre_ini, sobre_chefe) in enumerate(DE_FORA):
        x = 28 + i * 4
        lugar, caca = LUGARES[povo]
        visita = quest(f'{lugar} dos {nome}', x, 0, [chegada], [{'id': novo(), 'type': 'structure', 'structure': f'{MOD}cidade_{cidade}'}],
                       [item(MOD + 'vintem', 16), xp(500)], [cinco], 'minecraft:filled_map')
        quest(f'{caca}: {nome_ini}', x, 2, [sobre_ini], [matar(ini, 3 if povo == 'orc' else 8)],
              [item(f'{MOD}carta_{ini}_comum', 2), item(MOD + 'vintem', 16), xp(500)], [visita], f'{MOD}ovo_{ini}')
        cinco = quest(f'O Campeão dos {nome}', x + 2, 0, [sobre_chefe], [matar('campeao_' + povo, 1), item_tarefa(f'{MOD}emblema_{povo}')],
                      [item('minecraft:diamond', 8), xp(1200)], [visita], f'{MOD}emblema_{povo}', 'diamond', 1.5)
    moldura = quest('A moldura completa', 40, 0, ['Oito marcas, oito Pedras Rúnicas. Juntas, elas zumbem na mesma nota.', '',
                    'O Livro dos Povos mostra a ordem dos blocos. Monte a moldura em pé e encoste nela um Emblema.'],
                    [item_tarefa(f'{MOD}pedra_runica_{p[0]}') for p in POVOS + DE_FORA] + [item_tarefa(MOD + 'pedra_juramento'), item_tarefa(MOD + 'pedra_pranto')],
                    [item('minecraft:golden_apple', 8), xp(2000)], [cinco], f'{MOD}pedra_runica_exilado', 'gear', 2)
    quest('Do outro lado', 42, 0, ['Atravesse. Cinco portões, cinco selos, e ninguém para receber você. Ainda.'],
          [{'id': novo(), 'type': 'dimension', 'dimension': MOD + 'arena'}], [item('minecraft:enchanted_golden_apple'), xp(1500)], [moldura], 'minecraft:ender_eye', 'diamond', 1.5)
    # ---- bosses, um por versao, sempre no fim
    do_outro_lado = quests[-1]['id']
    pudge = quest('O açougueiro acordou', 44, 0, ['Encoste um Emblema no primeiro selo. Ele não é gasto.', '',
                  'Ouviu a corrente girando? Saia da frente.'], [matar('pudge', 1), item_tarefa(MOD + 'elo_maldito')],
                  [item('minecraft:netherite_ingot', 2), xp(2500)], [do_outro_lado], MOD + 'elo_maldito', 'diamond', 1.5)
    quest('A corrente troca de dono', 44, 2, ['Quatro elos e um cabo firme. Agora quem puxa é você.'],
          [item_tarefa(MOD + 'gancho_acougueiro')], [item(MOD + 'elo_maldito', 3), xp(1000)], [pudge], MOD + 'gancho_acougueiro')
    axe = quest('Quem gritou primeiro', 46, 0, ['O segundo selo agora ouve você. Quem mora ali não foi preso: entrou porque quis.', '',
                'Conte seus golpes. Quando o machado soltar faíscas, recue.'], [matar('axe', 1), item_tarefa(MOD + 'lasca_rubra')],
                [item('minecraft:netherite_ingot', 2), xp(3000)], [pudge], MOD + 'lasca_rubra', 'diamond', 1.5)
    quest('No olho do redemoinho', 46, 2, ['Quatro lascas e um cabo comprido. Dê espaço aos amigos.'],
          [item_tarefa(MOD + 'machado_redemoinho')], [item(MOD + 'lasca_rubra', 3), xp(1200)], [axe], MOD + 'machado_redemoinho')
    mirana = quest('A guarda da lua', 48, 0, ['O terceiro selo responde com um rosnado baixo.', '',
                   'De longe a flecha dói mais. De perto o felino salta. Escolha a hora de correr.'], [matar('mirana', 1), item_tarefa(MOD + 'fragmento_lunar')],
                   [item('minecraft:netherite_ingot', 3), xp(3500)], [axe], MOD + 'fragmento_lunar', 'diamond', 1.5)
    quest('Do outro lado do vale', 48, 2, ['Três fragmentos e uma corda firme. Agora a distância está do seu lado.'],
          [item_tarefa(MOD + 'arco_lunar')], [item(MOD + 'fragmento_lunar', 3), xp(1400)], [mirana], MOD + 'arco_lunar')
    druida = quest('Dois contra você', 50, 0, ['O quarto selo cheira a terra molhada. Atrás dele alguém ronca, e não é gente.', '',
                   'Primeiro o urso. Depois o velho. Depois o outro urso.'], [matar('lone_druid', 1), item_tarefa(MOD + 'garra_ancestral')],
                   [item('minecraft:netherite_ingot', 3), xp(4000)], [mirana], MOD + 'garra_ancestral', 'diamond', 1.5)
    quest('Nunca mais sozinho', 50, 2, ['Um galho velho, três garras e um amigo de quatro patas.'],
          [item_tarefa(MOD + 'cajado_urso')], [item(MOD + 'garra_ancestral', 3), xp(1600)], [druida], MOD + 'cajado_urso')
    lich = quest('Quem segurou a pena', 52, 0, ['Todos os povos culpam o mesmo nome. O último selo está frio, e quem dorme atrás dele tem uma versão para contar.', '',
                 'Quando a esfera vier, não fuja. Rebata.'], [matar('lich', 1), item_tarefa(MOD + 'coracao_gelido')],
                 [item('minecraft:nether_star'), item('minecraft:netherite_ingot', 4), xp(6000)], [druida], MOD + 'coracao_gelido', 'gear', 2)
    quest('O inverno agora é seu', 52, 2, ['Ele não era o culpado. Mesmo assim, leve um pouco do frio para casa.'],
          [item_tarefa(MOD + 'cajado_inverno')], [item(MOD + 'coracao_gelido', 3), xp(2000)], [lich], MOD + 'cajado_inverno')
    quest('A Forja dos Povos', 0, -4, ['Ferro, ouro, diamante, netherita. Cada povo guardou um segredo de forja, e juntos eles cabem em um bloco só.', '',
          'Leve uma arma ou peça dos povos e os minérios que ela pedir. São cinco níveis.'], [item_tarefa(MOD + 'forja_povos')],
          [item('minecraft:iron_ingot', 5), item('minecraft:coal', 5), xp(100)], [inicio], MOD + 'forja_povos')
    # ---- o fim da historia
    testemunho = quest('Não fui eu', 54, 0, ['O Lich deixou por escrito o que ninguém quis ouvir. Leia com o botão direito.', '',
                       'O nome que falta na história está na última linha.'], [item_tarefa(MOD + 'testemunho_lich')],
                       [item('minecraft:amethyst_block', 2), xp(1500)], [lich], MOD + 'testemunho_lich')
    altar = quest('Uma plateia para ele', 56, 0, ['Ouro, ametista, netherita e ardósia. Ponha o altar em campo aberto, longe de casa.', '',
                  'Antes de chamar, junte os oito Emblemas, comida e um bom escudo.'], [item_tarefa(MOD + 'altar_povos')] + [item_tarefa(f'{MOD}emblema_{p[0]}') for p in POVOS + DE_FORA],
                  [item('minecraft:enchanted_golden_apple', 2), item('minecraft:totem_of_undying'), xp(2000)], [testemunho], MOD + 'altar_povos')
    invoker = quest('Quem quebrou o portal', 58, 0, ['Três orbes, dez magias. Olhe as cores, não as mãos.', '',
                    'Vença e os povos saberão a verdade.'], [matar('invocador', 1), item_tarefa(MOD + 'orbe_quas'), item_tarefa(MOD + 'orbe_wex'), item_tarefa(MOD + 'orbe_exort')],
                    [item('minecraft:netherite_block'), item('minecraft:nether_star'), xp(12000)], [altar], MOD + 'orbe_wex', 'gear', 2.5)
    quest('As três orbes', 58, 2, ['Gelo, tempestade e fogo na mesma haste. Agachado, você troca de elemento.'],
          [item_tarefa(MOD + 'cajado_invocador')], [item(MOD + 'carta_campeao_exilado'), xp(3000)], [invoker], MOD + 'cajado_invocador')
    # ---- montarias
    sela = quest('Quatro patas', -4, 0, ['Cada povo confia em um animal. Os animais ainda não decidiram se confiam em você.', '',
                 'Couro, uma linha e dois cobres fazem uma sela. O Livro dos Povos diz o que cada um come.'], [item_tarefa('minecraft:saddle')],
                 [item('minecraft:apple', 8), item('minecraft:beef', 8), item('minecraft:carrot', 8), xp(150)], [inicio], 'minecraft:saddle')
    quest('Amigo de quatro patas', -4, 2, ['Ofereça a comida favorita até ver corações. Paciência: a primeira mordida nem sempre convence.'],
          [{'id': novo(), 'type': 'advancement', 'advancement': MOD + 'montaria', 'criterion': ''}], [item('minecraft:golden_carrot', 8), xp(300)], [sela], MOD + 'ovo_lobo_gigante')
    quest('O deus exilado', 40, -2, ['Dizem que um dos deuses não atravessou com os outros. Caiu no End, e as duas cabeças dele discutem até hoje.', '',
          'Vença o Jakiro e escute o que ele tem a dizer. Dá para abrir o portal sem ele, mas você vai saber menos.'],
          [{'id': novo(), 'type': 'advancement', 'advancement': 'minecraft:end/kill_dragon', 'criterion': ''}], [item('minecraft:diamond', 8), item('minecraft:golden_apple', 4), xp(2000)], [cinco], 'minecraft:dragon_egg', 'diamond', 1.5)
    quests[-1]['optional'] = True
    quest('Ainda está quente', -6, 0, ['O Campeão kobold dorme em cima de alguma coisa. As aranhas de cristal também gostam de roubar uma dessas.', '',
          'Se achar o ovo, não ponha na panela. Ponha em cima de um bloco de magma.'], [item_tarefa(MOD + 'ovo_de_dragonete')],
          [item('minecraft:magma_block'), item('minecraft:cooked_beef', 16), xp(500)], [sela], MOD + 'ovo_de_dragonete', 'diamond', 1.5)
    quests[-1]['optional'] = True
    # ---- itens dos povos
    bussola = quest('Para que lado?', 0, 2, ['Uma bússola comum só conhece o norte. A sucata dos goblins conhece o caminho de casa.', '',
                    'Dá para fazer a sucata com ferro, cobre e cascalho. Use a bússola com o botão direito.'], [item_tarefa(MOD + 'bussola_goblin')],
                    [item(MOD + 'sucata_torta', 4), xp(100)], [inicio], MOD + 'bussola_goblin')
    quest('Da cabeça aos pés', 0, 4, ['Panela na cabeça, chapa no peito, frigideira na cintura. Ninguém vai rir. Alto.', '',
          'Quatro peças do mesmo povo dão um bônus só dele.'], [item_tarefa(f'{MOD}{s}_goblin') for s in ('capacete', 'peitoral', 'calcas', 'botas')],
          [item('minecraft:iron_ingot', 8), xp(300)], [bussola], MOD + 'peitoral_goblin')
    recado = quest('Procura-se', 2, 2, ['Tem um quadro cheio de avisos do lado de fora de cada cidade, longe o bastante para ninguém brigar.', '',
                   'Pegue uma missão, cumpra e entregue ali mesmo. A Bandeira de Paz ajuda quem já se meteu em confusão.'], [item_tarefa(MOD + 'bandeira_paz')],
                   [item(MOD + 'vintem', 8), xp(200)], [bussola], MOD + 'bandeira_paz')
    quest('Amigo de verdade', 2, 4, ['Quem vira aliado dos goblins pode comprar a trompa deles. Alguém sempre atende.', '',
          'Nem sempre é quem você queria. Mas atende.'], [item_tarefa(MOD + 'trompa_goblin')],
          [item('minecraft:golden_apple', 2), xp(500)], [recado], MOD + 'trompa_goblin', 'diamond', 1.5)
    quests[-1]['optional'] = True
    quest('Que olho grande você tem', -2, 2, ['De vez em quando nasce um que não parou de crescer. Os olhos dele acendem no escuro, e os seus deveriam ir para o outro lado.', '',
          'Vença um Alfa. Quando ele cansar, suba nas costas dele com o botão direito.'], [{'id': novo(), 'type': 'advancement', 'advancement': MOD + 'alfa', 'criterion': ''}],
          [item('minecraft:golden_apple', 2), xp(400)], [inicio], MOD + 'trofeu_alfa', 'diamond', 1.5)
    quests[-1]['optional'] = True
    quest('Coisa de família', 4, 2, ['Os goblins só mostram o Boneco de Sucata para quem é Amigo. Dizem que é segredo. Dizem isso gritando.', '',
          'Suba a amizade com eles, faça o boneco e deixe os monstros brigarem com uma lata.'], [item_tarefa(MOD + 'boneco_sucata')],
          [item('minecraft:gunpowder', 8), item(MOD + 'sucata_torta', 6), xp(300)], [recado], MOD + 'boneco_sucata')
    quests[-1]['optional'] = True
    quest('Uma lua, três versos', 4, 4, ['O coveiro das catacumbas troca coisas, ensina a fazer a pá dele e vende mapas sem desenho nenhum.', '',
          'Leia a charada em voz alta. Ajuda.'], [item_tarefa(MOD + 'pa_coveiro'), item_tarefa(MOD + 'mapa_charada')],
          [item(MOD + 'vintem', 12), xp(400)], [recado], MOD + 'mapa_charada')
    quests[-1]['optional'] = True
    quest('Não acorde o dono', -2, 4, ['Os anões têm um mapa do fundo do mundo. Em três lugares dele alguém escreveu a mesma palavra: "não".', '',
          'Faça a Bússola do Covil, desça e vença o Guardião da Caverna. Ele volta depois. Você também pode voltar.'], [item_tarefa(MOD + 'bussola_covil'), matar('guardiao_caverna', 1)],
          [item('minecraft:golden_apple', 4), item('minecraft:diamond', 4), xp(1000)], [bussola], MOD + 'aegis', 'diamond', 1.5)
    quests[-1]['optional'] = True
    quest('O morro andou', -4, 4, ['Os cartógrafos desistiram desta região. O morro nunca está onde eles desenharam.', '',
          'Procure uma Casco-Ilha em campo aberto, suba pelos cipós enquanto ela anda e chegue ao alto.'], [{'id': novo(), 'type': 'advancement', 'advancement': MOD + 'casco_ilha', 'criterion': ''}],
          [item('minecraft:spyglass'), item(MOD + 'vintem', 8), xp(500)], [inicio], 'minecraft:moss_block', 'diamond', 1.5)
    quests[-1]['optional'] = True
    mata = quests[-1]['id']
    quest('Quem conta os bichos', -6, 4, ['Tem alguém na floresta que sabe exatamente quantos porcos você matou.', '',
          'Passe uns dias na mata sem caçar, plante umas mudas e espere. Quem respeita ganha o Assobio do Curupira.'], [{'id': novo(), 'type': 'advancement', 'advancement': MOD + 'assobio_curupira', 'criterion': ''}],
          [item('minecraft:honey_bottle', 4), item(MOD + 'vintem', 8), xp(400)], [mata], MOD + 'assobio_curupira')
    quests[-1]['optional'] = True
    quest('A luz que anda', -6, 5.5, ['Se você vir uma lanterna sozinha no pântano, apague a sua.', '',
          'Ou não. Vença um Boitatá e faça a lanterna dele.'], [matar('boitata', 1), item_tarefa(MOD + 'lanterna_boitata')],
          [item(MOD + 'vintem', 10), item('minecraft:blaze_rod', 4), xp(500)], [mata], MOD + 'lanterna_boitata')
    quests[-1]['optional'] = True
    quest('Sem um arranhão', -6, 7, ['Curtidor nenhum paga bem por pele furada.', '',
          'Faça a Faca de Esfolar e consiga uma pele perfeita: poucos golpes, bem dados. O quadro de missões compra.'], [item_tarefa(MOD + 'faca_esfolar'), item_tarefa(MOD + 'pele_perfeita')],
          [item(MOD + 'laco', 3), item(MOD + 'vintem', 6), xp(250)], [recado], MOD + 'pele_perfeita')
    quests[-1]['optional'] = True
    caca = quests[-1]['id']
    quest('Tem um creeper atrás de mim?', -8, 7, ['Não tem. É a lebre.', '',
          'Arme um laço com cenoura dourada, suma da vista dela e tenha paciência.'], [item_tarefa(MOD + 'pe_lebre')],
          [item('minecraft:golden_carrot', 6), item(MOD + 'vintem', 12), xp(500)], [caca], MOD + 'pe_lebre')
    quests[-1]['optional'] = True
    quest('A manada', -8, 5.5, ['Mexeu com um, mexeu com todos. Agora imagine todos do seu lado.', '',
          'Consiga a Trompa de Auroque nas florestas frias.'], [item_tarefa(MOD + 'trompa_auroque')],
          [item(MOD + 'vintem', 10), item('minecraft:golden_apple', 2), xp(500)], [caca], MOD + 'trompa_auroque')
    quests[-1]['optional'] = True
    quest('Que bichinho fofo', -8, 8.5, ['Tem um filhote roendo a sua cerca. Está com fome, coitado.', '',
          'Vença o Devorador adulto e traga o bucho dele. Ou resolva o problema enquanto ele cabe no colo, e não ganhe nada.'], [matar('devorador', 1), item_tarefa(MOD + 'bucho_devorador')],
          [item('minecraft:diamond', 6), item(MOD + 'vintem', 24), xp(1200)], [caca], MOD + 'bucho_devorador', 'diamond', 1.5)
    quests[-1]['optional'] = True
    quest('Procura-se com nome', -10, 7, ['O cartaz maior do quadro não pede couro nem pão. Pede uma cabeça, e em versos.', '',
          'Pegue um contrato de fera, decifre a charada, vença a fera e volte para receber.'], [{'id': novo(), 'type': 'advancement', 'advancement': MOD + 'contrato', 'criterion': ''}],
          [item('minecraft:diamond', 3), item(MOD + 'vintem', 12), xp(800)], [caca], MOD + 'cartaz_contrato', 'diamond', 1.5)
    quests[-1]['optional'] = True
    quest('Ele lembra de você', -10, 8.5, ['Todo guerreiro sonha em ficar famoso. Um deles escolheu você como escada.', '',
          'Um dia um guerreiro vai matar você, ganhar nome e voltar. Vença o seu rival de uma vez por todas.'], [{'id': novo(), 'type': 'advancement', 'advancement': MOD + 'rival', 'criterion': ''}],
          [item('minecraft:diamond', 4), item('minecraft:golden_apple', 2), xp(1000)], [caca], MOD + 'insignia_rival', 'diamond', 1.5)
    quests[-1]['optional'] = True
    quest('De barriga cheia', -10, 5.5, ['Pão resolve a fome. Mas ninguém vence uma guerra a pão.', '',
          'Prepare um Ensopado do Acampamento e uma Torta Anã com a carne da sua caça.'], [item_tarefa(MOD + 'ensopado_acampamento'), item_tarefa(MOD + 'torta_ana')],
          [item(MOD + 'vintem', 8), item('minecraft:golden_carrot', 8), xp(400)], [caca], MOD + 'ensopado_acampamento')
    quests[-1]['optional'] = True
    capitulo = {'id': capitulo_id, 'group': '', 'order_index': 50, 'filename': 'povosdomundo', 'title': 'Crônicas de Octária', 'icon': MOD + 'emblema_elfo',
                'subtitle': ['O Pacto Quebrado'], 'default_quest_shape': '', 'default_hide_dependency_lines': False, 'quests': quests, 'quest_links': []}
    p = os.path.join(RES, 'ftbquests/povosdomundo.snbt')
    os.makedirs(os.path.dirname(p), exist_ok=True)
    open(p, 'w', encoding='utf-8').write(snbt(capitulo) + '\n')
    return len(quests)


for _lang, _t in lugares.TEXTOS.items():
    INTERFACE[_lang].update(_t)


if __name__ == '__main__':
    livro()
    icone()
    comuns = textos()
    for lang, inter in INTERFACE.items():              # as historias existem so em portugues, nos dois idiomas
        p = os.path.join(ASSETS, 'lang', lang + '.json')
        d = json.load(open(p, encoding='utf-8'))
        d = {k: v for k, v in d.items() if not k.startswith(T)}
        d.update(inter)
        d.update(comuns)
        gravar(p, d)
    print(len(comuns), 'textos;', missoes(), 'missoes')
