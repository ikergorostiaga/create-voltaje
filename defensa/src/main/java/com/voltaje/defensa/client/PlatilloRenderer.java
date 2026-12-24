package com.voltaje.defensa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.defensa.ovni.PlatilloEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;

/** Tu platillo: casco claro, luces azules, asiento y mandos dentro de la cúpula de cristal. */
public class PlatilloRenderer extends VehiculoRenderer<PlatilloEntity> {

    public PlatilloRenderer(EntityRendererProvider.Context context) {
        super(context, 1.6f);
    }

    @Override
    public void render(PlatilloEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        float t = e.tickCount + pt, giro = Mth.lerp(pt, e.giroAntes, e.giro);
        boolean anda = !e.averiado() && e.getEnergia() > 0;
        float vivo = anda ? e.isVehicle() ? 1 : 0.55f : 0;
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(-yaw));
        ms.translate(0, 0.9, 0);
        ms.mulPose(Axis.XP.rotationDegrees(Mth.lerp(pt, e.inclinaXAntes, e.inclinaX) + (e.averiado() && e.onGround() ? 5 : 0)));
        ms.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(pt, e.inclinaZAntes, e.inclinaZ) + (e.averiado() && e.onGround() ? 6 : 0)));
        ms.translate(0, -0.9, 0);
        float rayo = Mth.lerp(pt, e.luzRayoAntes, e.luzRayo);
        ms.pushPose();
        ms.translate(0, 0.12, 0);
        Torno.tractor(ms, buffer, 0.5f, 1.5f, OvniRenderer.hastaElSuelo(e, 12), t, rayo, 0.3f, 0.8f, 1f);
        ms.popPose();

        Naves.PLATILLO.dibujar(ms, buffer, luz, OverlayTexture.NO_OVERLAY, e.averiado() ? 0.5f : 1);
        Naves.PLATILLO.brillar(ms, buffer, vivo);
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(giro));
        Naves.PLATILLO_ARO.dibujar(ms, buffer, luz, OverlayTexture.NO_OVERLAY, e.averiado() ? 0.5f : 1);
        Naves.PLATILLO_ARO.brillar(ms, buffer, vivo);
        for (int i = 0; i < 12 && vivo > 0; i++) {
            ms.pushPose();
            float a = Mth.TWO_PI * i / 12, f = vivo * (0.6f + 0.4f * Mth.sin(t * 0.4f - i * Mth.TWO_PI / 6));
            ms.translate(Mth.cos(a) * 1.74, 0.48, Mth.sin(a) * 1.74);
            Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), 0.17f + 0.08f * f, 0.25f, 0.8f, 1f, f);
            ms.popPose();
        }
        ms.popPose();

        poner(DefensaPartials.PLATILLO_CABINA, ms, buffer, luz, 8, 0, 8);
        // los dos cañones, con su fogonazo azul
        float tiro = e.edadTiro(pt);
        for (int lado = -1; lado <= 1; lado += 2) {
            ms.pushPose();
            ir(ms, 17.6 * lado, 5.6, 16);
            poner(DefensaPartials.PLATILLO_CANON, ms, buffer, luz);
            if (tiro >= 0 && tiro < 3) {
                ir(ms, 0, 0, 8);
                Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), 0.7f * (1 - tiro / 3), 0.35f, 0.75f, 1f, 1 - tiro / 3);
            }
            ms.popPose();
        }
        if (vivo > 0) {
            VertexConsumer vc = buffer.getBuffer(Luz.BRILLO);
            float late = 0.85f + 0.15f * Mth.sin(t * 0.4f);
            RayoOrbitalRenderer.suelo(vc, ms.last().pose(), 0.05f, 1.1f * late, 0, 0.2f, 0.7f, 1f, 0.8f * vivo);
            RayoOrbitalRenderer.suelo(vc, ms.last().pose(), 0.03f, 0.5f * late, 0, 0.8f, 0.95f, 1f, 0.8f * vivo);
        }
        Minecraft mc = Minecraft.getInstance();
        boolean dentro = mc.options.getCameraType().isFirstPerson() && mc.getCameraEntity() != null && e.hasPassenger(mc.getCameraEntity());
        (dentro ? Naves.PLATILLO_CUPULA_DENTRO : Naves.PLATILLO_CUPULA).cristal(ms, buffer, luz);
        ms.popPose();
        super.render(e, yaw, pt, ms, buffer, luz);
    }
}
