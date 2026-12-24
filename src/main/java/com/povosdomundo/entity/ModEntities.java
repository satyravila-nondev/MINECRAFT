package com.povosdomundo.entity;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.invocador.EspiritoForja;
import com.povosdomundo.invocador.Invocador;
import com.povosdomundo.invocador.Magia;
import net.minecraft.world.entity.EntityType;
import com.povosdomundo.entity.boss.Axe;
import com.povosdomundo.entity.boss.EsferaGelo;
import com.povosdomundo.entity.boss.FlechaLunar;
import com.povosdomundo.entity.boss.Gancho;
import com.povosdomundo.entity.boss.Lich;
import com.povosdomundo.entity.boss.LoneDruid;
import com.povosdomundo.entity.boss.Mirana;
import com.povosdomundo.entity.boss.UrsoEspiritual;
import com.povosdomundo.entity.boss.Pudge;
import com.povosdomundo.entity.montaria.CervoReal;
import com.povosdomundo.entity.montaria.CorcelOssudo;
import com.povosdomundo.entity.montaria.CrocodiloGigante;
import com.povosdomundo.entity.montaria.Dragonete;
import com.povosdomundo.entity.montaria.LoboGigante;
import com.povosdomundo.entity.montaria.Montaria;
import com.povosdomundo.entity.monster.AranhaCristal;
import com.povosdomundo.entity.monster.Crocodilo;
import com.povosdomundo.entity.monster.Ent;
import com.povosdomundo.entity.monster.Javali;
import com.povosdomundo.entity.monster.JavaliGuerra;
import com.povosdomundo.entity.monster.Troll;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.EnumMap;
import java.util.Map;

@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModEntities {

    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, PovosDoMundo.MOD_ID);

    // nome, raca, largura, altura (hitbox acompanha a escala do modelo)
    public static final RegistryObject<EntityType<RaceVillager>> GOBLIN = register("goblin", Race.GOBLIN, 0.5F, 1.2F);
    public static final RegistryObject<EntityType<RaceVillager>> KOBOLD = register("kobold", Race.KOBOLD, 0.5F, 1.05F);
    public static final RegistryObject<EntityType<RaceVillager>> LIZARDFOLK = register("lizardfolk", Race.LIZARDFOLK, 0.7F, 1.95F);
    public static final RegistryObject<EntityType<RaceVillager>> ANAO = register("anao", Race.ANAO, 0.7F, 1.45F);
    public static final RegistryObject<EntityType<RaceVillager>> ELFO = register("elfo", Race.ELFO, 0.55F, 1.95F);
    public static final RegistryObject<EntityType<RaceVillager>> ORC = register("orc", Race.ORC, 0.8F, 2.0F);
    public static final RegistryObject<EntityType<RaceVillager>> MORTO = register("morto", Race.MORTO, 0.6F, 1.95F);
    public static final RegistryObject<EntityType<RaceVillager>> EXILADO = register("exilado", Race.EXILADO, 0.75F, 2.15F);

    // guerreiros: um tipo de entidade por classe (WarriorType, gerado por tools/arte)
    public static final Map<WarriorType, RegistryObject<EntityType<RaceWarrior>>> WARRIORS = new EnumMap<>(WarriorType.class);

    static {
        for (WarriorType w : WarriorType.values()) {
            WARRIORS.put(w, ENTITIES.register(w.id, () -> EntityType.Builder.<RaceWarrior>of(
                            (type, level) -> new RaceWarrior(type, level, w), categoria(w.race))
                    .sized(w.width, w.height)
                    .clientTrackingRange(10)
                    .build(w.id)));
        }
    }

    // campeoes (chefes das cidades)
    public static final Map<ChampionType, RegistryObject<EntityType<RaceChampion>>> CHAMPIONS = new EnumMap<>(ChampionType.class);

    static {
        for (ChampionType c : ChampionType.values()) {
            CHAMPIONS.put(c, ENTITIES.register(c.id, () -> EntityType.Builder.<RaceChampion>of(
                            (type, level) -> new RaceChampion(type, level, c), categoria(c.base.race))
                    .sized(c.base.width * ChampionType.SCALE, c.base.height * ChampionType.SCALE)
                    .clientTrackingRange(12)
                    .build(c.id)));
        }
    }

    // monstros selvagens: inimigos naturais de cada raca
    public static final RegistryObject<EntityType<Javali>> JAVALI = monster("javali", Javali::new, 1.1F, 1.0F);
    public static final RegistryObject<EntityType<AranhaCristal>> ARANHA_CRISTAL = monster("aranha_cristal", AranhaCristal::new, 1.4F, 0.9F);
    public static final RegistryObject<EntityType<Crocodilo>> CROCODILO = monster("crocodilo", Crocodilo::new, 1.3F, 0.7F);
    public static final RegistryObject<EntityType<Troll>> TROLL = monster("troll", Troll::new, 1.4F, 2.6F);
    /** So nos contratos de fera: luta como o Troll, com corpo proprio. */
    public static final RegistryObject<EntityType<Troll>> RASGA_MONTE = monster("rasga_monte", Troll::new, 1.5F, 2.7F);
    // as outras feras de contrato: lutam como a especie de onde vieram, com corpo proprio
    public static final RegistryObject<EntityType<Javali>> QUEBRA_CERCA = monster("quebra_cerca", Javali::new, 1.1F, 1.0F);
    public static final RegistryObject<EntityType<Crocodilo>> MORDIDA = monster("mordida", Crocodilo::new, 1.3F, 0.7F);
    public static final RegistryObject<EntityType<AranhaCristal>> VIUVA = monster("viuva", AranhaCristal::new, 1.4F, 0.9F);
    public static final RegistryObject<EntityType<Ent>> RAIZ_NEGRA = monster("raiz_negra", Ent::new, 1.0F, 2.9F);
    public static final RegistryObject<EntityType<RaceWarrior>> CONDE = monster("conde", (tipo, mundo) -> new RaceWarrior(tipo, mundo, WarriorType.MORTO_CAVALEIRO), 0.65F, 2.05F);
    public static final RegistryObject<EntityType<Ent>> ENT = monster("ent", Ent::new, 1.0F, 2.9F);

    // montaria dos orcs: nao e um monstro
    public static final RegistryObject<EntityType<JavaliGuerra>> JAVALI_GUERRA = ENTITIES.register("javali_guerra",
            () -> EntityType.Builder.of(JavaliGuerra::new, MobCategory.CREATURE).sized(1.4F, 1.4F).clientTrackingRange(10).build("javali_guerra"));

    // montarias dos outros povos
    public static final RegistryObject<EntityType<LoboGigante>> LOBO_GIGANTE = montaria("lobo_gigante", LoboGigante::new, 1.4F, 1.6F);
    public static final RegistryObject<EntityType<CervoReal>> CERVO_REAL = montaria("cervo_real", CervoReal::new, 1.3F, 1.7F);
    public static final RegistryObject<EntityType<CorcelOssudo>> CORCEL_OSSUDO = montaria("corcel_ossudo", CorcelOssudo::new, 1.4F, 1.6F);

    public static final RegistryObject<EntityType<CrocodiloGigante>> CROCODILO_GIGANTE = montaria("crocodilo_gigante", CrocodiloGigante::new, 1.9F, 1.1F);
    public static final RegistryObject<EntityType<Dragonete>> DRAGONETE = ENTITIES.register("dragonete",
            () -> EntityType.Builder.of(Dragonete::new, MobCategory.CREATURE).sized(1.5F, 1.7F).fireImmune().clientTrackingRange(10).build("dragonete"));

    // bosses da arena, chamados pelos selos (portal/Chamado)
    public static final RegistryObject<EntityType<Pudge>> PUDGE = ENTITIES.register("pudge",
            () -> EntityType.Builder.of(Pudge::new, MobCategory.MONSTER).sized(1.9F, 3.1F).fireImmune().clientTrackingRange(12).build("pudge"));
    public static final RegistryObject<EntityType<Axe>> AXE = ENTITIES.register("axe",
            () -> EntityType.Builder.of(Axe::new, MobCategory.MONSTER).sized(1.6F, 3.3F).fireImmune().clientTrackingRange(12).build("axe"));
    public static final RegistryObject<EntityType<Mirana>> MIRANA = ENTITIES.register("mirana",
            () -> EntityType.Builder.of(Mirana::new, MobCategory.MONSTER).sized(1.9F, 3.2F).fireImmune().clientTrackingRange(12).build("mirana"));
    public static final RegistryObject<EntityType<FlechaLunar>> FLECHA_LUNAR = ENTITIES.register("flecha_lunar",
            () -> EntityType.Builder.<FlechaLunar>of(FlechaLunar::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(8).updateInterval(20).build("flecha_lunar"));
    public static final RegistryObject<EntityType<LoneDruid>> LONE_DRUID = ENTITIES.register("lone_druid",
            () -> EntityType.Builder.of(LoneDruid::new, MobCategory.MONSTER).sized(1.2F, 2.9F).fireImmune().clientTrackingRange(12).build("lone_druid"));
    public static final RegistryObject<EntityType<UrsoEspiritual>> URSO_ESPIRITUAL = ENTITIES.register("urso_espiritual",
            () -> EntityType.Builder.of(UrsoEspiritual::new, MobCategory.MISC).sized(2.0F, 2.1F).fireImmune().noSave().clientTrackingRange(10).build("urso_espiritual"));
    public static final RegistryObject<EntityType<Lich>> LICH = ENTITIES.register("lich",
            () -> EntityType.Builder.of(Lich::new, MobCategory.MONSTER).sized(1.5F, 3.6F).fireImmune().immuneTo(net.minecraft.world.level.block.Blocks.POWDER_SNOW).clientTrackingRange(12).build("lich"));
    public static final RegistryObject<EntityType<EsferaGelo>> ESFERA_GELO = ENTITIES.register("esfera_gelo",
            () -> EntityType.Builder.<EsferaGelo>of(EsferaGelo::new, MobCategory.MISC).sized(0.9F, 0.9F).noSave().noSummon().clientTrackingRange(8).updateInterval(1).build("esfera_gelo"));
    // boss final, chamado no altar (invocador/AltarPovosBlock)
    public static final RegistryObject<EntityType<Invocador>> INVOCADOR = ENTITIES.register("invocador",
            () -> EntityType.Builder.of(Invocador::new, MobCategory.MONSTER).sized(1.1F, 2.9F).fireImmune().immuneTo(net.minecraft.world.level.block.Blocks.POWDER_SNOW).clientTrackingRange(12).build("invocador"));
    // dono do covil, sai do ninho (covil/NinhoBlock). Alcance curto: a barra dele nao aparece para quem passa la em cima
    public static final RegistryObject<EntityType<com.povosdomundo.entity.boss.Guardiao>> GUARDIAO_CAVERNA = ENTITIES.register("guardiao_caverna",
            () -> EntityType.Builder.of(com.povosdomundo.entity.boss.Guardiao::new, MobCategory.MONSTER).sized(2.4F, 3.6F).fireImmune().clientTrackingRange(4).build("guardiao_caverna"));
    public static final RegistryObject<EntityType<Magia>> MAGIA = ENTITIES.register("magia",
            () -> EntityType.Builder.<Magia>of(Magia::new, MobCategory.MISC).sized(0.5F, 0.5F).fireImmune().noSave().noSummon().clientTrackingRange(8).updateInterval(1).build("magia"));
    public static final RegistryObject<EntityType<EspiritoForja>> ESPIRITO_FORJA = ENTITIES.register("espirito_forja",
            () -> EntityType.Builder.of(EspiritoForja::new, MobCategory.MONSTER).sized(0.5F, 1.35F).fireImmune().noSave().clientTrackingRange(8).build("espirito_forja"));
    public static final RegistryObject<EntityType<Gancho>> GANCHO = ENTITIES.register("gancho",
            () -> EntityType.Builder.<Gancho>of(Gancho::new, MobCategory.MISC).sized(0.5F, 0.5F).noSave().noSummon().clientTrackingRange(8).updateInterval(1).build("gancho"));

    // guardioes da mata
    public static final RegistryObject<EntityType<com.povosdomundo.mata.CascoIlha>> CASCO_ILHA = ENTITIES.register("casco_ilha",
            () -> EntityType.Builder.of(com.povosdomundo.mata.CascoIlha::new, MobCategory.MISC).sized(6.0F, 10.0F).fireImmune().clientTrackingRange(12).updateInterval(2).build("casco_ilha"));

    public static final RegistryObject<EntityType<com.povosdomundo.mata.Curupira>> CURUPIRA = ENTITIES.register("curupira",
            () -> EntityType.Builder.of(com.povosdomundo.mata.Curupira::new, MobCategory.MISC).sized(0.8F, 1.7F).fireImmune().noSave().clientTrackingRange(8).build("curupira"));
    public static final RegistryObject<EntityType<com.povosdomundo.mata.Boitata>> BOITATA = ENTITIES.register("boitata",
            () -> EntityType.Builder.of(com.povosdomundo.mata.Boitata::new, MobCategory.MONSTER).sized(1.2F, 1.2F).fireImmune().clientTrackingRange(10).updateInterval(1).build("boitata"));

    /** Nasce pequeno e cresce com o que come: o tamanho vem do estagio. */
    public static final RegistryObject<EntityType<com.povosdomundo.devorador.Devorador>> DEVORADOR = ENTITIES.register("devorador",
            () -> EntityType.Builder.of(com.povosdomundo.devorador.Devorador::new, MobCategory.MONSTER).sized(1.2F, 1.3F).clientTrackingRange(12).build("devorador"));

    // bichos de caca e de amizade
    public static final RegistryObject<EntityType<com.povosdomundo.fera.Auroque>> AUROQUE = ENTITIES.register("auroque",
            () -> EntityType.Builder.of(com.povosdomundo.fera.Auroque::new, MobCategory.CREATURE).sized(1.7F, 1.9F).immuneTo(net.minecraft.world.level.block.Blocks.POWDER_SNOW).clientTrackingRange(10).build("auroque"));
    public static final RegistryObject<EntityType<com.povosdomundo.fera.LebreGalhada>> LEBRE_GALHADA = ENTITIES.register("lebre_galhada",
            () -> EntityType.Builder.of(com.povosdomundo.fera.LebreGalhada::new, MobCategory.CREATURE).sized(0.6F, 0.8F).clientTrackingRange(8).build("lebre_galhada"));
    public static final RegistryObject<EntityType<com.povosdomundo.fera.Capivara>> CAPIVARA = ENTITIES.register("capivara",
            () -> EntityType.Builder.of(com.povosdomundo.fera.Capivara::new, MobCategory.CREATURE).sized(1.0F, 1.1F).clientTrackingRange(10).build("capivara"));

    // ferramentas dos povos
    public static final RegistryObject<EntityType<com.povosdomundo.ferramentas.Boneco>> BONECO_SUCATA = ENTITIES.register("boneco_sucata",
            () -> EntityType.Builder.of(com.povosdomundo.ferramentas.Boneco::new, MobCategory.MISC).sized(0.7F, 1.9F).clientTrackingRange(8).build("boneco_sucata"));
    public static final RegistryObject<EntityType<com.povosdomundo.colecionador.Colecionador>> COLECIONADOR = ENTITIES.register("colecionador",
            () -> EntityType.Builder.of(com.povosdomundo.colecionador.Colecionador::new, MobCategory.MISC).sized(0.7F, 2.1F).clientTrackingRange(8).build("colecionador"));
    public static final RegistryObject<EntityType<com.povosdomundo.ferramentas.Boleadeira>> BOLEADEIRA = ENTITIES.register("boleadeira",
            () -> EntityType.Builder.<com.povosdomundo.ferramentas.Boleadeira>of(com.povosdomundo.ferramentas.Boleadeira::new, MobCategory.MISC).sized(0.5F, 0.25F).clientTrackingRange(6).updateInterval(5).build("boleadeira"));
    public static final RegistryObject<EntityType<com.povosdomundo.ferramentas.Corda>> CORDA = ENTITIES.register("corda",
            () -> EntityType.Builder.<com.povosdomundo.ferramentas.Corda>of(com.povosdomundo.ferramentas.Corda::new, MobCategory.MISC).sized(0.3F, 0.3F).noSave().noSummon().clientTrackingRange(8).updateInterval(1).build("corda"));

    private static MobCategory categoria(Race raca) {
        return raca.hostil() ? MobCategory.MONSTER : MobCategory.CREATURE;
    }

    private static <T extends Montaria> RegistryObject<EntityType<T>> montaria(String name, EntityType.EntityFactory<T> factory, float width, float height) {
        return ENTITIES.register(name, () -> EntityType.Builder.of(factory, MobCategory.CREATURE)
                .sized(width, height).clientTrackingRange(10).build(name));
    }

    private static <T extends Mob> RegistryObject<EntityType<T>> monster(String name, EntityType.EntityFactory<T> factory,
                                                                          float width, float height) {
        return ENTITIES.register(name, () -> EntityType.Builder.of(factory, MobCategory.MONSTER)
                .sized(width, height).clientTrackingRange(10).build(name));
    }

    private static RegistryObject<EntityType<RaceVillager>> register(String name, Race race, float width, float height) {
        return ENTITIES.register(name, () -> EntityType.Builder.<RaceVillager>of(
                        (type, level) -> new RaceVillager(type, level, race), MobCategory.CREATURE)
                .sized(width, height)
                .clientTrackingRange(10)
                .build(name));
    }

    @SubscribeEvent
    public static void onAttributes(EntityAttributeCreationEvent event) {
        event.put(GOBLIN.get(), RaceVillager.createAttributes().build());
        event.put(KOBOLD.get(), RaceVillager.createAttributes().build());
        event.put(LIZARDFOLK.get(), RaceVillager.createAttributes().build());
        event.put(ANAO.get(), RaceVillager.createAttributes().build());
        event.put(ELFO.get(), RaceVillager.createAttributes().build());
        event.put(ORC.get(), RaceVillager.createAttributes().build());
        event.put(MORTO.get(), RaceVillager.createAttributes().build());
        event.put(EXILADO.get(), RaceVillager.createAttributes().build());
        for (WarriorType w : WarriorType.values()) {
            event.put(WARRIORS.get(w).get(), RaceWarrior.createAttributes(w).build());
        }
        for (ChampionType c : ChampionType.values()) {
            event.put(CHAMPIONS.get(c).get(), RaceChampion.createAttributes(c).build());
        }
        event.put(JAVALI.get(), Javali.createAttributes().build());
        event.put(ARANHA_CRISTAL.get(), AranhaCristal.createAttributes().build());
        event.put(CROCODILO.get(), Crocodilo.createAttributes().build());
        event.put(TROLL.get(), Troll.createAttributes().build());
        event.put(RASGA_MONTE.get(), Troll.createAttributes().build());
        event.put(QUEBRA_CERCA.get(), Javali.createAttributes().build());
        event.put(MORDIDA.get(), Crocodilo.createAttributes().build());
        event.put(VIUVA.get(), AranhaCristal.createAttributes().build());
        event.put(RAIZ_NEGRA.get(), Ent.createAttributes().build());
        event.put(CONDE.get(), RaceWarrior.createAttributes(WarriorType.MORTO_CAVALEIRO).build());
        event.put(ENT.get(), Ent.createAttributes().build());
        event.put(AXE.get(), Axe.createAttributes().build());
        event.put(MIRANA.get(), Mirana.createAttributes().build());
        event.put(LONE_DRUID.get(), LoneDruid.createAttributes().build());
        event.put(URSO_ESPIRITUAL.get(), UrsoEspiritual.createAttributes().build());
        event.put(LICH.get(), Lich.createAttributes().build());
        event.put(INVOCADOR.get(), Invocador.createAttributes().build());
        event.put(ESPIRITO_FORJA.get(), EspiritoForja.createAttributes().build());
        event.put(GUARDIAO_CAVERNA.get(), com.povosdomundo.entity.boss.Guardiao.createAttributes().build());
        event.put(CASCO_ILHA.get(), com.povosdomundo.mata.CascoIlha.createAttributes().build());
        event.put(DEVORADOR.get(), com.povosdomundo.devorador.Devorador.createAttributes().build());
        event.put(AUROQUE.get(), com.povosdomundo.fera.Auroque.createAttributes().build());
        event.put(LEBRE_GALHADA.get(), com.povosdomundo.fera.LebreGalhada.createAttributes().build());
        event.put(CAPIVARA.get(), com.povosdomundo.fera.Capivara.createAttributes().build());
        event.put(CURUPIRA.get(), com.povosdomundo.mata.Curupira.createAttributes().build());
        event.put(BOITATA.get(), com.povosdomundo.mata.Boitata.createAttributes().build());
        event.put(BONECO_SUCATA.get(), com.povosdomundo.ferramentas.Boneco.createAttributes().build());
        event.put(COLECIONADOR.get(), com.povosdomundo.colecionador.Colecionador.createAttributes().build());
        event.put(PUDGE.get(), Pudge.createAttributes().build());
        event.put(JAVALI_GUERRA.get(), JavaliGuerra.createAttributes().build());
        event.put(LOBO_GIGANTE.get(), LoboGigante.createAttributes().build());
        event.put(CERVO_REAL.get(), CervoReal.createAttributes().build());
        event.put(CORCEL_OSSUDO.get(), CorcelOssudo.createAttributes().build());
        event.put(CROCODILO_GIGANTE.get(), CrocodiloGigante.createAttributes().build());
        event.put(DRAGONETE.get(), Dragonete.createAttributes().build());
    }

    @SubscribeEvent
    public static void onSpawnPlacements(SpawnPlacementRegisterEvent event) {
        monsterRules(event, JAVALI.get());
        monsterRules(event, ARANHA_CRISTAL.get());
        monsterRules(event, TROLL.get());
        monsterRules(event, ENT.get());
        event.register(BOITATA.get(), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, com.povosdomundo.mata.Boitata::podeNascer, SpawnPlacementRegisterEvent.Operation.REPLACE);
        for (EntityType<? extends Montaria> montaria : java.util.List.of(LOBO_GIGANTE.get(), CERVO_REAL.get())) {
            event.register(montaria, SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    Animal::checkAnimalSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
        }
        for (EntityType<? extends Animal> bicho : java.util.List.of(AUROQUE.get(), LEBRE_GALHADA.get())) {      // na neve tambem
            event.register(bicho, SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    (type, level, reason, pos, random) -> level.getBlockState(pos.below()).isSolid() && level.getRawBrightness(pos, 0) > 8, SpawnPlacementRegisterEvent.Operation.REPLACE);
        }
        event.register(CAPIVARA.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> level.getBlockState(pos.below()).isSolid() && level.getRawBrightness(pos, 0) > 8, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(CROCODILO_GIGANTE.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,      // vive na lama, nao so na grama
                (type, level, reason, pos, random) -> level.getBlockState(pos.below()).isSolid() && level.getRawBrightness(pos, 0) > 8,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
        // guerreiros de povos hostis surgem no escuro, como os zumbis
        for (WarriorType w : WarriorType.values()) {
            if (!w.race.hostil()) continue;
            event.register(WARRIORS.get(w).get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    (type, level, reason, pos, random) -> level.getDifficulty() != Difficulty.PEACEFUL
                            && Monster.isDarkEnoughToSpawn(level, pos, random) && Mob.checkMobSpawnRules(type, level, reason, pos, random),
                    SpawnPlacementRegisterEvent.Operation.REPLACE);
        }
        // o crocodilo aparece de dia tambem (vive no pantano), mas so na terra firme
        event.register(CROCODILO.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> level.getBlockState(pos.below()).isSolid(),
                SpawnPlacementRegisterEvent.Operation.REPLACE);
    }

    private static <T extends Monster> void monsterRules(SpawnPlacementRegisterEvent event, EntityType<T> type) {
        event.register(type, SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
    }

    private ModEntities() {}
}
