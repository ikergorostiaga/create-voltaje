package com.voltaje.infeccion.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import com.voltaje.infeccion.VoltajeInfeccion;
import com.voltaje.infeccion.foco.CorazonBlockEntity;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** El corazón mutante: late con sus dos golpes, crece con cada etapa y se ilumina por dentro. */
public class CorazonRenderer extends SafeBlockEntityRenderer<CorazonBlockEntity> {

    public static final ModelLayerLocation CAPA = new ModelLayerLocation(VoltajeInfeccion.rl("corazon"), "main");
    private static final ResourceLocation PIEL = VoltajeInfeccion.rl("textures/entity/corazon.png"), LUZ = VoltajeInfeccion.rl("textures/entity/corazon_brillo.png");
    private final ModelPart raiz, bulto;
    private final ModelPart[] raices = new ModelPart[8], arterias = new ModelPart[3];

    public CorazonRenderer(BlockEntityRendererProvider.Context c) {
        raiz = c.bakeLayer(CAPA);
        bulto = raiz.getChild("bulto");
        for (int i = 0; i < 8; i++)
            raices[i] = raiz.getChild("raiz" + i);
        for (int i = 0; i < 3; i++)
            arterias[i] = bulto.getChild("arteria" + (i + 1));
    }

    @Override
    protected void renderSafe(CorazonBlockEntity be, float pt, PoseStack ms, MultiBufferSource b, int luz, int tapa) {
        float talla = Mth.lerp(pt, be.tallaAntes, be.talla), l = be.latido(pt), t = be.ticks + pt;
        raiz.getAllParts().forEach(ModelPart::resetPose);
        bulto.xScale = bulto.zScale = 1 + l * 0.13f;
        bulto.yScale = 1 + l * 0.08f;
        bulto.zRot += Mth.sin(t * 0.05f) * 0.03f;
        for (int i = 0; i < 3; i++)
            arterias[i].xScale = arterias[i].zScale = 1 + be.latido(pt - 3) * 0.2f;
        for (int i = 0; i < 8; i++)
            raices[i].yRot += Mth.sin(t * 0.06f + i * 2) * 0.09f;
        ms.pushPose();
        ms.translate(0.5, 0, 0.5);
        ms.scale(-talla, -talla, talla);
        ms.translate(0, -1.5, 0);
        raiz.render(ms, b.getBuffer(RenderType.entityCutoutNoCull(PIEL)), luz, OverlayTexture.NO_OVERLAY);
        // lo que brilla sube y baja con el latido
        int v = (int) (255 * Mth.clamp(0.45f + l * 0.55f, 0, 1));
        raiz.render(ms, b.getBuffer(RenderType.eyes(LUZ)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0xFF000000 | v << 16 | v << 8 | v);
        ms.popPose();
        {
            // dormido, solo se enciende un poco con cada latido
            ms.pushPose();
            ms.translate(0.5, 0.55 * talla, 0.5);
            Luz.cruz(b.getBuffer(Luz.BRILLO), ms.last().pose(), (1.0f + l * 0.35f) * talla, 1, 0.3f, 0.12f, be.dormido() ? l * 0.2f : 0.10f + l * 0.22f);
            ms.popPose();
        }
    }
}
