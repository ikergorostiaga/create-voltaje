package com.voltaje.espacio.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.espacio.AparatoDeSala;
import com.voltaje.espacio.oxigeno.GeneradorOxigenoBlockEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/**
 * El generador de oxígeno: el ventilador de arriba, que gira, y hasta dónde llega el aire. Al aire libre es una burbuja que se
 * hincha al encenderlo; en una habitación, una cortina de luz solo donde el aire se acaba (una puerta abierta, o la parte sin llenar).
 */
public class OxigenoRenderer implements BlockEntityRenderer<GeneradorOxigenoBlockEntity> {

    public OxigenoRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(GeneradorOxigenoBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int luz, int overlay) {
        float f = Mth.lerp(pt, be.fuerzaAntes, be.fuerza), t = be.ticks + pt;
        int arriba = be.getLevel() == null ? luz : net.minecraft.client.renderer.LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().above());
        ms.pushPose();
        ms.translate(0.5, 14.6 / 16, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(t * 24 * f % 360));
        Dibujo.poner(EspacioPartials.OXIGENO_HELICE, ms, buffer, arriba);
        ms.popPose();
        if (f <= 0.01f || !be.visible())
            return;
        if (be.cerrada()) {
            cortina(buffer.getBuffer(Luz.BURBUJA), ms.last().pose(), be, t, f);
            return;
        }
        // la burbuja: casi invisible en medio y más clara por los bordes de arriba y por la franja que la recorre
        float k = 1 - (1 - f) * (1 - f), r = (be.radio() + 0.5f) * k;
        ms.pushPose();
        ms.translate(0.5, 0.5, 0.5);
        burbuja(buffer.getBuffer(Luz.BURBUJA), ms.last().pose(), r, t, 0.35f, 0.75f, 1, 0.34f * f);
        ms.popPose();
    }

    /** Un cuadrado de luz en cada lado por donde el aire no sigue. Si se está escapando, parpadea en rojo. */
    static void cortina(VertexConsumer vc, Matrix4f m, AparatoDeSala be, float t, float f) {
        long[] celdas = be.borde();
        byte[] lados = be.ladoBorde();
        boolean fuga = be.escape() > 0;
        float a = f * (fuga ? 0.5f + 0.25f * Mth.sin(t * 0.5f) : 0.42f), cr = fuga ? 1 : 0.35f, cg = fuga ? 0.4f : 0.75f, cb = fuga ? 0.3f : 1;
        BlockPos o = be.getBlockPos();
        for (int i = 0; i < celdas.length && i < lados.length; i++) {
            int x = BlockPos.getX(celdas[i]), y = BlockPos.getY(celdas[i]), z = BlockPos.getZ(celdas[i]);
            Direction d = Direction.from3DDataValue(lados[i]);
            float fuera = d.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 1 : 0;
            for (int k = 0; k < 4; k++) {
                float u = k == 1 || k == 2 ? 1 : 0, v = k >= 2 ? 1 : 0;
                float px, py, pz, tu, tv;
                switch (d.getAxis()) {
                    case X -> { px = fuera; py = v; pz = u; tu = z - o.getZ() + u; tv = y - o.getY() + v; }
                    case Z -> { px = u; py = v; pz = fuera; tu = x - o.getX() + u; tv = y - o.getY() + v; }
                    default -> { px = u; py = fuera; pz = v; tu = x - o.getX() + u; tv = z - o.getZ() + v; }
                }
                float l = a * (0.7f + 0.5f * Mth.sin((y + py) * 1.7f + (x + px + z + pz) * 0.6f - t * 0.09f));
                vc.addVertex(m, x - o.getX() + px, y - o.getY() + py, z - o.getZ() + pz).setUv(tu * 0.5f, tv * 0.5f + t * 0.002f).setColor(cr * l, cg * l, cb * l, 1);
            }
        }
    }

    /** Una esfera de luz con textura, que da vueltas despacio. */
    static void burbuja(VertexConsumer vc, Matrix4f m, float r, float t, float cr, float cg, float cb, float a) {
        int gajos = 40, franjas = 22;
        float gira = t * 0.0011f, rep = Math.max(4, Math.round(r * 0.8f));
        float barrido = t * 0.012f % 1.6f - 0.3f;
        for (int j = 0; j < franjas; j++) {
            float v0 = j / (float) franjas, v1 = (j + 1) / (float) franjas;
            float b0 = (0.5f - v0) * Mth.PI, b1 = (0.5f - v1) * Mth.PI;
            float y0 = Mth.sin(b0), y1 = Mth.sin(b1), c0 = Mth.cos(b0), c1 = Mth.cos(b1);
            float l0 = a * (0.55f + 0.9f * franja(y0, barrido)), l1 = a * (0.55f + 0.9f * franja(y1, barrido));
            for (int i = 0; i < gajos; i++) {
                float a0 = i * Mth.TWO_PI / gajos, a1 = (i + 1) * Mth.TWO_PI / gajos;
                float u0 = (i / (float) gajos + gira) * rep * 2, u1 = ((i + 1) / (float) gajos + gira) * rep * 2;
                vc.addVertex(m, Mth.cos(a0) * c0 * r, y0 * r, Mth.sin(a0) * c0 * r).setUv(u0, v0 * rep).setColor(cr * l0, cg * l0, cb * l0, 1);
                vc.addVertex(m, Mth.cos(a0) * c1 * r, y1 * r, Mth.sin(a0) * c1 * r).setUv(u0, v1 * rep).setColor(cr * l1, cg * l1, cb * l1, 1);
                vc.addVertex(m, Mth.cos(a1) * c1 * r, y1 * r, Mth.sin(a1) * c1 * r).setUv(u1, v1 * rep).setColor(cr * l1, cg * l1, cb * l1, 1);
                vc.addVertex(m, Mth.cos(a1) * c0 * r, y0 * r, Mth.sin(a1) * c0 * r).setUv(u1, v0 * rep).setColor(cr * l0, cg * l0, cb * l0, 1);
            }
        }
    }

    /** Una banda más brillante que sube por la esfera. */
    private static float franja(float y, float donde) {
        float d = (y - donde) / 0.13f;
        return (float) Math.exp(-d * d);
    }

    @Override
    public boolean shouldRenderOffScreen(GeneradorOxigenoBlockEntity be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 160;
    }

    @Override
    public AABB getRenderBoundingBox(GeneradorOxigenoBlockEntity be) {
        AABB yo = new AABB(be.getBlockPos());
        return !be.cerrada() ? yo.inflate(be.radio() + 1) : be.caja() == null ? yo : yo.minmax(be.caja());
    }
}
