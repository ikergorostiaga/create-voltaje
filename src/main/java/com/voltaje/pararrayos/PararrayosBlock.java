package com.voltaje.pararrayos;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import com.voltaje.VoltajeBlockEntityTypes;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * Pararrayos eléctrico: se pone DEBAJO de un pararrayos normal de Minecraft.
 * Cada rayo que cae en el pararrayos se guarda aquí como FE. En las tormentas atrae rayos.
 */
public class PararrayosBlock extends Block implements IWrenchable, IBE<PararrayosBlockEntity> {

    /** true si tiene energía guardada (los tubos brillan). */
    public static final BooleanProperty CARGADO = BooleanProperty.create("cargado");

    public PararrayosBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(CARGADO, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CARGADO);
    }

    public static int lightFor(BlockState state) {
        return state.getValue(CARGADO) ? 7 : 0;
    }

    @Override
    public Class<PararrayosBlockEntity> getBlockEntityClass() {
        return PararrayosBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PararrayosBlockEntity> getBlockEntityType() {
        return VoltajeBlockEntityTypes.PARARRAYOS.get();
    }
}
