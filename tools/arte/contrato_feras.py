"""
As outras cinco feras de contrato, cada uma com corpo proprio. O desenho sempre conta a historia dela e da uma pista da fraqueza:
Quebra-Cerca anda com a cerca pendurada e flechas velhas no pescoco; Velho Mordida carrega o barco que afundou; a Viuva e de vidro
e ja esta trincada; a Raiz Negra tem machados cravados; o Conde leva o trono nas costas, o sino no peito e o ouro da coroa derretido no cranio.
"""
import math

import numpy as np

import mobs as MB
from criaturas import Bicho, Part, Selvagem
from sprites_2d import box_faces

C, PI = MB.C, math.pi


def _galho(part, nome, base, trechos, papel):
    """Galho em pedacos que sempre se encostam. trechos: (comprimento, angulo, grossura); angulo 0 sobe, positivo cai para a direita."""
    (x, y, z), out = base, []
    for i, (l, a, g) in enumerate(trechos):
        out.append(C(part, f'{nome}_{i}', (-g / 2, -l, -g / 2), (g, l + (i > 0), g), papel, pose=(x, y, z, 0, 0, a)))
        x, y = x + l * math.sin(a), y - l * math.cos(a)
    return out


def _flecha(part, nome, x, y, z, ang):
    """Flecha velha: haste e pena. ang gira em volta de x."""
    return [C(part, nome + '_haste', (-.5, -10, -.5), (1, 11, 1), 'cabo', pose=(x, y, z, ang, 0, 0)), C(part, nome + '_pena', (-1.5, -11, -.5), (3, 4, 1), 'pena', pose=(x, y, z, ang, 0, 0))]


def _machado(part, nome, x, y, z, ang, eixo='z'):
    """Machado cravado: o cabo sobe do corte, a lamina entra na casca."""
    p = (x, y, z, ang if eixo == 'x' else 0, 0, ang if eixo == 'z' else 0)
    return [C(part, nome + '_cabo', (-1, -15, -1), (2, 16, 2), 'cabo', pose=p), C(part, nome + '_ferro', (-1.5, -2, -5), (3, 5, 7), 'ferro', pose=p)]


# ------------------------------------------------------------------ quebra-cerca
def quebra_cerca():
    olhos = (["............", ".DDDD..DDDD.", ".DEED..DEED.", ".DDEE..EEDD.", "..DDD..DDD..", "............", "............"], {'E': ('flame', 2), 'D': ('breu', 0)})
    venta = (["..........", ".NN....NN.", ".NNN..NNN.", "..N....N..", ".........."], {'N': ('breu', 0)})
    parts = [Part('body', (0, 0, 0)), Part('head', (0, 0, -13), kind='head'), Part('cauda', (0, -3, 14), rot=(.4, 0, 0), kind='tail'),
             Part('perna_fe', (-6, 9, -8), kind='leg', phase=0.0), Part('perna_fd', (6, 9, -8), kind='leg', phase=PI), Part('perna_te', (-6, 9, 10), kind='leg', phase=PI), Part('perna_td', (6, 9, 10), kind='leg', phase=0.0)]
    cubes = [
        C('body', 'torso', (-9, -8, -12), (18, 19, 26), 'pelo'), C('body', 'corcova', (-8, -15, -13), (16, 9, 17), 'pelo'), C('body', 'garupa', (-8, -10, 5), (16, 5, 8), 'pelo'), C('body', 'barriga', (-7, 10, -9), (14, 3, 20), 'couro'),
        C('body', 'ferida_1', (8.4, -4, -4), (1, 8, 7), 'carne'), C('body', 'ferida_2', (-9.4, 1, 3), (1, 6, 8), 'carne'), C('body', 'papada', (-6, 4, -16), (12, 9, 5), 'couro'),
        C('body', 'corda_1', (-10, -9, -1), (20, 21, 2), 'corda'), C('body', 'corda_2', (-10, -11, 7), (20, 23, 2), 'corda'),
        # o pedaco de cerca que veio junto e nunca saiu: duas travessas e tres mouroes, atravessados no peito
        C('body', 'travessa_1', (-19, -1, -1), (37, 3, 2), 'cerca', pose=(0, -9, -15, 0, 0, .14)), C('body', 'travessa_2', (-16, -1, -1), (31, 3, 2), 'cerca', pose=(-1, 5, -17, 0, 0, -.1)),
        C('body', 'mourao_1', (-2, -16, -2), (4, 31, 4), 'cerca', pose=(-14, 0, -14, 0, 0, -.1)), C('body', 'mourao_2', (-2, -12, -2), (4, 24, 4), 'cerca', pose=(14, 1, -14, 0, 0, .16)),
        C('body', 'ponta_1', (-1, -19, -1), (2, 3, 2), 'cerne', pose=(-14, 0, -14, 0, 0, -.1)), C('body', 'ponta_2', (-1, -15, -1), (2, 3, 2), 'cerne', pose=(14, 1, -14, 0, 0, .16)),
        C('body', 'arame_1', (-11, 0, -18), (23, 1, 1), 'arame'), C('body', 'no_1', (-15, -10, -17), (3, 4, 3), 'corda'), C('body', 'no_2', (12, -8, -17), (3, 4, 3), 'corda'),
        # estacas cravadas no lombo, uma com o chapeu do espantalho
        C('body', 'estaca_1', (-1.5, -26, -1.5), (3, 28, 3), 'cerca', pose=(4, -9, 1, 0, 0, .35)), C('body', 'estaca_2', (-1, -14, -1), (3, 16, 3), 'cerca', pose=(-5, -8, 8, -.5, 0, 0)), C('body', 'estaca_3', (-1, -11, -1), (3, 13, 3), 'cerca', pose=(-7, -9, -2, 0, 0, -.55)),
        C('body', 'chapeu_aba', (-7, -17, -7), (14, 1, 14), 'palha', pose=(4, -9, 1, 0, 0, .35)), C('body', 'chapeu_copa', (-4, -21, -4), (8, 4, 8), 'palha', pose=(4, -9, 1, 0, 0, .35)), C('body', 'chapeu_fita', (-4.4, -18.4, -4.4), (9, 1, 9), 'pena', pose=(4, -9, 1, 0, 0, .35)),
        C('head', 'cranio', (-6, -7, -9), (12, 14, 11), 'pelo', face={'south': olhos}), C('head', 'testa', (-7, -8, -10), (14, 4, 5), 'osso'), C('head', 'focinho', (-4, 0, -18), (8, 7, 10), 'couro'), C('head', 'venta', (-5, -1, -20), (10, 8, 2), 'carne', face={'south': venta}),
        C('head', 'queixo', (-3, 6, -17), (6, 4, 15), 'couro'), C('head', 'argola', (-2, 6, -21), (4, 4, 1), 'arame', holes={'south': (1, 1, 2, 2), 'north': (1, 1, 2, 2)}),
        C('head', 'bochecha_e', (-8, 0, -8), (3, 8, 7), 'pelo'), C('head', 'bochecha_d', (5, 0, -8), (3, 8, 7), 'pelo'),
        # presa inteira, em gancho, e a outra partida com um caco de tabua
        C('head', 'presa_1', (-8, 4, -17), (4, 4, 8), 'osso'), C('head', 'presa_2', (-9, -7, -19), (4, 12, 4), 'osso'), C('head', 'presa_3', (-8, -13, -17), (3, 8, 3), 'osso'), C('head', 'presa_4', (-7, -16, -14), (2, 5, 2), 'osso'),
        C('head', 'toco_1', (4, 4, -16), (4, 4, 7), 'osso'), C('head', 'toco_2', (5, -1, -17), (3, 6, 3), 'osso'), C('head', 'tabua', (1, 0, -19), (11, 3, 1), 'cerca', pose=(0, 0, 0, 0, 0, -.2)),
        C('head', 'orelha_e', (-3, -7, -1), (4, 8, 2), 'pelo', pose=(-6, -5, 0, 0, 0, -.7)), C('head', 'orelha_d', (-1, -4, -1), (4, 5, 2), 'pelo', pose=(6, -5, 0, 0, 0, .9)),
        C('cauda', 'rabo', (-1, 0, -1), (2, 10, 2), 'couro'), C('cauda', 'tufo', (-2, 9, -2), (4, 5, 4), 'crina')]
    for i, (x, z, a, l) in enumerate(((0, -14, 7, 4), (-1, -10, 9, 4), (1, -6, 6, 4), (-1, -2, 8, 4), (0, 3, 5, 4), (1, 7, 7, 4), (0, 11, 5, 3))):      # crina em mechas
        topo = -14 if z < 3 else -9
        cubes.append(C('body', f'crina_{i}', (-1.5, -a, -l / 2), (3, a + 1, l), 'crina', pose=(x, topo, z, -.35, 0, 0)))
    for i, (x, z, a) in enumerate(((-9.4, -10, 11), (-9.4, -5, 8), (8.4, -9, 9), (8.4, 6, 10), (-9.4, 10, 9))):
        cubes.append(C('body', f'pelo_solto_{i}', (0, 0, 0), (1, a, 4), 'crina', pose=(x, 3, z, 0, 0, 0)))
    cubes += _flecha('body', 'flecha_1', 7, -10, -7, -.7) + _flecha('body', 'flecha_2', 5, -12, -10, -.35) + _flecha('body', 'flecha_3', -6, -9, 11, .8)
    for i, (dx, a) in enumerate(((-2, 9), (0, 11), (2, 8))):                   # trigo preso no arame
        cubes += [C('body', f'trigo_{i}', (dx + 7, 1, -18.6), (1, a, 1), 'palha'), C('body', f'espiga_{i}', (dx + 6.6, a, -19), (2, 4, 2), 'trigo')]
    for p in ('perna_fe', 'perna_fd', 'perna_te', 'perna_td'):
        cubes += [C(p, 'coxa', (-3.5, -5, -4), (7, 11, 8), 'pelo'), C(p, 'canela', (-2, 5, -2), (4, 8, 4), 'couro'), C(p, 'casco', (-2.5, 12, -3), (5, 3, 5), 'crina')]
    return Bicho('quebra_cerca', 'quebraCerca', parts, cubes, [dict(pelo='lobobarro', crina='breu', couro='orcbrown', carne='tripa', osso='bone', corda='brownleather', cerca='darkwood', cerne='wood', arame='ferrugem', palha='lizardsand', trigo='straw', cabo='wood', pena='rubra')],
                 scale=(.5, .5, .5), hitbox=(1.1, 1.0), folha=256)


# ------------------------------------------------------------------ velho mordida
def mordida():
    vivo, morto = (["....", ".EE.", ".EE.", "...."], {'E': ('flame', 2)}), (["....", ".WW.", ".WW.", "...."], {'W': ('bone', 5)})
    parts = [Part('body', (0, 14, 0)), Part('head', (0, 14, -17), kind='head'), Part('mandibula', (0, 15, -17), rot=(.16, 0, 0), kind='jaw'), Part('cauda', (0, 14, 16), kind='tail'),
             Part('perna_fe', (-10, 18, -11), kind='leg', phase=0.0), Part('perna_fd', (10, 18, -11), kind='leg', phase=PI), Part('perna_te', (-10, 18, 11), kind='leg', phase=PI), Part('perna_td', (10, 18, 11), kind='leg', phase=0.0)]
    cubes = [
        C('body', 'torso', (-10, -4, -18), (20, 11, 35), 'pele', pattern='scales'), C('body', 'dorso', (-8, -7, -16), (16, 4, 31), 'casca', pattern='scales'), C('body', 'ventre', (-8, 6, -16), (16, 2, 31), 'claro'),
        C('body', 'musgo_1', (-9, -8, -4), (8, 2, 11), 'musgo'), C('body', 'musgo_2', (1, -8, 6), (8, 2, 8), 'musgo'), C('body', 'musgo_3', (-10.6, -4, -2), (1, 8, 6), 'musgo'), C('body', 'musgo_4', (9.6, -4, 7), (1, 9, 5), 'musgo'),
        # a proa do barco que ele afundou, ainda atravessada no lombo
        *[C('body', f'casco_barco_{i}', (-1, y, -10 + i * 2), (2, 4, a), 'tabua', pose=(5, -5, -2, 0, 0, .35)) for i, (y, a) in enumerate(((-2, 15), (-7, 13), (-12, 11), (-17, 7)))],
        *[C('body', f'bordo_{i}', (-1, y, -8 + i), (2, 4, a), 'tabua', pose=(0, -5, 0, 0, 0, -.3)) for i, (y, a) in enumerate(((-2, 13), (-7, 12), (-12, 6)))],
        *[C('body', f'caverna_{i}', (-2, -15 + i * 3, z), (1, 15 - i * 3, 2), 'cerne', pose=(5, -5, -2, 0, 0, .35)) for i, z in enumerate((2, -4))], C('body', 'quilha', (-3, -18, 5), (5, 22, 3), 'cerne', pose=(5, -5, -2, 0, 0, .35)),
        C('body', 'prego_1', (1.2, -10, -6), (1, 2, 2), 'ferro', pose=(5, -5, -2, 0, 0, .35)), C('body', 'prego_2', (1.2, -6, 1), (1, 2, 2), 'ferro', pose=(5, -5, -2, 0, 0, .35)),
        # corrente e ancora
        C('body', 'corrente', (-11, -8, -14), (22, 17, 2), 'ferro'), C('body', 'ancora_haste', (-13, 0, -13), (2, 8, 2), 'ferro'), C('body', 'ancora_braco', (-13.4, 6, -18), (3, 3, 12), 'ferro'), C('body', 'ancora_ponta_1', (-13.4, 3, -19), (3, 4, 2), 'ferro'), C('body', 'ancora_ponta_2', (-13.4, 3, -8), (3, 4, 2), 'ferro'),
        # arpao quebrado
        C('body', 'arpao', (-1, -20, -1), (2, 22, 2), 'cabo', pose=(-5, -6, 10, -.6, 0, 0)), C('body', 'arpao_corda', (-1.5, -13, -1.5), (3, 3, 3), 'corda', pose=(-5, -6, 10, -.6, 0, 0)),
        C('head', 'cranio', (-8, -6, -11), (16, 9, 12), 'pele', pattern='scales'), C('head', 'nuca', (-7, -8, -4), (14, 3, 6), 'casca', pattern='scales'),
        C('head', 'olho_e', (-8.4, -10, -10), (6, 5, 6), 'pele', face={'south': vivo, 'west': vivo}), C('head', 'olho_d', (2.4, -10, -10), (6, 5, 6), 'pele', face={'south': morto, 'east': morto}),
        C('head', 'corte', (4.6, -10.4, -10.4), (1, 6, 7), 'carne'), C('head', 'focinho', (-5, -4, -31), (10, 6, 20), 'pele', pattern='scales'), C('head', 'nariz', (-5, -6, -31), (10, 3, 5), 'casca', face={'south': (["..........", ".NN....NN.", ".........."], {'N': ('breu', 0)})}), C('head', 'serra', (-1, -5, -26), (2, 2, 16), 'casca'),
        C('mandibula', 'queixo', (-6, 0, -30), (12, 4, 31), 'claro'), C('mandibula', 'lingua', (-3, -.6, -24), (6, 1, 20), 'carne'), C('mandibula', 'papo', (-7, 1, -9), (14, 6, 10), 'claro'),
        C('cauda', 'cauda_1', (-7, -4, 0), (14, 10, 12), 'pele', pattern='scales'), C('cauda', 'cauda_2', (-5, -3, 12), (10, 8, 12), 'pele', pattern='scales'), C('cauda', 'cauda_3', (-3, -2, 24), (6, 6, 11), 'pele', pattern='scales'), C('cauda', 'cauda_toco', (-2, -1, 35), (4, 4, 2), 'carne'), C('cauda', 'cauda_osso', (-1, 0, 36), (2, 2, 3), 'osso')]
    for i, (z, a) in enumerate(((-15, 4), (-10, 6), (10, 6), (14, 4))):         # serrilhas do lombo, falhas no meio, onde esta o barco
        cubes += [C('body', f'espinho_e{i}', (-6, -7 - a, z), (2, a + 1, 4), 'casca'), C('body', f'espinho_d{i}', (4, -6 - a, z + 1), (2, a, 3), 'casca')]
    for i, (z, a) in enumerate(((1, 7), (6, 8), (12, 8), (17, 6), (24, 6), (30, 4))):
        cubes.append(C('cauda', f'crista_{i}', (-1, (-4, -4, -3, -3, -2, -2)[i] - a, z), (2, a + 1, 4), 'casca'))
    for i, (z, a, b) in enumerate(((-30, 4, 3), (-27, 2, 4), (-23, 5, 2), (-19, 3, 5), (-15, 2, 3))):      # dentes tortos, faltando alguns
        cubes += [C('head', f'dente_e{i}', (-5.6, 1, z), (2, a, 2), 'osso'), C('head', f'dente_d{i}', (3.6, 1, z), (2, b, 2), 'osso')]
        if i != 2:
            cubes += [C('mandibula', f'dente_baixo_e{i}', (-6.6, -b, z + 1.6), (2, b + 1, 2), 'osso'), C('mandibula', f'dente_baixo_d{i}', (4.6, -a, z + 1.6), (2, a + 1, 2), 'osso')]
    for i, (x, z, a) in enumerate(((-6.4, -28, 7), (5.6, -22, 9), (-6.4, -15, 6))):      # linhas de pesca que ele levou
        cubes += [C('mandibula', f'linha_{i}', (x, 2, z), (1, a, 1), 'linha'), C('mandibula', f'anzol_{i}', (x, 1 + a, z - 1), (1, 2, 3), 'ferro')]
    cubes.append(C('mandibula', 'boia', (4.8, 7, -23), (3, 3, 3), 'boia'))
    for i, (x, z, a) in enumerate(((-4, -26, 5), (0, -21, 7), (3, -14, 6), (-2, -9, 5))):
        cubes.append(C('mandibula', f'alga_{i}', (x, 4, z), (2, a, 1), 'musgo'))
    for i, (x, y, z, g) in enumerate(((-7, -9, 9, 3), (-4, -9, 12, 2), (6, -9, -14, 3), (3, -9, -11, 2), (9, -2, -12, 2), (-11, 0, 10, 2))):
        cubes.append(C('body', f'craca_{i}', (x, y, z), (g, g, g), 'osso'))
    cubes += [C('head', 'craca_cara', (5, -8, -3), (3, 3, 3), 'osso'), C('head', 'craca_focinho', (-4, -6, -20), (2, 3, 2), 'osso')]
    for p in ('perna_fe', 'perna_fd', 'perna_te', 'perna_td'):
        cubes += [C(p, 'coxa', (-4, -4, -4), (8, 8, 9), 'pele', pattern='scales'), C(p, 'pata', (-5, 3, -7), (10, 3, 10), 'pele', pattern='scales')] + [C(p, f'garra_{i}', (-4.5 + i * 3.5, 4, -10), (2, 2, 4), 'osso') for i in range(3)]
    return Bicho('mordida', 'mordida', parts, cubes, [dict(pele='verdete', casca='breu', claro='podre', musgo='musgo', osso='bone', tabua='darkwood', cerne='wood', ferro='ferrugem', cabo='wood', corda='brownleather', carne='tripa', linha='string', boia='rubra')],
                 scale=(.55, .55, .55), hitbox=(1.3, .7), folha=256)


# ------------------------------------------------------------------ viuva de vidro
class Vidro(Bicho):
    """O papel 'vidro' fica transparente, com quina branca e trincas; 'renda' e furada como veu."""
    TRANSPARENTE = True

    def texture(self, v):
        img, k = super().texture(v), self.HD
        for i, c in enumerate(self.cubes):
            if c.role not in ('vidro', 'renda'):
                continue
            rnd = np.random.RandomState(700 + i)
            for face, (x0, y0, w, h) in box_faces(c.uv[0], c.uv[1], *c.size).items():
                x0, y0, w, h = (q * k for q in (x0, y0, w, h))
                if not w or not h:
                    continue
                q, luz = img[y0:y0 + h, x0:x0 + w], self.luz[y0:y0 + h, x0:x0 + w]
                yy, xx = np.mgrid[0:h, 0:w]
                if c.role == 'renda':
                    fio = ((xx + yy) % 6 == 0) | ((xx - yy) % 6 == 0) | (yy >= h - 2) | (yy < 1)
                    q[~fio, 3] = 0
                    continue
                q[..., 3] = 105 + 40 * (np.abs((xx + yy * 1.5) % 23 - 11) < 3)      # reflexo inclinado
                quina = (xx < 1) | (yy < 1) | (xx >= w - 1) | (yy >= h - 1)
                q[quina] = (206, 236, 246, 225)
                luz[quina] = (52, 78, 92, 255)
                if w * h > 60:                                                        # trincas em estrela
                    for _ in range(1 + w * h // 500):
                        cx, cy = rnd.randint(2, max(3, w - 2)), rnd.randint(2, max(3, h - 2))
                        for r in range(rnd.randint(4, 7)):
                            a, x, y = rnd.uniform(0, 2 * PI), cx, cy
                            for _ in range(rnd.randint(4, 13)):
                                x, y, a = x + math.cos(a), y + math.sin(a), a + rnd.uniform(-.35, .35)
                                if 0 <= int(x) < w and 0 <= int(y) < h:
                                    q[int(y), int(x)] = (238, 250, 255, 235)
        return img


def viuva():
    olhos = (["........", ".E....E.", "..EE.EE.", "...E.E..", "........"], {'E': ('redcloth', 5)})
    parts = [Part('body', (0, 6, 0)), Part('head', (0, 7, -7), kind='head'), Part('mandibula', (0, 9, -12), kind='jaw')]
    cubes = [
        C('body', 'nucleo', (-2, -2, -5), (4, 4, 8), 'escuro'), C('body', 'torax', (-5, -4, -7), (10, 8, 11), 'vidro'), C('body', 'cintura', (-2, -3, 3), (4, 4, 4), 'escuro'),
        C('body', 'abdomen', (-9, -17, 6), (18, 18, 19), 'vidro'), C('body', 'abdomen_ponta', (-6, -14, 25), (12, 12, 4), 'vidro'),
        # a ampulheta, acesa la dentro, e quem entrou e nao saiu
        C('body', 'ampulheta_1', (-4, -13, 12), (8, 3, 8), 'fogo'), C('body', 'ampulheta_2', (-2.5, -10, 13.5), (5, 2, 5), 'fogo'), C('body', 'ampulheta_3', (-1, -8, 15), (2, 2, 2), 'fogo'), C('body', 'ampulheta_4', (-2.5, -6, 13.5), (5, 2, 5), 'fogo'), C('body', 'ampulheta_5', (-4, -4, 12), (8, 3, 8), 'fogo'),
        C('body', 'cranio_preso', (-7, -4, 8), (4, 4, 4), 'osso', face={'south': (["....", "B..B", ".BB."], {'B': ('breu', 0)})}), C('body', 'osso_preso', (3, -2, 19), (5, 1, 1), 'osso'), C('body', 'osso_preso_2', (5, -8, 8), (1, 7, 1), 'osso'),
        C('head', 'miolo', (-2, -2, -5), (4, 4, 5), 'escuro'), C('head', 'cabeca', (-4, -4, -8), (8, 7, 8), 'vidro', face={'south': olhos}),
        C('head', 'veu_topo', (-6, -6, -7), (12, 1, 11), 'renda'), C('head', 'veu_e', (-6.4, -6, -7), (1, 13, 11), 'renda'), C('head', 'veu_d', (5.4, -6, -7), (1, 13, 11), 'renda'), C('head', 'veu_tras', (-6, -6, 3.6), (12, 15, 1), 'renda'),
        C('mandibula', 'presa_e', (-3, -1, -2), (2, 8, 2), 'lasca'), C('mandibula', 'presa_d', (1, -1, -2), (2, 7, 2), 'lasca')]
    for i, (x, z, l, a) in enumerate(((-5, 0, 7, -.5), (-2, 0, 10, -.2), (1, 0, 12, .1), (4, 0, 8, .45))):      # pente de lascas: a coroa da viuva
        cubes.append(C('head', f'pente_{i}', (-1, -l, -1), (2, l, 2), 'lasca', pose=(x * .8, -5, 1, 0, 0, a)))
    for i, (x, y, z, l, g, ang) in enumerate(((-5, -16, 10, 9, 3, -.45), (0, -17, 9, 13, 3, .08), (5, -16, 13, 10, 3, .5), (-3, -16, 18, 11, 3, -.25), (3, -16, 21, 7, 2, .3), (-8, -11, 16, 8, 3, -1.1), (8, -12, 19, 9, 3, 1.15))):      # cacos do lombo
        cubes.append(C('body', f'caco_{i}', (-g / 2, -l, -g / 2), (g, l + 1, g), 'lasca', pose=(x, y, z, 0, 0, ang)))
    for i, (z, giro, femur, tibia) in enumerate(((-5, .55, 17, 31), (-2, .18, 14, 28), (1, -.2, 14, 28), (3, -.6, 17, 31))):
        for lado, sx in (('e', -1), ('d', 1)):
            nome, a, b = f'perna_{lado}{i}', .78, 1.18
            parts.append(Part(nome, (sx * 4, 6, z), rot=(0, giro * sx, .02 * sx), kind='spider', phase=(i % 2) * PI + (0 if sx < 0 else PI)))
            jx, jy = femur * math.cos(a), -femur * math.sin(a)
            peca = lambda n, l, g, papel, x, y, ang, d=0: C(nome, n, (d if sx > 0 else -d - l, -g / 2, -g / 2), (l, g, g), papel, pose=(sx * x, y, 0, 0, 0, sx * ang), mirror=sx < 0)
            cubes += [peca('femur', femur, 3, 'vidro', 0, 0, -a), peca('osso', femur - 1, 1, 'escuro', 0, 0, -a), peca('tibia', tibia - 9, 2, 'vidro', jx, jy, b), peca('lamina', 10, 1, 'lasca', jx, jy, b, tibia - 10), peca('joelho', 4, 4, 'escuro', jx, jy, b, -2), peca('espora', 6, 2, 'lasca', jx, jy, -1.0)]
    return Vidro('viuva', 'viuva', parts, cubes, [dict(vidro='lichpele', escuro='breu', lasca='geada', renda='breu', osso='bone', fogo='rubra')], scale=(.62, .62, .62), hitbox=(1.4, .9), folha=256)


# ------------------------------------------------------------------ raiz negra
def raiz_negra():
    cara = (["..........", "..........", "DD......DD", "DEED..DEED", ".DEED.DED.", "..DD...D..", "..........", ".D.DD.DD..", "DDDDDDDDDD", "DFDDFFDDFD", ".DDDDDDDD.", "..D.DD.D.."], {'E': ('flame', 3), 'D': ('breu', 0), 'F': ('flame', 1)})
    oco = ([".....DDDDDD.....", "...DDDDFFDDDD...", "..DDDFFEEFFDDD..", "..DDFEEEEEEFDD..", ".DDFEEEEEEEEFDD.", ".DDFEEEEEEEEFDD.", "..DDFEEEEEEFDD..", "..DDFFEEEEFFDD..", "...DDFFEEFFDD...", "....DDDFFDDD....", "......DDDD......"], {'E': ('flame', 2), 'F': ('flame', 0), 'D': ('breu', 0)})
    cubes = [
        C('body', 'bacia', (-6, -5, -5), (12, 9, 10), 'lenho'), C('body', 'tronco', (-8, -17, -6), (16, 13, 12), 'lenho', face={'south': oco}), C('body', 'peito', (-11, -31, -8), (22, 15, 16), 'lenho'),
        C('body', 'ombreira', (-9, -34, -6), (18, 4, 12), 'lenho'), C('body', 'corte', (-6, -35, 2), (11, 1, 8), 'cerne'),
        C('body', 'lasca_1', (-12, -30, -5), (2, 20, 6), 'lenho'), C('body', 'lasca_2', (10, -28, -2), (2, 22, 7), 'lenho'), C('body', 'lasca_3', (-10, -20, -9), (3, 17, 3), 'lenho'), C('body', 'lasca_4', (7, -17, -8), (3, 15, 3), 'lenho'), C('body', 'lasca_5', (-3, -28, 7), (7, 26, 3), 'lenho'),
        C('body', 'fungo_1', (10, -22, -7), (6, 2, 7), 'fungo'), C('body', 'fungo_2', (10, -17, -4), (4, 2, 6), 'fungo'), C('body', 'fungo_3', (-15, -14, -3), (7, 2, 7), 'fungo'), C('body', 'fungo_4', (-12, -9, -1), (5, 2, 5), 'fungo'),
        C('head', 'cabeca', (-5, -12, -6), (10, 13, 11), 'lenho', face={'south': cara}), C('head', 'testa', (-6, -14, -7), (12, 4, 9), 'lenho'), C('head', 'queixo', (-4, 0, -8), (8, 4, 8), 'lenho'), C('head', 'nariz', (-1, -6, -11), (2, 3, 6), 'lenho'),
        C('head', 'dente_1', (-4, -3, -8), (1, 4, 1), 'cerne'), C('head', 'dente_2', (-1, -3, -8), (2, 3, 1), 'cerne'), C('head', 'dente_3', (3, -3, -8), (1, 4, 1), 'cerne'),
        C('head', 'barba_1', (-3, 3, -7), (2, 5, 2), 'raiz'), C('head', 'barba_2', (0, 3, -8), (2, 7, 2), 'raiz'), C('head', 'barba_3', (2, 3, -6), (2, 4, 2), 'raiz')]
    # copa morta: galhos que se encostam de verdade, mais alta de um lado
    cubes += _galho('head', 'galho_a', (-4, -12, 0), ((9, -.55, 4), (9, -.15, 3), (8, -.7, 2), (6, .1, 1)), 'lenho') + _galho('head', 'galho_a2', (-8.7, -19.6, 0), ((8, -1.25, 2), (7, -.5, 1)), 'lenho') + _galho('head', 'galho_a3', (-10, -28.5, 0), ((8, .5, 2), (5, .05, 1)), 'lenho')
    cubes += _galho('head', 'galho_b', (4, -12, 0), ((8, .7, 4), (7, .25, 3), (3, .9, 3)), 'lenho') + _galho('head', 'galho_b2', (9, -18, 0), ((9, 1.2, 2), (6, .5, 1)), 'lenho')
    cubes += _galho('body', 'galho_c', (-9, -33, 3), ((10, -.9, 3), (8, -.35, 2), (5, -.9, 1)), 'lenho') + _galho('body', 'galho_d', (9, -33, 4), ((7, .8, 3), (9, .2, 2)), 'lenho')
    # o que ficou pendurado, e o corvo que nao tem medo dele
    cubes += [C('head', 'corda_forca', (13, -20, -.5), (1, 9, 1), 'corda'), C('head', 'cranio_forca', (11.5, -11, -2), (4, 5, 4), 'osso', face={'south': (["....", "B..B", "....", ".BB."], {'B': ('breu', 0)})}),
              C('body', 'corvo', (-20, -48, 0), (4, 4, 7), 'corvo'), C('body', 'corvo_cabeca', (-19.5, -51, -2), (3, 3, 3), 'corvo'), C('body', 'corvo_bico', (-18.5, -50, -4), (1, 1, 2), 'cerne'), C('body', 'corvo_rabo', (-19.5, -46, 6), (3, 1, 4), 'corvo')]
    # dezesseis troncos depois, os machados ainda estao aqui
    cubes += _machado('body', 'machado_1', 6, -33, -2, .55) + _machado('body', 'machado_2', -5, -24, 9, 1.0, 'x') + _machado('head', 'machado_3', 1, -13, 0, .2)
    cubes += [C('body', f'tanga_{i}', (-1, 0, -1), (2, a, 2), 'raiz', pose=(x, 2, z, 0, 0, 0)) for i, (x, z, a) in enumerate(((-4, -4, 9), (-1, -5, 13), (2, -4, 8), (4, -5, 11), (-3, 4, 12), (1, 5, 9), (4, 4, 13)))]
    braco = [C('right_arm', 'no', (-7, -5, -5), (10, 10, 10), 'lenho'), C('right_arm', 'braco', (-5, 4, -3), (6, 13, 6), 'lenho'), C('right_arm', 'cotovelo', (-7, 14, -4), (8, 5, 8), 'lenho'), C('right_arm', 'antebraco', (-6, 18, -4), (7, 13, 8), 'lenho'),
             C('right_arm', 'raiz_braco', (-7, 6, -4), (2, 16, 2), 'raiz'), C('right_arm', 'mao', (-7, 30, -5), (9, 4, 9), 'lenho')]
    braco += [C('right_arm', f'dedo_{i}', (-1, 0, -1), (2, a, 2), 'raiz', pose=(-6 + i * 2.6, 33, -4, -.25, 0, 0)) for i, a in enumerate((9, 12, 11, 8))] + [C('right_arm', 'dedao', (-1, 0, -1), (2, 8, 2), 'raiz', pose=(2, 31, -3, 0, 0, -.4))]
    perna = [C('right_leg', 'coxa', (-4, -2, -4), (8, 13, 8), 'lenho'), C('right_leg', 'joelho', (-4.5, 8, -5), (9, 5, 8), 'lenho'), C('right_leg', 'canela', (-3, 12, -3), (6, 8, 6), 'lenho'), C('right_leg', 'pe', (-5, 19, -6), (10, 3, 12), 'lenho'),
             C('right_leg', 'raiz_1', (-5, 20, -12), (3, 2, 8), 'raiz'), C('right_leg', 'raiz_2', (-1, 20, -14), (2, 2, 9), 'raiz'), C('right_leg', 'raiz_3', (2, 20, -11), (3, 2, 6), 'raiz'), C('right_leg', 'raiz_4', (-10, 20, -2), (6, 2, 3), 'raiz'), C('right_leg', 'raiz_5', (-3, 20, 5), (3, 2, 7), 'raiz')]
    cubes += braco + perna + [MB.mirrored(c, 'left_arm') for c in braco] + [MB.mirrored(c, 'left_leg') for c in perna]
    cubes += [C('left_arm', 'toco', (-1, -9, -6), (11, 7, 12), 'lenho'), C('left_arm', 'aneis', (0, -10, -5), (9, 1, 10), 'cerne'), C('left_arm', 'fungo_braco', (6, 20, -5), (5, 2, 6), 'fungo')]
    piv = {'head': (0, -28, -7), 'body': (0, 0, 0), 'right_arm': (-13, -25, 0), 'left_arm': (13, -25, 0), 'right_leg': (-5, 2, 0), 'left_leg': (5, 2, 0)}
    return Selvagem('raiz_negra', 'raizNegra', piv, cubes, [dict(lenho='breu', raiz='courobreu', cerne='ursoclaro', fungo='mortoroxo', corvo='breu', ferro='dsteel', cabo='wood', corda='brownleather', osso='bone', brilho='flame')],
                    scale=(.72, .72, .72), hitbox=(1.0, 2.9), folha=256)


# ------------------------------------------------------------------ conde sem reino
def conde():
    cara = (["........", "........", ".DD..DD.", "DAAD.AAD", ".DD..DD.", "...DD...", "........", "D.D.D.D."], {'D': ('breu', 0), 'A': ('alma', 4)})
    brasao = (["................", "................", "...GGGGGGGGGG...", "...G........G...", "...G.R....R.G...", "...G.RR..RR.G...", "...G..RRRR..G...", "...G...RR...G...", "...G..RRRR..G...", "....G......G....", ".....G....G.....", "......GGGG......"], {'G': ('gold', 2), 'R': ('redcloth', 1)})
    cubes = [
        # caixa do peito aberta, com o sino da torre no lugar do coracao
        C('body', 'bacia', (-5, -3, -3), (10, 5, 6), 'osso'), C('body', 'cinto', (-6, -4, -4), (12, 2, 8), 'couro'), C('body', 'fivela', (-2, -5, -5), (4, 4, 1), 'ouro'), C('body', 'espinha', (-1, -14, 1), (2, 11, 2), 'osso'),
        C('body', 'sino_topo', (-1, -19, -2), (2, 2, 2), 'bronze'), C('body', 'sino_copa', (-3, -17, -4), (6, 5, 6), 'bronze'), C('body', 'sino_boca', (-4, -12, -5), (8, 3, 8), 'bronze'), C('body', 'badalo', (-1, -9, -2), (2, 3, 2), 'metal'),
        C('body', 'costas', (-6, -20, 2), (12, 13, 2), 'pano'), C('body', 'clavicula', (-7, -20, -5), (14, 2, 7), 'osso')]
    for i, (y, e, d) in enumerate(((-17, 4, 4), (-14, 5, 2), (-11, 3, 5), (-8, 4, 1))):
        cubes += [C('body', f'costela_lado_e{i}', (-7, y, -5), (1, 2, 8), 'osso'), C('body', f'costela_lado_d{i}', (6, y, -5), (1, 2, 8), 'osso'), C('body', f'costela_e{i}', (-7, y, -6), (e, 2, 1), 'osso'), C('body', f'costela_d{i}', (7 - d, y, -6), (d, 2, 1), 'osso')]
    cubes += [
        # gola de arminho e o trono, que ele nunca largou
        C('body', 'gola_e', (-10, -22, -5), (7, 5, 10), 'arminho'), C('body', 'gola_d', (3, -22, -5), (7, 5, 10), 'arminho'), C('body', 'gola_tras', (-9, -23, 3), (18, 6, 4), 'arminho'),
        C('body', 'trono', (-9, -44, 7), (18, 38, 2), 'madeira', face={'south': brasao, 'north': brasao}), C('body', 'trono_topo', (-10, -47, 6), (20, 4, 4), 'ouro'), C('body', 'trono_joia', (-2, -50, 6), (4, 5, 4), 'joia'), C('body', 'trono_lado_e', (-11, -46, 6), (3, 42, 4), 'madeira'), C('body', 'trono_lado_d', (8, -38, 6), (3, 34, 4), 'madeira'),
        C('body', 'trono_ponta_e', (-11, -52, 7), (3, 6, 3), 'ouro'), C('body', 'trono_ponta_e2', (-10, -55, 8), (1, 3, 1), 'ouro'), C('body', 'trono_lasca', (9, -41, 7), (1, 4, 2), 'madeira'), C('body', 'trono_almofada', (-7, -30, 6), (14, 20, 1), 'veludo'),
        C('body', 'trono_assento', (-9, -8, 9), (18, 3, 7), 'madeira'), C('body', 'trono_braco', (8, -17, 9), (3, 2, 8), 'madeira'), C('body', 'trono_apoio', (8, -15, 14), (2, 8, 2), 'madeira'),
        C('body', 'corrente_2', (-8, -7, -7), (16, 2, 1), 'metal')]
    for i, (x, w, a) in enumerate(((-8, 4, 19), (-4, 4, 23), (0, 3, 14), (3, 4, 21), (7, 3, 17))):      # manto rasgado: cada tira de um tamanho
        cubes.append(C('body', f'capa_{i}', (-w / 2, 0, 0), (w, a, 1), 'veludo', pose=(x + .5, -5, 5, .08, 0, 0)))
    for i, (x, a) in enumerate(((-4, 9), (0, 14), (4, 7))):
        cubes.append(C('body', f'tanga_{i}', (-2, 0, 0), (4, a, 1), 'veludo' if i != 1 else 'pano', pose=(x, -3, -4.6, 0, 0, 0)))
    cubes += [
        C('head', 'cranio', (-4, -9, -5), (8, 9, 9), 'osso', face={'south': cara}), C('head', 'macas', (-5, -4, -6), (10, 2, 3), 'osso'), C('head', 'queixo', (-3, 1, -5), (6, 2, 6), 'osso'), C('head', 'pescoco', (-1, 0, 0), (3, 4, 3), 'osso'),
        C('head', 'coroa', (-5, -11, -6), (10, 3, 11), 'ouro'), C('head', 'ponta_1', (-5, -16, -6), (2, 5, 2), 'ouro'), C('head', 'ponta_2', (-1, -18, -6), (2, 7, 2), 'ouro'), C('head', 'ponta_3', (3, -13, -6), (2, 2, 2), 'ouro'), C('head', 'ponta_4', (-5, -15, 3), (2, 4, 2), 'ouro'), C('head', 'ponta_5', (-5, -14, -2), (2, 3, 3), 'ouro'), C('head', 'rubi', (-1, -11, -7), (2, 2, 1), 'joia'),
        # o ouro escorreu no lado direito, onde a coroa derreteu
        C('head', 'ouro_1', (2, -9, -6), (3, 5, 2), 'ouro'), C('head', 'ouro_2', (4, -9, -4), (1, 8, 3), 'ouro'), C('head', 'ouro_3', (4, -9, 0), (1, 5, 3), 'ouro'), C('head', 'ouro_4', (3, -4, -7), (1, 4, 1), 'ouro'),
        C('head', 'cabelo_tras', (-4, -8, 4), (8, 14, 1), 'cabelo'), C('head', 'cabelo_lado', (-5, -8, -1), (1, 13, 4), 'cabelo'), C('head', 'barba_1', (-3, 2, -6), (2, 4, 1), 'cabelo'), C('head', 'barba_2', (-1, 2, -6), (2, 5, 1), 'cabelo'), C('head', 'barba_3', (1, 2, -6), (2, 3, 1), 'cabelo')]
    braco = [C('right_arm', 'ombreira', (-7, -5, -5), (9, 6, 10), 'metal'), C('right_arm', 'ombreira_beira', (-8, 0, -6), (9, 2, 12), 'ouro'), C('right_arm', 'manga', (-5, 1, -3), (6, 9, 6), 'pano'), C('right_arm', 'manga_rasgo', (-6, 8, -4), (4, 5, 8), 'veludo'),
             C('right_arm', 'osso_braco', (-3, 9, -1), (2, 7, 3), 'osso'), C('right_arm', 'manopla', (-5, 14, -3), (5, 4, 6), 'metal'), C('right_arm', 'mao', (-4, 17, -2), (4, 4, 4), 'osso')]
    cubes += braco + [MB.mirrored(c, 'left_arm') for c in braco if c.name != 'ombreira_beira']
    cubes += [C('right_arm', 'espinho_ombro', (-1, -8, -1), (3, 9, 3), 'metal', pose=(-5, -4, 0, 0, 0, -.5)), C('left_arm', 'anel_corrente', (0, 13, -4), (6, 2, 7), 'ouro'), C('left_arm', 'corrente_mao', (2, 20, -1), (1, 12, 1), 'metal')]
    perna = [C('right_leg', 'coxa', (-3, -1, -3), (6, 9, 6), 'pano'), C('right_leg', 'joelheira', (-3.5, 7, -4), (7, 5, 7), 'metal'), C('right_leg', 'canela', (-1.5, 11, -1), (3, 7, 3), 'osso'), C('right_leg', 'greva', (-3, 12, -3), (6, 7, 3), 'metal'), C('right_leg', 'bota', (-3, 18, -5), (6, 4, 9), 'couro')]
    cubes += perna + [MB.mirrored(c, 'left_leg') for c in perna]
    piv = {'head': (0, -21, -3), 'body': (0, 0, 0), 'right_arm': (-9, -17, 0), 'left_arm': (9, -17, 0), 'right_leg': (-4, 2, 0), 'left_leg': (4, 2, 0)}
    return Selvagem('conde', 'conde', piv, cubes, [dict(osso='mortopalido', metal='dsteel', ouro='gold', bronze='copper', pano='mortalha', veludo='redcloth', arminho='ursoclaro', couro='courobreu', madeira='darkwood', joia='rubra', cabelo='beardgrey')],
                    scale=(.72, .72, .72), hitbox=(.65, 2.05), folha=256)


TODAS = [quebra_cerca, mordida, viuva, raiz_negra, conde]
HUMANOS = (raiz_negra, conde)
