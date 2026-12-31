package com.voltaje.cocina.robot;

import com.simibubi.create.AllItems;
import com.voltaje.cocina.AparatoBlock;
import com.voltaje.cocina.CocinaBlockEntities;
import com.voltaje.cocina.CocinaItems;
import com.voltaje.cocina.carta.PlatoItem;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** El pase: los platos se dejan y se cogen con la mano, sin pantalla. */
public class PaseBlock extends AparatoBlock<PaseBlockEntity> {

    public PaseBlock(Properties p) {
        super(p, PaseBlockEntity.class, () -> CocinaBlockEntities.PASE.get(), Block.box(0, 0, 0, 16, 16, 16));
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack s, BlockState st, Level l, BlockPos pos, Player p, InteractionHand mano, BlockHitResult hit) {
        if (AllItems.WRENCH.isIn(s) || mano != InteractionHand.MAIN_HAND || !(s.getItem() instanceof PlatoItem) && !s.is(CocinaItems.PLATO.get()) || !(l.getBlockEntity(pos) instanceof PaseBlockEntity b))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!l.isClientSide)
            b.con(p, s);
        return ItemInteractionResult.sidedSuccess(l.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState st, Level l, BlockPos pos, Player p, BlockHitResult hit) {
        if (!(l.getBlockEntity(pos) instanceof PaseBlockEntity b) || !p.getMainHandItem().isEmpty())
            return InteractionResult.PASS;
        if (!l.isClientSide)
            b.usar(p);
        return InteractionResult.sidedSuccess(l.isClientSide);
    }

    @Override
    protected void onRemove(BlockState st, Level l, BlockPos pos, BlockState nuevo, boolean mueve) {
        if (!st.is(nuevo.getBlock()) && l.getBlockEntity(pos) instanceof PaseBlockEntity b)
            b.soltar();
        super.onRemove(st, l, pos, nuevo, mueve);
    }
}
