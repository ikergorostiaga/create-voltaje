package com.voltaje.defensa.mar;

import org.jetbrains.annotations.Nullable;

import com.voltaje.defensa.Danos;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.defensa.VoltajeDefensa;
import com.voltaje.defensa.asalto.AsaltoEntity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.Vec3;

/** Los piratas: el del sable, el del trabuco y el capitán. Salen disparados de sus barcos dando vueltas por el aire y abren un paracaídas para caer dentro de la base. */
public class PirataEntity extends AsaltoEntity {

    public static final int SABLE = 0, TRABUCO = 1, CAPITAN = 2;
    private static final EntityDataAccessor<Integer> VARIANTE = SynchedEntityData.defineId(PirataEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> VUELA = SynchedEntityData.defineId(PirataEntity.class, EntityDataSerializers.BOOLEAN);
    private static final double GRAVEDAD = 0.05;

    public PirataEntity(EntityType<? extends PirataEntity> type, Level level) {
        super(type, level);
        xpReward = 9;
    }

    public static AttributeSupplier.Builder atributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 24)
                .add(Attributes.ARMOR, 2)
                .add(Attributes.ATTACK_DAMAGE, 5)
                .add(Attributes.MOVEMENT_SPEED, 0.31)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 40);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(VARIANTE, SABLE).define(VUELA, false);
    }

    @Override
    @Nullable
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance dificultad, MobSpawnType motivo, @Nullable SpawnGroupData grupo) {
        if (motivo == MobSpawnType.SPAWN_EGG)
            setVariante(level.getRandom().nextInt(8) == 0 ? CAPITAN : level.getRandom().nextInt(2));
        return super.finalizeSpawn(level, dificultad, motivo, grupo);
    }

    public int getVariante() {
        return entityData.get(VARIANTE);
    }

    public void setVariante(int v) {
        entityData.set(VARIANTE, Mth.clamp(v, 0, 2));
        if (v == CAPITAN) {
            base(Attributes.MAX_HEALTH, 130);
            base(Attributes.ARMOR, 8);
            base(Attributes.ATTACK_DAMAGE, 8);
            base(Attributes.SCALE, 1.22);
            base(Attributes.KNOCKBACK_RESISTANCE, 0.6);
            xpReward = 60;
        }
        setHealth(getMaxHealth());
    }

    private void base(net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> que, double cuanto) {
        AttributeInstance a = getAttribute(que);
        if (a != null)
            a.setBaseValue(cuanto);
    }

    @Override
    protected ResourceKey<LootTable> getDefaultLootTable() {
        return getVariante() == CAPITAN ? ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, "entities/capitan_pirata")) : super.getDefaultLootTable();
    }

    // ------------------------------------------------------------------ por los aires

    public boolean vuela() {
        return entityData.get(VUELA);
    }

    /** Dando vueltas, para Ponder. */
    public void demoVuelo(boolean si) {
        entityData.set(VUELA, si);
    }

    /** Sale disparado hacia allí: sube, y al empezar a caer abre el paracaídas. */
    public void volar(Vec3 a) {
        Vec3 d = a.subtract(position()).multiply(1, 0, 1);
        double l = d.length(), v = Math.max(0, l - 5 - random.nextDouble() * 5) / 30;
        setDeltaMovement((l < 0.1 ? Vec3.ZERO : d.scale(Math.min(v, 1.9) / l)).add(0, 1.1 + random.nextDouble() * 0.12, 0));
        entityData.set(VUELA, true);
        hasImpulse = true;
    }

    @Override
    public void travel(Vec3 v) {
        if (!vuela()) {
            super.travel(v);
            return;
        }
        Vec3 m = getDeltaMovement();
        move(MoverType.SELF, m);
        fallDistance = 0;
        setDeltaMovement(horizontalCollision ? 0 : m.x, m.y - GRAVEDAD, horizontalCollision ? 0 : m.z);
        if (level().isClientSide)
            return;
        if (onGround() || isInWater())
            entityData.set(VUELA, false);
        else if (m.y < -0.3) {
            entityData.set(VUELA, false);
            setDeltaMovement(m.x * 0.15, -0.1, m.z * 0.15);
            abrirParacaidas();
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide && vuela())
            for (int i = 0; i < 2; i++)
                level().addParticle(ParticleTypes.LARGE_SMOKE, getX() + random.nextGaussian() * 0.2, getY() + 0.9, getZ() + random.nextGaussian() * 0.2, 0, 0, 0);
    }

    // ------------------------------------------------------------------ pelear

    @Override
    protected double vista() {
        return casa() != null ? 32 : 24;
    }

    @Override
    protected double alcance() {
        return switch (getVariante()) {
            case TRABUCO -> 9;
            case CAPITAN -> 14;
            default -> 3;
        };
    }

    @Override
    protected int rafaga() {
        return 1;
    }

    @Override
    protected int descanso() {
        LivingEntity t = getTarget();
        return switch (getVariante()) {
            case TRABUCO -> 48;
            case CAPITAN -> t != null && distanceTo(t) < 4 ? 14 : 34;
            default -> 14;
        };
    }

    @Override
    protected void disparar(ServerLevel server, LivingEntity t) {
        if (vuela())
            return;
        setYBodyRot(getYHeadRot());
        double d = distanceTo(t);
        if (getVariante() != TRABUCO && d < 3.6) {
            // un tajo
            float dano = (float) getAttributeValue(Attributes.ATTACK_DAMAGE);
            if (t.hurt(damageSources().mobAttack(this), dano))
                t.knockback(getVariante() == CAPITAN ? 0.7 : 0.3, getX() - t.getX(), getZ() - t.getZ());
            Vec3 f = Vec3.directionFromRotation(0, yBodyRot).scale(1.2);
            server.sendParticles(ParticleTypes.SWEEP_ATTACK, getX() + f.x, getY() + 1.2, getZ() + f.z, 1, 0, 0, 0, 0);
            server.playSound(null, getX(), getY(), getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1, 0.85f + random.nextFloat() * 0.2f);
            swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            avisarTiro();
            return;
        }
        if (getVariante() == SABLE)
            return;
        Vec3 c = t.getBoundingBox().getCenter();
        if (getVariante() == TRABUCO) {
            // un puñado de metralla: de cerca, casi toda da
            int dan = 0;
            for (int i = 0; i < 6; i++)
                if (random.nextDouble() > 0.1 + 0.6 * d / alcance())
                    dan++;
            if (dan > 0) {
                Danos.disparo(server, t, dan * 1.6f, this);
                t.knockback(0.25 * dan, getX() - t.getX(), getZ() - t.getZ());
            }
            Vec3 b = getEyePosition().add(Vec3.directionFromRotation(getXRot(), getYHeadRot()).scale(1.1)).add(0, -0.35, 0);
            server.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, b.x, b.y, b.z, 3, 0.1, 0.1, 0.1, 0.01);
            server.sendParticles(ParticleTypes.LARGE_SMOKE, b.x, b.y, b.z, 8, 0.15, 0.1, 0.15, 0.04);
            server.playSound(null, getX(), getY(), getZ(), DefensaRegistro.SON_TRABUCO.get(), SoundSource.HOSTILE, 1.5f, 0.95f + random.nextFloat() * 0.1f);
        } else {
            // el pistolón del capitán
            if (random.nextDouble() > 0.2 + 0.3 * d / alcance()) {
                Danos.disparo(server, t, 5, this);
                server.sendParticles(ParticleTypes.CRIT, c.x, c.y, c.z, 4, 0.15, 0.2, 0.15, 0.1);
            }
            server.playSound(null, getX(), getY(), getZ(), DefensaRegistro.SON_TRABUCO.get(), SoundSource.HOSTILE, 1.1f, 1.45f + random.nextFloat() * 0.1f);
        }
        avisarTiro();
    }

    // ------------------------------------------------------------------ guardar y sonidos

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Variante", getVariante());
        tag.putBoolean("Vuela", vuela());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        float vida = getHealth();
        // los atributos ya vienen guardados; con un summon a mano hay que ponerlos
        if (tag.contains("Variante")) {
            setVariante(tag.getInt("Variante"));
            if (tag.contains("Health"))
                setHealth(vida);
        }
        entityData.set(VUELA, tag.getBoolean("Vuela"));
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return DefensaRegistro.SON_PIRATA.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 200;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.VINDICATOR_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.VINDICATOR_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return getVariante() == CAPITAN ? 0.7f : 0.9f + getId() % 5 * 0.07f;
    }
}
