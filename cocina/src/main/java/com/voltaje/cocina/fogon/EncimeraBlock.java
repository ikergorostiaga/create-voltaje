package com.voltaje.cocina.fogon;

import com.voltaje.cocina.CocinaBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;

import com.simibubi.create.AllItems;
import com.simibubi.create.foundation.block.IBE;

/** La encimera con su tabla: aquí se corta con el cuchillo y se montan los platos fríos. No gasta energía. */
public class EncimeraBlock extends Block implements IBE<EncimeraBlockEntity> {

    public static final DirectionProperty FRENTE = BlockStateProperties.HORIZONTAL_FACING;

    public EncimeraBlock(Properties p) {
        super(p);
        registerDefaultState(defaultBlockState().setValue(FRENTE, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(FRENTE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext c) {
        return defaultBlockState().setValue(FRENTE, c.getHorizontalDirection().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState st, Rotation r) {
        return st.setValue(FRENTE, r.rotate(st.getValue(FRENTE)));
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack s, BlockState st, Level l, BlockPos pos, Player p, InteractionHand mano, BlockHitResult hit) {
        if (AllItems.WRENCH.isIn(s) || mano != InteractionHand.MAIN_HAND || s.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!(l.getBlockEntity(pos) instanceof EncimeraBlockEntity e) || !e.interesa(s))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!l.isClientSide)
            e.con(p, s);
        return ItemInteractionResult.sidedSuccess(l.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState st, Level l, BlockPos pos, Player p, BlockHitResult hit) {
        if (!(l.getBlockEntity(pos) instanceof EncimeraBlockEntity e) || !p.getMainHandItem().isEmpty())
            return InteractionResult.PASS;
        if (!l.isClientSide)
            e.quitar(p);
        return InteractionResult.sidedSuccess(l.isClientSide);
    }

    @Override
    protected void onRemove(BlockState st, Level l, BlockPos pos, BlockState nuevo, boolean mueve) {
        if (!st.is(nuevo.getBlock()) && l.getBlockEntity(pos) instanceof EncimeraBlockEntity e)
            e.soltar();
        super.onRemove(st, l, pos, nuevo, mueve);
    }

    @Override
    public Class<EncimeraBlockEntity> getBlockEntityClass() {
        return EncimeraBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends EncimeraBlockEntity> getBlockEntityType() {
        return CocinaBlockEntities.ENCIMERA.get();
    }
}
