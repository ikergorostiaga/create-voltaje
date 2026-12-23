package com.voltaje.defensa.barrera;

import com.voltaje.defensa.Danos;
import com.voltaje.defensa.DefensaRegistro;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Minas de un solo uso: solo saltan con los monstruos. La explosiva hiere sin romper bloques; la de humo ciega y frena. */
public class MinaBlock extends Block {

    static final VoxelShape FORMA = Block.box(3, 0, 3, 13, 3, 13);

    private final boolean humo;

    public MinaBlock(Properties properties, boolean humo) {
        super(properties);
        this.humo = humo;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return FORMA;
    }

    static boolean apoyada(LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return apoyada(level, pos);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction d, BlockState vecino, LevelAccessor level, BlockPos pos, BlockPos p2) {
        return d == Direction.DOWN && !apoyada(level, pos) ? Blocks.AIR.defaultBlockState()
                : super.updateShape(state, d, vecino, level, pos, p2);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity e) {
        if (!(level instanceof ServerLevel server) || !(e instanceof Enemy) || !e.isAlive() || !level.getBlockState(pos).is(this))
            return;
        level.removeBlock(pos, false);
        Vec3 c = Vec3.atBottomCenterOf(pos).add(0, 0.3, 0);
        if (humo) {
            AreaEffectCloud nube = new AreaEffectCloud(level, c.x, c.y, c.z);
            nube.setRadius(4);
            nube.setDuration(240);
            nube.setWaitTime(0);
            nube.setParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE);
            nube.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2));
            nube.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 1));
            nube.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200));
            level.addFreshEntity(nube);
            level.playSound(null, pos, DefensaRegistro.SON_HUMO.get(), SoundSource.BLOCKS, 1f, 1f);
        } else {
            Danos.explosion(server, c, 3.5f, 20, null);
            Danos.efectoExplosion(server, c, 1.1f);
        }
    }
}
