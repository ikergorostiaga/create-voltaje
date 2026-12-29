package com.voltaje.cromo.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.cromo.arma.BalaEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.phys.AABB;

/** Una raya de luz con el centro blanco. */
public class BalaRenderer extends EntityRenderer<BalaEntity> {

    public BalaRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public void render(BalaEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffers, int luz) {
        int c = e.color();
        float r = (c >> 16 & 255) / 255f, g = (c >> 8 & 255) / 255f, b = (c & 255) / 255f, largo = Math.min(1.5f, (e.tickCount + pt) * 0.8f);
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(Mth.rotLerp(pt, e.yRotO, e.getYRot())));
        ms.mulPose(Axis.XP.rotationDegrees(-Mth.lerp(pt, e.xRotO, e.getXRot())));
        VertexConsumer vc = buffers.getBuffer(LuzCromo.HAZ);
        LuzCromo.caja(vc, ms.last().pose(), new AABB(-0.045, -0.045, -largo, 0.045, 0.045, 0.1), r, g, b, 0.55f);
        LuzCromo.caja(vc, ms.last().pose(), new AABB(-0.018, -0.018, -largo * 0.8, 0.018, 0.018, 0.12), 1, 1, 1, 0.9f);
        LuzCromo.cruz(buffers.getBuffer(LuzCromo.BRILLO), ms.last().pose(), 0.22f, r, g, b, 0.9f);
        ms.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(BalaEntity e) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
