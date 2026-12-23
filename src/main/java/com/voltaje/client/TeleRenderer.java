package com.voltaje.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.Voltaje;
import com.voltaje.mueble.TeleBlock;
import com.voltaje.mueble.TeleBlockEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * Lo que se ve en la tele. Cada canal es una tira de fotogramas de 64x36 (textures/tele/tele_N.png, uno debajo de otro),
 * que se recorta para llenar la pantalla. Al cambiar de canal sale un momento la nieve.
 */
public class TeleRenderer implements BlockEntityRenderer<TeleBlockEntity> {

    /** Cuántos fotogramas tiene cada canal y cuántos ticks dura cada uno (herramientas/texturas/arte_v20.py). */
    private static final int[] FOTOGRAMAS = { 24, 12, 32, 16, 48, 48 }, DURA = { 2, 5, 3, 2, 3, 2 };
    private static final int NIEVE = 8;
    private static final RenderType[] CANAL = new RenderType[FOTOGRAMAS.length];
    private static final RenderType TNIEVE = tira("nieve"), TICONOS = tira("iconos");
    private final Font font;

    static {
        for (int i = 0; i < CANAL.length; i++)
            CANAL[i] = tira("tele_" + i);
    }

    private static RenderType tira(String n) {
        return RenderType.text(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "textures/tele/" + n + ".png"));
    }

    public TeleRenderer(BlockEntityRendererProvider.Context context) {
        font = context.getFont();
    }

    @Override
    public void render(TeleBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        if (!be.encendida())
            return;
        int[] r = be.rectangulo();
        if (r == null)
            return;
        // desde la esquina de arriba a la izquierda de la pantalla, x hacia la derecha e y hacia abajo, en píxeles
        ms.pushPose();
        EstacionRenderer.girar(ms, be.getBlockState().getValue(TeleBlock.FACING));
        ms.translate(1, 1, 13 / 16.0 - 0.004);
        ms.scale(-1 / 16f, -1 / 16f, 1);
        float w = r[0] * 16 - 2, h = r[1] * 16 - 2;
        ms.translate(1, 1, 0);
        float edad = be.edadCambio(pt);
        if (edad < 7) {
            // la nieve, con los cuadros del mismo tamaño en cualquier pantalla
            int k = (int) (be.reloj(pt)) % NIEVE;
            cuadro(buffer.getBuffer(TNIEVE), ms.last().pose(), 0, 0, w, h, 0, k / (float) NIEVE, Math.min(1, w / 64), (k + Math.min(1, h / 36)) / NIEVE, 0xFFFFFFFF);
            ms.popPose();
            return;
        }
        int c = be.getCanal(), n = FOTOGRAMAS[c], k = (int) (be.reloj(pt) / DURA[c]) % n;
        // se recorta por los lados o por arriba para que no salga estirado
        float pide = w / h, tiene = 64 / 36f, u = Math.min(1, pide / tiene), v = Math.min(1, tiene / pide);
        cuadro(buffer.getBuffer(CANAL[c]), ms.last().pose(), 0, 0, w, h, 0.5f - u / 2, (k + 0.5f - v / 2) / n, 0.5f + u / 2, (k + 0.5f + v / 2) / n, 0xFFFFFFFF);
        if (c == TeleBlockEntity.TIEMPO && be.getLevel() != null)
            tiempo(be.getLevel(), ms, buffer, w, h);
        ms.popPose();
    }

    /** El tiempo que hace de verdad y la hora. */
    private void tiempo(Level level, PoseStack ms, MultiBufferSource buffer, float w, float h) {
        boolean noche = level.getTimeOfDay(1) > 0.26f && level.getTimeOfDay(1) < 0.74f;
        int que = level.isThundering() ? 3 : level.isRaining() ? 2 : noche ? 1 : 0;
        float lado = Math.min(w * 0.5f, h * 0.55f), x = w * 0.5f - lado / 2, y = h * 0.06f;
        ms.translate(0, 0, -0.004);
        cuadro(buffer.getBuffer(TICONOS), ms.last().pose(), x, y, x + lado, y + lado, 0, que / 4f, 1, (que + 1) / 4f, 0xFFFFFFFF);
        long t = (level.getDayTime() + 6000) % 24000;
        String[] lineas = { que == 3 ? "Tormenta" : que == 2 ? "Lluvia" : noche ? "Despejado" : "Soleado", String.format("%02d:%02d", t / 1000, t % 1000 * 60 / 1000) };
        float alto = h * 0.17f, yy = y + lado + h * 0.02f;
        for (int i = 0; i < 2; i++) {
            float k = Math.min(alto / 8, w * 0.9f / font.width(lineas[i]));
            ms.pushPose();
            ms.translate(w / 2, yy + i * alto * 1.1f, -0.003);
            ms.scale(k, k, 1);
            font.drawInBatch(lineas[i], -font.width(lineas[i]) / 2f, 0, i == 0 ? 0xFFFFFFFF : 0xFFFFE27A, false, ms.last().pose(), buffer, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
            ms.popPose();
        }
    }

    private static void cuadro(VertexConsumer vc, Matrix4f m, float x0, float y0, float x1, float y1, float u0, float v0, float u1, float v1, int color) {
        vc.addVertex(m, x0, y0, 0).setColor(color).setUv(u0, v0).setLight(LightTexture.FULL_BRIGHT);
        vc.addVertex(m, x0, y1, 0).setColor(color).setUv(u0, v1).setLight(LightTexture.FULL_BRIGHT);
        vc.addVertex(m, x1, y1, 0).setColor(color).setUv(u1, v1).setLight(LightTexture.FULL_BRIGHT);
        vc.addVertex(m, x1, y0, 0).setColor(color).setUv(u1, v0).setLight(LightTexture.FULL_BRIGHT);
    }

    @Override
    public boolean shouldRenderOffScreen(TeleBlockEntity be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 96;
    }

    @Override
    public AABB getRenderBoundingBox(TeleBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(16);
    }
}
