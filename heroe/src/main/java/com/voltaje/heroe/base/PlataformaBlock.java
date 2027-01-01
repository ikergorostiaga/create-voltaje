package com.voltaje.heroe.base;

import com.voltaje.VoltajeItems;
import com.voltaje.heroe.AparatoBlock;
import com.voltaje.heroe.HeroeBlockEntities;
import com.voltaje.heroe.traje.ModuloItem;
import com.voltaje.heroe.traje.TrajeItem;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** La Plataforma de montaje: un podio con cuatro brazos que te ponen el traje pieza a pieza. También lo guarda, lo carga, lo arregla y lo pinta. */
public class PlataformaBlock extends AparatoBlock<PlataformaBlockEntity> {

    public PlataformaBlock(Properties p) {
        super(p, PlataformaBlockEntity.class, () -> HeroeBlockEntities.PLATAFORMA.get(), Block.box(0, 0, 0, 16, 4, 16));
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack s, BlockState st, Level l, BlockPos pos, Player p, InteractionHand mano, BlockHitResult hit) {
        if ((s.getItem() instanceof TrajeItem || s.getItem() instanceof ModuloItem || s.is(VoltajeItems.LINGOTE_ACERO.get())) && l.getBlockEntity(pos) instanceof PlataformaBlockEntity be) {
            if (!l.isClientSide)
                be.meter(p, s);
            return ItemInteractionResult.sidedSuccess(l.isClientSide);
        }
        return super.useItemOn(s, st, l, pos, p, mano, hit);
    }

    @Override
    protected void onRemove(BlockState st, Level l, BlockPos pos, BlockState nuevo, boolean mueve) {
        if (!st.is(nuevo.getBlock()) && l.getBlockEntity(pos) instanceof PlataformaBlockEntity be)
            be.alRomper();
        super.onRemove(st, l, pos, nuevo, mueve);
    }
}
