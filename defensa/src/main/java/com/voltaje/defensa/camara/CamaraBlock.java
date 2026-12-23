package com.voltaje.defensa.camara;

import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.voltaje.defensa.BloqueDefensa;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** La cámara de vigilancia: se pone en una pared, en el techo o en el suelo. El nombre que le des en el yunque sale en el monitor. */
public class CamaraBlock extends BloqueDefensa<CamaraBlockEntity> {

    public static final DirectionProperty FACING = BlockStateProperties.FACING;
    private static final VoxelShape[] FORMAS = {
            Block.box(4, 5, 4, 12, 16, 12), Block.box(4, 0, 4, 12, 11, 12), Block.box(4, 4, 5, 12, 13, 16),
            Block.box(4, 4, 0, 12, 13, 11), Block.box(5, 4, 4, 16, 13, 12), Block.box(0, 4, 4, 11, 13, 12) };

    public CamaraBlock(Properties p, Supplier<BlockEntityType<? extends CamaraBlockEntity>> tipo) {
        super(p, CamaraBlockEntity.class, tipo, null);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING);
    }

    /** Mira hacia fuera de la cara en la que se pone. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getClickedFace());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return FORMAS[state.getValue(FACING).get3DDataValue()];
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity quien, ItemStack stack) {
        super.setPlacedBy(level, pos, state, quien, stack);
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof CamaraBlockEntity c && stack.has(DataComponents.CUSTOM_NAME))
            c.setNombre(stack.getHoverName().getString());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation r) {
        return state.setValue(FACING, r.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror m) {
        return state.rotate(m.getRotation(state.getValue(FACING)));
    }
}
