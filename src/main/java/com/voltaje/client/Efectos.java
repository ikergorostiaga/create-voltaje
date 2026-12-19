package com.voltaje.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.world.phys.Vec3;

/** Trocitos de dibujo que comparten varios renderizadores: rayos y cubos que brillan. */
final class Efectos {

    private Efectos() {
    }

    /** Un prisma de sección cuadrada de a a b, visible por los dos lados (usa RenderType.lightning()). */
    static void rayo(VertexConsumer vc, Matrix4f m, Vec3 a, Vec3 b, float ancho, float r, float g, float bl, float al) {
        Vec3 d = b.subtract(a);
        if (d.lengthSqr() < 1e-6)
            return;
        d = d.normalize();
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
            punto(vc, m, a.add(q), r, g, bl, al);
            punto(vc, m, b.add(q), r, g, bl, al);
            punto(vc, m, b.add(p), r, g, bl, al);
            punto(vc, m, a.add(p), r, g, bl, al);
        }
    }

    /** Un cono de luz de 8 caras de a (radio r0) a b (radio r1) que se va apagando (usa RenderType.lightning()). */
    static void cono(VertexConsumer vc, Matrix4f m, Vec3 a, Vec3 b, float r0, float r1, float r, float g, float bl, float a0, float a1) {
        Vec3 d = b.subtract(a);
        if (d.lengthSqr() < 1e-6)
            return;
        d = d.normalize();
        Vec3 ref = Math.abs(d.y) > 0.9 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
        Vec3 u = d.cross(ref).normalize();
        Vec3 v = d.cross(u).normalize();
        for (int i = 0; i < 8; i++) {
            double t0 = i * Math.PI / 4, t1 = (i + 1) * Math.PI / 4;
            Vec3 p = u.scale(Math.cos(t0)).add(v.scale(Math.sin(t0)));
            Vec3 q = u.scale(Math.cos(t1)).add(v.scale(Math.sin(t1)));
            Vec3 ap = a.add(p.scale(r0)), aq = a.add(q.scale(r0)), bp = b.add(p.scale(r1)), bq = b.add(q.scale(r1));
            punto(vc, m, ap, r, g, bl, a0);
            punto(vc, m, bp, r, g, bl, a1);
            punto(vc, m, bq, r, g, bl, a1);
            punto(vc, m, aq, r, g, bl, a0);
            punto(vc, m, aq, r, g, bl, a0);
            punto(vc, m, bq, r, g, bl, a1);
            punto(vc, m, bp, r, g, bl, a1);
            punto(vc, m, ap, r, g, bl, a0);
        }
    }

    /** Un cubo de lado 2*t centrado en c (usa RenderType.lightning()). */
    static void cubo(VertexConsumer vc, Matrix4f m, Vec3 c, float t, float r, float g, float b, float a) {
        float x0 = (float) c.x - t, x1 = (float) c.x + t;
        float y0 = (float) c.y - t, y1 = (float) c.y + t;
        float z0 = (float) c.z - t, z1 = (float) c.z + t;
        cara(vc, m, x0, y0, z0, x1, y0, z0, x1, y1, z0, x0, y1, z0, r, g, b, a);
        cara(vc, m, x0, y0, z1, x0, y1, z1, x1, y1, z1, x1, y0, z1, r, g, b, a);
        cara(vc, m, x0, y0, z0, x0, y1, z0, x0, y1, z1, x0, y0, z1, r, g, b, a);
        cara(vc, m, x1, y0, z0, x1, y0, z1, x1, y1, z1, x1, y1, z0, r, g, b, a);
        cara(vc, m, x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1, r, g, b, a);
        cara(vc, m, x0, y0, z0, x0, y0, z1, x1, y0, z1, x1, y0, z0, r, g, b, a);
    }

    private static void cara(VertexConsumer vc, Matrix4f m, float ax, float ay, float az, float bx, float by, float bz,
            float cx, float cy, float cz, float dx, float dy, float dz, float r, float g, float b, float a) {
        vc.addVertex(m, ax, ay, az).setColor(r, g, b, a);
        vc.addVertex(m, bx, by, bz).setColor(r, g, b, a);
        vc.addVertex(m, cx, cy, cz).setColor(r, g, b, a);
        vc.addVertex(m, dx, dy, dz).setColor(r, g, b, a);
        vc.addVertex(m, dx, dy, dz).setColor(r, g, b, a);
        vc.addVertex(m, cx, cy, cz).setColor(r, g, b, a);
        vc.addVertex(m, bx, by, bz).setColor(r, g, b, a);
        vc.addVertex(m, ax, ay, az).setColor(r, g, b, a);
    }

    private static void punto(VertexConsumer vc, Matrix4f m, Vec3 p, float r, float g, float b, float a) {
        vc.addVertex(m, (float) p.x, (float) p.y, (float) p.z).setColor(r, g, b, a);
    }
}
