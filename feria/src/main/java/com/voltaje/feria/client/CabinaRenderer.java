package com.voltaje.feria.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.feria.VoltajeFeria;
import com.voltaje.feria.noria.CabinaEntity;
import com.voltaje.feria.noria.NoriaBlockEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Una cabina de la noria, colgada de su eje y balanceándose un poco. Cada una es de un color. */
public class CabinaRenderer extends EntityRenderer<CabinaEntity> {

    private static final int[] COLORES = { 14, 1, 4, 5, 3, 11, 10, 6 };

    public CabinaRenderer(EntityRendererProvider.Context c) {
        super(c);
    }

    static void dibujar(PoseStack ms, MultiBufferSource b, int luz, NoriaBlockEntity n, int i, float balanceo) {
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(-n.frente().toYRot()));
        ms.translate(0, NoriaBlockEntity.CUELGA, 0);
        ms.mulPose(Axis.ZP.rotationDegrees(balanceo * 57));
        ms.translate(0, -NoriaBlockEntity.CUELGA, 0);
        FeriaPartials.tinte(FeriaPartials.CABINA, ms, b, luz, FeriaPartials.tinte(COLORES[i % COLORES.length]));
        ms.popPose();
    }

    @Override
    public void render(CabinaEntity c, float yaw, float pt, PoseStack ms, MultiBufferSource b, int luz) {
        NoriaBlockEntity n = c.noria();
        if (n != null)
            dibujar(ms, b, luz, n, c.numero(), Mth.clamp(Mth.lerp(pt, c.balanceoAntes, c.balanceo), -0.2f, 0.2f));
    }

    @Override
    public ResourceLocation getTextureLocation(CabinaEntity c) {
        return VoltajeFeria.rl("textures/entity/via.png");
    }
}
