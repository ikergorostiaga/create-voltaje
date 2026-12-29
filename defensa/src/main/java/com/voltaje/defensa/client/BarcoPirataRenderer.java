package com.voltaje.defensa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.defensa.mar.BarcoPirataEntity;
import com.voltaje.defensa.mar.PirataEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** La balandra y el galeón: el casco (Casco), los palos con sus velas, los cañones que saltan hacia atrás al disparar y la tripulación. */
public class BarcoPirataRenderer extends EntityRenderer<BarcoPirataEntity> {

    /** Un triángulo de vela: sus tres puntos y lo que se hincha. */
    private record Foque(float[] a, float[] b, float[] c, float hincha) {
    }

    /** Uno de la tripulación: x, y, z, hacia dónde mira, qué pirata es y lo que levanta los brazos. */
    private record Marino(double x, double y, double z, float mira, int cual, float alza) {
    }

    /**
     * Dónde va cada cosa, en bloques desde la quilla. Son los números de MONTAJE en herramientas/texturas/arte_defensa_v10.py.
     * palos: x, y, z, alto y grados hacia proa. vergas: y, z y largo. velas: si lleva calavera, y, z, ancho arriba, ancho abajo, alto y
     * lo que se hincha. jarcias: z, x, y, media anchura y altura de arriba. banderas: y, z, largo y alto.
     */
    private record Plano(Casco casco, float[][] palos, float[][] vergas, float[][] velas, Foque[] foques, float[][] jarcias, double timonY, double timonZ, double[][] faroles,
            double mascaronY, double mascaronZ, float[][] banderas, double cofaY, double[] barriles, double[] cofre, Marino[] marinos) {
    }

    private static final int S = PirataEntity.SABLE, T = PirataEntity.TRABUCO, C = PirataEntity.CAPITAN;

    private static final Plano BALANDRA = new Plano(Casco.BALANDRA, new float[][] { { 0, 1.7f, 0.8f, 9.2f, 0 }, { 0, 2.7f, 4.9f, 3.6f, 68 } }, new float[][] { { 9.2f, 0.8f, 4 }, { 5.2f, 0.8f, 4.9f } },
            new float[][] { { 1, 9.05f, 1.15f, 3.7f, 4.6f, 3.8f, 0.75f } },
            new Foque[] { new Foque(new float[] { 0, 9.6f, 0.5f }, new float[] { 0, 3.1f, 0.5f }, new float[] { 0, 3.4f, -5 }, 0.35f),
                    new Foque(new float[] { 0, 5.2f, 1.7f }, new float[] { 0, 4.1f, 7.9f }, new float[] { 0, 3.2f, 4.4f }, 0.2f) },
            new float[][] { { 0.8f, 1.55f, 2.25f, 0.8f, 8.2f } }, 2.35, -4.2, new double[][] { { 0, 3, -5.35 } }, 2.7, 5.5, new float[][] { { 10.9f, 0.8f, 1.7f, 1.1f } }, 0, new double[] { -0.6, 1.7, -2.4 },
            new double[] { 0.55, 2.35, -3.7 }, new Marino[] { new Marino(0, 2.35, -4.85, 0, T, 0.6f), new Marino(-0.35, 1.7, -1, -100, S, 0.2f), new Marino(0.3, 1.78, 2.6, 15, S, 1.6f) });

    private static final Plano GALEON = new Plano(Casco.GALEON, new float[][] { { 0, 4.2f, -5.2f, 7.6f, 0 }, { 0, 2.9f, 0.6f, 13.4f, 0 }, { 0, 3.9f, 5.4f, 10, 0 }, { 0, 4.8f, 8.9f, 5.6f, 66 } },
            new float[][] { { 14.1f, 0.6f, 4.9f }, { 10, 0.6f, 7 }, { 12.6f, 5.4f, 4 }, { 9.2f, 5.4f, 5.5f } },
            new float[][] { { 0, 13.95f, 1, 4.6f, 5.8f, 3.5f, 0.7f }, { 1, 9.85f, 1.05f, 6.6f, 7, 4.9f, 1 }, { 0, 12.45f, 5.8f, 3.7f, 4.6f, 2.9f, 0.55f }, { 0, 9.05f, 5.85f, 5.1f, 5.5f, 3.7f, 0.75f } },
            new Foque[] { new Foque(new float[] { 0, 11.2f, -5.5f }, new float[] { 0, 6.6f, -5.5f }, new float[] { 0, 7.4f, -9.9f }, 0.3f),
                    new Foque(new float[] { 0, 9.4f, 6.95f }, new float[] { 0, 7, 13.7f }, new float[] { 0, 5.4f, 9.4f }, 0.3f) },
            new float[][] { { 0.6f, 2.62f, 3.6f, 0.7f, 12.4f }, { 5.4f, 2.35f, 4.65f, 0.6f, 11 } }, 5.7, -8.1, new double[][] { { -1.4, 6.55, -9.75 }, { 1.4, 6.55, -9.75 }, { 0, 6.6, -9.85 } }, 4.55, 9.75,
            new float[][] { { 16.3f, 0.6f, 2.5f, 1.6f }, { 13.9f, 5.4f, 1.5f, 1 } }, 11.2, new double[] { 1.3, 2.9, -2.4 }, new double[] { -1.2, 2.9, -2.6 },
            new Marino[] { new Marino(0, 5.7, -8.85, 0, C, 0.6f), new Marino(1.1, 5.7, -7, 60, T, 0.3f), new Marino(-1.2, 2.9, -0.9, -80, S, 0.2f), new Marino(1.2, 2.9, 1.9, 95, S, 0.4f),
                    new Marino(-1, 2.9, 3, -60, T, 0.8f), new Marino(0.6, 3.9, 7, 10, S, 1.7f), new Marino(0.1, 11.24, 1, 0, S, 1.3f) });

    public BarcoPirataRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(BarcoPirataEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        Plano p = e.clase().galeon() ? GALEON : BALANDRA;
        float t = e.tickCount + pt, calado = (float) BarcoPirataEntity.CALADO;
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(pt, e.yRotO, e.getYRot())));
        ms.translate(0, calado + Mth.sin(t * 0.05f + e.getId()) * 0.05, 0);
        ms.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(pt, e.balanceoAntes, e.balanceo) + Mth.sin(t * 0.04f + e.getId()) * 1.3f));
        ms.mulPose(Axis.XP.rotationDegrees(Mth.lerp(pt, e.cabeceoAntes, e.cabeceo) + Mth.sin(t * 0.031f + 1) * 0.8f));
        ms.translate(0, -calado, 0);
        p.casco.dibujar(ms, buffer, luz, OverlayTexture.pack(OverlayTexture.u(0), OverlayTexture.v(e.hurtTime > 0 && !e.hundiendose())), -1);
        velamen(p, e.viento(), t, ms, buffer, luz);
        canones(e, pt, ms, buffer, luz);
        ms.pushPose();
        ms.translate(0, p.timonY, p.timonZ);
        VehiculoRenderer.poner(DefensaPartials.BARCO_PEDESTAL, ms, buffer, luz, 8, -16, 8);
        ms.translate(0, 1, 0.24);
        ms.mulPose(Axis.ZP.rotationDegrees(40 * Mth.sin(t * 0.02f)));
        VehiculoRenderer.poner(DefensaPartials.BARCO_RUEDA, ms, buffer, luz);
        ms.popPose();
        for (double[] f : p.faroles)
            base(DefensaPartials.BARCO_FAROL, ms, buffer, luz, f[0], f[1], f[2]);
        ms.pushPose();
        ms.translate(0, p.mascaronY, p.mascaronZ);
        ms.mulPose(Axis.XP.rotationDegrees(22));
        VehiculoRenderer.poner(DefensaPartials.BARCO_MASCARON, ms, buffer, luz);
        ms.popPose();
        base(DefensaPartials.BARCO_BARRILES, ms, buffer, luz, p.barriles[0], p.barriles[1], p.barriles[2]);
        ms.pushPose();
        ms.translate(p.cofre[0], p.cofre[1], p.cofre[2]);
        ms.mulPose(Axis.YP.rotationDegrees(25));
        VehiculoRenderer.poner(DefensaPartials.BARCO_COFRE, ms, buffer, luz, 8, -16, 8);
        ms.popPose();
        // la tripulación salta al agua cuando se hunde
        if (!e.isDeadOrDying())
            for (int i = 0; i < p.marinos.length; i++) {
                Marino m = p.marinos[i];
                if (m.cual == C && !e.conCapitan())
                    continue;
                ms.pushPose();
                ms.translate(m.x, m.y, m.z);
                ms.mulPose(Axis.YP.rotationDegrees(m.mira));
                float k = m.cual == C ? 1.08f : 0.92f;
                ms.scale(k, k, k);
                // los que gritan levantan el sable de vez en cuando
                PirataRenderer.figura(ms, buffer, luz, m.cual, t + i * 37, m.alza > 1 ? m.alza + 0.4f * Mth.sin(t * 0.2f + i) : m.alza);
                ms.popPose();
            }
        ms.popPose();
        super.render(e, yaw, pt, ms, buffer, luz);
    }

    private static void base(dev.engine_room.flywheel.lib.model.baked.PartialModel modelo, PoseStack ms, MultiBufferSource buffer, int luz, double x, double y, double z) {
        ms.pushPose();
        ms.translate(x, y, z);
        VehiculoRenderer.poner(modelo, ms, buffer, luz, 8, -16, 8);
        ms.popPose();
    }

    private static void velamen(Plano p, float viento, float t, PoseStack ms, MultiBufferSource buffer, int luz) {
        for (float[] q : p.palos) {
            int n = Math.max(1, Mth.ceil(q[3] / 3));
            ms.pushPose();
            ms.translate(q[0], q[1], q[2]);
            ms.mulPose(Axis.XP.rotationDegrees(q[4]));
            for (int i = 0; i < n; i++) {
                ms.pushPose();
                ms.translate(0, (i + 0.5) * q[3] / n, 0);
                float k = 1 - 0.05f * i;
                ms.scale(k, q[3] / n / 3, k);
                VehiculoRenderer.poner(DefensaPartials.BARCO_PALO, ms, buffer, luz);
                ms.popPose();
            }
            ms.popPose();
        }
        for (float[] v : p.vergas) {
            ms.pushPose();
            ms.translate(0, v[0], v[1] + 0.28);
            ms.scale(v[2] / 3, 1, 1);
            VehiculoRenderer.poner(DefensaPartials.BARCO_VERGA, ms, buffer, luz);
            ms.popPose();
        }
        if (p.cofaY > 0) {
            ms.pushPose();
            ms.translate(0, p.cofaY, 0.6);
            VehiculoRenderer.poner(DefensaPartials.BARCO_COFA, ms, buffer, luz);
            ms.popPose();
        }
        for (float[] v : p.velas) {
            ms.pushPose();
            ms.translate(0, v[1], v[2] + 0.28);
            Bandera.vela(ms, buffer, luz, v[0] > 0 ? Bandera.VELA_CALAVERA : Bandera.VELA, t + v[1] * 9, v[3], v[4], v[5], v[6] * viento);
            ms.popPose();
        }
        for (Foque f : p.foques)
            Bandera.foque(ms, buffer, luz, Bandera.VELA, t, f.a, f.b, f.c, f.hincha * viento);
        for (float[] j : p.jarcias)
            Bandera.jarcia(ms, buffer, luz, j[0], j[1], j[2], j[3], j[4]);
        for (float[] b : p.banderas) {
            ms.pushPose();
            ms.translate(0, b[0], b[1]);
            ms.mulPose(Axis.YP.rotationDegrees(180));
            Bandera.dibujar(ms, buffer, luz, Bandera.PIRATA, t, b[2], b[3], viento);
            ms.popPose();
        }
    }

    private static void canones(BarcoPirataEntity e, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        BarcoPirataEntity.Clase c = e.clase();
        for (int i = 0; i < c.canones().length; i++)
            for (int s = -1; s <= 1; s += 2) {
                float edad = e.edadCanon(i, s > 0, pt), atras = edad < 3 ? edad / 3 : edad < 26 ? 1 - (edad - 3) / 23 : 0;
                ms.pushPose();
                ms.translate(s * (c.canonX() - 0.5 * atras), c.canonY(), c.canones()[i]);
                ms.mulPose(Axis.YP.rotationDegrees(90 * s));
                VehiculoRenderer.poner(DefensaPartials.BARCO_CANON, ms, buffer, luz);
                ms.translate(0, 0, 1.05);
                VehiculoRenderer.fogonazo(ms, buffer, edad, 5, 1.7f, 0);
                ms.popPose();
            }
    }

    @Override
    protected boolean shouldShowName(BarcoPirataEntity e) {
        return super.shouldShowName(e) && e.hasCustomName();
    }

    @Override
    public ResourceLocation getTextureLocation(BarcoPirataEntity e) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
