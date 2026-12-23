package com.voltaje.defensa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.voltaje.defensa.VoltajeDefensa;
import com.voltaje.defensa.nucleo.EscuderoEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

/** El Escudero y su burbuja, que se ve más floja cuanto menos le queda y brilla cuando para un golpe. */
public class EscuderoRenderer extends MobRenderer<EscuderoEntity, EscuderoModel> {

    private static final ResourceLocation TEXTURA = ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, "textures/entity/escudero.png");
    private static final RenderType BRILLO = RenderType.eyes(
            ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, "textures/entity/escudero_brillo.png"));

    public EscuderoRenderer(EntityRendererProvider.Context context) {
        super(context, new EscuderoModel(context.bakeLayer(EscuderoModel.CAPA)), 0.5f);
        addLayer(new EyesLayer<>(this) {
            @Override
            public RenderType renderType() {
                return BRILLO;
            }
        });
    }

    @Override
    public void render(EscuderoEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int light) {
        super.render(e, yaw, pt, ms, buffer, light);
        float f = e.getEscudo() / EscuderoEntity.ESCUDO_MAX;
        if (f <= 0 || e.isDeadOrDying())
            return;
        float edad = e.tickCount + pt - e.getGolpeEn(), golpe = edad >= 0 && edad < 6 ? 1 - edad / 6 : 0;
        float al = 0.05f + 0.07f * f + 0.18f * golpe;
        Dibujo.esfera(buffer.getBuffer(RenderType.lightning()), ms.last().pose(), new Vec3(0, 1, 0), EscuderoEntity.RADIO,
                0.3f + 0.5f * golpe, 0.75f + 0.2f * golpe, 1f, al);
    }

    /** Que la burbuja no desaparezca cuando el Escudero queda justo fuera de la vista. */
    @Override
    public boolean shouldRender(EscuderoEntity e, Frustum vista, double x, double y, double z) {
        return super.shouldRender(e, vista, x, y, z) || vista.isVisible(e.getBoundingBox().inflate(EscuderoEntity.RADIO));
    }

    @Override
    public ResourceLocation getTextureLocation(EscuderoEntity e) {
        return TEXTURA;
    }
}
