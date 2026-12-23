package com.povosdomundo.forja;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.cartas.Encaixes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.function.DoubleUnaryOperator;

/** A Forja dos Povos: registro do bloco e o efeito dos niveis de {@link Melhoria} nas armas, flechas e armaduras. */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class Forja {

    public static final DeferredRegister<Item> ITENS = DeferredRegister.create(ForgeRegistries.ITEMS, PovosDoMundo.MOD_ID);
    private static final DeferredRegister<Block> BLOCOS = DeferredRegister.create(ForgeRegistries.BLOCKS, PovosDoMundo.MOD_ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, PovosDoMundo.MOD_ID);

    public static final RegistryObject<Block> BLOCO = BLOCOS.register("forja_povos",
            () -> new ForjaBlock(BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).strength(4.0F, 12.0F).sound(SoundType.DEEPSLATE_BRICKS).lightLevel(s -> 11).noOcclusion()));
    public static final RegistryObject<MenuType<ForjaMenu>> MENU = MENUS.register("forja_povos", () -> new MenuType<>(ForjaMenu::new, FeatureFlags.DEFAULT_FLAGS));

    static {
        ITENS.register("forja_povos", () -> new BlockItem(BLOCO.get(), new Item.Properties()));
    }

    public static void iniciar(IEventBus modBus) {
        ITENS.register(modBus);
        BLOCOS.register(modBus);
        MENUS.register(modBus);
    }

    /** O bonus entra no proprio numero da arma ou da peca, para a descricao mostrar o total. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void aoCalcularAtributos(ItemAttributeModifierEvent event) {
        ItemStack item = event.getItemStack();
        if (!item.hasTag() || !Melhoria.aceita(item) || event.getSlotType() != Encaixes.espaco(item)) return;
        Melhoria.Nivel n = Melhoria.atual(item);
        if (n == null) return;
        if (!Encaixes.ehPeca(item)) {
            // o jogador tem 1 de dano sem nada na mao, e esse 1 faz parte do numero que a arma mostra
            trocar(event, Attributes.ATTACK_DAMAGE, v -> (v + 1.0D) * (1.0D + n.dano()) - 1.0D);
        } else if (!Melhoria.escudo(item)) {
            trocar(event, Attributes.ARMOR, v -> v + n.armadura());
        }
    }

    private static void trocar(ItemAttributeModifierEvent event, Attribute atributo, DoubleUnaryOperator conta) {
        for (AttributeModifier m : new ArrayList<>(event.getOriginalModifiers().get(atributo))) {
            if (m.getOperation() != AttributeModifier.Operation.ADDITION) continue;
            event.removeModifier(atributo, m);
            event.addModifier(atributo, new AttributeModifier(m.getId(), m.getName(), conta.applyAsDouble(m.getAmount()), m.getOperation()));
            return;
        }
    }

    /** Arcos e bestas: o nivel vai para a flecha no disparo. */
    @SubscribeEvent
    public static void aoDisparar(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || event.loadedFromDisk()) return;
        if (!(event.getEntity() instanceof AbstractArrow flecha) || !(flecha.getOwner() instanceof LivingEntity dono)) return;
        ItemStack arco = dono.getMainHandItem().getItem() instanceof ProjectileWeaponItem ? dono.getMainHandItem() : dono.getOffhandItem();
        if (!(arco.getItem() instanceof ProjectileWeaponItem) || !Melhoria.aceita(arco)) return;
        double fator = Melhoria.fatorDeDano(arco);
        if (fator > 1.0D) flecha.setBaseDamage(flecha.getBaseDamage() * fator);
    }

    private Forja() {}
}
