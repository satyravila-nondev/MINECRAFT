package com.povosdomundo.mina;

import com.povosdomundo.PovosDoMundo;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.PistonEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Onde alguem pos um minerio de volta. A carta do veio nao vale nesses lugares: sem isto, toque suave viraria mina infinita. */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class Recolocados extends SavedData {

    private static final String LUGARES = "Lugares";

    private final LongOpenHashSet lugares = new LongOpenHashSet();

    public static Recolocados em(ServerLevel mundo) {
        return mundo.getDataStorage().computeIfAbsent(Recolocados::ler, Recolocados::new, "povosdomundo_minerios");
    }

    private static Recolocados ler(CompoundTag nbt) {
        Recolocados r = new Recolocados();
        for (long l : nbt.getLongArray(LUGARES)) r.lugares.add(l);
        return r;
    }

    @Override
    public CompoundTag save(CompoundTag nbt) {
        nbt.putLongArray(LUGARES, lugares.toLongArray());
        return nbt;
    }

    public void marcar(BlockPos pos) {
        if (lugares.add(pos.asLong())) setDirty();
    }

    public boolean tem(BlockPos pos) {
        return lugares.contains(pos.asLong());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void aoColocar(BlockEvent.EntityPlaceEvent event) {
        if (event.getLevel() instanceof ServerLevel mundo && event.getPlacedBlock().is(Tags.Blocks.ORES)) em(mundo).marcar(event.getPos());
    }

    /** Empurrado por pistao tambem conta, senao bastaria empurrar para limpar a marca. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void aoEmpurrar(PistonEvent.Pre event) {
        if (!(event.getLevel() instanceof ServerLevel mundo)) return;
        var empurrao = event.getStructureHelper();
        if (empurrao == null || !empurrao.resolve()) return;
        for (BlockPos p : empurrao.getToPush()) {
            if (mundo.getBlockState(p).is(Tags.Blocks.ORES)) em(mundo).marcar(p.relative(empurrao.getPushDirection()));
        }
    }
}
