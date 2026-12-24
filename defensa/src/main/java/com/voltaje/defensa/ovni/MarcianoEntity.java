package com.voltaje.defensa.ovni;

import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.defensa.asalto.AsaltoEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Un marciano: poca vida, cabeza grande y pistola de plasma. Baja de los platillos por el rayo, no con paracaídas. */
public class MarcianoEntity extends AsaltoEntity {

    public MarcianoEntity(EntityType<? extends MarcianoEntity> type, Level level) {
        super(type, level);
        xpReward = 8;
    }

    public static AttributeSupplier.Builder atributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 18)
                .add(Attributes.ARMOR, 2)
                .add(Attributes.ATTACK_DAMAGE, 3)
                .add(Attributes.MOVEMENT_SPEED, 0.31)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 40);
    }

    /** Baja por el rayo verde. */
    @Override
    public void abrirParacaidas() {
        demoParacaidas(true);
        playSound(DefensaRegistro.SON_TRACTOR.get(), 1f, 1.5f);
    }

    @Override
    protected void posarse(ServerLevel server) {
        server.playSound(null, blockPosition(), DefensaRegistro.SON_MARCIANO.get(), SoundSource.HOSTILE, 1f, getVoicePitch());
    }

    @Override
    protected double alcance() {
        return 22;
    }

    @Override
    protected int rafaga() {
        return 2;
    }

    @Override
    protected int descanso() {
        return 38;
    }

    @Override
    protected void disparar(ServerLevel server, LivingEntity t) {
        setYBodyRot(getYHeadRot());
        double d = distanceTo(t);
        // apunta un poco por delante del que se mueve, y de lejos falla más
        Vec3 c = t.getBoundingBox().getCenter().add(t.getDeltaMovement().multiply(1, 0, 1).scale(d / 1.5 * 0.6)), boca = boca();
        double abre = 0.03 + 0.05 * d / alcance();
        c = c.add(random.nextGaussian() * abre * d, random.nextGaussian() * abre * d * 0.5, random.nextGaussian() * abre * d);
        PlasmaEntity.lanzar(server, this, boca, c, 1.3, 4, 0, false);
        server.playSound(null, getX(), getY(), getZ(), DefensaRegistro.SON_PLASMA.get(), SoundSource.HOSTILE, 0.9f, 1.25f + random.nextFloat() * 0.15f);
        avisarTiro();
    }

    private Vec3 boca() {
        Vec3 f = Vec3.directionFromRotation(0, yBodyRot);
        return getEyePosition().add(f.scale(0.7)).add(0, -0.35, 0);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide && enParacaidas() && random.nextInt(2) == 0)
            level().addParticle(ParticleTypes.GLOW, getX() + random.nextGaussian() * 0.4, getY() + random.nextDouble() * 1.6, getZ() + random.nextGaussian() * 0.4, 0, 0.05, 0);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return DefensaRegistro.SON_MARCIANO.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return DefensaRegistro.SON_MARCIANO.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return DefensaRegistro.SON_MARCIANO.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(SoundEvents.SLIME_SQUISH_SMALL, 0.12f, 1.4f);
    }

    @Override
    public float getVoicePitch() {
        return isDeadOrDying() ? 0.7f : 0.95f + (getId() % 5) * 0.06f;
    }
}
