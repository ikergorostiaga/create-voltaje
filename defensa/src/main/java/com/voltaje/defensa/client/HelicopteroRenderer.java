package com.voltaje.defensa.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.defensa.vehiculo.HelicopteroEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

/** El helicóptero: se inclina hacia donde va, los rotores giran según su potencia y la ametralladora mira donde el piloto. */
public class HelicopteroRenderer extends VehiculoRenderer<HelicopteroEntity> {

    public HelicopteroRenderer(EntityRendererProvider.Context context) {
        super(context, 1.8f);
    }

    @Override
    public void render(HelicopteroEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(-yaw));
        // se inclina alrededor de los asientos: así los que van dentro no se salen de la cabina
        ms.translate(0, 1.1, 0);
        ms.mulPose(Axis.XP.rotationDegrees(Mth.lerp(pt, e.cabeceoAntes, e.cabeceo) + (e.averiado() && e.onGround() ? 4 : 0)));
        ms.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(pt, e.alabeoAntes, e.alabeo) + (e.averiado() && e.onGround() ? 7 : 0)));
        ms.translate(0, -1.1, 0);
        poner(DefensaPartials.HELICOPTERO_CABINA, ms, buffer, luz, 8, -4, 0);

        float potencia = Mth.lerp(pt, e.potenciaAntes, e.potencia), giro = Mth.lerp(pt, e.rotorAntes, e.rotor);
        ms.pushPose();
        ir(ms, 0, 33, 0);
        poner(DefensaPartials.HELICOPTERO_TECHO, ms, buffer, luz, 8, 0, 8);
        ms.popPose();

        ms.pushPose();
        ir(ms, 0, 25, -16);
        poner(DefensaPartials.HELICOPTERO_COLA, ms, buffer, luz, 8, 8, 32);
        ir(ms, 3.6, 11.8, -46.6);
        disco(ms, buffer, 0.62f, potencia, true);
        ms.mulPose(Axis.XP.rotationDegrees(giro * 1.7f));
        poner(DefensaPartials.HELICOPTERO_ROTOR_COLA, ms, buffer, luz);
        ms.popPose();

        // la ametralladora, con el morro de la cabina
        float sube = 8, gira = 0;
        if (e.getControllingPassenger() instanceof LivingEntity p) {
            sube = Mth.clamp(p.getViewXRot(pt) - Mth.lerp(pt, e.cabeceoAntes, e.cabeceo), -12, 70);
            gira = Mth.clamp(Mth.wrapDegrees(p.getViewYRot(pt) - yaw), -70, 70);
        }
        ms.pushPose();
        ir(ms, 0, 8, 22);
        ms.mulPose(Axis.YP.rotationDegrees(-gira));
        ms.mulPose(Axis.XP.rotationDegrees(sube));
        poner(DefensaPartials.HELICOPTERO_AMETRALLADORA, ms, buffer, luz, 8, 11, 8);
        ir(ms, 0, -5, 16);
        fogonazo(ms, buffer, e.edadTiro(pt), 1.6f, 0.5f, 30);
        ms.popPose();
        float pesada = e.edadPesada(pt);
        if (pesada < 5)
            for (int lado = -1; lado <= 1; lado += 2) {
                ms.pushPose();
                ir(ms, 19.4 * lado, 5.2, 9);
                fogonazo(ms, buffer, pesada, 5, 0.9f, 0);
                ms.popPose();
            }

        ms.pushPose();
        ir(ms, 0, 47, 0);
        disco(ms, buffer, 3.05f, potencia, false);
        ms.mulPose(Axis.YP.rotationDegrees(giro));
        poner(DefensaPartials.HELICOPTERO_ROTOR, ms, buffer, luz);
        for (int i = 0; i < 4; i++) {
            ms.pushPose();
            ms.mulPose(Axis.YP.rotationDegrees(90 * i));
            // paradas, las palas cuelgan un poco; al girar se levantan
            ms.mulPose(Axis.XP.rotationDegrees(3.5f - 6 * potencia));
            poner(DefensaPartials.HELICOPTERO_PALA, ms, buffer, luz, 8, 8, -16);
            ms.popPose();
        }
        ms.popPose();
        cristal(DefensaPartials.HELICOPTERO_CRISTAL, ms, buffer, luz, 8, -4, 0);
        ms.popPose();
        super.render(e, yaw, pt, ms, buffer, luz);
    }

    /** El disco borroso de las palas cuando giran deprisa. */
    private static void disco(PoseStack ms, MultiBufferSource buffer, float r, float potencia, boolean cola) {
        if (potencia < 0.4f)
            return;
        VertexConsumer vc = buffer.getBuffer(Luz.DISCO);
        Matrix4f m = ms.last().pose();
        float a = (potencia - 0.4f) / 0.6f;
        for (int k = 0; k < 4; k++) {
            float u = k == 0 || k == 1 ? -1 : 1, v = k == 0 || k == 3 ? -1 : 1;
            vc.addVertex(m, cola ? 0 : u * r, cola ? u * r : 0.02f, v * r).setUv((u + 1) / 2, (v + 1) / 2).setColor(1f, 1f, 1f, a);
        }
    }
}
