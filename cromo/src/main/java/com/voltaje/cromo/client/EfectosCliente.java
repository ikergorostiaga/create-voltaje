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
            case EfectoPayload.INMERSION -> {
                if (yo)
                    com.voltaje.cromo.client.ciber.CiberCliente.dormirse(dato);
                nube(e, 30, 0.12);
            }
            case EfectoPayload.DESCONEXION -> {
                if (yo)
                    com.voltaje.cromo.client.ciber.CiberCliente.despertar(dato == 1);
                nube(e, 30, 0.12);
            }
            case EfectoPayload.CORTE -> ArmasCliente.corte(e, dato);
            case EfectoPayload.LATIGO -> ArmasCliente.latigazo(e, dato);
            case EfectoPayload.ENGANCHE -> ArmasCliente.enganche(e, dato);
            case EfectoPayload.PUNETAZO -> {
                ArmasCliente.golpear(e, false);
                var x = e.level().getEntity(dato);
                if (x != null) {
                    // la onda, donde ha dado
                    Vec3 v = x.position().add(0, x.getBbHeight() * 0.55, 0);
                    OndaCliente.nueva(v, 1.6f, 6, 1, 0.7f, 0.25f);
                    for (int i = 0; i < 6; i++)
                        e.level().addParticle(ParticleTypes.CLOUD, v.x, v.y, v.z, (r.nextDouble() - 0.5) * 0.4, r.nextDouble() * 0.2, (r.nextDouble() - 0.5) * 0.4);
                    if (yo)
                        Temblor.sumar(e.position(), 0.6f, 5, 8);
                }
            }
            case EfectoPayload.SUELO -> {
                float f = dato / 10f;
                OndaCliente.nueva(e.position(), f, 9, 1, 0.7f, 0.25f);
                OndaCliente.nueva(e.position(), f * 1.25f, 14, 1, 0.45f, 0.1f);
                Temblor.sumar(e.position(), 2.2f, 12, 18);
                ArmasCliente.golpear(e, true);
                for (int i = 0; i < 26; i++) {
                    double a = r.nextDouble() * Math.PI * 2;
                    e.level().addParticle(ParticleTypes.CLOUD, e.getX() + Math.cos(a) * 0.8, e.getY() + 0.1, e.getZ() + Math.sin(a) * 0.8, Math.cos(a) * 0.4, 0.05, Math.sin(a) * 0.4);
                }
            }
            case EfectoPayload.SALVA -> {
                if (yo)
                    Temblor.sumar(e.position(), 0.5f, 4 + dato * 3, 6);
            }
            case EfectoPayload.LENTO -> {
                OndaCliente.nueva(e.position().add(0, 0.9, 0), dato == 1 ? 9 : 4, 12, 0.3f, 1, 0.8f);
                nube(e, 20, 0.2);
            }
            case EfectoPayload.FURIA -> {
                OndaCliente.nueva(e.position().add(0, 0.9, 0), dato == 1 ? 5 : 2, 10, 1, 0.15f, 0.2f);
                if (dato == 1)
                    Temblor.sumar(e.position(), 1.4f, 12, 10);
            }
            case EfectoPayload.SUBIENDO -> HackeoCliente.subir(e, dato);
            case EfectoPayload.HACKEADO -> HackeoCliente.hackeado(e, dato);
            case EfectoPayload.FRITO -> {
                HackeoCliente.hackeado(e, dato);
                if (yo)
                    PsicosisCliente.glitch(30, 1);
            }
            case EfectoPayload.PSICOSIS -> {
                if (yo)
                    PsicosisCliente.glitch(dato > 0 ? 20 : 12, 1);
                if (dato > 0)
                    OndaCliente.nueva(e.position().add(0, 0.9, 0), 4, 12, 1, 0.1f, 0.35f);
            }
            case EfectoPayload.ESPASMO -> {
                nube(e, 16, 0.3);
                if (yo) {
                    PsicosisCliente.glitch(10, 0.8f);
                    Temblor.sumar(e.position(), 0.8f, 6, 6);
                }
            }
            case EfectoPayload.INHIBIDOR -> {
                OndaCliente.nueva(e.position().add(0, 0.9, 0), 3, 14, 0.3f, 0.6f, 1);
                if (yo)
                    PsicosisCliente.calmar();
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
