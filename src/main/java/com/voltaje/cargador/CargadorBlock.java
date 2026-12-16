package com.voltaje.cargador;

import com.simibubi.create.foundation.block.IBE;
import com.voltaje.VoltajeBlockEntityTypes;
import com.voltaje.gui.AbrirGui;
import com.voltaje.gui.TipoGui;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Cargador: deja una herramienta eléctrica en su hueco y se carga con la energía que le llegue. */
public class CargadorBlock extends Block implements IBE<CargadorBlockEntity> {

    public CargadorBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hitResult) {
        if (!level.isClientSide)
            AbrirGui.abrir(player, level.getBlockEntity(pos), TipoGui.CARGADOR);
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()))
            withBlockEntityDo(level, pos, CargadorBlockEntity::dropContents);
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public Class<CargadorBlockEntity> getBlockEntityClass() {
        return CargadorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CargadorBlockEntity> getBlockEntityType() {
        return VoltajeBlockEntityTypes.CARGADOR.get();
    }
}
