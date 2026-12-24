package com.povosdomundo.vila;

import com.povosdomundo.entity.Nomes;
import com.povosdomundo.entity.Race;
import com.povosdomundo.entity.RaceVillager;
import com.povosdomundo.moeda.Moedas;
import com.povosdomundo.reputacao.Reputacao;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import javax.annotation.Nullable;

/** Quem vem viver na vila do jogador: um por casa, com a loja do povo dele. O resto do comportamento e o de qualquer morador. */
public final class Moradores {

    private static final int DE_DIA = 14, DE_NOITE = 3, LONGE = 40;

    public static boolean chamar(ServerPlayer p, Vilas.Vila v, Obra casa, Race povo) {
        if (!casa.oque.casa || !casa.pronta || casa.morador != null || povo.hostil()) return false;
        int preco = VilaConfig.MORADOR.get(), precisa = VilaConfig.MORADOR_REPUTACAO.get();
        boolean criativo = p.getAbilities().instabuild;
        BlockPos cama = null;
        Component nao = null;
        if (Reputacao.pontos(p, povo) < precisa) nao = Vilas.texto("precisa_100", Reputacao.pontos(p, povo), precisa);
        else if (!criativo && p.getInventory().countItem(Moedas.DOBRAO.get()) < preco) nao = Vilas.texto("sem_morador", preco);
        else if ((cama = vaga(p.serverLevel(), casa)) == null) nao = Vilas.texto("casa_ruim");
        RaceVillager novo = nao == null ? Construtor.criar(p.serverLevel(), povo) : null;
        if (novo == null) {
            if (nao != null) p.displayClientMessage(nao.copy().withStyle(ChatFormatting.RED), true);
            return false;
        }
        if (!criativo) p.getInventory().clearOrCountMatchingItems(s -> s.is(Moedas.DOBRAO.get()), preco, p.inventoryMenu.getCraftSlots());
        novo.moveTo(cama.getX() + 0.5D, cama.getY(), cama.getZ() + 0.5D, p.getRandom().nextFloat() * 360.0F, 0.0F);
        novo.morar(cama);
        casa.morador = novo.getUUID();
        casa.povoDoMorador = povo;
        casa.nomeDoMorador = Nomes.sortear(p.server, povo, p.getRandom());
        novo.setCustomName(Component.literal(casa.nomeDoMorador));
        Vilas.de(p.server).setDirty();
        p.serverLevel().addFreshEntity(novo);
        p.serverLevel().sendParticles(ParticleTypes.HAPPY_VILLAGER, novo.getX(), novo.getY(0.7D), novo.getZ(), 20, 0.5D, 0.6D, 0.5D, 0.0D);
        novo.playSound(novo.getNotifyTradeSound(), 1.0F, novo.getVoicePitch());
        Vilas.avisar(p.server, v, Vilas.texto("chegou", novo.getName(), novo.getType().getDescription(), casa.oque.nome()).withStyle(ChatFormatting.GREEN));
        return true;
    }

    /** O lugar livre mais perto de uma cama; sem cama, o mais perto do meio da casa. Os pes ficam em chao firme e ha teto em cima. */
    @Nullable
    private static BlockPos vaga(ServerLevel mundo, Obra casa) {
        BoundingBox c = casa.caixa();
        BlockPos alvo = c.getCenter();
        for (BlockPos p : BlockPos.betweenClosed(c.minX(), c.minY(), c.minZ(), c.maxX(), c.maxY(), c.maxZ())) {
            if (!mundo.getBlockState(p).is(BlockTags.BEDS)) continue;
            alvo = p.immutable();
            break;
        }
        BlockPos melhor = null;
        for (BlockPos p : BlockPos.betweenClosed(c.minX(), c.minY() + 1, c.minZ(), c.maxX(), c.maxY(), c.maxZ())) {
            if (melhor != null && p.distSqr(alvo) >= melhor.distSqr(alvo) || !livre(mundo, p) || !livre(mundo, p.above()) || !mundo.getBlockState(p.below()).isFaceSturdy(mundo, p.below(), Direction.UP)) continue;
            boolean teto = false;
            for (int y = p.getY() + 2; y <= c.maxY() && !teto; y++) teto = !livre(mundo, new BlockPos(p.getX(), y, p.getZ()));
            if (teto) melhor = p.immutable();
        }
        return melhor;
    }

    private static boolean livre(ServerLevel mundo, BlockPos p) {
        var b = mundo.getBlockState(p);
        return b.getCollisionShape(mundo, p).isEmpty() && b.getFluidState().isEmpty() && !b.is(BlockTags.FIRE);
    }

    @Nullable
    private static Obra casaDe(ServerLevel mundo, RaceVillager quem) {
        for (Vilas.Vila v : Vilas.de(mundo.getServer()).todas()) for (Obra o : v.obras) if (quem.getUUID().equals(o.morador)) return o;
        return null;
    }

    /** A cada segundo: de noite fica em casa, la se cura, e se foi parar longe demais volta. Quem perdeu a casa vai embora. */
    public static void cuidar(RaceVillager quem) {
        if (!(quem.level() instanceof ServerLevel mundo) || quem.lar() == null) return;
        if (quem.tickCount % 100 == 0 || !quem.hasCustomName()) {
            Obra casa = casaDe(mundo, quem);
            if (casa == null) {
                quem.discard();
                return;
            }
            String nome = nome(mundo, casa, quem);
            if (!quem.hasCustomName()) quem.setCustomName(Component.literal(nome));
        }
        quem.restrictTo(quem.lar(), mundo.isDay() ? DE_DIA : DE_NOITE);
        double longe = quem.distanceToSqr(quem.lar().getCenter());
        if (longe > LONGE * LONGE) quem.moveTo(quem.lar().getX() + 0.5D, quem.lar().getY(), quem.lar().getZ() + 0.5D);
        else if (longe < 25.0D && quem.tickCount % 60 == 0 && quem.getHealth() < quem.getMaxHealth()) quem.heal(1.0F);
    }

    /** O nome de quem mora na casa. Vale o que estiver no morador, porque alguem pode ter usado uma etiqueta; quem ainda nao tem nome ganha um. */
    private static String nome(ServerLevel mundo, Obra casa, @Nullable RaceVillager quem) {
        String nome = quem != null && quem.hasCustomName() ? quem.getCustomName().getString()
                : casa.nomeDoMorador != null ? casa.nomeDoMorador : Nomes.sortear(mundo.getServer(), casa.povoDoMorador, mundo.random);
        if (!nome.equals(casa.nomeDoMorador)) {
            casa.nomeDoMorador = nome;
            Vilas.de(mundo.getServer()).setDirty();
        }
        return nome;
    }

    /** Vazio se nao mora ninguem. */
    public static String nome(ServerLevel mundo, Obra casa) {
        return casa.povoDoMorador() == null ? "" : nome(mundo, casa, em(mundo, casa));
    }

    public static void morreu(ServerLevel mundo, RaceVillager quem) {
        Vilas vilas = Vilas.de(mundo.getServer());
        for (Vilas.Vila v : vilas.todas()) {
            for (Obra o : v.obras) {
                if (!quem.getUUID().equals(o.morador)) continue;
                o.morador = null;
                vilas.setDirty();
                Vilas.avisar(mundo.getServer(), v, Vilas.texto("morador_caiu", quem.getName(), o.oque.nome()).withStyle(ChatFormatting.RED));
                return;
            }
        }
    }

    /** Sem devolucao. Se ele estiver longe daqui, some quando o lugar carregar de novo. */
    public static void dispensar(ServerLevel mundo, Obra casa) {
        if (casa.morador == null) return;
        if (mundo.getEntity(casa.morador) instanceof RaceVillager quem) quem.discard();
        casa.morador = null;
        Vilas.de(mundo.getServer()).setDirty();
    }

    @Nullable
    public static RaceVillager em(ServerLevel mundo, Obra casa) {
        return casa.morador != null && mundo.getEntity(casa.morador) instanceof RaceVillager quem ? quem : null;
    }

    private Moradores() {}
}
