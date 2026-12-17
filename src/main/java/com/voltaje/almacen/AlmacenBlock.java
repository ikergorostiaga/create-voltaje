package com.voltaje.almacen;

import java.util.function.Supplier;

import com.voltaje.granja.MaquinaGranjaBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Almacén eléctrico: clic derecho abre su pantalla con buscador. */
public class AlmacenBlock extends MaquinaGranjaBlock<AlmacenBlockEntity> {

    public AlmacenBlock(Properties properties, Supplier<BlockEntityType<? extends AlmacenBlockEntity>> tipo) {
        super(properties, AlmacenBlockEntity.class, tipo, null);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hit) {
        if (!level.isClientSide && player instanceof ServerPlayer sp && level.getBlockEntity(pos) instanceof AlmacenBlockEntity) {
            sp.openMenu(new SimpleMenuProvider((id, inv, p) -> new AlmacenMenu(id, inv, pos),
                    Component.translatable(state.getBlock().getDescriptionId())), buf -> buf.writeBlockPos(pos));
        }
        return InteractionResult.SUCCESS;
    }
}
