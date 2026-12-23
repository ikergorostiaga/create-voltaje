package com.voltaje.defensa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.defensa.puente.PuenteBlock;
import com.voltaje.defensa.puente.PuenteBlockEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** El puente girando sobre su bisagra, o ya levantado. */
public class PuenteRenderer implements BlockEntityRenderer<PuenteBlockEntity> {

    /** Dónde está el eje: a media altura del tablero y metido 3 píxeles desde atrás, para que de pie quede pegado al muro. */
    private static final float EJE_Y = 13 / 16f, EJE_Z = 3 / 16f;

    public PuenteRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(PuenteBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        if (!be.dibujar() || be.getLevel() == null || !(be.getBlockState().getBlock() instanceof PuenteBlock))
            return;
        Direction d = be.getBlockState().getValue(PuenteBlock.FACING);
        BlockPos base = be.getBlockPos();
        float k = be.alzado(pt);
        // de pie se encoge un pelín, para no asomar por encima del hueco
        float largo = be.getLargo(), encoge = Mth.lerp(k, 1, (largo - 10 / 16f) / largo);
        BlockRenderDispatcher dibujante = Minecraft.getInstance().getBlockRenderer();
        // el modelo se gira como el bloque (norte = sin girar): delante es -z
        int vueltas = (int) d.toYRot() + 180;
        for (int fila = 0; fila < be.getLargo(); fila++)
            for (int col = 0; col < be.getAncho(); col++) {
                BlockPos p = base.relative(d.getClockWise(), col).relative(d, fila);
                BlockState st = be.getLevel().getBlockState(p);
                if (!(st.getBlock() instanceof PuenteBlock))
                    continue;
                BlockPos donde = k < 0.5f ? p.above() : base.relative(d.getClockWise(), col).relative(d).above(Math.max(1, fila));
                int luz = LevelRenderer.getLightColor(be.getLevel(), donde);
                ms.pushPose();
                ms.translate(0.5, 0, 0.5);
                ms.mulPose(Axis.YP.rotationDegrees(-vueltas));
                // aquí el puente va hacia -z y las columnas hacia +x
                ms.translate(col, EJE_Y, 0.5 - EJE_Z);
                ms.mulPose(Axis.XP.rotationDegrees(90 * k));
                ms.scale(1, 1, encoge);
                ms.translate(0, -EJE_Y, -0.5 + EJE_Z - fila);
                // el modelo del bloque ya viene girado: se deshace para dibujarlo mirando al norte
                ms.mulPose(Axis.YP.rotationDegrees(vueltas));
                ms.translate(-0.5, 0, -0.5);
                dibujante.getModelRenderer().renderModel(ms.last(), buffer.getBuffer(RenderType.cutout()), st, dibujante.getBlockModel(st.setValue(PuenteBlock.ALZADO, false)), 1f, 1f, 1f, luz, overlay);
                ms.popPose();
            }
    }

    @Override
    public boolean shouldRenderOffScreen(PuenteBlockEntity be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 96;
    }

    @Override
    public AABB getRenderBoundingBox(PuenteBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(PuenteBlockEntity.LARGO);
    }
}
