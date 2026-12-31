package com.voltaje.planeta;

import com.simibubi.create.foundation.data.CreateRegistrate;
import com.voltaje.planeta.red.Red;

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
 * Voltaje: Planeta. Un mod aparte con los desastres naturales (tornados, terremotos y tsunamis) y lo que hace falta para verlos venir y
 * aguantarlos. Necesita Create: Voltaje.
 */
@Mod(VoltajePlaneta.MOD_ID)
public class VoltajePlaneta {

    public static final String MOD_ID = "voltaje_planeta";

    public static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();

    public static final CreateRegistrate REGISTRATE = CreateRegistrate.create(MOD_ID).defaultCreativeTab((ResourceKey<CreativeModeTab>) null);

    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = CREATIVE_TABS.register("planeta",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.voltaje_planeta"))
                    .icon(PlanetaItems.TORNADO::asStack)
                    .displayItems((params, output) -> {
                        for (var b : java.util.List.of(PlanetaBlocks.ESTACION, PlanetaBlocks.SISMOGRAFO, PlanetaBlocks.ESTABILIZADOR, PlanetaBlocks.GENERADOR, PlanetaBlocks.HORMIGON,
                                PlanetaBlocks.ESCALERAS, PlanetaBlocks.LOSA, PlanetaBlocks.CUMULO, PlanetaBlocks.CAJA))
                            output.accept(b.asStack());
                        for (var i : java.util.List.of(PlanetaItems.SONDA, PlanetaItems.DATOS, PlanetaItems.CRISTAL, PlanetaItems.TORNADO))
                            output.accept(i.asStack());
                    })
                    .build());

    public VoltajePlaneta(IEventBus modEventBus, ModContainer modContainer) {
        REGISTRATE.registerEventListeners(modEventBus);
        PlanetaBlocks.register();
        PlanetaItems.register();
        PlanetaBlockEntities.register();
        PlanetaRegistro.register(modEventBus);
        modEventBus.addListener(Red::registrar);
        if (FMLEnvironment.dist.isClient())
            com.voltaje.planeta.client.PlanetaPartials.init();
        CREATIVE_TABS.register(modEventBus);
    }

    public static ResourceLocation rl(String ruta) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, ruta);
    }
}
