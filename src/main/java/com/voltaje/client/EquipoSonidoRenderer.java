package com.voltaje.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.mueble.EquipoSonidoBlock;
import com.voltaje.mueble.EquipoSonidoBlockEntity;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/** El disco girando en el plato, con la etiqueta de un color distinto cada uno, y la aguja. */
public class EquipoSonidoRenderer implements BlockEntityRenderer<EquipoSonidoBlockEntity> {

    public EquipoSonidoRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(EquipoSonidoBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        if (be.getLevel() == null || !(be.getBlockState().getBlock() instanceof EquipoSonidoBlock))
            return;
        ItemStack disco = be.items().getStackInSlot(be.getPuesto());
        boolean suena = be.sonando();
        ms.pushPose();
        EstacionRenderer.girar(ms, be.getBlockState().getValue(EquipoSonidoBlock.FACING));
        if (!disco.isEmpty()) {
            int c = Mth.hsvToRgb(Math.floorMod(BuiltInRegistries.ITEM.getKey(disco.getItem()).hashCode() * 31, 360) / 360f, 0.7f, 1);
            ms.pushPose();
            ms.translate(6.5 / 16, 0, 8.5 / 16);
            if (suena)
                ms.mulPose(Axis.YP.rotationDegrees(-(be.getLevel().getGameTime() % 40 + pt) * 9));
            ms.translate(-0.5, 0, -0.5);
            poner(VoltajePartials.EQUIPO_DISCO, ms, buffer, light, c);
            ms.popPose();
        }
        // la aguja gira sobre su eje: fuera del disco cuando no suena
        ms.pushPose();
        ms.translate(13.5 / 16, 0, 13 / 16.0);
        ms.mulPose(Axis.YP.rotationDegrees(suena ? 27 : 0));
        ms.translate(-13.5 / 16, 0, -13 / 16.0);
        poner(VoltajePartials.EQUIPO_AGUJA, ms, buffer, light, 0xFFFFFF);
        ms.popPose();
        ms.popPose();
    }

    private static void poner(PartialModel m, PoseStack ms, MultiBufferSource buffer, int luz, int c) {
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(ms.last(), buffer.getBuffer(RenderType.cutout()), null, m.get(), (c >> 16 & 255) / 255f, (c >> 8 & 255) / 255f,
                (c & 255) / 255f, luz, OverlayTexture.NO_OVERLAY);
    }
}
