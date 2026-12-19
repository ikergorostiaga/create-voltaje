package com.voltaje.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.pantalla.PantallaLedBlock;
import com.voltaje.pantalla.PantallaLedBlockEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;

/**
 * Dibuja el texto de las pantallas LED. Solo lo dibuja la pantalla de arriba a la izquierda de cada grupo, ocupando
 * todo el rectángulo; si el texto no cabe (o está en modo deslizar) se desliza de derecha a izquierda.
 */
public class PantallaLedRenderer implements BlockEntityRenderer<PantallaLedBlockEntity> {

    private static final float MARGEN = 1.5f / 16f;
    private static final float[] PX_POR_SEGUNDO = { 0, 14, 28, 50 };

    public PantallaLedRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(PantallaLedBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        String texto = be.getTexto();
        if (texto.isBlank())
            return;
        int[] r = be.rectangulo();
        if (r == null)
            return;
        int ancho = r[0], alto = r[1];
        Direction f = be.getBlockState().getValue(PantallaLedBlock.FACING);
        Font font = Minecraft.getInstance().font;

        // Altura de las letras: el 60 % de la pantalla, pero sin pasarse si es mucho más alta que ancha
        float altoLetra = Math.min(alto * 0.6f, Math.max(0.45f, ancho * 0.35f));
        float s = altoLetra / 8f;
        float anchoDisp = (ancho - 2 * MARGEN) / s;
        int tw = font.width(texto);

        ms.pushPose();
        ms.translate(0.5, 0.5, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(-f.toYRot()));
        // esquina de arriba a la izquierda del rectángulo, justo delante de la placa
        float centroY = 0.5f - alto / 2f;
        ms.translate(-0.5f + MARGEN, centroY + altoLetra / 2f, -6f / 16f + 0.012f);
        ms.scale(s, -s, s);
        Matrix4f m = ms.last().pose();
        int color = 0xFF000000 | be.getColor();
        int luz = LightTexture.FULL_BRIGHT;

        int vel = be.getVelocidad();
        if (vel == 0) {
            // quieto: centrado si cabe, y si no se ve el principio
            float x = tw <= anchoDisp ? (anchoDisp - tw) / 2f : 0;
            dibujar(font, texto, x, anchoDisp, m, buffer, color, luz);
        } else {
            float t = (be.getLevel().getGameTime() + pt) / 20f;
            float ciclo = tw + anchoDisp;
            float x = anchoDisp - (t * PX_POR_SEGUNDO[vel]) % ciclo;
            dibujar(font, texto, x, anchoDisp, m, buffer, color, luz);
        }
        ms.popPose();
    }

    /** Dibuja letra a letra y salta las que se saldrían de la pantalla. */
    private static void dibujar(Font font, String texto, float x, float anchoDisp, Matrix4f m, MultiBufferSource buffer, int color, int luz) {
        int i = 0;
        while (i < texto.length()) {
            int cp = texto.codePointAt(i);
            String c = new String(Character.toChars(cp));
            int w = font.width(c);
            if (x >= -0.01f && x + w <= anchoDisp + 0.01f)
                font.drawInBatch(c, x, 0, color, false, m, buffer, Font.DisplayMode.POLYGON_OFFSET, 0, luz);
            x += w;
            i += Character.charCount(cp);
        }
    }

    @Override
    public boolean shouldRenderOffScreen(PantallaLedBlockEntity be) {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(PantallaLedBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(32);
    }
}
