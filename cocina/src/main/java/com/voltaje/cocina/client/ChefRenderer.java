package com.voltaje.cocina.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import com.voltaje.cocina.AparatoBlock;
import com.voltaje.cocina.carta.Plato;
import com.voltaje.cocina.robot.ChefBlockEntity;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** El robot cocinero: la cabeza con su gorro, y dos brazos que primero cortan y luego remueven. */
public class ChefRenderer extends SafeBlockEntityRenderer<ChefBlockEntity> {

    /** Lo que mide cada tramo del brazo. */
    private static final double L1 = 0.55, L2 = 0.55;

    public ChefRenderer(BlockEntityRendererProvider.Context c) {
    }

    @Override
    protected void renderSafe(ChefBlockEntity be, float pt, PoseStack ms, MultiBufferSource b, int luz, int tapa) {
        if (be.getLevel() == null)
            return;
        int l = be.isVirtual() ? LightTexture.FULL_BRIGHT : LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().above());
        float t = be.ticks + pt, f = Mth.lerp(pt, be.fuerzaAntes, be.fuerza);
        Plato p = be.plato();
        float avance = p == null ? 0 : (be.avance + pt) / be.total;
        ms.pushPose();
        ms.translate(0.5, 0, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(-be.getBlockState().getValue(AparatoBlock.FRENTE).toYRot()));
        // la cabeza, que sigue lo que hacen las manos
        ms.pushPose();
        ms.translate(0, 1.98 + 0.012 * Mth.sin(t * 0.12f), -0.3);
        ms.mulPose(Axis.YP.rotationDegrees(Mth.lerp(f, 24 * Mth.sin(t * 0.035f), 14 * Mth.sin(t * 0.21f))));
        ms.mulPose(Axis.XP.rotationDegrees(6 + 16 * f));
        CocinaPartials.poner(CocinaPartials.CABEZA, ms, b, l);
        ms.popPose();
        // lo que está haciendo
        if (p != null) {
            ms.pushPose();
            ms.translate(0, 1.03, 0.14);
            if (avance < 0.45f) {
                for (int i = 0; i < p.lleva.size(); i++) {
                    ms.pushPose();
                    ms.translate(-0.24 + i * 0.12, 0.015 + i * 0.012, 0.03 * Mth.sin(i * 2));
                    CocinaPartials.tumbado(p.lleva.get(i).muestra(), ms, b, l, 0.32f, i * 50);
                    ms.popPose();
                }
            } else {
                float k = 0.5f + 0.25f * Math.min(1, (avance - 0.45f) * 4);
                ms.scale(k, k, k);
                CocinaPartials.poner(CocinaPartials.COMIDA.get(p), ms, b, l);
            }
            ms.popPose();
        } else if (!be.listo().isEmpty()) {
            ms.pushPose();
            ms.translate(0, 1.03, 0.14);
            CocinaPartials.plato(be.listo(), ms, b, l, 0.62f);
            ms.popPose();
        }
        boolean corta = avance < 0.45f;
        for (int lado = -1; lado <= 1; lado += 2) {
            Vec3 h = new Vec3(lado * 0.36, 1.62, -0.28), descansa = new Vec3(lado * 0.42, 1.3, 0.2), trabaja;
            float q = t * 0.6f + lado;
            if (corta)
                trabaja = lado > 0 ? new Vec3(0.05 + 0.18 * Mth.sin(t * 0.1f), 1.24 + 0.13 * Math.abs(Mth.sin(t * 0.7f)), 0.16) : new Vec3(-0.2 + 0.1 * Mth.sin(t * 0.1f), 1.26, 0.14);
            else
                trabaja = new Vec3(lado * 0.1 + 0.13 * Mth.cos(q * 0.55f), 1.3 + 0.03 * Mth.sin(q), 0.14 + 0.13 * Mth.sin(q * 0.55f));
            brazo(ms, b, l, h, descansa.lerp(trabaja, f), lado, lado > 0 ? CocinaPartials.CUCHILLO : CocinaPartials.ESPATULA);
        }
        if (p != null && !be.isVirtual() && Avisos.cerca(be.getBlockPos(), 14))
            Avisos.progreso(ms, b, 2.75f, avance, 0xFF7AD8FF);
        ms.popPose();
    }

    /** Un brazo de dos tramos desde el hombro hasta ese punto, con el codo hacia fuera y el utensilio colgando. */
    private static void brazo(PoseStack ms, MultiBufferSource b, int luz, Vec3 h, Vec3 a, int lado, PartialModel util) {
        double dx = a.x - h.x, dy = a.y - h.y, dz = a.z - h.z, plano = Math.hypot(dx, dz), lejos = Math.clamp(Math.sqrt(plano * plano + dy * dy), 0.25, L1 + L2 - 0.02);
        double sube = Math.atan2(dy, plano), codo = Math.acos(Mth.clamp((L1 * L1 + lejos * lejos - L2 * L2) / (2 * L1 * lejos), -1, 1)), dentro = Math.acos(Mth.clamp((L1 * L1 + L2 * L2 - lejos * lejos) / (2 * L1 * L2), -1, 1));
        ms.pushPose();
        ms.translate(h.x, h.y, h.z);
        CocinaPartials.poner(CocinaPartials.HOMBRO, ms, b, luz);
        ms.mulPose(Axis.YP.rotation((float) Math.atan2(dx, dz)));
        // los tramos van dibujados con el centro en el origen, a lo largo de z
        ms.mulPose(Axis.XP.rotation((float) -(sube + codo)));
        ms.translate(0, 0, L1 / 2);
        CocinaPartials.poner(CocinaPartials.BRAZO, ms, b, luz);
        ms.translate(0, 0, L1 / 2);
        ms.mulPose(Axis.XP.rotation((float) (Math.PI - dentro)));
        ms.translate(0, 0, L2 / 2);
        CocinaPartials.poner(CocinaPartials.ANTEBRAZO, ms, b, luz);
        ms.popPose();
        ms.pushPose();
        ms.translate(a.x, a.y, a.z);
        CocinaPartials.poner(util, ms, b, luz);
        ms.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(ChefBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(0.8, 0, 0.8).expandTowards(0, 2.2, 0);
    }
}
