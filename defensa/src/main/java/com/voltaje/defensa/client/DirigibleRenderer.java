package com.voltaje.defensa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.voltaje.defensa.VoltajeDefensa;
import com.voltaje.defensa.nucleo.DirigibleEntity;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

public class DirigibleRenderer extends MobRenderer<DirigibleEntity, DirigibleModel> {

    private static final ResourceLocation TEXTURA = ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, "textures/entity/dirigible.png");
    private static final RenderType BRILLO = RenderType.eyes(
            ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, "textures/entity/dirigible_brillo.png"));

    public DirigibleRenderer(EntityRendererProvider.Context context) {
        super(context, new DirigibleModel(context.bakeLayer(DirigibleModel.CAPA)), 2.2f);
        addLayer(new EyesLayer<>(this) {
            @Override
            public RenderType renderType() {
                return BRILLO;
            }
        });
    }

    @Override
    protected void scale(DirigibleEntity e, PoseStack ms, float pt) {
        ms.scale(1.7f, 1.7f, 1.7f);
    }

    /** La caída la hace el modelo: que no se tumbe de lado como los demás. */
    @Override
    protected float getFlipDegrees(DirigibleEntity e) {
        return 0;
    }

    /** Es bastante más largo que la caja donde se le puede dar. */
    @Override
    public boolean shouldRender(DirigibleEntity e, Frustum vista, double x, double y, double z) {
        return super.shouldRender(e, vista, x, y, z) || vista.isVisible(e.getBoundingBox().inflate(3));
    }

    @Override
    public ResourceLocation getTextureLocation(DirigibleEntity e) {
        return TEXTURA;
    }
}
