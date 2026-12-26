package com.voltaje.gigante;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.voltaje.VoltajeBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DirectionProperty;

/**
 * Una máquina que ocupa muchos bloques y se pone de una vez. Lo implementa el bloque que manda; en los demás huecos van piezas
 * invisibles ({@link PiezaBlock}) que le pasan los clics, los cables y los golpes. El bloque tiene que llamar a {@link #cabe} al
 * ponerlo, a {@link #montar} en onPlace y a {@link #desmontar} en onRemove.
 */
public interface Gigante {

    DirectionProperty FRENTE = HorizontalDirectionalBlock.FACING;

    Planta planta();

    /** Si hay sitio para todo; si no, se lo dice al jugador. */
    default boolean cabe(BlockPlaceContext ctx, Direction frente) {
        Level l = ctx.getLevel();
        for (List<BlockPos> lista : List.of(planta().piezas(frente), planta().libres(frente)))
            for (BlockPos d : lista) {
                BlockPos q = ctx.getClickedPos().offset(d);
                if (l.isOutsideBuildHeight(q) || !l.getBlockState(q).canBeReplaced(ctx)) {
                    if (ctx.getPlayer() != null && !l.isClientSide)
                        ctx.getPlayer().displayClientMessage(Component.literal(planta().pide()), true);
                    return false;
                }
            }
        return true;
    }

    default void montar(Level level, BlockPos pos, BlockState st) {
        Direction f = st.getValue(FRENTE);
        for (BlockPos d : planta().piezas(f)) {
            BlockPos q = pos.offset(d);
            if (!level.getBlockState(q).canBeReplaced())
                continue;
            level.setBlock(q, VoltajeBlocks.PIEZA_GIGANTE.getDefaultState().setValue(PiezaBlock.MEDIA, planta().media(d, f)), Block.UPDATE_ALL);
            if (level.getBlockEntity(q) instanceof PiezaBlockEntity e)
                e.ponerBase(d);
        }
    }

    default void desmontar(Level level, BlockPos pos, BlockState st) {
        for (BlockPos d : planta().piezas(st.getValue(FRENTE)))
            if (level.getBlockEntity(pos.offset(d)) instanceof PiezaBlockEntity e && pos.equals(e.base()))
                level.removeBlock(pos.offset(d), false);
    }

    /** Si le llega corriente de redstone por cualquiera de sus bloques. */
    default boolean senal(Level level, BlockPos pos, BlockState st) {
        if (level.hasNeighborSignal(pos))
            return true;
        for (BlockPos d : planta().piezas(st.getValue(FRENTE)))
            if (level.hasNeighborSignal(pos.offset(d)))
                return true;
        return false;
    }

    /** La máquina que manda en ese sitio, si sigue ahí. */
    @Nullable
    static Gigante en(Level level, @Nullable BlockPos base) {
        return base != null && level.getBlockState(base).getBlock() instanceof Gigante g ? g : null;
    }

    /** Se rompe entera, se rompa por donde se rompa. */
    static void romper(Level level, @Nullable BlockPos base, @Nullable Player p) {
        if (en(level, base) != null)
            level.destroyBlock(base, p == null || !p.isCreative() && p.hasCorrectToolForDrops(level.getBlockState(base)), p);
    }
}
