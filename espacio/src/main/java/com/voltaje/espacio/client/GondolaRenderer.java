package com.voltaje.espacio.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.espacio.VoltajeEspacio;
import com.voltaje.espacio.venus.GondolaEntity;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** La góndola: la cabina colgando de su cable, que sube hasta la polea del cabrestante aunque esté a doscientos bloques. */
public class GondolaRenderer extends EntityRenderer<GondolaEntity> {

    private static final ResourceLocation CABLE = VoltajeEspacio.rl("textures/entity/cable_gondola.png");
    /** Donde se engancha el cable. */
    static final double GANCHO = 3.05;
    /** La cabina no cabe en un modelo: está hecha a menos tamaño. */
    private static final float ESCALA = 1.25f;

    public GondolaRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 1.2f;
    }

    @Override
    public void render(GondolaEntity g, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        float arriba = (float) (g.polea() - Mth.lerp(pt, g.yOld, g.getY()));
        ms.pushPose();
        // se mece colgada de la polea, no de su techo
        float m = Mth.lerp(pt, g.meceoAntes, g.meceo) / Math.max(1, arriba * 0.12f);
        ms.translate(0, arriba, 0);
        ms.mulPose(Axis.XP.rotationDegrees(m));
        ms.mulPose(Axis.ZP.rotationDegrees(m * 0.6f));
        ms.translate(0, -arriba, 0);
        cable(ms, buffer, (float) GANCHO, arriba, g);
        ms.mulPose(Axis.YP.rotationDegrees(-yaw));
        ms.pushPose();
        ms.scale(ESCALA, ESCALA, ESCALA);
        Dibujo.poner(EspacioPartials.GONDOLA, ms, buffer, luz, 8, -8, 8);
        ms.popPose();
        ms.pushPose();
        ms.translate(0, 2.52, 0);
        Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), 0.75f, 1, 0.78f, 0.4f, 0.45f);
        ms.popPose();
        ms.scale(ESCALA, ESCALA, ESCALA);
        Dibujo.cristal(EspacioPartials.GONDOLA_CRISTAL, ms, buffer, luz, 8, -8, 8);
        ms.popPose();
        super.render(g, yaw, pt, ms, buffer, luz);
    }

    private static void cable(PoseStack ms, MultiBufferSource buffer, float de, float a, GondolaEntity g) {
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(CABLE));
        PoseStack.Pose pose = ms.last();
        Matrix4f m = pose.pose();
        int tramos = Math.max(1, Mth.ceil((a - de) / 8));
        for (int i = 0; i < tramos; i++) {
            float y0 = Mth.lerp(i / (float) tramos, de, a), y1 = Mth.lerp((i + 1) / (float) tramos, de, a);
            int l0 = LevelRenderer.getLightColor(g.level(), BlockPos.containing(g.getX(), g.getY() + y0, g.getZ())), l1 = LevelRenderer.getLightColor(g.level(), BlockPos.containing(g.getX(), g.getY() + y1, g.getZ()));
            for (int lado = 0; lado < 2; lado++) {
                float x = lado == 0 ? 0.055f : 0, z = lado == 0 ? 0 : 0.055f;
                float[][] p = { { -x, y0, -z, 0 }, { x, y0, z, 1 }, { x, y1, z, 1 }, { -x, y1, -z, 0 } };
                for (float[] q : p)
                    vc.addVertex(m, q[0], q[1], q[2]).setColor(255, 255, 255, 255).setUv(q[3], q[1] * 2 % 1024).setOverlay(OverlayTexture.NO_OVERLAY).setLight(q[1] == y0 ? l0 : l1).setNormal(pose, 0, 1, 0);
            }
        }
    }

    @Override
    public ResourceLocation getTextureLocation(GondolaEntity g) {
        return CABLE;
    }
}
