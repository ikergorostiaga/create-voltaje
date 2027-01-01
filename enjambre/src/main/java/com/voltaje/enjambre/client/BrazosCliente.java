package com.voltaje.enjambre.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.enjambre.VoltajeEnjambre;
import com.voltaje.enjambre.llegada.CapsulaEntity;
import com.voltaje.enjambre.ser.Cuerpo;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderArmEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;

/** Los brazos de nanites en primera persona: en reposo, el de siempre; al absorber o lanzar el tentáculo, estirado; y el martillazo. */
@EventBusSubscriber(modid = VoltajeEnjambre.MOD_ID, value = Dist.CLIENT)
public final class BrazosCliente {

    private BrazosCliente() {
    }

    private static void brazo(PoseStack ms, MultiBufferSource b, int luz, CuerpoDibujo.Vista v, boolean derecho) {
        CuerpoDibujo.miembro(ms, b, luz, OverlayTexture.NO_OVERLAY, derecho ? CuerpoDibujo.Miembro.BRAZO_D : CuerpoDibujo.Miembro.BRAZO_I, v);
    }

    /** El brazo en reposo, y también cuando sujeta un mapa o da un puñetazo. */
    @SubscribeEvent
    public static void reposo(RenderArmEvent event) {
        Cuerpo c = Cuerpo.alien(event.getPlayer());
        if (c == null)
            return;
        event.setCanceled(true);
        if (c.nucleo > 0 || c.charco > 0.05f)
            return;
        boolean der = event.getArm() == HumanoidArm.RIGHT;
        float pt = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
        PoseStack ms = event.getPoseStack();
        ms.pushPose();
        ms.translate(der ? -5 / 16f : 5 / 16f, 2 / 16f, 0);
        ms.mulPose(Axis.ZP.rotation(der ? 0.05f : -0.05f));
        brazo(ms, event.getMultiBufferSource(), event.getPackedLight(), CuerpoDibujo.Vista.de(c, event.getPlayer(), pt), der);
        ms.popPose();
    }

    @SubscribeEvent
    public static void mano(RenderHandEvent event) {
        LocalPlayer p = Minecraft.getInstance().player;
        if (p != null && p.getVehicle() instanceof CapsulaEntity) {
            event.setCanceled(true);
            return;
        }
        Cuerpo c = Cuerpo.alien(p);
        if (c == null)
            return;
        if (c.nucleo > 0 || c.charco > 0.05f) {
            event.setCanceled(true);
            return;
        }
        float pt = event.getPartialTick(), tira = Math.max(Mth.lerp(pt, c.brazoAntes, c.brazo), Mth.lerp(pt, c.tiraAntes, c.tira));
        boolean der = (event.getHand() == InteractionHand.MAIN_HAND) == (p.getMainArm() == HumanoidArm.RIGHT);
        if (!der || tira < 0.02f && c.golpe <= 0)
            return;
        // comiéndose lo que lleva en la mano, se ve la mano con ello
        if (!event.getItemStack().isEmpty() && c.golpe <= 0)
            return;
        event.setCanceled(true);
        CuerpoDibujo.Vista v = CuerpoDibujo.Vista.de(c, p, pt);
        PoseStack ms = event.getPoseStack();
        ms.pushPose();
        float tiembla = Math.max(v.come, v.tira) * 0.006f;
        ms.translate(Mth.sin(v.tiempo * 2.3f) * tiembla, Mth.cos(v.tiempo * 2.9f) * tiembla, 0);
        if (c.golpe > 0) {
            float g = c.golpe + pt, sube = Mth.clamp(g / 9, 0, 1), baja = Mth.clamp((g - 9) / (Cuerpo.PEGA - 9), 0, 1), fin = Mth.clamp((Cuerpo.GOLPE - g) / 7, 0, 1);
            sube = sube * sube * (3 - 2 * sube);
            ms.translate(0.34, -0.5 - 0.7 * (1 - Math.min(sube, fin)), -0.35);
            ms.scale(-1, -1, 1);
            ms.mulPose(Axis.XP.rotation(Mth.lerp(baja * baja, -2.55f * sube - 0.4f, -1.05f)));
        } else {
            ms.translate(0.38, -0.38 - (1 - tira) * 0.7, -0.14);
            ms.scale(-1, -1, 1);
            ms.mulPose(Axis.YP.rotation(-0.12f));
            ms.mulPose(Axis.XP.rotation(-Mth.HALF_PI - 0.1f));
        }
        brazo(ms, event.getMultiBufferSource(), event.getPackedLight(), v, true);
        ms.translate(-0.06, 0.72, 0);
        float r = (v.color >> 16 & 255) / 255f, g = (v.color >> 8 & 255) / 255f, z = (v.color & 255) / 255f;
        if (c.golpe <= 0)
            LuzEnjambre.cruz(event.getMultiBufferSource().getBuffer(LuzEnjambre.BRILLO), ms.last().pose(), 0.28f * tira * (0.9f + 0.1f * Mth.sin(v.tiempo)), r, g, z, 0.7f * tira);
        ms.popPose();
    }
}
