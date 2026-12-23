package com.povosdomundo.jakiro;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.cartas.Cartas;
import com.povosdomundo.cartas.NivelCarta;
import com.povosdomundo.cartas.TipoCarta;
import com.povosdomundo.invocador.Historia;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.DragonFireball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * O Ender Dragon do mundo continua sendo o do jogo (cristais, voo, ovo, portal, conquistas); aqui ele so ganha o que e do Jakiro:
 * o sopro que alterna fogo e gelo, a cabeca dupla facil de acertar e a carta. O modelo fica em client/JakiroRenderer.
 */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class Jakiro {

    private static final String SOPRO = PovosDoMundo.MOD_ID + ":sopro", PROXIMO = PovosDoMundo.MOD_ID + ":proximo_gelo", CARTA = PovosDoMundo.MOD_ID + ":deixou_carta";
    private static final int QUEIMA = 5, LENTO = 60, ULTIMO_TICK = 199;
    private static final String CONTOU = PovosDoMundo.MOD_ID + ":contou", OUVIU = PovosDoMundo.MOD_ID + ":ouviu_jakiro";
    /** Falas ao cair e ate onde se escuta: a ilha inteira. */
    public static final int FALAS = 5;
    private static final double PLATEIA = 200.0D;
    /** As duas cabecas ficam lado a lado; a caixa da cabeca do jogo tem so 1 bloco. */
    private static final double CABECAS = 0.75D;

    /** A bola que ele atira tem o elemento decidido pelo id, igual no servidor e na tela. */
    public static boolean gelo(DragonFireball bola) {
        return (bola.getId() & 1) == 0;
    }

    /** O elemento de uma nuvem do sopro: verdadeiro = gelo, falso = fogo, nulo = nao e dele. */
    public static Boolean gelo(AreaEffectCloud nuvem) {
        CompoundTag dados = nuvem.getPersistentData();
        return dados.contains(SOPRO) ? dados.getBoolean(SOPRO) : null;
    }

    @SubscribeEvent
    public static void aoSoprar(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide || event.loadedFromDisk() || !(event.getEntity() instanceof AreaEffectCloud nuvem) || !(nuvem.getOwner() instanceof EnderDragon dragao)) return;
        var bolas = event.getLevel().getEntitiesOfClass(DragonFireball.class, nuvem.getBoundingBox().inflate(4.0D));
        boolean gelo;
        if (bolas.isEmpty()) {      // sopro de perto: uma cabeca de cada vez
            gelo = dragao.getPersistentData().getBoolean(PROXIMO);
            dragao.getPersistentData().putBoolean(PROXIMO, !gelo);
        } else {
            gelo = gelo(bolas.get(0));
        }
        nuvem.getPersistentData().putBoolean(SOPRO, gelo);
        nuvem.setParticle(gelo ? ParticleTypes.SNOWFLAKE : ParticleTypes.FLAME);
        if (gelo) nuvem.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, LENTO, 1));
    }

    @SubscribeEvent
    public static void aoFerir(LivingHurtEvent event) {
        if (!(event.getSource().getDirectEntity() instanceof AreaEffectCloud nuvem) || event.getEntity().level().isClientSide) return;
        Boolean gelo = gelo(nuvem);
        if (gelo == null) return;
        if (gelo) gelar(event.getEntity());
        else event.getEntity().setSecondsOnFire(QUEIMA);
    }

    private static void gelar(LivingEntity alvo) {
        if (alvo.canFreeze()) alvo.setTicksFrozen(Math.max(alvo.getTicksFrozen(), alvo.getTicksRequiredToFreeze() + 40));
    }

    /** Carta do Jakiro: cada golpe queima ou gela. */
    public static void golpe(LivingEntity atacante, LivingEntity alvo) {
        if (atacante.getRandom().nextBoolean()) {
            alvo.setSecondsOnFire(4);
        } else {
            alvo.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 1), atacante);
            gelar(alvo);
        }
    }

    /** O dragao do jogo nao usa tabela de itens: a carta sai no ultimo instante da morte, ao lado da fonte, para nao cair no portal. */
    @SubscribeEvent
    public static void aoMorrer(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof EnderDragon dragao) || !(dragao.level() instanceof ServerLevel mundo) || dragao.dragonDeathTime < ULTIMO_TICK) return;
        if (!dragao.getPersistentData().getBoolean(CONTOU)) {
            dragao.getPersistentData().putBoolean(CONTOU, true);
            Historia.contar("jakiro", FALAS, mundo.getPlayers(p -> !p.isSpectator() && p.distanceToSqr(dragao) < PLATEIA * PLATEIA && primeiraVez(p)));
        }
        if (dragao.getPersistentData().getBoolean(CARTA) || !mundo.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) return;
        dragao.getPersistentData().putBoolean(CARTA, true);
        double x = dragao.getX(), y = dragao.getY(), z = dragao.getZ();
        if (mundo.dimension() == Level.END) {
            BlockPos chao = mundo.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(0, 0, 7));
            x = 0.5D;
            y = chao.getY() + 0.5D;
            z = 7.5D;
        }
        ItemEntity carta = new ItemEntity(mundo, x, y, z, new ItemStack(Cartas.item(TipoCarta.JAKIRO, NivelCarta.BOSS)), 0.0D, 0.0D, 0.0D);
        carta.setGlowingTag(true);
        carta.setUnlimitedLifetime();
        carta.setInvulnerable(true);
        mundo.addFreshEntity(carta);
        ItemEntity dobroes = new ItemEntity(mundo, x, y, z, com.povosdomundo.moeda.Moedas.dobroes(32), 0.1D, 0.2D, 0.0D);
        dobroes.setInvulnerable(true);
        mundo.addFreshEntity(dobroes);
    }

    /** Cada jogador ouve a historia uma vez so, mesmo que chame o dragao de novo. */
    public static boolean primeiraVez(Player p) {
        CompoundTag raiz = p.getPersistentData(), dados = raiz.getCompound(Player.PERSISTED_NBT_TAG);
        if (dados.getBoolean(OUVIU)) return false;
        dados.putBoolean(OUVIU, true);
        raiz.put(Player.PERSISTED_NBT_TAG, dados);
        return true;
    }

    @SubscribeEvent
    public static void aoTick(TickEvent.LevelTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.level instanceof ServerLevel mundo) mundo.getDragons().forEach(Jakiro::alargarCabeca);
    }

    /** O jogo refaz esta caixa a cada passo do dragao, antes de ele atacar: ela so vale para quem mira nele. */
    public static void alargarCabeca(EnderDragon dragao) {
        Entity cabeca = dragao.head;
        if (dragao.isAlive() && cabeca.getBoundingBox().getXsize() < 1.5D) cabeca.setBoundingBox(cabeca.getBoundingBox().inflate(CABECAS, 0.25D, CABECAS));
    }

    private Jakiro() {}
}
