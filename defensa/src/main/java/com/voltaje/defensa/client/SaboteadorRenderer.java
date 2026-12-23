package com.voltaje.defensa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.voltaje.defensa.nucleo.SaboteadorEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/** El Saboteador: su antena echa chispas mientras apaga una torreta. */
public class SaboteadorRenderer extends PiezasRenderer<SaboteadorEntity> {

    public SaboteadorRenderer(EntityRendererProvider.Context context) {
        super(context, new Piezas(DefensaPartials.SABOTEADOR_CUERPO, DefensaPartials.SABOTEADOR_CABEZA, DefensaPartials.SABOTEADOR_PIERNA, DefensaPartials.SABOTEADOR_BRAZOS),
                (e, pt) -> Mth.lerp(pt, e.alzaAntes, e.alza));
    }

    @Override
    protected void arma(SaboteadorEntity e, float pt, PoseStack ms, MultiBufferSource buffer) {
        if (e.getTrabaja() <= 0)
            return;
        // del aparato salen rayos hacia delante
        VehiculoRenderer.ir(ms, 0, -2, 16);
        RandomSource azar = RandomSource.create((e.tickCount / 2) * 911L + e.getId());
        for (int i = 0; i < 3; i++) {
            Vec3 a = Vec3.ZERO;
            for (int k = 1; k <= 5; k++) {
                Vec3 b = new Vec3((azar.nextDouble() - 0.5) * 0.5, (azar.nextDouble() - 0.5) * 0.5, k * 0.3);
                Dibujo.rayo(buffer.getBuffer(RenderType.lightning()), ms.last().pose(), a, b, 0.018f, 1f, 0.55f, 0.95f, 0.9f);
                a = b;
            }
        }
        Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), 0.35f, 1f, 0.3f, 0.9f, 1f);
    }
}
