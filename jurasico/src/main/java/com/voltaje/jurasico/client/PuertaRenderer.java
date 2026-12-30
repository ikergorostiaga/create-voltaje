package com.voltaje.jurasico.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.gigante.Gigante;
import com.voltaje.jurasico.parque.PuertaParqueBlock;
import com.voltaje.jurasico.parque.PuertaParqueBlockEntity;

import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.AABB;

/** La puerta entera: las dos torres con su fuego, las dos hojas y el cartel con el nombre del parque, por los dos lados. */
public class PuertaRenderer implements BlockEntityRenderer<PuertaParqueBlockEntity> {

    private final Font letra;

    public PuertaRenderer(BlockEntityRendererProvider.Context c) {
        letra = c.getFont();
    }

    @Override
    public void render(PuertaParqueBlockEntity be, float pt, PoseStack ms, MultiBufferSource b, int luz, int overlay) {
        Direction f = be.getBlockState().getValue(Gigante.FRENTE);
        BlockPos medio = be.getBlockPos().relative(PuertaParqueBlock.lado(f), 3).relative(f);
        // arriba da más luz que abajo cuando hay techo o es de noche: cada altura, la suya
        int abajo = luz(be, medio.above(), luz), enMedio = luz(be, medio.above(4), luz), arriba = luz(be, medio.above(8), luz);
        ms.pushPose();
        ms.translate(0.5, 0, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(-f.toYRot()));
        ms.translate((PuertaParqueBlock.ANCHO + 1) / 2f, 0, 0);
        for (int s = -1; s <= 1; s += 2) {
            JurasicoPartials.poner(JurasicoPartials.TORRE, s * 56, 0, 0, ms, b, abajo);
            JurasicoPartials.poner(JurasicoPartials.ANTORCHA, s * 56, 40, 0, ms, b, enMedio);
            JurasicoPartials.poner(JurasicoPartials.ANTORCHA, s * 56, 80, 0, ms, b, enMedio);
            JurasicoPartials.poner(JurasicoPartials.TORRE_ALTA, s * 56, 112, 0, ms, b, arriba);
            JurasicoPartials.poner(JurasicoPartials.FUEGO, s * 56, 147, 0, ms, b, LightTexture.FULL_BRIGHT);
        }
        float abre = be.abierta(pt) * 100;
        for (int s = -1; s <= 1; s += 2) {
            ms.pushPose();
            // la bisagra está en la torre; las dos hojas son la misma, una dada la vuelta. Se abren hacia dentro
            ms.translate(s * 3, 0, 0);
            ms.mulPose(Axis.YP.rotationDegrees((s < 0 ? 0 : 180) - s * -abre));
            JurasicoPartials.poner(JurasicoPartials.HOJA_0, 24, 0, 0, ms, b, abajo);
            JurasicoPartials.poner(JurasicoPartials.HOJA_1, 24, 40, 0, ms, b, enMedio);
            JurasicoPartials.poner(JurasicoPartials.HOJA_2, 24, 80, 0, ms, b, enMedio);
            JurasicoPartials.poner(JurasicoPartials.TIRADOR, 42, 50, 0, ms, b, enMedio);
            ms.popPose();
            ms.pushPose();
            ms.mulPose(Axis.YP.rotationDegrees(s < 0 ? 180 : 0));
            JurasicoPartials.poner(JurasicoPartials.DINTEL, 0, 112, 0, ms, b, arriba);
            JurasicoPartials.poner(JurasicoPartials.DINTEL, 24, 112, 0, ms, b, arriba);
            JurasicoPartials.poner(JurasicoPartials.CARTEL, 0, 125, 0, ms, b, arriba);
            JurasicoPartials.poner(JurasicoPartials.CARTEL_FIN, 24, 125, 0, ms, b, arriba);
            // el nombre, en dorado
            Component n = Component.literal(be.nombre());
            float w = letra.width(n), k = Math.min(70 / w, 13f / 8) / 16;
            ms.translate(0, 136.4f / 16, 2.5f / 16);
            ms.scale(k, -k, k);
            letra.drawInBatch8xOutline(n.getVisualOrderText(), -w / 2, -4, 0xFFC93C, 0x2A0A06, ms.last().pose(), b, LightTexture.pack(Math.max(12, LightTexture.block(arriba)), LightTexture.sky(arriba)));
            ms.popPose();
        }
        JurasicoPartials.poner(JurasicoPartials.CALAVERA, 0, 147, -4, ms, b, arriba);
        ms.popPose();
    }

    private static int luz(PuertaParqueBlockEntity be, BlockPos p, int otra) {
        return be.getLevel() == null ? otra : LevelRenderer.getLightColor(be.getLevel(), p);
    }

    @Override
    public AABB getRenderBoundingBox(PuertaParqueBlockEntity be) {
        Direction l = PuertaParqueBlock.lado(be.getBlockState().getValue(Gigante.FRENTE));
        return new AABB(be.getBlockPos()).expandTowards(l.getStepX() * 7, 11, l.getStepZ() * 7).inflate(3.5, 0, 3.5);
    }

    @Override
    public boolean shouldRenderOffScreen(PuertaParqueBlockEntity be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 160;
    }
}
