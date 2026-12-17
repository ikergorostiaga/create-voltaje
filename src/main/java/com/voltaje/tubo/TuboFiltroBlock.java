package com.voltaje.tubo;

import com.voltaje.gui.AbrirGui;
import com.voltaje.gui.TipoGui;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Tubo con filtro: como un tubo normal, pero solo deja meter en sus inventarios (y sacar de ellos)
 * lo que coincida con el objeto o filtro de Create que tenga dentro.
 * Clic derecho: su pantalla (con el hueco del filtro). Agachado + clic derecho: la pantalla de caras.
 */
public class TuboFiltroBlock extends TuboBlock {

    public TuboFiltroBlock(Properties properties) {
        super(properties, NivelTubo.FILTRO);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hit) {
        if (player.isShiftKeyDown())
            return super.useWithoutItem(state, level, pos, player, hit);
        if (!level.isClientSide)
            AbrirGui.abrir(player, level.getBlockEntity(pos), TipoGui.TUBO_FILTRO);
        return InteractionResult.SUCCESS;
    }

    @Override
    public String explicacion() {
        return "Igual que un tubo, pero sus caras Mete y Saca solo dejan pasar lo que coincide con su filtro.";
    }
}
