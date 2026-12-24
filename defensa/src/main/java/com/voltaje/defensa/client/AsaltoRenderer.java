package com.voltaje.defensa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.defensa.asalto.AsaltoEntity;
import com.voltaje.defensa.ovni.MarcianoEntity;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Los soldados de asalto y su Comandante, con el fogonazo del fusil y el paracaídas; y los marcianos, con su rayo verde. */
public class AsaltoRenderer<T extends AsaltoEntity> extends PiezasRenderer<T> {

    private static final float ESCALA_LONA = 1.7f;
    private final float escala;
    /** Los marcianos bajan por un rayo verde y disparan plasma. */
    private final boolean marciano;

    private AsaltoRenderer(EntityRendererProvider.Context context, Piezas piezas, float escala, boolean marciano) {
        super(context, piezas, (e, pt) -> Mth.lerp(pt, e.alzaAntes, e.alza));
        this.escala = escala;
        this.marciano = marciano;
    }

    public static AsaltoRenderer<AsaltoEntity> soldado(EntityRendererProvider.Context context) {
        return new AsaltoRenderer<>(context, new Piezas(DefensaPartials.ASALTO_CUERPO, DefensaPartials.ASALTO_CABEZA, DefensaPartials.ASALTO_PIERNA, DefensaPartials.ASALTO_BRAZOS), 1, false);
    }

    public static <C extends AsaltoEntity> AsaltoRenderer<C> comandante(EntityRendererProvider.Context context) {
        return new AsaltoRenderer<>(context, new Piezas(DefensaPartials.COMANDANTE_CUERPO, DefensaPartials.COMANDANTE_CABEZA, DefensaPartials.COMANDANTE_PIERNA, DefensaPartials.COMANDANTE_BRAZOS), 1.2f, false);
    }

    public static AsaltoRenderer<MarcianoEntity> marciano(EntityRendererProvider.Context context) {
        return new AsaltoRenderer<>(context, new Piezas(DefensaPartials.MARCIANO_CUERPO, DefensaPartials.MARCIANO_CABEZA, DefensaPartials.MARCIANO_PIERNA, DefensaPartials.MARCIANO_BRAZOS), 0.8f, true);
    }

    @Override
    public void render(T e, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        float t = e.tickCount + pt, suelta = e.edadSuelta(pt);
        ms.pushPose();
        if (marciano) {
            float brilla = e.enParacaidas() ? 1 : suelta >= 0 ? Math.max(0, 1 - suelta / 10) : 0;
            if (brilla > 0) {
                // una columna de luz de arriba abajo, y él flota dentro
                ms.pushPose();
                ms.translate(0, 9, 0);
                Torno.tractor(ms, buffer, 0.55f, 0.75f, 9, t, brilla, 0.25f, 1f, 0.4f);
                ms.popPose();
                luz = LightTexture.pack(15, LightTexture.sky(luz));
            }
        } else if (e.enParacaidas()) {
            // cuelga de la lona y se balancea; el eje está arriba
            ms.translate(0, 4.6, 0);
            ms.mulPose(Axis.ZP.rotationDegrees(7 * Mth.sin(t * 0.09f + e.getId())));
            ms.mulPose(Axis.XP.rotationDegrees(5 * Mth.sin(t * 0.07f + e.getId() * 2)));
            ms.translate(0, -4.6, 0);
            lona(ms, buffer, luz, 0, 1);
        } else if (suelta >= 0 && suelta < AsaltoEntity.RECOGE) {
            // recién caído, la lona se desinfla y queda tirada detrás
            float f = suelta / AsaltoEntity.RECOGE;
            ms.pushPose();
            ms.mulPose(Axis.YP.rotationDegrees(-e.yBodyRot));
            lona(ms, buffer, luz, f, 1 - Math.max(0, f - 0.7f) / 0.3f);
            ms.popPose();
        }
        ms.scale(escala, escala, escala);
        super.render(e, yaw, pt, ms, buffer, luz);
        ms.popPose();
    }

    /** cae: de 0 (abierta encima de él) a 1 (en el suelo). */
    private static void lona(PoseStack ms, MultiBufferSource buffer, int luz, float cae, float tam) {
        ms.pushPose();
        ms.translate(0, Mth.lerp(cae, 4.4f, 0.15f), -2.4 * cae);
        ms.scale(ESCALA_LONA * tam, ESCALA_LONA * tam * (1 - 0.88f * cae), ESCALA_LONA * tam);
        pieza(DefensaPartials.PARACAIDAS, ms, buffer, luz, OverlayTexture.NO_OVERLAY);
        ms.popPose();
        if (cae > 0.4f)
            return;
        var vc = buffer.getBuffer(RenderType.lines());
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4;
            Vec3 arriba = new Vec3(Math.cos(a) * 2.2, Mth.lerp(cae, 4.35f, 0.3f), Math.sin(a) * 2.2 - 2.4 * cae), abajo = new Vec3(i % 4 < 2 == i / 2 % 2 < 1 ? 0.2 : -0.2, 1.45, 0);
            Vec3 n = arriba.subtract(abajo).normalize();
            vc.addVertex(ms.last(), (float) abajo.x, (float) abajo.y, (float) abajo.z).setColor(0.85f, 0.82f, 0.75f, 1f).setNormal(ms.last(), (float) n.x, (float) n.y, (float) n.z);
            vc.addVertex(ms.last(), (float) arriba.x, (float) arriba.y, (float) arriba.z).setColor(0.85f, 0.82f, 0.75f, 1f).setNormal(ms.last(), (float) n.x, (float) n.y, (float) n.z);
        }
    }

    @Override
    protected void arma(T e, float pt, PoseStack ms, MultiBufferSource buffer) {
        if (marciano) {
            float edad = e.edadTiro(pt);
            if (edad >= 0 && edad < 3) {
                VehiculoRenderer.ir(ms, -3, -2.5, 18);
                Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), 0.6f * (1 - edad / 3), 0.3f, 1f, 0.4f, 1 - edad / 3);
            }
            return;
        }
        VehiculoRenderer.ir(ms, -3, -2.5, 19);
        VehiculoRenderer.fogonazo(ms, buffer, e.edadTiro(pt), 2, 0.4f, 12);
    }
}
