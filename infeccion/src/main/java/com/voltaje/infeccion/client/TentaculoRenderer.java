package com.voltaje.infeccion.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.infeccion.VoltajeInfeccion;
import com.voltaje.infeccion.foco.TentaculoBlockEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Los tentáculos pequeños que crecen en la biomasa: ondulan, y si pasas cerca se estiran hacia ti. */
public class TentaculoRenderer implements BlockEntityRenderer<TentaculoBlockEntity> {

    static final ResourceLocation PIEL = VoltajeInfeccion.rl("textures/entity/tentaculo.png"), LUZ = VoltajeInfeccion.rl("textures/entity/tentaculo_brillo.png");
    private final TentaculoModel modelo;

    public TentaculoRenderer(BlockEntityRendererProvider.Context c) {
        modelo = new TentaculoModel(c.bakeLayer(TentaculoModel.CAPA));
    }

    @Override
    public void render(TentaculoBlockEntity be, float pt, PoseStack ms, MultiBufferSource b, int luz, int tapa) {
        BlockPos p = be.getBlockPos();
        long s = Mth.getSeed(p);
        float t = net.createmod.catnip.animation.AnimationTickHolder.getRenderTime() * 0.12f + (s & 255) * 0.31f, giro = (s >> 8 & 255) / 255f * 360;
        // hacia el jugador, si está cerca: poco a poco
        float quiereX = 0, quiereZ = 0;
        Player j = Minecraft.getInstance().player;
        if (j != null && be.getLevel() == j.level()) {
            Vec3 d = j.position().subtract(p.getBottomCenter());
            double n = d.horizontalDistance();
            if (n < 5 && Math.abs(d.y) < 3) {
                float k = (float) (1 - n / 5) * 0.9f;
                Vec3 q = d.scale(1 / Math.max(0.3, n)).yRot(giro * Mth.DEG_TO_RAD);
                quiereX = (float) q.z * k;
                quiereZ = (float) q.x * k;
            }
        }
        be.incX += (quiereX - be.incX) * 0.05f;
        be.incZ += (quiereZ - be.incZ) * 0.05f;
        float talla = 0.30f + (s >> 16 & 15) / 15f * 0.20f;
        ms.pushPose();
        ms.translate(0.5, 0, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(-giro));
        ms.scale(-talla, -talla, talla);
        ms.translate(0, -1.5, 0);
        modelo.poner(t, 0.05f, 0.34f, be.incX, be.incZ);
        modelo.raiz.render(ms, b.getBuffer(RenderType.entityCutoutNoCull(PIEL)), luz, OverlayTexture.NO_OVERLAY);
        modelo.raiz.render(ms, b.getBuffer(RenderType.eyes(LUZ)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        ms.popPose();
    }

    @Override
    public int getViewDistance() {
        return 48;
    }
}
