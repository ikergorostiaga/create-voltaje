package com.voltaje.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.Voltaje;
import com.voltaje.central.MisilArgosEntity;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Los misiles de Argos, con su llama. */
public class MisilArgosRenderer extends EntityRenderer<MisilArgosEntity> {

    private static final PartialModel MISIL = PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/argos_misil"));

    public MisilArgosRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    static void preparar() {
    }

    @Override
    public void render(MisilArgosEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        ms.pushPose();
        ms.translate(0, 0.25, 0);
        ms.mulPose(Axis.YP.rotationDegrees(Mth.rotLerp(pt, e.yRotO, e.getYRot())));
        ms.mulPose(Axis.XP.rotationDegrees(-Mth.rotLerp(pt, e.xRotO, e.getXRot())));
        ms.mulPose(Axis.ZP.rotationDegrees((e.tickCount + pt) * 18));
        ArgosRenderer.poner(MISIL, ms, buffer, luz, OverlayTexture.NO_OVERLAY);
        float late = 1 + 0.25f * Mth.sin((e.tickCount + pt) * 2.3f);
        Brillo.cruz(buffer.getBuffer(Brillo.TIPO), ms.last().pose(), new Vec3(0, 0, -0.55), 0.42f * late, 1f, 0.55f, 0.15f, 0.9f);
        ms.popPose();
        super.render(e, yaw, pt, ms, buffer, luz);
    }

    @Override
    public ResourceLocation getTextureLocation(MisilArgosEntity e) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
