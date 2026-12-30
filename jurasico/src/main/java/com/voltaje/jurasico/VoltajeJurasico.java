package com.voltaje.jurasico;

import com.simibubi.create.foundation.data.CreateRegistrate;
import com.voltaje.jurasico.dino.Especie;
import com.voltaje.jurasico.item.AdnDinoItem;
import com.voltaje.jurasico.item.HuevoItem;
import com.voltaje.jurasico.red.OrdenDinoPayload;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Voltaje: Jurásico. Un mod aparte para tener un parque de dinosaurios: fósiles, ADN, huevos, nueve especies que se crían y se montan, y
 * vallas que más vale que no se queden sin corriente. Necesita Create: Voltaje.
 */
@Mod(VoltajeJurasico.MOD_ID)
public class VoltajeJurasico {

    public static final String MOD_ID = "voltaje_jurasico";

    public static final CreateRegistrate REGISTRATE = CreateRegistrate.create(MOD_ID).defaultCreativeTab((ResourceKey<CreativeModeTab>) null);

    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = CREATIVE_TABS.register("jurasico",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.voltaje_jurasico"))
                    .icon(() -> HuevoItem.de(Especie.TREX, 0))
                    .displayItems((params, output) -> {
                        for (var b : java.util.List.of(JurasicoBlocks.LIMPIADORA, JurasicoBlocks.SECUENCIADOR, JurasicoBlocks.INCUBADORA, JurasicoBlocks.POSTE, JurasicoBlocks.PUERTA,
                                JurasicoBlocks.COMEDERO))
                            output.accept(b.asStack());
                        output.accept(JurasicoItems.RIFLE.asStack());
                        output.accept(JurasicoItems.rifleLleno());
                        for (var i : java.util.List.of(JurasicoItems.DARDO, JurasicoItems.VENENO, JurasicoItems.SILLA, JurasicoItems.FOSIL, JurasicoItems.FOSIL_MARINO, JurasicoItems.AMBAR,
                                JurasicoItems.CARNE, JurasicoItems.CARNE_ASADA))
                            output.accept(i.asStack());
                        for (var b : java.util.List.of(JurasicoBlocks.FOSIL_PIEDRA, JurasicoBlocks.FOSIL_PIZARRA, JurasicoBlocks.FOSIL_ARENISCA, JurasicoBlocks.FOSIL_FONDO, JurasicoBlocks.MENA_AMBAR))
                            output.accept(b.asStack());
                        for (Especie e : Especie.values())
                            output.accept(AdnDinoItem.de(e, 100));
                        for (Especie e : Especie.values())
                            output.accept(HuevoItem.de(e, 0));
                        for (Especie e : Especie.values())
                            output.accept(JurasicoItems.GENERADORES.get(e).asStack());
                    })
                    .build());

    public VoltajeJurasico(IEventBus modEventBus, ModContainer modContainer) {
        REGISTRATE.registerEventListeners(modEventBus);
        JurasicoBlocks.register();
        JurasicoItems.register();
        JurasicoBlockEntities.register();
        JurasicoRegistro.register(modEventBus);
        modEventBus.addListener((RegisterPayloadHandlersEvent e) -> e.registrar("1").playToServer(OrdenDinoPayload.TYPE, OrdenDinoPayload.STREAM_CODEC, OrdenDinoPayload::manejar));
        if (FMLEnvironment.dist.isClient())
            com.voltaje.jurasico.client.JurasicoPartials.init();
        CREATIVE_TABS.register(modEventBus);
    }

    public static ResourceLocation rl(String ruta) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, ruta);
    }
}
