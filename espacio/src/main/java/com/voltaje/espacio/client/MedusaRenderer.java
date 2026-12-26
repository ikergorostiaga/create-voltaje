package com.voltaje.espacio.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.espacio.europa.MedusaEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;

/** La medusa de luz: se inclina hacia donde va, como los calamares, y lleva alrededor su resplandor. */
public class MedusaRenderer extends BichoRenderer<MedusaEntity, MedusaModel> {

    public MedusaRenderer(EntityRendererProvider.Context context) {
        super(context, new MedusaModel(context.bakeLayer(MedusaModel.CAPA)), 0.4f, "medusa_europa");
    }

    @Override
    public void render(MedusaEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        super.render(e, yaw, pt, ms, buffer, luz);
        if (e.isInvisible())
            return;
        ms.pushPose();
        ms.translate(0, 0.75, 0);
        Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), 1.25f + 0.12f * Mth.sin((e.tickCount + pt) * 0.09f), 0.4f, 0.35f, 0.9f, 0.28f);
        ms.popPose();
    }

    @Override
    protected void setupRotations(MedusaEntity e, PoseStack ms, float edad, float giro, float pt, float escala) {
        float x = Mth.lerp(pt, e.xBodyRotO, e.xBodyRot), y = Mth.lerp(pt, e.zBodyRotO, e.zBodyRot);
        ms.translate(0, 0.7f, 0);
        ms.mulPose(Axis.YP.rotationDegrees(180 - giro));
        ms.mulPose(Axis.XP.rotationDegrees(x));
        ms.mulPose(Axis.YP.rotationDegrees(y));
        ms.translate(0, -0.7f, 0);
    }

    @Override
    protected float getBob(MedusaEntity e, float pt) {
        return Mth.lerp(pt, e.oldTentacleAngle, e.tentacleAngle);
    }

    @Override
    protected int getBlockLightLevel(MedusaEntity e, BlockPos pos) {
        return 15;
    }
}
