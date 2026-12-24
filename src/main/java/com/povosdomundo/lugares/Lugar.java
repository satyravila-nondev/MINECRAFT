package com.povosdomundo.lugares;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.portal.Arena;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;

import javax.annotation.Nullable;

/** Um lugar com nome proprio. O nome da cidade sai do chunk em que ela nasceu: e sempre o mesmo, para todos, e nada precisa ser gravado. */
public record Lugar(Tipo tipo, int nome, BoundingBox area) {

    public static final int NOMES = 10;
    /** So conta como saida depois de se afastar isto: quem anda na beirada nao ve o titulo toda hora. */
    private static final int FOLGA = 24;
    private static final int ALTURA_ACIMA = 24, ALTURA_ABAIXO = 8;

    public enum Tipo {
        GOBLIN("goblin", "goblin", 0x9BD65A), KOBOLD("kobold", "kobold", 0xD79AF5), LIZARDFOLK("lizardfolk", "lizardfolk", 0x5AD6B4),
        ANAO("anao", "anao", 0xF5B04A), ELFO("elfo", "elfos", 0xB5EE96), ORC("orc", "orc", 0xF0674E),
        MORTO("morto", "morto", 0xB4C6B2), EXILADO("exilado", "exilado", 0xA9C2FF), ARENA("arena", null, 0xC79BFF),
        /** As cinco tavernas; quem sabe onde ficam e taverna/Tavernas. */
        TAVERNA("taverna", null, 0xE8B45A), COLECIONADOR("colecionador", 0xD77BC0, "casa_colecionador");

        public final String id;
        public final int cor;
        @Nullable
        private final ResourceLocation estrutura;

        Tipo(String id, @Nullable String cidade, int cor) {
            this(id, cor, cidade == null ? null : "cidade_" + cidade);
        }

        Tipo(String id, int cor, @Nullable String estrutura) {
            this.id = id;
            this.cor = cor;
            this.estrutura = estrutura == null ? null : new ResourceLocation(PovosDoMundo.MOD_ID, estrutura);
        }

        /** Terra de um dos oito povos; so nestes o nome serve em Race.valueOf. */
        public boolean povo() {
            return ordinal() < ARENA.ordinal();
        }

        @Nullable
        public Structure estrutura(ServerLevel mundo) {
            return estrutura == null ? null : mundo.registryAccess().registryOrThrow(Registries.STRUCTURE).get(estrutura);
        }
    }

    public static Component titulo(Tipo tipo, int nome) {
        return Component.translatable("lugar.povosdomundo." + tipo.id + (tipo == Tipo.ARENA || tipo == Tipo.COLECIONADOR ? "" : "." + nome));
    }

    public static Component subtitulo(Tipo tipo) {
        return Component.translatable("lugar.povosdomundo." + tipo.id + ".sub");
    }

    /** Onde esta posicao fica, ou nulo se for terra de ninguem. */
    @Nullable
    public static Lugar em(ServerLevel mundo, BlockPos pos) {
        if (mundo.dimension() == Arena.DIMENSAO) return new Lugar(Tipo.ARENA, 0, BoundingBox.infinite());
        if (!mundo.isLoaded(pos)) return null;
        for (Tipo t : Tipo.values()) {
            Structure estrutura = t.estrutura(mundo);
            if (estrutura == null) continue;
            for (StructureStart s : mundo.structureManager().startsForStructure(SectionPos.of(pos), estrutura)) {
                if (s.isValid() && dentro(s.getBoundingBox(), pos, 0)) return new Lugar(t, nome(mundo.getSeed(), s.getChunkPos()), s.getBoundingBox());
            }
        }
        return null;
    }

    public static int nome(long semente, ChunkPos chunk) {
        return RandomSource.create(semente ^ Mth.getSeed(chunk.x, 7, chunk.z)).nextInt(NOMES);
    }

    /** Verdadeiro enquanto o jogador ainda esta neste lugar ou colado nele. */
    public boolean aindaEm(ServerLevel mundo, BlockPos pos) {
        return tipo == Tipo.ARENA ? mundo.dimension() == Arena.DIMENSAO : mundo.dimension() == ServerLevel.OVERWORLD && dentro(area, pos, FOLGA);
    }

    private static boolean dentro(BoundingBox b, BlockPos p, int folga) {
        return p.getX() >= b.minX() - folga && p.getX() <= b.maxX() + folga && p.getZ() >= b.minZ() - folga && p.getZ() <= b.maxZ() + folga
                && p.getY() >= b.minY() - ALTURA_ABAIXO - folga && p.getY() <= b.maxY() + ALTURA_ACIMA + folga;
    }
}
