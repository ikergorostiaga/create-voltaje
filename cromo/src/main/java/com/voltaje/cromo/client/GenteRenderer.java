package com.voltaje.cromo.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.voltaje.cromo.VoltajeCromo;

import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

/** Gente con el cuerpo de un jugador, y el cromo que lleve encima. */
public class GenteRenderer<T extends Mob> extends HumanoidMobRenderer<T, PlayerModel<T>> {

    private final ResourceLocation piel;

    public GenteRenderer(EntityRendererProvider.Context context, String piel) {
        super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5f);
        this.piel = VoltajeCromo.rl("textures/entity/" + piel + ".png");
        addLayer(new HumanoidArmorLayer<>(this, new HumanoidArmorModel<>(context.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
                new HumanoidArmorModel<>(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)), context.getModelManager()));
        addLayer(new CromoCapa<>(this, false));
    }

    @Override
    protected void scale(T e, PoseStack ms, float pt) {
        ms.scale(0.9375f, 0.9375f, 0.9375f);
    }

    @Override
    public ResourceLocation getTextureLocation(T e) {
        return piel;
    }
}
