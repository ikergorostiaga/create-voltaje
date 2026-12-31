package com.voltaje.infeccion.client;

import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import com.voltaje.infeccion.InfeccionItems;
import com.voltaje.infeccion.cura.DifusorBlockEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

/** El difusor: la cabeza que da vueltas echando niebla, y su zona cuando lo miras o llevas el escáner. */
public class DifusorRenderer extends SafeBlockEntityRenderer<DifusorBlockEntity> {

    private static final DustParticleOptions NIEBLA = new DustParticleOptions(new Vector3f(0.55f, 0.92f, 1), 2.2f);

    public DifusorRenderer(BlockEntityRendererProvider.Context c) {
    }

    @Override
    protected void renderSafe(DifusorBlockEntity be, float pt, PoseStack ms, MultiBufferSource b, int luz, int tapa) {
        float f = Mth.lerp(pt, be.fuerzaAntes, be.fuerza), t = be.ticks + pt;
        int l = be.getLevel() == null ? luz : LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().above(2));
        ms.pushPose();
        ms.translate(0.5, 27.2 / 16, 0.5);
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(-Mth.lerp(pt, be.giroAntes, be.giro)));
        InfeccionPartials.poner(InfeccionPartials.CABEZAL, ms, b, l);
        if (f > 0.05f)
            Luz.cruz(b.getBuffer(Luz.BRILLO), ms.last().pose(), 0.9f, 0.3f, 0.85f, 1, f * (0.22f + 0.06f * Mth.sin(t * 0.2f)));
        ms.popPose();
        if (seVe(be))
            zona(be, ms, b, t);
        ms.popPose();
    }

    private static boolean seVe(DifusorBlockEntity be) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null)
            return false;
        BlockPos p = be.getBlockPos();
        return mc.player.isHolding(InfeccionItems.ESCANER.get()) || mc.screen instanceof AparatoScreen s && s.es(p)
                || mc.hitResult instanceof BlockHitResult h && (h.getBlockPos().equals(p) || h.getBlockPos().equals(p.above()));
    }

    /** Una pared de luz en el borde de la zona. */
    private static void zona(DifusorBlockEntity be, PoseStack ms, MultiBufferSource b, float t) {
        VertexConsumer v = b.getBuffer(Luz.ZONA);
        var m = ms.last().pose();
        float r = be.radio() + 0.5f, k = 0.30f, alto = Math.min(14, be.radio());
        int n = Math.max(24, be.radio() * 2);
        for (int i = 0; i < n; i++)
            for (int j = 0; j < 4; j++) {
                float a = (i + (j > 1 ? 1 : 0)) * Mth.TWO_PI / n, y = j == 1 || j == 2 ? alto : -alto, q = y > 0 ? 0 : 1;
                v.addVertex(m, Mth.cos(a) * r, y, Mth.sin(a) * r).setUv(a * r / 4, y / 4 - t * 0.01f).setColor(0.3f * k * q, 0.9f * k * q, k * q, 1f);
            }
    }

    @Override
    public boolean shouldRenderOffScreen(DifusorBlockEntity be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 96;
    }

    /** La niebla: sale a chorro de las cuatro bocas y flota baja por toda la zona. */
    public static void niebla(DifusorBlockEntity be) {
        Level l = be.getLevel();
        Minecraft mc = Minecraft.getInstance();
        if (l == null || mc.player == null || mc.player.blockPosition().distSqr(be.getBlockPos()) > 80 * 80)
            return;
        RandomSource r = l.random;
        double cx = be.getBlockPos().getX() + 0.5, cy = be.getBlockPos().getY() + 27.2 / 16 + 0.17, cz = be.getBlockPos().getZ() + 0.5;
        int boca = be.ticks % 4;
        double a = Math.toRadians(be.giro + boca * 90), fuerza = 0.18 + be.radio() * 0.012;
        l.addParticle(ParticleTypes.CLOUD, cx + Math.cos(a) * 0.55, cy, cz + Math.sin(a) * 0.55, Math.cos(a) * fuerza, 0.02, Math.sin(a) * fuerza);
        l.addParticle(NIEBLA, cx + Math.cos(a) * 0.7, cy, cz + Math.sin(a) * 0.7, 0, 0, 0);
        for (int i = 0; i < Math.min(5, 1 + be.radio() / 8); i++) {
            double g = r.nextDouble() * Math.PI * 2, d = be.radio() * Math.sqrt(r.nextDouble()), x = cx + Math.cos(g) * d, z = cz + Math.sin(g) * d;
            // pegada al suelo de ese sitio, si está a mano
            int y = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(x), Mth.floor(z));
            double alto = Math.abs(y - be.getBlockPos().getY()) < 14 ? y + 0.2 : cy - 1.5;
            l.addParticle(NIEBLA, x, alto + r.nextDouble() * 1.6, z, 0, 0.02, 0);
        }
    }
}
