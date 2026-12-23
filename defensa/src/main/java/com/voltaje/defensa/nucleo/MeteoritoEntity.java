package com.voltaje.defensa.nucleo;

import java.util.List;

import com.voltaje.defensa.Danos;
import com.voltaje.defensa.DefensaItems;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.defensa.Destrozos;
import com.voltaje.defensa.barrera.MuroBlindadoBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Un meteorito: cae en diagonal dejando una estela de fuego, hace un agujero pequeño y deja chatarra. */
public class MeteoritoEntity extends Entity {

    private static final double RADIO = 4.5;

    public MeteoritoEntity(EntityType<? extends MeteoritoEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    /** Lo lanza para que caiga ahí. */
    public static void lanzar(ServerLevel server, Vec3 donde) {
        MeteoritoEntity m = new MeteoritoEntity(DefensaRegistro.METEORITO.get(), server);
        double a = server.random.nextDouble() * Math.PI * 2;
        Vec3 desde = donde.add(Math.cos(a) * 26, 60, Math.sin(a) * 26);
        m.setPos(desde);
        m.setDeltaMovement(donde.subtract(desde).normalize().scale(1.15));
        server.addFreshEntity(m);
        server.playSound(null, donde.x, donde.y + 20, donde.z, DefensaRegistro.SON_BOMBA.get(), SoundSource.HOSTILE, 3f, 0.6f);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public void tick() {
        super.tick();
        Vec3 v = getDeltaMovement(), a = position(), b = a.add(v);
        if (level() instanceof ServerLevel server) {
            HitResult hit = server.clip(new ClipContext(a, b, ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, this));
            if (hit.getType() != HitResult.Type.MISS) {
                chocar(server, hit.getLocation());
                return;
            }
            if (tickCount > 200)
                discard();
        } else
            for (int i = 0; i < 4; i++) {
                Vec3 p = a.lerp(b, i / 4.0);
                level().addParticle(ParticleTypes.FLAME, true, p.x + (random.nextDouble() - 0.5) * 0.8, p.y + (random.nextDouble() - 0.5) * 0.8,
                        p.z + (random.nextDouble() - 0.5) * 0.8, v.x * 0.2, v.y * 0.2, v.z * 0.2);
                level().addParticle(ParticleTypes.LARGE_SMOKE, true, p.x, p.y, p.z, 0, 0.02, 0);
            }
        setPos(b);
    }

    private void chocar(ServerLevel server, Vec3 c) {
        discard();
        Danos.efectoExplosion(server, c, 1.4f);
        server.sendParticles(ParticleTypes.LAVA, c.x, c.y + 0.3, c.z, 24, 0.6, 0.3, 0.6, 0);
        for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(c, RADIO * 2, RADIO * 2, RADIO * 2), x -> x.isAlive())) {
            double d = Math.sqrt(e.distanceToSqr(c));
            // a los enemigos también, que caen sin mirar
            if (d < RADIO)
                e.hurt(damageSources().explosion(this, null), (float) ((e instanceof Enemy ? 18 : 11) * (1 - d / RADIO * 0.7)));
        }
        for (BlockPos n : NucleoBlockEntity.activos(server).toArray(new BlockPos[0]))
            if (n.getCenter().distanceToSqr(c) < 9 && server.getBlockEntity(n) instanceof NucleoBlockEntity be)
                be.danar(8);
        if (server.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING))
            agujero(server, BlockPos.containing(c.add(getDeltaMovement().normalize().scale(0.3))));
        ItemEntity i = new ItemEntity(server, c.x, c.y + 0.6, c.z, new ItemStack(DefensaItems.CHATARRA_ASEDIO.get(), 1 + random.nextInt(2)));
        i.setInvulnerable(true);
        server.addFreshEntity(i);
    }

    /** Un agujero pequeño con el fondo al rojo. No toca cofres ni máquinas, ni lo blindado. */
    private void agujero(ServerLevel server, BlockPos c) {
        List<BlockPos> quietos = Destrozos.inhibidores(server, c.getCenter(), 3);
        for (BlockPos p : BlockPos.betweenClosed(c.offset(-2, -2, -2), c.offset(2, 2, 2))) {
            double d = Math.sqrt(p.distSqr(c)) + random.nextDouble() * 0.6;
            BlockState st = server.getBlockState(p);
            if (d > 2.4 || st.isAir() || !st.getFluidState().isEmpty())
                continue;
            if (st.getBlock() instanceof MuroBlindadoBlock) {
                if (random.nextInt(3) == 0)
                    MuroBlindadoBlock.agrietar(server, p.immutable());
                continue;
            }
            if (st.hasBlockEntity() || st.getDestroySpeed(server, p) > 5 || Destrozos.aguanta(server, p, st, quietos))
                continue;
            server.setBlockAndUpdate(p, d > 1.5 && p.getY() < c.getY() ? Blocks.MAGMA_BLOCK.defaultBlockState() : Blocks.AIR.defaultBlockState());
        }
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 160 * 160;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
