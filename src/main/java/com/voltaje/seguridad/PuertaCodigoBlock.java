package com.voltaje.seguridad;

import org.jetbrains.annotations.Nullable;

import com.voltaje.VoltajeBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Puerta con código: de acero, no se abre con redstone. Su dueño la abre y la cierra con clic derecho; los demás
 * tienen que escribir el código en el teclado, y entonces se abre 3 segundos. Solo su dueño puede romperla.
 */
public class PuertaCodigoBlock extends DoorBlock implements EntityBlock {

    public PuertaCodigoBlock(Properties properties) {
        super(BlockSetType.IRON, properties);
    }

    @Nullable
    private static PuertaCodigoBlockEntity be(BlockGetter level, BlockPos pos, BlockState state) {
        BlockPos abajo = state.getValue(HALF) == DoubleBlockHalf.LOWER ? pos : pos.below();
        return level.getBlockEntity(abajo) instanceof PuertaCodigoBlockEntity b ? b : null;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER ? VoltajeBlockEntityTypes.PUERTA_CODIGO.get().create(pos, state) : null;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockState st = super.getStateForPlacement(ctx);
        return st == null ? null : st.setValue(OPEN, false).setValue(POWERED, false);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (placer instanceof Player p && level.getBlockEntity(pos) instanceof PuertaCodigoBlockEntity b) {
            b.datos().poner(p);
            b.cambiado();
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        PuertaCodigoBlockEntity b = be(level, pos, state);
        if (b != null && player instanceof ServerPlayer sp)
            b.usar(sp);
        return InteractionResult.CONSUME;
    }

    /** La redstone no la abre. */
    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
    }

    /** Se cierra sola después de abrirla con el código. */
    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(OPEN))
            setOpen(null, level, state, pos, false);
    }

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        PuertaCodigoBlockEntity b = be(level, pos, state);
        if (b != null && !b.datos().esDueno(player) && !player.isCreative())
            return 0f;
        return super.getDestroyProgress(state, player, level, pos);
    }
}
