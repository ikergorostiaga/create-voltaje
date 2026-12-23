package com.voltaje.defensa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.defensa.torreta.TripuladaBlockEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** La torreta tripulada: el asiento gira con el que está sentado y los dos cañones suben y bajan con su mirada. */
public class TripuladaRenderer implements BlockEntityRenderer<TripuladaBlockEntity> {

    /** Lo que se separan los cañones del centro, en bloques. */
    private static final double LADO = 9 / 16.0;
    private static final double LARGO = 1.1;

    public TripuladaRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(TripuladaBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        float giro = Mth.lerp(pt, be.giroAntes, be.giro), incl = Mth.lerp(pt, be.inclinacionAntes, be.inclinacion);
        Player p = be.getTirador();
        if (p != null) {
            // justo a donde mira, sin el retraso de un tick
            giro = (180 - p.getViewYRot(pt)) * Mth.DEG_TO_RAD;
            incl = -p.getViewXRot(pt) * Mth.DEG_TO_RAD;
        }
        float edad = be.getLevel() == null ? 1000 : be.getLevel().getGameTime() - be.getUltimoDisparo() + pt;
        if (edad < 0)
            edad = 1000;
        float eje = (float) be.alturaPivote();

        ms.pushPose();
        ms.translate(0.5, 0, 0.5);
        ms.mulPose(Axis.YP.rotation(giro));
        ms.translate(-0.5, 0, -0.5);
        Dibujo.modelo(DefensaPartials.TRIPULADA_ASIENTO, ms, buffer, light);
        ms.translate(0.5, eje, 0.5);
        ms.mulPose(Axis.XP.rotation(incl));
        for (int i = 0; i < 2; i++) {
            boolean este = be.getCanon() == i;
            double x = i == 0 ? -LADO : LADO;
            ms.pushPose();
            ms.translate(x - 0.5, -eje, -0.5 + (este && edad < 3 ? 0.09 * (1 - edad / 3) : 0));
            Dibujo.modelo(DefensaPartials.TRIPULADA_CANONES, ms, buffer, light);
            if (este && edad < 2) {
                float a = 1 - edad / 2;
                Vec3 q = new Vec3(0.5, eje, 0.5 - LARGO);
                VertexConsumer vc = buffer.getBuffer(RenderType.lightning());
                Dibujo.rayo(vc, ms.last().pose(), q, q.add(0, 0, -0.35), 0.08f, 1f, 0.55f, 0.1f, 0.7f * a);
                Dibujo.rayo(vc, ms.last().pose(), q, q.add(0, 0, -0.2), 0.045f, 1f, 0.95f, 0.6f, 0.9f * a);
            }
            ms.popPose();
        }
        ms.popPose();

        Vec3 fin = be.puntoObjetivo(pt);
        if (fin == null || edad > 2)
            return;
        // la trazadora sale del cañón que ha disparado
        Vec3 lado = new Vec3(Math.cos(giro), 0, -Math.sin(giro)).scale(be.getCanon() == 0 ? -LADO : LADO);
        Vec3 dir = new Vec3(-Math.sin(giro) * Math.cos(incl), Math.sin(incl), -Math.cos(giro) * Math.cos(incl));
        Vec3 a = new Vec3(0.5, eje, 0.5).add(lado).add(dir.scale(LARGO));
        Vec3 d = fin.subtract(Vec3.atLowerCornerOf(be.getBlockPos())).subtract(a);
        Dibujo.rayo(buffer.getBuffer(RenderType.lightning()), ms.last().pose(), a.add(d.scale(edad * 0.35)),
                a.add(d.scale(Math.min(1, edad * 0.35 + 0.3))), 0.02f, 1f, 0.85f, 0.35f, 0.9f);
    }

    @Override
    public boolean shouldRenderOffScreen(TripuladaBlockEntity be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 96;
    }

    @Override
    public AABB getRenderBoundingBox(TripuladaBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(be.getAlcance() + 2);
    }
}
