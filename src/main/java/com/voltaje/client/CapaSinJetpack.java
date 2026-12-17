package com.voltaje.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.voltaje.VoltajeItems;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.CapeLayer;
import net.minecraft.world.entity.EquipmentSlot;

/** La capa de siempre, pero se esconde con el jetpack puesto (igual que con las élitros). */
public class CapaSinJetpack extends CapeLayer {

    public CapaSinJetpack(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, AbstractClientPlayer player,
            float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        if (player.getItemBySlot(EquipmentSlot.CHEST).is(VoltajeItems.JETPACK.get()))
            return;
        super.render(poseStack, buffer, packedLight, player, limbSwing, limbSwingAmount, partialTicks, ageInTicks,
                netHeadYaw, headPitch);
    }
}
