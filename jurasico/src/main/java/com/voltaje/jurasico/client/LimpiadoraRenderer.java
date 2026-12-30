package com.voltaje.jurasico.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.gigante.Gigante;
import com.voltaje.granja.MaquinaGranjaBlock;
import com.voltaje.jurasico.laboratorio.LimpiadoraBlockEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** El fósil en su bandeja de tierra, que va saliendo, y el cepillo que lo repasa de lado a lado. */
public class LimpiadoraRenderer implements BlockEntityRenderer<LimpiadoraBlockEntity> {

    public LimpiadoraRenderer(BlockEntityRendererProvider.Context c) {
    }

    @Override
    public void render(LimpiadoraBlockEntity be, float pt, PoseStack ms, MultiBufferSource b, int luz, int overlay) {
        var st = be.getBlockState();
        boolean anda = st.getValue(MaquinaGranjaBlock.ACTIVA);
        float t = anda ? be.ticks + pt : 0;
        int l = anda ? 0xF000F0 : be.getLevel() == null ? luz : LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().above());
        ms.pushPose();
        ms.translate(0.5, 0, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(-st.getValue(Gigante.FRENTE).toYRot()));
        ItemStack s = be.visto(0);
        if (!s.isEmpty()) {
            ms.pushPose();
            ms.translate(0, (7.05f + be.hecho() * 0.75f) / 16, 0);
            ms.mulPose(Axis.XP.rotationDegrees(90));
            ms.mulPose(Axis.ZP.rotationDegrees(20));
            ms.scale(0.62f, 0.62f, 0.62f);
            Minecraft.getInstance().getItemRenderer().renderStatic(s, ItemDisplayContext.FIXED, l, OverlayTexture.NO_OVERLAY, ms, b, be.getLevel(), 0);
            ms.popPose();
        }
        // el carro va y viene despacio, y el cepillo, deprisa
        float z = anda ? 3.6f * Mth.sin(t * 0.045f) : -5, x = anda ? 3.8f * Mth.sin(t * 0.21f) : 0;
        JurasicoPartials.poner(JurasicoPartials.CARRO, 0, 13.7f, z, ms, b, l);
        ms.pushPose();
        ms.translate(x / 16, 12.9f / 16, z / 16);
        ms.mulPose(Axis.ZP.rotationDegrees(anda ? -14 * Mth.cos(t * 0.21f) : 0));
        JurasicoPartials.poner(JurasicoPartials.BRAZO, 0, anda ? 0 : 0.6f, 0, ms, b, l);
        ms.popPose();
        ms.popPose();
    }
}
