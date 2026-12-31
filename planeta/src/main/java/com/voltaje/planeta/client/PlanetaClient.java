package com.voltaje.planeta.client;

import com.voltaje.planeta.PlanetaRegistro;
import com.voltaje.planeta.VoltajePlaneta;
import com.voltaje.planeta.centro.GeodonEntity;
import com.voltaje.planeta.ponder.PlanetaPonderPlugin;

import net.createmod.ponder.foundation.PonderIndex;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent;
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
        event.registerEntityRenderer(PlanetaRegistro.TUNELADORA.get(), TuneladoraRenderer::new);
        event.registerEntityRenderer(PlanetaRegistro.PUA.get(), PuaRenderer::new);
        event.registerEntityRenderer(PlanetaRegistro.ESCORPION.get(), EscorpionRenderer::new);
        event.registerEntityRenderer(PlanetaRegistro.TOPO.get(), c -> new BichoRenderer<>(c, new TopoModel(c.bakeLayer(TopoModel.CAPA)), 0.5f, "topo_minero"));
        event.registerEntityRenderer(PlanetaRegistro.GEODON.get(), c -> new BichoRenderer<>(c, new GeodonModel(c.bakeLayer(GeodonModel.CAPA)), 0.7f, "geodon_0", "geodon_1", "geodon_2", "geodon_3") {
            @Override
            protected int cual(GeodonEntity e) {
                return Mth.clamp(e.color(), 0, 3);
            }
        });
    }

    @SubscribeEvent
    public static void modelos(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(TopoModel.CAPA, MallasCentro::topo);
        event.registerLayerDefinition(GeodonModel.CAPA, MallasCentro::geodon);
        event.registerLayerDefinition(EscorpionModel.CAPA, MallasCentro::escorpion);
    }

    @SubscribeEvent
    public static void cielos(RegisterDimensionSpecialEffectsEvent event) {
        event.register(VoltajePlaneta.rl("centro"), new CieloCentro());
    }

    @SubscribeEvent
    public static void encima(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.HOTBAR, VoltajePlaneta.rl("avisos"), DesastresCliente::dibujar);
        event.registerAbove(VanillaGuiLayers.HOTBAR, VoltajePlaneta.rl("tuneladora"), TuneladoraCliente::dibujar);
    }
}
