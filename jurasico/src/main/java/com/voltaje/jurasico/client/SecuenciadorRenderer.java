package com.voltaje.jurasico.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.client.Vidrio;
import com.voltaje.gigante.Gigante;
import com.voltaje.granja.MaquinaGranjaBlock;
import com.voltaje.jurasico.laboratorio.SecuenciadorBlockEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

/** La hélice del color de la especie, que va subiendo en el tubo según se completa, y el huevo cuando está listo. */
public class SecuenciadorRenderer implements BlockEntityRenderer<SecuenciadorBlockEntity> {

    private static final float X = 4.4f, Z = -2.6f;

    public SecuenciadorRenderer(BlockEntityRendererProvider.Context c) {
    }

    @Override
    public void render(SecuenciadorBlockEntity be, float pt, PoseStack ms, MultiBufferSource b, int luz, int overlay) {
        var st = be.getBlockState();
        float t = be.ticks + pt;
        int l = be.getLevel() == null ? luz : LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().above());
        ms.pushPose();
        ms.translate(0.5, 0, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(-st.getValue(Gigante.FRENTE).toYRot()));
        ItemStack huevo = be.visto(3);
        if (!huevo.isEmpty()) {
            ms.pushPose();
            ms.translate(X / 16, (15.6f + Mth.sin(t * 0.08f) * 0.4f) / 16, Z / 16);
            ms.mulPose(Axis.YP.rotationDegrees(t * 2));
            ms.scale(0.42f, 0.42f, 0.42f);
            Minecraft.getInstance().getItemRenderer().renderStatic(huevo, ItemDisplayContext.NONE, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, ms, b, be.getLevel(), 0);
            ms.popPose();
        } else if (be.especie() != null) {
            float alto = Mth.clamp((be.genoma() + be.relleno()) / 100f, 0.12f, 1);
            ms.pushPose();
            ms.translate(X / 16, 11.4f / 16, Z / 16);
            ms.mulPose(Axis.YP.rotationDegrees(t * (st.getValue(MaquinaGranjaBlock.ACTIVA) ? 7 : 1.5f)));
            ms.scale(1, alto, 1);
            JurasicoPartials.poner(JurasicoPartials.HELICE, 0, 0, 0, ms, b, net.minecraft.client.renderer.Sheets.cutoutBlockSheet(), LightTexture.FULL_BRIGHT, claro(be.especie().color));
            ms.popPose();
        }
        JurasicoPartials.poner(JurasicoPartials.TUBO, X, 11, Z, ms, b, Vidrio.CRISTAL, l, 0xFFFFFF);
        ms.popPose();
    }

    /** El mismo color, más vivo: dentro del tubo tiene que verse. */
    static int claro(int c) {
        int r = c >> 16 & 255, g = c >> 8 & 255, a = c & 255, m = Math.max(r, Math.max(g, a));
        return r * 255 / m << 16 | g * 255 / m << 8 | a * 255 / m;
    }

    @Override
    public AABB getRenderBoundingBox(SecuenciadorBlockEntity be) {
        return new AABB(be.getBlockPos()).expandTowards(0, 1, 0);
    }
}
