package com.voltaje.defensa.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.defensa.senuelo.SenueloBlockEntity;
import com.voltaje.generador.BloqueConBE;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** El holograma del señuelo: una persona de luz que gira despacio, con líneas que suben y algún parpadeo. */
public class SenueloRenderer implements BlockEntityRenderer<SenueloBlockEntity> {

    /** Cabeza, cuerpo, brazos y piernas, en píxeles: x0, y0, z0, x1, y1, z1 (con el origen entre los pies). */
    private static final double[][] CUERPO = { { -4, 24, -4, 4, 32, 4 }, { -4, 12, -2, 4, 24, 2 }, { -8, 12, -2, -4.2, 24, 2 },
            { 4.2, 12, -2, 8, 24, 2 }, { -4, 0, -2, -0.1, 11.9, 2 }, { 0.1, 0, -2, 4, 11.9, 2 } };

    public SenueloRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(SenueloBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        if (be.getLevel() == null || !be.getBlockState().hasProperty(BloqueConBE.ACTIVA) || !be.getBlockState().getValue(BloqueConBE.ACTIVA))
            return;
        float t = be.getLevel().getGameTime() % 72000 + pt;
        float desde = be.getLevel().getGameTime() - be.getGolpe() + pt;
        boolean golpeado = desde >= 0 && desde < 6;
        // un parpadeo de vez en cuando, y muy fuerte cuando le pegan
        float al = 0.3f + 0.04f * Mth.sin(t * 0.4f);
        if (golpeado ? (int) desde % 2 == 0 : Mth.sin(t * 0.113f) * Mth.sin(t * 0.071f) > 0.93f)
            al *= 0.35f;
        float r = golpeado ? 1f : 0.25f, g = golpeado ? 0.35f : 0.85f, b = golpeado ? 0.3f : 1f;

        VertexConsumer vc = buffer.getBuffer(RenderType.lightning());
        ms.pushPose();
        ms.translate(0.5, 0.52, 0.5);
        Matrix4f m = ms.last().pose();
        // el cono de luz del proyector
        for (int i = 0; i < 4; i++) {
            double a = Math.PI / 4 + i * Math.PI / 2;
            Dibujo.rayo(vc, m, new Vec3(Math.cos(a) * 0.12, -0.08, Math.sin(a) * 0.12), new Vec3(Math.cos(a) * 0.45, 0.25, Math.sin(a) * 0.45),
                    0.012f, r, g, b, 0.35f);
        }
        ms.translate(0, 0.08, 0);
        ms.mulPose(Axis.YP.rotationDegrees(t * 1.2f % 360));
        m = ms.last().pose();
        for (double[] c : CUERPO)
            Dibujo.caja(vc, m, c[0] / 17, c[1] / 17, c[2] / 17, c[3] / 17, c[4] / 17, c[5] / 17, r, g, b, al);
        // líneas que lo recorren de abajo arriba
        for (int i = 0; i < 3; i++) {
            double y = ((t * 0.02 + i / 3.0) % 1) * 1.9;
            double w = y < 0.7 ? 0.26 : y < 1.41 ? 0.49 : 0.26;
            Dibujo.caja(vc, m, -w, y, -0.15 - (y > 1.41 ? 0.1 : 0), w, y + 0.02, 0.15 + (y > 1.41 ? 0.1 : 0), 0.7f, 1f, 1f, 0.35f);
        }
        ms.popPose();
    }

    @Override
    public int getViewDistance() {
        return 96;
    }

    @Override
    public AABB getRenderBoundingBox(SenueloBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(0.5).expandTowards(0, 2, 0);
    }
}
