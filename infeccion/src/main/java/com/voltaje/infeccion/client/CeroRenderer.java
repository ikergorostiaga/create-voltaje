package com.voltaje.infeccion.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.voltaje.infeccion.bicho.PacienteCeroEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** El Paciente Cero, el tentáculo con el que tira de la gente, y la luz que le sale del pecho cuando lo tiene abierto. */
public class CeroRenderer extends BichoRenderer<PacienteCeroEntity, CeroModel> {

    public CeroRenderer(EntityRendererProvider.Context c) {
        super(c, new CeroModel(c.bakeLayer(CeroModel.CAPA)), 1.8f, 2, "paciente_cero");
    }

    @Override
    public void render(PacienteCeroEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource b, int luz) {
        super.render(e, yaw, pt, ms, b, luz);
        Vec3 aqui = e.getPosition(pt);
        double g = Math.toRadians(Mth.rotLerp(pt, e.yBodyRotO, e.yBodyRot));
        Vec3 pecho = new Vec3(-Math.sin(g) * 0.7, 3.4, Math.cos(g) * 0.7);
        LivingEntity v = e.arrastrado();
        if (v != null) {
            // el tentáculo tarda un momento en llegar
            float k = Math.min(1, e.tiempo(pt) / 8);
            Vec3 a = v.getPosition(pt).add(0, v.getBbHeight() * 0.55, 0).subtract(aqui);
            Cuerda.dibujar(ms, b, pecho, pecho.lerp(a, k), 0.17f, e.tickCount + pt, luz);
        }
        float abre = e.abierto(pt);
        if (abre > 0.02f) {
            float late = 0.75f + 0.25f * Mth.sin((e.tickCount + pt) * 0.7f);
            ms.pushPose();
            ms.translate(pecho.x, pecho.y, pecho.z);
            Luz.cruz(b.getBuffer(Luz.BRILLO), ms.last().pose(), 1.7f * abre * late, 1, 0.45f, 0.18f, 0.55f * abre);
            ms.popPose();
        }
    }

    @Override
    public boolean shouldRender(PacienteCeroEntity e, Frustum f, double x, double y, double z) {
        return e.arrastrado() != null || super.shouldRender(e, f, x, y, z);
    }

    @Override
    protected float getFlipDegrees(PacienteCeroEntity e) {
        return 0;
    }
}
