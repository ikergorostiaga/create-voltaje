package com.voltaje.infeccion.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.infeccion.VoltajeInfeccion;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

/** Lo que le sale a alguien enfermo: primero venas, luego el brazo, y al final la cara. Igual en los jugadores que en los infectados. */
public class BroteCapa<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> {

    public static final ModelLayerLocation CAPA = new ModelLayerLocation(VoltajeInfeccion.rl("brote"), "main");
    private static final ResourceLocation BROTE = VoltajeInfeccion.rl("textures/entity/brote.png"), LUZ = VoltajeInfeccion.rl("textures/entity/brote_brillo.png");
    private static final ResourceLocation[] VENAS = new ResourceLocation[3], VENAS_LUZ = new ResourceLocation[3];
    private static ModelPart raiz;

    static {
        for (int i = 0; i < 3; i++) {
            VENAS[i] = VoltajeInfeccion.rl("textures/entity/venas_" + (i + 1) + ".png");
            VENAS_LUZ[i] = VoltajeInfeccion.rl("textures/entity/venas_" + (i + 1) + "_brillo.png");
        }
    }

    public BroteCapa(RenderLayerParent<T, M> padre) {
        super(padre);
    }

    /** Al recargar los modelos se hace otra vez. */
    static void olvidar() {
        raiz = null;
    }

    private static ModelPart raiz() {
        if (raiz == null)
            raiz = Minecraft.getInstance().getEntityModels().bakeLayer(CAPA);
        return raiz;
    }

    /** Lo enfermo que se le ve, de 0 a 100. */
    protected float nivel(T e) {
        return EnfermoCliente.nivel(e);
    }

    @Override
    public void render(PoseStack ms, MultiBufferSource b, int luz, T e, float paso, float fuerza, float pt, float edad, float giro, float inclina) {
        float n = nivel(e);
        if (n < 25 || e.isInvisible())
            return;
        int et = etapa(n), tapa = LivingEntityRenderer.getOverlayCoords(e, 0);
        getParentModel().renderToBuffer(ms, b.getBuffer(RenderType.entityTranslucent(VENAS[et])), luz, tapa);
        if (et > 0)
            getParentModel().renderToBuffer(ms, b.getBuffer(RenderType.eyes(VENAS_LUZ[et])), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        if (n >= 75) {
            HumanoidModel<?> m = getParentModel();
            parte(ms, b, luz, tapa, m.rightArm, "brazo", edad);
            parte(ms, b, luz, tapa, m.body, "cuerpo", edad);
            if (n >= 90)
                parte(ms, b, luz, tapa, m.head, "cabeza", edad);
        }
    }

    private static int etapa(float n) {
        return n < 50 ? 0 : n < 75 ? 1 : 2;
    }

    private static void parte(PoseStack ms, MultiBufferSource b, int luz, int tapa, ModelPart de, String cual, float edad) {
        ms.pushPose();
        de.translateAndRotate(ms);
        ModelPart p = raiz().getChild(cual);
        p.getAllParts().forEach(ModelPart::resetPose);
        if (cual.equals("brazo"))
            for (int i = 1; i <= 4; i++)
                p.getChild("dedo" + i).xRot += Mth.sin(edad * 0.14f + i) * 0.13f;
        p.render(ms, b.getBuffer(RenderType.entityCutoutNoCull(BROTE)), luz, tapa);
        VertexConsumer vc = b.getBuffer(RenderType.eyes(LUZ));
        p.render(ms, vc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        ms.popPose();
    }

    /** El brazo en primera persona. */
    static void brazo(PoseStack ms, MultiBufferSource b, int luz, HumanoidModel<?> m, float n, boolean derecho, float edad) {
        ModelPart p = derecho ? m.rightArm : m.leftArm;
        // un pelo más gordo: si no, se pelearía con la piel de debajo
        p.xScale = p.yScale = p.zScale = 1.02f;
        int et = etapa(n);
        p.render(ms, b.getBuffer(RenderType.entityTranslucent(VENAS[et])), luz, OverlayTexture.NO_OVERLAY);
        if (et > 0)
            p.render(ms, b.getBuffer(RenderType.eyes(VENAS_LUZ[et])), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        p.xScale = p.yScale = p.zScale = 1;
        if (n >= 75 && derecho)
            parte(ms, b, luz, OverlayTexture.NO_OVERLAY, p, "brazo", edad);
    }
}
