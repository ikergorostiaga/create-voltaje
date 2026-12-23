package com.voltaje.defensa.client;

import com.voltaje.defensa.VoltajeDefensa;
import com.voltaje.defensa.silo.ExplosionMisilEntity;
import com.voltaje.defensa.silo.TipoMisil;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** Lo que se nota cuando cae un misil del silo: el fogonazo, que ilumina todo, y el temblor cuando llega la onda. */
@EventBusSubscriber(modid = VoltajeDefensa.MOD_ID, value = Dist.CLIENT)
public class NuclearCliente {

    private static boolean vale(ExplosionMisilEntity x) {
        return !x.isRemoved() && x.level() == Minecraft.getInstance().level;
    }

    private static double lejos(ExplosionMisilEntity x) {
        return x.position().distanceTo(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition());
    }

    @SubscribeEvent
    public static void cadaTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.options.hideLightningFlash().get())
            return;
        for (ExplosionMisilEntity x : ExplosionMisilEntity.A_LA_VISTA)
            if (vale(x) && x.tickCount < (x.getTipo() == TipoMisil.NUCLEAR ? 60 : 5) && lejos(x) < 300)
                mc.level.setSkyFlashTime(3);
    }

    @SubscribeEvent
    public static void temblor(ViewportEvent.ComputeCameraAngles event) {
        float fuerza = 0, t = 0;
        for (ExplosionMisilEntity x : ExplosionMisilEntity.A_LA_VISTA) {
            if (!vale(x))
                continue;
            t = x.tickCount + (float) event.getPartialTick();
            double d = lejos(x);
            boolean nuclear = x.getTipo() == TipoMisil.NUCLEAR;
            // la onda tarda en llegar
            float pasa = t - (float) (d / (nuclear ? ExplosionMisilEntity.ONDA * 2 : 6)), dura = nuclear ? 90 : 18;
            if (pasa < 0 || pasa > dura)
                continue;
            float f = (nuclear ? 2.4f : 1.1f) * (1 - pasa / dura) * (1 - pasa / dura);
            fuerza = Math.max(fuerza, f * (float) Mth.clamp(1.15 - d / (nuclear ? 260 : 70), 0, 1));
        }
        if (fuerza <= 0.001f)
            return;
        fuerza *= Minecraft.getInstance().options.screenEffectScale().get().floatValue();
        event.setPitch(event.getPitch() + fuerza * (Mth.sin(t * 2.3f) + Mth.sin(t * 4.1f) * 0.6f));
        event.setYaw(event.getYaw() + fuerza * (Mth.sin(t * 2.9f + 1) + Mth.sin(t * 5.1f) * 0.5f));
        event.setRoll(event.getRoll() + fuerza * 0.8f * Mth.sin(t * 1.9f + 2));
    }

    @SubscribeEvent
    public static void destello(RenderGuiEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideLightningFlash().get())
            return;
        float blanco = 0;
        for (ExplosionMisilEntity x : ExplosionMisilEntity.A_LA_VISTA) {
            if (!vale(x) || x.getTipo() != TipoMisil.NUCLEAR)
                continue;
            float t = x.tickCount + event.getPartialTick().getGameTimeDeltaPartialTick(false);
            if (t < 30)
                blanco = Math.max(blanco, (1 - t / 30) * (float) Mth.clamp(1.15 - lejos(x) / 220, 0, 1));
        }
        if (blanco > 0.01f)
            event.getGuiGraphics().fill(0, 0, event.getGuiGraphics().guiWidth(), event.getGuiGraphics().guiHeight(), (int) (blanco * 235) << 24 | 0xFFF6E4);
    }
}
