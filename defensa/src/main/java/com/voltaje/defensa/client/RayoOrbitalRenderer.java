package com.voltaje.defensa.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.defensa.orbital.RayoOrbitalEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** El rayo del satélite: primero un láser fino con anillos que se cierran en el suelo, y luego la columna de luz. */
public class RayoOrbitalRenderer extends EntityRenderer<RayoOrbitalEntity> {

    private static final Vec3 ARRIBA = new Vec3(0, 1, 0);

    public RayoOrbitalRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(RayoOrbitalEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int light) {
        float t = e.tickCount + pt;
        Matrix4f m = ms.last().pose();
        VertexConsumer vc = buffer.getBuffer(RenderType.lightning());
        Vec3 pie = Vec3.ZERO, cielo = new Vec3(0, 220, 0);
        if (t < RayoOrbitalEntity.AVISO) {
            float f = t / RayoOrbitalEntity.AVISO;
            Dibujo.rayo(vc, m, pie, cielo, 0.02f + 0.03f * f, 1f, 0.2f, 0.15f, 0.5f + 0.4f * f);
            for (int i = 0; i < 3; i++) {
                double r = 5 * (1 - f) + 0.6 + i * 0.7 * (1 - f);
                Dibujo.anillo(vc, m, new Vec3(0, 0.08, 0), ARRIBA, r, 0.04f, 1f, 0.35f, 0.2f, 0.8f);
            }
            return;
        }
        // se abre de golpe, tiembla un poco y al final se cierra
        float ancho = Mth.clamp((t - RayoOrbitalEntity.AVISO) / 3, 0, 1) * Mth.clamp((RayoOrbitalEntity.FIN - t) / 8, 0, 1)
                * (1 + 0.08f * Mth.sin(t * 2.3f));
        if (ancho <= 0)
            return;
        Dibujo.rayo(vc, m, pie, cielo, 2.1f * ancho, 1f, 0.35f, 0.12f, 0.16f);
        Dibujo.rayo(vc, m, pie, cielo, 1.3f * ancho, 1f, 0.6f, 0.25f, 0.3f);
        Dibujo.rayo(vc, m, pie, cielo, 0.6f * ancho, 1f, 0.95f, 0.8f, 0.85f);
        for (int i = 0; i < 3; i++) {
            // ondas que se abren por el suelo
            float o = ((t + i * 5) % 15) / 15;
            Dibujo.anillo(vc, m, new Vec3(0, 0.1, 0), ARRIBA, 1 + o * 4.5, 0.07f, 1f, 0.6f, 0.25f, 0.8f * (1 - o));
            // y otras que bajan por el rayo
            float b = 1 - ((t * 2 + i * 20) % 60) / 60;
            Dibujo.anillo(vc, m, new Vec3(0, 60 * b, 0), ARRIBA, 2.6 * ancho, 0.06f, 1f, 0.85f, 0.5f, 0.6f);
        }
    }

    @Override
    public ResourceLocation getTextureLocation(RayoOrbitalEntity e) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
