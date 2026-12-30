package com.voltaje.jurasico.client;

import com.voltaje.jurasico.JurasicoItems;
import com.voltaje.jurasico.JurasicoRegistro;
import com.voltaje.jurasico.VoltajeJurasico;
import com.voltaje.jurasico.dino.Especie;
import com.voltaje.jurasico.item.AdnDinoItem;
import com.voltaje.jurasico.item.HuevoItem;
import com.voltaje.jurasico.ponder.JurasicoPonderPlugin;

import net.createmod.ponder.foundation.PonderIndex;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/** Lo que se apunta al arrancar el juego: dibujos, pantallas y colores. */
@EventBusSubscriber(modid = VoltajeJurasico.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class JurasicoClient {

    private JurasicoClient() {
    }

    @SubscribeEvent
    public static void alArrancar(FMLClientSetupEvent event) {
        PonderIndex.addPlugin(new JurasicoPonderPlugin());
    }

    @SubscribeEvent
    public static void entidades(EntityRenderersEvent.RegisterRenderers event) {
        for (Especie e : Especie.values())
            event.registerEntityRenderer(JurasicoRegistro.DINOS.get(e).get(), c -> new DinoRenderer(c, e));
        event.registerEntityRenderer(JurasicoRegistro.ESCUPITAJO.get(), c -> new ThrownItemRenderer<>(c, 1, true));
        event.registerEntityRenderer(JurasicoRegistro.DARDO.get(), DardoRenderer::new);
    }

    @SubscribeEvent
    public static void modelos(EntityRenderersEvent.RegisterLayerDefinitions event) {
        for (Especie e : Especie.values())
            event.registerLayerDefinition(DinoRenderer.capa(e), () -> DinoRenderer.malla(e));
    }

    @SubscribeEvent
    public static void pantallas(RegisterMenuScreensEvent event) {
        event.register(JurasicoRegistro.MENU_LAB.get(), LabScreen::new);
    }

    @SubscribeEvent
    public static void encima(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.HOTBAR, VoltajeJurasico.rl("dinosaurio"), DinoCliente::dibujar);
    }

    /** La muestra y las manchas del huevo, del color de la especie. */
    @SubscribeEvent
    public static void colores(RegisterColorHandlersEvent.Item event) {
        event.register(AdnDinoItem::color, JurasicoItems.ADN.get());
        event.register((s, capa) -> {
            Especie e = HuevoItem.especie(s);
            return capa == 1 ? 0xFF000000 | (e == null ? 0x8A94A0 : e.color) : -1;
        }, JurasicoItems.HUEVO.get());
    }
}
