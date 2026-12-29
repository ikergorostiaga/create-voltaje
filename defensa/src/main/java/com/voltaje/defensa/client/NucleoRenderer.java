package com.voltaje.defensa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.defensa.nucleo.NucleoBlockEntity;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** El cristal que flota encima del núcleo: azul tranquilo, rojo y rápido durante una oleada (o si le queda poca vida). */
public class NucleoRenderer implements BlockEntityRenderer<NucleoBlockEntity> {

    public NucleoRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(NucleoBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        float t = be.tiempo(pt);
        boolean guerra = be.enCurso();
        boolean rojo = guerra || be.getVida() < be.vidaMax() / 4;
        float vel = guerra ? 6 : 1.5f;
        float sube = Mth.sin(t * 0.08f) * 0.05f;

        ms.pushPose();
        ms.translate(0.5, 0.35 + sube, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(t * vel % 360));
        ms.translate(-0.5, 0, -0.5);
        Dibujo.modelo(rojo ? DefensaPartials.CRISTAL_ROJO : DefensaPartials.CRISTAL, ms, buffer, LightTexture.FULL_BRIGHT);
        ms.popPose();

        ms.pushPose();
        ms.translate(0.5, 0.42 - sube, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(-t * vel * 0.7f % 360));
        ms.translate(-0.5, 0, -0.5);
        Dibujo.modelo(DefensaPartials.ANILLO, ms, buffer, light);
        ms.popPose();

        // la bandera pirata, izada hasta que se van
        if (be.getNoche() == com.voltaje.defensa.nucleo.Noche.PIRATAS) {
            int luzArriba = be.getLevel() == null ? light : net.minecraft.client.renderer.LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().above());
            ms.pushPose();
            ms.translate(0.12, 0.95, 0.12);
            Bandera.asta(ms, buffer, luzArriba, 2.3f);
            ms.translate(0, 2.25, 0);
            ms.mulPose(Axis.YP.rotationDegrees(55));
            Bandera.dibujar(ms, buffer, luzArriba, Bandera.PIRATA, t, 1.3f, 0.85f, 0.75f);
            ms.popPose();
        }

        // durante la oleada, una columna de luz para encontrarlo desde lejos
        if (guerra) {
            VertexConsumer vc = buffer.getBuffer(RenderType.lightning());
            float a = 0.18f + 0.07f * Mth.sin(t * 0.3f);
            Dibujo.rayo(vc, ms.last().pose(), new Vec3(0.5, 1.3, 0.5), new Vec3(0.5, 40, 0.5), 0.12f, 1f, 0.25f, 0.15f, a);
            Dibujo.rayo(vc, ms.last().pose(), new Vec3(0.5, 1.3, 0.5), new Vec3(0.5, 40, 0.5), 0.04f, 1f, 0.8f, 0.7f, a * 1.5f);
        }
    }

    @Override
    public boolean shouldRenderOffScreen(NucleoBlockEntity be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 128;
    }

    @Override
    public AABB getRenderBoundingBox(NucleoBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(1).expandTowards(0, 40, 0);
    }
}
