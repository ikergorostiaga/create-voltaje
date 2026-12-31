package com.voltaje.cromo.client.ciber;

import java.util.UUID;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.cromo.ciber.CuerpoRedEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** El que está conectado, dormido: recostado en el sillón o tumbado en el suelo, con su misma cara y su armadura. */
public class CuerpoRedRenderer extends LivingEntityRenderer<CuerpoRedEntity, PlayerModel<CuerpoRedEntity>> {

    /** Lo recostado que va en el sillón. */
    private static final float RECUESTA = 45;

    private static class Dormido extends PlayerModel<CuerpoRedEntity> {

        Dormido(ModelPart raiz, boolean fino) {
            super(raiz, fino);
        }

        @Override
        public void setupAnim(CuerpoRedEntity e, float paso, float cuanto, float edad, float giro, float mira) {
            super.setupAnim(e, 0, 0, edad, 0, 0);
            float respira = Mth.sin(edad * 0.06f) * 0.03f;
            head.xRot = e.enSillon() ? 0.12f : 0;
            head.yRot = head.zRot = 0;
            rightArm.xRot = leftArm.xRot = e.enSillon() ? -0.62f + respira : respira;
            rightArm.zRot = 0.14f;
            leftArm.zRot = -0.14f;
            rightArm.yRot = leftArm.yRot = 0;
            // la rodilla no dobla, así que las piernas van rectas sobre el reposapiés
            rightLeg.xRot = leftLeg.xRot = e.enSillon() ? -0.72f : 0;
            rightLeg.yRot = 0.09f;
            leftLeg.yRot = -0.09f;
            rightLeg.zRot = leftLeg.zRot = 0;
            // un espasmo en los dedos, de vez en cuando
            if (Mth.sin(edad * 0.021f) > 0.985f)
                rightArm.xRot += Mth.sin(edad * 2.3f) * 0.06f;
            hat.copyFrom(head);
            rightSleeve.copyFrom(rightArm);
            leftSleeve.copyFrom(leftArm);
            rightPants.copyFrom(rightLeg);
            leftPants.copyFrom(leftLeg);
            jacket.copyFrom(body);
        }
    }

    private final PlayerModel<CuerpoRedEntity> ancho, fino;

    public CuerpoRedRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new Dormido(ctx.bakeLayer(ModelLayers.PLAYER), false), 0.4f);
        ancho = model;
        fino = new Dormido(ctx.bakeLayer(ModelLayers.PLAYER_SLIM), true);
        addLayer(new HumanoidArmorLayer<>(this, new HumanoidModel<>(ctx.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)), new HumanoidModel<>(ctx.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)), ctx.getModelManager()));
    }

    private static PlayerSkin piel(CuerpoRedEntity e) {
        UUID u = e.dueno();
        var red = Minecraft.getInstance().getConnection();
        PlayerInfo i = u == null || red == null ? null : red.getPlayerInfo(u);
        return i != null ? i.getSkin() : DefaultPlayerSkin.get(u == null ? e.getUUID() : u);
    }

    @Override
    public void render(CuerpoRedEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffers, int luz) {
        model = piel(e).model() == PlayerSkin.Model.SLIM ? fino : ancho;
        super.render(e, yaw, pt, ms, buffers, luz);
    }

    @Override
    protected void setupRotations(CuerpoRedEntity e, PoseStack ms, float edad, float yaw, float pt, float escala) {
        super.setupRotations(e, ms, edad, yaw, pt, escala);
        if (e.enSillon()) {
            ms.translate(0, 0.14, 0);
            ms.mulPose(Axis.XP.rotationDegrees(RECUESTA));
            ms.translate(0, -0.72, 0);
        } else {
            ms.translate(0, 0.14, -0.9);
            ms.mulPose(Axis.XP.rotationDegrees(90));
        }
    }

    @Override
    protected boolean shouldShowName(CuerpoRedEntity e) {
        return false;
    }

    @Override
    public ResourceLocation getTextureLocation(CuerpoRedEntity e) {
        return piel(e).texture();
    }
}
