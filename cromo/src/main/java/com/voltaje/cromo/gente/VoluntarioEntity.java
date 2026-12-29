package com.voltaje.cromo.gente;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

/** Quien prueba el cromo en las escenas de ayuda: una persona cualquiera, sin nada que hacer. */
public class VoluntarioEntity extends PathfinderMob {

    public VoluntarioEntity(EntityType<? extends VoluntarioEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder atributos() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 20).add(Attributes.MOVEMENT_SPEED, 0.25);
    }

    @Override
    public boolean removeWhenFarAway(double d) {
        return false;
    }
}
