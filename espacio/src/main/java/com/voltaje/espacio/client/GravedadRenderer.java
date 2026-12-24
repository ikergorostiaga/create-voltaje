package com.voltaje.espacio.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.espacio.gravedad.GeneradorGravedadBlockEntity;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/** El generador de gravedad: un núcleo que flota dentro de tres aros que giran, y motas que suben o bajan según el modo. */
public class GravedadRenderer implements BlockEntityRenderer<GeneradorGravedadBlockEntity> {

    public GravedadRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(GeneradorGravedadBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int luz, int overlay) {
        float f = Mth.lerp(pt, be.fuerzaAntes, be.fuerza), t = be.ticks + pt;
        int c = be.modo().color;
        float r = (c >> 16 & 255) / 255f, g = (c >> 8 & 255) / 255f, b = (c & 255) / 255f;
        ms.pushPose();
        ms.translate(0.5, 9.5 / 16 + 0.02 * Mth.sin(t * 0.08f) * f, 0.5);
        for (int i = 0; i < 3; i++) {
            ms.pushPose();
            float v = t * (2.2f + i * 0.9f) * f;
            ms.mulPose(Axis.YP.rotationDegrees(i * 60 + v));
            ms.mulPose(Axis.XP.rotationDegrees(i * 50 + v * 1.3f));
            float k = 1 - i * 0.2f;
            ms.scale(k, k, k);
            Dibujo.poner(EspacioPartials.GRAVEDAD_ARO, ms, buffer, luz);
            ms.popPose();
        }
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(t * 3 * f));
        ms.mulPose(Axis.ZP.rotationDegrees(45));
        Dibujo.poner(EspacioPartials.GRAVEDAD_NUCLEO, ms, buffer, f > 0.1f ? LightTexture.FULL_BRIGHT : luz);
        ms.popPose();
        if (f > 0.01f) {
            VertexConsumer br = buffer.getBuffer(Luz.BRILLO);
            Luz.cruz(br, ms.last().pose(), 0.55f * f, r, g, b, 0.7f * f);
            if (be.enSala())
                motasDeSala(br, ms.last().pose(), be, t, r, g, b, f);
            else
                motas(br, ms.last().pose(), be, t, r, g, b, f);
        }
        ms.popPose();
    }

    private static float cae(GeneradorGravedadBlockEntity be) {
        return switch (be.modo()) {
            case NORMAL -> 0.03f;
            case LUNAR -> 0.008f;
            case CERO -> 0;
            case PESADA -> 0.09f;
        };
    }

    /** Lo mismo, pero solo por los bloques de la habitación. */
    private static void motasDeSala(VertexConsumer vc, Matrix4f m, GeneradorGravedadBlockEntity be, float t, float r, float g, float b, float f) {
        long[] celdas = be.muestra();
        float cae = cae(be);
        BlockPos o = be.getBlockPos();
        for (int i = 0; i < celdas.length; i++) {
            float ciclo = Mth.frac(i * 0.618f + t * cae);
            float y = cae == 0 ? 0.5f + 0.3f * Mth.sin(t * 0.03f + i) : 1 - ciclo;
            float tam = 0.05f + 0.03f * Mth.frac(i * 0.37f), brillo = f * (cae == 0 ? 0.7f : Mth.clamp(Math.min(ciclo, 1 - ciclo) * 6, 0, 1) * 0.8f);
            // el origen está en el núcleo, un poco por encima del centro del bloque
            mota(vc, m, BlockPos.getX(celdas[i]) - o.getX() - 0.5f + Mth.frac(i * 0.754f), BlockPos.getY(celdas[i]) - o.getY() - 9.5f / 16 + y,
                    BlockPos.getZ(celdas[i]) - o.getZ() - 0.5f + Mth.frac(i * 0.569f), tam, 1 + cae * 14, r * brillo, g * brillo, b * brillo);
        }
    }

    /** Puntitos de luz por toda la esfera: caen deprisa, despacio, o se quedan flotando. */
    private static void motas(VertexConsumer vc, Matrix4f m, GeneradorGravedadBlockEntity be, float t, float r, float g, float b, float f) {
        int n = 14 + be.radio() * 3;
        float radio = be.radio() * 0.95f, cae = cae(be);
        for (int i = 0; i < n; i++) {
            float a = i * 2.3999f, d = radio * Mth.sqrt((i + 0.5f) / n), alto = Mth.sqrt(Math.max(0, radio * radio - d * d));
            float ciclo = Mth.frac(i * 0.618f + t * cae / Math.max(1, alto));
            float y = alto * (1 - ciclo) * 0.9f + (be.modo() == GeneradorGravedadBlockEntity.Modo.CERO ? 0.4f * Mth.sin(t * 0.03f + i) : 0);
            float tam = 0.09f + 0.05f * Mth.frac(i * 0.37f), brillo = f * Mth.clamp(Math.min(ciclo, 1 - ciclo) * 8 + (cae == 0 ? 1 : 0), 0, 1) * 0.8f;
            float x = Mth.cos(a) * d, z = Mth.sin(a) * d;
            mota(vc, m, x, y, z, tam, 1 + cae * 14, r * brillo, g * brillo, b * brillo);
        }
    }

    /** Dos cuadraditos cruzados, más altos cuanto más deprisa cae. */
    private static void mota(VertexConsumer vc, Matrix4f m, float x, float y, float z, float tam, float alto, float r, float g, float b) {
        for (int eje = 0; eje < 2; eje++)
            for (int k = 0; k < 4; k++) {
                float u = k == 0 || k == 1 ? -1 : 1, v = k == 0 || k == 3 ? -1 : 1;
                vc.addVertex(m, x + (eje == 0 ? u * tam : 0), y + v * tam * alto, z + (eje == 1 ? u * tam : 0)).setUv((u + 1) / 2, (v + 1) / 2).setColor(r, g, b, 1);
            }
    }

    @Override
    public boolean shouldRenderOffScreen(GeneradorGravedadBlockEntity be) {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(GeneradorGravedadBlockEntity be) {
        AABB yo = new AABB(be.getBlockPos());
        return !be.enSala() ? yo.inflate(be.radio() + 1) : be.caja() == null ? yo : yo.minmax(be.caja());
    }
}
