package com.voltaje.defensa.nucleo;

import java.util.EnumSet;

import org.jetbrains.annotations.Nullable;

import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.defensa.torreta.TorretaBase;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

/**
 * Saboteador: corre agachado hacia las torretas y las deja apagadas 15 segundos. Las torretas no lo detectan hasta que está
 * cerca, así que hay que pararlo a mano, con soldados o con minas.
 */
public class SaboteadorEntity extends Monster {

    /** A qué distancia lo ven las torretas, y cuánto dura el sabotaje. */
    public static final double SIGILO = 8;
    public static final int DURA = 300;
    private static final int TARDA = 40;
    private static final EntityDataAccessor<Integer> TRABAJA = SynchedEntityData.defineId(SaboteadorEntity.class, EntityDataSerializers.INT);

    /** Solo en el cliente. */
    public float alza, alzaAntes;

    public SaboteadorEntity(EntityType<? extends SaboteadorEntity> type, Level level) {
        super(type, level);
        xpReward = 12;
    }

    public static AttributeSupplier.Builder atributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 26)
                .add(Attributes.ARMOR, 2)
                .add(Attributes.ATTACK_DAMAGE, 4)
                .add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 48);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(TRABAJA, 0);
    }

    /** Ticks que lleva trasteando en una torreta (0 si no está en ello). */
    public int getTrabaja() {
        return entityData.get(TRABAJA);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new Sabotear());
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, false));
        goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide) {
            alzaAntes = alza;
            alza += ((getTrabaja() > 0 ? 1 : 0) - alza) * 0.3f;
        }
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.PILLAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PILLAGER_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 1.25f;
    }

    /** Va a por la torreta encendida más cercana. */
    private class Sabotear extends Goal {

        @Nullable
        private BlockPos cual;
        private int busca = 0, lleva = 0, atascado = 0;

        Sabotear() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        private boolean vale(BlockPos p) {
            return level().isLoaded(p) && level().getBlockEntity(p) instanceof TorretaBase t && !t.saboteada() && t.estaEncendida();
        }

        @Override
        public boolean canUse() {
            if (--busca > 0)
                return false;
            busca = 20;
            cual = null;
            double mejor = 28 * 28;
            ChunkPos c = chunkPosition();
            for (int x = c.x - 2; x <= c.x + 2; x++)
                for (int z = c.z - 2; z <= c.z + 2; z++) {
                    if (!level().hasChunk(x, z))
                        continue;
                    for (BlockEntity be : level().getChunk(x, z).getBlockEntities().values()) {
                        double d = be.getBlockPos().distToCenterSqr(position());
                        if (be instanceof TorretaBase && d < mejor && vale(be.getBlockPos())) {
                            mejor = d;
                            cual = be.getBlockPos().immutable();
                        }
                    }
                }
            return cual != null;
        }

        @Override
        public boolean canContinueToUse() {
            return cual != null && vale(cual) && atascado < 200;
        }

        @Override
        public void start() {
            lleva = atascado = 0;
        }

        @Override
        public void stop() {
            entityData.set(TRABAJA, 0);
            getNavigation().stop();
            // si no ha podido llegar, tarda más en volver a intentarlo
            busca = atascado >= 200 ? 200 : 10;
            cual = null;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            if (cual == null || !(level() instanceof ServerLevel server))
                return;
            Vec3 c = cual.getCenter();
            getLookControl().setLookAt(c.x, c.y, c.z, 40, 40);
            if (position().add(0, 1, 0).distanceToSqr(c) > 3.4 * 3.4) {
                lleva = 0;
                atascado++;
                entityData.set(TRABAJA, 0);
                if (tickCount % 10 == 0)
                    getNavigation().moveTo(c.x, c.y, c.z, 1.25);
                return;
            }
            getNavigation().stop();
            lleva++;
            entityData.set(TRABAJA, lleva);
            if (tickCount % 4 == 0)
                server.sendParticles(ParticleTypes.ELECTRIC_SPARK, c.x, c.y + 0.3, c.z, 4, 0.3, 0.2, 0.3, 0.05);
            if (tickCount % 10 == 0)
                server.playSound(null, cual, SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.HOSTILE, 0.5f, 0.6f + lleva * 0.03f);
            if (lleva < TARDA)
                return;
            if (level().getBlockEntity(cual) instanceof TorretaBase t)
                t.sabotear(DURA);
            server.sendParticles(ParticleTypes.LARGE_SMOKE, c.x, c.y + 0.4, c.z, 14, 0.25, 0.2, 0.25, 0.03);
            server.playSound(null, cual, DefensaRegistro.SON_CALAMBRE.get(), SoundSource.HOSTILE, 1f, 0.6f);
            cual = null;
        }
    }
}
