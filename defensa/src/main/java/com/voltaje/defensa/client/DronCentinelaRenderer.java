package com.voltaje.defensa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.defensa.dron.DronCentinelaEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** El dron centinela, con sus cuatro hélices (paradas en el hangar) y el láser. */
public class DronCentinelaRenderer extends EntityRenderer<DronCentinelaEntity> {

    private static final float[][] ROTORES = { { 2f, 2f }, { 14f, 2f }, { 2f, 14f }, { 14f, 14f } };

    public DronCentinelaRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 0.35f;
    }

    @Override
    public void render(DronCentinelaEntity d, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int light) {
        float t = d.tickCount + pt;
        boolean vuela = d.getEstado() != DronCentinelaEntity.POSADO;
        ms.pushPose();
        if (vuela)
            ms.translate(0, Mth.sin(t * 0.15f) * 0.04f, 0);
        ms.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(pt, d.yRotO, d.getYRot())));
        // se inclina hacia delante cuando corre
        Vec3 v = d.position().subtract(d.xo, d.yo, d.zo);
        ms.mulPose(Axis.XP.rotationDegrees((float) Math.min(18, v.horizontalDistance() * 45)));
        ms.translate(-0.5, 0, -0.5);
        Dibujo.modelo(DefensaPartials.DRON, ms, buffer, light);
        for (int i = 0; i < ROTORES.length; i++) {
            ms.pushPose();
            ms.translate(ROTORES[i][0] / 16f, 0, ROTORES[i][1] / 16f);
            ms.mulPose(Axis.YP.rotationDegrees((i % 2 == 0 ? 1 : -1) * (vuela ? t * 53f : 35)));
            ms.translate(-0.5, 0, -0.5);
            Dibujo.modelo(DefensaPartials.DRON_HELICE, ms, buffer, light);
            ms.popPose();
        }
        ms.popPose();
        Entity e = d.getObjetivo();
        float edad = t - d.getDisparoEn();
        if (e != null && edad >= 0 && edad < 5) {
            float al = 1 - edad / 5;
            Vec3 a = new Vec3(0, 0.1, 0), b = e.getPosition(pt).add(0, e.getBbHeight() / 2, 0).subtract(d.getPosition(pt));
            VertexConsumer vc = buffer.getBuffer(RenderType.lightning());
            Dibujo.rayo(vc, ms.last().pose(), a, b, 0.045f, 1f, 0.25f, 0.1f, 0.45f * al);
            Dibujo.rayo(vc, ms.last().pose(), a, b, 0.016f, 1f, 0.85f, 0.7f, 0.95f * al);
        }
        super.render(d, yaw, pt, ms, buffer, light);
    }

    @Override
    public ResourceLocation getTextureLocation(DronCentinelaEntity d) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
