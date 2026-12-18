package com.voltaje.cristal;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Cristal inteligente: un cristal que se vuelve opaco (gris mate, no deja pasar la luz) con una señal de redstone o con
 * un clic derecho. Todos los cristales inteligentes que se tocan forman un grupo y cambian a la vez, así que con una
 * palanca oscureces una ventana entera.
 */
public class CristalInteligenteBlock extends TransparentBlock {

    public static final BooleanProperty OPACO = BooleanProperty.create("opaco");
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    private static final int MAX_GRUPO = 512;

    public CristalInteligenteBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(OPACO, false).setValue(POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(OPACO, POWERED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Level level = ctx.getLevel();
        BlockPos pos = ctx.getClickedPos();
        boolean con = level.hasNeighborSignal(pos);
        boolean opaco = con;
        for (Direction d : Direction.values()) {
            BlockState v = level.getBlockState(pos.relative(d));
            if (v.is(this) && v.getValue(OPACO))
                opaco = true;
        }
        return defaultBlockState().setValue(POWERED, con).setValue(OPACO, opaco);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        super.onPlace(state, level, pos, old, moved);
        if (!level.isClientSide && !old.is(this) && state.getValue(POWERED))
            poner(level, grupo(level, pos), true);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos from, boolean moved) {
        super.neighborChanged(state, level, pos, block, from, moved);
        if (level.isClientSide)
            return;
        boolean con = level.hasNeighborSignal(pos);
        if (con == state.getValue(POWERED))
            return;
        level.setBlock(pos, state.setValue(POWERED, con), Block.UPDATE_CLIENTS);
        List<BlockPos> g = grupo(level, pos);
        boolean alguno = false;
        for (BlockPos p : g)
            if (level.getBlockState(p).getValue(POWERED)) {
                alguno = true;
                break;
            }
        poner(level, g, alguno);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        // Con un bloque en la mano se coloca junto al cristal en vez de cambiarlo
        if (stack.getItem() instanceof BlockItem)
            return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            boolean nuevo = !state.getValue(OPACO);
            poner(level, grupo(level, pos), nuevo);
            level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.8f, nuevo ? 0.6f : 1.4f);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Los cristales inteligentes que se tocan con este (incluido). */
    private List<BlockPos> grupo(Level level, BlockPos inicio) {
        List<BlockPos> lista = new ArrayList<>();
        Set<BlockPos> vistos = new HashSet<>();
        ArrayDeque<BlockPos> cola = new ArrayDeque<>();
        cola.add(inicio);
        vistos.add(inicio);
        while (!cola.isEmpty() && lista.size() < MAX_GRUPO) {
            BlockPos p = cola.poll();
            if (!level.getBlockState(p).is(this))
                continue;
            lista.add(p);
            for (Direction d : Direction.values()) {
                BlockPos v = p.relative(d);
                if (vistos.add(v) && level.isLoaded(v))
                    cola.add(v);
            }
        }
        return lista;
    }

    private void poner(Level level, List<BlockPos> grupo, boolean opaco) {
        for (BlockPos p : grupo) {
            BlockState st = level.getBlockState(p);
            if (st.is(this) && st.getValue(OPACO) != opaco)
                level.setBlock(p, st.setValue(OPACO, opaco), Block.UPDATE_CLIENTS);
        }
        if (level instanceof ServerLevel sl && !grupo.isEmpty())
            sl.playSound(null, grupo.get(0), SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 0.15f, opaco ? 1.6f : 2.0f);
    }

    // --------------------------------------------------------------- luz y caras

    @Override
    protected int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) {
        return state.getValue(OPACO) ? 15 : 0;
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return !state.getValue(OPACO);
    }

    @Override
    protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return state.getValue(OPACO) ? 0.6f : 1.0f;
    }

    @Override
    protected boolean skipRendering(BlockState state, BlockState vecino, Direction dir) {
        return vecino.is(this) && vecino.getValue(OPACO) == state.getValue(OPACO) || super.skipRendering(state, vecino, dir)
                && !vecino.is(this);
    }
}
