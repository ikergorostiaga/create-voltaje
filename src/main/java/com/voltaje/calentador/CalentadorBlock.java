package com.voltaje.calentador;

import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.block.IBE;
import com.voltaje.VoltajeBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Calentador eléctrico: gasta FE para calentar la cubeta (basin) de Create que tenga encima,
 * igual que un quemador de blaze. Usa la misma propiedad de calor que el quemador,
 * así Create lo reconoce sin hacer nada más.
 */
public class CalentadorBlock extends Block implements IBE<CalentadorBlockEntity> {

    public static final net.minecraft.world.level.block.state.properties.EnumProperty<HeatLevel> HEAT_LEVEL =
            BlazeBurnerBlock.HEAT_LEVEL;

    public CalentadorBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(HEAT_LEVEL, HeatLevel.NONE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HEAT_LEVEL);
    }

    /** Clic derecho con la mano vacía: cambia entre "calentado" y "supercalentado". */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hitResult) {
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        withBlockEntityDo(level, pos, be -> be.toggleMode(player));
        return InteractionResult.SUCCESS;
    }

    public static int lightFor(BlockState state) {
        HeatLevel heat = state.getValue(HEAT_LEVEL);
        if (heat == HeatLevel.SEETHING)
            return 15;
        if (heat == HeatLevel.KINDLED)
            return 12;
        return 0;
    }

    @Override
    public Class<CalentadorBlockEntity> getBlockEntityClass() {
        return CalentadorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CalentadorBlockEntity> getBlockEntityType() {
        return VoltajeBlockEntityTypes.CALENTADOR.get();
    }
}
