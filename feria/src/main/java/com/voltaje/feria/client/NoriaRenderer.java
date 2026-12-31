package com.voltaje.feria.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import com.voltaje.feria.noria.NoriaBlockEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** La noria: las patas, la rueda dando vueltas y todas sus bombillas, que hacen dibujos. En las escenas de ayuda, también las cabinas. */
public class NoriaRenderer extends SafeBlockEntityRenderer<NoriaBlockEntity> {

    public NoriaRenderer(BlockEntityRendererProvider.Context c) {
    }

    @Override
    public boolean shouldRenderOffScreen(NoriaBlockEntity be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 192;
    }

    @Override
    protected void renderSafe(NoriaBlockEntity be, float pt, PoseStack ms, MultiBufferSource b, int luz, int tapa) {
        if (be.getLevel() == null || !be.cabe())
            return;
        Vec3 c = be.centro();
        BlockPos p = be.getBlockPos();
        int color = FeriaPartials.tinte(be.color), l = be.isVirtual() ? LightTexture.FULL_BRIGHT : LevelRenderer.getLightColor(be.getLevel(), BlockPos.containing(c));
        float a = (float) Mth.lerp(pt, be.anguloAntes, be.angulo);
        ms.pushPose();
        ms.translate(c.x - p.getX(), c.y - p.getY(), c.z - p.getZ());
        // desde aquí la rueda es un reloj visto de cara: x hacia un lado y +z hacia el fondo
        ms.mulPose(Axis.YP.rotationDegrees(-be.frente().getClockWise().toYRot() - 90));
        VertexConsumer vc = b.getBuffer(RenderType.entityCutout(MontanaCliente.VIA));
        RuedaMalla.pies(be.talla).dibujar(ms.last(), vc, color, l);
        ms.pushPose();
        ms.mulPose(Axis.ZP.rotation(a));
        RuedaMalla.rueda(be.talla).dibujar(ms.last(), vc, color, l);
        for (int lado = 0; lado < 2; lado++) {
            ms.pushPose();
            ms.mulPose(Axis.YP.rotationDegrees(180 * lado));
            ms.translate(0, -0.5, RuedaMalla.PATAS + 0.1);
            FeriaPartials.tinte(FeriaPartials.CUBO, ms, b, l, color);
            ms.popPose();
        }
        luces(be, ms, b, pt);
        ms.popPose();
        ms.popPose();
        if (be.isVirtual())
            for (int i = 0; i < be.cuantas(); i++) {
                Vec3 q = be.cabina(i, a);
                ms.pushPose();
                ms.translate(q.x - p.getX(), q.y - p.getY(), q.z - p.getZ());
                CabinaRenderer.dibujar(ms, b, LightTexture.FULL_BRIGHT, be, i, 0);
                ms.popPose();
            }
    }

    // ------------------------------------------------------------------ las bombillas

    private static void luces(NoriaBlockEntity be, PoseStack ms, MultiBufferSource b, float pt) {
        float f = Mth.lerp(pt, be.fuerzaAntes, be.fuerza);
        if (f <= 0.01f)
            return;
        VertexConsumer vc = b.getBuffer(Luz.BOMBILLA);
        float t = be.ticks + pt, r = be.radio();
        int n = be.cuantas();
        // de lejos se ven un poco más grandes, para que siga siendo una rueda de luces
        float tam = 1 + (float) Mth.clamp((Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceTo(be.centro()) - 24) / 60, 0, 1.4);
        for (int i = 0; i < n * 4; i++)
            bombilla(be, ms, vc, i, r, (float) (Math.PI * 2 * i / (n * 4)), t, f, tam * 0.34f, 1);
        int radios = be.talla == 0 ? 4 : be.talla == 1 ? 6 : 8;
        for (int i = 0; i < n; i++)
            for (int k = 1; k <= radios; k++)
                bombilla(be, ms, vc, 1000 + i * 16 + k, 0.8f + (r - 2.6f) * k / radios, (float) (Math.PI * 2 * i / n), t, f, tam * 0.27f, 1);
        // y el resplandor alrededor de cada una
        vc = b.getBuffer(Luz.BRILLO);
        for (int i = 0; i < n * 4; i++)
            bombilla(be, ms, vc, i, r, (float) (Math.PI * 2 * i / (n * 4)), t, f, tam * 1.05f, 0.5f);
        for (int i = 0; i < n; i++)
            for (int k = 1; k <= radios; k++)
                bombilla(be, ms, vc, 1000 + i * 16 + k, 0.8f + (r - 2.6f) * k / radios, (float) (Math.PI * 2 * i / n), t, f, tam * 0.8f, 0.4f);
    }

    /** Una bombilla a cada lado de la rueda, del color que toca según el dibujo de luces. */
    private static void bombilla(NoriaBlockEntity be, PoseStack ms, VertexConsumer vc, int i, float r, float a, float t, float f, float tam, float fuerza) {
        float tono = 0, brillo = 1, sat = 0.85f;
        switch (be.luces) {
            case 0 -> tono = a / Mth.TWO_PI + t * 0.006f;
            case 1 -> {
                tono = a / Mth.TWO_PI * 2 + r * 0.05f - t * 0.004f;
                brillo = 0.15f + 0.85f * Mth.square(Math.max(0, Mth.sin(a * 3 + r * 0.55f - t * 0.13f)));
            }
            case 2 -> {
                tono = t * 0.0021f + r * 0.02f;
                brillo = 0.12f + 0.88f * Mth.square(Math.max(0, Mth.sin(r * 0.6f - t * 0.15f)));
            }
            case 3 -> {
                float x = Mth.sin(i * 78.233f + Mth.floor(t / 5 + i * 0.37f) * 12.9898f) * 43758.5453f;
                x -= Mth.floor(x);
                brillo = x > 0.72f ? 1 : 0.12f;
                sat = 0.25f;
                tono = x * 3;
            }
            default -> {
            }
        }
        int c = be.luces >= 4 ? FeriaPartials.tinte(be.color) : Mth.hsvToRgb(tono - Mth.floor(tono), sat, 1);
        float k = f * brillo * fuerza, x = Mth.sin(a) * r, y = -Mth.cos(a) * r, s = tam * (0.7f + 0.3f * brillo);
        int color = 0xFF000000 | (int) ((c >> 16 & 255) * k) << 16 | (int) ((c >> 8 & 255) * k) << 8 | (int) ((c & 255) * k);
        for (int lado = -1; lado <= 1; lado += 2) {
            float z = (float) (RuedaMalla.HONDO + 0.13) * lado;
            vc.addVertex(ms.last().pose(), x - s, y - s, z).setUv(0, 0).setColor(color);
            vc.addVertex(ms.last().pose(), x - s, y + s, z).setUv(0, 1).setColor(color);
            vc.addVertex(ms.last().pose(), x + s, y + s, z).setUv(1, 1).setColor(color);
            vc.addVertex(ms.last().pose(), x + s, y - s, z).setUv(1, 0).setColor(color);
        }
    }
}
