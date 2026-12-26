package com.voltaje.central;

import org.jetbrains.annotations.Nullable;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Un bidón amarillo de residuos: con un disparo o una explosión revienta y deja una nube radiactiva. Revientan en cadena. */
public class BidonResiduosBlock extends Block {

    public static final MapCodec<BidonResiduosBlock> CODEC = simpleCodec(BidonResiduosBlock::new);
    private static final VoxelShape FORMA = box(2, 0, 2, 14, 16, 14);

    public BidonResiduosBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return FORMA;
    }

    @Override
    protected void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile bala) {
        if (level instanceof ServerLevel s && bala.mayInteract(level, hit.getBlockPos()))
            reventar(s, hit.getBlockPos(), bala.getOwner() instanceof LivingEntity l ? l : null);
    }

    @Override
    public void wasExploded(Level level, BlockPos pos, Explosion explosion) {
        if (level instanceof ServerLevel s)
            reventar(s, pos, explosion.getIndirectSourceEntity());
    }

    @Override
    public boolean dropFromExplosion(Explosion explosion) {
        return false;
    }

    /** Los de alrededor le siguen un momento después. */
    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        reventar(level, pos, null);
    }

    public static void reventar(ServerLevel s, BlockPos pos, @Nullable LivingEntity de) {
        if (s.getBlockState(pos).getBlock() instanceof BidonResiduosBlock)
            s.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        Vec3 c = pos.getCenter();
        s.sendParticles(ParticleTypes.EXPLOSION, c.x, c.y, c.z, 2, 0.2, 0.2, 0.2, 0);
        s.sendParticles(ParticleTypes.ITEM_SLIME, c.x, c.y, c.z, 24, 0.3, 0.3, 0.3, 0.25);
        s.playSound(null, pos, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 1.4f, 1.2f);
        for (LivingEntity e : s.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(2.6), LivingEntity::isAlive)) {
            double d = e.position().distanceTo(c);
            e.hurt(s.damageSources().explosion(null, de), (float) Math.max(2, 9 - d * 2));
            e.knockback(0.7, c.x - e.getX(), c.z - e.getZ());
        }
        Central.nube(s, new Vec3(c.x, pos.getY() + 0.1, c.z), 3, 160, de);
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-2, -1, -2), pos.offset(2, 1, 2))) {
            BlockState st = s.getBlockState(p);
            if (st.getBlock() instanceof BidonResiduosBlock)
                s.scheduleTick(p.immutable(), st.getBlock(), 4 + s.random.nextInt(8));
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(14) == 0)
            level.addParticle(Central.VERDE, pos.getX() + 0.2 + random.nextDouble() * 0.6, pos.getY() + 1.05, pos.getZ() + 0.2 + random.nextDouble() * 0.6, 0, 0.02, 0);
    }
}
