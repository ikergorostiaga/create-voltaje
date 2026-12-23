package com.voltaje.accion;

import java.util.function.Supplier;

import com.voltaje.generador.BloqueConBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.Vec3;

/**
 * Pista de aceleración: una plancha fina que, con energía, empuja hacia delante (hacia donde miraba quien la puso)
 * a todo lo que pase por encima por el suelo: jugadores, bichos, objetos y vehículos. Agachado no te empuja.
 */
public class PistaBlock extends BloqueConBE<AccionBlockEntity> {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final double EMPUJE = 0.3;
    private static final double MAXIMA = 1.1;

    public PistaBlock(Properties properties, Supplier<BlockEntityType<? extends AccionBlockEntity>> tipo) {
        super(properties, AccionBlockEntity.class, tipo, Block.box(0, 0, 0, 16, 2, 16));
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rot) {
        return state.setValue(FACING, rot.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!state.getValue(ACTIVA) || entity.isPassenger() || entity.isShiftKeyDown() || entity.getY() > pos.getY() + 0.3)
            return;
        Direction f = state.getValue(FACING);
        if (entity instanceof Acelerable a)
            a.acelerar(f.getStepX(), f.getStepZ());
        else {
            Vec3 v = entity.getDeltaMovement();
            double along = v.x * f.getStepX() + v.z * f.getStepZ();
            double add = Math.min(EMPUJE, MAXIMA - along);
            if (add > 0)
                entity.setDeltaMovement(v.add(f.getStepX() * add, 0, f.getStepZ() * add));
            // la velocidad de verdad de un jugador solo la sabe su juego: a él se le cobra siempre
            else if (!(entity instanceof Player))
                return;
        }
        if (level instanceof ServerLevel sl && level.getBlockEntity(pos) instanceof AccionBlockEntity be) {
            be.gastar();
            if (level.getGameTime() % 4 == 0)
                sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, entity.getX(), pos.getY() + 0.15, entity.getZ(), 2, 0.2, 0.02, 0.2, 0.05);
        }
    }
}
