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
    public static final PartialModel LANCHA = PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/lancha"));
    public static final PartialModel LANCHA_HELICE = PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/lancha_helice"));

    /** Se llama al arrancar el juego para que los modelos se carguen a tiempo. */
    public static void init() {
    }
}
