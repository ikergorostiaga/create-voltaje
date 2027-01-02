package com.voltaje.enjambre.client;

import com.voltaje.enjambre.EnjambreRegistro;
import com.voltaje.enjambre.VoltajeEnjambre;
import com.voltaje.enjambre.base.Edificio;
import com.voltaje.enjambre.ponder.EnjambrePonderPlugin;

import net.createmod.ponder.foundation.PonderIndex;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/** Lo que se apunta al arrancar el juego: dibujos, capas, teclas, lo que se ve en la pantalla y las escenas de ayuda. */
@EventBusSubscriber(modid = VoltajeEnjambre.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class EnjambreClient {

    private EnjambreClient() {
    }

    @SubscribeEvent
    public static void alArrancar(FMLClientSetupEvent event) {
        PonderIndex.addPlugin(new EnjambrePonderPlugin());
        com.voltaje.enjambre.nido.AndanteEntity.alPisar = AndanteRenderer::cae;
    }

    @SubscribeEvent
    public static void entidades(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(EnjambreRegistro.CAPSULA.get(), CapsulaCayendoRenderer::new);
        event.registerEntityRenderer(EnjambreRegistro.REPLICA.get(), ReplicaRenderer::new);
        event.registerEntityRenderer(EnjambreRegistro.NUBE.get(), NubeRenderer::new);
        event.registerEntityRenderer(EnjambreRegistro.CRIA.get(), CriaRenderer::new);
        event.registerEntityRenderer(EnjambreRegistro.HIJA.get(), CriaRenderer::new);
        event.registerEntityRenderer(EnjambreRegistro.RIVAL.get(), CriaRenderer::new);
        event.registerEntityRenderer(EnjambreRegistro.CAZADOR.get(), CazadorRenderer::new);
        event.registerEntityRenderer(EnjambreRegistro.RED.get(), RedRenderer::new);
        event.registerEntityRenderer(EnjambreRegistro.REINA.get(), ReinaRenderer::new);
        event.registerEntityRenderer(EnjambreRegistro.ANDANTE.get(), AndanteRenderer::new);
    }

    @SubscribeEvent
    public static void mallas(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(CazadorRenderer.CAPA, MallasCazador::cazador);
    }

    @SubscribeEvent
    public static void capas(EntityRenderersEvent.AddLayers event) {
        for (var piel : event.getSkins())
            if (event.getSkin(piel) instanceof PlayerRenderer r) {
                PosturaCapa.poner(r);
                r.addLayer(new CuerpoCapa<>(r));
            }
    }

    @SubscribeEvent
    public static void particulas(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(EnjambreRegistro.CHISPA.get(), NaniteParticle.Fabrica::new);
    }

    @SubscribeEvent
    public static void objetos(RegisterClientExtensionsEvent event) {
        for (Edificio e : Edificio.TODOS)
            if (e != Edificio.MURO && e != Edificio.MEMBRANA && !e.obra())
                event.registerItem(EdificioObjeto.EXTENSION, e.bloque().asItem());
        event.registerItem(EdificioObjeto.EXTENSION, com.voltaje.enjambre.EnjambreBlocks.BROTE.asItem());
    }

    @SubscribeEvent
    public static void teclas(RegisterKeyMappingsEvent event) {
        event.register(EnjambreCliente.ABSORBER);
        event.register(EnjambreCliente.EVOLUCION);
    }

    @SubscribeEvent
    public static void encima(RegisterGuiLayersEvent event) {
        event.registerBelow(VanillaGuiLayers.HOTBAR, VoltajeEnjambre.rl("cuerpo"), EnjambreHud::dibujar);
        event.registerAbove(VanillaGuiLayers.CAMERA_OVERLAYS, VoltajeEnjambre.rl("escotilla"), EnjambreHud::escotilla);
    }
}
