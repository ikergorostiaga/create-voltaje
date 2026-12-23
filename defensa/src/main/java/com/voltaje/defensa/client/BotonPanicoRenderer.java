package com.voltaje.defensa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.defensa.panico.BotonPanicoBlock;
import com.voltaje.defensa.panico.BotonPanicoBlockEntity;

import net.createmod.catnip.animation.AnimationTickHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;

/** La seta roja del botón, que se hunde al pulsarla, y el destello mientras dura la alarma. */
public class BotonPanicoRenderer implements BlockEntityRenderer<BotonPanicoBlockEntity> {

    public BotonPanicoRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(BotonPanicoBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        if (!(be.getBlockState().getBlock() instanceof BotonPanicoBlock))
            return;
        Direction d = be.getBlockState().getValue(BotonPanicoBlock.FACING);
        ms.pushPose();
        ms.translate(0.5, 0.5, 0.5);
        if (d == Direction.DOWN)
            ms.mulPose(Axis.XP.rotationDegrees(180));
        else if (d != Direction.UP) {
            ms.mulPose(Axis.YP.rotationDegrees(-d.toYRot()));
            ms.mulPose(Axis.XP.rotationDegrees(90));
        }
        ms.translate(-0.5, -0.5 - 1.6f / 16 * Mth.lerp(pt, be.hundidoAntes, be.hundido), -0.5);
        float t = AnimationTickHolder.getTicks(be.getLevel()) + pt;
        float late = be.pulsado() ? 0.5f + 0.5f * Mth.sin(t * 0.5f) : 0;
        Dibujo.modelo(DefensaPartials.BOTON_PANICO, ms, buffer, be.pulsado() ? LightTexture.pack(Math.round(8 + 7 * late), LightTexture.sky(light)) : light);
        if (be.pulsado()) {
            ms.translate(0.5, 0.5, 0.5);
            ms.pushPose();
            // de cara a quien mira
            ms.last().pose().set3x3(new org.joml.Matrix3f());
            ms.mulPose(Minecraft.getInstance().gameRenderer.getMainCamera().rotation());
            Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), 1.3f, 1f, 0.15f, 0.08f, 0.35f + 0.6f * late);
            ms.popPose();
        }
        ms.popPose();
    }
}
