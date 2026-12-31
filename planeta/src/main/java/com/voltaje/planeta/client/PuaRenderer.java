package com.voltaje.planeta.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.planeta.VoltajePlaneta;
import com.voltaje.planeta.centro.PuaEntity;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Las púas que salen del suelo, de cristal o de roca. */
public class PuaRenderer extends EntityRenderer<PuaEntity> {

    public PuaRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(PuaEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        float k = e.fuera(pt), t = e.talla();
        if (k <= 0.01f)
            return;
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(-e.getYRot()));
        ms.mulPose(Axis.XP.rotationDegrees(e.getXRot()));
        ms.scale(t, t, t);
        ms.translate(0, -2.1 * (1 - k), 0);
        int tipo = Mth.clamp(e.tipo(), 0, 4);
        PlanetaPartials.poner(PlanetaPartials.PUAS[tipo], ms, buffer, tipo == 4 ? luz : LightTexture.FULL_BRIGHT);
        ms.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(PuaEntity e) {
        return VoltajePlaneta.rl("textures/luz/brillo.png");
    }
}
