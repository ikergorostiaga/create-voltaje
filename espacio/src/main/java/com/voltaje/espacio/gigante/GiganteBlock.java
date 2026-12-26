package com.voltaje.espacio.gigante;

import java.util.List;
import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.voltaje.espacio.AparatoBlock;
import com.voltaje.espacio.EspacioBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;

/**
 * Una máquina que ocupa muchos bloques y se pone de una vez. Este es el que manda; en los demás huecos hay piezas invisibles
 * ({@link PiezaBlock}) que le pasan los clics, los cables y los golpes.
 */
public class GiganteBlock<T extends BlockEntity> extends AparatoBlock<T> {

    public static final DirectionProperty FRENTE = HorizontalDirectionalBlock.FACING;

    /** La forma: los huecos que llena, los que tienen que quedar libres, y lo que se dice si no cabe. */
    public interface Planta {
        List<BlockPos> piezas(Direction frente);

        default List<BlockPos> libres(Direction frente) {
            return List.of();
        }

        /** Las que solo llenan la mitad de abajo de su hueco. */
        default boolean media(BlockPos pieza, Direction frente) {
            return false;
        }

        String pide();
    }

    private final Planta planta;

    public GiganteBlock(Properties properties, Class<T> clase, Supplier<BlockEntityType<? extends T>> tipo, Planta planta) {
        super(properties, clase, tipo, null);
        this.planta = planta;
        registerDefaultState(defaultBlockState().setValue(FRENTE, Direction.NORTH));
    }

    public Planta planta() {
        return planta;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FRENTE);
    }

    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockState st = defaultBlockState().setValue(FRENTE, ctx.getHorizontalDirection().getOpposite());
        Level l = ctx.getLevel();
        BlockPos p = ctx.getClickedPos();
        Direction f = st.getValue(FRENTE);
        for (List<BlockPos> lista : List.of(planta.piezas(f), planta.libres(f)))
            for (BlockPos d : lista) {
                BlockPos q = p.offset(d);
                if (l.isOutsideBuildHeight(q) || !l.getBlockState(q).canBeReplaced(ctx)) {
                    if (ctx.getPlayer() != null && !l.isClientSide)
                        ctx.getPlayer().displayClientMessage(Component.literal(planta.pide()), true);
                    return null;
                }
            }
        return st;
    }

    @Override
    protected void onPlace(BlockState st, Level level, BlockPos pos, BlockState antes, boolean movido) {
        super.onPlace(st, level, pos, antes, movido);
        if (level.isClientSide || antes.is(this))
            return;
        Direction f = st.getValue(FRENTE);
        for (BlockPos d : planta.piezas(f)) {
            BlockPos q = pos.offset(d);
            if (!level.getBlockState(q).canBeReplaced())
                continue;
            level.setBlock(q, EspacioBlocks.PIEZA.getDefaultState().setValue(PiezaBlock.MEDIA, planta.media(d, f)), Block.UPDATE_ALL);
            if (level.getBlockEntity(q) instanceof PiezaBlockEntity e)
                e.ponerBase(d);
        }
    }

    @Override
    protected void onRemove(BlockState st, Level level, BlockPos pos, BlockState nuevo, boolean movido) {
        super.onRemove(st, level, pos, nuevo, movido);
        if (level.isClientSide || st.is(nuevo.getBlock()))
            return;
        for (BlockPos d : planta.piezas(st.getValue(FRENTE)))
            if (level.getBlockEntity(pos.offset(d)) instanceof PiezaBlockEntity e && pos.equals(e.base()))
                level.removeBlock(pos.offset(d), false);
    }

    /** Si le llega corriente de redstone por cualquiera de sus bloques. */
    public boolean senal(Level level, BlockPos pos, BlockState st) {
        if (level.hasNeighborSignal(pos))
            return true;
        for (BlockPos d : planta.piezas(st.getValue(FRENTE)))
            if (level.hasNeighborSignal(pos.offset(d)))
                return true;
        return false;
    }

    /** Lo dibuja entero su renderizador. */
    @Override
    protected RenderShape getRenderShape(BlockState st) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected float getShadeBrightness(BlockState st, BlockGetter level, BlockPos pos) {
        return 1;
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState st, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    protected boolean isPathfindable(BlockState st, PathComputationType tipo) {
        return false;
    }

    /** Cuando se le da a una de sus piezas. */
    @Nullable
    static GiganteBlock<?> en(Level level, @Nullable BlockPos base) {
        return base != null && level.getBlockState(base).getBlock() instanceof GiganteBlock<?> g ? g : null;
    }

    /** Se rompe entera, se rompa por donde se rompa. */
    static void romper(Level level, @Nullable BlockPos base, @Nullable Player p) {
        if (en(level, base) != null)
            level.destroyBlock(base, p == null || !p.isCreative() && p.hasCorrectToolForDrops(level.getBlockState(base)), p);
    }
}
