package com.voltaje.cromo.client;

import com.voltaje.cromo.VoltajeCromo;
import com.voltaje.cromo.CromoRegistro;
import com.voltaje.cromo.cuerpo.Cuerpo;
import com.voltaje.cromo.cuerpo.CuerpoEventos;
import com.voltaje.cromo.cuerpo.Implante;
import com.voltaje.cromo.red.OrdenPayload;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** Las piernas de titanio: el supersalto y correr por las paredes. Cada jugador mueve su propio cuerpo, así que va en su juego. */
@EventBusSubscriber(modid = VoltajeCromo.MOD_ID, value = Dist.CLIENT)
public final class PiernasCliente {

    /** El impulso para subir 8, 13 y 20 bloques. */
    private static final double[] IMPULSO = { 1.2, 1.57, 2.01 };
    static final int CARGA = 20;

    static int carga = 0;
    private static boolean saltaba = false, enSuelo = true;
    /** Los ticks que le quedan de pared hasta que pise el suelo, y por dónde va ahora. */
    private static int queda = 0, lado = Cuerpo.PARED_NO, espera = 0;
    private static float giro = 0, giroAntes = 0;

    private PiernasCliente() {
    }

    static float parteCarga() {
        return Math.min(1, carga / (float) CARGA);
    }

    @SubscribeEvent
    public static void alTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.isPaused())
            return;
        Cuerpo c = Cuerpo.si(p);
        Cuerpo.Puesto t = c == null ? null : c.activo(Implante.PIERNAS_TITANIO);
        boolean salta = p.input.jumping;
        if (t == null || p.getAbilities().flying || p.isPassenger() || p.isInWater() || p.isInLava() || p.isFallFlying() || p.isSpectator()) {
            carga = 0;
            soltar();
        } else {
            supersalto(p, c, t, salta);
            pared(p, c, t, salta);
        }
        saltaba = salta;
        enSuelo = p.onGround();
        giroAntes = giro;
        float quiere = lado == Cuerpo.PARED_DERECHA ? 1 : lado == Cuerpo.PARED_IZQUIERDA ? -1 : 0;
        giro = Mth.lerp(0.25f, giro, quiere);
    }

    /** Agachado se carga; al saltar sale disparado hacia arriba y un poco hacia donde mira. */
    private static void supersalto(LocalPlayer p, Cuerpo c, Cuerpo.Puesto t, boolean salta) {
        boolean puede = c.energia() >= CuerpoEventos.feSupersalto(t.calidad);
        if (salta && !saltaba && enSuelo && carga >= 6 && puede) {
            float k = 0.35f + 0.65f * parteCarga();
            double v = IMPULSO[t.calidad.ordinal()] * Math.sqrt(k);
            Vec3 mira = Vec3.directionFromRotation(0, p.getYRot()), va = new Vec3(p.input.leftImpulse, 0, p.input.forwardImpulse).lengthSqr() > 0.01 ? mira.scale(0.55 * k) : Vec3.ZERO;
            p.setDeltaMovement(va.x, v, va.z);
            carga = 0;
            CromoTeclas.orden(OrdenPayload.SUPERSALTO, 0, 0);
            return;
        }
        if (p.isShiftKeyDown() && p.onGround() && puede) {
            if (++carga == CARGA)
                p.playSound(CromoRegistro.SON_ENCENDER.get(), 0.4f, 1.5f);
            if (carga < CARGA && carga % 3 == 0)
                p.level().addParticle(ParticleTypes.ELECTRIC_SPARK, p.getX() + (p.getRandom().nextDouble() - 0.5) * 0.6, p.getY() + 0.1, p.getZ() + (p.getRandom().nextDouble() - 0.5) * 0.6, 0, 0.08, 0);
        } else if (carga > 0)
            // al levantarse aguanta un momento
            carga = p.onGround() ? carga - 4 : 0;
        carga = Math.max(0, carga);
    }

    private static boolean hay(LocalPlayer p, Vec3 hacia, double cuanto) {
        return !p.level().noCollision(p, p.getBoundingBox().deflate(0, 0.3, 0).move(hacia.x * cuanto, 0.25, hacia.z * cuanto));
    }

    private static void soltar() {
        if (lado != Cuerpo.PARED_NO) {
            lado = Cuerpo.PARED_NO;
            CromoTeclas.orden(OrdenPayload.PARED, 0, 0);
        }
    }

    private static void pared(LocalPlayer p, Cuerpo c, Cuerpo.Puesto t, boolean salta) {
        if (espera > 0)
            espera--;
        if (p.onGround()) {
            queda = Math.round(t.valor(1) * 20);
            soltar();
            return;
        }
        boolean corre = p.input.forwardImpulse > 0.1f && (p.isSprinting() || lado != Cuerpo.PARED_NO) && !p.isShiftKeyDown() && queda > 0 && espera == 0 && c.energia() > CuerpoEventos.FE_PARED;
        Vec3 mira = Vec3.directionFromRotation(0, p.getYRot()), der = new Vec3(-mira.z, 0, mira.x);
        int nuevo = Cuerpo.PARED_NO;
        if (corre) {
            // primero por los lados; de frente, solo si no hay a los lados
            if (hay(p, der, 0.38))
                nuevo = Cuerpo.PARED_DERECHA;
            else if (hay(p, der.scale(-1), 0.38))
                nuevo = Cuerpo.PARED_IZQUIERDA;
            else if (hay(p, mira, 0.35))
                nuevo = Cuerpo.PARED_FRENTE;
        }
        if (nuevo == Cuerpo.PARED_NO) {
            soltar();
            return;
        }
        if (nuevo != lado) {
            lado = nuevo;
            CromoTeclas.orden(OrdenPayload.PARED, nuevo, 0);
        }
        // de frente cuesta el triple
        queda -= nuevo == Cuerpo.PARED_FRENTE ? 3 : 1;
        Vec3 v = p.getDeltaMovement(), hacia = nuevo == Cuerpo.PARED_DERECHA ? der : nuevo == Cuerpo.PARED_IZQUIERDA ? der.scale(-1) : mira;
        if (salta && !saltaba) {
            // salto desde la pared
            p.setDeltaMovement(-hacia.x * 0.42 + mira.x * (nuevo == Cuerpo.PARED_FRENTE ? 0 : 0.4), 0.62, -hacia.z * 0.42 + mira.z * (nuevo == Cuerpo.PARED_FRENTE ? 0 : 0.4));
            p.playSound(SoundEvents.PISTON_EXTEND, 0.4f, 1.6f);
            queda = Math.max(queda, 12);
            espera = 7;
            soltar();
            return;
        }
        if (nuevo == Cuerpo.PARED_FRENTE)
            p.setDeltaMovement(v.x * 0.6 + mira.x * 0.05, 0.34, v.z * 0.6 + mira.z * 0.05);
        else {
            // aguanta la altura al principio y al final se va cayendo
            double cae = queda > 15 ? Math.max(-0.02, v.y * 0.85) : -0.08;
            p.setDeltaMovement(mira.x * 0.36 + hacia.x * 0.06, cae, mira.z * 0.36 + hacia.z * 0.06);
        }
        p.resetFallDistance();
        if (p.tickCount % 2 == 0)
            p.level().addParticle(ParticleTypes.ELECTRIC_SPARK, p.getX() + hacia.x * 0.35, p.getY() + 0.1, p.getZ() + hacia.z * 0.35, -mira.x * 0.1, 0.05, -mira.z * 0.1);
        if (p.tickCount % 5 == 0)
            p.playSound(SoundEvents.NETHERITE_BLOCK_STEP, 0.5f, 1.4f);
    }

    /** La cámara se ladea al correr por la pared. */
    @SubscribeEvent
    public static void camara(ViewportEvent.ComputeCameraAngles event) {
        float g = Mth.lerp((float) event.getPartialTick(), giroAntes, giro);
        if (Math.abs(g) > 0.01f && Minecraft.getInstance().options.getCameraType().isFirstPerson())
            event.setRoll(event.getRoll() - 13 * g);
    }
}
