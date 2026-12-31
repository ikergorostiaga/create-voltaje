package com.voltaje.infeccion.foco;

import com.voltaje.infeccion.InfeccionBlockEntities;
import com.voltaje.infeccion.bicho.Mutado;
import com.voltaje.infeccion.mal.Contagio;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Un tentáculo que se mueve solo y se estira hacia quien pasa: frena, y da algún latigazo. */
public class TentaculoBlock extends VenasBlock implements EntityBlock {

    public TentaculoBlock(Properties p) {
        super(p, 14);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos p, BlockState st) {
        return new TentaculoBlockEntity(InfeccionBlockEntities.TENTACULO.get(), p, st);
    }

    @Override
    protected RenderShape getRenderShape(BlockState st) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected void entityInside(BlockState st, Level l, BlockPos p, Entity e) {
        if (!(e instanceof LivingEntity v) || e instanceof Mutado)
            return;
        e.makeStuckInBlock(st, new Vec3(0.55, 0.9, 0.55));
        if (!l.isClientSide && e.tickCount % 25 == 0 && v.hurt(l.damageSources().thorns(null), 1))
            Contagio.sumar(v, 1);
    }
}
