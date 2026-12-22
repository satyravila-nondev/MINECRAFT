package com.povosdomundo.portal;

import com.povosdomundo.entity.ModEntities;
import com.povosdomundo.entity.boss.BossDaArena;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Como se acorda um boss. Regra atual: encostar qualquer Emblema no selo, sem gastar, quantas vezes quiser.
 * Para mudar o preco ou a chave, basta mexer em {@link #pago}.
 */
public final class Chamado {

    /** Portao para boss. Os que ainda nao existem ficam de fora e o selo diz que dormem. */
    private static final Map<Integer, Supplier<? extends EntityType<? extends BossDaArena>>> BOSSES = Map.of(1, ModEntities.PUDGE, 2, ModEntities.AXE, 3, ModEntities.MIRANA, 4, ModEntities.LONE_DRUID, 5, ModEntities.LICH);
    /** Direcao de cada portao, como em TEMAS de portal_arena.py. */
    private static final int[] ANGULOS = {-90, -18, 54, 126, 198};
    private static final double DISTANCIA = 21.0D;

    /** O jogador tem na mao o que acorda o boss? */
    private static boolean pago(ItemStack naMao) {
        return Moldura.ehEmblema(naMao);
    }

    /** Aviso que o selo da a quem ja venceu esta quantidade de portoes e veio de maos vazias. */
    public static Component aviso(int numero, int vencidos) {
        return texto(numero > vencidos + 1 ? "trancado" : BOSSES.containsKey(numero) ? "chamar" : "adormecido", numero);
    }

    /** Responde ao toque no selo e, se tudo estiver certo, acorda o boss. */
    public static Component tocar(ServerLevel mundo, int numero, Player jogador, ItemStack naMao) {
        if (mundo.dimension() != Arena.DIMENSAO || numero > Arena.vencidos(jogador) + 1 || !BOSSES.containsKey(numero) || !pago(naMao)) {
            return aviso(numero, Arena.vencidos(jogador));
        }
        if (acordado(mundo) != null) return texto("ocupada", numero);
        if (mundo.getDifficulty() == Difficulty.PEACEFUL) return texto("pacifico", numero);
        BossDaArena boss = chamar(mundo, numero);
        return boss == null ? texto("adormecido", numero) : Component.translatable("arena.povosdomundo.acordou", boss.getDisplayName());
    }

    private static Component texto(String chave, int numero) {
        return Component.translatable("arena.povosdomundo." + chave, numero);
    }

    /** O boss de pe na arena, se houver. So um por vez. */
    @Nullable
    public static BossDaArena acordado(ServerLevel arena) {
        return arena.getEntitiesOfClass(BossDaArena.class, new AABB(Arena.CENTRO).inflate(96.0D), BossDaArena::isAlive).stream().findFirst().orElse(null);
    }

    @Nullable
    public static BossDaArena chamar(ServerLevel arena, int numero) {
        double ang = Math.toRadians(ANGULOS[numero - 1]);
        double x = Arena.CENTRO.getX() + 0.5D + Math.cos(ang) * DISTANCIA, z = Arena.CENTRO.getZ() + 0.5D + Math.sin(ang) * DISTANCIA;
        double y = Arena.CENTRO.getY() + 1.0D;
        BossDaArena boss = BOSSES.get(numero).get().create(arena);
        if (boss == null) return null;
        float giro = (float) Math.toDegrees(Math.atan2(Math.cos(ang), -Math.sin(ang)));      // de frente para o centro
        boss.moveTo(x, y, z, giro, 0.0F);
        boss.setYBodyRot(giro);
        boss.setYHeadRot(giro);
        boss.finalizeSpawn(arena, arena.getCurrentDifficultyAt(BlockPos.containing(x, y, z)), MobSpawnType.TRIGGERED, null, null);
        boss.despertar();
        arena.addFreshEntity(boss);
        arena.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, Arena.CENTRO.getX() + 0.5D + Math.cos(ang) * 29.0D, y + 2.5D, Arena.CENTRO.getZ() + 0.5D + Math.sin(ang) * 29.0D,
                80, 1.6D, 2.0D, 1.6D, 0.03D);
        return boss;
    }

    private Chamado() {}
}
