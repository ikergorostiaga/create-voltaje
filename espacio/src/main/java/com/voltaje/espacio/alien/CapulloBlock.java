package com.voltaje.espacio.alien;

import java.util.function.Supplier;

import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** El capullo real: late cada vez más deprisa cuando se acerca alguien, y al final sale la reina. */
public class CapulloBlock extends Block implements IBE<CapulloBlockEntity> {

    private static final VoxelShape FORMA = Block.box(1, 0, 1, 15, 16, 15);
    private final Supplier<BlockEntityType<? extends CapulloBlockEntity>> tipo;

    public CapulloBlock(Properties properties, Supplier<BlockEntityType<? extends CapulloBlockEntity>> tipo) {
        super(properties);
        this.tipo = tipo;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return FORMA;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player p, BlockHitResult hit) {
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, CapulloBlockEntity::despertar);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void attack(BlockState state, Level level, BlockPos pos, Player p) {
        if (!level.isClientSide && !p.isCreative())
            withBlockEntityDo(level, pos, CapulloBlockEntity::despertar);
    }

    @Override
    public Class<CapulloBlockEntity> getBlockEntityClass() {
        return CapulloBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CapulloBlockEntity> getBlockEntityType() {
        return tipo.get();
    }
}
