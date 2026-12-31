package com.voltaje.feria.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.feria.VoltajeFeria;
import com.voltaje.feria.gente.VisitanteEntity;
import com.voltaje.feria.montana.EstacionBlockEntity;
import com.voltaje.feria.montana.Tren;
import com.voltaje.feria.montana.VagonEntity;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Un visitante: su piel, el bocadillo con lo que piensa, y los brazos en alto cuando el tren cae. */
public class VisitanteRenderer extends HumanoidMobRenderer<VisitanteEntity, PlayerModel<VisitanteEntity>> {

    private static final ResourceLocation[] PIELES = new ResourceLocation[VisitanteEntity.CARAS];
    private static final ResourceLocation HUMOR = VoltajeFeria.rl("textures/entity/humor.png");

    static {
        for (int i = 0; i < PIELES.length; i++)
            PIELES[i] = VoltajeFeria.rl("textures/entity/visitante_" + i + ".png");
    }

    public VisitanteRenderer(EntityRendererProvider.Context c) {
        super(c, new Cuerpo(c), 0.5f);
        addLayer(new GloboCapa<>(this));
    }

    private static final class Cuerpo extends PlayerModel<VisitanteEntity> {

        Cuerpo(EntityRendererProvider.Context c) {
            super(c.bakeLayer(ModelLayers.PLAYER), false);
        }

        @Override
        public void setupAnim(VisitanteEntity e, float paso, float fuerza, float edad, float giro, float inclina) {
            super.setupAnim(e, paso, fuerza, edad, giro, inclina);
            EstacionBlockEntity es = e.getVehicle() instanceof VagonEntity v ? v.estacion() : null;
            if (es == null || es.tren.estado == Tren.EMBARCA)
                return;
            // cuanto más deprisa, más arriba; agitándolos
            float k = (float) Mth.clamp((es.tren.v - 0.4) * 2.2, 0, 1);
            if (k <= 0)
                return;
            float agita = Mth.sin(edad * 0.55f + e.getId()) * 0.18f;
            rightArm.xRot = Mth.lerp(k, rightArm.xRot, -2.85f + agita);
            leftArm.xRot = Mth.lerp(k, leftArm.xRot, -2.85f - agita);
            rightArm.zRot = Mth.lerp(k, rightArm.zRot, -0.25f);
            leftArm.zRot = Mth.lerp(k, leftArm.zRot, 0.25f);
            rightSleeve.copyFrom(rightArm);
            leftSleeve.copyFrom(leftArm);
        }
    }

    @Override
    public void render(VisitanteEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource b, int luz) {
        super.render(e, yaw, pt, ms, b, luz);
        int h = e.humor();
        if (h <= 0 || entityRenderDispatcher.distanceToSqr(e) > 40 * 40)
            return;
        ms.pushPose();
        ms.translate(0, e.getBbHeight() + 0.55 + 0.04 * Mth.sin((e.tickCount + pt) * 0.12f), 0);
        ms.mulPose(entityRenderDispatcher.cameraOrientation());
        ms.scale(0.34f, 0.34f, 0.34f);
        VertexConsumer vc = b.getBuffer(RenderType.entityCutoutNoCull(HUMOR));
        // el bocadillo, y el dibujo un pelo por delante
        cuadro(ms, vc, 0, 0, 0);
        cuadro(ms, vc, h * 16, 0, 0.02f);
        ms.popPose();
    }

    private static void cuadro(PoseStack ms, VertexConsumer vc, int u, int v, float z) {
        float[][] p = { { -1, -1, 0, 1 }, { 1, -1, 1, 1 }, { 1, 1, 1, 0 }, { -1, 1, 0, 0 } };
        for (float[] q : p)
            vc.addVertex(ms.last().pose(), q[0], q[1], z).setColor(-1).setUv((u + q[2] * 16) / 128f, (v + q[3] * 16) / 16f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(ms.last(), 0, 1, 0);
    }

    @Override
    protected void scale(VisitanteEntity e, PoseStack ms, float pt) {
        float k = e.peque() ? 0.675f : 0.9375f;
        ms.scale(k, k, k);
    }

    @Override
    public ResourceLocation getTextureLocation(VisitanteEntity e) {
        return PIELES[Math.floorMod(e.cara(), PIELES.length)];
    }
}
