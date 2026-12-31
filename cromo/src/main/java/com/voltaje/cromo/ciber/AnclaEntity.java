package com.voltaje.cromo.ciber;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** Un pilar de datos que alimenta el escudo del núcleo: mientras quede uno en pie, al Daemon casi no se le hace daño. */
public class AnclaEntity extends ProgramaMalo {

    public AnclaEntity(EntityType<? extends AnclaEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
    }

    @Override
    protected double[] vidas() {
        return new double[] { 28, 40, 54, 70 };
    }

    @Override
    protected double[] danos() {
        return new double[] { 0, 0, 0, 0 };
    }

    @Override
    public int color() {
        return 0xB04CFF;
    }

    @Override
    protected boolean isImmobile() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void knockback(double f, double x, double z) {
    }

    @Override
    public void push(double x, double y, double z) {
    }

    @Override
    public boolean causeFallDamage(float d, float m, DamageSource s) {
        return false;
    }
}
