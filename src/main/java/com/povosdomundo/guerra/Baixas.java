package com.povosdomundo.guerra;

import com.povosdomundo.PovosDoMundo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Moradores e guardas que cairam numa invasao. No dia seguinte a cidade recebe outros no lugar, para nunca ficar vazia. */
public final class Baixas extends SavedData {

    private static final String ARQUIVO = PovosDoMundo.MOD_ID + "_baixas";
    private static final long DIA = 24000L;

    private record Baixa(ResourceLocation tipo, BlockPos onde, long volta) {}

    private final List<Baixa> lista = new ArrayList<>();

    public static Baixas de(ServerLevel mundo) {
        return mundo.getDataStorage().computeIfAbsent(Baixas::ler, Baixas::new, ARQUIVO);
    }

    public int quantas() {
        return lista.size();
    }

    public void anotar(LivingEntity morto, ServerLevel mundo) {
        lista.add(new Baixa(ForgeRegistries.ENTITY_TYPES.getKey(morto.getType()), morto.blockPosition(), (mundo.getDayTime() / DIA + 1L) * DIA));
        setDirty();
    }

    /** Devolve quem ja pode voltar e esta em terreno carregado. */
    public void trazerDeVolta(ServerLevel mundo) {
        for (Iterator<Baixa> i = lista.iterator(); i.hasNext(); ) {
            Baixa b = i.next();
            if (mundo.getDayTime() < b.volta || !mundo.isPositionEntityTicking(b.onde)) continue;
            i.remove();
            setDirty();
            EntityType<?> tipo = ForgeRegistries.ENTITY_TYPES.getValue(b.tipo);
            if (tipo == null || !(tipo.create(mundo) instanceof Mob novo)) continue;
            novo.moveTo(b.onde.getX() + 0.5D, b.onde.getY(), b.onde.getZ() + 0.5D, mundo.random.nextFloat() * 360.0F, 0.0F);
            novo.finalizeSpawn(mundo, mundo.getCurrentDifficultyAt(b.onde), MobSpawnType.EVENT, null, null);
            novo.setPersistenceRequired();
            mundo.addFreshEntity(novo);
            mundo.sendParticles(ParticleTypes.HAPPY_VILLAGER, novo.getX(), novo.getY(0.6D), novo.getZ(), 12, 0.4D, 0.6D, 0.4D, 0.0D);
        }
    }

    private static Baixas ler(CompoundTag tag) {
        Baixas b = new Baixas();
        for (Tag t : tag.getList("Baixas", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            ResourceLocation tipo = ResourceLocation.tryParse(c.getString("Tipo"));
            if (tipo != null) b.lista.add(new Baixa(tipo, NbtUtils.readBlockPos(c.getCompound("Onde")), c.getLong("Volta")));
        }
        return b;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag l = new ListTag();
        for (Baixa b : lista) {
            CompoundTag c = new CompoundTag();
            c.putString("Tipo", b.tipo.toString());
            c.put("Onde", NbtUtils.writeBlockPos(b.onde));
            c.putLong("Volta", b.volta);
            l.add(c);
        }
        tag.put("Baixas", l);
        return tag;
    }
}
