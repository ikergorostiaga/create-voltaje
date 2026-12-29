package com.voltaje.defensa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.defensa.asalto.AsaltoEntity;
import com.voltaje.defensa.mar.PirataEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;

/** Los piratas: con sable, con trabuco o el capitán. Vuelan dando vueltas al salir del cañón y bajan en paracaídas. */
public class PirataRenderer extends PiezasRenderer<PirataEntity> {

    private static final Piezas[] TIPOS = {
            new Piezas(DefensaPartials.PIRATA_CUERPO, DefensaPartials.PIRATA_CABEZA, DefensaPartials.PIRATA_PIERNA, DefensaPartials.PIRATA_BRAZOS),
            new Piezas(DefensaPartials.PIRATA_CUERPO_TRABUCO, DefensaPartials.PIRATA_CABEZA_TRABUCO, DefensaPartials.PIRATA_PIERNA, DefensaPartials.PIRATA_BRAZOS_TRABUCO),
            new Piezas(DefensaPartials.PIRATA_CUERPO_CAPITAN, DefensaPartials.PIRATA_CABEZA_CAPITAN, DefensaPartials.PIRATA_PIERNA_CAPITAN, DefensaPartials.PIRATA_BRAZOS_CAPITAN) };

    public PirataRenderer(EntityRendererProvider.Context context) {
        super(context, TIPOS[0], PirataRenderer::postura);
    }

    /** Al dar un tajo, los brazos suben por encima de la cabeza y bajan de golpe. */
    private static float postura(PirataEntity e, float pt) {
        if (e.vuela())
            return 2.2f;
        float alza = Mth.lerp(pt, e.alzaAntes, e.alza), edad = e.edadTiro(pt);
        if (e.getVariante() != PirataEntity.TRABUCO && edad >= 0 && edad < 8)
            return edad < 2 ? Mth.lerp(edad / 2, alza, 2.7f) : Mth.lerp((edad - 2) / 6, 2.7f, alza) * (edad < 5 ? 1 : 0.6f);
        return alza;
    }

    @Override
    protected Piezas piezas(PirataEntity e) {
        return TIPOS[Mth.clamp(e.getVariante(), 0, 2)];
    }

    @Override
    public void render(PirataEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        float t = e.tickCount + pt, suelta = e.edadSuelta(pt), escala = e.getScale();
        ms.pushPose();
        if (e.vuela()) {
            // da volteretas alrededor de la barriga
            float cuerpo = Mth.rotLerp(pt, e.yBodyRotO, e.yBodyRot);
            ms.translate(0, 1, 0);
            ms.mulPose(Axis.YP.rotationDegrees(-cuerpo));
            ms.mulPose(Axis.XP.rotationDegrees(t * 27 % 360));
            ms.mulPose(Axis.YP.rotationDegrees(cuerpo));
            ms.translate(0, -1, 0);
        } else if (e.enParacaidas()) {
            ms.translate(0, 4.6, 0);
            ms.mulPose(Axis.ZP.rotationDegrees(9 * Mth.sin(t * 0.1f + e.getId())));
            ms.mulPose(Axis.XP.rotationDegrees(6 * Mth.sin(t * 0.08f + e.getId() * 2)));
            ms.translate(0, -4.6, 0);
            AsaltoRenderer.lona(ms, buffer, luz, 0, 1);
        } else if (suelta >= 0 && suelta < AsaltoEntity.RECOGE) {
            float f = suelta / AsaltoEntity.RECOGE;
            ms.pushPose();
            ms.mulPose(Axis.YP.rotationDegrees(-e.yBodyRot));
            AsaltoRenderer.lona(ms, buffer, luz, f, 1 - Math.max(0, f - 0.7f) / 0.3f);
            ms.popPose();
        }
        ms.scale(escala, escala, escala);
        super.render(e, yaw, pt, ms, buffer, luz);
        ms.popPose();
    }

    @Override
    protected void arma(PirataEntity e, float pt, PoseStack ms, MultiBufferSource buffer) {
        if (e.getVariante() == PirataEntity.SABLE)
            return;
        boolean trabuco = e.getVariante() == PirataEntity.TRABUCO;
        // el capitán solo echa fuego cuando dispara de lejos
        if (!trabuco && e.getTarget() != null && e.distanceTo(e.getTarget()) < 4)
            return;
        if (trabuco)
            VehiculoRenderer.ir(ms, -3, -1.5, 20);
        else
            VehiculoRenderer.ir(ms, 3.4, -2, 13);
        VehiculoRenderer.fogonazo(ms, buffer, e.edadTiro(pt), trabuco ? 4 : 2.5f, trabuco ? 1.1f : 0.5f, 0);
    }

    /** Uno de la tripulación, de adorno en la cubierta: con los pies en el origen y mirando a +z. alza: de 0, brazos bajados, a 1, apuntando. */
    static void figura(PoseStack ms, MultiBufferSource buffer, int luz, int variante, float t, float alza) {
        Piezas p = TIPOS[variante];
        int golpe = OverlayTexture.NO_OVERLAY;
        ms.pushPose();
        VehiculoRenderer.ir(ms, 0, Math.abs(Mth.sin(t * 0.05f)) * 0.4, 0);
        for (int lado = -1; lado <= 1; lado += 2) {
            ms.pushPose();
            VehiculoRenderer.ir(ms, 2.6 * lado, CADERA, 0);
            ms.mulPose(Axis.ZP.rotationDegrees(4 * lado));
            pieza(p.pierna(), ms, buffer, luz, golpe);
            ms.popPose();
        }
        ms.pushPose();
        VehiculoRenderer.ir(ms, 0, CADERA, 0);
        pieza(p.cuerpo(), ms, buffer, luz, golpe);
        ms.popPose();
        ms.pushPose();
        VehiculoRenderer.ir(ms, 0, CUELLO, 0);
        ms.mulPose(Axis.YP.rotationDegrees(28 * Mth.sin(t * 0.021f + variante * 2)));
        pieza(p.cabeza(), ms, buffer, luz, golpe);
        ms.popPose();
        ms.pushPose();
        VehiculoRenderer.ir(ms, 0, HOMBRO, 0);
        ms.mulPose(Axis.XP.rotationDegrees(Mth.lerp(alza, 38, 0) + 3 * Mth.sin(t * 0.08f)));
        pieza(p.brazos(), ms, buffer, luz, golpe);
        ms.popPose();
        ms.popPose();
    }
}
