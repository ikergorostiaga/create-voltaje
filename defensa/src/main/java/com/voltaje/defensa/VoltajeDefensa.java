package com.voltaje.defensa;

import com.simibubi.create.foundation.data.CreateRegistrate;
import com.voltaje.VoltajeBlocks;
import com.voltaje.VoltajeItems;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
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
     * La pestaña de Defensa. Además de lo de este mod enseña las defensas que ya tenía Voltaje (siguen siendo de
     * Voltaje, para no romper los mundos donde ya están puestas).
     */
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = CREATIVE_TABS.register("defensa",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.voltaje_defensa"))
                    .icon(() -> VoltajeBlocks.TORRETA.asStack())
                    .displayItems((params, output) -> {
                        // De Voltaje
                        for (var b : java.util.List.of(VoltajeBlocks.TORRETA, VoltajeBlocks.VALLA, VoltajeBlocks.TESLA,
                                VoltajeBlocks.TESLA_GIGANTE, VoltajeBlocks.ESCUDO, VoltajeBlocks.CUPULA,
                                VoltajeBlocks.AMPLIFICADOR_CUPULA, VoltajeBlocks.INHIBIDOR, VoltajeBlocks.SENSOR,
                                VoltajeBlocks.SIRENA, VoltajeBlocks.PUERTA, VoltajeBlocks.CAJA_FUERTE,
                                VoltajeBlocks.PUERTA_CODIGO, VoltajeBlocks.FOCO))
                            output.accept(b.get());
                        for (var i : java.util.List.of(VoltajeItems.ESPADA_ELECTRICA, VoltajeItems.LANZARRAYOS,
                                VoltajeItems.RAILGUN, VoltajeItems.ROBOT, VoltajeItems.PECHERA_ELECTRICA,
                                VoltajeItems.MODULO_VISOR))
                            output.accept(i.get());
                    })
                    .build());

    public VoltajeDefensa(IEventBus modEventBus, ModContainer modContainer) {
        REGISTRATE.registerEventListeners(modEventBus);
        CREATIVE_TABS.register(modEventBus);
    }
}
