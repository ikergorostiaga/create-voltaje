package com.voltaje.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.obra.ConstructoraBlockEntity;
import com.voltaje.obra.DronConstructorEntity;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

/** Los drones que están en casa, aparcados en las cuatro esquinas del techo de la base. */
public class ConstructoraRenderer implements BlockEntityRenderer<ConstructoraBlockEntity> {

    public ConstructoraRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(ConstructoraBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        int l = be.getLevel() == null ? light : LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().above());
        for (int i = 0; i < ConstructoraBlockEntity.DRONES; i++) {
            if (be.fuera(i))
                continue;
            Vec3 n = DronConstructorEntity.nido(BlockPos.ZERO, i);
            ms.pushPose();
            ms.translate(n.x, n.y, n.z);
            ms.mulPose(Axis.YP.rotationDegrees(180 - be.frente().toYRot()));
            DronConstructorRenderer.dron(ms, buffer, -1, l);
            ms.popPose();
        }
    }
}
