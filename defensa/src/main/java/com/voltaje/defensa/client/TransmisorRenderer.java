package com.voltaje.defensa.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.defensa.ovni.TransmisorBlockEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** El plato del transmisor: gira buscando y, al transmitir, se pone mirando al cielo y suelta un haz de luz. */
public class TransmisorRenderer implements BlockEntityRenderer<TransmisorBlockEntity> {

    private static final float CIELO = 160;

    public TransmisorRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(TransmisorBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        float haz = Mth.lerp(pt, be.hazAntes, be.haz), t = be.tiempo(pt);
        ms.pushPose();
        ms.translate(0.5, 17 / 16.0, 0.5);
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(Mth.lerp(pt, be.giroAntes, be.giro) % 360));
        // el plato mira hacia arriba; descansando, se queda inclinado
        ms.mulPose(Axis.XP.rotationDegrees(48 * (1 - haz)));
        VehiculoRenderer.poner(DefensaPartials.TRANSMISOR_PLATO, ms, buffer, light, 8, 4, 8);
        VehiculoRenderer.ir(ms, 0, 9.4, 0);
        boolean on = be.getEnergyStorage().getEnergyStored() > 0;
        if (on) {
            float late = 0.8f + 0.2f * Mth.sin(t * (0.12f + 0.5f * haz));
            Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), (0.22f + 0.7f * haz) * late, 0.3f, 1f, 0.55f, 0.8f);
            Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), (0.1f + 0.3f * haz) * late, 0.9f, 1f, 0.9f, 0.9f);
        }
        ms.popPose();
        if (haz > 0.05f) {
            Matrix4f m = ms.last().pose();
            float a = haz * (0.85f + 0.15f * Mth.sin(t * 0.8f));
            Dibujo.rayo(buffer.getBuffer(RenderType.lightning()), m, new Vec3(0, 0.55, 0), new Vec3(0, CIELO, 0), 0.05f, 0.8f, 1f, 0.85f, 0.9f * a);
            Dibujo.rayo(buffer.getBuffer(RenderType.lightning()), m, new Vec3(0, 0.55, 0), new Vec3(0, CIELO, 0), 0.16f, 0.25f, 1f, 0.5f, 0.35f * a);
            Torno.tubo(buffer.getBuffer(Luz.PLASMA), m, 0.32f, 0.5f, 0.8f * a, 1.1f, 60, 0, t * 0.02f, -t * 0.09f, 0.3f, 1f, 0.55f);
            VertexConsumer vc = buffer.getBuffer(Luz.ONDA);
            for (int i = 0; i < 6; i++) {
                float f = (t / 26 + i / 6f) % 1;
                RayoOrbitalRenderer.suelo(vc, m, 0.6f + f * 34, 0.5f + f * 2.6f, 0, 0.35f, 1f, 0.55f, a * (1 - f));
            }
        }
        ms.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(TransmisorBlockEntity be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 192;
    }

    @Override
    public AABB getRenderBoundingBox(TransmisorBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(1).expandTowards(0, be.haz > 0.02f ? CIELO : 1, 0);
    }
}
