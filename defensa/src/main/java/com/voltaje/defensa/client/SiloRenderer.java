package com.voltaje.defensa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.defensa.silo.SiloBlock;
import com.voltaje.defensa.silo.SiloBlockEntity;
import com.voltaje.defensa.silo.TipoMisil;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/** Lo que se mueve en el silo al lanzar: las dos hojas de la compuerta y el misil, que espera dentro. */
public class SiloRenderer implements BlockEntityRenderer<SiloBlockEntity> {

    public SiloRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(SiloBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        int cuenta = be.getCuenta();
        if (cuenta < SiloBlockEntity.ABRE)
            return;
        float abre = be.apertura(pt);
        Direction dentro = be.getBlockState().getValue(SiloBlock.FACING).getOpposite();
        BlockPos techo = be.techo();
        int luz = be.getLevel() == null ? light : LevelRenderer.getLightColor(be.getLevel(), techo.above());
        ms.pushPose();
        ms.translate(dentro.getStepX() + 0.5, 0, dentro.getStepZ() + 0.5);
        // el misil, hasta que sale el de verdad
        if (cuenta < SiloBlockEntity.SALE) {
            ms.pushPose();
            ms.translate(0, 1 - be.getAbajo(), 0);
            float tiembla = cuenta > SiloBlockEntity.SALE - 25 ? 0.012f : 0;
            ms.translate(Mth.sin((cuenta + pt) * 7) * tiembla, 0, Mth.cos((cuenta + pt) * 9) * tiembla);
            misil(TipoMisil.de(be.getVueloCabeza()), ms, buffer, luz, overlay);
            if (cuenta > SiloBlockEntity.SALE - 25) {
                ms.translate(0, 0.1, 0);
                Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), 1.6f, 1f, 0.5f, 0.15f, (cuenta + pt - SiloBlockEntity.SALE + 25) / 25);
            }
            ms.popPose();
        }
        ms.translate(0, be.getArriba() + 1, 0);
        for (int i = 0; i < 2; i++) {
            ms.pushPose();
            ms.mulPose(Axis.YP.rotationDegrees(180 * i));
            ms.translate(0.5, 0, 0);
            ms.mulPose(Axis.ZP.rotationDegrees(-112 * abre));
            PiezasRenderer.pieza(DefensaPartials.SILO_HOJA, ms, buffer, luz, overlay);
            ms.popPose();
        }
        // las luces de aviso, que giran
        if (abre > 0) {
            float a = 0.5f + 0.5f * Mth.sin((cuenta + pt) * 0.6f);
            for (int i = 0; i < 4; i++) {
                ms.pushPose();
                ms.translate(i % 2 == 0 ? 1.35 : -1.35, 0.12, i < 2 ? 1.35 : -1.35);
                Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), 0.7f, 1f, 0.25f, 0.1f, i % 3 == 0 ? a : 1 - a);
                ms.popPose();
            }
        }
        ms.popPose();
    }

    /** El misil de pie, con la base en el origen. */
    static void misil(TipoMisil t, PoseStack ms, MultiBufferSource buffer, int luz, int overlay) {
        ms.pushPose();
        ms.translate(0, 1.5, 0);
        PiezasRenderer.pieza(switch (t) {
            case EXPLOSIVA -> DefensaPartials.MISIL_EXPLOSIVO;
            case INCENDIARIA -> DefensaPartials.MISIL_INCENDIARIO;
            case NUCLEAR -> DefensaPartials.MISIL_NUCLEAR;
        }, ms, buffer, luz, overlay);
        ms.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(SiloBlockEntity be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 128;
    }

    @Override
    public AABB getRenderBoundingBox(SiloBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(8);
    }
}
