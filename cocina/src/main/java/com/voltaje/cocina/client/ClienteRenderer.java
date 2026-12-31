package com.voltaje.cocina.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.cocina.VoltajeCocina;
import com.voltaje.cocina.sala.ClienteEntity;

import net.minecraft.client.Minecraft;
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
import net.minecraft.world.item.ItemDisplayContext;

/** Un cliente: su piel, el bocadillo con el plato que ha pedido y la barra de la paciencia. */
public class ClienteRenderer extends HumanoidMobRenderer<ClienteEntity, PlayerModel<ClienteEntity>> {

    private static final ResourceLocation[] PIELES = new ResourceLocation[ClienteEntity.CARAS + 1];
    private static final ResourceLocation HUMOR = VoltajeCocina.rl("textures/entity/humor.png");

    static {
        for (int i = 0; i < PIELES.length; i++)
            PIELES[i] = VoltajeCocina.rl("textures/entity/cliente_" + i + ".png");
    }

    public ClienteRenderer(EntityRendererProvider.Context c) {
        super(c, new Cuerpo(c), 0.5f);
    }

    private static final class Cuerpo extends PlayerModel<ClienteEntity> {

        Cuerpo(EntityRendererProvider.Context c) {
            super(c.bakeLayer(ModelLayers.PLAYER), false);
        }

        @Override
        public void setupAnim(ClienteEntity e, float paso, float fuerza, float edad, float giro, float inclina) {
            super.setupAnim(e, paso, fuerza, edad, giro, inclina);
            if (!e.isPassenger())
                return;
            if (e.comiendo()) {
                // del plato a la boca y vuelta
                float k = Mth.sin(edad * 0.32f) * 0.5f + 0.5f;
                rightArm.xRot = Mth.lerp(k, -0.95f, -1.75f);
                rightArm.yRot = -0.35f;
                leftArm.xRot = -0.9f;
                leftArm.yRot = 0.25f;
                head.xRot = 0.25f + 0.12f * Mth.sin(edad * 0.6f);
            } else if (e.globo() == ClienteEntity.PIDE && e.paciencia() < 0.3f) {
                // tamborilea con los dedos
                rightArm.xRot = -1.05f + 0.12f * Math.abs(Mth.sin(edad * 0.8f));
                leftArm.xRot = -1.05f + 0.12f * Math.abs(Mth.cos(edad * 0.8f));
                head.zRot = 0.06f * Mth.sin(edad * 0.3f);
            } else {
                rightArm.xRot = -0.85f;
                leftArm.xRot = -0.85f;
            }
            hat.copyFrom(head);
            rightSleeve.copyFrom(rightArm);
            leftSleeve.copyFrom(leftArm);
        }
    }

    @Override
    public void render(ClienteEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource b, int luz) {
        super.render(e, yaw, pt, ms, b, luz);
        int h = e.globo();
        if (h <= 0 || entityRenderDispatcher.distanceToSqr(e) > 40 * 40)
            return;
        boolean pide = h == ClienteEntity.PIDE;
        ms.pushPose();
        ms.translate(0, e.getBbHeight() + (pide ? 0.6 : 0.5) + 0.03 * Mth.sin((e.tickCount + pt) * 0.12f), 0);
        ms.mulPose(entityRenderDispatcher.cameraOrientation());
        float k = pide ? 0.42f : 0.34f;
        ms.scale(k, k, k);
        VertexConsumer vc = b.getBuffer(RenderType.entityCutoutNoCull(HUMOR));
        cuadro(ms, vc, e.critico() && pide ? 96 : 0, 0);
        if (!pide)
            cuadro(ms, vc, h * 16, 0.02f);
        else {
            Minecraft mc = Minecraft.getInstance();
            ms.pushPose();
            ms.translate(0, 0.2, 0.04);
            ms.scale(1.35f, 1.35f, 0.02f);
            mc.getItemRenderer().renderStatic(e.pedido().hecho(3), ItemDisplayContext.GUI, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, ms, b, mc.level, 0);
            ms.popPose();
            float q = e.paciencia();
            CocinaPartials.cuadro(ms, b, -0.72f, -0.56f, 0.72f, -0.4f, 0.05f, 0xFF141A22);
            CocinaPartials.cuadro(ms, b, -0.68f, -0.53f, -0.68f + 1.36f * q, -0.43f, 0.06f, PantallaRenderer.color(q));
        }
        ms.popPose();
    }

    private static void cuadro(PoseStack ms, VertexConsumer vc, int u, float z) {
        float[][] p = { { -1, -1, 0, 1 }, { 1, -1, 1, 1 }, { 1, 1, 1, 0 }, { -1, 1, 0, 0 } };
        for (float[] q : p)
            vc.addVertex(ms.last().pose(), q[0], q[1], z).setColor(-1).setUv((u + q[2] * 16) / 128f, q[3]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(ms.last(), 0, 1, 0);
    }

    @Override
    protected void scale(ClienteEntity e, PoseStack ms, float pt) {
        ms.scale(0.9375f, 0.9375f, 0.9375f);
    }

    @Override
    public ResourceLocation getTextureLocation(ClienteEntity e) {
        return PIELES[Math.floorMod(e.cara(), PIELES.length)];
    }
}
