package com.voltaje.defensa.senuelo;

import java.util.EnumSet;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.phys.Vec3;

/** Los enemigos que tienen cerca un señuelo encendido van a por él, salvo que ya estén peleando con alguien a su lado. */
public class IrAlSenueloGoal extends Goal {

    /** Si su objetivo está más cerca que esto, no les engaña. */
    private static final double PELEANDO = 6;

    private final PathfinderMob mob;
    @Nullable
    private BlockPos senuelo;
    private int camino = 0, golpe = 0;

    public IrAlSenueloGoal(PathfinderMob mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    private boolean ocupado() {
        LivingEntity t = mob.getTarget();
        return t != null && t.isAlive() && t.distanceToSqr(mob) < PELEANDO * PELEANDO;
    }

    @Override
    public boolean canUse() {
        if (ocupado())
            return false;
        senuelo = SenueloBlockEntity.cercano(mob.level(), mob.blockPosition());
        return senuelo != null;
    }

    @Override
    public boolean canContinueToUse() {
        return !ocupado() && senuelo != null && SenueloBlockEntity.encendido(mob.level(), senuelo);
    }

    @Override
    public void start() {
        camino = 0;
    }

    @Override
    public void stop() {
        mob.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        if (senuelo == null)
            return;
        Vec3 c = senuelo.getCenter().add(0, 0.8, 0);
        mob.getLookControl().setLookAt(c.x, c.y, c.z, 30, 30);
        double alcance = 1.9 + mob.getBbWidth() / 2;
        if (mob.getBoundingBox().distanceToSqr(senuelo.getCenter()) <= alcance * alcance) {
            mob.getNavigation().stop();
            if (mob instanceof Creeper creeper) {
                creeper.ignite();
                return;
            }
            if (--golpe <= 0) {
                golpe = 20;
                mob.swing(InteractionHand.MAIN_HAND);
                if (mob.level().getBlockEntity(senuelo) instanceof SenueloBlockEntity s)
                    s.golpear();
            }
            return;
        }
        if (--camino <= 0) {
            camino = 20 + mob.getRandom().nextInt(20);
            mob.getNavigation().moveTo(c.x, senuelo.getY(), c.z, 1.1);
        }
        if (mob.getNavigation().isDone())
            mob.getMoveControl().setWantedPosition(c.x, senuelo.getY(), c.z, 1.1);
    }
}
