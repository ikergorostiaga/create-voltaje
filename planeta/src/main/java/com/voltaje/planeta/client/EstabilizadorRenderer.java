package com.voltaje.planeta.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.planeta.refugio.EstabilizadorBlockEntity;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;

/** El giróscopo: tres aros que giran cada uno en su eje, con el núcleo en medio, y la zona que protege. */
public class EstabilizadorRenderer implements BlockEntityRenderer<EstabilizadorBlockEntity> {

    public EstabilizadorRenderer(BlockEntityRendererProvider.Context c) {
    }

    @Override
    public void render(EstabilizadorBlockEntity be, float pt, PoseStack ms, MultiBufferSource b, int luz, int overlay) {
        float f = Mth.lerp(pt, be.fuerzaAntes, be.fuerza), t = (be.ticks + pt) * (be.aguanta() ? 2.6f : 1), z = Mth.lerp(pt, be.zonaAntes, be.zona);
        int l = be.getLevel() == null ? luz : LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().above());
        ms.pushPose();
        ms.translate(0.5, 0, 0.5);
        ms.pushPose();
        ms.translate(0, 1.30 + 0.03 * f * Mth.sin(t * 0.08f), 0);
        // parado, los aros descansan en el mismo plano
        ms.mulPose(Axis.YP.rotationDegrees(f * t * 2.2f % 360));
        PlanetaPartials.poner(PlanetaPartials.ARO_GRANDE, ms, b, l, 8, 8, 8);
        ms.mulPose(Axis.XP.rotationDegrees(f > 0 ? f * t * 3.4f % 360 : 0));
        PlanetaPartials.poner(PlanetaPartials.ARO_MEDIO, ms, b, l, 8, 8, 8);
        ms.mulPose(Axis.ZP.rotationDegrees(f > 0 ? f * t * 4.6f % 360 : 0));
        PlanetaPartials.poner(PlanetaPartials.ARO_CHICO, ms, b, l, 8, 8, 8);
        PlanetaPartials.poner(PlanetaPartials.NUCLEO, ms, b, f > 0.1f ? LightTexture.FULL_BRIGHT : l, 8, 8, 8);
        if (f > 0.02f) {
            float k = f * (0.75f + 0.25f * Mth.sin(t * 0.2f));
            Luz.cruz(b.getBuffer(Luz.BRILLO), ms.last().pose(), 0.55f + 0.1f * k, 0.35f, 0.85f, 1, k * 0.8f);
        }
        ms.popPose();
        if (z > 0.01f)
            zona(be, ms, b, be.ticks + pt, z);
        ms.popPose();
    }

    /** Las paredes del cilindro, y una tapa por arriba. */
    private void zona(EstabilizadorBlockEntity be, PoseStack ms, MultiBufferSource b, float t, float ver) {
        VertexConsumer v = b.getBuffer(Luz.ZONA);
        var m = ms.last().pose();
        float r = be.radio() + 0.5f, k = ver * (be.aguanta() ? 0.6f + 0.25f * Mth.sin(t * 0.4f) : 0.22f), cr = be.aguanta() ? 1 : 0.35f, cg = be.aguanta() ? 0.72f : 0.85f, cb = be.aguanta() ? 0.3f : 1;
        int n = Math.max(24, be.radio() * 2);
        float abajo = Math.max(-r, -12), arriba = Math.min(r, 20);
        for (int i = 0; i < n; i++)
            for (int j = 0; j < 4; j++) {
                float a = (i + (j > 1 ? 1 : 0)) * Mth.TWO_PI / n, y = j == 1 || j == 2 ? arriba : abajo, q = y == arriba ? 0 : 1;
                v.addVertex(m, Mth.cos(a) * r, y, Mth.sin(a) * r).setUv(a * r / 4, y / 4 - t * 0.01f).setColor(cr * k * q, cg * k * q, cb * k * q, 1f);
            }
    }

    @Override
    public boolean shouldRenderOffScreen(EstabilizadorBlockEntity be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 96;
    }
}
