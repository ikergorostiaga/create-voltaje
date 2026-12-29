package com.voltaje.cromo.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.voltaje.cromo.VoltajeCromo;
import com.voltaje.cromo.cuerpo.Cuerpo;
import com.voltaje.cromo.cuerpo.Implante;
import com.voltaje.cromo.red.OrdenPayload;
import com.voltaje.cromo.sillon.AsientoSillonEntity;
import com.voltaje.cromo.sillon.SillonBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Las teclas de los implantes (se cambian en Opciones > Controles) y lo de tumbarse en el sillón: la cámara y su pantalla. */
@EventBusSubscriber(modid = VoltajeCromo.MOD_ID, value = Dist.CLIENT)
public final class CromoTeclas {

    private static final String GRUPO = "key.categories.voltaje_cromo";
    public static final KeyMapping PANEL = new KeyMapping("key.voltaje_cromo.panel", InputConstants.KEY_K, GRUPO);
    public static final KeyMapping ZOOM = new KeyMapping("key.voltaje_cromo.zoom", InputConstants.KEY_Z, GRUPO);
    public static final KeyMapping CAMUFLAJE = new KeyMapping("key.voltaje_cromo.camuflaje", InputConstants.KEY_V, GRUPO);

    private static CameraType antes = null;
    private static int tumbado = 0;

    private CromoTeclas() {
    }

    static void orden(int accion, int a, int b) {
        PacketDistributor.sendToServer(new OrdenPayload(accion, a, b));
    }

    static void decir(LocalPlayer p, String texto) {
        p.displayClientMessage(Component.literal(texto).withStyle(ChatFormatting.AQUA), true);
    }

    @SubscribeEvent
    public static void alTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null) {
            antes = null;
            tumbado = 0;
            return;
        }
        sillon(mc, p);
        Cuerpo c = Cuerpo.si(p);
        while (PANEL.consumeClick())
            if (mc.screen == null) {
                if (c == null || c.vacio())
                    decir(p, "Aún no llevas implantes: túmbate en un Sillón de operaciones");
                else
                    mc.setScreen(new PantallaCuerpo(null));
            }
        while (CAMUFLAJE.consumeClick()) {
            Cuerpo.Puesto x = c == null ? null : c.puesto(Implante.CAMUFLAJE);
            if (x == null)
                continue;
            if (x.recarga > 0) {
                if (c.camuflaje <= 0)
                    decir(p, "El camuflaje vuelve en " + (x.recarga + 19) / 20 + " s");
            } else if (c.energia() < com.voltaje.cromo.cuerpo.CuerpoEventos.feCamuflaje(x.calidad))
                decir(p, "No te queda batería para el camuflaje");
            else
                orden(OrdenPayload.CAMUFLAJE, 0, 0);
        }
    }

    /** Tumbado se ve desde fuera. Mientras operan no hay pantalla: se mira a los brazos trabajar. */
    private static void sillon(Minecraft mc, LocalPlayer p) {
        SillonBlockEntity s = p.getVehicle() instanceof AsientoSillonEntity a ? a.sillon() : null;
        if (s == null) {
            tumbado = 0;
            if (antes != null) {
                mc.options.setCameraType(antes);
                antes = null;
            }
            return;
        }
        if (antes == null) {
            antes = mc.options.getCameraType();
            mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
        }
        tumbado = s.opera() > 0 ? 0 : tumbado + 1;
        if (s.opera() > 0 && mc.screen instanceof PantallaCuerpo)
            mc.setScreen(null);
        else if (tumbado >= 8 && mc.screen == null)
            mc.setScreen(new PantallaCuerpo(s.getBlockPos()));
    }
}
