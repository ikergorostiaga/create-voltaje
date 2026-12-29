package com.voltaje.cromo.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.cromo.cuerpo.MicroMisilEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;

/** Un misil pequeño, con su llama. */
public class MicroMisilRenderer extends EntityRenderer<MicroMisilEntity> {

    public MicroMisilRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public void render(MicroMisilEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffers, int luz) {
        ms.pushPose();
        ms.translate(0, 0.1, 0);
        ms.mulPose(Axis.YP.rotationDegrees(Mth.rotLerp(pt, e.yRotO, e.getYRot())));
        ms.mulPose(Axis.XP.rotationDegrees(-Mth.lerp(pt, e.xRotO, e.getXRot())));
        ms.mulPose(Axis.ZP.rotationDegrees((e.tickCount + pt) * 22));
        ms.pushPose();
        // el modelo apunta hacia el sur y su centro es el del bloque
        ms.scale(0.55f, 0.55f, 0.55f);
        ms.translate(-0.5, -0.5, -0.5);
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(ms.last(), buffers.getBuffer(Sheets.cutoutBlockSheet()), null, CromoPartials.MICROMISIL.get(), 1, 1, 1, luz,
                OverlayTexture.NO_OVERLAY);
        ms.popPose();
        ms.translate(0, 0, -0.26);
        LuzCromo.cruz(buffers.getBuffer(LuzCromo.BRILLO), ms.last().pose(), 0.2f + 0.05f * Mth.sin((e.tickCount + pt) * 2.7f), 1, 0.6f, 0.25f, 1);
        ms.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(MicroMisilEntity e) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
