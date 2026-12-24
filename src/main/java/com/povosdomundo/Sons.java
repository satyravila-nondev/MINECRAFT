package com.povosdomundo;

import com.povosdomundo.entity.Race;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.Locale;

/** Os sons proprios do mod. Os arquivos, o sounds.json e as legendas saem de tools/arte/sons.py. */
public final class Sons {

    public static final DeferredRegister<SoundEvent> SONS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, PovosDoMundo.MOD_ID);

    /** Cada voz tem tres sons: a toa, ao se ferir e ao morrer. */
    public enum Voz {
        GOBLIN, KOBOLD, LIZARDFOLK, ANAO, ELFO, ORC, MORTO, EXILADO,
        JAVALI, ARANHA, CROCODILO, TROLL, ENT, LOBO, CERVO, CORCEL, DRAGONETE, URSO,
        PUDGE, AXE, MIRANA, DRUIDA, LICH, INVOCADOR, GUARDIAO, CURUPIRA, BOITATA, AUROQUE, LEBRE, CAPIVARA, DEVORADOR,
        CARANGUEJO, TATU, MARRECO, ESQUILO, PINGUIM, ESCORPIAO, RATAZANA,
        PASSARINHO, CORUJA, GAIVOTA, COGUMELO, TUCANO, MICO, JARARACA, SURICATO, URUBU, CALANGO, TSURU, CARACOL, OURICO, AGUA_VIVA, ARRAIA, CAVALO_MARINHO, TUBARAO, FOCA, BESOURO_BRASA, VERME_OSSOS, MARIPOSA;

        private final RegistryObject<SoundEvent> ambiente = registrar(id() + ".ambiente"), dor = registrar(id() + ".dor"), morte = registrar(id() + ".morte");

        private String id() {
            return name().toLowerCase(Locale.ROOT);
        }

        public SoundEvent ambiente() {
            return ambiente.get();
        }

        public SoundEvent dor() {
            return dor.get();
        }

        public SoundEvent morte() {
            return morte.get();
        }
    }

    public static final RegistryObject<SoundEvent> TROMPA_INVASAO = evento("trompa_invasao"), HORDA = evento("horda"), RUGIDO_CAMPEAO = evento("rugido_campeao"),
            BOSS_ACORDA = evento("boss_acorda"), BOSS_FURIA = evento("boss_furia"), CORRENTE = evento("corrente"), GRITO_AXE = evento("grito_axe"),
            FLECHA_LUA = evento("flecha_lua"), RAIZES = evento("raizes"), GELO = evento("gelo"), ORBES = evento("orbes"),
            ESCUDO_DE_LUZ = evento("escudo_de_luz"), PANCADA = evento("pancada"), ALFA_RUGE = evento("alfa_ruge"), ALFA_CANSA = evento("alfa_cansa"),
            BONECO = evento("boneco"), ECO = evento("eco"), CORDA = evento("corda"), CRESCE = evento("cresce"),
            ILHA_PASSO = evento("ilha_passo"), ILHA_VOZ = evento("ilha_voz"), ILHA_SACODE = evento("ilha_sacode"), ILHA_ALTAR = evento("ilha_altar"), FRUTO_CRESCE = evento("fruto_cresce"), ASSOBIO_MATA = evento("assobio_mata"), ASSOBIO_MONTARIA = evento("assobio_montaria"), CURUPIRA_RI = evento("curupira_ri"), TROMPA_AUROQUE = evento("trompa_auroque"), LACO_FECHA = evento("laco_fecha"), ESFOLAR = evento("esfolar"), MOEDAS = evento("moedas"),
            DEVORADOR_COME = evento("devorador_come"), DEVORADOR_CRESCE = evento("devorador_cresce"), DEVORADOR_SUGA = evento("devorador_suga"), DEVORADOR_ENGASGA = evento("devorador_engasga");

    public static Voz de(Race povo) {
        return Voz.valueOf(povo.name());
    }

    /** As vozes so entram no registro quando a lista delas e carregada; por isso e preciso toca-la aqui, antes de registrar. */
    static DeferredRegister<SoundEvent> todos() {
        Voz.values();
        return SONS;
    }

    private static RegistryObject<SoundEvent> evento(String nome) {
        return registrar("evento." + nome);
    }

    private static RegistryObject<SoundEvent> registrar(String nome) {
        return SONS.register(nome, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(PovosDoMundo.MOD_ID, nome)));
    }

    private Sons() {}
}
