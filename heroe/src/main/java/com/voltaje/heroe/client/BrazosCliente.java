package com.voltaje.heroe.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.heroe.VoltajeHeroe;
import com.voltaje.heroe.traje.Modelo;
import com.voltaje.heroe.traje.Pieza;
import com.voltaje.heroe.traje.Puesto;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderArmEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;

/** Los brazos del traje en primera persona: en reposo, el de siempre pero de metal; al disparar, estirado con la palma encendida. */
@EventBusSubscriber(modid = VoltajeHeroe.MOD_ID, value = Dist.CLIENT)
public final class BrazosCliente {

    private static final Pieza[] DERECHO = { Pieza.HOMBRO_D, Pieza.ANTEBRAZO_D, Pieza.GUANTE_D }, IZQUIERDO = { Pieza.HOMBRO_I, Pieza.ANTEBRAZO_I, Pieza.GUANTE_I };

    private BrazosCliente() {
    }

    private static void piezas(PoseStack ms, MultiBufferSource b, int luz, TrajeDibujo.Vista v, boolean derecha) {
        for (Pieza p : derecha ? DERECHO : IZQUIERDO)
            // con el brazo estirado, la hombrera taparía la vista
            if (p != Pieza.HOMBRO_D && p != Pieza.HOMBRO_I)
                TrajeDibujo.pieza(ms, b.getBuffer(RenderType.entityCutoutNoCull(TrajeDibujo.textura(v.modelo))), luz, OverlayTexture.NO_OVERLAY, v, p);
    }

    /** El brazo en reposo, también cuando sujeta un mapa. */
    @SubscribeEvent
    public static void reposo(RenderArmEvent event) {
        Puesto x = Puesto.listo(event.getPlayer());
        if (x == null)
            return;
        event.setCanceled(true);
        boolean der = event.getArm() == HumanoidArm.RIGHT;
        PoseStack ms = event.getPoseStack();
        ms.pushPose();
        ms.translate(der ? -5 / 16f : 5 / 16f, 2 / 16f, 0);
        ms.mulPose(Axis.ZP.rotation(der ? 0.05f : -0.05f));
        piezas(ms, event.getMultiBufferSource(), event.getPackedLight(), TrajeDibujo.Vista.de(x.traje()), der);
        ms.popPose();
    }

    @SubscribeEvent
    public static void mano(RenderHandEvent event) {
        LocalPlayer p = Minecraft.getInstance().player;
        Puesto x = Puesto.listo(p);
        if (x == null || !p.getMainHandItem().isEmpty())
            return;
        float pt = event.getPartialTick(), k = Mth.lerp(pt, x.brazoAntes, x.brazo);
        boolean der = (event.getHand() == InteractionHand.MAIN_HAND) == (p.getMainArm() == HumanoidArm.RIGHT), esta = der != x.izquierda, los2 = TrajeCliente.sujeta(p);
        if (los2)
            k = 1;
        else if (!esta)
            k = 0;
        if (k <= 0.01f)
            return;
        if (event.getHand() == InteractionHand.OFF_HAND && !event.getItemStack().isEmpty())
            return;
        event.setCanceled(true);
        TrajeDibujo.Vista v = TrajeDibujo.Vista.de(x.traje());
        v.tiempo = p.tickCount + pt;
        PoseStack ms = event.getPoseStack();
        float f = der ? 1 : -1, c = TrajeCliente.carga(pt), atras = x.apunta > 0 && c == 0 && !los2 ? Mth.clamp((x.apunta - pt - 4) / 5f, 0, 1) : 0;
        ms.pushPose();
        // el hombro, un poco por debajo del ojo; al disparar, el brazo retrocede
        ms.translate(f * 0.36, -0.36 - (1 - k) * 0.7, -0.12 + atras * 0.16);
        if (c > 0.9f)
            ms.translate((p.getRandom().nextFloat() - 0.5f) * 0.008, (p.getRandom().nextFloat() - 0.5f) * 0.008, 0);
        ms.scale(-1, -1, 1);
        ms.mulPose(Axis.YP.rotation(-f * 0.1f));
        ms.mulPose(Axis.XP.rotation(los2 ? -2.3f : -Mth.HALF_PI - 0.12f));
        piezas(ms, event.getMultiBufferSource(), event.getPackedLight(), v, der);
        // la palma
        float r = (v.luz >> 16 & 255) / 255f, g = (v.luz >> 8 & 255) / 255f, b = (v.luz & 255) / 255f;
        if (!los2 && v.modelo != Modelo.CHATARRA) {
            ms.translate(-f * 0.07, 0.74, 0);
            Matrix4f m = ms.last().pose();
            float t = 0.1f + 0.24f * c + 0.3f * atras;
            LuzHeroe.cruz(event.getMultiBufferSource().getBuffer(LuzHeroe.BRILLO), m, t * (0.92f + 0.08f * Mth.sin(v.tiempo * 2.5f)), r, g, b, k * (0.6f + 0.4f * Math.max(c, atras)));
            LuzHeroe.cruz(event.getMultiBufferSource().getBuffer(LuzHeroe.BRILLO), m, t * 0.45f, 1, 1, 1, k * Math.max(c, atras));
        }
        ms.popPose();
    }
}
