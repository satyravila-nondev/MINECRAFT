package com.povosdomundo.guia;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.cartas.NivelCarta;
import com.povosdomundo.cartas.TipoCarta;
import com.povosdomundo.cartas.Cartas;
import com.povosdomundo.entity.Race;
import com.povosdomundo.entity.WarriorType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Indice do livro guia. Os textos ficam no idioma (guia.povosdomundo.<id>.titulo e .texto), escritos em tools/arte/guia.py.
 * Povo novo: basta entrar em Race, WarriorType e TipoCarta e ganhar os textos.
 */
public final class GuiaConteudo {

    /** criatura: id da entidade mostrada em 3D com vida, ataque, defesa e carta; nulo para paginas so de texto. */
    public record Pagina(String id, String icone, @Nullable String criatura) {
        public ItemStack itemDoIcone() {
            var item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(icone));
            return item == null ? ItemStack.EMPTY : new ItemStack(item);
        }

        /** Criaturas usam o proprio nome como titulo. */
        public String titulo() {
            return id.equals(criatura) ? "entity." + PovosDoMundo.MOD_ID + "." + criatura : TXT + id + ".titulo";
        }

        public String texto() {
            return TXT + id + ".texto";
        }

        @Nullable
        public TipoCarta carta() {
            return criatura == null ? null : TipoCarta.daEntidade(criatura);
        }
    }

    public record Capitulo(String id, String icone, List<Pagina> paginas) {
        public String titulo() {
            return TXT + "capitulo." + id;
        }

        public ItemStack itemDoIcone() {
            return new Pagina(id, icone, null).itemDoIcone();
        }
    }

    public static final String TXT = "guia." + PovosDoMundo.MOD_ID + ".";
    private static final String MOD = PovosDoMundo.MOD_ID + ":";

    /** Monstro que e inimigo natural de cada povo; nos orcs, a montaria deles. Mortos-vivos (inimigos de todos) e exilados (de outro mundo) nao tem. */
    @Nullable
    private static String inimigo(Race r) {
        return switch (r) {
            case GOBLIN -> "javali";
            case KOBOLD -> "aranha_cristal";
            case LIZARDFOLK -> "crocodilo";
            case ANAO -> "troll";
            case ELFO -> "ent";
            case ORC -> "javali_guerra";
            case MORTO, EXILADO -> null;
        };
    }

    public static List<Capitulo> capitulos() {
        List<Capitulo> livro = new ArrayList<>();
        livro.add(new Capitulo("comeco", "minecraft:writable_book", List.of(
                texto("pacto", "minecraft:writable_book"), texto("jornada", "minecraft:filled_map"),
                texto("cidades", "minecraft:bell"), texto("set", MOD + "peitoral_anao"), texto("portal", MOD + "pedra_pranto"),
                texto("forja", MOD + "forja_povos"), texto("minerar", MOD + "picareta_eco"), criatura("ratazana"))));
        for (Race r : Race.values()) {
            String raca = r.name().toLowerCase(Locale.ROOT);
            List<Pagina> paginas = new ArrayList<>();
            paginas.add(criatura(raca));
            for (WarriorType w : WarriorType.values()) {
                if (w.race == r) paginas.add(criatura(w.id));
            }
            if (inimigo(r) != null) paginas.add(criatura(inimigo(r)));
            paginas.add(criatura("campeao_" + raca));
            livro.add(new Capitulo(raca, MOD + "emblema_" + raca, paginas));
        }
        livro.add(new Capitulo("arena", MOD + "pedra_runica_exilado", List.of(texto("arena", MOD + "pedra_runica_exilado"), criatura("pudge"), criatura("axe"), criatura("mirana"), criatura("lone_druid"), criatura("lich"),
                new Pagina("jakiro", "minecraft:dragon_egg", "jakiro"))));
        String carta = MOD + Cartas.nome(TipoCarta.TROLL, NivelCarta.LENDARIA);
        livro.add(new Capitulo("cartas", carta, List.of(
                texto("cartas", carta), texto("encaixes", MOD + "espada_elfica"), texto("colecionador", MOD + "bussola_colecionador"),
                texto("atributos_arma", MOD + "machado_anao"), texto("atributos_peca", MOD + "escudo_goblin"),
                texto("cartas_campeao", MOD + Cartas.nome(TipoCarta.CAMPEAO_ANAO, NivelCarta.CAMPEAO)),
                texto("cartas_boss", MOD + Cartas.nome(TipoCarta.PUDGE, NivelCarta.BOSS)))));
        livro.add(new Capitulo("fim", MOD + "orbe_wex", List.of(
                texto("testemunho", MOD + "testemunho_lich"), texto("altar", MOD + "altar_povos"), criatura("invocador"), texto("magias", MOD + "orbe_exort"))));
        livro.add(new Capitulo("montarias", "minecraft:saddle", List.of(
                texto("montarias", "minecraft:saddle"), texto("assobio", "minecraft:lead"), criatura("lobo_gigante"), criatura("cervo_real"), criatura("corcel_ossudo"), criatura("crocodilo_gigante"), criatura("dragonete"))));
        livro.add(new Capitulo("itens", MOD + "peitoral_orc", List.of(
                texto("materiais", MOD + "lingote_runico"), texto("vintem", MOD + "vintem"), texto("conjuntos", MOD + "capacete_orc"), texto("bussolas", MOD + "bussola_goblin"),
                texto("ferramentas", MOD + "marreta_tunel"), texto("ferramentas_2", MOD + "arpeu_prisma"), texto("charadas", MOD + "mapa_charada"), texto("contratar", MOD + "vintem"), texto("tavernas", "minecraft:barrel"))));
        livro.add(new Capitulo("guerra", "minecraft:shield", List.of(
                texto("reputacao", "minecraft:bell"), texto("quadro", "minecraft:oak_sign"), texto("falar", MOD + "bandeira_paz"), texto("companheiro", MOD + "trompa_orc"),
                texto("aliancas", "minecraft:white_banner"), texto("invasoes", "minecraft:goat_horn"), texto("hordas", MOD + "osso_maldito"), texto("rival", MOD + "insignia_rival"))));
        livro.add(new Capitulo("cacada", "minecraft:spyglass", List.of(texto("alfas", MOD + "trofeu_alfa"), texto("montar_alfa", "minecraft:lead"),
                texto("covil", MOD + "bussola_covil"), criatura("guardiao_caverna"), texto("aegis", MOD + "aegis"))));
        livro.add(new Capitulo("mata", MOD + "fruto_colosso", List.of(texto("casco_ilha", "minecraft:moss_block"), texto("altar_ilha", "minecraft:chiseled_deepslate"), texto("fruto", MOD + "fruto_colosso"),
                criatura("curupira"), texto("respeito", MOD + "assobio_curupira"), criatura("boitata"), texto("fogo", MOD + "lanterna_boitata"), criatura("esquilo"))));
        livro.add(new Capitulo("feras", MOD + "trompa_auroque", List.of(criatura("auroque"), texto("trompa_auroque", MOD + "trompa_auroque"), criatura("lebre_galhada"), texto("caca", MOD + "faca_esfolar"), criatura("capivara"), criatura("devorador"), texto("engasgo", MOD + "bucho_devorador"), texto("contratos", MOD + "cartaz_contrato"))));
        livro.add(new Capitulo("campo", MOD + "ensopado_acampamento", List.of(texto("carnes", MOD + "carne_auroque_assada"), texto("pratos", MOD + "ensopado_acampamento"), texto("banquete", MOD + "banquete"),
                criatura("caranguejo"), criatura("tatu"), criatura("marreco"), criatura("pinguim"), criatura("escorpiao"),
                texto("enfeites", "minecraft:poppy"), criatura("passarinho"), criatura("coruja"), criatura("gaivota"), criatura("cogumelo"),
                criatura("tucano"), criatura("mico"), criatura("jararaca"), criatura("suricato"), criatura("urubu"), criatura("calango"), criatura("tsuru"), criatura("caracol"), criatura("ourico"),
                criatura("agua_viva"), criatura("arraia"), criatura("cavalo_marinho"), criatura("tubarao"), criatura("foca"),
                criatura("besouro_brasa"), criatura("verme_ossos"), criatura("mariposa"))));
        livro.add(new Capitulo("vila", MOD + "marco_vila", List.of(texto("marco", MOD + "marco_vila"), texto("construtor", MOD + "esquadro_ferro"), texto("terreno_obra", "minecraft:grass_block"), texto("materiais_obra", "minecraft:oak_log"), texto("moradores", "minecraft:red_bed"))));
        return livro;
    }

    /** Pintura de fundo das criaturas sem carta: moradores e montarias usam a do proprio povo. */
    public static String cenario(String id) {
        return switch (id) {
            case "lobo_gigante" -> "goblin";
            case "cervo_real" -> "elfo";
            case "crocodilo_gigante" -> "lizardfolk";
            case "dragonete" -> "kobold";
            case "corcel_ossudo", "verme_ossos" -> "morto";
            case "guardiao_caverna", "ratazana" -> "kobold";
            case "curupira" -> "elfo";
            case "boitata", "capivara", "caranguejo", "marreco", "gaivota", "tucano", "mico", "jararaca", "agua_viva", "arraia", "cavalo_marinho", "tubarao" -> "lizardfolk";
            case "auroque", "pinguim", "foca" -> "anao";
            case "devorador", "tatu", "escorpiao", "suricato", "urubu", "calango", "besouro_brasa" -> "orc";
            case "lebre_galhada", "esquilo", "passarinho", "coruja", "cogumelo", "tsuru", "caracol", "ourico", "mariposa" -> "elfo";
            default -> id;
        };
    }

    private static Pagina texto(String id, String icone) {
        return new Pagina(id, icone, null);
    }

    private static Pagina criatura(String id) {
        return new Pagina(id, MOD + "ovo_" + id, id);
    }

    private GuiaConteudo() {}
}
