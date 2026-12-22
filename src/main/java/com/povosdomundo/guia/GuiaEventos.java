package com.povosdomundo.guia;

import com.povosdomundo.Config;
import com.povosdomundo.ModItems;
import com.povosdomundo.PovosDoMundo;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Entrega o livro guia uma unica vez, na primeira entrada do jogador no mundo. */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class GuiaEventos {

    private static final String RECEBEU = "PovosRecebeuGuia";

    @SubscribeEvent
    public static void aoEntrar(PlayerEvent.PlayerLoggedInEvent event) {
        if (Config.GUIDE_ON_FIRST_JOIN.get()) entregar(event.getEntity());
    }

    public static void entregar(Player player) {
        CompoundTag dados = player.getPersistentData();
        CompoundTag salvos = dados.getCompound(Player.PERSISTED_NBT_TAG);      // sobrevive a morte
        if (salvos.getBoolean(RECEBEU)) return;
        salvos.putBoolean(RECEBEU, true);
        dados.put(Player.PERSISTED_NBT_TAG, salvos);
        player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.LIVRO_DOS_POVOS.get()));
    }

    private GuiaEventos() {}
}
