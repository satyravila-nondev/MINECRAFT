package com.povosdomundo.rival;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;

import javax.annotation.Nullable;

/** O que quase o matou deixa marca: aparece na pele, no apelido e no jeito de lutar. */
public enum Cicatriz {
    FOGO, FLECHA, LAMINA, MAGIA;

    public int bit() {
        return 1 << this.ordinal();
    }

    public String id() {
        return this.name().toLowerCase(java.util.Locale.ROOT);
    }

    @Nullable
    public static Cicatriz de(DamageSource s) {
        if (s.is(DamageTypeTags.IS_FIRE)) return FOGO;
        if (s.is(DamageTypeTags.IS_PROJECTILE)) return FLECHA;
        if (s.is(DamageTypes.MAGIC) || s.is(DamageTypes.INDIRECT_MAGIC) || s.is(DamageTypes.WITHER)) return MAGIA;
        return s.getDirectEntity() instanceof LivingEntity ? LAMINA : null;
    }
}
