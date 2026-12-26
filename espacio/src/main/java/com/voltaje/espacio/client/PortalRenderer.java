package com.voltaje.espacio.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.espacio.portal.PortalEstelarBlockEntity;
import com.voltaje.espacio.portal.PortalEstelarBlockEntity.Fase;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/**
 * El portal estelar. El aro son dieciocho trozos iguales; el anillo de los dibujos gira por dentro, los cierres se encienden al encajar, y
 * al abrirse sale una ola que vuelve hacia atrás y se queda en un agua que ondula, del color del mundo que hay al otro lado.
 */
public class PortalRenderer implements BlockEntityRenderer<PortalEstelarBlockEntity> {

    private static final int VUELTAS = 14, GAJOS = 40;

    public PortalRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(PortalEstelarBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int luz, int overlay) {
        int fuera = be.getLevel() == null ? luz : LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().relative(be.frente(), 2).above());
        Fase fase = be.fase();
        float t = be.ticks + pt, paso = fase == Fase.CERRADO ? 0 : be.paso() + pt;
        ms.pushPose();
        ms.translate(0.5, 0, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(-be.frente().toYRot()));
        poner(EspacioPartials.PORTAL_BASE, ms, buffer, fuera, -8);
        for (int s = 0; s < 2; s++) {
            ms.pushPose();
            ms.mulPose(Axis.YP.rotationDegrees(180 * s));
            ms.translate(2, 0, 0);
            poner(EspacioPartials.PORTAL_PIE, ms, buffer, fuera, -8);
            ms.popPose();
        }
        ms.translate(0, PortalEstelarBlockEntity.ALTO, 0);
        float giro = Mth.lerp(pt, be.giroAntes, be.giro);
        for (int i = 0; i < 18; i++) {
            trozo(EspacioPartials.PORTAL_ARO, ms, buffer, fuera, 20 * i, i % 2 == 0 ? 1 : 0.985f, 0);
            trozo(EspacioPartials.PORTAL_ANILLO[i % 3], ms, buffer, fuera, 20 * i + giro, i % 2 == 0 ? 1 : 0.985f, 0);
        }
        int van = be.cierres();
        for (int i = 0; i < PortalEstelarBlockEntity.CIERRES; i++) {
            boolean puesto = i < van;
            // al encajar muerde el anillo y vuelve un poco
            float hace = fase == Fase.MARCANDO ? paso - ((i + 1) * PortalEstelarBlockEntity.POR_CIERRE - 3) : 99;
            float baja = !puesto ? 0 : hace < 5 ? 0.16f * Mth.sin(Math.max(0, hace) / 5 * Mth.PI * 0.75f) : 0.11f;
            trozo(EspacioPartials.PORTAL_CIERRE, ms, buffer, fuera, -PortalEstelarBlockEntity.ANGULOS[i], 1, baja);
            if (puesto)
                trozo(EspacioPartials.PORTAL_CIERRE_LUZ, ms, buffer, LightTexture.FULL_BRIGHT, -PortalEstelarBlockEntity.ANGULOS[i], 1, baja);
        }
        if (fase == Fase.OLA || fase == Fase.ABIERTO || fase == Fase.CERRANDO && paso < 12 && be.giro != 0)
            agua(ms.last().pose(), buffer, fase, paso, t, be.color());
        ms.popPose();
    }

    /** Un trozo del aro, girado alrededor del centro. */
    private static void trozo(PartialModel m, PoseStack ms, MultiBufferSource buffer, int luz, float grados, float grueso, float baja) {
        ms.pushPose();
        ms.mulPose(Axis.ZP.rotationDegrees(grados));
        ms.scale(1, 1, grueso);
        ms.translate(0, -baja, 0);
        poner(m, ms, buffer, luz, -44);
        ms.popPose();
    }

    private static void poner(PartialModel m, PoseStack ms, MultiBufferSource buffer, int luz, double y) {
        Dibujo.poner(m, ms, buffer, luz, 8, y, 8);
    }

    // ------------------------------------------------------------------ el agua

    private static void agua(Matrix4f m, MultiBufferSource buffer, Fase fase, float paso, float t, int color) {
        float ola = 0, abre = 1;
        if (fase == Fase.OLA) {
            ola = paso < 18 ? 4.5f * Mth.sin(Mth.PI * paso / 18) : -0.75f * Mth.sin(Mth.PI * Math.min(1, (paso - 18) / 12));
            abre = Mth.clamp(paso / 5, 0, 1);
        } else if (fase == Fase.CERRANDO)
            abre = 1 - paso / 12;
        float r = (color >> 16 & 255) / 255f, g = (color >> 8 & 255) / 255f, b = (color & 255) / 255f;
        float radio = 2.62f * (fase == Fase.CERRANDO ? abre : Math.min(1, 0.3f + abre));
        float[][] x = new float[VUELTAS + 1][GAJOS + 1], y = new float[VUELTAS + 1][GAJOS + 1], z = new float[VUELTAS + 1][GAJOS + 1], luz = new float[VUELTAS + 1][GAJOS + 1];
        for (int i = 0; i <= VUELTAS; i++)
            for (int j = 0; j <= GAJOS; j++) {
                float k = i / (float) VUELTAS, a = Mth.TWO_PI * (j % GAJOS) / GAJOS, d = k * radio;
                float onda = Mth.sin(d * 5.2f - t * 0.32f) * 0.5f + Mth.sin(d * 2.1f + a * 3 + t * 0.14f) * 0.3f + Mth.sin(a * 5 - t * 0.2f + d * 3) * 0.2f;
                float borde = 1 - k * k * k * k;
                // la ola: una lengua gorda que sale del medio, con la punta revuelta
                float lengua = (float) Math.exp(-k * k * 4.2f) * (1 + 0.16f * Mth.sin(a * 4 + t * 0.9f) * k * 3 + 0.1f * Mth.sin(d * 9 - t * 1.4f));
                x[i][j] = Mth.cos(a) * d * (ola > 0 ? 1 - 0.1f * ola / 4.5f * k : 1);
                y[i][j] = Mth.sin(a) * d * (ola > 0 ? 1 - 0.1f * ola / 4.5f * k : 1);
                z[i][j] = 0.07f * onda * borde + ola * lengua * borde;
                luz[i][j] = Mth.clamp(0.72f + 0.26f * onda + 0.22f * (1 - k) + 0.2f * Math.abs(ola) * lengua, 0.3f, 1.6f);
            }
        VertexConsumer capa = buffer.getBuffer(Luz.AGUA);
        malla(capa, m, x, y, z, luz, 0.3f, t * 0.0021f, t * 0.0013f, r, g, b, 0.94f * Math.min(1, abre * 1.6f), false);
        VertexConsumer brillo = buffer.getBuffer(Luz.REFLEJO);
        malla(brillo, m, x, y, z, luz, 0.21f, -t * 0.0017f, t * 0.0026f, r * 0.5f + 0.1f, g * 0.5f + 0.1f, b * 0.5f + 0.1f, 0.75f * abre, true);
        // el resplandor de alrededor, por los dos lados
        VertexConsumer halo = buffer.getBuffer(Luz.BRILLO);
        float h = 4.6f, f = (0.34f + 0.05f * Mth.sin(t * 0.11f) + 0.12f * Math.abs(ola)) * abre;
        for (float cara : new float[] { -0.42f, 0.42f })
            for (int k = 0; k < 4; k++) {
                float u = k == 0 || k == 1 ? -1 : 1, v = k == 0 || k == 3 ? -1 : 1;
                halo.addVertex(m, u * h, v * h, cara).setUv((u + 1) / 2, (v + 1) / 2).setColor(Math.min(1, r * f), Math.min(1, g * f), Math.min(1, b * f), 1f);
            }
    }

    private static void malla(VertexConsumer vc, Matrix4f m, float[][] x, float[][] y, float[][] z, float[][] luz, float escala, float u0, float v0, float r, float g, float b, float a, boolean suma) {
        for (int i = 0; i < VUELTAS; i++)
            for (int j = 0; j < GAJOS; j++)
                for (int k = 0; k < 4; k++) {
                    int p = i + (k == 1 || k == 2 ? 1 : 0), q = j + (k >= 2 ? 1 : 0);
                    float l = luz[p][q], blanco = Math.max(0, l - 1);
                    float cr = Math.min(1, r * l + blanco), cg = Math.min(1, g * l + blanco), cb = Math.min(1, b * l + blanco);
                    vc.addVertex(m, x[p][q], y[p][q], z[p][q] + (suma ? 0.012f : 0)).setUv(x[p][q] * escala + u0, y[p][q] * escala + v0);
                    if (suma)
                        vc.setColor(cr * a, cg * a, cb * a, 1f);
                    else
                        // la textura es gris y algo oscura: se aclara para que el color se vea limpio
                        vc.setColor(Math.min(1, cr * 1.15f), Math.min(1, cg * 1.15f), Math.min(1, cb * 1.15f), a);
                }
    }

    @Override
    public AABB getRenderBoundingBox(PortalEstelarBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(5, 0, 5).expandTowards(0, 8, 0);
    }

    @Override
    public boolean shouldRenderOffScreen(PortalEstelarBlockEntity be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 160;
    }
}
