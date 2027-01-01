package com.voltaje.enjambre.client;

import java.util.HashMap;
import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.enjambre.VoltajeEnjambre;
import com.voltaje.enjambre.caza.CazadorEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Los cazadores: el uniforme va por piezas encima de un cuerpo que no se ve. Según lo que sean, cambian el color y el arma. */
public class CazadorRenderer extends LivingEntityRenderer<CazadorEntity, HumanoidModel<CazadorEntity>> {

    static final ModelLayerLocation CAPA = new ModelLayerLocation(VoltajeEnjambre.rl("cazador"), "main");
    private static final ResourceLocation TEXTURA = VoltajeEnjambre.rl("textures/entity/cazador.png");
    /** El color principal, el secundario y la luz de cada tipo. */
    static final int[][] COLORES = { { 0xE0861C, 0x4A525C, 0xFFC04A }, { 0x6A7684, 0xE0861C, 0x7CD0FF }, { 0xA8282C, 0x343A44, 0xFF6A3C } };
    private static final String[] PIERNA = { "pantalon", "bota", "rodilla" }, BRAZO = { "manga", "hombro", "antebrazo" };

    public CazadorRenderer(EntityRendererProvider.Context c) {
        super(c, new Cuerpo(c.bakeLayer(ModelLayers.PLAYER)), 0.5f);
        addLayer(new Uniforme(this, c.bakeLayer(CAPA)));
    }

    /** La postura: el rifle al hombro, la porra en alto, y las piernas encogidas mientras vuela. */
    private static final class Cuerpo extends HumanoidModel<CazadorEntity> {

        Cuerpo(ModelPart p) {
            super(p);
        }

        @Override
        public void setupAnim(CazadorEntity e, float paso, float fuerza, float edad, float giro, float inclina) {
            super.setupAnim(e, paso, fuerza, edad, giro, inclina);
            float pt = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false), mira = head.xRot;
            if (e.tipo() == CazadorEntity.RIFLE) {
                float k = Mth.clamp((e.carga + (e.carga > 0 ? pt : 0)) / 5, 0, 1), da = e.fogonazo > 0 ? (e.fogonazo - pt) / 5 : 0;
                rightArm.xRot = Mth.lerp(k, -0.75f, -Mth.HALF_PI + mira) - 0.25f * Math.max(0, da);
                rightArm.yRot = Mth.lerp(k, -0.45f, -0.14f + head.yRot);
                rightArm.zRot = 0;
                leftArm.xRot = Mth.lerp(k, -0.95f, -1.42f + mira);
                leftArm.yRot = Mth.lerp(k, 0.55f, 0.62f + head.yRot);
                leftArm.zRot = 0;
            } else if (attackTime > 0) {
                float g = Mth.sin(Mth.sqrt(attackTime) * Mth.PI);
                rightArm.xRot = -2.5f + 2.3f * attackTime - 0.4f * g;
                rightArm.zRot = -0.3f * g;
            } else if (e.isAggressive())
                rightArm.xRot = -1.05f + 0.12f * Mth.sin(edad * 0.2f);
            if (e.tipo() == CazadorEntity.CAPITAN && e.isAggressive())
                leftArm.xRot = -1.25f;
            if (e.cae() || e.sube()) {
                rightLeg.xRot = 0.35f + 0.05f * Mth.sin(edad * 0.6f);
                leftLeg.xRot = -0.12f;
                rightLeg.zRot = 0.06f;
                leftLeg.zRot = -0.06f;
            }
        }
    }

    private static final class Uniforme extends RenderLayer<CazadorEntity, HumanoidModel<CazadorEntity>> {

        private final Map<String, ModelPart> piezas = new HashMap<>();
        private final ModelPart raiz;

        Uniforme(RenderLayerParent<CazadorEntity, HumanoidModel<CazadorEntity>> r, ModelPart raiz) {
            super(r);
            this.raiz = raiz;
        }

        private void pieza(String n, ModelPart m, PoseStack ms, VertexConsumer vc, int luz, int tinte, int[] c, float brilla) {
            ModelPart q = piezas.computeIfAbsent(n, raiz::getChild);
            ms.pushPose();
            m.translateAndRotate(ms);
            for (int i = 0; i < 4; i++) {
                String g = "abml".substring(i, i + 1);
                if (q.hasChild(g))
                    q.getChild(g).render(ms, vc, i == 3 ? LightTexture.FULL_BRIGHT : luz, i == 3 ? OverlayTexture.NO_OVERLAY : tinte, i == 2 ? -1 : i == 3 ? Celulas.mezcla(c[2], brilla) : 0xFF000000 | c[i]);
            }
            ms.popPose();
        }

        @Override
        public void render(PoseStack ms, MultiBufferSource b, int luz, CazadorEntity e, float paso, float fuerza, float pt, float edad, float giro, float inclina) {
            VertexConsumer vc = b.getBuffer(RenderType.entityCutoutNoCull(TEXTURA));
            HumanoidModel<CazadorEntity> m = getParentModel();
            int tinte = LivingEntityRenderer.getOverlayCoords(e, 0), t = e.tipo();
            int[] c = COLORES[t];
            float k = 0.86f + 0.14f * Mth.sin(edad * 0.15f), carga = Mth.clamp((e.carga + pt) / CazadorEntity.CARGA, 0, 1);
            for (String n : PIERNA) {
                pieza(n + "_d", m.rightLeg, ms, vc, luz, tinte, c, k);
                pieza(n + "_i", m.leftLeg, ms, vc, luz, tinte, c, k);
            }
            for (String n : BRAZO) {
                pieza(n + "_d", m.rightArm, ms, vc, luz, tinte, c, k);
                pieza(n + "_i", m.leftArm, ms, vc, luz, tinte, c, k);
            }
            pieza("cadera", m.body, ms, vc, luz, tinte, c, k);
            pieza("torso", m.body, ms, vc, luz, tinte, c, k);
            pieza("espalda", m.body, ms, vc, luz, tinte, c, k);
            pieza("casco", m.head, ms, vc, luz, tinte, c, k);
            if (t == CazadorEntity.RIFLE)
                pieza("rifle", m.rightArm, ms, vc, luz, tinte, c, e.carga > 0 ? 0.5f + 0.5f * carga : 0.5f);
            else
                pieza("porra", m.rightArm, ms, vc, luz, tinte, c, 0.75f + 0.25f * Mth.sin(edad * 1.7f));
            if (t == CazadorEntity.CAPITAN) {
                pieza("antena", m.head, ms, vc, luz, tinte, c, (int) edad / 10 % 2 == 0 ? 1 : 0.3f);
                pieza("galones", m.body, ms, vc, luz, tinte, c, k);
                pieza("faldon", m.body, ms, vc, luz, tinte, c, k);
                pieza("lanzador", m.leftArm, ms, vc, luz, tinte, c, k);
            }
            float r = (c[2] >> 16 & 255) / 255f, g = (c[2] >> 8 & 255) / 255f, a = (c[2] & 255) / 255f;
            // el visor, la carga del rifle y los chorros de la mochila
            ms.pushPose();
            m.head.translateAndRotate(ms);
            ms.translate(0, -4.4 / 16, -5.4 / 16);
            LuzEnjambre.cruz(b.getBuffer(LuzEnjambre.BRILLO), ms.last().pose(), 0.34f, r, g, a, 0.3f);
            ms.popPose();
            if (t == CazadorEntity.RIFLE && e.carga > 0) {
                ms.pushPose();
                m.rightArm.translateAndRotate(ms);
                ms.translate(-1 / 16f, 25 / 16f, -2.4 / 16);
                LuzEnjambre.cruz(b.getBuffer(LuzEnjambre.BRILLO), ms.last().pose(), 0.12f + 0.5f * carga * carga + 0.04f * Mth.sin(edad * 2.6f), 0.55f, 0.8f, 1, 0.9f);
                ms.popPose();
            }
            if (e.cae() || e.sube())
                for (int i = -1; i <= 1; i += 2) {
                    ms.pushPose();
                    m.body.translateAndRotate(ms);
                    ms.translate(2.4 / 16 * i, 10 / 16f, 4 / 16f);
                    float h = (e.sube() ? 1.5f : 1.05f) + 0.18f * Mth.sin(edad * 2.1f + i);
                    LuzEnjambre.chorro(b.getBuffer(LuzEnjambre.LLAMA), ms.last().pose(), 0.2f, h, 1, 0.72f, 0.36f, 0.95f);
                    LuzEnjambre.chorro(b.getBuffer(LuzEnjambre.LLAMA), ms.last().pose(), 0.1f, h * 0.6f, 0.8f, 0.9f, 1, 0.9f);
                    ms.popPose();
                }
        }
    }

    @Override
    public void render(CazadorEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource b, int luz) {
        model.setAllVisible(false);
        super.render(e, yaw, pt, ms, b, luz);
        if (e.carga <= 0)
            return;
        // el aviso: una línea fina hasta su blanco, cada vez más viva
        Entity q = e.apunta();
        Vec3 a = e.boca(pt), z = q != null ? q.getPosition(pt).add(0, q.getBbHeight() * 0.55, 0) : e.posa;
        if (z == null)
            return;
        Vec3 o = e.getPosition(pt);
        a = a.subtract(o);
        z = z.subtract(o);
        float k = Mth.clamp((e.carga + pt) / CazadorEntity.CARGA, 0, 1), g = 0.012f + 0.02f * k * k, v = (0.45f + 0.55f * k) * (0.85f + 0.15f * Mth.sin((e.tickCount + pt) * 2.4f));
        Celulas.palo(b.getBuffer(Celulas.tipo()), ms.last(), (float) a.x, (float) a.y, (float) a.z, (float) z.x, (float) z.y, (float) z.z, g, g, Celulas.LUZ + 4, Celulas.mezcla(Celulas.entre(0x6FB8FF, 0xFFFFFF, k * 0.5f), v), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
    }

    /** La línea de tiro se ve aunque él quede fuera de la pantalla. */
    @Override
    public boolean shouldRender(CazadorEntity e, net.minecraft.client.renderer.culling.Frustum f, double x, double y, double z) {
        return super.shouldRender(e, f, x, y, z) || e.carga > 0 && e.distanceToSqr(x, y, z) < 40 * 40;
    }

    @Override
    protected void scale(CazadorEntity e, PoseStack ms, float pt) {
        float t = e.tipo() == CazadorEntity.CAPITAN ? 1.06f : 0.97f;
        ms.scale(t, t, t);
    }

    @Override
    protected boolean shouldShowName(CazadorEntity e) {
        return super.shouldShowName(e) && (e.shouldShowName() || e.hasCustomName() && e == entityRenderDispatcher.crosshairPickEntity);
    }

    @Override
    public ResourceLocation getTextureLocation(CazadorEntity e) {
        return TEXTURA;
    }
}
