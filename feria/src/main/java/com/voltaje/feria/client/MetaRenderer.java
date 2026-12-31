package com.voltaje.feria.client;

import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import com.voltaje.feria.AparatoBlock;
import com.voltaje.feria.carrera.MetaBlockEntity;
import com.voltaje.feria.carrera.MetaBlockEntity.Estado;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/** El arco de meta: los pilares de celosía, la viga por encima de la pista, las cinco luces de salida y la pantalla que cuenta la carrera. */
public class MetaRenderer extends SafeBlockEntityRenderer<MetaBlockEntity> {

    private static final float ALTO = 5.5f;

    public MetaRenderer(BlockEntityRendererProvider.Context c) {
    }

    @Override
    public boolean shouldRenderOffScreen(MetaBlockEntity be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 192;
    }

    @Override
    protected void renderSafe(MetaBlockEntity be, float pt, PoseStack ms, MultiBufferSource b, int luz, int tapa) {
        if (be.getLevel() == null)
            return;
        int l = be.isVirtual() ? LightTexture.FULL_BRIGHT : LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().above(3));
        int n = be.ancho + 1;
        float fuerza = be.isVirtual() ? 1 : Mth.lerp(pt, be.fuerzaAntes, be.fuerza);
        ms.pushPose();
        ms.translate(0.5, 0, 0.5);
        // desde aquí, +z cruza la pista
        ms.mulPose(Axis.YP.rotationDegrees(-be.getBlockState().getValue(AparatoBlock.FRENTE).toYRot()));
        for (int lado = 0; lado < 2; lado++) {
            ms.pushPose();
            ms.translate(0, 0, lado * n);
            if (lado == 1)
                ms.mulPose(Axis.YP.rotationDegrees(180));
            for (int y = 0; y < 3; y++) {
                ms.pushPose();
                ms.translate(0, y * 2, 0);
                FeriaPartials.poner(FeriaPartials.META_PILAR, ms, b, l);
                ms.popPose();
            }
            ms.popPose();
        }
        for (int i = 0; i <= n; i++) {
            ms.pushPose();
            ms.translate(0, ALTO, i);
            FeriaPartials.poner(FeriaPartials.META_VIGA, ms, b, l);
            ms.popPose();
        }
        for (int cara = 0; cara < 2; cara++) {
            ms.pushPose();
            ms.translate(0, 0, n / 2.0);
            ms.mulPose(Axis.YP.rotationDegrees(90 + 180 * cara));
            pantalla(be, ms, b, l, n, fuerza, pt);
            luces(be, ms, b, l);
            ms.popPose();
        }
        ms.popPose();
    }

    /** Mirando la pantalla de frente: +x a la derecha y +z hacia quien mira. */
    private static void pantalla(MetaBlockEntity be, PoseStack ms, MultiBufferSource b, int luz, int n, float fuerza, float pt) {
        int trozos = Math.min(n - 1, 8);
        for (int i = 0; i < trozos; i++) {
            ms.pushPose();
            ms.translate(i - (trozos - 1) / 2.0, ALTO, 0.86);
            FeriaPartials.poner(FeriaPartials.META_PANTALLA, ms, b, luz);
            ms.popPose();
        }
        if (fuerza < 0.05f)
            return;
        float an = trozos - 0.5f, z = 0.86f + 0.145f;
        List<String> t = be.tabla();
        Estado e = be.fase();
        String arriba, abajo;
        int color = 0xFFFFE8A0;
        long rato = be.ticks / 60;
        if (e == Estado.PARRILLA) {
            arriba = be.luces() == 0 ? "A LA PARRILLA" : "PREPARADOS";
            abajo = be.nombre();
            color = 0xFFFF6A5A;
        } else if ((e == Estado.CARRERA || e == Estado.FIN) && !t.isEmpty()) {
            int k = (int) (rato % Math.min(3, t.size()));
            arriba = k + 1 + "  " + t.get(k);
            abajo = e == Estado.FIN ? "RESULTADO" : "EN CARRERA";
            color = k == 0 ? 0xFFFFD24A : k == 1 ? 0xFFD8E0E8 : 0xFFE8A060;
        } else if (e == Estado.ESPERA || e == Estado.GRABANDO) {
            arriba = e == Estado.ESPERA ? "CRUZA LA META" : "GRABANDO";
            abajo = "Da una vuelta entera";
            color = 0xFF6CE0FF;
        } else {
            arriba = be.nombre();
            abajo = be.marcas().isEmpty() ? be.hayCircuito() ? "Sin récord" : "Graba un circuito" : "Récord " + MetaBlockEntity.tiempo(be.marcas().get(0).ticks()) + "  " + be.marcas().get(0).nombre();
        }
        ms.pushPose();
        ms.translate(0, ALTO + 0.66, z);
        Letrero.poner(ms, b, arriba, 0.062f, an, color);
        ms.translate(0, -0.42, 0);
        Letrero.poner(ms, b, abajo, 0.034f, an, 0xFFB8C8D8);
        ms.popPose();
    }

    private static void luces(MetaBlockEntity be, PoseStack ms, MultiBufferSource b, int luz) {
        var vc = b.getBuffer(Luz.BRILLO);
        boolean verde = be.fase() == Estado.CARRERA;
        for (int i = 0; i < 5; i++) {
            ms.pushPose();
            ms.translate((i - 2) * 0.62, ALTO - 0.62, 0.5);
            boolean si = be.fase() == Estado.PARRILLA && i < be.luces();
            FeriaPartials.poner(si ? FeriaPartials.META_FOCO_SI : FeriaPartials.META_FOCO, ms, b, si ? LightTexture.FULL_BRIGHT : luz);
            if (si || verde) {
                ms.translate(0, 0.28, 0.24);
                Luz.cruz(vc = b.getBuffer(Luz.BRILLO), ms.last().pose(), si ? 0.62f : 0.3f, si ? 1 : 0.2f, si ? 0.12f : 0.9f, si ? 0.08f : 0.3f, si ? 1 : 0.6f);
            }
            ms.popPose();
        }
    }

    @Override
    public AABB getRenderBoundingBox(MetaBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(18, 0, 18).expandTowards(0, 8, 0);
    }
}
