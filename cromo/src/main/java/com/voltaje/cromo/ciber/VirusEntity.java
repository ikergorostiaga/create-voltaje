package com.voltaje.cromo.ciber;

import com.voltaje.cromo.CromoRegistro;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.level.Level;

/** Un cubo lleno de pinchos que salta a la cara. Los grandes, al morir, se parten en dos pequeños. */
public class VirusEntity extends ProgramaMalo {

    public VirusEntity(EntityType<? extends VirusEntity> type, Level level) {
        super(type, level);
    }

    public boolean pequeno() {
        return getAttributeValue(Attributes.SCALE) < 0.8;
    }

    public void encoger() {
        getAttribute(Attributes.SCALE).setBaseValue(0.55);
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(getMaxHealth() * 0.4);
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.4);
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(getAttributeBaseValue(Attributes.ATTACK_DAMAGE) * 0.6);
        setHealth(getMaxHealth());
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(2, new LeapAtTargetGoal(this, 0.42f));
        goalSelector.addGoal(3, new MeleeAttackGoal(this, 1, true));
        goalSelector.addGoal(6, new RandomStrollGoal(this, 0.7));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Override
    protected double[] vidas() {
        return new double[] { 10, 15, 21, 28 };
    }

    @Override
    protected double[] danos() {
        return new double[] { 1.5, 2.5, 4, 5.5 };
    }

    @Override
    public int color() {
        return 0xFF2A4A;
    }

    @Override
    public void die(DamageSource s) {
        // los hijos, antes de avisar de que ha muerto, para que la sala no se dé por limpia
        if (!dead && !pequeno() && level() instanceof ServerLevel server)
            for (int i = -1; i <= 1; i += 2) {
                VirusEntity v = CromoRegistro.VIRUS.get().create(server);
                if (v == null)
                    continue;
                v.preparar(sesion, getNivel());
                v.encoger();
                v.moveTo(getX() + i * 0.3, getY() + 0.2, getZ(), getYRot(), 0);
                v.setDeltaMovement(i * 0.25, 0.3, random.nextGaussian() * 0.15);
                v.setTarget(getTarget());
                server.addFreshEntity(v);
                if (sesion != null)
                    sesion.vivos.add(v);
            }
        super.die(s);
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * (pequeno() ? 1.5f : 1);
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getAmbientSound() {
        return CromoRegistro.SON_VIRUS.get();
    }
}
