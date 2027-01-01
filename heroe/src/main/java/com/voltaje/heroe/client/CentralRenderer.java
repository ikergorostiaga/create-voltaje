package com.voltaje.heroe.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import com.voltaje.heroe.AparatoBlock;
import com.voltaje.heroe.villano.CentralBlockEntity;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** La central: la antena que gira, la sirena y la pantalla con el radar y el aviso. */
public class CentralRenderer extends SafeBlockEntityRenderer<CentralBlockEntity> {

    public CentralRenderer(BlockEntityRendererProvider.Context c) {
    }

    private static void quad(VertexConsumer vc, Matrix4f m, float x0, float y0, float x1, float y1, float z, int c) {
        vc.addVertex(m, x0, y0, z).setColor(c);
        vc.addVertex(m, x1, y0, z).setColor(c);
        vc.addVertex(m, x1, y1, z).setColor(c);
        vc.addVertex(m, x0, y1, z).setColor(c);
    }

    @Override
    protected void renderSafe(CentralBlockEntity be, float pt, PoseStack ms, MultiBufferSource b, int luz, int tapa) {
        int l = be.isVirtual() || be.getLevel() == null ? LightTexture.FULL_BRIGHT : LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().above());
        float t = be.ticks + pt, f = Mth.lerp(pt, be.fuerzaAntes, be.fuerza);
        boolean alarma = be.activa != null;
        ms.pushPose();
        ms.translate(0.5, 0, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(-be.getBlockState().getValue(AparatoBlock.FRENTE).toYRot()));
        ms.pushPose();
        ms.translate(0.26, 1, -0.24);
        ms.mulPose(Axis.YP.rotationDegrees(t * 2.2f * f));
        HeroePartials.poner(HeroePartials.ANTENA, ms, b, l);
        ms.popPose();
        ms.pushPose();
        ms.translate(-0.3, 1, -0.26);
        HeroePartials.dibujar(HeroePartials.SIRENA, ms, b, net.minecraft.client.renderer.Sheets.cutoutBlockSheet(), alarma ? LightTexture.FULL_BRIGHT : l, alarma ? 0xFF5040 : 0x8A3A34);
        if (alarma) {
            ms.translate(0, 0.16, 0);
            float k = 0.5f + 0.5f * Mth.sin(t * 0.5f);
            LuzHeroe.cruz(b.getBuffer(LuzHeroe.BRILLO), ms.last().pose(), 0.55f + 0.3f * k, 1, 0.2f, 0.12f, 0.35f + 0.65f * k);
        }
        ms.popPose();
        if (f > 0.05f) {
            // la pantalla va inclinada, como un atril
            ms.pushPose();
            ms.translate(0, 0.86, 0.17);
            ms.mulPose(Axis.XP.rotationDegrees(-45));
            ms.translate(0, 0, 0.012);
            Matrix4f m = ms.last().pose();
            int a = (int) (255 * f) << 24, verde = alarma ? 0xFF5A4A : 0x4AE8A0;
            VertexConsumer vc = b.getBuffer(RenderType.debugQuads());
            quad(vc, m, -0.4f, -0.2f, 0.4f, 0.22f, 0, a | (alarma ? 0x2A0A08 : 0x06221A));
            // el radar
            float cx = -0.2f, r = 0.17f;
            for (int i = 1; i <= 2; i++)
                aro(vc, m, cx, 0.01f, r * i / 2, 0.004f, a | oscuro(verde, 0.45f));
            quad(vc, m, cx - r, 0.008f, cx + r, 0.012f, 0.001f, a | oscuro(verde, 0.35f));
            quad(vc, m, cx - 0.002f, 0.01f - r, cx + 0.002f, 0.01f + r, 0.001f, a | oscuro(verde, 0.35f));
            for (int i = 0; i < 10; i++) {
                float g = t * 0.09f - i * 0.05f, x = Mth.cos(g) * r, y = Mth.sin(g) * r;
                linea(vc, m, cx, 0.01f, cx - x, 0.01f + y, 0.006f, a | oscuro(verde, 1 - i * 0.1f));
            }
            if (alarma) {
                Vec3 d = be.sitio.subtract(be.getBlockPos().getCenter()).yRot((float) Math.toRadians(be.getBlockState().getValue(AparatoBlock.FRENTE).toYRot()));
                double k = Math.min(1, Math.hypot(d.x, d.z) / 90) * r;
                Vec3 n = new Vec3(d.x, 0, d.z).normalize();
                float x = cx + (float) (n.x * k), y = 0.01f - (float) (n.z * k), q = 0.012f + 0.008f * Mth.sin(t * 0.6f);
                quad(vc, m, x - q, y - q, x + q, y + q, 0.003f, a | 0xFFFFFF);
            }
            ms.translate(0.18, 0.13, 0.004);
            Letrero.poner(ms, b, alarma ? "¡EMERGENCIA!" : "EN CALMA", 0.0055f, 0.38f, a | verde);
            ms.translate(0, -0.1, 0);
            Letrero.poner(ms, b, alarma ? be.activa.nombre : "Resueltas: " + be.resueltas, 0.0045f, 0.38f, a | 0xFFFFFF);
            ms.translate(0, -0.1, 0);
            Letrero.poner(ms, b, alarma ? be.queda / 1200 + ":" + (be.queda / 20 % 60 < 10 ? "0" : "") + be.queda / 20 % 60 : CentralBlockEntity.RITMOS[be.ritmo], 0.0055f, 0.38f, a | (alarma ? 0xFFD24A : 0x8AA89C));
            ms.popPose();
        }
        ms.popPose();
    }

    private static int oscuro(int c, float k) {
        return TrajeDibujo.mezcla(c, k);
    }

    private static void linea(VertexConsumer vc, Matrix4f m, float x0, float y0, float x1, float y1, float w, int c) {
        float dx = x1 - x0, dy = y1 - y0, l = Math.max(1e-4f, Mth.sqrt(dx * dx + dy * dy)), nx = -dy / l * w / 2, ny = dx / l * w / 2;
        vc.addVertex(m, x0 + nx, y0 + ny, 0.002f).setColor(c);
        vc.addVertex(m, x0 - nx, y0 - ny, 0.002f).setColor(c);
        vc.addVertex(m, x1 - nx, y1 - ny, 0.002f).setColor(c);
        vc.addVertex(m, x1 + nx, y1 + ny, 0.002f).setColor(c);
    }

    private static void aro(VertexConsumer vc, Matrix4f m, float cx, float cy, float r, float w, int c) {
        for (int i = 0; i < 20; i++) {
            float a = i * Mth.TWO_PI / 20, q = (i + 1) * Mth.TWO_PI / 20;
            linea(vc, m, cx + Mth.cos(a) * r, cy + Mth.sin(a) * r, cx + Mth.cos(q) * r, cy + Mth.sin(q) * r, w, c);
        }
    }

    @Override
    public AABB getRenderBoundingBox(CentralBlockEntity be) {
        return new AABB(be.getBlockPos()).expandTowards(0, 1, 0);
    }
}
