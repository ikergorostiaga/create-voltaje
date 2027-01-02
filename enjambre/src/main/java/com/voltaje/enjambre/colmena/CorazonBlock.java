package com.voltaje.enjambre.colmena;

import com.voltaje.enjambre.EnjambreBlockEntities;
import com.voltaje.generador.BloqueConBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** El corazón de la colmena rival. Mientras late no hay quien lo rompa: hay que vencer a la reina. */
public class CorazonBlock extends BloqueConBE<CorazonBlockEntity> {

    public static final BooleanProperty LATE = BooleanProperty.create("late");
    /** Lo hemos conquistado: late con nuestra luz. */
    public static final BooleanProperty NUESTRO = BooleanProperty.create("nuestro");

    public CorazonBlock(Properties p) {
        super(p, CorazonBlockEntity.class, () -> EnjambreBlockEntities.CORAZON.get(), Block.box(2, 0, 2, 14, 16, 14));
        registerDefaultState(defaultBlockState().setValue(LATE, true).setValue(NUESTRO, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        super.createBlockStateDefinition(b.add(LATE, NUESTRO));
    }

    @Override
    protected float getDestroyProgress(BlockState st, Player p, BlockGetter l, BlockPos q) {
        return st.getValue(LATE) && !st.getValue(NUESTRO) ? 0 : super.getDestroyProgress(st, p, l, q);
    }

    @Override
    protected void attack(BlockState st, Level l, BlockPos q, Player p) {
        if (!l.isClientSide && st.getValue(LATE) && !st.getValue(NUESTRO) && l.getBlockEntity(q) instanceof CorazonBlockEntity be)
            be.despertar(p);
    }
}
