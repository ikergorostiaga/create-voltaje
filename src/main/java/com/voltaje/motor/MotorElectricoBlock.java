package com.voltaje.motor;

import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.foundation.block.IBE;
import com.voltaje.VoltajeBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * El motor eléctrico. Tiene una cara de entrada (FACING) donde se conecta un eje de Create.
 */
public class MotorElectricoBlock extends DirectionalKineticBlock implements IBE<MotorElectricoBlockEntity> {

    public MotorElectricoBlock(Properties properties) {
        super(properties);
    }

    /** Al colocarlo junto a un eje, la cara de entrada mira hacia ese eje. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction preferred = getPreferredFacing(context);
        if (preferred == null || (context.getPlayer() != null && context.getPlayer().isShiftKeyDown()))
            return super.getStateForPlacement(context);
        return defaultBlockState().setValue(FACING, preferred);
    }

    /** Solo acepta un eje por la cara a la que mira. */
    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == state.getValue(FACING);
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return state.getValue(FACING).getAxis();
    }

    /** El motor genera rotación: no mostramos "impacto de estrés" en su descripción. */
    @Override
    public boolean hideStressImpact() {
        return true;
    }

    @Override
    public Class<MotorElectricoBlockEntity> getBlockEntityClass() {
        return MotorElectricoBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends MotorElectricoBlockEntity> getBlockEntityType() {
        return VoltajeBlockEntityTypes.MOTOR_ELECTRICO.get();
    }
}
