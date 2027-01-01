package com.voltaje.heroe.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import com.voltaje.heroe.base.VitrinaBlock;
import com.voltaje.heroe.base.VitrinaBlockEntity;
import com.voltaje.heroe.traje.Modelo;
import com.voltaje.heroe.traje.TrajeItem;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/** El traje de la vitrina, iluminado, y la puerta de cristal, que se abre hacia un lado. */
public class VitrinaRenderer extends SafeBlockEntityRenderer<VitrinaBlockEntity> {

    public VitrinaRenderer(BlockEntityRendererProvider.Context c) {
    }

    @Override
    protected void renderSafe(VitrinaBlockEntity be, float pt, PoseStack ms, MultiBufferSource b, int luz, int tapa) {
        float t = be.ticks + pt, abre = Mth.lerp(pt, be.puertaAntes, be.puerta);
        ms.pushPose();
        ms.translate(0.5, 0, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(-be.getBlockState().getValue(VitrinaBlock.FACING).toYRot()));
        Modelo m = TrajeItem.modelo(be.traje());
        if (m != null) {
            ms.pushPose();
            ms.translate(0, 0.2, -0.05);
            ms.mulPose(Axis.YP.rotationDegrees(180));
            // el Coloso entra encogido
            float k = m == Modelo.COLOSO ? 0.84f : 0.86f;
            ms.scale(k, k, k);
            Poses.Postura p = new Poses.Postura();
            p.edad = t;
            Maniqui.dibujar(ms, b, LightTexture.pack(13, 13), Maniqui.vista(be.traje(), t), p);
            ms.popPose();
        }
        ms.translate(0.44, 0, 0.44);
        ms.mulPose(Axis.YP.rotationDegrees(105 * abre));
        ms.translate(-0.44, 0, -0.44);
        HeroePartials.dibujar(HeroePartials.PUERTA, ms, b, Sheets.translucentCullBlockSheet(), luz, 0xFFFFFF);
        ms.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(VitrinaBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(1, 0, 1).expandTowards(0, 1, 0);
    }
}
