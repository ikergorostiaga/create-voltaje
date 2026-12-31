package com.voltaje.espacio.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.espacio.EspacioBlocks;
import com.voltaje.espacio.venus.ColosoEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;

/** El coloso, al doble del tamaño de su modelo: el resplandor de su corazón y la piedra que lleva en alto antes de tirarla. */
public class ColosoRenderer extends BichoRenderer<ColosoEntity, ColosoModel> {

    public ColosoRenderer(EntityRendererProvider.Context context) {
        super(context, new ColosoModel(context.bakeLayer(ColosoModel.CAPA)), 2.2f, "coloso");
    }

    @Override
    protected void scale(ColosoEntity e, PoseStack ms, float pt) {
        ms.scale(2, 2, 2);
    }

    @Override
    public void render(ColosoEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        super.render(e, yaw, pt, ms, buffer, luz);
        if (e.isInvisible() || e.deathTime > 0)
            return;
        float t = e.tickCount + pt, pecho = e.pecho(pt), cuerpo = Mth.rotLerp(pt, e.yBodyRotO, e.yBodyRot);
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(-cuerpo));
        if (pecho > 0.02f) {
            ms.pushPose();
            ms.translate(0, e.estado() == ColosoEntity.ABIERTO ? 2.9 : 3.8, 1.0);
            float late = 1 + 0.12f * Mth.sin(t * 0.4f);
            Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), 2.6f * late * pecho, 1, 0.42f, 0.08f, 0.7f * pecho);
            Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), 1.1f * late * pecho, 1, 0.85f, 0.45f, pecho);
            ms.popPose();
        }
        float lleva = e.estado() == ColosoEntity.LANZA ? e.tiempo(pt) : -1;
        if (lleva > 8 && lleva < ColosoEntity.SUELTA) {
            // de entre los pies hasta por encima de la cabeza
            float k = Mth.clamp((lleva - 9) / 9, 0, 1);
            k = k * k * (3 - 2 * k);
            ms.translate(0, Mth.lerp(k, 0.7f, 7.0f), Mth.lerp(k, 2.6f, 1.1f));
            ms.scale(1.7f, 1.7f, 1.7f);
            ms.mulPose(Axis.YP.rotationDegrees(20));
            ms.translate(-0.5, -0.5, -0.5);
            Minecraft.getInstance().getBlockRenderer().renderSingleBlock(EspacioBlocks.ROCA_CUARTEADA.getDefaultState(), ms, buffer, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        }
        ms.popPose();
    }

    @Override
    protected float getFlipDegrees(ColosoEntity e) {
        return 90;
    }

    @Override
    protected int getBlockLightLevel(ColosoEntity e, BlockPos pos) {
        return Math.max(9, super.getBlockLightLevel(e, pos));
    }
}
