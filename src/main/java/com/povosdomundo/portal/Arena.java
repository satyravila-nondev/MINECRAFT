package com.povosdomundo.portal;

import com.povosdomundo.PovosDoMundo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.FillBucketEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Dimensao da arena: uma ilha no vazio, montada na primeira visita. Ninguem quebra nem constroi nela (menos no criativo),
 * e quem cai volta para o centro. A planta fica em tools/arte/portal_arena.py.
 */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class Arena {

    public static final ResourceKey<Level> DIMENSAO = ResourceKey.create(Registries.DIMENSION, new ResourceLocation(PovosDoMundo.MOD_ID, "arena"));
    /** Centro do piso da praca. */
    public static final BlockPos CENTRO = new BlockPos(0, 100, 0);
    /** Quanto a rocha desce abaixo do piso; o mesmo FUNDO de portal_arena.py. */
    private static final int FUNDO = 24;
    /** Aumentar quando a planta mudar: a ilha e montada de novo por cima. */
    private static final int PLANTA = 1;
    private static final Vec3 CHEGADA = new Vec3(1.0D, CENTRO.getY() + 1.0D, 20.5D);
    private static final float DANO_DA_QUEDA = 6.0F;

    private static final String NBT_VOLTA = PovosDoMundo.MOD_ID + ":volta_arena", NBT_VENCIDOS = PovosDoMundo.MOD_ID + ":portoes_vencidos";

    // ------------------------------------------------------------------ travessia
    /** Chamado de dentro do movimento do jogador; a troca de dimensao espera o proximo passo do servidor. */
    static void atravessar(ServerPlayer jogador) {
        jogador.setPortalCooldown();
        MinecraftServer servidor = jogador.getServer();
        if (servidor == null) return;
        servidor.tell(new TickTask(servidor.getTickCount(), () -> {
            if (jogador.isRemoved() || !jogador.isAlive()) return;
            if (jogador.level().dimension() == DIMENSAO) sair(jogador);
            else entrar(jogador);
        }));
    }

    public static void entrar(ServerPlayer jogador) {
        ServerLevel arena = jogador.server.getLevel(DIMENSAO);
        if (arena == null) return;
        if (jogador.level() != arena) {
            CompoundTag volta = new CompoundTag();
            volta.putString("mundo", jogador.level().dimension().location().toString());
            volta.putDouble("x", jogador.getX());
            volta.putDouble("y", jogador.getY());
            volta.putDouble("z", jogador.getZ());
            volta.putFloat("giro", jogador.getYRot());
            guardado(jogador).put(NBT_VOLTA, volta);
        }
        montar(arena);
        levar(jogador, arena, CHEGADA, 180.0F);
    }

    public static void sair(ServerPlayer jogador) {
        CompoundTag volta = guardado(jogador).getCompound(NBT_VOLTA);
        ResourceLocation id = ResourceLocation.tryParse(volta.getString("mundo"));
        ServerLevel mundo = id == null || !volta.contains("x") ? null : jogador.server.getLevel(ResourceKey.create(Registries.DIMENSION, id));
        if (mundo == null) {
            mundo = jogador.server.overworld();
            levar(jogador, mundo, Vec3.atBottomCenterOf(mundo.getSharedSpawnPos()), 0.0F);
        } else {
            levar(jogador, mundo, new Vec3(volta.getDouble("x"), volta.getDouble("y"), volta.getDouble("z")), volta.getFloat("giro"));
        }
    }

    private static void levar(ServerPlayer jogador, ServerLevel mundo, Vec3 pos, float giro) {
        jogador.setDeltaMovement(Vec3.ZERO);
        jogador.fallDistance = 0.0F;
        jogador.teleportTo(mundo, pos.x, pos.y, pos.z, giro, 0.0F);
        jogador.setPortalCooldown();
        mundo.playSound(null, jogador.blockPosition(), SoundEvents.PORTAL_TRAVEL, SoundSource.PLAYERS, 0.25F, 1.2F);
    }

    /** O que fica com o jogador mesmo depois de morrer. */
    private static CompoundTag guardado(Player jogador) {
        CompoundTag tudo = jogador.getPersistentData();
        if (!tudo.contains(Player.PERSISTED_NBT_TAG)) tudo.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
        return tudo.getCompound(Player.PERSISTED_NBT_TAG);
    }

    /** Quantos portoes este jogador ja venceu, em ordem. */
    public static int vencidos(Player jogador) {
        return guardado(jogador).getInt(NBT_VENCIDOS);
    }

    /** Anota a vitoria. So conta em ordem, e so a primeira vez devolve verdadeiro. */
    public static boolean vencer(Player jogador, int portao) {
        if (vencidos(jogador) != portao - 1) return false;
        guardado(jogador).putInt(NBT_VENCIDOS, portao);
        return true;
    }

    // ------------------------------------------------------------------ ilha
    public static void montar(ServerLevel arena) {
        Estado estado = arena.getDataStorage().computeIfAbsent(Estado::ler, Estado::new, PovosDoMundo.MOD_ID + "_arena");
        if (estado.planta >= PLANTA) return;
        var modelo = arena.getStructureManager().getOrCreate(new ResourceLocation(PovosDoMundo.MOD_ID, "arena"));
        BlockPos canto = CENTRO.offset(-modelo.getSize().getX() / 2, -FUNDO, -modelo.getSize().getZ() / 2);
        modelo.placeInWorld(arena, canto, canto, new StructurePlaceSettings().setKnownShape(true), arena.getRandom(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        estado.planta = PLANTA;
        estado.setDirty();
    }

    private static final class Estado extends SavedData {
        private int planta;

        private static Estado ler(CompoundTag nbt) {
            Estado e = new Estado();
            e.planta = nbt.getInt("planta");
            return e;
        }

        @Override
        public CompoundTag save(CompoundTag nbt) {
            nbt.putInt("planta", planta);
            return nbt;
        }
    }

    // ------------------------------------------------------------------ regras do lugar
    @SubscribeEvent
    public static void aoCair(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer jogador) || jogador.isSpectator()
                || !jogador.isAlive() || jogador.level().dimension() != DIMENSAO || jogador.getY() > CENTRO.getY() - FUNDO - 16) return;
        levar(jogador, jogador.serverLevel(), CHEGADA, 180.0F);
        // machuca, mas nunca mata: morrer no vazio perderia os itens
        if (!jogador.getAbilities().invulnerable) jogador.setHealth(Math.max(1.0F, jogador.getHealth() - DANO_DA_QUEDA));
    }

    private static boolean protegida(net.minecraft.world.level.LevelAccessor mundo, @javax.annotation.Nullable net.minecraft.world.entity.Entity quem) {
        return mundo instanceof Level l && l.dimension() == DIMENSAO && !(quem instanceof Player p && p.isCreative());
    }

    @SubscribeEvent
    public static void aoQuebrar(BlockEvent.BreakEvent event) {
        if (protegida(event.getLevel(), event.getPlayer())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void aoColocar(BlockEvent.EntityPlaceEvent event) {
        if (protegida(event.getLevel(), event.getEntity())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void aoUsarBalde(FillBucketEvent event) {
        if (protegida(event.getLevel(), event.getEntity())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void aoExplodir(ExplosionEvent.Detonate event) {
        if (protegida(event.getLevel(), null)) event.getAffectedBlocks().clear();
    }

    private Arena() {}
}
