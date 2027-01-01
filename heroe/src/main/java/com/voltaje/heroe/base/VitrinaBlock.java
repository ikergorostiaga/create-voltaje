package com.voltaje.heroe.base;

import com.voltaje.heroe.HeroeBlockEntities;
import com.voltaje.heroe.traje.TrajeItem;
import com.voltaje.mueble.BloqueDosAltos;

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

/** Una vitrina de cristal con luz para lucir un traje. También responde a la llamada. */
public class VitrinaBlock extends BloqueDosAltos<VitrinaBlockEntity> {

    public VitrinaBlock(Properties p) {
        super(p, VitrinaBlockEntity.class, () -> HeroeBlockEntities.VITRINA.get());
    }

    @Override
    protected net.minecraft.world.phys.shapes.VoxelShape getShape(BlockState st, net.minecraft.world.level.BlockGetter l, BlockPos pos, net.minecraft.world.phys.shapes.CollisionContext c) {
        return net.minecraft.world.phys.shapes.Shapes.block();
    }

    @Override
    protected void alQuitar(VitrinaBlockEntity be) {
        ItemStack s = be.sacarTraje();
        if (!s.isEmpty() && be.getLevel() != null)
            Block.popResource(be.getLevel(), be.getBlockPos(), s);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack s, BlockState st, Level l, BlockPos pos, Player p, InteractionHand mano, BlockHitResult hit) {
        if (!(s.getItem() instanceof TrajeItem) || !(l.getBlockEntity(abajo(st, pos)) instanceof VitrinaBlockEntity be))
            return super.useItemOn(s, st, l, pos, p, mano, hit);
        if (!l.isClientSide && be.meterTraje(s))
            s.shrink(1);
        return ItemInteractionResult.sidedSuccess(l.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState st, Level l, BlockPos pos, Player p, BlockHitResult hit) {
        if (!(l.getBlockEntity(abajo(st, pos)) instanceof VitrinaBlockEntity be) || be.traje().isEmpty())
            return InteractionResult.PASS;
        if (!l.isClientSide)
            be.coger(p);
        return InteractionResult.sidedSuccess(l.isClientSide);
    }
}
