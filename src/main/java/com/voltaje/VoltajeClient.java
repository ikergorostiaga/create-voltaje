package com.voltaje;

import com.voltaje.gui.TipoGui;
import com.voltaje.gui.VoltajeScreen;
import com.voltaje.ponder.VoltajePonderPlugin;

import net.createmod.ponder.foundation.PonderIndex;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

/** Cosas que solo existen en el juego (no en servidores): las escenas de Ponder. */
@EventBusSubscriber(modid = Voltaje.MOD_ID, value = Dist.CLIENT)
public class VoltajeClient {

    /** Une cada tipo de pantalla con la clase que la dibuja. */
    @SubscribeEvent
    public static void onRegisterScreens(RegisterMenuScreensEvent event) {
        for (TipoGui tipo : TipoGui.values())
            event.register(VoltajeMenus.get(tipo), VoltajeScreen::new);
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        PonderIndex.addPlugin(new VoltajePonderPlugin());
    }
}
