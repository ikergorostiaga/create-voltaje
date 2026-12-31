package com.voltaje.cromo.ciber;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import com.voltaje.cromo.CromoRegistro;

/** Lo que defiende un servidor. Más fuerte cuanto más arriba esté, y se deshace en cubos al morir. */
public abstract class ProgramaMalo extends Monster {

    private static final EntityDataAccessor<Integer> NIVEL = SynchedEntityData.defineId(ProgramaMalo.class, EntityDataSerializers.INT);

    /** La partida a la que pertenece. Si se acaba, desaparece con ella. */
    @Nullable
    protected Sesion sesion;
    /** Los de las pruebas y las fotos no son de ninguna partida. */
    private boolean suelto = true;

    protected ProgramaMalo(EntityType<? extends ProgramaMalo> type, Level level) {
        super(type, level);
        xpReward = 0;
    }

    public static AttributeSupplier.Builder atributos(double vida, double velocidad, double dano) {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, vida).add(Attributes.MOVEMENT_SPEED, velocidad).add(Attributes.ATTACK_DAMAGE, dano).add(Attributes.FOLLOW_RANGE, 40)
                .add(Attributes.STEP_HEIGHT, 1.1).add(Attributes.SAFE_FALL_DISTANCE, 100).add(Attributes.ATTACK_KNOCKBACK, 0.4);
    }

    /** Su vida y su daño en cada nivel de servidor. */
    protected abstract double[] vidas();

    protected abstract double[] danos();

    /** El color de sus aristas. */
    public abstract int color();

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(NIVEL, 0);
    }

    public int getNivel() {
        return entityData.get(NIVEL);
    }

    public void preparar(@Nullable Sesion s, int nivel) {
        sesion = s;
        suelto = s == null;
        entityData.set(NIVEL, nivel);
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(vidas()[nivel]);
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(danos()[nivel]);
        setHealth(getMaxHealth());
    }

    @Override
    protected void registerGoals() {
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 5, false, false, null));
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (!suelto && (sesion == null || sesion.cerrada))
            discard();
    }

    @Override
    public boolean canAttack(LivingEntity x) {
        return !(x instanceof ProgramaMalo) && super.canAttack(x);
    }

    @Override
    public boolean hurt(DamageSource s, float dano) {
        return !(s.getEntity() instanceof ProgramaMalo) && super.hurt(s, dano);
    }

    protected static DustParticleOptions polvo(int color, float t) {
        return new DustParticleOptions(new org.joml.Vector3f((color >> 16 & 255) / 255f, (color >> 8 & 255) / 255f, (color & 255) / 255f), t);
    }

    @Override
    public void die(DamageSource s) {
        super.die(s);
        if (level() instanceof ServerLevel server)
            server.sendParticles(polvo(color(), 1.2f), getX(), getY() + getBbHeight() / 2, getZ(), 24, getBbWidth() * 0.4, getBbHeight() * 0.4, getBbWidth() * 0.4, 0.1);
        if (sesion != null)
            sesion.muerto(this);
    }

    /** Se deshace enseguida, sin caerse de lado. */
    @Override
    protected void tickDeath() {
        if (++deathTime >= 12 && !level().isClientSide && !isRemoved()) {
            level().broadcastEntityEvent(this, (byte) 60);
            remove(RemovalReason.KILLED);
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id != 60)
            super.handleEntityEvent(id);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource s) {
        return CromoRegistro.SON_VIRUS_GOLPE.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return CromoRegistro.SON_VIRUS_MUERE.get();
    }

    @Override
    protected void playStepSound(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState st) {
    }

    @Override
    protected boolean shouldDropLoot() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double d) {
        return false;
    }

    @Override
    protected boolean shouldDespawnInPeaceful() {
        return false;
    }

    @Override
    public boolean isSensitiveToWater() {
        return false;
    }

    /** No se guardan: la próxima vez que se entre, la sala los vuelve a sacar. */
    @Override
    public boolean shouldBeSaved() {
        return suelto && super.shouldBeSaved();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        t.putInt("Nivel", getNivel());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        entityData.set(NIVEL, Math.clamp(t.getInt("Nivel"), 0, 3));
    }
}
