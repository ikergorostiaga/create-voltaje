package com.voltaje.defensa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.defensa.vehiculo.TanqueEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;

/** El tanque: orugas con sus eslabones, que corren cada una a su velocidad, y la torre, que gira por su cuenta. */
public class TanqueRenderer extends VehiculoRenderer<TanqueEntity> {

    /** Por dónde va la cinta, en píxeles (z, y), y a qué distancia del centro está cada oruga. */
    private static final double[][] CINTA = { { -13.6, 0.2 }, { 9.4, 0.2 }, { 17.6, 5.2 }, { 17.9, 8.6 }, { 15, 11 }, { -20, 11 }, { -22.9, 8.6 }, { -22.6, 5.2 } };
    private static final double LADO = 14.3;
    private static final int ESLABONES = 32;
    private static final double[] LARGO = new double[CINTA.length];
    private static final double TOTAL;
    static {
        double total = 0;
        for (int i = 0; i < CINTA.length; i++) {
            double[] a = CINTA[i], b = CINTA[(i + 1) % CINTA.length];
            LARGO[i] = Math.hypot(b[0] - a[0], b[1] - a[1]);
            total += LARGO[i];
        }
        TOTAL = total;
    }

    public TanqueRenderer(EntityRendererProvider.Context context) {
        super(context, 1.6f);
    }

    @Override
    public void render(TanqueEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(-yaw));
        poner(DefensaPartials.TANQUE_CASCO, ms, buffer, luz, 8, 0, 8);
        // la de la izquierda (+x) y la de la derecha
        oruga(ms, buffer, luz, LADO, Mth.lerp(pt, e.orugaIAntes, e.orugaI) * 16);
        oruga(ms, buffer, luz, -LADO, Mth.lerp(pt, e.orugaDAntes, e.orugaD) * 16);
        ms.popPose();

        ms.pushPose();
        ms.translate(0, TanqueEntity.TORRE_Y, 0);
        ms.mulPose(Axis.YP.rotationDegrees(-e.getTorre(pt)));
        float pesada = e.edadPesada(pt), golpe = pesada < 14 ? 1 - pesada / 14 : 0;
        // al disparar, la torre cabecea
        ms.mulPose(Axis.XP.rotationDegrees(-2.5f * golpe));
        poner(DefensaPartials.TANQUE_TORRE, ms, buffer, luz, 8, 0, 8);
        ms.translate(0, TanqueEntity.CANON_Y, 6 / 16.0);
        ms.mulPose(Axis.XP.rotationDegrees(-e.getCanon(pt)));
        ms.pushPose();
        ir(ms, 3.5, -0.5, 11);
        fogonazo(ms, buffer, e.edadTiro(pt), 1.6f, 0.4f, 24);
        ms.popPose();
        ir(ms, 0, 0, -6 * golpe * golpe);
        poner(DefensaPartials.TANQUE_CANON, ms, buffer, luz);
        ir(ms, 0, 0, 22);
        poner(DefensaPartials.TANQUE_BOCA, ms, buffer, luz);
        ir(ms, 0, 0, 5);
        fogonazo(ms, buffer, pesada, 6, 2.4f, 0);
        ms.popPose();
        super.render(e, yaw, pt, ms, buffer, luz);
    }

    private static void oruga(PoseStack ms, MultiBufferSource buffer, int luz, double x, float andado) {
        for (int i = 0; i < 6; i++) {
            boolean chica = i >= 4;
            ms.pushPose();
            ir(ms, x, chica ? 7.4 : 4.2, chica ? (i == 4 ? 14 : -19) : -13 + 7.5 * i);
            ms.mulPose(Axis.XP.rotation(andado / (chica ? 3.4f : 4f)));
            poner(chica ? DefensaPartials.TANQUE_RUEDA_CHICA : DefensaPartials.TANQUE_RUEDA, ms, buffer, luz);
            ms.popPose();
        }
        // la parte que toca el suelo se queda quieta: visto desde el tanque, va hacia atrás
        double paso = TOTAL / ESLABONES, d0 = Mth.positiveModulo(-andado, (float) paso);
        for (int k = 0; k < ESLABONES; k++) {
            double d = d0 + k * paso;
            int i = 0;
            while (i < LARGO.length - 1 && d > LARGO[i])
                d -= LARGO[i++];
            double[] a = CINTA[i], b = CINTA[(i + 1) % CINTA.length];
            double f = d / LARGO[i];
            ms.pushPose();
            ir(ms, x, a[1] + (b[1] - a[1]) * f, a[0] + (b[0] - a[0]) * f);
            ms.mulPose(Axis.XP.rotation((float) (Math.PI - Math.atan2(b[1] - a[1], b[0] - a[0]))));
            poner(DefensaPartials.TANQUE_ESLABON, ms, buffer, luz, 8, 7.2, 8);
            ms.popPose();
        }
    }
}
