package com.voltaje.defensa.silo;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** La compuerta de arriba del silo. La abre y la cierra el controlador; abierta, es un hueco por el que se puede caer. */
public class CompuertaSiloBlock extends Block {

    public static final BooleanProperty FORMADA = BooleanProperty.create("formada");
    public static final BooleanProperty ABIERTA = BooleanProperty.create("abierta");
    private static final VoxelShape HUECO = Shapes.or(box(0, 0, 0, 1, 16, 16), box(15, 0, 0, 16, 16, 16), box(1, 0, 0, 15, 16, 1), box(1, 0, 15, 15, 16, 16));

    public CompuertaSiloBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FORMADA, false).setValue(ABIERTA, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FORMADA, ABIERTA);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(ABIERTA) ? HUECO : Shapes.block();
    }
}
