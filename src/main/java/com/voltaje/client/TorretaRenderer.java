package com.voltaje.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.torreta.TorretaBlockEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Dibuja la cabeza de la torreta mirando a su objetivo y el rayo láser al disparar. */
public class TorretaRenderer implements BlockEntityRenderer<TorretaBlockEntity> {

    public TorretaRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(TorretaBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        float giro = Mth.lerp(pt, be.giroAntes, be.giro);
        float incl = Mth.lerp(pt, be.inclinacionAntes, be.inclinacion);
        ms.pushPose();
        ms.translate(0.5, 0.75, 0.5);
        ms.mulPose(Axis.YP.rotation(giro));
        ms.mulPose(Axis.XP.rotation(incl));
        ms.translate(-0.5, -0.75, -0.5);
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(ms.last(),
                buffer.getBuffer(RenderType.cutout()), be.getBlockState(), VoltajePartials.TORRETA_CABEZA.get(), 1f, 1f, 1f, light, overlay);
        ms.popPose();

        // Rayo: dura unos pocos ticks después de cada disparo
        if (be.getLevel() == null)
            return;
        float edad = be.getLevel().getGameTime() - be.getUltimoDisparo() + pt;
        Entity obj = be.getObjetivo();
        if (obj == null || edad < 0 || edad > 4)
            return;
        Vec3 origen = Vec3.atLowerCornerOf(be.getBlockPos());
        Vec3 piv = be.pivote();
        Vec3 fin = obj.getPosition(pt).add(0, obj.getBbHeight() / 2, 0);
        Vec3 dir = fin.subtract(piv).normalize();
        Vec3 a = piv.add(dir.scale(0.6)).subtract(origen);
        Vec3 b = fin.subtract(origen);
        float alfa = 1f - edad / 4f;
        VertexConsumer vc = buffer.getBuffer(RenderType.lightning());
        Matrix4f m = ms.last().pose();
        rayo(vc, m, a, b, 0.07f, 1f, 0.15f, 0.1f, 0.55f * alfa);
        rayo(vc, m, a, b, 0.025f, 1f, 0.85f, 0.8f, 0.9f * alfa);
    }

    /** Un prisma de sección cuadrada de a a b. */
    private static void rayo(VertexConsumer vc, Matrix4f m, Vec3 a, Vec3 b, float ancho, float r, float g, float bl, float al) {
        Vec3 d = b.subtract(a).normalize();
        Vec3 ref = Math.abs(d.y) > 0.9 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
        Vec3 u = d.cross(ref).normalize().scale(ancho);
        Vec3 v = d.cross(u).normalize().scale(ancho);
        Vec3[] esq = { u.add(v), u.subtract(v), u.scale(-1).subtract(v), v.subtract(u) };
        for (int i = 0; i < 4; i++) {
            Vec3 p = esq[i], q = esq[(i + 1) % 4];
            punto(vc, m, a.add(p), r, g, bl, al);
            punto(vc, m, b.add(p), r, g, bl, al);
            punto(vc, m, b.add(q), r, g, bl, al);
            punto(vc, m, a.add(q), r, g, bl, al);
            // y por detrás, para que se vea desde cualquier lado
            punto(vc, m, a.add(q), r, g, bl, al);
            punto(vc, m, b.add(q), r, g, bl, al);
            punto(vc, m, b.add(p), r, g, bl, al);
            punto(vc, m, a.add(p), r, g, bl, al);
        }
    }

    private static void punto(VertexConsumer vc, Matrix4f m, Vec3 p, float r, float g, float b, float a) {
        vc.addVertex(m, (float) p.x, (float) p.y, (float) p.z).setColor(r, g, b, a);
    }

    @Override
    public boolean shouldRenderOffScreen(TorretaBlockEntity be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 96;
    }

    @Override
    public AABB getRenderBoundingBox(TorretaBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(com.voltaje.VoltajeConfig.get(com.voltaje.VoltajeConfig.TORRETA_RADIO) + 2);
    }
}
