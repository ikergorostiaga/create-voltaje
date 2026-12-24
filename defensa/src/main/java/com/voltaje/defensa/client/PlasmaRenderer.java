package com.voltaje.defensa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.defensa.ovni.PlasmaEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Una bola de plasma con su estela: verde la de los marcianos, azul la tuya. */
public class PlasmaRenderer extends EntityRenderer<PlasmaEntity> {

    public PlasmaRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(PlasmaEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        float t = e.tickCount + pt, r = e.tuya() ? 0.25f : 0.25f, g = e.tuya() ? 0.65f : 1f, b = e.tuya() ? 1f : 0.35f;
        ms.pushPose();
        ms.translate(0, e.getBbHeight() / 2, 0);
        ms.mulPose(Axis.YP.rotationDegrees(Mth.rotLerp(pt, e.yRotO, e.getYRot())));
        ms.mulPose(Axis.XP.rotationDegrees(-Mth.lerp(pt, e.xRotO, e.getXRot())));
        // recién salida, la estela aún es corta
        float cola = Math.min(1.7f, t * 0.8f);
        VertexConsumer vc = buffer.getBuffer(RenderType.lightning());
        Dibujo.rayo(vc, ms.last().pose(), new Vec3(0, 0, -cola), new Vec3(0, 0, 0.2), 0.10f, r, g, b, 0.35f);
        Dibujo.rayo(vc, ms.last().pose(), new Vec3(0, 0, -cola * 0.6), new Vec3(0, 0, 0.25), 0.05f, 0.85f, 1f, 0.95f, 0.9f);
        vc = buffer.getBuffer(Luz.BRILLO);
        ms.mulPose(Axis.ZP.rotationDegrees(t * 40));
        float late = 1 + 0.15f * Mth.sin(t * 2.3f);
        Luz.cruz(vc, ms.last().pose(), 0.62f * late, r, g, b, 0.9f);
        Luz.cruz(vc, ms.last().pose(), 0.26f * late, 0.9f, 1f, 0.95f, 1f);
        ms.translate(0, 0, -cola * 0.5);
        Luz.cruz(vc, ms.last().pose(), 0.34f, r, g, b, 0.5f);
        ms.popPose();
        super.render(e, yaw, pt, ms, buffer, luz);
    }

    @Override
    protected int getBlockLightLevel(PlasmaEntity e, BlockPos p) {
        return 15;
    }

    @Override
    public ResourceLocation getTextureLocation(PlasmaEntity e) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
