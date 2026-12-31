package com.voltaje.infeccion.foco;

import com.voltaje.infeccion.InfeccionRegistro;
import com.voltaje.infeccion.bicho.HinchadoEntity;
import com.voltaje.infeccion.bicho.Mutado;
import com.voltaje.infeccion.mal.Enfermedad;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Una pústula llena de esporas: al pisarla, romperla o darle con algo, revienta. Con el tiempo se vuelve a llenar. */
public class PustulaBlock extends VenasBlock {

    public static final BooleanProperty LLENA = BooleanProperty.create("llena");

    public PustulaBlock(Properties p) {
        super(p, 9);
        registerDefaultState(defaultBlockState().setValue(LLENA, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(LLENA);
    }

    private void reventar(Level l, BlockPos p, BlockState st) {
        if (!st.getValue(LLENA) || !(l instanceof ServerLevel s))
            return;
        s.setBlock(p, st.setValue(LLENA, false), Block.UPDATE_ALL);
        soltar(s, p);
    }

    private static void soltar(ServerLevel s, BlockPos p) {
        s.playSound(null, p, InfeccionRegistro.SON_REVIENTA.get(), SoundSource.BLOCKS, 1, 1.3f);
        s.sendParticles(Enfermedad.VERDE, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 40, 0.5, 0.4, 0.5, 0.05);
        HinchadoEntity.nube(s, Vec3.atBottomCenterOf(p), 1.8f, 90, null);
    }

    @Override
    protected void entityInside(BlockState st, Level l, BlockPos p, Entity e) {
        if (!l.isClientSide && e instanceof LivingEntity && !(e instanceof Mutado) && !(e instanceof Player j && j.isCreative()))
            reventar(l, p, st);
    }

    @Override
    protected void onProjectileHit(Level l, BlockState st, BlockHitResult h, Projectile q) {
        reventar(l, h.getBlockPos(), st);
    }

    @Override
    public BlockState playerWillDestroy(Level l, BlockPos p, BlockState st, Player j) {
        if (l instanceof ServerLevel s && st.getValue(LLENA) && !j.isCreative())
            soltar(s, p);
        return super.playerWillDestroy(l, p, st, j);
    }

    @Override
    protected void randomTick(BlockState st, ServerLevel l, BlockPos p, RandomSource r) {
        if (!st.getValue(LLENA) && r.nextInt(4) == 0)
            l.setBlock(p, st.setValue(LLENA, true), Block.UPDATE_ALL);
    }

    @Override
    public void animateTick(BlockState st, Level l, BlockPos p, RandomSource r) {
        if (st.getValue(LLENA) && r.nextInt(4) == 0)
            l.addParticle(Enfermedad.VERDE, p.getX() + 0.3 + r.nextDouble() * 0.4, p.getY() + 0.6, p.getZ() + 0.3 + r.nextDouble() * 0.4, 0, 0.03, 0);
    }
}
