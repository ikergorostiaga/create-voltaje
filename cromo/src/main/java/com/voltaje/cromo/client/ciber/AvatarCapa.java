package com.voltaje.cromo.client.ciber;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.cromo.ciber.Ciber;
import com.voltaje.cromo.client.LuzCromo;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/** Dentro de la red, los jugadores van envueltos en una malla de luz que les corre por el cuerpo. */
public class AvatarCapa extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {

    private static final ResourceLocation MALLA = LuzCromo.textura("avatar");

    public AvatarCapa(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> padre) {
        super(padre);
    }

    @Override
    public void render(PoseStack ms, MultiBufferSource buffers, int luz, AbstractClientPlayer p, float paso, float cuanto, float pt, float edad, float giro, float mira) {
        if (!Ciber.es(p.level()) || p.isInvisible())
            return;
        VertexConsumer vc = buffers.getBuffer(RenderType.energySwirl(MALLA, 0, (p.tickCount + pt) * 0.012f % 1));
        ms.pushPose();
        ms.scale(1.02f, 1.02f, 1.02f);
        getParentModel().renderToBuffer(ms, vc, luz, OverlayTexture.NO_OVERLAY, 0xFF40A8C8);
        ms.popPose();
    }
}
