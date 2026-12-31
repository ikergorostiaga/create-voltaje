package com.voltaje.feria.client;

import com.voltaje.feria.noria.NoriaBlockEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/** Las chispas que suelta la noria de vez en cuando por el aro, si está en ese modo. */
public final class NoriaCliente {

    private NoriaCliente() {
    }

    public static void brillar(NoriaBlockEntity n) {
        Minecraft mc = Minecraft.getInstance();
        if (n.luces != 3 || mc.player == null || mc.player.distanceToSqr(n.centro()) > 80 * 80)
            return;
        RandomSource r = n.getLevel().random;
        if (r.nextInt(3) != 0)
            return;
        double a = r.nextDouble() * Math.PI * 2;
        Vec3 c = n.centro();
        var l = n.frente().getClockWise();
        n.getLevel().addParticle(ParticleTypes.FIREWORK, c.x + l.getStepX() * n.radio() * Math.sin(a), c.y - n.radio() * Math.cos(a), c.z + l.getStepZ() * n.radio() * Math.sin(a), r.nextGaussian() * 0.03, 0.02, r.nextGaussian() * 0.03);
    }
}
