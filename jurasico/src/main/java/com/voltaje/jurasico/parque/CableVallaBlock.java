package com.voltaje.jurasico.parque;

import com.voltaje.jurasico.JurasicoRegistro;
import com.voltaje.jurasico.dino.DinoEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Los cables entre dos postes. No se ponen a mano: los tienden los postes. Con corriente, el que los toca se lleva un calambrazo. */
public class CableVallaBlock extends Block {

    public static final EnumProperty<Direction.Axis> EJE = BlockStateProperties.HORIZONTAL_AXIS;
    public static final BooleanProperty VIVA = PosteBlock.VIVA;
    private static final VoxelShape X = Block.box(0, 0, 7, 16, 16, 9), Z = Block.box(7, 0, 0, 9, 16, 16);

    public CableVallaBlock(Properties p) {
        super(p);
        registerDefaultState(defaultBlockState().setValue(EJE, Direction.Axis.X).setValue(VIVA, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(EJE, VIVA);
    }

    @Override
    protected BlockState rotate(BlockState st, net.minecraft.world.level.block.Rotation r) {
        return r == net.minecraft.world.level.block.Rotation.CLOCKWISE_90 || r == net.minecraft.world.level.block.Rotation.COUNTERCLOCKWISE_90
                ? st.setValue(EJE, st.getValue(EJE) == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X) : st;
    }

    @Override
    protected VoxelShape getShape(BlockState st, BlockGetter l, BlockPos p, CollisionContext c) {
        return st.getValue(EJE) == Direction.Axis.X ? X : Z;
    }

    @Override
    protected boolean isPathfindable(BlockState st, PathComputationType t) {
        return false;
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState st, BlockGetter l, BlockPos p) {
        return true;
    }

    @Override
    protected float getShadeBrightness(BlockState st, BlockGetter l, BlockPos p) {
        return 1;
    }

    @Override
    protected void entityInside(BlockState st, Level l, BlockPos p, Entity e) {
        if (!(l instanceof ServerLevel sl) || !st.getValue(VIVA) || !(e instanceof LivingEntity v) || v instanceof Player j && (j.isCreative() || j.isSpectator()))
            return;
        // solo si lo toca de verdad, no por estar en el mismo bloque
        if (!e.getBoundingBox().inflate(0.12).intersects(getShape(st, l, p, CollisionContext.empty()).bounds().move(p)) || v.invulnerableTime > 0)
            return;
        v.hurt(l.damageSources().source(net.minecraft.world.damagesource.DamageTypes.LIGHTNING_BOLT), v instanceof DinoEntity ? 2 : 5);
        v.invulnerableTime = Math.max(v.invulnerableTime, 14);
        Vec3 c = p.getCenter(), d = st.getValue(EJE) == Direction.Axis.X ? new Vec3(0, 0, Math.signum(e.getZ() - c.z)) : new Vec3(Math.signum(e.getX() - c.x), 0, 0);
        v.setDeltaMovement(d.x * 0.9, 0.3, d.z * 0.9);
        v.hurtMarked = true;
        if (v instanceof DinoEntity x) {
            x.setTarget(null);
            x.getNavigation().stop();
        }
        sl.playSound(null, p, JurasicoRegistro.SON_CERCA.get(), SoundSource.BLOCKS, 1.2f, 0.9f + l.random.nextFloat() * 0.2f);
        sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, e.getX() - d.x * e.getBbWidth() / 2, Math.min(e.getY(0.7), p.getY() + 2), e.getZ() - d.z * e.getBbWidth() / 2, 18, 0.25, 0.4, 0.25, 0.3);
    }

    @Override
    public void animateTick(BlockState st, Level l, BlockPos p, RandomSource r) {
        if (st.getValue(VIVA) && r.nextInt(40) == 0)
            l.addParticle(ParticleTypes.ELECTRIC_SPARK, p.getX() + r.nextDouble(), p.getY() + r.nextDouble(), p.getZ() + 0.5, 0, 0, 0);
    }
}
