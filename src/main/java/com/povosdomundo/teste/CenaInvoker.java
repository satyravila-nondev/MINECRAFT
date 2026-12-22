package com.povosdomundo.teste;

import com.povosdomundo.ModItems;
import com.povosdomundo.entity.ModEntities;
import com.povosdomundo.entity.WarriorType;
import com.povosdomundo.invocador.Altar;
import com.povosdomundo.invocador.AltarPovosBlock;
import com.povosdomundo.invocador.Feitico;
import com.povosdomundo.invocador.Invocador;
import com.povosdomundo.invocador.Magia;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

import java.util.HashMap;
import java.util.Map;

/** Fotos do altar, do ritual e de cada magia do Invoker, em campo aberto e de dia. */
final class CenaInvoker {

    private static final int X = 1400, Z = 1400;
    private static final Map<String, Integer> VISTAS = new HashMap<>();
    private static Invocador boss;
    private static Mob alvo;

    private static int chao(ServerLevel m) {
        m.getChunk(X >> 4, Z >> 4);
        return m.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, X, Z);
    }

    static void altar(ServerPlayer p) {
        ServerLevel m = p.serverLevel();
        m.setDayTime(5000L);
        m.setWeatherParameters(24000, 0, false, false);
        int y = chao(m);
        m.setBlock(new BlockPos(X, y, Z), Altar.BLOCO.get().defaultBlockState(), 3);
        p.setGameMode(GameType.CREATIVE);
        p.getInventory().clearContent();
        p.teleportTo(m, X + 0.5D, y, Z - 2.7D, 0.0F, 22.0F);
    }

    static void ritual(ServerPlayer p) {
        ServerLevel m = p.serverLevel();
        BlockPos b = new BlockPos(X, chao(m) - 1, Z);
        for (var e : AltarPovosBlock.emblemas()) p.getInventory().add(new ItemStack(e));
        p.displayClientMessage(AltarPovosBlock.tocar(m, b, p, new ItemStack(ModItems.TESTEMUNHO_LICH.get())), true);
        p.setGameMode(GameType.SPECTATOR);
        p.teleportTo(m, X + 0.5D, b.getY() + 2.2D, Z - 8.0D, 0.0F, 2.0F);
    }

    private static void montar(ServerPlayer p) {
        ServerLevel m = p.serverLevel();
        if (alvo != null) return;
        for (var e : m.getEntitiesOfClass(Invocador.class, new AABB(new BlockPos(X, 0, Z)).inflate(300.0D))) e.discard();
        m.setBlock(new BlockPos(X, chao(m) - 1, Z), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
        int y = chao(m);
        boss = ModEntities.INVOCADOR.get().create(m);
        boss.setNoAi(true);
        boss.moveTo(X - 4.5D, y, Z + 0.5D, -90.0F, 0.0F);
        m.addFreshEntity(boss);
        alvo = ModEntities.WARRIORS.get(WarriorType.ORC_BERSERKER).get().create(m);
        alvo.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000.0D);
        alvo.setNoAi(true);
        m.addFreshEntity(alvo);
    }

    static void frente(ServerPlayer p) {
        montar(p);
        boss.setYBodyRot(180.0F);
        boss.setYHeadRot(180.0F);
        boss.setYRot(180.0F);
        p.teleportTo(p.serverLevel(), boss.getX(), boss.getY() + 0.4D, boss.getZ() - 4.6D, 0.0F, -4.0F);
    }

    /** Ele de um lado, o alvo do outro e a camera de lado, um pouco acima. */
    static void magia(ServerPlayer p, Feitico f) {
        montar(p);
        ServerLevel m = p.serverLevel();
        int y = chao(m);
        for (var e : m.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new AABB(new BlockPos(X, y, Z)).inflate(60.0D), e -> e instanceof Magia || e instanceof com.povosdomundo.invocador.EspiritoForja)) e.discard();
        boss.setInvisible(false);
        boss.teleportTo(X - 4.5D, y, Z + 0.5D);
        boss.setYBodyRot(-90.0F);
        boss.setYHeadRot(-90.0F);
        boss.setYRot(-90.0F);
        alvo.setHealth(1000.0F);
        alvo.clearFire();
        alvo.removeAllEffects();
        alvo.teleportTo(X + 5.5D, y, Z + 0.5D);
        boss.setTarget(alvo);
        boss.comecar(f);
        p.teleportTo(m, X + 0.5D, y + 3.0D, Z + 12.5D, 180.0F, 14.0F);
    }

    static void cajado(ServerPlayer p) {
        if (alvo != null) {
            alvo.discard();
            boss.discard();
        }
        p.setGameMode(GameType.CREATIVE);
        p.getInventory().clearContent();
        p.getInventory().selected = 0;
        p.getInventory().setItem(0, new ItemStack(ModItems.CAJADO_INVOCADOR.get()));
        p.teleportTo(p.serverLevel(), X + 0.5D, chao(p.serverLevel()), Z + 0.5D, 0.0F, 6.0F);
        p.getMainHandItem().use(p.serverLevel(), p, net.minecraft.world.InteractionHand.MAIN_HAND);
    }

    static void fim(ServerPlayer p) {
        p.getInventory().clearContent();
    }

    /** As magias passam rapido: fotografa cada tipo em momentos marcados. */
    static void fotografar(Minecraft mc) {
        if (alvo == null) return;
        for (var e : mc.level.entitiesForRendering()) {
            if (!(e instanceof Magia m)) continue;
            int[] quando = switch (m.tipo()) {
                case BOLA -> new int[]{4};
                case MURALHA -> new int[]{12, 40};
                case PULSO -> new int[]{30, 50};
                case TORNADO -> new int[]{8, 18};
                case RAIO -> new int[]{16, 30, 33};
                case METEORO -> new int[]{8, 18, 32};
                case EXPLOSAO -> new int[]{4, 9, 14};
                case RITUAL -> new int[0];
            };
            for (int q : quando) {
                String nome = m.tipo().name().toLowerCase(java.util.Locale.ROOT) + "_" + q;
                if (m.tickCount == q && VISTAS.merge(nome, 1, Integer::sum) <= 1) CapturasCliente.foto("magia_" + nome);
            }
        }
    }

    private CenaInvoker() {}
}
