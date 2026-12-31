package com.voltaje.cocina.sala;

import com.simibubi.create.AllItems;
import com.simibubi.create.foundation.block.IBE;
import com.voltaje.cocina.CocinaBlockEntities;
import com.voltaje.cocina.carta.PlatoItem;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Una mesa con su mantel, para hasta cuatro sillas. */
public class MesaBlock extends Block implements IBE<MesaBlockEntity> {

    public static final EnumProperty<DyeColor> COLOR = SillaBlock.COLOR;
    private static final VoxelShape FORMA = Shapes.or(Block.box(0, 12, 0, 16, 15, 16), Block.box(6, 0, 6, 10, 12, 10));

    public MesaBlock(Properties p) {
        super(p);
        registerDefaultState(defaultBlockState().setValue(COLOR, DyeColor.RED));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(COLOR);
    }

    @Override
    protected VoxelShape getShape(BlockState st, BlockGetter l, BlockPos p, CollisionContext c) {
        return FORMA;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack s, BlockState st, Level l, BlockPos pos, Player p, InteractionHand mano, BlockHitResult hit) {
        if (AllItems.WRENCH.isIn(s) || mano != InteractionHand.MAIN_HAND)
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (s.getItem() instanceof DyeItem t && st.getValue(COLOR) != t.getDyeColor()) {
            if (!l.isClientSide) {
                l.setBlockAndUpdate(pos, st.setValue(COLOR, t.getDyeColor()));
                s.consume(1, p);
            }
            return ItemInteractionResult.sidedSuccess(l.isClientSide);
        }
        if (s.getItem() instanceof PlatoItem && l.getBlockEntity(pos) instanceof MesaBlockEntity m) {
            if (!l.isClientSide)
                m.servir(p, s);
            return ItemInteractionResult.sidedSuccess(l.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState st, Level l, BlockPos pos, Player p, BlockHitResult hit) {
        if (!(l.getBlockEntity(pos) instanceof MesaBlockEntity m) || m.sucios() == 0)
            return InteractionResult.PASS;
        if (!l.isClientSide)
            m.recoger(p);
        return InteractionResult.sidedSuccess(l.isClientSide);
    }

    @Override
    protected void onRemove(BlockState st, Level l, BlockPos pos, BlockState nuevo, boolean mueve) {
        if (!st.is(nuevo.getBlock()) && l.getBlockEntity(pos) instanceof MesaBlockEntity m)
            m.soltar();
        super.onRemove(st, l, pos, nuevo, mueve);
    }

    @Override
    public Class<MesaBlockEntity> getBlockEntityClass() {
        return MesaBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends MesaBlockEntity> getBlockEntityType() {
        return CocinaBlockEntities.MESA.get();
    }
}
