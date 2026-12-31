package com.voltaje.espacio.ponder;

import com.tterrag.registrate.util.entry.ItemProviderEntry;
import com.tterrag.registrate.util.entry.RegistryEntry;
import com.voltaje.espacio.EspacioBlocks;
import com.voltaje.espacio.EspacioItems;
import com.voltaje.espacio.VoltajeEspacio;

import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/** Las escenas de ayuda de Espacio (mantén la W sobre un objeto). Estructuras en assets/voltaje_espacio/ponder/*.nbt */
public class EspacioPonderPlugin implements PonderPlugin {

    @Override
    public String getModId() {
        return VoltajeEspacio.MOD_ID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        PonderSceneRegistrationHelper<ItemProviderEntry<?, ?>> h = helper.withKeyFunction(RegistryEntry::getId);

        h.forComponents(EspacioItems.COHETE)
                .addStoryBoard("cohete_lunar", EspacioPonderScenes::cohete);
        h.forComponents(EspacioItems.COHETE_MARCIANO)
                .addStoryBoard("cohete_marciano", EspacioPonderScenes::marciano);
        h.forComponents(EspacioBlocks.TORRE_CARGA, EspacioItems.COHETE_CARGA)
                .addStoryBoard("torre_carga", EspacioPonderScenes::carga);
        h.forComponents(EspacioItems.COHETE_MARCIANO, EspacioBlocks.MENA_WOLFRAMIO, EspacioItems.WOLFRAMIO_BRUTO, EspacioItems.LINGOTE_WOLFRAMIO, EspacioItems.OLIVINO, EspacioBlocks.MENA_OLIVINO,
                EspacioBlocks.MENA_HEMATITES, EspacioBlocks.HIELO_SECO).addStoryBoard("marte", EspacioPonderScenes::marte);
        h.forComponents(EspacioBlocks.PUERTO, EspacioItems.MODULO_NUDO, EspacioItems.MODULO_VIVIENDA, EspacioItems.MODULO_INVERNADERO, EspacioItems.MODULO_SOLAR, EspacioItems.MODULO_CUPULA, EspacioItems.MODULO_ATRAQUE,
                EspacioBlocks.CASCO_ESTACION).addStoryBoard("estacion", EspacioPonderScenes::estacion);
        h.forComponents(EspacioItems.QUITINA, EspacioItems.GELATINA, EspacioItems.CORAZON, EspacioBlocks.HUEVO, EspacioBlocks.CAPULLO, EspacioBlocks.RESINA, EspacioBlocks.BIOLUZ)
                .addStoryBoard("selenitas", EspacioPonderScenes::selenitas);
        h.forComponents(EspacioItems.PISTOLA_GRAVEDAD, EspacioItems.CORAZON)
                .addStoryBoard("traje_espacial", EspacioPonderScenes::pistola);
        h.forComponents(EspacioItems.BATISCAFO)
                .addStoryBoard("batiscafo", EspacioPonderScenes::batiscafo);
        h.forComponents(EspacioItems.BATISCAFO, EspacioItems.COHETE_MARCIANO, EspacioBlocks.HIELO_EUROPEO, EspacioBlocks.HIELO_ROJIZO, EspacioBlocks.ESCARCHA, EspacioBlocks.GEISER)
                .addStoryBoard("europa", EspacioPonderScenes::europa);
        h.forComponents(EspacioBlocks.GENERADOR_HIDROTERMAL, EspacioBlocks.FUMAROLA, EspacioBlocks.ROCA_FUMAROLA, EspacioBlocks.NODULO, EspacioBlocks.MENA_CRISTAL, EspacioItems.CRISTAL_ABISAL, EspacioBlocks.SEDIMENTO,
                EspacioBlocks.GUSANO_TUBO, EspacioBlocks.CORAL, EspacioBlocks.ALGA).addStoryBoard("generador_hidrotermal", EspacioPonderScenes::hidrotermal);
        h.forComponents(EspacioBlocks.BALIZA_SONAR, EspacioItems.VISOR, EspacioItems.ARPON, EspacioItems.ESENCIA, EspacioItems.TRIDENTE, EspacioItems.ESCAMA, EspacioItems.CORAZON_LEVIATAN)
                .addStoryBoard("oceano_europa", EspacioPonderScenes::oceano);
        h.forComponents(EspacioItems.NAVE_MINERA)
                .addStoryBoard("nave_minera", EspacioPonderScenes::naveMinera);
        h.forComponents(EspacioItems.NAVE_MINERA, EspacioBlocks.ROCA_ASTEROIDE, EspacioBlocks.REGOLITO_ASTEROIDE, EspacioBlocks.HIERRO_METEORICO, EspacioBlocks.HIELO_COMETA, EspacioBlocks.MENA_PLATINO,
                EspacioBlocks.MENA_IRIDIO, EspacioItems.PLATINO_BRUTO, EspacioItems.LINGOTE_PLATINO, EspacioItems.IRIDIO_BRUTO, EspacioItems.LINGOTE_IRIDIO, EspacioItems.COHETE_MARCIANO)
                .addStoryBoard("cinturon", EspacioPonderScenes::cinturon);
        h.forComponents(EspacioItems.COHETE_MARCIANO, EspacioItems.PLACA_TERMICA, EspacioItems.CAPSULA_FRIO, EspacioItems.CRISTAL_BISMUTO, EspacioItems.LINGOTE_BISMUTO, EspacioItems.CAPARAZON, EspacioBlocks.ROCA_VENUSIANA,
                EspacioBlocks.ROCA_CUARTEADA, EspacioBlocks.POLVO_VENUSIANO).addStoryBoard("venus", EspacioPonderScenes::venus);
        h.forComponents(EspacioBlocks.CABRESTANTE)
                .addStoryBoard("cabrestante", EspacioPonderScenes::cabrestante);
        h.forComponents(EspacioBlocks.CORAZON_CIUDAD, EspacioBlocks.CONDENSADOR, EspacioItems.AZUFRE)
                .addStoryBoard("corazon_ciudad", EspacioPonderScenes::corazonCiudad);
        h.forComponents(EspacioItems.GLOBO, EspacioItems.PLANCTON)
                .addStoryBoard("globo_venusiano", EspacioPonderScenes::globo);
        h.forComponents(EspacioBlocks.TERRAFORMADOR)
                .addStoryBoard("terraformador", EspacioPonderScenes::terraformador);
        h.forComponents(EspacioBlocks.PORTAL)
                .addStoryBoard("portal_estelar", EspacioPonderScenes::portal);
        h.forComponents(EspacioItems.ROVER)
                .addStoryBoard("rover", EspacioPonderScenes::rover);
        h.forComponents(EspacioBlocks.COMPUERTA)
                .addStoryBoard("compuerta_esclusa", EspacioPonderScenes::esclusa);
        h.forComponents(EspacioBlocks.HUERTO)
                .addStoryBoard("huerto_espacial", EspacioPonderScenes::huerto);
        h.forComponents(EspacioItems.PROPULSORES, EspacioItems.PECHERA)
                .addStoryBoard("traje_espacial", EspacioPonderScenes::propulsores);
        h.forComponents(EspacioItems.CASCO, EspacioItems.PECHERA, EspacioItems.PANTALONES, EspacioItems.BOTAS, EspacioItems.BOMBONA, EspacioItems.COHETE)
                .addStoryBoard("traje_espacial", EspacioPonderScenes::traje);
        h.forComponents(EspacioBlocks.GENERADOR_OXIGENO, EspacioBlocks.HIELO_LUNAR, EspacioItems.BOMBONA)
                .addStoryBoard("generador_oxigeno", EspacioPonderScenes::oxigeno);
        h.forComponents(EspacioBlocks.GENERADOR_GRAVEDAD)
                .addStoryBoard("generador_gravedad", EspacioPonderScenes::gravedad);
        h.forComponents(EspacioBlocks.GENERADOR_HELIO, EspacioItems.HELIO3, EspacioBlocks.CRISTAL_HELIO, EspacioBlocks.ROCA_HELIO)
                .addStoryBoard("generador_helio", EspacioPonderScenes::helio);
        h.forComponents(EspacioBlocks.MENA_TITANIO, EspacioItems.TITANIO_BRUTO, EspacioItems.LINGOTE_TITANIO, EspacioBlocks.METEORITO, EspacioBlocks.BANDERA,
                EspacioBlocks.MENA_LITIO, EspacioBlocks.MENA_HIERRO).addStoryBoard("la_luna", EspacioPonderScenes::luna);
    }
}
