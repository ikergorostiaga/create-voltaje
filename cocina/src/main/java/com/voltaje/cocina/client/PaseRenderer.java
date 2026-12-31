package com.voltaje.cocina.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import com.voltaje.cocina.AparatoBlock;
import com.voltaje.cocina.CocinaItems;
import com.voltaje.cocina.robot.PaseBlockEntity;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

/** El pase: los platos hechos bajo las lámparas de calor, y los vacíos apilados en la balda de abajo. */
public class PaseRenderer extends SafeBlockEntityRenderer<PaseBlockEntity> {

    public PaseRenderer(BlockEntityRendererProvider.Context c) {
    }

    @Override
    protected void renderSafe(PaseBlockEntity be, float pt, PoseStack ms, MultiBufferSource b, int luz, int tapa) {
        if (be.getLevel() == null)
            return;
        int l = be.isVirtual() || be.enMarcha() ? LightTexture.FULL_BRIGHT : LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().above());
        ms.pushPose();
        ms.translate(0.5, 0, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(-be.getBlockState().getValue(AparatoBlock.FRENTE).toYRot()));
        for (int i = 0; i < PaseBlockEntity.CABEN; i++) {
            ms.pushPose();
            ms.translate(-0.31 + i % 3 * 0.31, 1.005, i < 3 ? 0.22 : -0.2);
            CocinaPartials.plato(be.platos[i], ms, b, l, 0.36f);
            ms.popPose();
        }
        ItemStack vacio = CocinaItems.PLATO.asStack();
        for (int i = 0; i < Math.min(12, (be.limpios + 1) / 2); i++) {
            ms.pushPose();
            ms.translate(i / 6 * 0.42 - 0.21, 0.32 + i % 6 * 0.045, 0.12);
            CocinaPartials.plato(vacio, ms, b, LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().above()), 0.42f);
            ms.popPose();
        }
        if (be.enMarcha()) {
            var vc = b.getBuffer(Luz.BRILLO);
            float k = 0.8f + 0.05f * Mth.sin((be.ticks + pt) * 0.1f);
            for (int i = -1; i <= 1; i++) {
                ms.pushPose();
                ms.translate(i * 0.31, 1.52, 0);
                Luz.cruz(vc, ms.last().pose(), 0.26f, 1, 0.55f, 0.2f, k);
                ms.popPose();
            }
        }
        ms.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(PaseBlockEntity be) {
        return new AABB(be.getBlockPos()).expandTowards(0, 1, 0);
    }
}
