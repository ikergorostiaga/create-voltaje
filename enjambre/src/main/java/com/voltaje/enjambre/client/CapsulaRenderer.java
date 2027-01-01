package com.voltaje.enjambre.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import com.voltaje.enjambre.llegada.CapsulaBlock;
import com.voltaje.enjambre.llegada.CapsulaBlockEntity;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/** La cápsula estrellada: ladeada y medio enterrada, con la tapa a un lado y la luz latiendo según la masa que guarda. */
public class CapsulaRenderer extends SafeBlockEntityRenderer<CapsulaBlockEntity> {

    public CapsulaRenderer(BlockEntityRendererProvider.Context c) {
    }

    @Override
    protected void renderSafe(CapsulaBlockEntity be, float pt, PoseStack ms, MultiBufferSource b, int luz, int tapa) {
        int l = be.isVirtual() || be.getLevel() == null ? LightTexture.FULL_BRIGHT : LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().above());
        float t = be.ticks + pt, late = 0.35f + 0.35f * Math.min(1, be.masa / 60) + 0.25f * Mth.sin(t * 0.09f);
        ms.pushPose();
        ms.translate(0.5, 0, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(180 - be.getBlockState().getValue(CapsulaBlock.FRENTE).toYRot()));
        ms.pushPose();
        ms.translate(0, -0.35, 0.1);
        ms.mulPose(Axis.XP.rotationDegrees(-16));
        ms.mulPose(Axis.ZP.rotationDegrees(9));
        EnjambrePartials.dibujar(EnjambrePartials.CASCO, ms, b, l, be.caliente > 0 ? 0xFFE0D0 : 0xFFFFFF);
        EnjambrePartials.dibujar(EnjambrePartials.LUCES, ms, b, LightTexture.FULL_BRIGHT, Celulas.mezcla(0xFFFFFF, late));
        // la masa que guarda, como un charco vivo dentro
        float hay = Mth.clamp(be.masa / CapsulaBlockEntity.CABE, 0, 1);
        if (be.masa > 1)
            for (int i = 0; i < 26 + 60 * hay; i++) {
                float a = Celulas.azar(i, 1) * 6.28f + t * 0.02f * (Celulas.azar(i, 2) - 0.3f), r = 0.42f * Mth.sqrt(Celulas.azar(i, 3)), y = 0.62f + 0.75f * hay * Celulas.azar(i, 4) + 0.04f * Mth.sin(t * 0.13f + i);
                boolean brilla = i % 5 == 0;
                Celulas.cubo(b.getBuffer(Celulas.tipo()), ms.last(), Mth.cos(a) * r, y, Mth.sin(a) * r, 0.1f + 0.06f * Celulas.azar(i, 5), brilla ? Celulas.LUZ + i % 4 : Celulas.METAL + i % 8, brilla ? Celulas.mezcla(0x3CE8FF, 0.9f) : 0xFFFFFFFF,
                        brilla ? LightTexture.FULL_BRIGHT : l);
            }
        ms.translate(0, 1.15, 0);
        LuzEnjambre.cruz(b.getBuffer(LuzEnjambre.BRILLO), ms.last().pose(), 0.9f + 0.1f * Mth.sin(t * 0.09f), 0.2f, 0.85f, 0.95f, late * 0.6f);
        ms.popPose();
        // la tapa salió disparada
        ms.translate(1.35, 0.05, -1.25);
        ms.mulPose(Axis.YP.rotationDegrees(35));
        ms.mulPose(Axis.XP.rotationDegrees(-78));
        EnjambrePartials.dibujar(EnjambrePartials.TAPA, ms, b, l, 0xFFFFFF);
        ms.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(CapsulaBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(2.5);
    }
}
