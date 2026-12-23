"""
Gera toda a arte do mod e uma folha de previa.

Uso (na raiz do projeto):
    pip install pillow numpy
    python tools/arte/gerar_arte.py              -> grava em src/main/resources/assets/povosdomundo
    python tools/arte/gerar_arte.py --previa X   -> tambem salva a folha de previa no arquivo X

Para criar um item novo: escreva a ficha em itens_3d.py (3D) ou sprites_2d.py (2D)
e registre aqui em GERAR_3D / GERAR_2D.
"""
import argparse
import json
import os
import sys

import numpy as np
from PIL import Image, ImageDraw, ImageFont

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from arte_base import raycast, save_sprite, view          # noqa: E402
import rustico as RU                                      # noqa: E402
import itens_3d as I3                                     # noqa: E402
import sprites_2d as S2                                   # noqa: E402
import entidades as EN                                    # noqa: E402
import estruturas as ES                                   # noqa: E402
import mobs as MB                                         # noqa: E402
import classes as CL
import criaturas as CK
import montarias as MO
import bosses as BO
import jakiro as JK
import forja as FO
import blocos_3d as BL
import altar as AT
import cidades as CI                                      # noqa: E402
import acampamento_orc as AO                              # noqa: E402
import catacumbas_mortos as CM                            # noqa: E402
import nave_exilados as NE                                # noqa: E402
import portal_arena as PA                                 # noqa: E402
import casas_elficas as CE                                # noqa: E402
import blocos_previa as BP                                # noqa: E402
import casas_racas as CR                                  # noqa: E402
import armas as AR                                        # noqa: E402
import textos as TX                                       # noqa: E402

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
ASSETS = os.path.join(ROOT, 'src/main/resources/assets/povosdomundo')
MODELS = os.path.join(ASSETS, 'models/item')
TEXTURES = os.path.join(ASSETS, 'textures/item')
ARMOR = os.path.join(ASSETS, 'textures/models/armor')
ENTITY_TEX = os.path.join(ASSETS, 'textures/entity')
JAVA_MODELS = os.path.join(ROOT, 'src/main/java/com/povosdomundo/client/model')

BOW_DISPLAY = {
    "thirdperson_righthand": {"rotation": [-80, 260, -40], "translation": [-1, -2, 2.5], "scale": [0.9, 0.9, 0.9]},
    "thirdperson_lefthand": {"rotation": [-80, -280, 40], "translation": [-1, -2, 2.5], "scale": [0.9, 0.9, 0.9]},
    "firstperson_righthand": {"rotation": [0, -90, 25], "translation": [1.13, 3.2, 1.13], "scale": [0.68, 0.68, 0.68]},
    "firstperson_lefthand": {"rotation": [0, 90, -25], "translation": [1.13, 3.2, 1.13], "scale": [0.68, 0.68, 0.68]},
}


def _deitada(giro, x, y, z, primeira=35, inclina=-90):
    """Arma de tiro na horizontal, com a ponta (canto de cima, a direita do desenho) para a frente."""
    return {
        "thirdperson_righthand": {"rotation": [inclina, 0, giro], "translation": [x, y, z], "scale": [0.9, 0.9, 0.9]},
        "thirdperson_lefthand": {"rotation": [inclina, 0, giro - 90], "translation": [x, y, z], "scale": [0.9, 0.9, 0.9]},
        "firstperson_righthand": {"rotation": [-90, 0, primeira], "translation": [1.13, 3.2, 1.13], "scale": [0.68, 0.68, 0.68]},
        "firstperson_lefthand": {"rotation": [-90, 0, primeira - 90], "translation": [1.13, 3.2, 1.13], "scale": [0.68, 0.68, 0.68]},
    }


DISPLAY_DE_TIRO = {
    'besta_ana': _deitada(30, 2, 0.1, -3),
    'zarabatana': _deitada(19, -2, -2.5, -5, inclina=-104),
}


def write_json(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w') as fp:
        json.dump(data, fp, indent=2)


def gerar():
    for d in (MODELS, TEXTURES, ARMOR):
        os.makedirs(d, exist_ok=True)
    out = {'3d': [], '2d': {}, 'armor': {}}

    # ---------- 3D ----------
    for fn in I3.ALL_3D:
        m, display = fn()
        m.pintor = RU.pintar_gasto
        m.write(MODELS, TEXTURES, display)
        out['3d'].append(m)
    shield, display, blocking = I3.escudo_goblin()
    shield.pintor = RU.pintar_gasto
    shield.write(MODELS, TEXTURES, display, parent=None, extra_models={
        "overrides": [{"predicate": {"blocking": 1}, "model": "povosdomundo:item/escudo_goblin_blocking"}]})
    write_json(os.path.join(MODELS, 'escudo_goblin_blocking.json'),
               {"parent": "povosdomundo:item/escudo_goblin", "display": blocking})
    out['3d'].append(shield)
    out['armas'] = []
    for name, fn in AR.ARMAS_3D:
        m, display = fn()
        m.pintor = RU.pintar_gasto
        m.write(MODELS, TEXTURES, display)
        out['armas'].append(m)
    for name, fn in AR.ARCOS_2D.items():
        save_sprite(fn(0), os.path.join(TEXTURES, name + '.png'))
        overrides = []
        for k, pull in enumerate((None, 0.65, 0.9)):
            save_sprite(fn(k + 1), os.path.join(TEXTURES, f'{name}_pulling_{k}.png'))
            write_json(os.path.join(MODELS, f'{name}_pulling_{k}.json'),
                       {"parent": f"povosdomundo:item/{name}", "textures": {"layer0": f"povosdomundo:item/{name}_pulling_{k}"}})
            pred = {"pulling": 1}
            if pull:
                pred["pull"] = pull
            overrides.append({"predicate": pred, "model": f"povosdomundo:item/{name}_pulling_{k}"})
        write_json(os.path.join(MODELS, name + '.json'), {"parent": "item/generated", "textures": {"layer0": f"povosdomundo:item/{name}"},
                                                          "display": DISPLAY_DE_TIRO.get(name, BOW_DISPLAY), "overrides": overrides})

    # ---------- 2D ----------
    sprites = {'adaga_goblin': S2.adaga_goblin(), 'arco_elfo': S2.arco_elfo(0)}
    for k in range(3):
        sprites[f'arco_elfo_pulling_{k}'] = S2.arco_elfo(k + 1)
    for race in ('goblin', 'kobold', 'lizardfolk', 'anao', 'elfo', 'orc', 'morto', 'exilado'):
        sprites[f'emblema_{race}'] = S2.emblema(race)
    sprites['elo_maldito'] = S2.elo_maldito()
    sprites['lasca_rubra'] = S2.lasca_rubra()
    sprites['coracao_gelido'] = S2.coracao_gelido()
    sprites['garra_ancestral'] = S2.garra_ancestral()
    sprites['fragmento_lunar'] = S2.fragmento_lunar()
    save_png(S2.flecha_lunar(), os.path.join(ENTITY_TEX, 'flecha_lunar.png'))
    sprites.update(S2.icones_armadura())
    for name, img in sprites.items():
        save_sprite(img, os.path.join(TEXTURES, name + '.png'))
        if name.startswith('arco_elfo_pulling'):
            write_json(os.path.join(MODELS, name + '.json'),
                       {"parent": "povosdomundo:item/arco_elfo", "textures": {"layer0": f"povosdomundo:item/{name}"}})
        elif name == 'arco_elfo':
            write_json(os.path.join(MODELS, name + '.json'), {
                "parent": "item/generated", "textures": {"layer0": "povosdomundo:item/arco_elfo"}, "display": BOW_DISPLAY,
                "overrides": [
                    {"predicate": {"pulling": 1}, "model": "povosdomundo:item/arco_elfo_pulling_0"},
                    {"predicate": {"pulling": 1, "pull": 0.65}, "model": "povosdomundo:item/arco_elfo_pulling_1"},
                    {"predicate": {"pulling": 1, "pull": 0.9}, "model": "povosdomundo:item/arco_elfo_pulling_2"}]})
        else:
            parent = 'item/handheld' if name == 'adaga_goblin' else 'item/generated'
            write_json(os.path.join(MODELS, name + '.json'),
                       {"parent": parent, "textures": {"layer0": f"povosdomundo:item/{name}"}})
    out['2d'] = sprites

    # ---------- Armadura no corpo ----------
    for race, fn in S2.ARMORS.items():
        l1, l2 = fn()
        Image.fromarray(l1.astype(np.uint8), 'RGBA').save(os.path.join(ARMOR, f'{race}_layer_1.png'))
        Image.fromarray(l2.astype(np.uint8), 'RGBA').save(os.path.join(ARMOR, f'{race}_layer_2.png'))
        out['armor'][race] = (l1, l2)

    # ---------- Armadura 3D e mobs ----------
    os.makedirs(ENTITY_TEX, exist_ok=True)
    os.makedirs(JAVA_MODELS, exist_ok=True)
    armors, mobs = [], []
    for fn, race, layer in EN.ARMOR_PIECES:
        spec = fn(out['armor'][race][layer])
        spec.allocate()
        img = spec.texture()
        save_png(img, os.path.join(ARMOR, spec.name + '.png'))
        spec.tex = img
        armors.append(spec)
    for fn in MB.ALL:
        mob = fn()
        mob.allocate()
        mob.texs = []
        for v in range(len(mob.palettes)):
            img = mob.texture(v)
            save_png(img, os.path.join(ENTITY_TEX, f'{mob.name}_{v}.png'))
            mob.texs.append(img)
        old = os.path.join(ENTITY_TEX, mob.name + '.png')
        if os.path.exists(old):
            os.remove(old)
        mobs.append(mob)
    warriors = []
    for spec in CL.WARRIORS:
        mob = spec.build()
        mob.allocate()
        mob.texs = []
        for v in range(len(mob.palettes)):
            img = mob.texture(v)
            save_png(img, os.path.join(ENTITY_TEX, f'{mob.name}_{v}.png'))
            mob.texs.append(img)
        warriors.append(mob)
    write_warriors(warriors)
    monstros = []
    for fn in CK.CRIATURAS + MO.MONTARIAS + CK.HUMANOIDES + BO.BOSSES + [JK.jakiro]:
        mob = fn()
        mob.allocate()
        mob.texs = []
        for v in range(len(mob.palettes)):
            img = mob.texture(v)
            save_png(img, os.path.join(ENTITY_TEX, f'{mob.name}_{v}.png'))
            mob.texs.append(img)
            if isinstance(mob, CK.Bicho) and mob.luz[..., 3].any():
                save_png(mob.luz, os.path.join(ENTITY_TEX, f'{mob.name}_{v}_brilho.png'))
        if fn is JK.jakiro:
            save_png(mob.olhos(mob.texs[0]), os.path.join(ENTITY_TEX, 'jakiro_olhos.png'))
        monstros.append(mob)
    write_monstros(data_root=os.path.join(ROOT, 'src/main/resources/data'))
    out['monstros'] = monstros
    mobs = mobs + warriors + monstros
    with open(os.path.join(JAVA_MODELS, 'GeneratedModels.java'), 'w') as fp:
        fp.write(EN.java_file(mobs, armors))
    out['armor3d'], out['mobs'], out['warriors'] = armors, mobs[:len(MB.ALL)], warriors

    # ---------- Estruturas (casas elficas) ----------
    data = os.path.join(ROOT, 'src/main/resources/data/povosdomundo')
    out['casas'] = []
    for i, fn in enumerate(CE.ALL, start=1):
        b = fn()
        b.write(os.path.join(data, f'structures/elfos/casa_{i}.nbt'))
        out['casas'].append(b)
    elf_names = [f'elfos/casa_{i}' for i in (1, 2, 3)]
    for fn in CR.ELFOS_NOVAS:
        b = fn()
        b.write(os.path.join(data, f'structures/elfos/{b.name}.nbt'))
        elf_names.append(f'elfos/{b.name}')
        out['casas'].append(b)
    ES.worldgen_race(data, 'elfos', elf_names, ["minecraft:forest", "minecraft:birch_forest",
                     "minecraft:old_growth_birch_forest", "minecraft:flower_forest", "minecraft:dark_forest"],
                     918273645, structure='casa_elfica', pool='elfos/casas', spacing=20, separation=6)
    out['racas'] = {}
    for k, (race, fns) in enumerate(CR.POR_RACA.items()):
        names = []
        out['racas'][race] = []
        for fn in fns:
            b = fn()
            b.write(os.path.join(data, f'structures/{race}/{b.name}.nbt'))
            names.append(f'{race}/{b.name}')
            out['racas'][race].append(b)
        ES.worldgen_race(data, race, names, CR.BIOMAS[race], 734512 + k * 1117)
    out['cidades'] = CI.gerar(data)
    out['acampamento'] = AO.gerar(data)
    out['catacumbas'] = CM.gerar(data)
    out['nave'] = NE.gerar(data)
    out['arena'] = PA.gerar()
    PA.textos()
    FO.gerar()
    BL.gerar()
    AT.gerar()
    return out


MONSTROS = {
    # id: (pt, en, descricao, biomas, peso, min, max, drops [(item, min, max)])
    'javali': ('Javali Presa-de-Ferro', 'Ironfang Boar', 'Inimigo dos goblins. Investe contra o alvo.',
               ['minecraft:savanna', 'minecraft:savanna_plateau', 'minecraft:plains', 'minecraft:sparse_jungle'], 30, 1, 3,
               [('minecraft:porkchop', 1, 3), ('minecraft:leather', 1, 2), ('minecraft:iron_nugget', 1, 4)]),
    'aranha_cristal': ('Aranha de Cristal', 'Crystal Spider', 'Inimiga dos kobolds. Envenena e estilhaça.',
                       ['minecraft:dripstone_caves', 'minecraft:lush_caves', 'minecraft:stony_peaks', 'minecraft:windswept_hills'], 40, 1, 2,
                       [('minecraft:amethyst_shard', 1, 3), ('minecraft:string', 1, 2), ('minecraft:spider_eye', 0, 1)]),
    'crocodilo': ('Crocodilo do Pântano', 'Swamp Crocodile', 'Inimigo dos lizardfolk. Prende a vítima.',
                  ['minecraft:swamp', 'minecraft:mangrove_swamp'], 35, 1, 2,
                  [('minecraft:leather', 1, 3), ('minecraft:bone', 1, 2), ('minecraft:scute', 0, 1)]),
    'troll': ('Troll da Montanha', 'Mountain Troll', 'Inimigo dos anões. Regenera no escuro, enfraquece ao sol.',
              ['minecraft:windswept_hills', 'minecraft:jagged_peaks', 'minecraft:frozen_peaks', 'minecraft:snowy_slopes',
               'minecraft:grove', 'minecraft:stony_peaks'], 12, 1, 1,
              [('minecraft:raw_iron', 2, 5), ('minecraft:moss_block', 1, 2), ('minecraft:bone', 2, 4)]),
    'ent': ('Ent Corrompido', 'Corrupted Ent', 'Inimigo dos elfos. Prende com raízes, teme o fogo.',
            ['minecraft:forest', 'minecraft:birch_forest', 'minecraft:dark_forest', 'minecraft:old_growth_birch_forest',
             'minecraft:flower_forest'], 10, 1, 1,
            [('minecraft:oak_log', 2, 5), ('minecraft:stick', 2, 6), ('minecraft:glow_berries', 1, 3)]),
    # montarias; sem biomas = so em estruturas (catacumbas)
    'lobo_gigante': ('Lobo Gigante', 'Giant Wolf', 'Montaria dos goblins. Dome com carne crua.',
                     ['minecraft:taiga', 'minecraft:old_growth_pine_taiga', 'minecraft:old_growth_spruce_taiga', 'minecraft:snowy_taiga',
                      'minecraft:dark_forest'], 8, 1, 3,
                     [('minecraft:leather', 1, 2), ('minecraft:bone', 0, 2)]),
    'cervo_real': ('Cervo Real', 'Royal Stag', 'Montaria dos elfos. Dome com maçã ou frutinhas.',
                   ['minecraft:forest', 'minecraft:birch_forest', 'minecraft:old_growth_birch_forest', 'minecraft:flower_forest', 'minecraft:meadow'], 8, 1, 3,
                   [('minecraft:leather', 1, 3), ('minecraft:bone', 0, 1)]),
    'corcel_ossudo': ('Corcel Ossudo', 'Bony Steed', 'Montaria dos mortos-vivos. Dome com ossos.', None, 0, 0, 0,
                      [('minecraft:bone', 2, 4), ('minecraft:soul_sand', 0, 1)]),
    'crocodilo_gigante': ('Crocodilo Gigante', 'Giant Crocodile', 'Montaria dos lizardfolk. Dome com peixe cru.',
                          ['minecraft:swamp', 'minecraft:mangrove_swamp'], 8, 1, 2, [('minecraft:leather', 1, 3), ('minecraft:bone', 1, 2)]),
    'dragonete': ('Dragonete', 'Dragonling', 'Montaria dos kobolds. Nasce de um ovo raro.', None, 0, 0, 0,
                  [('minecraft:leather', 1, 2), ('minecraft:amethyst_shard', 0, 2)]),
}


CAMPEOES = {
    'goblin': ('Chefe Goblin Rei-Sucata', 'Goblin Scrap King', 'minecraft:gold_ingot'),
    'kobold': ('Chefe Kobold Mestre-Mina', 'Kobold Minemaster', 'minecraft:raw_copper'),
    'lizardfolk': ('Chefe Lizardfolk Ancião-Pântano', 'Lizardfolk Swamp Elder', 'minecraft:scute'),
    'anao': ('Chefe Anão Senhor-da-Forja', 'Dwarf Forgelord', 'minecraft:iron_block'),
    'elfo': ('Chefe Elfo Guardião-da-Copa', 'Elf Canopy Warden', 'minecraft:emerald'),
    'orc': ('Chefe Orc Quebra-Crânios', 'Orc Skullbreaker', 'minecraft:ancient_debris'),
    'morto': ('Rei da Cripta', 'Crypt King', 'minecraft:experience_bottle'),
    'exilado': ('Comandante da Nave', 'Ship Commander', 'minecraft:echo_shard'),
}


OVO_RARO = {'campeao_kobold': 0.35, 'aranha_cristal': 0.015}      # quem pode deixar o Ovo de Dragonete


def ovo_raro(quem):
    return [{"rolls": 1, "conditions": [{"condition": "minecraft:killed_by_player"}, {"condition": "minecraft:random_chance", "chance": OVO_RARO[quem]}],
             "entries": [{"type": "minecraft:item", "name": "povosdomundo:ovo_de_dragonete"}]}] if quem in OVO_RARO else []


def write_monstros(data_root):
    for race, (pt, en, bonus) in CAMPEOES.items():
        cid = 'campeao_' + race
        write_json(os.path.join(data_root, 'povosdomundo/loot_tables/entities', cid + '.json'), {"type": "minecraft:entity", "pools": [
            {"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"povosdomundo:emblema_{race}"}]},
            {"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"povosdomundo:pedra_runica_{race}"}]},
            {"rolls": 1, "entries": [{"type": "minecraft:item", "name": bonus, "functions": [
                {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 2, "max": 5}}]}]}] + ovo_raro(cid)})
        TX.ENTIDADES[cid] = (pt, en, f'Chefe {dict(anao='da cidade anã', elfo='da cidade élfica', orc='do acampamento orc', morto='das catacumbas', exilado='da nave caída').get(race, 'da cidade ' + race)}. Derrote-o para obter o Emblema.')
    for bid, (pt, en, desc, drops) in BO.FICHAS.items():
        write_json(os.path.join(data_root, 'povosdomundo/loot_tables/entities', bid + '.json'), {"type": "minecraft:entity", "pools": [
            {"rolls": 1, "entries": [{"type": "minecraft:item", "name": item, "functions": [
                {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": a, "max": b}}]}]} for item, a, b in drops]})
        TX.ENTIDADES[bid] = (pt, en, desc)
    write_json(os.path.join(data_root, 'povosdomundo/recipes/sela.json'), {
        "type": "minecraft:crafting_shaped", "category": "equipment", "pattern": ["LLL", "LFL", "C C"],
        "key": {"L": {"item": "minecraft:leather"}, "F": {"item": "minecraft:string"}, "C": {"item": "minecraft:copper_ingot"}},
        "result": {"item": "minecraft:saddle"}})
    # conquista escondida, usada pela missao do FTB Quests: domar qualquer montaria
    montarias = ('lobo_gigante', 'javali_guerra', 'cervo_real', 'corcel_ossudo', 'crocodilo_gigante', 'dragonete')
    write_json(os.path.join(data_root, 'povosdomundo/advancements/montaria.json'), {
        "criteria": {m: {"trigger": "minecraft:tame_animal", "conditions": {"entity": {"type": "povosdomundo:" + m}}} for m in montarias},
        "requirements": [list(montarias)]})
    # monstros selvagens: loot tables, biome modifiers (spawn) e textos
    for mid, (pt, en, desc, biomes, weight, mn, mx, drops) in MONSTROS.items():
        pools = [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": item, "functions": [
            {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": a, "max": b}},
            {"function": "minecraft:looting_enchant", "count": {"type": "minecraft:uniform", "min": 0, "max": 1}}]}]}
            for item, a, b in drops] + ovo_raro(mid)
        write_json(os.path.join(data_root, 'povosdomundo/loot_tables/entities', mid + '.json'),
                   {"type": "minecraft:entity", "pools": pools})
        if biomes:
            write_json(os.path.join(data_root, 'povosdomundo/forge/biome_modifier', 'spawn_' + mid + '.json'),
                       {"type": "forge:add_spawns", "biomes": biomes,
                        "spawners": {"type": f"povosdomundo:{mid}", "weight": weight, "minCount": mn, "maxCount": mx}})
        TX.ENTIDADES[mid] = (pt, en, desc)


def write_warriors(warriors):
    """Gera entity/WarriorType.java, nomes (pt/en) e modelos dos ovos."""
    rows = []
    for m in warriors:
        w = m.spec
        sx = m.scale[0]
        rows.append(f'    {w.id.upper()}("{w.id}", Race.{w.race.upper()}, {float(w.health)}D, {float(w.damage)}D, {w.speed}D, '
                    f'{float(w.armor)}D, {m.hitbox[0]}F, {m.hitbox[1]}F, {sx}F, 0x{w.egg[0]:06X}, 0x{w.egg[1]:06X}, '
                    f'"{w.weapon}", Style.{w.style}, "{w.potion}")')
    java = '''package com.povosdomundo.entity;

// ARQUIVO GERADO por tools/arte/gerar_arte.py (fichas em tools/arte/classes.py)

/** Classes de guerreiros: atributos, tamanho e cores do ovo. */
public enum WarriorType {
''' + ',\n'.join(rows) + ''';

    public final String id;
    public final Race race;
    public final double health, damage, speed, armor;
    public final float width, height, scale;
    public final int eggBase, eggSpots;
    public final String weapon;
    public final Style style;
    public final String potion;

    public enum Style { MELEE, BOW, MAGIC }

    WarriorType(String id, Race race, double health, double damage, double speed, double armor,
                float width, float height, float scale, int eggBase, int eggSpots,
                String weapon, Style style, String potion) {
        this.weapon = weapon;
        this.style = style;
        this.potion = potion;
        this.id = id;
        this.race = race;
        this.health = health;
        this.damage = damage;
        this.speed = speed;
        this.armor = armor;
        this.width = width;
        this.height = height;
        this.scale = scale;
        this.eggBase = eggBase;
        this.eggSpots = eggSpots;
    }
}
'''
    with open(os.path.join(ROOT, 'src/main/java/com/povosdomundo/entity/WarriorType.java'), 'w') as fp:
        fp.write(java)
    for lang, attr in (('pt_br', 'pt'), ('en_us', 'en')):
        p = os.path.join(ASSETS, 'lang', lang + '.json')
        d = json.load(open(p, encoding='utf-8'))
        for m in warriors:
            w = m.spec
            name = getattr(w, attr)
            d[f'entity.povosdomundo.{w.id}'] = name
            d[f'item.povosdomundo.ovo_{w.id}'] = f'Ovo Gerador de {name}' if lang == 'pt_br' else f'{name} Spawn Egg'
            d[f'tooltip.povosdomundo.ovo_{w.id}'] = w.desc if lang == 'pt_br' else 'Defends its people.'
        with open(p, 'w', encoding='utf-8') as fp:
            json.dump(d, fp, ensure_ascii=False, indent=2)
    for m in warriors:
        write_json(os.path.join(MODELS, f'ovo_{m.name}.json'), {"parent": "minecraft:item/template_spawn_egg"})


def write_lang_extra():
    for lang in ('pt_br', 'en_us'):
        p = os.path.join(ASSETS, 'lang', lang + '.json')
        d = json.load(open(p, encoding='utf-8'))
        for k, (pt, en, desc) in TX.ITENS.items():
            d[f'item.povosdomundo.{k}'] = pt if lang == 'pt_br' else en
            d[f'tooltip.povosdomundo.{k}'] = desc if lang == 'pt_br' else en
        for k, (pt, en) in TX.SEM_OVO.items():
            d[f'entity.povosdomundo.{k}'] = pt if lang == 'pt_br' else en
        for k, (pt, en, desc) in TX.ENTIDADES.items():
            d[f'entity.povosdomundo.{k}'] = pt if lang == 'pt_br' else en
            d[f'item.povosdomundo.ovo_{k}'] = (f'Ovo Gerador de {pt}' if lang == 'pt_br' else f'{en} Spawn Egg')
            d[f'tooltip.povosdomundo.ovo_{k}'] = desc if lang == 'pt_br' else en
            write_json(os.path.join(MODELS, f'ovo_{k}.json'), {"parent": "minecraft:item/template_spawn_egg"})
        with open(p, 'w', encoding='utf-8') as fp:
            json.dump(d, fp, ensure_ascii=False, indent=2)


def save_png(img, path):
    Image.fromarray(np.clip(img, 0, 255).astype(np.uint8), 'RGBA').save(path)


# ==================================================================================
#  Previa
# ==================================================================================
def mannequin(armor):
    """Boneco do jogador com o set completo (cada peca com a textura da sua raca)."""
    skin = np.zeros((64, 64, 4))
    skin[..., :3] = 120
    skin[..., 3] = 255
    for y in range(64):
        skin[y, :, :3] = 105 + (y % 8) * 3
    tex = {'skin': skin}
    parts = {
        'head': ([-4, 24, -4], [4, 32, 4], S2.HEAD),
        'body': ([-4, 12, -2], [4, 24, 2], S2.BODY),
        'arm_r': ([-8, 12, -2], [-4, 24, 2], S2.ARM), 'arm_l': ([4, 12, -2], [8, 24, 2], S2.ARM),
        'leg_r': ([-4, 0, -2], [0, 12, 2], S2.LEG), 'leg_l': ([0, 0, -2], [4, 12, 2], S2.LEG),
    }

    def uv(faces):
        return {f: (x, y, x + w, y + h) for f, (x, y, w, h) in faces.items()}

    els = []
    for name, (f, t, faces) in parts.items():
        els.append(dict(f=f, t=t, uv=uv(faces), tex='skin'))
    pieces = [('elfo', 0, ['head'], 1.0), ('anao', 0, ['body', 'arm_r', 'arm_l'], 1.0),
              ('lizardfolk', 1, ['body', 'leg_r', 'leg_l'], 0.5), ('kobold', 0, ['leg_r', 'leg_l'], 1.0)]
    for race, layer, names, inflate in pieces:
        key = f'{race}_{layer}'
        tex[key] = armor[race][layer]
        for n in names:
            f, t, faces = parts[n]
            els.append(dict(f=[v - inflate for v in f], t=[v + inflate for v in t], uv=uv(faces), tex=key))
    return els, tex


def mannequin3d(armors):
    skin = np.zeros((64, 64, 4))
    for y in range(64):
        skin[y, :, :3] = 105 + (y % 8) * 3
    skin[..., 3] = 255
    base = EN.EntityModelSpec('pele', 'pele', [])
    els = base.elements('skin')
    tex = {'skin': skin}
    visible = {'capacete_elfo': {'head'}, 'peitoral_anao': {'body', 'right_arm', 'left_arm'},
               'calcas_lizardfolk': {'body', 'right_leg', 'left_leg'}, 'botas_kobold': {'right_leg', 'left_leg'}}
    allparts = {'head', 'body', 'right_arm', 'left_arm', 'right_leg', 'left_leg'}
    for a in armors:
        tex[a.name] = a.tex
        els += a.elements(a.name, hidden=allparts - visible[a.name])
    return els, tex


def label(img, text):
    d = ImageDraw.Draw(img)
    try:
        font = ImageFont.truetype('DejaVuSans-Bold.ttf', 18)
    except OSError:
        font = ImageFont.load_default()
    d.text((14, img.height - 30), text, fill=(225, 228, 235, 255), font=font)
    return img


def previa(out, path):
    BG = (34, 36, 44, 255)
    cell = 360
    tiles = []
    nomes = {'martelo_kobold': 'Martelo-Picareta Kobold', 'machado_anao': 'Machado Runico Anao',
             'lanca_lizardfolk': 'Lanca Lizardfolk', 'escudo_goblin': 'Escudo Goblin'}
    for m in out['3d']:
        span = 36 if m.name == 'lanca_lizardfolk' else (30 if m.name == 'machado_anao' else 26)
        im = Image.new('RGBA', (cell * 2, cell), BG)
        im.alpha_composite(m.render(view(0, 0), cell, span=span), (0, 0))
        im.alpha_composite(m.render(view(25, -35) if m.name != 'escudo_goblin' else view(15, -25), cell, span=span), (cell, 0))
        tiles.append(label(im, nomes[m.name] + ' (3D)'))
    els, tex = mannequin3d(out['armor3d'])
    im = Image.new('RGBA', (cell * 2, cell), BG)
    im.alpha_composite(raycast(els, tex, view(10, -30), cell, span=46, center=(0, 18, 0)), (0, 0))
    im.alpha_composite(raycast(els, tex, view(10, 150), cell, span=46, center=(0, 18, 0)), (cell, 0))
    tiles.append(label(im, 'Armadura 3D completa (frente e costas)'))

    order = ['adaga_goblin', 'arco_elfo', 'arco_elfo_pulling_0', 'arco_elfo_pulling_1', 'arco_elfo_pulling_2',
             'botas_kobold', 'calcas_lizardfolk', 'peitoral_anao', 'capacete_elfo',
             'emblema_goblin', 'emblema_kobold', 'emblema_lizardfolk', 'emblema_anao', 'emblema_elfo']
    s2 = Image.new('RGBA', (cell * 2, cell * 2 - 60), BG)
    sz = 128
    for i, n in enumerate(order):
        sp = Image.fromarray(out['2d'][n].astype(np.uint8), 'RGBA').resize((sz, sz), Image.NEAREST)
        x, y = 22 + (i % 5) * 138, 20 + (i // 5) * 200
        slot = Image.new('RGBA', (sz + 16, sz + 16), (139, 139, 139, 255))
        slot.alpha_composite(sp, (8, 8))
        s2.alpha_composite(slot, (x - 8, y))
    tiles.append(label(s2, 'Itens 2D: adaga, arco (4 estados), armaduras e emblemas'))

    W = cell * 4
    mob_row = Image.new('RGBA', (W, 3 * 330 + 60), BG)
    for i, m in enumerate(out['mobs']):
        for v in range(3):
            els = m.elements(v, 't')
            img = raycast(els, {'t': m.texs[v]}, view(8, -32), 300, span=40, center=(0, 16, 0))
            mob_row.alpha_composite(img, (i * 288 - 6, v * 330 + 10))
    label(mob_row, 'Moradores: Goblin, Kobold, Lizardfolk, Anao e Elfo (3 variacoes cada)')
    ims = [BP.render({k: (v[0], v[1]) for k, v in c.blocks.items()}, px=12) for c in out['casas']]
    casas = Image.new('RGBA', (W, max(i.height for i in ims) + 50), BG)
    x = 0
    for im in ims:
        casas.alpha_composite(im, (x, 0))
        x += im.width - 20
    label(casas, 'Casas elficas: Casa do Artesao, Casa da Grande Arvore e Torre de Vigia')
    rows = [[tiles[0], tiles[1]], [tiles[2], tiles[3]], [tiles[4], tiles[5]], [mob_row], [casas]]
    H = sum(max(t.height for t in r) for r in rows)
    sheet = Image.new('RGBA', (W, H), BG)
    y = 0
    for r in rows:
        x = 0
        for t in r:
            sheet.alpha_composite(t, (x, y))
            x += t.width
        y += max(t.height for t in r)
    sheet.convert('RGB').save(path)
    return path


if __name__ == '__main__':
    ap = argparse.ArgumentParser()
    ap.add_argument('--previa')
    args = ap.parse_args()
    result = gerar()
    write_lang_extra()
    import cartas
    cartas.gerar()
    if args.previa:
        previa(result, args.previa)
    print('arte gerada em', ASSETS)
