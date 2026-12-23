package com.voltaje.defensa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.defensa.vehiculo.MechaEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

/** El mecha: las piernas andan de verdad según lo que se mueve, y los brazos apuntan a donde mira el piloto. */
public class MechaRenderer extends VehiculoRenderer<MechaEntity> {

    public MechaRenderer(EntityRendererProvider.Context context) {
        super(context, 1.1f);
    }

    @Override
    public void render(MechaEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        float fase = Mth.lerp(pt, e.andadoAntes, e.andado) * 2.3f, marcha = Mth.lerp(pt, e.marchaAntes, e.marcha);
        float paso = Mth.sin(fase) * marcha, t = e.tickCount + pt;
        boolean roto = e.averiado();
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(-yaw));

        // piernas: el muslo se balancea y la rodilla se dobla al llevarla hacia delante. Averiado, se agacha
        float agacha = roto ? 20 : 0;
        double baja = 24 * (1 - Mth.cos(agacha * Mth.DEG_TO_RAD)) * 0.85 + Math.abs(paso) * 1.6;
        for (int lado = -1; lado <= 1; lado += 2) {
            float muslo = -30 * paso * lado - agacha, rodilla = 6 * marcha + 42 * marcha * Math.max(0, Mth.cos(fase) * lado) + agacha * 2;
            ms.pushPose();
            ir(ms, 6 * lado, 24 - baja, 0);
            ms.mulPose(Axis.XP.rotationDegrees(muslo));
            poner(DefensaPartials.MECHA_MUSLO, ms, buffer, luz);
            ir(ms, 0, -12, 0);
            ms.mulPose(Axis.XP.rotationDegrees(rodilla));
            // de la rodilla para abajo, parado, el pie queda plano
            poner(DefensaPartials.MECHA_PIERNA, ms, buffer, luz);
            ms.popPose();
        }

        // el cuerpo se mece un poco al andar; averiado, cae hacia delante
        ir(ms, 0, 27 - baja, 0);
        ms.mulPose(Axis.ZP.rotationDegrees(Mth.cos(fase) * marcha * 1.6f));
        ms.mulPose(Axis.XP.rotationDegrees(roto ? 14 : 0));
        poner(DefensaPartials.MECHA_CUERPO, ms, buffer, luz);

        float sube = 0, gira = 0;
        if (e.getControllingPassenger() instanceof LivingEntity p) {
            sube = p.getViewXRot(pt);
            gira = Mth.clamp(Mth.wrapDegrees(p.getViewYRot(pt) - yaw), -40, 40);
        } else
            sube = roto ? 50 : 12;
        float tiro = e.edadTiro(pt), pesada = e.edadPesada(pt);
        for (int lado = -1; lado <= 1; lado += 2) {
            ms.pushPose();
            ir(ms, 21 * lado, 13, -1);
            ms.mulPose(Axis.YP.rotationDegrees(-gira));
            ms.mulPose(Axis.XP.rotationDegrees(sube + paso * 4 * lado));
            if (lado < 0) {
                ir(ms, 0, 0, tiro < 2 ? -0.9 * (1 - tiro / 2) : 0);
                poner(DefensaPartials.MECHA_AMETRALLADORA, ms, buffer, luz);
                ms.pushPose();
                if (tiro < 8)
                    ms.mulPose(Axis.ZP.rotationDegrees(t * 47));
                poner(DefensaPartials.MECHA_CANONES, ms, buffer, luz);
                ms.popPose();
                ir(ms, 0, 0, 23.5);
                fogonazo(ms, buffer, tiro, 1.6f, 0.55f, 24);
            } else {
                ir(ms, 0, 0, pesada < 6 ? -2.4 * (1 - pesada / 6) : 0);
                poner(DefensaPartials.MECHA_COHETES, ms, buffer, luz);
                ir(ms, 0, 0, 14);
                fogonazo(ms, buffer, pesada, 5, 1.3f, 0);
            }
            ms.popPose();
        }
        ms.popPose();
        super.render(e, yaw, pt, ms, buffer, luz);
    }
}
