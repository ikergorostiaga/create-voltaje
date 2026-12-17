package com.voltaje.petroleo;

import com.voltaje.VoltajeBlockEntityTypes;
import com.voltaje.generador.BloqueConBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Base de la torre de destilación: las secciones van apiladas encima. */
public class DestilacionBlock extends BloqueConBE<DestilacionBlockEntity> {

    public DestilacionBlock(Properties properties) {
        super(properties, DestilacionBlockEntity.class, () -> VoltajeBlockEntityTypes.DESTILACION.get(), null);
    }

    /** Llamitas en la ventana del quemador mientras destila. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(ACTIVA) || random.nextInt(3) != 0)
            return;
        Direction d = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        double x = pos.getX() + 0.5 + d.getStepX() * 0.52 + (random.nextDouble() - 0.5) * 0.4 * Math.abs(d.getStepZ());
        double z = pos.getZ() + 0.5 + d.getStepZ() * 0.52 + (random.nextDouble() - 0.5) * 0.4 * Math.abs(d.getStepX());
        level.addParticle(ParticleTypes.SMALL_FLAME, x, pos.getY() + 0.25, z, 0, 0.005, 0);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()))
            withBlockEntityDo(level, pos, DestilacionBlockEntity::deshacer);
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
