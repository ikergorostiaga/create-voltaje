package com.voltaje.feria.client;

import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;

/** Dibuja cualquier cosa medio transparente y azulada: el fantasma de la mejor vuelta. */
record Velo(VertexConsumer vc, float alfa) implements VertexConsumer {

    static MultiBufferSource sobre(MultiBufferSource b, float alfa) {
        return tipo -> new Velo(b.getBuffer(traduce(tipo)), alfa);
    }

    private static RenderType traduce(RenderType t) {
        return t == Sheets.cutoutBlockSheet() || t == Sheets.solidBlockSheet() ? Sheets.translucentCullBlockSheet() : t;
    }

    @Override
    public VertexConsumer addVertex(float x, float y, float z) {
        vc.addVertex(x, y, z);
        return this;
    }

    @Override
    public VertexConsumer setColor(int r, int g, int b, int a) {
        int gris = (r + g + b) / 3;
        vc.setColor((r + gris) / 3 + 20, (g + gris) / 3 + 60, Math.min(255, (b + gris) / 3 + 120), (int) (a * alfa));
        return this;
    }

    @Override
    public VertexConsumer setUv(float u, float v) {
        vc.setUv(u, v);
        return this;
    }

    @Override
    public VertexConsumer setUv1(int u, int v) {
        vc.setUv1(u, v);
        return this;
    }

    @Override
    public VertexConsumer setUv2(int u, int v) {
        vc.setUv2(u, v);
        return this;
    }

    @Override
    public VertexConsumer setNormal(float x, float y, float z) {
        vc.setNormal(x, y, z);
        return this;
    }
}
