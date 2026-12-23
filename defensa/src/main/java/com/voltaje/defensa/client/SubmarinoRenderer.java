package com.voltaje.defensa.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.defensa.vehiculo.SubmarinoEntity;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;

/** El submarino: la hélice gira según lo que corre y los faros alumbran hacia delante. */
public class SubmarinoRenderer extends VehiculoRenderer<SubmarinoEntity> {

    public SubmarinoRenderer(EntityRendererProvider.Context context) {
        super(context, 1.3f);
    }

    @Override
    public void render(SubmarinoEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        boolean encendido = e.isVehicle() && e.getEnergia() > 0 && !e.averiado();
        // con los faros encendidos, el propio casco también se ve un poco
        if (encendido)
            luz = LightTexture.pack(Math.max(8, LightTexture.block(luz)), LightTexture.sky(luz));
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(-yaw));
        ms.translate(0, SubmarinoEntity.EJE_Y, 0);
        ms.mulPose(Axis.XP.rotationDegrees(Mth.lerp(pt, e.cabeceoAntes, e.cabeceo)));
        ms.pushPose();
        ir(ms, 0, 0, 8);
        poner(DefensaPartials.SUBMARINO_PROA, ms, buffer, luz);
        ir(ms, 0, 0, -34);
        poner(DefensaPartials.SUBMARINO_POPA, ms, buffer, luz);
        ir(ms, 0, 0, -20);
        poner(DefensaPartials.SUBMARINO_ARO, ms, buffer, luz);
        ms.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(pt, e.heliceAntes, e.helice)));
        poner(DefensaPartials.SUBMARINO_HELICE, ms, buffer, luz);
        ms.popPose();
        ms.pushPose();
        ir(ms, 0, 14, 0);
        poner(DefensaPartials.SUBMARINO_TORRE, ms, buffer, luz, 8, 0, 8);
        ir(ms, 0, -32, 0);
        poner(DefensaPartials.SUBMARINO_PATAS, ms, buffer, luz, 8, 0, 8);
        ms.popPose();
        float pesada = e.edadPesada(pt), tiro = e.edadTiro(pt);
        ms.pushPose();
        ir(ms, 0, -12, 25);
        fogonazo(ms, buffer, tiro, 1.6f, 0.35f, 16);
        fogonazo(ms, buffer, pesada, 5, 0.8f, 0);
        ms.popPose();
        if (encendido) {
            VertexConsumer vc = buffer.getBuffer(RenderType.lightning());
            for (int lado = -1; lado <= 1; lado += 2) {
                ms.pushPose();
                ir(ms, 15 * lado, 7.4, 23.6);
                ms.mulPose(Axis.YP.rotationDegrees(-3 * lado));
                ms.mulPose(Axis.XP.rotationDegrees(5));
                foco(vc, ms.last().pose(), 0.13f, 1.5f, 11);
                ms.popPose();
            }
        }
        ms.pushPose();
        ir(ms, 0, 0, 8);
        cristal(DefensaPartials.SUBMARINO_CRISTAL, ms, buffer, luz, 8, 8, 8);
        ms.popPose();
        ms.popPose();
        super.render(e, yaw, pt, ms, buffer, luz);
    }

    /** Un cono de luz hacia +z que se va apagando: cuatro caras, por dentro y por fuera. */
    private static void foco(VertexConsumer vc, Matrix4f m, float r0, float r1, float largo) {
        float[][] esq = { { -1, -1 }, { 1, -1 }, { 1, 1 }, { -1, 1 } };
        for (int capa = 0; capa < 2; capa++) {
            float k = capa == 0 ? 1 : 0.55f, a = capa == 0 ? 0.10f : 0.16f;
            for (int i = 0; i < 4; i++) {
                float[] p = esq[i], q = esq[(i + 1) % 4];
                for (int cara = 0; cara < 2; cara++) {
                    float[] u = cara == 0 ? p : q, v = cara == 0 ? q : p;
                    vc.addVertex(m, u[0] * r0 * k, u[1] * r0 * k, 0).setColor(1f, 0.95f, 0.75f, a);
                    vc.addVertex(m, u[0] * r1 * k, u[1] * r1 * k, largo).setColor(1f, 0.95f, 0.75f, 0f);
                    vc.addVertex(m, v[0] * r1 * k, v[1] * r1 * k, largo).setColor(1f, 0.95f, 0.75f, 0f);
                    vc.addVertex(m, v[0] * r0 * k, v[1] * r0 * k, 0).setColor(1f, 0.95f, 0.75f, a);
                }
            }
        }
    }
}
