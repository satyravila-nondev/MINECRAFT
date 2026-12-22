"""Armas das classes de guerreiros. Modelos 3D montados na vertical (girados -45 como os vanilla)
e arcos/bestas 2D com estados de puxar."""
import math

from arte_base import Model3D, sprite
from itens_3d import DIAG, tool_display
import sprites_2d as S2


def lamina(name, cabo, guarda, lamina, comprimento, largura=2, ponta='silver', serrilhada=False, pomo='gold', gui=0.78):
    m = Model3D(name, rotation=DIAG)
    m.box('pomo', [7, -2.5, 7], [9, -1, 9], pomo)
    m.box('cabo', [7.25, -1, 7.25], [8.75, 4, 8.75], cabo, hide=('up', 'down'))
    m.box('guarda', [5, 4, 7], [11, 5.5, 9], guarda)
    w = largura / 2
    m.box('lamina', [8 - w, 5.5, 7.5], [8 + w, 5.5 + comprimento, 8.5], lamina, hide=('down',))
    m.box('fio', [8 - w - 0.5, 6, 7.65], [8 - w, 5.5 + comprimento - 1, 8.35], ponta, hide=('east',))
    m.box('ponta', [8 - w * 0.5, 5.5 + comprimento, 7.7], [8 + w * 0.5, 7 + comprimento, 8.3], ponta, hide=('down',))
    if serrilhada:
        for i in range(int(comprimento // 2)):
            y = 6.5 + i * 2
            m.box(f'dente_{i}', [8 + w, y, 7.7], [8 + w + 0.75, y + 0.9, 8.3], lamina, hide=('west',))
    return m, tool_display(gui)


def cajado(name, haste, topo, gema, estilo='cristal', gui=0.6):
    m = Model3D(name, rotation=DIAG)
    m.box('base', [7.25, -9, 7.25], [8.75, -8, 8.75], topo)
    m.box('haste', [7.4, -8, 7.4], [8.6, 16, 8.6], haste, hide=('up', 'down'))
    m.box('anel', [7, 14, 7], [9, 15, 9], topo)
    if estilo == 'cristal':
        m.box('garra_1', [6, 15, 7.5], [7, 18, 8.5], topo)
        m.box('garra_2', [9, 15, 7.5], [10, 18, 8.5], topo)
        m.box('cristal', [7, 15.5, 7], [9, 20.5, 9], gema)
        m.box('cristal_ponta', [7.5, 20.5, 7.5], [8.5, 22, 8.5], gema, hide=('down',))
    elif estilo == 'cranio':
        m.box('cranio', [6.5, 15, 6.5], [9.5, 18, 9.5], topo)
        m.box('olho_1', [6.9, 16.25, 9.5], [7.9, 17.25, 9.6], gema, hide=('north',))
        m.box('olho_2', [8.1, 16.25, 9.5], [9.1, 17.25, 9.6], gema, hide=('north',))
        m.box('chifre_1', [5.5, 17, 7.6], [6.5, 19.5, 8.4], 'bone')
        m.box('chifre_2', [9.5, 17, 7.6], [10.5, 19.5, 8.4], 'bone')
        m.box('pena', [7.6, 18, 7.6], [8.4, 21, 8.4], 'redcloth')
    elif estilo == 'presas':
        m.box('cranio', [6.25, 15, 6.25], [9.75, 18.5, 9.75], topo)
        m.box('focinho', [7, 15, 9.75], [9, 16.75, 11.5], topo, hide=('north',))
        m.box('olho_1', [6.6, 16.75, 9.75], [7.6, 17.75, 9.85], gema, hide=('north',))
        m.box('olho_2', [8.4, 16.75, 9.75], [9.4, 17.75, 9.85], gema, hide=('north',))
        for lado, x in (('e', 4.75), ('d', 9.75)):
            m.box(f'presa_{lado}', [x, 15.5, 7.4], [x + 1.5, 16.75, 8.6], 'bone')
            fora = x - 1 if lado == 'e' else x + 1.5
            m.box(f'presa_{lado}_2', [fora, 15.75, 7.5], [fora + 1, 19.5, 8.5], 'bone')
            m.box(f'presa_{lado}_3', [fora + (0.75 if lado == 'e' else -0.75), 19.5, 7.6], [fora + (1.75 if lado == 'e' else 0.25), 21, 8.4], 'bone')
        m.box('pena_1', [6.2, 9, 7.7], [7.2, 13.5, 8.3], 'feather')
        m.box('pena_2', [8.8, 10, 7.7], [9.8, 13.5, 8.3], 'redcloth')
    elif estilo == 'almas':
        m.box('garra_base', [6.5, 14.5, 6.5], [9.5, 15.5, 9.5], topo)
        for k, (x, z) in enumerate(((5.75, 5.75), (9.25, 5.75), (5.75, 9.25), (9.25, 9.25))):
            m.box(f'garra_{k}', [x, 15, z], [x + 1, 19.5, z + 1], topo)
            dx, dz = (0.75 if x < 8 else -0.75), (0.75 if z < 8 else -0.75)
            m.box(f'garra_ponta_{k}', [x + dx, 19.5, z + dz], [x + dx + 1, 21, z + dz + 1], topo)
        m.box('alma', [6.75, 16, 6.75], [9.25, 18.75, 9.25], gema)
        m.box('alma_topo', [7.4, 18.75, 7.4], [8.6, 20.25, 8.6], gema)
        m.box('vertebra_1', [6.8, 11, 6.8], [9.2, 12, 9.2], topo)
        m.box('vertebra_2', [6.8, 8, 6.8], [9.2, 9, 9.2], topo)
        m.box('trapo', [8.7, 6, 7.7], [9.9, 11, 8.3], 'mortalha')
    elif estilo == 'luz':
        m.box('base_gema', [6.5, 14.5, 6.5], [9.5, 15.5, 9.5], topo)
        m.box('arco_1', [4, 15, 7.4], [5.25, 20, 8.6], topo)
        m.box('arco_2', [10.75, 15, 7.4], [12, 20, 8.6], topo)
        m.box('arco_base', [5.25, 15, 7.4], [10.75, 16, 8.6], topo)
        m.box('arco_ponta_1', [5, 20, 7.6], [6.25, 21.5, 8.4], topo)
        m.box('arco_ponta_2', [9.75, 20, 7.6], [11, 21.5, 8.4], topo)
        m.box('cristal', [6.9, 16.75, 6.9], [9.1, 21, 9.1], gema)
        m.box('cristal_ponta', [7.4, 21, 7.4], [8.6, 23, 8.6], gema)
        m.box('luz', [7.5, 17.5, 9.1], [8.5, 20, 9.2], 'luz', hide=('north',))
        m.box('fita', [8.7, 8, 7.7], [9.9, 14, 8.3], 'purplecloth')
    elif estilo == 'totem':
        m.box('totem', [6.75, 14.5, 6.75], [9.25, 19, 9.25], topo)
        m.box('olhos', [7, 17, 9.25], [9, 17.75, 9.4], gema, hide=('north',))
        m.box('penas_1', [5.75, 18, 7.6], [6.75, 21, 8.4], 'lizardcrest')
        m.box('penas_2', [9.25, 18, 7.6], [10.25, 21, 8.4], 'emerald')
    elif estilo == 'folha':
        m.box('galho_1', [6, 15, 7.6], [7, 19, 8.4], haste)
        m.box('galho_2', [9, 15, 7.6], [10, 18.5, 8.4], haste)
        m.box('orbe', [7, 16.5, 7], [9, 18.5, 9], gema)
        m.box('folha_1', [5, 18.5, 7.7], [6.5, 20, 8.3], 'leaves')
        m.box('folha_2', [9.5, 18, 7.7], [11, 19.5, 8.3], 'leaves')
    return m, tool_display(gui)


def martelo(name, cabo, cabeca, detalhe, grande=False, gui=0.72):
    m = Model3D(name, rotation=DIAG)
    m.box('pomo', [7, -3, 7], [9, -1.5, 9], detalhe)
    m.box('cabo', [7.3, -1.5, 7.3], [8.7, 13, 8.7], cabo, hide=('up', 'down'))
    m.box('empunhadura', [7.05, -1, 7.05], [8.95, 4, 8.95], 'brownleather')
    if grande:
        m.box('cabeca', [3.5, 12, 6], [12.5, 17, 10], cabeca)
        m.box('face_1', [2.75, 11.5, 5.5], [3.5, 17.5, 10.5], detalhe, hide=('east',))
        m.box('face_2', [12.5, 11.5, 5.5], [13.25, 17.5, 10.5], detalhe, hide=('west',))
        m.box('runa', [6.5, 13, 10], [9.5, 16, 10.25], 'rune', hide=('north',))
    else:
        m.box('cabeca', [5, 12, 6.5], [11, 15.5, 9.5], cabeca)
        m.box('face_1', [4.25, 11.75, 6.25], [5, 15.75, 9.75], detalhe, hide=('east',))
        m.box('bico', [11, 12.75, 7.25], [13, 14.75, 8.75], cabeca, hide=('west',))
    return m, tool_display(gui)


def martelo_prisma(name, gui=0.68):
    """Cabeca de cristal bruto presa em garras de ouro."""
    m = Model3D(name, rotation=DIAG)
    m.box('pomo', [6.9, -5, 6.9], [9.1, -3, 9.1], 'prisma')
    m.box('cabo', [7.3, -3, 7.3], [8.7, 13, 8.7], 'silver', hide=('up', 'down'))
    m.box('empunhadura', [7.05, -2.5, 7.05], [8.95, 3, 8.95], 'purplecloth')
    m.box('anel', [6.6, 10.5, 6.6], [9.4, 12, 9.4], 'gold')
    m.box('nucleo', [5.5, 12, 6], [10.5, 17.5, 10], 'silver')
    m.box('friso', [7.25, 11.75, 5.75], [8.75, 17.75, 10.25], 'gold')
    for lado, x in (('e', 2), ('d', 10.5)):
        m.box(f'cristal_{lado}', [x, 12.5, 6.4], [x + 3.5, 17, 9.6], 'prisma')
        fora = x - 1.5 if lado == 'e' else x + 3.5
        m.box(f'cristal_{lado}_ponta', [fora, 13.5, 7.1], [fora + 1.5, 16, 8.9], 'prisma')
    m.box('topo', [7.2, 17.5, 7.2], [8.8, 20, 8.8], 'prisma')
    return m, tool_display(gui)


def lanca_prisma(name, gui=0.58):
    m = Model3D(name, rotation=DIAG)
    m.box('ponteira', [7, -9.5, 7], [9, -7.5, 9], 'prisma')
    m.box('haste', [7.35, -7.5, 7.35], [8.65, 15, 8.65], 'silver', hide=('up', 'down'))
    m.box('empunhadura', [7.1, -1, 7.1], [8.9, 5, 8.9], 'purplecloth')
    m.box('base', [6.5, 14, 6.75], [9.5, 15.5, 9.25], 'gold')
    m.box('asa_1', [4.75, 15, 7.5], [6.25, 19, 8.5], 'gold')
    m.box('asa_2', [9.75, 15, 7.5], [11.25, 19, 8.5], 'gold')
    m.box('lamina_1', [6.5, 15.5, 7.3], [9.5, 20, 8.7], 'prisma')
    m.box('lamina_2', [7, 20, 7.5], [9, 23, 8.5], 'prisma')
    m.box('lamina_3', [7.5, 23, 7.6], [8.5, 25, 8.4], 'prisma')
    return m, tool_display(gui)


def lanca_luar(name, gui=0.56):
    """A lanca da guarda da lua: folha comprida de gelo saindo de uma lua crescente dourada."""
    m = Model3D(name, rotation=DIAG)
    m.box('ponteira', [7, -9.5, 7], [9, -7.5, 9], 'geada')
    m.box('haste', [7.35, -7.5, 7.35], [8.65, 15, 8.65], 'luar', hide=('up', 'down'))
    m.box('empunhadura', [7.1, -1, 7.1], [8.9, 5, 8.9], 'luarlista')
    m.box('anel', [6.9, 9, 6.9], [9.1, 10, 9.1], 'gold')
    m.box('base', [5.5, 14.5, 7], [10.5, 16, 9], 'gold')
    m.box('lua_1', [4, 15.5, 7.2], [5.75, 18.5, 8.8], 'gold')
    m.box('lua_2', [10.25, 15.5, 7.2], [12, 18.5, 8.8], 'gold')
    m.box('ponta_1', [4.75, 18.5, 7.4], [5.75, 21, 8.6], 'gold')
    m.box('ponta_2', [10.25, 18.5, 7.4], [11.25, 21, 8.6], 'gold')
    m.box('folha_1', [6.75, 16, 7.4], [9.25, 21, 8.6], 'geada')
    m.box('folha_2', [7.1, 21, 7.5], [8.9, 24.5, 8.5], 'geada')
    m.box('folha_3', [7.5, 24.5, 7.6], [8.5, 27, 8.4], 'geada')
    return m, tool_display(gui)


def cajado_urso(name, gui=0.58):
    """O cajado do Lone Druid: galho torto com um cranio de urso na ponta e folhas nascendo nele."""
    m = Model3D(name, rotation=DIAG)
    m.box('raiz', [7, -9, 7], [9, -7, 9], 'swampwood')
    m.box('haste', [7.3, -7, 7.3], [8.7, 14, 8.7], 'swampwood', hide=('up', 'down'))
    m.box('no_1', [6.9, 2, 7], [9.1, 4, 9.1], 'darkwood')
    m.box('faixa', [7.05, 7, 7.05], [8.95, 9.5, 8.95], 'ursopelo')
    m.box('folha_1', [8.7, 4, 7.5], [11, 5, 8.7], 'leaves')
    m.box('folha_2', [5.2, 10, 7.4], [7.3, 11, 8.6], 'leaves')
    m.box('garfo_1', [4.5, 14, 7.4], [11.5, 15.5, 8.6], 'swampwood')
    m.box('galho_1', [3.75, 15, 7.5], [5, 21, 8.5], 'swampwood')
    m.box('galho_2', [11, 15, 7.5], [12.25, 19.5, 8.5], 'swampwood')
    m.box('broto_1', [2.75, 20, 7.2], [5.5, 22, 8.8], 'leaves')
    m.box('broto_2', [10.5, 19, 7.2], [13, 20.75, 8.8], 'leaves')
    m.box('cranio', [5.75, 15.5, 6], [10.25, 19.5, 10], 'bone')
    m.box('focinho', [6.75, 15.5, 10], [9.25, 17.5, 12.5], 'bone', hide=('north',))
    m.box('olho_1', [6.2, 17.25, 10], [7.4, 18.5, 10.1], 'emerald', hide=('north',))
    m.box('olho_2', [8.6, 17.25, 10], [9.8, 18.5, 10.1], 'emerald', hide=('north',))
    m.box('presa_1', [6.8, 14.25, 11.5], [7.5, 15.5, 12.3], 'bone')
    m.box('presa_2', [8.5, 14.25, 11.5], [9.2, 15.5, 12.3], 'bone')
    return m, tool_display(gui)


def garras_urso(name, gui=0.85):
    """Luva de pele com tres garras compridas saindo dos dedos."""
    m = Model3D(name, rotation=DIAG)
    m.box('punho', [6.5, -2, 6.5], [9.5, 3.5, 9.5], 'brownleather')
    m.box('pelo', [5.75, 2.5, 5.75], [10.25, 5.5, 10.25], 'ursopelo')
    m.box('placa', [5.25, 5.5, 6.25], [10.75, 7.5, 9.75], 'darkwood')
    m.box('runa', [7.25, 3.25, 10.25], [8.75, 4.75, 10.5], 'emerald', hide=('north',))
    for k, (x, alto) in enumerate(((5.4, 12.5), (7.4, 14), (9.4, 12.5))):
        m.box(f'garra_{k}', [x, 7.5, 7.2], [x + 1.2, alto, 8.8], 'bone')
        m.box(f'garra_ponta_{k}', [x + 0.1, alto, 6.4], [x + 1.1, alto + 2.5, 7.8], 'bone')
        m.box(f'garra_fim_{k}', [x + 0.25, alto + 2.5, 5.8], [x + 0.95, alto + 4, 6.8], 'emerald')
    return m, tool_display(gui)


def cajado_inverno(name, gui=0.56):
    """O cajado do Lich: haste de ferro roxo, gaiola dourada e um cristal de gelo com lascas soltas."""
    m = Model3D(name, rotation=DIAG)
    m.box('ponta_baixo', [7.4, -11, 7.4], [8.6, -8, 8.6], 'geada')
    m.box('base', [7, -8, 7], [9, -7, 9], 'gold')
    m.box('haste', [7.35, -7, 7.35], [8.65, 14, 8.65], 'lichmanto', hide=('up', 'down'))
    m.box('anel_1', [7, 0, 7], [9, 1, 9], 'gold')
    m.box('anel_2', [7, 6, 7], [9, 7, 9], 'gold')
    m.box('copo', [6.25, 13.5, 6.25], [9.75, 15, 9.75], 'gold')
    m.box('braco_1', [4.75, 14.5, 7.4], [6.25, 19, 8.6], 'gold')
    m.box('braco_2', [9.75, 14.5, 7.4], [11.25, 19, 8.6], 'gold')
    m.box('garra_1', [5.25, 19, 7.5], [6.5, 21, 8.5], 'gold')
    m.box('garra_2', [9.5, 19, 7.5], [10.75, 21, 8.5], 'gold')
    m.box('cristal_1', [6.75, 15.5, 6.75], [9.25, 21, 9.25], 'geada')
    m.box('cristal_2', [7.2, 21, 7.2], [8.8, 24, 8.8], 'geada')
    m.box('cristal_3', [7.6, 24, 7.6], [8.4, 26, 8.4], 'geada')
    m.box('lasca_1', [3.5, 21.5, 7.6], [4.5, 24, 8.4], 'geada')
    m.box('lasca_2', [11.5, 22.5, 7.6], [12.5, 25, 8.4], 'geada')
    return m, tool_display(gui)


def cajado_invocador(name, gui=0.56):
    """Haste roxa e branca com um tridente de ouro: uma orbe em cada ponta."""
    m = Model3D(name, rotation=DIAG)
    m.box('pomo', [7, -10, 7], [9, -8, 9], 'gold')
    m.box('pomo_gema', [7.4, -11, 7.4], [8.6, -10, 8.6], 'orbewex')
    m.box('haste', [7.35, -8, 7.35], [8.65, 14, 8.65], 'invroxo', hide=('up', 'down'))
    for i, y in enumerate((-4, 2, 8)):
        m.box(f'faixa_{i}', [7.1, y, 7.1], [8.9, y + 1.5, 8.9], 'invbranco' if i == 1 else 'gold')
    m.box('copo', [6.25, 14, 6.5], [9.75, 15.5, 9.5], 'gold')
    m.box('travessa', [2.5, 15.25, 7.25], [13.5, 16.5, 8.75], 'gold')
    m.box('ponta_1', [2.25, 16.5, 7.4], [3.25, 19, 8.6], 'gold')
    m.box('ponta_2', [12.75, 16.5, 7.4], [13.75, 19, 8.6], 'gold')
    m.box('ponta_3', [7.5, 16.5, 7.4], [8.5, 20.5, 8.6], 'gold')
    m.box('garra_1', [0.9, 18.5, 7.5], [1.7, 21.5, 8.5], 'gold')
    m.box('garra_2', [14.3, 18.5, 7.5], [15.1, 21.5, 8.5], 'gold')
    m.box('quas', [1.5, 19, 6.75], [4, 21.5, 9.25], 'orbequas')
    m.box('exort', [12, 19, 6.75], [14.5, 21.5, 9.25], 'orbeexort')
    m.box('wex', [6.5, 20.5, 6.5], [9.5, 23.5, 9.5], 'orbewex')
    m.box('wex_topo', [7.25, 23.5, 7.25], [8.75, 24.25, 8.75], 'orbewex')
    return m, tool_display(gui)


def foice_geada(name, gui=0.56):
    """Foice comprida: cabo escuro com faixas e uma lamina curva de gelo com dentes pendurados."""
    m = Model3D(name, rotation=DIAG)
    m.box('pomo', [7, -10, 7], [9, -8.5, 9], 'gold')
    m.box('cabo', [7.35, -8.5, 7.35], [8.65, 20, 8.65], 'lichmanto', hide=('up', 'down'))
    m.box('faixa_1', [7.1, -3, 7.1], [8.9, 1, 8.9], 'lichroxo')
    m.box('faixa_2', [7.1, 8, 7.1], [8.9, 11, 8.9], 'lichroxo')
    m.box('soquete', [6.5, 18, 6.75], [9.5, 22, 9.25], 'gold')
    m.box('chifre', [9.5, 19.5, 7.5], [12, 21, 8.5], 'gold')
    m.box('lamina_1', [2.5, 18.5, 7.4], [6.5, 22.5, 8.6], 'geada')
    m.box('lamina_2', [-1, 17.5, 7.5], [2.5, 21.5, 8.5], 'geada')
    m.box('lamina_3', [-3.5, 15, 7.6], [-1, 20, 8.4], 'geada')
    m.box('lamina_4', [-5, 11.5, 7.65], [-3.25, 17, 8.35], 'geada')
    m.box('lamina_5', [-5.5, 9, 7.7], [-4.5, 12, 8.3], 'geada')
    m.box('dente_1', [3.5, 16.5, 7.7], [4.5, 18.5, 8.3], 'geada')
    m.box('dente_2', [0.5, 15.5, 7.7], [1.5, 17.5, 8.3], 'geada')
    return m, tool_display(gui)


def clava(name, cabo, cabeca, pregos, gui=0.75):
    m = Model3D(name, rotation=DIAG)
    m.box('cabo', [7.3, -3, 7.3], [8.7, 8, 8.7], cabo, hide=('up',))
    m.box('cabeca_1', [6.25, 8, 6.25], [9.75, 13, 9.75], cabeca)
    m.box('cabeca_2', [5.75, 13, 5.75], [10.25, 17, 10.25], cabeca)
    for i, (x, y, z) in enumerate([(5.25, 14, 7.5), (10.25, 15, 7.5), (7.5, 15.5, 5.25), (7.5, 14, 10.25), (5.75, 10, 7.6), (9.75, 11, 7.6)]):
        m.box(f'prego_{i}', [x, y, z], [x + 0.6, y + 0.6, z + 0.6] if False else [x + 0.75, y + 0.75, z + 0.75], pregos)
    return m, tool_display(gui)


def lanca(name, haste, ponta, amarra, gui=0.58):
    m = Model3D(name, rotation=DIAG)
    m.box('ponteira', [7.1, -9, 7.1], [8.9, -7.5, 8.9], ponta)
    m.box('haste', [7.3, -7.5, 7.3], [8.7, 16, 8.7], haste, hide=('up', 'down'))
    m.box('amarra', [7.05, 13, 7.05], [8.95, 16, 8.95], amarra)
    m.box('ponta_1', [6.25, 16, 7.5], [9.75, 19, 8.5], ponta)
    m.box('ponta_2', [6.75, 19, 7.6], [9.25, 22, 8.4], ponta, hide=('down',))
    m.box('ponta_3', [7.4, 22, 7.7], [8.6, 24.5, 8.3], ponta, hide=('down',))
    return m, tool_display(gui)


def maca(name, cabo, cabeca, detalhe, gui=0.72):
    m = Model3D(name, rotation=DIAG)
    m.box('cabo', [7.3, -3, 7.3], [8.7, 11, 8.7], cabo, hide=('up',))
    m.box('empunhadura', [7.05, -2.5, 7.05], [8.95, 2, 8.95], 'brownleather')
    m.box('cabeca', [5.5, 11, 5.5], [10.5, 16, 10.5], cabeca)
    for i, (a, b2) in enumerate((([4.75, 12.5, 7.25], [5.5, 14.5, 8.75]), ([10.5, 12.5, 7.25], [11.25, 14.5, 8.75]),
                                 ([7.25, 12.5, 4.75], [8.75, 14.5, 5.5]), ([7.25, 12.5, 10.5], [8.75, 14.5, 11.25]),
                                 ([7.25, 16, 7.25], [8.75, 17, 8.75]))):
        m.box(f'espinho_{i}', a, b2, detalhe)
    return m, tool_display(gui)


def machado(name, cabo, lamina, fio, enfeite, duplo=False, gui=0.68):
    """Machado de guerra: lamina em degraus, que abre para o fio; duplo tem uma de cada lado."""
    m = Model3D(name, rotation=DIAG)
    alto = 17 if duplo else 15.5
    m.box('pomo', [6.9, -5, 6.9], [9.1, -3.5, 9.1], enfeite)
    m.box('cabo', [7.3, -3.5, 7.3], [8.7, alto + 1, 8.7], cabo, hide=('up',))
    m.box('empunhadura', [7.05, -3, 7.05], [8.95, 3, 8.95], 'brownleather')
    m.box('tira', [7.05, 7, 7.05], [8.95, 8.25, 8.95], 'redcloth')
    m.box('soquete', [6.6, alto - 6, 6.6], [9.4, alto, 9.4], lamina)
    m.box('ponta', [7.4, alto + 1, 7.4], [8.6, alto + 3.5, 8.6], enfeite, hide=('down',))
    for lado in ((-1, 1) if duplo else (-1,)):
        def caixa(nome, a, b, y0, y1, mat, esp):
            xs = sorted((8 + lado * a, 8 + lado * b))
            m.box(f'{nome}_{"d" if lado > 0 else "e"}', [xs[0], y0, 8 - esp], [xs[1], y1, 8 + esp], mat)
        caixa('raiz', 1.4, 3, alto - 5.2, alto - 0.8, lamina, 0.75)
        caixa('meio', 3, 4.6, alto - 6.4, alto + 0.4, lamina, 0.6)
        caixa('aba', 4.6, 6, alto - 8, alto + 1.8, lamina, 0.5)
        caixa('fio', 6, 7, alto - 7.2, alto + 1.0, fio, 0.35)
        caixa('bico', 4.9, 6.3, alto + 1.8, alto + 3, fio, 0.35)
        caixa('barba', 4.9, 6.3, alto - 9.2, alto - 8, fio, 0.35)
    if not duplo:
        m.box('contrapeso', [9.4, alto - 4.5, 7.2], [11.5, alto - 1.5, 8.8], enfeite, hide=('west',))
        m.box('contrapeso_ponta', [11.5, alto - 3.75, 7.5], [13.25, alto - 2.25, 8.5], enfeite, hide=('west',))
    return m, tool_display(gui)


def cutelo(name, cabo, metal, fio, gui=0.8):
    """Cutelo largo e lascado, com furo de pendurar."""
    m = Model3D(name, rotation=DIAG)
    m.box('pomo', [6.9, -1, 6.9], [9.1, 0.5, 9.1], 'bone')
    m.box('cabo', [7.3, 0.5, 7.3], [8.7, 6, 8.7], cabo)
    m.box('guarda', [6.5, 6, 7], [9.5, 7, 9], 'bone')
    m.box('costas', [7.5, 7, 7.5], [9, 17, 8.5], metal)
    m.box('folha', [5, 8, 7.6], [7.5, 17, 8.4], metal)
    m.box('fio_1', [4, 8.5, 7.75], [5, 11.5, 8.25], fio)
    m.box('fio_2', [4, 12.25, 7.75], [5, 14, 8.25], fio)
    m.box('fio_3', [4, 14.5, 7.75], [5, 17, 8.25], fio)
    m.box('gancho', [6.5, 17, 7.6], [9, 18.25, 8.4], metal)
    m.box('mancha', [5.5, 9, 8.4], [7, 12, 8.5], 'redcloth', hide=('north',))
    return m, tool_display(gui)


def espada_tumba(name, gui=0.66):
    """Montante de sepultura: guarda de costelas, caveira na cruz e runas acesas na lamina gasta."""
    m = Model3D(name, rotation=DIAG)
    m.box('pomo', [6.75, -5, 6.75], [9.25, -3, 9.25], 'bone')
    m.box('cabo', [7.3, -3, 7.3], [8.7, 3.5, 8.7], 'mortalha')
    m.box('cruz', [3.5, 3.5, 7.2], [12.5, 5, 8.8], 'verdete')
    m.box('cruz_ponta_1', [2.75, 4, 7], [4, 7, 9], 'bone')
    m.box('cruz_ponta_2', [12, 4, 7], [13.25, 7, 9], 'bone')
    m.box('caveira', [6.5, 3.25, 6.5], [9.5, 6.25, 9.5], 'bone')
    m.box('olho_1', [6.9, 4.6, 9.5], [7.7, 5.4, 9.6], 'alma', hide=('north',))
    m.box('olho_2', [8.3, 4.6, 9.5], [9.1, 5.4, 9.6], 'alma', hide=('north',))
    m.box('lamina_1', [6.25, 6.25, 7.5], [9.75, 15, 8.5], 'verdete')
    m.box('lamina_2', [6.5, 15, 7.5], [9.5, 20, 8.5], 'verdete')
    m.box('ponta', [7.25, 20, 7.6], [8.75, 22.5, 8.4], 'verdete')
    m.box('fio_1', [5.75, 7, 7.75], [6.25, 13, 8.25], 'steel')
    m.box('fio_2', [9.75, 9, 7.75], [10.25, 15, 8.25], 'steel')
    for k, y in enumerate((8, 11, 14, 17)):
        m.box(f'runa_{k}', [7.5, y, 7.4], [8.5, y + 1.5, 8.6], 'alma')
    return m, tool_display(gui)


def cutelo_acougueiro(name, gui=0.62):
    """Cutelo de acougue do tamanho de uma porta: folha larga, fio lascado e cabo enfaixado."""
    m = Model3D(name, rotation=DIAG)
    m.box('pomo', [6.75, -5, 6.75], [9.25, -3.5, 9.25], 'ferrugem')
    m.box('cabo', [7.25, -3.5, 7.25], [8.75, 5, 8.75], 'darkwood')
    m.box('faixa_1', [7, -2.5, 7], [9, -1, 9], 'leather')
    m.box('faixa_2', [7, 0.5, 7], [9, 2, 9], 'leather')
    m.box('gola', [6.25, 5, 6.75], [9.75, 6.5, 9.25], 'ferrugem')
    m.box('costas', [8.25, 6.5, 7.25], [10.25, 21, 8.75], 'ferrugem')
    m.box('folha', [3.25, 7.5, 7.5], [8.25, 21, 8.5], 'dsteel')
    m.box('canto', [4.5, 21, 7.5], [9.75, 22, 8.5], 'dsteel')
    m.box('fio_1', [2, 7.5, 7.75], [3.25, 11.5, 8.25], 'silver')
    m.box('fio_2', [2.5, 11.5, 7.75], [3.25, 12.5, 8.25], 'silver')
    m.box('fio_3', [2, 12.5, 7.75], [3.25, 16.5, 8.25], 'silver')
    m.box('fio_4', [2.4, 17.5, 7.75], [3.25, 21, 8.25], 'silver')
    for z0, z1, h in ((8.5, 8.65, 'north'), (7.35, 7.5, 'south')):
        m.box(f'mancha_1_{h}', [3.5, 8, z0], [6.5, 12, z1], 'tripa', hide=(h,))
        m.box(f'mancha_2_{h}', [3.5, 14, z0], [5, 18, z1], 'tripa', hide=(h,))
        m.box(f'furo_{h}', [6.25, 18, z0], [7.75, 19.5, z1], 'black', hide=(h,))
    return m, tool_display(gui)


def machado_redemoinho(name, gui=0.6):
    """O machado do Axe: meia-lua enorme de um lado, bico do outro, com sangue seco no fio."""
    m = Model3D(name, rotation=DIAG)
    m.box('pomo', [6.7, -7, 6.7], [9.3, -5, 9.3], 'gold')
    m.box('cabo', [7.2, -5, 7.2], [8.8, 20, 8.8], 'darkwood')
    for k, y in enumerate((-4, -1.5, 1)):
        m.box(f'faixa_{k}', [7, y, 7], [9, y + 1.5, 9], 'redcloth')
    m.box('soquete', [6.4, 11, 6.4], [9.6, 18.5, 9.6], 'gold')
    m.box('topo', [7.3, 20, 7.3], [8.7, 22.5, 8.7], 'dsteel')
    m.box('raiz', [4, 12, 7.1], [6.4, 17.5, 8.9], 'dsteel')
    m.box('meio', [2, 10.5, 7.3], [4, 19, 8.7], 'dsteel')
    m.box('aba', [0, 8.5, 7.45], [2, 21, 8.55], 'dsteel')
    m.box('fio', [-1.5, 9.5, 7.65], [0, 20, 8.35], 'silver')
    m.box('ponta_cima', [0, 21, 7.6], [2.5, 22.75, 8.4], 'silver')
    m.box('ponta_baixo', [0, 6.5, 7.6], [2.75, 8.5, 8.4], 'silver')
    m.box('bico', [9.6, 13, 7.3], [12, 16.5, 8.7], 'dsteel')
    m.box('bico_ponta', [12, 14, 7.6], [14.5, 15.75, 8.4], 'silver')
    for z0, z1, h in ((8.55, 8.75, 'north'), (7.25, 7.45, 'south')):
        m.box(f'sangue_1_{h}', [0, 10, z0], [1.2, 14, z1], 'rubra', hide=(h,))
        m.box(f'sangue_2_{h}', [0, 16, z0], [0.8, 19, z1], 'rubra', hide=(h,))
    return m, tool_display(gui)


def machadinha_provocador(name, gui=0.7):
    """Machadinha de uma mao, com penas de guerra e lamina vermelha."""
    m = Model3D(name, rotation=DIAG)
    m.box('pomo', [7, -3.5, 7], [9, -2.25, 9], 'bone')
    m.box('cabo', [7.35, -2.25, 7.35], [8.65, 13.5, 8.65], 'darkwood')
    m.box('faixa', [7.1, -1.5, 7.1], [8.9, 2.5, 8.9], 'brownleather')
    m.box('soquete', [6.8, 8, 6.8], [9.2, 12.5, 9.2], 'gold')
    m.box('raiz', [4.8, 8.5, 7.3], [6.8, 12, 8.7], 'rubra')
    m.box('aba', [3, 7, 7.45], [4.8, 13, 8.55], 'rubra')
    m.box('fio', [1.9, 6.5, 7.65], [3, 13.5, 8.35], 'silver')
    m.box('barba', [2.4, 5, 7.65], [4, 7, 8.35], 'silver')
    m.box('dente', [9.2, 9.25, 7.5], [11.5, 11.25, 8.5], 'bone')
    m.box('pena_1', [8.65, 4, 7.6], [9.9, 7.5, 8.1], 'feather')
    m.box('pena_2', [8.65, 3, 8.1], [9.4, 6, 8.5], 'feather')
    return m, tool_display(gui)


def _anzol(m, y, x=0.0):
    """Gancho de acougue apontado para cima, com farpa. y: onde comeca a haste."""
    m.box('olhal', [7 + x, y, 7], [9 + x, y + 1.5, 9], 'ferrugem')
    m.box('haste', [7.4 + x, y + 1.5, 7.4], [8.6 + x, y + 9, 8.6], 'dsteel')
    m.box('curva_1', [4.5 + x, y + 9, 7.3], [8.9 + x, y + 10.5, 8.7], 'dsteel')
    m.box('curva_2', [2.75 + x, y + 7, 7.3], [4.5 + x, y + 10, 8.7], 'dsteel')
    m.box('ponta', [2.25 + x, y + 3.5, 7.5], [3.75 + x, y + 7, 8.5], 'silver')
    m.box('ponta_fina', [2.6 + x, y + 2, 7.7], [3.4 + x, y + 3.5, 8.3], 'silver')
    m.box('farpa', [3.75 + x, y + 4, 7.7], [5 + x, y + 5, 8.3], 'silver')
    m.box('mancha', [2.5 + x, y + 5.5, 8.5], [3.5 + x, y + 7, 8.6], 'tripa', hide=('north',))


def gancho_acougueiro(name, gui=0.62):
    """Cabo, tres elos de corrente e o gancho."""
    m = Model3D(name, rotation=DIAG)
    m.box('pomo', [6.75, -5, 6.75], [9.25, -3.5, 9.25], 'ferrugem')
    m.box('cabo', [7.2, -3.5, 7.2], [8.8, 3.5, 8.8], 'brownleather')
    m.box('gola', [6.75, 3.5, 6.75], [9.25, 4.75, 9.25], 'ferrugem')
    for i in range(3):
        y, (a, b) = 4.75 + i * 2, ((6.75, 7.6) if i % 2 == 0 else (7.6, 6.75))
        m.box(f'elo_{i}', [a, y, b], [16 - a, y + 2.4, 16 - b], 'dsteel')
    _anzol(m, 11)
    return m, tool_display(gui)


def gancho_ponta(name):
    """So a ponta: o que voa preso na corrente (GanchoRenderer). Nao e um item."""
    m = Model3D(name)
    _anzol(m, 1)
    return m, {}


ARMAS_3D = [
    ('adaga_serrilhada', lambda: lamina('adaga_serrilhada', 'leather', 'copper', 'goblinsteel', 6, serrilhada=True, pomo='bone')),
    ('clava_sucata', lambda: clava('clava_sucata', 'darkwood', 'wood', 'goblinsteel')),
    ('cajado_osso', lambda: cajado('cajado_osso', 'darkwood', 'bone', 'emerald', 'cranio')),
    ('lanca_cobre', lambda: lanca('lanca_cobre', 'wood', 'copper', 'leather')),
    ('cajado_cristal', lambda: cajado('cajado_cristal', 'darkwood', 'copper', 'amethyst', 'cristal')),
    ('adaga_kobold', lambda: lamina('adaga_kobold', 'brownleather', 'copper', 'copper', 5, ponta='gold', pomo='amethyst')),
    ('cajado_totem', lambda: cajado('cajado_totem', 'swampwood', 'bone', 'emerald', 'totem')),
    ('maca_casco', lambda: maca('maca_casco', 'swampwood', 'scales', 'bone')),
    ('martelo_forja', lambda: martelo('martelo_forja', 'darkwood', 'dsteel', 'gold')),
    ('martelo_guerra', lambda: martelo('martelo_guerra', 'darkwood', 'steel', 'gold', grande=True)),
    ('adaga_elfica', lambda: lamina('adaga_elfica', 'cloth', 'silver', 'silver', 7, largura=2, ponta='emerald', pomo='emerald')),
    ('espada_elfica', lambda: lamina('espada_elfica', 'brownleather', 'gold', 'silver', 12, largura=2, ponta='silver', pomo='emerald', gui=0.7)),
    ('machado_orc', lambda: machado('machado_orc', 'darkwood', 'ferrugem', 'steel', 'bone')),
    ('machado_duplo', lambda: machado('machado_duplo', 'darkwood', 'dsteel', 'silver', 'bone', duplo=True, gui=0.62)),
    ('cajado_presas', lambda: cajado('cajado_presas', 'darkwood', 'bone', 'rune', 'presas')),
    ('espada_tumba', lambda: espada_tumba('espada_tumba')),
    ('cutelo_cripta', lambda: cutelo('cutelo_cripta', 'darkwood', 'ferrugem', 'steel')),
    ('cajado_almas', lambda: cajado('cajado_almas', 'darkwood', 'bone', 'alma', 'almas')),
    ('martelo_prisma', lambda: martelo_prisma('martelo_prisma')),
    ('lanca_prisma', lambda: lanca_prisma('lanca_prisma')),
    ('lanca_luar', lambda: lanca_luar('lanca_luar')),
    ('cajado_urso', lambda: cajado_urso('cajado_urso')),
    ('garras_urso', lambda: garras_urso('garras_urso')),
    ('cajado_inverno', lambda: cajado_inverno('cajado_inverno')),
    ('cajado_invocador', lambda: cajado_invocador('cajado_invocador')),
    ('foice_geada', lambda: foice_geada('foice_geada')),
    ('cajado_luz', lambda: cajado('cajado_luz', 'silver', 'gold', 'prisma', 'luz')),
    ('cutelo_acougueiro', lambda: cutelo_acougueiro('cutelo_acougueiro')),
    ('gancho_acougueiro', lambda: gancho_acougueiro('gancho_acougueiro')),
    ('gancho_ponta', lambda: gancho_ponta('gancho_ponta')),
    ('machado_redemoinho', lambda: machado_redemoinho('machado_redemoinho')),
    ('machadinha_provocador', lambda: machadinha_provocador('machadinha_provocador')),
    ('cajado_mago', lambda: cajado('cajado_mago', 'wood', 'gold', 'emerald', 'folha')),
]


# ------------------------------------------------------------------ arcos 2D
def arco(pal_limb, pal_tip, pal_grip, pull=0, recurvo=True):
    px = {}
    cx, cy = 4.0, 11.0
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - cx, y - cy)
            ang = math.degrees(math.atan2(x - cx, cy - y))
            if 8.3 <= d <= 9.7 and -2 <= ang <= 92:
                px[(x, y)] = pal_tip if (ang < 13 or ang > 77) else (pal_grip if 38 <= ang <= 52 else pal_limb)
    a, b = (4, 3), (12, 11)
    if pull == 0:
        pts = S2.line(a, b)
    else:
        vx, vy = round(8 - 1.3 * pull), round(7 + 1.3 * pull)
        pts = S2.line(a, (vx, vy)) + S2.line((vx, vy), b)
        for i in range(1, 9):
            px[(vx + i, vy - i)] = 'wood' if i < 7 else 'steel'
        px[(vx - 1, vy)] = 'feather'
    for p in pts:
        if p not in px or pull:
            px[p] = 'string'
    return sprite(S2.EMPTY, {}, extra=px)


def besta(pull=0):
    px = {}
    for i in range(11):                       # coronha diagonal
        px[(2 + i, 13 - i)] = 'darkwood'
        px[(3 + i, 13 - i)] = 'wood'
    for k in range(-5, 6):                    # arco atravessado
        x, y = 10 + k, 6 + k
        if 0 <= x < 16 and 0 <= y < 16:
            px[(x, y)] = 'steel' if abs(k) < 4 else 'dsteel'
    if pull:
        for p in S2.line((5, 1), (9, 7)) + S2.line((9, 7), (15, 11)):
            px[p] = 'string'
        for i in range(4):
            px[(9 + i, 7 - i)] = 'steel'
    else:
        for p in S2.line((5, 1), (15, 11)):
            px.setdefault(p, 'string')
    px[(4, 11)] = 'gold'
    return sprite(S2.EMPTY, {}, extra=px)


def zarabatana(pull=0):
    px = {}
    for i in range(13):
        px[(1 + i, 14 - i)] = 'straw' if i % 4 else 'brownleather'
        px[(2 + i, 14 - i)] = 'straw'
    px[(14, 1)] = 'bone'; px[(15, 0)] = 'bone'
    if pull:
        px[(13, 3)] = 'feather'
    return sprite(S2.EMPTY, {}, extra=px)


ARCOS_2D = {
    'arco_goblin': lambda p: arco('darkwood', 'bone', 'leather', p),
    'arco_ossos': lambda p: arco('bone', 'alma', 'mortalha', p),
    'arco_prisma': lambda p: arco('silver', 'prisma', 'gold', p),
    'arco_lunar': lambda p: arco('luar', 'geada', 'luarlista', p),
    'arco_orc': lambda p: arco('dsteel', 'bone', 'redcloth', p),
    'besta_ana': lambda p: besta(p),
    'zarabatana': lambda p: zarabatana(p),
}
