package com.voltaje.defensa.client;

import java.util.ArrayList;
import java.util.List;

import com.voltaje.defensa.VoltajeDefensa;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** Los temblores de cámara de los golpes gordos: cada uno se nota según lo cerca que estés y se va apagando. */
@EventBusSubscriber(modid = VoltajeDefensa.MOD_ID, value = Dist.CLIENT)
public class TemblorCliente {

    private record Temblor(float fuerza, int dura, int desde) {
    }

    private static final List<Temblor> TEMBLORES = new ArrayList<>();
    private static int reloj = 0;

    /** Un golpe en ese sitio, que se nota hasta esa distancia. */
    public static void sumar(Vec3 donde, float fuerza, int ticks, double alcance) {
        Minecraft mc = Minecraft.getInstance();
        double lejos = donde.distanceTo(mc.gameRenderer.getMainCamera().getPosition());
        float f = fuerza * (float) Mth.clamp(1.2 - lejos / alcance, 0, 1);
        if (f > 0.01f)
            TEMBLORES.add(new Temblor(f, ticks, reloj));
    }

    @SubscribeEvent
    public static void cadaTick(ClientTickEvent.Post event) {
        if (Minecraft.getInstance().isPaused())
            return;
        reloj++;
        TEMBLORES.removeIf(t -> reloj - t.desde > t.dura);
    }

    @SubscribeEvent
    public static void camara(ViewportEvent.ComputeCameraAngles event) {
        if (TEMBLORES.isEmpty())
            return;
        float t = reloj + (float) event.getPartialTick(), fuerza = 0;
        for (Temblor x : TEMBLORES)
            fuerza = Math.max(fuerza, x.fuerza * Math.max(0, 1 - (t - x.desde) / x.dura));
        fuerza *= Minecraft.getInstance().options.screenEffectScale().get().floatValue();
        event.setPitch(event.getPitch() + fuerza * (Mth.sin(t * 2.9f) + Mth.sin(t * 5.1f) * 0.6f));
        event.setYaw(event.getYaw() + fuerza * 0.7f * (Mth.sin(t * 3.3f + 1) + Mth.sin(t * 5.9f) * 0.5f));
        event.setRoll(event.getRoll() + fuerza * 0.8f * Mth.sin(t * 2.4f + 2));
    }
}
