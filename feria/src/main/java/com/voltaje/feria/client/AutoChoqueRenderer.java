package com.voltaje.feria.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.feria.VoltajeFeria;
import com.voltaje.feria.choque.AutoChoqueEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Un coche de choque: la carrocería de su color, el volante, la pértiga que se cimbrea y los faros. Con cada golpe pega un bote. */
public class AutoChoqueRenderer extends EntityRenderer<AutoChoqueEntity> {

    public AutoChoqueRenderer(EntityRendererProvider.Context c) {
        super(c);
        shadowRadius = 0.8f;
    }

    @Override
    public void render(AutoChoqueEntity a, float yaw, float pt, PoseStack ms, MultiBufferSource b, int luz) {
        float s = Mth.lerp(pt, a.sacudidaAntes, a.sacudida), t = a.tickCount + pt;
        ms.pushPose();
        ms.translate(0, s * 0.09f * Math.abs(Mth.sin(t * 1.9f)), 0);
        ms.mulPose(Axis.YP.rotationDegrees(-yaw));
        ms.mulPose(Axis.XP.rotationDegrees(s * 7 * Mth.sin(t * 1.6f)));
        ms.mulPose(Axis.ZP.rotationDegrees(s * 6 * Mth.cos(t * 1.8f)));
        FeriaPartials.tinte(FeriaPartials.COCHE, ms, b, luz, FeriaPartials.tinte(a.color()));
        ms.pushPose();
        ms.translate(0, 11.5 / 16, 4 / 16.0);
        ms.mulPose(Axis.XP.rotationDegrees(-32));
        ms.mulPose(Axis.YP.rotationDegrees(Mth.clamp(Mth.wrapDegrees(a.getYRot() - a.yRotO) * -9, -70, 70)));
        FeriaPartials.poner(FeriaPartials.VOLANTE, ms, b, luz);
        ms.popPose();
        ms.pushPose();
        ms.translate(0, 13 / 16.0, -12 / 16.0);
        ms.mulPose(Axis.XP.rotationDegrees(s * 13 * Mth.sin(t * 2.3f)));
        FeriaPartials.poner(FeriaPartials.PERTIGA, ms, b, luz);
        if (a.queda() > 0) {
            var vc = b.getBuffer(Luz.BOMBILLA);
            ms.translate(0, 1.78, 0);
            Luz.cruz(vc, ms.last().pose(), 0.12f + 0.12f * Mth.sin(t * 3.7f) * Mth.sin(t * 1.3f), 0.55f, 0.8f, 1, 1);
        }
        ms.popPose();
        if (a.queda() > 0) {
            var vc = b.getBuffer(Luz.BRILLO);
            for (int k = -1; k <= 1; k += 2) {
                ms.pushPose();
                ms.translate(k * 5.5 / 16, 7.5 / 16, 13.6 / 16);
                Luz.cruz(vc, ms.last().pose(), 0.26f, 1, 0.95f, 0.75f, 0.8f);
                ms.popPose();
            }
        }
        ms.popPose();
        super.render(a, yaw, pt, ms, b, luz);
    }

    @Override
    public ResourceLocation getTextureLocation(AutoChoqueEntity a) {
        return VoltajeFeria.rl("textures/entity/via.png");
    }
}
