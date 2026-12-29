package com.voltaje.cromo.client;

import com.voltaje.client.Temblor;
import com.voltaje.cromo.VoltajeCromo;
import com.voltaje.cromo.cuerpo.Implante;
import com.voltaje.cromo.red.EfectoPayload;
import com.voltaje.cromo.sillon.SillonBlockEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Los efectos que solo son para la vista: chispas, ondas, y lo que sale en la pantalla del que lleva los implantes. */
@EventBusSubscriber(modid = VoltajeCromo.MOD_ID, value = Dist.CLIENT)
public final class EfectosCliente {

    /** Lo que se está enseñando en la pantalla, y los ticks que lleva. */
    static Implante arranca;
    static int arranque = -1, corazon = -1;

    private EfectosCliente() {
    }

    public static void recibir(LivingEntity e, int que, int dato) {
        boolean yo = e == Minecraft.getInstance().player;
        RandomSource r = e.getRandom();
        switch (que) {
            case EfectoPayload.ARRANQUE -> {
                if (yo && dato >= 0 && dato < Implante.values().length) {
                    arranca = Implante.values()[dato];
                    arranque = 0;
                }
                nube(e, 24, 0.25);
            }
            case EfectoPayload.SUPERSALTO -> {
                OndaCliente.nueva(e.position(), 2.6f, 9, 0.3f, 0.95f, 1);
                if (yo)
                    Temblor.sumar(e.position(), 0.7f, 6, 10);
                for (int i = 0; i < 14; i++)
                    e.level().addParticle(ParticleTypes.CLOUD, e.getX(), e.getY() + 0.1, e.getZ(), (r.nextDouble() - 0.5) * 0.5, 0.02, (r.nextDouble() - 0.5) * 0.5);
            }
            case EfectoPayload.CAIDA -> {
                float f = Mth.clamp(dato / 20f, 0.25f, 1);
                OndaCliente.nueva(e.position(), 2 + 3.5f * f, 12, 0.3f, 0.95f, 1);
                Temblor.sumar(e.position(), 0.8f + 1.8f * f, 8 + Math.round(8 * f), 14);
                for (int i = 0; i < 20 * f; i++) {
                    double a = r.nextDouble() * Math.PI * 2;
                    e.level().addParticle(ParticleTypes.CLOUD, e.getX() + Math.cos(a) * 0.6, e.getY() + 0.1, e.getZ() + Math.sin(a) * 0.6, Math.cos(a) * 0.3 * f, 0.03, Math.sin(a) * 0.3 * f);
                }
            }
            case EfectoPayload.CAMUFLAJE -> nube(e, dato == 1 ? 40 : 24, 0.08);
            case EfectoPayload.CORAZON -> {
                if (yo)
                    corazon = 0;
                OndaCliente.nueva(e.position().add(0, 0.9, 0), 4.5f, 12, 1, 0.25f, 0.3f);
                Temblor.sumar(e.position(), 1.2f, 10, 10);
            }
            default -> {
            }
        }
    }

    private static void nube(LivingEntity e, int cuantas, double fuerza) {
        RandomSource r = e.getRandom();
        for (int i = 0; i < cuantas; i++)
            e.level().addParticle(ParticleTypes.ELECTRIC_SPARK, e.getX() + (r.nextDouble() - 0.5) * 0.9, e.getY() + r.nextDouble() * e.getBbHeight(), e.getZ() + (r.nextDouble() - 0.5) * 0.9,
                    (r.nextDouble() - 0.5) * fuerza, r.nextDouble() * fuerza, (r.nextDouble() - 0.5) * fuerza);
    }

    @SubscribeEvent
    public static void alTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.isPaused())
            return;
        if (mc.player == null)
            arranque = corazon = -1;
        if (arranque >= 0 && ++arranque > CromoHud.ARRANQUE)
            arranque = -1;
        if (corazon >= 0 && ++corazon > CromoHud.CORAZON)
            corazon = -1;
        // las chispas del láser del sillón
        if (mc.level != null && mc.player != null && mc.level.getGameTime() % 2 == 0)
            for (var a : mc.level.getEntitiesOfClass(com.voltaje.cromo.sillon.AsientoSillonEntity.class, mc.player.getBoundingBox().inflate(24))) {
                SillonBlockEntity s = a.sillon();
                if (s != null && s.opera() > 12 && s.brazos > 0.9f && s.hueco() != null)
                    chispas(s, mc.level.random);
            }
    }

    private static void chispas(SillonBlockEntity s, RandomSource r) {
        double[] d = SillonRenderer.donde(s.hueco());
        Vec3 v = PacienteCliente.punto(s, d[0], d[1] + 0.06, 0.18);
        for (int i = 0; i < 3; i++)
            s.getLevel().addParticle(ParticleTypes.ELECTRIC_SPARK, v.x, v.y, v.z, (r.nextDouble() - 0.5) * 0.5, 0.15 + r.nextDouble() * 0.3, (r.nextDouble() - 0.5) * 0.5);
        if (r.nextInt(3) == 0)
            s.getLevel().addParticle(ParticleTypes.SMOKE, v.x, v.y, v.z, 0, 0.03, 0);
        if (r.nextInt(4) == 0)
            s.getLevel().addParticle(ParticleTypes.LAVA, v.x, v.y, v.z, 0, 0, 0);
    }
}
