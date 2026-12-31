package com.voltaje.feria.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import com.voltaje.feria.AparatoBlock;
import com.voltaje.feria.puesto.AlgodonBlockEntity;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/** El puesto de algodón: la nube que va creciendo en el barreño mientras gira, y las que ya están hechas, puestas delante. */
public class AlgodonRenderer extends SafeBlockEntityRenderer<AlgodonBlockEntity> {

    public AlgodonRenderer(BlockEntityRendererProvider.Context c) {
    }

    @Override
    protected void renderSafe(AlgodonBlockEntity be, float pt, PoseStack ms, MultiBufferSource b, int luz, int tapa) {
        int l = be.getLevel() == null || be.isVirtual() ? LightTexture.FULL_BRIGHT : LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().above());
        int color = AlgodonBlockEntity.COLORES[be.sabor] & 0xFFFFFF;
        float t = be.ticks + pt, f = Mth.lerp(pt, be.fuerzaAntes, be.fuerza);
        ms.pushPose();
        ms.translate(0.5, 0, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(-be.getBlockState().getValue(AparatoBlock.FRENTE).toYRot()));
        if (be.enMarcha() && be.avance > 0) {
            float k = 0.3f + 0.75f * Math.min(1, (be.avance + pt) / AlgodonBlockEntity.TARDA);
            ms.pushPose();
            ms.translate(0.02 * Mth.sin(t * 0.7f), 14.5 / 16, -0.06 + 0.02 * Mth.cos(t * 0.7f));
            ms.mulPose(Axis.ZP.rotationDegrees(8));
            ms.mulPose(Axis.YP.rotationDegrees(t * 19 * f));
            ms.scale(k, k, k);
            FeriaPartials.tinte(FeriaPartials.NUBE, ms, b, l, color);
            ms.popPose();
        }
        for (int i = 0; i < Math.min(6, be.hechos); i++) {
            ms.pushPose();
            ms.translate(-0.36 + i * 0.144, 13.4 / 16, 6.6 / 16);
            ms.mulPose(Axis.XP.rotationDegrees(12));
            ms.mulPose(Axis.YP.rotationDegrees(i * 67));
            ms.scale(0.36f, 0.42f, 0.36f);
            FeriaPartials.tinte(FeriaPartials.NUBE, ms, b, l, color);
            ms.popPose();
        }
        ms.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(AlgodonBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(0.5).expandTowards(0, 1, 0);
    }
}
