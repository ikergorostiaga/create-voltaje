package com.voltaje.espacio.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.voltaje.espacio.alien.AcidoEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** El ácido: una gota verde que brilla y tiembla, con su estela. */
public class AcidoRenderer extends EntityRenderer<AcidoEntity> {

    public AcidoRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(AcidoEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        float t = e.tickCount + pt, bulle = 1 + 0.15f * Mth.sin(t * 1.7f);
        Vec3 cola = e.getDeltaMovement().scale(-0.45);
        ms.pushPose();
        ms.translate(0, 0.2, 0);
        for (int i = 0; i < 4; i++) {
            ms.pushPose();
            ms.translate(cola.x * i, cola.y * i, cola.z * i);
            float f = 1 - i / 4f;
            Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), 0.55f * f * bulle, 0.35f, 1, 0.35f, 0.85f * f);
            if (i == 0)
                Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), 0.24f * bulle, 0.9f, 1, 0.75f, 1);
            ms.popPose();
        }
        ms.popPose();
        super.render(e, yaw, pt, ms, buffer, luz);
    }

    @Override
    public ResourceLocation getTextureLocation(AcidoEntity e) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
