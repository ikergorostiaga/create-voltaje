package com.voltaje.defensa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.voltaje.defensa.cuartel.SoldadoEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;

/** El soldado robot, con su fusil. */
public class SoldadoRenderer extends PiezasRenderer<SoldadoEntity> {

    public SoldadoRenderer(EntityRendererProvider.Context context) {
        super(context, new Piezas(DefensaPartials.SOLDADO_CUERPO, DefensaPartials.SOLDADO_CABEZA, DefensaPartials.SOLDADO_PIERNA, DefensaPartials.SOLDADO_BRAZOS),
                (e, pt) -> Mth.lerp(pt, e.alzaAntes, e.alza));
    }

    @Override
    protected void arma(SoldadoEntity e, float pt, PoseStack ms, MultiBufferSource buffer) {
        VehiculoRenderer.ir(ms, -3, -2.5, 19);
        VehiculoRenderer.fogonazo(ms, buffer, e.edadTiro(pt), 2, 0.4f, 10);
    }
}
