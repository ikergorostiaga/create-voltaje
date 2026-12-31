package com.voltaje.infeccion.laboratorio;

import com.mojang.serialization.MapCodec;
import com.voltaje.infeccion.InfeccionBlocks;
import com.voltaje.infeccion.InfeccionRegistro;
import com.voltaje.infeccion.LogrosInfeccion;
import com.voltaje.infeccion.foco.CorazonBlock;
import com.voltaje.infeccion.red.Red;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * La consola de contención del laboratorio: guarda dormido el corazón del tanque. El primer botonazo avisa; el segundo suelta la alarma, y a
 * los tres segundos el cristal estalla y el corazón despierta.
 */
public class ConsolaBlock extends HorizontalDirectionalBlock {

    /** 0 tranquila, 1 pide que lo confirmes, 2 con la alarma, 3 ya no queda nada dentro. */
    public static final IntegerProperty ESTADO = IntegerProperty.create("estado", 0, 3);
    public static final MapCodec<ConsolaBlock> CODEC = simpleCodec(ConsolaBlock::new);
    private static final VoxelShape FORMA = box(0, 0, 0, 16, 15, 16);

    public ConsolaBlock(Properties p) {
        super(p);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(ESTADO, 0));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(FACING, ESTADO);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext c) {
        return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState st, BlockGetter l, BlockPos p, CollisionContext c) {
        return FORMA;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState st, Level level, BlockPos p, Player j, BlockHitResult h) {
        if (level instanceof ServerLevel l)
            pulsar(l, p, j);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    public static void pulsar(ServerLevel l, BlockPos p, Player j) {
        BlockState st = l.getBlockState(p);
        int e = st.getValue(ESTADO);
        l.playSound(null, p, SoundEvents.STONE_BUTTON_CLICK_ON, SoundSource.BLOCKS, 1, 0.8f);
        if (e >= 2)
            return;
        BlockPos c = corazon(l, p);
        if (c == null) {
            decir(j, "El tanque está vacío", ChatFormatting.GRAY);
            l.setBlockAndUpdate(p, st.setValue(ESTADO, 3));
        } else if (e == 0) {
            decir(j, "¿Abrir la contención? Lo de dentro saldrá. Pulsa otra vez para confirmarlo", ChatFormatting.RED);
            l.setBlockAndUpdate(p, st.setValue(ESTADO, 1));
            l.scheduleTick(p, st.getBlock(), 100);
        } else {
            decir(j, "¡CONTENCIÓN ABIERTA!", ChatFormatting.DARK_RED);
            l.setBlockAndUpdate(p, st.setValue(ESTADO, 2));
            luces(l, p, true);
            l.playSound(null, p, InfeccionRegistro.SON_ALARMA.get(), SoundSource.BLOCKS, 3, 1);
            // sin quitar el aviso de antes, el juego no apunta este
            l.getBlockTicks().clearArea(new net.minecraft.world.level.levelgen.structure.BoundingBox(p));
            l.scheduleTick(p, st.getBlock(), 60);
            if (j instanceof ServerPlayer s)
                LogrosInfeccion.dar(s, "consola");
        }
    }

    private static void decir(Player j, String que, ChatFormatting color) {
        if (j != null)
            j.displayClientMessage(Component.literal(que).withStyle(color), true);
    }

    /** El corazón dormido más cercano. */
    private static BlockPos corazon(ServerLevel l, BlockPos p) {
        return BlockPos.findClosestMatch(p, 12, 6, q -> l.getBlockState(q).is(InfeccionBlocks.CORAZON.get()) && l.getBlockState(q).getValue(CorazonBlock.DORMIDO)).orElse(null);
    }

    private static void luces(ServerLevel l, BlockPos p, boolean alarma) {
        for (BlockPos q : BlockPos.betweenClosed(p.offset(-26, -8, -26), p.offset(26, 12, 26)))
            if (l.isLoaded(q) && l.getBlockState(q).getBlock() instanceof LuzBlock)
                l.setBlock(q, l.getBlockState(q).setValue(LuzBlock.ALARMA, alarma), Block.UPDATE_CLIENTS);
    }

    @Override
    protected void tick(BlockState st, ServerLevel l, BlockPos p, RandomSource r) {
        int e = st.getValue(ESTADO);
        if (e == 1) {
            l.setBlockAndUpdate(p, st.setValue(ESTADO, 0));
            return;
        }
        if (e != 2)
            return;
        l.setBlockAndUpdate(p, st.setValue(ESTADO, 3));
        BlockPos c = corazon(l, p);
        if (c == null)
            return;
        // el tanque revienta
        for (BlockPos q : BlockPos.betweenClosed(c.offset(-3, -2, -3), c.offset(3, 5, 3))) {
            BlockState hay = l.getBlockState(q);
            if (hay.is(InfeccionBlocks.CRISTAL.get())) {
                l.destroyBlock(q, false);
                l.sendParticles(ParticleTypes.SPLASH, q.getX() + 0.5, q.getY() + 0.5, q.getZ() + 0.5, 8, 0.4, 0.4, 0.4, 0.2);
            } else if (!hay.getFluidState().isEmpty())
                l.setBlockAndUpdate(q.immutable(), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
        }
        l.playSound(null, c, SoundEvents.GLASS_BREAK, SoundSource.BLOCKS, 4, 0.6f);
        l.playSound(null, c, InfeccionRegistro.SON_ALARMA.get(), SoundSource.BLOCKS, 3, 1);
        Red.temblar(l, c.getCenter(), 1.2f, 40, 40);
        CorazonBlock.despertar(l, c);
    }
}
