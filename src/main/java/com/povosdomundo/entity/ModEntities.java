package com.povosdomundo.entity;

import com.povosdomundo.PovosDoMundo;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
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

    // guerreiros: um tipo de entidade por classe (WarriorType, gerado por tools/arte)
    public static final Map<WarriorType, RegistryObject<EntityType<RaceWarrior>>> WARRIORS = new EnumMap<>(WarriorType.class);

    static {
        for (WarriorType w : WarriorType.values()) {
            WARRIORS.put(w, ENTITIES.register(w.id, () -> EntityType.Builder.<RaceWarrior>of(
                            (type, level) -> new RaceWarrior(type, level, w), MobCategory.CREATURE)
                    .sized(w.width, w.height)
                    .clientTrackingRange(10)
                    .build(w.id)));
        }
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
        for (WarriorType w : WarriorType.values()) {
            event.put(WARRIORS.get(w).get(), RaceWarrior.createAttributes(w).build());
        }
    }

    private ModEntities() {}
}
