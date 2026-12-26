package com.voltaje.espacio.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.espacio.VoltajeEspacio;
import com.voltaje.espacio.europa.BatiscafoEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** El batiscafo: los flotadores con sus motores, la bola con sus aros de acero, los focos y, lo último, el cristal. */
public class BatiscafoRenderer extends EntityRenderer<BatiscafoEntity> {

    private static final ResourceLocation AROS = VoltajeEspacio.rl("textures/entity/batiscafo_aros.png");
    private static final RenderType CRISTAL = Bola.cristal(VoltajeEspacio.rl("textures/entity/batiscafo_cristal.png"));
    /** El centro de la bola y su radio, en bloques desde el suelo. */
    private static final float CENTRO = 1.25f, RADIO = 1.14f;
    /** Las hélices: x, y, z, y si empujan hacia arriba. Van en píxeles, como en el modelo. */
    private static final float[][] HELICES = { { 20.5f, 9, -22.1f, 0 }, { -20.5f, 9, -22.1f, 0 }, { 20.5f, 9, 6, 1 }, { -20.5f, 9, 6, 1 } };
    /** Los focos de la barra de arriba y los de los flotadores. */
    private static final float[][] FOCOS = { { 6.5f, 37.7f, 13.3f }, { -6.5f, 37.7f, 13.3f }, { 20.5f, 8.7f, 23.5f }, { -20.5f, 8.7f, 23.5f } };

    public BatiscafoRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 1.3f;
    }

    @Override
    public void render(BatiscafoEntity b, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        float t = b.tickCount + pt;
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(-yaw));
        ms.translate(0, CENTRO, 0);
        ms.mulPose(Axis.XP.rotationDegrees(b.cabeceo(pt)));
        ms.mulPose(Axis.ZP.rotationDegrees(b.ladeo(pt)));
        if (b.sacude > 0)
            ms.mulPose(Axis.ZP.rotationDegrees(Mth.sin(t * 2.6f) * (b.sacude - pt) * 0.7f));
        // dentro del agua nunca está quieto del todo
        if (b.isInWater())
            ms.mulPose(Axis.ZP.rotationDegrees(Mth.sin(t * 0.05f) * 1.2f));
        Dibujo.poner(EspacioPartials.BATISCAFO, ms, buffer, luz, 8, 12, 8);
        for (float[] h : HELICES) {
            ms.pushPose();
            ms.translate(h[0] / 16, h[1] / 16 - CENTRO, h[2] / 16);
            if (h[3] > 0) {
                ms.mulPose(Axis.XP.rotationDegrees(90));
                ms.scale(0.9f, 0.9f, 0.9f);
            }
            ms.mulPose(Axis.ZP.rotationDegrees(b.helice(pt) * (h[0] > 0 ? 1 : -1)));
            Dibujo.poner(EspacioPartials.BATISCAFO_HELICE, ms, buffer, luz);
            ms.popPose();
        }
        if (b.faros())
            focos(ms, buffer);
        if (b.calor > 0) {
            // el cañón de calor: el agua hierve delante
            ms.pushPose();
            ms.translate(0, -0.2, 1.5);
            Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), 1.3f, 1, 0.45f, 0.12f, 0.5f * Math.min(1, b.calor / 6f));
            ms.popPose();
        }
        Bola.dibujar(ms.last(), buffer.getBuffer(RenderType.entityCutoutNoCull(AROS)), RADIO, 32, 16, luz, -1);
        Bola.dibujar(ms.last(), buffer.getBuffer(CRISTAL), RADIO + 0.012f, 32, 16, luz, -1);
        ms.popPose();
        super.render(b, yaw, pt, ms, buffer, luz);
    }

    /** Un resplandor en cada foco y el haz que sale de él, más largo que el del rover. */
    private static void focos(PoseStack ms, MultiBufferSource buffer) {
        VertexConsumer vc = buffer.getBuffer(Luz.BRILLO);
        for (float[] f : FOCOS) {
            boolean abajo = f[1] < 20;
            ms.pushPose();
            ms.translate(f[0] / 16, f[1] / 16 - CENTRO, f[2] / 16 + 0.05f);
            Luz.cruz(vc, ms.last().pose(), 0.3f, 0.85f, 0.97f, 1, 0.9f);
            Matrix4f m = ms.last().pose();
            // el haz: tres hojas cruzadas que se abren y se apagan poco a poco, cortadas en tramos para que no se tuerza la textura
            int tramos = 8;
            for (int hoja = 0; hoja < 3; hoja++) {
                float c = Mth.cos(hoja * 1.0472f), s = Mth.sin(hoja * 1.0472f);
                for (int i = 0; i < tramos; i++)
                    for (int k = 0; k < 4; k++) {
                        float w = (i + (k == 1 || k == 2 ? 1 : 0)) / (float) tramos, u = k < 2 ? -1 : 1, t = 0.14f + w * 2.1f, a = 0.34f * (1 - w) * (1 - w);
                        vc.addVertex(m, u * t * c, u * t * s - w * (abajo ? 0.3f : 1.3f), w * 10).setUv((u + 1) / 2, 0.5f).setColor(a * 0.75f, a * 0.95f, a, 1);
                    }
            }
            ms.popPose();
        }
    }

    @Override
    protected int getBlockLightLevel(BatiscafoEntity b, BlockPos pos) {
        return b.faros() ? Math.max(11, super.getBlockLightLevel(b, pos)) : super.getBlockLightLevel(b, pos);
    }

    @Override
    public ResourceLocation getTextureLocation(BatiscafoEntity b) {
        return AROS;
    }
}
