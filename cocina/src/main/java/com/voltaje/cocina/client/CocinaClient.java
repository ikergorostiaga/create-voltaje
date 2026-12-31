package com.voltaje.cocina.client;

import com.voltaje.cocina.CocinaBlocks;
import com.voltaje.cocina.CocinaItems;
import com.voltaje.cocina.CocinaRegistro;
import com.voltaje.cocina.VoltajeCocina;
import com.voltaje.cocina.ponder.CocinaPonderPlugin;
import com.voltaje.cocina.sala.SillaBlock;

import net.createmod.ponder.foundation.PonderIndex;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/** Lo que se apunta al arrancar el juego: dibujos, colores, la receta fija y las escenas de ayuda. */
@EventBusSubscriber(modid = VoltajeCocina.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class CocinaClient {

    private CocinaClient() {
    }

    @SubscribeEvent
    public static void alArrancar(FMLClientSetupEvent event) {
        PonderIndex.addPlugin(new CocinaPonderPlugin());
    }

    @SubscribeEvent
    public static void entidades(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(CocinaRegistro.CLIENTE.get(), ClienteRenderer::new);
        event.registerEntityRenderer(CocinaRegistro.CAMARERO.get(), CamareroRenderer::new);
        event.registerEntityRenderer(CocinaRegistro.ASIENTO.get(), NoopRenderer::new);
    }

    @SubscribeEvent
    public static void capas(EntityRenderersEvent.AddLayers event) {
        for (var piel : event.getSkins())
            if (event.getSkin(piel) instanceof net.minecraft.client.renderer.entity.player.PlayerRenderer r)
                r.addLayer(new AlitasCapa(r));
    }

    /** El mantel de las mesas y el cojín de las sillas. */
    @SubscribeEvent
    public static void bloques(RegisterColorHandlersEvent.Block event) {
        event.register((st, l, p, capa) -> capa == 0 && st.hasProperty(SillaBlock.COLOR) ? 0xFF000000 | CocinaPartials.tinte(st.getValue(SillaBlock.COLOR).getId()) : -1, CocinaBlocks.MESA.get(), CocinaBlocks.SILLA.get());
    }

    @SubscribeEvent
    public static void objetos(RegisterColorHandlersEvent.Item event) {
        event.register((s, capa) -> capa == 0 ? 0xFF000000 | CocinaPartials.tinte(14) : -1, CocinaBlocks.MESA.get(), CocinaBlocks.SILLA.get());
        event.register((s, capa) -> capa == 0 ? 0xFF000000 | CocinaPartials.tinte(s.getOrDefault(CocinaRegistro.COLOR.get(), 0)) : -1, CocinaItems.CAMARERO.get());
    }

    @SubscribeEvent
    public static void encima(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.HOTBAR, VoltajeCocina.rl("receta"), RecetaFija::panel);
    }
}
