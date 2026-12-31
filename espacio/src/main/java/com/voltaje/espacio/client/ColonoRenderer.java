package com.voltaje.espacio.client;

import com.voltaje.espacio.VoltajeEspacio;
import com.voltaje.espacio.venus.ColonoEntity;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;

/** La gente de las ciudades flotantes: un uniforme por oficio y dos caras de cada uno. */
public class ColonoRenderer extends MobRenderer<ColonoEntity, PlayerModel<ColonoEntity>> {

    public ColonoRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5f);
        addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
        model.rightArmPose = HumanoidModel.ArmPose.EMPTY;
    }

    @Override
    public ResourceLocation getTextureLocation(ColonoEntity e) {
        return VoltajeEspacio.rl("textures/entity/colono_" + e.oficio() + "_" + Math.floorMod(e.cara(), 2) + ".png");
    }
}
