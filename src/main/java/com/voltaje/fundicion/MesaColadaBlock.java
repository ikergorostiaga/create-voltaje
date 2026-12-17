package com.voltaje.fundicion;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import com.voltaje.VoltajeBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Mesa de colada: le entra metal fundido (por tubería o caño de Create) y lo enfría en lingotes. */
public class MesaColadaBlock extends Block implements IBE<MesaColadaBlockEntity>, IWrenchable {

    private static final VoxelShape FORMA = Block.box(0, 0, 0, 16, 10, 16);

    public MesaColadaBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return FORMA;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, be -> be.recoger(player));
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()))
            withBlockEntityDo(level, pos, MesaColadaBlockEntity::soltar);
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public Class<MesaColadaBlockEntity> getBlockEntityClass() {
        return MesaColadaBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends MesaColadaBlockEntity> getBlockEntityType() {
        return VoltajeBlockEntityTypes.MESA_COLADA.get();
    }
}
