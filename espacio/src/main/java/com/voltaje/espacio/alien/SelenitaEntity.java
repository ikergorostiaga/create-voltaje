package com.voltaje.espacio.alien;

import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.luna.Luna;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;

/**
 * Selenita: el habitante de las cuevas de la Luna. De lejos escupe ácido y de cerca da zarpazos. Entre ellos se llaman: si le
 * pegas a uno, vienen todos los de alrededor.
 */
public class SelenitaEntity extends Monster implements Bicho {

    private static final byte ZARPAZO = 60, ESCUPE = 61;
    private int zarpazo = 0, escupe = 0, recarga = 40;

    public SelenitaEntity(EntityType<? extends SelenitaEntity> type, Level level) {
        super(type, level);
        xpReward = 10;
    }

    public static AttributeSupplier.Builder atributos() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 28).add(Attributes.ARMOR, 4).add(Attributes.ATTACK_DAMAGE, 6).add(Attributes.MOVEMENT_SPEED, 0.27)
                .add(Attributes.FOLLOW_RANGE, 28).add(Attributes.STEP_HEIGHT, 1.1).add(Attributes.JUMP_STRENGTH, 0.36);
    }

    /** Salen solos en las cuevas: sobre la roca de la Luna, sin cielo encima y sin una luz cerca. */
    public static boolean puedeSalir(EntityType<? extends Monster> type, ServerLevelAccessor level, MobSpawnType como, BlockPos pos, RandomSource r) {
        if (level.getDifficulty() == Difficulty.PEACEFUL)
            return false;
        if (como != MobSpawnType.NATURAL)
            return true;
        return !level.canSeeSky(pos) && level.getBrightness(LightLayer.SKY, pos) < 4 && level.getBrightness(LightLayer.BLOCK, pos) < 8 && level.getBlockState(pos.below()).is(Luna.SUELO);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, false));
        goalSelector.addGoal(6, new RandomStrollGoal(this, 0.8));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 10));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this, Bicho.class).setAlertOthers());
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        zarpazo = Math.max(0, zarpazo - 1);
        escupe = Math.max(0, escupe - 1);
        if (!(level() instanceof ServerLevel server))
            return;
        LivingEntity t = getTarget();
        if (recarga > 0)
            recarga--;
        else if (t != null && t.isAlive() && distanceToSqr(t) > 25 && distanceToSqr(t) < 22 * 22 && hasLineOfSight(t)) {
            recarga = 45 + random.nextInt(30);
            server.broadcastEntityEvent(this, ESCUPE);
            escupir(this, t, 1.05f, 3);
        }
    }

    /** Lanza una bola de ácido apuntando a donde va a estar. */
    static void escupir(LivingEntity quien, Entity a, float fuerza, double error) {
        AcidoEntity b = new AcidoEntity(quien, quien.level());
        Vec3 boca = quien.getEyePosition().add(quien.getLookAngle().scale(quien.getBbWidth() * 0.6));
        b.setPos(boca.x, boca.y - 0.1, boca.z);
        Vec3 d = a.getEyePosition().add(a.getDeltaMovement().multiply(6, 0, 6)).subtract(boca);
        // la gravedad del ácido no cambia de un mundo a otro: se apunta un poco por encima según lo lejos que esté
        b.shoot(d.x, d.y + d.horizontalDistance() * 0.05, d.z, fuerza, (float) error);
        quien.level().addFreshEntity(b);
        quien.playSound(EspacioRegistro.SON_ESCUPIR.get(), 1, 0.9f + quien.getRandom().nextFloat() * 0.3f);
    }

    @Override
    public boolean doHurtTarget(Entity e) {
        level().broadcastEntityEvent(this, ZARPAZO);
        return super.doHurtTarget(e);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == ZARPAZO)
            zarpazo = 10;
        else if (id == ESCUPE) {
            escupe = 10;
            Vec3 b = getEyePosition().add(getLookAngle().scale(0.5));
            for (int i = 0; i < 6; i++)
                level().addParticle(ParticleTypes.ITEM_SLIME, b.x, b.y - 0.1, b.z, 0, 0, 0);
        } else
            super.handleEntityEvent(id);
    }

    /** Lo que queda del zarpazo y del escupitajo, de 1 a 0. */
    public float zarpazo(float pt) {
        return Mth.clamp((zarpazo - pt) / 10f, 0, 1);
    }

    public float escupe(float pt) {
        return Mth.clamp((escupe - pt) / 10f, 0, 1);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return EspacioRegistro.SON_SELENITA.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return EspacioRegistro.SON_SELENITA_DANO.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return EspacioRegistro.SON_SELENITA_DANO.get();
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * (isDeadOrDying() ? 0.6f : 1);
    }

    @Override
    protected void playStepSound(BlockPos pos, net.minecraft.world.level.block.state.BlockState st) {
        playSound(SoundEvents.SPIDER_STEP, 0.2f, 0.8f);
    }
}
