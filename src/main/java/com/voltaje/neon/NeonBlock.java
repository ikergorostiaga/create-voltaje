package com.voltaje.neon;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import com.voltaje.VoltajeBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Tubo de neón: se enciende con energía (1 FE/t) y se la pasa a los tubos de neón que toque,
 * así que un letrero entero necesita un solo cable. Se coloca como los troncos (en el eje de la cara).
 */
public class NeonBlock extends Block implements IBE<NeonBlockEntity>, IWrenchable {

    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.AXIS;
    public static final BooleanProperty ENCENDIDO = BooleanProperty.create("encendido");
    private static final VoxelShape X = Block.box(0, 5, 5, 16, 11, 11);
    private static final VoxelShape Y = Block.box(5, 0, 5, 11, 16, 11);
    private static final VoxelShape Z = Block.box(5, 5, 0, 11, 11, 16);

    public final DyeColor color;

    public NeonBlock(Properties properties, DyeColor color) {
        super(properties);
        this.color = color;
        registerDefaultState(defaultBlockState().setValue(AXIS, Direction.Axis.Y).setValue(ENCENDIDO, false));
    }

    public static int luz(BlockState state) {
        return state.getValue(ENCENDIDO) ? 13 : 0;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS, ENCENDIDO);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(AXIS, context.getClickedFace().getAxis());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rot) {
        if (rot == Rotation.CLOCKWISE_90 || rot == Rotation.COUNTERCLOCKWISE_90) {
            Direction.Axis a = state.getValue(AXIS);
            if (a == Direction.Axis.X)
                return state.setValue(AXIS, Direction.Axis.Z);
            if (a == Direction.Axis.Z)
                return state.setValue(AXIS, Direction.Axis.X);
        }
        return state;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(AXIS)) {
            case X -> X;
            case Y -> Y;
            case Z -> Z;
        };
    }

    @Override
    public Class<NeonBlockEntity> getBlockEntityClass() {
        return NeonBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends NeonBlockEntity> getBlockEntityType() {
        return VoltajeBlockEntityTypes.NEON.get();
    }
}
