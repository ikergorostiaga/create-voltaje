package com.voltaje.enjambre.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import com.voltaje.enjambre.base.Edificio;
import com.voltaje.enjambre.base.EdificioBlockEntity;
import com.voltaje.enjambre.base.ExtractorBlockEntity;
import com.voltaje.enjambre.base.FabricaBlockEntity;
import com.voltaje.enjambre.base.ManantialBlockEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Los edificios del nido en el mundo: el cuerpo de {@link Obras}, lo que llevan dentro y su vena por el manto. */
public class EdificioRenderer extends SafeBlockEntityRenderer<EdificioBlockEntity> {

    private static final Obras.Obra O = new Obras.Obra();

    public EdificioRenderer(BlockEntityRendererProvider.Context c) {
    }

    /** Una obra limpia, para volver a empezar. */
    static Obras.Obra obra(float t, float k, int color) {
        O.tiempo = t;
        O.k = k;
        O.trabaja = O.avance = 0;
        O.lleno = 0.7f;
        O.color = color;
        O.tinta = 0xE2DED6;
        O.semilla = O.paso = O.cuantas = 0;
        O.arde = false;
        return O;
    }

    /** El cuerpo de un edificio, con el origen en el suelo y en el centro. */
    static void cuerpo(Edificio que, VertexConsumer vc, PoseStack ms, int luz, Obras.Obra o) {
        Anatomia.cielo(null);
        switch (que) {
            case EXTRACTOR -> Obras.extractor(vc, ms, luz, o);
            case MANANTIAL -> Obras.manantial(vc, ms, luz, o);
            case FABRICA -> Obras.fabrica(vc, ms, luz, o);
        }
    }

    static void luces(PoseStack ms, MultiBufferSource b, Obras.Obra o) {
        if (o.cuantas == 0)
            return;
        VertexConsumer vc = b.getBuffer(LuzEnjambre.BRILLO);
        for (int i = 0; i < o.cuantas; i++) {
            float[] l = o.luces[i];
            int c = Float.floatToRawIntBits(l[5]);
            ms.pushPose();
            ms.translate(l[0], l[1], l[2]);
            LuzEnjambre.cruz(vc, ms.last().pose(), l[3], (c >> 16 & 255) / 255f, (c >> 8 & 255) / 255f, (c & 255) / 255f, l[4]);
            ms.popPose();
        }
        o.cuantas = 0;
    }

    private static void objeto(ItemStack s, PoseStack ms, MultiBufferSource b, Level l, int luz, float x, float y, float z, float gira, float talla) {
        if (s.isEmpty() || talla < 0.02f)
            return;
        ms.pushPose();
        ms.translate(x, y, z);
        ms.mulPose(Axis.YP.rotation(gira));
        ms.scale(talla, talla, talla);
        Minecraft.getInstance().getItemRenderer().renderStatic(s, ItemDisplayContext.FIXED, luz, OverlayTexture.NO_OVERLAY, ms, b, l, 0);
        ms.popPose();
    }

    @Override
    protected void renderSafe(EdificioBlockEntity be, float pt, PoseStack ms, MultiBufferSource b, int luz, int tapa) {
        Level l = be.getLevel();
        boolean ficha = l == null || be.isVirtual();
        int lz = ficha ? LightTexture.FULL_BRIGHT : LevelRenderer.getLightColor(l, be.getBlockPos().above());
        float t = be.ticks + pt, ritmo = Mth.lerp(pt, be.ritmoAntes, be.ritmo);
        Obras.Obra o = obra(t, Mth.clamp((be.crecido + (be.listo() ? 0 : pt)) / EdificioBlockEntity.CRECER, 0, 1), be.color);
        o.trabaja = ritmo;
        o.semilla = Math.floorMod(be.getBlockPos().hashCode(), 97);
        if (be instanceof ExtractorBlockEntity e)
            o.tinta = e.ahora.color;
        else if (be instanceof ManantialBlockEntity m) {
            o.tinta = m.liquido.color;
            o.arde = m.liquido == ManantialBlockEntity.Liquido.LAVA;
            o.lleno = Mth.lerp(pt, m.llenoAntes, m.lleno);
        } else if (be instanceof FabricaBlockEntity f) {
            o.paso = f.dibujo();
            o.avance = Mth.clamp((f.avance + pt) / f.tarda, 0, 1);
        }
        ms.pushPose();
        ms.translate(0.5, 0, 0.5);
        cuerpo(be.que(), b.getBuffer(Celulas.tipo()), ms, lz, o);
        if (l != null && be.camino.length > 1)
            vena(be, l, pt, t, ms, b);
        if (be.listo())
            dentro(be, l, o, ms, b, lz, t, ritmo);
        luces(ms, b, o);
        ms.popPose();
    }

    /** Las cosas de verdad que se ven en cada uno. */
    private static void dentro(EdificioBlockEntity be, Level l, Obras.Obra o, PoseStack ms, MultiBufferSource b, int luz, float t, float ritmo) {
        if (be instanceof ExtractorBlockEntity e)
            objeto(e.ahora.pila(), ms, b, l, LightTexture.FULL_BRIGHT, 0, 2.97f + 0.06f * Mth.sin(t * 0.06f), 0, t * 0.04f, 0.42f);
        else if (be instanceof FabricaBlockEntity f && !f.mesa.isEmpty() && ritmo > 0.02f) {
            float q = o.avance, sale = Mth.clamp((q - 0.55f) / 0.35f, 0, 1);
            objeto(f.mesa.get(0), ms, b, l, LightTexture.FULL_BRIGHT, 0, Obras.MESA + 0.05f * Mth.sin(t * 0.2f), 0, t * 0.12f, 0.62f * sale * ritmo);
            int n = f.mesa.size() - 1;
            for (int i = 0; i < n; i++) {
                float a = i * Mth.TWO_PI / n + t * 0.1f, entra = Mth.clamp(q / 0.6f, 0, 1), r = 0.55f * (1 - entra * entra);
                objeto(f.mesa.get(i + 1), ms, b, l, LightTexture.FULL_BRIGHT, Mth.sin(a) * r, Obras.MESA + 0.12f * (1 - entra), Mth.cos(a) * r, a, 0.36f * (1 - entra * entra) * ritmo);
            }
        }
    }

    // ------------------------------------------------------------------ la vena

    private static final float[] A = new float[3];

    /** El punto de la baldosa, un poco movido para que la vena no vaya a cordel. */
    private static void centro(BlockPos q, BlockPos de, float[] s) {
        int h = Mth.murmurHash3Mixer(q.getX() * 31 + q.getZ() * 17 + q.getY());
        s[0] = q.getX() - de.getX() + ((h & 255) / 255f - 0.5f) * 0.34f;
        s[1] = q.getY() - de.getY() + 0.06f;
        s[2] = q.getZ() - de.getZ() + ((h >> 8 & 255) / 255f - 0.5f) * 0.34f;
    }

    private static void vena(EdificioBlockEntity be, Level l, float pt, float t, PoseStack ms, MultiBufferSource b) {
        long[] c = be.camino;
        BlockPos de = be.getBlockPos();
        Vec3 ojo = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        if (be.luces.length != c.length || be.ticks % 40 == 0) {
            be.luces = new int[c.length];
            for (int i = 0; i < c.length; i++)
                be.luces[i] = be.isVirtual() ? LightTexture.FULL_BRIGHT : LevelRenderer.getLightColor(l, BlockPos.of(c[i]));
        }
        VertexConsumer vc = b.getBuffer(Celulas.tipo());
        PoseStack.Pose p = ms.last();
        Anatomia.mira(p);
        float ax = 0, ay = 0, az = 0, ga = 0;
        float w = l.getGameTime() % 24000 + pt;
        for (int i = 0; i < c.length; i++) {
            BlockPos q = BlockPos.of(c[i]);
            int resto = c.length - 1 - i;
            centro(q, de, A);
            if (resto == 0) {
                A[0] = q.getX() - de.getX();
                A[2] = q.getZ() - de.getZ();
            }
            float g = 0.085f + 0.05f * Math.max(0, 1 - resto / 14f);
            int tinta = 0xFFFFFF;
            float bulto = 0;
            for (EdificioBlockEntity.Bulto x : be.bultos) {
                float va = x.va + pt * 0.34f, d = (x.sale ? va : c.length - va) - i, k = 1 - d * d;
                if (k > bulto) {
                    bulto = k;
                    tinta = x.color;
                }
            }
            g += 0.13f * bulto;
            if (i > 0 && (be.isVirtual() || q.distToCenterSqr(ojo) < 52 * 52)) {
                int color = bulto > 0.05f ? tinta : 0xFFFFFF, n = resto;
                if (Math.abs(A[1] - ay) > 0.5f) {
                    // un escalón: sube pegada a la pared
                    boolean sube = A[1] > ay;
                    float mx = (ax + A[0]) / 2, mz = (az + A[2]) / 2, dx = A[0] - ax, dz = A[2] - az, m = Math.max(0.01f, Mth.sqrt(dx * dx + dz * dz)), s = sube ? -0.06f : 0.06f;
                    mx += dx / m * s;
                    mz += dz / m * s;
                    Obras.vena(vc, p, be.luces[i - 1], ax, ay, az, mx, ay, mz, ga, g, be.color, color, w, n * 3);
                    Obras.vena(vc, p, be.luces[i], mx, ay, mz, mx, A[1], mz, g, g, be.color, color, w, n * 3 + 1);
                    Obras.vena(vc, p, be.luces[i], mx, A[1], mz, A[0], A[1], A[2], g, g, be.color, color, w, n * 3 + 2);
                } else
                    Obras.vena(vc, p, be.luces[i], ax, ay, az, A[0], A[1], A[2], ga, g, be.color, color, w, n * 3);
                if (bulto > 0.4f)
                    O.luz(A[0], A[1] + 0.1f, A[2], 0.5f * bulto, 0.3f * bulto, tinta == 0xFFFFFF ? be.color : tinta);
            }
            ax = A[0];
            ay = A[1];
            az = A[2];
            ga = g;
        }
    }

    @Override
    public int getViewDistance() {
        return 96;
    }

    @Override
    public boolean shouldRenderOffScreen(EdificioBlockEntity be) {
        return be.camino.length > 24;
    }

    @Override
    public AABB getRenderBoundingBox(EdificioBlockEntity be) {
        return be.getRenderBoundingBox();
    }
}
