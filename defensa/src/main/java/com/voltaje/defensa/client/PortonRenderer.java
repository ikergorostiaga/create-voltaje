package com.voltaje.defensa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.voltaje.defensa.porton.PortonBlock;
import com.voltaje.defensa.porton.PortonBlockEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** El portón mientras se mueve o está abierto: las filas suben y se guardan, cada una un poco más fina, detrás de la de arriba. */
public class PortonRenderer implements BlockEntityRenderer<PortonBlockEntity> {

    public PortonRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(PortonBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        if (!be.dibujar() || be.getLevel() == null || !(be.getBlockState().getBlock() instanceof PortonBlock))
            return;
        boolean x = be.getBlockState().getValue(PortonBlock.EJE) == Direction.Axis.X;
        float sube = be.subido(pt);
        BlockRenderDispatcher dibujante = Minecraft.getInstance().getBlockRenderer();
        for (int fila = 0; fila < be.getAlto() - 1; fila++) {
            float y = Math.max(fila, sube);
            // cuanto más abajo estaba, más por dentro queda
            float fino = 1 - 0.07f * (be.getAlto() - 1 - fila);
            for (int col = 0; col < be.getAncho(); col++) {
                BlockPos p = be.getBlockPos().offset(x ? col : 0, fila, x ? 0 : col);
                BlockState st = be.getLevel().getBlockState(p);
                if (!(st.getBlock() instanceof PortonBlock))
                    continue;
                st = st.setValue(PortonBlock.FASE, PortonBlock.Fase.CERRADO);
                int luz = LevelRenderer.getLightColor(be.getLevel(), p.above((int) (y - fila)));
                ms.pushPose();
                ms.translate(x ? col : 0, y, x ? 0 : col);
                ms.translate(0.5, 0, 0.5);
                ms.scale(x ? 1 : fino, 1, x ? fino : 1);
                ms.translate(-0.5, 0, -0.5);
                dibujante.getModelRenderer().renderModel(ms.last(), buffer.getBuffer(RenderType.cutout()), st, dibujante.getBlockModel(st),
                        1f, 1f, 1f, luz, overlay);
                ms.popPose();
            }
        }
    }

    @Override
    public boolean shouldRenderOffScreen(PortonBlockEntity be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 96;
    }

    @Override
    public AABB getRenderBoundingBox(PortonBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(PortonBlockEntity.MAXIMO);
    }
}
