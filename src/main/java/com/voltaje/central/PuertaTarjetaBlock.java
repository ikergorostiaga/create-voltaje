package com.voltaje.central;

import java.util.function.Supplier;

import com.voltaje.sonido.VoltajeSonidos;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.BlockHitResult;

/** Puerta acorazada con lector: se abre unos segundos si llevas la tarjeta de su color. La redstone no la abre. */
public class PuertaTarjetaBlock extends DoorBlock {

    private static final int ABIERTA = 80;
    private final Supplier<? extends Item> tarjeta;
    private final String color;

    public PuertaTarjetaBlock(Properties properties, Supplier<? extends Item> tarjeta, String color) {
        super(BlockSetType.IRON, properties);
        this.tarjeta = tarjeta;
        this.color = color;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockState st = super.getStateForPlacement(ctx);
        return st == null ? null : st.setValue(OPEN, false).setValue(POWERED, false);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level instanceof ServerLevel s))
            return InteractionResult.SUCCESS;
        if (state.getValue(OPEN))
            return InteractionResult.CONSUME;
        if (player.isCreative() || player.getInventory().contains(new ItemStack(tarjeta.get()))) {
            BlockPos abajo = state.getValue(HALF) == DoubleBlockHalf.LOWER ? pos : pos.below();
            BlockState st = s.getBlockState(abajo);
            if (!st.is(this))
                return InteractionResult.CONSUME;
            // la hoja de al lado, si es doble, va con ella
            for (net.minecraft.core.Direction d : net.minecraft.core.Direction.Plane.HORIZONTAL) {
                BlockState otra = s.getBlockState(abajo.relative(d));
                if (otra.is(this) && otra.getValue(HALF) == DoubleBlockHalf.LOWER && otra.getValue(FACING) == st.getValue(FACING))
                    abrir(s, abajo.relative(d), otra);
            }
            abrir(s, abajo, st);
            s.playSound(null, pos, SoundEvents.NOTE_BLOCK_PLING.value(), SoundSource.BLOCKS, 1, 1.6f);
            player.displayClientMessage(Component.literal("Acceso permitido").withStyle(ChatFormatting.GREEN), true);
        } else {
            s.playSound(null, pos, SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.BLOCKS, 1, 0.6f);
            s.playSound(null, pos, VoltajeSonidos.CHISPAZO.get(), SoundSource.BLOCKS, 0.3f, 1.6f);
            player.displayClientMessage(Component.literal("Acceso denegado: hace falta la tarjeta " + color).withStyle(ChatFormatting.RED), true);
        }
        return InteractionResult.CONSUME;
    }

    private void abrir(ServerLevel s, BlockPos pos, BlockState st) {
        setOpen(null, s, st, pos, true);
        s.scheduleTick(pos, this, ABIERTA);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(OPEN))
            setOpen(null, level, state, pos, false);
    }
}
