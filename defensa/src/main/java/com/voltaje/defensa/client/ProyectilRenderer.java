package com.voltaje.defensa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

/** Dibuja un proyectil en 3D mirando hacia donde vuela (la punta del modelo mira al sur). */
public class ProyectilRenderer<T extends Entity> extends EntityRenderer<T> {

    private final PartialModel modelo;

    public ProyectilRenderer(EntityRendererProvider.Context context, PartialModel modelo) {
        super(context);
        this.modelo = modelo;
    }

    @Override
    public void render(T e, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int light) {
        ms.pushPose();
        ms.translate(0, e.getBbHeight() / 2, 0);
        ms.mulPose(Axis.YP.rotationDegrees(Mth.rotLerp(pt, e.yRotO, e.getYRot())));
        ms.mulPose(Axis.XP.rotationDegrees(-Mth.lerp(pt, e.xRotO, e.getXRot())));
        ms.translate(-0.5, -0.5, -0.5);
        Dibujo.modelo(modelo, ms, buffer, light);
        ms.popPose();
        super.render(e, yaw, pt, ms, buffer, light);
    }

    @Override
    public ResourceLocation getTextureLocation(T e) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
