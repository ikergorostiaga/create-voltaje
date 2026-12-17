package com.voltaje.client;

import com.voltaje.Voltaje;
import com.voltaje.robot.RobotEntity;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

/** Dibuja el robot ayudante: cuerpo de acero y ojos que brillan (apagados cuando no tiene energía). */
public class RobotRenderer extends HumanoidMobRenderer<RobotEntity, HumanoidModel<RobotEntity>> {

    private static final ResourceLocation TEXTURA = ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "textures/entity/robot.png");
    private static final ResourceLocation OJOS = ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "textures/entity/robot_ojos.png");

    public RobotRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.ZOMBIE)), 0.5f);
        addLayer(new EyesLayer<>(this) {
            @Override
            public RenderType renderType() {
                return RenderType.eyes(OJOS);
            }

            @Override
            public void render(com.mojang.blaze3d.vertex.PoseStack ms, net.minecraft.client.renderer.MultiBufferSource buffer,
                    int light, RobotEntity robot, float a, float b, float c, float d, float e, float f) {
                if (robot.encendido())
                    super.render(ms, buffer, light, robot, a, b, c, d, e, f);
            }
        });
    }

    @Override
    public ResourceLocation getTextureLocation(RobotEntity robot) {
        return TEXTURA;
    }
}
