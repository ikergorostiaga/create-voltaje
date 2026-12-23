package com.voltaje.defensa.nucleo;

import java.util.EnumSet;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.phys.Vec3;

/** Los enemigos de una oleada van hacia el núcleo y lo golpean. Si por el camino ven a un jugador, van a por él. */
public class IrAlNucleoGoal extends Goal {

    private static final double CERCA = 2.4;

    private final PathfinderMob mob;
    private final BlockPos nucleo;
    private int camino = 0, golpe = 0, parado = 0;
    private Vec3 antes = Vec3.ZERO;

    public IrAlNucleoGoal(PathfinderMob mob, BlockPos nucleo) {
        this.mob = mob;
        this.nucleo = nucleo;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity t = mob.getTarget();
        return (t == null || !t.isAlive()) && nucleoBE() != null;
    }

    private NucleoBlockEntity nucleoBE() {
        return mob.level().isLoaded(nucleo) && mob.level().getBlockEntity(nucleo) instanceof NucleoBlockEntity n && n.enCurso() ? n : null;
    }

    @Override
    public void start() {
        camino = mob.getRandom().nextInt(10);
        parado = 0;
        antes = mob.position();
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
        NucleoBlockEntity n = nucleoBE();
        if (n == null)
            return;
        Vec3 c = nucleo.getCenter();
        mob.getLookControl().setLookAt(c.x, c.y, c.z, 30, 30);
        double alcance = CERCA + mob.getBbWidth() / 2;
        if (mob.getBoundingBox().distanceToSqr(c) <= alcance * alcance) {
            mob.getNavigation().stop();
            if (mob instanceof Creeper creeper) {
                creeper.ignite();
                return;
            }
            if (--golpe <= 0) {
                golpe = 20;
                mob.swing(InteractionHand.MAIN_HAND);
                if (mob instanceof ColosoEntity coloso) {
                    coloso.animarGolpe();
                    n.danar(15);
                } else {
                    n.danar(mob instanceof TaladradorEntity ? 5 : 2);
                }
            }
            return;
        }
        // el taladrador va siempre en línea recta: si hay algo delante, lo taladra
        if (mob instanceof TaladradorEntity t && mob.position().subtract(c).horizontalDistance() < 40) {
            mob.getNavigation().stop();
            boolean trabaja = (mob.horizontalCollision || t.taladrando()) && t.taladrar(c);
            mob.getMoveControl().setWantedPosition(c.x, trabaja ? mob.getY() : c.y, c.z, trabaja ? 0.4 : 1.0);
            return;
        }
        if (--camino <= 0) {
            camino = 30 + mob.getRandom().nextInt(20);
            // si en este rato casi no ha avanzado es que hay algo en medio
            parado = mob.position().distanceToSqr(antes) < 1 ? parado + 1 : 0;
            antes = mob.position();
            mob.getNavigation().moveTo(c.x, c.y, c.z, 1.0);
        }
        // sin camino: anda derecho hacia el núcleo, hasta chocar con el muro
        if (mob.getNavigation().isDone())
            mob.getMoveControl().setWantedPosition(c.x, c.y, c.z, 1.0);
        if (parado >= 2 && mob instanceof Creeper creeper)
            creeper.ignite();
        if (parado >= 1 && mob instanceof ColosoEntity coloso)
            coloso.embestir(c);
    }
}
