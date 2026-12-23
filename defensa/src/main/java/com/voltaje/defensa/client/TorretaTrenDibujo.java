package com.voltaje.defensa.client;

import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.ContraptionMatrices;
import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;
import com.voltaje.defensa.tren.TorretaTrenMovimiento;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;

/** La cabeza de la torreta mientras va montada en un tren. */
public final class TorretaTrenDibujo {

    private static final float EJE = 13 / 16f;

    private TorretaTrenDibujo() {
    }

    public static void dibujar(MovementContext c, VirtualRenderWorld mundo, ContraptionMatrices matrices, MultiBufferSource buffer) {
        TorretaTrenMovimiento.Mira m = TorretaTrenMovimiento.mira(c);
        float pt = AnimationTickHolder.getPartialTicks(), giro = Mth.lerp(pt, m.giroAntes, m.giro), incl = Mth.lerp(pt, m.inclAntes, m.incl);
        int luz = LevelRenderer.getLightColor(mundo, c.localPos);
        pieza(DefensaPartials.HORQUILLA, c, matrices, buffer, luz, giro, 0, 0);
        pieza(DefensaPartials.TREN_CABEZA, c, matrices, buffer, luz, giro, incl, 0);
        pieza(DefensaPartials.AMETRALLADORA_CANONES, c, matrices, buffer, luz, giro, incl, m.objetivo == null ? 0 : (m.reloj + pt) * 0.7f);
    }

    private static void pieza(PartialModel modelo, MovementContext c, ContraptionMatrices matrices, MultiBufferSource buffer, int luz, float giro, float incl, float vuelta) {
        SuperByteBuffer b = CachedBuffers.partial(modelo, c.state);
        b.transform(matrices.getModel());
        b.rotateCentered(giro, Direction.UP);
        b.translate(0.5f, EJE, 0.5f);
        b.rotate(incl, Direction.EAST);
        b.rotate(vuelta, Direction.SOUTH);
        b.translate(-0.5f, -EJE, -0.5f);
        b.light(luz).useLevelLight(c.world, matrices.getWorld()).renderInto(matrices.getViewProjection(), buffer.getBuffer(RenderType.cutoutMipped()));
    }
}
