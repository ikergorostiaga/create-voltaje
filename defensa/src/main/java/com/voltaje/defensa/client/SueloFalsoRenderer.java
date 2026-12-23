package com.voltaje.defensa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.defensa.trampa.SueloFalsoBlock;
import com.voltaje.defensa.trampa.SueloFalsoBlockEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;

/** Cerrado se dibuja igual que el bloque del que va disfrazado (con sus sombras); abierto, la tapa cuelga de un lado. */
public class SueloFalsoRenderer implements BlockEntityRenderer<SueloFalsoBlockEntity> {

    /** Lo gorda que es la tapa, en bloques. */
    private static final float GORDO = 0.2f;

    public SueloFalsoRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(SueloFalsoBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        BlockState st = be.getBlockState(), disfraz = be.disfraz();
        if (be.getLevel() == null || !(st.getBlock() instanceof SueloFalsoBlock))
            return;
        BlockRenderDispatcher d = Minecraft.getInstance().getBlockRenderer();
        BlockPos pos = be.getBlockPos();
        float g = be.giro(pt);
        if (!st.getValue(SueloFalsoBlock.ABIERTO) && g <= 0.001f) {
            if (disfraz != null)
                for (RenderType rt : d.getBlockModel(disfraz).getRenderTypes(disfraz, RandomSource.create(disfraz.getSeed(pos)), ModelData.EMPTY))
                    d.renderBatched(disfraz, pos, be.getLevel(), ms, buffer.getBuffer(rt), true, RandomSource.create(), ModelData.EMPTY, rt);
            return;
        }
        // la bisagra está en el lado hacia el que mira, arriba; la tapa gira hacia abajo
        int luz = LevelRenderer.getLightColor(be.getLevel(), pos.above());
        float k = 1 - (1 - g) * (1 - g);
        ms.pushPose();
        ms.translate(0.5, 1 - GORDO, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(180 - st.getValue(SueloFalsoBlock.FACING).toYRot()));
        ms.translate(0, 0, -0.5);
        ms.mulPose(Axis.XP.rotationDegrees(90 * k));
        // aquí la tapa va de z=0 (la bisagra) a z=1
        ms.pushPose();
        ms.translate(-0.5, 0, 0);
        ms.pushPose();
        ms.scale(1, GORDO, 1);
        BlockState cara = disfraz != null ? disfraz : st;
        int color = Minecraft.getInstance().getBlockColors().getColor(cara, be.getLevel(), pos, 0);
        d.getModelRenderer().renderModel(ms.last(), buffer.getBuffer(ItemBlockRenderTypes.getRenderType(cara, false)), cara, d.getBlockModel(cara),
                (color >> 16 & 255) / 255f, (color >> 8 & 255) / 255f, (color & 255) / 255f, luz, OverlayTexture.NO_OVERLAY);
        ms.popPose();
        // el armazón de acero de debajo
        d.getModelRenderer().renderModel(ms.last(), buffer.getBuffer(RenderType.cutout()), null, DefensaPartials.SUELO_FALSO.get(), 1, 1, 1, luz, OverlayTexture.NO_OVERLAY);
        ms.popPose();
        ms.popPose();
    }

    @Override
    public int getViewDistance() {
        return 128;
    }
}
