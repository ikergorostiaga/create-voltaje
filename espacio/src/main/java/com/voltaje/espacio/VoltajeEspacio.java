package com.voltaje.espacio;

import com.simibubi.create.foundation.data.CreateRegistrate;
import com.voltaje.clima.Ambiente;
import com.voltaje.espacio.mundo.Astro;
import com.voltaje.espacio.red.Red;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Voltaje: Espacio. Un mod aparte para ir a la Luna, a Marte y a Europa: el cohete, la poca gravedad, el traje con oxígeno y los
 * minerales de allí. Necesita Create: Voltaje (su energía, su gasolina y su plataforma de lanzamiento).
 */
@Mod(VoltajeEspacio.MOD_ID)
public class VoltajeEspacio {

    public static final String MOD_ID = "voltaje_espacio";

    public static final CreateRegistrate REGISTRATE = CreateRegistrate.create(MOD_ID)
            .defaultCreativeTab((ResourceKey<CreativeModeTab>) null);

    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = CREATIVE_TABS.register("espacio",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.voltaje_espacio"))
                    .icon(() -> EspacioItems.COHETE.asStack())
                    .displayItems((params, output) -> {
                        for (var i : java.util.List.of(EspacioItems.COHETE, EspacioItems.COHETE_MARCIANO, EspacioItems.COHETE_CARGA, EspacioItems.ROVER, EspacioItems.BATISCAFO, EspacioItems.CASCO, EspacioItems.PECHERA, EspacioItems.PANTALONES,
                                EspacioItems.BOTAS, EspacioItems.PROPULSORES, EspacioItems.BOMBONA, EspacioItems.VISOR, EspacioItems.PISTOLA_GRAVEDAD, EspacioItems.ARPON, EspacioItems.TRIDENTE, EspacioItems.MODULO_NUDO, EspacioItems.MODULO_VIVIENDA,
                                EspacioItems.MODULO_INVERNADERO, EspacioItems.MODULO_SOLAR, EspacioItems.MODULO_CUPULA, EspacioItems.MODULO_ATRAQUE))
                            output.accept(i.get());
                        for (var b : java.util.List.of(EspacioBlocks.GENERADOR_OXIGENO, EspacioBlocks.HUERTO, EspacioBlocks.GENERADOR_GRAVEDAD, EspacioBlocks.GENERADOR_HELIO, EspacioBlocks.GENERADOR_HIDROTERMAL, EspacioBlocks.BALIZA_SONAR,
                                EspacioBlocks.COMPUERTA, EspacioBlocks.TORRE_CARGA, EspacioBlocks.BANDERA, EspacioBlocks.PANEL_BASE, EspacioBlocks.CRISTAL_BASE, EspacioBlocks.LUZ_BASE,
                                EspacioBlocks.PUERTO, EspacioBlocks.CASCO_ESTACION, EspacioBlocks.LAMINA, EspacioBlocks.VIGA))
                            output.accept(b.get());
                        for (var i : java.util.List.of(EspacioItems.TITANIO_BRUTO, EspacioItems.LINGOTE_TITANIO, EspacioItems.HELIO3, EspacioItems.WOLFRAMIO_BRUTO, EspacioItems.LINGOTE_WOLFRAMIO, EspacioItems.OLIVINO, EspacioItems.PICO,
                                EspacioItems.ESPADA, EspacioItems.HACHA, EspacioItems.PALA, EspacioItems.AZADA))
                            output.accept(i.get());
                        for (var b : java.util.List.of(EspacioBlocks.REGOLITO, EspacioBlocks.REGOLITO_OSCURO, EspacioBlocks.PIEDRA_LUNAR,
                                EspacioBlocks.LADRILLOS, EspacioBlocks.ESCALERAS, EspacioBlocks.LOSA, EspacioBlocks.HIELO_LUNAR, EspacioBlocks.MENA_TITANIO,
                                EspacioBlocks.MENA_HIERRO, EspacioBlocks.MENA_LITIO, EspacioBlocks.ROCA_HELIO, EspacioBlocks.CRISTAL_HELIO,
                                EspacioBlocks.METEORITO, EspacioBlocks.BLOQUE_TITANIO))
                            output.accept(b.get());
                        for (var b : java.util.List.of(EspacioBlocks.ARENA_MARCIANA, EspacioBlocks.ARENA_OSCURA, EspacioBlocks.ROCA_MARCIANA, EspacioBlocks.ROCA_CLARA,
                                EspacioBlocks.ROCA_OSCURA, EspacioBlocks.LADRILLOS_MARCIANOS, EspacioBlocks.ESCALERAS_MARCIANAS, EspacioBlocks.LOSA_MARCIANA, EspacioBlocks.HIELO_SECO,
                                EspacioBlocks.MENA_HEMATITES, EspacioBlocks.MENA_WOLFRAMIO, EspacioBlocks.MENA_OLIVINO, EspacioBlocks.BLOQUE_WOLFRAMIO))
                            output.accept(b.get());
                        for (var i : java.util.List.of(EspacioItems.QUITINA, EspacioItems.GELATINA, EspacioItems.CORAZON, EspacioBlocks.RESINA, EspacioBlocks.BIOLUZ, EspacioBlocks.BLOQUE_QUITINA,
                                EspacioBlocks.HUEVO, EspacioBlocks.CAPULLO, EspacioItems.HUEVO_LARVA, EspacioItems.HUEVO_SELENITA, EspacioItems.HUEVO_REINA))
                            output.accept(i.asStack());
                        for (var i : java.util.List.of(EspacioBlocks.HIELO_EUROPEO, EspacioBlocks.HIELO_ROJIZO, EspacioBlocks.ESCARCHA, EspacioBlocks.GEISER, EspacioBlocks.ROCA_EUROPEA,
                                EspacioBlocks.LADRILLOS_EUROPEOS, EspacioBlocks.ESCALERAS_EUROPEAS, EspacioBlocks.LOSA_EUROPEA, EspacioBlocks.SEDIMENTO, EspacioBlocks.NODULO, EspacioBlocks.ROCA_FUMAROLA,
                                EspacioBlocks.FUMAROLA, EspacioBlocks.MENA_CRISTAL, EspacioBlocks.GUSANO_TUBO, EspacioBlocks.CORAL, EspacioBlocks.ALGA, EspacioBlocks.LAMPARA_ABISAL, EspacioItems.CRISTAL_ABISAL,
                                EspacioItems.ESENCIA, EspacioItems.ESCAMA, EspacioItems.CORAZON_LEVIATAN, EspacioItems.HUEVO_MEDUSA, EspacioItems.HUEVO_RAPE, EspacioItems.HUEVO_LEVIATAN))
                            output.accept(i.asStack());
                        for (var i : java.util.List.of(EspacioItems.GLOBO, EspacioBlocks.CABRESTANTE, EspacioBlocks.CORAZON_CIUDAD, EspacioBlocks.CONDENSADOR, EspacioItems.PLACA_TERMICA, EspacioItems.CAPSULA_FRIO, EspacioItems.MARTILLO,
                                EspacioBlocks.CASCO_CIUDAD, EspacioBlocks.SUELO_CIUDAD, EspacioBlocks.CRISTAL_DORADO, EspacioBlocks.LUZ_CIUDAD, EspacioBlocks.LONA_GLOBO, EspacioBlocks.VEJIGA, EspacioBlocks.ALGA_AEREA,
                                EspacioBlocks.ROCA_VENUSIANA, EspacioBlocks.POLVO_VENUSIANO, EspacioBlocks.ROCA_CUARTEADA, EspacioBlocks.ESCARCHA_METALICA, EspacioBlocks.LADRILLOS_VENUSIANOS, EspacioBlocks.ESCALERAS_VENUSIANAS,
                                EspacioBlocks.LOSA_VENUSIANA, EspacioBlocks.MENA_BISMUTO, EspacioBlocks.DRUSA_BISMUTO, EspacioItems.CRISTAL_BISMUTO, EspacioItems.LINGOTE_BISMUTO, EspacioBlocks.BLOQUE_BISMUTO, EspacioItems.AZUFRE,
                                EspacioItems.PLANCTON, EspacioItems.CAPARAZON, EspacioItems.CORAZON_MAGMA, EspacioItems.HUEVO_CANGREJO, EspacioItems.HUEVO_MANTA, EspacioItems.HUEVO_COLONO, EspacioItems.HUEVO_COLOSO))
                            output.accept(i.asStack());
                        for (var i : java.util.List.of(EspacioItems.NAVE_MINERA, EspacioBlocks.ROCA_ASTEROIDE, EspacioBlocks.REGOLITO_ASTEROIDE, EspacioBlocks.HIERRO_METEORICO, EspacioBlocks.HIELO_COMETA,
                                EspacioBlocks.MENA_PLATINO, EspacioBlocks.MENA_IRIDIO, EspacioBlocks.MENA_DIAMANTE, EspacioBlocks.MENA_ORO, EspacioItems.PLATINO_BRUTO, EspacioItems.LINGOTE_PLATINO,
                                EspacioBlocks.BLOQUE_PLATINO, EspacioItems.IRIDIO_BRUTO, EspacioItems.LINGOTE_IRIDIO, EspacioBlocks.BLOQUE_IRIDIO, EspacioItems.HUEVO_DRON, EspacioBlocks.TERRAFORMADOR, EspacioBlocks.PORTAL))
                            output.accept(i.asStack());
                    })
                    .build());

    public VoltajeEspacio(IEventBus modEventBus, ModContainer modContainer) {
        REGISTRATE.registerEventListeners(modEventBus);
        EspacioBlocks.register();
        EspacioItems.register();
        EspacioBlockEntities.register();
        EspacioRegistro.register(modEventBus);
        modEventBus.addListener(Red::registrar);
        for (Astro a : Astro.values())
            if (!a.aire)
                Ambiente.registrar(a.mundo, a);
        if (FMLEnvironment.dist.isClient())
            com.voltaje.espacio.client.EspacioPartials.init();
        CREATIVE_TABS.register(modEventBus);
    }

    public static ResourceLocation rl(String ruta) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, ruta);
    }
}
