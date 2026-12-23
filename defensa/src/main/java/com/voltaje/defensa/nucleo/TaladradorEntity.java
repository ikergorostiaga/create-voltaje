package com.voltaje.defensa.nucleo;

import org.jetbrains.annotations.Nullable;

import com.voltaje.defensa.DefensaBlocks;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.defensa.barrera.MuroBlindadoBlock;
import com.voltaje.defensa.campo.PosteEnergiaBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;

/** Taladrador: va derecho al núcleo y abre un agujero en todo lo que se le pone delante con el taladro que lleva por brazos. */
public class TaladradorEntity extends Monster {

    private static final EntityDataAccessor<Boolean> TALADRANDO = SynchedEntityData.defineId(TaladradorEntity.class, EntityDataSerializers.BOOLEAN);

    @Nullable
    private BlockPos rompe;
    private float progreso = 0;
    private int quieto = 0;

    /** Solo en el cliente: lo que ha girado la broca. */
    public float broca, brocaAntes;

    public TaladradorEntity(EntityType<? extends TaladradorEntity> type, Level level) {
        super(type, level);
        xpReward = 12;
    }

    public static AttributeSupplier.Builder atributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 40)
                .add(Attributes.ARMOR, 6)
                .add(Attributes.ATTACK_DAMAGE, 7)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.4)
                .add(Attributes.MOVEMENT_SPEED, 0.23)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 48);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(TALADRANDO, false);
    }

    public boolean taladrando() {
        return entityData.get(TALADRANDO);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, false));
        goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        // lo suyo son los muros: solo se fija en los jugadores que se le ponen delante
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, p -> p.distanceToSqr(this) < 7 * 7));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide) {
            brocaAntes = broca;
            broca += taladrando() ? 45 : getDeltaMovement().horizontalDistanceSqr() > 1e-4 ? 8 : 1.5f;
            return;
        }
        // DEPURAR
        if (tickCount % 40 == 0)
            com.mojang.logging.LogUtils.getLogger().info("sigue aquí {} en {} objetivo={} choca={} taladra={} rompe={} progreso={} haciendo={}", getId(), position(),
                    getTarget(), horizontalCollision, taladrando(), rompe, progreso,
                    goalSelector.getAvailableGoals().stream().filter(g -> g.isRunning()).map(g -> g.getGoal().getClass().getSimpleName()).toList());
        // si deja de taladrar un momento, se borran las grietas
        if (taladrando() && ++quieto > 10)
            dejar();
        // persiguiendo a alguien también se abre paso
        if (getTarget() != null && horizontalCollision)
            taladrar(getTarget().position());
    }

    private void dejar() {
        if (rompe != null)
            level().destroyBlockProgress(getId(), rompe, -1);
        rompe = null;
        progreso = 0;
        entityData.set(TALADRANDO, false);
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!level().isClientSide)
            dejar();
        super.remove(reason);
    }

    /** Si puede hacer un agujero en ese bloque. */
    private static boolean sePuede(ServerLevel server, BlockPos p, BlockState st) {
        if (st.isAir() || st.getCollisionShape(server, p).isEmpty() || st.is(BlockTags.WITHER_IMMUNE) || st.getBlock() instanceof NucleoBlock)
            return false;
        float dureza = st.getDestroySpeed(server, p);
        return dureza >= 0 && dureza < 40;
    }

    /** Un tick taladrando lo que tenga delante en esa dirección. Devuelve si había algo. */
    boolean taladrar(Vec3 hacia) {
        if (!(level() instanceof ServerLevel server) || !EventHooks.canEntityGrief(server, this))
            return false;
        Vec3 d = hacia.subtract(position()).multiply(1, 0, 1);
        if (d.lengthSqr() < 0.01)
            return false;
        d = d.normalize().scale(getBbWidth() / 2 + 0.45);
        BlockPos cual = null;
        // primero a la altura de la cabeza y luego a la de los pies: por ese hueco ya cabe
        for (double y : new double[] { 1.2, 0.2 }) {
            BlockPos p = BlockPos.containing(getX() + d.x, getY() + y, getZ() + d.z);
            BlockState st = server.getBlockState(p);
            if (st.is(DefensaBlocks.CAMPO_ENERGIA.get())) {
                // el campo de fuerza no se rompe, pero lo va gastando
                if (tickCount % 20 == 0)
                    PosteEnergiaBlockEntity.golpeado(server, p, st);
                quieto = 0;
                entityData.set(TALADRANDO, true);
                return true;
            }
            if (sePuede(server, p, st)) {
                cual = p;
                break;
            }
        }
        if (cual == null)
            return false;
        if (!cual.equals(rompe)) {
            dejar();
            rompe = cual;
        }
        quieto = 0;
        entityData.set(TALADRANDO, true);
        getLookControl().setLookAt(cual.getX() + 0.5, cual.getY() + 0.5, cual.getZ() + 0.5);
        BlockState st = server.getBlockState(cual);
        boolean muro = st.getBlock() instanceof MuroBlindadoBlock;
        // los muros blindados aguantan: una grieta cada dos segundos
        progreso += 1 / (muro ? 40f : Math.max(8, Math.min(200, st.getDestroySpeed(server, cual) * 14)));
        if (tickCount % 3 == 0) {
            Vec3 c = cual.getCenter().subtract(d.scale(0.8));
            server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, st), c.x, c.y, c.z, 4, 0.2, 0.2, 0.2, 0.05);
            server.sendParticles(ParticleTypes.CRIT, c.x, c.y, c.z, 1, 0.1, 0.1, 0.1, 0.2);
        }
        if (tickCount % 12 == 0)
            server.playSound(null, cual, DefensaRegistro.SON_TALADRO.get(), SoundSource.HOSTILE, 0.8f, 0.9f + random.nextFloat() * 0.2f);
        server.destroyBlockProgress(getId(), cual, Math.min(9, (int) (progreso * 10)));
        if (progreso >= 1) {
            BlockPos p = cual;
            dejar();
            if (muro)
                MuroBlindadoBlock.agrietar(server, p);
            else
                server.destroyBlock(p, true, this);
        }
        return true;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.PIGLIN_BRUTE_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.PIGLIN_BRUTE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PIGLIN_BRUTE_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.8f;
    }
}
