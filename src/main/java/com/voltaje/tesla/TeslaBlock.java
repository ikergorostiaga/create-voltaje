package com.voltaje.tesla;

import com.simibubi.create.foundation.block.IBE;
import com.voltaje.VoltajeBlockEntityTypes;
import com.voltaje.gui.AbrirGui;
import com.voltaje.gui.TipoGui;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;


import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Bobina Tesla: gasta mucha energía para lanzar rayos a los monstruos cercanos
 * y carga los objetos eléctricos (de otros mods) de los jugadores que estén cerca.
 * Con señal de redstone se apaga.
 */
public class TeslaBlock extends Block implements IBE<TeslaBlockEntity> {

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(1, 0, 1, 15, 4, 15),
            Block.box(5, 4, 5, 11, 11, 11),
            Block.box(3, 11, 3, 13, 16, 13));

    public TeslaBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    /** Con la llave inglesa de Create se gira; con cualquier otra cosa se abre la pantalla. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (AbrirGui.esLlave(stack))
            return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hitResult) {
        if (!level.isClientSide)
            AbrirGui.abrir(player, level.getBlockEntity(pos), TipoGui.TESLA);
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()))
            withBlockEntityDo(level, pos, TeslaBlockEntity::dropContents);
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public Class<TeslaBlockEntity> getBlockEntityClass() {
        return TeslaBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends TeslaBlockEntity> getBlockEntityType() {
        return VoltajeBlockEntityTypes.TESLA.get();
    }
}
