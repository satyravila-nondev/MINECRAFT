package com.povosdomundo.invocador;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;

/** Os tres elementos do Invocador. A cor vale para as orbes, as magias e os circulos no chao. */
public enum Orbe {
    QUAS(0x74C4F8, ParticleTypes.SNOWFLAKE), WEX(0xBC74F4, ParticleTypes.WITCH), EXORT(0xFFA638, ParticleTypes.FLAME);

    public final int cor;
    public final ParticleOptions particula;

    Orbe(int cor, ParticleOptions particula) {
        this.cor = cor;
        this.particula = particula;
    }

    public static Orbe de(int i) {
        return values()[Math.floorMod(i, 3)];
    }
}
