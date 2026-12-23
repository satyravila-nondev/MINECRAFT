package com.povosdomundo.ferramentas;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.Sons;
import com.povosdomundo.entity.Race;
import com.povosdomundo.entity.RaceWarrior;
import com.povosdomundo.guerra.Ataque;
import com.povosdomundo.reputacao.Nivel;
import com.povosdomundo.reputacao.Reputacao;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Locale;

/** O que o jogador ja aprendeu a montar. Depois de aprendido, nao se perde, mesmo que a amizade acabe. */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class Aprendizado {

    private static final String CAIXA = "PovosAprendeu";

    private static String chave(Race povo) {
        return povo.name().toLowerCase(Locale.ROOT);
    }

    public static boolean sabe(Player p, Race povo) {
        return Reputacao.caixa(p, CAIXA).getBoolean(chave(povo));
    }

    /** Na primeira vez, avisa e destranca a receita no livro da bancada. */
    public static void ensinar(ServerPlayer p, Race povo) {
        CompoundTag c = Reputacao.caixa(p, CAIXA);
        if (c.getBoolean(chave(povo))) return;
        c.putBoolean(chave(povo), true);
        ItemStack oque = new ItemStack(Ferramentas.de(povo));
        ResourceLocation receita = ForgeRegistries.ITEMS.getKey(oque.getItem());
        p.awardRecipesByKey(new ResourceLocation[]{receita});
        p.sendSystemMessage(Ferramentas.texto(povo.hostil() ? "coveiro_ensinou" : "ensinou", Ataque.povo(povo), oque.getHoverName().copy().withStyle(ChatFormatting.AQUA)).withStyle(ChatFormatting.GOLD));
        p.playNotifySound(Sons.de(povo).ambiente(), SoundSource.NEUTRAL, 1.0F, 1.1F);
    }

    /** Quem ja era amigo antes desta versao aprende ao entrar. */
    @SubscribeEvent
    public static void aoEntrar(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) conferir(p);
    }

    public static void conferir(ServerPlayer p) {
        for (Race r : Race.values()) if (!r.hostil() && Reputacao.nivel(p, r).ordinal() >= Nivel.AMIGO.ordinal()) ensinar(p, r);
    }

    /** Os guerreiros mortos-vivos as vezes carregam um mapa. */
    @SubscribeEvent
    public static void aoCair(LivingDropsEvent event) {
        if (!event.isRecentlyHit() || !(event.getEntity() instanceof RaceWarrior w) || !w.hostil() || w.getRandom().nextDouble() >= FerramentasConfig.MAPA_CHANCE.get()) return;
        event.getDrops().add(new ItemEntity(w.level(), w.getX(), w.getY(0.5D), w.getZ(), new ItemStack(Ferramentas.MAPA.get())));
    }

    private Aprendizado() {}
}
