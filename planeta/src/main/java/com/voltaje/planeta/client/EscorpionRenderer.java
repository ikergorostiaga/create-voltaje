package com.voltaje.planeta.client;

import java.util.List;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.planeta.centro.EscorpionEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** El Escorpión de cristal, al doble del tamaño de su modelo, y el rayo que echa por el aguijón con todos sus rebotes. */
public class EscorpionRenderer extends BichoRenderer<EscorpionEntity, EscorpionModel> {

    public EscorpionRenderer(EntityRendererProvider.Context context) {
        super(context, new EscorpionModel(context.bakeLayer(EscorpionModel.CAPA)), 2.2f, "escorpion_cristal");
    }

    @Override
    protected void scale(EscorpionEntity e, PoseStack ms, float pt) {
        ms.scale(2, 2, 2);
    }

    @Override
    public boolean shouldRender(EscorpionEntity e, Frustum f, double x, double y, double z) {
        // el rayo llega mucho más lejos que él
        return e.estado() == EscorpionEntity.RAYO || super.shouldRender(e, f, x, y, z);
    }

    @Override
    public void render(EscorpionEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        super.render(e, yaw, pt, ms, buffer, luz);
        if (e.isInvisible() || e.deathTime > 0)
            return;
        float t = e.tickCount + pt;
        Vec3 yo = e.getPosition(pt), punta = e.aguijon(pt).subtract(yo);
        VertexConsumer vc = buffer.getBuffer(Luz.BRILLO);
        if (e.estado() == EscorpionEntity.RAYO) {
            float carga = Mth.clamp(e.tiempo(pt) / EscorpionEntity.CARGA, 0, 1);
            ms.pushPose();
            ms.translate(punta.x, punta.y, punta.z);
            Luz.cruz(vc, ms.last().pose(), 0.4f + 1.5f * carga + 0.15f * Mth.sin(t * 1.7f), 1, 0.35f, 0.9f, 0.8f * carga);
            Luz.cruz(vc, ms.last().pose(), 0.2f + 0.6f * carga, 1, 0.85f, 1, carga);
            ms.popPose();
        }
        List<Vec3> c = e.rayo(pt);
        Vec3 ojo = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().subtract(yo);
        for (int i = 1; i < c.size(); i++) {
            Vec3 a = c.get(i - 1).subtract(yo), b = c.get(i).subtract(yo);
            float late = 0.85f + 0.15f * Mth.sin(t * 2.4f + i);
            tramo(vc, ms.last().pose(), a, b, ojo, 0.85f * late, 0.9f, 0.12f, 0.75f, 0.45f);
            tramo(vc, ms.last().pose(), a, b, ojo, 0.38f * late, 1, 0.35f, 0.95f, 0.85f);
            tramo(vc, ms.last().pose(), a, b, ojo, 0.13f, 1, 0.92f, 1, 1);
            ms.pushPose();
            ms.translate(b.x, b.y, b.z);
            Luz.cruz(vc, ms.last().pose(), 1.1f + 0.3f * Mth.sin(t * 2.9f + i), 1, 0.45f, 0.95f, 0.9f);
            ms.popPose();
        }
    }

    /** Una tira de luz de un punto a otro, siempre de cara a quien mira. */
    static void tramo(VertexConsumer vc, Matrix4f m, Vec3 a, Vec3 b, Vec3 ojo, float ancho, float r, float g, float bl, float f) {
        Vec3 d = b.subtract(a), lado = d.cross(ojo.subtract(a.add(b).scale(0.5)));
        if (lado.lengthSqr() < 1e-6)
            return;
        lado = lado.normalize().scale(ancho);
        Vec3[] q = { a.subtract(lado), b.subtract(lado), b.add(lado), a.add(lado) };
        for (int k = 0; k < 4; k++)
            vc.addVertex(m, (float) q[k].x, (float) q[k].y, (float) q[k].z).setUv(k < 2 ? 0 : 1, 0.5f).setColor(r * f, g * f, bl * f, 1);
    }

    @Override
    protected float getFlipDegrees(EscorpionEntity e) {
        return 0;
    }

    @Override
    protected int getBlockLightLevel(EscorpionEntity e, BlockPos pos) {
        return Math.max(8, super.getBlockLightLevel(e, pos));
    }
}
