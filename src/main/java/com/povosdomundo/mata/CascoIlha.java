package com.povosdomundo.mata;

import com.povosdomundo.Sons;
import com.povosdomundo.cartas.CartaItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.PartEntity;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Casco-Ilha: um jabuti do tamanho de um morro. Anda devagar, nao ataca ninguem e da para subir nele pelos cipos enquanto ele caminha.
 * O casco e feito de partes solidas so na tela do jogador: quem manda no corpo do jogador e o jogo dele, e o servidor nao pode brigar por um passo de atraso.
 * As medidas acompanham o desenho (tools/arte/mata.py).
 */
public class CascoIlha extends Mob {

    private static final EntityDataAccessor<Boolean> ALTAR_ACESO = SynchedEntityData.defineId(CascoIlha.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> COM_FRUTO = SynchedEntityData.defineId(CascoIlha.class, EntityDataSerializers.BOOLEAN);
    /** Tick em que comecou a se sacudir; 0 quando esta quieta. */
    private static final EntityDataAccessor<Integer> SACODE = SynchedEntityData.defineId(CascoIlha.class, EntityDataSerializers.INT);

    /** Raio, base e topo de cada degrau do casco, em blocos. */
    private static final double[][] DEGRAUS = {{7.0D, 3.0D, 6.15D}, {5.5D, 6.0D, 8.15D}, {4.0D, 8.0D, 10.15D}};
    private static final double[][] OCTOGONO = {{1.0D, 0.4D}, {0.7D, 0.7D}, {0.4D, 1.0D}};
    public static final double TOPO = 10.15D;
    /** Onde ficam as coisas la em cima: x para a esquerda dela, z para a frente. */
    public static final Vec3 ALTAR = new Vec3(0.0D, TOPO, 1.6D), FRUTO = new Vec3(-0.9D, TOPO + 1.2D, -1.7D);
    private static final double CIPO_LARGO = 1.7D, SUBIDA = 0.17D;
    public static final int SACUDIDA = 60;
    private static final int AVISO = 34;

    private final Parte[] partes;
    private final Parte altar, fruto;

    private final Set<UUID> subiram = new HashSet<>(), avisados = new HashSet<>();
    private long frutoEm = 0L;
    private double raiva = 0.0D, passo = 0.0D;
    private float rumo;
    private int descansa = 100, anda = 0, pensa = 0;
    private Vec3 antes = Vec3.ZERO;
    private float giroAntes;
    /** So na tela: quanto as patas ja andaram. */
    public float passada, passadaAntes;

    public CascoIlha(EntityType<? extends CascoIlha> tipo, Level mundo) {
        super(tipo, mundo);
        partes = new Parte[DEGRAUS.length * OCTOGONO.length + 2];
        int n = 0;
        for (double[] d : DEGRAUS) for (double[] o : OCTOGONO) partes[n++] = new Parte(this, true, d[0] * o[0], d[2] - d[1], d[0] * o[1]);
        partes[n++] = altar = new Parte(this, false, 0.6D, 1.9D, 0.6D);
        partes[n] = fruto = new Parte(this, false, 0.55D, 1.1D, 0.55D);
        this.setId(ENTITY_COUNTER.getAndAdd(partes.length + 1) + 1);      // como o dragao: as partes usam os numeros seguintes
        this.noPhysics = true;
        this.blocksBuilding = false;
        this.setNoGravity(true);
        this.rumo = this.random.nextFloat() * 360.0F;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 1000.0D).add(Attributes.KNOCKBACK_RESISTANCE, 1.0D).add(Attributes.ARMOR, 20.0D);
    }

    // ------------------------------------------------------------------ partes
    /** Um pedaco dela que da para pisar, clicar e acertar. */
    public static class Parte extends PartEntity<CascoIlha> {
        private final boolean solida;
        private final double x, alto, z;

        Parte(CascoIlha dona, boolean solida, double x, double alto, double z) {
            super(dona);
            this.solida = solida;
            this.x = x;
            this.alto = alto;
            this.z = z;
        }

        void por(double px, double py, double pz) {
            this.setPos(px, py, pz);
            this.xo = this.xOld = px;
            this.yo = this.yOld = py;
            this.zo = this.zOld = pz;
        }

        @Override
        protected AABB makeBoundingBox() {
            return new AABB(this.getX() - x, this.getY(), this.getZ() - z, this.getX() + x, this.getY() + alto, this.getZ() + z);
        }

        @Override
        public boolean canBeCollidedWith() {
            return solida && this.level().isClientSide;
        }

        @Override
        public boolean isPickable() {
            return true;
        }

        @Override
        public boolean hurt(DamageSource fonte, float quanto) {
            return !this.isInvulnerableTo(fonte) && getParent().hurt(fonte, quanto);
        }

        @Override
        public InteractionResult interact(Player p, InteractionHand mao) {
            return getParent().mexer(this, p, mao);
        }

        @Override
        public boolean is(Entity outro) {
            return this == outro || getParent() == outro;
        }

        @Override
        protected void defineSynchedData() {
        }

        @Override
        protected void readAdditionalSaveData(CompoundTag tag) {
        }

        @Override
        protected void addAdditionalSaveData(CompoundTag tag) {
        }

        @Override
        public boolean shouldBeSaved() {
            return false;
        }
    }

    @Override
    public void setId(int id) {
        super.setId(id);
        if (partes != null) for (int i = 0; i < partes.length; i++) partes[i].setId(id + i + 1);
    }

    @Override
    public boolean isMultipartEntity() {
        return true;
    }

    @Override
    public PartEntity<?>[] getParts() {
        return partes;
    }

    public Parte altar() {
        return altar;
    }

    public Parte fruto() {
        return fruto;
    }

    private void arrumar() {
        for (int i = 0; i < partes.length - 2; i++) partes[i].por(getX(), getY() + DEGRAUS[i / OCTOGONO.length][1], getZ());
        Vec3 a = noMundo(ALTAR), f = noMundo(FRUTO);
        altar.por(a.x, a.y, a.z);
        fruto.por(f.x, f.y, f.z);
    }

    /** De medidas do corpo dela (x esquerda, z frente) para o mundo. */
    public Vec3 noMundo(Vec3 v) {
        double g = Math.toRadians(getYRot()), c = Math.cos(g), s = Math.sin(g);
        return new Vec3(getX() + v.x * c - v.z * s, getY() + v.y, getZ() + v.x * s + v.z * c);
    }

    private Vec3 noCorpo(Vec3 p) {
        double g = Math.toRadians(getYRot()), c = Math.cos(g), s = Math.sin(g), x = p.x - getX(), z = p.z - getZ();
        return new Vec3(x * c + z * s, p.y - getY(), -x * s + z * c);
    }

    // ------------------------------------------------------------------ dados
    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ALTAR_ACESO, true);
        this.entityData.define(COM_FRUTO, true);
        this.entityData.define(SACODE, 0);
    }

    public boolean altarAceso() {
        return this.entityData.get(ALTAR_ACESO);
    }

    public boolean comFruto() {
        return this.entityData.get(COM_FRUTO);
    }

    /** De 0 a 1 enquanto se sacode; -1 quieta. */
    public float sacudindo(float parcial) {
        int t = this.entityData.get(SACODE);
        return t == 0 ? -1.0F : Mth.clamp((SACUDIDA - t + parcial) / SACUDIDA, 0.0F, 1.0F);
    }

    // ------------------------------------------------------------------ cada tick
    @Override
    public void tick() {
        antes = this.position();
        giroAntes = this.getYRot();
        super.tick();
        this.setDeltaMovement(Vec3.ZERO);
        if (this.level() instanceof ServerLevel mundo) viver(mundo);
        this.yBodyRot = this.yHeadRot = this.getYRot();
        arrumar();
        Vec3 foi = this.position().subtract(antes);
        float girou = Mth.wrapDegrees(this.getYRot() - giroAntes);
        if (this.level().isClientSide) {
            passadaAntes = passada;
            passada += (float) foi.horizontalDistance() + Math.abs(girou) * 0.06F;
            for (Player p : this.level().players()) if (p.isLocalPlayer()) levar(p, foi, girou);
        } else {
            for (Player p : this.level().players()) cuidar((ServerPlayer) p);
        }
    }

    @Override
    public void travel(Vec3 rumo) {
    }

    /** Quem esta em cima ou agarrado nela. */
    public boolean aBordo(Player p) {
        if (p.isSpectator() || p.getAbilities().flying || p.isPassenger() || !p.isAlive()) return false;
        if (noCipo(p) >= 0) return true;
        double y = p.getY() - getY();
        if (y < DEGRAUS[0][1] || y > TOPO + 4.0D) return false;
        double dx = Math.abs(p.getX() - getX()), dz = Math.abs(p.getZ() - getZ());
        for (double[] o : OCTOGONO) if (dx < DEGRAUS[0][0] * o[0] + 0.3D && dz < DEGRAUS[0][0] * o[1] + 0.3D) return true;
        return false;
    }

    /** O degrau em cujos cipos o jogador esta encostado, ou -1. Ha cipos dos dois lados e atras. */
    public int noCipo(Player p) {
        if (p.isSpectator() || p.getAbilities().flying || p.isPassenger()) return -1;
        Vec3 v = noCorpo(p.position());
        for (int i = 0; i < DEGRAUS.length; i++) {
            double r = DEGRAUS[i][0], baixo = i == 0 ? 0.0D : DEGRAUS[i][1] - 0.1D, cima = DEGRAUS[i][2] + 0.6D;
            if (v.y < baixo || v.y > cima) continue;
            boolean lado = Math.abs(v.z) < CIPO_LARGO && Math.abs(Math.abs(v.x) - r) < 1.1D, atras = Math.abs(v.x) < CIPO_LARGO && Math.abs(-v.z - r) < 1.1D;
            if (lado || atras) return i;
        }
        return -1;
    }

    /** Na tela do proprio jogador: anda junto com ela e sobe pelos cipos. */
    private void levar(Player p, Vec3 foi, float girou) {
        if (!aBordo(p)) return;
        double g = Math.toRadians(girou), c = Math.cos(g), s = Math.sin(g), x = p.getX() - antes.x, z = p.getZ() - antes.z;
        Vec3 leva = new Vec3(foi.x + x * c - z * s - x, foi.y, foi.z + x * s + z * c - z);
        if (leva.lengthSqr() > 1.0E-9D && leva.lengthSqr() < 4.0D && !this.level().getBlockCollisions(p, p.getBoundingBox().move(leva)).iterator().hasNext()) {
            p.setPos(p.getX() + leva.x, p.getY() + leva.y, p.getZ() + leva.z);
        }
        int degrau = noCipo(p);
        if (degrau < 0) return;
        Vec3 no = noCorpo(p.position()), v = p.getDeltaMovement();
        double r = DEGRAUS[degrau][0], cima = DEGRAUS[degrau][2];
        boolean lado = Math.abs(no.z) < CIPO_LARGO && Math.abs(Math.abs(no.x) - r) < 1.1D;
        Vec3 fora = noMundo(lado ? new Vec3(Math.signum(no.x), 0.0D, 0.0D) : new Vec3(0.0D, 0.0D, -1.0D)).subtract(this.position());
        double falta = r + 0.45D - (lado ? Math.abs(no.x) : -no.z), indo = v.dot(fora);
        boolean sobe = p.zza > 0.0F && Vec3.directionFromRotation(0.0F, p.getYRot()).dot(fora) < 0.3D;
        if (no.y >= cima - 0.01D) {
            // passou da beirada: um empurrao para dentro, senao ele cai de volta antes de pisar no degrau
            if (!sobe || p.onGround()) return;
            v = v.add(fora.scale(Math.min(-0.15D - indo, 0.0D)));
            p.setDeltaMovement(v.x, Math.max(v.y, no.y < cima + 0.15D ? 0.1D : 0.0D), v.z);
        } else {
            // enquanto sobe fica do lado de fora do casco, senao iria parar debaixo da barriga
            double y = sobe ? SUBIDA : p.isShiftKeyDown() ? 0.0D : p.onGround() ? v.y : Math.max(v.y, -0.13D);
            v = new Vec3(Mth.clamp(v.x, -0.15D, 0.15D), y, Mth.clamp(v.z, -0.15D, 0.15D));
            indo = v.dot(fora);
            if (falta > -0.1D && indo < falta * 0.5D) v = v.add(fora.scale(Math.min(falta * 0.5D, 0.3D) - indo));
            p.setDeltaMovement(v);
        }
        p.resetFallDistance();
    }

    /** No servidor: nao deixa o jogo achar que quem esta em cima dela esta voando, e percebe quem chegou ao alto. */
    private void cuidar(ServerPlayer p) {
        if (!aBordo(p)) {
            if (this.tickCount % 20 == 0 && p.distanceToSqr(this) < 45.0D * 45.0D && avisados.add(p.getUUID())) p.displayClientMessage(Mata.texto("perto").withStyle(ChatFormatting.GREEN), true);
            return;
        }
        p.verticalCollisionBelow = true;
        if (noCipo(p) >= 0) p.resetFallDistance();
        if (this.tickCount % 10 == 0 && p.getY() > getY() + TOPO - 0.4D && p.position().subtract(this.position()).horizontalDistance() < 4.4D) chegouAoAlto(p);
    }

    public void chegouAoAlto(ServerPlayer p) {
        if (subiram.add(p.getUUID())) VistaDoAlto.comecar(p, this.blockPosition());
    }

    // ------------------------------------------------------------------ andar
    private void viver(ServerLevel mundo) {
        if (raiva > 0.0D) raiva = Math.max(0.0D, raiva - 0.03D);
        int t = this.entityData.get(SACODE);
        if (t > 0) {
            this.entityData.set(SACODE, t - 1);
            if (SACUDIDA - t == AVISO) derrubar(mundo);
            return;
        }
        if (!comFruto() && this.tickCount % 100 == 0 && mundo.getGameTime() >= frutoEm) this.entityData.set(COM_FRUTO, true);
        if (this.random.nextInt(900) == 0) mundo.playSound(null, this.getX(), this.getY() + 4.0D, this.getZ(), Sons.ILHA_VOZ.get(), SoundSource.NEUTRAL, 2.5F, 0.9F + this.random.nextFloat() * 0.2F);
        double chao = chao(mundo, this.getX(), this.getZ());
        double y = Double.isNaN(chao) ? 0.0D : Mth.clamp(chao - this.getY(), -0.08D, 0.08D);
        double vel = MataConfig.ILHA_VELOCIDADE.get() / 20.0D;
        if (descansa > 0) {
            descansa--;
            if (descansa == 0) anda = 1600 + this.random.nextInt(1600);
            vel = 0.0D;
        } else if (--anda <= 0) {
            descansa = 300 + this.random.nextInt(300);
        } else {
            if (--pensa <= 0) {
                pensa = 40;
                if (!escolher(mundo)) {
                    descansa = 200;
                    vel = 0.0D;
                }
            }
            float falta = Mth.wrapDegrees(rumo - this.getYRot());
            this.setYRot(this.getYRot() + Mth.clamp(falta, -0.35F, 0.35F));
            if (Math.abs(falta) > 50.0F) vel = 0.0D;
        }
        Vec3 frente = Vec3.directionFromRotation(0.0F, this.getYRot());
        if (vel > 0.0D || y != 0.0D) this.setPos(this.getX() + frente.x * vel, this.getY() + y, this.getZ() + frente.z * vel);
        passo += vel;
        if (passo > 1.75D) {
            passo = 0.0D;
            pisar(mundo);
        }
    }

    private void pisar(ServerLevel mundo) {
        mundo.playSound(null, this.getX(), this.getY(), this.getZ(), Sons.ILHA_PASSO.get(), SoundSource.NEUTRAL, 2.0F, 0.9F + this.random.nextFloat() * 0.2F);
        Vec3 pe = noMundo(new Vec3(this.random.nextBoolean() ? 4.2D : -4.2D, 0.2D, this.random.nextBoolean() ? 4.2D : -4.2D));
        var bloco = mundo.getBlockState(BlockPos.containing(pe).below());
        if (!bloco.isAir()) mundo.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, bloco), pe.x, pe.y, pe.z, 40, 1.4D, 0.1D, 1.4D, 0.1D);
    }

    /** O chao debaixo das quatro patas: a media, sem deixar nenhuma muito enterrada. */
    private double chao(ServerLevel mundo, double x, double z) {
        double soma = 0.0D, maior = -1000.0D;
        for (int i = 0; i < 4; i++) {
            BlockPos p = BlockPos.containing(x + (i % 2 == 0 ? 4 : -4), 0.0D, z + (i < 2 ? 4 : -4));
            if (!mundo.isLoaded(p)) return Double.NaN;
            int h = mundo.getHeight(Heightmap.Types.OCEAN_FLOOR, p.getX(), p.getZ());
            soma += h;
            maior = Math.max(maior, h);
        }
        return Math.max(soma / 4.0D, maior - 1.0D);
    }

    /** Escolhe para onde ir: de preferencia em frente, desviando de arvore, casa, barranco e agua funda. */
    private boolean escolher(ServerLevel mundo) {
        float melhor = 0.0F;
        double menor = 1000.0D;
        for (int i = 0; i < 16; i++) {
            float a = i * 22.5F;
            double custo = Math.abs(Mth.wrapDegrees(a)) * 0.02D + this.random.nextDouble() * 0.6D;
            Vec3 f = Vec3.directionFromRotation(0.0F, this.getYRot() + a), l = new Vec3(-f.z, 0.0D, f.x);
            for (int d = 5; d <= 17 && custo < menor; d += 3) {
                for (int w = -6; w <= 6; w += 2) {
                    int x = Mth.floor(getX() + f.x * d + l.x * w), z = Mth.floor(getZ() + f.z * d + l.z * w);
                    if (!mundo.isLoaded(new BlockPos(x, 0, z))) {
                        custo += 200.0D;
                        break;
                    }
                    int fundo = mundo.getHeight(Heightmap.Types.OCEAN_FLOOR, x, z), copa = mundo.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
                    if (Math.abs(fundo - getY()) > 2.6D + d * 0.12D || copa - fundo > 2) custo += 60.0D / d;
                }
            }
            if (custo < menor) {
                menor = custo;
                melhor = a;
            }
        }
        rumo = this.getYRot() + melhor;
        return menor < 12.0D;
    }

    /** Para testes e para a camera: comeca a andar ja, nesta direcao. */
    public void andar(float giro) {
        this.setYRot(giro);
        rumo = giro;
        descansa = 0;
        anda = 4000;
        pensa = 100000;
    }

    // ------------------------------------------------------------------ altar e fruto
    private InteractionResult mexer(Parte parte, Player p, InteractionHand mao) {
        if (parte != altar && parte != fruto) return InteractionResult.PASS;
        if (parte == altar && mao == InteractionHand.OFF_HAND) return InteractionResult.PASS;
        if (p instanceof ServerPlayer s) {
            if (parte == fruto) colher(s);
            else copiar(s, p.getItemInHand(mao));
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    public boolean copiar(ServerPlayer p, ItemStack carta) {
        if (!altarAceso()) {
            p.displayClientMessage(Mata.texto("altar.apagado").withStyle(ChatFormatting.GRAY), true);
            return false;
        }
        if (!(carta.getItem() instanceof CartaItem)) {
            p.displayClientMessage(Mata.texto("altar.mostre").withStyle(ChatFormatting.AQUA), true);
            return false;
        }
        this.entityData.set(ALTAR_ACESO, false);
        ItemStack copia = carta.copyWithCount(1);
        p.displayClientMessage(Mata.texto("altar.copiou", copia.getHoverName()).withStyle(ChatFormatting.AQUA), true);
        p.getInventory().placeItemBackInInventory(copia);
        ServerLevel mundo = p.serverLevel();
        mundo.playSound(null, altar.getX(), altar.getY(), altar.getZ(), Sons.ILHA_ALTAR.get(), SoundSource.NEUTRAL, 1.4F, 1.0F);
        mundo.sendParticles(ParticleTypes.ENCHANT, altar.getX(), altar.getY() + 1.6D, altar.getZ(), 80, 0.4D, 0.5D, 0.4D, 0.6D);
        mundo.sendParticles(ParticleTypes.END_ROD, altar.getX(), altar.getY() + 1.4D, altar.getZ(), 20, 0.2D, 0.4D, 0.2D, 0.05D);
        return true;
    }

    public boolean colher(ServerPlayer p) {
        if (!comFruto()) {
            p.displayClientMessage(Mata.texto("fruto.verde").withStyle(ChatFormatting.GRAY), true);
            return false;
        }
        this.entityData.set(COM_FRUTO, false);
        frutoEm = this.level().getGameTime() + MataConfig.FRUTO_DIAS.get() * 24000L;
        p.getInventory().placeItemBackInInventory(new ItemStack(Mata.FRUTO.get()));
        this.level().playSound(null, fruto.getX(), fruto.getY(), fruto.getZ(), SoundEvents.CAVE_VINES_PICK_BERRIES, SoundSource.NEUTRAL, 1.2F, 0.7F);
        return true;
    }

    // ------------------------------------------------------------------ apanhar
    /** Nao morre de pancada: junta paciencia ate se sacudir. */
    @Override
    public boolean hurt(DamageSource fonte, float quanto) {
        if (fonte.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurt(fonte, quanto);
        if (this.level().isClientSide || !(fonte.getEntity() instanceof Player p)) return false;
        if (this.entityData.get(SACODE) > 0) return false;
        double antes = raiva, paciencia = MataConfig.ILHA_PACIENCIA.get();
        raiva += quanto * (p.getMainHandItem().getItem() instanceof PickaxeItem ? 3.0D : 1.0D);
        this.playSound(SoundEvents.DEEPSLATE_BREAK, 1.2F, 0.6F);
        if (raiva >= paciencia) sacudir();
        else if (antes < paciencia * 0.4D && raiva >= paciencia * 0.4D) p.displayClientMessage(Mata.texto("aviso").withStyle(ChatFormatting.GOLD), true);
        return true;
    }

    public void sacudir() {
        raiva = 0.0D;
        this.entityData.set(SACODE, SACUDIDA);
        this.level().playSound(null, this.getX(), this.getY() + 5.0D, this.getZ(), Sons.ILHA_SACODE.get(), SoundSource.NEUTRAL, 3.0F, 1.0F);
        for (Player p : this.level().players()) if (aBordo(p)) p.displayClientMessage(Mata.texto("sacode").withStyle(ChatFormatting.RED), true);
    }

    private void derrubar(ServerLevel mundo) {
        for (ServerPlayer p : mundo.players()) {
            if (!aBordo(p)) continue;
            Vec3 fora = p.position().subtract(this.position()).multiply(1.0D, 0.0D, 1.0D);
            fora = fora.lengthSqr() < 0.1D ? Vec3.directionFromRotation(0.0F, this.random.nextFloat() * 360.0F) : fora.normalize();
            p.setDeltaMovement(fora.x * 1.5D, 0.75D, fora.z * 1.5D);
            p.hurtMarked = true;
        }
        mundo.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MOSS_BLOCK.defaultBlockState()), getX(), getY() + 8.0D, getZ(), 300, 5.0D, 2.0D, 5.0D, 0.3D);
    }

    // ------------------------------------------------------------------ o que ela nao faz
    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(Entity outro) {
    }

    @Override
    protected void pushEntities() {
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean canBeLeashed(Player p) {
        return false;
    }

    @Override
    public boolean canChangeDimensions() {
        return false;
    }

    @Override
    protected boolean canRide(Entity outro) {
        return false;
    }

    @Override
    public boolean requiresCustomPersistence() {
        return true;
    }

    @Override
    public boolean removeWhenFarAway(double longe) {
        return false;
    }

    // ------------------------------------------------------------------ desenho
    @Override
    public AABB getBoundingBoxForCulling() {
        return new AABB(getX() - 11.0D, getY() - 1.0D, getZ() - 11.0D, getX() + 11.0D, getY() + 17.0D, getZ() + 11.0D);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 200.0D * 200.0D;
    }

    /** A luz do corpo e a de cima do casco, e nao a do chao debaixo dele. */
    @Override
    public Vec3 getLightProbePosition(float parcial) {
        return this.getPosition(parcial).add(0.0D, TOPO + 2.0D, 0.0D);
    }

    // ------------------------------------------------------------------ gravacao
    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("AltarApagado", !altarAceso());
        tag.putBoolean("SemFruto", !comFruto());
        tag.putLong("FrutoEm", frutoEm);
        ListTag quem = new ListTag();
        for (UUID u : subiram) quem.add(NbtUtils.createUUID(u));
        tag.put("Subiram", quem);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(ALTAR_ACESO, !tag.getBoolean("AltarApagado"));
        this.entityData.set(COM_FRUTO, !tag.getBoolean("SemFruto"));
        frutoEm = tag.getLong("FrutoEm");
        subiram.clear();
        for (Tag u : tag.getList("Subiram", Tag.TAG_INT_ARRAY)) subiram.add(NbtUtils.loadUUID(u));
        rumo = this.getYRot();
    }
}
