package com.voltaje.petroleo;

import com.voltaje.VoltajeBlocks;
import com.voltaje.generador.BloqueConBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/** Sección de la torre de destilación. Montadas, se unen en una sola columna (0 suelta, 1 abajo, 2 en medio, 3 arriba). */
public class SeccionBlock extends Block {

    public static final IntegerProperty TRAMO = IntegerProperty.create("tramo", 0, 3);

    public SeccionBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(TRAMO, 0));
    }

    /** Mientras la torre destila, sale humo por arriba y vapor por las juntas. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        int tramo = state.getValue(TRAMO);
        if (tramo == 0 || !torreActiva(level, pos))
            return;
        if (tramo == 3) {
            double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.3, z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.3;
            level.addAlwaysVisibleParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true, x, pos.getY() + 1.15, z, 0, 0.06, 0);
            if (random.nextInt(3) == 0)
                level.addParticle(ParticleTypes.LARGE_SMOKE, x, pos.getY() + 1.2, z, 0, 0.04, 0);
        } else if (random.nextInt(6) == 0) {
            // un poco de vapor que se escapa por un lado
            double a = random.nextDouble() * Math.PI * 2;
            level.addParticle(ParticleTypes.CLOUD, pos.getX() + 0.5 + Math.cos(a) * 0.42, pos.getY() + random.nextDouble(),
                    pos.getZ() + 0.5 + Math.sin(a) * 0.42, Math.cos(a) * 0.02, 0.01, Math.sin(a) * 0.02);
        }
    }

    private static boolean torreActiva(Level level, BlockPos pos) {
        BlockPos p = pos.below();
        for (int i = 0; i < 8 && level.getBlockState(p).getBlock() instanceof SeccionBlock; i++)
            p = p.below();
        BlockState base = level.getBlockState(p);
        return base.is(VoltajeBlocks.DESTILACION.get()) && base.hasProperty(BloqueConBE.ACTIVA) && base.getValue(BloqueConBE.ACTIVA);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TRAMO);
    }
}
