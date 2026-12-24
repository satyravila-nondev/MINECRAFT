package com.povosdomundo.lugares;

import com.povosdomundo.PovosDoMundo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;
import java.util.Map;

/**
 * Ate a v0.52.0 os baus dos povos usavam as tabelas do jogo. Quem ja tem um mundo recebe as novas (tools/arte/baus.py) nos baus que ninguem abriu:
 * a troca acontece na hora em que o jogador abre ou quebra o bau. Bau ja aberto nao tem mais tabela e fica como esta.
 */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class Baus {

    /** povo e tabela antiga, sem "chests/" nem "village/". So a primeira palavra vale para o que nao estiver na lista. */
    private static final Map<String, String> TROCAS = Map.ofEntries(
            Map.entry("goblin", "goblin_saque"), Map.entry("goblin jungle_temple", "goblin_xama"),
            Map.entry("kobold", "kobold_mina"), Map.entry("kobold village_toolsmith", "kobold_forja"),
            Map.entry("lizardfolk", "lizardfolk_pesca"), Map.entry("lizardfolk jungle_temple", "lizardfolk_totem"),
            Map.entry("anao", "anao_casa"), Map.entry("anao village_toolsmith", "anao_forja"),
            Map.entry("elfo", "elfo_casa"),
            Map.entry("orc", "orc_tenda"), Map.entry("orc village_toolsmith", "orc_forja"), Map.entry("orc jungle_temple", "orc_xama"),
            Map.entry("morto", "morto_tumba"), Map.entry("morto stronghold_corridor", "morto_tesouro"), Map.entry("morto stronghold_library", "morto_livros"),
            Map.entry("exilado", "exilado_carga"), Map.entry("exilado stronghold_corridor", "exilado_motor"), Map.entry("exilado end_city_treasure", "exilado_tesouro"));

    /** A tabela nova para um bau desta construcao do mod, ou nulo se ele fica como esta (o covil, por exemplo). */
    @Nullable
    public static ResourceLocation nova(String estrutura, ResourceLocation antiga) {
        if (!antiga.getNamespace().equals("minecraft") || !antiga.getPath().startsWith("chests/")) return null;
        if (estrutura.startsWith("taverna_")) return tabela(estrutura);
        String povo = estrutura.equals("casa_elfica") || estrutura.equals("cidade_elfos") ? "elfo"
                : estrutura.startsWith("cidade_") ? estrutura.substring(7) : estrutura.endsWith("_construcao") ? estrutura.substring(0, estrutura.length() - 11) : "";
        String nome = antiga.getPath().substring(antiga.getPath().lastIndexOf('/') + 1);
        String achada = TROCAS.getOrDefault(povo + " " + nome, TROCAS.get(povo));
        return achada == null ? null : tabela(achada);
    }

    public static ResourceLocation tabela(String nome) {
        return new ResourceLocation(PovosDoMundo.MOD_ID, "chests/" + nome);
    }

    /** Troca a tabela do bau desta posicao, se ele estiver fechado desde que nasceu numa construcao do mod. */
    public static boolean atualizar(ServerLevel mundo, BlockPos pos) {
        if (!(mundo.getBlockEntity(pos) instanceof RandomizableContainerBlockEntity bau)) return false;
        CompoundTag tag = bau.saveWithoutMetadata();
        ResourceLocation antiga = tag.contains("LootTable") ? ResourceLocation.tryParse(tag.getString("LootTable")) : null;
        if (antiga == null || !antiga.getNamespace().equals("minecraft")) return false;
        var registro = mundo.registryAccess().registryOrThrow(Registries.STRUCTURE);
        for (Structure s : mundo.structureManager().getAllStructuresAt(pos).keySet()) {
            ResourceLocation id = registro.getKey(s);
            if (id == null || !id.getNamespace().equals(PovosDoMundo.MOD_ID) || !mundo.structureManager().getStructureAt(pos, s).isValid()) continue;
            ResourceLocation nova = nova(id.getPath(), antiga);
            if (nova == null) continue;
            bau.setLootTable(nova, tag.getLong("LootTableSeed"));
            bau.setChanged();
            return true;
        }
        return false;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void aoAbrir(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel() instanceof ServerLevel mundo) atualizar(mundo, event.getPos());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void aoQuebrar(BlockEvent.BreakEvent event) {
        if (event.getLevel() instanceof ServerLevel mundo) atualizar(mundo, event.getPos());
    }

    private Baus() {}
}
