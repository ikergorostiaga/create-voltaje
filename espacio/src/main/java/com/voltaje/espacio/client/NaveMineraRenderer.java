package com.voltaje.espacio.client;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.espacio.VoltajeEspacio;
import com.voltaje.espacio.asteroides.NaveMineraEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** La nave minera: el casco, los motores que se inclinan al girar, los láseres que apuntan a donde mira el piloto y sus rayos. */
public class NaveMineraRenderer extends EntityRenderer<NaveMineraEntity> {

    /** Por dónde se inclina, en bloques desde el suelo. */
    private static final float CENTRO = 0.95f;
    /** Los motores y los láseres, en píxeles desde el centro del suelo (los mismos que en arte_espacio7.py). */
    private static final float[] MOTOR = { 13.4f, 12, -27 }, LASER = { 16, 9.4f, 11 };

    public NaveMineraRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 1.5f;
    }

    @Override
    public void render(NaveMineraEntity n, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        float t = n.tickCount + pt, pitch = Mth.lerp(pt, n.xRotO, n.getXRot());
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(-yaw));
        ms.translate(0, CENTRO, 0);
        ms.mulPose(Axis.XP.rotationDegrees(pitch));
        ms.mulPose(Axis.ZP.rotationDegrees(n.ladeo(pt)));
        if (n.sacude > 0)
            ms.mulPose(Axis.ZP.rotationDegrees(Mth.sin(t * 2.6f) * (n.sacude - pt) * 0.7f));
        Dibujo.poner(EspacioPartials.NAVE_MINERA, ms, buffer, luz, 8, -8 + CENTRO * 16, 8);
        float empuje = n.empuje(pt);
        for (int lado = -1; lado <= 1; lado += 2) {
            ms.pushPose();
            ms.translate(lado * MOTOR[0] / 16, MOTOR[1] / 16 - CENTRO, MOTOR[2] / 16);
            ms.mulPose(Axis.YP.rotationDegrees(-n.ladeo(pt) * 0.7f));
            Dibujo.poner(EspacioPartials.NAVE_MINERA_MOTOR, ms, buffer, luz);
            if (empuje > 0.02f) {
                // la llama sale hacia atrás: la de Luz va hacia abajo, así que se tumba
                ms.translate(0, 0, -0.52);
                ms.mulPose(Axis.XP.rotationDegrees(90));
                Luz.llama(buffer.getBuffer(Luz.LLAMA), ms.last().pose(), 0.32f, 0.5f + 1.5f * empuje, t, 0.35f, 0.75f, 1, 0.9f * Math.min(1, empuje + 0.2f));
                Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), 0.4f + 0.25f * empuje, 0.4f, 0.8f, 1, 0.6f * Math.min(1, empuje));
            }
            ms.popPose();
        }
        // los láseres: apuntan a lo que mira el piloto, vengan de donde vengan
        LivingEntity piloto = n.getControllingPassenger();
        Vec3 blanco = null;
        if (piloto != null) {
            HitResult h = n.apunta(piloto, pt);
            blanco = h.getLocation();
        }
        Matrix4f aqui = new Matrix4f().rotateY(-yaw * Mth.DEG_TO_RAD).translate(0, CENTRO, 0).rotateX(pitch * Mth.DEG_TO_RAD).rotateZ(n.ladeo(pt) * Mth.DEG_TO_RAD), vuelta = new Matrix4f(aqui).invert();
        for (int lado = -1; lado <= 1; lado += 2) {
            Vector3f boca = new Vector3f(lado * LASER[0] / 16, LASER[1] / 16 - CENTRO, LASER[2] / 16), d = new Vector3f(0, 0, 1);
            float largo = 0;
            if (blanco != null) {
                Vec3 r = blanco.subtract(n.getPosition(pt));
                d = vuelta.transformPosition(new Vector3f((float) r.x, (float) r.y, (float) r.z)).sub(boca);
                largo = d.length();
                d.normalize();
                // no giran tanto como para apuntar hacia atrás
                if (d.z < 0.35f)
                    d.set(d.x, d.y, 0.35f).normalize();
            }
            ms.pushPose();
            ms.translate(boca.x, boca.y, boca.z);
            ms.mulPose(Axis.YP.rotation((float) Math.atan2(d.x, d.z)));
            ms.mulPose(Axis.XP.rotation((float) -Math.asin(Mth.clamp(d.y, -1, 1))));
            Dibujo.poner(EspacioPartials.NAVE_MINERA_LASER, ms, buffer, luz);
            if (n.tira() && largo > 1)
                rayo(ms, buffer, 1, largo, t + lado * 3);
            ms.popPose();
        }
        if (n.faros())
            focos(ms, buffer);
        Dibujo.cristal(EspacioPartials.NAVE_MINERA_CRISTAL, ms, buffer, luz, 8, -8 + CENTRO * 16, 8);
        ms.popPose();
        super.render(n, yaw, pt, ms, buffer, luz);
    }

    /** Un rayo hacia delante: un hilo blanco dentro de una funda roja que tiembla, y un fogonazo en cada punta. */
    private static void rayo(PoseStack ms, MultiBufferSource buffer, float z0, float z1, float t) {
        VertexConsumer vc = buffer.getBuffer(Luz.BRILLO);
        Matrix4f m = ms.last().pose();
        float late = 0.85f + 0.15f * Mth.sin(t * 2.7f);
        for (float[] c : new float[][] { { 0.30f * late, 1, 0.16f, 0.06f, 0.55f }, { 0.14f, 1, 0.45f, 0.25f, 0.9f }, { 0.05f, 1, 0.95f, 0.85f, 1 } })
            for (int hoja = 0; hoja < 2; hoja++)
                for (int k = 0; k < 4; k++) {
                    float u = k < 2 ? -1 : 1, z = k == 1 || k == 2 ? z1 : z0;
                    vc.addVertex(m, hoja == 0 ? u * c[0] : 0, hoja == 0 ? 0 : u * c[0], z).setUv((u + 1) / 2, 0.5f).setColor(c[1] * c[4], c[2] * c[4], c[3] * c[4], 1);
                }
        ms.pushPose();
        ms.translate(0, 0, z0);
        Luz.cruz(vc, ms.last().pose(), 0.35f, 1, 0.4f, 0.2f, 0.9f);
        ms.translate(0, 0, z1 - z0 - 0.05f);
        Luz.cruz(vc, ms.last().pose(), 0.7f + 0.25f * Mth.sin(t * 3.1f), 1, 0.5f, 0.2f, 1);
        ms.popPose();
    }

    private static void focos(PoseStack ms, MultiBufferSource buffer) {
        VertexConsumer vc = buffer.getBuffer(Luz.BRILLO);
        for (int lado = -1; lado <= 1; lado += 2) {
            ms.pushPose();
            ms.translate(lado * 7 / 16f, 14.8f / 16 - CENTRO, 17.8f / 16);
            Luz.cruz(vc, ms.last().pose(), 0.32f, 1, 0.95f, 0.8f, 0.9f);
            Matrix4f m = ms.last().pose();
            for (int hoja = 0; hoja < 3; hoja++) {
                float c = Mth.cos(hoja * 1.0472f), s = Mth.sin(hoja * 1.0472f);
                for (int i = 0; i < 6; i++)
                    for (int k = 0; k < 4; k++) {
                        float w = (i + (k == 1 || k == 2 ? 1 : 0)) / 6f, u = k < 2 ? -1 : 1, a = 0.16f * (1 - w) * (1 - w), r = 0.12f + w * 1.5f;
                        vc.addVertex(m, u * r * c, u * r * s, w * 8).setUv((u + 1) / 2, 0.5f).setColor(a, a * 0.95f, a * 0.8f, 1);
                    }
            }
            ms.popPose();
        }
    }

    @Override
    protected int getBlockLightLevel(NaveMineraEntity n, BlockPos pos) {
        return n.faros() ? Math.max(10, super.getBlockLightLevel(n, pos)) : super.getBlockLightLevel(n, pos);
    }

    @Override
    public ResourceLocation getTextureLocation(NaveMineraEntity n) {
        return VoltajeEspacio.rl("textures/luz/brillo.png");
    }
}
