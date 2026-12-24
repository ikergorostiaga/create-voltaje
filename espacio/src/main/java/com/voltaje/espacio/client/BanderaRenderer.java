package com.voltaje.espacio.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.espacio.VoltajeEspacio;
import com.voltaje.espacio.bandera.BanderaBlock;
import com.voltaje.espacio.bandera.BanderaBlockEntity;
import com.voltaje.espacio.luna.Luna;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/** La tela de la bandera: en la Tierra ondea con el viento, y en la Luna se queda quieta y arrugada, colgando de su palo. */
public class BanderaRenderer implements BlockEntityRenderer<BanderaBlockEntity> {

    /** La tela, que se tiñe, y el dibujo de encima. */
    private static final ResourceLocation TELA = VoltajeEspacio.rl("textures/entity/bandera.png"), DIBUJO = VoltajeEspacio.rl("textures/entity/bandera_dibujo.png");
    private static final int TIRAS = 16;
    /** Lo ancha y lo alta que es, y dónde está su borde de arriba, en bloques. */
    private static final float ANCHO = 1.5f, ALTO = 0.85f, ARRIBA = 1.93f;

    public BanderaRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(BanderaBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int luz, int overlay) {
        boolean luna = Luna.es(be.getLevel());
        float t = be.ticks + pt;
        int c = be.color().getTextureDiffuseColor();
        ms.pushPose();
        ms.translate(0.5, 0, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(-be.getBlockState().getValue(BanderaBlock.FACING).toYRot()));
        tela(buffer.getBuffer(RenderType.entityCutoutNoCull(TELA)), ms.last(), t, luna, luz, c);
        tela(buffer.getBuffer(RenderType.entityCutoutNoCull(DIBUJO)), ms.last(), t, luna, luz, 0xFFFFFFFF);
        ms.popPose();
    }

    private static void tela(VertexConsumer vc, PoseStack.Pose pose, float t, boolean luna, int luz, int color) {
        for (int i = 0; i < TIRAS; i++) {
            float a = i / (float) TIRAS, b = (i + 1) / (float) TIRAS;
            float za = onda(a, 0, t, luna), zb = onda(b, 0, t, luna), za2 = onda(a, 1, t, luna), zb2 = onda(b, 1, t, luna);
            float nx = -(zb - za) * TIRAS / ANCHO, n = Mth.sqrt(nx * nx + 1);
            punto(vc, pose, a, 0, za, nx / n, 1 / n, t, luna, luz, color);
            punto(vc, pose, a, 1, za2, nx / n, 1 / n, t, luna, luz, color);
            punto(vc, pose, b, 1, zb2, nx / n, 1 / n, t, luna, luz, color);
            punto(vc, pose, b, 0, zb, nx / n, 1 / n, t, luna, luz, color);
        }
    }

    /** Cuánto se aparta la tela del plano a esa distancia del mástil. */
    private static float onda(float u, float v, float t, boolean luna) {
        if (luna)
            // por arriba la sujeta el palo; por abajo, arrugas que no se mueven
            return v * (0.05f * Mth.sin(u * 19) + 0.035f * Mth.sin(u * 7 + 1));
        return u * (0.17f * Mth.sin(u * 6.5f - t * 0.22f + v * 0.6f) + 0.05f * Mth.sin(u * 13 - t * 0.37f));
    }

    private static void punto(VertexConsumer vc, PoseStack.Pose pose, float u, float v, float z, float nx, float nz, float t, boolean luna, int luz, int color) {
        float cae = luna ? 0 : 0.1f * u * u;
        vc.addVertex(pose, 0.06f + u * ANCHO, ARRIBA - v * ALTO - cae, z).setColor(color).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(luz)
                .setNormal(pose, nx, 0.25f, nz);
    }

    @Override
    public AABB getRenderBoundingBox(BanderaBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(1.7, 0, 1.7).expandTowards(0, 1.6, 0);
    }
}
