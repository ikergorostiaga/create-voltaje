package com.voltaje.iman;

import com.simibubi.create.foundation.block.IBE;
import com.voltaje.VoltajeBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Electroimán: con energía, atrae hacia él a los animales y monstruos de alrededor (para juntar animales en un corral o
 * llevar monstruos al matadero). Clic derecho cambia a quién atrae. Con redstone se apaga.
 */
public class ElectroimanBlock extends Block implements IBE<ElectroimanBlockEntity> {

    public ElectroimanBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, be -> be.cambiarModo(player));
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public Class<ElectroimanBlockEntity> getBlockEntityClass() {
        return ElectroimanBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ElectroimanBlockEntity> getBlockEntityType() {
        return VoltajeBlockEntityTypes.ELECTROIMAN.get();
    }
}
