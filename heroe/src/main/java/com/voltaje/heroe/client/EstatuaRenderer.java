package com.voltaje.heroe.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import com.voltaje.heroe.AparatoBlock;
import com.voltaje.heroe.base.EstatuaBlockEntity;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** La estatua: un traje de oro macizo, en la postura que se elija. */
public class EstatuaRenderer extends SafeBlockEntityRenderer<EstatuaBlockEntity> {

    public EstatuaRenderer(BlockEntityRendererProvider.Context c) {
    }

    @Override
    protected void renderSafe(EstatuaBlockEntity be, float pt, PoseStack ms, MultiBufferSource b, int luz, int tapa) {
        int l = be.isVirtual() || be.getLevel() == null ? LightTexture.FULL_BRIGHT : LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().above());
        ms.pushPose();
        ms.translate(0.5, 0.75, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(180 - be.getBlockState().getValue(AparatoBlock.FRENTE).toYRot()));
        ms.scale(0.62f, 0.62f, 0.62f);
        TrajeDibujo.Vista v = new TrajeDibujo.Vista();
        v.modelo = be.modelo;
        v.a = 0xF2C23A;
        v.b = 0xB87A1E;
        v.luz = 0xFFE9A0;
        v.brillo = 0.29f;
        Poses.Postura p = new Poses.Postura();
        switch (be.postura) {
            case 0 -> p.montando = 0.3f;
            case 1 -> {
                p.brazoD = 1;
                p.cabeceo = -18;
            }
            case 2 -> p.aterriza = 1;
            default -> p.vuelo = 1;
        }
        Maniqui.dibujar(ms, b, l, v, p);
        ms.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(EstatuaBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(0.6, 0, 0.6).expandTowards(0, 1, 0);
    }
}
