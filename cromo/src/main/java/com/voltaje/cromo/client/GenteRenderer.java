package com.voltaje.cromo.client;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import com.mojang.blaze3d.vertex.PoseStack;
import com.voltaje.cromo.VoltajeCromo;
import com.voltaje.cromo.arma.PistolaItem;

import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

/** Gente con el cuerpo de un jugador, y el cromo que lleve encima. */
public class GenteRenderer<T extends Mob> extends HumanoidMobRenderer<T, PlayerModel<T>> {

    private final Function<T, String> piel;
    private final Map<String, ResourceLocation> pieles = new HashMap<>();

    public GenteRenderer(EntityRendererProvider.Context context, Function<T, String> piel) {
        super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5f);
        this.piel = piel;
        addLayer(new HumanoidArmorLayer<>(this, new HumanoidArmorModel<>(context.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
                new HumanoidArmorModel<>(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)), context.getModelManager()));
        addLayer(new CromoCapa<>(this, false));
    }

    @Override
    protected void scale(T e, PoseStack ms, float pt) {
        ms.scale(0.9375f, 0.9375f, 0.9375f);
    }

    /** Los que llevan una pistola la levantan con las dos manos. */
    @Override
    public void render(T e, float yaw, float pt, PoseStack ms, MultiBufferSource buffers, int luz) {
        boolean apunta = e.getMainHandItem().getItem() instanceof PistolaItem;
        model.rightArmPose = apunta ? HumanoidModel.ArmPose.BOW_AND_ARROW : e.getMainHandItem().isEmpty() ? HumanoidModel.ArmPose.EMPTY : HumanoidModel.ArmPose.ITEM;
        model.leftArmPose = HumanoidModel.ArmPose.EMPTY;
        super.render(e, yaw, pt, ms, buffers, luz);
    }

    @Override
    public ResourceLocation getTextureLocation(T e) {
        return pieles.computeIfAbsent(piel.apply(e), n -> VoltajeCromo.rl("textures/entity/" + n + ".png"));
    }
}
