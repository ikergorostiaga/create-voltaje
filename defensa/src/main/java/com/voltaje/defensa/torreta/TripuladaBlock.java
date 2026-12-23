package com.voltaje.defensa.torreta;

import java.util.function.Supplier;

import com.voltaje.defensa.gui.TipoDefensa;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** La torreta tripulada: clic derecho para sentarse; agachado, su pantalla. */
public class TripuladaBlock extends TorretaDefensaBlock<TripuladaBlockEntity> {

    public TripuladaBlock(Properties properties, Supplier<BlockEntityType<? extends TripuladaBlockEntity>> tipo) {
        super(properties, TripuladaBlockEntity.class, tipo, TipoDefensa.TRIPULADA);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.isSecondaryUseActive() || player.isPassenger())
            return super.useWithoutItem(state, level, pos, player, hit);
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof TripuladaBlockEntity t)
            t.sentar(player);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
