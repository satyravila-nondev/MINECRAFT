"""Trata as fotos do fundo da tela inicial: luz, cor e brilho das partes acesas. As fotos saem do jogo com
gradlew runClient -Pcapturas=arte (teste/CenaArte.java).
Uso: python3 fundo_inicio.py PASTA_DAS_FOTOS"""
import os
import sys
import numpy as np
from PIL import Image, ImageFilter

SAIDA = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../src/main/resources/assets/povosdomundo/textures/gui/inicio')
# nome final: (foto, gama abaixo de 1 clareia, saturacao, cor das sombras, cor das luzes)
CENAS = {}


def tratar(de, gama, cor, sombra, luz):
    img = Image.open(de).convert('RGB').resize((1920, 1080), Image.LANCZOS)
    t = np.linspace(0, 1, 256)
    y = t ** gama
    y = y * .82 + (y * y * (3 - 2 * y)) * .18      # um pouco de contraste
    tabela = []
    for k in range(3):
        c = y * ((1 - t) * sombra[k] + t * luz[k])
        tabela += list(np.clip(c * 255, 0, 255).round().astype(int))
    img = img.point(tabela)
    cinza = img.convert('L').convert('RGB')
    img = Image.blend(cinza, img, cor)
    forte = img.point(lambda v: max(0, v - 165) * 2).resize((480, 270), Image.BILINEAR).filter(ImageFilter.GaussianBlur(9)).resize((1920, 1080), Image.BICUBIC)
    a, b = np.asarray(img, np.uint16), np.asarray(forte, np.uint16)
    soma = 255 - (255 - a) * (255 - (b * 45 // 100)) // 255
    return Image.fromarray(soma.astype('uint8'))


if __name__ == '__main__':
    for nome, (foto, *ajuste) in CENAS.items():
        tratar(os.path.join(sys.argv[1], foto + '.jpg'), *ajuste).save(os.path.join(SAIDA, nome + '.jpg'), quality=88, subsampling=0)
