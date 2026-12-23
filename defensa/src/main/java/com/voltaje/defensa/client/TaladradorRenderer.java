package com.voltaje.defensa.client;

import com.voltaje.defensa.VoltajeDefensa;
import com.voltaje.defensa.nucleo.TaladradorEntity;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

public class TaladradorRenderer extends MobRenderer<TaladradorEntity, TaladradorModel> {

    private static final ResourceLocation TEXTURA = ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, "textures/entity/taladrador.png");
    private static final RenderType BRILLO = RenderType.eyes(
            ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, "textures/entity/taladrador_brillo.png"));

    public TaladradorRenderer(EntityRendererProvider.Context context) {
        super(context, new TaladradorModel(context.bakeLayer(TaladradorModel.CAPA)), 0.5f);
        addLayer(new EyesLayer<>(this) {
            @Override
            public RenderType renderType() {
                return BRILLO;
            }
        });
    }

    @Override
    public ResourceLocation getTextureLocation(TaladradorEntity e) {
        return TEXTURA;
    }
}
