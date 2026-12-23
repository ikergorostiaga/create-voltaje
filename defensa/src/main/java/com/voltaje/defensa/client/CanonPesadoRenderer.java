package com.voltaje.defensa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.defensa.canon.CanonPesadoBlockEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** El cañón pesado: el cuerpo gira despacio y sube, y al disparar el tubo se mete hacia dentro y vuelve a salir. */
public class CanonPesadoRenderer implements BlockEntityRenderer<CanonPesadoBlockEntity> {

    /** Los modelos están hechos a tamaño de un bloque; así se ven de tres. */
    private static final float ESCALA = 1.9f;

    public CanonPesadoRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(CanonPesadoBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        float giro = Mth.lerp(pt, be.giroAntes, be.giro), incl = Mth.lerp(pt, be.inclinacionAntes, be.inclinacion);
        float edad = be.getLevel() == null ? 1000 : be.getLevel().getGameTime() - be.getUltimoDisparo() + pt;
        if (edad < 0)
            edad = 1000;
        // la luz de arriba: el bloque de dentro está tapado por el propio cañón
        float eje = (float) be.alturaPivote();

        ms.pushPose();
        ms.translate(0.5, 0, 0.5);
        ms.mulPose(Axis.YP.rotation(giro));
        ms.pushPose();
        ms.scale(ESCALA, ESCALA, ESCALA);
        ms.translate(-0.5, 0, -0.5);
        Dibujo.modelo(DefensaPartials.CANON_HORQUILLA, ms, buffer, light);
        ms.popPose();

        ms.translate(0, eje, 0);
        ms.mulPose(Axis.XP.rotation(incl));
        ms.scale(ESCALA, ESCALA, ESCALA);
        ms.translate(-0.5, -0.5, -0.5);
        Dibujo.modelo(DefensaPartials.CANON_CUERPO, ms, buffer, light);
        // entra de golpe y sale despacio
        float mete = edad < 2 ? edad / 2 : edad < 26 ? 1 - (edad - 2) / 24 : 0;
        ms.translate(0, 0, 0.32f * mete);
        Dibujo.modelo(DefensaPartials.CANON_TUBO, ms, buffer, light);
        if (edad < 4) {
            float a = 1 - edad / 4;
            VertexConsumer vc = buffer.getBuffer(RenderType.lightning());
            Vec3 p = new Vec3(0.5, 0.5, -0.85);
            Dibujo.rayo(vc, ms.last().pose(), p, p.add(0, 0, -0.8), 0.2f, 1f, 0.5f, 0.1f, 0.6f * a);
            Dibujo.rayo(vc, ms.last().pose(), p, p.add(0, 0, -0.5), 0.12f, 1f, 0.9f, 0.55f, 0.9f * a);
        }
        ms.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(CanonPesadoBlockEntity be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 128;
    }

    @Override
    public AABB getRenderBoundingBox(CanonPesadoBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(4);
    }
}
