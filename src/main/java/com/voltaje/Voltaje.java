package com.voltaje;

import com.simibubi.create.foundation.data.CreateRegistrate;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.energy.ComponentEnergyStorage;
import com.voltaje.cable.CableEnergyHandler;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Clase principal del mod. NeoForge la crea al arrancar el juego.
 */
@Mod(Voltaje.MOD_ID)
public class Voltaje {

    public static final String MOD_ID = "voltaje";

    /** Registrate es la herramienta que usa Create para registrar bloques de forma cómoda. */
    public static final CreateRegistrate REGISTRATE = CreateRegistrate.create(MOD_ID)
            .defaultCreativeTab((ResourceKey<CreativeModeTab>) null);

    /** Pestaña propia del modo creativo con todos los bloques del mod. */
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = CREATIVE_TABS.register("voltaje",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.voltaje"))
                    .icon(() -> VoltajeBlocks.DINAMO.asStack())
                    .displayItems((params, output) -> {
                        output.accept(VoltajeBlocks.DINAMO.get());
                        output.accept(VoltajeBlocks.MOTOR_ELECTRICO.get());
                        output.accept(VoltajeBlocks.CABLE.get());
                        output.accept(VoltajeBlocks.CABLE_ORO.get());
                        output.accept(VoltajeBlocks.CABLE_SUPER.get());
                        output.accept(VoltajeBlocks.CALENTADOR.get());
                        output.accept(VoltajeBlocks.BATERIA.get());
                        output.accept(VoltajeBlocks.MEDIDOR.get());
                        output.accept(VoltajeBlocks.HORNO.get());
                        output.accept(VoltajeBlocks.TESLA.get());
                        output.accept(VoltajeBlocks.PANEL_SOLAR.get());
                        output.accept(VoltajeBlocks.LAMPARA.get());
                        output.accept(VoltajeBlocks.ELECTROIMAN.get());
                        output.accept(VoltajeBlocks.TRITURADORA.get());
                        output.accept(VoltajeBlocks.GENERADOR.get());
                        output.accept(VoltajeBlocks.ANTENA.get());
                        output.accept(VoltajeBlocks.CARGADOR.get());
                        output.accept(VoltajeBlocks.BATERIA_CREATIVA.get());
                        output.accept(VoltajeBlocks.MOTOR_POTENTE.get());
                        output.accept(VoltajeBlocks.BOMBA.get());
                        output.accept(VoltajeBlocks.PARARRAYOS.get());
                        output.accept(VoltajeBlocks.GEOTERMICO.get());
                        output.accept(VoltajeBlocks.VALLA.get());
                        output.accept(VoltajeBlocks.COSECHADORA.get());
                        output.accept(VoltajeBlocks.ACELERADOR.get());
                        output.accept(VoltajeBlocks.CRIADORA.get());
                        output.accept(VoltajeBlocks.ESQUILADORA.get());
                        output.accept(VoltajeBlocks.TALADORA.get());
                        output.accept(VoltajeBlocks.TUBO_COBRE.get());
                        output.accept(VoltajeBlocks.TUBO_ORO.get());
                        output.accept(VoltajeBlocks.TUBO_SUPER.get());
                        output.accept(VoltajeBlocks.TUBO_FILTRO.get());
                        output.accept(VoltajeBlocks.ANTENA_OBJETOS.get());
                        output.accept(VoltajeBlocks.EXCAVADORA.get());
                        output.accept(VoltajeBlocks.MOLINO.get());
                        output.accept(VoltajeBlocks.CARGADOR_CHUNKS.get());
                        output.accept(VoltajeBlocks.ENRIQUECEDORA.get());
                        output.accept(VoltajeBlocks.MINERAL_LITIO.get());
                        output.accept(VoltajeBlocks.MINERAL_LITIO_PROFUNDO.get());
                        output.accept(VoltajeItems.LITIO_CRUDO.get());
                        output.accept(VoltajeItems.LINGOTE_LITIO.get());
                        output.accept(VoltajeBlocks.BATERIA_LITIO.get());
                        output.accept(VoltajeItems.CASCO_ELECTRICO.get());
                        output.accept(VoltajeItems.PANTALONES_ELECTRICOS.get());
                        output.accept(VoltajeItems.BOTAS_ELECTRICAS.get());
                        output.accept(VoltajeItems.LANZARRAYOS.get());
                        output.accept(VoltajeBlocks.CARGADOR_INALAMBRICO.get());
                        output.accept(VoltajeBlocks.AUTOCRAFTEO.get());
                        output.accept(VoltajeBlocks.ALMACEN.get());
                        output.accept(VoltajeBlocks.MATADERO.get());
                        output.accept(VoltajeBlocks.ELECTROLIZADOR.get());
                        output.accept(VoltajeBlocks.GENERADOR_HIDROGENO.get());
                        output.accept(VoltajeBlocks.TELETRANSPORTADOR.get());
                        output.accept(VoltajeItems.BATERIA_PORTATIL.get());
                        output.accept(VoltajeItems.TALADRO.get());
                        output.accept(VoltajeItems.MOTOSIERRA.get());
                        output.accept(VoltajeItems.JETPACK.get());
                        output.accept(VoltajeItems.BOBINA_COBRE.get());
                        output.accept(VoltajeItems.CIRCUITO.get());
                        // v0.11
                        output.accept(VoltajeItems.MEJORA_VELOCIDAD.get());
                        output.accept(VoltajeItems.MEJORA_AREA.get());
                        output.accept(VoltajeItems.MEJORA_EFICIENCIA.get());
                        output.accept(VoltajeBlocks.RAIL_ASCENSOR.get());
                        output.accept(VoltajeBlocks.MOTOR_ASCENSOR.get());
                        output.accept(VoltajeBlocks.SENSOR_PISO.get());
                        output.accept(VoltajeBlocks.BOTONERA.get());
                        output.accept(VoltajeBlocks.REACTOR_CONTROLADOR.get());
                        output.accept(VoltajeBlocks.REACTOR_CARCASA.get());
                        output.accept(VoltajeBlocks.REACTOR_CRISTAL.get());
                        output.accept(VoltajeBlocks.INVERNADERO.get());
                        output.accept(VoltajeBlocks.ESCUDO.get());
                        output.accept(VoltajeBlocks.TERMINAL.get());
                        output.accept(VoltajeBlocks.RECICLADOR.get());
                        output.accept(VoltajeItems.CHATARRA.get());
                        output.accept(VoltajeItems.CAJA_CHATARRA.get());
                        output.accept(VoltajeItems.ESPADA_ELECTRICA.get());
                        output.accept(VoltajeItems.RADAR.get());
                        output.accept(VoltajeItems.IMAN.get());
                        // v0.12
                        output.accept(VoltajeBlocks.HORNO_ARCO.get());
                        output.accept(VoltajeItems.LINGOTE_ACERO.get());
                        output.accept(VoltajeBlocks.BLOQUE_ACERO.get());
                        output.accept(VoltajeBlocks.RELE.get());
                        output.accept(VoltajeBlocks.DISYUNTOR.get());
                        output.accept(VoltajeBlocks.TORRETA.get());
                        output.accept(VoltajeBlocks.CONGELADOR.get());
                        output.accept(VoltajeBlocks.REPLICADOR.get());
                        output.accept(VoltajeBlocks.PLATAFORMA_DRONES.get());
                        output.accept(VoltajeItems.DRON.get());
                        output.accept(VoltajeItems.MULTIHERRAMIENTA.get());
                        output.accept(VoltajeItems.GANCHO.get());
                        for (net.minecraft.world.item.DyeColor c : net.minecraft.world.item.DyeColor.values())
                            output.accept(VoltajeBlocks.NEON.get(c).get());
                        // v0.13
                        output.accept(VoltajeBlocks.TORRE.get());
                        output.accept(VoltajeBlocks.CELOSIA.get());
                        output.accept(VoltajeItems.BOBINA_ALTA_TENSION.get());
                        output.accept(VoltajeBlocks.TURBINA.get());
                        output.accept(VoltajeItems.PATINETE.get());
                        output.accept(VoltajeItems.ROBOT.get());
                        output.accept(VoltajeBlocks.ENCANTADORA.get());
                        output.accept(VoltajeBlocks.CLONADORA.get());
                        output.accept(VoltajeItems.JAULA.get());
                        output.accept(VoltajeBlocks.CLIMA.get());
                        output.accept(VoltajeBlocks.SENSOR.get());
                        output.accept(VoltajeBlocks.SIRENA.get());
                        output.accept(VoltajeBlocks.PUERTA.get());
                        output.accept(VoltajeBlocks.PANEL_AVANZADO.get());
                        output.accept(VoltajeBlocks.PANEL_GIGANTE.get());
                        output.accept(VoltajeBlocks.FERMENTADOR.get());
                        output.accept(VoltajeBlocks.GENERADOR_BIO.get());
                        // v0.14
                        for (var b : java.util.List.of(VoltajeBlocks.BATERIA_GIGANTE, VoltajeBlocks.BATERIA_GIGANTE_CARCASA,
                                VoltajeBlocks.BATERIA_GIGANTE_CRISTAL, VoltajeBlocks.BATERIA_GIGANTE_PUERTO, VoltajeBlocks.CELDA_BATERIA,
                                VoltajeBlocks.CELDA_ANTIMATERIA, VoltajeBlocks.RECEPTOR_SOLAR, VoltajeBlocks.HELIOSTATO,
                                VoltajeBlocks.MASTIL_AERO, VoltajeBlocks.GONDOLA, VoltajeBlocks.PRESA, VoltajeBlocks.MURO_PRESA,
                                VoltajeBlocks.COMPUERTA_PRESA, VoltajeBlocks.FUNDICION, VoltajeBlocks.CARCASA_FUNDICION, VoltajeBlocks.MESA_COLADA,
                                VoltajeBlocks.INYECTOR, VoltajeBlocks.IMAN_ACELERADOR, VoltajeBlocks.TESLA_GIGANTE, VoltajeBlocks.ESPIRA_TESLA,
                                VoltajeBlocks.TOROIDE_TESLA, VoltajeBlocks.CUPULA, VoltajeBlocks.AMPLIFICADOR_CUPULA, VoltajeBlocks.BOMBA_PETROLEO,
                                VoltajeBlocks.DESTILACION, VoltajeBlocks.SECCION_DESTILACION, VoltajeBlocks.GENERADOR_GASOLINA,
                                VoltajeBlocks.PROYECTOR))
                            output.accept(b.get());
                        output.accept(VoltajeItems.ANTIMATERIA.get());
                        output.accept(VoltajeItems.PLASTICO.get());
                        // v0.15
                        for (var b : java.util.List.of(VoltajeBlocks.MINERAL_URANIO, VoltajeBlocks.MINERAL_URANIO_PROFUNDO,
                                VoltajeBlocks.BLOQUE_RESIDUOS, VoltajeBlocks.REACTOR_FISION, VoltajeBlocks.CARCASA_FISION,
                                VoltajeBlocks.CRISTAL_FISION, VoltajeBlocks.BARRA_COMBUSTIBLE, VoltajeBlocks.BARRA_CONTROL,
                                VoltajeBlocks.PLATAFORMA, VoltajeBlocks.SUELO_PLATAFORMA, VoltajeBlocks.ANTENA_SATELITE,
                                VoltajeBlocks.POSTE_CARGA, VoltajeBlocks.IMPRESORA, VoltajeBlocks.SUPERORDENADOR,
                                VoltajeBlocks.CONTROLADOR_LOGICO))
                            output.accept(b.get());
                        for (var i : java.util.List.of(VoltajeItems.URANIO_CRUDO, VoltajeItems.LINGOTE_URANIO, VoltajeItems.RESIDUO_NUCLEAR,
                                VoltajeItems.CONTADOR_GEIGER, VoltajeItems.TRAJE_CASCO, VoltajeItems.TRAJE_PECHO,
                                VoltajeItems.TRAJE_PANTALONES, VoltajeItems.TRAJE_BOTAS, VoltajeItems.COHETE, VoltajeItems.SATELITE,
                                VoltajeItems.COCHE, VoltajeItems.VARITA, VoltajeItems.RAILGUN))
                            output.accept(i.get());
                        // v0.16
                        for (var b : java.util.List.of(VoltajeBlocks.TERMINAL_RED, VoltajeBlocks.REPARADOR, VoltajeBlocks.BANCO_XP,
                                VoltajeBlocks.ASPIRADORA, VoltajeBlocks.GENERADOR_BLOQUES, VoltajeBlocks.INHIBIDOR, VoltajeBlocks.ALQUIMISTA))
                            output.accept(b.get());
                        for (var i : java.util.List.of(VoltajeItems.MOCHILA, VoltajeItems.MOCHILA_GRANDE, VoltajeItems.MANDO_RED))
                            output.accept(i.get());
                        // v0.17
                        for (var b : java.util.List.of(VoltajeBlocks.PESCADOR, VoltajeBlocks.DESENCANTADOR, VoltajeBlocks.COMERCIANTE,
                                VoltajeBlocks.IMPORTADOR_RED, VoltajeBlocks.EXPORTADOR_RED, VoltajeBlocks.CAJA_FUERTE,
                                VoltajeBlocks.PUERTA_CODIGO, VoltajeBlocks.MESA_HOLOGRAFICA, VoltajeBlocks.ILUMINADOR))
                            output.accept(b.get());
                        for (var i : java.util.List.of(VoltajeItems.TABLETA, VoltajeItems.MODULO_COMEDERO))
                            output.accept(i.get());
                        // v0.18
                        for (var b : java.util.List.of(VoltajeBlocks.YUNQUE_ELECTRICO, VoltajeBlocks.APICULTOR, VoltajeBlocks.HORMIGONERA,
                                VoltajeBlocks.COMPACTADOR, VoltajeBlocks.CULTIVADOR_AMATISTA, VoltajeBlocks.CRISTAL_INTELIGENTE))
                            output.accept(b.get());
                        for (var i : java.util.List.of(VoltajeItems.BALIZA_REGRESO, VoltajeItems.MODULO_MINIMAPA,
                                VoltajeItems.PROPULSOR_ELITROS, VoltajeItems.BOMBA_MANO))
                            output.accept(i.get());
                        // v0.19
                        for (var b : java.util.List.of(VoltajeBlocks.VENTILADOR_ELECTRICO, VoltajeBlocks.PRENSA_ELECTRICA,
                                VoltajeBlocks.MEZCLADORA_ELECTRICA, VoltajeBlocks.ROMPEDOR, VoltajeBlocks.COLOCADOR,
                                VoltajeBlocks.PAPELERA_ELECTRICA, VoltajeBlocks.TRAMPOLIN, VoltajeBlocks.PISTA,
                                VoltajeBlocks.PANTALLA_LED, VoltajeBlocks.FOCO))
                            output.accept(b.get());
                        for (var i : java.util.List.of(VoltajeItems.PECHERA_ELECTRICA, VoltajeItems.MODULO_FUNDIDOR,
                                VoltajeItems.MODULO_SELECTOR, VoltajeItems.CONFIGURADOR, VoltajeItems.CINTURON_HERRAMIENTAS,
                                VoltajeItems.MODULO_VISOR, VoltajeItems.MODULO_DOBLE_SALTO, VoltajeItems.ESCANER,
                                VoltajeItems.LANCHA_ELECTRICA))
                            output.accept(i.get());
                        // v0.20
                        for (var b : java.util.List.of(VoltajeBlocks.TUBO_VIAJE, VoltajeBlocks.ESTACION_TUBO, VoltajeBlocks.TELE,
                                VoltajeBlocks.NEVERA, VoltajeBlocks.EQUIPO_SONIDO, VoltajeBlocks.ALTAVOZ))
                            output.accept(b.get());
                        // v0.21
                        output.accept(VoltajeItems.AVIONETA.get());
                        output.accept(VoltajeBlocks.RECREATIVA.get());
                        // v0.22
                        output.accept(VoltajeItems.LIBRO_MISIONES.get());
                        output.accept(VoltajeBlocks.BASE_CONSTRUCTORA.get());
                        output.accept(VoltajeItems.PLANO_CONSTRUCCION.get());
                        // v0.23
                        output.accept(VoltajeBlocks.LABORATORIO_GENETICO.get());
                        output.accept(VoltajeItems.JERINGUILLA.get());
                        output.accept(VoltajeItems.SILBATO.get());
                        for (var b : java.util.List.of(VoltajeBlocks.BARRERA_LASER, VoltajeBlocks.VALVULA_REFRIGERANTE, VoltajeBlocks.LUZ_EMERGENCIA, VoltajeBlocks.PUERTA_TARJETA_AMARILLA,
                                VoltajeBlocks.PUERTA_TARJETA_ROJA, VoltajeBlocks.BIDON_RESIDUOS, VoltajeBlocks.PANEL_CONTROL, VoltajeBlocks.HORMIGON_CENTRAL, VoltajeBlocks.HORMIGON_CENTRAL_AGRIETADO,
                                VoltajeBlocks.HORMIGON_FRANJAS, VoltajeBlocks.BALDOSA_CENTRAL, VoltajeBlocks.BALDOSA_CENTRAL_ROTA, VoltajeBlocks.PLANCHA_OXIDADA, VoltajeBlocks.REJILLA_METAL, VoltajeBlocks.CORIO,
                                VoltajeBlocks.CONSOLA_CENTRAL))
                            output.accept(b.get());
                        for (var i : java.util.List.of(VoltajeItems.TARJETA_AMARILLA, VoltajeItems.TARJETA_ROJA, VoltajeItems.NUCLEO_ARGOS))
                            output.accept(i.get());
                        output.accept(VoltajeItems.OJO_ARGOS.get());
                        output.accept(VoltajeItems.HUEVO_RODADOR.get());
                        output.accept(VoltajeItems.HUEVO_ZOMBI_IRRADIADO.get());
                        output.accept(VoltajeItems.HUEVO_ARGOS.get());
                    })
                    .build());

    public Voltaje(IEventBus modEventBus, ModContainer modContainer) {
        REGISTRATE.registerEventListeners(modEventBus);
        if (net.neoforged.fml.loading.FMLEnvironment.dist.isClient())
            com.voltaje.client.VoltajePartials.init();

        VoltajeBlocks.register();
        VoltajeBlockEntityTypes.register();
        VoltajeItems.register();
        VoltajeDisplay.register();
        VoltajeArmor.MATERIALS.register(modEventBus);
        VoltajeComponents.COMPONENTS.register(modEventBus);
        VoltajeMenus.MENUS.register(modEventBus);
        CREATIVE_TABS.register(modEventBus);

        modContainer.registerConfig(ModConfig.Type.COMMON, VoltajeConfig.SPEC);
        modEventBus.addListener(this::registerCapabilities);
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(com.voltaje.caras.CambiarCaraPayload::registrar);
        modEventBus.addListener(com.voltaje.almacen.AlmacenPayload::registrar);
        modEventBus.addListener(com.voltaje.chunks.CargaChunks::registrar);
        modEventBus.addListener(com.voltaje.logica.LogicaPayload::registrar);
        modEventBus.addListener(com.voltaje.mochila.AbrirMochilaPayload::registrar);
        modEventBus.addListener(com.voltaje.red.RedPayload::registrar);
        modEventBus.addListener(com.voltaje.tableta.TabletaDatosPayload::registrar);
        modEventBus.addListener(com.voltaje.seguridad.CodigoPayload::registrar);
        modEventBus.addListener(com.voltaje.modulos.DobleSaltoPayload::registrar);
        modEventBus.addListener(com.voltaje.pantalla.PantallaLedPayload::registrar);
        modEventBus.addListener(com.voltaje.viaje.EstacionPayload::registrar);
        modEventBus.addListener(com.voltaje.vehiculo.ChoquePayload::registrar);
        modEventBus.addListener(com.voltaje.recreativa.PartidaPayload::registrar);
        modEventBus.addListener(com.voltaje.campana.CampanaPayload::registrar);
        modEventBus.addListener(com.voltaje.obra.PlanoPayload::registrar);
        com.voltaje.sonido.VoltajeSonidos.SONIDOS.register(modEventBus);
        com.voltaje.hidrogeno.VoltajeFluidos.register(modEventBus);
        com.voltaje.ascensor.AscensorRegistro.register(modEventBus);
        com.voltaje.dron.DronRegistro.register(modEventBus);
        com.voltaje.campana.Campana.register(modEventBus);
        com.voltaje.vehiculo.VehiculoRegistro.register(modEventBus);
        com.voltaje.genetica.GeneticaRegistro.registrar(modEventBus);
        com.voltaje.central.CentralRegistro.registrar(modEventBus);
    }

    private void commonSetup(net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent event) {
        event.enqueueWork(VoltajeDisplay::enlazar);
    }

    /** Para bloques cuyo block entity tiene getEnergyStorage(). */
    private static <T extends net.minecraft.world.level.block.entity.BlockEntity & TieneEnergia> void registerEnergy(
            RegisterCapabilitiesEvent event, net.minecraft.world.level.block.entity.BlockEntityType<T> type) {
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, type, (be, side) -> be.getEnergyStorage());
    }

    /** Dice a otros mods que el dínamo y el motor tienen una batería de FE. */
    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        // las piezas de las máquinas gigantes (también las de los otros mods) son una puerta a la máquina entera
        var pieza = VoltajeBlockEntityTypes.PIEZA_GIGANTE.get();
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, pieza, (be, cara) -> be.maquina() instanceof TieneEnergia t ? t.getEnergyStorage() : null);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, pieza, (be, cara) -> be.maquina() instanceof com.voltaje.gigante.PiezaBlockEntity.Entradas t ? t.objetos() : null);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, pieza, (be, cara) -> be.maquina() instanceof com.voltaje.gigante.PiezaBlockEntity.Entradas t ? t.fluidos() : null);
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                VoltajeBlockEntityTypes.DINAMO.get(),
                (be, side) -> be.getEnergyStorage());
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                VoltajeBlockEntityTypes.MOTOR_ELECTRICO.get(),
                (be, side) -> be.getEnergyStorage());
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                VoltajeBlockEntityTypes.CALENTADOR.get(),
                (be, side) -> be.getEnergyStorage());
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                VoltajeBlockEntityTypes.BATERIA.get(),
                (be, side) -> be.getEnergyStorage(side));
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                VoltajeBlockEntityTypes.MEDIDOR.get(),
                (be, side) -> be.getEnergyStorage(side));
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                VoltajeBlockEntityTypes.HORNO.get(),
                (be, side) -> be.getEnergyStorage());
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                VoltajeBlockEntityTypes.HORNO.get(),
                (be, side) -> be.getItemHandler(side));
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                VoltajeBlockEntityTypes.TESLA.get(),
                (be, side) -> be.getEnergyStorage());
        registerEnergy(event, VoltajeBlockEntityTypes.PANEL_SOLAR.get());
        // v0.20
        registerEnergy(event, VoltajeBlockEntityTypes.ESTACION_TUBO.get());
        registerEnergy(event, VoltajeBlockEntityTypes.EQUIPO_SONIDO.get());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, VoltajeBlockEntityTypes.EQUIPO_SONIDO.get(), (be, side) -> be.items());
        // la nevera funciona igual por la mitad de arriba, que no tiene block entity
        event.registerBlock(Capabilities.EnergyStorage.BLOCK, (l, pos, st, be, side) -> com.voltaje.mueble.NeveraBlock.nevera(l, pos, st) instanceof com.voltaje.mueble.NeveraBlockEntity n
                ? n.getEnergyStorage() : null, VoltajeBlocks.NEVERA.get());
        event.registerBlock(Capabilities.ItemHandler.BLOCK, (l, pos, st, be, side) -> com.voltaje.mueble.NeveraBlock.nevera(l, pos, st) instanceof com.voltaje.mueble.NeveraBlockEntity n
                ? n.items() : null, VoltajeBlocks.NEVERA.get());
        // v0.21: la recreativa, igual
        event.registerBlock(Capabilities.EnergyStorage.BLOCK, (l, pos, st, be, side) -> com.voltaje.recreativa.RecreativaBlock.maquina(l, pos, st) instanceof com.voltaje.recreativa.RecreativaBlockEntity r
                ? r.getEnergyStorage() : null, VoltajeBlocks.RECREATIVA.get());
        registerEnergy(event, VoltajeBlockEntityTypes.LAMPARA.get());
        registerEnergy(event, VoltajeBlockEntityTypes.ELECTROIMAN.get());
        registerEnergy(event, VoltajeBlockEntityTypes.GENERADOR.get());
        registerEnergy(event, VoltajeBlockEntityTypes.BATERIA_CREATIVA.get());
        registerEnergy(event, VoltajeBlockEntityTypes.CARGADOR.get());
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                VoltajeBlockEntityTypes.ANTENA.get(),
                (be, side) -> be.getEnergyStorage(side));
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                VoltajeBlockEntityTypes.GENERADOR.get(),
                (be, side) -> be.getItemHandler(side));
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                VoltajeBlockEntityTypes.CARGADOR.get(),
                (be, side) -> be.getItemHandler());
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                VoltajeBlockEntityTypes.TRITURADORA.get(),
                (be, side) -> be.getEnergyStorage());
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                VoltajeBlockEntityTypes.TRITURADORA.get(),
                (be, side) -> be.getItemHandler(side));
        // Objetos con energía (la guardan en el componente "energia")
        event.registerItem(Capabilities.EnergyStorage.ITEM,
                (stack, ctx) -> new ComponentEnergyStorage(stack, VoltajeComponents.ENERGIA.get(),
                        VoltajeItems.BATERIA_PORTATIL.get().getCapacidad(),
                        VoltajeItems.BATERIA_PORTATIL.get().getMaxTransferencia(),
                        VoltajeItems.BATERIA_PORTATIL.get().getMaxTransferencia()),
                VoltajeItems.BATERIA_PORTATIL.get());
        event.registerItem(Capabilities.EnergyStorage.ITEM,
                (stack, ctx) -> new ComponentEnergyStorage(stack, VoltajeComponents.ENERGIA.get(),
                        VoltajeItems.TALADRO.get().getCapacidad(),
                        VoltajeItems.TALADRO.get().getMaxTransferencia(), 0),
                VoltajeItems.TALADRO.get());
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                VoltajeBlockEntityTypes.MOTOR_POTENTE.get(),
                (be, side) -> be.getEnergyStorage());
        registerEnergy(event, VoltajeBlockEntityTypes.BOMBA.get());
        registerEnergy(event, VoltajeBlockEntityTypes.PARARRAYOS.get());
        registerEnergy(event, VoltajeBlockEntityTypes.GEOTERMICO.get());
        registerEnergy(event, VoltajeBlockEntityTypes.VALLA.get());
        event.registerItem(Capabilities.EnergyStorage.ITEM,
                (stack, ctx) -> new ComponentEnergyStorage(stack, VoltajeComponents.ENERGIA.get(),
                        VoltajeItems.JETPACK.get().getCapacidad(),
                        VoltajeItems.JETPACK.get().getMaxTransferencia(), 0),
                VoltajeItems.JETPACK.get());
        event.registerItem(Capabilities.EnergyStorage.ITEM,
                (stack, ctx) -> new ComponentEnergyStorage(stack, VoltajeComponents.ENERGIA.get(),
                        VoltajeItems.MOTOSIERRA.get().getCapacidad(),
                        VoltajeItems.MOTOSIERRA.get().getMaxTransferencia(), 0),
                VoltajeItems.MOTOSIERRA.get());
        // v0.9: granjas, excavadora, tubos, antena de objetos y molino
        for (var tipo : java.util.List.of(VoltajeBlockEntityTypes.COSECHADORA.get(), VoltajeBlockEntityTypes.ACELERADOR.get(),
                VoltajeBlockEntityTypes.CRIADORA.get(), VoltajeBlockEntityTypes.ESQUILADORA.get(),
                VoltajeBlockEntityTypes.TALADORA.get(), VoltajeBlockEntityTypes.EXCAVADORA.get())) {
            @SuppressWarnings("unchecked")
            var t = (net.minecraft.world.level.block.entity.BlockEntityType<com.voltaje.granja.MaquinaGranja>) (Object) tipo;
            event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, t, (be, side) -> be.getEnergyStorage());
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, t, (be, side) -> be.getItemHandler());
        }
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, VoltajeBlockEntityTypes.TUBO.get(),
                (be, side) -> be.getEntrada(side));
        registerEnergy(event, VoltajeBlockEntityTypes.ANTENA_OBJETOS.get());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, VoltajeBlockEntityTypes.ANTENA_OBJETOS.get(),
                (be, side) -> be.getItemHandler());
        registerEnergy(event, VoltajeBlockEntityTypes.MOLINO.get());
        // v0.10
        registerEnergy(event, VoltajeBlockEntityTypes.CARGADOR_CHUNKS.get());
        for (var tipo : java.util.List.of(VoltajeBlockEntityTypes.ENRIQUECEDORA.get(), VoltajeBlockEntityTypes.MATADERO.get(),
                VoltajeBlockEntityTypes.AUTOCRAFTEO.get(), VoltajeBlockEntityTypes.ALMACEN.get())) {
            @SuppressWarnings("unchecked")
            var t = (net.minecraft.world.level.block.entity.BlockEntityType<com.voltaje.granja.MaquinaGranja>) (Object) tipo;
            event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, t, (be, side) -> be.getEnergyStorage());
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, t, (be, side) -> be.getItemHandler());
        }
        for (var tipo : java.util.List.of(VoltajeBlockEntityTypes.CARGADOR_INALAMBRICO.get(), VoltajeBlockEntityTypes.TELETRANSPORTADOR.get(),
                VoltajeBlockEntityTypes.ELECTROLIZADOR.get(), VoltajeBlockEntityTypes.GENERADOR_HIDROGENO.get())) {
            @SuppressWarnings("unchecked")
            var t = (net.minecraft.world.level.block.entity.BlockEntityType<com.voltaje.granja.MaquinaGranja>) (Object) tipo;
            event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, t, (be, side) -> be.getEnergyStorage());
        }
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, VoltajeBlockEntityTypes.ELECTROLIZADOR.get(),
                (be, side) -> be.getFluidHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, VoltajeBlockEntityTypes.GENERADOR_HIDROGENO.get(),
                (be, side) -> be.getFluidHandler());
        for (var item : java.util.List.of(VoltajeItems.CASCO_ELECTRICO.get(), VoltajeItems.PANTALONES_ELECTRICOS.get(),
                VoltajeItems.BOTAS_ELECTRICAS.get()))
            event.registerItem(Capabilities.EnergyStorage.ITEM,
                    (stack, ctx) -> new ComponentEnergyStorage(stack, VoltajeComponents.ENERGIA.get(),
                            item.getCapacidad(), item.getMaxTransferencia(), 0), item);
        event.registerItem(Capabilities.EnergyStorage.ITEM,
                (stack, ctx) -> new ComponentEnergyStorage(stack, VoltajeComponents.ENERGIA.get(),
                        VoltajeItems.LANZARRAYOS.get().getCapacidad(),
                        VoltajeItems.LANZARRAYOS.get().getMaxTransferencia(), 0),
                VoltajeItems.LANZARRAYOS.get());
        // v0.11: objetos con energía
        for (var item : java.util.List.<com.voltaje.item.ObjetoConEnergia>of(VoltajeItems.ESPADA_ELECTRICA.get(),
                VoltajeItems.RADAR.get(), VoltajeItems.IMAN.get()))
            event.registerItem(Capabilities.EnergyStorage.ITEM,
                    (stack, ctx) -> new ComponentEnergyStorage(stack, VoltajeComponents.ENERGIA.get(),
                            item.getCapacidad(), item.getMaxTransferencia(), 0), (net.minecraft.world.level.ItemLike) item);
        // v0.11: máquinas
        for (var tipo : java.util.List.of(VoltajeBlockEntityTypes.INVERNADERO.get(), VoltajeBlockEntityTypes.RECICLADOR.get())) {
            @SuppressWarnings("unchecked")
            var t = (net.minecraft.world.level.block.entity.BlockEntityType<com.voltaje.granja.MaquinaGranja>) (Object) tipo;
            event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, t, (be, side) -> be.getEnergyStorage());
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, t, (be, side) -> be.getItemHandler());
        }
        for (var tipo : java.util.List.of(VoltajeBlockEntityTypes.ESCUDO.get())) {
            @SuppressWarnings("unchecked")
            var t = (net.minecraft.world.level.block.entity.BlockEntityType<com.voltaje.granja.MaquinaGranja>) (Object) tipo;
            event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, t, (be, side) -> be.getEnergyStorage());
        }
        registerEnergy(event, VoltajeBlockEntityTypes.MOTOR_ASCENSOR.get());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, VoltajeBlockEntityTypes.REACTOR.get(),
                (be, side) -> be.getEnergyStorage());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, VoltajeBlockEntityTypes.REACTOR.get(),
                (be, side) -> be.getFluidHandler());
        // La carcasa del reactor hace de puerta al controlador (energía e hidrógeno). Tiene que ser un
        // block entity: las tuberías de Create no se enganchan a bloques sin él.
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, VoltajeBlockEntityTypes.REACTOR_CARCASA.get(),
                (be, side) -> be.getEnergyStorage());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, VoltajeBlockEntityTypes.REACTOR_CARCASA.get(),
                (be, side) -> be.getFluidHandler());
        // v0.12
        for (var tipo : java.util.List.of(VoltajeBlockEntityTypes.HORNO_ARCO.get(), VoltajeBlockEntityTypes.CONGELADOR.get(),
                VoltajeBlockEntityTypes.REPLICADOR.get())) {
            @SuppressWarnings("unchecked")
            var t = (net.minecraft.world.level.block.entity.BlockEntityType<com.voltaje.granja.MaquinaGranja>) (Object) tipo;
            event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, t, (be, side) -> be.getEnergyStorage());
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, t, (be, side) -> be.getItemHandler());
        }
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, VoltajeBlockEntityTypes.CONGELADOR.get(),
                (be, side) -> be.getFluidHandler());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, VoltajeBlockEntityTypes.INTERRUPTOR.get(),
                (be, side) -> be.getEnergyStorage(side));
        registerEnergy(event, VoltajeBlockEntityTypes.TORRETA.get());
        registerEnergy(event, VoltajeBlockEntityTypes.PLATAFORMA_DRONES.get());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, VoltajeBlockEntityTypes.PLATAFORMA_DRONES.get(),
                (be, side) -> be.getItemHandler());
        registerEnergy(event, VoltajeBlockEntityTypes.NEON.get());
        // v0.13
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, VoltajeBlockEntityTypes.TORRE.get(),
                (be, side) -> be.getEnergyStorage(side));
        registerEnergy(event, VoltajeBlockEntityTypes.TURBINA.get());
        registerEnergy(event, VoltajeBlockEntityTypes.PANEL_AVANZADO.get());
        registerEnergy(event, VoltajeBlockEntityTypes.CLIMA.get());
        registerEnergy(event, VoltajeBlockEntityTypes.SIRENA.get());
        registerEnergy(event, VoltajeBlockEntityTypes.SENSOR.get());
        for (var tipo : java.util.List.of(VoltajeBlockEntityTypes.ENCANTADORA.get(), VoltajeBlockEntityTypes.CLONADORA.get(),
                VoltajeBlockEntityTypes.FERMENTADOR.get(), VoltajeBlockEntityTypes.GENERADOR_BIO.get())) {
            @SuppressWarnings("unchecked")
            var t = (net.minecraft.world.level.block.entity.BlockEntityType<com.voltaje.granja.MaquinaGranja>) (Object) tipo;
            event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, t, (be, side) -> be.getEnergyStorage());
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, t, (be, side) -> be.getItemHandler());
        }
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, VoltajeBlockEntityTypes.FERMENTADOR.get(),
                (be, side) -> be.getFluidHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, VoltajeBlockEntityTypes.GENERADOR_BIO.get(),
                (be, side) -> be.getFluidHandler());
        for (var item : java.util.List.<com.voltaje.item.ObjetoConEnergia>of(VoltajeItems.MULTIHERRAMIENTA.get(),
                VoltajeItems.GANCHO.get(), VoltajeItems.PATINETE.get(), VoltajeItems.ROBOT.get()))
            event.registerItem(Capabilities.EnergyStorage.ITEM,
                    (stack, ctx) -> new ComponentEnergyStorage(stack, VoltajeComponents.ENERGIA.get(),
                            item.getCapacidad(), item.getMaxTransferencia(), 0), (net.minecraft.world.level.ItemLike) item);
        // Los cables no tienen "block entity": la energía se reparte al momento.
        // v0.14
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, VoltajeBlockEntityTypes.PUERTO_BATERIA.get(),
                (be, side) -> be.getEnergyStorage());
        registerEnergy(event, VoltajeBlockEntityTypes.RECEPTOR_SOLAR.get());
        registerEnergy(event, VoltajeBlockEntityTypes.GONDOLA.get());
        registerEnergy(event, VoltajeBlockEntityTypes.PRESA.get());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, VoltajeBlockEntityTypes.FUNDICION.get(), (be, side) -> be.getEnergyStorage());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, VoltajeBlockEntityTypes.FUNDICION.get(), (be, side) -> be.objetos());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, VoltajeBlockEntityTypes.FUNDICION.get(), (be, side) -> be.fluidos());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, VoltajeBlockEntityTypes.PIEZA.get(), (be, side) -> be.getEnergyStorage());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, VoltajeBlockEntityTypes.PIEZA.get(), (be, side) -> be.getItemHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, VoltajeBlockEntityTypes.PIEZA.get(), (be, side) -> be.getFluidHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, VoltajeBlockEntityTypes.MESA_COLADA.get(), (be, side) -> be.getFluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, VoltajeBlockEntityTypes.MESA_COLADA.get(), (be, side) -> be.getItemHandler());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, VoltajeBlockEntityTypes.ACELERADOR_PARTICULAS.get(),
                (be, side) -> be.getEnergyStorage());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, VoltajeBlockEntityTypes.ACELERADOR_PARTICULAS.get(),
                (be, side) -> be.getItemHandler());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, VoltajeBlockEntityTypes.TESLA_GIGANTE.get(), (be, side) -> be.getEnergyStorage());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, VoltajeBlockEntityTypes.CUPULA.get(), (be, side) -> be.getEnergyStorage());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, VoltajeBlockEntityTypes.BOMBA_PETROLEO.get(), (be, side) -> be.getEnergyStorage());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, VoltajeBlockEntityTypes.BOMBA_PETROLEO.get(), (be, side) -> be.getFluidHandler());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, VoltajeBlockEntityTypes.DESTILACION.get(), (be, side) -> be.getEnergyStorage());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, VoltajeBlockEntityTypes.DESTILACION.get(), (be, side) -> be.getFluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, VoltajeBlockEntityTypes.DESTILACION.get(), (be, side) -> be.getItemHandler());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, VoltajeBlockEntityTypes.GENERADOR_GASOLINA.get(), (be, side) -> be.getEnergyStorage());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, VoltajeBlockEntityTypes.GENERADOR_GASOLINA.get(), (be, side) -> be.getItemHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, VoltajeBlockEntityTypes.GENERADOR_GASOLINA.get(), (be, side) -> be.getFluidHandler());
        // v0.15
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, VoltajeBlockEntityTypes.REACTOR_FISION.get(), (be, side) -> be.energia());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, VoltajeBlockEntityTypes.REACTOR_FISION.get(), (be, side) -> be.objetos());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, VoltajeBlockEntityTypes.REACTOR_FISION.get(), (be, side) -> be.fluidos());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, VoltajeBlockEntityTypes.PLATAFORMA.get(), (be, side) -> be.fluidos());
        registerEnergy(event, VoltajeBlockEntityTypes.ANTENA_SATELITE.get());
        registerEnergy(event, VoltajeBlockEntityTypes.POSTE_CARGA.get());
        for (var tipo : java.util.List.of(VoltajeBlockEntityTypes.IMPRESORA.get(), VoltajeBlockEntityTypes.SUPERORDENADOR.get())) {
            @SuppressWarnings("unchecked")
            var t = (net.minecraft.world.level.block.entity.BlockEntityType<com.voltaje.granja.MaquinaGranja>) (Object) tipo;
            event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, t, (be, side) -> be.getEnergyStorage());
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, t, (be, side) -> be.getItemHandler());
        }
        for (var item : java.util.List.<com.voltaje.item.ObjetoConEnergia>of(VoltajeItems.VARITA.get(), VoltajeItems.OJO_ARGOS.get(), VoltajeItems.RAILGUN.get(),
                VoltajeItems.COCHE.get(), VoltajeItems.AVIONETA.get()))
            event.registerItem(Capabilities.EnergyStorage.ITEM,
                    (stack, ctx) -> new ComponentEnergyStorage(stack, VoltajeComponents.ENERGIA.get(),
                            item.getCapacidad(), item.getMaxTransferencia(), 0), (net.minecraft.world.level.ItemLike) item);
        // v0.16
        for (var tipo : java.util.List.of(VoltajeBlockEntityTypes.TERMINAL_RED.get(), VoltajeBlockEntityTypes.REPARADOR.get(),
                VoltajeBlockEntityTypes.ASPIRADORA.get(), VoltajeBlockEntityTypes.GENERADOR_BLOQUES.get(),
                VoltajeBlockEntityTypes.ALQUIMISTA.get())) {
            @SuppressWarnings("unchecked")
            var t = (net.minecraft.world.level.block.entity.BlockEntityType<com.voltaje.granja.MaquinaGranja>) (Object) tipo;
            event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, t, (be, side) -> be.getEnergyStorage());
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, t, (be, side) -> be.getItemHandler());
        }
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, VoltajeBlockEntityTypes.BANCO_XP.get(), (be, side) -> be.getItemHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, VoltajeBlockEntityTypes.ALQUIMISTA.get(), (be, side) -> be.getFluidHandler());
        registerEnergy(event, VoltajeBlockEntityTypes.INHIBIDOR.get());
        for (var item : java.util.List.<com.voltaje.item.ObjetoConEnergia>of(VoltajeItems.MOCHILA.get(), VoltajeItems.MOCHILA_GRANDE.get(),
                VoltajeItems.MANDO_RED.get()))
            event.registerItem(Capabilities.EnergyStorage.ITEM,
                    (stack, ctx) -> new ComponentEnergyStorage(stack, VoltajeComponents.ENERGIA.get(),
                            item.getCapacidad(), item.getMaxTransferencia(), 0), (net.minecraft.world.level.ItemLike) item);
        // v0.17
        for (var tipo : java.util.List.of(VoltajeBlockEntityTypes.PESCADOR.get(), VoltajeBlockEntityTypes.DESENCANTADOR.get(),
                VoltajeBlockEntityTypes.COMERCIANTE.get(), VoltajeBlockEntityTypes.ILUMINADOR.get(),
                VoltajeBlockEntityTypes.IMPORTADOR_RED.get(), VoltajeBlockEntityTypes.EXPORTADOR_RED.get())) {
            @SuppressWarnings("unchecked")
            var t = (net.minecraft.world.level.block.entity.BlockEntityType<com.voltaje.granja.MaquinaGranja>) (Object) tipo;
            event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, t, (be, side) -> be.getEnergyStorage());
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, t, (be, side) -> be.getItemHandler());
        }
        registerEnergy(event, VoltajeBlockEntityTypes.HOLOGRAMA.get());
        // v0.18
        for (var tipo : java.util.List.of(VoltajeBlockEntityTypes.YUNQUE_ELECTRICO.get(), VoltajeBlockEntityTypes.APICULTOR.get(),
                VoltajeBlockEntityTypes.HORMIGONERA.get(), VoltajeBlockEntityTypes.COMPACTADOR.get(),
                VoltajeBlockEntityTypes.CULTIVADOR_AMATISTA.get())) {
            @SuppressWarnings("unchecked")
            var t = (net.minecraft.world.level.block.entity.BlockEntityType<com.voltaje.granja.MaquinaGranja>) (Object) tipo;
            event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, t, (be, side) -> be.getEnergyStorage());
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, t, (be, side) -> be.getItemHandler());
        }
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, VoltajeBlockEntityTypes.HORMIGONERA.get(), (be, side) -> be.getFluidHandler());
        for (var item : java.util.List.<com.voltaje.item.ObjetoConEnergia>of(VoltajeItems.BALIZA_REGRESO.get(),
                VoltajeItems.PROPULSOR_ELITROS.get(), VoltajeItems.BOMBA_MANO.get()))
            event.registerItem(Capabilities.EnergyStorage.ITEM,
                    (stack, ctx) -> new ComponentEnergyStorage(stack, VoltajeComponents.ENERGIA.get(),
                            item.getCapacidad(), item.getMaxTransferencia(), 0), (net.minecraft.world.level.ItemLike) item);
        event.registerItem(Capabilities.EnergyStorage.ITEM,
                (stack, ctx) -> new ComponentEnergyStorage(stack, VoltajeComponents.ENERGIA.get(),
                        VoltajeItems.TABLETA.get().getCapacidad(), VoltajeItems.TABLETA.get().getMaxTransferencia(), 0),
                VoltajeItems.TABLETA.get());
        // v0.19
        for (var tipo : java.util.List.of(VoltajeBlockEntityTypes.VENTILADOR_ELECTRICO.get(), VoltajeBlockEntityTypes.PRENSA_ELECTRICA.get(),
                VoltajeBlockEntityTypes.MEZCLADORA_ELECTRICA.get(), VoltajeBlockEntityTypes.PAPELERA_ELECTRICA.get(),
                VoltajeBlockEntityTypes.ROMPEDOR.get(), VoltajeBlockEntityTypes.COLOCADOR.get())) {
            @SuppressWarnings("unchecked")
            var t = (net.minecraft.world.level.block.entity.BlockEntityType<com.voltaje.granja.MaquinaGranja>) (Object) tipo;
            event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, t, (be, side) -> be.getEnergyStorage());
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, t, (be, side) -> be.getItemHandler());
        }
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, VoltajeBlockEntityTypes.MEZCLADORA_ELECTRICA.get(),
                (be, side) -> be.getFluidHandler());
        registerEnergy(event, VoltajeBlockEntityTypes.ACCION.get());
        registerEnergy(event, VoltajeBlockEntityTypes.FOCO.get());
        for (var item : java.util.List.<com.voltaje.item.ObjetoConEnergia>of(VoltajeItems.PECHERA_ELECTRICA.get(),
                VoltajeItems.ESCANER.get(), VoltajeItems.LANCHA_ELECTRICA.get()))
            event.registerItem(Capabilities.EnergyStorage.ITEM,
                    (stack, ctx) -> new ComponentEnergyStorage(stack, VoltajeComponents.ENERGIA.get(),
                            item.getCapacidad(), item.getMaxTransferencia(), 0), (net.minecraft.world.level.ItemLike) item);
        // v0.22
        registerEnergy(event, VoltajeBlockEntityTypes.BASE_CONSTRUCTORA.get());
        registerEnergy(event, VoltajeBlockEntityTypes.LABORATORIO_GENETICO.get());
        registerEnergy(event, VoltajeBlockEntityTypes.BARRERA_LASER.get());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, VoltajeBlockEntityTypes.LABORATORIO_GENETICO.get(), (be, side) -> be.getItemHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, VoltajeBlockEntityTypes.BASE_CONSTRUCTORA.get(), (be, side) -> be.getItemHandler());
        event.registerBlock(
                Capabilities.EnergyStorage.BLOCK,
                (level, pos, state, be, side) -> new CableEnergyHandler(level, pos, side),
                VoltajeBlocks.MASTIL_AERO.get());
        event.registerBlock(
                Capabilities.EnergyStorage.BLOCK,
                (level, pos, state, be, side) -> new CableEnergyHandler(level, pos, side),
                VoltajeBlocks.CABLE.get(), VoltajeBlocks.CABLE_ORO.get(), VoltajeBlocks.CABLE_SUPER.get(), VoltajeBlocks.CELOSIA.get());
    }
}
