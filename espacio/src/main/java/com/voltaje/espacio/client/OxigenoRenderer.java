package com.voltaje.espacio.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.espacio.oxigeno.GeneradorOxigenoBlockEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/** El generador de oxígeno: el ventilador de arriba, que gira, y la burbuja de aire, que se hincha al encenderlo. */
public class OxigenoRenderer implements BlockEntityRenderer<GeneradorOxigenoBlockEntity> {

    public OxigenoRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(GeneradorOxigenoBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int luz, int overlay) {
        float f = Mth.lerp(pt, be.fuerzaAntes, be.fuerza), t = be.ticks + pt;
        int arriba = be.getLevel() == null ? luz : net.minecraft.client.renderer.LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().above());
        ms.pushPose();
        ms.translate(0.5, 14.6 / 16, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(t * 24 * f % 360));
        Dibujo.poner(EspacioPartials.OXIGENO_HELICE, ms, buffer, arriba);
        ms.popPose();
        if (f <= 0.01f || !be.visible())
            return;
        // la burbuja: casi invisible en medio y más clara por los bordes de arriba y por la franja que la recorre
        float k = 1 - (1 - f) * (1 - f), r = (be.radio() + 0.5f) * k;
        ms.pushPose();
        ms.translate(0.5, 0.5, 0.5);
        burbuja(buffer.getBuffer(Luz.BURBUJA), ms.last().pose(), r, t, 0.35f, 0.75f, 1, 0.34f * f);
        ms.popPose();
    }

    /** Una esfera de luz con textura, que da vueltas despacio. */
    static void burbuja(VertexConsumer vc, Matrix4f m, float r, float t, float cr, float cg, float cb, float a) {
        int gajos = 40, franjas = 22;
        float gira = t * 0.0011f, rep = Math.max(4, Math.round(r * 0.8f));
        float barrido = t * 0.012f % 1.6f - 0.3f;
        for (int j = 0; j < franjas; j++) {
            float v0 = j / (float) franjas, v1 = (j + 1) / (float) franjas;
            float b0 = (0.5f - v0) * Mth.PI, b1 = (0.5f - v1) * Mth.PI;
            float y0 = Mth.sin(b0), y1 = Mth.sin(b1), c0 = Mth.cos(b0), c1 = Mth.cos(b1);
            float l0 = a * (0.55f + 0.9f * franja(y0, barrido)), l1 = a * (0.55f + 0.9f * franja(y1, barrido));
            for (int i = 0; i < gajos; i++) {
                float a0 = i * Mth.TWO_PI / gajos, a1 = (i + 1) * Mth.TWO_PI / gajos;
                float u0 = (i / (float) gajos + gira) * rep * 2, u1 = ((i + 1) / (float) gajos + gira) * rep * 2;
                vc.addVertex(m, Mth.cos(a0) * c0 * r, y0 * r, Mth.sin(a0) * c0 * r).setUv(u0, v0 * rep).setColor(cr * l0, cg * l0, cb * l0, 1);
                vc.addVertex(m, Mth.cos(a0) * c1 * r, y1 * r, Mth.sin(a0) * c1 * r).setUv(u0, v1 * rep).setColor(cr * l1, cg * l1, cb * l1, 1);
                vc.addVertex(m, Mth.cos(a1) * c1 * r, y1 * r, Mth.sin(a1) * c1 * r).setUv(u1, v1 * rep).setColor(cr * l1, cg * l1, cb * l1, 1);
                vc.addVertex(m, Mth.cos(a1) * c0 * r, y0 * r, Mth.sin(a1) * c0 * r).setUv(u1, v0 * rep).setColor(cr * l0, cg * l0, cb * l0, 1);
            }
        }
    }

    /** Una banda más brillante que sube por la esfera. */
    private static float franja(float y, float donde) {
        float d = (y - donde) / 0.13f;
        return (float) Math.exp(-d * d);
    }

    @Override
    public boolean shouldRenderOffScreen(GeneradorOxigenoBlockEntity be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 160;
    }

    @Override
    public AABB getRenderBoundingBox(GeneradorOxigenoBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(be.radio() + 1);
    }
}
