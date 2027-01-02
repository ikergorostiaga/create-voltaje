package com.voltaje.enjambre.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.enjambre.client.Anatomia.Miembro;
import com.voltaje.enjambre.ser.Andar;
import com.voltaje.enjambre.ser.Ataque;
import com.voltaje.enjambre.ser.Cuerpo;
import com.voltaje.enjambre.ser.Habilidad;
import com.voltaje.enjambre.ser.Materia;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

/** Une el cuerpo de nanites ({@link Anatomia}) con el juego: de dónde salen los datos de cada uno, sus luces, y lo que queda de él cuando no tiene cuerpo. */
public final class CuerpoDibujo {

    /** Lo que se dibuja de un cuerpo, sacado de quien lo lleva. */
    public static final class Vista extends Anatomia.Vista {

        public static Vista de(Cuerpo c, LivingEntity e, float pt) {
            Vista v = new Vista();
            v.color = c.color;
            v.tono = c.tono;
            v.vistas = c.vistas;
            v.filo = c.nivel(Habilidad.FILO);
            v.pinchos = c.nivel(Habilidad.PINCHOS);
            v.denso = c.nivel(Habilidad.DENSIDAD);
            v.masa = Mth.lerp(pt, c.veAntes, c.ve);
            v.formado = c.formado(pt);
            v.tiempo = e.tickCount + pt + e.getId() % 97 * 13;
            v.dolor = e.hurtTime > 0 ? Mth.clamp((e.hurtTime - pt) / 10f, 0, 1) : 0;
            v.come = Mth.lerp(pt, c.brazoAntes, c.brazo);
            v.tira = Mth.lerp(pt, c.tiraAntes, c.tira);
            v.pulso = Mth.lerp(pt, c.pulsoAntes, c.pulso);
            v.martillo = martillo(c, pt);
            v.corta = v.filo > 0 && e.getMainHandItem().isEmpty() ? Mth.sin(Mth.clamp(e.getAttackAnim(pt) * 1.15f, 0, 1) * Mth.PI) : 0;
            v.piel = c.piel();
            v.pielAntes = c.pielAntes < 0 ? null : Materia.TODAS[c.pielAntes % Materia.TODAS.length];
            v.muda = Mth.clamp((c.muda + pt) / 16, 0, 1);
            v.titan = Mth.lerp(pt, c.giganteAntes, c.gigante);
            v.prisa = Math.min(1.5f, c.andar.de(Andar.RITMO, pt)) * (0.5f + 0.5f * c.andar.de(Andar.CORRE, pt));
            v.furia = c.golpe > 0 || c.presa >= 0 || e.swinging || c.titan;
            v.peto = !e.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST).isEmpty();
            return v;
        }
    }

    private CuerpoDibujo() {
    }

    /** De 0 a 1, lo que se ha convertido el brazo en martillo. */
    static float martillo(Cuerpo c, float pt) {
        if (c.golpe <= 0)
            return 0;
        float t = c.golpe + pt;
        return Mth.clamp(Math.min(t / 8f, (Cuerpo.GOLPE - t) / 6f), 0, 1);
    }

    static ModelPart parte(HumanoidModel<?> m, Miembro de) {
        return switch (de) {
            case CABEZA -> m.head;
            case CUERPO -> m.body;
            case BRAZO_D -> m.rightArm;
            case BRAZO_I -> m.leftArm;
            case PIERNA_D -> m.rightLeg;
            case PIERNA_I -> m.leftLeg;
        };
    }

    // ------------------------------------------------------------------ el cuerpo entero

    public static void dibujar(PoseStack ms, MultiBufferSource b, int luz, int tinte, HumanoidModel<?> m, Vista v) {
        VertexConsumer vc = b.getBuffer(Celulas.tipo());
        Anatomia.cielo(ms);
        for (Miembro x : Miembro.values()) {
            ms.pushPose();
            parte(m, x).translateAndRotate(ms);
            Anatomia.miembro(ms, vc, luz, tinte, x, v);
            ms.popPose();
        }
    }

    // ------------------------------------------------------------------ cuando no tiene cuerpo

    /** El charco, con los ojos asomando por delante. Con el origen en el suelo y en bloques. */
    public static void charco(PoseStack ms, MultiBufferSource b, int luz, Vista v, float k, float talla, float mira, float vx, float vz, boolean ojos) {
        if (k <= 0.02f)
            return;
        float sx = -Mth.sin(mira), sz = Mth.cos(mira), cerca = !ojos ? 0 : Math.min(1, Celulas.fina(ms.last(), sx * 0.34f, 0.17f, sz * 0.34f) * 3);
        Metal.charco(b.getBuffer(Celulas.tipo()), ms.last(), luz, v, k, talla, mira, vx, vz, cerca);
        ms.pushPose();
        ms.translate(0, 0.1, 0);
        brillo(b, ms, 0.4f * k * talla, v.color, 0.35f * cerca);
        ms.popPose();
    }

    /** El núcleo solo: un cristal de luz que rueda, con las pocas nanites que le quedan dando vueltas. */
    public static void nucleo(PoseStack ms, MultiBufferSource b, int luz, Vista v, float rueda, float mira) {
        float late = 1 + 0.16f * Mth.sin(v.tiempo * 0.35f), y = 0.2f + 0.03f * Mth.sin(v.tiempo * 0.2f);
        Metal.nucleo(b.getBuffer(Celulas.tipo()), ms, luz, v, y, late, rueda, mira);
        ms.pushPose();
        ms.translate(0, y, 0);
        brillo(b, ms, 0.55f * late, v.color, 0.8f);
        ms.popPose();
    }

    // ------------------------------------------------------------------ la luz

    private static void brillo(MultiBufferSource b, PoseStack ms, float talla, int color, float a) {
        LuzEnjambre.cruz(b.getBuffer(LuzEnjambre.BRILLO), ms.last().pose(), talla, (color >> 16 & 255) / 255f, (color >> 8 & 255) / 255f, (color & 255) / 255f, a);
    }

    /** El resplandor del núcleo, de los ojos y de la mano. Va en una pasada aparte, que suma luz. */
    public static void luces(PoseStack ms, MultiBufferSource b, HumanoidModel<?> m, Vista v) {
        if (v.formado < 0.55f) {
            // mientras se junta, un remolino de luz a ras de suelo
            ms.pushPose();
            ms.translate(0, 1.35, 0);
            brillo(b, ms, 0.9f * (1 - v.formado), v.color, 0.5f);
            ms.popPose();
            return;
        }
        ms.pushPose();
        m.body.translateAndRotate(ms);
        ms.translate(0, 0.225, -0.25);
        brillo(b, ms, 0.24f + 0.03f * Mth.sin(v.tiempo * 0.22f) + 0.35f * v.pulso, v.color, 0.5f + 0.4f * v.pulso);
        if (v.titan > 0.05f)
            brillo(b, ms, (0.52f + 0.06f * Mth.sin(v.tiempo * 0.12f)) * v.titan, v.color, 0.5f * v.titan);
        ms.popPose();
        ms.pushPose();
        m.head.translateAndRotate(ms);
        ms.translate(0, -0.27, -0.27);
        brillo(b, ms, v.furia ? 0.24f : 0.16f, v.color, v.furia ? 0.5f : 0.26f);
        ms.popPose();
        float mano = Math.max(v.come, Math.max(v.tira * 0.6f, v.martillo));
        if (mano > 0.03f) {
            ms.pushPose();
            m.rightArm.translateAndRotate(ms);
            Anatomia.hastaLaMano(ms, Miembro.BRAZO_D, v);
            ms.translate(0, v.martillo > 0 ? 0.24 : 0.12, 0);
            brillo(b, ms, (v.martillo > 0 ? 0.75f : 0.34f) * mano * (0.9f + 0.1f * Mth.sin(v.tiempo)), v.color, 0.6f * mano);
            ms.popPose();
        }
    }

    /** El ataque que se ve en el dibujo de un objeto: su color. */
    static int color(Ataque a) {
        return switch (a) {
            case PINCHOS -> 0xFFB8C8D8;
            case TENTACULO -> 0xFF7CE0B0;
            case MARTILLO -> 0xFFFFB45C;
            case NUBE -> 0xFFB48CFF;
        };
    }
}
