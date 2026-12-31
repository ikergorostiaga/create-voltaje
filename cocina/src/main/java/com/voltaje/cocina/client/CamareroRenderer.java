package com.voltaje.cocina.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.cocina.CocinaItems;
import com.voltaje.cocina.VoltajeCocina;
import com.voltaje.cocina.robot.CamareroEntity;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** El robot camarero: el cuerpo con sus bandejas, las ruedas que giran, y la pantalla con la cara de gato. */
public class CamareroRenderer extends EntityRenderer<CamareroEntity> {

    public CamareroRenderer(EntityRendererProvider.Context c) {
        super(c);
        shadowRadius = 0.45f;
    }

    @Override
    public void render(CamareroEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource b, int luz) {
        float t = e.tickCount + pt, cuerpo = Mth.rotLerp(pt, e.yBodyRotO, e.yBodyRot), cabeza = Mth.wrapDegrees(Mth.rotLerp(pt, e.yHeadRotO, e.yHeadRot) - cuerpo);
        int color = CocinaPartials.tinte(e.color()), cara = Mth.clamp(e.cara(), 0, 4);
        boolean duerme = cara == CamareroEntity.DORMIDO, mimos = cara == CamareroEntity.MIMOS;
        float rueda = Mth.lerp(pt, e.ruedaAntes, e.rueda), inclina = Mth.lerp(pt, e.inclinaAntes, e.inclina);
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(-cuerpo));
        for (int k = 0; k < 4; k++) {
            ms.pushPose();
            ms.translate((k % 2 == 0 ? -1 : 1) * 4.6 / 16, 1.5 / 16, (k < 2 ? -1 : 1) * 3.8 / 16);
            ms.mulPose(Axis.XP.rotationDegrees(rueda));
            CocinaPartials.poner(CocinaPartials.CAMARERO_RUEDA, ms, b, luz);
            ms.popPose();
        }
        ms.mulPose(Axis.XP.rotationDegrees(inclina));
        if (mimos)
            ms.mulPose(Axis.ZP.rotationDegrees(4 * Mth.sin(t * 0.6f)));
        CocinaPartials.tinte(CocinaPartials.CAMARERO, ms, b, luz, color);
        // lo que lleva: el plato delante de todo, y los vacíos en la bandeja de abajo
        ms.pushPose();
        ms.translate(0, 14.6 / 16, 1.5 / 16);
        CocinaPartials.plato(e.bandeja(), ms, b, luz, 0.6f);
        ms.popPose();
        var vacio = CocinaItems.PLATO.asStack();
        for (int i = 0; i < Math.min(8, e.vacios()); i++) {
            ms.pushPose();
            ms.translate(0, 7.6 / 16 + i * 0.03, 1.5 / 16);
            CocinaPartials.plato(vacio, ms, b, luz, 0.58f);
            ms.popPose();
        }
        ms.pushPose();
        ms.translate(0, 21.5 / 16 + (duerme ? -0.02 : 0.008 * Mth.sin(t * 0.15f)), 0);
        ms.mulPose(Axis.YP.rotationDegrees(-Mth.clamp(cabeza, -40, 40)));
        ms.mulPose(Axis.XP.rotationDegrees(duerme ? 14 : mimos ? -6 : 0));
        CocinaPartials.tinte(CocinaPartials.CAMARERO_CABEZA, ms, b, luz, color);
        CocinaPartials.poner(CocinaPartials.CARAS[cara], ms, b, duerme ? luz : LightTexture.FULL_BRIGHT);
        ms.popPose();
        ms.popPose();
        super.render(e, yaw, pt, ms, b, luz);
    }

    @Override
    public ResourceLocation getTextureLocation(CamareroEntity e) {
        return VoltajeCocina.rl("textures/entity/humor.png");
    }
}
