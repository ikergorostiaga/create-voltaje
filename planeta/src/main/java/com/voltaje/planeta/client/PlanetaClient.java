package com.voltaje.planeta.client;

import com.voltaje.planeta.PlanetaRegistro;
import com.voltaje.planeta.VoltajePlaneta;
import com.voltaje.planeta.ponder.PlanetaPonderPlugin;

import net.createmod.ponder.foundation.PonderIndex;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/** Lo que se apunta al arrancar el juego: dibujos, pantallas y escenas de ayuda. */
@EventBusSubscriber(modid = VoltajePlaneta.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class PlanetaClient {

    private PlanetaClient() {
    }

    @SubscribeEvent
    public static void alArrancar(FMLClientSetupEvent event) {
        PonderIndex.addPlugin(new PlanetaPonderPlugin());
    }

    @SubscribeEvent
    public static void entidades(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(PlanetaRegistro.TORNADO.get(), TornadoRenderer::new);
        event.registerEntityRenderer(PlanetaRegistro.OLA.get(), OlaRenderer::new);
        event.registerEntityRenderer(PlanetaRegistro.SONDA.get(), SondaRenderer::new);
        event.registerEntityRenderer(PlanetaRegistro.BOTELLA.get(), ThrownItemRenderer::new);
    }

    @SubscribeEvent
    public static void encima(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.HOTBAR, VoltajePlaneta.rl("avisos"), DesastresCliente::dibujar);
    }
}
