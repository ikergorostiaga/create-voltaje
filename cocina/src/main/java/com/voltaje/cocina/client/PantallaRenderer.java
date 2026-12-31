package com.voltaje.cocina.client;

import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import com.voltaje.cocina.sala.CajaBlockEntity;
import com.voltaje.cocina.sala.CajaBlockEntity.Pedido;
import com.voltaje.cocina.sala.MuebleBlock;
import com.voltaje.cocina.sala.PantallaBlockEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.AABB;

/** La pantalla de pedidos: una tarjeta por cada uno que espera, con su plato, su mesa y la paciencia que le queda. */
public class PantallaRenderer extends SafeBlockEntityRenderer<PantallaBlockEntity> {

    private static final int CABEN = 8;

    public PantallaRenderer(BlockEntityRendererProvider.Context c) {
    }

    /** Verde, naranja o rojo, según la paciencia que quede. */
    static int color(float paciencia) {
        return paciencia > 0.55f ? 0xFF6FE08A : paciencia > 0.25f ? 0xFFFFB84A : 0xFFFF5A4A;
    }

    @Override
    protected void renderSafe(PantallaBlockEntity be, float pt, PoseStack ms, MultiBufferSource b, int luz, int tapa) {
        if (be.getLevel() == null)
            return;
        CajaBlockEntity c = be.demo != null ? null : be.caja();
        List<Pedido> l = be.demo != null ? be.demo : c == null || !c.enMarcha() && c.pedidos().isEmpty() ? null : c.pedidos();
        ms.pushPose();
        ms.translate(0.5, 0.56, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(-be.getBlockState().getValue(MuebleBlock.FRENTE).toYRot()));
        ms.translate(0, 0, -5.85 / 16);
        if (l == null || l.isEmpty()) {
            Letrero.poner(ms, b, l != null ? "Sin pedidos" : c == null ? "Sin caja registradora cerca" : "Cerrado", 0.013f, 1.6f, 0xFF6C7884);
            ms.popPose();
            return;
        }
        float t = Minecraft.getInstance().level == null ? 0 : (be.getLevel().getGameTime() % 24000) + pt;
        int n = Math.min(CABEN, l.size());
        for (int i = 0; i < n; i++) {
            Pedido p = l.get(i);
            float x = -0.69f + i % 4 * 0.46f, y = i < 4 ? 0.21f : -0.21f, q = p.paciencia() / 100f;
            boolean prisa = q < 0.25f && Mth.sin(t * 0.5f) > 0;
            CocinaPartials.cuadro(ms, b, x - 0.215f, y - 0.195f, x + 0.215f, y + 0.195f, 0, p.critico() ? 0xFF6A4A14 : prisa ? 0xFF5A1A14 : 0xFF1E2A36);
            CocinaPartials.cuadro(ms, b, x - 0.195f, y - 0.175f, x + 0.195f, y - 0.135f, 0.003f, 0xFF0A0E14);
            CocinaPartials.cuadro(ms, b, x - 0.195f, y - 0.175f, x - 0.195f + 0.39f * q, y - 0.135f, 0.006f, color(q));
            ms.pushPose();
            ms.translate(x - 0.075, y + 0.03, 0.02);
            ms.scale(0.25f, 0.25f, 0.004f);
            Minecraft mc = Minecraft.getInstance();
            mc.getItemRenderer().renderStatic(p.plato().hecho(3), ItemDisplayContext.GUI, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, ms, b, mc.level, 0);
            ms.popPose();
            ms.pushPose();
            ms.translate(x + 0.125, y + 0.075, 0.008);
            Letrero.poner(ms, b, p.critico() ? "★" : "Mesa", 0.0065f, 0.17f, p.critico() ? 0xFFFFD24A : 0xFF9AA8B4);
            ms.translate(0, -0.09, 0);
            Letrero.poner(ms, b, String.valueOf(p.mesa()), 0.015f, 0.16f, 0xFFFFFFFF);
            ms.popPose();
        }
        ms.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(PantallaBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(0.6, 0.2, 0.6);
    }
}
