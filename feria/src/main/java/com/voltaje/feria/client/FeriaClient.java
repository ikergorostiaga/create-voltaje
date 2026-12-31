package com.voltaje.feria.client;

import com.voltaje.feria.FeriaItems;
import com.voltaje.feria.FeriaRegistro;
import com.voltaje.feria.VoltajeFeria;
import com.voltaje.feria.ponder.FeriaPonderPlugin;
import com.voltaje.feria.puesto.AlgodonBlockEntity;
import com.voltaje.feria.puesto.AlgodonItem;
import com.voltaje.feria.puesto.GloboItem;

import net.createmod.ponder.foundation.PonderIndex;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/** Lo que se apunta al arrancar el juego: dibujos, colores, lo de la pantalla y las escenas de ayuda. */
@EventBusSubscriber(modid = VoltajeFeria.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class FeriaClient {

    private FeriaClient() {
    }

    @SubscribeEvent
    public static void alArrancar(FMLClientSetupEvent event) {
        PonderIndex.addPlugin(new FeriaPonderPlugin());
    }

    @SubscribeEvent
    public static void entidades(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(FeriaRegistro.VAGON.get(), VagonRenderer::new);
        event.registerEntityRenderer(FeriaRegistro.CABINA.get(), CabinaRenderer::new);
        event.registerEntityRenderer(FeriaRegistro.AUTO.get(), AutoChoqueRenderer::new);
        event.registerEntityRenderer(FeriaRegistro.VISITANTE.get(), VisitanteRenderer::new);
        event.registerEntityRenderer(FeriaRegistro.BOLIDO.get(), BolidoRenderer::new);
    }

    /** Los globos, en la mano de los jugadores. */
    @SubscribeEvent
    public static void capas(EntityRenderersEvent.AddLayers event) {
        for (PlayerSkin.Model piel : event.getSkins())
            if (event.getSkin(piel) instanceof PlayerRenderer r)
                r.addLayer(new GloboCapa<>(r));
    }

    @SubscribeEvent
    public static void colores(RegisterColorHandlersEvent.Item event) {
        event.register((s, capa) -> capa == 1 ? 0xFF000000 | AlgodonBlockEntity.COLORES[AlgodonItem.sabor(s)] : -1, FeriaItems.ALGODON.get());
        event.register((s, capa) -> capa == 0 ? GloboItem.color(s) : -1, FeriaItems.GLOBO.get());
        event.register((s, capa) -> capa == 0 ? 0xFF000000 | FeriaPartials.tinte(s.getOrDefault(FeriaRegistro.COLOR.get(), 14)) : -1, FeriaItems.AUTO.get());
        event.register((s, capa) -> capa == 0 ? 0xFF000000 | FeriaPartials.tinte(s.getOrDefault(FeriaRegistro.COLOR.get(), 14)) : -1, FeriaItems.BOLIDO.get());
    }

    @SubscribeEvent
    public static void encima(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.HOTBAR, VoltajeFeria.rl("montana"), MontanaCliente::panel);
        event.registerAbove(VanillaGuiLayers.HOTBAR, VoltajeFeria.rl("choque"), ChoqueCliente::panel);
        event.registerAbove(VanillaGuiLayers.HOTBAR, VoltajeFeria.rl("carrera"), CarreraCliente::panel);
    }

    /** Mientras se construye una montaña no se ven ni la barra de objetos ni los corazones. */
    @EventBusSubscriber(modid = VoltajeFeria.MOD_ID, value = Dist.CLIENT)
    public static final class Juego {

        private Juego() {
        }

        @SubscribeEvent
        public static void limpio(RenderGuiEvent.Pre event) {
            if (Minecraft.getInstance().screen instanceof ConstructorScreen)
                event.setCanceled(true);
        }
    }
}
