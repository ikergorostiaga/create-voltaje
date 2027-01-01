package com.voltaje.heroe.client;

import com.voltaje.heroe.traje.EnTrajeEntity;
import com.voltaje.heroe.traje.Puesto;
import com.voltaje.heroe.villano.AvionEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;
import net.neoforged.neoforge.client.IArmPoseTransformer;

/**
 * Las posturas de quien lleva un traje: flotar, volar a toda velocidad, disparar, aterrizar de rodillas, sujetar un avión o dejarse montar las piezas.
 * En los jugadores se cuela por la lista de posturas de los brazos (META-INF/enumextensions.json), que se aplica con el cuerpo ya colocado.
 */
public final class Poses {

    public static final EnumProxy<HumanoidModel.ArmPose> TRAJE = new EnumProxy<>(HumanoidModel.ArmPose.class, false, (IArmPoseTransformer) (m, e, brazo) -> {
        // el juego lo llama una vez por brazo: con la primera se coloca el cuerpo entero
        if (Poses.pendiente)
            poner(m, de(e, Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false)));
        Poses.pendiente = false;
    });
    static boolean pendiente = false;

    /** Cuánto hay de cada postura, de 0 a 1. */
    public static final class Postura {
        public float vuelo, tumba, brazoD, brazoI, aterriza, montando, sujeta, pecho, escudo, edad, cabeceo, ladeo;
    }

    private Poses() {
    }

    public static Postura de(LivingEntity e, float pt) {
        Postura r = new Postura();
        r.edad = e.tickCount + pt;
        r.cabeceo = Mth.lerp(pt, e.xRotO, e.getXRot());
        if (e instanceof EnTrajeEntity t) {
            r.vuelo = Mth.lerp(pt, t.vueloAntes, t.vuelo);
            r.tumba = Mth.lerp(pt, t.tumbaAntes, t.tumba);
            float k = Mth.lerp(pt, t.apuntaAntes, t.apunta);
            if (t.esta(EnTrajeEntity.IZQUIERDA) && !t.esta(EnTrajeEntity.FUEGO))
                r.brazoI = k;
            else
                r.brazoD = k;
            r.aterriza = suelo(t.aterriza, pt);
            r.pecho = t.conElPecho() ? Math.min(1, t.pecho / 12f) : 0;
            return r;
        }
        Puesto x = Puesto.si(e);
        if (x == null || !x.lleva())
            return r;
        r.vuelo = Mth.lerp(pt, x.vueloAntes, x.vuelo);
        r.tumba = Mth.lerp(pt, x.tumbaAntes, x.tumba);
        r.ladeo = Mth.lerp(pt, x.ladeoAntes, x.ladeo);
        float k = Mth.lerp(pt, x.brazoAntes, x.brazo);
        if (x.izquierda)
            r.brazoI = k;
        else
            r.brazoD = k;
        r.aterriza = suelo(x.aterriza, pt);
        float mo = x.montaje(pt);
        r.montando = x.listo() ? 0 : Mth.clamp(Math.min(mo * 8, (1 - mo) * 9), 0, 1);
        r.pecho = x.unirrayo > 0 ? Math.min(1, x.unirrayo / 12f) : 0;
        r.escudo = x.escudo ? 1 : 0;
        r.sujeta = e.getVehicle() instanceof AvionEntity ? 1 : 0;
        return r;
    }

    /** El golpe de rodilla: baja de golpe, aguanta y se levanta. */
    private static float suelo(int queda, float pt) {
        if (queda <= 0)
            return 0;
        float t = 26 - queda + pt;
        return Mth.clamp(Math.min(t / 2.5f, (26 - t) / 9f), 0, 1);
    }

    private static void a(ModelPart p, float k, float x, float y, float z) {
        p.xRot = Mth.lerp(k, p.xRot, x);
        p.yRot = Mth.lerp(k, p.yRot, y);
        p.zRot = Mth.lerp(k, p.zRot, z);
    }

    public static void poner(HumanoidModel<?> m, Postura p) {
        float s = Mth.sin(p.edad * 0.09f) * 0.05f, c = Mth.cos(p.edad * 0.07f) * 0.05f;
        if (p.montando > 0) {
            // de pie, con los brazos y las piernas algo abiertos, para que lleguen las piezas
            a(m.rightArm, p.montando, -0.15f, 0, 0.75f + s);
            a(m.leftArm, p.montando, -0.15f, 0, -0.75f - s);
            a(m.rightLeg, p.montando, 0, 0.1f, 0.13f);
            a(m.leftLeg, p.montando, 0, -0.1f, -0.13f);
        }
        if (p.vuelo > 0) {
            // flotando: las manos hacia abajo, sujetándose en los chorros
            a(m.rightArm, p.vuelo, 0.1f + s, -0.15f, 0.5f + c);
            a(m.leftArm, p.vuelo, 0.1f - s, 0.15f, -0.5f - c);
            a(m.rightLeg, p.vuelo, 0.3f + s, 0, 0.06f);
            a(m.leftLeg, p.vuelo, 0.06f - s, 0, -0.06f);
        }
        if (p.tumba > 0) {
            // tumbado: los brazos pegados, hacia atrás, y la cabeza al frente
            a(m.rightArm, p.tumba, 0.12f, 0, 0.22f + c * 0.5f);
            a(m.leftArm, p.tumba, 0.12f, 0, -0.22f - c * 0.5f);
            a(m.rightLeg, p.tumba, 0.05f + s, 0, 0.04f);
            a(m.leftLeg, p.tumba, 0.05f - s, 0, -0.04f);
            a(m.head, p.tumba, -1.25f, 0, 0);
        }
        if (p.pecho > 0) {
            a(m.rightArm, p.pecho, 0.55f, 0.2f, 0.65f);
            a(m.leftArm, p.pecho, 0.55f, -0.2f, -0.65f);
        }
        if (p.escudo > 0) {
            a(m.leftArm, p.escudo, -1.35f, 0.55f, 0);
            a(m.rightArm, p.escudo, -1.35f, -0.55f, 0);
        }
        float alto = (p.cabeceo * Mth.DEG_TO_RAD) * (1 - p.tumba) - Mth.HALF_PI * (1 + p.tumba * 0.95f);
        if (p.brazoD > 0)
            a(m.rightArm, p.brazoD, alto, m.head.yRot - 0.06f, 0);
        if (p.brazoI > 0)
            a(m.leftArm, p.brazoI, alto, m.head.yRot + 0.06f, 0);
        if (p.sujeta > 0) {
            a(m.rightArm, 1, -2.95f + s * 0.5f, 0, -0.18f);
            a(m.leftArm, 1, -2.95f - s * 0.5f, 0, 0.18f);
            a(m.rightLeg, 1, 0.3f + s, 0, 0.06f);
            a(m.leftLeg, 1, 0.05f - s, 0, -0.06f);
        }
        if (p.aterriza > 0) {
            // rodilla en tierra, un puño en el suelo y el otro brazo atrás
            a(m.rightArm, p.aterriza, -0.75f, 0.25f, 0.12f);
            a(m.leftArm, p.aterriza, 0.95f, 0, -0.75f);
            a(m.rightLeg, p.aterriza, 0.95f, 0, 0.05f);
            a(m.leftLeg, p.aterriza, -1.35f, 0, -0.08f);
            a(m.head, p.aterriza, 0.15f, 0, 0);
        }
        if (m instanceof net.minecraft.client.model.PlayerModel<?> j) {
            j.leftPants.copyFrom(m.leftLeg);
            j.rightPants.copyFrom(m.rightLeg);
            j.leftSleeve.copyFrom(m.leftArm);
            j.rightSleeve.copyFrom(m.rightArm);
        }
        m.hat.copyFrom(m.head);
    }

    /** Lo que baja el cuerpo al hincar la rodilla, en bloques. */
    public static float baja(Postura p) {
        return 0.3f * p.aterriza;
    }
}
