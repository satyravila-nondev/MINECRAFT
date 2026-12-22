package com.povosdomundo.cartas;

import com.povosdomundo.PovosDoMundo;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.List;
import java.util.UUID;

/** Efeitos das cartas (com a arma na mao principal) e drop das cartas. */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CartasEventos {

    private static final UUID DANO_UUID = UUID.fromString("5e0c1f4a-7b1d-4b52-9a37-0d6b8f2c4e01");
    private static final UUID ARMADURA_UUID = UUID.fromString("5e0c1f4a-7b1d-4b52-9a37-0d6b8f2c4e02");
    private static final UUID VELOCIDADE_UUID = UUID.fromString("5e0c1f4a-7b1d-4b52-9a37-0d6b8f2c4e03");

    // ------------------------------------------------------------------ atributos
    @SubscribeEvent
    public static void aoCalcularAtributos(ItemAttributeModifierEvent event) {
        ItemStack arma = event.getItemStack();
        if (event.getSlotType() != EquipmentSlot.MAINHAND || !arma.hasTag()) return;
        for (CartaItem carta : Encaixes.cartas(arma)) {
            if (carta.tipo().campeao()) continue;
            switch (carta.tipo().atributo) {
                case DANO -> {
                    // em arcos o dano vai para a flecha (ver aoDisparar)
                    if (!(arma.getItem() instanceof ProjectileWeaponItem)) {
                        event.addModifier(Attributes.ATTACK_DAMAGE, new AttributeModifier(DANO_UUID, "Carta: dano",
                                carta.valor(), AttributeModifier.Operation.ADDITION));
                    }
                }
                case ARMADURA -> event.addModifier(Attributes.ARMOR, new AttributeModifier(ARMADURA_UUID, "Carta: armadura",
                        carta.valor(), AttributeModifier.Operation.ADDITION));
                case VELOCIDADE -> event.addModifier(Attributes.MOVEMENT_SPEED, new AttributeModifier(VELOCIDADE_UUID, "Carta: velocidade",
                        carta.valor(), AttributeModifier.Operation.MULTIPLY_BASE));
            }
        }
    }

    // ------------------------------------------------------------------ combate
    /** A flecha guarda as cartas do arco no momento do disparo. */
    @SubscribeEvent
    public static void aoDisparar(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || event.loadedFromDisk()) return;
        if (!(event.getEntity() instanceof AbstractArrow flecha) || !(flecha.getOwner() instanceof LivingEntity dono)) return;
        ItemStack arco = dono.getMainHandItem().getItem() instanceof ProjectileWeaponItem ? dono.getMainHandItem() : dono.getOffhandItem();
        if (!(arco.getItem() instanceof ProjectileWeaponItem)) return;
        List<CartaItem> cartas = Encaixes.cartas(arco);
        if (!cartas.isEmpty()) {
            flecha.getPersistentData().put(Encaixes.NBT_CARTAS, Encaixes.gravar(cartas));
        }
    }

    @SubscribeEvent
    public static void aoFerir(LivingHurtEvent event) {
        LivingEntity alvo = event.getEntity();
        if (alvo.level().isClientSide || !(event.getSource().getEntity() instanceof LivingEntity atacante)) return;
        Entity direto = event.getSource().getDirectEntity();
        boolean flecha = direto instanceof AbstractArrow;
        List<CartaItem> cartas;
        if (flecha) {
            cartas = Encaixes.ler(direto.getPersistentData().getList(Encaixes.NBT_CARTAS, Tag.TAG_STRING));
        } else if (direto == atacante) {
            cartas = Encaixes.cartas(atacante.getMainHandItem());
        } else {
            return;
        }
        if (cartas.isEmpty()) return;

        RandomSource random = atacante.getRandom();
        float dano = event.getAmount();
        for (CartaItem carta : cartas) {
            switch (carta.tipo()) {
                case CAMPEAO_GOBLIN -> {
                    if (pelasCostas(atacante, alvo)) dano *= 1.25F;
                }
                case CAMPEAO_KOBOLD -> {
                    if (random.nextFloat() < 0.10F) alvo.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 9), atacante);
                }
                case CAMPEAO_LIZARDFOLK -> {
                    if (random.nextFloat() < 0.20F) alvo.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0), atacante);
                }
                case CAMPEAO_ANAO -> dano += Math.min(2.0F, alvo.getArmorValue() * 0.10F);
                case CAMPEAO_ELFO -> {
                    if (random.nextFloat() < 0.15F) atacante.heal(1.0F);
                }
                default -> {
                    if (flecha && carta.tipo().atributo == Atributo.DANO) dano += (float) carta.valor();
                }
            }
        }
        event.setAmount(dano);
    }

    private static boolean pelasCostas(LivingEntity atacante, LivingEntity alvo) {
        Vec3 ate = atacante.position().subtract(alvo.position()).normalize();
        return alvo.getViewVector(1.0F).normalize().dot(ate) < -0.3D;
    }

    // ------------------------------------------------------------------ drops
    @SubscribeEvent
    public static void aoCairItens(LivingDropsEvent event) {
        LivingEntity morto = event.getEntity();
        if (morto.level().isClientSide || !event.isRecentlyHit()
                || !morto.level().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) return;
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(morto.getType());
        if (id == null || !PovosDoMundo.MOD_ID.equals(id.getNamespace())) return;
        TipoCarta tipo = TipoCarta.daEntidade(id.getPath());
        if (tipo == null) return;
        NivelCarta nivel = sortear(tipo, morto.getRandom().nextDouble());
        if (nivel == null) return;
        event.getDrops().add(new ItemEntity(morto.level(), morto.getX(), morto.getY() + 0.5D, morto.getZ(),
                new ItemStack(Cartas.item(tipo, nivel))));
    }

    /** No maximo uma carta por criatura; o nivel mais raro e testado primeiro. */
    @Nullable
    static NivelCarta sortear(TipoCarta tipo, double r) {
        if (tipo.campeao()) {
            return r < CartasConfig.DROP_CAMPEAO.get() ? NivelCarta.CAMPEAO : null;
        }
        if ((r -= CartasConfig.DROP_LENDARIA.get()) < 0.0D) return NivelCarta.LENDARIA;
        if ((r -= CartasConfig.DROP_RARA.get()) < 0.0D) return NivelCarta.RARA;
        if ((r -= CartasConfig.DROP_MEDIA.get()) < 0.0D) return NivelCarta.MEDIA;
        return r < CartasConfig.DROP_COMUM.get() ? NivelCarta.COMUM : null;
    }

    private CartasEventos() {}
}
