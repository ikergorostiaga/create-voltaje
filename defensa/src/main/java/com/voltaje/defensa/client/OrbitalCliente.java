package com.voltaje.defensa.client;

import com.voltaje.defensa.VoltajeDefensa;
import com.voltaje.defensa.orbital.RayoOrbitalEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** Lo que se nota al estar cerca de un rayo orbital: tiembla la cámara, se ilumina la noche y ciega un instante. */
@EventBusSubscriber(modid = VoltajeDefensa.MOD_ID, value = Dist.CLIENT)
public class OrbitalCliente {

    private static final int AVISO = RayoOrbitalEntity.AVISO, FIN = RayoOrbitalEntity.FIN;

    private static double lejos(RayoOrbitalEntity r) {
        return r.position().distanceTo(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition());
    }

    private static boolean vale(RayoOrbitalEntity r) {
        return !r.isRemoved() && r.level() == Minecraft.getInstance().level;
    }

    @SubscribeEvent
    public static void cadaTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.options.hideLightningFlash().get())
            return;
        for (RayoOrbitalEntity r : RayoOrbitalEntity.A_LA_VISTA)
            if (vale(r) && r.tickCount >= AVISO && r.tickCount < FIN && lejos(r) < 130)
                mc.level.setSkyFlashTime(3);
    }

    @SubscribeEvent
    public static void temblor(ViewportEvent.ComputeCameraAngles event) {
        float fuerza = 0, t = 0;
        for (RayoOrbitalEntity r : RayoOrbitalEntity.A_LA_VISTA) {
            if (!vale(r))
                continue;
            t = r.tickCount + (float) event.getPartialTick();
            float f = t < AVISO ? 0.12f * t / AVISO : t < FIN ? 0.4f + 1.3f * Math.max(0, 1 - (t - AVISO) / 18) : 0.4f * Math.max(0, 1 - (t - FIN) / 12);
            fuerza = Math.max(fuerza, f * (float) Mth.clamp(1.15 - lejos(r) / 90, 0, 1));
        }
        if (fuerza <= 0.001f)
            return;
        fuerza *= Minecraft.getInstance().options.screenEffectScale().get().floatValue();
        event.setPitch(event.getPitch() + fuerza * (Mth.sin(t * 2.7f) + Mth.sin(t * 4.9f) * 0.6f));
        event.setYaw(event.getYaw() + fuerza * (Mth.sin(t * 3.1f + 1) + Mth.sin(t * 5.7f) * 0.5f));
        event.setRoll(event.getRoll() + fuerza * 0.8f * Mth.sin(t * 2.2f + 2));
    }

    @SubscribeEvent
    public static void destello(RenderGuiEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideLightningFlash().get())
            return;
        float blanco = 0;
        for (RayoOrbitalEntity r : RayoOrbitalEntity.A_LA_VISTA) {
            float t = r.tickCount + event.getPartialTick().getGameTimeDeltaPartialTick(false) - AVISO;
            if (vale(r) && t >= 0 && t < 14)
                blanco = Math.max(blanco, (1 - t / 14) * (float) Mth.clamp(1.1 - lejos(r) / 90, 0, 1));
        }
        if (blanco > 0.01f)
            event.getGuiGraphics().fill(0, 0, event.getGuiGraphics().guiWidth(), event.getGuiGraphics().guiHeight(),
                    (int) (blanco * 200) << 24 | 0xE8F4FF);
    }
}
