"""Trata as fotos do fundo da tela inicial: luz, cor e brilho das partes acesas. As fotos saem do jogo com
gradlew runClient -Pcapturas=arte (teste/CenaArte.java).
Uso: python3 fundo_inicio.py PASTA_DAS_FOTOS"""
import os
import sys
import numpy as np
from PIL import Image, ImageFilter

SAIDA = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../src/main/resources/assets/povosdomundo/textures/gui/inicio')
# nome final: (foto, gama abaixo de 1 clareia, saturacao, cor das sombras, cor das luzes)
CENAS = {
    'arena': ('arena_0_3', .78, 1.12, (.86, .82, 1.16), (1.08, 1.0, .98)),
    'orcs': ('cidade_orc_elenco_7', .86, 1.18, (.96, .92, 1.0), (1.12, 1.0, .88)),
    'exilados': ('cidade_exilado_elenco_0', .72, 1.12, (.92, .88, 1.14), (1.06, 1.0, 1.02)),
    'elfos': ('cidade_elfos_elenco_2', .95, 1.1, (.9, .98, 1.0), (1.08, 1.02, .92)),
    'mortos': ('cidade_morto_elenco_0', .74, 1.12, (.74, .98, 1.12), (1.0, 1.05, 1.02)),
    'goblins': ('cidade_goblin_elenco_5', .82, 1.12, (.94, .98, .92), (1.12, 1.0, .86)),
    'anoes': ('cidade_anao_elenco_5', .82, 1.12, (.94, .94, 1.04), (1.1, 1.0, .9)),
    'kobolds': ('cidade_kobold_elenco_9', .92, 1.1, (.96, .92, 1.08), (1.08, 1.0, .96)),
    'lizardfolks': ('cidade_lizardfolk_elenco_5', .82, 1.12, (.9, 1.0, .98), (1.1, 1.02, .88)),
}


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
