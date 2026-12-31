package com.voltaje.feria.client;

import org.joml.Quaternionf;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import com.voltaje.feria.montana.EstacionBlockEntity;
import com.voltaje.feria.montana.Tren;
import com.voltaje.feria.montana.VagonEntity;
import com.voltaje.feria.montana.Via;

import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** La estación: el andén, los arcos con sus bombillas, el tejado y el cartel con el nombre. En las escenas de ayuda, también la vía y el tren. */
public class EstacionRenderer extends SafeBlockEntityRenderer<EstacionBlockEntity> {

    private final Font letra;

    public EstacionRenderer(BlockEntityRendererProvider.Context c) {
        letra = c.getFont();
    }

    @Override
    public boolean shouldRenderOffScreen(EstacionBlockEntity be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 160;
    }

    @Override
    protected void renderSafe(EstacionBlockEntity be, float pt, PoseStack ms, MultiBufferSource b, int luz, int tapa) {
        if (be.getLevel() == null)
            return;
        boolean escena = be.isVirtual();
        Vec3 o = be.origen();
        BlockPos p = be.getBlockPos();
        ms.pushPose();
        ms.translate(o.x - p.getX(), o.y - p.getY(), o.z - p.getZ());
        ms.pushPose();
        // desde aquí, +z es hacia donde sale el tren, y el cuadro de mandos queda por +x
        ms.mulPose(Axis.YP.rotationDegrees(-be.giro()));
        int color = FeriaPartials.tinte(be.colorTren), l = escena ? LightTexture.FULL_BRIGHT : LevelRenderer.getLightColor(be.getLevel(), BlockPos.containing(o.x, o.y + 2.5, o.z));
        for (int lado = 0; lado < 2; lado++) {
            ms.pushPose();
            ms.mulPose(Axis.YP.rotationDegrees(180 * lado));
            for (int i = 0; i < 7; i++)
                media(FeriaPartials.ANDEN, ms, b, l, color, -6 + i * 2, -0.45);
            for (int i = 0; i < 4; i++)
                media(FeriaPartials.ARCO, ms, b, l, color, -6 + i * 4, -0.45);
            for (int i = 0; i < 6; i++)
                media(FeriaPartials.TEJADO, ms, b, l, color, -5 + i * 2, -0.45);
            ms.popPose();
        }
        bombillas(be, ms, b, pt);
        cartel(be, ms, b);
        ms.popPose();
        if (escena)
            escena(be, pt, ms, b, o);
        ms.popPose();
    }

    /** Media pieza: su x = -16 del modelo va en el centro de la vía. */
    private static void media(dev.engine_room.flywheel.lib.model.baked.PartialModel m, PoseStack ms, MultiBufferSource b, int luz, int color, double z, double y) {
        ms.pushPose();
        ms.translate(1.5, y, z);
        FeriaPartials.tinte(m, ms, b, luz, color);
        ms.popPose();
    }

    /** Las bombillas de los arcos, que se encienden una detrás de otra hacia donde sale el tren. */
    private static void bombillas(EstacionBlockEntity be, PoseStack ms, MultiBufferSource b, float pt) {
        var vc = b.getBuffer(Luz.BOMBILLA);
        float t = be.ticks + pt;
        boolean sale = be.cuenta() > 0 || be.tren.estado != Tren.EMBARCA;
        for (int i = 0; i < 4; i++)
            for (int k = -4; k <= 4; k++) {
                float a = k / 4f * 1.18f, x = 2.42f * Mth.sin(a) / Mth.sin(1.18f), y = 3.0f + 0.95f * (Mth.cos(a) - Mth.cos(1.18f)) / (1 - Mth.cos(1.18f)) - 0.45f;
                float late = sale ? 0.35f + 0.65f * Mth.square(Mth.sin(t * 0.22f - i * 0.8f)) : 0.55f + 0.2f * Mth.sin(t * 0.06f + k + i);
                ms.pushPose();
                ms.translate(x, y - 0.12f, -6 + i * 4);
                Luz.cruz(vc, ms.last().pose(), 0.16f, 1, k % 2 == 0 ? 0.85f : 0.45f, k % 2 == 0 ? 0.5f : 0.75f, late);
                ms.popPose();
            }
    }

    /** El nombre de la montaña, por los dos lados del tejado. */
    private void cartel(EstacionBlockEntity be, PoseStack ms, MultiBufferSource b) {
        String n = be.nombre();
        float an = letra.width(n), k = Math.min(0.045f, 5.2f / Math.max(1, an));
        for (int lado = 0; lado < 2; lado++) {
            ms.pushPose();
            ms.mulPose(Axis.YP.rotationDegrees(90 + 180 * lado));
            ms.translate(0, 3.32, 2.62);
            ms.scale(k, -k, k);
            letra.drawInBatch(n, -an / 2, -4, 0xFFFFF0C8, false, ms.last().pose(), b, Font.DisplayMode.NORMAL, 0xD0201828, LightTexture.FULL_BRIGHT);
            ms.popPose();
        }
    }

    /** En las escenas de ayuda no hay ni entidades ni tarjeta gráfica que valga: se dibuja todo aquí. */
    private static void escena(EstacionBlockEntity be, float pt, PoseStack ms, MultiBufferSource b, Vec3 o) {
        Via via = be.via();
        new MallaVia(b.getBuffer(RenderType.entityCutout(MontanaCliente.VIA)), ms.last().pose(), be.getLevel(), o, 1, true).via(via, 0, via.puntos() - 1, FeriaPartials.tinte(be.colorVia), FeriaPartials.tinte(be.colorApoyos), true);
        double s = MontanaCliente.entre(be, pt);
        for (int i = 0; i < be.vagones(); i++) {
            Via.Punto p = via.en(s - 1 - i * Tren.HUECO);
            Quaternionf q = new Quaternionf();
            VagonEntity.mirar(p, q);
            ms.pushPose();
            ms.translate(p.p().x, p.p().y, p.p().z);
            VagonRenderer.dibujar(ms, b, LightTexture.FULL_BRIGHT, q, i == 0, FeriaPartials.tinte(be.colorTren), be.tren.estado == Tren.EMBARCA ? 0 : 1);
            ms.popPose();
        }
    }}
