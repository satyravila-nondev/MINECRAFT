package com.povosdomundo;

import com.povosdomundo.entity.ModEntities;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

@Mod(PovosDoMundo.MOD_ID)
public class PovosDoMundo {

    public static final String MOD_ID = "povosdomundo";

    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);

    public static final RegistryObject<CreativeModeTab> MAIN_TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.povosdomundo"))
            .icon(() -> new ItemStack(ModItems.EMBLEMA_ELFO.get()))
            .displayItems((params, output) -> {
                ModItems.ITEMS.getEntries().forEach(item -> output.accept(item.get()));
                com.povosdomundo.moeda.Moedas.ITENS.getEntries().forEach(item -> output.accept(item.get()));
                output.accept(com.povosdomundo.vila.MarcoBlock.MARCO.get());
                com.povosdomundo.forja.Forja.ITENS.getEntries().forEach(item -> output.accept(item.get()));
                com.povosdomundo.invocador.Altar.ITENS.getEntries().forEach(item -> output.accept(item.get()));
                com.povosdomundo.ferramentas.Ferramentas.ITENS.getEntries().forEach(item -> output.accept(item.get()));
                com.povosdomundo.mata.Mata.ITENS.getEntries().forEach(item -> output.accept(item.get()));
                com.povosdomundo.devorador.Devoradores.ITENS.getEntries().forEach(item -> output.accept(item.get()));
                com.povosdomundo.cozinha.Cozinha.ITENS.getEntries().forEach(item -> output.accept(item.get()));
                com.povosdomundo.bicho.Bichos.ITENS.getEntries().forEach(item -> output.accept(item.get()));
                com.povosdomundo.fera.Feras.ITENS.getEntries().forEach(item -> output.accept(item.get()));
                com.povosdomundo.covil.Covil.ITENS.getEntries().forEach(item -> output.accept(item.get()));
                com.povosdomundo.colecionador.Colecoes.ITENS.getEntries().forEach(item -> output.accept(item.get()));
                com.povosdomundo.alfa.Alfas.especies().keySet().forEach(e -> output.accept(com.povosdomundo.alfa.TrofeuBlock.de(e, 2.0F, "")));
                com.povosdomundo.lugares.Naves.ITENS.getEntries().forEach(item -> output.accept(item.get()));
                com.povosdomundo.portal.Portal.ITENS.getEntries().forEach(item -> output.accept(item.get()));
            })
            .build());

    public PovosDoMundo() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.ITEMS.register(modBus);
        Sons.todos().register(modBus);
        ModEntities.ENTITIES.register(modBus);
        com.povosdomundo.cartas.Cartas.iniciar(modBus);
        com.povosdomundo.forja.Forja.iniciar(modBus);
        com.povosdomundo.portal.Portal.iniciar(modBus);
        com.povosdomundo.invocador.Altar.iniciar(modBus);
        com.povosdomundo.lugares.Chegada.iniciar();
        com.povosdomundo.lugares.Naves.iniciar(modBus);
        com.povosdomundo.reputacao.Rede.iniciar();
        com.povosdomundo.reputacao.QuadroBlock.BLOCOS.register(modBus);
        com.povosdomundo.vila.MarcoBlock.iniciar(modBus);
        com.povosdomundo.assobio.RedeAssobio.iniciar();
        com.povosdomundo.alfa.Alfas.iniciar(modBus);
        com.povosdomundo.covil.Covil.iniciar(modBus);
        com.povosdomundo.colecionador.Colecoes.iniciar(modBus);
        com.povosdomundo.ferramentas.Ferramentas.iniciar(modBus);
        com.povosdomundo.mata.Mata.iniciar(modBus);
        com.povosdomundo.fera.Feras.iniciar(modBus);
        com.povosdomundo.contrato.Contratos.iniciar(modBus);
        com.povosdomundo.rival.Rivais.iniciar(modBus);
        com.povosdomundo.cozinha.Cozinha.iniciar(modBus);
        com.povosdomundo.bicho.Bichos.iniciar(modBus);
        com.povosdomundo.moeda.Moedas.iniciar(modBus);
        com.povosdomundo.devorador.Devoradores.iniciar(modBus);
        com.povosdomundo.mina.Veio.iniciar(modBus);
        ModItems.EFEITOS.register(modBus);
        TABS.register(modBus);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        // Eventos de jogo e de cliente sao registrados via @Mod.EventBusSubscriber
    }
}
