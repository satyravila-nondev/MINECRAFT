"""Letreiro "CRÔNICAS DE OCTÁRIA" da tela inicial, em pixels: ouro talhado, com lado escuro embaixo como o do Minecraft.
Uso: python3 letreiro_inicio.py CinzelDecorative-Black.ttf   (Google Fonts, licenca OFL)
Cada pixel do desenho vale meio pixel da interface; o arquivo sai 4 vezes maior."""
import os
import sys
import numpy as np
from PIL import Image, ImageDraw, ImageFilter, ImageFont

LARGO, ALTO, FATOR = 560, 128, 4
SAIDA = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../src/main/resources/assets/povosdomundo/textures/gui/inicio/letreiro.png')


def palavras(fonte):
    """Duas linhas: "Crônicas de" menor em cima e "Octária" grande embaixo, para ler bem mesmo na janela pequena."""
    m = Image.new('L', (LARGO, ALTO))
    d = ImageDraw.Draw(m)
    fontes = {t: ImageFont.truetype(fonte, t) for t in (70, 59, 34, 29, 22)}
    linhas = [(35, [('C', 34), ('RÔNICAS', 29), ('  ', 22), ('DE', 22)]), (103, [('O', 70), ('CTÁRIA', 59)])]
    for base, partes in linhas:
        x = (LARGO - sum(d.textlength(t, font=fontes[f]) for t, f in partes)) / 2
        for t, f in partes:
            d.text((x, base), t, font=fontes[f], fill=255, anchor='ls')
            x += d.textlength(t, font=fontes[f])
    return np.asarray(m) > 118


def crescer(a, n):
    return np.asarray(Image.fromarray((a * 255).astype('uint8')).filter(ImageFilter.MaxFilter(2 * n + 1))) > 0


def mover(a, dx, dy):
    b = np.zeros_like(a)
    b[max(dy, 0):ALTO + min(dy, 0), max(dx, 0):LARGO + min(dx, 0)] = a[max(-dy, 0):ALTO - max(dy, 0), max(-dx, 0):LARGO - max(dx, 0)]
    return b


def letreiro(fonte):
    a = palavras(fonte)
    img = np.zeros((ALTO, LARGO, 4), 'uint8')
    lado = a.copy()
    for k in range(1, 7):
        lado |= mover(a, 0, k)
    img[crescer(lado, 2)] = (22, 12, 10, 255)
    for k in range(6, 0, -1):      # espessura
        img[mover(a, 0, k)] = (118 - 11 * k, 58 - 6 * k, 26 - 3 * k, 255)
    t = np.zeros((ALTO, 1))      # o ouro escurece de cima para baixo, em cada linha
    for topo, base in ((8, 37), (47, 107)):
        t[topo:] = np.clip((np.arange(topo, ALTO) - topo) / (base - topo), 0, 1)[:, None]
    cores = np.array([(255, 238, 168), (248, 200, 84), (214, 142, 44), (168, 92, 30)], float)
    i = np.minimum((t * 3).astype(int), 2)
    face = cores[i] + (cores[i + 1] - cores[i]) * (t * 3 - i)[..., None]
    face = np.round(np.broadcast_to(face, (ALTO, LARGO, 3)) / 10) * 10
    sorte = np.random.default_rng(7).integers(-9, 10, (ALTO // 2 + 1, LARGO // 2 + 1)).repeat(2, 0).repeat(2, 1)[:ALTO, :LARGO]
    face = face + sorte[..., None]
    luz = a & ~mover(a, 0, 1) | a & ~mover(a, 1, 0)
    sombra = (a & ~mover(a, 0, -1) | a & ~mover(a, -1, 0)) & ~luz
    face = np.where(luz[..., None], face * .45 + np.array((255, 250, 214)) * .55, face)
    face = np.where(sombra[..., None], face * .66, face)
    img[a, :3] = np.clip(face, 0, 255)[a]
    img[a, 3] = 255
    return Image.fromarray(img, 'RGBA').resize((LARGO * FATOR, ALTO * FATOR), Image.NEAREST)


if __name__ == '__main__':
    os.makedirs(os.path.dirname(SAIDA), exist_ok=True)
    letreiro(sys.argv[1]).quantize(200, method=Image.FASTOCTREE).save(SAIDA)
