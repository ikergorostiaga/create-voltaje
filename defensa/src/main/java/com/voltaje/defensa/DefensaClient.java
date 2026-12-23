package com.voltaje.defensa;

import com.voltaje.defensa.client.ColosoModel;
import com.voltaje.defensa.client.ColosoRenderer;
import com.voltaje.defensa.client.DefensaPartials;
import com.voltaje.defensa.client.DefensaScreen;
import com.voltaje.defensa.client.ProyectilRenderer;
import com.voltaje.defensa.ponder.DefensaPonderPlugin;

import net.createmod.ponder.foundation.PonderIndex;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

/** Cosas que solo existen en el juego (no en servidores): pantallas y cómo se dibujan las entidades. */
@EventBusSubscriber(modid = VoltajeDefensa.MOD_ID, value = Dist.CLIENT)
public class DefensaClient {

    @SubscribeEvent
    public static void alEmpezar(FMLClientSetupEvent event) {
        PonderIndex.addPlugin(new DefensaPonderPlugin());
    }

    @SubscribeEvent
    public static void pantallas(RegisterMenuScreensEvent event) {
        event.register(DefensaRegistro.MENU.get(), DefensaScreen::new);
    }

    @SubscribeEvent
    public static void entidades(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(DefensaRegistro.COLOSO.get(), ColosoRenderer::new);
        event.registerEntityRenderer(DefensaRegistro.PROYECTIL_MORTERO.get(), c -> new ProyectilRenderer<>(c, DefensaPartials.PROYECTIL));
        event.registerEntityRenderer(DefensaRegistro.MISIL.get(), c -> new ProyectilRenderer<>(c, DefensaPartials.MISIL));
    }

    @SubscribeEvent
    public static void capas(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ColosoModel.CAPA, ColosoModel::crear);
    }
}
