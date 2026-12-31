package com.voltaje.planeta.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.planeta.VoltajePlaneta;
import com.voltaje.planeta.desastre.TornadoEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** El embudo: tres capas de aire que giran cada una a su paso, la nube de la que cuelga, el polvo del pie y los escombros dando vueltas. */
public class TornadoRenderer extends EntityRenderer<TornadoEntity> {

    private static final ResourceLocation AIRE = VoltajePlaneta.rl("textures/entity/tornado.png"), NUBE = VoltajePlaneta.rl("textures/entity/tornado_nube.png"),
            POLVO = VoltajePlaneta.rl("textures/entity/tornado_polvo.png");

    public TornadoRenderer(EntityRendererProvider.Context c) {
        super(c);
    }

    /** Por dónde va el eje a esa altura (de 0 a 1): el embudo se cimbrea, y arriba más. */
    private static float eje(TornadoEntity e, float t, float h, boolean x) {
        float a = e.radio() * (e.mini() ? 0.7f : 1.5f) * h;
        return x ? Mth.sin(t * 0.031f + h * 3.1f) * a : Mth.cos(t * 0.027f + h * 2.6f) * a;
    }

    @Override
    public void render(TornadoEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource b, int luz) {
        float t = e.tickCount + pt, c = Mth.lerp(pt, e.cuajoAntes, e.cuajo);
        if (c <= 0)
            return;
        int l = LevelRenderer.getLightColor(e.level(), BlockPos.containing(e.getX(), e.getY() + 12, e.getZ()));
        boolean mini = e.mini();
        float[] abajo = mini ? new float[] { 0.80f, 0.86f, 0.92f } : new float[] { 0.37f, 0.33f, 0.29f }, arriba = mini ? new float[] { 0.92f, 0.96f, 1 } : new float[] { 0.50f, 0.52f, 0.55f };
        VertexConsumer v = b.getBuffer(RenderType.entityTranslucent(AIRE));
        capa(e, ms, v, t, c, 0.62f, mini ? 0.55f : 0.96f, 0.075f, abajo, arriba, l);
        capa(e, ms, v, t, c, 0.92f, mini ? 0.40f : 0.72f, 0.052f, abajo, arriba, l);
        capa(e, ms, v, t, c, 1.28f, mini ? 0.22f : 0.34f, 0.034f, abajo, arriba, l);
        if (!mini)
            nube(e, ms, b.getBuffer(RenderType.entityTranslucent(NUBE)), t, c, l);
        polvo(e, ms, b.getBuffer(RenderType.entityTranslucent(POLVO)), t, c, l, mini);
        restos(e, ms, b, t, pt, l);
    }

    private void capa(TornadoEntity e, PoseStack ms, VertexConsumer v, float t, float c, float mas, float tapa, float vel, float[] abajo, float[] arriba, int luz) {
        int n = e.mini() ? 12 : 26, m = e.mini() ? 12 : 22;
        float alto = e.alto();
        PoseStack.Pose p = ms.last();
        for (int i = 0; i < n; i++)
            for (int j = 0; j < m; j++)
                for (int k = 0; k < 4; k++) {
                    float h = (i + (k == 1 || k == 2 ? 1 : 0)) / (float) n, s = (j + (k > 1 ? 1 : 0)) / (float) m, a = s * Mth.TWO_PI;
                    // al nacer baja de las nubes, y arriba del todo se pierde en ellas
                    float ver = Mth.clamp((c * 1.3f - (1 - h)) / 0.3f, 0, 1) * Mth.clamp((1 - h) * (e.mini() ? 3 : 7), 0, 1);
                    float r = e.ancho(h) * mas * (1 + 0.07f * Mth.sin(t * 0.21f + h * 11 + a * 2));
                    float x = eje(e, t, h, true) + Mth.cos(a) * r, z = eje(e, t, h, false) + Mth.sin(a) * r, q = Math.min(1, h * 1.6f);
                    v.addVertex(p, x, h * alto, z).setColor(Mth.lerp(q, abajo[0], arriba[0]), Mth.lerp(q, abajo[1], arriba[1]), Mth.lerp(q, abajo[2], arriba[2]), tapa * ver)
                            .setUv(s * 2 - t * vel + h * 1.7f, 1 - h * alto / (e.mini() ? 8 : 34) + t * 0.012f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(luz).setNormal(p, 0, 1, 0);
                }
    }

    /** La nube madre: un plato enorme que gira despacio donde se acaba el embudo. */
    private void nube(TornadoEntity e, PoseStack ms, VertexConsumer v, float t, float c, int luz) {
        PoseStack.Pose p = ms.last();
        int m = 28;
        float alto = e.alto(), r0 = e.ancho(1) * 0.45f;
        float[] radios = { r0, r0 * 2.6f, r0 * 5.2f, r0 * 8 }, sube = { -3.5f, 1.5f, 5, 9 }, tapa = { 0.95f, 0.85f, 0.5f, 0 };
        float ex = eje(e, t, 1, true), ez = eje(e, t, 1, false), ver = Mth.clamp(c * 2.2f, 0, 1);
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < m; j++)
                for (int k = 0; k < 4; k++) {
                    int q = i + (k == 1 || k == 2 ? 1 : 0);
                    float s = (j + (k > 1 ? 1 : 0)) / (float) m, a = s * Mth.TWO_PI, g = a - t * 0.012f * (1 + 0.6f * (3 - q));
                    float x = Mth.cos(a) * radios[q], z = Mth.sin(a) * radios[q];
                    v.addVertex(p, ex + x, alto * 0.96f + sube[q] + Mth.sin(a * 3 + t * 0.02f) * q, ez + z).setColor(0.42f, 0.44f, 0.46f, tapa[q] * ver)
                            .setUv(0.5f + Mth.cos(g) * (0.1f + q * 0.13f), 0.5f + Mth.sin(g) * (0.1f + q * 0.13f)).setOverlay(OverlayTexture.NO_OVERLAY).setLight(luz).setNormal(p, 0, 1, 0);
                }
    }

    /** Bolas de polvo alrededor del pie, siempre de cara. */
    private void polvo(TornadoEntity e, PoseStack ms, VertexConsumer v, float t, float c, int luz, boolean mini) {
        float ver = Mth.clamp((c - 0.45f) * 3, 0, 1) * (mini ? 0.4f : 0.72f), r = e.radio();
        if (ver <= 0)
            return;
        int n = mini ? 6 : 13;
        for (int i = 0; i < n; i++) {
            float a = i * Mth.TWO_PI / n + t * 0.13f, lejos = r * (1.25f + 0.55f * Mth.sin(i * 2.4f + t * 0.07f)), tam = r * (0.95f + 0.3f * Mth.sin(i * 1.7f));
            ms.pushPose();
            ms.translate(Mth.cos(a) * lejos, tam * 0.55f, Mth.sin(a) * lejos);
            ms.mulPose(entityRenderDispatcher.cameraOrientation());
            ms.mulPose(Axis.ZP.rotation(t * 0.05f + i));
            PoseStack.Pose p = ms.last();
            for (int k = 0; k < 4; k++) {
                float u = k == 0 || k == 1 ? 0 : 1, w = k == 0 || k == 3 ? 0 : 1;
                v.addVertex(p, (u - 0.5f) * 2 * tam, (w - 0.5f) * 2 * tam, 0).setColor(mini ? 0.9f : 0.52f, mini ? 0.93f : 0.45f, mini ? 0.96f : 0.37f, ver).setUv(u, w)
                        .setOverlay(OverlayTexture.NO_OVERLAY).setLight(luz).setNormal(p, 0, 1, 0);
            }
            ms.popPose();
        }
    }

    private void restos(TornadoEntity e, PoseStack ms, MultiBufferSource b, float t, float pt, int luz) {
        var dibuja = Minecraft.getInstance().getBlockRenderer();
        for (TornadoEntity.Resto r : e.restos) {
            float a = r.angulo + r.vel * pt, h = r.alto, d = e.ancho(h) * r.abre, k = Math.min(1, r.edad / 8f) * 0.85f;
            ms.pushPose();
            ms.translate(eje(e, t, h, true) + Mth.cos(a) * d, h * e.alto(), eje(e, t, h, false) + Mth.sin(a) * d);
            ms.mulPose(Axis.YP.rotationDegrees((r.edad + pt) * r.giro));
            ms.mulPose(Axis.XP.rotationDegrees((r.edad + pt) * r.giro * 0.7f));
            ms.scale(k, k, k);
            ms.translate(-0.5, -0.5, -0.5);
            dibuja.renderSingleBlock(r.que, ms, b, luz, OverlayTexture.NO_OVERLAY);
            ms.popPose();
        }
    }

    @Override
    public ResourceLocation getTextureLocation(TornadoEntity e) {
        return AIRE;
    }
}
