package com.voltaje.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.voltaje.central.BarreraLaserBlock;
import com.voltaje.central.BarreraLaserBlockEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Los tres rayos de la barrera, desde el emisor hasta la pared de enfrente. */
public class BarreraLaserRenderer implements BlockEntityRenderer<BarreraLaserBlockEntity> {

    public BarreraLaserRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(BarreraLaserBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int luz, int overlay) {
        if (!be.getBlockState().getValue(BarreraLaserBlock.ACTIVA) || be.largo() == 0 || be.getLevel() == null)
            return;
        Direction d = be.getBlockState().getValue(BarreraLaserBlock.FACING);
        Vec3 dir = Vec3.atLowerCornerOf(d.getNormal());
        float t = Reloj.de(be.getLevel()) + pt, late = 0.9f + 0.1f * Mth.sin(t * 0.9f);
        var m = ms.last().pose();
        for (int i = 0; i < 3; i++) {
            // sale del morro del emisor y acaba en la cara de la pared
            Vec3 a = new Vec3(0.5, (3 + 5 * i) / 16.0, 0.5).subtract(dir.scale(3 / 16.0)), b = a.add(dir.scale(be.largo() + 11 / 16.0));
            Efectos.rayo(buffer.getBuffer(RenderType.lightning()), m, a, b, 0.045f * late, 1f, 0.08f, 0.05f, 0.35f);
            Efectos.rayo(buffer.getBuffer(RenderType.lightning()), m, a, b, 0.016f, 1f, 0.75f, 0.7f, 0.95f);
            Brillo.cruz(buffer.getBuffer(Brillo.TIPO), m, a, 0.12f, 1f, 0.2f, 0.1f, 0.8f);
            Brillo.cruz(buffer.getBuffer(Brillo.TIPO), m, b, 0.16f * late, 1f, 0.2f, 0.1f, 0.9f);
        }
    }

    @Override
    public AABB getRenderBoundingBox(BarreraLaserBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(BarreraLaserBlockEntity.MAXIMO, 0, BarreraLaserBlockEntity.MAXIMO);
    }
}
