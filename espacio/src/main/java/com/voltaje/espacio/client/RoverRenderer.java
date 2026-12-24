package com.voltaje.espacio.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.espacio.rover.RoverEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

/** El rover: la carrocería inclinada según el terreno, cada rueda a la altura de su suelo, los faros y el cristal, que va lo último. */
public class RoverRenderer extends EntityRenderer<RoverEntity> {

    /** Los faros, desde el centro y en bloques. */
    private static final float FARO_X = 0.62f, FARO_Y = 0.78f, FARO_Z = 1.42f;

    public RoverRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 1.3f;
    }

    @Override
    public void render(RoverEntity r, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(-yaw));
        for (int i = 0; i < 6; i++) {
            float x = RoverEntity.RUEDAS[i][0], z = RoverEntity.RUEDAS[i][1];
            boolean izquierda = x > 0;
            ms.pushPose();
            ms.translate(x, r.altura(i, pt) + 0.41f, z);
            // el brazo va de la rueda a la carrocería
            ms.pushPose();
            if (!izquierda)
                ms.mulPose(Axis.YP.rotationDegrees(180));
            Dibujo.poner(EspacioPartials.ROVER_BRAZO, ms, buffer, luz);
            ms.popPose();
            // las de delante y las de detrás giran al revés, como en los de verdad
            ms.mulPose(Axis.YP.rotationDegrees(-r.volante(pt) * (i > 3 ? 1 : i < 2 ? -1 : 0)));
            if (!izquierda)
                ms.mulPose(Axis.YP.rotationDegrees(180));
            ms.mulPose(Axis.XP.rotationDegrees(izquierda ? r.rodado(pt) : -r.rodado(pt)));
            Dibujo.poner(EspacioPartials.ROVER_RUEDA, ms, buffer, luz);
            ms.popPose();
        }
        ms.translate(0, 0.6, 0);
        ms.mulPose(Axis.XP.rotationDegrees(r.cabeceo(pt)));
        ms.mulPose(Axis.ZP.rotationDegrees(r.ladeo(pt)));
        ms.translate(0, -0.6, 0);
        Dibujo.poner(EspacioPartials.ROVER, ms, buffer, luz, 8, -8, 8);
        // la antena busca la Tierra dando vueltas despacio
        ms.pushPose();
        ms.translate(-0.55, 2.02, -0.95);
        ms.mulPose(Axis.YP.rotationDegrees((r.tickCount + pt) * 1.2f));
        Dibujo.poner(EspacioPartials.ROVER_ANTENA, ms, buffer, luz, 8, 0, 8);
        ms.popPose();
        if (r.faros())
            faros(ms, buffer);
        Dibujo.cristal(EspacioPartials.ROVER_CRISTAL, ms, buffer, luz, 8, -8, 8);
        ms.popPose();
        super.render(r, yaw, pt, ms, buffer, luz);
    }

    /** Un resplandor en cada faro y el haz que sale de él. */
    private static void faros(PoseStack ms, MultiBufferSource buffer) {
        VertexConsumer vc = buffer.getBuffer(Luz.BRILLO);
        for (int lado = -1; lado <= 1; lado += 2) {
            ms.pushPose();
            ms.translate(FARO_X * lado, FARO_Y, FARO_Z + 0.06f);
            Luz.cruz(vc, ms.last().pose(), 0.34f, 1, 0.96f, 0.82f, 0.85f);
            Matrix4f m = ms.last().pose();
            // el haz: varios resplandores cada vez más grandes y más flojos
            for (int i = 1; i <= 9; i++) {
                float z = i * 0.55f, t = 0.24f + i * 0.13f, a = 0.17f * (1 - i / 10f);
                for (int k = 0; k < 4; k++) {
                    float u = k == 0 || k == 1 ? -1 : 1, v = k == 0 || k == 3 ? -1 : 1;
                    vc.addVertex(m, u * t, v * t - i * 0.035f, z).setUv((u + 1) / 2, (v + 1) / 2).setColor(a, a * 0.95f, a * 0.8f, 1);
                }
                for (int k = 0; k < 4; k++) {
                    float u = k == 0 || k == 1 ? -1 : 1, v = k == 0 || k == 3 ? -1 : 1;
                    vc.addVertex(m, u * t, -i * 0.035f, z + v * t).setUv((u + 1) / 2, (v + 1) / 2).setColor(a, a * 0.95f, a * 0.8f, 1);
                }
            }
            ms.popPose();
        }
    }

    @Override
    protected int getBlockLightLevel(RoverEntity r, BlockPos pos) {
        return r.faros() ? Math.max(9, super.getBlockLightLevel(r, pos)) : super.getBlockLightLevel(r, pos);
    }

    @Override
    public ResourceLocation getTextureLocation(RoverEntity r) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
