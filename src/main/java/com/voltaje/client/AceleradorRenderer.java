package com.voltaje.client;

import java.util.List;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.particulas.AceleradorParticulasBlockEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Dibuja la partícula brillante dando vueltas por el anillo de imanes, con su estela. */
public class AceleradorRenderer implements BlockEntityRenderer<AceleradorParticulasBlockEntity> {

    private static final float VELOCIDAD = 1.6f; // bloques por tick

    public AceleradorRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(AceleradorParticulasBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        List<BlockPos> anillo = be.getAnillo();
        if (!be.trabajando() || anillo.size() < 4 || be.getLevel() == null)
            return;
        int n = anillo.size();
        double t = ((be.getLevel().getGameTime() + pt) * VELOCIDAD) % n;
        BlockPos base = be.getBlockPos();
        VertexConsumer vc = buffer.getBuffer(RenderType.lightning());
        Matrix4f m = ms.last().pose();
        for (int k = 0; k < 10; k++) {
            double tk = t - k * 0.35;
            if (tk < 0)
                tk += n;
            Vec3 p = punto(anillo, tk, base);
            float a = 1f - k / 10f;
            float tam = 0.16f * (1f - k / 14f);
            if (k == 0) {
                Efectos.cubo(vc, m, p, 0.24f, 0.3f, 0.6f, 1f, 0.35f);
                Efectos.cubo(vc, m, p, 0.12f, 0.95f, 0.95f, 1f, 1f);
            } else
                Efectos.cubo(vc, m, p, tam, 0.35f, 0.75f, 1f, 0.55f * a);
        }
    }

    private static Vec3 punto(List<BlockPos> anillo, double t, BlockPos base) {
        int n = anillo.size();
        int i = (int) Math.floor(t) % n;
        double f = t - Math.floor(t);
        BlockPos a = anillo.get(i), b = anillo.get((i + 1) % n);
        double x = a.getX() + (b.getX() - a.getX()) * f, y = a.getY() + (b.getY() - a.getY()) * f, z = a.getZ() + (b.getZ() - a.getZ()) * f;
        return new Vec3(x - base.getX() + 0.5, y - base.getY() + 0.55, z - base.getZ() + 0.5);
    }

    @Override
    public boolean shouldRenderOffScreen(AceleradorParticulasBlockEntity be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 128;
    }

    @Override
    public AABB getRenderBoundingBox(AceleradorParticulasBlockEntity be) {
        AABB caja = new AABB(be.getBlockPos());
        for (BlockPos p : be.getAnillo())
            caja = caja.minmax(new AABB(p));
        return caja.inflate(1);
    }
}
