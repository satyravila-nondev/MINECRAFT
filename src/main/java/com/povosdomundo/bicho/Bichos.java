package com.povosdomundo.bicho;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.Sons;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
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
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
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
    private static final DeferredRegister<ParticleType<?>> PARTICULAS = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, PovosDoMundo.MOD_ID);
    public static final DeferredRegister<Item> ITENS = DeferredRegister.create(ForgeRegistries.ITEMS, PovosDoMundo.MOD_ID);

    /** Limite so dos enfeites, contado por jogador: eles nao tomam o lugar de animais nem de monstros. Somem a 96 blocos. */
    public static final MobCategory ENFEITE = MobCategory.create("POVOS_ENFEITE", "povosdomundo:enfeite", 12, true, false, 96);

    /** Os que sao so efeito visual, sem criatura nenhuma por tras. Quem os espalha e bicho/cliente/EnfeitesVisuais. */
    public static final RegistryObject<SimpleParticleType> BORBOLETA = visual("borboleta"), VAGA_LUME = visual("vaga_lume"), LIBELULA = visual("libelula"), BANDO = visual("bando");
    public static final TagKey<Biome> COM_BORBOLETAS = biomas("borboletas"), COM_BORBOLETAS_AZUIS = biomas("borboletas_azuis"), COM_VAGA_LUMES = biomas("vaga_lumes"), COM_LIBELULAS = biomas("libelulas");

    private static RegistryObject<SimpleParticleType> visual(String nome) {
        return PARTICULAS.register(nome, () -> new SimpleParticleType(true));
    }

    private static TagKey<Biome> biomas(String nome) {
        return TagKey.create(Registries.BIOME, new ResourceLocation(PovosDoMundo.MOD_ID, nome));
    }

    public enum Especie {
        CARANGUEJO(0.8F, 0.5F, 8.0D, 0.22D, 2.0D, 0.75F, 0.35F, Sons.Voz.CARANGUEJO, 0xA53227, 0xE2C89E, () -> List.of(Items.KELP, Items.SEAGRASS)),
        TATU(0.7F, 0.6F, 10.0D, 0.22D, 0.0D, 0.8F, 0.35F, Sons.Voz.TATU, 0x675E43, 0xD09474, () -> List.of(Items.SPIDER_EYE, Items.SWEET_BERRIES)),
        MARRECO(0.5F, 0.8F, 5.0D, 0.23D, 0.0D, 0.9F, 0.3F, Sons.Voz.MARRECO, 0x355148, 0xDE8C3C, () -> List.of(Items.WHEAT_SEEDS, Items.BEETROOT_SEEDS, Items.BREAD)),
        ESQUILO(0.45F, 0.5F, 4.0D, 0.32D, 0.0D, 0.75F, 0.2F, Sons.Voz.ESQUILO, 0x7C3016, 0xC8A87C, () -> List.of(Items.SWEET_BERRIES, Items.PUMPKIN_SEEDS, Items.APPLE)),
        PINGUIM(0.5F, 0.95F, 8.0D, 0.17D, 0.0D, 0.9F, 0.3F, Sons.Voz.PINGUIM, 0x262226, 0xEBE5C8, () -> List.of(Items.COD, Items.SALMON)),
        ESCORPIAO(0.8F, 0.5F, 10.0D, 0.27D, 2.0D, 0.85F, 0.4F, Sons.Voz.ESCORPIAO, 0x181518, 0xE8A83A, null),
        RATAZANA(0.6F, 0.55F, 6.0D, 0.31D, 1.5D, 0.85F, 0.3F, Sons.Voz.RATAZANA, 0x45301E, 0xD09474, null),
        MICO(0.5F, 0.6F, 6.0D, 0.30D, 0.0D, 0.8F, 0.25F, Sons.Voz.MICO, 0xDE8C3C, 0xEEC54C, () -> List.of(Items.MELON_SLICE, Items.COCOA_BEANS, Items.APPLE)),
        SURICATO(0.45F, 0.6F, 6.0D, 0.28D, 0.0D, 0.8F, 0.25F, Sons.Voz.SURICATO, 0xC8A87C, 0x45301E, () -> List.of(Items.SPIDER_EYE, Items.EGG)),
        CALANGO(0.5F, 0.3F, 4.0D, 0.32D, 0.0D, 0.8F, 0.25F, Sons.Voz.CALANGO, 0x6E562F, 0x3E862C, () -> List.of(Items.SPIDER_EYE, Items.MELON_SLICE)),
        CARACOL(0.7F, 0.8F, 8.0D, 0.09D, 0.0D, 0.9F, 0.35F, Sons.Voz.CARACOL, 0x7E5632, 0xA53227, () -> List.of(Items.RED_MUSHROOM, Items.BROWN_MUSHROOM)),
        OURICO(0.5F, 0.45F, 6.0D, 0.20D, 0.0D, 0.75F, 0.25F, Sons.Voz.OURICO, 0x45301E, 0xEBE5C8, () -> List.of(Items.SWEET_BERRIES, Items.APPLE)),
        JARARACA(0.8F, 0.35F, 8.0D, 0.23D, 2.0D, 0.85F, 0.3F, Sons.Voz.JARARACA, 0x45301E, 0x0C0A0C, null),
        FOCA(0.8F, 0.65F, 10.0D, 0.16D, 0.0D, 0.95F, 0.45F, Sons.Voz.FOCA, 0x7A7A80, 0xF6F5F0, () -> List.of(Items.COD, Items.SALMON, Items.TROPICAL_FISH)),
        BESOURO_BRASA(0.75F, 0.55F, 10.0D, 0.17D, 0.0D, 0.85F, 0.4F, Sons.Voz.BESOURO_BRASA, 0x262226, 0xFFA638, () -> List.of(Items.COAL, Items.CHARCOAL)),
        VERME_OSSOS(0.85F, 0.55F, 12.0D, 0.24D, 3.0D, 0.95F, 0.4F, Sons.Voz.VERME_OSSOS, 0xCBC29E, 0x45CDB0, null),
        // so na agua (Marinho), com o numero de cores no fim
        AGUA_VIVA(0.7F, 0.8F, 5.0D, 0.1D, 1.0D, 0.85F, 0.0F, Sons.Voz.AGUA_VIVA, 0xBC74F4, 0xDE6A9E, List::of, 2, false),
        ARRAIA(1.1F, 0.35F, 10.0D, 0.1D, 0.0D, 0.95F, 0.0F, Sons.Voz.ARRAIA, 0x2A3A46, 0xF6F5F0, List::of, 2, false),
        CAVALO_MARINHO(0.35F, 0.7F, 3.0D, 0.1D, 0.0D, 0.75F, 0.0F, Sons.Voz.CAVALO_MARINHO, 0xDE8C3C, 0xA53227, List::of, 3, false),
        TUBARAO(1.3F, 0.8F, 18.0D, 0.1D, 3.0D, 1.15F, 0.0F, Sons.Voz.TUBARAO, 0x58666B, 0xF6F5F0, List::of, 2, false),
        // enfeites, com o numero de cores no fim
        TUCANO(0.4F, 0.55F, 5.0D, 0.2D, 0.75F, 0.2F, Sons.Voz.TUCANO, 0x181518, 0xDE8C3C, 2),
        URUBU(0.6F, 0.75F, 8.0D, 0.17D, 0.95F, 0.35F, Sons.Voz.URUBU, 0x181518, 0xA53227, 2),
        TSURU(0.6F, 1.4F, 8.0D, 0.18D, 0.85F, 0.35F, Sons.Voz.TSURU, 0xF6F5F0, 0xA53227, 2),
        PASSARINHO(0.35F, 0.4F, 3.0D, 0.2D, 0.55F, 0.15F, Sons.Voz.PASSARINHO, 0x4A2E1C, 0xDE8C3C, 4),
        CORUJA(0.5F, 0.8F, 6.0D, 0.15D, 0.7F, 0.25F, Sons.Voz.CORUJA, 0x65432A, 0xFFB43A, 2),
        GAIVOTA(0.5F, 0.55F, 5.0D, 0.2D, 0.7F, 0.25F, Sons.Voz.GAIVOTA, 0xF6F5F0, 0x7A7A80, 2),
        COGUMELO(0.55F, 0.65F, 5.0D, 0.16D, 0.75F, 0.3F, Sons.Voz.COGUMELO, 0xA53227, 0xEBE5C8, 4),
        MARIPOSA(0.7F, 0.45F, 4.0D, 0.12D, 0.9F, 0.3F, Sons.Voz.MARIPOSA, 0x50266F, 0xF2C4FF, 2);

        public final String id = name().toLowerCase(Locale.ROOT);
        public final float largura, altura, escala, sombra;
        public final double vida, passo, dano;
        public final Sons.Voz voz;
        final int corOvo, pintasOvo;
        /** Quantas cores existem; e se e so enfeite. */
        public final int variantes;
        public final boolean enfeite;
        /** O que ele come; nulo para as pragas, que atacam. */
        final Supplier<List<Item>> comida;
        public RegistryObject<EntityType<? extends Mob>> tipo;

        Especie(float largura, float altura, double vida, double passo, double dano, float escala, float sombra, Sons.Voz voz, int corOvo, int pintasOvo, Supplier<List<Item>> comida) {
            this(largura, altura, vida, passo, dano, escala, sombra, voz, corOvo, pintasOvo, comida, 2, false);
        }

        Especie(float largura, float altura, double vida, double passo, float escala, float sombra, Sons.Voz voz, int corOvo, int pintasOvo, int variantes) {
            this(largura, altura, vida, passo, 0.0D, escala, sombra, voz, corOvo, pintasOvo, List::of, variantes, true);
        }

        Especie(float largura, float altura, double vida, double passo, double dano, float escala, float sombra, Sons.Voz voz, int corOvo, int pintasOvo, Supplier<List<Item>> comida, int variantes, boolean enfeite) {
            this.variantes = variantes;
            this.enfeite = enfeite;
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

        /** Vive so na agua. */
        public boolean mar() {
            return this == AGUA_VIVA || this == ARRAIA || this == CAVALO_MARINHO || this == TUBARAO;
        }

        /** Os do Nether andam no fogo e na lava rasa sem se queimar. */
        public boolean doFogo() {
            return this == BESOURO_BRASA || this == VERME_OSSOS;
        }

        public boolean praga() {
            return comida == null;
        }

        AttributeSupplier.Builder atributos() {
            AttributeSupplier.Builder a = praga() ? Monster.createMonsterAttributes().add(Attributes.FOLLOW_RANGE, 14.0D) : Mob.createMobAttributes();
            return a.add(Attributes.MAX_HEALTH, vida).add(Attributes.MOVEMENT_SPEED, passo).add(Attributes.ATTACK_DAMAGE, dano);
        }

        private EntityType<? extends Mob> criar() {
            if (enfeite) return EntityType.Builder.<Enfeite>of((t, m) -> new Enfeite(t, m, this), ENFEITE).sized(largura, altura).clientTrackingRange(5).build(id);
            if (mar()) return EntityType.Builder.<Marinho>of((t, m) -> new Marinho(t, m, this), this == TUBARAO ? MobCategory.WATER_CREATURE : MobCategory.WATER_AMBIENT).sized(largura, altura).clientTrackingRange(6).build(id);
            EntityType.Builder<? extends Mob> b = praga() ? EntityType.Builder.<Praga>of((t, m) -> new Praga(t, m, this), MobCategory.MONSTER) : EntityType.Builder.<Bichinho>of((t, m) -> new Bichinho(t, m, this), MobCategory.CREATURE);
            return (doFogo() ? b.fireImmune() : b).sized(largura, altura).clientTrackingRange(8).build(id);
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
        PARTICULAS.register(modBus);
        modBus.addListener(Bichos::aoDarAtributos);
        modBus.addListener(Bichos::aoDizerOndeNasce);
    }

    private static void aoDarAtributos(EntityAttributeCreationEvent event) {
        for (Especie e : Especie.values()) event.put(e.tipo.get(), e.atributos().build());
    }

    private static void aoDizerOndeNasce(SpawnPlacementRegisterEvent event) {
        for (Especie e : Especie.values()) {
            if (e.enfeite) {
                event.register(e.tipo.get(), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING,
                        (tipo, mundo, como, pos, sorte) -> enfeita(e, mundo, pos), SpawnPlacementRegisterEvent.Operation.REPLACE);
            } else if (e.mar()) {
                event.register(e.tipo.get(), SpawnPlacements.Type.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                        (tipo, mundo, como, pos, sorte) -> mergulha(e, mundo, pos, sorte), SpawnPlacementRegisterEvent.Operation.REPLACE);
            } else event.register(e.tipo.get(), SpawnPlacements.Type.ON_GROUND, e == Especie.RATAZANA ? Heightmap.Types.MOTION_BLOCKING : Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    (tipo, mundo, como, pos, sorte) -> podeNascer(e, mundo, pos, sorte), SpawnPlacementRegisterEvent.Operation.REPLACE);
        }
    }

    /** De dia e em chao firme (areia, neve e lama valem). As pragas, no escuro; a ratazana, so embaixo da terra. No Nether nao ha dia, e o verme conta quantos ja ha: la o vale limita os outros monstros, e ele sozinho encheria tudo. */
    public static boolean podeNascer(Especie e, ServerLevelAccessor mundo, BlockPos pos, RandomSource sorte) {
        if (!mundo.getBlockState(pos.below()).isSolid() || !BichosConfig.liga(e.praga() ? BichosConfig.PRAGAS : BichosConfig.NASCEM)) return false;
        if (e == Especie.BESOURO_BRASA) return true;
        if (e == Especie.VERME_OSSOS) return mundo.getDifficulty() != Difficulty.PEACEFUL && sorte.nextInt(3) == 0 && mundo.getEntitiesOfClass(Praga.class, new AABB(pos).inflate(40.0D)).size() < 3;
        if (!e.praga()) return mundo.getRawBrightness(pos, 0) > 8;
        return mundo.getDifficulty() != Difficulty.PEACEFUL && Monster.isDarkEnoughToSpawn(mundo, pos, sorte) && (e != Especie.RATAZANA || pos.getY() < mundo.getLevel().getSeaLevel() && !mundo.canSeeSky(pos));
    }

    /** No mar, com agua em cima e embaixo. O tubarao e raro e anda sozinho. */
    public static boolean mergulha(Especie e, ServerLevelAccessor mundo, BlockPos pos, RandomSource sorte) {
        int mar = mundo.getLevel().getSeaLevel();
        if (!BichosConfig.liga(BichosConfig.NASCEM) || pos.getY() > mar || pos.getY() < mar - 45 || !mundo.getFluidState(pos.below()).is(FluidTags.WATER) || !mundo.getFluidState(pos.above()).is(FluidTags.WATER)) return false;
        return e != Especie.TUBARAO || sorte.nextInt(3) == 0 && mundo.getEntitiesOfClass(Marinho.class, new AABB(pos).inflate(48.0D), m -> m.especie() == Especie.TUBARAO).isEmpty();
    }

    /** Aves no alto (a copa das arvores vale), cada uma na sua hora; o cogumelo, na terra. Por ultimo, a conta de quantos ja ha por perto. */
    public static boolean enfeita(Especie e, ServerLevelAccessor mundo, BlockPos pos) {
        var chao = mundo.getBlockState(pos.below());
        boolean agua = chao.getFluidState().is(FluidTags.WATER);
        if (!mundo.isEmptyBlock(pos) || !(agua ? e == Especie.GAIVOTA : chao.isSolid() && chao.getFluidState().isEmpty())) return false;
        if (e == Especie.COGUMELO) {
            if (!chao.is(BlockTags.NYLIUM) && (!chao.is(BlockTags.DIRT) || mundo.getRawBrightness(pos, 0) < 5)) return false;
        } else if (e == Especie.MARIPOSA) {      // no End nao ha dia nem chuva
            if (pos.getY() != mundo.getHeight(Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ())) return false;
        } else if (mundo.getLevel().isDay() == (e == Especie.CORUJA) || mundo.getLevel().isRaining() || pos.getY() != mundo.getHeight(Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ())) return false;
        int limite = BichosConfig.numero(BichosConfig.ENFEITES, 8);
        return limite > 0 && mundo.getEntitiesOfClass(Enfeite.class, new AABB(pos).inflate(48.0D, 32.0D, 48.0D)).size() < limite;
    }

    private Bichos() {}
}
