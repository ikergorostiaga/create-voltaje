package com.voltaje.infeccion.foco;

import com.voltaje.infeccion.InfeccionRegistro;
import com.voltaje.infeccion.mal.Enfermedad;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** El suelo infectado: carne que late, con algún ojo que parpadea. */
public class BiomasaBlock extends Block {

    public BiomasaBlock(Properties p) {
        super(p);
    }

    @Override
    public void animateTick(BlockState st, Level l, BlockPos p, RandomSource r) {
        if (r.nextInt(16) == 0 && l.getBlockState(p.above()).isAir())
            l.addParticle(Enfermedad.VERDE, p.getX() + r.nextDouble(), p.getY() + 1.05, p.getZ() + r.nextDouble(), 0, 0.02, 0);
        if (r.nextInt(900) == 0)
            l.playLocalSound(p, InfeccionRegistro.SON_BIOMASA.get(), SoundSource.BLOCKS, 0.5f, 0.8f + r.nextFloat() * 0.4f, false);
    }
}
