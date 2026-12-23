package com.povosdomundo.bicho;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.Sons;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

/** Bichos pequenos, sem ligacao com povos, reputacao ou contratos: so dao vida ao lugar. Onde nascem e o que deixam sai de tools/arte/bichos.py. */
public final class Bichos {

    private static final DeferredRegister<EntityType<?>> TIPOS = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, PovosDoMundo.MOD_ID);
    public static final DeferredRegister<Item> ITENS = DeferredRegister.create(ForgeRegistries.ITEMS, PovosDoMundo.MOD_ID);

    public enum Especie {
        CARANGUEJO(0.8F, 0.5F, 8.0D, 0.22D, 2.0D, 0.75F, 0.35F, Sons.Voz.CARANGUEJO, 0xA53227, 0xE2C89E, () -> List.of(Items.KELP, Items.SEAGRASS)),
        TATU(0.7F, 0.6F, 10.0D, 0.22D, 0.0D, 0.8F, 0.35F, Sons.Voz.TATU, 0x675E43, 0xD09474, () -> List.of(Items.SPIDER_EYE, Items.SWEET_BERRIES)),
        MARRECO(0.5F, 0.8F, 5.0D, 0.23D, 0.0D, 0.9F, 0.3F, Sons.Voz.MARRECO, 0x355148, 0xDE8C3C, () -> List.of(Items.WHEAT_SEEDS, Items.BEETROOT_SEEDS, Items.BREAD)),
        ESQUILO(0.45F, 0.5F, 4.0D, 0.32D, 0.0D, 0.75F, 0.2F, Sons.Voz.ESQUILO, 0x7C3016, 0xC8A87C, () -> List.of(Items.SWEET_BERRIES, Items.PUMPKIN_SEEDS, Items.APPLE)),
        PINGUIM(0.5F, 0.95F, 8.0D, 0.17D, 0.0D, 0.9F, 0.3F, Sons.Voz.PINGUIM, 0x262226, 0xEBE5C8, () -> List.of(Items.COD, Items.SALMON)),
        ESCORPIAO(0.8F, 0.5F, 10.0D, 0.27D, 2.0D, 0.85F, 0.4F, Sons.Voz.ESCORPIAO, 0x181518, 0xE8A83A, null),
        RATAZANA(0.6F, 0.55F, 6.0D, 0.31D, 1.5D, 0.85F, 0.3F, Sons.Voz.RATAZANA, 0x45301E, 0xD09474, null);

        public final String id = name().toLowerCase(Locale.ROOT);
        public final float largura, altura, escala, sombra;
        public final double vida, passo, dano;
        public final Sons.Voz voz;
        final int corOvo, pintasOvo;
        /** O que ele come; nulo para as pragas, que atacam. */
        final Supplier<List<Item>> comida;
        public RegistryObject<EntityType<? extends Mob>> tipo;

        Especie(float largura, float altura, double vida, double passo, double dano, float escala, float sombra, Sons.Voz voz, int corOvo, int pintasOvo, Supplier<List<Item>> comida) {
            this.largura = largura;
            this.altura = altura;
            this.vida = vida;
            this.passo = passo;
            this.dano = dano;
            this.escala = escala;
            this.sombra = sombra;
            this.voz = voz;
            this.corOvo = corOvo;
            this.pintasOvo = pintasOvo;
            this.comida = comida;
        }

        public boolean praga() {
            return comida == null;
        }

        AttributeSupplier.Builder atributos() {
            AttributeSupplier.Builder a = praga() ? Monster.createMonsterAttributes().add(Attributes.FOLLOW_RANGE, 14.0D) : Mob.createMobAttributes();
            return a.add(Attributes.MAX_HEALTH, vida).add(Attributes.MOVEMENT_SPEED, passo).add(Attributes.ATTACK_DAMAGE, dano);
        }

        private EntityType<? extends Mob> criar() {
            return praga() ? EntityType.Builder.<Praga>of((t, m) -> new Praga(t, m, this), MobCategory.MONSTER).sized(largura, altura).clientTrackingRange(8).build(id)
                    : EntityType.Builder.<Bichinho>of((t, m) -> new Bichinho(t, m, this), MobCategory.CREATURE).sized(largura, altura).clientTrackingRange(8).build(id);
        }
    }

    static {
        for (Especie e : Especie.values()) {
            e.tipo = TIPOS.register(e.id, e::criar);
            ITENS.register("ovo_" + e.id, () -> new ForgeSpawnEggItem(e.tipo, e.corOvo, e.pintasOvo, new Item.Properties()));
        }
    }

    public static void iniciar(IEventBus modBus) {
        TIPOS.register(modBus);
        ITENS.register(modBus);
        modBus.addListener(Bichos::aoDarAtributos);
        modBus.addListener(Bichos::aoDizerOndeNasce);
    }

    private static void aoDarAtributos(EntityAttributeCreationEvent event) {
        for (Especie e : Especie.values()) event.put(e.tipo.get(), e.atributos().build());
    }

    private static void aoDizerOndeNasce(SpawnPlacementRegisterEvent event) {
        for (Especie e : Especie.values()) {
            event.register(e.tipo.get(), SpawnPlacements.Type.ON_GROUND, e == Especie.RATAZANA ? Heightmap.Types.MOTION_BLOCKING : Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    (tipo, mundo, como, pos, sorte) -> podeNascer(e, mundo, pos, sorte), SpawnPlacementRegisterEvent.Operation.REPLACE);
        }
    }

    /** De dia e em chao firme (areia, neve e lama valem). As pragas, no escuro; a ratazana, so embaixo da terra. */
    static boolean podeNascer(Especie e, ServerLevelAccessor mundo, BlockPos pos, RandomSource sorte) {
        if (!mundo.getBlockState(pos.below()).isSolid() || !BichosConfig.liga(e.praga() ? BichosConfig.PRAGAS : BichosConfig.NASCEM)) return false;
        if (!e.praga()) return mundo.getRawBrightness(pos, 0) > 8;
        return mundo.getDifficulty() != Difficulty.PEACEFUL && Monster.isDarkEnoughToSpawn(mundo, pos, sorte) && (e != Especie.RATAZANA || pos.getY() < mundo.getLevel().getSeaLevel() && !mundo.canSeeSky(pos));
    }

    private Bichos() {}
}
