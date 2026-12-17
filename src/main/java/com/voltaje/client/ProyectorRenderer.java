package com.voltaje.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.proyector.Planos;
import com.voltaje.proyector.ProyectorBlock;
import com.voltaje.proyector.ProyectorBlockEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * Dibuja el holograma del plano: cada bloque que falta sale como un fantasma azul transparente, y en rojo si en su sitio
 * hay otro bloque estorbando. Los que ya están bien puestos no se dibujan.
 */
public class ProyectorRenderer implements BlockEntityRenderer<ProyectorBlockEntity> {

    public ProyectorRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(ProyectorBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        Level level = be.getLevel();
        if (level == null || !be.encendido())
            return;
        BlockState yo = be.getBlockState();
        if (!yo.hasProperty(ProyectorBlock.FACING))
            return;
        Direction frente = yo.getValue(ProyectorBlock.FACING);
        Planos.Plano plano = be.plano();
        BlockPos base = be.getBlockPos();
        BlockRenderDispatcher br = Minecraft.getInstance().getBlockRenderer();
        float t = level.getGameTime() + pt;
        float alfa = 0.38f + 0.08f * Mth.sin(t * 0.15f);
        VertexConsumer translucido = buffer.getBuffer(RenderType.translucent());
        for (Planos.Pieza p : plano.piezas()) {
            BlockPos donde = Planos.donde(base, frente, p.pos());
            BlockState quiero = Planos.estado(p, frente);
            BlockState hay = level.getBlockState(donde);
            if (hay.is(quiero.getBlock()))
                continue;
            boolean estorba = !hay.canBeReplaced();
            if (quiero.getRenderShape() != RenderShape.MODEL)
                continue;
            ms.pushPose();
            ms.translate(donde.getX() - base.getX(), donde.getY() - base.getY(), donde.getZ() - base.getZ());
            ms.translate(0.5, 0.5, 0.5);
            ms.scale(0.82f, 0.82f, 0.82f);
            ms.translate(-0.5, -0.5, -0.5);
            Fantasma f = new Fantasma(translucido, estorba ? 1f : 0.45f, estorba ? 0.3f : 0.85f, estorba ? 0.3f : 1f, alfa);
            br.getModelRenderer().renderModel(ms.last(), f, quiero, br.getBlockModel(quiero), 1f, 1f, 1f,
                    LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            ms.popPose();
        }
    }

    @Override
    public boolean shouldRenderOffScreen(ProyectorBlockEntity be) {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(ProyectorBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(12);
    }

    /** Envuelve otro VertexConsumer para teñir y volver transparente todo lo que pasa por él. */
    private static final class Fantasma implements VertexConsumer {
        private final VertexConsumer dentro;
        private final float r, g, b, a;

        Fantasma(VertexConsumer dentro, float r, float g, float b, float a) {
            this.dentro = dentro;
            this.r = r;
            this.g = g;
            this.b = b;
            this.a = a;
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            dentro.addVertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            dentro.setColor((int) (red * r), (int) (green * g), (int) (blue * b), (int) (alpha * a));
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            dentro.setUv(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            dentro.setUv1(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            dentro.setUv2(u, v);
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            dentro.setNormal(x, y, z);
            return this;
        }

        @Override
        public void addVertex(float x, float y, float z, int color, float u, float v, int overlay, int light, float nx, float ny,
                float nz) {
            int ca = (color >>> 24) & 255, cr = (color >> 16) & 255, cg = (color >> 8) & 255, cb = color & 255;
            int nuevo = ((int) (ca * a) << 24) | ((int) (cr * r) << 16) | ((int) (cg * g) << 8) | (int) (cb * b);
            dentro.addVertex(x, y, z, nuevo, u, v, overlay, light, nx, ny, nz);
        }
    }
}
