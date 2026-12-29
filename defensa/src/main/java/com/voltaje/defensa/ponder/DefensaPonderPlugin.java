package com.voltaje.defensa.ponder;

import com.tterrag.registrate.util.entry.ItemProviderEntry;
import com.tterrag.registrate.util.entry.RegistryEntry;
import com.voltaje.defensa.DefensaBlocks;
import com.voltaje.defensa.DefensaItems;
import com.voltaje.defensa.VoltajeDefensa;

import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/** Las escenas de ayuda de Defensa (mantén la W sobre un bloque). Estructuras en assets/voltaje_defensa/ponder/*.nbt */
public class DefensaPonderPlugin implements PonderPlugin {

    @Override
    public String getModId() {
        return VoltajeDefensa.MOD_ID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        PonderSceneRegistrationHelper<ItemProviderEntry<?, ?>> h = helper.withKeyFunction(RegistryEntry::getId);

        h.forComponents(DefensaBlocks.NUCLEO, DefensaItems.CHATARRA_ASEDIO)
                .addStoryBoard("nucleo_base", DefensaPonderScenes::nucleo);
        h.forComponents(DefensaBlocks.NUCLEO, DefensaItems.HUEVO_COLOSO, DefensaItems.HUEVO_TALADRADOR, DefensaItems.HUEVO_ESCUDERO, DefensaItems.HUEVO_DIRIGIBLE)
                .addStoryBoard("enemigos", DefensaPonderScenes::enemigos);
        h.forComponents(DefensaBlocks.AMETRALLADORA, DefensaItems.BALAS, DefensaItems.MEJORA_DANO)
                .addStoryBoard("torreta_ametralladora", DefensaPonderScenes::ametralladora);
        h.forComponents(DefensaBlocks.LANZALLAMAS)
                .addStoryBoard("torreta_lanzallamas", DefensaPonderScenes::lanzallamas);
        h.forComponents(DefensaBlocks.MORTERO, DefensaItems.PROYECTIL_MORTERO)
                .addStoryBoard("torreta_mortero", DefensaPonderScenes::mortero);
        h.forComponents(DefensaBlocks.CRIOGENICA)
                .addStoryBoard("torreta_criogenica", DefensaPonderScenes::criogenica);
        h.forComponents(DefensaBlocks.ANTIAEREA, DefensaItems.MISIL)
                .addStoryBoard("torreta_antiaerea", DefensaPonderScenes::antiaerea);
        h.forComponents(DefensaBlocks.MURO, DefensaBlocks.PUERTA)
                .addStoryBoard("muro_blindado", DefensaPonderScenes::muro);
        h.forComponents(DefensaBlocks.ALAMBRADA)
                .addStoryBoard("alambrada_electrica", DefensaPonderScenes::alambrada);
        h.forComponents(DefensaBlocks.MINA_EXPLOSIVA, DefensaBlocks.MINA_ELECTRICA, DefensaBlocks.MINA_HUMO)
                .addStoryBoard("minas", DefensaPonderScenes::minas);
        h.forComponents(DefensaBlocks.RADAR_BASE)
                .addStoryBoard("radar_base", DefensaPonderScenes::radar);
        h.forComponents(DefensaBlocks.CENTRO_MANDO)
                .addStoryBoard("centro_mando", DefensaPonderScenes::mando);
        h.forComponents(DefensaBlocks.FABRICA)
                .addStoryBoard("fabrica_municion", DefensaPonderScenes::fabrica);
        h.forComponents(DefensaBlocks.FRANCOTIRADORA, DefensaItems.BALA_PERFORANTE)
                .addStoryBoard("torreta_francotiradora", DefensaPonderScenes::francotiradora);
        h.forComponents(DefensaBlocks.SONICA)
                .addStoryBoard("torreta_sonica", DefensaPonderScenes::sonica);
        h.forComponents(DefensaBlocks.REPARADORA)
                .addStoryBoard("torreta_reparadora", DefensaPonderScenes::reparadora);
        h.forComponents(DefensaBlocks.TRIPULADA)
                .addStoryBoard("torreta_tripulada", DefensaPonderScenes::tripulada);
        h.forComponents(DefensaBlocks.CANON_PESADO, DefensaBlocks.BASE_CANON, DefensaItems.OBUS)
                .addStoryBoard("canon_pesado", DefensaPonderScenes::canon);
        h.forComponents(DefensaItems.MANDO_ORBITAL)
                .addStoryBoard("mando_orbital", DefensaPonderScenes::orbital);
        h.forComponents(DefensaBlocks.POSTE_ENERGIA)
                .addStoryBoard("poste_energia", DefensaPonderScenes::campo);
        h.forComponents(DefensaBlocks.PORTON)
                .addStoryBoard("porton_blindado", DefensaPonderScenes::porton);
        h.forComponents(DefensaBlocks.PINCHOS)
                .addStoryBoard("pinchos_electricos", DefensaPonderScenes::pinchos);
        h.forComponents(DefensaBlocks.HANGAR_DRON)
                .addStoryBoard("hangar_dron", DefensaPonderScenes::dron);
        h.forComponents(DefensaBlocks.SENUELO)
                .addStoryBoard("senuelo", DefensaPonderScenes::senuelo);
        // 0.3.0
        h.forComponents(DefensaBlocks.SILO, DefensaBlocks.CARCASA_SILO, DefensaBlocks.COMPUERTA_SILO, DefensaItems.MISIL_EXPLOSIVO, DefensaItems.MISIL_INCENDIARIO,
                DefensaItems.MISIL_NUCLEAR).addStoryBoard("silo_misiles", DefensaPonderScenes::silo);
        h.forComponents(DefensaBlocks.ESTACION, DefensaItems.MECHA, DefensaItems.TANQUE)
                .addStoryBoard("vehiculos", DefensaPonderScenes::vehiculos);
        h.forComponents(DefensaBlocks.CUARTEL, DefensaItems.PLANO_PATRULLA, DefensaItems.BALIZA_REFUERZOS)
                .addStoryBoard("cuartel_robots", DefensaPonderScenes::cuartel);
        h.forComponents(DefensaBlocks.CAMARA, DefensaBlocks.MONITOR)
                .addStoryBoard("camaras", DefensaPonderScenes::camaras);
        h.forComponents(DefensaItems.GRANADA_EXPLOSIVA, DefensaItems.GRANADA_CONGELANTE, DefensaItems.GRANADA_ELECTRICA, DefensaItems.GRANADA_GRAVEDAD)
                .addStoryBoard("granadas", DefensaPonderScenes::granadas);
        h.forComponents(DefensaBlocks.TORRETA_TREN)
                .addStoryBoard("torreta_tren", DefensaPonderScenes::tren);
        h.forComponents(DefensaBlocks.ASPILLERA, DefensaBlocks.CRISTAL, DefensaBlocks.REJILLA, DefensaBlocks.TRAMPILLA)
                .addStoryBoard("bunker", DefensaPonderScenes::bunker);
        h.forComponents(DefensaBlocks.NUCLEO, DefensaItems.CHATARRA_ASEDIO, DefensaItems.PLACA_NUCLEO, DefensaItems.MEDALLA_DEFENSOR)
                .addStoryBoard("nucleo_tienda", DefensaPonderScenes::tienda);
        h.forComponents(DefensaBlocks.NUCLEO, DefensaItems.HUEVO_MEDICO, DefensaItems.HUEVO_SABOTEADOR, DefensaItems.HUEVO_GUSANO)
                .addStoryBoard("enemigos_nuevos", DefensaPonderScenes::enemigosNuevos);
        // 0.4.0
        h.forComponents(DefensaItems.HELICOPTERO, DefensaBlocks.ESTACION)
                .addStoryBoard("helicoptero", DefensaPonderScenes::helicoptero);
        h.forComponents(DefensaItems.SUBMARINO, DefensaItems.TORPEDO)
                .addStoryBoard("submarino", DefensaPonderScenes::submarino);
        h.forComponents(DefensaItems.PISTOLA, DefensaItems.FUSIL, DefensaItems.ESCOPETA, DefensaItems.LANZACOHETES)
                .addStoryBoard("armas", DefensaPonderScenes::armas);
        h.forComponents(DefensaItems.CAMUFLAJE_CAPUCHA, DefensaItems.CAMUFLAJE_CHAQUETA, DefensaItems.CAMUFLAJE_PANTALONES, DefensaItems.CAMUFLAJE_BOTAS)
                .addStoryBoard("camuflaje", DefensaPonderScenes::camuflaje);
        h.forComponents(DefensaBlocks.BOTON_PANICO)
                .addStoryBoard("boton_panico", DefensaPonderScenes::panico);
        h.forComponents(DefensaBlocks.SUELO_FALSO)
                .addStoryBoard("suelo_falso", DefensaPonderScenes::sueloFalso);
        h.forComponents(DefensaBlocks.PRENSA)
                .addStoryBoard("prensa_trampa", DefensaPonderScenes::prensa);
        h.forComponents(DefensaBlocks.PUENTE)
                .addStoryBoard("puente_levadizo", DefensaPonderScenes::puente);
        h.forComponents(DefensaItems.CAPSULA_BUNKER)
                .addStoryBoard("capsula_bunker", DefensaPonderScenes::capsula);
        h.forComponents(DefensaBlocks.TORRETA_ENEMIGA, DefensaItems.HUEVO_ASALTO, DefensaItems.HUEVO_COMANDANTE)
                .addStoryBoard("base_enemiga", DefensaPonderScenes::baseEnemiga);
        h.forComponents(DefensaBlocks.NUCLEO, DefensaItems.CORAZON_TITAN, DefensaItems.HUEVO_TITAN)
                .addStoryBoard("titan", DefensaPonderScenes::titan);
        // 0.5.0
        h.forComponents(DefensaBlocks.TRANSMISOR, DefensaBlocks.NUCLEO, DefensaItems.ALEACION, DefensaItems.NUCLEO_PLASMA, DefensaItems.CEREBRO_NODRIZA,
                DefensaItems.HUEVO_OVNI, DefensaItems.HUEVO_MARCIANO, DefensaItems.HUEVO_NODRIZA)
                .addStoryBoard("ovnis", DefensaPonderScenes::ovnis);
        h.forComponents(DefensaItems.PLATILLO, DefensaItems.CEREBRO_NODRIZA)
                .addStoryBoard("platillo", DefensaPonderScenes::platillo);
        // 0.6.0
        h.forComponents(DefensaItems.BARCO_GUERRA)
                .addStoryBoard("barco_guerra", DefensaPonderScenes::barcoGuerra);
        h.forComponents(DefensaItems.BANDERA_PIRATA, DefensaBlocks.NUCLEO, DefensaItems.COFRE_PIRATA, DefensaItems.TRABUCO)
                .addStoryBoard("piratas", DefensaPonderScenes::piratas);
        h.forComponents(DefensaBlocks.NUCLEO_GUERRA)
                .addStoryBoard("nucleo_guerra", DefensaPonderScenes::nucleoGuerra);
    }
}
