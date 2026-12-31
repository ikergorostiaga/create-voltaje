package com.voltaje.feria.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import com.voltaje.feria.AparatoBlock;
import com.voltaje.feria.carrera.TallerBlockEntity;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** El taller: dos brazos robot que descansan plegados y, al instalar una mejora, trabajan alrededor del vehículo echando chispas. */
public class TallerRenderer extends SafeBlockEntityRenderer<TallerBlockEntity> {

    /** Lo que mide cada tramo del brazo, y dónde está el hombro. */
    private static final double L1 = 1.75, L2 = 1.75, HOMBRO = 1.22;

    public TallerRenderer(BlockEntityRendererProvider.Context c) {
    }

    @Override
    public boolean shouldRenderOffScreen(TallerBlockEntity be) {
        return true;
    }

    @Override
    protected void renderSafe(TallerBlockEntity be, float pt, PoseStack ms, MultiBufferSource b, int luz, int tapa) {
        if (be.getLevel() == null)
            return;
        int l = be.isVirtual() ? LightTexture.FULL_BRIGHT : LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().above());
        float giro = be.getBlockState().getValue(AparatoBlock.FRENTE).toYRot(), t = be.ticks + pt;
        boolean va = be.pone() >= 0;
        // entra y sale despacio
        float f = va ? Mth.clamp((be.avance + pt) / 12f, 0, 1) * Mth.clamp((TallerBlockEntity.TARDA - be.avance - pt) / 10f, 0, 1) : 0;
        f = f * f * (3 - 2 * f);
        Vec3 coche = new Vec3(0, 0.4, 3.2);
        Entity e = be.vehiculo();
        if (e != null) {
            Vec3 d = e.getPosition(pt).subtract(Vec3.atBottomCenterOf(be.getBlockPos())).yRot((float) Math.toRadians(giro));
            coche = d.add(0, e.getBbHeight() * 0.5, 0);
        }
        ms.pushPose();
        ms.translate(0.5, 0, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(-giro));
        for (int lado = -1; lado <= 1; lado += 2) {
            Vec3 h = new Vec3(lado * 0.3, HOMBRO, 0);
            Vec3 descansa = new Vec3(lado * 0.55, 1.35, 1.25);
            float k = t * 0.16f + lado * 1.7f;
            Vec3 trabaja = coche.add(lado * (0.75 + 0.25 * Mth.sin(k * 0.7f)), 0.22 + 0.18 * Math.abs(Mth.sin(k * 1.9f)), -0.35 + 0.8 * Mth.sin(k));
            brazo(ms, b, l, h, descansa.lerp(trabaja, f), t * (va ? 32 : 0), f);
        }
        ms.popPose();
    }

    /** Un brazo de dos tramos desde el hombro hasta ese punto. */
    private static void brazo(PoseStack ms, MultiBufferSource b, int luz, Vec3 h, Vec3 a, float gira, float f) {
        double dx = a.x - h.x, dy = a.y - h.y, dz = a.z - h.z, plano = Math.hypot(dx, dz), lejos = Math.min(L1 + L2 - 0.02, Math.max(0.5, Math.sqrt(plano * plano + dy * dy)));
        double sube = Math.atan2(dy, plano), codo = Math.acos(Mth.clamp((L1 * L1 + lejos * lejos - L2 * L2) / (2 * L1 * lejos), -1, 1)), dentro = Math.acos(Mth.clamp((L1 * L1 + L2 * L2 - lejos * lejos) / (2 * L1 * L2), -1, 1));
        ms.pushPose();
        ms.translate(h.x, h.y, h.z);
        ms.mulPose(Axis.YP.rotation((float) Math.atan2(dx, dz)));
        FeriaPartials.poner(FeriaPartials.TALLER_HOMBRO, ms, b, luz);
        // los tramos van dibujados con el centro en el origen, a lo largo de z
        ms.mulPose(Axis.XP.rotation((float) -(sube + codo)));
        ms.translate(0, 0, L1 / 2);
        FeriaPartials.poner(FeriaPartials.TALLER_BRAZO, ms, b, luz);
        ms.translate(0, 0, L1 / 2);
        ms.mulPose(Axis.XP.rotation((float) (Math.PI - dentro)));
        ms.translate(0, 0, L2 / 2);
        FeriaPartials.poner(FeriaPartials.TALLER_ANTEBRAZO, ms, b, luz);
        ms.translate(0, 0, L2 / 2);
        ms.mulPose(Axis.ZP.rotationDegrees(gira));
        FeriaPartials.poner(FeriaPartials.TALLER_PINZA, ms, b, luz);
        if (f > 0.9f) {
            ms.translate(0, 0, 0.32);
            Luz.cruz(b.getBuffer(Luz.BRILLO), ms.last().pose(), 0.28f + 0.14f * Mth.sin(gira * 0.7f), 0.5f, 0.8f, 1, 0.9f);
        }
        ms.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(TallerBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(6, 3, 6);
    }
}
