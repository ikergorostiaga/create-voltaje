package com.voltaje.cromo.ciudad.bloque;

import com.simibubi.create.content.equipment.wrench.IWrenchable;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/** Asfalto mojado. Con la llave inglesa se le cambia el dibujo: liso, una raya o un paso de cebra, en los dos sentidos. */
public class AsfaltoBlock extends Block implements IWrenchable {

    public static final IntegerProperty DIBUJO = IntegerProperty.create("dibujo", 0, 4);

    public AsfaltoBlock(Properties p) {
        super(p);
        registerDefaultState(defaultBlockState().setValue(DIBUJO, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(DIBUJO);
    }

    @Override
    public InteractionResult onWrenched(BlockState st, UseOnContext c) {
        if (!c.getLevel().isClientSide) {
            c.getLevel().setBlockAndUpdate(c.getClickedPos(), st.cycle(DIBUJO));
            c.getLevel().playSound(null, c.getClickedPos(), SoundEvents.INK_SAC_USE, SoundSource.BLOCKS, 0.7f, 1);
        }
        return InteractionResult.SUCCESS;
    }
}
