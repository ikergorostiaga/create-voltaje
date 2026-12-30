package com.voltaje.jurasico.parque;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import com.voltaje.gui.AbrirGui;
import com.voltaje.jurasico.JurasicoBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Una pila de comida para dinosaurios: vienen solos cuando tienen hambre y cogen lo que les gusta. */
public class ComederoBlock extends Block implements IBE<ComederoBlockEntity>, IWrenchable {

    public static final DirectionProperty FRENTE = HorizontalDirectionalBlock.FACING;
    private static final VoxelShape FORMA = Block.box(0, 0, 0, 16, 11, 16);

    public ComederoBlock(Properties p) {
        super(p);
        registerDefaultState(defaultBlockState().setValue(FRENTE, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(FRENTE);
    }

    @Override
    protected BlockState rotate(BlockState st, net.minecraft.world.level.block.Rotation r) {
        return st.setValue(FRENTE, r.rotate(st.getValue(FRENTE)));
    }

    @Override
    protected BlockState mirror(BlockState st, net.minecraft.world.level.block.Mirror m) {
        return st.setValue(FRENTE, m.mirror(st.getValue(FRENTE)));
    }

    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext c) {
        return defaultBlockState().setValue(FRENTE, c.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState st, BlockGetter l, BlockPos p, CollisionContext c) {
        return FORMA;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack s, BlockState st, Level l, BlockPos p, Player j, InteractionHand mano, BlockHitResult hit) {
        if (AbrirGui.esLlave(s) || !ComederoBlockEntity.vale(s) || !(l.getBlockEntity(p) instanceof ComederoBlockEntity c))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!l.isClientSide)
            c.meter(j, mano);
        return ItemInteractionResult.sidedSuccess(l.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState st, Level l, BlockPos p, Player j, BlockHitResult hit) {
        if (AbrirGui.esLlave(j.getMainHandItem()))
            return InteractionResult.PASS;
        if (!l.isClientSide && l.getBlockEntity(p) instanceof ComederoBlockEntity c)
            c.abrir(j);
        return InteractionResult.sidedSuccess(l.isClientSide);
    }

    @Override
    protected void onRemove(BlockState st, Level l, BlockPos p, BlockState nuevo, boolean movido) {
        if (!st.is(nuevo.getBlock()) && l.getBlockEntity(p) instanceof ComederoBlockEntity c)
            c.soltar();
        super.onRemove(st, l, p, nuevo, movido);
    }

    @Override
    public Class<ComederoBlockEntity> getBlockEntityClass() {
        return ComederoBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ComederoBlockEntity> getBlockEntityType() {
        return JurasicoBlockEntities.COMEDERO.get();
    }
}
