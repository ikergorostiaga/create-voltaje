package com.voltaje.heroe.client;

import com.voltaje.heroe.HeroeItems;
import com.voltaje.heroe.HeroeRegistro;
import com.voltaje.heroe.VoltajeHeroe;
import com.voltaje.heroe.ponder.HeroePonderPlugin;

import net.createmod.ponder.foundation.PonderIndex;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/** Lo que se apunta al arrancar el juego: dibujos, capas, teclas, la pantalla del casco y las escenas de ayuda. */
@EventBusSubscriber(modid = VoltajeHeroe.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class HeroeClient {

    private HeroeClient() {
    }

    @SubscribeEvent
    public static void alArrancar(FMLClientSetupEvent event) {
        PonderIndex.addPlugin(new HeroePonderPlugin());
    }

    @SubscribeEvent
    public static void mallas(EntityRenderersEvent.RegisterLayerDefinitions event) {
        TrajeDibujo.registrar(event);
    }

    @SubscribeEvent
    public static void entidades(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(HeroeRegistro.MISIL.get(), MisilRenderer::new);
        event.registerEntityRenderer(HeroeRegistro.CENTINELA.get(), EnTrajeRenderer::new);
        event.registerEntityRenderer(HeroeRegistro.VILLANO.get(), EnTrajeRenderer::new);
        event.registerEntityRenderer(HeroeRegistro.METEORITO.get(), MeteoritoRenderer::new);
        event.registerEntityRenderer(HeroeRegistro.AVION.get(), AvionRenderer::new);
    }

    @SubscribeEvent
    public static void capas(EntityRenderersEvent.AddLayers event) {
        TrajeDibujo.olvidar();
        Maniqui.olvidar();
        for (var piel : event.getSkins())
            if (event.getSkin(piel) instanceof PlayerRenderer r)
                r.addLayer(new TrajeCapa<>(r));
    }

    @SubscribeEvent
    public static void teclas(RegisterKeyMappingsEvent event) {
        event.register(TrajeCliente.LLAMAR);
        event.register(TrajeCliente.UNIRRAYO);
        event.register(TrajeCliente.MISILES);
        event.register(TrajeCliente.CENTINELA);
        event.register(TrajeCliente.VISOR);
    }

    @SubscribeEvent
    public static void objetos(RegisterClientExtensionsEvent event) {
        for (var t : HeroeItems.TRAJES.values())
            event.registerItem(TrajeObjeto.EXTENSION, t.get());
    }

    @SubscribeEvent
    public static void encima(RegisterGuiLayersEvent event) {
        event.registerBelow(VanillaGuiLayers.HOTBAR, VoltajeHeroe.rl("casco"), HeroeHud::dibujar);
    }
}
