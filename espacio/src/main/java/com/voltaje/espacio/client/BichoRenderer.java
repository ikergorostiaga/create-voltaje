package com.voltaje.espacio.client;

import com.voltaje.espacio.VoltajeEspacio;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

/** Cualquier bicho de la Luna: su textura y, encima, lo que le brilla en la oscuridad. */
public class BichoRenderer<T extends Mob, M extends EntityModel<T>> extends MobRenderer<T, M> {

    private final ResourceLocation textura;

    public BichoRenderer(EntityRendererProvider.Context context, M modelo, float sombra, String nombre) {
        super(context, modelo, sombra);
        textura = VoltajeEspacio.rl("textures/entity/" + nombre + ".png");
        RenderType brillo = RenderType.eyes(VoltajeEspacio.rl("textures/entity/" + nombre + "_brillo.png"));
        addLayer(new EyesLayer<>(this) {
            @Override
            public RenderType renderType() {
                return brillo;
            }
        });
    }

    @Override
    public ResourceLocation getTextureLocation(T e) {
        return textura;
    }
}
