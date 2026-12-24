package com.voltaje.espacio.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.espacio.huerto.HuertoBlockEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.model.data.ModelData;

/** El huerto espacial: cuatro plantas pequeñas de lo que se haya plantado, la luz morada que las hace crecer, y dónde acaba el aire. */
public class HuertoRenderer implements BlockEntityRenderer<HuertoBlockEntity> {

    public HuertoRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(HuertoBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int luz, int overlay) {
        float f = Mth.lerp(pt, be.fuerzaAntes, be.fuerza), t = be.ticks + pt;
        BlockState planta = be.planta();
        int brillo = f > 0.4f ? LightTexture.FULL_BRIGHT : luz;
        if (planta != null) {
            var dibuja = Minecraft.getInstance().getBlockRenderer();
            var modelo = dibuja.getBlockModel(planta);
            for (int i = 0; i < 4; i++) {
                ms.pushPose();
                // la tierra está a 5 píxeles de alto; se mecen un poco con el aire del ventilador
                ms.translate(i % 2 == 0 ? 0.3 : 0.7, 5 / 16.0, i < 2 ? 0.3 : 0.7);
                ms.mulPose(Axis.ZP.rotationDegrees(1.6f * f * Mth.sin(t * 0.07f + i * 1.9f)));
                ms.mulPose(Axis.YP.rotationDegrees(i * 90));
                ms.scale(0.44f, 0.5f, 0.44f);
                // las plantas empiezan un píxel por debajo de su bloque
                ms.translate(-0.5, 1 / 16.0, -0.5);
                dibuja.getModelRenderer().renderModel(ms.last(), buffer.getBuffer(Sheets.cutoutBlockSheet()), planta, modelo, 1, 1, 1, brillo, OverlayTexture.NO_OVERLAY, ModelData.EMPTY,
                        RenderType.cutout());
                ms.popPose();
            }
        }
        if (f < 0.02f)
            return;
        ms.pushPose();
        ms.translate(0.5, 11.5 / 16, 0.5);
        Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), 0.5f, 0.85f, 0.3f, 1, (0.34f + 0.04f * Mth.sin(t * 0.05f)) * f);
        ms.popPose();
        if (be.cerrada())
            OxigenoRenderer.cortina(buffer.getBuffer(Luz.BURBUJA), ms.last().pose(), be, t, f);
    }

    @Override
    public boolean shouldRenderOffScreen(HuertoBlockEntity be) {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(HuertoBlockEntity be) {
        AABB yo = new AABB(be.getBlockPos());
        return be.cerrada() && be.caja() != null ? yo.minmax(be.caja()) : yo;
    }
}
