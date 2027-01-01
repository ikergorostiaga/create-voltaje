package com.voltaje.enjambre.client;

import com.voltaje.enjambre.ser.Cuerpo;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;
import net.neoforged.neoforge.client.IArmPoseTransformer;

/**
 * Las posturas del alien: encorvado, con la mano tendida al absorber, el martillazo y los brazos abiertos mientras se forma.
 * En los jugadores se cuela por la lista de posturas de los brazos (META-INF/enumextensions.json), que se aplica con el cuerpo ya colocado.
 */
public final class Posturas {

    public static final EnumProxy<HumanoidModel.ArmPose> CUERPO = new EnumProxy<>(HumanoidModel.ArmPose.class, false, (IArmPoseTransformer) (m, e, brazo) -> {
        // el juego lo llama una vez por brazo: con la primera se coloca el cuerpo entero
        if (Posturas.pendiente)
            poner(m, e, Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));
        Posturas.pendiente = false;
    });
    static boolean pendiente = false;

    private Posturas() {
    }

    private static void a(ModelPart p, float k, float x, float y, float z) {
        p.xRot = Mth.lerp(k, p.xRot, x);
        p.yRot = Mth.lerp(k, p.yRot, y);
        p.zRot = Mth.lerp(k, p.zRot, z);
    }

    public static void poner(HumanoidModel<?> m, LivingEntity e, float pt) {
        Cuerpo c = CuerpoCapa.cuerpo(e);
        if (c == null)
            return;
        float t = e.tickCount + pt, s = Mth.sin(t * 0.07f) * 0.04f;
        if (!e.isSwimming() && !e.isPassenger()) {
            // algo encorvado, con los brazos separados y colgando
            m.rightArm.zRot += 0.1f + s;
            m.leftArm.zRot -= 0.1f + s;
            if (!m.crouching) {
                m.rightArm.xRot -= 0.1f;
                m.leftArm.xRot -= 0.1f;
            }
        }
        float ti = Mth.lerp(pt, c.giganteAntes, c.gigante);
        if (ti > 0 && c.golpe <= 0) {
            // el titán anda despacio, con los puños por delante y los brazos muy abiertos
            m.rightArm.zRot += 0.22f * ti;
            m.leftArm.zRot -= 0.22f * ti;
            m.rightArm.xRot = Mth.lerp(ti * 0.4f, m.rightArm.xRot, -0.35f);
            m.leftArm.xRot = Mth.lerp(ti * 0.4f, m.leftArm.xRot, -0.35f);
        }
        if (c.calambre > 0) {
            // tieso, con los brazos pegados y temblando
            float q = Mth.sin(t * 4.1f) * 0.06f;
            a(m.rightArm, 1, -0.5f + q, -0.3f, -0.05f);
            a(m.leftArm, 1, -0.5f - q, 0.3f, 0.05f);
            m.head.xRot = 0.35f + q;
            m.head.zRot = q;
        }
        float f = c.formado(pt);
        if (f < 1) {
            float k = Mth.clamp(Math.min(f * 5, (1 - f) * 5), 0, 1);
            a(m.rightArm, k, -0.35f + s, 0, 0.9f);
            a(m.leftArm, k, -0.35f - s, 0, -0.9f);
            a(m.rightLeg, k, 0, 0.1f, 0.12f);
            a(m.leftLeg, k, 0, -0.1f, -0.12f);
            a(m.head, k, -0.55f, 0, 0);
        }
        float alto = Mth.lerp(pt, e.xRotO, e.getXRot()) * Mth.DEG_TO_RAD - Mth.HALF_PI, tira = Math.max(Mth.lerp(pt, c.brazoAntes, c.brazo), Mth.lerp(pt, c.tiraAntes, c.tira));
        if (tira > 0)
            a(m.rightArm, tira, alto + Mth.sin(t * 0.8f) * 0.03f, m.head.yRot - 0.08f, 0);
        if (c.golpe > 0) {
            // lo levanta por encima de la cabeza y lo deja caer
            float g = c.golpe + pt, sube = Mth.clamp(g / 9, 0, 1), baja = Mth.clamp((g - 9) / (Cuerpo.PEGA - 9), 0, 1), fin = Mth.clamp((Cuerpo.GOLPE - g) / 7, 0, 1);
            sube = sube * sube * (3 - 2 * sube);
            a(m.rightArm, fin, Mth.lerp(baja * baja, -2.95f * sube, -0.62f), -0.15f * sube, 0.12f);
            a(m.leftArm, fin * sube, Mth.lerp(baja, -0.5f, 0.6f), 0, -0.35f);
            m.body.xRot += fin * Mth.lerp(baja, -0.18f * sube, 0.32f);
        }
        if (m instanceof PlayerModel<?> j) {
            j.leftPants.copyFrom(m.leftLeg);
            j.rightPants.copyFrom(m.rightLeg);
            j.leftSleeve.copyFrom(m.leftArm);
            j.rightSleeve.copyFrom(m.rightArm);
        }
        m.hat.copyFrom(m.head);
    }
}
