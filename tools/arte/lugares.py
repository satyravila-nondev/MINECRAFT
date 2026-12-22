"""Nomes das cidades de cada povo (10 por povo) e do que mais ganha titulo na tela. Os nomes proprios valem nos dois idiomas."""
NOMES = {   # povo: (subtitulo pt, subtitulo en, nomes)
    'goblin': ('Cidade dos Goblins', 'Goblin Town', ['Toca Torta', 'Remendópolis', 'Vila Ferrugem', 'Catalixo', 'Beco do Graxa', 'Sucatal', 'Dente Frouxo', 'Nariz Quebrado', 'Panela Velha', 'Trapaça Alta']),
    'kobold': ('Cidade dos Kobolds', 'Kobold Town', ['Veio Fundo', 'Lasca Violeta', 'Kizmak', 'Cristalíngua', 'Toca do Dragão', 'Picareta Cega', 'Drakmor', 'Poço Cintilante', 'Rabo de Cobre', 'Eco da Mina']),
    'lizardfolk': ('Cidade dos Lizardfolk', 'Lizardfolk Town', ['Águas Paradas', 'Ssarith', 'Juncal Velho', 'Casco Submerso', 'Lodo Manso', 'Maré Verde', 'Xalassi', 'Ninho do Mangue', 'Pedra da Cheia', "Olho d'Água"]),
    'anao': ('Cidade dos Anões', 'Dwarven City', ['Karn Dorum', 'Bigorna Alta', 'Forja Eterna', 'Pedra Nomeada', 'Barbaférrea', 'Thrumgar', 'Salão do Martelo', 'Dívida Paga', 'Portão de Granito', 'Brasa Funda']),
    'elfo': ('Cidade dos Elfos', 'Elven City', ['Sylwen', 'Folha Prateada', 'Elarion', 'Raiz Antiga', 'Vale Sereno', 'Ithariel', 'Copa Dourada', 'Ramo da Lua', 'Nascente Clara', 'Aelindor']),
    'orc': ('Acampamento dos Orcs', 'Orc Camp', ['Punho Rachado', 'Gorthak', 'Presa Vermelha', 'Tambor de Guerra', 'Roda dos Duelos', 'Urgash', 'Couro Duro', 'Pó Vermelho', 'Machado Fincado', 'Grito do Javali']),
    'morto': ('Catacumbas dos Mortos-vivos', 'Catacombs of the Undead', ['Sono Quebrado', 'Cova Real', 'Última Vigília', 'Morvath', 'Silêncio Fundo', 'Osso Branco', 'Trono Enterrado', 'Véu Cinzento', 'Vela Apagada', 'Nekhar']),
    'exilado': ('Nave dos Exilados', 'Ship of the Exiles', ['Estrela Partida', 'Aurora Caída', 'Último Voo', 'Prisma Errante', 'Farol de Cristal', 'Velaan', 'Luz Distante', 'Oshuren', 'Casco Radiante', 'Memória de Casa']),
}

TEXTOS = {'pt_br': {'lugar.povosdomundo.arena': 'Ilha dos Cinco Portões', 'lugar.povosdomundo.arena.sub': 'Do outro lado do portal'},
          'en_us': {'lugar.povosdomundo.arena': 'Isle of the Five Gates', 'lugar.povosdomundo.arena.sub': 'The other side of the portal'}}
for _povo, (_pt, _en, _nomes) in NOMES.items():
    assert len(_nomes) == len(set(_nomes)) == 10, _povo
    for _lang, _sub in (('pt_br', _pt), ('en_us', _en)):
        TEXTOS[_lang][f'lugar.povosdomundo.{_povo}.sub'] = _sub
        TEXTOS[_lang].update({f'lugar.povosdomundo.{_povo}.{i}': n for i, n in enumerate(_nomes)})
