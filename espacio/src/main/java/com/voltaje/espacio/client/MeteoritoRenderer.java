package com.voltaje.espacio.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.espacio.luna.MeteoritoLunarEntity;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

/** Una roca al rojo que cae dando vueltas, con su cola de fuego. */
public class MeteoritoRenderer extends EntityRenderer<MeteoritoLunarEntity> {

    public MeteoritoRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(MeteoritoLunarEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        float t = e.tickCount + pt;
        Vec3 cola = e.getDeltaMovement().normalize().scale(-1);
        ms.pushPose();
        ms.translate(0, 0.5, 0);
        for (int i = 0; i < 7; i++) {
            ms.pushPose();
            Vec3 p = cola.scale(i * 1.2);
            ms.translate(p.x, p.y, p.z);
            ms.mulPose(entityRenderDispatcher.cameraOrientation());
            float f = 1 - i / 7f;
            Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), 2.6f * f, 1f, 0.45f, 0.1f, 0.75f * f);
            if (i == 0)
                Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), 1.4f, 1f, 0.95f, 0.7f, 1f);
            ms.popPose();
        }
        ms.mulPose(Axis.YP.rotationDegrees(t * 13));
        ms.mulPose(Axis.XP.rotationDegrees(t * 21));
        Dibujo.poner(EspacioPartials.METEORITO, ms, buffer, LightTexture.FULL_BRIGHT);
        ms.popPose();
        super.render(e, yaw, pt, ms, buffer, luz);
    }

    @Override
    public ResourceLocation getTextureLocation(MeteoritoLunarEntity e) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
