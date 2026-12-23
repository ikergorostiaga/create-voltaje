package com.voltaje.defensa.canon;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.equipment.wrench.IWrenchable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * La base del cañón pesado: nueve en cuadrado de 3x3 y el cañón encima de la del centro. Al montarlo se ven como una sola
 * plataforma, y la energía y los obuses pueden entrar por cualquiera de las nueve.
 */
public class BaseCanonBlock extends Block implements IWrenchable {

    /** Qué trozo de la plataforma es: 0-8 (primero de oeste a este, luego de norte a sur), o 9 si está suelta. */
    public static final IntegerProperty PIEZA = IntegerProperty.create("pieza", 0, 9);
    public static final int SUELTA = 9;

    public BaseCanonBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(PIEZA, SUELTA));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PIEZA);
    }

    /** El cañón que hay encima de la plataforma de la que forma parte, o null. */
    @Nullable
    public static CanonPesadoBlockEntity canon(BlockGetter level, BlockPos pos, BlockState state) {
        int i = state.getValue(PIEZA);
        if (i == SUELTA)
            return null;
        return level.getBlockEntity(pos.offset(1 - i % 3, 1, 1 - i / 3)) instanceof CanonPesadoBlockEntity c ? c : null;
    }

    /** Clic en cualquier trozo de la base abre la pantalla del cañón. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        CanonPesadoBlockEntity c = canon(level, pos, state);
        if (c == null)
            return InteractionResult.PASS;
        if (!level.isClientSide)
            com.voltaje.defensa.gui.DefensaMenu.abrir(player, c, com.voltaje.defensa.gui.TipoDefensa.CANON_PESADO);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
