package com.povosdomundo.contrato;

import com.povosdomundo.cartas.TipoCarta;
import com.povosdomundo.entity.ModEntities;
import com.povosdomundo.entity.WarriorType;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.util.RandomSource;

import javax.annotation.Nullable;
import java.util.function.BiPredicate;
import java.util.function.Supplier;

/** Uma fera com nome proprio: quem ela e, o que a faz aparecer e o que a machuca de verdade. */
public enum Contrato {
    RASGA_MONTE("rasga_monte", ModEntities.RASGA_MONTE::get, 1.9D, TipoCarta.TROLL, Gatilho.REBANHO, 12, true, (m, s) -> s.is(DamageTypeTags.IS_FIRE) || m.isOnFire()),
    VIUVA("viuva", ModEntities.ARANHA_CRISTAL::get, 2.2D, TipoCarta.ARANHA_CRISTAL, Gatilho.CAVERNA, 15, false, (m, s) -> naMao(s).getItem() instanceof PickaxeItem),
    MORDIDA("mordida", ModEntities.CROCODILO::get, 2.0D, TipoCarta.CROCODILO, Gatilho.PESCA, 4, false, (m, s) -> !m.isInWater()),
    QUEBRA_CERCA("quebra_cerca", ModEntities.JAVALI::get, 2.4D, TipoCarta.JAVALI, Gatilho.COLHEITA, 24, true, (m, s) -> s.is(DamageTypeTags.IS_PROJECTILE)),
    RAIZ_NEGRA("raiz_negra", ModEntities.ENT::get, 1.8D, TipoCarta.ENT, Gatilho.LENHA, 16, true, (m, s) -> naMao(s).getItem() instanceof AxeItem),
    CONDE("conde", () -> ModEntities.WARRIORS.get(WarriorType.MORTO_CAVALEIRO).get(), 1.5D, TipoCarta.MORTO_CAVALEIRO, Gatilho.SINO, 1, false,
            (m, s) -> naMao(s).getItem() instanceof TieredItem t && t.getTier() == Tiers.GOLD);

    /** O que o jogador precisa fazer, que o cartaz conta em forma de charada. */
    public enum Gatilho { REBANHO, CAVERNA, PESCA, COLHEITA, LENHA, SINO }

    public final String id;
    private final Supplier<? extends EntityType<? extends Mob>> tipo;
    public final double tamanho;
    public final TipoCarta carta;
    public final Gatilho gatilho;
    public final int vezes;
    /** Deixa rastro ate a toca, ou aparece ali mesmo. */
    public final boolean rastro;
    private final BiPredicate<LivingEntity, DamageSource> fraqueza;

    Contrato(String id, Supplier<? extends EntityType<? extends Mob>> tipo, double tamanho, TipoCarta carta, Gatilho gatilho, int vezes, boolean rastro, BiPredicate<LivingEntity, DamageSource> fraqueza) {
        this.id = id;
        this.tipo = tipo;
        this.tamanho = tamanho;
        this.carta = carta;
        this.gatilho = gatilho;
        this.vezes = vezes;
        this.rastro = rastro;
        this.fraqueza = fraqueza;
    }

    public EntityType<? extends Mob> tipo() {
        return tipo.get();
    }

    private static ItemStack naMao(DamageSource s) {
        return s.getEntity() instanceof LivingEntity e && s.getDirectEntity() == e ? e.getMainHandItem() : ItemStack.EMPTY;
    }

    public boolean fraco(LivingEntity m, DamageSource s) {
        return fraqueza.test(m, s);
    }

    public Component nome() {
        return Contratos.texto(id);
    }

    public Component charada() {
        return Contratos.texto(id + ".charada");
    }

    @Nullable
    public static Contrato de(String id) {
        for (Contrato c : values()) if (c.id.equals(id)) return c;
        return null;
    }

    /** O contrato deste quadro neste periodo. */
    public static Contrato sortear(int povo, long periodo, long semente) {
        RandomSource sorte = RandomSource.create(semente ^ periodo * 132897987541L ^ (povo + 1) * 341873128712L);
        sorte.nextInt();
        return values()[sorte.nextInt(values().length)];
    }
}
