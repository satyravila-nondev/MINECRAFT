package com.povosdomundo.entity.boss;

import com.povosdomundo.ModItems;
import com.povosdomundo.entity.anim.Golpe;
import com.povosdomundo.portal.Arena;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.EnumSet;

/**
 * Boss do portao 3, montada em um felino. O felino faz parte dela (ver client/MiranaRenderer): nao ha montaria para matar.
 * - RONDA: cavalga em volta do alvo, longe do alcance das espadas, e atira. Na furia, 3 flechas por vez, em leque.
 * - SALTO: quando alguem encosta, o felino se abaixa e salta para o lado mais vazio da praca.
 *   Entre um salto e outro o felino esta cansado e anda devagar: e a hora de bater.
 * - FLECHA DA LUA: mira por 1,3 s; no fim a linha do tiro acende no ar e nao muda mais. Vai em linha reta e atordoa.
 *   Quanto mais longe voar, mais doi e mais tempo atordoa. Escudo, pilar ou um passo para o lado evitam.
 */
public class Mirana extends BossDaArena {

    private enum Especial { NENHUM, SALTO, FLECHA }

    /** Quem chega a esta distancia a faz saltar. */
    public static final double PERTO = 5.0D;
    private static final double DISTANCIA_IDEAL = 14.0D, ALCANCE_TIRO = 34.0D, MINIMO_FLECHA = 6.0D;
    private static final double SALTO = 12.0D, BORDA = 24.0D;
    private static final int ABAIXAR = 6, MIRA_TRAVADA = 18, DISPARO = 26;
    private static final float DANO_TIRO = 12.0F, FORCA_TIRO = 2.0F;

    private Especial especial = Especial.NENHUM;
    private int relogio = 0;
    private int esperaTiro = 20, esperaFlecha = 90, esperaSalto = 40;
    @Nullable
    private Vec3 destino, origem, linha;

    public Mirana(EntityType<? extends Mirana> tipo, Level mundo) {
        super(tipo, mundo, BossEvent.BossBarColor.BLUE);
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.ARCO_LUNAR.get()));
        this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 650.0D).add(Attributes.ATTACK_DAMAGE, 18.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.34D).add(Attributes.ARMOR, 10.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D).add(Attributes.FOLLOW_RANGE, 64.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(2, new Ronda());
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 24.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public int portao() {
        return 3;
    }

    @Override
    public Golpe golpe() {
        return Golpe.ARCO;
    }

    @Override
    protected boolean ocupado() {
        return especial != Especial.NENHUM;
    }

    public boolean saltando() {
        return especial == Especial.SALTO;
    }

    public boolean mirando() {
        return especial == Especial.FLECHA;
    }

    @Override
    protected void enfurecer() {
        this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.39D);
        esperaFlecha = Math.min(esperaFlecha, 20);
    }

    @Override
    protected void lutar() {
        if (esperaTiro > 0) esperaTiro--;
        if (esperaFlecha > 0) esperaFlecha--;
        if (esperaSalto > 0) esperaSalto--;
        LivingEntity alvo = this.getTarget();
        switch (especial) {
            case SALTO -> saltar();
            case FLECHA -> mirar(alvo);
            default -> {
                if (esperaSalto == 0 && this.onGround() && alguemPerto()) {
                    destino = paraOnde();
                    if (destino == null) esperaSalto = 20;      // encurralada: tenta de novo logo
                    else comecarSalto();
                } else if (serve(alvo) && this.distanceTo(alvo) < ALCANCE_TIRO && this.hasLineOfSight(alvo)) {
                    if (esperaFlecha == 0 && this.distanceTo(alvo) > MINIMO_FLECHA) comecarFlecha();
                    else if (esperaTiro == 0) atirar(alvo);
                }
            }
        }
    }

    private void acabar() {
        especial = Especial.NENHUM;
        relogio = 0;
        destino = null;
        origem = null;
        linha = null;
    }

    // ------------------------------------------------------------------ salto
    private boolean alguemPerto() {
        return !this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(PERTO), e ->
                e != this && (e instanceof Player || e == this.getTarget()) && this.canAttack(e) && this.distanceTo(e) < PERTO).isEmpty();
    }

    private void comecarSalto() {
        especial = Especial.SALTO;
        relogio = 0;
        this.getNavigation().stop();
        this.level().broadcastEntityEvent(this, EVENTO_ESPECIAL);
        this.playSound(SoundEvents.OCELOT_HURT, 2.0F, 0.5F);
    }

    /** O ponto livre a um salto daqui que fica mais longe de todos os jogadores. */
    @Nullable
    private Vec3 paraOnde() {
        Vec3 melhor = null;
        double nota = 0.0D;
        var perigos = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(40.0D), e -> e != this && (e instanceof Player || e == this.getTarget()) && this.canAttack(e));
        double inicio = this.random.nextDouble() * Math.PI;
        for (int i = 0; i < 16; i++) {
            double a = inicio + Math.PI * 0.125D * i;
            Vec3 p = this.position().add(Math.cos(a) * SALTO, 0.0D, Math.sin(a) * SALTO);
            if (!naPraca(p, BORDA) || !livre(p)) continue;
            double perto = 100.0D;
            for (LivingEntity e : perigos) perto = Math.min(perto, e.position().distanceTo(p));
            if (perto > nota) {
                nota = perto;
                melhor = p;
            }
        }
        return melhor;
    }

    /** Fora da arena nao ha borda para respeitar. */
    private boolean naPraca(Vec3 p, double raio) {
        if (this.level().dimension() != Arena.DIMENSAO) return true;
        double dx = p.x - Arena.CENTRO.getX() - 0.5D, dz = p.z - Arena.CENTRO.getZ() - 0.5D;
        return dx * dx + dz * dz <= raio * raio;
    }

    /** Chao firme na chegada e nada no caminho. */
    private boolean livre(Vec3 p) {
        BlockPos chao = BlockPos.containing(p).below();
        if (!this.level().getBlockState(chao).isSolid() && !this.level().getBlockState(chao.below()).isSolid()) return false;
        if (!this.level().noCollision(this, this.getBoundingBox().move(p.subtract(this.position())).move(0.0D, 0.6D, 0.0D))) return false;
        for (double altura : new double[]{1.0D, 2.8D}) {
            Vec3 de = this.position().add(0.0D, altura, 0.0D);
            if (this.level().clip(new ClipContext(de, p.add(0.0D, altura, 0.0D), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() != HitResult.Type.MISS) return false;
        }
        return true;
    }

    private void saltar() {
        this.getNavigation().stop();
        if (++relogio == ABAIXAR && destino != null) {
            double dx = destino.x - this.getX(), dz = destino.z - this.getZ(), longe = Math.max(0.1D, Math.sqrt(dx * dx + dz * dz));
            float giro = (float) Math.toDegrees(Math.atan2(-dx, dz));
            this.setYRot(giro);
            this.setYBodyRot(giro);
            double passo = longe / 8.4D;      // soma do deslize no ar em 15 ticks
            this.setDeltaMovement(dx / longe * passo, 0.6D, dz / longe * passo);
            this.hasImpulse = true;
            this.playSound(SoundEvents.GOAT_LONG_JUMP, 2.5F, 0.8F);
            if (this.level() instanceof ServerLevel s) s.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.2D, this.getZ(), 24, 0.8D, 0.1D, 0.8D, 0.05D);
        }
        if (relogio > ABAIXAR && this.level() instanceof ServerLevel s) s.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 0.8D, this.getZ(), 2, 0.6D, 0.4D, 0.6D, 0.01D);
        if (relogio > ABAIXAR + 4 && this.onGround() || relogio > 40) {
            esperaSalto = emFuria() ? 80 : 130;
            esperaTiro = Math.min(esperaTiro, 6);
            this.playSound(SoundEvents.CAMEL_STEP, 2.0F, 0.6F);
            acabar();
        }
    }

    // ------------------------------------------------------------------ flecha da lua
    private Vec3 arco() {
        Vec3 frente = Vec3.directionFromRotation(0.0F, this.yHeadRot);
        return this.position().add(frente.x * 0.9D, 2.35D, frente.z * 0.9D);
    }

    private void comecarFlecha() {
        especial = Especial.FLECHA;
        relogio = 0;
        this.getNavigation().stop();
        this.playSound(SoundEvents.CROSSBOW_LOADING_START, 2.5F, 0.6F);
    }

    private void mirar(@Nullable LivingEntity alvo) {
        this.getNavigation().stop();
        if (++relogio < MIRA_TRAVADA && !serve(alvo)) {
            esperaFlecha = 40;
            acabar();
            return;
        }
        if (!(this.level() instanceof ServerLevel s)) return;
        if (relogio <= MIRA_TRAVADA && alvo != null) {
            virarPara(alvo.position());
            linha = alvo.position().add(0.0D, alvo.getBbHeight() * 0.55D, 0.0D);
        }
        if (relogio <= MIRA_TRAVADA) origem = arco();
        Vec3 arco = origem;
        s.sendParticles(ParticleTypes.END_ROD, arco.x, arco.y, arco.z, 2, 0.25D, 0.25D, 0.25D, 0.02D);
        if (relogio == MIRA_TRAVADA) {      // a partir daqui a linha nao muda: e a hora de sair dela
            this.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 3.0F, 1.6F);
            Vec3 passo = linha.subtract(arco).normalize();
            for (double d = 1.0D; d < 36.0D; d += 0.6D) s.sendParticles(ParticleTypes.END_ROD, arco.x + passo.x * d, arco.y + passo.y * d, arco.z + passo.z * d, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
        if (relogio == DISPARO) {
            FlechaLunar.doBoss(this, arco, linha.subtract(arco));
            this.swing(InteractionHand.MAIN_HAND);
            this.playSound(SoundEvents.TRIDENT_RIPTIDE_1, 2.0F, 1.5F);
            esperaFlecha = emFuria() ? 130 : 200;
            esperaTiro = 30;
        }
        if (relogio >= DISPARO + 8) acabar();
    }

    private void virarPara(Vec3 onde) {
        float giro = (float) Math.toDegrees(Math.atan2(this.getX() - onde.x, onde.z - this.getZ()));
        this.setYRot(Mth.approachDegrees(this.getYRot(), giro, 25.0F));
        this.setYBodyRot(this.getYRot());
        this.setYHeadRot(this.getYRot());
        this.getLookControl().setLookAt(onde.x, onde.y + 1.2D, onde.z, 60.0F, 60.0F);
    }

    // ------------------------------------------------------------------ tiros comuns
    private void atirar(LivingEntity alvo) {
        esperaTiro = emFuria() ? 30 : 34;
        this.swing(InteractionHand.MAIN_HAND);
        this.playSound(SoundEvents.ARROW_SHOOT, 1.5F, 0.8F + this.random.nextFloat() * 0.2F);
        for (int i = emFuria() ? -1 : 0; i <= (emFuria() ? 1 : 0); i++) {
            Arrow flecha = new Arrow(this.level(), this);
            flecha.setPos(arco());
            flecha.pickup = AbstractArrow.Pickup.DISALLOWED;
            flecha.setBaseDamage(DANO_TIRO / FORCA_TIRO);
            Vec3 ate = alvo.position().add(0.0D, alvo.getBbHeight() * 0.5D, 0.0D).subtract(flecha.position());
            Vec3 lado = ate.yRot((float) Math.toRadians(11.0D * i));
            flecha.shoot(lado.x, ate.y + ate.horizontalDistance() * 0.055D, lado.z, FORCA_TIRO, 1.5F);
            this.level().addFreshEntity(flecha);
        }
    }

    /** Cavalga em volta do alvo, sem deixar que ele chegue perto nem suma atras de um pilar. */
    private final class Ronda extends Goal {

        private int lado = 1, repensar = 0;

        private Ronda() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return serve(getTarget());
        }

        @Override
        public void start() {
            setAggressive(true);
            repensar = 0;
        }

        @Override
        public void stop() {
            setAggressive(false);
            getNavigation().stop();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity alvo = getTarget();
            if (alvo == null || ocupado()) return;
            getLookControl().setLookAt(alvo, 40.0F, 40.0F);
            if (--repensar > 0 && !getNavigation().isDone()) return;
            repensar = 12;
            if (!hasLineOfSight(alvo)) {
                getNavigation().moveTo(alvo, 1.0D);
                return;
            }
            if (random.nextInt(8) == 0) lado = -lado;
            for (int i = 0; i < 2; i++) {      // na borda da praca, da a volta pelo outro lado
                Vec3 p = volta(alvo, lado);
                if (naPraca(p, BORDA) && getNavigation().moveTo(p.x, p.y, p.z, ritmo(alvo))) return;
                lado = -lado;
            }
            Vec3 meio = Vec3.atBottomCenterOf(Arena.CENTRO.above());
            if (level().dimension() == Arena.DIMENSAO) getNavigation().moveTo(meio.x, meio.y, meio.z, 1.2D);
        }

        /** Com alguem perto, o felino foge se pode saltar; recem saltado, esta cansado e da tempo de bater. */
        private double ritmo(LivingEntity alvo) {
            return distanceTo(alvo) > 8.0F ? 1.0D : esperaSalto > 0 ? 0.6D : 1.2D;
        }

        private Vec3 volta(LivingEntity alvo, int lado) {
            double a = Math.atan2(getZ() - alvo.getZ(), getX() - alvo.getX()) + lado * 0.6D;
            return new Vec3(alvo.getX() + Math.cos(a) * DISTANCIA_IDEAL, getY(), alvo.getZ() + Math.sin(a) * DISTANCIA_IDEAL);
        }
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.OCELOT_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.PLAYER_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.OCELOT_DEATH; }
    @Override protected float getSoundVolume() { return 1.6F; }
    @Override public float getVoicePitch() { return 0.7F; }
}
