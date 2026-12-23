package com.voltaje.defensa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.defensa.nucleo.MedicoEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** El Médico, con el rayo verde que lo une a quien está curando. */
public class MedicoRenderer extends PiezasRenderer<MedicoEntity> {

    public MedicoRenderer(EntityRendererProvider.Context context) {
        super(context, new Piezas(DefensaPartials.MEDICO_CUERPO, DefensaPartials.MEDICO_CABEZA, DefensaPartials.MEDICO_PIERNA, DefensaPartials.MEDICO_BRAZOS),
                (e, pt) -> Mth.lerp(pt, e.alzaAntes, e.alza));
    }

    @Override
    public void render(MedicoEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        super.render(e, yaw, pt, ms, buffer, luz);
        LivingEntity p = e.getPaciente();
        if (p == null)
            return;
        float t = e.tickCount + pt, y = Mth.rotLerp(pt, e.yBodyRotO, e.yBodyRot) * Mth.DEG_TO_RAD;
        Vec3 a = new Vec3(-Mth.sin(y) * 1.05 - Mth.cos(y) * 0.12, 1.25, Mth.cos(y) * 1.05 - Mth.sin(y) * 0.12);
        Vec3 b = p.getPosition(pt).add(0, p.getBbHeight() * 0.55, 0).subtract(e.getPosition(pt)), d = b.subtract(a), antes = a;
        Vec3 lado = d.cross(new Vec3(0, 1, 0)).normalize();
        VertexConsumer vc = buffer.getBuffer(RenderType.lightning());
        for (int i = 1; i <= 14; i++) {
            float f = i / 14f, o = Mth.sin(f * Mth.PI);
            Vec3 q = a.add(d.scale(f)).add(lado.scale(Mth.sin(f * 9 - t * 0.5f) * 0.18 * o)).add(0, Mth.cos(f * 9 - t * 0.5f) * 0.18 * o + 0.3 * o, 0);
            Dibujo.rayo(vc, ms.last().pose(), antes, q, 0.07f, 0.15f, 0.9f, 0.3f, 0.3f);
            Dibujo.rayo(vc, ms.last().pose(), antes, q, 0.025f, 0.7f, 1f, 0.75f, 0.9f);
            antes = q;
        }
    }

    @Override
    public boolean shouldRender(MedicoEntity e, net.minecraft.client.renderer.culling.Frustum f, double x, double y, double z) {
        return super.shouldRender(e, f, x, y, z) || e.getPaciente() != null && f.isVisible(new AABB(e.position(), e.getPaciente().position()).inflate(1));
    }
}
