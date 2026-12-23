package com.voltaje.defensa.fabrica;

import java.util.function.Supplier;

import com.voltaje.defensa.gui.DefensaMenu;
import com.voltaje.defensa.gui.TipoDefensa;
import com.voltaje.granja.MaquinaGranjaBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** El bloque de la fábrica de munición: abre su pantalla. */
public class FabricaBlock extends MaquinaGranjaBlock<FabricaBlockEntity> {

    public FabricaBlock(Properties properties, Supplier<BlockEntityType<? extends FabricaBlockEntity>> tipo) {
        super(properties, FabricaBlockEntity.class, tipo, null);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide)
            DefensaMenu.abrir(player, level.getBlockEntity(pos), TipoDefensa.FABRICA);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
