package com.voltaje.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.Voltaje;
import com.voltaje.cupula.CupulaBlockEntity;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/** Dibuja la cúpula de fuerza: una esfera azul transparente con hexágonos que se mueven. */
public class CupulaRenderer implements BlockEntityRenderer<CupulaBlockEntity> {

    private static final ResourceLocation TEXTURA = ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "textures/entity/cupula.png");
    private static final int MERIDIANOS = 40, PARALELOS = 20;

    public CupulaRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(CupulaBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        float tam = Mth.lerp(pt, be.tamanoAntes, be.tamano);
        if (tam <= 0.001f || be.getLevel() == null)
            return;
        float r = be.radio() * tam;
        float tiempo = (be.getLevel().getGameTime() + pt) / 400f;
        float alfa = 0.55f * tam;
        VertexConsumer vc = buffer.getBuffer(RenderType.entityTranslucentEmissive(TEXTURA));
        PoseStack.Pose pose = ms.last();
        float repU = Math.max(4, Math.round(r * 1.2f)), repV = Math.max(2, Math.round(r * 0.6f));
        for (int i = 0; i < MERIDIANOS; i++) {
            float a0 = (float) (i * Math.PI * 2 / MERIDIANOS), a1 = (float) ((i + 1) * Math.PI * 2 / MERIDIANOS);
            for (int j = 0; j < PARALELOS; j++) {
                // solo media esfera y un poco más (la parte de abajo queda bajo tierra)
                float b0 = (float) (-0.15 * Math.PI + j * 0.65 * Math.PI / PARALELOS);
                float b1 = (float) (-0.15 * Math.PI + (j + 1) * 0.65 * Math.PI / PARALELOS);
                float u0 = i * repU / MERIDIANOS + tiempo, u1 = (i + 1) * repU / MERIDIANOS + tiempo;
                float v0 = j * repV / PARALELOS, v1 = (j + 1) * repV / PARALELOS;
                vertice(vc, pose, r, a0, b0, u0, v0, alfa);
                vertice(vc, pose, r, a0, b1, u0, v1, alfa);
                vertice(vc, pose, r, a1, b1, u1, v1, alfa);
                vertice(vc, pose, r, a1, b0, u1, v0, alfa);
            }
        }
    }

    private static void vertice(VertexConsumer vc, PoseStack.Pose pose, float r, float a, float b, float u, float v, float alfa) {
        float nx = Mth.cos(b) * Mth.cos(a), ny = Mth.sin(b), nz = Mth.cos(b) * Mth.sin(a);
        vc.addVertex(pose, 0.5f + nx * r, 0.5f + ny * r, 0.5f + nz * r).setColor(0.55f, 0.85f, 1f, alfa).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, nx, ny, nz);
    }

    @Override
    public boolean shouldRenderOffScreen(CupulaBlockEntity be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 160;
    }

    @Override
    public AABB getRenderBoundingBox(CupulaBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(be.radio() + 1);
    }
}
