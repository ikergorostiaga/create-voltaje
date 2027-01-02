package com.voltaje.enjambre.ser;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** Cómo se viene moviendo un cuerpo, suavizado: de aquí salen los pasos y las posturas. Solo se lleva en el juego de cada uno, para el dibujo. */
public final class Andar {

    /** Los pasos dados (1 son dos pisadas), lo deprisa que va (1 es andando), cuánto va de lado, si corre, si está en el aire, lo que sube o cae, el golpe al aterrizar, agachado, volando y lo que va girando. */
    public static final int PASO = 0, RITMO = 1, LADO = 2, CORRE = 3, AIRE = 4, SUBE = 5, PLANTA = 6, AGACHA = 7, VUELA = 8, CURVA = 9;
    private final float[] ahora = new float[10], antes = new float[10];
    private double ux, uy, uz;
    private boolean sabe = false;
    private int enAire = 0;
    private float caida = 0;

    public float de(int cual, float pt) {
        return Mth.lerp(pt, antes[cual], ahora[cual]);
    }

    private void hacia(int cual, float meta, float cuanto) {
        ahora[cual] = Mth.lerp(cuanto, ahora[cual], meta);
    }

    /** Una vez por tick. La talla es la de su cuerpo: uno grande da los pasos más largos. */
    public void tick(LivingEntity e, float talla) {
        System.arraycopy(ahora, 0, antes, 0, ahora.length);
        // no se fía de la posición de antes que guarda el juego: en las escenas de ayuda no cambia
        float dx = (float) (e.getX() - ux), dy = (float) (e.getY() - uy), dz = (float) (e.getZ() - uz), d = Mth.sqrt(dx * dx + dz * dz);
        ux = e.getX();
        uy = e.getY();
        uz = e.getZ();
        if (!sabe || d > 4 || Math.abs(dy) > 6) {
            sabe = true;
            dx = dy = dz = d = 0;
        }
        boolean monta = e.isPassenger(), agua = e.isInWater() && !e.onGround(), suelto = !e.onGround() && !monta && (e instanceof Player || Math.abs(dy) > 0.01f), planea = e instanceof Player p && p.getAbilities().flying;
        float yaw = e.yBodyRot * Mth.DEG_TO_RAD, frente = -dx * Mth.sin(yaw) + dz * Mth.cos(yaw), lado = dx * Mth.cos(yaw) + dz * Mth.sin(yaw), va = monta ? 0 : Math.min(1.7f, d / 0.216f / talla);
        hacia(RITMO, va, 0.35f);
        hacia(LADO, d < 0.02f || monta ? 0 : Mth.clamp(lado / d, -1, 1), 0.25f);
        hacia(CORRE, e.isSprinting() && va > 0.7f && !monta ? 1 : 0, 0.22f);
        float r = ahora[RITMO], zancada = Mth.lerp(Mth.clamp((r - 0.3f) / 0.7f, 0, 1), 1.15f, 2.15f) + 0.55f * ahora[CORRE];
        ahora[PASO] += (frente < -0.3f * d ? -1 : 1) * (monta ? 0 : d) / talla / zancada * (ahora[AIRE] > 0.6f ? 0.4f : 1);
        if (ahora[PASO] > 1000 || ahora[PASO] < -1000) {
            ahora[PASO] = Mth.frac(ahora[PASO]);
            antes[PASO] = ahora[PASO];
        }
        enAire = suelto || agua ? enAire + 1 : 0;
        if (suelto)
            caida = dy;
        if (e.onGround() && ahora[AIRE] > 0.55f && caida < -0.2f)
            ahora[PLANTA] = Mth.clamp(-caida * 1.15f, 0.25f, 1);
        else
            ahora[PLANTA] *= 0.74f;
        // bajando escalones no llega a estar en el aire
        hacia(AIRE, enAire > 2 || enAire > 0 && dy > 0.2f ? 1 : 0, enAire > 0 ? 0.35f : 0.5f);
        hacia(SUBE, agua ? 0 : Mth.clamp(dy * 2.1f, -1, 1), 0.4f);
        hacia(AGACHA, e.isCrouching() ? 1 : 0, 0.35f);
        hacia(VUELA, planea || enAire > 12 && Math.abs(dy) < 0.02f ? 1 : 0, 0.15f);
        hacia(CURVA, Mth.clamp(Mth.wrapDegrees(e.yBodyRot - e.yBodyRotO) / 18, -1, 1) * Math.min(1, r), 0.2f);
    }
}
