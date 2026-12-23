package com.voltaje.defensa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.voltaje.defensa.VoltajeDefensa;
import com.voltaje.defensa.nucleo.ColosoEntity;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

public class ColosoRenderer extends MobRenderer<ColosoEntity, ColosoModel> {

    private static final ResourceLocation TEXTURA = ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, "textures/entity/coloso_asedio.png");
    private static final RenderType BRILLO = RenderType.eyes(
            ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, "textures/entity/coloso_asedio_brillo.png"));

    public ColosoRenderer(EntityRendererProvider.Context context) {
        super(context, new ColosoModel(context.bakeLayer(ColosoModel.CAPA)), 1.1f);
        addLayer(new EyesLayer<>(this) {
            @Override
            public RenderType renderType() {
                return BRILLO;
            }
        });
    }

    @Override
    protected void scale(ColosoEntity e, PoseStack ms, float pt) {
        ms.scale(1.05f, 1.05f, 1.05f);
    }

    @Override
    public ResourceLocation getTextureLocation(ColosoEntity e) {
        return TEXTURA;
    }
}
