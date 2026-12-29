package com.voltaje.defensa;

import com.simibubi.create.foundation.data.CreateRegistrate;
import com.voltaje.Voltaje;
import com.voltaje.VoltajeBlocks;
import com.voltaje.VoltajeItems;
import com.voltaje.defensa.mando.MandoPayload;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Voltaje: Defensa. Un mod aparte para defender la base: torretas, muros, radar y oleadas de enemigos. Necesita
 * Create: Voltaje, y usa su energía (cables, baterías...).
 */
@Mod(VoltajeDefensa.MOD_ID)
public class VoltajeDefensa {

    public static final String MOD_ID = "voltaje_defensa";

    public static final CreateRegistrate REGISTRATE = CreateRegistrate.create(MOD_ID)
            .defaultCreativeTab((ResourceKey<CreativeModeTab>) null);

    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);

    /**
     * La pestaña de Defensa. Además de lo de este mod lleva las defensas y armas que ya tenía Voltaje (siguen siendo de
     * Voltaje, para no romper los mundos donde ya están puestas). Para que nada salga repetido, con Defensa instalado se
     * quitan de la pestaña de Voltaje: {@link #sinRepetidos}.
     */
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = CREATIVE_TABS.register("defensa",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.voltaje_defensa"))
                    .icon(() -> DefensaBlocks.AMETRALLADORA.asStack())
                    .displayItems((params, output) -> {
                        for (var b : java.util.List.of(DefensaBlocks.NUCLEO, DefensaBlocks.CENTRO_MANDO, DefensaBlocks.RADAR_BASE,
                                DefensaBlocks.AMETRALLADORA, DefensaBlocks.LANZALLAMAS, DefensaBlocks.MORTERO,
                                DefensaBlocks.CRIOGENICA, DefensaBlocks.ANTIAEREA, DefensaBlocks.FRANCOTIRADORA, DefensaBlocks.SONICA,
                                DefensaBlocks.REPARADORA, DefensaBlocks.TRIPULADA, DefensaBlocks.TORRETA_TREN, DefensaBlocks.CANON_PESADO, DefensaBlocks.BASE_CANON,
                                DefensaBlocks.SILO, DefensaBlocks.CARCASA_SILO, DefensaBlocks.COMPUERTA_SILO, DefensaBlocks.CUARTEL,
                                DefensaBlocks.HANGAR_DRON, DefensaBlocks.SENUELO, DefensaBlocks.TRANSMISOR, DefensaBlocks.NUCLEO_GUERRA, DefensaBlocks.CAMARA, DefensaBlocks.MONITOR, DefensaBlocks.ESTACION,
                                DefensaBlocks.FABRICA, DefensaBlocks.MURO, DefensaBlocks.CRISTAL, DefensaBlocks.ASPILLERA, DefensaBlocks.REJILLA,
                                DefensaBlocks.TRAMPILLA, DefensaBlocks.PUERTA, DefensaBlocks.PORTON, DefensaBlocks.POSTE_ENERGIA, DefensaBlocks.ALAMBRADA,
                                DefensaBlocks.PINCHOS, DefensaBlocks.SUELO_FALSO, DefensaBlocks.PRENSA, DefensaBlocks.PUENTE, DefensaBlocks.BOTON_PANICO, DefensaBlocks.MINA_EXPLOSIVA,
                                DefensaBlocks.MINA_ELECTRICA, DefensaBlocks.MINA_HUMO, DefensaBlocks.TORRETA_ENEMIGA, DefensaBlocks.NUCLEO_ENEMIGO))
                            output.accept(b.get());
                        for (var i : java.util.List.of(DefensaItems.BALAS, DefensaItems.PROYECTIL_MORTERO, DefensaItems.MISIL,
                                DefensaItems.BALA_PERFORANTE, DefensaItems.OBUS, DefensaItems.MISIL_EXPLOSIVO, DefensaItems.MISIL_INCENDIARIO,
                                DefensaItems.MISIL_NUCLEAR, DefensaItems.TORPEDO, DefensaItems.GRANADA_EXPLOSIVA, DefensaItems.GRANADA_CONGELANTE,
                                DefensaItems.GRANADA_ELECTRICA, DefensaItems.GRANADA_GRAVEDAD, DefensaItems.PISTOLA, DefensaItems.FUSIL, DefensaItems.ESCOPETA, DefensaItems.TRABUCO, DefensaItems.LANZACOHETES, DefensaItems.FUSIL_PLASMA,
                                DefensaItems.CAMUFLAJE_CAPUCHA, DefensaItems.CAMUFLAJE_CHAQUETA, DefensaItems.CAMUFLAJE_PANTALONES, DefensaItems.CAMUFLAJE_BOTAS,
                                DefensaItems.ESCUDO_ELECTRICO, DefensaItems.CAPSULA_BUNKER, DefensaItems.MECHA,
                                DefensaItems.TANQUE, DefensaItems.HELICOPTERO, DefensaItems.SUBMARINO, DefensaItems.BARCO_GUERRA, DefensaItems.PLATILLO, DefensaItems.MANDO_ORBITAL, DefensaItems.PLANO_PATRULLA, DefensaItems.BALIZA_REFUERZOS,
                                DefensaItems.PLACA_NUCLEO, DefensaItems.MEJORA_DANO, DefensaItems.CHATARRA_ASEDIO, DefensaItems.MEDALLA_DEFENSOR, DefensaItems.CORAZON_TITAN,
                                DefensaItems.ALEACION, DefensaItems.NUCLEO_PLASMA, DefensaItems.CEREBRO_NODRIZA, DefensaItems.BANDERA_PIRATA, DefensaItems.COFRE_PIRATA,
                                DefensaItems.HUEVO_TALADRADOR, DefensaItems.HUEVO_ESCUDERO, DefensaItems.HUEVO_MEDICO, DefensaItems.HUEVO_SABOTEADOR,
                                DefensaItems.HUEVO_ASALTO, DefensaItems.HUEVO_COMANDANTE, DefensaItems.HUEVO_OVNI, DefensaItems.HUEVO_MARCIANO, DefensaItems.HUEVO_PIRATA, DefensaItems.HUEVO_BALANDRA,
                                DefensaItems.HUEVO_COLOSO, DefensaItems.HUEVO_DIRIGIBLE, DefensaItems.HUEVO_GUSANO, DefensaItems.HUEVO_TITAN, DefensaItems.HUEVO_NODRIZA, DefensaItems.HUEVO_GALEON))
                            output.accept(i.get());
                        deVoltaje().forEach(output::accept);
                    })
                    .build());

    /** Lo de Voltaje que es para defenderse: sale en la pestaña de Defensa y no en la de Voltaje. */
    private static java.util.List<ItemLike> deVoltaje() {
        return java.util.List.of(VoltajeBlocks.TORRETA.get(), VoltajeBlocks.VALLA.get(), VoltajeBlocks.ESCUDO.get(),
                VoltajeBlocks.CUPULA.get(), VoltajeBlocks.AMPLIFICADOR_CUPULA.get(), VoltajeBlocks.INHIBIDOR.get(),
                VoltajeBlocks.SENSOR.get(), VoltajeBlocks.SIRENA.get(), VoltajeBlocks.PUERTA.get(),
                VoltajeBlocks.PUERTA_CODIGO.get(), VoltajeBlocks.CAJA_FUERTE.get(), VoltajeItems.ESPADA_ELECTRICA.get(),
                VoltajeItems.LANZARRAYOS.get(), VoltajeItems.RAILGUN.get());
    }

    private static void sinRepetidos(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().equals(Voltaje.TAB.getKey()))
            deVoltaje().forEach(i -> event.remove(new ItemStack(i), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS));
    }

    public VoltajeDefensa(IEventBus modEventBus, ModContainer modContainer) {
        REGISTRATE.registerEventListeners(modEventBus);
        DefensaBlocks.register();
        DefensaItems.register();
        DefensaBlockEntities.register();
        DefensaRegistro.register(modEventBus);
        modEventBus.addListener(MandoPayload::registrar);
        modEventBus.addListener(VoltajeDefensa::sinRepetidos);
        if (net.neoforged.fml.loading.FMLEnvironment.dist.isClient())
            com.voltaje.defensa.client.DefensaPartials.init();
        CREATIVE_TABS.register(modEventBus);
    }
}
