package com.voltaje.defensa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.defensa.mar.BarcoGuerraEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

/** El barco de guerra: el casco (Casco) y encima sus piezas; las torres, el cañón de popa, los antiaéreos y el radar se mueven. */
public class BarcoGuerraRenderer extends VehiculoRenderer<BarcoGuerraEntity> {

    public BarcoGuerraRenderer(EntityRendererProvider.Context context) {
        super(context, 0);
    }

    /** Una pieza hecha con la base en (8, -16, 8), en bloques desde la quilla. */
    private static void base(dev.engine_room.flywheel.lib.model.baked.PartialModel modelo, PoseStack ms, MultiBufferSource buffer, int luz, double x, double y, double z) {
        ms.pushPose();
        ms.translate(x, y, z);
        poner(modelo, ms, buffer, luz, 8, -16, 8);
        ms.popPose();
    }

    @Override
    public void render(BarcoGuerraEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        float t = e.tickCount + pt;
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(-yaw));
        // las olas lo mecen, y al girar o disparar se tumba
        ms.translate(0, BarcoGuerraEntity.CALADO + Mth.sin(t * 0.045f) * 0.035, 0);
        ms.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(pt, e.balanceoAntes, e.balanceo) + Mth.sin(t * 0.033f) * 0.6f));
        ms.mulPose(Axis.XP.rotationDegrees(Mth.lerp(pt, e.cabeceoAntes, e.cabeceo) + Mth.sin(t * 0.027f + 1) * 0.35f));
        ms.translate(0, -BarcoGuerraEntity.CALADO, 0);
        Casco.GUERRA.dibujar(ms, buffer, luz, OverlayTexture.NO_OVERLAY, -1);
        base(DefensaPartials.BARCO_CASETA, ms, buffer, luz, 0, 2.15, -0.6);
        base(DefensaPartials.BARCO_PUENTE, ms, buffer, luz, 0, 3.42, -0.6);
        base(DefensaPartials.BARCO_POPA_CASETA, ms, buffer, luz, 0, 2.15, -3.5);
        base(DefensaPartials.BARCO_CHIMENEA, ms, buffer, luz, 0, 3.08, -3.2);
        base(DefensaPartials.BARCO_MASTIL, ms, buffer, luz, 0, 3.42, -1.72);
        base(DefensaPartials.BARCO_MASTIL_ALTO, ms, buffer, luz, 0, 6.4, -1.97);
        base(DefensaPartials.BARCO_PROA, ms, buffer, luz, 0, 2.58, 6.7);
        ms.pushPose();
        ms.translate(0, 6, -1.4);
        ms.mulPose(Axis.YP.rotationDegrees(e.averiado() || e.getEnergia() <= 0 ? 30 : t * 4));
        poner(DefensaPartials.BARCO_RADAR, ms, buffer, luz, 8, -16, 8);
        ms.popPose();
        for (int s = -1; s <= 1; s += 2) {
            ms.pushPose();
            ms.translate(s * 1.62, 2.72, -3.3);
            poner(DefensaPartials.BARCO_BOTE, ms, buffer, luz, 8, 0, 8);
            ms.popPose();
            base(DefensaPartials.BARCO_TINA, ms, buffer, luz, s * BarcoGuerraEntity.ANTIAEREO.x, 2.13, BarcoGuerraEntity.ANTIAEREO.z);
            ms.pushPose();
            ms.translate(s * 1.32, 2.4, 7.15);
            ms.mulPose(Axis.YP.rotationDegrees(-s * 20));
            poner(DefensaPartials.BARCO_ANCLA, ms, buffer, luz);
            ms.popPose();
        }
        for (int i = 0; i < 2; i++)
            torre(e, i, yaw, pt, ms, buffer, luz);
        popa(e, yaw, pt, ms, buffer, luz);
        antiaereo(e, 3, yaw, pt, ms, buffer, luz);
        antiaereo(e, 4, yaw, pt, ms, buffer, luz);
        // el fogonazo de las ametralladoras del puente
        for (int s = -1; s <= 1; s += 2) {
            ms.pushPose();
            ms.translate(s * 1.4, 4, 0);
            ms.mulPose(Axis.YP.rotationDegrees(-(e.getGiro(1, pt) - yaw)));
            ms.translate(0, 0, 0.9);
            fogonazo(ms, buffer, e.edadTiro(pt), 1.6f, 0.35f, 30);
            ms.popPose();
        }
        ms.pushPose();
        ms.translate(0, 2.2, -8.75);
        Bandera.asta(ms, buffer, luz, 1.7f);
        ms.translate(0, 1.7, 0);
        ms.mulPose(Axis.YP.rotationDegrees(180));
        Bandera.dibujar(ms, buffer, luz, Bandera.VOLTAJE, t, 1.35f, 0.8f, 0.4f + e.estela.rapidez);
        ms.popPose();
        ms.popPose();
        super.render(e, yaw, pt, ms, buffer, luz);
    }

    private static void torre(BarcoGuerraEntity e, int i, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        double[] p = BarcoGuerraEntity.TORRES[i];
        ms.pushPose();
        ms.translate(0, p[0], p[1]);
        // la barbeta baja hasta meterse en la cubierta
        poner(DefensaPartials.BARCO_BARBETA, ms, buffer, luz, 8, 2, 8);
        ms.mulPose(Axis.YP.rotationDegrees(-(e.getGiro(i, pt) - yaw)));
        poner(DefensaPartials.BARCO_TORRE, ms, buffer, luz, 8, -16, 8);
        for (int k = 0; k < 2; k++) {
            float edad = e.edadCanon(i * 2 + k, pt), golpe = edad < 16 ? 1 - edad / 16 : 0;
            ms.pushPose();
            ms.translate(k == 0 ? BarcoGuerraEntity.CANON_X : -BarcoGuerraEntity.CANON_X, BarcoGuerraEntity.CANON_Y, 0);
            ms.mulPose(Axis.XP.rotationDegrees(-e.getAlza(i, pt)));
            ir(ms, 0, 0, -9 * golpe * golpe);
            poner(DefensaPartials.BARCO_TUBO, ms, buffer, luz, 8, 8, -16);
            ms.translate(0, 0, BarcoGuerraEntity.CANON_LARGO + 0.3);
            fogonazo(ms, buffer, edad, 7, 3f, 0);
            ms.popPose();
        }
        ms.popPose();
    }

    private static void popa(BarcoGuerraEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        ms.pushPose();
        ms.translate(BarcoGuerraEntity.POPA.x, BarcoGuerraEntity.POPA.y, BarcoGuerraEntity.POPA.z);
        ms.mulPose(Axis.YP.rotationDegrees(-(e.getGiro(2, pt) - yaw)));
        poner(DefensaPartials.BARCO_POPA, ms, buffer, luz, 8, -16, 8);
        ms.translate(0, BarcoGuerraEntity.POPA_Y, 0);
        ms.mulPose(Axis.XP.rotationDegrees(-e.getAlza(2, pt)));
        float edad = e.edadPopa(pt);
        ms.pushPose();
        ir(ms, 0, 0, edad < 5 ? -3 * (1 - edad / 5) : 0);
        poner(DefensaPartials.BARCO_POPA_TUBOS, ms, buffer, luz, 8, 8, 0);
        ms.popPose();
        for (int s = -1; s <= 1; s += 2) {
            ms.pushPose();
            ms.translate(s * 3.4 / 16, 0, BarcoGuerraEntity.POPA_LARGO + 0.1);
            fogonazo(ms, buffer, edad, 2.6f, 0.75f, 40);
            ms.popPose();
        }
        ms.popPose();
    }

    private static void antiaereo(BarcoGuerraEntity e, int i, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        Entity b = e.blanco(i);
        ms.pushPose();
        ms.translate(i == 3 ? BarcoGuerraEntity.ANTIAEREO.x : -BarcoGuerraEntity.ANTIAEREO.x, BarcoGuerraEntity.ANTIAEREO.y, BarcoGuerraEntity.ANTIAEREO.z);
        ms.mulPose(Axis.YP.rotationDegrees(-(e.getGiro(i, pt) - yaw)));
        poner(DefensaPartials.BARCO_AA, ms, buffer, luz, 8, -16, 8);
        ms.translate(0, BarcoGuerraEntity.AA_Y, 0);
        ms.mulPose(Axis.XP.rotationDegrees(-e.getAlza(i, pt)));
        poner(DefensaPartials.BARCO_AA_TUBOS, ms, buffer, luz);
        if (b != null) {
            ms.translate(0, 0, BarcoGuerraEntity.AA_LARGO + 0.1);
            // dispara cada cuatro ticks, uno y otro a destiempo
            fogonazo(ms, buffer, (e.tickCount + i * 2) % 4 + pt, 1.8f, 0.45f, Math.max(1, e.distanceTo(b) - 2));
        }
        ms.popPose();
    }
}
