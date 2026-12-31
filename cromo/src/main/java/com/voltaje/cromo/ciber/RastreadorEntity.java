package com.voltaje.cromo.ciber;

import com.voltaje.cromo.CromoRegistro;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.level.Level;

/** El perro de presa: rápido, y viene cuando el rastro llega al tope. */
public class RastreadorEntity extends ProgramaMalo {

    public RastreadorEntity(EntityType<? extends RastreadorEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(2, new LeapAtTargetGoal(this, 0.5f));
        goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.1, true));
        goalSelector.addGoal(6, new RandomStrollGoal(this, 0.6));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Override
    protected double[] vidas() {
        return new double[] { 22, 32, 44, 58 };
    }

    @Override
    protected double[] danos() {
        return new double[] { 4, 5, 6.5, 8 };
    }

    @Override
    public int color() {
        return 0xFFB020;
    }

    @Override
    public void playAmbientSound() {
        playSound(CromoRegistro.SON_RASTREADOR.get(), 0.8f, 0.9f + random.nextFloat() * 0.2f);
    }

    @Override
    public int getAmbientSoundInterval() {
        return 90;
    }
}
