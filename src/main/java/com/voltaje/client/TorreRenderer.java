package com.voltaje.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.Voltaje;
import com.voltaje.torre.TorreBlockEntity;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Dibuja los cables colgantes entre torres de alta tensión (cada cable lo dibuja solo una de sus dos torres). */
public class TorreRenderer implements BlockEntityRenderer<TorreBlockEntity> {

    private static final ResourceLocation TEXTURA = ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID,
            "textures/entity/cable_alta_tension.png");
    private static final int TRAMOS = 24;
    private static final float GROSOR = 0.045f;

    public TorreRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(TorreBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        Level level = be.getLevel();
        if (level == null || be.getEnlaces().isEmpty())
            return;
        BlockPos aqui = be.getBlockPos();
        Vec3 origen = Vec3.atLowerCornerOf(aqui);
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURA));
        for (BlockPos otra : be.getEnlaces()) {
            if (otra.asLong() < aqui.asLong())
                continue;
            Vec3 a = TorreBlockEntity.enganche(aqui).subtract(origen);
            Vec3 b = TorreBlockEntity.enganche(otra).subtract(origen);
            double largo = a.distanceTo(b);
            double comba = Math.min(3.0, 0.25 + largo * 0.05);
            Vec3 antes = a;
            for (int i = 1; i <= TRAMOS; i++) {
                double t = (double) i / TRAMOS;
                Vec3 p = a.add(b.subtract(a).scale(t)).subtract(0, comba * 4 * t * (1 - t), 0);
                Vec3 medio = antes.add(p).scale(0.5).add(origen);
                int luz = LevelRenderer.getLightColor(level, BlockPos.containing(medio));
                tramo(vc, ms.last(), antes, p, luz, i);
                antes = p;
            }
        }
    }

    /** Un trozo de cable: un prisma de sección cuadrada de a a b. */
    private static void tramo(VertexConsumer vc, PoseStack.Pose pose, Vec3 a, Vec3 b, int luz, int i) {
        Vec3 d = b.subtract(a).normalize();
        Vec3 ref = Math.abs(d.y) > 0.95 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
        Vec3 u = d.cross(ref).normalize().scale(GROSOR);
        Vec3 v = d.cross(u).normalize().scale(GROSOR);
        Vec3[] esq = { u.add(v), u.subtract(v), u.scale(-1).subtract(v), v.subtract(u) };
        float v0 = (i % 2) * 0.5f, v1 = v0 + 0.5f;
        for (int k = 0; k < 4; k++) {
            Vec3 p = esq[k], q = esq[(k + 1) % 4];
            Vec3 n = p.add(q).normalize();
            float u0 = k * 0.25f, u1 = u0 + 0.25f;
            punto(vc, pose, a.add(p), u0, v0, luz, n);
            punto(vc, pose, b.add(p), u0, v1, luz, n);
            punto(vc, pose, b.add(q), u1, v1, luz, n);
            punto(vc, pose, a.add(q), u1, v0, luz, n);
        }
    }

    private static void punto(VertexConsumer vc, PoseStack.Pose pose, Vec3 p, float u, float v, int luz, Vec3 n) {
        vc.addVertex(pose, (float) p.x, (float) p.y, (float) p.z).setColor(255, 255, 255, 255).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(luz).setNormal(pose, (float) n.x, (float) n.y, (float) n.z);
    }

    @Override
    public boolean shouldRenderOffScreen(TorreBlockEntity be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 160;
    }

    @Override
    public AABB getRenderBoundingBox(TorreBlockEntity be) {
        return be.cajaDibujo();
    }
}
