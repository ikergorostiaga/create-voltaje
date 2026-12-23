package com.voltaje.defensa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.defensa.basenemiga.NucleoEnemigoBlockEntity;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** El cristal del núcleo enemigo: rojo mientras es suyo, sin fuerza cuando no queda nadie, y azul cuando es tuyo. */
public class NucleoEnemigoRenderer implements BlockEntityRenderer<NucleoEnemigoBlockEntity> {

    public NucleoEnemigoRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(NucleoEnemigoBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        float t = be.tiempo(pt);
        int estado = be.getEstado();
        boolean guerra = estado == NucleoEnemigoBlockEntity.EN_GUERRA, vencido = estado == NucleoEnemigoBlockEntity.VENCIDO, tuyo = estado == NucleoEnemigoBlockEntity.TUYO;
        float vel = guerra ? 9 : vencido ? 0.4f : 2, sube = vencido ? -0.05f : Mth.sin(t * 0.08f) * 0.05f;
        // vencido, parpadea como una bombilla que se apaga
        boolean luce = !vencido || (int) (t / 2) % 7 < 2;
        ms.pushPose();
        ms.translate(0.5, 0.42 + sube, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(t * vel % 360));
        ms.translate(-0.5, 0, -0.5);
        Dibujo.modelo(tuyo ? DefensaPartials.CRISTAL : DefensaPartials.CRISTAL_ROJO, ms, buffer, luce ? LightTexture.FULL_BRIGHT : light);
        ms.popPose();
        for (int i = 0; i < 2; i++) {
            ms.pushPose();
            ms.translate(0.5, 0.55 + 0.3 * i - sube, 0.5);
            ms.mulPose(Axis.YP.rotationDegrees((i == 0 ? -1 : 1) * t * vel * 0.7f % 360));
            ms.mulPose(Axis.XP.rotationDegrees(guerra ? 14 * Mth.sin(t * 0.13f + i) : 0));
            ms.translate(-0.5, 0, -0.5);
            Dibujo.modelo(DefensaPartials.ANILLO, ms, buffer, light);
            ms.popPose();
        }
        if (vencido)
            return;
        // una columna de luz, para verlo desde lejos
        var vc = buffer.getBuffer(RenderType.lightning());
        float a = (guerra ? 0.24f : 0.12f) + 0.06f * Mth.sin(t * 0.3f), r = tuyo ? 0.2f : 1, g = tuyo ? 0.8f : 0.2f, b = tuyo ? 1 : 0.12f;
        Dibujo.rayo(vc, ms.last().pose(), new Vec3(0.5, 1.3, 0.5), new Vec3(0.5, 60, 0.5), 0.16f, r, g, b, a);
        Dibujo.rayo(vc, ms.last().pose(), new Vec3(0.5, 1.3, 0.5), new Vec3(0.5, 60, 0.5), 0.05f, 1f, 0.9f, 0.85f, a * 1.4f);
    }

    @Override
    public boolean shouldRenderOffScreen(NucleoEnemigoBlockEntity be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 160;
    }

    @Override
    public AABB getRenderBoundingBox(NucleoEnemigoBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(1).expandTowards(0, 60, 0);
    }
}
