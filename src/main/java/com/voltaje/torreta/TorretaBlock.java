package com.voltaje.torreta;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import com.voltaje.VoltajeBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Torreta láser: dispara un rayo a los monstruos que tenga a la vista. Cada disparo gasta energía.
 * La cabeza (que gira hacia el objetivo) la dibuja {@link com.voltaje.client.TorretaRenderer}.
 * Con redstone se apaga. Clic derecho: dice cómo está.
 */
public class TorretaBlock extends Block implements IBE<TorretaBlockEntity>, IWrenchable {

    private static final VoxelShape FORMA = Shapes.or(Block.box(1, 0, 1, 15, 3, 15), Block.box(4, 3, 4, 12, 9, 12),
            Block.box(4, 9, 4, 12, 15, 12));

    public TorretaBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return FORMA;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        return stack.isEmpty() ? ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
                : ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, be -> player.displayClientMessage(be.resumen(), true));
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public Class<TorretaBlockEntity> getBlockEntityClass() {
        return TorretaBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends TorretaBlockEntity> getBlockEntityType() {
        return VoltajeBlockEntityTypes.TORRETA.get();
    }
}
