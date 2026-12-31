package com.voltaje.feria.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.feria.puesto.PosteBlockEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Las guirnaldas de bombillas que van de un poste a otro, colgando un poco. */
public class PosteRenderer implements BlockEntityRenderer<PosteBlockEntity> {

    private static final int[] COLORES = { 0xFF5A5A, 0xFFC24A, 0x6CE07A, 0x5AC8FF, 0xFF7AD8 };

    public PosteRenderer(BlockEntityRendererProvider.Context c) {
    }

    @Override
    public void render(PosteBlockEntity be, float pt, PoseStack ms, MultiBufferSource b, int luz, int tapa) {
        if (be.hasta.isEmpty())
            return;
        float t = (be.getLevel() == null ? 0 : be.getLevel().getGameTime() % 24000) + pt;
        VertexConsumer cable = b.getBuffer(RenderType.entityCutout(MontanaCliente.VIA));
        MallaVia hilo = new MallaVia(cable, ms.last().pose(), null, Vec3.ZERO, 1, true).con(0x2C3238, luz);
        BlockPos p = be.getBlockPos();
        for (BlockPos q : be.hasta) {
            Vec3 a = new Vec3(0.5, 0.94, 0.5), z = a.add(q.getX() - p.getX(), q.getY() - p.getY(), q.getZ() - p.getZ());
            double largo = a.distanceTo(z), cae = largo * 0.11;
            int n = Math.max(3, (int) Math.round(largo * 1.1));
            Vec3 antes = a;
            for (int i = 1; i <= n; i++) {
                Vec3 x = punto(a, z, cae, i / (double) n);
                hilo.viga(antes, x, 0.018f, MallaVia.LISO);
                antes = x;
            }
        }
        VertexConsumer vc = b.getBuffer(Luz.BOMBILLA);
        for (BlockPos q : be.hasta) {
            Vec3 a = new Vec3(0.5, 0.94, 0.5), z = a.add(q.getX() - p.getX(), q.getY() - p.getY(), q.getZ() - p.getZ());
            double largo = a.distanceTo(z), cae = largo * 0.11;
            int n = Math.max(3, (int) Math.round(largo * 1.1));
            for (int i = 0; i < n; i++) {
                Vec3 x = punto(a, z, cae, (i + 0.5) / n);
                int c = be.color > 0 ? FeriaPartials.tinte(be.color - 1) : COLORES[Math.floorMod(i + p.getX(), COLORES.length)];
                float k = 0.7f + 0.3f * Mth.sin(t * 0.09f + i * 1.9f);
                ms.pushPose();
                ms.translate(x.x, x.y - 0.09, x.z);
                Luz.cruz(vc, ms.last().pose(), 0.17f, (c >> 16 & 255) / 255f, (c >> 8 & 255) / 255f, (c & 255) / 255f, k);
                ms.popPose();
            }
        }
    }

    private static Vec3 punto(Vec3 a, Vec3 z, double cae, double t) {
        return a.lerp(z, t).add(0, -cae * 4 * t * (1 - t), 0);
    }

    @Override
    public int getViewDistance() {
        return 96;
    }

    @Override
    public AABB getRenderBoundingBox(PosteBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(PosteBlockEntity.LEJOS, 5, PosteBlockEntity.LEJOS);
    }
}
