package com.voltaje.client;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;

import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Dibuja medio eje de Create girando, apuntando hacia la cara de entrada del bloque.
 * Solo se usa si Flywheel (el motor gráfico de Create) está desactivado.
 */
public class EjeGiratorioRenderer<T extends KineticBlockEntity> extends KineticBlockEntityRenderer<T> {

    public EjeGiratorioRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected SuperByteBuffer getRotatedModel(T be, BlockState state) {
        return CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, state);
    }
}
