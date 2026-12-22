"""
Arte grande das cartas: molduras gastas por nivel (textures/gui/carta/nivel_*.png, 300x436)
e o cenario de cada povo atras da criatura (textures/gui/carta/cenario_*.png, 256x172).

Chamado por cartas.py. As medidas sao o dobro das de CartaScreen.java (carta de 150x218).
"""
import os

import numpy as np
from PIL import Image, ImageDraw, ImageFilter

W, H = 300, 436
JANELA = (22, 46, 277, 217)              # ilustracao
FAIXA = (22, 226, 277, 247)              # nivel e estrelas
B = 16                                   # largura da moldura


def rgb(s):
    return np.array([int(s[i:i + 2], 16) for i in (0, 2, 4)], float)


def ruido(rnd, h, w, escalas):
    """Soma de ruidos suaves, de -1 a 1. escalas: [(tamanho da mancha, peso)]."""
    t = np.zeros((h, w))
    for s, p in escalas:
        g = Image.fromarray((rnd.random((max(2, h // s + 2), max(2, w // s + 2))) * 255).astype(np.uint8))
        t += p * (np.asarray(g.resize((w, h), Image.BICUBIC), float) / 127.5 - 1)
    return t / sum(p for _, p in escalas)


def riscos(rnd, h, w, n, comp, angulo=None):
    """Mapa de ranhuras: valores negativos no sulco e positivos na borda iluminada."""
    im = Image.new('L', (w, h), 0); d = ImageDraw.Draw(im)
    for _ in range(n):
        x, y = rnd.integers(0, w), rnd.integers(0, h)
        a = rnd.uniform(0, np.pi) if angulo is None else angulo + rnd.normal(0, 0.18)
        c = rnd.uniform(0.3, 1) * comp
        meio = (x + np.cos(a) * c / 2 + rnd.normal(0, 1.5), y + np.sin(a) * c / 2 + rnd.normal(0, 1.5))
        d.line([(x, y), meio, (x + np.cos(a) * c, y + np.sin(a) * c)], fill=int(rnd.integers(90, 255)))
    s = np.asarray(im, float) / 255
    return -s + 0.6 * np.roll(np.roll(s, 1, 0), 1, 1) * (s == 0)


def rachadura(rnd, d, x, y, ang, comp, cor):
    while comp > 0:
        nx, ny = x + np.cos(ang) * 5, y + np.sin(ang) * 5
        d.line((x, y, nx, ny), fill=cor)
        if rnd.random() < 0.22 and comp > 18:
            rachadura(rnd, d, nx, ny, ang + rnd.choice((-0.9, 0.9)), comp * 0.45, cor)
        x, y, ang, comp = nx, ny, ang + rnd.normal(0, 0.45), comp - 5


# nivel: metal claro, metal, metal escuro, joia, papel de cima, papel de baixo
PALETA = {
    'comum': ('B9B4A8', '7E7A70', '3A3732', None, 'DDD0AE', 'B6A47C'),
    'media': ('8FB87A', '4A7A48', '1E3620', '7CF08A', 'DCD9AC', 'A9AE78'),
    'rara': ('A8D4F4', '3F78B4', '12305A', '6AD8FF', 'D6DDE0', '93AABF'),
    'lendaria': ('FFF0A8', 'D29A28', '5E3608', 'FF5A3A', 'F4E0B0', 'CFA052'),
    'campeao': ('E9A8FF', '6E2C98', '1E0A30', 'FFD24A', 'E6CFEA', 'A876BC'),
    'boss': ('FF9A7A', '8E2420', '240808', '8CFF5A', 'E4CDB4', 'A87862'),
}


def distancia():
    yy, xx = np.mgrid[0:H, 0:W]
    return np.minimum(np.minimum(xx, W - 1 - xx), np.minimum(yy, H - 1 - yy)), yy, xx


def nivel(nome):
    n = list(PALETA).index(nome)
    rnd = np.random.default_rng(40 + n)
    claro, metal, escuro, joia, p0, p1 = (rgb(c) if c else None for c in PALETA[nome])
    dist, yy, xx = distancia()

    # ---- papel: fibras, manchas, vincos e borda queimada
    t = (yy / H)[..., None]
    papel = rgb(PALETA[nome][4]) * (1 - t) + rgb(PALETA[nome][5]) * t
    luz = 1 + 0.17 * ruido(rnd, H, W, [(70, 3), (28, 2), (9, 1)]) + 0.045 * rnd.normal(0, 1, (H, W))
    luz += 0.11 * riscos(rnd, H, W, 460, 26) + 0.15 * riscos(rnd, H, W, 80, 90, 1.2 + 0.15 * n)
    for _ in range(3):                                                    # marcas redondas, de copo ou umidade
        cx, cy, r = rnd.integers(30, W - 30), rnd.integers(240, H - 20), rnd.integers(18, 42)
        anel = np.abs(np.hypot(xx - cx, yy - cy) - r)
        luz -= 0.12 * np.exp(-(anel / 2.2) ** 2) * (0.5 + 0.5 * ruido(rnd, H, W, [(14, 1)]))
    vinco = np.abs((yy - (352, 306, 338, 372, 318, 346)[n]) + (0.12, -0.16, 0.22, -0.09, -0.2, 0.15)[n] * (xx - 150) + 3 * ruido(rnd, H, W, [(30, 1)]))
    luz += -0.17 * np.exp(-(vinco / 1.1) ** 2) + 0.06 * np.exp(-((vinco - 2.5) / 1.2) ** 2)
    luz -= 0.52 * np.exp(-(dist - B) / 9.0) * (1 + 0.5 * ruido(rnd, H, W, [(16, 1), (6, 1)]))
    # selo apagado atras do texto
    r = np.hypot(xx - 150, (yy - 330)); ang = np.arctan2(yy - 330, xx - 150)
    selo = np.zeros((H, W))
    for raio, e in ((62, 1.6), (54, 1.0), (30, 1.2)):
        selo += np.exp(-((r - raio) / e) ** 2)
    selo += ((r > 55) & (r < 61) & (np.sin(ang * 20) > 0.55)) * 0.7
    selo += ((r > 31) & (r < 53) & (np.abs(np.sin(ang * 2.5)) < 0.06)) * 0.8          # cinco raios: os cinco povos
    luz -= 0.075 * np.clip(selo, 0, 1)
    img = papel * luz[..., None]

    # ---- moldura: material batido, com bisel, riscos e gravacao
    m = dist < B
    base = metal * np.ones((H, W, 3))
    f = 0.16 * ruido(rnd, H, W, [(24, 2), (7, 2), (3, 1)]) + 0.05 * rnd.normal(0, 1, (H, W))
    f += 0.30 * riscos(rnd, H, W, 700, 14)
    lado = np.where((yy <= xx * H / W) & (yy <= (W - 1 - xx) * H / W), 1.0, 0)        # topo recebe luz
    lado = np.where((dist == xx) & (xx < W / 2), 0.55, lado); lado = np.where((dist == W - 1 - xx) & (xx >= W / 2), -0.35, lado)
    lado = np.where(dist == H - 1 - yy, -0.75, lado)
    f += 0.10 * lado
    k = dist
    perfil = np.select([k < 2, k < 4, k < 6, k < 11, k < 13, k < 15], [-0.75, 0.42, 0.10, -0.12, 0.34, 0.05], -0.6)
    perfil = np.where((k >= 2) & (k < 4), perfil * np.where(lado > 0, 1, 0.35), perfil)
    # gravacao no canal da moldura: talho simples nos niveis baixos, runas e filigrana nos altos
    ao_longo = np.where((dist == xx) | (dist == W - 1 - xx), yy, xx)
    canal = (k >= 6) & (k < 11)
    if nome == 'comum':
        grav = canal & (ao_longo % 26 < 2)
    elif nome == 'media':
        grav = canal & (np.abs((ao_longo % 16) - 8 - (k - 8)) < 1.2)
    elif nome == 'rara':
        grav = canal & ((np.abs(np.abs((ao_longo % 18) - 9) - (k - 6) * 1.6) < 1.1))
    elif nome == 'lendaria':
        grav = canal & (np.abs((k - 8) - 2.2 * np.sin(ao_longo * 2 * np.pi / 22)) < 1.0)
    elif nome == 'boss':                                                  # elos de corrente
        q = ao_longo % 20
        elo = np.hypot((q - 7) / 6.2, (k - 8) / 2.4)
        grav = canal & (((elo > .62) & (elo < 1.12)) | ((q > 13) & (np.abs(k - 8) < .8)))
    else:
        grav = canal & ((np.abs((k - 8) - 2.2 * np.sin(ao_longo * 2 * np.pi / 22)) < 0.9) | (np.abs((k - 8) + 2.2 * np.sin(ao_longo * 2 * np.pi / 22)) < 0.9))
    f = f + perfil - 0.42 * grav + 0.30 * (np.roll(np.roll(grav, 1, 0), 1, 1) & ~grav & canal)
    pos = np.clip(f, 0, 1)[..., None]; neg = np.clip(-f, 0, 1)[..., None]
    mold = base * (1 - pos) + claro * pos
    mold = mold * (1 - neg) + escuro * neg
    sujo = np.clip(ruido(rnd, H, W, [(30, 2), (10, 2), (4, 1)]) + 0.02 + 0.10 * (k >= 11), 0, 1)[..., None] * 1.25      # patina escura acumulada
    mold = mold * (1 - np.clip(sujo, 0, .62)) + escuro * 0.55 * np.clip(sujo, 0, .62)
    if nome == 'media':                                                   # musgo nos cantos
        musgo = (ruido(rnd, H, W, [(12, 2), (4, 1)]) > 0.30 + 0.004 * np.minimum(np.hypot(xx, yy - H), np.hypot(xx - W, yy)))[..., None]
        mold = np.where(musgo, rgb('5E8A34') * (0.8 + 0.4 * rnd.random((H, W, 1))), mold)
    if nome == 'comum':                                                   # ferrugem
        fer = np.clip(ruido(rnd, H, W, [(18, 2), (5, 1)]) - 0.12, 0, 1)[..., None] * 1.6
        mold = mold * (1 - fer) + rgb('7A4A28') * fer
    img = np.where(m[..., None], mold, img)

    im = Image.fromarray(np.clip(img, 0, 255).astype(np.uint8)).convert('RGBA')
    d = ImageDraw.Draw(im)
    c = lambda v, a=255: tuple(int(x) for x in v) + (a,)

    # ---- cantoneiras e joias
    for sx, sy in ((0, 0), (1, 0), (0, 1), (1, 1)):
        px = lambda x: W - 1 - x if sx else x
        py = lambda y: H - 1 - y if sy else y
        if n >= 1:
            t1 = 34 + 5 * n
            pts = [(1, 1), (t1, 1), (t1 - 7, 9), (t1 - 15, 13), (22, 15), (15, 22), (13, t1 - 15), (9, t1 - 7), (1, t1)]
            d.polygon([(px(a), py(b)) for a, b in pts], fill=c(metal * 0.85), outline=c(escuro))
            d.line([(px(a), py(b)) for a, b in ((4, t1 - 8), (5, 5), (t1 - 8, 4))], fill=c(claro))
            d.line([(px(a), py(b)) for a, b in ((8, t1 - 16), (10, 10), (t1 - 16, 8))], fill=c(escuro * 0.6 + metal * 0.4))
            for a, b in ((t1 - 11, 6), (6, t1 - 11)):
                d.ellipse((px(a) - 2, py(b) - 2, px(a) + 2, py(b) + 2), fill=c(claro), outline=c(escuro))
        else:
            d.ellipse((px(9) - 4, py(9) - 4, px(9) + 4, py(9) + 4), fill=c(metal), outline=c(escuro))
            d.line((px(9) - 2, py(9) - 2, px(9) + 2, py(9) + 2), fill=c(escuro))
        if n >= 2:
            gema(d, px(13), py(13), 6, joia)
    if n >= 3:                                                            # joias no meio dos lados
        for x, y in ((8, H // 2), (W - 9, H // 2), (W // 2, H - 9)):
            d.polygon([(x, y - 15), (x + 8, y), (x, y + 15), (x - 8, y)], fill=c(metal), outline=c(escuro))
            gema(d, x, y, 5, joia)
        coroa(d, W // 2, 9, c(claro), c(metal), c(escuro), joia, n >= 4)

    # ---- caixas: ilustracao, faixa do nivel e linhas
    x0, y0, x1, y1 = JANELA
    d.rectangle((x0 - 5, y0 - 5, x1 + 5, y1 + 5), fill=c(escuro)); d.rectangle((x0 - 4, y0 - 4, x1 + 4, y1 + 4), fill=c(metal))
    d.line((x0 - 4, y1 + 4, x0 - 4, y0 - 4, x1 + 4, y0 - 4), fill=c(claro)); d.rectangle((x0 - 1, y0 - 1, x1 + 1, y1 + 1), fill=c(escuro * 0.6))
    for x in range(x0 + 12, x1, 24):
        for y in (y0 - 3, y1 + 2):
            d.rectangle((x, y, x + 1, y + 1), fill=c(escuro))
    x0, y0, x1, y1 = FAIXA
    fa = np.zeros((y1 - y0 + 1, x1 - x0 + 1, 3)) + metal * 0.72 + escuro * 0.12
    fa *= (1 + 0.16 * ruido(rnd, *fa.shape[:2], [(20, 1), (4, 1)]) + 0.22 * riscos(rnd, *fa.shape[:2], 45, 40, 0.05))[..., None]
    im.paste(Image.fromarray(np.clip(fa, 0, 255).astype(np.uint8)), (x0, y0))
    d.rectangle((x0 - 1, y0 - 1, x1 + 1, y1 + 1), outline=c(escuro)); d.line((x0, y0, x1, y0), fill=c(claro)); d.line((x0, y1, x1, y1), fill=c(escuro))
    for y in (278, 396):                                                  # divisorias com losango
        d.line((24, y, W - 25, y), fill=c(escuro, 255)); d.line((24, y + 1, W - 25, y + 1), fill=c(claro))
        d.polygon([(150, y - 4), (155, y), (150, y + 4), (145, y)], fill=c(metal), outline=c(escuro))

    # ---- estragos por cima de tudo: rachaduras e lascas na borda
    for _ in range((7, 5, 4, 3, 4, 6)[n]):
        s = rnd.integers(0, 4); q = rnd.uniform(0.15, 0.85)
        x, y, a = [(q * W, 2, 1.57), (W - 3, q * H, 3.14), (q * W, H - 3, -1.57), (2, q * H, 0)][s]
        rachadura(rnd, d, x, y, a, rnd.uniform(14, 40) if n else rnd.uniform(25, 60), c(escuro * 0.7))
    a = np.array(im)
    lasca = ruido(rnd, H, W, [(9, 2), (4, 1)]) * (3.4 if n < 2 else 1.6)
    canto = np.minimum(xx, W - 1 - xx) + np.minimum(yy, H - 1 - yy)
    fora = (dist < lasca - 1.0) | (canto < 7 - 0.0 + lasca)
    a[..., 3] = np.where(fora, 0, 255)
    borda = ~fora & (np.roll(fora, 1, 0) | np.roll(fora, -1, 0) | np.roll(fora, 1, 1) | np.roll(fora, -1, 1) | (dist == 0))
    a[borda, :3] = (escuro * 0.5).astype(np.uint8)
    return Image.fromarray(a, 'RGBA')


def gema(d, x, y, r, cor):
    c = lambda v: tuple(int(max(0, min(255, q))) for q in v) + (255,)
    d.polygon([(x, y - r - 1), (x + r + 1, y), (x, y + r + 1), (x - r - 1, y)], fill=c(cor * 0.25))
    d.polygon([(x, y - r + 1), (x + r - 1, y), (x, y + r - 1), (x - r + 1, y)], fill=c(cor * 0.75))
    d.polygon([(x, y - r + 1), (x + r - 1, y), (x, y)], fill=c(cor)); d.polygon([(x, y - r + 1), (x - r + 1, y), (x, y)], fill=c(cor * 0.6 + 110))
    d.point((x - 1, y - 2), fill=(255, 255, 255, 255))


def coroa(d, x, y, claro, metal, escuro, joia, grande):
    t = 26 if grande else 18
    d.polygon([(x - t, y + 7), (x - t + 4, y - 4), (x - t // 2, y + 1), (x, y - 8), (x + t // 2, y + 1), (x + t - 4, y - 4), (x + t, y + 7)], fill=metal, outline=escuro)
    d.line((x - t + 3, y + 5, x + t - 3, y + 5), fill=claro)
    gema(d, x, y + 1, 4, joia)


# ====================================================================== cenarios
CW, CH = 256, 172


def ceu(c0, c1, c2=None):
    t = np.linspace(0, 1, CH)[:, None]
    a = rgb(c0) * (1 - t) + rgb(c1) * t if c2 is None else np.where(t < .5, rgb(c0) * (1 - 2 * t) + rgb(c1) * 2 * t, rgb(c1) * (2 - 2 * t) + rgb(c2) * (2 * t - 1))
    img = np.repeat(a[:, None], CW, 1)
    bayer = np.array([[0, 8, 2, 10], [12, 4, 14, 6], [3, 11, 1, 9], [15, 7, 13, 5]]) / 16 - .5
    img += np.tile(bayer, (CH // 4, CW // 4))[..., None] * 9                    # degrade pontilhado, de pixel art
    return np.round(img / 9) * 9


class Tela:
    def __init__(self, fundo, semente):
        self.im = Image.fromarray(np.clip(fundo, 0, 255).astype(np.uint8)).convert('RGBA')
        self.rnd = np.random.default_rng(semente)

    def camada(self, f, alfa=255):
        """Desenha em uma folha transparente e junta: permite nevoa e silhuetas translucidas."""
        c = Image.new('RGBA', (CW, CH), (0, 0, 0, 0)); f(ImageDraw.Draw(c))
        if alfa < 255:
            c.putalpha(c.getchannel('A').point(lambda v: v * alfa // 255))
        self.im.alpha_composite(c)

    def brilho(self, x, y, r, cor, forca=1.0):
        yy, xx = np.mgrid[0:CH, 0:CW]
        g = np.exp(-(np.hypot(xx - x, yy - y) / r) ** 2)[..., None] * forca
        a = np.array(self.im).astype(float); a[..., :3] = np.clip(a[..., :3] + rgb(cor) * g, 0, 255)
        self.im = Image.fromarray(a.astype(np.uint8), 'RGBA')

    def nevoa(self, y, alt, cor, forca):
        yy = np.mgrid[0:CH, 0:CW][0]
        g = np.exp(-((yy - y) / alt) ** 2) * (0.75 + 0.45 * ruido(self.rnd, CH, CW, [(40, 2), (14, 1)])) * forca
        a = np.array(self.im).astype(float); g = np.clip(g, 0, 1)[..., None]
        a[..., :3] = a[..., :3] * (1 - g) + rgb(cor) * g
        self.im = Image.fromarray(a.astype(np.uint8), 'RGBA')

    def chao(self, y, claro, escuro, ondas=3):
        h = CH - y + 6
        base = np.linspace(0, 1, h)[:, None, None]
        t = (rgb(claro) * (1 - base) + rgb(escuro) * base) * np.ones((h, CW, 1))
        t *= (1 + 0.30 * ruido(self.rnd, h, CW, [(18, 1), (5, 2), (2, 2)]) + 0.35 * riscos(self.rnd, h, CW, 60, 12, 0.0))[..., None]
        topo = (3 + ondas * np.sin(np.arange(CW) / 21.0) + self.rnd.integers(0, 2, CW)).astype(int)
        alfa = np.where(np.arange(h)[:, None] >= topo[None], 255, 0)
        self.im.alpha_composite(Image.fromarray(np.dstack([np.clip(t, 0, 255), alfa]).astype(np.uint8), 'RGBA'), (0, y - 6))


def pinheiro(d, x, base, alt, cor):
    d.rectangle((x - 1, base - alt // 5, x + 1, base), fill=cor)
    for k in range(5):
        y0 = base - alt + k * alt // 6; larg = 3 + (k + 1) * alt // 16
        d.polygon([(x, y0), (x + larg, y0 + alt // 4), (x + larg // 3, y0 + alt // 5), (x, y0 + alt // 4 + 1), (x - larg // 3, y0 + alt // 5), (x - larg, y0 + alt // 4)], fill=cor)


def goblin():
    t = Tela(ceu('1B2A33', '4C5A3A', 'C97B34'), 1)
    t.brilho(196, 40, 26, 'E8C878', .8); t.camada(lambda d: d.ellipse((184, 28, 208, 52), fill=(246, 226, 170, 255)))
    t.camada(lambda d: [d.ellipse(q, fill=(214, 186, 130, 255)) for q in ((190, 34, 195, 39), (199, 41, 203, 45), (198, 32, 200, 34))])
    for y, alt, cor, passo in ((120, 74, '33482F', 15), (132, 92, '22352A', 21)):
        t.camada(lambda d: [pinheiro(d, int(x + t.rnd.integers(-4, 5)), y, int(alt * t.rnd.uniform(.7, 1.1)), tuple(rgb(cor).astype(int)) + (255,)) for x in range(-4, CW + 8, passo)])
        t.nevoa(y - 6, 14, '9C7A44', .45)

    def toca(d, x, y, s):
        d.polygon([(x - 26 * s, y), (x - 20 * s, y - 20 * s), (x, y - 32 * s), (x + 22 * s, y - 18 * s), (x + 27 * s, y)], fill=(58, 42, 26, 255))
        d.line([(x - 26 * s, y), (x - 20 * s, y - 20 * s), (x, y - 32 * s), (x + 22 * s, y - 18 * s)], fill=(112, 84, 48, 255), width=2)
        for k in range(-3, 4):
            d.line((x + k * 7 * s, y, x + k * 3 * s, y - 28 * s), fill=(38, 27, 17, 255))
        d.ellipse((x - 7 * s, y - 14 * s, x + 7 * s, y + 6 * s), fill=(255, 168, 62, 255)); d.ellipse((x - 4 * s, y - 10 * s, x + 4 * s, y + 6 * s), fill=(255, 220, 120, 255))
        d.line((x, y - 32 * s, x + 5 * s, y - 46 * s), fill=(40, 28, 18, 255), width=2); d.polygon([(x + 5 * s, y - 46 * s), (x + 20 * s, y - 42 * s), (x + 4 * s, y - 36 * s)], fill=(140, 38, 30, 255))
    t.camada(lambda d: (toca(d, 38, 136, 1), toca(d, 226, 138, .8)))
    t.brilho(38, 130, 26, 'C86A20', .5); t.brilho(226, 133, 20, 'C86A20', .45)
    t.chao(136, '5A5A2C', '1E2214')

    def frente(d):
        for x in (12, 70, 92, 168, 190, 246):
            y = int(150 + t.rnd.integers(0, 16)); c = ((190, 52, 40), (206, 150, 60))[x % 4 // 2]
            d.rectangle((x - 1, y - 5, x + 1, y), fill=(220, 208, 170, 255)); d.pieslice((x - 6, y - 11, x + 6, y + 1), 180, 360, fill=c + (255,)); d.point([(x - 3, y - 8), (x + 2, y - 9)], fill=(255, 240, 220, 255))
        for x in range(0, CW, 5):
            y = int(t.rnd.integers(142, 170)); d.line((x, y, x + int(t.rnd.integers(-2, 3)), y - 5), fill=(112, 126, 52, 255))
    t.camada(frente)
    return t.im


def kobold():
    t = Tela(ceu('140E1E', '2C1E3C', '3A2430'), 2)
    a = np.array(t.im).astype(float); a[..., :3] *= (1 + .35 * ruido(t.rnd, CH, CW, [(26, 2), (9, 2), (3, 1)]))[..., None]
    t.im = Image.fromarray(np.clip(a, 0, 255).astype(np.uint8), 'RGBA')
    t.brilho(128, 86, 70, '6A3C88', .75)

    def dentes(d, cor, n, comp, cima):
        for x in np.linspace(-6, CW + 6, n):
            x = int(x + t.rnd.integers(-6, 7)); c = int(comp * t.rnd.uniform(.4, 1.1)); l = int(6 + c * .16)
            p = [(x - l, 0), (x + l, 0), (x + 1, c)] if cima else [(x - l, CH), (x + l, CH), (x - 1, CH - c)]
            d.polygon(p, fill=cor + (255,)); d.line((p[0], p[2]), fill=tuple(min(255, v + 22) for v in cor) + (255,))
    t.camada(lambda d: dentes(d, (46, 32, 62), 17, 62, True)); t.nevoa(70, 30, '7A4A9C', .28)
    t.camada(lambda d: dentes(d, (28, 19, 38), 11, 46, True))

    def mina(d):
        for x in (26, 226):
            d.rectangle((x - 5, 34, x + 5, 146), fill=(92, 60, 32, 255)); d.line((x - 5, 34, x - 5, 146), fill=(146, 100, 56, 255)); d.line((x + 5, 34, x + 5, 146), fill=(48, 30, 16, 255))
            for y in range(40, 146, 9):
                d.line((x - 3, y, x + 2, y + 2), fill=(64, 40, 20, 255))
        d.rectangle((8, 26, 248, 38), fill=(104, 68, 36, 255)); d.line((8, 26, 248, 26), fill=(160, 112, 64, 255)); d.line((8, 38, 248, 38), fill=(48, 30, 16, 255))
        for x in range(14, 246, 17):
            d.line((x, 31, x + 9, 32), fill=(70, 44, 22, 255))
        for x in (62, 194):
            d.line((x, 38, x, 52), fill=(30, 24, 24, 255)); d.rectangle((x - 5, 52, x + 5, 64), fill=(54, 42, 34, 255)); d.rectangle((x - 3, 54, x + 3, 62), fill=(255, 204, 104, 255))
    t.camada(mina)
    for x in (62, 194):
        t.brilho(x, 58, 24, 'E8882C', .6)

    def cristais(d):
        for x, y, s, c in ((44, 146, 1.2, 'B07CF0'), (208, 148, 1.4, 'B07CF0'), (84, 150, .6, 'F09A4A'), (174, 150, .7, '6AC8F0'), (8, 158, 1, '6AC8F0'), (250, 150, .8, 'F09A4A')):
            c = rgb(c)
            for ang, h in ((-.55, 20), (.5, 24), (-.18, 34), (.16, 28)):
                bx, by = x + ang * 12 * s, y
                tx, ty = bx + np.sin(ang) * h * s, by - np.cos(ang) * h * s; l = 4 * s
                f = lambda v: tuple(int(min(255, q)) for q in v) + (255,)
                d.polygon([(bx - l, by), (tx - l * .7, ty + l), (tx, ty - l), (tx, by)], fill=f(c * .75 + 60)); d.polygon([(bx + l, by), (tx + l * .7, ty + l), (tx, ty - l), (tx, by)], fill=f(c * .6))
                d.line((tx, ty - l, tx, by), fill=f(c * .5 + 128))
    t.chao(142, '4E3A4A', '17101C'); t.camada(cristais)
    for x, y, c in ((46, 132, '8040D0'), (208, 130, '8040D0'), (172, 142, '2880B0'), (84, 144, 'B05A18')):
        t.brilho(x, y, 26, c, .5)
    return t.im


def lizardfolk():
    t = Tela(ceu('2A5A5E', '7FA98A', 'D9C98A'), 3)
    t.brilho(128, 82, 40, 'F0DC90', .55); t.camada(lambda d: d.ellipse((114, 68, 142, 96), fill=(250, 238, 184, 255)))

    def mangue(d, x, base, alt, cor, l):
        cor = tuple(rgb(cor).astype(int)) + (255,)
        for k in range(-3, 4):
            d.line([(x, base - alt * .30), (x + k * l * 1.1, base - alt * .12), (x + k * l * 1.6, base)], fill=cor, width=max(1, l // 3))
        d.polygon([(x - l // 2, base - alt * .25), (x + l // 2, base - alt * .25), (x + l // 3, base - alt), (x - l // 3, base - alt)], fill=cor)
        for k in range(9):
            cx, cy = x + t.rnd.normal(0, l * 2.4), base - alt + t.rnd.normal(0, 7); r = t.rnd.uniform(1, 2.1) * l
            d.ellipse((cx - r * 1.4, cy - r * .6, cx + r * 1.4, cy + r * .6), fill=cor)
            for v in range(3):
                vx = cx + t.rnd.normal(0, r); d.line((vx, cy, vx, cy + t.rnd.uniform(10, 34)), fill=cor)
    t.camada(lambda d: [mangue(d, x, 122, 80, '5C8C78', 6) for x in (20, 74, 184, 240)]); t.nevoa(112, 20, 'D8D8A8', .55)
    t.camada(lambda d: [mangue(d, x, 134, 116, '2C5648', 10) for x in (6, 214)])
    y0 = 124                                                                 # agua: reflexo espelhado e ondulado
    a = np.array(t.im)
    for y in range(y0, CH):
        a[y] = np.roll(a[max(0, 2 * y0 - y - 1)], int(2 * np.sin(y * .9)), 0)
    a = a.astype(float); a[y0:, :, :3] = a[y0:, :, :3] * .55 + rgb('1E5A54') * .40
    t.im = Image.fromarray(np.clip(a, 0, 255).astype(np.uint8), 'RGBA')

    def frente(d):
        for _ in range(60):
            x, y = int(t.rnd.integers(0, CW)), int(t.rnd.integers(y0 + 2, CH)); c = int(t.rnd.integers(3, 14)); d.line((x, y, x + c, y), fill=(160, 206, 172, 150))
        for x, y, r in ((40, 140, 11), (22, 158, 15), (212, 146, 13), (238, 162, 17), (86, 164, 10), (176, 166, 12)):
            d.ellipse((x - r, y - r // 3, x + r, y + r // 3 + 1), fill=(28, 66, 34, 255)); d.pieslice((x - r, y - r // 3 - 1, x + r, y + r // 3), 25, 345, fill=(84, 142, 62, 255)); d.line((x - r + 3, y - 2, x, y - 1), fill=(140, 190, 92, 255))
        for x, y in ((40, 136), (238, 157)):
            d.ellipse((x - 4, y - 5, x + 4, y), fill=(240, 176, 200, 255)); d.ellipse((x - 1, y - 4, x + 1, y - 2), fill=(255, 238, 150, 255))
        for x in list(range(0, 18, 4)) + list(range(238, CW, 4)):
            h = int(t.rnd.integers(26, 58)); d.line((x, CH, x + 2, CH - h), fill=(40, 74, 36, 255), width=2); d.rectangle((x + 1, CH - h - 9, x + 3, CH - h), fill=(112, 70, 36, 255))
    t.camada(frente)
    # ilha onde a criatura pisa
    t.camada(lambda d: (d.ellipse((62, 146, 194, 176), fill=(46, 44, 26, 255)), d.ellipse((64, 143, 192, 172), fill=(96, 98, 48, 255))))
    t.camada(lambda d: [d.line((x, int(158 + 7 * np.sin(x)), x + 1, int(153 + 7 * np.sin(x))), fill=(136, 146, 66, 255)) for x in range(74, 184, 5)])
    return t.im


def anao():
    t = Tela(ceu('3E6A9C', '9CC0D8', 'F2DCC0'), 4)

    def montanha(d, x, base, alt, larg, rocha, neve):
        esq, dir_ = (x - larg, base), (x + larg, base)
        d.polygon([esq, (x, base - alt), dir_], fill=tuple(rgb(rocha).astype(int)) + (255,))
        d.polygon([(x, base - alt), dir_, (x + larg * .2, base), (x + larg * .08, base - alt * .5)], fill=tuple((rgb(rocha) * .74).astype(int)) + (255,))
        p = [(x, base - alt)]
        for k in range(7):
            f = .30 + .10 * (k % 2) + t.rnd.uniform(-.03, .03); q = 1 - k / 3
            p.append((x + larg * f * q, base - alt * (1 - f * max(.75, abs(q)))))
        d.polygon(p, fill=tuple(rgb(neve).astype(int)) + (255,)); d.polygon([p[0]] + p[1:4], fill=tuple((rgb(neve) * .84).astype(int)) + (255,))
    t.camada(lambda d: [d.ellipse((x, y, x + l, y + 9), fill=(255, 250, 240, 190)) for x, y, l in ((10, 26, 60), (30, 20, 36), (170, 36, 70), (196, 29, 34))])
    t.camada(lambda d: [montanha(d, *q, '8CA0B4', 'F4F8FC') for q in ((34, 126, 84, 66), (110, 126, 66, 60), (216, 126, 96, 74))]); t.nevoa(118, 18, 'E8E0D4', .6)
    t.camada(lambda d: [montanha(d, *q, '6A7484', 'E4ECF4') for q in ((-6, 144, 78, 62), (262, 144, 84, 66))])

    def forte(d):
        def bloco(x0, y0, x1, y1, cor=(126, 122, 118)):
            d.rectangle((x0, y0, x1, y1), fill=cor + (255,)); d.line((x0, y1, x0, y0, x1, y0), fill=(172, 168, 160, 255)); d.line((x1, y0, x1, y1), fill=(72, 70, 72, 255))
            for y in range(y0 + 5, y1, 6):
                d.line((x0 + 1, y, x1 - 1, y), fill=(98, 94, 92, 255))
                for x in range(x0 + 4 + (y // 6 % 2) * 5, x1, 10):
                    d.line((x, y - 5, x, y), fill=(98, 94, 92, 255))
        bloco(66, 92, 190, 144)
        for x in range(66, 190, 12):
            bloco(x, 86, x + 6, 92)
        for x0, x1 in ((54, 80), (176, 202)):
            bloco(x0, 64, x1, 146, (138, 132, 126))
            for x in range(x0 - 2, x1, 10):
                bloco(x, 57, x + 6, 65)
            d.rectangle(((x0 + x1) // 2 - 2, 76, (x0 + x1) // 2 + 2, 86), fill=(255, 190, 90, 255))
            d.polygon([(x0 + 7, 92), (x1 - 7, 92), (x1 - 7, 118), ((x0 + x1) // 2, 112), (x0 + 7, 118)], fill=(150, 40, 42, 255)); d.rectangle(((x0 + x1) // 2 - 2, 98, (x0 + x1) // 2 + 2, 104), fill=(232, 186, 74, 255))
        d.pieslice((106, 98, 150, 142), 180, 360, fill=(48, 38, 36, 255)); d.rectangle((106, 120, 150, 146), fill=(48, 38, 36, 255)); d.pieslice((111, 103, 145, 137), 180, 360, fill=(255, 150, 54, 255)); d.rectangle((111, 120, 145, 146), fill=(255, 176, 74, 255))
    t.camada(forte); t.brilho(128, 124, 30, 'D86A1C', .55)
    t.chao(143, '7E9A58', '2C3C28')

    def frente(d):
        for x in range(96, 162, 9):                                          # estrada de pedra
            for y in range(150, CH, 7):
                q = int(t.rnd.integers(-14, 15)); d.rectangle((x + (y // 7 % 2) * 4, y, x + 7 + (y // 7 % 2) * 4, y + 5), fill=(138 + q, 132 + q, 122 + q, 255)); d.line((x + (y // 7 % 2) * 4, y, x + 6 + (y // 7 % 2) * 4, y), fill=(178, 172, 160, 255))
        for _ in range(46):
            x, y = int(t.rnd.integers(0, CW)), int(t.rnd.integers(148, CH))
            if not 92 < x < 170:
                d.line((x, y, x + 1, y - 4), fill=(146, 172, 88, 255)); d.point((x, y - 5), fill=((250, 240, 240, 255), (240, 206, 90, 255))[x % 2])
    t.camada(frente)
    return t.im


def elfo():
    t = Tela(ceu('5C9A6A', 'BCD88C', 'FBF0B4'), 5)
    t.brilho(150, 60, 70, 'F8E898', .5)

    def tronco(d, x, l, cor):
        c = rgb(cor); f = lambda v: tuple(int(min(255, q)) for q in v) + (255,)
        d.polygon([(x - l, 0), (x + l, 0), (x + l * .8, 116), (x + l * 1.9, 150), (x - l * 1.9, 150), (x - l * .8, 116)], fill=f(c))
        d.polygon([(x + l * .3, 0), (x + l, 0), (x + l * .8, 116), (x + l * 1.9, 150), (x + l * .7, 150), (x + l * .2, 116)], fill=f(c * .72))
        for k in range(int(l * 2.2)):
            q = x + t.rnd.uniform(-.8, .8) * l; y = t.rnd.uniform(0, 110); d.line((q, y, q + t.rnd.normal(0, 1), y + t.rnd.uniform(8, 26)), fill=f(c * t.rnd.choice((.6, 1.25))))
    t.camada(lambda d: [tronco(d, x, 5, 'A2B888') for x in (52, 88, 118, 164, 196)]); t.nevoa(100, 46, 'E8F0B0', .5)

    def casa(d):                                                             # casa na arvore, com ponte e lanternas
        d.rectangle((150, 62, 192, 88), fill=(150, 112, 70, 255)); d.line((150, 62, 150, 88), fill=(196, 156, 104, 255)); d.polygon([(142, 64), (171, 36), (200, 64)], fill=(72, 116, 82, 255)); d.line((142, 64, 171, 36), fill=(126, 172, 118, 255), width=2)
        d.rectangle((164, 70, 176, 88), fill=(255, 226, 140, 255)); d.rectangle((138, 88, 206, 92), fill=(112, 80, 48, 255))
        pts = [(60 + k * 8, 92 + int(9 * np.sin(np.pi * k / 10))) for k in range(11)]
        d.line(pts, fill=(112, 80, 48, 255), width=3); d.line([(a, b - 10) for a, b in pts], fill=(150, 116, 74, 255)); [d.line((a, b - 10, a, b), fill=(150, 116, 74, 255)) for a, b in pts]
    t.camada(casa); t.brilho(170, 78, 16, 'C89030', .4)
    t.camada(lambda d: [tronco(d, *q) for q in ((26, 19, '8A6E4C'), (232, 23, '7E6444'))])

    def copa(d):
        for _ in range(230):
            x = t.rnd.uniform(-8, CW + 8); y = abs(t.rnd.normal(0, 1)) * (17 + 15 * abs(x - 128) / 128); r = t.rnd.uniform(3, 9)
            g = t.rnd.choice(('2F6B3C', '4A8C48', '78B254', 'A8CE62')); d.ellipse((x - r * 1.3, y - r * .8, x + r * 1.3, y + r * .8), fill=tuple(rgb(g).astype(int)) + (255,))
        for x, y in ((62, 50), (108, 40), (206, 48)):
            d.line((x, 16, x, y), fill=(70, 88, 50, 255)); d.rectangle((x - 3, y, x + 3, y + 7), fill=(196, 160, 82, 255)); d.rectangle((x - 1, y + 2, x + 1, y + 5), fill=(255, 250, 200, 255))
    t.camada(copa)
    t.camada(lambda d: [d.polygon([(x, 0), (x + l, 0), (x + l - 66, CH), (x - 90, CH)], fill=(255, 250, 190, 255)) for x, l in ((120, 14), (168, 24), (224, 12))], 46)
    t.chao(142, '86A850', '2E4A26')

    def frente(d):
        for _ in range(70):
            x, y = int(t.rnd.integers(0, CW)), int(t.rnd.integers(146, CH)); d.line((x, y, x + int(t.rnd.integers(-1, 2)), y - 4), fill=(154, 190, 92, 255))
            if x % 5 == 0:
                c = ((236, 226, 250, 255), (198, 140, 226, 255), (250, 226, 120, 255))[x % 3]; d.rectangle((x - 1, y - 6, x + 1, y - 4), fill=c)
        for _ in range(26):
            x, y = int(t.rnd.integers(0, CW)), int(t.rnd.integers(30, 140)); d.rectangle((x, y, x + 1, y), fill=(255, 250, 190, 255))
    t.camada(frente)
    return t.im


def orc():
    t = Tela(ceu('5A2A4A', 'D86A34', 'F8C868'), 6)
    t.brilho(150, 92, 52, 'F8D070', .75); t.camada(lambda d: d.ellipse((126, 66, 174, 114), fill=(255, 226, 140, 255)))
    t.camada(lambda d: [d.rectangle((x, y, x + l, y + 1), fill=(236, 130, 84, 170)) for x, y, l in ((8, 30, 70), (40, 36, 60), (170, 24, 66), (190, 44, 58), (90, 52, 50))])

    def mesa(d, x, base, alt, larg, cor):
        """Planalto das badlands, com camadas de barro."""
        c = rgb(cor)
        for y in range(base - alt, base):
            u = (y - base + alt) / alt
            meia = larg * (0.62 + 0.38 * u ** 1.6) + 1.5 * np.sin(y * .7)
            faixa = (1.0, 1.18, .86, 1.0, .74)[(y - base + alt) // 5 % 5]
            d.line((x - meia, y, x + meia, y), fill=tuple(int(min(255, v)) for v in c * faixa) + (255,))
            d.line((x + meia * .35, y, x + meia, y), fill=tuple(int(min(255, v)) for v in c * faixa * .72) + (255,))
    t.camada(lambda d: [mesa(d, *q, 'B0583A') for q in ((36, 126, 48, 40), (214, 126, 58, 34), (110, 126, 24, 30))]); t.nevoa(116, 16, 'F0A860', .5)
    t.camada(lambda d: [mesa(d, *q, '7A3428') for q in ((-4, 138, 70, 34), (258, 138, 52, 30))])

    def acacia(d, x, base, alt, s):
        cor = (44, 26, 24, 255)
        d.line([(x, base), (x + 3 * s, base - alt * .5), (x - 5 * s, base - alt)], fill=cor, width=max(2, int(3 * s)))
        d.line([(x + 3 * s, base - alt * .5), (x + 13 * s, base - alt * .85)], fill=cor, width=2)
        d.ellipse((x - 26 * s, base - alt - 6 * s, x + 14 * s, base - alt + 4 * s), fill=cor); d.ellipse((x + 2 * s, base - alt * .85 - 5 * s, x + 28 * s, base - alt * .85 + 3 * s), fill=cor)
    t.camada(lambda d: (acacia(d, 92, 138, 50, .8), acacia(d, 204, 140, 62, 1)))

    def tenda(d, x, base, s, pano):
        p = rgb(pano); f = lambda v: tuple(int(min(255, q)) for q in v) + (255,)
        d.polygon([(x - 30 * s, base), (x - 26 * s, base - 14 * s), (x, base - 46 * s), (x + 26 * s, base - 14 * s), (x + 30 * s, base)], fill=f(p))
        d.polygon([(x + 6 * s, base), (x, base - 46 * s), (x + 26 * s, base - 14 * s), (x + 30 * s, base)], fill=f(p * .66))
        for k in (-20, -8, 8, 20):
            d.line((x + k * s * 1.2, base, x, base - 46 * s), fill=f(p * .5))
        d.line([(x - 27 * s, base - 13 * s), (x, base - 11 * s), (x + 27 * s, base - 13 * s)], fill=(160, 44, 34, 255), width=max(1, int(3 * s)))
        d.polygon([(x - 8 * s, base), (x, base - 22 * s), (x + 8 * s, base)], fill=(255, 176, 70, 255)); d.polygon([(x - 4 * s, base), (x, base - 14 * s), (x + 4 * s, base)], fill=(255, 226, 132, 255))
        for dx in (-7, 7):
            d.line((x + dx * .3 * s, base - 40 * s, x - dx * s, base - 56 * s), fill=(58, 38, 28, 255), width=max(1, int(2 * s)))
        for dx in (-1, 1):
            d.line([(x + dx * 9 * s, base), (x + dx * 13 * s, base - 12 * s), (x + dx * 9 * s, base - 22 * s)], fill=(232, 222, 190, 255), width=max(1, int(3 * s)))
    t.camada(lambda d: (tenda(d, 38, 144, 1.05, '8A5A36'), tenda(d, 222, 146, .95, '7A4A30')))
    t.brilho(38, 134, 28, 'C86A20', .5); t.brilho(222, 136, 26, 'C86A20', .45)
    t.chao(142, 'A8683A', '3E2218')

    def frente(d):
        for x, y in ((74, 156), (184, 158)):                                 # fogueiras
            d.line((x - 7, y + 2, x + 7, y - 2), fill=(52, 32, 22, 255), width=3); d.line((x - 7, y - 2, x + 7, y + 2), fill=(70, 44, 28, 255), width=3)
            d.polygon([(x - 6, y - 2), (x - 2, y - 14), (x, y - 8), (x + 3, y - 18), (x + 6, y - 2)], fill=(255, 140, 40, 255)); d.polygon([(x - 3, y - 2), (x + 1, y - 11), (x + 3, y - 2)], fill=(255, 226, 120, 255))
        for x, y in ((12, 162), (110, 166), (150, 168), (244, 164)):         # ossos
            d.arc((x - 8, y - 10, x + 8, y + 8), 180, 330, fill=(232, 224, 196, 255), width=2); d.arc((x - 3, y - 8, x + 11, y + 8), 190, 320, fill=(204, 194, 160, 255), width=2)
        for _ in range(60):
            x, y = int(t.rnd.integers(0, CW)), int(t.rnd.integers(147, CH)); d.line((x, y, x + int(t.rnd.integers(-2, 3)), y - 4), fill=((206, 160, 76, 255), (150, 104, 48, 255))[x % 2])
    t.camada(frente)
    t.brilho(74, 148, 26, 'D86A1C', .5); t.brilho(184, 150, 26, 'D86A1C', .5)
    return t.im


def morto():
    """Cemiterio ao luar, com a cripta aberta e almas saindo dela."""
    t = Tela(ceu('0E1A2A', '1E4048', '5A8A86'), 7)
    t.brilho(66, 40, 60, 'A8E0D8', .55); t.camada(lambda d: d.ellipse((44, 18, 88, 62), fill=(226, 240, 224, 255)))
    t.camada(lambda d: [d.ellipse(q, fill=(196, 214, 202, 255)) for q in ((54, 28, 64, 37), (70, 40, 80, 49), (60, 47, 66, 52))])
    t.camada(lambda d: [d.rectangle((x, y, x + l, y + 1), fill=(120, 160, 160, 130)) for x, y, l in ((20, 46, 70), (60, 58, 60), (150, 28, 76), (180, 44, 60))])

    def colina(d, base, cor, fase, alt):
        d.polygon([(0, CH)] + [(x, base - alt * (.5 + .5 * np.sin(x / 46 + fase)) - 3 * np.sin(x / 11 + fase)) for x in range(0, CW + 4, 4)] + [(CW, CH)], fill=cor)
    t.camada(lambda d: colina(d, 126, (28, 52, 58, 255), 1.0, 22)); t.nevoa(118, 14, '78B0A8', .45)

    def seca(d, x, y, ang, comp, l):
        """Arvore sem folhas."""
        if comp < 6:
            return
        x2, y2 = x + np.cos(ang) * comp, y - np.sin(ang) * comp
        d.line((x, y, x2, y2), fill=(16, 24, 28, 255), width=max(1, int(l)))
        for g in (.32 + .3 * t.rnd.random(), -.32 - .3 * t.rnd.random()):
            seca(d, x2, y2, ang + g, comp * (.62 + .14 * t.rnd.random()), l * .62)
    t.camada(lambda d: (seca(d, 18, 146, 1.45, 34, 7), seca(d, 236, 148, 1.72, 38, 8), seca(d, 100, 134, 1.6, 18, 3)))

    def cripta(d):
        x, b = 172, 146
        for y in range(b - 52, b):                                           # paredes de pedra
            for k, xx in enumerate(range(x - 40, x + 40, 10)):
                o = 5 if (y - b) // 6 % 2 else 0
                v = 74 + 9 * ((xx * 7 + (y - b) // 6 * 13) % 5) - (24 if xx > x + 8 else 0)
                d.line((xx + o, y, min(x + 39, xx + o + 8), y), fill=(v - 8, v + 4, v + 6, 255) if (y - b) % 6 else (30, 40, 44, 255))
        d.polygon([(x - 48, b - 52), (x, b - 88), (x + 48, b - 52)], fill=(44, 58, 64, 255)); d.polygon([(x, b - 88), (x + 48, b - 52), (x + 12, b - 52)], fill=(30, 42, 48, 255))
        d.line([(x - 48, b - 52), (x, b - 88), (x + 48, b - 52)], fill=(120, 142, 142, 255), width=2)
        for xx in (x - 38, x - 20, x + 14, x + 32):                          # colunas
            d.rectangle((xx, b - 50, xx + 6, b), fill=(112, 128, 126, 255)); d.rectangle((xx + 4, b - 50, xx + 6, b), fill=(66, 80, 82, 255)); d.rectangle((xx - 2, b - 52, xx + 8, b - 48), fill=(136, 152, 148, 255))
        d.rectangle((x - 11, b - 34, x + 11, b), fill=(8, 26, 30, 255)); d.pieslice((x - 11, b - 45, x + 11, b - 23), 180, 360, fill=(8, 26, 30, 255))
        for k, c in enumerate(((20, 92, 100), (40, 150, 156), (120, 226, 222))):
            d.polygon([(x - 9 + 3 * k, b), (x - 4 + k, b - 26 + 7 * k), (x + 2, b - 14 + 3 * k), (x + 6 - k, b - 30 + 8 * k), (x + 9 - 3 * k, b)], fill=c + (255,))
        d.ellipse((x - 7, b - 74, x + 7, b - 61), fill=(206, 212, 196, 255)); d.rectangle((x - 4, b - 63, x + 4, b - 58), fill=(206, 212, 196, 255))   # caveira no frontao
        d.rectangle((x - 4, b - 69, x - 2, b - 66), fill=(20, 40, 44, 255)); d.rectangle((x + 2, b - 69, x + 4, b - 66), fill=(20, 40, 44, 255)); d.line((x, b - 63, x, b - 59), fill=(90, 100, 96, 255))
    t.camada(cripta); t.brilho(172, 128, 34, '38C8C8', .7)
    t.chao(142, '4A5E48', '16221E')

    def lapide(d, x, y, s, tipo):
        c, l, e = (104, 118, 116, 255), (150, 164, 158, 255), (58, 70, 72, 255)
        if tipo == 0:
            d.rectangle((x - 8 * s, y - 16 * s, x + 8 * s, y), fill=c); d.pieslice((x - 8 * s, y - 24 * s, x + 8 * s, y - 8 * s), 180, 360, fill=c)
            d.arc((x - 8 * s, y - 24 * s, x + 8 * s, y - 8 * s), 180, 300, fill=l); d.rectangle((x + 5 * s, y - 16 * s, x + 8 * s, y), fill=e)
            for k in (12, 8, 5):
                d.line((x - 5 * s, y - k * s, x + 3 * s, y - k * s), fill=e)
        else:
            d.rectangle((x - 2.5 * s, y - 26 * s, x + 2.5 * s, y), fill=c); d.rectangle((x - 9 * s, y - 20 * s, x + 9 * s, y - 15 * s), fill=c)
            d.line((x - 2.5 * s, y - 26 * s, x - 2.5 * s, y), fill=l); d.line((x - 9 * s, y - 20 * s, x + 9 * s, y - 20 * s), fill=l)
        d.polygon([(x - 12 * s, y + 2), (x - 6 * s, y - 3 * s), (x + 7 * s, y - 2 * s), (x + 13 * s, y + 2)], fill=(44, 40, 34, 255))

    def frente(d):
        for x, y, s, k in ((46, 150, .8, 0), (78, 148, .7, 1), (112, 152, .75, 0), (222, 152, .8, 1), (22, 164, 1.15, 1), (238, 168, 1.15, 0), (66, 170, 1.1, 0)):
            lapide(d, x, y, s, k)
        for _ in range(70):
            x, y = int(t.rnd.integers(0, CW)), int(t.rnd.integers(148, CH)); d.line((x, y, x + int(t.rnd.integers(-2, 3)), y - 5), fill=((76, 104, 80, 255), (40, 60, 50, 255))[x % 2])
    t.camada(frente); t.nevoa(150, 12, '88C8BC', .40)
    for x, y, r in ((136, 92, 9), (208, 74, 7), (104, 70, 6), (190, 34, 6)):    # almas soltas
        t.brilho(x, y, r * 2, '58D8D8', .7)
        t.camada(lambda d, x=x, y=y, r=r: (d.ellipse((x - r * .5, y - r * .5, x + r * .5, y + r * .5), fill=(214, 255, 250, 255)), d.polygon([(x - r * .45, y), (x + r * .45, y), (x + r * .3, y + r * 1.1), (x - r * .2, y + r * 2)], fill=(140, 232, 228, 255))), 190)
    return t.im


def exilado():
    """Noite de aurora na neve, com a nave de cristal cravada ao fundo."""
    t = Tela(ceu('0C1236', '2A2A6A', '7A6AB8'), 8)

    def estrelas(d):
        for _ in range(90):
            x, y = int(t.rnd.integers(0, CW)), int(t.rnd.integers(0, 90)); v = int(t.rnd.integers(120, 255)); d.point((x, y), fill=(v, v, 255, 255))
    t.camada(estrelas)
    for fase, y0, cor, amp in ((0.0, 34, (90, 240, 190), 12), (1.7, 52, (190, 110, 250), 9)):      # aurora em cortinas
        def cortina(d, fase=fase, y0=y0, cor=cor, amp=amp):
            for x in range(CW):
                y = y0 + amp * np.sin(x / 34 + fase) + 4 * np.sin(x / 11 + fase)
                comp = 20 + 9 * np.sin(x / 7.3 + fase * 2)
                for k in range(int(comp)):
                    d.point((x, y - k), fill=cor + (int(120 * (1 - k / comp)),))
        t.camada(cortina)

    def pico(d, x, base, alt, larg):
        d.polygon([(x - larg, base), (x - larg * .3, base - alt * .7), (x, base - alt), (x + larg * .4, base - alt * .6), (x + larg, base)], fill=(62, 66, 122, 255))
        d.polygon([(x, base - alt), (x + larg * .4, base - alt * .6), (x + larg, base), (x + larg * .1, base)], fill=(44, 46, 96, 255))
        d.polygon([(x - larg * .3, base - alt * .7), (x, base - alt), (x + larg * .4, base - alt * .6), (x + larg * .1, base - alt * .66), (x - larg * .08, base - alt * .56)], fill=(206, 214, 246, 255))
    t.camada(lambda d: [pico(d, *q) for q in ((24, 134, 64, 58), (232, 134, 74, 60), (96, 134, 40, 46))]); t.nevoa(124, 13, 'A8A0E0', .45)
    t.brilho(160, 104, 58, '9A4CE8', .65)

    def lasca(d, x, y, ang, comp, l, claro, escuro):
        """Cristal comprido com duas faces."""
        c, s = np.cos(ang), -np.sin(ang); px, py = -s, c
        p = lambda a, b: (x + c * a + px * b, y + s * a + py * b)
        d.polygon([p(0, -l), p(comp * .72, -l), p(comp, 0), p(comp * .72, l), p(0, l)], fill=claro)
        d.polygon([p(0, l * .1), p(comp * .74, l * .1), p(comp, 0), p(comp * .72, l), p(0, l)], fill=escuro)
        d.line([p(0, -l), p(comp * .72, -l), p(comp, 0)], fill=(250, 222, 255, 255)); d.line([p(0, l * .1), p(comp * .74, l * .1), p(comp, 0)], fill=(240, 200, 255, 255))

    def nave(d):
        r = ((206, 136, 255, 255), (118, 56, 190, 255)); q = ((236, 230, 246, 255), (164, 150, 196, 255))
        lasca(d, 156, 128, 1.75, 84, 8, *r); lasca(d, 178, 128, 1.15, 66, 7, *r); lasca(d, 134, 130, 2.25, 52, 6, *r)
        d.polygon([(92, 146), (104, 118), (140, 104), (186, 108), (220, 128), (236, 148)], fill=q[0])                    # casco facetado
        d.polygon([(92, 146), (112, 132), (190, 130), (236, 148)], fill=q[1]); d.polygon([(186, 108), (220, 128), (236, 148), (190, 130)], fill=(136, 120, 176, 255))
        d.line([(104, 118), (112, 132), (190, 130), (186, 108)], fill=(250, 246, 255, 255)); d.line([(140, 104), (146, 131)], fill=(190, 178, 214, 255))
        for x in range(118, 186, 11):
            d.polygon([(x, 124), (x + 3, 119), (x + 7, 119), (x + 5, 125)], fill=(232, 130, 255, 255)); d.point((x + 3, 121), fill=(255, 240, 255, 255))
        d.line([(100, 126), (112, 138), (190, 136), (228, 142)], fill=(236, 190, 84, 255), width=1)
        d.polygon([(92, 146), (100, 126), (108, 138), (110, 147)], fill=(40, 22, 66, 255)); d.polygon([(97, 146), (102, 134), (107, 146)], fill=(255, 210, 130, 255))   # rasgo da popa, aceso
    t.camada(nave); t.brilho(102, 140, 16, 'FFB050', .5)
    t.chao(142, 'D8E0F8', '6A74B0')

    def frente(d):
        for x, y, a, c, l in ((30, 168, 1.3, 34, 5), (42, 170, 1.9, 22, 4), (238, 170, 1.8, 38, 6), (222, 170, 1.2, 22, 4), (126, 164, 1.7, 14, 3)):
            lasca(d, x, y, a, c, l, (196, 128, 250, 255), (110, 54, 180, 255))
        for x, y, l in ((36, 171, 17), (232, 172, 20), (126, 165, 8), (82, 160, 11), (176, 162, 12)):
            d.ellipse((x - l, y - 3, x + l, y + 5), fill=(232, 238, 255, 255))
        for _ in range(110):
            x, y = int(t.rnd.integers(0, CW)), int(t.rnd.integers(0, CH)); d.point((x, y), fill=(255, 255, 255, 220))
    t.camada(frente); t.brilho(34, 150, 20, '9A4CE8', .45); t.brilho(236, 150, 22, '9A4CE8', .45)
    return t.im


def pudge():
    """Matadouro atras do primeiro portao: tijolo escuro, ganchos pendurados e nevoa verde."""
    t = Tela(ceu('120808', '2E1210', '4A2018'), 9)

    def parede(d):
        for j, y in enumerate(range(0, 146, 10)):
            for x in range(-12 + (j % 2) * 12, CW, 24):
                v = int(t.rnd.integers(-7, 8)); d.rectangle((x, y, x + 22, y + 8), fill=(58 + v, 26 + v // 2, 26 + v // 2, 255)); d.line((x, y, x + 22, y), fill=(84 + v, 40, 36, 255))
        for k in range(9):                                                 # arco do portao, com o clarao atras
            a0, a1 = np.pi * k / 9, np.pi * (k + .88) / 9
            p = lambda a, r: (128 + r * np.cos(a), 84 - r * np.sin(a))
            d.polygon([p(a0, 50), p(a1, 50), p(a1, 66), p(a0, 66)], fill=(116, 50, 40, 255), outline=(40, 14, 14, 255))
        for x in (62, 178):
            for y in range(84, 146, 13):
                d.rectangle((x, y, x + 16, y + 11), fill=(108, 46, 38, 255), outline=(40, 14, 14, 255)); d.line((x + 1, y + 1, x + 15, y + 1), fill=(160, 78, 60, 255))
        d.pieslice((78, 34, 178, 134), 180, 360, fill=(24, 34, 12, 255)); d.rectangle((78, 84, 178, 146), fill=(24, 34, 12, 255))
    t.camada(parede); t.brilho(128, 104, 46, '5E9A28', .85)

    def gancho(d, x, y, s, cor, luz):
        for k in range(0, int(y), int(7 * s)):
            d.ellipse((x - 2 * s, k, x + 2 * s, k + 8 * s), outline=cor, width=max(1, int(s)))
        d.line((x, y, x, y + 12 * s), fill=cor, width=int(3 * s)); d.arc((x - 13 * s, y + 4 * s, x + 1.5 * s, y + 21 * s), 0, 190, fill=cor, width=int(3 * s))
        d.polygon([(x - 13.5 * s, y + 13 * s), (x - 9.5 * s, y + 13 * s), (x - 11 * s, y + 5 * s)], fill=luz); d.line((x - s, y, x - s, y + 12 * s), fill=luz)
    t.camada(lambda d: [gancho(d, *q, (54, 40, 38, 255), (96, 76, 68, 255)) for q in ((104, 40, .8), (150, 52, .8), (128, 26, .7))])
    t.nevoa(118, 20, '6A9A30', .55)
    t.camada(lambda d: [gancho(d, *q, (92, 76, 72, 255), (196, 176, 160, 255)) for q in ((30, 62, 1.5), (226, 44, 1.6), (52, 24, 1.1), (204, 88, 1.0))])
    for x in (10, 246):
        t.brilho(x, 60, 34, 'E05A20', .7)
    t.chao(142, '5A3028', '1C0C0C')

    def frente(d):
        for x, y, s in ((38, 162, 1.0), (214, 160, 1.1), (92, 166, .7), (170, 168, .7)):       # ossos
            d.line((x - 10 * s, y + 3, x + 10 * s, y - 3), fill=(206, 192, 156, 255), width=3)
            for q in (-1, 1):
                d.ellipse((x + q * 10 * s - 3, y - q * 3 - 4, x + q * 10 * s + 2, y - q * 3 + 1), fill=(232, 220, 186, 255)); d.ellipse((x + q * 10 * s - 2, y - q * 3 - 1, x + q * 10 * s + 3, y - q * 3 + 4), fill=(206, 192, 156, 255))
        for x, y, l in ((60, 158, 16), (190, 164, 20), (128, 160, 26)):                         # pocas verdes
            d.ellipse((x - l, y - 3, x + l, y + 4), fill=(70, 104, 34, 255)); d.ellipse((x - l * .7, y - 2, x + l * .5, y + 1), fill=(132, 178, 62, 255))
        for _ in range(46):
            x, y = int(t.rnd.integers(0, CW)), int(t.rnd.integers(60, CH)); d.rectangle((x, y, x + x % 2, y + x % 2), fill=((168, 214, 84, 200), (110, 156, 50, 200))[y % 2])
    t.camada(frente); t.nevoa(158, 14, '6A9A30', .35)
    return t.im


def axe():
    """Campo de batalha ao por do sol: portao de tijolo, estandartes rasgados e machados cravados na areia."""
    t = Tela(ceu('3A0C10', 'A8341C', 'F0A048'), 12)
    t.brilho(128, 96, 80, 'FFD070', .9)
    t.camada(lambda d: d.ellipse((98, 58, 158, 118), fill=(255, 226, 150, 255)))

    def nuvens(d):
        for _ in range(16):
            x, y, l = int(t.rnd.integers(-20, CW)), int(t.rnd.integers(6, 80)), int(t.rnd.integers(24, 80))
            d.polygon([(x, y), (x + l * .3, y - 3), (x + l, y), (x + l * .6, y + 2)], fill=((110, 26, 24, 150), (238, 130, 60, 130))[y % 2])
    t.camada(nuvens)

    def mesas(d):
        for x, y, l, c in ((-20, 92, 70, (112, 40, 30, 255)), (196, 86, 90, (104, 36, 30, 255)), (52, 108, 34, (138, 54, 34, 255))):
            d.polygon([(x - 8, 140), (x, y), (x + l, y), (x + l + 10, 140)], fill=c); d.line((x, y, x + l, y), fill=(230, 124, 66, 255))
            for k in range(3):
                d.line((x - k * 2, y + 9 + k * 11, x + l + k * 2, y + 9 + k * 11), fill=(76, 24, 24, 255))
    t.camada(mesas); t.nevoa(126, 16, 'F0A050', .5)

    def portao(d):
        for x in (74, 158):                                                 # torres de tijolo
            d.rectangle((x, 66, x + 24, 146), fill=(120, 56, 42, 255))
            for j, y in enumerate(range(66, 146, 6)):
                d.line((x, y, x + 24, y), fill=(74, 30, 26, 255))
                for k in range(x + (j % 2) * 5, x + 24, 10):
                    d.line((k, y, k, y + 6), fill=(74, 30, 26, 255))
            for k in range(3):
                d.rectangle((x - 1 + k * 10, 58, x + 4 + k * 10, 66), fill=(132, 62, 46, 255))
            d.line((x, 66, x, 146), fill=(232, 140, 80, 255)); d.rectangle((x + 19, 66, x + 24, 146), fill=(84, 36, 32, 255))
        d.rectangle((98, 74, 158, 86), fill=(168, 172, 180, 255)); d.line((98, 74, 158, 74), fill=(236, 238, 242, 255)); d.line((98, 86, 158, 86), fill=(92, 96, 108, 255))
        for x in range(101, 158, 8):                                        # grade
            d.line((x, 87, x, 146), fill=(52, 38, 40, 255), width=2)
        for y in (100, 118, 134):
            d.line((98, y, 158, y), fill=(52, 38, 40, 255), width=2)
    t.camada(portao)

    def estandarte(d, x, base, alt, s):
        d.line((x, base, x, base - alt), fill=(50, 28, 20, 255), width=max(2, int(3 * s))); d.polygon([(x - 3 * s, base - alt), (x, base - alt - 9 * s), (x + 3 * s, base - alt)], fill=(208, 210, 216, 255))
        q = 24 * s; y = base - alt + 5
        d.polygon([(x, y), (x + q, y + 3), (x + q * .9, y + 38 * s), (x + q * .66, y + 30 * s), (x + q * .5, y + 44 * s), (x + q * .25, y + 33 * s), (x, y + 40 * s)], fill=(150, 26, 26, 255))
        d.polygon([(x, y), (x + q * .3, y + 1), (x + q * .3, y + 33 * s), (x, y + 40 * s)], fill=(196, 48, 38, 255))
        d.ellipse((x + 6 * s, y + 9 * s, x + 19 * s, y + 22 * s), fill=(28, 14, 16, 255)); d.polygon([(x + 8 * s, y + 21 * s), (x + 17 * s, y + 21 * s), (x + 12.5 * s, y + 29 * s)], fill=(28, 14, 16, 255))
    t.camada(lambda d: [estandarte(d, *q) for q in ((60, 146, 66, .7), (190, 146, 70, .7))])
    t.chao(142, 'C8743C', '5A2418')

    def cravado(d, x, y, s, inc):
        """Machado fincado no chao, cabo para cima."""
        c, k = np.cos(inc), np.sin(inc); p = lambda a, b: (x + (a * c + b * k) * s, y + (a * k - b * c) * s)
        d.line([p(0, 4), p(0, 46)], fill=(66, 38, 24, 255), width=max(2, int(3 * s))); d.line([p(-1, 8), p(-1, 46)], fill=(134, 84, 50, 255))
        d.polygon([p(-3, 2), p(3, 2), p(3, 12), p(-3, 12)], fill=(190, 142, 52, 255))
        d.polygon([p(-3, 3), p(-12, -3), p(-17, 2), p(-18, 9), p(-14, 16), p(-3, 11)], fill=(108, 116, 130, 255)); d.line([p(-12, -3), p(-17, 2), p(-18, 9), p(-14, 16)], fill=(238, 242, 246, 255), width=2)
        d.ellipse((x - 13 * s, y - 3, x + 11 * s, y + 4), fill=(104, 50, 30, 255))

    def frente(d):
        estandarte(d, 18, 170, 104, 1.25); estandarte(d, 224, 170, 112, 1.2)
        cravado(d, 60, 164, .9, .22); cravado(d, 206, 160, .8, -.25); cravado(d, 96, 156, .55, -.12)
        for x, y in ((128, 164), (164, 168)):                               # elmos caidos
            d.pieslice((x - 9, y - 9, x + 9, y + 9), 180, 360, fill=(96, 102, 116, 255)); d.line((x - 9, y, x + 9, y), fill=(196, 204, 214, 255), width=2); d.line((x, y - 9, x, y), fill=(178, 40, 36, 255), width=2)
        for _ in range(80):
            x, y = int(t.rnd.integers(0, CW)), int(t.rnd.integers(50, CH)); d.rectangle((x, y, x + x % 2, y), fill=((255, 196, 96, 210), (246, 120, 50, 210))[y % 2])
    t.camada(frente); t.nevoa(160, 12, 'E89048', .35)
    return t.im


def lich():
    """Trono de gelo numa caverna: picos azuis, runas acesas, neve caindo e uma fenda com luz atras."""
    t = Tela(ceu('060A22', '142A5C', '3C78B0'), 21)
    t.brilho(128, 70, 84, '6CD8FF', .75)

    def lanca(d, x, base, alt, l, c0, c1, c2):
        d.polygon([(x - l, base), (x - l * .5, base - alt * .7), (x, base - alt), (x, base)], fill=c0)
        d.polygon([(x, base), (x, base - alt), (x + l * .6, base - alt * .62), (x + l, base)], fill=c1)
        d.line([(x - l * .5, base - alt * .7), (x, base - alt)], fill=c2); d.line([(x, base - alt), (x, base)], fill=c2)

    def fundo(d):
        for x, a, l in ((6, 128, 24), (40, 92, 18), (66, 112, 15), (252, 134, 26), (214, 98, 18), (190, 116, 15)):
            lanca(d, x, 146, a, l, (40, 78, 132, 255), (24, 48, 94, 255), (120, 190, 226, 255))
        for x, a, l in ((22, 60, 9), (84, 34, 7), (150, 28, 7), (176, 46, 8), (234, 54, 10), (52, 26, 6)):      # estalactites
            d.polygon([(x - l, 0), (x + l, 0), (x, a)], fill=(28, 56, 104, 255)); d.line((x - l, 0, x, a), fill=(110, 178, 218, 255))
    t.camada(fundo); t.nevoa(128, 18, '6AB4E0', .5)

    def trono(d):
        for q in (-1, 1):
            for k, (dx, a) in enumerate(((20, 92), (30, 74), (40, 54))):
                lanca(d, 128 + q * dx, 146, a, 9 - k, (112, 184, 220, 255), (62, 116, 170, 255), (226, 248, 255, 255))
        d.polygon([(104, 146), (108, 52), (128, 34), (148, 52), (152, 146)], fill=(52, 100, 156, 255)); d.line([(104, 146), (108, 52), (128, 34), (148, 52), (152, 146)], fill=(190, 234, 250, 255), width=2)
        d.polygon([(112, 140), (115, 58), (128, 46), (141, 58), (144, 140)], fill=(26, 48, 98, 255))
        for y in (62, 80, 98):
            d.polygon([(128, y), (133, y + 6), (128, y + 12), (123, y + 6)], outline=(130, 236, 255, 255)); d.point((128, y + 6), fill=(255, 255, 255, 255))
    t.camada(trono); t.brilho(128, 80, 40, '7CE8FF', .5)
    t.chao(142, 'A8D8EE', '2C5890')

    def frente(d):
        for x, y, a, l in ((14, 172, 46, 12), (36, 172, 26, 8), (242, 172, 52, 13), (218, 172, 28, 8), (62, 170, 14, 5), (196, 170, 16, 5)):
            lanca(d, x, y, a, l, (176, 226, 244, 255), (88, 150, 200, 255), (250, 255, 255, 255))
        for x0, y0 in ((90, 156), (150, 162), (128, 151)):                    # rachaduras acesas no gelo
            x, y = x0, y0
            for _ in range(7):
                nx, ny = x + int(t.rnd.integers(-9, 12)), y + int(t.rnd.integers(-3, 4)); d.line((x, y, nx, ny), fill=(214, 250, 255, 255)); x, y = nx, ny
        for _ in range(130):
            x, y = int(t.rnd.integers(0, CW)), int(t.rnd.integers(0, CH)); d.rectangle((x, y, x + x % 2, y + x % 2), fill=(236, 250, 255, 210))
    t.camada(frente); t.brilho(128, 156, 34, '7CE8FF', .4)
    return t.im


def mirana():
    """Templo da lua: lua enorme, estrelas cadentes, colunas de marmore e bosque prateado."""
    t = Tela(ceu('0A0C2C', '20285E', '6A6CB0'), 22)

    def estrelas(d):
        for _ in range(130):
            x, y, v = int(t.rnd.integers(0, CW)), int(t.rnd.integers(0, 120)), int(t.rnd.integers(130, 256)); d.point((x, y), fill=(v, v, 255, 255))
        for x, y in ((24, 26), (228, 20), (204, 60), (46, 66)):
            d.line((x - 3, y, x + 3, y), fill=(236, 240, 255, 255)); d.line((x, y - 3, x, y + 3), fill=(236, 240, 255, 255))
    t.camada(estrelas); t.brilho(128, 66, 92, 'AFC4FF', .8)

    def lua(d):
        d.ellipse((74, 10, 182, 118), fill=(226, 232, 250, 255)); d.ellipse((80, 14, 180, 114), fill=(240, 244, 255, 255))
        for x, y, r in ((104, 44, 11), (140, 32, 7), (152, 70, 13), (116, 84, 9), (94, 70, 5), (134, 58, 5)):
            d.ellipse((x - r, y - r, x + r, y + r), fill=(204, 212, 238, 255)); d.arc((x - r, y - r, x + r, y + r), 20, 200, fill=(250, 252, 255, 255))
    t.camada(lua)

    def cadentes(d):
        for x, y, c in ((38, 18, 34), (212, 8, 42), (232, 74, 26), (20, 78, 24)):
            for k in range(c):
                d.point((x + k, y + k * .55), fill=(210, 230, 255, int(230 * k / c)))
            d.ellipse((x + c - 1, y + c * .55 - 1, x + c + 2, y + c * .55 + 2), fill=(255, 255, 255, 255))
    t.camada(cadentes)

    def bosque(d):
        for x in range(-6, CW + 10, 11):
            a = int(t.rnd.integers(26, 54)); c = int(t.rnd.integers(-8, 9))
            for k in range(4):
                y = 140 - a + k * a * .22; l = 4 + k * 3; d.polygon([(x - l, y + a * .34), (x, y), (x + l, y + a * .34)], fill=(52 + c, 64 + c, 118 + c, 255)); d.line((x - l, y + a * .34, x, y), fill=(120 + c, 138 + c, 194 + c, 255))
    t.camada(bosque); t.nevoa(130, 14, 'A8B4EE', .5)

    def coluna(d, x, topo, l, quebrada=False):
        d.rectangle((x - l, topo, x + l, 150), fill=(206, 212, 232, 255)); d.rectangle((x + l * .4, topo, x + l, 150), fill=(140, 148, 188, 255))
        for k in range(-l + 3, l, 4):
            d.line((x + k, topo, x + k, 150), fill=(162, 170, 206, 255))
        d.line((x - l, topo, x - l, 150), fill=(250, 252, 255, 255)); d.rectangle((x - l - 3, 144, x + l + 3, 151), fill=(184, 192, 220, 255)); d.line((x - l - 3, 144, x + l + 3, 144), fill=(250, 252, 255, 255))
        if quebrada:
            d.polygon([(x - l, topo), (x - l, topo - 7), (x - 2, topo - 2), (x + 3, topo - 9), (x + l, topo)], fill=(206, 212, 232, 255))
        else:
            d.rectangle((x - l - 3, topo - 6, x + l + 3, topo), fill=(222, 228, 244, 255)); d.rectangle((x - l - 3, topo - 1, x + l + 3, topo), fill=(214, 172, 84, 255))
    t.camada(lambda d: [coluna(d, 58, 60, 8), coluna(d, 198, 60, 8), coluna(d, 22, 40, 11), coluna(d, 234, 84, 11, True)])
    t.chao(144, '8E9CD0', '2E3870')

    def frente(d):
        d.ellipse((66, 146, 190, 170), outline=(236, 214, 150, 255), width=2); d.ellipse((78, 149, 178, 167), outline=(190, 202, 240, 255))
        d.arc((108, 152, 148, 164), 60, 300, fill=(255, 240, 190, 255), width=2)
        for _ in range(90):
            x, y = int(t.rnd.integers(0, CW)), int(t.rnd.integers(146, CH)); d.line((x, y, x + int(t.rnd.integers(-2, 3)), y - 4), fill=((168, 184, 232, 255), (86, 100, 164, 255))[x % 2])
        for _ in range(40):
            x, y = int(t.rnd.integers(0, CW)), int(t.rnd.integers(80, CH)); d.point((x, y), fill=(226, 240, 255, 255))
    t.camada(frente); t.brilho(128, 156, 48, 'AFC4FF', .4)
    return t.im


def lone_druid():
    """Clareira antiga: troncos gigantes, raios de sol, pedras com runas verdes e vaga-lumes."""
    t = Tela(ceu('0C2010', '2E5A24', '9AB848'), 23)
    t.brilho(140, 50, 90, 'F4F0A0', .8)

    def longe(d):
        for x in range(-4, CW, 15):
            l = int(t.rnd.integers(3, 7)); d.rectangle((x, 0, x + l, 146), fill=(66, 104, 52, 255)); d.line((x, 0, x, 146), fill=(112, 150, 74, 255))
    t.camada(longe); t.nevoa(104, 34, 'C8DC78', .5)

    def raios(d):
        for x, l in ((150, 18), (186, 12), (112, 14), (222, 16)):
            d.polygon([(x, 0), (x + l, 0), (x + l - 58, 150), (x - 76, 150)], fill=(250, 246, 170, 46))
    t.camada(raios)

    def tronco(d, x, l):
        d.polygon([(x - l, 0), (x + l, 0), (x + l * .9, 110), (x + l * 1.7, 150), (x - l * 1.7, 150), (x - l * .9, 110)], fill=(64, 42, 26, 255))
        d.polygon([(x + l * .3, 0), (x + l, 0), (x + l * .9, 110), (x + l * 1.7, 150), (x + l * .4, 150)], fill=(40, 26, 18, 255))
        for k in range(9):
            a, y = x - l + int(t.rnd.integers(1, 2 * l)), int(t.rnd.integers(0, 110)); d.line((a, y, a + int(t.rnd.integers(-2, 3)), y + int(t.rnd.integers(10, 34))), fill=((102, 70, 42, 255), (30, 18, 12, 255))[k % 2])
        for k in range(14):
            a, y = x - l + int(t.rnd.integers(0, 2 * l)), int(t.rnd.integers(20, 146)); d.ellipse((a - 4, y - 2, a + 4, y + 2), fill=((78, 128, 44, 255), (54, 96, 34, 255))[k % 2])
        d.line((x - l, 0, x - l * .9, 110), fill=(142, 106, 62, 255))
    t.camada(lambda d: [tronco(d, 20, 17), tronco(d, 240, 19), tronco(d, 76, 8), tronco(d, 192, 9)])

    def copa(d):
        for _ in range(150):
            x, y = int(t.rnd.integers(-6, CW + 6)), int(t.rnd.integers(-6, 26)); r = int(t.rnd.integers(4, 10)); d.ellipse((x - r, y - r * .7, x + r, y + r * .7), fill=((36, 74, 28, 255), (58, 108, 38, 255), (92, 146, 50, 255))[(x + y) % 3])
    t.camada(copa)
    t.chao(142, '5C8A34', '22381A')

    def menir(d, x, y, l, a):
        d.polygon([(x - l, y), (x - l * .9, y - a * .8), (x - l * .2, y - a), (x + l * .7, y - a * .86), (x + l, y)], fill=(122, 130, 116, 255))
        d.polygon([(x + l * .3, y), (x + l * .3, y - a * .92), (x + l * .7, y - a * .86), (x + l, y)], fill=(80, 88, 80, 255)); d.line([(x - l, y), (x - l * .9, y - a * .8), (x - l * .2, y - a)], fill=(188, 196, 170, 255))
        d.polygon([(x - l, y - a * .8), (x - l * .2, y - a - 2), (x + l * .7, y - a * .88), (x + l * .2, y - a * .76), (x - l * .4, y - a * .72)], fill=(84, 138, 46, 255))
        for k, s in enumerate(((-3, 0), (3, 0), (0, -4))):
            q = y - a * (.24 + .2 * k); d.line([(x - 4, q + s[0]), (x, q - 4), (x + 3, q + s[1])], fill=(130, 255, 160, 255), width=2)
        d.ellipse((x - l - 4, y - 3, x + l + 4, y + 4), fill=(56, 92, 32, 255))
    t.brilho(52, 130, 26, '4CF088', .55); t.brilho(210, 128, 26, '4CF088', .55)
    t.camada(lambda d: [menir(d, 104, 148, 7, 34), menir(d, 156, 148, 7, 30), menir(d, 48, 158, 12, 58), menir(d, 212, 158, 12, 62)])

    def frente(d):
        for _ in range(150):
            x, y = int(t.rnd.integers(0, CW)), int(t.rnd.integers(148, CH)); d.line((x, y, x + int(t.rnd.integers(-3, 4)), y - int(t.rnd.integers(4, 9))), fill=((124, 176, 62, 255), (62, 104, 36, 255), (38, 70, 26, 255))[x % 3])
        for x, y in ((86, 166), (92, 162), (178, 165), (24, 168)):                # cogumelos
            d.line((x, y, x, y - 5), fill=(232, 222, 196, 255), width=2); d.pieslice((x - 5, y - 10, x + 5, y), 180, 360, fill=(188, 52, 38, 255)); d.point((x - 2, y - 7), fill=(255, 244, 226, 255)); d.point((x + 2, y - 6), fill=(255, 244, 226, 255))
    t.camada(frente)
    for x, y in ((90, 96), (166, 84), (124, 120), (62, 74), (196, 104), (142, 60), (232, 134), (16, 122)):
        t.brilho(x, y, 7, 'E8FF80', .8); t.camada(lambda d, x=x, y=y: d.rectangle((x, y, x + 1, y + 1), fill=(255, 255, 200, 255)))
    return t.im


def jakiro():
    """A ilha principal do Fim partida ao meio: gelo na esquerda, fogo na direita, como as cabecas dele."""
    t = Tela(ceu('0B0716', '1D1230', '3A2450'), 66)
    t.camada(lambda d: [d.point((int(t.rnd.integers(0, CW)), int(t.rnd.integers(0, 120))), fill=(214, 196, 240, 255)) for _ in range(170)])
    t.nevoa(60, 26, '5A3A86', .5)
    t.brilho(30, 150, 96, '1E6FB8', .75); t.brilho(226, 150, 96, 'C8480E', .8)

    def torre(d, x, l, topo, fogo):
        claro, meio, escuro = ((120, 66, 58), (46, 26, 44), (22, 13, 28)) if fogo else ((88, 118, 170), (32, 34, 66), (17, 16, 36))
        d.rectangle((x - l, topo, x + l, 152), fill=meio + (255,)); d.rectangle((x + (l // 3 if not fogo else -l), topo, x + (l if not fogo else -l // 3), 152), fill=escuro + (255,))
        borda = x - l if not fogo else x + l
        d.line((borda, topo, borda, 152), fill=claro + (255,), width=2); d.line((x - l, topo, x + l, topo), fill=claro + (255,))
        for _ in range(l * 3):
            a, y = int(t.rnd.integers(x - l + 1, x + l - 3)), int(t.rnd.integers(topo + 3, 148)); d.rectangle((a, y, a + 3, y + 1), fill=((58, 40, 82, 255), (14, 9, 22, 255))[a % 2])
        for k in (-1, 1):
            d.line((x + k * 6, topo, x + k * 6, topo - 15), fill=(96, 96, 112, 255))
        d.line((x - 6, topo - 15, x + 6, topo - 15), fill=(140, 140, 158, 255))
    t.camada(lambda d: (torre(d, 82, 8, 74, False), torre(d, 178, 8, 66, True)), 190)
    t.nevoa(130, 22, '6A4A90', .45)
    t.camada(lambda d: (torre(d, 30, 14, 40, False), torre(d, 228, 14, 50, True)))
    for x, y in ((30, 33), (228, 43), (82, 67), (178, 59)):                # cristais
        t.brilho(x, y, 15, 'FF8AF0', .8); t.camada(lambda d, x=x, y=y: gema(d, x, y, 4, rgb('FFB0F4')))
    t.chao(140, 'DCD8A0', '6E6A48')
    a = np.array(t.im).astype(float); yy, xx = np.mgrid[0:CH, 0:CW]
    lado = np.clip((xx - CW / 2) / 90.0, -1, 1)[..., None] * np.clip((yy - 134) / 12.0, 0, 1)[..., None]
    a[..., :3] = np.where(lado < 0, a[..., :3] * (1 + lado * .55) - rgb('9CD8F8') * lado * .55, a[..., :3] * (1 - lado * .62) + rgb('541C10') * lado * .62)
    t.im = Image.fromarray(np.clip(a, 0, 255).astype(np.uint8), 'RGBA')

    def lados(d):
        for x in (8, 20, 47, 60, 78, 96):                                     # estacas de gelo
            y, h, l = int(t.rnd.integers(150, 168)), int(t.rnd.integers(14, 34)), int(t.rnd.integers(3, 6))
            d.polygon([(x - l, y), (x + 1, y - h), (x + l, y)], fill=(112, 190, 236, 255)); d.polygon([(x - l, y), (x + 1, y - h), (x - 1, y)], fill=(218, 244, 255, 255))
        for x0, y0 in ((150, 160), (196, 152), (216, 167)):                    # rachaduras de lava
            x, y = x0, y0
            for _ in range(6):
                x1, y1 = x + int(t.rnd.integers(5, 12)), y + int(t.rnd.integers(-4, 5)); d.line((x, y, x1, y1), fill=(255, 118, 26, 255), width=3); d.line((x, y, x1, y1), fill=(255, 226, 120, 255)); x, y = x1, y1
        for x in (164, 188, 209, 246):
            y = int(t.rnd.integers(152, 168))
            for r, cor in ((6, (226, 74, 20, 255)), (4, (255, 150, 34, 255)), (2, (255, 232, 140, 255))):
                d.polygon([(x - r, y), (x - r * .7, y - r * 1.6), (x + r * .1, y - r * 3.2), (x + r * .8, y - r * 1.4), (x + r, y)], fill=cor)
    t.camada(lados)
    for x, y in ((156, 156), (206, 154), (238, 160)):
        t.brilho(x, y, 20, 'E8641A', .5)
    for x, y in ((14, 150), (56, 154)):
        t.brilho(x, y, 20, '58B8F0', .45)

    def soltos(d):
        for _ in range(60):
            x, y = int(t.rnd.integers(4, 118)), int(t.rnd.integers(20, 160)); d.point((x, y), fill=(226, 246, 255, 255))
            x, y = int(t.rnd.integers(138, 252)), int(t.rnd.integers(20, 160)); d.rectangle((x, y, x + _ % 2, y), fill=((255, 170, 60, 255), (255, 224, 130, 255))[_ % 2])
    t.camada(soltos)
    return t.im


def invocador():
    """Campo aberto sob tempestade: circulo de pedras, o altar aceso e o ceu rasgado pelos tres elementos."""
    t = Tela(ceu('120A2A', '3A1E62', '8A4A9E'), 77)
    t.brilho(24, 30, 80, '2E8CE0', .75); t.brilho(128, 20, 70, 'A04CF0', .8); t.brilho(236, 34, 84, 'F0701A', .8)
    t.nevoa(30, 18, '2A1A48', .7); t.nevoa(66, 14, '5A3A80', .45)

    def raios(d):
        for x0, y0, passos, cor in ((30, 0, 15, (190, 232, 255, 255)), (122, 0, 11, (236, 206, 255, 255)), (222, 0, 14, (255, 214, 150, 255))):
            x, y = x0, y0
            for k in range(passos):
                nx, ny = x + int(t.rnd.integers(-9, 10)), y + int(t.rnd.integers(5, 10))
                d.line((x, y, nx, ny), fill=cor, width=2 if k < passos // 2 else 1)
                if k % 4 == 2:
                    d.line((nx, ny, nx + int(t.rnd.integers(-16, 17)), ny + 9), fill=cor[:3] + (170,))
                x, y = nx, ny
    t.camada(raios)

    def morros(d):
        d.polygon([(0, 128), (34, 108), (70, 122), (112, 104), (150, 120), (196, 102), (232, 118), (256, 108), (256, 172), (0, 172)], fill=(44, 26, 70, 255))
        for x, h in ((10, 20), (52, 16), (88, 14), (176, 16), (216, 22), (246, 16)):
            pinheiro(d, x, 128, h + 8, (30, 18, 52, 255))
    t.camada(morros); t.chao(132, '5A6E4A', '1C2A2A')

    def pedras(d):
        for x, y, l, a, cor in ((22, 152, 9, 62, (116, 196, 248)), (58, 144, 7, 46, (123, 192, 67)), (92, 140, 5, 32, (217, 128, 58)), (164, 140, 5, 32, (208, 72, 74)), (198, 144, 7, 46, (154, 108, 224)), (234, 152, 9, 62, (255, 166, 56))):
            d.polygon([(x - l, y), (x - l + 2, y - a), (x + 1, y - a - 5), (x + l - 1, y - a + 2), (x + l, y)], fill=(74, 66, 96, 255), outline=(28, 22, 44, 255))
            d.polygon([(x - l + 1, y), (x - l + 3, y - a + 1), (x - l + 5, y - a), (x - l // 2, y)], fill=(128, 116, 156, 255))
            for k in range(3):
                yy = y - a + 12 + k * (a // 4)
                d.line((x - 1, yy, x + 2, yy + 3), fill=cor + (255,)); d.line((x + 2, yy + 3, x - 1, yy + 6), fill=cor + (255,))
    t.camada(pedras)
    for x, y, c in ((22, 118, '3A9CE8'), (234, 118, 'F08020')):
        t.brilho(x, y, 26, c, .4)

    def circulo(d):
        d.ellipse((58, 146, 198, 170), outline=(214, 160, 255, 255), width=2); d.ellipse((76, 150, 180, 167), outline=(255, 240, 255, 200))
        for k in range(8):
            a = np.pi * 2 * k / 8; x, y = 128 + 64 * np.cos(a), 158 + 10 * np.sin(a)
            gema(d, int(x), int(y), 3, rgb(('7BC043', 'D9803A', '3FB8A0', 'D0484A', '9A6CE0', 'E09060', '58C8C8', '6C88F0')[k]))
    t.camada(circulo); t.brilho(128, 158, 56, 'B060FF', .5)

    def faiscas(d):
        for k in range(120):
            x, y = int(t.rnd.integers(0, CW)), int(t.rnd.integers(30, 168))
            cor = (190, 236, 255, 255) if x < 86 else (232, 190, 255, 255) if x < 170 else (255, 206, 120, 255)
            d.rectangle((x, y, x + k % 2, y + k % 2), fill=cor)
    t.camada(faiscas)
    return t.im


BOSSES = {'pudge': pudge, 'axe': axe, 'mirana': mirana, 'lone_druid': lone_druid, 'lich': lich, 'jakiro': jakiro, 'invocador': invocador}
CENARIOS = {'goblin': goblin, 'kobold': kobold, 'lizardfolk': lizardfolk, 'anao': anao, 'elfo': elfo, 'orc': orc, 'morto': morto, 'exilado': exilado}
COR_POVO = {'goblin': '4E8A2E', 'kobold': 'C66B2C', 'lizardfolk': '2B8B79', 'anao': 'A23032', 'elfo': '5A3C9C', 'orc': '6E3A1E', 'morto': '2A6A6E', 'exilado': '3A4C9A'}


def acabamento(im, rnd):
    """Pintura gasta: vinheta, grao e ranhuras finas por cima do cenario."""
    a = np.array(im.convert('RGB')).astype(float)
    yy, xx = np.mgrid[0:CH, 0:CW]
    d = np.minimum(np.minimum(xx, CW - 1 - xx), np.minimum(yy, CH - 1 - yy))
    luz = 1 - .50 * np.exp(-d / 11.0) + .03 * rnd.normal(0, 1, (CH, CW)) + .20 * riscos(rnd, CH, CW, 90, 26) + .16 * riscos(rnd, CH, CW, 9, 120, .9)
    return Image.fromarray(np.clip(a * luz[..., None], 0, 255).astype(np.uint8))


def do_campeao(im, povo):
    """O mesmo lugar em clima de batalha: ceu vermelho, estandartes do povo e brasas."""
    rnd = np.random.default_rng(9)
    a = np.array(im.convert('RGB')).astype(float)
    cinza = a.mean(2, keepdims=True)
    t = np.linspace(0, 1, CH)[:, None, None]
    a = (a * .45 + cinza * .30) * (rgb('FF9A78') / 255 * (1 - t) + rgb('C890C8') / 255 * t) * 1.05
    im = Image.fromarray(np.clip(a, 0, 255).astype(np.uint8)).convert('RGBA'); d = ImageDraw.Draw(im)
    c = rgb(COR_POVO[povo]); f = lambda v: tuple(int(min(255, q)) for q in v) + (255,)
    for x in (30, 226):
        d.rectangle((x - 2, 14, x + 2, 168), fill=(66, 44, 26, 255)); d.line((x - 2, 14, x - 2, 168), fill=(126, 92, 56, 255))
        d.rectangle((x - 21, 20, x + 21, 24), fill=(120, 88, 40, 255)); d.line((x - 21, 20, x + 21, 20), fill=(214, 170, 84, 255)); gema(d, x, 12, 5, rgb('FFD24A'))
        d.polygon([(x - 18, 25), (x + 18, 25), (x + 18, 98), (x + 9, 88), (x, 104), (x - 9, 88), (x - 18, 98)], fill=f(c), outline=f(c * .4))
        for k in (-11, 0, 11):
            d.line((x + k, 26, x + k + 2, 86), fill=f(c * .78)); d.line((x + k + 3, 26, x + k + 4, 84), fill=f(c * 1.15 + 12))
        d.ellipse((x - 10, 42, x + 10, 62), outline=(236, 196, 92, 255), width=2); d.polygon([(x, 45), (x + 5, 54), (x, 60), (x - 5, 54)], fill=(236, 196, 92, 255))
    for _ in range(70):
        x, y = int(rnd.integers(0, CW)), int(rnd.integers(10, CH)); s = int(rnd.integers(0, 2)); d.rectangle((x, y, x + s, y + s), fill=((255, 176, 74, 255), (255, 226, 140, 255), (232, 96, 44, 255))[int(rnd.integers(0, 3))])
    return im


def gerar(assets):
    pasta = os.path.join(assets, 'textures/gui/carta'); os.makedirs(pasta, exist_ok=True)
    niveis = {n: nivel(n) for n in PALETA}
    cenarios = {}
    for k, (povo, f) in enumerate(CENARIOS.items()):
        im = f()
        cenarios[povo] = acabamento(im, np.random.default_rng(k))
        cenarios['campeao_' + povo] = acabamento(do_campeao(im, povo), np.random.default_rng(20 + k))
    for k, (boss, f) in enumerate(BOSSES.items()):
        cenarios[boss] = acabamento(f(), np.random.default_rng(60 + k))
    for n, im in niveis.items():
        im.save(os.path.join(pasta, f'nivel_{n}.png'))
    for n, im in cenarios.items():
        im.save(os.path.join(pasta, f'cenario_{n}.png'))
    return niveis, cenarios


if __name__ == '__main__':
    import sys
    n, c = gerar(sys.argv[1])
    o = Image.new('RGB', (1530, 436), (40, 42, 50))
    for i, im in enumerate(n.values()):
        o.paste(im, (6 + i * 305, 0), im)
    o.save(sys.argv[1] + '/niveis.png')
    o = Image.new('RGB', (1310, 350))
    for i, im in enumerate(c.values()):
        o.paste(im, (i // 2 * 262, i % 2 * 178))
    o.save(sys.argv[1] + '/cenarios.png')
