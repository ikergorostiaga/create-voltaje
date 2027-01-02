package com.voltaje.enjambre.base;

import com.voltaje.enjambre.EnjambreBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidUtil;

/** El manantial, del que también se puede llenar un cubo. */
public class ManantialBlock extends EdificioBlock<ManantialBlockEntity> {

    public ManantialBlock(Properties p) {
        super(p, ManantialBlockEntity.class, () -> EnjambreBlockEntities.MANANTIAL.get(), () -> Edificio.MANANTIAL, 16);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack s, BlockState st, Level l, BlockPos q, Player p, InteractionHand h, BlockHitResult hit) {
        if (!s.isEmpty() && l.getBlockEntity(q) instanceof ManantialBlockEntity e && FluidUtil.getFluidHandler(s).isPresent()) {
            if (!l.isClientSide && FluidUtil.interactWithFluidHandler(p, h, e.tubos))
                e.sendData();
            return ItemInteractionResult.sidedSuccess(l.isClientSide);
        }
        return super.useItemOn(s, st, l, q, p, h, hit);
    }
}
