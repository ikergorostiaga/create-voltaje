package com.voltaje.espacio.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.espacio.esclusa.CompuertaBlock;
import com.voltaje.espacio.esclusa.CompuertaBlockEntity;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/** La compuerta entera: el marco con su piloto, y las dos hojas, que se pliegan y se meten en la pared. */
public class EsclusaRenderer implements BlockEntityRenderer<CompuertaBlockEntity> {

    public EsclusaRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(CompuertaBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int luz, int overlay) {
        int w = be.ancho(), h = be.alto();
        Direction hacia = hacia(be);
        ms.pushPose();
        if (hacia == Direction.SOUTH) {
            ms.translate(0.5, 0, 0.5);
            ms.mulPose(Axis.YP.rotationDegrees(-90));
            ms.translate(-0.5, 0, -0.5);
        }
        if (w == 0) {
            // sin acabar de poner: cada bloque se dibuja solo, a no ser que ya lo dibuje el de la esquina
            if (suelta(be))
                hojas(ms, buffer, 1, 0, 1, 0, luz);
            ms.popPose();
            return;
        }
        float abierta = be.abierta(pt);
        PartialModel piloto = be.luz() == CompuertaBlockEntity.LIBRE ? EspacioPartials.ESCLUSA_VERDE : be.luz() == CompuertaBlockEntity.ESPERA ? EspacioPartials.ESCLUSA_AMBAR : EspacioPartials.ESCLUSA_ROJA;
        int[] luces = new int[h];
        for (int y = 0; y < h; y++) {
            BlockPos p = be.getBlockPos().relative(hacia, w / 2).above(y);
            luces[y] = be.getLevel() == null ? luz : LevelRenderer.getLightColor(be.getLevel(), p);
        }
        for (int y = 0; y < h; y++) {
            hojas(ms, buffer, w, y, h, abierta, luces[y]);
            // los montantes, uno a cada lado
            poner(EspacioPartials.ESCLUSA_LADO, ms, buffer, luces[y], 0, y, false);
            poner(EspacioPartials.ESCLUSA_LADO, ms, buffer, luces[y], w, y, true);
        }
        for (int x = 0; x < w; x++) {
            poner(EspacioPartials.ESCLUSA_DINTEL, ms, buffer, luces[h - 1], x, h - 1, false);
            poner(piloto, ms, buffer, LightTexture.FULL_BRIGHT, x, h - 1, false);
            poner(EspacioPartials.ESCLUSA_UMBRAL, ms, buffer, luces[0], x, 0, false);
        }
        ms.popPose();
    }

    /** Si ningún otro la está dibujando. */
    private static boolean suelta(CompuertaBlockEntity be) {
        if (be.getLevel() == null)
            return true;
        BlockPos p = be.getBlockPos();
        Direction atras = hacia(be).getOpposite();
        for (int y = 0; y < CompuertaBlockEntity.MAXIMO; y++)
            for (int x = 0; x < CompuertaBlockEntity.MAXIMO; x++)
                if (be.getLevel().getBlockEntity(p.relative(atras, x).below(y)) instanceof CompuertaBlockEntity c && c.ancho() > x && c.alto() > y
                        && hacia(c) == hacia(be))
                    return false;
        return true;
    }

    private static Direction hacia(CompuertaBlockEntity be) {
        return be.getBlockState().getValue(CompuertaBlock.EJE) == Direction.Axis.X ? Direction.EAST : Direction.SOUTH;
    }

    /**
     * Una fila de las dos hojas, abiertas de 0 a 1. Cada hoja son piezas de medio bloque que se meten unas en otras como un catalejo,
     * así que abierta del todo cabe en medio bloque de pared. La del centro lleva la franja.
     */
    private static void hojas(PoseStack ms, MultiBufferSource buffer, int w, int y, int h, float abierta, int luz) {
        for (int i = 0; i < w; i++) {
            boolean centro = i == w - 1;
            PartialModel m = y == 0 && h > 1 ? centro ? EspacioPartials.ESCLUSA_CENTRO_ABAJO : EspacioPartials.ESCLUSA_LISA_ABAJO
                    : y == 1 ? centro ? EspacioPartials.ESCLUSA_CENTRO_VENTANA : EspacioPartials.ESCLUSA_LISA : centro ? EspacioPartials.ESCLUSA_CENTRO : EspacioPartials.ESCLUSA_LISA;
            float x = i * 0.5f - abierta * (i * 0.5f + 0.54f), grueso = 1 - 0.05f * (w - 1 - i);
            poner(m, ms, buffer, luz, x, y, false, grueso);
            poner(m, ms, buffer, luz, w - x, y, true, grueso);
        }
    }

    /** Un trozo con su esquina ahí, o dado la vuelta (y entonces crece hacia el otro lado). */
    private static void poner(PartialModel m, PoseStack ms, MultiBufferSource buffer, int luz, float x, float y, boolean vuelta) {
        poner(m, ms, buffer, luz, x, y, vuelta, 1);
    }

    private static void poner(PartialModel m, PoseStack ms, MultiBufferSource buffer, int luz, float x, float y, boolean vuelta, float grueso) {
        ms.pushPose();
        ms.translate(x, y, 0.5);
        if (vuelta)
            ms.mulPose(Axis.YP.rotationDegrees(180));
        ms.scale(1, 1, grueso);
        ms.translate(0, 0, -0.5);
        Dibujo.poner(m, ms, buffer, luz, 0, 0, 0);
        ms.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(CompuertaBlockEntity be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 96;
    }
}
