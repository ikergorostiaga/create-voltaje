package com.voltaje.client;

import com.voltaje.Voltaje;

import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Zombie;

/** Un zombi con el traje amarillo roto y la piel que brilla en verde. */
public class ZombiIrradiadoRenderer extends ZombieRenderer {

    private static final ResourceLocation TEXTURA = ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "textures/entity/zombi_irradiado.png");
    private static final RenderType BRILLA = RenderType.eyes(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "textures/entity/zombi_irradiado_brillo.png"));

    public ZombiIrradiadoRenderer(EntityRendererProvider.Context context) {
        super(context);
        addLayer(new EyesLayer<Zombie, ZombieModel<Zombie>>(this) {
            @Override
            public RenderType renderType() {
                return BRILLA;
            }
        });
    }

    @Override
    public ResourceLocation getTextureLocation(Zombie z) {
        return TEXTURA;
    }
}
