package com.voltaje.turbina;

import com.voltaje.VoltajeConfig;
import com.voltaje.generador.GeneradorSimple;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;

/**
 * Turbina hidráulica: da energía con el agua que corre a su lado. El agua que cae (una cascada) da mucho más
 * que la que corre por el suelo. El agua quieta (fuentes) no da nada.
 */
public class TurbinaBlockEntity extends GeneradorSimple {

    public TurbinaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 20_000);
    }

    @Override
    protected int calcular() {
        int total = 0;
        for (Direction d : Direction.values()) {
            FluidState f = level.getFluidState(worldPosition.relative(d));
            if (!f.is(FluidTags.WATER) || f.isSource())
                continue;
            boolean cae = f.hasProperty(FlowingFluid.FALLING) && f.getValue(FlowingFluid.FALLING);
            total += cae ? VoltajeConfig.get(VoltajeConfig.TURBINA_FE_CAYENDO) : VoltajeConfig.get(VoltajeConfig.TURBINA_FE_FLUYENDO);
        }
        return total;
    }

    @Override
    protected String nombre() {
        return "Turbina hidráulica";
    }

    @Override
    protected String motivoParado() {
        return "Necesita agua corriendo o cayendo a su lado";
    }
}
