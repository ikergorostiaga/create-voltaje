package com.voltaje.cocina.fogon;

import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.AllItems;
import com.voltaje.cocina.AparatoBlock;
import com.voltaje.cocina.CocinaBlockEntities;
import com.voltaje.cocina.carta.Puesto;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

/** La cocina, la freidora y el horno: se les echan los ingredientes uno a uno con la mano y se saca el plato a tiempo. */
public class FuegoBlock extends AparatoBlock<FuegoBlockEntity> {

    /** Lo que es siempre; la cocina no tiene: depende de si lleva sartén u olla. */
    @Nullable
    public final Puesto fijo;

    public FuegoBlock(Properties p, @Nullable Puesto fijo, VoxelShape forma) {
        super(p, FuegoBlockEntity.class, () -> CocinaBlockEntities.FUEGO.get(), forma);
        this.fijo = fijo;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack s, BlockState st, Level l, BlockPos pos, Player p, InteractionHand mano, BlockHitResult hit) {
        if (AllItems.WRENCH.isIn(s) || mano != InteractionHand.MAIN_HAND || s.isEmpty() || !(l.getBlockEntity(pos) instanceof FuegoBlockEntity f) || !f.interesa(s))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!l.isClientSide)
            f.con(p, s);
        return ItemInteractionResult.sidedSuccess(l.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState st, Level l, BlockPos pos, Player p, BlockHitResult hit) {
        if (!(l.getBlockEntity(pos) instanceof FuegoBlockEntity f) || !p.getMainHandItem().isEmpty())
            return InteractionResult.PASS;
        if (!l.isClientSide)
            f.vacia(p);
        return InteractionResult.sidedSuccess(l.isClientSide);
    }

    @Override
    protected void onRemove(BlockState st, Level l, BlockPos pos, BlockState nuevo, boolean mueve) {
        if (!st.is(nuevo.getBlock()) && l.getBlockEntity(pos) instanceof FuegoBlockEntity f)
            f.soltar();
        super.onRemove(st, l, pos, nuevo, mueve);
    }
}
