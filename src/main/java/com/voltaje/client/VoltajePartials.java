package com.voltaje.client;

import com.voltaje.Voltaje;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.resources.ResourceLocation;

/** Modelos sueltos que se dibujan a mano (como las aspas del molino). */
public class VoltajePartials {

    public static final PartialModel ASPAS = PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/molino_aspas"));
    public static final PartialModel TORRETA_CABEZA = PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/torreta_cabeza"));
    public static final PartialModel DRON_CUERPO = PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/dron_cuerpo"));
    public static final PartialModel PATINETE = PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/patinete"));
    public static final PartialModel PATINETE_RUEDA = PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/patinete_rueda"));
    public static final PartialModel PATINETE_MANILLAR = PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/patinete_manillar"));
    public static final PartialModel DRON_HELICE = PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/dron_helice"));

    public static final PartialModel HELIO_ESPEJO = PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/heliostato_espejo"));
    public static final PartialModel AERO_BUJE = PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/gondola_buje"));
    public static final PartialModel AERO_ASPA = PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/gondola_aspa"));
    public static final PartialModel BOQUILLA = PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/mesa_colada_boquilla"));
    public static final PartialModel BOMBA_BALANCIN = PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/bomba_petroleo_balancin"));

    // v0.15
    public static final PartialModel COHETE_BASE = PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/cohete_base"));
    public static final PartialModel COHETE_PUNTA = PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/cohete_punta"));
    public static final PartialModel COCHE = PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/coche"));
    public static final PartialModel COCHE_RUEDA = PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/coche_rueda"));

    // v0.19
    public static final PartialModel DRON_CONSTRUCTOR = PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/dron_constructor"));
    public static final PartialModel LANCHA = PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/lancha"));
    public static final PartialModel LANCHA_HELICE = PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/lancha_helice"));

    // v0.20
    public static final PartialModel ESTACION_HOJA_I = PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/estacion_tubo_hoja_i"));
    public static final PartialModel ESTACION_HOJA_D = PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/estacion_tubo_hoja_d"));
    public static final PartialModel NEVERA_PUERTA = PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/nevera_puerta"));
    public static final PartialModel NEVERA_PUERTA_ARRIBA = PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/nevera_puerta_arriba"));
    public static final PartialModel EQUIPO_DISCO = PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/equipo_sonido_disco"));
    public static final PartialModel EQUIPO_AGUJA = PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/equipo_sonido_aguja"));
    public static final PartialModel ALTAVOZ_GRAVE = PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/altavoz_grave"));
    public static final PartialModel ALTAVOZ_AGUDO = PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/altavoz_agudo"));

    // v0.21
    public static final PartialModel AVIONETA_CABINA = PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/avioneta_cabina"));
    public static final PartialModel AVIONETA_CRISTAL = PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/avioneta_cristal"));
    public static final PartialModel AVIONETA_MORRO = PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/avioneta_morro"));
    public static final PartialModel AVIONETA_COLA = PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/avioneta_cola"));
    public static final PartialModel AVIONETA_TIMON = PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/avioneta_timon"));
    public static final PartialModel AVIONETA_ELEVADOR = PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/avioneta_elevador"));
    public static final PartialModel AVIONETA_ALA_I = PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/avioneta_ala_i"));
    public static final PartialModel AVIONETA_ALA_D = PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/avioneta_ala_d"));
    public static final PartialModel AVIONETA_ALERON = PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/avioneta_aleron"));
    public static final PartialModel AVIONETA_PATA = PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/avioneta_pata"));
    public static final PartialModel AVIONETA_RUEDA = PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/avioneta_rueda"));
    public static final PartialModel AVIONETA_BUJE = PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/avioneta_buje"));
    public static final PartialModel AVIONETA_HELICE = PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/avioneta_helice"));
    public static final PartialModel RECREATIVA_PALANCA = PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/recreativa_palanca"));

    /** Se llama al arrancar el juego para que los modelos se carguen a tiempo. */
    public static void init() {
        QuimeraRenderer.preparar();
        LaboratorioRenderer.preparar();
        ArgosRenderer.preparar();
        RodadorRenderer.preparar();
        MisilArgosRenderer.preparar();
    }
}
