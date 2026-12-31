package com.voltaje.infeccion.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.infeccion.bicho.TentaculoEntity;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/** Los tentáculos que salen del suelo: suben de golpe, dan un latigazo y se vuelven a meter. */
public class TentaculoBichoRenderer extends EntityRenderer<TentaculoEntity> {

    private final TentaculoModel modelo;

    public TentaculoBichoRenderer(EntityRendererProvider.Context c) {
        super(c);
        modelo = new TentaculoModel(c.bakeLayer(TentaculoModel.CAPA));
    }

    @Override
    public void render(TentaculoEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource b, int luz) {
        float k = e.fuera(pt), t = e.tickCount + pt, talla = e.talla() * 1.35f;
        if (k <= 0.01f)
            return;
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(-e.getYRot()));
        ms.scale(-talla, -talla, talla);
        // en el modelo el suelo está a 24 píxeles, con la y hacia abajo
        ms.translate(0, -1.5 + 2.6 * (1 - k), 0);
        // el latigazo del final
        float latigo = Clave.de(t - TentaculoEntity.AVISO, 0, 0, 18, -0.15f, 26, 0.55f, 34, 0.1f, 60, 0);
        modelo.poner(t * 0.33f, latigo, 0.30f, 0, 0);
        modelo.raiz.render(ms, b.getBuffer(RenderType.entityCutoutNoCull(TentaculoRenderer.PIEL)), luz, OverlayTexture.NO_OVERLAY);
        modelo.raiz.render(ms, b.getBuffer(RenderType.eyes(TentaculoRenderer.LUZ)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        ms.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(TentaculoEntity e) {
        return TentaculoRenderer.PIEL;
    }
}
