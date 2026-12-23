"""
Pintura gasta, para o que tem de parecer usado: sujeira, riscos, manchas, pelos emaranhados e escamas faltando.

- pintar_gasto: faces das armas 3D (mesma assinatura de arte_base.paint_face)
- pintar_bicho: faces dos bichos, em textura com o dobro da resolucao do modelo
"""
import math
import random

import numpy as np

from arte_base import FACE_LIGHT, RAMPS, hx

METAIS = ('steel', 'dsteel', 'silver', 'goblinsteel', 'ferrugem', 'verdete', 'copper', 'gold')
MADEIRAS = ('wood', 'darkwood', 'swampwood')
COUROS = ('leather', 'brownleather', 'ursopelo')
CRISTAIS = ('amethyst', 'emerald', 'rune', 'prisma', 'geada', 'alma', 'orbequas', 'orbewex', 'orbeexort')
PELOS = ('beardgrey', 'beardbrown', 'elfhairsilver', 'elfhair', 'elfhairdark', 'ursopelo', 'ursoclaro', 'breu', 'steel', 'black', 'whitecloth', 'white', 'dsteel',
         'mortopalido', 'brownleather')
CABELOS = ('beard', 'beardbrown', 'beardgrey', 'elfhair', 'elfhairdark', 'elfhairsilver', 'straw', 'invcabelo')
PANOS = ('goblinpaint', 'rubra', 'invcapa', 'luar', 'redcloth', 'bluecloth', 'purplecloth', 'whitecloth', 'mortalha', 'hoodgreen', 'cloth', 'luarlista', 'lichmanto', 'lichroxo', 'invroxo', 'invbranco')

LAMA, SANGUE, MUSGO = hx('3A2A1A'), hx('4A1512'), hx('3E5226')
# segunda cor de cada material: (rampa, quanto da peca ela toma)
MANCHA = {'steel': ('ferrugem', 0.20), 'dsteel': ('ferrugem', 0.24), 'silver': ('steel', 0.22), 'goblinsteel': ('ferrugem', 0.30), 'ferrugem': ('leather', 0.26),
          'verdete': ('patina', 0.26), 'copper': ('patina', 0.24), 'gold': ('wood', 0.20), 'wood': ('darkwood', 0.26), 'darkwood': ('wood', 0.22),
          'swampwood': ('leaves', 0.24), 'leather': ('brownleather', 0.24), 'brownleather': ('leather', 0.24), 'bone': ('brownleather', 0.20),
          'amethyst': ('orbewex', 0.22), 'emerald': ('patina', 0.24), 'rune': ('orbequas', 0.24), 'prisma': ('exilskin', 0.24), 'geada': ('lichpele', 0.26),
          'alma': ('rune', 0.24), 'scales': ('swampwood', 0.24)}


def mancha(w, h, seed, tam=3.0):
    """Ruido suave de 0 a 1, com manchas de mais ou menos 'tam' pixels."""
    r = np.random.RandomState(seed % (2 ** 31))
    gh, gw = int(h / tam) + 3, int(w / tam) + 3
    g = r.rand(gh, gw)
    ox, oy = r.rand() * 1.0, r.rand() * 1.0
    y, x = np.arange(h) / tam + oy, np.arange(w) / tam + ox
    y0, x0 = y.astype(int), x.astype(int)
    fy, fx = (y - y0)[:, None], (x - x0)[None, :]
    fy, fx = fy * fy * (3 - 2 * fy), fx * fx * (3 - 2 * fx)
    a = g[y0][:, x0] * (1 - fx) + g[y0][:, x0 + 1] * fx
    b = g[y0 + 1][:, x0] * (1 - fx) + g[y0 + 1][:, x0 + 1] * fx
    return a * (1 - fy) + b * fy


def cor(mat, v):
    ramp = RAMPS[mat]
    return ramp[int(round(max(0.0, min(1.0, v)) * (len(ramp) - 1)))]


def mistura(img, y, x, c, quanto):
    img[y, x, :3] = img[y, x, :3] * (1 - quanto) + c * quanto


# ==================================================================================
#  Armas
# ==================================================================================
def pintar_gasto(mat, face, w, h, seed, e=None):
    rnd = random.Random(seed * 31 + 7)
    img = np.zeros((h, w, 4))
    img[..., 3] = 255
    lado = face not in ('up', 'down')
    grande, fino = mancha(w, h, seed * 5 + 1, 3.2), mancha(w, h, seed * 5 + 2, 1.4)
    segunda, parte = MANCHA.get(mat, (mat, 0.0))
    metal, madeira, couro, cristal, pano = (mat in g for g in (METAIS, MADEIRAS, COUROS, CRISTAIS, PANOS))
    riscos = {}
    if metal and lado and w * h >= 24:             # riscos em diagonal, claros com sombra embaixo
        for _ in range(1 + w * h // 60):
            x, y, d = rnd.randrange(w), rnd.randrange(h), rnd.choice((-1, 1))
            for k in range(rnd.randint(2, 4)):
                riscos[(x + d * k, y + k)] = 0.22
                riscos.setdefault((x + d * k, y + k + 1), -0.12)
    for y in range(h):
        for x in range(w):
            borda = x == 0 or y == 0 or x == w - 1 or y == h - 1
            v = 0.42 + FACE_LIGHT[face] + (0.18 * (0.5 - y / max(1, h - 1)) if lado else 0) + 0.46 * (grande[y, x] - 0.5) + 0.18 * (fino[y, x] - 0.5)
            if y == 0:
                v += 0.17
            if x == 0:
                v += 0.09
            if y == h - 1:
                v -= 0.18
            if x == w - 1:
                v -= 0.11
            usa = segunda if fino[y, x] * 0.5 + grande[y, x] * 0.5 > 1.0 - parte - 0.22 and not (y == 0 and metal) else mat
            if metal:
                v += riscos.get((x, y), 0.0)
                if borda and rnd.random() < 0.10:
                    v -= 0.28                      # lascado na quina
            elif madeira:
                v += 0.10 * math.sin(x * 2.6 + seed + 0.5 * math.sin(y * 0.7)) - (0.16 if rnd.random() < 0.05 else 0)
            elif couro:
                v += (0.16, 0.02, -0.16)[(y + x // 2) % 3]
            elif cristal:
                v += 0.20 if (x * 2 + y + seed) % 7 < 2 else (-0.10 if (x + y * 2 + seed) % 5 == 0 else 0.0)
            elif mat == 'bone':
                v += -0.26 if rnd.random() < 0.06 else 0.0
            elif mat == 'scales':
                v += 0.16 if (y % 2 == 0 and (x + y // 2) % 2 == 0) else (-0.14 if y % 2 else 0.0)
            elif pano:
                v += (0.08 if (x + y) % 2 else -0.05) - (0.12 if y == h - 1 and x % 2 else 0)
            img[y, x, :3] = cor(usa, v)
            if not cristal and mat != 'black' and lado and y >= h - 2 and grande[y, x] > 0.5:
                mistura(img, y, x, LAMA, 0.30)
    if (mat == 'bone' or metal or madeira) and lado and w >= 3 and h >= 5:   # rachadura
        for y, x, f in rachaduras(w, h, rnd, 1 + w * h // 120):
            mistura(img, y, x, RAMPS[mat][0] * 0.5, 0.35 + 0.55 * f)
    if cristal and w >= 3 and h >= 3:
        img[1, 1, :3] = RAMPS[mat][-1]
        img[h - 2, w - 2, :3] = cor(mat, 0.85)
    return img


# ==================================================================================
#  Bichos
# ==================================================================================
TOM = {'up': 0.14, 'down': -0.24, 'south': 0.03, 'north': -0.06, 'west': -0.02, 'east': -0.02}


def especie(mat, papel, padrao):
    if padrao in ('scales', 'membrana', 'leaves', 'pelo', 'pele'):
        return padrao
    if papel in ('couro', 'sela', 'leather', 'brownleather'):
        return 'couro'
    if papel in ('manta', 'cloth', 'mortalha'):
        return 'pano'
    if papel in ('cobre', 'metal', 'ouro'):
        return 'metal'
    if papel in ('bone', 'osso', 'chifre'):
        return 'osso'
    if papel in ('cristal', 'fogo'):
        return papel
    if papel in ('pelo', 'juba', 'claro', 'fur', 'mane'):
        return 'pelo'
    for grupo, tipo in ((PANOS, 'pano'), (METAIS, 'metal'), (CABELOS, 'pelo'), (CRISTAIS, 'cristal'), (MADEIRAS, 'couro'), (COUROS, 'couro')):
        if mat in grupo:
            return tipo
    return {'scales': 'scales', 'leaves': 'leaves', 'bone': 'osso'}.get(mat, 'pele')


def rachaduras(w, h, rnd, quantas):
    """Caminhos tortos, com galhos: lista de (y, x, forca). A forca cai para as pontas."""
    out = []
    for _ in range(quantas):
        x, y = float(rnd.randrange(w)), float(rnd.randrange(h))
        ang, n = rnd.uniform(0, 2 * math.pi), rnd.randint(6, 14)
        for k in range(n):
            if 0 <= int(y) < h and 0 <= int(x) < w:
                out.append((int(y), int(x), 1.0 - abs(2.0 * k / n - 1.0) * 0.6))
            ang += rnd.uniform(-0.8, 0.8)
            x, y = x + math.cos(ang), y + math.sin(ang)
            if rnd.random() < 0.18:                # galho curto
                a, b, g = x, y, ang + rnd.choice((-1.2, 1.2))
                for _ in range(rnd.randint(2, 4)):
                    a, b = a + math.cos(g), b + math.sin(g)
                    if 0 <= int(b) < h and 0 <= int(a) < w:
                        out.append((int(b), int(a), 0.35))
    return out


def pintar_bicho(img, rect, mat, face, seed, papel='', padrao=None, chao=0.0, brilho=None, luz=None, fera=True):
    """
    rect em pixels da textura (ja em dobro). chao: quanto de lama sobe por esta peca (0 a 1).
    brilho: rampa que aparece no fundo das rachaduras e nas pintas; o que acende tambem vai para a imagem 'luz'.
    """
    x0, y0, w, h = rect
    tipo = especie(mat, papel, padrao)
    rnd = random.Random(seed * 17 + 3)
    lado = face not in ('up', 'down')
    grande, medio, fino = mancha(w, h, seed * 3 + 1, 7.0), mancha(w, h, seed * 3 + 2, 3.0), mancha(w, h, seed * 3 + 5, 1.3)
    fios = [rnd.random() for _ in range(w + 1)]
    v = np.full((h, w), 0.42 + TOM[face])
    if lado and h > 2:
        v += 0.20 * (0.5 - np.arange(h) / (h - 1))[:, None]
    v += 0.55 * (grande - 0.5) + 0.28 * (medio - 0.5)
    v[0] += 0.10
    v[-1] -= 0.14
    v[:, 0] -= 0.05
    v[:, -1] -= 0.07
    for y in range(h):
        for x in range(w):
            if tipo == 'pelo':                     # mechas compridas, com pontas escuras
                passo = 5 + int(fios[x] * 5)
                m = (y + int(fios[x] * 23)) % passo
                v[y, x] += 0.24 * (fios[x] - 0.5) + (0.13 if m == 0 else -0.20 if m == passo - 1 else 0.0) + 0.10 * (fino[y, x] - 0.5)
            elif tipo == 'scales':                 # escamas de 4 x 3, cada uma de um tom
                l = y // 3
                c = (x + 2 * (l % 2)) // 4
                cx, cy = (x + 2 * (l % 2)) % 4, y % 3
                t = random.Random(seed * 91 + l * 57 + c * 13).random()
                v[y, x] += 0.30 * (t - 0.5) + (0.13 if cy == 0 and cx in (1, 2) else -0.24 if cy == 2 or cx == 0 else 0.0)
                if t < 0.07:
                    v[y, x] = 0.10
            elif tipo == 'membrana':               # veias que saem do braco da asa e couro mais fino no meio
                veia = abs((x + 0.25 * y + 2.0 * math.sin(y * 0.35 + seed)) % 7 - 3.5) < 0.55
                v[y, x] += (-0.30 if veia else 0.08) - 0.22 * (y / max(1, h - 1) - 0.4) + 0.12 * (fino[y, x] - 0.5)
            elif tipo == 'osso':
                v[y, x] += 0.10 + 0.12 * (fino[y, x] - 0.5) - (0.30 if rnd.random() < 0.035 else 0.0)
            elif tipo == 'couro':
                v[y, x] += 0.16 * (fino[y, x] - 0.5) + (0.24 if y in (1, h - 2) and x % 3 == 0 and h > 5 else 0.0)
            elif tipo == 'pano':
                v[y, x] += (0.07 if (x + y) % 2 else -0.06) + (0.10 if (x // 4 + y // 4) % 2 else 0.0)
            elif tipo == 'metal':
                v[y, x] += 0.20 * (fino[y, x] - 0.5) - (0.30 if (x % 5 == 2 and y % 5 == 2) else 0.0)
            elif tipo == 'cristal':
                v[y, x] += 0.24 if (x + y * 2 + seed) % 9 < 3 else -0.08
            elif tipo == 'fogo':
                v[y, x] += 0.35 * math.sin(x * 1.3 + math.sin(y * 0.8 + seed) * 2) * 0.6
            elif tipo == 'leaves':
                v[y, x] += 0.45 * (fino[y, x] - 0.5)
            else:                                  # couro nu: rugas e poros
                v[y, x] += 0.24 * (fino[y, x] - 0.5) - (0.16 if abs(math.sin(y * 0.9 + 1.4 * math.sin(x * 0.45 + seed))) < 0.16 else 0.0)
    rampa = np.array(RAMPS[mat])
    n = len(rampa)
    if not fera:                                   # gente: a mesma pintura, com menos contraste
        v = 0.47 + TOM[face] + (v - 0.42 - TOM[face]) * (0.55 if tipo == 'pele' else 0.8)
    bloco = np.zeros((h, w, 4))
    bloco[..., :3] = rampa[np.clip(np.rint(v * (n - 1)), 0, n - 1).astype(int)]
    bloco[..., 3] = 255
    if fera and tipo in ('pelo', 'scales', 'pele', 'membrana'):
        nua = hx('6E4A3C') if tipo == 'pelo' else rampa[0] * 0.8
        falha = mancha(w, h, seed * 3 + 11, 5.0)
        if w * h > 90:
            q = (falha > 0.86) & (medio > 0.35)    # falhas no pelo e escamas caidas
            bloco[q, :3] = bloco[q, :3] * 0.35 + nua * (0.55 + 0.35 * fino[q][:, None])
        if lado and w * h > 150 and rnd.random() < 0.55:   # cicatriz: corte claro com beira escura
            x, y, d = rnd.randrange(3, max(4, w - 3)), rnd.randrange(1, max(2, h - 6)), rnd.choice((-1, 1))
            for k in range(rnd.randint(4, 7)):
                a, b = x + d * (k // 2), y + k
                for dx, c, f in ((0, hx('A8705E'), 0.8), (1, hx('2A1512'), 0.6)):
                    if 0 <= a + dx < w and 0 <= b < h:
                        bloco[b, a + dx, :3] = bloco[b, a + dx, :3] * (1 - f) + c * f
    if (fera and tipo in ('scales', 'pele', 'pelo') or tipo in ('osso', 'metal')) and w * h >= 80:
        funda = rampa[0] * 0.45
        for y, x, f in rachaduras(w, h, rnd, 1 + w * h // (900 if tipo == 'pelo' else 380)):
            if tipo != 'pelo':
                bloco[y, x, :3] = funda
                if y + 1 < h:                      # beira clara, para a rachadura ter fundura
                    bloco[y + 1, x, :3] = np.minimum(255, bloco[y + 1, x, :3] * 1.22 + 6)
            if brilho and f > 0.72:
                bloco[y, x, :3] = cor(brilho, 0.25 + 0.5 * f * medio[y, x])
                luz[y0 + y, x0 + x] = (*(bloco[y, x, :3] * 0.8), 255)
    if brilho and papel != 'lenho' and tipo in ('scales', 'pele', 'membrana', 'pelo') and w * h >= 60:      # pintas acesas, em cachos
        for _ in range(w * h // 170):
            cx, cy = rnd.randrange(w), rnd.randrange(h)
            for _ in range(rnd.randint(1, 4)):
                x, y = cx + rnd.randint(-3, 3), cy + rnd.randint(-3, 3)
                if 0 <= x < w and 0 <= y < h:
                    if x + 1 < w:
                        bloco[y, x + 1, :3] *= 0.6
                    bloco[y, x, :3] = cor(brilho, rnd.uniform(0.3, 0.75))
                    luz[y0 + y, x0 + x] = (*(bloco[y, x, :3] * 0.7), 255)
    if tipo in ('osso', 'metal', 'pano', 'couro'):
        suja = hx('5A4426') if tipo == 'osso' else hx('6A3A1C') if tipo == 'metal' else LAMA
        q = (medio * 0.6 + grande * 0.4) > 0.60
        bloco[q, :3] = bloco[q, :3] * 0.62 + suja * 0.38
    if chao > 0 and lado:                          # lama, mais forte embaixo e com a beira irregular
        alt = np.arange(h)[:, None] / max(1, h - 1)
        q = np.clip((alt - (1 - chao) + 0.5 * (medio - 0.5)) * 3, 0, 1) * 0.6
        bloco[..., :3] = bloco[..., :3] * (1 - q[..., None]) + LAMA * (0.8 + 0.5 * fino[..., None]) * q[..., None]
    img[y0:y0 + h, x0:x0 + w] = bloco


# ==================================================================================
#  Blocos e telas
# ==================================================================================
def envelhecer(t, seed, escala=2, rachas=1.0, tom=0.82, poupar=None, quadros=1, contraste=1.0):
    """
    Refaz uma textura pronta em resolucao maior, com rachaduras, sujeira e cantos gastos.
    O que e aceso (cor viva e clara) fica como esta. poupar: mascara (na resolucao original) de onde nao rachar.
    contraste: abaixo de 1 deixa as manchas suaves, para paginas que precisam ser lidas.
    quadros: em textura animada, todos os quadros recebem o mesmo desgaste.
    """
    t = np.asarray(t, float)
    if t.shape[2] == 3:
        t = np.dstack([t, np.full(t.shape[:2], 255.0)])
    t = np.repeat(np.repeat(t, escala, 0), escala, 1)
    alto = t.shape[0] // quadros
    w = t.shape[1]
    rnd = random.Random(seed)
    grande, medio, fino = mancha(w, alto, seed + 1, 9.0), mancha(w, alto, seed + 2, 3.2), mancha(w, alto, seed + 3, 1.3)
    k = tom * (1 + contraste * (0.44 * (grande - 0.5) + 0.26 * (medio - 0.5) + 0.22 * (fino - 0.5)))
    livre = np.ones((alto, w), bool) if poupar is None else ~np.repeat(np.repeat(poupar, escala, 0), escala, 1)[:alto, :w]
    traco = [(y, x, f) for y, x, f in rachaduras(w, alto, rnd, max(2, int(rachas * w * alto / 230))) if livre[y, x]]
    for q in range(quadros):
        p = t[q * alto:(q + 1) * alto]
        cor_ = p[..., :3]
        aceso = (cor_.max(2) > 150) & (cor_.max(2) - cor_.min(2) > 90)
        nova = cor_ * np.where(aceso, 0.90 + 0.25 * (fino - 0.5), k)[..., None]
        suja = (medio * 0.55 + grande * 0.45 > 0.62) & ~aceso
        nova[suja] = nova[suja] * (1 - 0.28 * contraste) + LAMA * 0.22 * contraste
        for y, x, f in traco:
            if aceso[y, x]:
                continue
            nova[y, x] *= 0.42 + 0.25 * (1 - f)
            if y + 1 < alto and livre[y + 1, x]:
                nova[y + 1, x] = np.minimum(255, nova[y + 1, x] * 1.20 + 5)
        p[..., :3] = nova
    return np.clip(t, 0, 255)
