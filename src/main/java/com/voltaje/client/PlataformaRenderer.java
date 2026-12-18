package com.voltaje.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.cohete.PlataformaBlockEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Dibuja el cohete de pie en la plataforma, temblando en la cuenta atrás y subiendo con su llama al despegar. */
public class PlataformaRenderer implements BlockEntityRenderer<PlataformaBlockEntity> {

    public PlataformaRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(PlataformaBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        if (!be.tieneCohete() || be.getLevel() == null)
            return;
        var mr = Minecraft.getInstance().getBlockRenderer().getModelRenderer();
        VertexConsumer vc = buffer.getBuffer(RenderType.cutout());
        boolean vuela = be.vuelo() >= 0;
        double h = vuela ? PlataformaBlockEntity.altura(be.vuelo() + pt) : 0;
        int luz = vuela ? LightTexture.FULL_BRIGHT : light;
        float t = be.getLevel().getGameTime() + pt;
        ms.pushPose();
        ms.translate(0, 1 + h, 0);
        if ((be.cuenta() >= 0 && be.cuenta() < 60) || (vuela && be.vuelo() < 30)) {
            // tiembla un poco
            ms.translate(Mth.sin(t * 3.1f) * 0.015, 0, Mth.cos(t * 2.7f) * 0.015);
        }
        mr.renderModel(ms.last(), vc, be.getBlockState(), VoltajePartials.COHETE_BASE.get(), 1f, 1f, 1f, luz, overlay);
        ms.translate(0, 2, 0);
        mr.renderModel(ms.last(), vc, be.getBlockState(), VoltajePartials.COHETE_PUNTA.get(), 1f, 1f, 1f, luz, overlay);
        ms.popPose();
        if (vuela) {
            // la llama del motor
            VertexConsumer l = buffer.getBuffer(RenderType.lightning());
            Matrix4f m = ms.last().pose();
            float largo = 2.2f + Mth.sin(t * 1.7f) * 0.4f + Math.min(2f, be.vuelo() / 20f);
            Vec3 a = new Vec3(0.5, 1 + h, 0.5), b = new Vec3(0.5, 1 + h - largo, 0.5), c = new Vec3(0.5, 1 + h - largo * 0.6, 0.5);
            Efectos.rayo(l, m, a, b, 0.34f, 1f, 0.45f, 0.08f, 0.55f);
            Efectos.rayo(l, m, a, c, 0.2f, 1f, 0.85f, 0.35f, 0.8f);
            Efectos.rayo(l, m, a, new Vec3(0.5, 1 + h - largo * 0.35, 0.5), 0.09f, 1f, 1f, 0.9f, 0.95f);
        }
    }

    @Override
    public boolean shouldRenderOffScreen(PlataformaBlockEntity be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 256;
    }

    @Override
    public AABB getRenderBoundingBox(PlataformaBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(2).expandTowards(0, 320, 0);
    }
}
