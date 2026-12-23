package com.povosdomundo.mata;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.Sons;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.BabyEntitySpawnEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * A conta que o Curupira faz de cada cacador, em cada mata. Bicho morto soma, o tempo apaga, oferenda apaga mais depressa.
 * Quem passa dias na mata sem cacar, ou planta, ganha respeito, e com ele o Assobio.
 */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class Caca {

    public static final TagKey<Item> OFERENDAS = ItemTags.create(new ResourceLocation(PovosDoMundo.MOD_ID, "oferenda_curupira"));
    /** Marca do bicho que nasceu da mao de um jogador: abater a propria criacao nao ofende ninguem. */
    private static final String CRIADO = "povos_criado";
    private static final int DIA = 24000, VISITA = 300;

    // ------------------------------------------------------------------ a conta
    public static final class Conta {
        public double pontos, respeito;
        private long quando, dia = -1L, volta;
        private int plantou, passeou;
        private boolean contouHoje;

        /** Faz o tempo passar. */
        private Conta ate(long agora) {
            if (agora > quando) pontos = Math.max(0.0D, pontos - (agora - quando) * MataConfig.CACA_PASSA.get() / DIA);
            quando = agora;
            if (agora / DIA != dia) {
                dia = agora / DIA;
                plantou = passeou = 0;
                contouHoje = false;
            }
            return this;
        }

        /** 0 em paz, 1 assobio, 2 pegadas, 3 bichos somem, 4 ele vem. */
        public int estagio() {
            return pontos >= MataConfig.CACA_CURUPIRA.get() ? 4 : pontos >= MataConfig.CACA_SUMIR.get() ? 3 : pontos >= MataConfig.CACA_PEGADAS.get() ? 2 : pontos >= MataConfig.CACA_ASSOBIO.get() ? 1 : 0;
        }
    }

    private static final class Livro extends SavedData {
        final Map<UUID, Map<Long, Conta>> contas = new HashMap<>();

        static Livro ler(CompoundTag tag) {
            Livro l = new Livro();
            for (Tag t : tag.getList("Contas", Tag.TAG_COMPOUND)) {
                CompoundTag c = (CompoundTag) t;
                Conta conta = new Conta();
                conta.pontos = c.getDouble("Pontos");
                conta.respeito = c.getDouble("Respeito");
                conta.quando = c.getLong("Quando");
                conta.dia = c.getLong("Dia");
                conta.plantou = c.getInt("Plantou");
                conta.passeou = c.getInt("Passeou");
                conta.contouHoje = c.getBoolean("Contou");
                l.contas.computeIfAbsent(c.getUUID("Quem"), q -> new HashMap<>()).put(c.getLong("Mata"), conta);
            }
            return l;
        }

        @Override
        public CompoundTag save(CompoundTag tag) {
            ListTag lista = new ListTag();
            contas.forEach((quem, matas) -> matas.forEach((mata, conta) -> {
                if (conta.pontos <= 0.0D && conta.respeito <= 0.0D && conta.passeou == 0) return;
                CompoundTag c = new CompoundTag();
                c.putUUID("Quem", quem);
                c.putLong("Mata", mata);
                c.putDouble("Pontos", conta.pontos);
                c.putDouble("Respeito", conta.respeito);
                c.putLong("Quando", conta.quando);
                c.putLong("Dia", conta.dia);
                c.putInt("Plantou", conta.plantou);
                c.putInt("Passeou", conta.passeou);
                c.putBoolean("Contou", conta.contouHoje);
                lista.add(c);
            }));
            tag.put("Contas", lista);
            return tag;
        }
    }

    /** A conta deste jogador na mata deste lugar, ja com o tempo descontado. */
    public static Conta conta(ServerLevel mundo, UUID quem, BlockPos onde) {
        Livro l = mundo.getDataStorage().computeIfAbsent(Livro::ler, Livro::new, "povos_mata");
        l.setDirty();
        return l.contas.computeIfAbsent(quem, q -> new HashMap<>()).computeIfAbsent(BlockPos.asLong(onde.getX() >> 8, 0, onde.getZ() >> 8), q -> new Conta()).ate(mundo.getGameTime());
    }

    public static boolean mata(Level mundo, BlockPos onde) {
        var bioma = mundo.getBiome(onde);
        return bioma.is(BiomeTags.IS_FOREST) || bioma.is(BiomeTags.IS_JUNGLE) || bioma.is(BiomeTags.IS_TAIGA);
    }

    // ------------------------------------------------------------------ cacar
    @SubscribeEvent
    public static void aoMorrer(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Animal a) || !(event.getSource().getEntity() instanceof ServerPlayer p) || !mata(p.level(), a.blockPosition())) return;
        if (selvagem(a) && a.getTarget() != p) cacou(p, a.blockPosition(), a.isBaby() ? 2.0D : 1.0D);
    }

    /** Sem dono, sem nome e que nao nasceu da mao de um jogador. */
    public static boolean selvagem(Animal a) {
        return !a.getPersistentData().getBoolean(CRIADO) && !a.hasCustomName() && !a.isLeashed() && !(a instanceof TamableAnimal t && t.isTame()) && !(a instanceof AbstractHorse c && c.isTamed());
    }

    public static void cacou(ServerPlayer p, BlockPos onde, double quanto) {
        ServerLevel mundo = p.serverLevel();
        Conta c = conta(mundo, p.getUUID(), onde);
        int antes = c.estagio();
        c.pontos = Math.min(c.pontos + quanto, MataConfig.CACA_CURUPIRA.get() + 6.0D);
        c.respeito = Math.max(0.0D, c.respeito - 0.5D);
        c.contouHoje = true;
        int agora = c.estagio();
        if (agora == antes) return;
        if (agora < 4) {
            assobio(p);
            p.displayClientMessage(Mata.texto("caca." + agora).withStyle(agora == 1 ? ChatFormatting.YELLOW : ChatFormatting.GOLD), agora == 1);
        } else {
            c.volta = 0L;
        }
    }

    /** O assobio vem sempre de tras. */
    private static void assobio(ServerPlayer p) {
        Vec3 tras = Vec3.directionFromRotation(0.0F, p.getYRot() + 180.0F + (p.getRandom().nextFloat() - 0.5F) * 70.0F).scale(13.0D).add(p.position());
        p.serverLevel().playSound(null, tras.x, tras.y + 2.0D, tras.z, Sons.ASSOBIO_MATA.get(), SoundSource.HOSTILE, 1.6F, 0.95F + p.getRandom().nextFloat() * 0.1F);
    }

    // ------------------------------------------------------------------ acalmar
    public static void acalmar(ServerPlayer p, BlockPos onde, double quanto) {
        Conta c = conta(p.serverLevel(), p.getUUID(), onde);
        c.pontos = Math.max(0.0D, c.pontos - quanto);
        p.displayClientMessage(Mata.texto(c.estagio() == 0 ? "oferenda.paz" : "oferenda.quase").withStyle(ChatFormatting.GREEN), true);
    }

    /** Oferenda: comida doce deixada em cima de um tronco ou do musgo. */
    private static void oferendas(ServerPlayer p, ServerLevel mundo) {
        for (ItemEntity i : mundo.getEntitiesOfClass(ItemEntity.class, p.getBoundingBox().inflate(7.0D), e -> e.onGround() && e.getAge() > 40 && e.getItem().is(OFERENDAS))) {
            if (!altar(mundo.getBlockState(BlockPos.containing(i.getX(), i.getY() - 0.2D, i.getZ())))) continue;
            aceitar(p, mundo, i.position(), i.getItem());
            if (i.getItem().isEmpty()) i.discard();
            return;
        }
    }

    private static boolean altar(BlockState b) {
        return b.is(BlockTags.LOGS) || b.is(Blocks.MOSS_BLOCK);
    }

    static void aceitar(ServerPlayer p, ServerLevel mundo, Vec3 onde, ItemStack item) {
        item.shrink(1);
        mundo.playSound(null, onde.x, onde.y, onde.z, Sons.CURUPIRA_RI.get(), SoundSource.NEUTRAL, 1.0F, 1.1F);
        mundo.sendParticles(ParticleTypes.HAPPY_VILLAGER, onde.x, onde.y + 0.3D, onde.z, 14, 0.3D, 0.3D, 0.3D, 0.0D);
        acalmar(p, BlockPos.containing(onde), MataConfig.CACA_OFERTA.get());
    }

    // ------------------------------------------------------------------ respeito
    @SubscribeEvent
    public static void aoPlantar(BlockEvent.EntityPlaceEvent event) {
        if (event.getEntity() instanceof ServerPlayer p && event.getPlacedBlock().is(BlockTags.SAPLINGS) && mata(p.level(), event.getPos())) plantou(p, event.getPos());
    }

    public static void plantou(ServerPlayer p, BlockPos onde) {
        Conta c = conta(p.serverLevel(), p.getUUID(), onde);
        if (c.plantou >= 5) return;
        c.plantou++;
        c.respeito += 0.2D;
        c.pontos = Math.max(0.0D, c.pontos - 0.5D);
    }

    /** Uma vez por dia do jogo, quem ficou cinco minutos na mata sem matar bicho ganha um ponto de respeito. */
    static void passear(ServerPlayer p, Conta c) {
        if (!c.contouHoje && ++c.passeou >= VISITA) {
            c.contouHoje = true;
            c.respeito += 1.0D;
        }
        if (c.respeito < MataConfig.CACA_RESPEITO.get() || c.estagio() > 0) return;
        c.respeito = 0.0D;
        Curupira.visitar(p);
    }

    // ------------------------------------------------------------------ a mata responde
    @SubscribeEvent
    public static void aoJogar(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer p) || p.tickCount % 20 != 0 || p.isSpectator() || !p.isAlive()) return;
        if (!mata(p.level(), p.blockPosition())) return;
        viver(p, conta(p.serverLevel(), p.getUUID(), p.blockPosition()));
    }

    static void viver(ServerPlayer p, Conta c) {
        ServerLevel mundo = p.serverLevel();
        if (c.pontos > 0.0D) oferendas(p, mundo);
        passear(p, c);
        int estagio = c.estagio();
        if (estagio == 0) return;
        if (p.getRandom().nextInt(estagio > 2 ? 35 : 60) == 0) assobio(p);
        if (estagio >= 2 && p.getRandom().nextInt(12) == 0) TRILHAS.add(new Trilha(p));
        if (estagio >= 3) esconder(p, mundo);
        if (estagio == 4 && mundo.getGameTime() >= c.volta) {
            c.volta = mundo.getGameTime() + 1200L;
            Curupira.cacar(p);
        }
    }

    /** Os bichos fogem e ninguem mais os ve, por um tempo. */
    static void esconder(ServerPlayer p, ServerLevel mundo) {
        for (Animal a : mundo.getEntitiesOfClass(Animal.class, p.getBoundingBox().inflate(28.0D, 10.0D, 28.0D), a -> selvagem(a) && !a.isVehicle() && !a.hasEffect(MobEffects.INVISIBILITY))) {
            a.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 1200, 0, true, false));
            a.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 1, true, false));
            mundo.sendParticles(ParticleTypes.POOF, a.getX(), a.getY(0.5D), a.getZ(), 8, 0.3D, 0.3D, 0.3D, 0.02D);
            Vec3 longe = a.position().subtract(p.position()).multiply(1.0D, 0.0D, 1.0D).normalize().scale(14.0D).add(a.position());
            a.getNavigation().moveTo(longe.x, longe.y, longe.z, 1.5D);
        }
    }

    // ------------------------------------------------------------------ pegadas que enganam
    /** Pegadas frescas que dao uma volta e terminam no nada. */
    private static final class Trilha {
        final ServerLevel mundo;
        double x, z;
        int y, passos = 26;
        float rumo;
        final float curva;

        Trilha(ServerPlayer p) {
            mundo = p.serverLevel();
            rumo = p.getYRot() + (p.getRandom().nextBoolean() ? 80.0F : -80.0F);
            curva = p.getRandom().nextBoolean() ? 7.0F : -7.0F;
            Vec3 v = Vec3.directionFromRotation(0.0F, p.getYRot() + (p.getRandom().nextFloat() - 0.5F) * 40.0F).scale(4.0D + p.getRandom().nextDouble() * 3.0D).add(p.position());
            x = v.x;
            z = v.z;
            y = p.getBlockY();
        }

        boolean andar() {
            Vec3 f = Vec3.directionFromRotation(0.0F, rumo);
            pegada(mundo, x - f.z * (passos % 2 == 0 ? 0.16D : -0.16D), y, z + f.x * (passos % 2 == 0 ? 0.16D : -0.16D), rumo);
            x += f.x * 0.62D;
            z += f.z * 0.62D;
            rumo += curva;
            return --passos <= 0;
        }
    }

    private static final List<Trilha> TRILHAS = new ArrayList<>();

    /** Carimba um pe no chao mais perto desta altura. */
    public static void pegada(ServerLevel mundo, double x, int perto, double z, float rumo) {
        BlockPos p = BlockPos.containing(x, perto + 2, z);
        for (int i = 0; i < 6; i++, p = p.below()) {
            if (!mundo.getBlockState(p).getCollisionShape(mundo, p).isEmpty() || !mundo.getBlockState(p.below()).isFaceSturdy(mundo, p.below(), net.minecraft.core.Direction.UP)) continue;
            Vec3 f = Vec3.directionFromRotation(0.0F, rumo);
            mundo.sendParticles(Mata.PEGADA.get(), x, p.getY() + 0.02D, z, 0, f.x, 0.0D, f.z, 1.0D);
            return;
        }
    }

    @SubscribeEvent
    public static void aoTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || TRILHAS.isEmpty() || event.getServer().getTickCount() % 4 != 0) return;
        for (Iterator<Trilha> i = TRILHAS.iterator(); i.hasNext(); ) if (i.next().andar()) i.remove();
    }

    @SubscribeEvent
    public static void aoFechar(ServerStoppedEvent event) {
        TRILHAS.clear();
    }

    // ------------------------------------------------------------------ quem e criado e quem nasce
    @SubscribeEvent
    public static void aoCruzar(BabyEntitySpawnEvent event) {
        if (event.getChild() != null) event.getChild().getPersistentData().putBoolean(CRIADO, true);
    }

    /** Pintinho de ovo arremessado tambem e criacao. */
    @SubscribeEvent
    public static void aoEntrar(EntityJoinLevelEvent event) {
        if (!event.loadedFromDisk() && !event.getLevel().isClientSide && event.getEntity() instanceof Chicken c && c.isBaby()) c.getPersistentData().putBoolean(CRIADO, true);
    }

    /** Com a mata assustada, nao aparece bicho novo perto do cacador. */
    @SubscribeEvent
    public static void aoNascer(MobSpawnEvent.FinalizeSpawn event) {
        if (event.getSpawnType() != MobSpawnType.NATURAL || !(event.getEntity() instanceof Animal a) || !(event.getLevel() instanceof ServerLevel mundo) || !mata(mundo, a.blockPosition())) return;
        if (mundo.getNearestPlayer(a, 128.0D) instanceof ServerPlayer p && conta(mundo, p.getUUID(), a.blockPosition()).estagio() >= 3) {
            event.setSpawnCancelled(true);
            event.setResult(Event.Result.DENY);
        }
    }

    // ------------------------------------------------------------------ lugar para aparecer
    /** Um canto livre a esta distancia, de preferencia fora da vista. */
    @Nullable
    static BlockPos canto(LivingEntity de, double longe, float meio, float leque) {
        Level mundo = de.level();
        for (int i = 0; i < 24; i++) {
            Vec3 v = Vec3.directionFromRotation(0.0F, de.getYRot() + meio + (de.getRandom().nextFloat() - 0.5F) * leque).scale(longe * (0.8D + de.getRandom().nextDouble() * 0.4D)).add(de.position());
            BlockPos p = BlockPos.containing(v.x, de.getY() + 4.0D, v.z);
            if (!mundo.isLoaded(p)) continue;
            for (int y = 0; y < 9; y++, p = p.below()) {
                if (mundo.getBlockState(p.below()).isFaceSturdy(mundo, p.below(), net.minecraft.core.Direction.UP) && mundo.getBlockState(p).getCollisionShape(mundo, p).isEmpty()
                        && mundo.getBlockState(p.above()).getCollisionShape(mundo, p.above()).isEmpty() && mundo.getFluidState(p).isEmpty()) return p;
            }
        }
        return null;
    }

    private Caca() {}
}
