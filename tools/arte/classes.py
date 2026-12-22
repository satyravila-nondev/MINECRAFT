"""
Classes de guerreiros: 4 por raca. Corpo da raca (mobs.py) + acessorios da classe + 2 paletas.
Os itens (arcos, espadas...) entram depois; aqui so o visual e os atributos.
"""
from mobs import C, Mob, mirrored, goblin, kobold, lizardfolk, anao, elfo, orc, morto, exilado


class WarriorSpec:
    def __init__(self, id, race, pt, en, desc, base, cubes, palettes, scale=None, hitbox=None,
                 health=24, damage=4, speed=0.3, armor=2, egg=(0x555555, 0xAAAAAA)):
        self.id, self.race, self.pt, self.en, self.desc = id, race, pt, en, desc
        self.base, self.extra, self.palettes = base, cubes, palettes
        self.scale, self.hitbox = scale, hitbox
        self.health, self.damage, self.speed, self.armor, self.egg = health, damage, speed, armor, egg

    def build(self):
        b = self.base()
        cubes = [c for c in b.cubes if c.variant is None]
        names = {(c.part, c.name) for c in cubes}
        for c in self.extra:
            assert (c.part, c.name) not in names, f'{self.id}: nome repetido {c.name}'
            names.add((c.part, c.name))
        pal = [dict(b.palettes[0], **p) for p in self.palettes]
        m = Mob(self.id, camel_id(self.id), b.pivots, cubes + self.extra, pal,
                scale=self.scale or b.scale, hitbox=self.hitbox or b.hitbox)
        m.spec = self
        return m


def camel_id(s):
    p = s.split('_')
    return p[0] + ''.join(x.title() for x in p[1:])


def pair(c, part):
    return [c, mirrored(c, part)]


ROT = (0, 0, 0, 0.22, 0, 0)   # inclinacao do tronco do goblin

# ==================================================================================
WARRIORS = [
    # ---------------------------------------------------------------- GOBLINS
    WarriorSpec('goblin_saqueador', 'goblin', 'Goblin Saqueador', 'Goblin Raider', 'Rápido e traiçoeiro, ataca com adagas.', goblin, [
        C('head', 'bandana', (-5.5, -7.5, -5), (11, 2, 9), 'band'),
        C('head', 'bandana_ponta', (-1, -7, 4), (2, 1, 3), 'band'),
        C('head', 'tapa_olho', (0.5, -5.5, -4.75), (3, 2, 1), 'black'),
        C('body', 'tiras', (-3.5, 1, -2.75), (7, 1, 1), 'brownleather', pose=ROT),
        C('body', 'faca_1', (-3, 6, -3), (1, 3, 1), 'goblinsteel'),
        C('body', 'faca_2', (-1.5, 6, -3), (1, 3, 1), 'goblinsteel'),
    ] + pair(C('right_arm', 'bracadeira', (-1.5, 3, -1.5), (3, 2, 3), 'brownleather'), 'left_arm'),
        [dict(band='redcloth', tunic='leather'), dict(band='black', tunic='brownleather')],
        health=20, damage=4, speed=0.36, armor=1, egg=(0x578533, 0xA23032)),
    WarriorSpec('goblin_arqueiro', 'goblin', 'Goblin Arqueiro', 'Goblin Archer', 'Ataca de longe escondido na mata.', goblin, [
        C('head', 'capuz', (-5.5, -8.5, -5), (11, 9, 10), 'hood', holes={'south': (1, 2, 9, 7)}),
        C('head', 'capuz_ponta', (-2, -10.5, 1), (4, 2, 4), 'hood'),
        C('body', 'aljava', (0.5, -2, 2.5), (3, 8, 2), 'brownleather', pose=(0, 0, 0, 0, 0, -0.35)),
        C('body', 'flechas', (1, -4.5, 3), (2, 3, 1), 'feather', pose=(0, 0, 0, 0, 0, -0.35)),
        C('body', 'folhas', (-4, 0, -3), (8, 3, 6), 'leaves', pattern='leaves', pose=ROT),
    ], [dict(hood='hoodgreen'), dict(hood='leather')],
        health=18, damage=3, speed=0.33, armor=0, egg=(0x578533, 0x204426)),
    WarriorSpec('goblin_xama', 'goblin', 'Goblin Xamã', 'Goblin Shaman', 'Usa magia de ossos e venenos.', goblin, [
        C('head', 'mascara', (-4, -6.5, -5.25), (8, 6, 1), 'bone',
          face={'south': (["........", ".EE..EE.", ".EE..EE.", "........", ".T.TT.T.", "........"],
                          {'E': ('black', 0), 'T': ('black', 0)})}),
        C('head', 'chifre_1', (-4.5, -11, -1), (1, 4, 1), 'bone'),
        C('head', 'chifre_2', (3.5, -11, -1), (1, 4, 1), 'bone'),
        C('head', 'pena', (-0.5, -12, 0), (1, 5, 1), 'feather'),
        C('body', 'manto_pele', (-4, 0, -3), (8, 8, 6), 'hide', pose=ROT),
        C('body', 'colar', (-3, -0.5, -3.25), (6, 1, 1), 'bone', pose=ROT),
    ], [dict(hide='brownleather'), dict(hide='purplecloth')],
        health=22, damage=5, speed=0.28, armor=1, egg=(0x578533, 0xEBE5C8)),
    WarriorSpec('goblin_bruto', 'goblin', 'Goblin Bruto', 'Goblin Brute', 'Grandalhão de sucata, bate forte.', goblin, [
        C('head', 'elmo_panela', (-5.5, -9.5, -5), (11, 4, 10), 'metal'),
        C('head', 'rebite', (-0.5, -10.5, -0.5), (1, 1, 1), 'metal'),
        C('body', 'placa_barriga', (-3.5, 1, -3.75), (7, 5, 1), 'metal', pose=ROT),
        C('body', 'corrente', (-3.75, 0, -3), (1, 7, 6), 'dsteel', pose=ROT),
    ] + pair(C('right_arm', 'ombreira', (-2.5, -2.5, -2.5), (5, 3, 5), 'metal'), 'left_arm')
      + pair(C('right_arm', 'espinho', (-1, -4.5, -0.5), (1, 2, 1), 'bone'), 'left_arm')
      + pair(C('right_arm', 'braco_grosso', (-1.5, 0, -1.5), (3, 6, 3), 'skin'), 'left_arm'),
        [dict(metal='goblinsteel'), dict(metal='copper')], scale=(0.98, 0.98, 0.98), hitbox=(0.7, 1.5),
        health=40, damage=7, speed=0.25, armor=6, egg=(0x578533, 0x687867)),

    # ---------------------------------------------------------------- KOBOLDS
    WarriorSpec('kobold_lanceiro', 'kobold', 'Kobold Lanceiro', 'Kobold Spearman', 'Guarda das minas, em formação.', kobold, [
        C('head', 'capacete', (-4, -7, -4), (8, 2, 8), 'copper'),
        C('head', 'crista', (-0.5, -9, -3), (1, 2, 6), 'redcloth'),
        C('body', 'peitoral', (-3.5, 0.5, -2.75), (7, 5, 1), 'brownleather'),
        C('body', 'escudo_costas', (-3, 0, 2), (6, 6, 1), 'copper',
          face={'north': ([".......", "...G...", "..GGG..", "...G..."], {'G': ('gold', 4)})}),
    ], [dict(skin='koboldskin'), dict(skin='koboldred')],
        health=22, damage=4, speed=0.3, armor=3, egg=(0x714D78, 0xC66B2C)),
    WarriorSpec('kobold_sapador', 'kobold', 'Kobold Sapador', 'Kobold Sapper', 'Explosivo e imprevisível.', kobold, [
        C('head', 'oculos_tira', (-4, -5, -4), (8, 1, 8), 'brownleather'),
        C('head', 'lente_dir', (-3, -5.5, -4.5), (2, 2, 1), 'amberglass'),
        C('head', 'lente_esq', (1, -5.5, -4.5), (2, 2, 1), 'amberglass'),
        C('body', 'bandoleira', (-3.5, 1, -2.75), (7, 1, 1), 'leather'),
        C('body', 'bomba_1', (-2.5, 1.5, -3.5), (1, 1, 1), 'redcloth'),
        C('body', 'bomba_2', (-0.5, 1.5, -3.5), (1, 1, 1), 'redcloth'),
        C('body', 'bomba_3', (1.5, 1.5, -3.5), (1, 1, 1), 'redcloth'),
        C('body', 'mochila', (-2.5, 0.5, 2), (5, 5, 2), 'brownleather'),
        C('body', 'pavio', (1, -1, 3), (1, 2, 1), 'flame'),
    ], [dict(skin='koboldblue'), dict(skin='koboldskin')],
        health=18, damage=6, speed=0.32, armor=1, egg=(0x3D5A82, 0xC24646)),
    WarriorSpec('kobold_xama', 'kobold', 'Kobold Xamã de Cristal', 'Kobold Crystal Shaman', 'Canaliza a energia dos cristais.', kobold, [
        C('head', 'cristal_testa', (-0.5, -8, -3.75), (1, 2, 1), 'amethyst'),
        C('head', 'cristal_lado', (2, -7.5, -1), (1, 2, 1), 'amethyst'),
        C('body', 'manto', (-3.5, 0, -2.5), (7, 8, 5), 'robe'),
        C('body', 'colar', (-2.5, -0.5, -2.75), (5, 1, 1), 'gold'),
    ] + pair(C('right_arm', 'cristal_ombro', (-1, -3.5, -1), (1, 3, 1), 'amethyst'), 'left_arm')
      + pair(C('right_arm', 'cristal_ombro_2', (0, -2.5, 0), (1, 2, 1), 'amethyst'), 'left_arm'),
        [dict(robe='purplecloth'), dict(robe='bluecloth')],
        health=20, damage=5, speed=0.28, armor=1, egg=(0x714D78, 0xCFB0F4)),
    WarriorSpec('kobold_batedor', 'kobold', 'Kobold Batedor', 'Kobold Scout', 'Corre pelos túneis avisando a tribo.', kobold, [
        C('head', 'gorro', (-4, -6.5, -4), (8, 2, 8), 'brownleather'),
        C('body', 'cachecol', (-3.5, -0.5, -2.5), (7, 2, 5), 'scarf'),
        C('body', 'cachecol_ponta', (1, 0.5, 2.5), (2, 4, 1), 'scarf'),
        C('body', 'arnes', (-3.25, 3, -2.25), (7, 1, 5), 'leather'),
    ], [dict(scarf='redcloth'), dict(scarf='bluecloth', skin='koboldred')],
        health=16, damage=3, speed=0.4, armor=0, egg=(0x86452A, 0xA23032)),

    # ---------------------------------------------------------------- LIZARDFOLK
    WarriorSpec('lizardfolk_lanceiro', 'lizardfolk', 'Lizardfolk Lanceiro', 'Lizardfolk Spearman', 'Caçador do pântano, letal com a lança.', lizardfolk, [
        C('head', 'elmo_cranio', (-4, -7, -4), (8, 2, 8), 'bone'),
        C('head', 'presas_elmo', (-2.5, -5.5, -9.75), (5, 1, 1), 'bone'),
        C('body', 'placa_osso', (-4, 0.5, -3.5), (8, 5, 1), 'bone'),
    ] + pair(C('right_arm', 'ombreira_osso', (-2.5, -2.5, -2.5), (5, 2, 5), 'bone'), 'left_arm'),
        [dict(skin='lizardskin', crest='redcloth'), dict(skin='lizardbrown', crest='lizardcrest')],
        health=30, damage=6, speed=0.3, armor=4, egg=(0x357561, 0xCBC29E)),
    WarriorSpec('lizardfolk_cacador', 'lizardfolk', 'Lizardfolk Caçador', 'Lizardfolk Hunter', 'Embosca a presa com dardos.', lizardfolk, [
        C('head', 'capuz_folhas', (-4, -7, -4), (8, 3, 8), 'leaves', pattern='leaves'),
        C('head', 'capuz_caida', (-4, -4, 3.5), (8, 5, 1), 'leaves', pattern='leaves'),
        C('body', 'tira_dardos', (-4.5, 1, -3.25), (9, 1, 1), 'brownleather'),
        C('body', 'dardo_1', (-3, -0.5, -3.5), (1, 2, 1), 'bone'),
        C('body', 'dardo_2', (-1, -0.5, -3.5), (1, 2, 1), 'bone'),
        C('body', 'dardo_3', (1, -0.5, -3.5), (1, 2, 1), 'bone'),
        C('body', 'zarabatana', (2, -3, 3), (2, 11, 1), 'straw', pose=(0, 0, 0, 0, 0, -0.25)),
    ], [dict(skin='lizardskin'), dict(skin='lizardsand')],
        health=24, damage=4, speed=0.33, armor=1, egg=(0x357561, 0x306C22)),
    WarriorSpec('lizardfolk_xama', 'lizardfolk', 'Lizardfolk Xamã', 'Lizardfolk Shaman', 'Fala com os espíritos do pântano.', lizardfolk, [
        C('head', 'cocar_1', (-3, -12, -1), (1, 6, 1), 'feather'),
        C('head', 'cocar_2', (-1, -13, 0), (1, 7, 1), 'feather2'),
        C('head', 'cocar_3', (1, -12, -1), (1, 6, 1), 'feather'),
        C('head', 'cocar_4', (3, -11, 0), (1, 5, 1), 'feather2'),
        C('head', 'cocar_base', (-3.5, -7, -1.5), (7, 1, 3), 'bone'),
        C('body', 'colar_osso', (-3.5, -0.5, -3.25), (7, 1, 1), 'bone'),
        C('body', 'pingente', (-1, 0.5, -3.5), (2, 2, 1), 'emerald'),
        C('body', 'saia', (-4, 10, -3), (8, 6, 6), 'cloth'),
        C('body', 'totem', (-1, -5, 3), (2, 14, 2), 'darkwood'),
        C('body', 'totem_cranio', (-1.5, -7, 2.5), (3, 2, 3), 'bone'),
    ], [dict(feather2='emerald', cloth='leather'), dict(feather2='bluecloth', cloth='purplecloth')],
        health=26, damage=5, speed=0.28, armor=2, egg=(0x357561, 0xC8402A)),
    WarriorSpec('lizardfolk_escudeiro', 'lizardfolk', 'Lizardfolk Escudeiro', 'Lizardfolk Shieldbearer', 'Protege a tribo com um casco de tartaruga.', lizardfolk, [
        C('head', 'elmo_casco', (-4, -7.5, -4), (8, 3, 8), 'shell'),
        C('body', 'casco_costas', (-5, 0, 3), (10, 10, 2), 'shell', pattern='scales'),
        C('body', 'peitoral_casco', (-4, 0.5, -3.75), (8, 6, 1), 'shell', pattern='scales'),
    ] + pair(C('right_arm', 'bracadeira', (-2, 4, -2), (4, 2, 4), 'shell'), 'left_arm'),
        [dict(shell='scales'), dict(shell='lizardbrown', skin='lizardsand')],
        health=36, damage=5, speed=0.26, armor=8, egg=(0x357561, 0x2B7B69)),

    # ---------------------------------------------------------------- ANOES
    WarriorSpec('anao_guerreiro', 'anao', 'Anão Guerreiro', 'Dwarf Warrior', 'Muralha de aço com machado.', anao, [
        C('head', 'elmo', (-4.5, -9, -4.5), (9, 6, 9), 'metal', holes={'south': (1, 3, 7, 1)}),
        C('head', 'crista_elmo', (-0.5, -10, -4.5), (1, 1, 9), 'gold'),
        C('body', 'peitoral', (-5.5, 0.5, -3.5), (11, 7, 7), 'metal'),
    ] + pair(C('head', 'chifre_dir', (-3, -1, -1), (3, 2, 2), 'bone', pose=(-4.5, -7.5, 0, 0, 0, 0.5)), 'head')
      + pair(C('right_arm', 'ombreira', (-3.5, -2.5, -2.5), (5, 3, 5), 'metal'), 'left_arm')
      + pair(C('right_arm', 'ombreira_borda', (-3.75, 0.25, -2.75), (5, 1, 5), 'gold'), 'left_arm'),
        [dict(metal='steel', beard='beard'), dict(metal='dsteel', beard='beardgrey')],
        health=40, damage=7, speed=0.24, armor=8, egg=(0xA23032, 0x9AA3B0)),
    WarriorSpec('anao_besteiro', 'anao', 'Anão Besteiro', 'Dwarf Crossbowman', 'Atira virotes do alto das muralhas.', anao, [
        C('head', 'chapeu', (-4.5, -9, -4.5), (9, 2, 9), 'brownleather'),
        C('head', 'aba', (-5.5, -7.25, -5.5), (11, 1, 11), 'brownleather'),
        C('body', 'aljava', (-4, -1, 3), (3, 8, 2), 'leather', pose=(0, 0, 0, 0, 0, 0.3)),
        C('body', 'virotes', (-3.5, -3, 3.5), (2, 2, 1), 'steel', pose=(0, 0, 0, 0, 0, 0.3)),
        C('body', 'bandoleira', (-5.25, 2, -3.25), (11, 1, 1), 'leather'),
    ], [dict(tunic='cloth', beard='beardbrown'), dict(tunic='bluecloth', beard='beard')],
        health=28, damage=5, speed=0.27, armor=3, egg=(0x50925E, 0x62421F)),
    WarriorSpec('anao_ferreiro', 'anao', 'Anão Ferreiro', 'Dwarf Smith', 'Mestre da forja, bate com martelo.', anao, [
        C('head', 'oculos_tira', (-4.25, -5.5, -4.25), (9, 1, 9), 'brownleather'),
        C('head', 'lente_dir', (-3, -6, -4.75), (2, 2, 1), 'amberglass'),
        C('head', 'lente_esq', (1, -6, -4.75), (2, 2, 1), 'amberglass'),
        C('body', 'avental', (-4.5, 1, -3.5), (9, 11, 1), 'leather'),
        C('body', 'bolso_avental', (-2, 6, -3.75), (4, 2, 1), 'brownleather'),
    ] + pair(C('right_arm', 'luva', (-3.25, 5, -2.25), (5, 3, 5), 'brownleather'), 'left_arm'),
        [dict(tunic='redcloth', beard='beardgrey'), dict(tunic='whitecloth', beard='beardbrown')],
        health=34, damage=6, speed=0.25, armor=4, egg=(0xA23032, 0xE08E43)),
    WarriorSpec('anao_guarda', 'anao', 'Anão Guarda', 'Dwarf Guard', 'Vigia os portões da montanha.', anao, [
        C('head', 'elmo_alto', (-4.5, -10, -4.5), (9, 5, 9), 'metal'),
        C('head', 'pluma', (-0.5, -12.5, -4), (1, 3, 8), 'redcloth'),
        C('head', 'nasal', (-0.5, -5, -5.25), (1, 2, 1), 'metal'),
        C('body', 'escudo_costas', (-4, 1, 3), (8, 9, 1), 'metal',
          face={'north': (["........", "...GG...", "..GGGG..", "...GG...", "...GG..."], {'G': ('gold', 4)})}),
        C('body', 'cota', (-5.25, 0, -3.25), (11, 9, 7), 'chain'),
    ] + pair(C('right_arm', 'ombreira', (-3.5, -2.5, -2.5), (5, 3, 5), 'metal'), 'left_arm'),
        [dict(metal='silver', chain='dsteel'), dict(metal='gold', chain='steel')],
        health=38, damage=6, speed=0.25, armor=7, egg=(0x3D5A82, 0xEEC54C)),

    # ---------------------------------------------------------------- ELFOS
    WarriorSpec('elfo_arqueiro', 'elfo', 'Elfo Arqueiro', 'Elf Archer', 'Olhos de águia, nunca erra o alvo.', elfo, [
        C('head', 'capuz', (-4.5, -9, -4.5), (9, 9, 9), 'hood', holes={'south': (1, 3, 7, 6)}),
        C('body', 'aljava', (0.5, -1, 2), (3, 10, 2), 'brownleather', pose=(0, 0, 0, 0, 0, -0.3)),
        C('body', 'flechas', (1, -3.5, 2.5), (2, 3, 1), 'feather', pose=(0, 0, 0, 0, 0, -0.3)),
        C('body', 'capa_curta', (-4, 0, 2.25), (8, 8, 1), 'hood'),
    ], [dict(hood='hoodgreen'), dict(hood='brownleather', hair='elfhairdark')],
        health=24, damage=4, speed=0.32, armor=2, egg=(0x50925E, 0x2C5A32)),
    WarriorSpec('elfo_duelista', 'elfo', 'Elfo Duelista', 'Elf Duelist', 'Ágil, luta com duas adagas.', elfo, [
        C('head', 'mascara', (-3.75, -3, -4), (8, 3, 1), 'mask'),
        C('head', 'faixa', (-3.75, -7, -3.75), (8, 1, 8), 'mask'),
        C('body', 'colete', (-3.75, 0.5, -2.5), (8, 7, 1), 'leather'),
        C('body', 'bainha_dir', (-4.75, 7, -1), (1, 4, 2), 'leather'),
        C('body', 'bainha_esq', (3.75, 7, -1), (1, 4, 2), 'leather'),
    ], [dict(mask='purplecloth', tunic='hoodgreen', hair='elfhairdark'), dict(mask='black', tunic='purplecloth', hair='elfhairsilver')],
        health=22, damage=5, speed=0.38, armor=1, egg=(0x583484, 0x1E1030)),
    WarriorSpec('elfo_guardiao', 'elfo', 'Elfo Guardião', 'Elf Guardian', 'Espadachim de armadura prateada.', elfo, [
        C('head', 'elmo', (-4, -8.5, -4), (8, 4, 8), 'metal'),
        C('body', 'peitoral', (-4, 0, -2.5), (8, 9, 5), 'metal'),
        C('body', 'capa', (-4, 0, 2.75), (8, 14, 1), 'cape'),
        C('body', 'bainha', (-0.5, -1, 3.5), (1, 11, 1), 'darkwood', pose=(0, 0, 0, 0, 0, 0.5)),
    ] + pair(C('head', 'asa_elmo_dir', (-5, -9.5, -0.5), (1, 4, 4), 'metal'), 'head')
      + pair(C('right_arm', 'ombreira', (-2, -2.5, -2), (4, 2, 4), 'metal'), 'left_arm'),
        [dict(metal='silver', cape='bluecloth'), dict(metal='gold', cape='hoodgreen')],
        health=34, damage=6, speed=0.3, armor=7, egg=(0x50925E, 0xBAC3CB)),
    WarriorSpec('elfo_mago', 'elfo', 'Elfo Mago', 'Elf Mage', 'Domina a magia da floresta.', elfo, [
        C('body', 'manto_longo', (-4, 10, -2.5), (8, 10, 5), 'robe'),
        C('body', 'gola_alta', (-4, -1, -3), (8, 2, 6), 'trim'),
        C('body', 'livro', (2.5, 7, -3), (2, 3, 1), 'redcloth'),
        C('head', 'tiara', (-4, -6.75, -4), (8, 1, 8), 'gold'),
        C('head', 'gema_tiara', (-0.5, -7.25, -4.5), (1, 1, 1), 'emerald'),
    ], [dict(robe='purplecloth', tunic='purplecloth', trim='gold', hair='elfhairsilver'),
        dict(robe='whitecloth', tunic='whitecloth', trim='silver', hair='elfhair')],
        health=22, damage=6, speed=0.28, armor=1, egg=(0x583484, 0xEEC54C)),

    # ---------------------------------------------------------------- ORCS
    WarriorSpec('orc_guerreiro', 'orc', 'Orc Guerreiro', 'Orc Warrior', 'Linha de frente, coberto de ferro batido.', orc, [
        C('head', 'elmo', (-4.5, -9, -4.5), (9, 4, 9), 'metal'),
        C('head', 'elmo_nuca', (-4.5, -5, 0.5), (9, 4, 4), 'metal', holes={'north': (0, 0, 9, 4)}),
        C('head', 'nasal', (-0.5, -5, -5.25), (1, 2, 1), 'metal'),
        C('body', 'couraca', (-5, 0.5, -4.25), (10, 6, 1), 'metal'),
        C('body', 'couraca_costas', (-5, 0.5, 3.25), (10, 8, 1), 'metal'),
        C('body', 'marca', (-1.5, 2, -4.5), (3, 3, 1), 'pintura', face={'south': (["R.R", "RRR", ".R."], {'R': ('feather', 2)})}),
    ] + pair(C('head', 'chifre_dir', (-4, -1, -1), (4, 2, 2), 'bone', pose=(-4.5, -7.5, 0, 0, 0, 0.35)), 'head')
      + pair(C('head', 'chifre_dir_ponta', (-5, -4, -0.5), (2, 4, 1), 'bone', pose=(-4.5, -7.5, 0, 0, 0, 0.35)), 'head')
      + pair(C('right_arm', 'ombreira', (-3.5, -3, -3), (6, 4, 6), 'metal'), 'left_arm')
      + pair(C('right_arm', 'espinho_1', (-3, -5.5, -0.5), (1, 3, 1), 'bone'), 'left_arm')
      + pair(C('right_arm', 'espinho_2', (-0.5, -4.5, -0.5), (1, 2, 1), 'bone'), 'left_arm')
      + pair(C('right_leg', 'joelheira', (-2, 4, -3.25), (4, 3, 1), 'metal'), 'left_leg'),
        [dict(metal='ferrugem', pintura='ferrugem'), dict(metal='dsteel', pintura='dsteel', skin='orcbrown', torso='orcbrown')],
        health=44, damage=8, speed=0.27, armor=8, egg=(0x566B49, 0x604A40)),
    WarriorSpec('orc_berserker', 'orc', 'Orc Berserker', 'Orc Berserker', 'Sem armadura e sem medo, luta com o machado duplo.', orc, [
        C('head', 'moicano', (-1, -12, -4), (2, 4, 9), 'hair'),
        C('head', 'moicano_nuca', (-1, -8, 4), (2, 6, 1), 'hair'),
        C('head', 'pintura_rosto', (-4.25, -5, -4.25), (8, 2, 1), 'skin',
          face={'south': (["RRYRRYRR", "R..RR..R"], {'R': ('redcloth', 3), 'Y': ('lizardcrest', -1)})}),
        C('body', 'pintura_peito', (-5, 1, -3.75), (10, 5, 1), 'skin',
          face={'south': (["RR......RR", ".RRR..RRR.", "...RRRR...", ".RRR..RRR.", "RR......RR"], {'R': ('redcloth', 3)})}),
        C('body', 'tira', (-1, -1, -4), (2, 12, 1), 'brownleather', pose=(0, 0, 0, 0, 0, 0.6)),
        C('body', 'trofeu_1', (-5.5, 11, -2), (2, 3, 2), 'bone'),
        C('body', 'trofeu_2', (3.5, 11, -2), (2, 3, 2), 'bone'),
        C('body', 'pele_costas', (-5.5, -2, 2.5), (11, 8, 2), 'fur'),
    ] + pair(C('right_arm', 'manopla', (-3, 4.5, -3), (6, 4, 6), 'metal'), 'left_arm')
      + pair(C('right_arm', 'manopla_espinho', (-4, 5.5, -0.5), (1, 1, 1), 'bone'), 'left_arm'),
        [dict(hair='redcloth', fur='beardbrown', metal='ferrugem'), dict(hair='black', fur='beardgrey', metal='dsteel', skin='orcgrey', torso='orcgrey')],
        scale=(1.06, 1.06, 1.06), hitbox=(0.85, 2.1),
        health=40, damage=9, speed=0.33, armor=2, egg=(0x566B49, 0xA23032)),
    WarriorSpec('orc_cacador', 'orc', 'Orc Caçador', 'Orc Hunter', 'Persegue a caça na savana, de arco na mão.', orc, [
        C('head', 'pele_javali', (-4.5, -9.5, -4.5), (9, 5, 9), 'fur'),
        C('head', 'pele_focinho', (-2.5, -8.5, -8), (5, 3, 4), 'fur', face={'south': (["N.N"], {'N': ('black', 0)})}),
        C('head', 'pele_nuca', (-4.5, -4.5, 3), (9, 6, 2), 'fur'),
        C('body', 'manto_pele', (-6.5, -2, -4), (13, 4, 8), 'fur'),
        C('body', 'aljava', (0.5, -2, 3.5), (4, 11, 3), 'brownleather', pose=(0, 0, 0, 0, 0, -0.4)),
        C('body', 'flechas', (1, -5, 4), (3, 3, 2), 'feather', pose=(0, 0, 0, 0, 0, -0.4)),
        C('body', 'bandoleira', (-6.25, 3, -3.75), (13, 1, 1), 'brownleather'),
    ] + pair(C('head', 'pele_orelha_dir', (-4.5, -11.5, -1), (2, 2, 1), 'fur'), 'head')
      + pair(C('head', 'pele_presa_dir', (-3, -8, -8.5), (1, 3, 1), 'bone'), 'head'),
        [dict(fur='beardbrown', torso='leather'), dict(fur='brownleather', torso='brownleather', skin='orcbrown')],
        health=30, damage=5, speed=0.32, armor=3, egg=(0x566B49, 0x62421F)),
    WarriorSpec('orc_xama', 'orc', 'Orc Xamã', 'Orc Shaman', 'Fala com os trovões e joga a fúria deles no inimigo.', orc, [
        C('head', 'cranio_fera', (-4.5, -10, -5), (9, 4, 8), 'bone', face={'south': ([".EE...EE.", ".EE...EE.", "...N.N..."], {'E': ('black', 0), 'N': ('black', 0)})}),
        C('head', 'cranio_focinho', (-2.5, -8.5, -8.5), (5, 3, 4), 'bone', face={'south': (["N...N", ".....", "B.B.B"], {'N': ('black', 0), 'B': ('black', 0)})}),
        C('head', 'pena_1', (-3.5, -15, 1), (1, 6, 1), 'feather'),
        C('head', 'pena_2', (-0.5, -16, 1), (1, 7, 1), 'pena'),
        C('head', 'pena_3', (2.5, -15, 1), (1, 6, 1), 'feather'),
        C('body', 'manto', (-6.5, -1.5, -4), (13, 5, 8), 'cloth'),
        C('body', 'manto_costas', (-5.5, 1, 3.5), (11, 14, 1), 'cloth'),
        C('body', 'saia', (-5, 11, -3.25), (10, 7, 6), 'cloth'),
        C('body', 'colar', (-4, 0, -4.5), (8, 1, 1), 'bone'),
        C('body', 'talisma', (-1, 1, -4.75), (2, 3, 1), 'rune'),
    ] + pair(C('head', 'galhada_dir', (-6, -1, -0.5), (6, 1, 1), 'bone', pose=(-4, -9, -1, 0, 0, 0.6)), 'head')
      + pair(C('head', 'galhada_dir_ponta', (-6, -4, -0.5), (1, 3, 1), 'bone', pose=(-4, -9, -1, 0, 0, 0.6)), 'head'),
        [dict(cloth='redcloth', pena='bone'), dict(cloth='bluecloth', pena='gold', skin='orcgrey', torso='orcgrey')],
        health=32, damage=6, speed=0.28, armor=2, egg=(0x566B49, 0x35BDD2)),

    # ---------------------------------------------------------------- MORTOS-VIVOS
    WarriorSpec('morto_cavaleiro', 'morto', 'Cavaleiro Sepultado', 'Buried Knight', 'Guarda a cripta com a armadura em que foi enterrado.', morto, [
        C('head', 'elmo', (-4.5, -9, -4.5), (9, 8, 9), 'metal', face={'south': ([".........", "....M....", "....M....", "DDDDMDDDD", "DGDDMDDGD", "....M....", "..D.M.D..", "..D.M.D.."],
                                                                             {'D': ('black', 0), 'G': ('alma', -2), 'M': ('metal', -1)})}),
        C('head', 'coroa', (-4.75, -9.75, -4.75), (10, 1, 10), 'ferrugem'),
        C('head', 'coroa_ponta', (-0.5, -12.5, -5), (1, 3, 1), 'ferrugem'),
        C('body', 'couraca', (-5, -0.5, -3), (10, 8, 6), 'metal', face={'south': (["..........", "...PPPP...", "..PAPPAP..", "..PPPPPP..", "...PPPP...", "...P.PP...", "..........", ".........."],
                                                                                 {'P': ('bone', 4), 'A': ('black', 0)})}),
        C('body', 'tabardo', (-3, 8, -3.25), (6, 9, 1), 'cloth'),
        C('body', 'tabardo_tras', (-4, 8, 2.25), (8, 7, 1), 'cloth'),
        C('body', 'capa', (-5, 0, 3.25), (10, 18, 1), 'cloth'),
    ] + pair(C('head', 'coroa_ponta_dir', (-4.75, -12, -5), (1, 3, 1), 'ferrugem'), 'head')
      + pair(C('head', 'chifre_dir', (-7, -8.5, -1), (3, 2, 2), 'ferrugem', pose=(0, 0, 0, 0, 0, 0)), 'head')
      + pair(C('right_arm', 'ombreira', (-3, -3, -2.5), (5, 4, 5), 'metal'), 'left_arm')
      + pair(C('right_arm', 'ombreira_ponta', (-3.75, -4.25, -1), (2, 2, 2), 'ferrugem'), 'left_arm')
      + pair(C('right_arm', 'manopla', (-2, 5.5, -2), (4, 4, 4), 'metal'), 'left_arm')
      + pair(C('right_leg', 'greva', (-2, 5, -2), (4, 6, 4), 'metal'), 'left_leg'),
        [dict(metal='verdete', cloth='mortalha', pants='mortalha'), dict(metal='dsteel', cloth='redcloth', pants='brownleather', skin='mortopalido')],
        scale=(1.05, 1.05, 1.05), hitbox=(0.65, 2.05),
        health=40, damage=7, speed=0.24, armor=11, egg=(0x355148, 0x45CDB0)),
    WarriorSpec('morto_carnical', 'morto', 'Carniçal', 'Ghoul', 'Corre na frente dos outros, sempre com fome.', morto, [
        C('head', 'testa', (-4.25, -7.75, -4.75), (8, 1, 1), 'skin'),
        C('head', 'bocarra', (-3.5, -2.75, -5), (7, 4, 5), 'skin', face={'south': (["BRBRBRB", "RRRRRRR", "RRRRRRR", "BRBRBRB"], {'B': ('bone', -1), 'R': ('redcloth', 0)})}),
        C('head', 'lingua', (-0.5, 0, -5.75), (1, 4, 1), 'redcloth'),
        C('body', 'corcova', (-4.5, -2, -0.5), (9, 6, 5), 'skin'),
        C('body', 'espinho_1', (-0.5, -3.5, 1), (1, 3, 2), 'bone'),
        C('body', 'espinho_2', (-0.5, 0, 4), (1, 2, 3), 'bone'),
        C('body', 'espinho_3', (-0.5, 4, 3), (1, 2, 2), 'bone'),
        C('body', 'tanga', (-3, 11, -2.75), (6, 5, 1), 'cloth'),
        C('body', 'atadura', (-4.25, 7, -2.5), (8, 2, 5), 'whitecloth'),
    ] + pair(C('head', 'orelha_dir', (-4, -1, 0), (4, 2, 1), 'skin', pose=(-3.75, -5.5, 0, 0, 0, 0.45)), 'head')
      + pair(C('right_arm', 'musculo', (-2.5, -2.5, -2), (4, 6, 4), 'skin'), 'left_arm')
      + pair(C('right_arm', 'faixa', (-1.75, 4, -1.75), (3, 3, 3), 'whitecloth'), 'left_arm')
      + pair(C('right_arm', 'garra', (-1.5, 9.5, -2.5), (3, 3, 1), 'bone', face={'south': (["B.B", "B.B", "B.B"], {'B': ('bone', -1)})}, pattern='plain'), 'left_arm'),
        [dict(cloth='brownleather'), dict(skin='mortoroxo', cloth='mortalha')],
        scale=(0.95, 0.95, 0.95), hitbox=(0.6, 1.8),
        health=24, damage=5, speed=0.36, armor=0, egg=(0x5C6B62, 0x7E2224)),
    WarriorSpec('morto_arqueiro', 'morto', 'Arqueiro Ossudo', 'Bone Archer', 'Atira do fundo do corredor e nunca cansa.', morto, [
        C('head', 'capuz', (-4.5, -8.75, -4.25), (9, 9, 9), 'cloth', holes={'south': (1, 2, 7, 7)}),
        C('head', 'capuz_ponta', (-2, -8, 4), (4, 4, 3), 'cloth'),
        C('body', 'manto', (-5, -1, -3), (10, 4, 6), 'cloth'),
        C('body', 'cinto', (-4, 8.5, -2.5), (8, 2, 5), 'brownleather'),
        C('body', 'fivela', (-1, 8.25, -3), (2, 2, 1), 'bone'),
        C('body', 'capa', (-4, 2.5, 2.5), (8, 12, 1), 'cloth'),
        C('body', 'aljava', (0.5, -2, 3.5), (4, 11, 3), 'bone', pose=(0, 0, 0, 0, 0, -0.4)),
        C('body', 'flechas', (1, -5, 4), (3, 3, 2), 'alma', pose=(0, 0, 0, 0, 0, -0.4)),
        C('body', 'bandoleira', (-1, 0, -3.25), (2, 10, 1), 'brownleather', pose=(0, 0, 0, 0, 0, 0.6)),
    ] + pair(C('right_arm', 'bracadeira', (-1.75, 4, -1.75), (3, 4, 3), 'brownleather'), 'left_arm')
      + pair(C('right_leg', 'trapo', (-2, 4, -2), (4, 3, 4), 'cloth'), 'left_leg'),
        [dict(cloth='mortalha', pants='mortalha', skin='bone'), dict(cloth='hoodgreen', pants='brownleather', skin='bone')],
        health=24, damage=5, speed=0.29, armor=2, egg=(0xC9C2A6, 0x352E44)),
    WarriorSpec('morto_necromante', 'morto', 'Necromante', 'Necromancer', 'Chama os caídos de volta para lutar por ele.', morto, [
        C('head', 'coroa_osso', (-4.5, -9, -4.5), (9, 2, 9), 'bone'),
        C('head', 'coroa_gema', (-1, -10, -5), (2, 3, 1), 'alma'),
        C('head', 'coroa_alta', (-1, -14, -4.25), (2, 5, 1), 'bone'),
        C('head', 'cabelo_tras', (-4, -7, 3.75), (8, 9, 1), 'beardgrey'),
        C('body', 'gola_alta', (-6, -5, 2), (12, 8, 1), 'cloth'),
        C('body', 'manto', (-5.5, -1, -3), (11, 4, 6), 'cloth'),
        C('body', 'tunica', (-4.5, 3, -2.5), (9, 7, 5), 'cloth'),
        C('body', 'saia', (-5, 10, -3), (10, 11, 6), 'cloth'),
        C('body', 'faixa', (-1.5, 3, -3.25), (3, 17, 1), 'faixa', face={'south': (["GGG", "...", ".A.", "AAA", ".A.", "...", "GGG", "...", ".A.", "AAA", ".A.", "...", "GGG", "...", ".A.", "...", "GGG"], {'G': ('gold', 3), 'A': ('alma', 4)})}),
        C('body', 'caveira_peito', (-1.5, 0, -4), (3, 3, 1), 'bone', face={'south': (["BBB", "ABA", "B.B"], {'B': ('bone', 4), 'A': ('alma', -2)})}),
        C('body', 'manto_costas', (-5, 2.5, 3), (10, 18, 1), 'cloth'),
    ] + pair(C('head', 'coroa_ponta_dir', (-4.5, -12.5, -4.25), (1, 4, 1), 'bone'), 'head')
      + pair(C('right_arm', 'manga', (-2.25, -2.25, -2.25), (4, 8, 4), 'cloth'), 'left_arm')
      + pair(C('right_arm', 'punho', (-2.5, 5, -2.5), (5, 1, 5), 'gold'), 'left_arm')
      + pair(C('right_arm', 'ombro_cranio', (-3, -4, -1.5), (3, 3, 3), 'bone', face={'south': (["BBB", "ABA", "BBB"], {'B': ('bone', 4), 'A': ('alma', -2)})}), 'left_arm'),
        [dict(cloth='mortalha', faixa='purplecloth', pants='mortalha'), dict(cloth='purplecloth', faixa='mortalha', pants='mortalha', skin='mortopalido')],
        health=34, damage=6, speed=0.27, armor=3, egg=(0x352E44, 0x8DF2D3)),
    # ---------------------------------------------------------------- EXILADOS
    WarriorSpec('exilado_vindicante', 'exilado', 'Vindicante Exilado', 'Exile Vindicator', 'Muralha viva: o martelo carrega um pedaço da nave.', exilado, [
        C('head', 'elmo', (-4.5, -9, -4.5), (9, 5, 9), 'metal', face={'south': ([".........", "...GGG...", "....P....", "...GPG...", "..G...G.."], {'G': ('gold', 4), 'P': ('prisma', 3)})}),
        C('head', 'elmo_crista', (-0.5, -12, -4), (1, 4, 8), 'prisma'),
        C('head', 'tent_1', (-1.5, -1, -4.75), (1, 7, 1), 'skin'), C('head', 'tent_2', (0.5, -1, -4.75), (1, 7, 1), 'skin'),
        C('body', 'couraca', (-5.5, -0.5, -3.75), (11, 8, 7), 'metal', face={'south': (["...........", "..G.....G..", "...G.P.G...", "....PPP....", "...PPPPP...", "....PPP....", "...G.P.G...", "..........."], {'G': ('gold', 4), 'P': ('prisma', 3)})}),
        C('body', 'gola', (-4.5, -2, -3.25), (9, 2, 6), 'gold'), C('body', 'tabardo', (-2.5, 11, -3.75), (5, 9, 1), 'cloth', face={'south': (["GGGGG", ".....", "..P..", ".PPP.", "..P..", ".....", ".....", ".....", "GGGGG"], {'G': ('gold', 3), 'P': ('prisma', 3)})}),
        C('body', 'tabardo_tras', (-3, 11, 2.75), (6, 6, 1), 'cloth'),
    ] + pair(C('right_arm', 'ombreira', (-4, -4, -3.5), (7, 4, 7), 'metal'), 'left_arm') + pair(C('right_arm', 'ombreira_friso', (-4.25, -1, -3.75), (7, 1, 7), 'gold'), 'left_arm')
      + pair(C('right_arm', 'ombreira_cristal', (-3, -8, -1), (2, 4, 2), 'prisma', pose=(0, 0, 0, 0, 0, -0.3)), 'left_arm')
      + pair(C('right_leg', 'greva', (-1.75, 6.5, -1), (4, 4, 4), 'metal'), 'left_leg') + pair(C('right_leg', 'joelheira', (-2.25, 4, -3.5), (5, 3, 2), 'gold'), 'left_leg'),
        [dict(metal='silver', cloth='bluecloth', pants='bluecloth'), dict(metal='dsteel', cloth='purplecloth', pants='purplecloth', skin='exilroxo')],
        scale=(1.12, 1.12, 1.12), hitbox=(0.85, 2.25), health=60, damage=10, speed=0.25, armor=12, egg=(0x5A6DB0, 0xEEC54C)),
    WarriorSpec('exilado_sentinela', 'exilado', 'Sentinela Exilada', 'Exile Sentinel', 'Guarda o casco da nave com uma lança de luz.', exilado, [
        C('head', 'cabelo_lado', (-4.5, -8.75, -2.5), (9, 4, 7), 'hair'), C('head', 'rabo', (-1.5, -9, 4), (3, 4, 3), 'hair'), C('head', 'rabo_ponta', (-1, -6, 5.5), (2, 12, 2), 'hair'),
        C('head', 'diadema', (-4.5, -7, -4.5), (9, 1, 9), 'gold'), C('head', 'diadema_gema', (-1, -8.5, -5), (2, 3, 1), 'prisma'),
        C('body', 'placa', (-5.25, 0, -3.5), (10, 5, 7), 'metal', face={'south': (["....GG....", "...GPPG...", "....PP....", "..........", ".........."], {'G': ('gold', 4), 'P': ('prisma', 3)})}),
        C('body', 'saia_dir', (-5, 11, -3.25), (3, 7, 6), 'cloth'), C('body', 'saia_esq', (2, 11, -3.25), (3, 7, 6), 'cloth'), C('body', 'faixa', (-1, 11, -3.5), (2, 8, 1), 'gold'),
        C('body', 'manto', (-4.5, 0, 3.75), (9, 17, 1), 'cloth'),
    ] + [C('right_arm', 'ombreira', (-3, -3, -2.5), (5, 3, 5), 'metal'), C('left_arm', 'escudo', (2, 1, -4), (1, 9, 8), 'metal', face={'east': (["...GG...", "..GPPG..", ".GPPPPG.", ".GPPPPG.", ".GPPPPG.", ".GPPPPG.", "..GPPG..", "...GG...", "........"], {'G': ('gold', 4), 'P': ('prisma', 3)})}),
         C('left_arm', 'escudo_ponta', (2, 10, -2), (1, 3, 4), 'prisma')]
      + pair(C('right_leg', 'greva', (-1.75, 7, -1), (4, 3, 4), 'metal'), 'left_leg'),
        [dict(metal='silver', cloth='whitecloth', pants='purplecloth', skin='exilclaro', hair='elfhairsilver'), dict(metal='gold', cloth='purplecloth', pants='bluecloth', hair='black')],
        health=46, damage=8, speed=0.3, armor=8, egg=(0x98AECB, 0xD48CFF)),
    WarriorSpec('exilado_cacador', 'exilado', 'Caçador Exilado', 'Exile Hunter', 'Coleciona troféus de cada mundo por onde passou.', exilado, [
        C('head', 'capuz', (-4.5, -8.75, -3.75), (9, 9, 9), 'cloth', holes={'south': (1, 2, 7, 7)}), C('head', 'tent_1', (-1.5, -1, -4.75), (1, 5, 1), 'skin'), C('head', 'tent_2', (0.5, -1, -4.75), (1, 5, 1), 'skin'),
        C('head', 'visor', (0, -6, -5), (4, 3, 1), 'dsteel', face={'south': (["DDDD", "DPPD", "DDDD"], {'D': ('dsteel', 2), 'P': ('prisma', 3)})}),
        C('body', 'pele', (-6, -1.5, -3.5), (12, 3, 7), 'fur'), C('body', 'bandoleira', (-1, 0, -4), (2, 10, 1), 'brownleather', pose=(0, 0, 0, 0, 0, 0.6)),
        C('body', 'aljava', (0.5, -2, 3.25), (4, 11, 3), 'brownleather', pose=(0, 0, 0, 0, 0, -0.4)), C('body', 'virotes', (1, -5, 3.75), (3, 3, 2), 'prisma', pose=(0, 0, 0, 0, 0, -0.4)),
        C('body', 'trofeu_1', (-4.5, 11, -3.5), (2, 3, 1), 'bone'), C('body', 'trofeu_2', (-2, 11, -3.5), (1, 4, 1), 'amethyst'), C('body', 'trofeu_3', (2.5, 11, -3.5), (2, 3, 1), 'feather'),
        C('body', 'capa', (-4.5, 1.5, 2.75), (9, 14, 1), 'cloth'),
    ] + pair(C('right_arm', 'bracadeira', (-2, 3.75, -2), (4, 3, 4), 'brownleather'), 'left_arm'),
        [dict(cloth='bluecloth', pants='brownleather', fur='whitecloth'), dict(cloth='hoodgreen', pants='brownleather', fur='beardbrown', skin='exilroxo')],
        health=38, damage=8, speed=0.31, armor=4, egg=(0x33548E, 0xE6E4DE)),
    WarriorSpec('exilado_curandeiro', 'exilado', 'Curandeiro Exilado', 'Exile Healer', 'Ergue o cristal e fecha as feridas de quem está perto.', exilado, [
        C('head', 'mitra', (-4.5, -9.5, -4.5), (9, 3, 9), 'gold'), C('head', 'mitra_gema', (-1, -12, -5), (2, 5, 1), 'prisma'),
        C('head', 'cabelo_tras', (-4.5, -7, 3.75), (9, 10, 1), 'elfhairsilver'), C('head', 'tent_1', (-1.5, -1, -4.75), (1, 9, 1), 'skin'), C('head', 'tent_2', (0.5, -1, -4.75), (1, 9, 1), 'skin'),
        C('body', 'manto', (-6, -1, -3.5), (12, 4, 7), 'cloth'), C('body', 'manto_friso', (-6.25, 2.5, -3.75), (12, 1, 8), 'gold'),
        C('body', 'saia', (-5, 11, -3.25), (10, 9, 7), 'cloth'), C('body', 'estola', (-1.5, 3.5, -3.75), (3, 16, 1), 'faixa', face={'south': (["GGG", ".P.", "PPP", ".P.", "...", "GGG", "...", ".P.", "PPP", ".P.", "...", "GGG", "...", ".P.", "...", "GGG"], {'G': ('gold', 4), 'P': ('luz', 2)})}),
        C('body', 'aureola_1', (-1, -9, 5), (2, 5, 1), 'prisma'), C('body', 'aureola_2', (-7, -4, 5), (4, 2, 1), 'prisma'), C('body', 'aureola_3', (3, -4, 5), (4, 2, 1), 'prisma'),
        C('body', 'suporte', (-1, -4, 4), (2, 8, 1), 'gold'),
    ] + pair(C('right_arm', 'manga', (-2.5, -2.25, -2.5), (5, 8, 5), 'cloth'), 'left_arm') + pair(C('right_arm', 'punho', (-2.75, 5, -2.75), (5, 1, 5), 'gold'), 'left_arm'),
        [dict(cloth='whitecloth', faixa='purplecloth', pants='whitecloth'), dict(cloth='purplecloth', faixa='whitecloth', pants='purplecloth', skin='exilclaro')],
        health=42, damage=7, speed=0.28, armor=5, egg=(0xE6E4DE, 0xFFD65A)),
]


# arma, estilo de ataque (MELEE / BOW / MAGIC) e pocao lancada pelos magos
ARMAS = {
    'goblin_saqueador': ('povosdomundo:adaga_serrilhada', 'MELEE', ''),
    'goblin_arqueiro': ('povosdomundo:arco_goblin', 'BOW', ''),
    'goblin_xama': ('povosdomundo:cajado_osso', 'MAGIC', 'poison'),
    'goblin_bruto': ('povosdomundo:clava_sucata', 'MELEE', ''),
    'kobold_lanceiro': ('povosdomundo:lanca_cobre', 'MELEE', ''),
    'kobold_sapador': ('povosdomundo:martelo_kobold', 'MAGIC', 'harming'),
    'kobold_xama': ('povosdomundo:cajado_cristal', 'MAGIC', 'weakness'),
    'kobold_batedor': ('povosdomundo:adaga_kobold', 'MELEE', ''),
    'lizardfolk_lanceiro': ('povosdomundo:lanca_lizardfolk', 'MELEE', ''),
    'lizardfolk_cacador': ('povosdomundo:zarabatana', 'BOW', ''),
    'lizardfolk_xama': ('povosdomundo:cajado_totem', 'MAGIC', 'poison'),
    'lizardfolk_escudeiro': ('povosdomundo:maca_casco', 'MELEE', ''),
    'anao_guerreiro': ('povosdomundo:machado_anao', 'MELEE', ''),
    'anao_besteiro': ('povosdomundo:besta_ana', 'BOW', ''),
    'anao_ferreiro': ('povosdomundo:martelo_forja', 'MELEE', ''),
    'anao_guarda': ('povosdomundo:martelo_guerra', 'MELEE', ''),
    'elfo_arqueiro': ('povosdomundo:arco_elfo', 'BOW', ''),
    'elfo_duelista': ('povosdomundo:adaga_elfica', 'MELEE', ''),
    'elfo_guardiao': ('povosdomundo:espada_elfica', 'MELEE', ''),
    'elfo_mago': ('povosdomundo:cajado_mago', 'MAGIC', 'slowness'),
    'orc_guerreiro': ('povosdomundo:machado_orc', 'MELEE', ''),
    'orc_berserker': ('povosdomundo:machado_duplo', 'MELEE', ''),
    'orc_cacador': ('povosdomundo:arco_orc', 'BOW', ''),
    'orc_xama': ('povosdomundo:cajado_presas', 'MAGIC', 'harming'),
    'morto_cavaleiro': ('povosdomundo:espada_tumba', 'MELEE', ''),
    'morto_carnical': ('povosdomundo:cutelo_cripta', 'MELEE', ''),
    'morto_arqueiro': ('povosdomundo:arco_ossos', 'BOW', ''),
    'morto_necromante': ('povosdomundo:cajado_almas', 'MAGIC', 'harming'),
    'exilado_vindicante': ('povosdomundo:martelo_prisma', 'MELEE', ''),
    'exilado_sentinela': ('povosdomundo:lanca_prisma', 'MELEE', ''),
    'exilado_cacador': ('povosdomundo:arco_prisma', 'BOW', ''),
    'exilado_curandeiro': ('povosdomundo:cajado_luz', 'MAGIC', 'weakness'),
}
for _w in WARRIORS:
    _w.weapon, _w.style, _w.potion = ARMAS[_w.id]
