package com.voltaje.espacio.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import com.voltaje.espacio.alien.CapulloBlockEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/** El capullo real: mucho más grande que su bloque, late y por dentro se ve la luz de la reina. */
public class CapulloRenderer extends SafeBlockEntityRenderer<CapulloBlockEntity> {

    public CapulloRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    protected void renderSafe(CapulloBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int luz, int capa) {
        float t = Mth.lerp(pt, be.faseAntes, be.fase), late = Mth.sin(t), prisa = be.despierta < 0 ? 0 : Math.min(1, be.despierta / (float) CapulloBlockEntity.TARDA);
        ms.pushPose();
        ms.translate(0.5, 0, 0.5);
        ms.translate(Mth.sin(t * 7) * 0.04f * prisa, 0, Mth.cos(t * 9) * 0.04f * prisa);
        float gordo = 1 + late * (0.035f + 0.06f * prisa) + 0.12f * prisa;
        ms.scale(gordo, 1 + late * 0.02f, gordo);
        Dibujo.poner(EspacioPartials.CAPULLO, ms, buffer, luz, 8, -16, 8);
        Dibujo.poner(EspacioPartials.CAPULLO_VENAS, ms, buffer, net.minecraft.client.renderer.LightTexture.FULL_BRIGHT, 8, -16, 8);
        ms.translate(0, 1.5, 0);
        Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), 2.1f + 0.3f * late, 0.45f + 0.5f * prisa, 0.95f - 0.4f * prisa, 0.75f, 0.35f + 0.12f * late + 0.3f * prisa);
        ms.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(CapulloBlockEntity be) {
        BlockPos p = be.getBlockPos();
        return new AABB(p).inflate(1.5).expandTowards(0, 3, 0);
    }
}
