package com.voltaje.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.teslagigante.TeslaGiganteBlockEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Dibuja los arcos eléctricos que saltan del toroide de la bobina Tesla gigante. */
public class TeslaGiganteRenderer implements BlockEntityRenderer<TeslaGiganteBlockEntity> {

    public TeslaGiganteRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(TeslaGiganteBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        if (!be.activa() || be.getLevel() == null)
            return;
        long t = be.getLevel().getGameTime();
        RandomSource rnd = RandomSource.create(be.getBlockPos().asLong() * 31 + t / 2);
        Vec3 centro = new Vec3(0.5, be.alturaToroide() + 0.5, 0.5);
        VertexConsumer vc = buffer.getBuffer(RenderType.lightning());
        Matrix4f m = ms.last().pose();
        int arcos = 2 + rnd.nextInt(3);
        for (int i = 0; i < arcos; i++) {
            double ang = rnd.nextDouble() * Math.PI * 2;
            double largo = 1.5 + rnd.nextDouble() * 3.5;
            Vec3 dir = new Vec3(Math.cos(ang), rnd.nextDouble() * 0.9 - 0.6, Math.sin(ang)).normalize();
            Vec3 inicio = centro.add(dir.x * 0.9, 0, dir.z * 0.9);
            Vec3 fin = inicio.add(dir.scale(largo));
            Vec3 antes = inicio;
            int tramos = 7;
            for (int k = 1; k <= tramos; k++) {
                Vec3 p = inicio.add(fin.subtract(inicio).scale(k / (double) tramos));
                if (k < tramos)
                    p = p.add((rnd.nextDouble() - 0.5) * 0.6, (rnd.nextDouble() - 0.5) * 0.6, (rnd.nextDouble() - 0.5) * 0.6);
                Efectos.rayo(vc, m, antes, p, 0.07f, 0.45f, 0.35f, 1f, 0.45f);
                Efectos.rayo(vc, m, antes, p, 0.025f, 0.9f, 0.9f, 1f, 0.95f);
                antes = p;
            }
        }
    }

    @Override
    public boolean shouldRenderOffScreen(TeslaGiganteBlockEntity be) {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(TeslaGiganteBlockEntity be) {
        return new AABB(be.getBlockPos()).expandTowards(0, be.alturaToroide() + 1, 0).inflate(6);
    }
}
