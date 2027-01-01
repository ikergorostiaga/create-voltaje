package com.voltaje.enjambre.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.enjambre.caza.RedEntity;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** La red del capitán, que se va abriendo mientras vuela: cables de luz en cuadrícula y un peso en cada punta. */
public class RedRenderer extends EntityRenderer<RedEntity> {

    private static final int N = 6;

    public RedRenderer(EntityRendererProvider.Context c) {
        super(c);
    }

    @Override
    public void render(RedEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource b, int luz) {
        Vec3 v = e.getDeltaMovement();
        float t = e.tickCount + pt, abre = 0.25f + 1.25f * Mth.clamp(t / 7, 0, 1);
        ms.pushPose();
        ms.translate(0, 0.3, 0);
        ms.mulPose(Axis.YP.rotation((float) Mth.atan2(v.x, v.z)));
        ms.mulPose(Axis.XP.rotation(-(float) Math.asin(Mth.clamp(v.y / Math.max(0.01, v.length()), -1, 1))));
        ms.mulPose(Axis.ZP.rotation(t * 0.12f));
        malla(ms, b, luz, abre, t);
        ms.popPose();
        super.render(e, yaw, pt, ms, b, luz);
    }

    /** La cuadrícula, abombada por el aire, de cara a +z. */
    static void malla(PoseStack ms, MultiBufferSource b, int luz, float abre, float t) {
        PoseStack.Pose p = ms.last();
        VertexConsumer vc = b.getBuffer(Celulas.tipo());
        float[][][] q = new float[N + 1][N + 1][];
        for (int i = 0; i <= N; i++)
            for (int j = 0; j <= N; j++) {
                float x = (2f * i / N - 1) * abre / 2, y = (2f * j / N - 1) * abre / 2, r = (x * x + y * y) / (abre * abre * 0.5f);
                q[i][j] = new float[] { x, y, 0.2f * abre * (1 - r) - 0.25f * r + 0.03f * Mth.sin(t * 0.8f + i * 1.3f + j) };
            }
        for (int i = 0; i <= N; i++)
            for (int j = 0; j <= N; j++) {
                float pasa = 0.55f + 0.45f * Mth.sin(t * 1.1f - (i + j) * 0.9f);
                int c = Celulas.mezcla(0x9CE0FF, 0.5f + 0.5f * pasa);
                if (i < N)
                    Celulas.palo(vc, p, q[i][j][0], q[i][j][1], q[i][j][2], q[i + 1][j][0], q[i + 1][j][1], q[i + 1][j][2], 0.022f, 0.022f, Celulas.LUZ + 4, c, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
                if (j < N)
                    Celulas.palo(vc, p, q[i][j][0], q[i][j][1], q[i][j][2], q[i][j + 1][0], q[i][j + 1][1], q[i][j + 1][2], 0.022f, 0.022f, Celulas.LUZ + 4, c, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
                if (i % N == 0 && j % N == 0)
                    Celulas.cubo(vc, p, q[i][j][0], q[i][j][1], q[i][j][2], 0.13f, Celulas.METAL + 2, 0xFFFFFFFF, luz);
            }
        LuzEnjambre.cruz(b.getBuffer(LuzEnjambre.BRILLO), p.pose(), abre * 0.7f, 0.45f, 0.75f, 1, 0.35f + 0.1f * Mth.sin(t * 2));
    }

    @Override
    public ResourceLocation getTextureLocation(RedEntity e) {
        return Celulas.TEXTURA;
    }
}
