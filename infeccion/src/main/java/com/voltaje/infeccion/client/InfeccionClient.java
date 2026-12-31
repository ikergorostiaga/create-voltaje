package com.voltaje.infeccion.client;

import com.voltaje.infeccion.InfeccionItems;
import com.voltaje.infeccion.InfeccionRegistro;
import com.voltaje.infeccion.VoltajeInfeccion;
import com.voltaje.infeccion.bicho.BestiaEntity;
import com.voltaje.infeccion.bicho.HinchadoEntity;
import com.voltaje.infeccion.cura.GranadaEntity;
import com.voltaje.infeccion.cura.MuestraItem;
import com.voltaje.infeccion.ponder.InfeccionPonderPlugin;

import net.createmod.ponder.foundation.PonderIndex;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/** Lo que se apunta al arrancar el juego: dibujos, colores, lo de la pantalla y las escenas de ayuda. */
@EventBusSubscriber(modid = VoltajeInfeccion.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class InfeccionClient {

    private InfeccionClient() {
    }

    @SubscribeEvent
    public static void alArrancar(FMLClientSetupEvent event) {
        PonderIndex.addPlugin(new InfeccionPonderPlugin());
    }

    @SubscribeEvent
    public static void entidades(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(InfeccionRegistro.INFECTADO.get(), InfectadoRenderer::new);
        event.registerEntityRenderer(InfeccionRegistro.BESTIA.get(), c -> new BichoRenderer<BestiaEntity, BestiaModel>(c, new BestiaModel(c.bakeLayer(BestiaModel.CAPA)), 0.6f, 1, "bestia_0", "bestia_1", "bestia_2", "bestia_3") {
            @Override
            protected int cual(BestiaEntity e) {
                return Math.floorMod(e.variante(), 4);
            }
        });
        event.registerEntityRenderer(InfeccionRegistro.TREPADOR.get(), c -> new BichoRenderer<>(c, new TrepadorModel(c.bakeLayer(TrepadorModel.CAPA)), 0.4f, 1, "trepador"));
        event.registerEntityRenderer(InfeccionRegistro.HINCHADO.get(), c -> new BichoRenderer<HinchadoEntity, HinchadoModel>(c, new HinchadoModel(c.bakeLayer(HinchadoModel.CAPA)), 0.8f, 1, "hinchado_0", "hinchado_1", "hinchado_2") {
            @Override
            protected int cual(HinchadoEntity e) {
                return Math.floorMod(e.variante(), 3);
            }
        });
        event.registerEntityRenderer(InfeccionRegistro.MUTANTE.get(), c -> new BichoRenderer<>(c, new MutanteModel(c.bakeLayer(MutanteModel.CAPA)), 1.4f, 1.55f, "mutante"));
        event.registerEntityRenderer(InfeccionRegistro.CERO.get(), CeroRenderer::new);
        event.registerEntityRenderer(InfeccionRegistro.ESPORA.get(), c -> new ThrownItemRenderer<>(c, 0.9f, true));
        event.registerEntityRenderer(InfeccionRegistro.TROZO.get(), TrozoRenderer::new);
        event.registerEntityRenderer(InfeccionRegistro.TENTACULO.get(), TentaculoBichoRenderer::new);
        event.registerEntityRenderer(InfeccionRegistro.GRANADA.get(), c -> new ThrownItemRenderer<GranadaEntity>(c) {
            @Override
            public void render(GranadaEntity e, float yaw, float pt, com.mojang.blaze3d.vertex.PoseStack ms, net.minecraft.client.renderer.MultiBufferSource b, int luz) {
                // cuando ya ha reventado solo queda la nube
                if (e.nube() <= 0)
                    super.render(e, yaw, pt, ms, b, luz);
            }
        });
    }

    @SubscribeEvent
    public static void modelos(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(BroteCapa.CAPA, MallasInfeccion::brote);
        event.registerLayerDefinition(BestiaModel.CAPA, MallasInfeccion::bestia);
        event.registerLayerDefinition(TrepadorModel.CAPA, MallasInfeccion::trepador);
        event.registerLayerDefinition(HinchadoModel.CAPA, MallasInfeccion::hinchado);
        event.registerLayerDefinition(MutanteModel.CAPA, MallasInfeccion::mutante);
        event.registerLayerDefinition(CeroModel.CAPA, MallasInfeccion::cero);
        event.registerLayerDefinition(TentaculoModel.CAPA, MallasInfeccion::tentaculo);
        event.registerLayerDefinition(CorazonRenderer.CAPA, MallasInfeccion::corazon);
    }

    /** Lo enfermo, encima de los jugadores. */
    @SubscribeEvent
    public static void capas(EntityRenderersEvent.AddLayers event) {
        BroteCapa.olvidar();
        for (PlayerSkin.Model piel : event.getSkins())
            if (event.getSkin(piel) instanceof PlayerRenderer r)
                r.addLayer(new BroteCapa<>(r));
    }

    /** Cada muestra, del color de su cepa. */
    @SubscribeEvent
    public static void colores(RegisterColorHandlersEvent.Item event) {
        event.register((s, capa) -> capa == 1 ? 0xFF000000 | MuestraItem.cepa(s).color : -1, InfeccionItems.MUESTRA.get());
    }

    @SubscribeEvent
    public static void encima(RegisterGuiLayersEvent event) {
        event.registerBelow(VanillaGuiLayers.HOTBAR, VoltajeInfeccion.rl("mascara"), EnfermoCliente::mascara);
        event.registerBelow(VanillaGuiLayers.HOTBAR, VoltajeInfeccion.rl("venas"), EnfermoCliente::venas);
        event.registerAbove(VanillaGuiLayers.HOTBAR, VoltajeInfeccion.rl("tubo"), EnfermoCliente::tubo);
        event.registerAbove(VanillaGuiLayers.HOTBAR, VoltajeInfeccion.rl("escaner"), EscanerCliente::dibujar);
    }
}
