package com.povosdomundo.invocador;

import com.povosdomundo.entity.ModEntities;
import com.povosdomundo.event.Inimigos;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Uma magia solta no mundo: do Invocador ou do cajado de um jogador. Cada tipo tem o seu relogio e nenhuma mexe em blocos.
 * O desenho de cada uma fica em client/MagiaRenderer.
 */
public class Magia extends Entity {

    public enum Tipo {
        BOLA(50), MURALHA(140), PULSO(56), TORNADO(55), RAIO(40), METEORO(130), EXPLOSAO(20), RITUAL(100);

        public final int dura;

        Tipo(int dura) {
            this.dura = dura;
        }
    }

    public static final double RAIO_PULSO = 5.0D, RAIO_SOLAR = 2.2D, LARGURA_MURALHA = 4.5D;
    public static final int AVISO_PULSO = 48, AVISO_RAIO = 28, QUEDA = 16, ROLA = 44;
    private static final double ALTURA_DA_QUEDA = 16.0D, VEL_TORNADO = 0.50D, VEL_METEORO = 0.42D, VEL_EXPLOSAO = 0.85D, VEL_BOLA = 1.0D;

    private static final EntityDataAccessor<Integer> TIPO = SynchedEntityData.defineId(Magia.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ORBE = SynchedEntityData.defineId(Magia.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> RUMO = SynchedEntityData.defineId(Magia.class, EntityDataSerializers.FLOAT);

    @Nullable
    private LivingEntity dono;
    private Vec3 direcao = Vec3.ZERO, origem = Vec3.ZERO;
    /** Multiplica o dano: o nivel da Forja no cajado do jogador. */
    private float forca = 1.0F;
    private final Set<UUID> atingidos = new HashSet<>();
    private final List<Brasa> rastro = new ArrayList<>();

    private record Brasa(Vec3 onde, int ate) {}

    public Magia(EntityType<? extends Magia> tipo, Level mundo) {
        super(tipo, mundo);
        this.noPhysics = true;
        this.setNoGravity(true);
        this.noCulling = true;
    }

    /** direcao: para onde vai (ou para onde olha, na muralha); so o plano importa, menos na bola. */
    public static Magia soltar(LivingEntity dono, Tipo tipo, Orbe orbe, Vec3 onde, Vec3 direcao, float forca) {
        Magia m = criar(dono.level(), tipo, orbe, onde);
        m.dono = dono;
        m.forca = forca;
        Vec3 plano = tipo == Tipo.BOLA ? direcao : direcao.multiply(1.0D, 0.0D, 1.0D);
        m.direcao = plano.lengthSqr() < 1.0E-6D ? new Vec3(0.0D, 0.0D, 1.0D) : plano.normalize();
        m.entityData.set(RUMO, (float) Math.toDegrees(Math.atan2(-m.direcao.x, m.direcao.z)));
        if (tipo == Tipo.METEORO) {
            m.origem = onde;
            m.setPos(onde.subtract(m.direcao.scale(6.0D)).add(0.0D, ALTURA_DA_QUEDA, 0.0D));
        }
        dono.level().addFreshEntity(m);
        return m;
    }

    /** O comeco da invocacao, em cima do altar. */
    public static Magia ritual(ServerLevel mundo, Vec3 onde, Vec3 direcao) {
        Magia m = criar(mundo, Tipo.RITUAL, Orbe.WEX, onde);
        m.direcao = direcao;
        mundo.addFreshEntity(m);
        return m;
    }

    private static Magia criar(Level mundo, Tipo tipo, Orbe orbe, Vec3 onde) {
        Magia m = new Magia(ModEntities.MAGIA.get(), mundo);
        m.entityData.set(TIPO, tipo.ordinal());
        m.entityData.set(ORBE, orbe.ordinal());
        m.origem = onde;
        m.setPos(onde);
        return m;
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(TIPO, 0);
        this.entityData.define(ORBE, 0);
        this.entityData.define(RUMO, 0.0F);
    }

    public Tipo tipo() {
        return Tipo.values()[Mth.clamp(this.entityData.get(TIPO), 0, Tipo.values().length - 1)];
    }

    public Orbe orbe() {
        return Orbe.de(this.entityData.get(ORBE));
    }

    public float rumo() {
        return this.entityData.get(RUMO);
    }

    @Nullable
    public LivingEntity dono() {
        return dono;
    }

    // ------------------------------------------------------------------ relogio
    @Override
    public void tick() {
        super.tick();
        Tipo tipo = tipo();
        if (this.level().isClientSide) {
            enfeitar(tipo);
            return;
        }
        if (tipo != Tipo.RITUAL && (dono == null || dono.isRemoved() || !dono.isAlive() || dono.level() != this.level()) || this.tickCount > tipo.dura) {
            this.discard();
            return;
        }
        switch (tipo) {
            case BOLA -> bola();
            case MURALHA -> muralha();
            case PULSO -> pulso();
            case TORNADO -> tornado();
            case RAIO -> raio();
            case METEORO -> meteoro();
            case EXPLOSAO -> explosao();
            case RITUAL -> ritual();
        }
    }

    private void bola() {
        Vec3 aqui = this.position(), la = aqui.add(direcao.scale(VEL_BOLA));
        for (LivingEntity e : perto(new AABB(aqui, la).inflate(0.5D))) {
            if (ferir(e, 11.0F)) {
                switch (orbe()) {
                    case QUAS -> gelar(e, 40);
                    case WEX -> empurrar(e, direcao.scale(0.9D), 0.35D);
                    case EXORT -> e.setSecondsOnFire(4);
                }
            }
            estourar();
            return;
        }
        if (this.level().clip(new ClipContext(aqui, la, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() != HitResult.Type.MISS) estourar();
        else this.setPos(la);
    }

    private void estourar() {
        particulas(orbe().particula, this.position(), 14, 0.25D, 0.08D);
        this.playSound(SoundEvents.AMETHYST_CLUSTER_BREAK, 1.2F, 0.8F + this.random.nextFloat() * 0.4F);
        this.discard();
    }

    /** Parede de gelo atravessada no caminho. Da para passar, mas custa caro. */
    private void muralha() {
        if (this.tickCount == 1) this.playSound(SoundEvents.GLASS_BREAK, 2.5F, 0.5F);
        if (this.tickCount < 8 || this.tickCount % 5 != 0) return;
        Vec3 lado = new Vec3(-direcao.z, 0.0D, direcao.x);
        for (LivingEntity e : perto(this.getBoundingBox().inflate(LARGURA_MURALHA + 1.0D, 3.0D, LARGURA_MURALHA + 1.0D))) {
            Vec3 d = e.position().subtract(this.position());
            if (Math.abs(d.dot(lado)) > LARGURA_MURALHA + 0.3D || Math.abs(d.dot(direcao)) > 1.0D + e.getBbWidth() * 0.5D || d.y > 3.0D || d.y < -2.0D) continue;
            gelar(e, 30);
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 3, false, false, true), dono);
            if (this.tickCount % 10 == 0) ferir(e, 3.0F);
        }
    }

    /** Carrega, avisa e explode: tira a comida e os efeitos bons. */
    private void pulso() {
        if (this.tickCount % 12 == 1 && this.tickCount < AVISO_PULSO) this.playSound(SoundEvents.BEACON_AMBIENT, 2.5F, 0.8F + this.tickCount * 0.02F);
        if (this.tickCount != AVISO_PULSO) return;
        this.playSound(SoundEvents.GENERIC_EXPLODE, 2.5F, 1.6F);
        this.playSound(SoundEvents.TRIDENT_THUNDER, 1.2F, 1.8F);
        particulas(ParticleTypes.ELECTRIC_SPARK, this.position().add(0.0D, 1.2D, 0.0D), 120, 2.4D, 0.6D);
        for (LivingEntity e : noCirculo(RAIO_PULSO, 4.0D)) {
            if (!ferir(e, 10.0F)) continue;
            for (MobEffectInstance f : new ArrayList<>(e.getActiveEffects())) if (f.getEffect().getCategory() == MobEffectCategory.BENEFICIAL) e.removeEffect(f.getEffect());
            if (e instanceof Player p) p.getFoodData().setFoodLevel(Math.max(0, p.getFoodData().getFoodLevel() - 6));
        }
    }

    /** Anda em linha reta, acompanha o terreno e joga para o alto quem estiver na frente, uma vez cada um. */
    private void tornado() {
        if (this.tickCount % 10 == 1) this.playSound(SoundEvents.ELYTRA_FLYING, 0.5F, 1.4F);
        if (!andar(VEL_TORNADO)) {
            this.discard();
            return;
        }
        for (LivingEntity e : perto(this.getBoundingBox().inflate(1.4D, 0.5D, 1.4D).expandTowards(0.0D, 4.0D, 0.0D))) {
            if (!atingidos.add(e.getUUID())) continue;
            ferir(e, 6.0F);
            double solto = 1.0D - Math.min(1.0D, e.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE));
            if (solto > 0.0D) e.setDeltaMovement(direcao.x * 0.35D, 0.35D + 0.75D * solto, direcao.z * 0.35D);
            e.hurtMarked = true;
            if (dono instanceof Invocador i) i.levantou(e);
        }
    }

    /** O circulo acende no chao e o feixe cai ali, onde o alvo estava. */
    private void raio() {
        if (this.tickCount == 1) this.playSound(SoundEvents.BEACON_ACTIVATE, 2.0F, 1.7F);
        if (this.tickCount != AVISO_RAIO) return;
        this.playSound(SoundEvents.FIRECHARGE_USE, 3.0F, 0.5F);
        this.playSound(SoundEvents.GENERIC_EXPLODE, 1.6F, 1.3F);
        particulas(ParticleTypes.LAVA, this.position().add(0.0D, 0.3D, 0.0D), 26, 0.8D, 0.1D);
        particulas(ParticleTypes.FLAME, this.position().add(0.0D, 0.6D, 0.0D), 50, 0.7D, 0.12D);
        for (LivingEntity e : noCirculo(RAIO_SOLAR, 6.0D)) if (ferir(e, 16.0F)) e.setSecondsOnFire(4);
    }

    /** Cai do ceu, rola em linha reta e deixa o chao quente por onde passou. */
    private void meteoro() {
        int t = this.tickCount;
        if (t <= QUEDA) {
            Vec3 alto = origem.subtract(direcao.scale(6.0D)).add(0.0D, ALTURA_DA_QUEDA, 0.0D);
            this.setPos(alto.lerp(origem, t / (double) QUEDA));
            if (t == 1) this.playSound(SoundEvents.GHAST_SHOOT, 4.0F, 0.4F);
            if (t < QUEDA) return;
            this.playSound(SoundEvents.GENERIC_EXPLODE, 3.0F, 0.6F);
            particulas(ParticleTypes.LAVA, this.position(), 40, 1.2D, 0.2D);
        }
        if (t <= QUEDA + ROLA) {
            if (t > QUEDA && !andar(VEL_METEORO)) this.tickCount = QUEDA + ROLA;      // bateu numa parede: para ali e so o rastro continua
            if (t % 6 == 0) this.playSound(SoundEvents.BLAZE_SHOOT, 1.0F, 0.4F);
            if (t % 3 == 0) rastro.add(new Brasa(this.position(), t + 60));
            if (t % 8 == 0 || t == QUEDA) for (LivingEntity e : noCirculo(2.1D, 3.2D)) if (ferir(e, 9.0F)) e.setSecondsOnFire(5);
        }
        rastro.removeIf(b -> b.ate() < t);
        if (t % 5 == 0) for (Brasa b : rastro) particulas(ParticleTypes.FLAME, b.onde().add(0.0D, 0.1D, 0.0D), 3, 0.7D, 0.01D);
        if (t % 10 == 0) {
            Set<LivingEntity> queimando = new HashSet<>();
            for (Brasa b : rastro) queimando.addAll(perto(new AABB(b.onde(), b.onde()).inflate(1.2D, 1.0D, 1.2D)));
            for (LivingEntity e : queimando) {
                ferir(e, 2.0F);
                e.setSecondsOnFire(2);
            }
        }
    }

    /** Verdadeiro enquanto a pedra existe; depois so o rastro queima. */
    public boolean rolando() {
        return this.tickCount <= QUEDA + ROLA;
    }

    /** Onda que abre para a frente. Um bloco entre ela e o alvo protege. */
    private void explosao() {
        if (this.tickCount == 1) this.playSound(SoundEvents.WARDEN_SONIC_BOOM, 2.0F, 1.5F);
        this.setPos(this.position().add(direcao.scale(VEL_EXPLOSAO)));
        double meia = meiaLargura(this.tickCount);
        Vec3 lado = new Vec3(-direcao.z, 0.0D, direcao.x), boca = origem.add(0.0D, 1.6D, 0.0D);
        for (LivingEntity e : perto(this.getBoundingBox().inflate(meia + 1.0D, 3.0D, meia + 1.0D))) {
            Vec3 d = e.position().subtract(this.position());
            if (Math.abs(d.dot(lado)) > meia || Math.abs(d.dot(direcao)) > 1.2D || atingidos.contains(e.getUUID())) continue;
            if (this.level().clip(new ClipContext(boca, e.getEyePosition(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() != HitResult.Type.MISS) continue;
            atingidos.add(e.getUUID());
            if (!ferir(e, 10.0F)) continue;
            empurrar(e, direcao.scale(1.9D), 0.45D);
            e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 50, 9, false, false, true), dono);
            e.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 50, 3, false, false, true), dono);
        }
    }

    public static double meiaLargura(float t) {
        return 1.4D + t * 0.24D;
    }

    /** Os Emblemas giram, o ceu responde e ele chega. */
    private void ritual() {
        if (!(this.level() instanceof ServerLevel s)) return;
        if (this.tickCount % 20 == 1) this.playSound(SoundEvents.RESPAWN_ANCHOR_CHARGE, 2.0F, 0.5F + this.tickCount * 0.008F);
        if (this.tickCount % 30 == 20) AltarPovosBlock.relampago(s, this.position().add(this.random.nextGaussian() * 6.0D, 0.0D, this.random.nextGaussian() * 6.0D));
        if (this.tickCount < Tipo.RITUAL.dura) return;
        AltarPovosBlock.chegar(s, this.position(), direcao);
        this.discard();
    }

    // ------------------------------------------------------------------ ajudas
    /** Um passo para a frente, subindo ou descendo ate 1 bloco. Falso se tem parede. */
    private boolean andar(double passo) {
        Vec3 la = this.position().add(direcao.scale(passo));
        for (int sobe = 0; sobe <= 1; sobe++) {
            BlockPos pe = BlockPos.containing(la.x, this.getY() + 0.3D + sobe, la.z);
            if (cheio(pe)) continue;
            double y = this.getY() + sobe;
            for (int i = 0; i < 3 && !cheio(BlockPos.containing(la.x, y - 0.3D, la.z)); i++) y -= 0.5D;
            this.setPos(la.x, y, la.z);
            return true;
        }
        return false;
    }

    private boolean cheio(BlockPos p) {
        return this.level().getBlockState(p).isCollisionShapeFullBlock(this.level(), p);
    }

    /** O chao mais perto deste ponto, para baixo ou um pouco para cima. */
    public static Vec3 piso(Level mundo, Vec3 p) {
        for (int i = 3; i >= -8; i--) {
            BlockPos b = BlockPos.containing(p.x, p.y - 0.5D + i, p.z);
            if (mundo.getBlockState(b).isCollisionShapeFullBlock(mundo, b) && !mundo.getBlockState(b.above()).isCollisionShapeFullBlock(mundo, b.above())) return new Vec3(p.x, b.getY() + 1.0D, p.z);
        }
        return p;
    }

    private boolean serve(LivingEntity e) {
        if (e == dono || !e.isAlive() || dono == null || !dono.canAttack(e)) return false;
        return dono instanceof Invocador i ? i.enfrenta(e) : Inimigos.de(dono, e);
    }

    private List<LivingEntity> perto(AABB caixa) {
        return this.level().getEntitiesOfClass(LivingEntity.class, caixa, this::serve);
    }

    private List<LivingEntity> noCirculo(double raio, double altura) {
        return this.level().getEntitiesOfClass(LivingEntity.class, new AABB(this.position(), this.position()).inflate(raio, altura, raio), e -> {
            double dx = e.getX() - this.getX(), dz = e.getZ() - this.getZ();
            return dx * dx + dz * dz <= raio * raio && serve(e);
        });
    }

    /** Falso se o golpe nao entrou. */
    private boolean ferir(LivingEntity e, float quanto) {
        e.invulnerableTime = 0;
        return e.hurt(this.damageSources().indirectMagic(this, dono), quanto * forca);
    }

    private void gelar(LivingEntity e, int ticks) {
        e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, 1, false, false, true), dono);
        if (e.canFreeze()) e.setTicksFrozen(Math.min(e.getTicksRequiredToFreeze() + 20, e.getTicksFrozen() + ticks));
    }

    private static void empurrar(LivingEntity e, Vec3 para, double alto) {
        double solto = 1.0D - Math.min(1.0D, e.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE));
        if (solto <= 0.0D) return;
        e.setDeltaMovement(para.x * solto, alto * solto, para.z * solto);
        e.hurtMarked = true;
    }

    private void particulas(ParticleOptions p, Vec3 onde, int quantas, double espalha, double rapidez) {
        if (this.level() instanceof ServerLevel s) s.sendParticles(p, onde.x, onde.y, onde.z, quantas, espalha, espalha, espalha, rapidez);
    }

    /** So na tela: o que o desenho nao cobre. */
    private void enfeitar(Tipo tipo) {
        Level m = this.level();
        switch (tipo) {
            case BOLA -> m.addParticle(orbe().particula, this.getX(), this.getY(), this.getZ(), 0.0D, 0.0D, 0.0D);
            case TORNADO -> {
                for (int i = 0; i < 6; i++) {
                    double a = this.random.nextDouble() * Math.PI * 2.0D, h = this.random.nextDouble() * 4.5D, r = 0.5D + h * 0.35D;
                    m.addParticle(i % 2 == 0 ? ParticleTypes.CLOUD : ParticleTypes.SNOWFLAKE, this.getX() + Math.cos(a) * r, this.getY() + h, this.getZ() + Math.sin(a) * r, -Math.sin(a) * 0.25D, 0.06D, Math.cos(a) * 0.25D);
                }
            }
            case PULSO -> {
                if (this.tickCount > AVISO_PULSO) return;
                for (int i = 0; i < 4; i++) {
                    double a = this.random.nextDouble() * Math.PI * 2.0D;
                    double x = Math.cos(a) * RAIO_PULSO, z = Math.sin(a) * RAIO_PULSO;
                    m.addParticle(ParticleTypes.ELECTRIC_SPARK, this.getX() + x, this.getY() + 0.2D, this.getZ() + z, -x * 0.12D, 0.08D, -z * 0.12D);
                }
            }
            case RAIO -> {
                if (this.tickCount > AVISO_RAIO) return;
                for (int i = 0; i < 5; i++) {
                    double a = this.random.nextDouble() * Math.PI * 2.0D;
                    m.addParticle(ParticleTypes.FLAME, this.getX() + Math.cos(a) * RAIO_SOLAR, this.getY() + 0.1D, this.getZ() + Math.sin(a) * RAIO_SOLAR, 0.0D, 0.03D, 0.0D);
                }
            }
            case METEORO -> {
                if (!rolando()) return;
                for (int i = 0; i < 6; i++) m.addParticle(i % 3 == 0 ? ParticleTypes.LARGE_SMOKE : ParticleTypes.FLAME, this.getRandomX(1.6D), this.getY() + this.random.nextDouble() * 2.6D, this.getRandomZ(1.6D), 0.0D, 0.05D, 0.0D);
            }
            case RITUAL -> {
                for (int i = 0; i < 3; i++) m.addParticle(Orbe.de(i).particula, this.getX() + this.random.nextGaussian() * 0.8D, this.getY() + 1.0D, this.getZ() + this.random.nextGaussian() * 0.8D, 0.0D, 0.12D, 0.0D);
            }
            default -> { }
        }
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 96.0D * 96.0D;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag nbt) {}

    @Override
    protected void addAdditionalSaveData(CompoundTag nbt) {}

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
