# Crônicas de Octária – v0.64.0 (Forge 1.20.1)

Primeira versão dos itens: 5 armas, escudo, 4 peças de armadura, 5 Emblemas e bônus de set.
Novidades da v0.64.0:
- O mod agora se chama Crônicas de Octária (antes, Povos do Mundo): letreiro da tela inicial, lista de mods, abas do modo criativo, rodapé das cartas e capítulo do FTB Quests, inclusive para quem já tinha o capítulo.
- O identificador interno continua `povosdomundo`, e com ele o nome do .jar, a config e os comandos `/povos`: mundos salvos seguem funcionando.

Novidades da v0.63.0:
- Tela inicial do mod: no lugar do fundo e do nome do Minecraft, nove cenas do próprio jogo (os oito povos e os cinco chefões na arena) que se aproximam devagar e trocam entre si, com fagulhas ou neve por cima, o letreiro "Povos do Mundo" e frases do mod. Os botões continuam os do jogo, então outros mods seguem funcionando.
- Opções, controles e as listas de mundos e servidores usam o mesmo fundo, mais escuro, no lugar da terra. Quem desliga o movimento do panorama nas opções do jogo desliga aqui também.
- Na config, `inicio.tela_do_mod = false` volta à tela do Minecraft.
- No código: `inicio/`. As fotos saem do jogo com `gradlew runClient -Pcapturas=arte` e são tratadas por `tools/arte/fundo_inicio.py`; o letreiro é `tools/arte/letreiro_inicio.py`. Para fotografar a tela pronta, `-Pcapturas=inicio`.

Novidades da v0.62.0:
- Nether e End. Deserto do Nether e deltas de basalto: besouro de brasa, manso, que come carvão. Vale das almas: verme de ossos, que ataca. Ilhas de fora do End: mariposa do End, com olhos que brilham nas asas. O cogumelo vivo ganhou as cores carmesim e distorcida, nas florestas do Nether.
- O verme conta quantos há por perto antes de nascer, porque os biomas do vale limitam os monstros do jogo e ele não entra nessa conta. Os modelos ficam em `tools/arte/bichos_fora.py`; o filme no Nether e no End sai com `[fotos: nether]`.

Novidades da v0.61.0:
- Cinco bichos do oceano. Águas mornas e quentes: água-viva (encostar queima; os anéis brilham no escuro), arraia e cavalo-marinho. Quase todos os oceanos: tubarão, raro e sozinho, que só ataca quem está ferido. Praias nevadas e mares congelados: foca.
- Os quatro que só vivem na água são `bicho/Marinho.java` e não calculam caminho, como os enfeites. A foca é um `Bichinho`. Os modelos ficam em `tools/arte/bichos_mar.py`; o filme no aquário sai com `[fotos: mar]`.

Novidades da v0.60.0:
- Nove bichos de terra firme nos biomas que estavam vazios. Selvas: tucano, mico e jararaca (envenena; agachado, dá para passar). Deserto: suricato, que fica de vigia. Terracota: urubu. Deserto e terracota: calango. Cerejeiras: tsuru. Campo de cogumelos: caracol-cogumelo. Florestas e colinas de cascalho: ouriço, que espeta quem bate de perto.
- Tucano, urubu e tsuru usam a mesma base leve dos enfeites (`bicho/Enfeite.java`); os outros são `Bichinho` ou `Praga`. Os modelos ficam em `tools/arte/bichos_terra.py`.

Novidades da v0.59.0:
- Assobio: a tecla H chama a última montaria montada, de qualquer lugar ou dimensão. Ela aparece a uns 12 blocos e vem correndo. Segurar a tecla abre a lista para escolher outra. Vale para as seis do mod e para cavalo, burro e mula, com dono, adultos e selados.
- Deixada longe de casa, a montaria volta sozinha quando o dono se afasta 64 blocos ou se teleporta: para perto do Marco da vila ou, sem ele, da cama. Sem casa, espera o assobio. Presa com laço, fica onde está. Em casa continua à vista e pode morrer.
- Não vem no meio da luta, na arena, sem espaço ou com alguém montado. 10 segundos entre um assobio e outro. Tudo na seção `assobio` da config. Página nova no livro: "O assobio".
- No código: `assobio/Estabulo.java` guarda uma ficha por montaria, com um número que barra cópias antigas; nada duplica.

Novidades da v0.58.0:
- Bichos de enfeite, só para dar vida ao cenário: passarinhos (4 cores, por bioma), corujas (à noite, nas taigas e na floresta negra), gaivotas (praias e mares) e cogumelos vivos (floresta negra e campo de cogumelos). Sem carta, sem contrato e sem dobrão.
- Borboletas, vaga-lumes, libélulas e bandos no céu são só efeito visual: existem apenas na tela, não contam como criatura e seguem a opção Partículas do jogo.
- Peso: os enfeites têm limite próprio (`Bichos.ENFEITE`), não calculam caminho nem empurram uns aos outros, e somem de longe. Na config, `bichos.enfeites` (0 a 12) e `bichos.visuais` (0 a 200%); zero desliga.
- No código: `bicho/Enfeite.java` e `bicho/cliente/`. O filme e a medição com e sem saem de `teste/CenaEnfeites.java` (`[fotos: enfeites]`).

Novidades da v0.57.0:
- Os bichos pequenos andam de verdade: caranguejo, tatu-bola, marreco, esquilo, pinguim, escorpião e ratazana ganharam juntas nas pernas, e o pé fica firme no chão enquanto o corpo avança. Antes o balanço encolhia com a velocidade, e bicho lento parecia deslizar.
- Parados, também se mexem: o caranguejo come com as pinças, o tatu fareja, o marreco cisca e arruma as penas, o esquilo senta para roer, o pinguim sacode as asas.
- O tatu se enrola aos poucos em vez de virar bola de repente, o marreco bate as asas ao cair, e na água o marreco rema e o pinguim nada deitado. O escorpião desenrola o rabo por cima da cabeça, e o caranguejo vira de frente para beliscar.
- Javali, lebre, capivara, auroque, crocodilo, aranha e outros bichos grandes balançam o corpo e a cabeça no ritmo das patas. Vida, dano e velocidade não mudam.
- No código: `client/PassosBicho.java`; as juntas saem de `tools/arte/bichos.py`.

Novidades da v0.56.0:
- O mod inteiro fala português, mesmo com o Minecraft em inglês ou em qualquer outro idioma: charadas dos contratos, Mapa-Charada, habilidades dos itens, cartas, falas e telas.
- "Boss" virou Chefão, "set" virou conjunto e o Orc Berserker agora é o Orc Furioso.
- No código, só o `pt_br.json` vale. O jar leva uma cópia dele como `en_us.json`; um teste confere.

Novidades da v0.55.0:
- Liga Dourada dos Exilados: bloco novo, o metal dourado das naves, com um losango de cristal. Só enfeite: não vira ouro nem entra em receita.
- As naves que já existem trocam o ouro (ou o favo de mel) pelo bloco novo quando alguém chega perto. Muda só o que faz parte da nave, uma vez por pedaço do mapa; ouro de jogador fica como está.

Novidades da v0.54.0:
- Casa do Colecionador: cartas, armas e armaduras expostas agora ficam dentro da Vitrine, um vidro com cantos de ouro que ninguém quebra. Picareta, explosão e pistão não a tiram do lugar.
- Vale também para as casas que já nasceram: a troca é feita sozinha quando alguém chega perto. Peça que já saiu de lá não volta.

Novidades da v0.53.0:
- Nenhuma construção do mundo dá mais bloco de valor de graça: saem o ouro (a nave dos Exilados tinha 72 blocos), a esmeralda, a obsidiana chorona, a rocha negra dourada e a mesa de encantamento. No lugar entram favo de mel, cobre cortado, terracota esmaltada, osso e pedra. O ferro das ferrarias continua. Vale em terreno novo.
- Os baús das cidades, das casas soltas e das tavernas têm insumos do povo que mora ali: o material dele, comida, matéria-prima e às vezes Dobrões. Vale também para os baús ainda fechados de mundos antigos.

Novidades da v0.52.0:
- O Colecionador: Valdrik mora numa casa perdida pelo mundo, com cartas, armas e armaduras expostas em vidro. Fundir 3 cartas iguais e retirar cartas de armas e peças agora se faz falando com ele. A tela, as contas e as cartas são as mesmas.
- A casa aparece em quase todo terreno, só em partes do mundo ainda não exploradas. A mais próxima costuma ficar entre 200 e 600 blocos.
- Bússola do Colecionador: leva até a casa mais próxima. Bússola no centro, ouro dos lados, ametista em cima e embaixo, papel nos cantos.
- Bancada de Cartas: não se fabrica mais. As que já existem ficam de enfeite e dizem onde é a casa; na mesa de trabalho, viram a bússola. Ela nunca guardou itens, então nada se perde.

Novidades da v0.51.0:
- Tavernas de mercenários: cinco tipos, cada um com três povos que não são inimigos. Caneca Rachada (orc, goblin, elfo), Brasa do Brejo (kobold, lizardfolk, elfo), Última Estrela (anão, exilado, elfo), Presa e Escama (orc, lizardfolk, anão) e Beco dos Sem-Bandeira (goblin, kobold, exilado).
- Os guerreiros de elite saem do quadro das cidades e passam para as tavernas: fale com qualquer mercenário para contratar. Preço, reputação, 1 hora de contrato e limite não mudam. Os comuns continuam na cidade.
- No quadro da cidade, o guerreiro de elite mostra a taverna mais próxima com gente do povo dele, com distância e direção.
- Tavernas só nascem em terreno ainda não explorado. Os mercenários da taverna não brigam, não se ferem e não saem do salão. Contratos já pagos seguem até o fim.
- Página nova no livro: "Tavernas de mercenários".

Novidades da v0.50.0:
- Construtor: o terreno agora tem de estar plano. Se não estiver, a sombra fica vermelha, com o que tapar em azul e o que tirar em vermelho. Usar prende o lugar, e o jogador nivela com os blocos que quiser. Plano o chão, agachar e usar contrata.
- Bloco trabalhado (pedra talhada, tábua) posto no chão fica como está; terra e pedra natural dão lugar ao piso. Porão embaixo de chão firme também fica.
- Entrada: a sombra já começa com ela virada para o jogador, uma seta mostra onde fica e atacar gira para os quatro lados.
- Esquadro, o nível do construtor de cada povo: ferro (obras pequenas, 4 blocos por segundo), ouro (30 Dobrões, até as médias, 8) e diamante (mais 60, todas, 12). Melhora no Marco, vale para a vila toda, e obras já contratadas continuam.
- Na config, `vila.esquadro_de_ouro` e `vila.esquadro_de_diamante`. Página nova no livro: "Lugar e entrada".

Novidades da v0.49.0:
- Guerreiros pagos, companheiro da trompa, construtor e moradores da vila têm nome próprio, do jeito do povo deles. Aparece ao olhar de perto, como o de uma etiqueta, e não se repete entre os seus.
- O nome não muda: o guerreiro guarda o dele até o fim do contrato, e cada povo manda sempre o mesmo construtor para a sua vila. Uma etiqueta do jogo troca o nome, e a troca fica.
- Quem já estava contratado ou morando na vila ganha nome ao entrar no mundo. A aba Moradores mostra o nome de quem vive em cada casa.

Novidades da v0.48.0:
- Moradores na sua vila: com reputação 100 com um povo e uma casa pronta, 30 Dobrões trazem um morador. Qualquer povo aceita qualquer casa, até povos inimigos entre si.
- Ele abre a loja do povo dele na sua vila, com preço de Aliado e os itens só de aliado. Para quem cair abaixo de 70, a loja fecha até recuperar.
- De noite ele volta para casa, e nela se cura aos poucos. Se morrer, a casa fica vazia e é preciso chamar outro.
- Tudo na aba Moradores do Marco. Na config, `vila.preco_do_morador` e `vila.reputacao_do_morador`. Página nova no livro: "Moradores".

Novidades da v0.47.0:
- Marco da Vila: bloco novo que marca a sua vila, 48 blocos para cada lado. Cada jogador tem uma, e o dono divide com quem estiver por perto pelo botão "Dividir".
- Construtor: Aliados de um povo contratam, no Marco, 40 construções dos sete povos. A sombra no chão mostra onde vai ficar, verde se cabe e vermelha se não.
- Mão de obra: 24 Dobrões a pequena, 48 a média e 96 a grande. Materiais em seis famílias (qualquer madeira é madeira), entregues da mochila ou de baús encostados no Marco. Cancelar antes de completar devolve tudo.
- O construtor limpa o mato, firma a base e ergue bloco por bloco com alguém da vila por perto. Não mexe em nada que alguém construiu. Os baús chegam vazios, e minério e blocos de valor viram pedra.
- Quatro construções novas dos exilados: abrigo, farol, estufa e observatório.
- Tudo se ajusta na seção `vila` da config. Capítulo novo no livro: "A sua vila".

Novidades da v0.46.0:
- Guerreiros pagos: o quadro de recompensas ganhou a aba Guerreiros. Amigos do povo contratam os comuns por 10 Dobrões; Aliados, os de elite por 20.
- O contrato dura 1 hora de jogo com você conectado. Sozinho, até 2 guerreiros; com mais gente no mundo, 1 por pessoa. Se ele cair, o contrato acaba.
- Eles entram na arena com você e mudam de dimensão junto. Os golpes deles chamam a atenção do Campeão ou do boss, e só não enfrentam o Campeão do próprio povo.
- Comida na mão cura o guerreiro; mão vazia mostra a vida e o tempo que falta. O que ele vence conta como seu.
- Jogadores e quem luta ao lado deles não se ferem mais, o que inclui o companheiro da trompa.
- Curupira: perto da divisa entre duas matas, vencer ou dar a oferenda às vezes acertava a conta da mata errada. Corrigido.
- Tudo se ajusta na seção `contratados` da config. Página nova no livro: "Guerreiros pagos".

Novidades da v0.45.0:
- Carta da Ratazana (armaduras e escudo): 10% a 40% de chance de o minério render em dobro. As peças somam até 100%. O detrito ancestral rende uma sucata de netherita a mais.
- Carta do Escorpião (armaduras e escudo): a Picareta do Eco alcança de 2 a 6 blocos a mais por peça, até 24.
- As duas caem 3 vezes mais que as outras cartas (config `vezes_nas_pragas`). Kobolds vendem a da Ratazana e anões, a do Escorpião, por 10 Dobrões. Moradores antigos atualizam a lista ao abrir a loja.
- No Nether, a Picareta do Eco avisa quantos detritos ancestrais ouviu e a que distância está o mais perto, e eles piscam em laranja.
- Trava contra fazenda: minério recolocado, empurrado por pistão, tirado com toque suave ou por máquina não rende a mais.
- Página nova no livro: "Minerar melhor".

Novidades da v0.44.0:
- Portal: dois blocos feitos só para ele substituem o bloco de netherita e a obsidiana chorona. Pedra do Juramento (1 lingote de netherita, 4 blocos de lápis-lazúli e 4 Dobrões) e Pedra do Pranto (1 obsidiana chorona, 4 ametistas, 2 Ossos Malditos e 2 Lascas de Prisma). Portal já montado do jeito antigo continua valendo.
- Armas dos cinco primeiros povos mais fortes: Adaga Goblin 6, Martelo Kobold 8, Lança Lizardfolk 8, Machado Anão 9, Espada Élfica 8, e as armas dos guerreiros deles na mesma medida. Os guerreiros e Campeões que usam essas armas continuam batendo igual.
- O Emblema não se gasta mais: volta para você depois da receita.
- Monstro do jogo deixa Dobrão 25% das vezes, em vez de 10%.
- A Bancada de Cartas funde 3 cartas iguais, em vez de 5.
- Campeões, bosses e o Guardião ganham 60% a mais de vida para cada jogador além do primeiro que entrar na luta. Sozinho, nada muda. Na config, `lutas.vida_por_jogador_a_mais`.
- O ataque dos guerreiros e Campeões no livro e na carta agora conta a arma na mão.

Novidades da v0.43.1:
- A moeda agora se chama Dobrão. Quem já tinha Vintém continua com as mesmas moedas, só muda o nome.
- Esmeralda não vira Dobrão: os elfos deixaram de comprar maçã, que o fazendeiro do jogo vende por esmeralda, e passaram a comprar bagas doces. Um teste confere todas as trocas dos aldeões contra as lojas dos povos. As trocas dos aldeões não mudaram.

Novidades da v0.43.0:
- Dobrão, a moeda dos povos: bronze batido a martelo, com um furo no meio. Substitui a esmeralda nas lojas, missões, contratos, peles, defesa de cidades, mediação e no rival. Os preços continuam os mesmos. Os aldeões do jogo seguem com esmeralda, e uma não vira a outra.
- Cai de quem você vence em luta: 10% de chance em monstro do jogo (1), 40% em guerreiro ou monstro do mod (1 a 3 ou mais, pela vida), e sempre de Alfas, feras de contrato, Campeões (10 a 14), bosses e Guardião (20 ou mais).
- Trava contra fazenda: bicho manso e gerador de monstros não deixam nada, máquina não recebe, inimigo comum rende até 24 vezes por dia do jogo e cada morador compra a mesma coisa 3 vezes por dia. Tudo na seção `moeda` da config.
- Moradores de mundos antigos trocam a lista de preços sozinhos ao abrir a loja. Se você tinha mudado `reputacao.mediacao_esmeraldas` ou `contratos.esmeraldas` na config, os nomes agora terminam em `dobroes`.

Novidades da v0.42.0:
- As outras cinco feras de contrato ganharam corpo próprio, e o desenho de cada uma dá uma pista da fraqueza. A luta não mudou.
- Quebra-Cerca arrasta um pedaço de cerca e tem flechas velhas no lombo. Velho Mordida carrega nas costas o barco que afundou, a âncora e as linhas de pesca. A Viúva de Vidro é transparente e já está trincada. A Raiz Negra é uma árvore queimada por dentro, com machados cravados. O Conde sem Reino leva o trono nas costas, o sino no peito e o ouro da coroa derretido no crânio.

Novidades da v0.41.0:
- Sete bichos pequenos que só combinam com o lugar onde vivem, sem ligação com povos, reputação ou contratos: Caranguejo (praia e mangue), Tatu-bola (savana), Marreco (rio e pântano), Esquilo (floresta), Pinguim (praia gelada e gelo), Escorpião (deserto e ermos, à noite) e Ratazana (cavernas).
- Cada um tem um jeito: o caranguejo belisca de volta, o tatu vira bola e só leva um quarto do dano, o esquilo foge e sobe em árvore, o escorpião envenena por 3 segundos e a ratazana foge de gato.
- Pata de Caranguejo, crua e assada, que também serve no Espetinho Goblin.
- Na config, `bichos.nascem` e `bichos.pragas` desligam o nascimento deles.

Novidades da v0.40.0:
- Carnes de caça: Auroque, Javali, Crocodilo, Aranha de Cristal e Troll deixam carne própria, crua e assada (fornalha, defumador ou fogueira).
- Sete pratos que misturam a caça com ingredientes do jogo, cada um com um bônus: Ensopado do Acampamento, Moqueca do Brejo, Caldo de Cristal, Espetinho Goblin, Torta Anã, Pão de Viagem Élfico e Assado de Troll.
- Banquete dos Povos: uma mesa com 8 porções para comer junto antes de uma luta grande.
- Capítulo novo no livro, "Vida no campo", e uma missão.

Novidades da v0.39.1:
- Rasga-Monte com corpo próprio: um gigante faminto da serra, com caveira de carneiro e um chifre quebrado, costelas de fora, lajes de pedra nas costas e os crânios do rebanho na cintura. O pelo seco é o que pega fogo. A luta não mudou.

Novidades da v0.39.0:
- Rival: o guerreiro que mata você ganha nome e patente, vai embora e volta uns 25 minutos depois, mais forte, com escolta e lembrando do que aconteceu. Cada vitória dele é uma patente, de Soldado a Senhor da Guerra.
- Quase morto, ele foge por 8 segundos. Se escapar, volta com a cicatriz do que quase o matou (fogo, flecha, lâmina ou magia), e esse tipo de golpe passa a valer metade. Depois de duas fugas, luta até o fim.
- Deixa a arma, dobrões, a carta do tipo dele e a Insígnia do Rival, que se vende no quadro de um povo que não seja amigo do dele.
- Valores na seção `rival` da config. Para testar: `/povos rival <guerreiro> <patente>`, `/povos rival voltar` e `/povos rival esquecer`.

Novidades da v0.38.0:
- Contratos de fera: cada quadro ganhou um cartaz especial, trocado a cada 4 dias do jogo, com uma fera de nome próprio e uma charada em versos. Resolver a charada faz a fera aparecer, ali mesmo ou no fim de um rastro com três pistas.
- Seis feras: Rasga-Monte, Viúva de Vidro, Velho Mordida, Quebra-Cerca, Raiz Negra e Conde sem Reino. O couro delas segura 40% do dano, menos o da fraqueza, que está no livro.
- Paga 24 dobrões, 30 de reputação e a carta rara garantida. Quem estiver junto com o mesmo cartaz também recebe.
- Valores na seção `contratos` da config. Para testar: `/povos contrato <fera>`.

Novidades da v0.37.0:
- Devorador: um filhote do tamanho de um cachorro aparece perto dos rebanhos, no máximo um por vez. A cada 4 bichos que come ele sobe um estágio, até o quinto. Cedo é fácil e não rende quase nada; adulto é um quase-chefe com a barriga cheia de tesouros.
- Do terceiro estágio em diante ele suga tudo o que está na frente. Jogue baiacu, olho de aranha, batata venenosa, magma ou dinamite para ele engasgar e apanhar em dobro.
- Adulto, vai para a cidade mais próxima, come por 5 minutos e some com o prêmio.
- Bucho sem Fundo (guarda comida e alimenta sozinho) e Maça de Dentes (fica mais forte com as mortes).
- Valores na seção `devorador` da config. Para testar: `/povos devorador <estágio>`.

Novidades da v0.36.0:
- Auroque das Brumas: manada nas florestas frias. Bater em um chama todos; os adultos cercam o bezerro e o maior investe. A trompa dele faz a manada seguir você e atropelar o que você atacar.
- Lebre Galhada: rara, corre mais que você, desvia de flecha e imita um creeper nas suas costas. Só cai em laço com cenoura dourada. O pé dá sorte e aumenta a queda de cartas.
- Capivara do Brejo: perto dela nenhum monstro comum ataca você, e na água ao lado dela a vida volta devagar. Quem mata uma perde a paz por um dia.
- Faca de Esfolar: pele comum, boa ou perfeita, conforme o número de golpes. Armadilha de Laço: pega vivo bicho pequeno ou enfraquecido.
- O quadro de missões compra pele e bicho vivo: use nele com o item na mão. Valores na seção `feras` da config.

Novidades da v0.35.0:
- Curupira: conta os bichos mortos em cada floresta, selva ou taiga. Primeiro assobia, depois as pegadas enganam, os bichos somem e ele vem. Oferenda acalma, e quem respeita a mata ganha o Assobio que o chama para ajudar.
- Boitatá: cobra de fogo do pântano. De longe parece uma luz andando. Só ataca quem leva fogo na mão.
- Escama de Boitatá: tocha que queima debaixo da água, lanterna que deixa ver no escuro e combustível de fornalha.

Novidades da v0.34.0:
- Casco-Ilha: jabuti do tamanho de um morro, com árvore e ruínas nas costas. Anda pelos campos abertos, não ataca ninguém e dá para subir nele pelos cipós enquanto ele caminha.
- Do alto, um mapa com as cidades próximas. No altar, uma cópia de uma carta, uma vez por Casco-Ilha. Quem bate demais no casco é derrubado.
- Fruto do Colosso, da árvore dela: a montaria cresce para sempre e ganha bagagem, o companheiro fica gigante por 1 minuto, o inimigo cresce e deixa o dobro.

Novidades da v0.33.1:
- Guardião da Caverna com corpo novo: queixo enorme com presas, chifres largos de touro, couraça com fileiras de espinhos, braços até o chão e rabo curto.

Novidades da v0.33.0:
- Uma ferramenta por povo, com receita que mistura o material dele com itens do jogo. Só monta quem já foi Amigo do povo (a do coveiro se aprende negociando com ele).
- Boneco de Sucata (atrai monstros e explode), Picareta do Eco (minérios brilham através da pedra), Arpão de Corda (puxa itens, bichos, amigos e o barco), Marreta de Túnel (3x3), Semente Trepadeira (escada ou ponte por 1 minuto), Boleadeira (prende quem foge), Pá do Coveiro (mostra onde você morreu) e Arpéu de Prisma (puxa e deixa pendurado).
- Mapa-Charada: três versos no lugar do X. A cova só abre com a Pá do Coveiro.
- Valores na seção `ferramentas` da config, incluindo `precisa_aprender`.

Novidades da v0.32.0:
- Guardião da Caverna: mora em covis raros no fundo do mundo, longe uns dos outros como as Cidades Antigas. Bate com os dois punhos no chão (pule), derruba o teto e segura a primeira flecha ou magia a cada 5 segundos.
- Vencido, volta em 2 horas de mundo aberto, mais forte a cada vitória. Uma barra perto do ninho mostra quanto falta, a brasa do ninho cresce, e quem lutou recebe um aviso quando ele renasce.
- Deixa o Aegis, que segura a morte uma vez como o Totem da Imortalidade, e da segunda vitória em diante o Queijo do Guardião, que devolve a vida inteira.
- Aliado dos dois lados não entra mais na briga: um elfo ficava contra goblin ou anão quando era chamado para ajudar.
- Bússola do Covil: bússola, 4 Lingotes Rúnicos e 4 blocos de magma. Mostra a distância e a altura.
- Valores na seção `guardiao` da config. Para testar: `/locate structure povosdomundo:covil_guardiao`.

Novidades da v0.31.0:
- Alfas: uma em cada 60 criaturas selvagens do mod nasce gigante (monstros de 1,5 a 2,5 vezes, montarias de 1,25 a 1,5), com olhos em brasa, mais vida e golpes que jogam longe.
- Com pouca vida o monstro Alfa cansa: suba nas costas dele com o botão direito e jogue-o contra paredes e outros monstros por 20 segundos.
- Deixa mais itens, mais experiência, quatro vezes mais chance de carta e o Troféu do Alfa, um pedestal com a miniatura dele. O maior de cada espécie fica no Livro dos Povos.
- Valores na seção `alfas` da config. Para testar: `/povos alfa <criatura> [tamanho]`.

Novidades da v0.30.0:
- Reputação com cada povo (menos os mortos-vivos), de Inimigo a Aliado. A tecla K abre a lista; a barra aparece na tela quando muda. Todos os valores ficam na seção `reputacao` da config.
- Quadro de recompensas e caixa de entrega a uns 20 blocos de cada cidade, também nas de mundos já criados, com três missões por dia e área neutra em volta.
- Presentes, mediação por um povo amigo e Bandeira de Paz (15 segundos de trégua) para quem virou inimigo.
- Amigos têm desconto e são defendidos pelos guardas. Aliados compram itens exclusivos e a trompa que chama um companheiro.
- As trocas esgotadas dos moradores voltam a cada dia. Para testar: `/povos reputacao <povo> <pontos>`.

Novidades da v0.29.0:
- Sons próprios: vozes para os oito povos, monstros, montarias e bosses, mais trompa de invasão, horda, rugidos, corrente, gelo, raízes e orbes. São 85 sons com legenda. Tudo é criado por `tools/arte/sons.py`, sem gravações de terceiros.

Novidades da v0.28.0:
- Alianças: guerreiros de povos inimigos se atacam ao se ver, e os amigos se ajudam. Elfos se dão com todos os vivos; os mortos, com ninguém.
- Invasões: um povo inimigo ataca a cidade em que você está, em 3 ondas, com capitão, reforço de um povo amigo e prêmio para quem defende. Nada é destruído.
- Hordas: à noite, longe das cidades, os mortos vêm atrás de você.
- Tudo começa depois do primeiro Campeão. Frequência e alianças ficam na seção `guerra` da config. Para testar: `/povos invasao [povo]` e `/povos horda`.

Novidades da v0.27.0:
- Armaduras completas dos oito povos (32 peças), com bônus ao vestir as quatro.
- Oito materiais, deixados pelos guerreiros e vendidos pelos moradores, e oito bússolas que apontam para a cidade mais próxima de cada povo.
- Receitas das armaduras, das bússolas e das 25 armas de classe, sempre misturando itens do mod e do jogo.

Novidades da v0.26.0:
- Montarias e armas redesenhadas: mais rústicas, com rachaduras, ferrugem e mais cores.

Novidades da v0.25.0:
- Crocodilo gigante, montaria dos lizardfolk: pântanos e mangues, doma com peixe cru. Lento na terra e o mais rápido na água; mergulha para onde você olha e morde com a tecla de pulo.
- Dragonete, montaria dos kobolds: voa por uns 25 segundos e descansa no chão. Nasce do Ovo de Dragonete, raro, que choca em cima de um bloco de magma.
- O ovo pode vir do Campeão kobold (35%) ou de uma Aranha de Cristal (1,5%). Um casal de dragonetes também deixa um ovo, já com a herança dos pais.

Novidades da v0.24.0:
- Montarias de terra: lobo gigante (taiga e floresta escura), cervo real (florestas claras e prados), corcel ossudo (catacumbas) e o javali de guerra, que agora também pode ser domado.
- Doma com a comida favorita, usa a sela do jogo e abre a bagagem com o jogador agachado. A sela ganhou receita: 5 couros, 1 linha e 2 cobres.
- Tecla de pulo: arrancada do lobo, investida do javali, salto alto do cervo. O corcel anda no fundo da água.
- Filhotes herdam a cor de um dos pais e ficam perto da média deles em vida, velocidade e pulo, com chance de sair melhores. O corcel não procria.
- Jakiro entrou na história: missão opcional entre os Campeões e o portal. Vencido, ele conta onde estão os outros deuses.
- Capítulo novo no livro e três missões novas.

Novidades da v0.23.0:
- O último inimigo: o Invoker, chamado no Overworld. 1.000 de vida (aguenta como 1.200), três orbes (Quas, Wex e Exort) e dez magias. A combinação das orbes avisa o que vem.
- Três fases: magias de uma cor só; com 60% da vida, as dez, e o Tornado puxa o Meteoro; com 25%, duas seguidas.
- História nova no livro e nas missões: os bosses da arena eram os deuses dos povos. O Lich conta a verdade ao ser vencido e deixa o Testemunho.
- Altar dos Povos: com o Testemunho na mão e os 8 Emblemas na mochila, a céu aberto, chama o Invoker. Nada é gasto.
- Prêmios: as três orbes, que viram o Cajado das Três Orbes (muralha, tornado e meteoro), e a carta do Invoker (53 no total).
- Os Emblemas perderam a receita provisória: agora só os Campeões deixam.

Novidades da v0.22.0:
- Forja dos Povos: bloco novo que melhora armas, armaduras e o escudo do mod até o nível 5, com minérios. Receita: 3 ferros; cobre, bigorna,
  cobre; 3 ardósias profundas. A melhoria nunca falha e guarda cartas, encantamentos e raridade. A descrição do item mostra as estrelas.
- Custos: nível 2 = 5 ferros + 5 carvões; 3 = 5 ouros + 10 redstones; 4 = 5 diamantes + 10 lápis-lazúlis; 5 = 1 netherita + 5 diamantes.
- Efeito total: armas +10%, +20%, +35% e +50% de dano (nos arcos, na flecha; vale também para o gancho e a esfera de gelo lançados);
  armaduras +0,5, +1, +1,5 e +2; escudo +25%, +50%, +75% e +100% de durabilidade. Números em `forja/Melhoria.java`.
- Página nova no livro e uma missão nova no FTB Quests.

Novidades da v0.21.0:
- O Ender Dragon agora é o Jakiro, o dragão de duas cabeças: metade fogo, metade gelo. Tudo o que o jogo faz com ele continua valendo
  (cristais, voo, ovo, portal, conquistas, renascimento e frascos com o sopro). O nome na barra também muda.
- Sopro: pousado, uma cabeça de cada vez. O fogo queima por 5 segundos; o gelo deixa lento e congela. Voando, as bolas são de magma ou
  de gelo, e a nuvem no chão tem o mesmo elemento. As duas cabeças recebem o dano inteiro.
- Carta do Jakiro (52 no total): cada golpe queima ou gela. Cai sempre, ao lado da fonte do Fim. Página nova no livro, no capítulo da arena.

Novidades da v0.20.0:
- Nome do lugar: ao chegar em uma cidade, o nome dela aparece no alto da tela, na cor do povo. São 10 nomes por povo, escolhidos pelo
  lugar em que a cidade nasceu: a mesma cidade tem sempre o mesmo nome, para todos. Vale também para mundos já criados e para a arena.
  O título só volta depois de sair e entrar de novo. Cidades montadas com `/place` não têm título. Nomes em `tools/arte/lugares.py`.

Novidades da v0.19.0:
- Lich, o boss do quinto e último portão (900 de vida). O selo 5 responde a quem já venceu o Lone Druid. Com ele, os cinco portões
  têm dono.
- Chão gelado: um anel branco aparece embaixo de cada jogador; 1,4 segundo depois o círculo congela, prende quem ficou e continua
  liso por 8 segundos. O gelo só aparece na tela: os blocos da arena não mudam.
- Esfera: persegue e ricocheteia de jogador em jogador (com um só, volta no Lich e parte de novo), cada vez mais rápida. Um golpe
  ou uma flecha nela a manda de volta e tira 40 de vida dele. Pilares a quebram.
- Nova: empurra quem fica colado nele. Fúria na metade da vida: congela também o chão em volta dele e a esfera ricocheteia mais.
- Prêmios garantidos: carta do Lich (cada golpe deixa lentos o alvo e os monstros colados nele) e 2 ou 3 Corações Gélidos.
- Armas: Cajado do Inverno (o botão direito lança a esfera, que passa por até 5 monstros) e Foice da Geada (dano 18; o botão direito
  prende os monstros em volta por 3 segundos, menos bosses).
- Página no Livro dos Povos e 2 missões novas (40 no total).

Novidades da v0.18.0:
- Lone Druid, o boss do quarto portão (750 de vida). O selo 4 responde a quem já venceu a Mirana.
- Urso: luta ao lado dele e investe em linha reta. Derrubar o urso tira 75 de vida do druida e o deixa parado por 3 segundos; 25
  segundos depois ele chama outro. Raízes: o chão racha embaixo de cada jogador e, 1 segundo depois, prende quem ficou no círculo.
  Na metade da vida ele mesmo vira urso, maior, mais rápido e com investida.
- Prêmios garantidos: carta do Lone Druid (8% de chance por golpe de chamar um urso por 15 segundos) e 2 ou 3 Garras Ancestrais.
- Armas: Cajado do Urso (o botão direito chama um urso que luta com você por 30 segundos) e Garras do Urso (dano 10, rápidas; o
  botão direito dá força e velocidade por 8 segundos).
- Página no Livro dos Povos e 2 missões novas (38 no total).
- Correção: o golpe comum do Pudge e do Axe somava o dano da arma ao ataque mostrado na carta. Agora vale só o da carta (18 e 20).

Novidades da v0.17.0:
- Mirana, a boss do terceiro portão (650 de vida), montada em um felino. O selo 3 responde a quem já venceu o Axe.
- Ronda: cavalga em volta do alvo e atira. Salto: quando alguém encosta, o felino salta para o lado mais vazio da praça e depois
  fica cansado por alguns segundos, a hora de bater. Flecha da lua: a linha do tiro acende no ar antes de sair; atordoa, e dói mais
  quanto mais longe voar; escudo, pilar ou um passo para o lado evitam. Fúria: 3 flechas em leque e saltos mais seguidos.
- Prêmios garantidos: carta da Mirana (a mais de 15 blocos, 25% de chance de atordoar por 2 segundos, menos bosses) e 2 ou 3
  Fragmentos Lunares.
- Armas: Arco da Lua (até 75% mais dano conforme a distância, e atordoa a mais de 20 blocos) e Lança do Luar (dano 12, alcance
  maior; o botão direito salta longe, e a queda desse salto não machuca).
- Página no Livro dos Povos e 2 missões novas (36 no total).

Novidades da v0.16.0:
- Axe, o boss do segundo portão (600 de vida). O selo 2 responde a quem já venceu o Pudge, com qualquer Emblema na mão.
- Provocação: ergue os braços, grita e arrasta quem estiver perto e à vista por 3 segundos, com a pele mais dura. Giro: a cada 4
  golpes de perto que leva (3 na fúria), gira o machado; faíscas avisam que falta um. Execução: salta sobre quem tem menos de 30%
  da vida; dá para sair de baixo, se curar ou usar o escudo.
- Prêmios garantidos: carta do Axe (derruba quem está com menos de 15% da vida, menos jogadores e bosses) e 2 ou 3 Lascas Rubras.
- Armas: Machado do Redemoinho (dano 16; o botão direito gira e fere todos em volta) e Machadinha do Provocador (dano 11; o botão
  direito chama os monstros e dá resistência por 6 segundos).
- Página no Livro dos Povos e 2 missões novas (34 no total).

Novidades da v0.15.0:
- Pudge, o primeiro boss da arena (500 de vida). Encoste um Emblema no selo 1 para acordá-lo; o Emblema não é gasto e dá para
  lutar de novo quantas vezes quiser. Um boss de pé por vez.
- Gancho: gira a corrente, lança em linha reta e puxa quem pegar. Dá para sair da frente, bloquear com escudo ou usar pilares.
  Nuvem: gás em volta dele que envenena e deixa lento. Fúria na metade da vida: mais rápido, nuvem maior e mordidas que o curam
  em quem o gancho trouxer; bater nele faz soltar.
- A vitória fica gravada em cada jogador que participou e libera o selo 2.
- Prêmios garantidos: carta do Pudge, com moldura de boss (20% de chance de puxar o alvo), e 2 ou 3 Elos Malditos.
- Armas acima do nível dos povos, feitas com os elos: Cutelo do Açougueiro (dano 14) e Gancho do Açougueiro (dano 10; o botão
  direito lança o gancho a até 16 blocos).
- Capítulo da arena no Livro dos Povos e 2 missões novas (32 no total).

Novidades da v0.14.0:
- Pedras Rúnicas: cada um dos 8 Campeões passa a deixar a do seu povo, junto com o Emblema.
- Portal dos Povos: moldura em pé de 10 blocos, sem os cantos (as 8 pedras, um bloco de netherita e uma obsidiana chorona).
  Acende com qualquer Emblema, que não é gasto. De baixo para cima: goblin, lizardfolk e anão de um lado; kobold, orc e
  morto-vivo do outro; elfo e exilado no topo. O desenho está no Livro dos Povos.
- Arena, dimensão nova: ilha no vazio com 5 portões lacrados, um tema para cada boss que vem. Ninguém quebra nem constrói nela
  (menos no criativo), e quem cai volta ao centro com 3 corações a menos. O portal ao sul leva de volta.
- 2 páginas no Livro dos Povos e 2 missões novas (30 no total).

Novidades da v0.13.0:
- Exilados, o último povo antes do portal: Vindicante, Sentinela, Caçador, Curandeiro e o Campeão Comandante da Nave. São poucos,
  fortes e pacíficos. O Curandeiro ergue o cajado e cura os feridos do povo dele em volta.
- Nave de cristal caída na neve: porão, enfermaria, motor e ponte, com cratera, destroços, oficina e a prisão que se soltou na queda.
  Estilhaços menores aparecem também nos picos gelados. Testar: `/place structure povosdomundo:cidade_exilado`.
- Aranhas de cristal também na neve, em volta da nave.
- Armas: Martelo de Prisma, Lança de Prisma, Arco de Prisma e Cajado da Luz. Emblema dos Exilados.
- 5 cartas novas e os 3 últimos atributos: alcance, colecionador (mais chance de carta) e mineração. Os 24 atributos funcionam.
- Capítulo no Livro dos Povos e 3 missões novas (28 no total).

Novidades da v0.12.0:
- Mortos-vivos, o segundo povo de fora do pacto e o primeiro hostil: Cavaleiro Sepultado, Carniçal, Arqueiro Ossudo, Necromante
  e o Campeão Rei da Cripta. Atacam jogadores e os outros povos, aparecem à noite em planícies e pântanos e queimam no sol.
- O Necromante ergue Carniçais durante a luta (no máximo 2 por perto; os erguidos não deixam itens nem experiência).
- Catacumbas: cemitério e cripta na superfície, dois andares embaixo da terra com 9 salas, dois presos e dois coveiros pacíficos
  que negociam. Testar: `/place structure povosdomundo:cidade_morto`.
- Armas: Montante da Tumba, Cutelo da Cripta, Arco de Ossos e Cajado das Almas. Emblema dos Mortos.
- 5 cartas novas e 4 atributos: caçador (dano em mortos-vivos), sabedoria (experiência), proteção contra flechas, queda leve.
- Capítulo no Livro dos Povos e 3 missões novas (25 no total).

Novidades da v0.11.0:
- Orcs, o primeiro povo de fora do pacto: morador, 4 guerreiros (guerreiro, berserker, caçador, xamã) e o Campeão Quebra-Crânios.
- Acampamento aberto na savana e nas badlands: tendas, forja, totem, cercado de javalis, prisão e arena de duelo.
  Testar: `/place structure povosdomundo:cidade_orc`.
- Patrulhas de 3 ou 4 orcs montados em javalis de guerra. Caçam monstros e só enfrentam quem as ataca.
  Frequência em `patrulha_orc_minutos` na config (0 desliga); biomas na tag `povosdomundo:terras_orc`.
- Armas: Machado Orc, Machado Duplo, Arco Orc e Cajado de Presas. Emblema Orc.
- 6 cartas novas e 4 atributos: dano crítico, arqueiro (só arcos e bestas), firmeza, proteção contra magia e fogo.
- Capítulo dos Orcs no Livro dos Povos e 3 missões novas no FTB Quests (22 no total). Quem já tinha o capítulo recebe só
  as missões novas; edições e progresso continuam.

Novidades da v0.10.0:
- Guerreiros lutam conforme a arma: espada, adaga, martelo/machado, lanca, cajado, arco, besta e zarabatana, com guarda, golpes alternados e arco que puxa.
- Cada povo anda do seu jeito; monstros tem golpes proprios (javali investe, aranha empina, crocodilo morde e sacode).
- Terremoto do Troll, raizes do Ent e golpe sismico dos Campeoes avisam antes (0,6 s com os bracos no alto).
- Armas prontas para o mod Better Combat (opcional).

Novidades da v0.9.0:
- Cartas também em armaduras e no escudo. As peças têm raridade e encaixes, como as armas, e podem cair de guerreiros (3%) e Campeões (35%).
- 10 atributos novos: perfuração, velocidade de ataque, crítico, roubo de vida, pilhagem, rapto, vida, regeneração, espinhos e respiração aquática.
  Várias criaturas mudaram de atributo; cartas já obtidas passam a valer o novo efeito.
- Livro dos Povos: enciclopédia com história, criaturas em 3D, cidades e cartas. O jogador recebe um ao entrar no mundo (ou livro + esmeralda).
  Textos em `tools/arte/guia.py`; índice em `com.povosdomundo.guia.GuiaConteudo`. As histórias existem só em português.
- Capítulo de 19 missões para o FTB Quests (opcional). É copiado uma vez para `config/ftbquests/quests/chapters/povosdomundo.snbt` e pode ser editado no jogo.
- Testar com o FTB Quests: `gradlew runClient -Pftb`.

Novidades da v0.8.0:
- Bancada de Cartas (papel, ametista, ouro e tábuas): funde 5 cartas iguais e retira cartas das armas. A bancada comum não faz mais isso.
- Botão direito com a carta na mão abre a carta em tela cheia, com a criatura em 3D.
- Fotos automáticas das telas no GitHub: workflow "Fotos das telas".

Novidades da v0.7.0 (cartas):
- Cada monstro e guerreiro tem sua carta (dano, armadura ou velocidade), em 4 níveis. 5 iguais viram 1 do nível seguinte.
- Campeões têm carta própria, com efeito único.
- Armas têm raridade: comum (0 encaixes), rara (1), épica (2) e lendária (3). Fabricada sai comum; guerreiros e Campeões carregam as melhores.
- Encaixar: segure a carta no inventário e clique com o botão direito na arma.
- Cartas do mesmo atributo não somam na mesma arma; uma de nível maior troca de lugar com a antiga.
- Chances em `config/povosdomundo-cartas.toml`. Código isolado em `com.povosdomundo.cartas`; arte em `tools/arte/cartas.py`.
- Armas que aceitam cartas: tag `data/povosdomundo/tags/items/armas_com_encaixe.json`.
- Testes automáticos no GitHub: `gradlew runGameTestServer`.

Novidades da v0.6.0:
- Cidades refeitas sem grade: contorno irregular, lotes de tamanhos diferentes, caminhos curvos com calçamento claro e meio-fio,
  praça fora do centro, riacho com pontes (elfos e lizardfolk), hortas, currais, poços, bancos e árvores.
- Prisão em cada cidade com moradores de duas raças rivais e um animal. Nas de pedra, a alavanca ao lado da porta solta o preso.
- Barraca com um mercador visitante de outra raça em cada cidade.

Novidades da v0.5.0:
- 16 armas das classes (3D e 2D); guerreiros nascem armados, arqueiros atiram flechas, xamãs/magos lançam poções.
- 5 monstros selvagens, inimigos naturais de cada povo (atacam moradores, guerreiros e jogadores; moradores fogem deles):
  Javali Presa-de-Ferro (goblins, investida), Aranha de Cristal (kobolds, veneno + estilhaço), Crocodilo do Pântano
  (lizardfolk, anfíbio, mordida que prende), Troll da Montanha (anões, regenera no escuro, fraco ao sol, terremoto),
  Ent Corrompido (elfos, raízes que prendem, dano dobrado de fogo).
- 5 Campeões (chefes): barra de boss, golpe sísmico, fúria abaixo de 50% de vida, drop garantido do Emblema da raça.
- 5 Cidades muradas (uma por raça): grade 3x3 de construções, ruas, postes, torres, 4 portões, guardas e o Campeão.
  Testar: `/place structure povosdomundo:cidade_goblin` (kobold, lizardfolk, anao, elfos).

Novidades da v0.4.0:
- 20 guerreiros (4 classes por raça), neutros: defendem a vila de monstros e revidam ataques
  (opção `guerreiros_atacam_jogador` na config para deixá-los hostis)
- Animações: cauda balançando, orelhas mexendo, capas esvoaçando e pose de combate
- 33 construções: 7 élficas, 7 goblins, 6 kobolds, 6 lizardfolk, 7 anãs, cada raça no seu bioma

Testar: `/place template povosdomundo:<raca>/<nome>` (ex.: `povosdomundo:goblin/toca`) ou
`/locate structure povosdomundo:goblin_construcao` (kobold_, lizardfolk_, anao_, casa_elfica).

Novidades da v0.3.0:
- Moradores refeitos com esqueleto próprio por raça e 3 variações de roupa/acessório cada
- 3 casas élficas detalhadas: Casa do Artesão, Casa da Grande Árvore e Torre de Vigia

Novidades da v0.2.0:
- Itens 3D (martelo, machado, lança, escudo) e sprites 2D refeitos
- Armadura com modelo 3D próprio (asas, ombreiras, saiote, biqueiras)
- Moradores das 5 raças (Goblin, Kobold, Lizardfolk, Anão, Elfo) com trocas, e ovos geradores
- 3 casas élficas que aparecem sozinhas em florestas, com elfos morando dentro

Bosses e vilas completas ainda não estão incluídos.

Testar as casas: `/locate structure povosdomundo:casa_elfica` ou `/place template povosdomundo:elfos/casa_1` (casa_2, casa_3).

Arte: `python tools/arte/gerar_arte.py --previa previa.png` regenera modelos, texturas, casas e o arquivo GeneratedModels.java.

## Conteúdo

| Tier | Raça | Peça | Arma | Requisito |
|---|---|---|---|---|
| 1 | Goblins | Escudo | Adaga | – |
| 2 | Kobolds | Botas | Martelo-Picareta | Emblema Goblin |
| 3 | Lizardfolk | Calças | Lança | Emblema Kobold |
| 4 | Anões | Peitoral | Machado Rúnico | Emblema Lizardfolk |
| 5 | Elfos | Capacete | Arco Élfico | Emblema Anão |
| 6 | Orcs | (sem peça de set) | Machado Orc | Emblema Élfico |
| 7 | Mortos-vivos | (sem peça de set) | Montante da Tumba | Emblema Orc |
| 8 | Exilados | (sem peça de set) | Lança de Prisma | Emblema dos Mortos |

Os Emblemas não têm receita: só os Campeões deixam. Cada Campeão vencido deixa um.

Os valores de bônus e habilidades são ajustáveis em `config/povosdomundo-common.toml`, que é criado quando o jogo abre pela primeira vez.

## Compilar no PC

1. Instalar o JDK 17 (Temurin 17, em adoptium.net).
2. Abrir esta pasta no IntelliJ IDEA e esperar o Gradle sincronizar.
3. Testar: `gradlew runClient`
4. Gerar o mod: `gradlew build`. O arquivo sai em `build/libs/povosdomundo-0.15.0.jar`.
5. Copiar o `.jar` para a pasta `mods` do modpack (Forge 1.20.1).
