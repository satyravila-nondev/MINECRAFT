package com.povosdomundo.teste;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.entity.Race;
import com.povosdomundo.entity.RaceWarrior;
import com.povosdomundo.taverna.Taverna;
import com.povosdomundo.taverna.Tavernas;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.*;

/** Temporario: num mundo normal, mede as distancias e abre as tavernas geradas. */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ProvaTavernas {
    static int t = 0;
    static final Map<Taverna, BlockPos> VER = new LinkedHashMap<>();

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || System.getenv("PROVA_TAVERNAS") == null) return;
        var mundo = e.getServer().overworld();
        t++;
        if (t == 20) {
            Map<Race, List<Integer>> d = new EnumMap<>(Race.class);
            List<Integer> qualquer = new ArrayList<>();
            long max = 0;
            for (int i = 0; i < 6; i++) for (int j = 0; j < 6; j++) {
                BlockPos daqui = new BlockPos(i * 1700 - 4000, 64, j * 1700 - 4000);
                int menor = Integer.MAX_VALUE;
                for (Race r : Race.values()) {
                    if (r.hostil()) continue;
                    long a = System.nanoTime();
                    var o = Tavernas.perto(mundo, r, daqui);
                    max = Math.max(max, (System.nanoTime() - a) / 1000000);
                    int longe = o == null ? -1 : (int) Math.sqrt(o.onde().atY(0).distSqr(daqui.atY(0)));
                    d.computeIfAbsent(r, k -> new ArrayList<>()).add(longe);
                    if (o != null) { menor = Math.min(menor, longe); VER.putIfAbsent(o.qual(), o.onde()); }
                }
                qualquer.add(menor);
            }
            for (var x : d.entrySet()) { Collections.sort(x.getValue()); System.out.println("PROVA " + x.getKey() + " " + x.getValue()); }
            Collections.sort(qualquer);
            System.out.println("PROVA qualquer " + qualquer + " busca mais lenta ms " + max);
            for (BlockPos p : VER.values()) for (int a = -2; a <= 2; a++) for (int b = -2; b <= 2; b++) { mundo.setChunkForced((p.getX() >> 4) + a, (p.getZ() >> 4) + b, true); mundo.getChunk((p.getX() >> 4) + a, (p.getZ() >> 4) + b); }
        }
        if (t == 300) {
            for (var v : VER.entrySet()) {
                BlockPos p = v.getValue();
                var lugar = Tavernas.em(mundo, p);
                var area = lugar == null ? null : lugar.area();
                var gente = mundo.getEntitiesOfClass(RaceWarrior.class, new AABB(p).inflate(40), w -> w.taverna() != null);
                StringBuilder s = new StringBuilder();
                for (RaceWarrior w : gente) s.append(w.warrior().id).append('@').append(w.blockPosition().toShortString()).append(w.isInWall() ? " PAREDE" : "").append("; ");
                String borda = "";
                if (area != null) for (int[] c : new int[][]{{area.minX() - 2, p.getZ()}, {area.maxX() + 2, p.getZ()}, {p.getX(), area.minZ() - 2}, {p.getX(), area.maxZ() + 2}})
                    borda += mundo.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, c[0], c[1]) - (area.minY() + 2) + " ";
                System.out.println("PROVA " + v.getKey() + " em " + p.toShortString() + " bioma " + mundo.getBiome(p).unwrapKey().get().location() + " area " + area + " desnivel da borda " + borda + " gente " + gente.size() + ": " + s);
            }
            e.getServer().halt(false);
        }
    }
}
