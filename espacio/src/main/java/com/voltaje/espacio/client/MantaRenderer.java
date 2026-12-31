package com.voltaje.espacio.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.espacio.venus.MantaEntity;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;

/** La manta: se inclina hacia dentro en las curvas y levanta el morro al subir. */
public class MantaRenderer extends BichoRenderer<MantaEntity, MantaModel> {

    public MantaRenderer(EntityRendererProvider.Context context) {
        super(context, new MantaModel(context.bakeLayer(MantaModel.CAPA)), 1.4f, "manta_nubes");
    }

    @Override
    protected void setupRotations(MantaEntity e, PoseStack ms, float edad, float giro, float pt, float escala) {
        super.setupRotations(e, ms, edad, giro, pt, escala);
        ms.translate(0, 0.35f, 0);
        ms.mulPose(Axis.XP.rotationDegrees(-Mth.lerp(pt, e.xRotO, e.getXRot()) * 0.8f));
        ms.mulPose(Axis.ZP.rotationDegrees(-e.ladeo(pt)));
        ms.translate(0, -0.35f, 0);
    }
}
