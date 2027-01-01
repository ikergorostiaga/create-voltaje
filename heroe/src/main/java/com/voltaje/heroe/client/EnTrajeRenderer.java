package com.voltaje.heroe.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.voltaje.heroe.VoltajeHeroe;
import com.voltaje.heroe.traje.EnTrajeEntity;
import com.voltaje.heroe.villano.VillanoEntity;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;

/** El centinela (un traje sin nadie dentro) y los villanos, que enseñan la cara. */
public class EnTrajeRenderer<T extends EnTrajeEntity> extends LivingEntityRenderer<T, HumanoidModel<T>> {

    private static final ResourceLocation LADRON = VoltajeHeroe.rl("textures/entity/ladron.png"), DOCTOR = VoltajeHeroe.rl("textures/entity/doctor.png");

    public EnTrajeRenderer(EntityRendererProvider.Context c) {
        super(c, new Cuerpo<>(c), 0.5f);
        addLayer(new TrajeCapa<>(this));
    }

    private static final class Cuerpo<T extends EnTrajeEntity> extends PlayerModel<T> {

        Cuerpo(EntityRendererProvider.Context c) {
            super(c.bakeLayer(ModelLayers.PLAYER), false);
        }

        @Override
        public void setupAnim(T e, float paso, float fuerza, float edad, float giro, float inclina) {
            super.setupAnim(e, paso, fuerza, edad, giro, inclina);
            Poses.poner(this, Poses.de(e, net.minecraft.client.Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false)));
        }
    }

    @Override
    public void render(T e, float yaw, float pt, PoseStack ms, MultiBufferSource b, int luz) {
        model.setAllVisible(false);
        if (e instanceof VillanoEntity)
            model.head.visible = model.hat.visible = true;
        Poses.Postura p = Poses.de(e, pt);
        model.crouching = p.aterriza > 0.4f;
        ms.pushPose();
        TrajeCapa.inclinar(ms, e, p, pt);
        super.render(e, yaw, pt, ms, b, luz);
        ms.popPose();
    }

    @Override
    protected void scale(T e, PoseStack ms, float pt) {
        ms.scale(Maniqui.TALLA, Maniqui.TALLA, Maniqui.TALLA);
    }

    @Override
    protected boolean shouldShowName(T e) {
        return super.shouldShowName(e) && (e.shouldShowName() || e == entityRenderDispatcher.crosshairPickEntity);
    }

    @Override
    public ResourceLocation getTextureLocation(T e) {
        return e instanceof VillanoEntity v && v.tipo() == VillanoEntity.DOCTOR ? DOCTOR : LADRON;
    }
}
