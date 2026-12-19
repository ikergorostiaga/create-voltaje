package com.voltaje.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.voltaje.foco.FocoBlockEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** El haz del foco: un cono de luz que se abre y se apaga hacia el final. */
public class FocoRenderer implements BlockEntityRenderer<FocoBlockEntity> {

    public FocoRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(FocoBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        int largo = be.getLargo();
        if (largo <= 0)
            return;
        Direction d = be.direccion();
        Vec3 dir = Vec3.atLowerCornerOf(d.getNormal());
        Vec3 c = new Vec3(0.5, 0.5, 0.5);
        Vec3 a = c.add(dir.scale(0.5));
        Vec3 b = c.add(dir.scale(largo + 0.5));
        int col = be.getColor();
        float r = ((col >> 16) & 255) / 255f, g = ((col >> 8) & 255) / 255f, bl = (col & 255) / 255f;
        var vc = buffer.getBuffer(RenderType.lightning());
        var m = ms.last().pose();
        float abre = 0.28f + largo * 0.07f;
        Efectos.cono(vc, m, a, b, 0.28f, abre, r, g, bl, 0.30f, 0.0f);
        Efectos.cono(vc, m, a, a.add(dir.scale(Math.min(largo, 4))), 0.2f, 0.45f, r, g, bl, 0.35f, 0.0f);
    }

    @Override
    public boolean shouldRenderOffScreen(FocoBlockEntity be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 96;
    }

    @Override
    public AABB getRenderBoundingBox(FocoBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(be.getLargo() + 2);
    }
}
