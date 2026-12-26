package com.voltaje.espacio.gigante;

import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.voltaje.espacio.AparatoBlock;
import com.voltaje.gigante.Gigante;
import com.voltaje.gigante.Planta;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.pathfinder.PathComputationType;

/** El bloque que manda en una máquina gigante del espacio: el terraformador y el portal estelar. */
public class GiganteBlock<T extends BlockEntity> extends AparatoBlock<T> implements Gigante {

    private final Planta planta;

    public GiganteBlock(Properties properties, Class<T> clase, Supplier<BlockEntityType<? extends T>> tipo, Planta planta) {
        super(properties, clase, tipo, null);
        this.planta = planta;
        registerDefaultState(defaultBlockState().setValue(FRENTE, Direction.NORTH));
    }

    @Override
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
        return cabe(ctx, st.getValue(FRENTE)) ? st : null;
    }

    @Override
    protected void onPlace(BlockState st, Level level, BlockPos pos, BlockState antes, boolean movido) {
        super.onPlace(st, level, pos, antes, movido);
        if (!level.isClientSide && !antes.is(this))
            montar(level, pos, st);
    }

    @Override
    protected void onRemove(BlockState st, Level level, BlockPos pos, BlockState nuevo, boolean movido) {
        super.onRemove(st, level, pos, nuevo, movido);
        if (!level.isClientSide && !st.is(nuevo.getBlock()))
            desmontar(level, pos, st);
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
}
